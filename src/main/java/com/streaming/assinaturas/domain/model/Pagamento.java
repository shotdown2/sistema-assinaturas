package com.streaming.assinaturas.domain.model;

import com.streaming.assinaturas.domain.exception.DomainException;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

/**
 * Entidade Pagamento - Representa uma tentativa de pagamento de uma assinatura.
 * Parte do agregado Assinatura.
 */
@Getter
@NoArgsConstructor
@AllArgsConstructor
@lombok.Builder
public class Pagamento {

    private UUID id;
    private UUID assinaturaId;
    private BigDecimal valor;
    private StatusPagamento status;
    private int numeroTentativa;
    private String motivoFalha;
    private String idempotencyKey; // Para evitar pagamentos duplicados
    private String transacaoExternaId; // ID do gateway de pagamento
    private LocalDateTime dataProcessamento;
    private LocalDateTime dataCriacao;
    private LocalDateTime dataAtualizacao;

    /**
     * Factory method para criar um novo pagamento.
     */
    public static Pagamento criar(UUID assinaturaId, BigDecimal valor, int numeroTentativa) {
        validarValor(valor);

        if (numeroTentativa < 1) {
            throw new DomainException("Número da tentativa deve ser maior que zero");
        }

        LocalDateTime agora = LocalDateTime.now();
        String idempotencyKey = gerarIdempotencyKey(assinaturaId, numeroTentativa, agora);

        return new Pagamento(
            UUID.randomUUID(),
            assinaturaId,
            valor,
            StatusPagamento.PENDENTE,
            numeroTentativa,
            null,
            idempotencyKey,
            null,
            null,
            agora,
            agora
        );
    }

    /**
     * Marca o pagamento como processando.
     */
    public void marcarComoProcessando() {
        if (status != StatusPagamento.PENDENTE && status != StatusPagamento.FALHOU) {
            throw new DomainException(
                "Apenas pagamentos pendentes ou que falharam podem ser processados"
            );
        }
        this.status = StatusPagamento.PROCESSANDO;
        this.dataAtualizacao = LocalDateTime.now();
    }

    /**
     * Aprova o pagamento.
     */
    public void aprovar(String transacaoExternaId) {
        if (status != StatusPagamento.PROCESSANDO) {
            throw new DomainException("Apenas pagamentos em processamento podem ser aprovados");
        }

        if (transacaoExternaId == null || transacaoExternaId.trim().isEmpty()) {
            throw new DomainException("ID da transação externa é obrigatório");
        }

        this.status = StatusPagamento.APROVADO;
        this.transacaoExternaId = transacaoExternaId;
        this.dataProcessamento = LocalDateTime.now();
        this.dataAtualizacao = LocalDateTime.now();
        this.motivoFalha = null;
    }

    /**
     * Marca o pagamento como falhou.
     */
    public void falhar(String motivo) {
        if (status == StatusPagamento.APROVADO) {
            throw new DomainException("Pagamento já foi aprovado e não pode falhar");
        }

        if (motivo == null || motivo.trim().isEmpty()) {
            throw new DomainException("Motivo da falha é obrigatório");
        }

        this.status = StatusPagamento.FALHOU;
        this.motivoFalha = motivo;
        this.dataAtualizacao = LocalDateTime.now();
    }

    /**
     * Cancela o pagamento.
     */
    public void cancelar(String motivo) {
        if (status.isFinal()) {
            throw new DomainException("Pagamento em estado final não pode ser cancelado");
        }

        this.status = StatusPagamento.CANCELADO;
        this.motivoFalha = motivo;
        this.dataAtualizacao = LocalDateTime.now();
    }

    /**
     * Verifica se o pagamento pode ser retentado.
     */
    public boolean podeRetentar() {
        return status.podeRetentar();
    }

    private static void validarValor(BigDecimal valor) {
        if (valor == null) {
            throw new DomainException("Valor é obrigatório");
        }
        if (valor.compareTo(BigDecimal.ZERO) <= 0) {
            throw new DomainException("Valor deve ser maior que zero");
        }
    }

    /**
     * Gera uma chave de idempotência única para o pagamento.
     */
    private static String gerarIdempotencyKey(
        UUID assinaturaId,
        int numeroTentativa,
        LocalDateTime dataCriacao
    ) {
        return String.format(
            "%s-%d-%d",
            assinaturaId,
            numeroTentativa,
            dataCriacao.toEpochSecond(java.time.ZoneOffset.UTC)
        );
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Pagamento)) return false;
        Pagamento pagamento = (Pagamento) o;
        return id != null && id.equals(pagamento.id);
    }

    @Override
    public int hashCode() {
        return getClass().hashCode();
    }
}
