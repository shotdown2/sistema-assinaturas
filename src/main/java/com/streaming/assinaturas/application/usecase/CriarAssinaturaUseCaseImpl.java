package com.streaming.assinaturas.application.usecase;

import com.streaming.assinaturas.domain.event.AssinaturaCriadaEvent;
import com.streaming.assinaturas.domain.exception.AssinaturaJaExisteException;
import com.streaming.assinaturas.domain.exception.PagamentoException;
import com.streaming.assinaturas.domain.exception.UsuarioNotFoundException;
import com.streaming.assinaturas.domain.model.Assinatura;
import com.streaming.assinaturas.domain.model.Pagamento;
import com.streaming.assinaturas.domain.model.Usuario;
import com.streaming.assinaturas.domain.port.in.CriarAssinaturaUseCase;
import com.streaming.assinaturas.domain.port.out.*;
import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import io.github.resilience4j.retry.annotation.Retry;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Implementação do use case para criar assinatura.
 * Cria a assinatura e processa o primeiro pagamento.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class CriarAssinaturaUseCaseImpl implements CriarAssinaturaUseCase {

    private final AssinaturaRepositoryPort assinaturaRepository;
    private final UsuarioRepositoryPort usuarioRepository;
    private final PagamentoRepositoryPort pagamentoRepository;
    private final PagamentoServicePort pagamentoService;
    private final EventPublisherPort eventPublisher;
    private final CachePort cachePort;

    @Override
    @Transactional
    public Assinatura executar(CriarAssinaturaCommand comando) {
        log.info("Criando assinatura para usuário {} com plano {}",
            comando.usuarioId(), comando.plano());

        // Valida se o usuário existe
        Usuario usuario = usuarioRepository.buscarPorId(comando.usuarioId())
            .orElseThrow(() -> new UsuarioNotFoundException(comando.usuarioId()));

        if (!usuario.isAtivo()) {
            throw new UsuarioNotFoundException("Usuário está desativado");
        }

        // Valida se o usuário já possui uma assinatura ativa
        if (assinaturaRepository.existeAssinaturaAtivaParaUsuario(comando.usuarioId())) {
            throw new AssinaturaJaExisteException(comando.usuarioId());
        }

        // Cria a assinatura usando o factory method do domínio
        Assinatura assinatura = Assinatura.criar(comando.usuarioId(), comando.plano());

        // Salva a assinatura (ainda como PENDENTE)
        Assinatura assinaturaSalva = assinaturaRepository.salvar(assinatura);

        // Cria o pagamento
        Pagamento pagamento = Pagamento.criar(
            assinaturaSalva.getId(),
            comando.plano().getValor(),
            1 // Primeira tentativa
        );

        Pagamento pagamentoSalvo = pagamentoRepository.salvar(pagamento);

        try {
            // Processa o pagamento
            String transacaoId = processarPagamentoComResiliencia(
                assinaturaSalva.getId(),
                comando.usuarioId(),
                comando.plano().getValor(),
                pagamentoSalvo.getIdempotencyKey()
            );

            // Marca o pagamento como aprovado
            pagamentoSalvo.marcarComoProcessando();
            pagamentoSalvo.aprovar(transacaoId);
            pagamentoRepository.salvar(pagamentoSalvo);

            // Ativa a assinatura
            assinaturaSalva.ativar(pagamentoSalvo.getId());
            assinaturaSalva = assinaturaRepository.salvar(assinaturaSalva);

            // Publica evento de assinatura criada
            AssinaturaCriadaEvent event = new AssinaturaCriadaEvent(
                assinaturaSalva.getId(),
                assinaturaSalva.getUsuarioId(),
                assinaturaSalva.getPlano(),
                assinaturaSalva.getDataInicio(),
                assinaturaSalva.getDataExpiracao()
            );
            eventPublisher.publicar(event, "assinatura.criada");

            // Limpa o cache do usuário
            cachePort.evict("usuario:" + comando.usuarioId());

            log.info("Assinatura criada e ativada com sucesso: {}", assinaturaSalva.getId());

            return assinaturaSalva;

        } catch (Exception e) {
            log.error("Erro ao processar pagamento da assinatura", e);

            // Marca o pagamento como falhou
            pagamentoSalvo.falhar("Erro ao processar pagamento: " + e.getMessage());
            pagamentoRepository.salvar(pagamentoSalvo);

            // A assinatura permanece como PENDENTE
            throw new PagamentoException("Falha ao processar pagamento: " + e.getMessage(), e);
        }
    }

    @CircuitBreaker(name = "pagamento", fallbackMethod = "processarPagamentoFallback")
    @Retry(name = "pagamento")
    private String processarPagamentoComResiliencia(
        java.util.UUID assinaturaId,
        java.util.UUID usuarioId,
        java.math.BigDecimal valor,
        String idempotencyKey
    ) {
        return pagamentoService.processarPagamento(
            assinaturaId,
            usuarioId,
            valor,
            idempotencyKey
        );
    }

    private String processarPagamentoFallback(
        java.util.UUID assinaturaId,
        java.util.UUID usuarioId,
        java.math.BigDecimal valor,
        String idempotencyKey,
        Exception e
    ) {
        log.error("Circuit breaker ativado para pagamento da assinatura {}", assinaturaId);
        throw new PagamentoException("Serviço de pagamento indisponível no momento", e);
    }
}
