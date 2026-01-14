package com.streaming.assinaturas.adapter.out.persistence;

import com.streaming.assinaturas.adapter.out.persistence.mapper.PagamentoMapper;
import com.streaming.assinaturas.adapter.out.persistence.repository.PagamentoJpaRepository;
import com.streaming.assinaturas.domain.model.Pagamento;
import com.streaming.assinaturas.domain.model.StatusPagamento;
import com.streaming.assinaturas.domain.port.out.PagamentoRepositoryPort;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Slf4j
@Component
@RequiredArgsConstructor
public class PagamentoRepositoryAdapter implements PagamentoRepositoryPort {

    private final PagamentoJpaRepository repository;
    private final PagamentoMapper mapper;

    @Override
    public Pagamento salvar(Pagamento pagamento) {
        log.debug("Salvando pagamento: {}", pagamento.getId());
        var entity = mapper.toEntity(pagamento);
        var saved = repository.save(entity);
        return mapper.toDomain(saved);
    }

    @Override
    public Optional<Pagamento> buscarPorId(UUID id) {
        return repository.findById(id).map(mapper::toDomain);
    }

    @Override
    public List<Pagamento> buscarPorAssinaturaId(UUID assinaturaId) {
        return repository.findByAssinaturaId(assinaturaId).stream()
            .map(mapper::toDomain)
            .toList();
    }

    @Override
    public Optional<Pagamento> buscarPorIdempotencyKey(String idempotencyKey) {
        return repository.findByIdempotencyKey(idempotencyKey).map(mapper::toDomain);
    }

    @Override
    public List<Pagamento> buscarPorStatus(StatusPagamento status) {
        return repository.findByStatus(status).stream()
            .map(mapper::toDomain)
            .toList();
    }

    @Override
    public Optional<Pagamento> buscarUltimoPagamentoDaAssinatura(UUID assinaturaId) {
        return repository.findUltimoPagamentoDaAssinatura(assinaturaId).map(mapper::toDomain);
    }

    @Override
    public int contarTentativasPagamentoDaAssinatura(UUID assinaturaId) {
        return repository.countByAssinaturaId(assinaturaId);
    }
}
