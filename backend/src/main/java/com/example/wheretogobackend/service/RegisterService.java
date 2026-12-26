package com.example.wheretogobackend.service;

import com.example.wheretogobackend.dto.RegisterRequest;
import com.example.wheretogobackend.exception.RegistrationException;
import com.example.wheretogobackend.mysql.entity.UserEntity;
import com.example.wheretogobackend.mysql.entity.UserInfoEntity;
import com.example.wheretogobackend.mysql.repository.UserInfoRepository;
import com.example.wheretogobackend.mysql.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

// Сервисный класс для регистрации новых пользователей
@Service
@RequiredArgsConstructor
public class RegisterService {

    // Репозиторий для работы с основной информацией пользователя
    private final UserRepository userRepository;

    // Репозиторий для работы с дополнительной информацией пользователя
    private final UserInfoRepository userInfoRepository;

    // Компонент для безопасного хеширования паролей
    private final PasswordEncoder passwordEncoder;

    // Регистрация нового пользователя
    @Transactional
    public UserEntity register(RegisterRequest req) {

        // Получение имени пользователя и удаление лишних пробелов по краям
        String name = req.getName().trim();

        // Получение электронной почты и удаление лишних пробелов по краям
        String email = req.getEmail().trim();

        String phone = PhoneNormalizer.normalize(req.getPhonenumber());

        // Проверка совпадения введённого пароля и его подтверждения
        if (!req.getPassword().equals(req.getConfirmPassword())) {
            throw new RegistrationException(
                    "PASSWORD_ERROR",
                    "Пароли не совпадают"
            );
        }

        // Проверка уникальности логина
        // Если пользователь с таким логином уже существует, регистрация прерывается
        if (userRepository.existsByLogin(name)) {
            throw new RegistrationException(
                    "LOGIN_ERROR",
                    "Пользователь с таким именем уже есть"
            );
        }

        // Проверка уникальности номера телефона
        // Номер телефона не должен быть зарегистрирован у другого пользователя
        if (userInfoRepository.existsByPhonenumber(phone)) {
            throw new RegistrationException(
                    "PHONE_ERROR",
                    "Этот номер телефона уже зарегистрирован"
            );
        }

        // Проверка уникальности электронной почты
        if (userInfoRepository.existsByEmail(email)) {
            throw new RegistrationException(
                    "EMAIL_ERROR",
                    "Эта почта уже зарегистрирована"
            );
        }

        // Создание и сохранение основной записи пользователя в таблице users
        UserEntity user = userRepository.save(
                UserEntity.builder()
                        .login(name)
                        // Пароль хешируется перед сохранением в базу данных
                        .password(passwordEncoder.encode(req.getPassword()))
                        .build()
        );

        // Создание объекта с дополнительной информацией пользователя
        UserInfoEntity info = new UserInfoEntity();

        // Установка связи с основной записью пользователя
        info.setUser(user);
        // Заполнение имени пользователя
        info.setName(name);

        // Заполнение номера телефона
        info.setPhonenumber(phone);

        // Заполнение электронной почты
        info.setEmail(email);
        userInfoRepository.save(info);
        return user;
    }
}