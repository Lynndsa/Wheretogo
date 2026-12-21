package com.example.wheretogobackend.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Data;

// DTO-класс для получения новых данных профиля пользователя от клиента
@Data
public class ProfileUpdateRequest {

    @NotBlank(message = "Введите логин")
    @Size(min = 3, max = 20, message = "Логин должен содержать от 3 до 20 символов")
    @Pattern(regexp = "^[a-zA-Zа-яА-ЯёЁ]+$",
            message = "Разрешены только русские и английские буквы")
    private String login;

    @NotBlank(message = "Введите имя")
    @Size(min = 3, max = 20, message = "Имя должно содержать от 3 до 20 символов")
    @Pattern(regexp = "^[a-zA-Zа-яА-ЯёЁ]+$",
            message = "Имя может содержать только буквы")
    private String name;

    @Size(max = 50, message = "Фамилия не должна превышать 50 символов")
    private String lastname;

    @Size(max = 50, message = "Отчество не должно превышать 50 символов")
    private String surname;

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
    @Size(max = 150,
            message = "Адрес почты не должен превышать 150 символов")
    private String email;

    public void setLogin(String login) {
        this.login = login == null ? login : login.strip();
    }

    public void setName(String name) {
        this.name = name == null ? name : name.strip();
    }
}
