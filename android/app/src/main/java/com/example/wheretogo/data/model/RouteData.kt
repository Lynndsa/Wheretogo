package com.example.wheretogo.data.model

data class RouteData(
    val id: Int = 0,
    val title: String,
    val description: String,
    val isSelected: Boolean = false,
    val placeIds: List<Long> = emptyList()
)