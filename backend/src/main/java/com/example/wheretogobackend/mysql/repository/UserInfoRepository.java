package com.example.wheretogobackend.mysql.repository;

import com.example.wheretogobackend.mysql.entity.UserInfoEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

// Репозиторий для выполнения операций с дополнительной информацией о пользователях
@Repository
public interface UserInfoRepository extends JpaRepository<UserInfoEntity, Long> {

    // Проверяет, существует ли пользователь с указанным номером телефона
    boolean existsByPhonenumber(String phonenumber);

    // Проверяет, существует ли пользователь с указанной электронной почтой
    boolean existsByEmail(String email);

    // Проверяет, привязан ли указанный номер телефона к другому пользователю
    // Исключает из проверки пользователя с переданным ID
    boolean existsByPhonenumberAndIdUserNot(String phonenumber, Long idUser);

    // Проверяет, привязана ли указанная электронная почта к другому пользователю
    // Исключает из проверки пользователя с переданным ID
    boolean existsByEmailAndIdUserNot(String email, Long idUser);
}