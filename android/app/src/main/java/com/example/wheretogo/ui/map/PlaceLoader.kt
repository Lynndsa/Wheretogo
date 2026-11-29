package com.example.wheretogo.ui.map

import com.example.wheretogo.data.model.PlaceItem
import com.example.wheretogo.data.remote.ApiService
import retrofit2.HttpException
import java.io.IOException

internal data class PlacesLoad(
    val places: List<PlaceItem>,
    val error: String? = null,
    val cause: Throwable? = null
)

internal suspend fun loadPlaces(api: ApiService, previous: List<PlaceItem>): PlacesLoad =
    try {
        val response = api.getDataBase()
        if (response.isSuccessful) {
            PlacesLoad(response.body().orEmpty())
        } else {
            PlacesLoad(previous, "Ошибка сервера: ${response.code()}")
        }
    } catch (exception: IOException) {
        PlacesLoad(previous, "Ошибка соединения", exception)
    } catch (exception: HttpException) {
        PlacesLoad(previous, "Ошибка HTTP", exception)
    }