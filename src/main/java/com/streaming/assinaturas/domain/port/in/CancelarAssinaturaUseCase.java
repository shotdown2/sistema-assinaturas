package com.streaming.assinaturas.domain.port.in;

import com.streaming.assinaturas.domain.model.Assinatura;

import java.util.UUID;

/**
 * Use Case para cancelar uma assinatura.
 */
public interface CancelarAssinaturaUseCase {

    /**
     * Cancela uma assinatura.
     * A assinatura continua ativa até a data de expiração.
     *
     * @param comando Dados para cancelamento
     * @return Assinatura cancelada
     */
    Assinatura executar(CancelarAssinaturaCommand comando);

    /**
     * Command para cancelar assinatura.
     */
    record CancelarAssinaturaCommand(
        UUID assinaturaId,
        UUID usuarioId
    ) {}
}
