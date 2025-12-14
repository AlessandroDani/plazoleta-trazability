package com.pragma.powerup.infrastructure.input.rest;

import com.pragma.powerup.application.dto.request.TrazabilidadRequestDto;
import com.pragma.powerup.application.handler.ITrazabilidadHandler;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.validation.Valid;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/trazabilidad")
public class TrazabilidadRestController {

    private final ITrazabilidadHandler  trazabilidadHandler;

    @PostMapping
    public ResponseEntity<Void>  save(@Valid @RequestBody TrazabilidadRequestDto  trazabilidadRequestDto) {
        trazabilidadHandler.save(trazabilidadRequestDto);
        return ResponseEntity.ok().build();
    }
}
