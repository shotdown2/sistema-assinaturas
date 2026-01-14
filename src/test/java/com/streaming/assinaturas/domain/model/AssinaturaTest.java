package com.streaming.assinaturas.domain.model;

import com.streaming.assinaturas.domain.exception.DomainException;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.UUID;

import static org.assertj.core.api.Assertions.*;

class AssinaturaTest {

    @Test
    @DisplayName("Deve criar assinatura com sucesso")
    void deveCriarAssinaturaComSucesso() {
        // Given
        UUID usuarioId = UUID.randomUUID();
        TipoPlano plano = TipoPlano.PREMIUM;

        // When
        Assinatura assinatura = Assinatura.criar(usuarioId, plano);

        // Then
        assertThat(assinatura).isNotNull();
        assertThat(assinatura.getId()).isNotNull();
        assertThat(assinatura.getUsuarioId()).isEqualTo(usuarioId);
        assertThat(assinatura.getPlano()).isEqualTo(plano);
        assertThat(assinatura.getStatus()).isEqualTo(StatusAssinatura.PENDENTE);
        assertThat(assinatura.getTentativasRenovacaoFalhadas()).isZero();
    }

    @Test
    @DisplayName("Deve ativar assinatura após primeiro pagamento")
    void deveAtivarAssinatura() {
        // Given
        UUID usuarioId = UUID.randomUUID();
        UUID pagamentoId = UUID.randomUUID();
        Assinatura assinatura = Assinatura.criar(usuarioId, TipoPlano.BASICO);

        // When
        assinatura.ativar(pagamentoId);

        // Then
        assertThat(assinatura.getStatus()).isEqualTo(StatusAssinatura.ATIVA);
        assertThat(assinatura.getUltimoPagamentoId()).isEqualTo(pagamentoId);
        assertThat(assinatura.getHistoricoPagamentos()).containsExactly(pagamentoId);
    }

    @Test
    @DisplayName("Deve lançar exceção ao tentar ativar assinatura já ativa")
    void deveLancarExcecaoAoAtivarAssinaturaJaAtiva() {
        // Given
        UUID usuarioId = UUID.randomUUID();
        UUID pagamentoId = UUID.randomUUID();
        Assinatura assinatura = Assinatura.criar(usuarioId, TipoPlano.BASICO);
        assinatura.ativar(pagamentoId);

        // When / Then
        assertThatThrownBy(() -> assinatura.ativar(UUID.randomUUID()))
            .isInstanceOf(DomainException.class)
            .hasMessageContaining("Apenas assinaturas pendentes podem ser ativadas");
    }

    @Test
    @DisplayName("Deve renovar assinatura com sucesso")
    void deveRenovarAssinatura() {
        // Given
        UUID usuarioId = UUID.randomUUID();
        UUID pagamentoId1 = UUID.randomUUID();
        UUID pagamentoId2 = UUID.randomUUID();
        Assinatura assinatura = Assinatura.criar(usuarioId, TipoPlano.PREMIUM);
        assinatura.ativar(pagamentoId1);

        // When
        assinatura.renovar(pagamentoId2);

        // Then
        assertThat(assinatura.getStatus()).isEqualTo(StatusAssinatura.ATIVA);
        assertThat(assinatura.getUltimoPagamentoId()).isEqualTo(pagamentoId2);
        assertThat(assinatura.getTentativasRenovacaoFalhadas()).isZero();
        assertThat(assinatura.getHistoricoPagamentos()).containsExactly(pagamentoId1, pagamentoId2);
    }

    @Test
    @DisplayName("Deve cancelar assinatura mantendo acesso até expiração")
    void deveCancelarAssinatura() {
        // Given
        UUID usuarioId = UUID.randomUUID();
        UUID pagamentoId = UUID.randomUUID();
        Assinatura assinatura = Assinatura.criar(usuarioId, TipoPlano.FAMILIA);
        assinatura.ativar(pagamentoId);

        // When
        assinatura.cancelar();

        // Then
        assertThat(assinatura.getStatus()).isEqualTo(StatusAssinatura.CANCELADA);
        assertThat(assinatura.getDataCancelamento()).isNotNull();
        assertThat(assinatura.permiteUsoServico()).isTrue(); // Ainda pode usar até expirar
    }

    @Test
    @DisplayName("Deve suspender assinatura após 3 tentativas falhadas")
    void deveSuspenderAssinaturaApos3Tentativas() {
        // Given
        UUID usuarioId = UUID.randomUUID();
        UUID pagamentoId = UUID.randomUUID();
        Assinatura assinatura = Assinatura.criar(usuarioId, TipoPlano.BASICO);
        assinatura.ativar(pagamentoId);

        // When
        assinatura.registrarTentativaRenovacaoFalhada();
        assinatura.registrarTentativaRenovacaoFalhada();
        assinatura.registrarTentativaRenovacaoFalhada();

        // Then
        assertThat(assinatura.getStatus()).isEqualTo(StatusAssinatura.SUSPENSA);
        assertThat(assinatura.getTentativasRenovacaoFalhadas()).isEqualTo(3);
    }

    @Test
    @DisplayName("Deve alterar plano da assinatura")
    void deveAlterarPlano() {
        // Given
        UUID usuarioId = UUID.randomUUID();
        UUID pagamentoId = UUID.randomUUID();
        Assinatura assinatura = Assinatura.criar(usuarioId, TipoPlano.BASICO);
        assinatura.ativar(pagamentoId);

        // When
        assinatura.alterarPlano(TipoPlano.PREMIUM);

        // Then
        assertThat(assinatura.getPlano()).isEqualTo(TipoPlano.PREMIUM);
    }

    @Test
    @DisplayName("Deve calcular dias restantes corretamente")
    void deveCalcularDiasRestantes() {
        // Given
        UUID usuarioId = UUID.randomUUID();
        UUID pagamentoId = UUID.randomUUID();
        Assinatura assinatura = Assinatura.criar(usuarioId, TipoPlano.BASICO);
        assinatura.ativar(pagamentoId);

        // When
        long diasRestantes = assinatura.getDiasRestantes();

        // Then
        assertThat(diasRestantes).isBetween(28L, 31L); // Aproximadamente 1 mês
    }
}
