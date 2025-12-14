package com.pragma.powerup.domain.spi;

import com.pragma.powerup.domain.model.Trazabilidad;

import java.util.Optional;

public interface ITrazabilidadPersistencePort {
    Optional<Trazabilidad> findById(Long id);
    Optional<Trazabilidad> findByOrderId(Long orderId);
    void save(Trazabilidad trazabilidad);
}
