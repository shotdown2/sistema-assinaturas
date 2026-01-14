package com.streaming.assinaturas.adapter.in.web.controller;

import com.streaming.assinaturas.adapter.in.web.dto.CriarUsuarioRequest;
import com.streaming.assinaturas.domain.model.Usuario;
import com.streaming.assinaturas.domain.port.in.CriarUsuarioUseCase;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@Slf4j
@RestController
@RequestMapping("/api/v1/usuarios")
@RequiredArgsConstructor
@Tag(name = "Usuários", description = "Gerenciamento de usuários")
public class UsuarioController {

    private final CriarUsuarioUseCase criarUsuarioUseCase;

    @PostMapping
    @Operation(summary = "Criar novo usuário")
    public ResponseEntity<Usuario> criar(@Valid @RequestBody CriarUsuarioRequest request) {
        log.info("Criando usuário: {}", request.email());

        var command = new CriarUsuarioUseCase.CriarUsuarioCommand(
            request.nome(),
            request.email(),
            request.cpf()
        );

        Usuario usuario = criarUsuarioUseCase.executar(command);

        return ResponseEntity.status(HttpStatus.CREATED).body(usuario);
    }
}
