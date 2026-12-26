package com.example.wheretogobackend;

import com.example.wheretogobackend.dto.RegisterRequest;
import com.example.wheretogobackend.mysql.entity.UserInfoEntity;
import com.example.wheretogobackend.mysql.repository.UserInfoRepository;
import com.example.wheretogobackend.mysql.repository.UserRepository;
import com.example.wheretogobackend.service.RegisterService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.SpyBean;
import org.springframework.jdbc.core.JdbcTemplate;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doThrow;

/** На временной базе H2 проверяет откат создания пользователя при ошибке сохранения профиля. */
@SpringBootTest(properties = {
        "spring.datasource.mysql.jdbc-url=jdbc:h2:mem:def001;MODE=MySQL;DB_CLOSE_DELAY=-1",
        "spring.datasource.mysql.username=sa",
        "spring.datasource.mysql.password=",
        "spring.datasource.mysql.driver-class-name=org.h2.Driver"
})
class RegisterServiceTransactionTest {

    @Autowired
    private RegisterService registerService;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @SpyBean
    private UserInfoRepository userInfoRepository;

    @BeforeEach
    void setUp() {
        jdbcTemplate.execute("DROP TABLE IF EXISTS user_information");
        jdbcTemplate.execute("DROP TABLE IF EXISTS users");

        jdbcTemplate.execute("""
                CREATE TABLE users (
                    id_user BIGINT AUTO_INCREMENT PRIMARY KEY,
                    login VARCHAR(255) NOT NULL UNIQUE,
                    password VARCHAR(255) NOT NULL
                )
                """);

        jdbcTemplate.execute("""
                CREATE TABLE user_information (
                    id_user BIGINT PRIMARY KEY,
                    name VARCHAR(20) NOT NULL,
                    lastname VARCHAR(50),
                    surname VARCHAR(50),
                    phonenumber VARCHAR(11) NOT NULL UNIQUE,
                    email VARCHAR(150) NOT NULL UNIQUE,
                    FOREIGN KEY (id_user) REFERENCES users(id_user)
                )
                """);
    }

    @Test
    void sameNumberWithDifferentPrefixesMustBeRejected() {
        RegisterRequest request = new RegisterRequest();
        request.setName("Anna");
        request.setPhonenumber("+79991234567");
        request.setEmail("first@example.org");
        request.setPassword("123456");
        request.setConfirmPassword("123456");
        registerService.register(request);

        request.setName("Olga");
        request.setEmail("second@example.org");
        request.setPhonenumber("89991234567");
        var error = assertThrows(
                com.example.wheretogobackend.exception.RegistrationException.class,
                () -> registerService.register(request)
        );
        org.junit.jupiter.api.Assertions.assertEquals("PHONE_ERROR", error.getCode());
        assertFalse(userRepository.existsByLogin("Olga"));
    }

    @Test
    void registerShouldRollbackUserWhenSavingUserInfoFails() {
        RegisterRequest request = new RegisterRequest();
        request.setName("def001_test");
        request.setPhonenumber("99911122334");
        request.setEmail("def001@test.ru");
        request.setPassword("123456");
        request.setConfirmPassword("123456");

        // Имитируем сбой второй записи, чтобы проверить откат первой в той же транзакции.
        doThrow(new RuntimeException("Имитация ошибки сохранения информации"))
                .when(userInfoRepository)
                .save(any(UserInfoEntity.class));

        assertThrows(
                RuntimeException.class,
                () -> registerService.register(request)
        );

        assertFalse(
                userRepository.existsByLogin("def001_test"),
                "Пользователь не должен остаться в базе после ошибки"
        );
    }
}
