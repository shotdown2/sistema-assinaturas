package com.streaming.assinaturas.domain.model;

import com.streaming.assinaturas.domain.exception.DomainException;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.UUID;

/**
 * Agregado Raiz - Assinatura
 * Representa uma assinatura de um usuário a um plano do serviço de streaming.
 * Contém toda a lógica de negócio relacionada ao ciclo de vida da assinatura.
 */
@Getter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Assinatura {

    private static final int MAX_TENTATIVAS_PAGAMENTO = 3;

    private UUID id;
    private UUID usuarioId;
    private TipoPlano plano;
    private StatusAssinatura status;
    private LocalDate dataInicio;
    private LocalDate dataExpiracao;
    private LocalDate dataCancelamento;
    private int tentativasRenovacaoFalhadas;
    private UUID ultimoPagamentoId;
    private List<UUID> historicoPagamentos;
    private LocalDateTime dataCriacao;
    private LocalDateTime dataAtualizacao;

    /**
     * Factory method para criar uma nova assinatura.
     */
    public static Assinatura criar(UUID usuarioId, TipoPlano plano) {
        if (usuarioId == null) {
            throw new DomainException("ID do usuário é obrigatório");
        }
        if (plano == null) {
            throw new DomainException("Plano é obrigatório");
        }

        LocalDate hoje = LocalDate.now();
        LocalDate dataExpiracao = hoje.plusMonths(1);
        LocalDateTime agora = LocalDateTime.now();

        return new Assinatura(
            UUID.randomUUID(),
            usuarioId,
            plano,
            StatusAssinatura.PENDENTE, // Inicia como pendente até o primeiro pagamento
            hoje,
            dataExpiracao,
            null,
            0,
            null,
            new ArrayList<>(),
            agora,
            agora
        );
    }

    /**
     * Ativa a assinatura após o primeiro pagamento bem-sucedido.
     */
    public void ativar(UUID pagamentoId) {
        if (status != StatusAssinatura.PENDENTE) {
            throw new DomainException("Apenas assinaturas pendentes podem ser ativadas");
        }

        if (pagamentoId == null) {
            throw new DomainException("ID do pagamento é obrigatório");
        }

        this.status = StatusAssinatura.ATIVA;
        this.ultimoPagamentoId = pagamentoId;
        this.historicoPagamentos.add(pagamentoId);
        this.tentativasRenovacaoFalhadas = 0;
        this.dataAtualizacao = LocalDateTime.now();
    }

    /**
     * Renova a assinatura após pagamento bem-sucedido.
     */
    public void renovar(UUID pagamentoId) {
        if (!status.permiteRenovacao()) {
            throw new DomainException(
                String.format("Assinatura com status %s não pode ser renovada", status)
            );
        }

        if (pagamentoId == null) {
            throw new DomainException("ID do pagamento é obrigatório");
        }

        // Se estava suspensa, reativa
        if (status == StatusAssinatura.SUSPENSA) {
            this.status = StatusAssinatura.ATIVA;
        }

        this.dataExpiracao = LocalDate.now().plusMonths(1);
        this.ultimoPagamentoId = pagamentoId;
        this.historicoPagamentos.add(pagamentoId);
        this.tentativasRenovacaoFalhadas = 0;
        this.dataAtualizacao = LocalDateTime.now();
    }

    /**
     * Registra uma tentativa de renovação que falhou.
     */
    public void registrarTentativaRenovacaoFalhada() {
        if (status != StatusAssinatura.ATIVA && status != StatusAssinatura.SUSPENSA) {
            throw new DomainException("Apenas assinaturas ativas ou suspensas podem ter tentativas de renovação");
        }

        this.tentativasRenovacaoFalhadas++;
        this.dataAtualizacao = LocalDateTime.now();

        // Suspende após atingir o máximo de tentativas
        if (this.tentativasRenovacaoFalhadas >= MAX_TENTATIVAS_PAGAMENTO) {
            this.suspender();
        }
    }

    /**
     * Suspende a assinatura por falta de pagamento.
     */
    public void suspender() {
        if (status != StatusAssinatura.ATIVA && status != StatusAssinatura.SUSPENSA) {
            throw new DomainException("Apenas assinaturas ativas podem ser suspensas");
        }

        this.status = StatusAssinatura.SUSPENSA;
        this.dataAtualizacao = LocalDateTime.now();
    }

    /**
     * Cancela a assinatura a pedido do usuário.
     * A assinatura continua ativa até a data de expiração.
     */
    public void cancelar() {
        if (!status.permiteCancelamento()) {
            throw new DomainException(
                String.format("Assinatura com status %s não pode ser cancelada", status)
            );
        }

        this.status = StatusAssinatura.CANCELADA;
        this.dataCancelamento = LocalDate.now();
        this.dataAtualizacao = LocalDateTime.now();
    }

    /**
     * Marca a assinatura como expirada.
     */
    public void expirar() {
        if (status == StatusAssinatura.EXPIRADA) {
            throw new DomainException("Assinatura já está expirada");
        }

        this.status = StatusAssinatura.EXPIRADA;
        this.dataAtualizacao = LocalDateTime.now();
    }

    /**
     * Altera o plano da assinatura (upgrade ou downgrade).
     */
    public void alterarPlano(TipoPlano novoPlano) {
        if (novoPlano == null) {
            throw new DomainException("Novo plano é obrigatório");
        }

        if (this.plano == novoPlano) {
            throw new DomainException("Novo plano é igual ao plano atual");
        }

        if (!status.permiteUsoServico()) {
            throw new DomainException(
                String.format("Assinatura com status %s não pode alterar o plano", status)
            );
        }

        this.plano = novoPlano;
        this.dataAtualizacao = LocalDateTime.now();
    }

    /**
     * Verifica se a assinatura está expirada baseada na data atual.
     */
    public boolean isExpirada() {
        return LocalDate.now().isAfter(dataExpiracao);
    }

    /**
     * Verifica se a assinatura precisa ser renovada.
     */
    public boolean precisaRenovar() {
        return (status == StatusAssinatura.ATIVA || status == StatusAssinatura.SUSPENSA)
            && LocalDate.now().isEqual(dataExpiracao);
    }

    /**
     * Verifica se o usuário pode usar o serviço.
     */
    public boolean permiteUsoServico() {
        return status.permiteUsoServico() && !isExpirada();
    }

    /**
     * Obtém o número de dias restantes até a expiração.
     */
    public long getDiasRestantes() {
        return java.time.temporal.ChronoUnit.DAYS.between(LocalDate.now(), dataExpiracao);
    }

    /**
     * Retorna uma cópia imutável do histórico de pagamentos.
     */
    public List<UUID> getHistoricoPagamentos() {
        return Collections.unmodifiableList(historicoPagamentos);
    }

    /**
     * Verifica se a assinatura pode processar um novo pagamento.
     */
    public boolean podeProcessarPagamento() {
        return tentativasRenovacaoFalhadas < MAX_TENTATIVAS_PAGAMENTO;
    }

    /**
     * Obtém o número da próxima tentativa de pagamento.
     */
    public int getProximoNumeroTentativa() {
        return tentativasRenovacaoFalhadas + 1;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Assinatura)) return false;
        Assinatura that = (Assinatura) o;
        return id != null && id.equals(that.id);
    }

    @Override
    public int hashCode() {
        return getClass().hashCode();
    }

    @Override
    public String toString() {
        return String.format(
            "Assinatura{id=%s, usuarioId=%s, plano=%s, status=%s, dataExpiracao=%s}",
            id, usuarioId, plano, status, dataExpiracao
        );
    }
}
