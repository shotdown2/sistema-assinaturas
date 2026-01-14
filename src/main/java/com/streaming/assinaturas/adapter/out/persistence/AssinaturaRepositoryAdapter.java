package com.streaming.assinaturas.adapter.out.persistence;

import com.streaming.assinaturas.adapter.out.persistence.mapper.AssinaturaMapper;
import com.streaming.assinaturas.adapter.out.persistence.repository.AssinaturaJpaRepository;
import com.streaming.assinaturas.domain.model.Assinatura;
import com.streaming.assinaturas.domain.model.StatusAssinatura;
import com.streaming.assinaturas.domain.port.out.AssinaturaRepositoryPort;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Slf4j
@Component
@RequiredArgsConstructor
public class AssinaturaRepositoryAdapter implements AssinaturaRepositoryPort {

    private final AssinaturaJpaRepository repository;
    private final AssinaturaMapper mapper;

    @Override
    public Assinatura salvar(Assinatura assinatura) {
        log.debug("Salvando assinatura: {}", assinatura.getId());
        var entity = mapper.toEntity(assinatura);
        var saved = repository.save(entity);
        return mapper.toDomain(saved);
    }

    @Override
    public Optional<Assinatura> buscarPorId(UUID id) {
        return repository.findById(id).map(mapper::toDomain);
    }

    @Override
    public Optional<Assinatura> buscarAssinaturaAtivaDoUsuario(UUID usuarioId) {
        return repository.findAssinaturaAtivaByUsuarioId(usuarioId).map(mapper::toDomain);
    }

    @Override
    public List<Assinatura> buscarPorUsuarioId(UUID usuarioId) {
        return repository.findByUsuarioId(usuarioId).stream()
            .map(mapper::toDomain)
            .toList();
    }

    @Override
    public List<Assinatura> buscarAssinaturasParaRenovar(LocalDate data) {
        return repository.findAssinaturasParaRenovar(data).stream()
            .map(mapper::toDomain)
            .toList();
    }

    @Override
    public List<Assinatura> buscarPorStatus(StatusAssinatura status) {
        return repository.findByStatus(status).stream()
            .map(mapper::toDomain)
            .toList();
    }

    @Override
    public boolean existeAssinaturaAtivaParaUsuario(UUID usuarioId) {
        return repository.existeAssinaturaAtivaByUsuarioId(usuarioId);
    }

    @Override
    public void deletar(UUID id) {
        repository.deleteById(id);
    }

    @Override
    public long contarAssinaturasAtivas() {
        return repository.countAssinaturasAtivas();
    }
}
