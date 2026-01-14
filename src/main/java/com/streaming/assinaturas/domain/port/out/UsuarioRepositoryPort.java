package com.streaming.assinaturas.domain.port.out;

import com.streaming.assinaturas.domain.model.Usuario;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Port de saída para persistência de usuários.
 */
public interface UsuarioRepositoryPort {

    /**
     * Salva um usuário no repositório.
     */
    Usuario salvar(Usuario usuario);

    /**
     * Busca um usuário por ID.
     */
    Optional<Usuario> buscarPorId(UUID id);

    /**
     * Busca um usuário por email.
     */
    Optional<Usuario> buscarPorEmail(String email);

    /**
     * Busca um usuário por CPF.
     */
    Optional<Usuario> buscarPorCpf(String cpf);

    /**
     * Busca todos os usuários ativos.
     */
    List<Usuario> buscarUsuariosAtivos();

    /**
     * Verifica se existe um usuário com o email informado.
     */
    boolean existePorEmail(String email);

    /**
     * Verifica se existe um usuário com o CPF informado.
     */
    boolean existePorCpf(String cpf);

    /**
     * Deleta um usuário.
     */
    void deletar(UUID id);
}
