package com.example.wheretogobackend.exception;

import java.util.Map;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
public class RegistrationExceptionHandler {
    // Android выбирает поле формы по code и показывает текст из message.
    @ExceptionHandler(RegistrationException.class)
    public ResponseEntity<Map<String, String>> handle(RegistrationException ex) {
        String code = ex.getCode();
        String message = ex.getMessage();
        HttpStatus status = switch (code) {
            case "PHONE_ERROR", "LOGIN_ERROR", "EMAIL_ERROR" -> HttpStatus.CONFLICT;
            case "USER_NOT_FOUND", "PROFILE_NOT_FOUND" -> HttpStatus.NOT_FOUND;
            case "LOGIN_NOT_EXIST", "PASSWORD_EXIST" -> HttpStatus.UNAUTHORIZED;
            default -> HttpStatus.BAD_REQUEST;
        };
        return ResponseEntity.status(status).body(Map.of("code", code, "message", message));
    }
}
