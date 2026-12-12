package com.example.wheretogo.data.model

import com.google.gson.annotations.SerializedName

/** Сервер возвращает идентификатор места под разными именами в разных ответах. */
data class PlaceItem(
    @SerializedName(value = "id_custom_place", alternate = ["id", "id_place", "idCustomPlace", "id_custom_places", "customplaceId"])
    val id: Long,
    @SerializedName(value = "name", alternate = ["title"])
    val name: String?,
    val description: String?,
    val address: String?,
    val latitude: Double?,
    val longitude: Double?,
    val category: String?,
    val imageUrl: String?,
    val websiteUrl: String?,
    val wikipediaUrl: String?,
    @SerializedName(value = "audioUrl", alternate = ["audio_url"])
    val audioUrl: String?,
)