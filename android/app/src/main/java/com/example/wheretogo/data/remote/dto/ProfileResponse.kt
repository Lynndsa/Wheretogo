package com.example.wheretogo.data.remote.dto

/** Данные для заполнения формы профиля после загрузки с сервера. */
data class ProfileResponse(
    val login: String,
    val name: String,
    val lastname: String?,
    val surname: String?,
    val phonenumber: String,
    val email: String
)