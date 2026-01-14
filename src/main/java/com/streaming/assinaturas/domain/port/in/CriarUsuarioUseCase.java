package com.streaming.assinaturas.domain.port.in;

import com.streaming.assinaturas.domain.model.Usuario;

/**
 * Use Case para criar um novo usuário.
 */
public interface CriarUsuarioUseCase {

    /**
     * Cria um novo usuário.
     *
     * @param comando Dados para criação do usuário
     * @return Usuário criado
     */
    Usuario executar(CriarUsuarioCommand comando);

    /**
     * Command para criar usuário.
     */
    record CriarUsuarioCommand(
        String nome,
        String email,
        String cpf
    ) {}
}
