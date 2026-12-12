package com.example.wheretogo.data.remote.dto

/** Данные формы входа. Пароль нельзя включать в журнал запросов. */
data class LoginRequest(
    val login: String,
    val password: String
)