package com.pragma.powerup.domain.exception;

public enum ErrorMessage {
    TRACEABILITY_NOT_FOUND("No se encontró ninguna traza para el pedido con id %s."),
    CLIENT_IS_NOT_ORDER_OWNER("No puedes consultar la trazabilidad de un pedido que no es tuyo."),
    TRACE_AUTHOR_MISMATCH("Los datos de la traza no corresponden al usuario autenticado."),
    INVALID_FIELDS("Uno o más campos no son válidos.");

    private final String template;

    ErrorMessage(String template) {
        this.template = template;
    }

    public String format(Object... args) {
        return String.format(template, args);
    }
}
