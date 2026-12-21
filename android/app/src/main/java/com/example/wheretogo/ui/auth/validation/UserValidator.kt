package com.example.wheretogo.ui.auth.validation

object UserValidator {
    private val letters = Regex("[A-Za-zА-Яа-яЁё]+")
    private val phoneFormat = Regex(
        """(?:\+7|7|8)[ -]?(?:\([0-9]{3}\)|[0-9]{3})[ -]?[0-9]{3}[ -]?[0-9]{2}[ -]?[0-9]{2}"""
    )
    private val emailFormat = Regex(
        """[A-Za-z0-9_+-]+(?:\.[A-Za-z0-9_+-]+)*@""" +
            """(?:[A-Za-z0-9](?:[A-Za-z0-9-]{0,61}[A-Za-z0-9])?\.)+[A-Za-z]{2,63}"""
    )

    // Новые требования регистрации не должны мешать входу в существующие аккаунты.
    fun validateSignInLogin(login: String): String? =
        if (login.isBlank()) "Введите логин" else null

    fun validateSignInPassword(password: String): String? =
        if (password.isBlank()) "Введите пароль" else null

    fun validateLogin(login: String): String? = validateLetters(login, "логин")

    fun validateName(name: String): String? = validateLetters(name, "имя")

    private fun validateLetters(value: String, field: String): String? = when {
        value.isBlank() -> "Введите $field"
        value.length !in 3..20 -> "Введите $field длиной от 3 до 20 символов"
        !letters.matches(value) -> "Разрешены только русские и английские буквы"
        else -> null
    }

    fun validateLastName(value: String?): String? =
        if (value.orEmpty().length > 50) "Фамилия не должна превышать 50 символов" else null

    fun validateSurname(value: String?): String? =
        if (value.orEmpty().length > 50) "Отчество не должно превышать 50 символов" else null

    fun validatePhone(phone: String): String? = when {
        phone.isBlank() -> "Введите номер телефона"
        !phoneFormat.matches(phone.trim()) -> "Введите 11 цифр, например +7 (900) 123-45-67"
        else -> null
    }

    /** Приводит проверенный номер к формату 7XXXXXXXXXX. */
    fun normalizePhone(phone: String): String {
        require(phoneFormat.matches(phone.trim()))
        return "7" + phone.filter { it.isDigit() }.takeLast(10)
    }

    fun validateEmail(email: String): String? = when {
        email.isBlank() -> "Введите почту"
        email.length > 150 -> "Адрес почты не должен превышать 150 символов"
        email.substringBefore('@').length > 64 || !emailFormat.matches(email) ->
            "Введите корректный адрес почты"
        else -> null
    }

    fun validatePassword(password: String): String? = when {
        password.isBlank() -> "Введите пароль"
        password.length < 8 -> "Пароль слишком короткий"
        password.length > 20 -> "Пароль слишком длинный"
        !password.contains(Regex("""[A-ZА-ЯЁ]""")) ->
            "Пароль должен содержать заглавную букву"
        !password.contains(Regex("""[a-zа-яё]""")) ->
            "Пароль должен содержать строчную букву"
        !password.contains(Regex("""\d""")) ->
            "Пароль должен содержать цифру"
        !password.contains(
            Regex("""[!@#$%^&*()_+\-=\[\]{};':",.<>?/\\|~`]""")
        ) -> "Пароль должен содержать спецсимвол"
        else -> null
    }

    fun validateConfirmPassword(password: String, confirmation: String): String? = when {
        confirmation.isBlank() -> "Подтвердите пароль"
        password != confirmation -> "Пароли не совпадают"
        else -> null
    }
}
