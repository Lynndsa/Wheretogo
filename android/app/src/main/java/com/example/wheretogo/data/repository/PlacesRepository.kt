package com.example.wheretogo.data.repository

import com.example.wheretogo.data.model.PlaceItem
import com.example.wheretogo.data.remote.RetrofitClient
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

/** Карта и список достопримечательностей наблюдают за общим каталогом мест. */
object PlacesRepository {

    private val _places =
        MutableStateFlow<List<PlaceItem>>(emptyList())

    val places = _places.asStateFlow()

    private val _isLoading = MutableStateFlow(false)
    val isLoading = _isLoading.asStateFlow()

    private val _error = MutableStateFlow<String?>(null)
    val error = _error.asStateFlow()

    private val _isLoaded = MutableStateFlow(false)
    val isLoaded = _isLoaded.asStateFlow()

    private val mutex = Mutex()

    suspend fun loadPlaces(): Boolean = mutex.withLock {

        if (_isLoaded.value) return@withLock true

        _isLoading.value = true
        _error.value = null

        try {
            val response = RetrofitClient.apiService.getDataBase()
            val body = response.body()

            if (response.isSuccessful && body != null) {
                _places.value = body
                _isLoaded.value = true
                true
            } else {
                _error.value = "Ошибка загрузки мест: ${response.code()}"
                false
            }

        } catch (e: CancellationException) {
            throw e
        } catch (e: java.io.IOException) {
            _error.value = "Не удалось загрузить места. Проверьте подключение к интернету."
            false
        } catch (e: Exception) {
            _error.value = "Не удалось загрузить места"
            false
        } finally {
            _isLoading.value = false
        }
    }

    fun getPlaceName(id: Long): String {
        return _places.value.find { it.id == id }?.name
            ?: "Место #$id"
    }
}
