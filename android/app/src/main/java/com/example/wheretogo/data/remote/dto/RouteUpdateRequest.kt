package com.example.wheretogo.data.remote.dto

/** Изменение свойств маршрута передаётся отдельно от списка его остановок. */
data class RouteUpdateRequest(
    val name: String,
    val description: String?,
    val publicRoute: Boolean
)