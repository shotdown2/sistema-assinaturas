package com.streaming.assinaturas.adapter.in.web.controller;

import com.streaming.assinaturas.adapter.in.web.dto.AssinaturaResponse;
import com.streaming.assinaturas.adapter.in.web.dto.CriarAssinaturaRequest;
import com.streaming.assinaturas.domain.model.Assinatura;
import com.streaming.assinaturas.domain.model.TipoPlano;
import com.streaming.assinaturas.domain.port.in.*;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@Slf4j
@RestController
@RequestMapping("/api/v1/assinaturas")
@RequiredArgsConstructor
@Tag(name = "Assinaturas", description = "Gerenciamento de assinaturas")
public class AssinaturaController {

    private final CriarAssinaturaUseCase criarAssinaturaUseCase;
    private final CancelarAssinaturaUseCase cancelarAssinaturaUseCase;
    private final ConsultarAssinaturaUseCase consultarAssinaturaUseCase;
    private final AlterarPlanoUseCase alterarPlanoUseCase;
    private final RenovarAssinaturaUseCase renovarAssinaturaUseCase;

    @PostMapping
    @Operation(summary = "Criar nova assinatura")
    public ResponseEntity<AssinaturaResponse> criar(@Valid @RequestBody CriarAssinaturaRequest request) {
        log.info("Criando assinatura para usuário: {}", request.usuarioId());

        var command = new CriarAssinaturaUseCase.CriarAssinaturaCommand(
            request.usuarioId(),
            request.plano()
        );

        Assinatura assinatura = criarAssinaturaUseCase.executar(command);

        return ResponseEntity.status(HttpStatus.CREATED).body(toResponse(assinatura));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Buscar assinatura por ID")
    public ResponseEntity<AssinaturaResponse> buscarPorId(@PathVariable UUID id) {
        log.info("Buscando assinatura: {}", id);

        Assinatura assinatura = consultarAssinaturaUseCase.buscarPorId(id);

        return ResponseEntity.ok(toResponse(assinatura));
    }

    @GetMapping("/usuario/{usuarioId}")
    @Operation(summary = "Buscar assinatura ativa do usuário")
    public ResponseEntity<AssinaturaResponse> buscarAssinaturaAtiva(@PathVariable UUID usuarioId) {
        log.info("Buscando assinatura ativa do usuário: {}", usuarioId);

        Assinatura assinatura = consultarAssinaturaUseCase.buscarAssinaturaAtivaDoUsuario(usuarioId);

        return ResponseEntity.ok(toResponse(assinatura));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Cancelar assinatura")
    public ResponseEntity<AssinaturaResponse> cancelar(
        @PathVariable UUID id,
        @RequestParam UUID usuarioId
    ) {
        log.info("Cancelando assinatura: {}", id);

        var command = new CancelarAssinaturaUseCase.CancelarAssinaturaCommand(id, usuarioId);

        Assinatura assinatura = cancelarAssinaturaUseCase.executar(command);

        return ResponseEntity.ok(toResponse(assinatura));
    }

    @PutMapping("/{id}/plano")
    @Operation(summary = "Alterar plano da assinatura")
    public ResponseEntity<AssinaturaResponse> alterarPlano(
        @PathVariable UUID id,
        @RequestParam UUID usuarioId,
        @RequestParam TipoPlano novoPlano
    ) {
        log.info("Alterando plano da assinatura {} para {}", id, novoPlano);

        var command = new AlterarPlanoUseCase.AlterarPlanoCommand(id, usuarioId, novoPlano);

        Assinatura assinatura = alterarPlanoUseCase.executar(command);

        return ResponseEntity.ok(toResponse(assinatura));
    }

    @PostMapping("/{id}/renovar")
    @Operation(summary = "Renovar assinatura manualmente")
    public ResponseEntity<AssinaturaResponse> renovar(@PathVariable UUID id) {
        log.info("Renovando assinatura: {}", id);

        var command = new RenovarAssinaturaUseCase.RenovarAssinaturaCommand(id);

        Assinatura assinatura = renovarAssinaturaUseCase.executar(command);

        return ResponseEntity.ok(toResponse(assinatura));
    }

    private AssinaturaResponse toResponse(Assinatura assinatura) {
        return new AssinaturaResponse(
            assinatura.getId(),
            assinatura.getUsuarioId(),
            assinatura.getPlano(),
            assinatura.getStatus(),
            assinatura.getDataInicio(),
            assinatura.getDataExpiracao(),
            assinatura.getDataCancelamento(),
            assinatura.getDiasRestantes()
        );
    }
}
