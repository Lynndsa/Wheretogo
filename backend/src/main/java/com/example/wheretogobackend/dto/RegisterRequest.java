package com.example.wheretogobackend.dto;

import jakarta.validation.constraints.*;
import lombok.Getter;
import lombok.Setter;
// DTO-класс для получения регистрационных данных пользователя от клиента
@Getter
@Setter
public class RegisterRequest {

    @NotBlank(message = "Введите логин")
    @Size(min = 3, max = 20, message = "Логин должен содержать от 3 до 20 символов")
    @Pattern(regexp = "^[a-zA-Zа-яА-ЯёЁ]+$",
            message = "Логин может содержать только русские и английские буквы")
    private String name;

    @NotBlank(message = "Введите номер телефона")
    @Pattern(regexp = "^(?:\\+7|7|8)[0-9]{10}$",
            message = "Введите 11 цифр, например +79001234567")
    private String phonenumber;

    @NotBlank(message = "Введите почту")
    @Email(
            regexp = "^[A-Za-z0-9_+-]+(?:\\.[A-Za-z0-9_+-]+)*@"
                    + "(?:[A-Za-z0-9](?:[A-Za-z0-9-]{0,61}[A-Za-z0-9])?\\.)+"
                    + "[A-Za-z]{2,63}$",
            message = "Введите корректный адрес электронной почты"
    )
    @Size(max = 150, message = "Почта слишком длинная")
    private String email;

    @NotBlank(message = "Введите пароль")
    @Size(min = 6, max = 72, message = "Пароль от 6 до 72 символов")
    private String password;

    @NotBlank(message = "Повторите пароль")
    private String confirmPassword;
}