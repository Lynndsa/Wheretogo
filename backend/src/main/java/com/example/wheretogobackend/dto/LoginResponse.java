package com.example.wheretogobackend.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
// DTO-класс для передачи данных пользователя в ответе сервера после авторизации и регистрации

@Data
@AllArgsConstructor
public class LoginResponse {
    // ID пользователя
    private Long idUser;
    // Логин пользователя
    private String login;
}