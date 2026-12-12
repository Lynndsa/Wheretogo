package com.example.wheretogo.data.remote.dto

/** Названия полей соответствуют контракту регистрации, включая phonenumber. */
data class RegisterRequest(
    val name: String,
    val phonenumber: String,
    val email: String,
    val password: String,
    val confirmPassword: String
)