package com.streaming.assinaturas.domain.exception;

/**
 * Exceção base para erros de regras de negócio do domínio.
 */
public class DomainException extends RuntimeException {

    public DomainException(String message) {
        super(message);
    }

    public DomainException(String message, Throwable cause) {
        super(message, cause);
    }
}
