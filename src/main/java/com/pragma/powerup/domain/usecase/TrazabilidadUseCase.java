package com.pragma.powerup.domain.usecase;

import com.pragma.powerup.domain.api.ITrazabilidadServicePort;
import com.pragma.powerup.domain.model.Trazabilidad;
import com.pragma.powerup.domain.spi.ITrazabilidadPersistencePort;

public class TrazabilidadUseCase implements ITrazabilidadServicePort {
    private final ITrazabilidadPersistencePort  trazabilidadPersistencePort;

    public TrazabilidadUseCase(ITrazabilidadPersistencePort trazabilidadPersistencePort) {
        this.trazabilidadPersistencePort = trazabilidadPersistencePort;
    }

    @Override
    public void save(Trazabilidad trazabilidad) {
        trazabilidadPersistencePort.save(trazabilidad);
    }
}
