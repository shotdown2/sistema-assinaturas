package com.streaming.assinaturas.domain.event;

import lombok.Getter;

import java.util.UUID;

/**
 * Evento disparado quando uma assinatura é suspensa por falta de pagamento.
 */
@Getter
public class AssinaturaSuspensaEvent extends DomainEvent {

    private final UUID assinaturaId;
    private final UUID usuarioId;
    private final int tentativasFalhadas;
    private final String motivo;

    public AssinaturaSuspensaEvent(
        UUID assinaturaId,
        UUID usuarioId,
        int tentativasFalhadas,
        String motivo
    ) {
        super("AssinaturaSuspensa");
        this.assinaturaId = assinaturaId;
        this.usuarioId = usuarioId;
        this.tentativasFalhadas = tentativasFalhadas;
        this.motivo = motivo;
    }

    @Override
    public UUID getAggregateId() {
        return assinaturaId;
    }
}
