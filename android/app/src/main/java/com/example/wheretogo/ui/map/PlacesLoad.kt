package com.example.wheretogo.ui.map

import com.example.wheretogo.data.model.PlaceItem
import com.example.wheretogo.data.remote.ApiService
import com.google.gson.JsonParseException
import java.io.IOException
import kotlin.coroutines.cancellation.CancellationException

/** Результат загрузки позволяет отличить пустой каталог от ошибки запроса. */
internal data class PlacesLoad(
    val places: List<PlaceItem>,
    val error: String? = null,
    val cause: Throwable? = null
)

internal suspend fun loadPlaces(api: ApiService, previous: List<PlaceItem>): PlacesLoad =
    try {
        val response = api.getDataBase()
        val body = response.body()
        when {
            !response.isSuccessful || body == null -> PlacesLoad(
                previous, "Не удалось загрузить список мест. Попробуйте ещё раз."
            )
            else -> PlacesLoad(body)
        }
    } catch (exception: CancellationException) {
        throw exception
    } catch (exception: IOException) {
        PlacesLoad(
            previous,
            "Нет соединения с сервером. Проверьте интернет и попробуйте ещё раз.",
            exception
        )
    } catch (exception: JsonParseException) {
        PlacesLoad(previous, "Не удалось загрузить список мест. Попробуйте ещё раз.", exception)
    } catch (exception: IllegalStateException) {
        PlacesLoad(previous, "Не удалось загрузить список мест. Попробуйте ещё раз.", exception)
    }
