package com.streaming.assinaturas.domain.exception;

import java.util.UUID;

/**
 * Exceção lançada quando uma assinatura não é encontrada.
 */
public class AssinaturaNotFoundException extends DomainException {

    public AssinaturaNotFoundException(UUID id) {
        super(String.format("Assinatura com ID %s não encontrada", id));
    }

    public AssinaturaNotFoundException(String message) {
        super(message);
    }
}
