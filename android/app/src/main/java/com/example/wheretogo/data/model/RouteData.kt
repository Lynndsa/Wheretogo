package com.example.wheretogo.data.model

/** Модель для отображения маршрута после преобразования ответа сервера. */
data class RouteData(
    val id: Int = 0,
    val title: String,
    val description: String,
    val isSelected: Boolean = false,
    val placeIds: List<Long> = emptyList()
)