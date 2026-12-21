package com.example.wheretogo.data.remote.dto

/** Идентификатор из ответа нужен для загрузки данных текущего пользователя. */
data class LoginResponse(
    val idUser: Long,
    val login: String,
    val token: String,
    val refreshToken: String
)