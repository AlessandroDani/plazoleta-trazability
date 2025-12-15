package com.pragma.powerup.infrastructure.out.mongodb.repository;

import com.pragma.powerup.application.dto.response.EmployeePerformanceResponseDto;
import com.pragma.powerup.application.dto.response.OrderEfficiencyResponseDto;

import java.util.List;

public interface ITraceabilityCustomRepository {
    List<OrderEfficiencyResponseDto> getOrdersEfficiency();
    List<EmployeePerformanceResponseDto> getEmployeesRanking();
}
