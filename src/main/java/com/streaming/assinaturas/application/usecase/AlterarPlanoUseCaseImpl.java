package com.streaming.assinaturas.application.usecase;

import com.streaming.assinaturas.domain.exception.AssinaturaNotFoundException;
import com.streaming.assinaturas.domain.exception.DomainException;
import com.streaming.assinaturas.domain.model.Assinatura;
import com.streaming.assinaturas.domain.port.in.AlterarPlanoUseCase;
import com.streaming.assinaturas.domain.port.out.AssinaturaRepositoryPort;
import com.streaming.assinaturas.domain.port.out.CachePort;
import com.streaming.assinaturas.domain.port.out.EventPublisherPort;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Implementação do use case para alterar plano da assinatura.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class AlterarPlanoUseCaseImpl implements AlterarPlanoUseCase {

    private final AssinaturaRepositoryPort assinaturaRepository;
    private final EventPublisherPort eventPublisher;
    private final CachePort cachePort;

    @Override
    @Transactional
    public Assinatura executar(AlterarPlanoCommand comando) {
        log.info("Alterando plano da assinatura {} para {}",
            comando.assinaturaId(), comando.novoPlano());

        // Busca a assinatura
        Assinatura assinatura = assinaturaRepository.buscarPorId(comando.assinaturaId())
            .orElseThrow(() -> new AssinaturaNotFoundException(comando.assinaturaId()));

        // Valida se a assinatura pertence ao usuário
        if (!assinatura.getUsuarioId().equals(comando.usuarioId())) {
            throw new DomainException("Assinatura não pertence ao usuário informado");
        }

        // Altera o plano
        assinatura.alterarPlano(comando.novoPlano());

        // Salva a assinatura
        Assinatura assinaturaAtualizada = assinaturaRepository.salvar(assinatura);

        // Limpa o cache
        cachePort.evictByPrefix("assinatura:" + assinatura.getId());
        cachePort.evictByPrefix("usuario:" + assinatura.getUsuarioId());

        log.info("Plano alterado com sucesso para {}", comando.novoPlano());

        return assinaturaAtualizada;
    }
}
