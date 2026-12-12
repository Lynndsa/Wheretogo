package com.example.wheretogo.data.remote.dto

/** Позиция определяет порядок остановок независимо от идентификатора места. */
data class RoutePlaceDto(
    val idCustomPlace: Long,
    val position: Int
)
