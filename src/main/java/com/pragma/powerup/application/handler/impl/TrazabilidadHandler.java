package com.pragma.powerup.application.handler.impl;

import com.pragma.powerup.application.dto.request.TrazabilidadRequestDto;
import com.pragma.powerup.application.handler.ITrazabilidadHandler;
import com.pragma.powerup.application.mapper.ITrazabilidadRequestMapper;
import com.pragma.powerup.domain.api.ITrazabilidadServicePort;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class TrazabilidadHandler implements ITrazabilidadHandler {
    private final ITrazabilidadServicePort  trazabilidadServicePort;
    private final ITrazabilidadRequestMapper trazabilidadRequestMapper;

    @Override
    public void save(TrazabilidadRequestDto trazabilidadRequestDto) {
        trazabilidadServicePort.save(trazabilidadRequestMapper.toTrazabilidad(trazabilidadRequestDto));
    }
}
