package com.streaming.assinaturas.domain.event;

import com.streaming.assinaturas.domain.model.TipoPlano;
import lombok.Getter;

import java.time.LocalDate;
import java.util.UUID;

/**
 * Evento disparado quando uma nova assinatura é criada.
 */
@Getter
public class AssinaturaCriadaEvent extends DomainEvent {

    private final UUID assinaturaId;
    private final UUID usuarioId;
    private final TipoPlano plano;
    private final LocalDate dataInicio;
    private final LocalDate dataExpiracao;

    public AssinaturaCriadaEvent(
        UUID assinaturaId,
        UUID usuarioId,
        TipoPlano plano,
        LocalDate dataInicio,
        LocalDate dataExpiracao
    ) {
        super("AssinaturaCriada");
        this.assinaturaId = assinaturaId;
        this.usuarioId = usuarioId;
        this.plano = plano;
        this.dataInicio = dataInicio;
        this.dataExpiracao = dataExpiracao;
    }

    @Override
    public UUID getAggregateId() {
        return assinaturaId;
    }
}
