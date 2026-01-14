package com.streaming.assinaturas.domain.exception;

/**
 * Exceção lançada quando ocorre um erro no processamento de pagamento.
 */
public class PagamentoException extends DomainException {

    public PagamentoException(String message) {
        super(message);
    }

    public PagamentoException(String message, Throwable cause) {
        super(message, cause);
    }
}
