package com.example.wheretogo.data.remote.dto

/** Редактируемые поля профиля. Необязательные значения могут отсутствовать. */
data class ProfileUpdateRequest(
    val login: String,
    val name: String,
    val lastname: String?,
    val surname: String?,
    val phonenumber: String,
    val email: String
)