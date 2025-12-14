package com.pragma.powerup.domain.spi;

import com.pragma.powerup.domain.model.Traceability;

import java.util.Optional;

public interface ITraceabilityPersistencePort {
    Optional<Traceability> findById(Long id);
    Optional<Traceability> findByOrderId(Long orderId);
    void save(Traceability traceability);
}
