package com.pragma.powerup.infrastructure.input.rest;

import com.pragma.powerup.application.dto.request.TraceabilityRequestDto;
import com.pragma.powerup.application.dto.response.EmployeePerformanceResponseDto;
import com.pragma.powerup.application.dto.response.OrderEfficiencyResponseDto;
import com.pragma.powerup.application.dto.response.TraceabilityResponseDto;
import com.pragma.powerup.application.handler.ITraceabilityHandler;
import com.pragma.powerup.infrastructure.exceptionhandler.ErrorResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/trazabilidad")
@Tag(name = "Trazabilidad", description = "Endpoints para la gestión, consulta de historial y métricas de pedidos.")
public class TraceabilityRestController {

    private final ITraceabilityHandler traceabilityHandler;

    @Operation(
            summary = "Consultar historial de trazabilidad por Pedido",
            description = "Obtiene la lista cronológica de eventos de estado por los que ha pasado un pedido específico. Solo el cliente dueño del pedido puede consultarla.",
            responses = {
                    @ApiResponse(responseCode = "200", description = "Historial de trazabilidad devuelto exitosamente."),
                    @ApiResponse(responseCode = "401", description = "Token JWT ausente o inválido.", content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
                    @ApiResponse(responseCode = "403", description = "No tienes el rol permitido o el pedido no es tuyo.", content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
                    @ApiResponse(responseCode = "404", description = "Id del pedido no encontrado.", content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
            }
    )
    @GetMapping("/{id}")
    public ResponseEntity<List<TraceabilityResponseDto>> getTraceability(
            @Parameter(description = "ID del pedido a consultar.") @PathVariable Long id) {
        return ResponseEntity.ok(traceabilityHandler.getTraceability(id));
    }

    @Operation(
            summary = "Obtener Métricas de Eficiencia de Pedidos",
            description = "Calcula el tiempo promedio de gestión de pedidos por cada etapa para un restaurante específico.",
            responses = {
                    @ApiResponse(responseCode = "200", description = "Métricas de eficiencia calculadas y devueltas."),
                    @ApiResponse(responseCode = "401", description = "Token JWT ausente o inválido.", content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
                    @ApiResponse(responseCode = "403", description = "No tienes el rol permitido para realizar esta accion.", content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            }
    )
    @GetMapping("/eficiencia/pedidos/{restaurantId}")
    public ResponseEntity<List<OrderEfficiencyResponseDto>> getOrdersEfficiency(
            @Parameter(description = "ID del restaurante para el cálculo de eficiencia.") @PathVariable Long restaurantId) {
        return ResponseEntity.ok(traceabilityHandler.getOrdersEfficiency(restaurantId));
    }

    @Operation(
            summary = "Obtener Ranking de Desempeño de Empleados",
            description = "Calcula el ranking de los empleados de un restaurante en función de los pedidos completados y su eficiencia.",
            responses = {
                    @ApiResponse(responseCode = "200", description = "Ranking de empleados devuelto exitosamente."),
                    @ApiResponse(responseCode = "401", description = "Token JWT ausente o inválido.", content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
                    @ApiResponse(responseCode = "403", description = "No tienes el rol permitido para realizar esta accion.", content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            }
    )
    @GetMapping("/empleados/ranking/{restaurantId}")
    public ResponseEntity<List<EmployeePerformanceResponseDto>> getEmployeesRanking(
            @Parameter(description = "ID del restaurante para el cálculo del ranking.") @PathVariable Long restaurantId) {
        return ResponseEntity.ok(traceabilityHandler.getEmployeesRanking(restaurantId));
    }

    @Operation(
            summary = "Registrar evento de trazabilidad",
            description = "Registra un evento de cambio de estado de un pedido (ej. PENDIENTE -> EN_PREPARACION). El cliente solo registra trazas a su nombre y sin empleado; el empleado, trazas donde él es el empleado.",
            responses = {
                    @ApiResponse(responseCode = "200", description = "Evento de trazabilidad registrado exitosamente."),
                    @ApiResponse(responseCode = "400", description = "Solicitud inválida. El DTO de entrada no cumple con las validaciones requeridas.", content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
                    @ApiResponse(responseCode = "401", description = "Token JWT ausente o inválido.", content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
                    @ApiResponse(responseCode = "403", description = "No tienes el rol permitido o los datos de la traza no corresponden a tu usuario.", content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
            }
    )
    @PostMapping
    public ResponseEntity<Void> save(@Valid @RequestBody TraceabilityRequestDto traceabilityRequestDto) {
        traceabilityHandler.save(traceabilityRequestDto);
        return ResponseEntity.ok().build();
    }
}
