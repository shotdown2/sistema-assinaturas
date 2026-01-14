package com.streaming.assinaturas.adapter.out.persistence.mapper;

import com.streaming.assinaturas.adapter.out.persistence.entity.UsuarioEntity;
import com.streaming.assinaturas.domain.model.Usuario;
import org.mapstruct.Builder;
import org.mapstruct.Mapper;
import org.mapstruct.ReportingPolicy;

@Mapper(
    componentModel = "spring",
    unmappedTargetPolicy = ReportingPolicy.IGNORE,
    builder = @Builder(disableBuilder = false)
)
public interface UsuarioMapper {

    UsuarioEntity toEntity(Usuario usuario);

    Usuario toDomain(UsuarioEntity entity);
}
