package com.example.wheretogo.validation

import com.example.wheretogo.ui.auth.RegisterViewModel
import com.example.wheretogo.ui.auth.validation.UserValidator
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Test

class RegistrationValidatorTest {
    private fun assertRejected(vararg inputs: String, validate: (String) -> String?) {
        inputs.forEach { assertNotNull("Принято некорректное значение: '$it'", validate(it)) }
    }

    @Test
    fun `логин принимает от 3 до 20 русских или английских букв`() {
        assertNull(UserValidator.validateLogin("Лёв"))
        assertNull(UserValidator.validateLogin("a".repeat(20)))
        assertRejected("", "   ", "Ан", "я".repeat(21), " Анна ", "Ив ан", "Test1", "test@",
            validate = UserValidator::validateLogin)
    }

    @Test
    fun `телефон допускает три префикса и разделители`() {
        listOf("+79991234567", "79991234567", "89991234567", "+7 (999) 123-45-67").forEach {
            assertNull(it, UserValidator.validatePhone(it))
        }
    }

    @Test
    fun `телефон отклоняет неверную длину префикс и буквы`() {
        assertRejected(
            "", "  ", "+7999123456", "+799912345678", "+7999123456a", "+19991234567",
            "00000000000", "+89001234567", validate = UserValidator::validatePhone
        )
    }

    @Test
    fun `почта допускает точки плюс и поддомены`() {
        assertNull(UserValidator.validateEmail("user@mail.ru"))
        assertNull(UserValidator.validateEmail("a.b+c@sub.domain.com"))
    }

    @Test
    fun `почта требует имя и домен с буквенной зоной`() {
        assertRejected(
            "", "   ", "usermail.ru", "user@mail", "@mail.ru", "user@mail.r",
            "user@@mail.ru", "user@mail.123", "user@почта.ру",
            validate = UserValidator::validateEmail
        )
    }

    @Test
    fun `пароль принимает от 8 до 20 символов`() {
        assertNull(UserValidator.validatePassword("Abc_1234"))
        assertNull(UserValidator.validatePassword("A1_" + "a".repeat(17)))
        assertRejected("", "   ", "Ab_1234", "A1_" + "a".repeat(18),
            validate = UserValidator::validatePassword)
    }

    @Test
    fun `пароль требует оба регистра цифру и спецсимвол`() {
        assertRejected(
            "abc_1234", "ABC_1234", "Abc_defg", "Abcd1234", "abcdefgh", "12345678",
            validate = UserValidator::validatePassword
        )
    }

    @Test
    fun `подтверждение обязательно и учитывает регистр`() {
        val password = "Abc_1234"
        assertNull(UserValidator.validateConfirmPassword(password, password))
        assertRejected("", "   ", "Abc_1235", "abc_1234") {
            UserValidator.validateConfirmPassword(password, it)
        }
    }

    private fun formErrors(
        login: String = "Анна",
        phone: String = "+79991234567",
        email: String = "anna@mail.ru",
        password: String = "Abc_1234",
        confirmation: String = password
    ): Set<String> {
        val form = RegisterViewModel()
        form.register(login, phone, email, password, confirmation) {
            error("Некорректная форма не должна проходить регистрацию")
        }
        return buildSet {
            if (form.loginError != null) add("login")
            if (form.phoneError != null) add("phone")
            if (form.emailError != null) add("email")
            if (form.passwordError != null) add("password")
            if (form.confirmPasswordError != null) add("confirmation")
        }
    }

    @Test
    fun `форма показывает ошибку только у неверного поля`() {
        assertEquals(setOf("login"), formErrors(login = ""))
        assertEquals(setOf("phone"), formErrors(phone = "123"))
        assertEquals(setOf("email"), formErrors(email = "x"))
        assertEquals(setOf("password"), formErrors(password = "abc"))
        assertEquals(setOf("confirmation"), formErrors(confirmation = "abc"))
    }

    @Test
    fun `пустая форма показывает все пять ошибок`() {
        assertEquals(
            setOf("login", "phone", "email", "password", "confirmation"),
            formErrors("", "", "", "", "")
        )
    }
}
