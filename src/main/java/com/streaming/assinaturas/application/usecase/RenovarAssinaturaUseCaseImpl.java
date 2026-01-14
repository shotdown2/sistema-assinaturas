package com.streaming.assinaturas.application.usecase;

import com.streaming.assinaturas.domain.event.AssinaturaRenovadaEvent;
import com.streaming.assinaturas.domain.event.AssinaturaSuspensaEvent;
import com.streaming.assinaturas.domain.event.PagamentoAprovadoEvent;
import com.streaming.assinaturas.domain.event.PagamentoFalhouEvent;
import com.streaming.assinaturas.domain.exception.AssinaturaNotFoundException;
import com.streaming.assinaturas.domain.exception.DomainException;
import com.streaming.assinaturas.domain.exception.PagamentoException;
import com.streaming.assinaturas.domain.model.Assinatura;
import com.streaming.assinaturas.domain.model.Pagamento;
import com.streaming.assinaturas.domain.port.in.RenovarAssinaturaUseCase;
import com.streaming.assinaturas.domain.port.out.*;
import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import io.github.resilience4j.retry.annotation.Retry;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Duration;

/**
 * Implementação do use case para renovar assinatura.
 * Usa distributed lock para evitar problemas de concorrência.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class RenovarAssinaturaUseCaseImpl implements RenovarAssinaturaUseCase {

    private final AssinaturaRepositoryPort assinaturaRepository;
    private final PagamentoRepositoryPort pagamentoRepository;
    private final PagamentoServicePort pagamentoService;
    private final EventPublisherPort eventPublisher;
    private final CachePort cachePort;
    private final DistributedLockPort distributedLock;

    @Override
    @Transactional
    public Assinatura executar(RenovarAssinaturaCommand comando) {
        log.info("Iniciando renovação da assinatura: {}", comando.assinaturaId());

        // Usa distributed lock para garantir que apenas uma thread renove a assinatura
        String lockKey = "renovacao:assinatura:" + comando.assinaturaId();

        return distributedLock.executeWithLock(
            lockKey,
            Duration.ofSeconds(5),  // Espera até 5 segundos pelo lock
            Duration.ofSeconds(30), // Mantém o lock por até 30 segundos
            () -> renovarComLock(comando.assinaturaId())
        );
    }

    private Assinatura renovarComLock(java.util.UUID assinaturaId) {
        // Busca a assinatura
        Assinatura assinatura = assinaturaRepository.buscarPorId(assinaturaId)
            .orElseThrow(() -> new AssinaturaNotFoundException(assinaturaId));

        log.info("Assinatura encontrada: {} - Status: {} - Tentativas: {}",
            assinatura.getId(),
            assinatura.getStatus(),
            assinatura.getTentativasRenovacaoFalhadas());

        // Valida se a assinatura pode ser renovada
        if (!assinatura.getStatus().permiteRenovacao()) {
            throw new DomainException(
                String.format("Assinatura com status %s não pode ser renovada",
                    assinatura.getStatus())
            );
        }

        // Verifica se ainda pode processar pagamento (não excedeu tentativas)
        if (!assinatura.podeProcessarPagamento()) {
            log.warn("Assinatura {} excedeu o número máximo de tentativas de pagamento",
                assinatura.getId());
            assinatura.suspender();
            assinaturaRepository.salvar(assinatura);

            // Publica evento de suspensão
            publicarEventoSuspensao(assinatura);

            throw new DomainException("Assinatura foi suspensa por exceder tentativas de pagamento");
        }

        // Cria o pagamento para renovação
        int numeroTentativa = assinatura.getProximoNumeroTentativa();
        Pagamento pagamento = Pagamento.criar(
            assinatura.getId(),
            assinatura.getPlano().getValor(),
            numeroTentativa
        );

        Pagamento pagamentoSalvo = pagamentoRepository.salvar(pagamento);

        try {
            // Processa o pagamento com resiliência
            String transacaoId = processarPagamentoComResiliencia(
                assinatura.getId(),
                assinatura.getUsuarioId(),
                assinatura.getPlano().getValor(),
                pagamentoSalvo.getIdempotencyKey()
            );

            // Pagamento aprovado
            pagamentoSalvo.marcarComoProcessando();
            pagamentoSalvo.aprovar(transacaoId);
            pagamentoRepository.salvar(pagamentoSalvo);

            // Renova a assinatura
            assinatura.renovar(pagamentoSalvo.getId());
            Assinatura assinaturaRenovada = assinaturaRepository.salvar(assinatura);

            // Limpa o cache
            cachePort.evictByPrefix("assinatura:" + assinatura.getId());
            cachePort.evictByPrefix("usuario:" + assinatura.getUsuarioId());

            // Publica eventos
            publicarEventoPagamentoAprovado(assinatura, pagamentoSalvo, transacaoId);
            publicarEventoRenovacao(assinaturaRenovada, pagamentoSalvo.getId());

            log.info("Assinatura renovada com sucesso: {}", assinatura.getId());

            return assinaturaRenovada;

        } catch (Exception e) {
            log.error("Erro ao renovar assinatura {}: {}",
                assinatura.getId(), e.getMessage());

            // Marca o pagamento como falhou
            pagamentoSalvo.falhar("Erro ao processar pagamento: " + e.getMessage());
            pagamentoRepository.salvar(pagamentoSalvo);

            // Registra tentativa falhada
            assinatura.registrarTentativaRenovacaoFalhada();
            Assinatura assinaturaAtualizada = assinaturaRepository.salvar(assinatura);

            // Publica evento de pagamento falhou
            publicarEventoPagamentoFalhou(assinatura, pagamentoSalvo);

            // Se foi suspensa, publica evento de suspensão
            if (assinaturaAtualizada.getStatus().name().equals("SUSPENSA")) {
                publicarEventoSuspensao(assinaturaAtualizada);
            }

            throw new PagamentoException("Falha ao renovar assinatura: " + e.getMessage(), e);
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
        log.error("Circuit breaker ativado para renovação da assinatura {}", assinaturaId);
        throw new PagamentoException("Serviço de pagamento indisponível no momento", e);
    }

    private void publicarEventoPagamentoAprovado(
        Assinatura assinatura,
        Pagamento pagamento,
        String transacaoId
    ) {
        PagamentoAprovadoEvent event = new PagamentoAprovadoEvent(
            pagamento.getId(),
            assinatura.getId(),
            assinatura.getUsuarioId(),
            pagamento.getValor(),
            transacaoId
        );
        eventPublisher.publicar(event, "pagamento.aprovado");
    }

    private void publicarEventoPagamentoFalhou(Assinatura assinatura, Pagamento pagamento) {
        PagamentoFalhouEvent event = new PagamentoFalhouEvent(
            pagamento.getId(),
            assinatura.getId(),
            assinatura.getUsuarioId(),
            pagamento.getValor(),
            pagamento.getNumeroTentativa(),
            pagamento.getMotivoFalha()
        );
        eventPublisher.publicar(event, "pagamento.falhou");
    }

    private void publicarEventoRenovacao(Assinatura assinatura, java.util.UUID pagamentoId) {
        AssinaturaRenovadaEvent event = new AssinaturaRenovadaEvent(
            assinatura.getId(),
            assinatura.getUsuarioId(),
            assinatura.getPlano(),
            assinatura.getDataExpiracao(),
            pagamentoId
        );
        eventPublisher.publicar(event, "assinatura.renovada");
    }

    private void publicarEventoSuspensao(Assinatura assinatura) {
        AssinaturaSuspensaEvent event = new AssinaturaSuspensaEvent(
            assinatura.getId(),
            assinatura.getUsuarioId(),
            assinatura.getTentativasRenovacaoFalhadas(),
            "Assinatura suspensa após " + assinatura.getTentativasRenovacaoFalhadas() + " tentativas de pagamento falhadas"
        );
        eventPublisher.publicar(event, "assinatura.suspensa");
    }
}
