package com.streaming.assinaturas.domain.model;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

import java.math.BigDecimal;

/**
 * Value Object representando os tipos de plano disponíveis.
 * Imutável e com comportamento encapsulado.
 */
@Getter
@RequiredArgsConstructor
public enum TipoPlano {
    BASICO("Básico", new BigDecimal("19.90"), 1, "Acesso individual com qualidade SD"),
    PREMIUM("Premium", new BigDecimal("39.90"), 2, "Acesso para 2 dispositivos com qualidade HD"),
    FAMILIA("Família", new BigDecimal("59.90"), 4, "Acesso para 4 dispositivos com qualidade 4K");

    private final String nome;
    private final BigDecimal valor;
    private final int numeroDispositivos;
    private final String descricao;

    /**
     * Calcula o valor proporcional baseado em dias utilizados.
     * Útil para cancelamentos ou mudanças de plano.
     */
    public BigDecimal calcularValorProporcional(int diasUtilizados, int totalDiasMes) {
        if (diasUtilizados <= 0 || totalDiasMes <= 0) {
            return BigDecimal.ZERO;
        }

        BigDecimal valorDiario = valor.divide(
            new BigDecimal(totalDiasMes),
            4,
            BigDecimal.ROUND_HALF_UP
        );

        return valorDiario.multiply(new BigDecimal(diasUtilizados))
            .setScale(2, BigDecimal.ROUND_HALF_UP);
    }

    /**
     * Verifica se o plano atual é superior ao plano comparado.
     * Usado para regras de upgrade/downgrade.
     */
    public boolean isSuperior(TipoPlano outro) {
        return this.valor.compareTo(outro.valor) > 0;
    }
}