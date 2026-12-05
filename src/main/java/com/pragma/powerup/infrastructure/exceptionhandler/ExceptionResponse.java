package com.pragma.powerup.infrastructure.exceptionhandler;

import lombok.Getter;

@Getter
public enum ExceptionResponse {

    TRACEABILITY_NOT_FOUND("No se encontró ninguna traza para el pedido con ese ID"),
    CLIENT_IS_NOT_ORDER_OWNER("No puedes consultar la trazabilidad de un pedido que no es tuyo"),
    TRACE_AUTHOR_MISMATCH("Los datos de la traza no corresponden al usuario autenticado");

    private final String message;

    ExceptionResponse(String message) {
        this.message = message;
    }

}