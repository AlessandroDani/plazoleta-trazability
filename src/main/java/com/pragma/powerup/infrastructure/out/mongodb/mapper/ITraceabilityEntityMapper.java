package com.pragma.powerup.infrastructure.out.mongodb.mapper;


import com.pragma.powerup.domain.model.Traceability;
import com.pragma.powerup.infrastructure.out.mongodb.entity.TraceabilityEntity;
import org.mapstruct.Mapper;
import org.mapstruct.ReportingPolicy;

import java.util.List;

@Mapper(componentModel = "spring",
        unmappedTargetPolicy = ReportingPolicy.IGNORE,
        unmappedSourcePolicy = ReportingPolicy.IGNORE)
public interface ITraceabilityEntityMapper {
    Traceability toModel(TraceabilityEntity traceabilityEntity);

    TraceabilityEntity toEntity(Traceability traceability);

    List<Traceability> toTraceabilityList(List<TraceabilityEntity> traceabilityEntities);
}
