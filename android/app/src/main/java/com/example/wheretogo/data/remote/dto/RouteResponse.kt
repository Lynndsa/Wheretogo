package com.example.wheretogo.data.remote.dto

/** Серверная модель маршрута до подстановки названий мест из каталога. */
data class RouteResponse(
    val idRoute: Int,
    val name: String,
    val description: String?,
    val publicRoute: Boolean,
    val places: List<RoutePlaceDto>
)