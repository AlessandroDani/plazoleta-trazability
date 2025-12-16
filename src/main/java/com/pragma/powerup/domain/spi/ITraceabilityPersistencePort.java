package com.pragma.powerup.domain.spi;

import com.pragma.powerup.domain.model.EmployeePerformance;
import com.pragma.powerup.domain.model.OrderEfficiency;
import com.pragma.powerup.domain.model.Traceability;

import java.util.List;

public interface ITraceabilityPersistencePort {
    void save(Traceability traceability);
    List<Traceability> getTraceability(Long orderId);

    List<EmployeePerformance> getEmployeesRanking(Long restaurantId);
    List<OrderEfficiency> getOrdersEfficiency(Long restaurantId);
}
