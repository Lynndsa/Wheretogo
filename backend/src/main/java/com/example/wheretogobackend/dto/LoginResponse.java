package com.example.wheretogobackend.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.Getter;
// DTO-класс для передачи данных пользователя в ответе сервера после авторизации и регистрации

@Getter
@AllArgsConstructor
public class LoginResponse {

    private Long idUser;

    private String login;

    private String token;

    private String refreshToken;
}