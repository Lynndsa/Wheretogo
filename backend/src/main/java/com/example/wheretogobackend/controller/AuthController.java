package com.example.wheretogobackend.controller;

import com.example.wheretogobackend.dto.LoginRequest;
import com.example.wheretogobackend.dto.LoginResponse;
import com.example.wheretogobackend.dto.RegisterRequest;
import com.example.wheretogobackend.exception.RegistrationException;
import com.example.wheretogobackend.mysql.entity.UserEntity;
import com.example.wheretogobackend.service.JwtService;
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

    private final JwtService jwtService;

    // Метод для авторизации пользователя в системе
    @PostMapping("/login")
    public ResponseEntity<LoginResponse> login(

            // Получаем данные авторизации из тела HTTP-запроса @Valid запускает проверку данных по ограничениям DTO
            @Valid @RequestBody LoginRequest request
    ) {

        // Вызываем сервис авторизации и передаем логин и пароль пользователя. Если данные неверные, сервис обрабатывает ошибку авторизации
        UserEntity user = userService.authenticate(
                request.getLogin(),
                request.getPassword()
        );

        String token = jwtService.generateToken(
                user.getIdUser()
        );

        return ResponseEntity.ok(
                new LoginResponse(
                        user.getIdUser(),
                        user.getLogin(),
                        token
                )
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
        // 201 и и id и логин
        String token = jwtService.generateToken(
                user.getIdUser()
        );

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(new LoginResponse(
                        user.getIdUser(),
                        user.getLogin(),
                        token
                ));
    }
}