package com.streaming.assinaturas.domain.event;

import lombok.Getter;

import java.time.LocalDate;
import java.util.UUID;

/**
 * Evento disparado quando uma assinatura é cancelada pelo usuário.
 */
@Getter
public class AssinaturaCanceladaEvent extends DomainEvent {

    private final UUID assinaturaId;
    private final UUID usuarioId;
    private final LocalDate dataCancelamento;
    private final LocalDate dataExpiracao; // Usuário pode usar até esta data

    public AssinaturaCanceladaEvent(
        UUID assinaturaId,
        UUID usuarioId,
        LocalDate dataCancelamento,
        LocalDate dataExpiracao
    ) {
        super("AssinaturaCancelada");
        this.assinaturaId = assinaturaId;
        this.usuarioId = usuarioId;
        this.dataCancelamento = dataCancelamento;
        this.dataExpiracao = dataExpiracao;
    }

    @Override
    public UUID getAggregateId() {
        return assinaturaId;
    }
}
