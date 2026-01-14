package com.streaming.assinaturas.domain.port.in;

import com.streaming.assinaturas.domain.model.Assinatura;
import com.streaming.assinaturas.domain.model.TipoPlano;

import java.util.UUID;

/**
 * Use Case para criar uma nova assinatura.
 */
public interface CriarAssinaturaUseCase {

    /**
     * Cria uma nova assinatura para um usuário.
     *
     * @param comando Dados para criação da assinatura
     * @return Assinatura criada
     */
    Assinatura executar(CriarAssinaturaCommand comando);

    /**
     * Command para criar assinatura.
     */
    record CriarAssinaturaCommand(
        UUID usuarioId,
        TipoPlano plano
    ) {}
}
