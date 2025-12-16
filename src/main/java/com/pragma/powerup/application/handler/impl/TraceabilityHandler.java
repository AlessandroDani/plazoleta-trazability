package com.pragma.powerup.application.handler.impl;

import com.pragma.powerup.application.dto.request.TraceabilityRequestDto;
import com.pragma.powerup.application.dto.response.EmployeePerformanceResponseDto;
import com.pragma.powerup.application.dto.response.OrderEfficiencyResponseDto;
import com.pragma.powerup.application.dto.response.TraceabilityResponseDto;
import com.pragma.powerup.application.handler.ITraceabilityHandler;
import com.pragma.powerup.application.mapper.ITraceabilityRequestMapper;
import com.pragma.powerup.application.mapper.ITraceabilityResponseMapper;
import com.pragma.powerup.domain.api.ITraceabilityServicePort;
import com.pragma.powerup.domain.model.EmployeePerformance;
import com.pragma.powerup.domain.model.OrderEfficiency;
import com.pragma.powerup.domain.model.Traceability;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class TraceabilityHandler implements ITraceabilityHandler {
    private final ITraceabilityServicePort traceabilityServicePort;
    private final ITraceabilityRequestMapper traceabilityRequestMapper;
    private final ITraceabilityResponseMapper traceabilityResponseMapper;

    @Override
    public void save(TraceabilityRequestDto traceabilityRequestDto) {
        traceabilityServicePort.save(traceabilityRequestMapper.toTraceability(traceabilityRequestDto));
    }

    @Override
    public List<TraceabilityResponseDto> getTraceability(Long id) {
        List<Traceability> traceability = traceabilityServicePort.getTraceability(id);
        return traceabilityResponseMapper.toResponseList(traceability);
    }

    @Override
    public List<OrderEfficiencyResponseDto> getOrdersEfficiency(Long restaurantId) {
        List<OrderEfficiency> traceability = traceabilityServicePort.getOrdersEfficiency(restaurantId);
        return traceabilityResponseMapper.toOrderResponseList(traceability);
    }

    @Override
    public List<EmployeePerformanceResponseDto> getEmployeesRanking(Long restaurantId) {
        List<EmployeePerformance> traceability = traceabilityServicePort.getEmployeesRanking(restaurantId);
        return traceabilityResponseMapper.toEmployeeResponseList(traceability);
    }
}
