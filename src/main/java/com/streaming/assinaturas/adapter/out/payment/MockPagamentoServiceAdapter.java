package com.streaming.assinaturas.adapter.out.payment;

import com.streaming.assinaturas.domain.exception.PagamentoException;
import com.streaming.assinaturas.domain.port.out.PagamentoServicePort;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.Random;
import java.util.UUID;

/**
 * Mock do serviço de pagamento para demonstração.
 * Em produção, substituir por integração real com gateway de pagamento.
 */
@Slf4j
@Component
public class MockPagamentoServiceAdapter implements PagamentoServicePort {

    private final Random random = new Random();

    @Override
    public String processarPagamento(UUID assinaturaId, UUID usuarioId, BigDecimal valor, String idempotencyKey) {
        log.info("Processando pagamento mock: Assinatura={}, Valor={}, IdempotencyKey={}",
            assinaturaId, valor, idempotencyKey);

        // Simula tempo de processamento
        try {
            Thread.sleep(1000 + random.nextInt(1000));
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }

        // Simula 90% de sucesso, 10% de falha
        if (random.nextDouble() < 0.9) {
            String transacaoId = "TXN-" + UUID.randomUUID();
            log.info("Pagamento aprovado: {}", transacaoId);
            return transacaoId;
        } else {
            log.warn("Pagamento falhou (simulação)");
            throw new PagamentoException("Pagamento recusado pelo gateway (mock)");
        }
    }

    @Override
    public String consultarStatusTransacao(String transacaoId) {
        log.info("Consultando status da transação: {}", transacaoId);
        return "APPROVED";
    }

    @Override
    public String estornarPagamento(String transacaoId) {
        log.info("Estornando pagamento: {}", transacaoId);
        return "REFUND-" + UUID.randomUUID();
    }
}
