package com.pragma.powerup.infrastructure.out.mongodb.mapper;


import com.pragma.powerup.domain.model.Trazabilidad;
import com.pragma.powerup.infrastructure.out.mongodb.entity.TrazabilidadEntity;
import org.mapstruct.Mapper;
import org.mapstruct.ReportingPolicy;

@Mapper(componentModel = "spring",
        unmappedTargetPolicy = ReportingPolicy.IGNORE,
        unmappedSourcePolicy = ReportingPolicy.IGNORE)
public interface ITrazabilidadEntityMapper {
    Trazabilidad toModel(TrazabilidadEntity trazabilidadEntity);

    TrazabilidadEntity toEntity(Trazabilidad trazabilidad);

}
