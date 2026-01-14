package com.streaming.assinaturas.domain.exception;

import java.util.UUID;

/**
 * Exceção lançada quando se tenta criar uma assinatura para um usuário que já possui uma ativa.
 */
public class AssinaturaJaExisteException extends DomainException {

    public AssinaturaJaExisteException(UUID usuarioId) {
        super(String.format("Usuário %s já possui uma assinatura ativa", usuarioId));
    }

    public AssinaturaJaExisteException(String message) {
        super(message);
    }
}
