package com.example.wheretogobackend;

import com.example.wheretogobackend.dto.ProfileUpdateRequest;
import com.example.wheretogobackend.dto.RegisterRequest;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
import jakarta.validation.ValidatorFactory;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;

import static org.junit.jupiter.api.Assertions.*;

class PhoneValidationTest {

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

    // Проверка корректных номеров
    @ParameterizedTest
    @ValueSource(strings = {
            "79001234567",
            "89001234567",
            "+79001234567"
    })
    void validPhoneShouldBeAccepted(String phone) {
        assertAll(
                () -> assertTrue(
                        validator.validateValue(
                                RegisterRequest.class,
                                "phonenumber",
                                phone
                        ).isEmpty(),
                        "Регистрация отклонила номер: " + phone
                ),
                () -> assertTrue(
                        validator.validateValue(
                                ProfileUpdateRequest.class,
                                "phonenumber",
                                phone
                        ).isEmpty(),
                        "Профиль отклонил номер: " + phone
                )
        );
    }

    // Проверка некорректных номеров
    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {
            " ",
            "00000000000",
            "12345678901",
            "59001234567",
            "12345678",
            "7900123456",
            "790012345678",
            "+7904850878",
            "+89001234567",
            "abcdefghijk",
            "7900abc4567",
            "++79001234567",
            "7900@234567"
    })
    void invalidPhoneShouldBeRejected(String phone) {
        assertAll(
                () -> assertFalse(
                        validator.validateValue(
                                RegisterRequest.class,
                                "phonenumber",
                                phone
                        ).isEmpty(),
                        "Регистрация приняла номер: " + phone
                ),
                () -> assertFalse(
                        validator.validateValue(
                                ProfileUpdateRequest.class,
                                "phonenumber",
                                phone
                        ).isEmpty(),
                        "Профиль принял номер: " + phone
                )
        );
    }
}