package com.pragma.powerup.domain.usecase;

import com.pragma.powerup.domain.api.ITraceabilityServicePort;
import com.pragma.powerup.domain.model.EmployeePerformance;
import com.pragma.powerup.domain.model.OrderEfficiency;
import com.pragma.powerup.domain.model.Traceability;
import com.pragma.powerup.domain.spi.ITraceabilityPersistencePort;

import java.util.List;

public class TraceabilityUseCase implements ITraceabilityServicePort {
    private final ITraceabilityPersistencePort traceabilityPersistencePort;

    public TraceabilityUseCase(ITraceabilityPersistencePort traceabilityPersistencePort) {
        this.traceabilityPersistencePort = traceabilityPersistencePort;
    }

    @Override
    public void save(Traceability traceability) {
        traceabilityPersistencePort.save(traceability);
    }

    @Override
    public List<Traceability> getTraceability(Long orderId) {
        return traceabilityPersistencePort.getTraceability(orderId);
    }

    @Override
    public List<EmployeePerformance> getEmployeesRanking() {
        return traceabilityPersistencePort.getEmployeesRanking();
    }

    @Override
    public List<OrderEfficiency> getOrdersEfficiency() {
        return traceabilityPersistencePort.getOrdersEfficiency();
    }
}
