package com.example.wheretogo.validation

import com.example.wheretogo.ui.auth.validation.UserValidator
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Test

class LoginValidatorTest {
    @Test
    fun `для входа достаточно заполнить оба поля`() {
        assertNull(UserValidator.validateSignInLogin("Иван"))
        assertNull(UserValidator.validateSignInPassword("pass"))
    }

    @Test
    fun `пустой логин и пробелы отклоняются`() {
        assertNotNull(UserValidator.validateSignInLogin(""))
        assertNotNull(UserValidator.validateSignInLogin("   "))
    }

    @Test
    fun `пустой пароль и пробелы отклоняются`() {
        assertNotNull(UserValidator.validateSignInPassword(""))
        assertNotNull(UserValidator.validateSignInPassword("   "))
    }
}
