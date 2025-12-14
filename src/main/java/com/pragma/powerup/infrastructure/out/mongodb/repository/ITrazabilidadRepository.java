package com.pragma.powerup.infrastructure.out.mongodb.repository;

import com.pragma.powerup.domain.model.Trazabilidad;
import com.pragma.powerup.infrastructure.out.mongodb.entity.TrazabilidadEntity;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.Optional;

public interface ITrazabilidadRepository extends MongoRepository<TrazabilidadEntity, Long> {
    Optional<Trazabilidad> findByOrderId(Long orderId);
}
