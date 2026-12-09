package com.example.wheretogobackend.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Getter;
import lombok.Setter;

// DTO-класс для получения данных пользователя при авторизации
@Setter
@Getter
public class LoginRequest {
    //Логин пользователя
    @NotBlank(message = "Введите имя")
    private String login;
    //Пароль пользователя
    @NotBlank(message = "Введите пароль")
    private String password;

    public LoginRequest(String login, String password) {
        this.login = login;
        this.password = password;
    }

}