package com.example.wheretogobackend;

import jakarta.validation.Validation;
import jakarta.validation.Validator;
import jakarta.validation.ValidatorFactory;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;
import com.example.wheretogobackend.dto.ProfileUpdateRequest;
import com.example.wheretogobackend.dto.RegisterRequest;

import static org.junit.jupiter.api.Assertions.*;

class EmailValidationTest {

    private static ValidatorFactory factory;
    private static Validator validator;

    @BeforeAll
    static void setUp() {
        factory = Validation.buildDefaultValidatorFactory();
        validator = factory.getValidator();
    }

    @AfterAll
    static void tearDown() {
        factory.close();
    }

    // Корректные адреса
    @ParameterizedTest
    @ValueSource(strings = {
            "romashka@gmail.com",
            "romashka123@gmail.com",
            "romashka.test@gmail.com",
            "romashka_test@gmail.com",
            "romashka-test@gmail.com",
            "romashka+test@gmail.com",
            "test@mail.ru",
            "test@sub.example.com"
    })
    void validEmailShouldBeAccepted(String email) {
        assertAll(
                () -> assertTrue(
                        validator.validateValue(
                                RegisterRequest.class,
                                "email",
                                email
                        ).isEmpty(),
                        "Регистрация отклонила почту: " + email
                ),
                () -> assertTrue(
                        validator.validateValue(
                                ProfileUpdateRequest.class,
                                "email",
                                email
                        ).isEmpty(),
                        "Профиль отклонил почту: " + email
                )
        );
    }

    // Некорректные адреса
    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {
            " ",
            "romashka..test@gmail.com",
            ".romashka@gmail.com",
            "romashka.@gmail.com",
            "romashka@gmail.123",
            "romashka@gmail.r",
            "ромашка@gmail.com",
            "romashka@почта.ру",
            "romashka@gmail",
            "romashka@@gmail.com",
            "roma shka@gmail.com",
            "@gmail.com",
            "romashka@",
            "romashka@gmail..com",
            "romashka@-gmail.com",
            "romashka@gmail-.com"
    })
    void invalidEmailShouldBeRejected(String email) {
        assertAll(
                () -> assertFalse(
                        validator.validateValue(
                                RegisterRequest.class,
                                "email",
                                email
                        ).isEmpty(),
                        "Регистрация приняла почту: " + email
                ),
                () -> assertFalse(
                        validator.validateValue(
                                ProfileUpdateRequest.class,
                                "email",
                                email
                        ).isEmpty(),
                        "Профиль принял почту: " + email
                )
        );
    }
}