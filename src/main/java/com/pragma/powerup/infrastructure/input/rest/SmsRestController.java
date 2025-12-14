package com.pragma.powerup.infrastructure.input.rest;

import com.pragma.powerup.application.dto.request.SmsRequestDto;
import com.pragma.powerup.application.handler.ISmsHandler;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/sms")
public class SmsRestController {

    private final ISmsHandler smsHandler;


    @Operation(summary = "Envía un mensaje SMS para notificar al cliente",
            description = "Este endpoint es invocado por un Empleado para notificar al cliente que su pedido está 'Listo' o 'Preparandose'. Requiere autorización JWT con el rol ROLE_EMPLEADO.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Mensaje procesado para envío exitosamente."),
            @ApiResponse(responseCode = "401", description = "No autorizado (Token JWT faltante o inválido)."),
            @ApiResponse(responseCode = "403", description = "Acceso denegado (El usuario no tiene el rol ROLE_EMPLEADO)."),
            @ApiResponse(responseCode = "500", description = "Error interno del servidor o fallo de la pasarela de Twilio."),
    })
    @PostMapping("/send")
    public ResponseEntity<Void> sendSms(@RequestBody SmsRequestDto smsRequest) {
        smsHandler.sendSms(smsRequest);
        return ResponseEntity.ok().build();
    }


}
