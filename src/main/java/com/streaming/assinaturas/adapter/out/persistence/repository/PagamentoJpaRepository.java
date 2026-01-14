package com.streaming.assinaturas.adapter.out.persistence.repository;

import com.streaming.assinaturas.adapter.out.persistence.entity.PagamentoEntity;
import com.streaming.assinaturas.domain.model.StatusPagamento;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface PagamentoJpaRepository extends JpaRepository<PagamentoEntity, UUID> {

    List<PagamentoEntity> findByAssinaturaId(UUID assinaturaId);

    Optional<PagamentoEntity> findByIdempotencyKey(String idempotencyKey);

    List<PagamentoEntity> findByStatus(StatusPagamento status);

    @Query("SELECT p FROM PagamentoEntity p WHERE p.assinaturaId = :assinaturaId ORDER BY p.dataCriacao DESC LIMIT 1")
    Optional<PagamentoEntity> findUltimoPagamentoDaAssinatura(@Param("assinaturaId") UUID assinaturaId);

    @Query("SELECT COUNT(p) FROM PagamentoEntity p WHERE p.assinaturaId = :assinaturaId")
    int countByAssinaturaId(@Param("assinaturaId") UUID assinaturaId);
}
