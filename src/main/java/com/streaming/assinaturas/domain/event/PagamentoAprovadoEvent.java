package com.streaming.assinaturas.domain.event;

import lombok.Getter;

import java.math.BigDecimal;
import java.util.UUID;

/**
 * Evento disparado quando um pagamento é aprovado.
 */
@Getter
public class PagamentoAprovadoEvent extends DomainEvent {

    private final UUID pagamentoId;
    private final UUID assinaturaId;
    private final UUID usuarioId;
    private final BigDecimal valor;
    private final String transacaoExternaId;

    public PagamentoAprovadoEvent(
        UUID pagamentoId,
        UUID assinaturaId,
        UUID usuarioId,
        BigDecimal valor,
        String transacaoExternaId
    ) {
        super("PagamentoAprovado");
        this.pagamentoId = pagamentoId;
        this.assinaturaId = assinaturaId;
        this.usuarioId = usuarioId;
        this.valor = valor;
        this.transacaoExternaId = transacaoExternaId;
    }

    @Override
    public UUID getAggregateId() {
        return pagamentoId;
    }
}
