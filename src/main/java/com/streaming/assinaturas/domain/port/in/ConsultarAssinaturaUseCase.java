package com.streaming.assinaturas.domain.port.in;

import com.streaming.assinaturas.domain.model.Assinatura;

import java.util.UUID;

/**
 * Use Case para consultar assinatura.
 */
public interface ConsultarAssinaturaUseCase {

    /**
     * Busca uma assinatura por ID.
     */
    Assinatura buscarPorId(UUID assinaturaId);

    /**
     * Busca a assinatura ativa de um usuário.
     */
    Assinatura buscarAssinaturaAtivaDoUsuario(UUID usuarioId);
}
