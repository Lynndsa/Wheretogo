package com.example.wheretogo.data.remote.dto

data class RouteCreateRequest(
    val name: String,
    val description: String?,
    val publicRoute: Boolean,
    val placeIds: List<Long>
)