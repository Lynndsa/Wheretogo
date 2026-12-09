package com.example.wheretogobackend.exception;

import lombok.Getter;

import java.io.Serial;

//Собственное исключение для обработки ошибок регистрации\входа
@Getter
public class RegistrationException extends RuntimeException {

    @Serial
    private static final long serialVersionUID = 1L;

    private final String code;

    public RegistrationException(String code, String message) {
        super(message);
        this.code = code;
    }
}
