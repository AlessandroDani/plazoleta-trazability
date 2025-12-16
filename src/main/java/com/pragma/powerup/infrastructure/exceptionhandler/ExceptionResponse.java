package com.pragma.powerup.infrastructure.exceptionhandler;

import lombok.Getter;

@Getter
public enum ExceptionResponse {

    TRACEABILITY_NOT_FOUND("No se encontró ninguna traza para el pedido con ese ID");

    private final String message;

    ExceptionResponse(String message) {
        this.message = message;
    }

}