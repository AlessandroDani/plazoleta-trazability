package com.pragma.powerup.domain.usecase;

import com.pragma.powerup.domain.api.ITraceabilityServicePort;
import com.pragma.powerup.domain.exception.ErrorMessage;
import com.pragma.powerup.domain.exception.ForbiddenException;
import com.pragma.powerup.domain.exception.NotFoundException;
import com.pragma.powerup.domain.model.EmployeePerformance;
import com.pragma.powerup.domain.model.OrderEfficiency;
import com.pragma.powerup.domain.model.Traceability;
import com.pragma.powerup.domain.spi.ITokenPort;
import com.pragma.powerup.domain.spi.ITraceabilityPersistencePort;

import java.util.List;

public class TraceabilityUseCase implements ITraceabilityServicePort {
    private final ITraceabilityPersistencePort traceabilityPersistencePort;
    private final ITokenPort tokenPort;

    public TraceabilityUseCase(ITraceabilityPersistencePort traceabilityPersistencePort, ITokenPort tokenPort) {
        this.traceabilityPersistencePort = traceabilityPersistencePort;
        this.tokenPort = tokenPort;
    }

    @Override
    public void save(Traceability traceability) {
        if (!traceability.isAuthoredBy(tokenPort.getUserId(), tokenPort.getUserRole())) {
            throw new ForbiddenException(ErrorMessage.TRACE_AUTHOR_MISMATCH);
        }
        traceabilityPersistencePort.save(traceability);
    }

    @Override
    public List<Traceability> getTraceability(Long orderId) {
        List<Traceability> traceability = traceabilityPersistencePort.getTraceability(orderId);
        if (traceability.isEmpty()) throw new NotFoundException(ErrorMessage.TRACEABILITY_NOT_FOUND, orderId);
        Long userId = tokenPort.getUserId();
        if (!traceability.stream().allMatch(trace -> trace.belongsToClient(userId))) {
            throw new ForbiddenException(ErrorMessage.CLIENT_IS_NOT_ORDER_OWNER);
        }
        return traceability;
    }

    @Override
    public List<EmployeePerformance> getEmployeesRanking(Long restaurantId) {
        return traceabilityPersistencePort.getEmployeesRanking(restaurantId);
    }

    @Override
    public List<OrderEfficiency> getOrdersEfficiency(Long restaurantId) {
        return traceabilityPersistencePort.getOrdersEfficiency(restaurantId);
    }
}
