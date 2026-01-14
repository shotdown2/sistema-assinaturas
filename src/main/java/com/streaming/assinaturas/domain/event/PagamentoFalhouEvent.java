package com.streaming.assinaturas.domain.event;

import lombok.Getter;

import java.math.BigDecimal;
import java.util.UUID;

/**
 * Evento disparado quando um pagamento falha.
 */
@Getter
public class PagamentoFalhouEvent extends DomainEvent {

    private final UUID pagamentoId;
    private final UUID assinaturaId;
    private final UUID usuarioId;
    private final BigDecimal valor;
    private final int numeroTentativa;
    private final String motivo;

    public PagamentoFalhouEvent(
        UUID pagamentoId,
        UUID assinaturaId,
        UUID usuarioId,
        BigDecimal valor,
        int numeroTentativa,
        String motivo
    ) {
        super("PagamentoFalhou");
        this.pagamentoId = pagamentoId;
        this.assinaturaId = assinaturaId;
        this.usuarioId = usuarioId;
        this.valor = valor;
        this.numeroTentativa = numeroTentativa;
        this.motivo = motivo;
    }

    @Override
    public UUID getAggregateId() {
        return pagamentoId;
    }
}
