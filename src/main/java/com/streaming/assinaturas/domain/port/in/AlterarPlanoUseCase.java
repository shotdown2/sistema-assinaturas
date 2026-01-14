package com.streaming.assinaturas.domain.port.in;

import com.streaming.assinaturas.domain.model.Assinatura;
import com.streaming.assinaturas.domain.model.TipoPlano;

import java.util.UUID;

/**
 * Use Case para alterar o plano de uma assinatura (upgrade/downgrade).
 */
public interface AlterarPlanoUseCase {

    /**
     * Altera o plano de uma assinatura.
     *
     * @param comando Dados para alteração
     * @return Assinatura com plano alterado
     */
    Assinatura executar(AlterarPlanoCommand comando);

    /**
     * Command para alterar plano.
     */
    record AlterarPlanoCommand(
        UUID assinaturaId,
        UUID usuarioId,
        TipoPlano novoPlano
    ) {}
}
