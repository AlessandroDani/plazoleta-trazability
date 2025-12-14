package com.pragma.powerup.infrastructure.out.mongodb.repository;

import com.pragma.powerup.domain.model.Traceability;
import com.pragma.powerup.infrastructure.out.mongodb.entity.TraceabilityEntity;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.Optional;

public interface ITraceabilityRepository extends MongoRepository<TraceabilityEntity, Long> {
    Optional<Traceability> findByOrderId(Long orderId);
}
