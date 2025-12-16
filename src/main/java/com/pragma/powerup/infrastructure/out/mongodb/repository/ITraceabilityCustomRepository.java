package com.pragma.powerup.infrastructure.out.mongodb.repository;

import com.pragma.powerup.domain.model.EmployeePerformance;
import com.pragma.powerup.domain.model.OrderEfficiency;

import java.util.List;

public interface ITraceabilityCustomRepository {
    List<OrderEfficiency> getOrdersEfficiency(Long restaurantId);
    List<EmployeePerformance> getEmployeesRanking(Long restaurantId);
}
