package com.streaming.assinaturas.application.usecase;

import com.streaming.assinaturas.domain.event.AssinaturaCanceladaEvent;
import com.streaming.assinaturas.domain.exception.AssinaturaNotFoundException;
import com.streaming.assinaturas.domain.exception.DomainException;
import com.streaming.assinaturas.domain.model.Assinatura;
import com.streaming.assinaturas.domain.port.in.CancelarAssinaturaUseCase;
import com.streaming.assinaturas.domain.port.out.AssinaturaRepositoryPort;
import com.streaming.assinaturas.domain.port.out.CachePort;
import com.streaming.assinaturas.domain.port.out.EventPublisherPort;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Implementação do use case para cancelar assinatura.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class CancelarAssinaturaUseCaseImpl implements CancelarAssinaturaUseCase {

    private final AssinaturaRepositoryPort assinaturaRepository;
    private final EventPublisherPort eventPublisher;
    private final CachePort cachePort;

    @Override
    @Transactional
    public Assinatura executar(CancelarAssinaturaCommand comando) {
        log.info("Cancelando assinatura: {}", comando.assinaturaId());

        // Busca a assinatura
        Assinatura assinatura = assinaturaRepository.buscarPorId(comando.assinaturaId())
            .orElseThrow(() -> new AssinaturaNotFoundException(comando.assinaturaId()));

        // Valida se a assinatura pertence ao usuário
        if (!assinatura.getUsuarioId().equals(comando.usuarioId())) {
            throw new DomainException("Assinatura não pertence ao usuário informado");
        }

        // Cancela a assinatura
        assinatura.cancelar();

        // Salva a assinatura
        Assinatura assinaturaCancelada = assinaturaRepository.salvar(assinatura);

        // Limpa o cache
        cachePort.evictByPrefix("assinatura:" + assinatura.getId());
        cachePort.evictByPrefix("usuario:" + assinatura.getUsuarioId());

        // Publica evento de cancelamento
        AssinaturaCanceladaEvent event = new AssinaturaCanceladaEvent(
            assinaturaCancelada.getId(),
            assinaturaCancelada.getUsuarioId(),
            assinaturaCancelada.getDataCancelamento(),
            assinaturaCancelada.getDataExpiracao()
        );
        eventPublisher.publicar(event, "assinatura.cancelada");

        log.info("Assinatura cancelada com sucesso. Usuário pode usar até: {}",
            assinaturaCancelada.getDataExpiracao());

        return assinaturaCancelada;
    }
}
