package com.streaming.assinaturas.adapter.out.persistence.mapper;

import com.streaming.assinaturas.adapter.out.persistence.entity.PagamentoEntity;
import com.streaming.assinaturas.domain.model.Pagamento;
import org.mapstruct.Builder;
import org.mapstruct.Mapper;
import org.mapstruct.ReportingPolicy;

@Mapper(
    componentModel = "spring",
    unmappedTargetPolicy = ReportingPolicy.IGNORE,
    builder = @Builder(disableBuilder = false)
)
public interface PagamentoMapper {

    PagamentoEntity toEntity(Pagamento pagamento);

    Pagamento toDomain(PagamentoEntity entity);
}
