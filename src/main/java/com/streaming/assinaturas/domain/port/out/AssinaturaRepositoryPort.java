package com.streaming.assinaturas.domain.port.out;

import com.streaming.assinaturas.domain.model.Assinatura;
import com.streaming.assinaturas.domain.model.StatusAssinatura;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Port de saída para persistência de assinaturas.
 * Interface do domínio que será implementada pelo adapter de persistência.
 */
public interface AssinaturaRepositoryPort {

    /**
     * Salva uma assinatura no repositório.
     */
    Assinatura salvar(Assinatura assinatura);

    /**
     * Busca uma assinatura por ID.
     */
    Optional<Assinatura> buscarPorId(UUID id);

    /**
     * Busca a assinatura ativa de um usuário.
     */
    Optional<Assinatura> buscarAssinaturaAtivaDoUsuario(UUID usuarioId);

    /**
     * Busca todas as assinaturas de um usuário.
     */
    List<Assinatura> buscarPorUsuarioId(UUID usuarioId);

    /**
     * Busca assinaturas que precisam ser renovadas (expiram hoje e estão ativas).
     */
    List<Assinatura> buscarAssinaturasParaRenovar(LocalDate data);

    /**
     * Busca assinaturas por status.
     */
    List<Assinatura> buscarPorStatus(StatusAssinatura status);

    /**
     * Verifica se existe uma assinatura ativa para o usuário.
     */
    boolean existeAssinaturaAtivaParaUsuario(UUID usuarioId);

    /**
     * Deleta uma assinatura (usar com cuidado - apenas para testes ou casos específicos).
     */
    void deletar(UUID id);

    /**
     * Conta o número total de assinaturas ativas.
     */
    long contarAssinaturasAtivas();
}
