package com.streaming.assinaturas.domain.model;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

/**
 * Value Object representando os possíveis status de um pagamento.
 */
@Getter
@RequiredArgsConstructor
public enum StatusPagamento {
    PENDENTE("Pendente", "Pagamento aguardando processamento"),
    PROCESSANDO("Processando", "Pagamento em processamento"),
    APROVADO("Aprovado", "Pagamento aprovado com sucesso"),
    FALHOU("Falhou", "Pagamento falhou"),
    CANCELADO("Cancelado", "Pagamento cancelado"),
    ESTORNADO("Estornado", "Pagamento estornado");

    private final String nome;
    private final String descricao;

    /**
     * Verifica se o pagamento foi bem-sucedido.
     */
    public boolean isSucesso() {
        return this == APROVADO;
    }

    /**
     * Verifica se o pagamento falhou e pode ser retentado.
     */
    public boolean podeRetentar() {
        return this == FALHOU;
    }

    /**
     * Verifica se o pagamento está em um estado final.
     */
    public boolean isFinal() {
        return this == APROVADO || this == CANCELADO || this == ESTORNADO;
    }
}
