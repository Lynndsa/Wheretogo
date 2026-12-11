package com.example.wheretogo.data.remote.dto

data class RouteUpdateRequest(
    val name: String,
    val description: String?,
    val publicRoute: Boolean
)