package com.pragma.powerup.application.handler;

import com.pragma.powerup.application.dto.request.TraceabilityRequestDto;

import java.util.List;

public interface ITraceabilityHandler {
    void save(TraceabilityRequestDto traceabilityRequestDto);
    List<TraceabilityRequestDto> getTraceability(Long id);
}
