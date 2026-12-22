package com.example.wheretogobackend.service;

import com.example.wheretogobackend.exception.RegistrationException;
import com.example.wheretogobackend.mysql.entity.UserEntity;
import com.example.wheretogobackend.mysql.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

// Сервисный класс для получения данных пользователя и проверки учётных данных при авторизации
@Service
@RequiredArgsConstructor
public class UserService {

    // Репозиторий для поиска пользователей в базе данных
    private final UserRepository userRepository;

    // Компонент для проверки пароля с сохранённым хешем
    private final PasswordEncoder passwordEncoder;

    // Единая ошибка авторизации для неверного логина или пароля
    private RegistrationException invalidCredentials() {
        return new RegistrationException(
                "INVALID_CREDENTIALS",
                "Неверный логин или пароль"
        );
    }

    // Поиск пользователя по логину
    public UserEntity getUser(String login) {
        return userRepository.findByLogin(login)
                .orElseThrow(this::invalidCredentials);
    }

    // Метод авторизации пользователя по логину и паролю
    public UserEntity authenticate(String login, String rawPassword) {

        // Поиск пользователя в базе данных по логину
        UserEntity user = getUser(login);

        // Получение сохранённого хеша пароля пользователя
        String storedHash = user.getPassword();

        // Сравнение введённого пароля с сохранённым хешем
        if (!passwordEncoder.matches(rawPassword, storedHash)) {
            throw invalidCredentials();
        }

        // Возвращается найденный пользователь
        return user;
    }
}