package com.pragma.powerup.infrastructure.exceptionhandler;

import com.pragma.powerup.domain.exception.ClientIsNotOrderOwnerException;
import com.pragma.powerup.domain.exception.TraceAuthorMismatchException;
import com.pragma.powerup.domain.exception.TraceabilityNotFoundException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;

import java.time.LocalDateTime;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;


@ControllerAdvice
public class ControllerAdvisor {

    private static final String MESSAGE = "message";

    @ExceptionHandler(TraceabilityNotFoundException.class)
    public ResponseEntity<Map<String, String>> handleTraceabilityNotFoundException(TraceabilityNotFoundException ignoredTraceabilityNotFoundException) {
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Collections.singletonMap(MESSAGE, ExceptionResponse.TRACEABILITY_NOT_FOUND.getMessage()));
    }

    @ExceptionHandler(ClientIsNotOrderOwnerException.class)
    public ResponseEntity<Map<String, String>> handleClientIsNotOrderOwnerException(ClientIsNotOrderOwnerException ignoredClientIsNotOrderOwnerException) {
        return ResponseEntity.status(HttpStatus.FORBIDDEN).body(Collections.singletonMap(MESSAGE, ExceptionResponse.CLIENT_IS_NOT_ORDER_OWNER.getMessage()));
    }

    @ExceptionHandler(TraceAuthorMismatchException.class)
    public ResponseEntity<Map<String, String>> handleTraceAuthorMismatchException(TraceAuthorMismatchException ignoredTraceAuthorMismatchException) {
        return ResponseEntity.status(HttpStatus.FORBIDDEN).body(Collections.singletonMap(MESSAGE, ExceptionResponse.TRACE_AUTHOR_MISMATCH.getMessage()));
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<Object> handleValidationExceptions(MethodArgumentNotValidException ex) {
        Map<String, Object> errors = new HashMap<>();

        ex.getBindingResult().getAllErrors().forEach(error -> {
            String fieldName = ((FieldError) error).getField();
            String errorMessage = error.getDefaultMessage();
            errors.put(fieldName, errorMessage);
        });

        errors.put("timestamp", LocalDateTime.now());
        errors.put("status", HttpStatus.BAD_REQUEST.value());

        return new ResponseEntity<>(errors, HttpStatus.BAD_REQUEST);
    }

}