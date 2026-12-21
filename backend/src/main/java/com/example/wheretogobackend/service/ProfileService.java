package com.example.wheretogobackend.service;

import com.example.wheretogobackend.dto.ProfileResponse;
import com.example.wheretogobackend.dto.ProfileUpdateRequest;
import com.example.wheretogobackend.exception.RegistrationException;
import com.example.wheretogobackend.mysql.entity.UserEntity;
import com.example.wheretogobackend.mysql.entity.UserInfoEntity;
import com.example.wheretogobackend.mysql.repository.UserInfoRepository;
import com.example.wheretogobackend.mysql.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

// Сервисный класс для получения и обновления профиля пользователя
@Service
@RequiredArgsConstructor
public class ProfileService {
    private final UserRepository userRepository;
    private final UserInfoRepository userInfoRepository;

    // Получение профиля пользователя по его ID
    @Transactional(readOnly = true)
    public ProfileResponse getProfile(Long idUser) {

        // Поиск пользователя в таблице users
        UserEntity user = findUser(idUser);

        // Поиск дополнительной информации пользователя в таблице user_info
        UserInfoEntity info = findUserInfo(user.getIdUser());

        // Формирование и возврат DTO с данными профиля
        return createProfileResponse(user, info);
    }

    // Обновление данных профиля пользователя
    @Transactional
    public ProfileResponse updateProfile(
            Long currentIdUser,
            ProfileUpdateRequest request
    ) {
        // Поиск пользователя и его дополнительной информации в базе данных
        UserEntity user = findUser(currentIdUser);
        UserInfoEntity info = findUserInfo(user.getIdUser());

        // Получение новых значений из запроса и удаление лишних пробелов
        String newLogin = request.getLogin().trim();
        String name = request.getName().trim();
        String lastname = request.getLastname() == null
                ? null : request.getLastname().trim();
        String surname = request.getSurname() == null
                ? null : request.getSurname().trim();
        String phone = request.getPhonenumber().trim().replaceFirst("^\\+", "");
        String email = request.getEmail().trim();

        // Проверка заполнения обязательных полей
        validateRequiredFields(newLogin, name, phone, email);

        // Проверка, не занят ли новый логин другим пользователем
        validateLogin(newLogin, user.getIdUser());

        // Проверка, не зарегистрирован ли номер телефона за другим пользователем
        validatePhone(phone, user.getIdUser());

        // Проверка, не зарегистрирована ли почта за другим пользователем
        validateEmail(email, user.getIdUser());

        // Обновление логина пользователя
        user.setLogin(newLogin);
        userRepository.save(user);

        // Обновление дополнительной информации профиля
        info.setName(name);
        info.setLastname(lastname);
        info.setSurname(surname);
        info.setPhonenumber(phone);
        info.setEmail(email);

        // Сохранение обновлённой информации профиля в базе данных
        userInfoRepository.save(info);

        // Возврат обновлённого профиля в виде DTO
        return createProfileResponse(user, info);
    }

    // Поиск пользователя по ID
    private UserEntity findUser(Long idUser) {
        return userRepository.findById(idUser)
                .orElseThrow(() -> new RegistrationException(
                        "USER_NOT_FOUND",
                        "Пользователь не найден"
                ));
    }

    // Поиск дополнительной информации профиля по ID пользователя
    private UserInfoEntity findUserInfo(Long idUser) {
        return userInfoRepository.findById(idUser)
                .orElseThrow(() -> new RegistrationException(
                        "PROFILE_NOT_FOUND",
                        "Информация профиля не найдена"
                ));
    }

    // Проверка обязательных полей на пустые значения
    private void validateRequiredFields(
            String login,
            String name,
            String phone,
            String email
    ) {
        if (login.isEmpty() || name.isEmpty()
                || phone.isEmpty() || email.isEmpty()) {
            throw new RegistrationException(
                    "EMPTY_FIELD",
                    "Заполните обязательные поля"
            );
        }
    }

    // Проверка уникальности логина
    private void validateLogin(String login, Long idUser) {
        // Проверка, существует ли такой логин у другого пользователя
        if (userRepository.existsByLoginAndIdUserNot(login, idUser)) {
            throw new RegistrationException(
                    "LOGIN_ERROR",
                    "Пользователь с таким логином уже существует"
            );
        }
    }

    // Проверка уникальности номера телефона
    private void validatePhone(String phone, Long idUser) {
        // Проверка, используется ли этот номер другим пользователем
        if (userInfoRepository.existsByPhonenumberAndIdUserNot(
                phone, idUser)) {
            throw new RegistrationException(
                    "PHONE_ERROR",
                    "Этот номер телефона уже зарегистрирован"
            );
        }
    }

    // Проверка уникальности электронной почты
    private void validateEmail(String email, Long idUser) {
        // Проверка, используется ли эта почта другим пользователем
        if (userInfoRepository.existsByEmailAndIdUserNot(email, idUser)) {
            throw new RegistrationException(
                    "EMAIL_ERROR",
                    "Эта почта уже зарегистрирована"
            );
        }
    }

    // Формирование объекта ProfileResponse из данных пользователя и его профиля
    private ProfileResponse createProfileResponse(
            UserEntity user,
            UserInfoEntity info
    ) {
        return new ProfileResponse(
                user.getLogin(),
                info.getName(),
                info.getLastname(),
                info.getSurname(),
                info.getPhonenumber(),
                info.getEmail()
        );
    }
}