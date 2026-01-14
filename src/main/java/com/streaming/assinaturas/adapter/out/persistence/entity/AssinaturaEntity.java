package com.streaming.assinaturas.adapter.out.persistence.entity;

import com.streaming.assinaturas.domain.model.StatusAssinatura;
import com.streaming.assinaturas.domain.model.TipoPlano;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Entity
@Table(name = "assinaturas", indexes = {
    @Index(name = "idx_assinatura_usuario", columnList = "usuario_id"),
    @Index(name = "idx_assinatura_status", columnList = "status"),
    @Index(name = "idx_assinatura_data_expiracao", columnList = "data_expiracao")
})
@Data
@NoArgsConstructor
@AllArgsConstructor
public class AssinaturaEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(name = "usuario_id", nullable = false)
    private UUID usuarioId;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private TipoPlano plano;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private StatusAssinatura status;

    @Column(name = "data_inicio", nullable = false)
    private LocalDate dataInicio;

    @Column(name = "data_expiracao", nullable = false)
    private LocalDate dataExpiracao;

    @Column(name = "data_cancelamento")
    private LocalDate dataCancelamento;

    @Column(name = "tentativas_renovacao_falhadas", nullable = false)
    private Integer tentativasRenovacaoFalhadas;

    @Column(name = "ultimo_pagamento_id")
    private UUID ultimoPagamentoId;

    @ElementCollection(fetch = FetchType.LAZY)
    @CollectionTable(name = "assinatura_historico_pagamentos",
        joinColumns = @JoinColumn(name = "assinatura_id"))
    @Column(name = "pagamento_id")
    private List<UUID> historicoPagamentos = new ArrayList<>();

    @Column(name = "data_criacao", nullable = false, updatable = false)
    private LocalDateTime dataCriacao;

    @Column(name = "data_atualizacao", nullable = false)
    private LocalDateTime dataAtualizacao;

    @PrePersist
    protected void onCreate() {
        if (dataCriacao == null) {
            dataCriacao = LocalDateTime.now();
        }
        dataAtualizacao = LocalDateTime.now();
    }

    @PreUpdate
    protected void onUpdate() {
        dataAtualizacao = LocalDateTime.now();
    }
}
