package com.streaming.assinaturas.adapter.out.persistence.repository;

import com.streaming.assinaturas.adapter.out.persistence.entity.AssinaturaEntity;
import com.streaming.assinaturas.domain.model.StatusAssinatura;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface AssinaturaJpaRepository extends JpaRepository<AssinaturaEntity, UUID> {

    @Query("SELECT a FROM AssinaturaEntity a WHERE a.usuarioId = :usuarioId AND a.status = 'ATIVA'")
    Optional<AssinaturaEntity> findAssinaturaAtivaByUsuarioId(@Param("usuarioId") UUID usuarioId);

    List<AssinaturaEntity> findByUsuarioId(UUID usuarioId);

    List<AssinaturaEntity> findByStatus(StatusAssinatura status);

    @Query("SELECT a FROM AssinaturaEntity a WHERE a.dataExpiracao = :data AND a.status IN ('ATIVA', 'SUSPENSA')")
    List<AssinaturaEntity> findAssinaturasParaRenovar(@Param("data") LocalDate data);

    @Query("SELECT CASE WHEN COUNT(a) > 0 THEN true ELSE false END FROM AssinaturaEntity a WHERE a.usuarioId = :usuarioId AND a.status = 'ATIVA'")
    boolean existeAssinaturaAtivaByUsuarioId(@Param("usuarioId") UUID usuarioId);

    @Query("SELECT COUNT(a) FROM AssinaturaEntity a WHERE a.status = 'ATIVA'")
    long countAssinaturasAtivas();
}
