package com.pragma.powerup.infrastructure.exceptionhandler;


import com.pragma.powerup.infrastructure.exception.NotificationFailedException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;

import java.util.Collections;
import java.util.Map;

@ControllerAdvice
public class ControllerAdvisor {

    private static final String MESSAGE = "message";

    @ExceptionHandler(NotificationFailedException.class)
    public ResponseEntity<Map<String, String>> handleNotificationFailedException(NotificationFailedException ignoredNotificationFailedException) {
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Collections.singletonMap(MESSAGE, ExceptionResponse.NOTIFICATION_NO_SEND.getMessage()));
    }


}