package com.example.wheretogo.data.remote

/** Формат обмена сообщениями для проверки связи с сервером. */
data class TestRequest(
    val title : String,
    val message: String
)

data class TestResponse(
    val success: Boolean,
    val responseMessage: String
)