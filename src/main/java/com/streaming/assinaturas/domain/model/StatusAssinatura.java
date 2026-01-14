package com.streaming.assinaturas.domain.model;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

/**
 * Value Object representando os possíveis status de uma assinatura.
 */
@Getter
@RequiredArgsConstructor
public enum StatusAssinatura {
    ATIVA("Ativa", "Assinatura ativa e em uso"),
    CANCELADA("Cancelada", "Assinatura cancelada pelo usuário"),
    SUSPENSA("Suspensa", "Assinatura suspensa por falta de pagamento"),
    EXPIRADA("Expirada", "Assinatura expirou e não foi renovada"),
    PENDENTE("Pendente", "Assinatura aguardando primeiro pagamento");

    private final String nome;
    private final String descricao;

    /**
     * Verifica se a assinatura está em um estado que permite uso do serviço.
     */
    public boolean permiteUsoServico() {
        return this == ATIVA || this == CANCELADA; // Cancelada permite uso até expiração
    }

    /**
     * Verifica se a assinatura pode ser renovada.
     */
    public boolean permiteRenovacao() {
        return this == ATIVA || this == SUSPENSA;
    }

    /**
     * Verifica se a assinatura pode ser cancelada.
     */
    public boolean permiteCancelamento() {
        return this == ATIVA || this == PENDENTE;
    }
}
