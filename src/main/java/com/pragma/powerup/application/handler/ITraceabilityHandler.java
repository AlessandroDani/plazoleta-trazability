package com.pragma.powerup.application.handler;

import com.pragma.powerup.application.dto.request.TraceabilityRequestDto;
import com.pragma.powerup.application.dto.response.EmployeePerformanceResponseDto;
import com.pragma.powerup.application.dto.response.OrderEfficiencyResponseDto;
import com.pragma.powerup.application.dto.response.TraceabilityResponseDto;

import java.util.List;

public interface ITraceabilityHandler {
    void save(TraceabilityRequestDto traceabilityRequestDto);
    List<TraceabilityResponseDto> getTraceability(Long id);
    List<OrderEfficiencyResponseDto> getOrdersEfficiency(Long restaurantId);
    List<EmployeePerformanceResponseDto> getEmployeesRanking(Long restaurantId);
}
