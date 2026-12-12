package com.example.wheretogo.data.remote.dto

/** Порядок placeIds задаёт последовательность остановок нового маршрута. */
data class RouteCreateRequest(
    val name: String,
    val description: String?,
    val publicRoute: Boolean,
    val placeIds: List<Long>
)