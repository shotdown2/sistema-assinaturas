package com.streaming.assinaturas.application.usecase;

import com.streaming.assinaturas.domain.exception.DomainException;
import com.streaming.assinaturas.domain.model.Usuario;
import com.streaming.assinaturas.domain.port.in.CriarUsuarioUseCase;
import com.streaming.assinaturas.domain.port.out.UsuarioRepositoryPort;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Implementação do use case para criar usuário.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class CriarUsuarioUseCaseImpl implements CriarUsuarioUseCase {

    private final UsuarioRepositoryPort usuarioRepository;

    @Override
    @Transactional
    public Usuario executar(CriarUsuarioCommand comando) {
        log.info("Criando usuário com email: {}", comando.email());

        // Valida se já existe usuário com o email
        if (usuarioRepository.existePorEmail(comando.email())) {
            throw new DomainException("Já existe um usuário cadastrado com o email " + comando.email());
        }

        // Valida se já existe usuário com o CPF
        if (usuarioRepository.existePorCpf(comando.cpf())) {
            throw new DomainException("Já existe um usuário cadastrado com o CPF " + comando.cpf());
        }

        // Cria o usuário usando o factory method do domínio
        Usuario usuario = Usuario.criar(
            comando.nome(),
            comando.email(),
            comando.cpf()
        );

        // Persiste o usuário
        Usuario usuarioSalvo = usuarioRepository.salvar(usuario);

        log.info("Usuário criado com sucesso: {}", usuarioSalvo.getId());

        return usuarioSalvo;
    }
}
