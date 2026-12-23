package com.pragma.powerup.infrastructure.exceptionhandler;

import com.fasterxml.jackson.databind.exc.InvalidFormatException;
import com.pragma.powerup.domain.exception.DomainException;
import com.pragma.powerup.domain.exception.ErrorMessage;
import com.pragma.powerup.domain.exception.ForbiddenException;
import com.pragma.powerup.domain.exception.NotFoundException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.TypeMismatchException;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.lang.Nullable;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.context.request.ServletWebRequest;
import org.springframework.web.context.request.WebRequest;
import org.springframework.web.servlet.mvc.method.annotation.ResponseEntityExceptionHandler;

import javax.servlet.http.HttpServletRequest;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Traduce las excepciones a un {@link ErrorResponse}. El dominio decide el tipo de error y el mensaje;
 * aquí solo se elige el código HTTP según el tipo (ADR 0005).
 * Extiende {@link ResponseEntityExceptionHandler} para que los errores propios de Spring MVC
 * (405, 415, JSON mal formado…) conserven su código y salgan con el mismo formato.
 */
@Slf4j
@RestControllerAdvice
public class ControllerAdvisor extends ResponseEntityExceptionHandler {

    private static final String MALFORMED_REQUEST = "MALFORMED_REQUEST";
    private static final String INTERNAL_ERROR = "INTERNAL_ERROR";
    private static final String INVALID_PARAMETER = "INVALID_PARAMETER";

    @ExceptionHandler(NotFoundException.class)
    public ResponseEntity<ErrorResponse> handleNotFound(NotFoundException ex, HttpServletRequest request) {
        return domainError(HttpStatus.NOT_FOUND, ex, request);
    }

    @ExceptionHandler(ForbiddenException.class)
    public ResponseEntity<ErrorResponse> handleForbidden(ForbiddenException ex, HttpServletRequest request) {
        return domainError(HttpStatus.FORBIDDEN, ex, request);
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ErrorResponse> handleUnexpected(Exception ex, HttpServletRequest request) {
        log.error("Error inesperado en {} {}", request.getMethod(), request.getRequestURI(), ex);
        return respond(ErrorResponse.of(HttpStatus.INTERNAL_SERVER_ERROR, INTERNAL_ERROR,
                "Ocurrió un error inesperado.", request.getRequestURI()));
    }

    @Override
    protected ResponseEntity<Object> handleMethodArgumentNotValid(MethodArgumentNotValidException ex, HttpHeaders headers,
                                                                  HttpStatus status, WebRequest request) {
        Map<String, String> errors = new LinkedHashMap<>();
        for (FieldError fieldError : ex.getBindingResult().getFieldErrors()) {
            errors.putIfAbsent(fieldError.getField(), fieldError.getDefaultMessage());
        }
        ErrorMessage error = ErrorMessage.INVALID_FIELDS;
        ErrorResponse body = ErrorResponse.of(HttpStatus.BAD_REQUEST, error.name(), error.format(), path(request), errors);
        return new ResponseEntity<>(body, headers, HttpStatus.BAD_REQUEST);
    }

    @Override
    protected ResponseEntity<Object> handleHttpMessageNotReadable(HttpMessageNotReadableException ex, HttpHeaders headers,
                                                                  HttpStatus status, WebRequest request) {
        String message = "Error en el formato de la petición JSON. Verifique la sintaxis.";
        if (ex.getCause() instanceof InvalidFormatException) {
            InvalidFormatException cause = (InvalidFormatException) ex.getCause();
            String field = cause.getPath().isEmpty() ? "un campo" : cause.getPath().get(cause.getPath().size() - 1).getFieldName();
            message = String.format("El valor '%s' del campo '%s' no tiene el formato esperado (%s).",
                    cause.getValue(), field, cause.getTargetType().getSimpleName());
        }
        ErrorResponse body = ErrorResponse.of(HttpStatus.BAD_REQUEST, MALFORMED_REQUEST, message, path(request));
        return new ResponseEntity<>(body, headers, HttpStatus.BAD_REQUEST);
    }

    // Valor con tipo incorrecto en la URL, por ejemplo /api/trazabilidad/abc: evita exponer el mensaje técnico de Spring.
    @Override
    protected ResponseEntity<Object> handleTypeMismatch(TypeMismatchException ex, HttpHeaders headers,
                                                        HttpStatus status, WebRequest request) {
        String parameter = ex instanceof MethodArgumentTypeMismatchException
                ? ((MethodArgumentTypeMismatchException) ex).getName() : ex.getPropertyName();
        ErrorResponse body = ErrorResponse.of(HttpStatus.BAD_REQUEST, INVALID_PARAMETER,
                String.format("El valor '%s' no es válido para el parámetro '%s'.", ex.getValue(), parameter),
                path(request));
        return new ResponseEntity<>(body, headers, HttpStatus.BAD_REQUEST);
    }

    @Override
    protected ResponseEntity<Object> handleExceptionInternal(Exception ex, @Nullable Object body, HttpHeaders headers,
                                                             HttpStatus status, WebRequest request) {
        Object errorBody = body != null ? body : ErrorResponse.of(status, status.name(), ex.getMessage(), path(request));
        return super.handleExceptionInternal(ex, errorBody, headers, status, request);
    }

    private ResponseEntity<ErrorResponse> domainError(HttpStatus status, DomainException ex, HttpServletRequest request) {
        return respond(ErrorResponse.of(status, ex.getError().name(), ex.getMessage(), request.getRequestURI()));
    }

    private ResponseEntity<ErrorResponse> respond(ErrorResponse body) {
        return ResponseEntity.status(body.getStatus()).body(body);
    }

    private String path(WebRequest request) {
        return ((ServletWebRequest) request).getRequest().getRequestURI();
    }
}
