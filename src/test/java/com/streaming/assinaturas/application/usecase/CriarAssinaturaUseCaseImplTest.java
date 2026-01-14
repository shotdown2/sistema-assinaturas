package com.streaming.assinaturas.application.usecase;

import com.streaming.assinaturas.domain.exception.AssinaturaJaExisteException;
import com.streaming.assinaturas.domain.exception.UsuarioNotFoundException;
import com.streaming.assinaturas.domain.model.*;
import com.streaming.assinaturas.domain.port.in.CriarAssinaturaUseCase;
import com.streaming.assinaturas.domain.port.out.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class CriarAssinaturaUseCaseImplTest {

    @Mock
    private AssinaturaRepositoryPort assinaturaRepository;

    @Mock
    private UsuarioRepositoryPort usuarioRepository;

    @Mock
    private PagamentoRepositoryPort pagamentoRepository;

    @Mock
    private PagamentoServicePort pagamentoService;

    @Mock
    private EventPublisherPort eventPublisher;

    @Mock
    private CachePort cachePort;

    @InjectMocks
    private CriarAssinaturaUseCaseImpl useCase;

    private Usuario usuario;
    private UUID usuarioId;

    @BeforeEach
    void setUp() {
        usuarioId = UUID.randomUUID();
        usuario = Usuario.criar("João Silva", "joao@email.com", "123.456.789-00");
    }

    @Test
    @DisplayName("Deve criar assinatura com sucesso")
    void deveCriarAssinaturaComSucesso() {
        // Given
        var command = new CriarAssinaturaUseCase.CriarAssinaturaCommand(
            usuarioId,
            TipoPlano.PREMIUM
        );

        when(usuarioRepository.buscarPorId(usuarioId)).thenReturn(Optional.of(usuario));
        when(assinaturaRepository.existeAssinaturaAtivaParaUsuario(usuarioId)).thenReturn(false);
        when(assinaturaRepository.salvar(any(Assinatura.class))).thenAnswer(i -> i.getArgument(0));
        when(pagamentoRepository.salvar(any(Pagamento.class))).thenAnswer(i -> i.getArgument(0));
        when(pagamentoService.processarPagamento(any(), any(), any(), any())).thenReturn("TXN-123");

        // When
        Assinatura assinatura = useCase.executar(command);

        // Then
        assertThat(assinatura).isNotNull();
        assertThat(assinatura.getPlano()).isEqualTo(TipoPlano.PREMIUM);
        assertThat(assinatura.getStatus()).isEqualTo(StatusAssinatura.ATIVA);

        verify(assinaturaRepository, times(2)).salvar(any(Assinatura.class));
        verify(pagamentoRepository, times(2)).salvar(any(Pagamento.class));
        verify(eventPublisher).publicar(any(), eq("assinatura.criada"));
        verify(cachePort).evict(anyString());
    }

    @Test
    @DisplayName("Deve lançar exceção quando usuário não existe")
    void deveLancarExcecaoQuandoUsuarioNaoExiste() {
        // Given
        var command = new CriarAssinaturaUseCase.CriarAssinaturaCommand(
            usuarioId,
            TipoPlano.BASICO
        );

        when(usuarioRepository.buscarPorId(usuarioId)).thenReturn(Optional.empty());

        // When / Then
        assertThatThrownBy(() -> useCase.executar(command))
            .isInstanceOf(UsuarioNotFoundException.class);

        verify(assinaturaRepository, never()).salvar(any());
    }

    @Test
    @DisplayName("Deve lançar exceção quando usuário já possui assinatura ativa")
    void deveLancarExcecaoQuandoUsuarioJaPossuiAssinatura() {
        // Given
        var command = new CriarAssinaturaUseCase.CriarAssinaturaCommand(
            usuarioId,
            TipoPlano.FAMILIA
        );

        when(usuarioRepository.buscarPorId(usuarioId)).thenReturn(Optional.of(usuario));
        when(assinaturaRepository.existeAssinaturaAtivaParaUsuario(usuarioId)).thenReturn(true);

        // When / Then
        assertThatThrownBy(() -> useCase.executar(command))
            .isInstanceOf(AssinaturaJaExisteException.class);

        verify(assinaturaRepository, never()).salvar(any());
    }
}
