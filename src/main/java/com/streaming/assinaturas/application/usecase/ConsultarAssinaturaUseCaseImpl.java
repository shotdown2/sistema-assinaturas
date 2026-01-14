package com.streaming.assinaturas.application.usecase;

import com.streaming.assinaturas.domain.exception.AssinaturaNotFoundException;
import com.streaming.assinaturas.domain.model.Assinatura;
import com.streaming.assinaturas.domain.port.in.ConsultarAssinaturaUseCase;
import com.streaming.assinaturas.domain.port.out.AssinaturaRepositoryPort;
import com.streaming.assinaturas.domain.port.out.CachePort;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Duration;
import java.util.UUID;

/**
 * Implementação do use case para consultar assinaturas.
 * Utiliza cache para otimizar consultas frequentes.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class ConsultarAssinaturaUseCaseImpl implements ConsultarAssinaturaUseCase {

    private final AssinaturaRepositoryPort assinaturaRepository;
    private final CachePort cachePort;

    @Override
    @Transactional(readOnly = true)
    public Assinatura buscarPorId(UUID assinaturaId) {
        log.debug("Consultando assinatura por ID: {}", assinaturaId);

        String cacheKey = "assinatura:" + assinaturaId;

        // Tenta buscar do cache
        return cachePort.get(cacheKey, Assinatura.class)
            .orElseGet(() -> {
                // Se não estiver no cache, busca do banco
                Assinatura assinatura = assinaturaRepository.buscarPorId(assinaturaId)
                    .orElseThrow(() -> new AssinaturaNotFoundException(assinaturaId));

                // Armazena no cache
                cachePort.put(cacheKey, assinatura, Duration.ofHours(1));

                return assinatura;
            });
    }

    @Override
    @Transactional(readOnly = true)
    public Assinatura buscarAssinaturaAtivaDoUsuario(UUID usuarioId) {
        log.debug("Consultando assinatura ativa do usuário: {}", usuarioId);

        String cacheKey = "assinatura:usuario:ativa:" + usuarioId;

        // Tenta buscar do cache
        return cachePort.get(cacheKey, Assinatura.class)
            .orElseGet(() -> {
                // Se não estiver no cache, busca do banco
                Assinatura assinatura = assinaturaRepository.buscarAssinaturaAtivaDoUsuario(usuarioId)
                    .orElseThrow(() -> new AssinaturaNotFoundException(
                        "Usuário não possui assinatura ativa"
                    ));

                // Armazena no cache
                cachePort.put(cacheKey, assinatura, Duration.ofMinutes(30));

                return assinatura;
            });
    }
}
