package com.example.wheretogo.validation

import com.example.wheretogo.ui.auth.validation.UserValidator
import org.junit.Assert.*
import org.junit.Test

class UserValidatorTest {
    @Test
    fun rejectsInvalidEmailExamples() {
        listOf(
            "romashka@gmail.123", "romashka..test@gmail.com", ".romashka@gmail.com",
            "romashka.@gmail.com", "a@почта.ру", "a@example.r", "a@-example.ru"
        ).forEach { assertNotNull(it, UserValidator.validateEmail(it)) }
        assertNull(UserValidator.validateEmail("user.test+tag@sub.example.ru"))
        val boundary = "a".repeat(60) + "@" + "b".repeat(50) + "." + "c".repeat(34) + ".org"
        assertNull(UserValidator.validateEmail(boundary))
        assertNotNull(UserValidator.validateEmail("a" + boundary))
    }

    @Test
    fun phoneFormatsRepresentOneNumber() {
        listOf("+79001234567", "79001234567", "8 (900) 123-45-67").forEach {
            assertNull(UserValidator.validatePhone(it))
            assertEquals("79001234567", UserValidator.normalizePhone(it))
        }
        listOf("00000000000", "+7904850878", "790012345678", "+89001234567", "abc").forEach {
            assertNotNull(it, UserValidator.validatePhone(it))
        }
    }

    @Test
    fun registrationRulesDoNotBlockExistingAccounts() {
        assertNull(UserValidator.validateSignInLogin("old@123"))
        assertNotNull(UserValidator.validateLogin("old@123"))
        assertNull(UserValidator.validateName("Алёна"))
        assertNotNull(UserValidator.validateName("Ия"))
        assertNull(UserValidator.validatePassword("Test_123"))
        assertNotNull(UserValidator.validatePassword("Test1234"))
        assertNotNull(UserValidator.validateConfirmPassword("Test_123", "test_123"))
    }
}
