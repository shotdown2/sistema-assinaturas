package com.streaming.assinaturas.adapter.in.web.dto;

import com.streaming.assinaturas.domain.model.TipoPlano;
import jakarta.validation.constraints.NotNull;

import java.util.UUID;

public record CriarAssinaturaRequest(
    @NotNull(message = "ID do usuário é obrigatório")
    UUID usuarioId,

    @NotNull(message = "Plano é obrigatório")
    TipoPlano plano
) {}
