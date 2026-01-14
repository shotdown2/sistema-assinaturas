package com.streaming.assinaturas.adapter.out.persistence;

import com.streaming.assinaturas.adapter.out.persistence.mapper.UsuarioMapper;
import com.streaming.assinaturas.adapter.out.persistence.repository.UsuarioJpaRepository;
import com.streaming.assinaturas.domain.model.Usuario;
import com.streaming.assinaturas.domain.port.out.UsuarioRepositoryPort;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Slf4j
@Component
@RequiredArgsConstructor
public class UsuarioRepositoryAdapter implements UsuarioRepositoryPort {

    private final UsuarioJpaRepository repository;
    private final UsuarioMapper mapper;

    @Override
    public Usuario salvar(Usuario usuario) {
        log.debug("Salvando usuário: {}", usuario.getId());
        var entity = mapper.toEntity(usuario);
        var saved = repository.save(entity);
        return mapper.toDomain(saved);
    }

    @Override
    public Optional<Usuario> buscarPorId(UUID id) {
        return repository.findById(id).map(mapper::toDomain);
    }

    @Override
    public Optional<Usuario> buscarPorEmail(String email) {
        return repository.findByEmail(email).map(mapper::toDomain);
    }

    @Override
    public Optional<Usuario> buscarPorCpf(String cpf) {
        return repository.findByCpf(cpf).map(mapper::toDomain);
    }

    @Override
    public List<Usuario> buscarUsuariosAtivos() {
        return repository.findAllAtivos().stream()
            .map(mapper::toDomain)
            .toList();
    }

    @Override
    public boolean existePorEmail(String email) {
        return repository.existsByEmail(email);
    }

    @Override
    public boolean existePorCpf(String cpf) {
        return repository.existsByCpf(cpf);
    }

    @Override
    public void deletar(UUID id) {
        repository.deleteById(id);
    }
}
