package com.streaming.assinaturas.domain.port.in;

import com.streaming.assinaturas.domain.model.Assinatura;

import java.util.UUID;

/**
 * Use Case para renovar uma assinatura.
 */
public interface RenovarAssinaturaUseCase {

    /**
     * Renova uma assinatura processando o pagamento.
     *
     * @param comando Dados para renovação
     * @return Assinatura renovada
     */
    Assinatura executar(RenovarAssinaturaCommand comando);

    /**
     * Command para renovar assinatura.
     */
    record RenovarAssinaturaCommand(
        UUID assinaturaId
    ) {}
}
