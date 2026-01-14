package com.streaming.assinaturas.domain.event;

import com.streaming.assinaturas.domain.model.TipoPlano;
import lombok.Getter;

import java.time.LocalDate;
import java.util.UUID;

/**
 * Evento disparado quando uma assinatura é renovada com sucesso.
 */
@Getter
public class AssinaturaRenovadaEvent extends DomainEvent {

    private final UUID assinaturaId;
    private final UUID usuarioId;
    private final TipoPlano plano;
    private final LocalDate novaDataExpiracao;
    private final UUID pagamentoId;

    public AssinaturaRenovadaEvent(
        UUID assinaturaId,
        UUID usuarioId,
        TipoPlano plano,
        LocalDate novaDataExpiracao,
        UUID pagamentoId
    ) {
        super("AssinaturaRenovada");
        this.assinaturaId = assinaturaId;
        this.usuarioId = usuarioId;
        this.plano = plano;
        this.novaDataExpiracao = novaDataExpiracao;
        this.pagamentoId = pagamentoId;
    }

    @Override
    public UUID getAggregateId() {
        return assinaturaId;
    }
}
