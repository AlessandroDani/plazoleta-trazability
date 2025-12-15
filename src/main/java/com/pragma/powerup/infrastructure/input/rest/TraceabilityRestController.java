package com.pragma.powerup.infrastructure.input.rest;

import com.pragma.powerup.application.dto.request.TraceabilityRequestDto;
import com.pragma.powerup.application.dto.response.EmployeePerformanceResponseDto;
import com.pragma.powerup.application.dto.response.OrderEfficiencyResponseDto;
import com.pragma.powerup.application.dto.response.TraceabilityResponseDto;
import com.pragma.powerup.application.handler.ITraceabilityHandler;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/trazabilidad")
public class TraceabilityRestController {

    private final ITraceabilityHandler traceabilityHandler;

    @PostMapping
    public ResponseEntity<Void>  save(@Valid @RequestBody TraceabilityRequestDto traceabilityRequestDto) {
        traceabilityHandler.save(traceabilityRequestDto);
        return ResponseEntity.ok().build();
    }

    @GetMapping("/{id}")
    public ResponseEntity<List<TraceabilityResponseDto>> getTraceability(@PathVariable Long id) {
        return  ResponseEntity.ok(traceabilityHandler.getTraceability(id));
    }

    @GetMapping("/efficiency/orders")
    public ResponseEntity<List<OrderEfficiencyResponseDto>> getOrdersEfficiency() {
        return ResponseEntity.ok(traceabilityHandler.getOrdersEfficiency());
    }

    @GetMapping("/efficiency/ranking")
    public ResponseEntity<List<EmployeePerformanceResponseDto>> getEmployeesRanking() {
        return ResponseEntity.ok(traceabilityHandler.getEmployeesRanking());
    }
}
