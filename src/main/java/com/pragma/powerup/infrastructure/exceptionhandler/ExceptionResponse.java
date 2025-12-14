package com.pragma.powerup.infrastructure.exceptionhandler;

import lombok.Getter;

@Getter
public enum ExceptionResponse {
    NOTIFICATION_NO_SEND("El mensaje no pudo ser enviado");

    private final String message;

    ExceptionResponse(String message) {
        this.message = message;
    }

}