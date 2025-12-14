package com.pragma.powerup.domain.spi;

import com.pragma.powerup.domain.model.Traceability;

import java.util.List;

public interface ITraceabilityPersistencePort {
    void save(Traceability traceability);
    List<Traceability> getTraceability(Long orderId);
}
