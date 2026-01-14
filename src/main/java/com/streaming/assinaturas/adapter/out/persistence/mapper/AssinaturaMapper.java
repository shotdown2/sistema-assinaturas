package com.streaming.assinaturas.adapter.out.persistence.mapper;

import com.streaming.assinaturas.adapter.out.persistence.entity.AssinaturaEntity;
import com.streaming.assinaturas.domain.model.Assinatura;
import org.mapstruct.Builder;
import org.mapstruct.Mapper;
import org.mapstruct.ReportingPolicy;

@Mapper(
    componentModel = "spring",
    unmappedTargetPolicy = ReportingPolicy.IGNORE,
    builder = @Builder(disableBuilder = false)
)
public interface AssinaturaMapper {

    AssinaturaEntity toEntity(Assinatura assinatura);

    Assinatura toDomain(AssinaturaEntity entity);
}
