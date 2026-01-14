package com.streaming.assinaturas.domain.port.out;

import java.math.BigDecimal;
import java.util.UUID;

/**
 * Port de saída para serviço de pagamento externo.
 * Representa a integração com um gateway de pagamento.
 */
public interface PagamentoServicePort {

    /**
     * Processa um pagamento.
     *
     * @param assinaturaId ID da assinatura
     * @param usuarioId ID do usuário
     * @param valor Valor a ser cobrado
     * @param idempotencyKey Chave de idempotência para evitar cobranças duplicadas
     * @return ID da transação no gateway de pagamento
     */
    String processarPagamento(
        UUID assinaturaId,
        UUID usuarioId,
        BigDecimal valor,
        String idempotencyKey
    );

    /**
     * Consulta o status de uma transação.
     *
     * @param transacaoId ID da transação no gateway
     * @return Status da transação
     */
    String consultarStatusTransacao(String transacaoId);

    /**
     * Estorna um pagamento.
     *
     * @param transacaoId ID da transação a ser estornada
     * @return ID do estorno
     */
    String estornarPagamento(String transacaoId);
}
