package com.streaming.assinaturas.adapter.in.web.dto;

import com.streaming.assinaturas.domain.model.StatusAssinatura;
import com.streaming.assinaturas.domain.model.TipoPlano;

import java.time.LocalDate;
import java.util.UUID;

public record AssinaturaResponse(
    UUID id,
    UUID usuarioId,
    TipoPlano plano,
    StatusAssinatura status,
    LocalDate dataInicio,
    LocalDate dataExpiracao,
    LocalDate dataCancelamento,
    long diasRestantes
) {}
