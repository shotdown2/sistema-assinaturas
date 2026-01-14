package com.streaming.assinaturas.domain.port.out;

import com.streaming.assinaturas.domain.model.Pagamento;
import com.streaming.assinaturas.domain.model.StatusPagamento;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Port de saída para persistência de pagamentos.
 */
public interface PagamentoRepositoryPort {

    /**
     * Salva um pagamento no repositório.
     */
    Pagamento salvar(Pagamento pagamento);

    /**
     * Busca um pagamento por ID.
     */
    Optional<Pagamento> buscarPorId(UUID id);

    /**
     * Busca todos os pagamentos de uma assinatura.
     */
    List<Pagamento> buscarPorAssinaturaId(UUID assinaturaId);

    /**
     * Busca um pagamento por chave de idempotência.
     */
    Optional<Pagamento> buscarPorIdempotencyKey(String idempotencyKey);

    /**
     * Busca pagamentos por status.
     */
    List<Pagamento> buscarPorStatus(StatusPagamento status);

    /**
     * Busca o último pagamento de uma assinatura.
     */
    Optional<Pagamento> buscarUltimoPagamentoDaAssinatura(UUID assinaturaId);

    /**
     * Conta o número de tentativas de pagamento para uma assinatura.
     */
    int contarTentativasPagamentoDaAssinatura(UUID assinaturaId);
}
