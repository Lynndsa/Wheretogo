package com.example.wheretogobackend.controller;

import com.example.wheretogobackend.dto.LoginRequest;
import com.example.wheretogobackend.dto.LoginResponse;
import com.example.wheretogobackend.dto.RefreshTokenRequest;
import com.example.wheretogobackend.dto.RegisterRequest;
import com.example.wheretogobackend.exception.RegistrationException;
import com.example.wheretogobackend.mysql.entity.UserEntity;
import com.example.wheretogobackend.service.JwtService;
import com.example.wheretogobackend.service.RefreshTokenService;
import com.example.wheretogobackend.service.RegisterService;
import com.example.wheretogobackend.service.UserService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;


@RestController

// Устанавливаем общий адрес для всех методов контроллера
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {

    // Сервис для выполнения авторизации и получения данных пользователя
    private final UserService userService;

    // Сервис для регистрации новых пользователей
    private final RegisterService registerService;

    private final RefreshTokenService refreshTokenService;

    // Метод для авторизации пользователя в системе
    @PostMapping("/login")
    public ResponseEntity<LoginResponse> login(
            @Valid @RequestBody LoginRequest request
    ) {

        UserEntity user = userService.authenticate(
                request.getLogin(),
                request.getPassword()
        );

        return ResponseEntity.ok(
                refreshTokenService.createSession(user)
        );
    }

    // Метод для регистрации нового пользователя
    @PostMapping("/register")
    public ResponseEntity<LoginResponse> register(

            // Получаем регистрационные данные из тела HTTP-запроса @Valid запускает проверку полей по заданным ограничениям
            @Valid @RequestBody RegisterRequest request,

            // Содержит результаты проверки данных
            BindingResult bindingResult
    ) {

        // Проверяем, возникли ли ошибки при проверке регистрационных данных
        if (bindingResult.hasErrors()) {

            // Получаем сообщение первой обнаруженной ошибки валидации
            String message = bindingResult.getFieldErrors()
                    .getFirst()
                    .getDefaultMessage();

            // Выбрасываем собственное исключение регистрации
            throw new RegistrationException(
                    "VALIDATION_ERROR",
                    message
            );
        }

        // Если данные прошли проверку, вызываем сервис регистрации
        // Сервис выполняет создание нового пользователя и сохранение в базе данных
        UserEntity user = registerService.register(request);

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(refreshTokenService.createSession(user));
    }
    // Обновление токенов пользователя
    @PostMapping("/refresh")
    public ResponseEntity<LoginResponse> refresh(
            @Valid @RequestBody RefreshTokenRequest request
    ) {

        return refreshTokenService
                .refresh(request.refreshToken())
                .map(ResponseEntity::ok)
                .orElseGet(() ->
                        ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                                .build()
                );
    }
    // Завершение текущей пользовательской сессии
    @PostMapping("/logout")
    public ResponseEntity<Void> logout(
            @Valid @RequestBody RefreshTokenRequest request
    ) {

        refreshTokenService.logout(request.refreshToken());

        return ResponseEntity.noContent().build();
    }
}