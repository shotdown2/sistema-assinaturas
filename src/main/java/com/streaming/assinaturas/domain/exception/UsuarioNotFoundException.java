package com.streaming.assinaturas.domain.exception;

import java.util.UUID;

/**
 * Exceção lançada quando um usuário não é encontrado.
 */
public class UsuarioNotFoundException extends DomainException {

    public UsuarioNotFoundException(UUID id) {
        super(String.format("Usuário com ID %s não encontrado", id));
    }

    public UsuarioNotFoundException(String message) {
        super(message);
    }
}
