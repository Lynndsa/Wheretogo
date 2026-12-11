package com.example.wheretogo.ui.routes

import com.example.wheretogo.data.repository.RoutingRepository
import com.example.wheretogo.data.repository.RoutePoint
import com.example.wheretogo.data.repository.WalkingRoute
import android.app.Application
import android.util.Log
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.wheretogo.data.local.SessionManager
import com.example.wheretogo.data.model.PlaceItem
import com.example.wheretogo.data.model.RouteData
import com.example.wheretogo.data.remote.RetrofitClient
import com.example.wheretogo.data.remote.dto.RouteCreateRequest
import com.example.wheretogo.data.remote.dto.RouteResponse
import com.example.wheretogo.data.remote.dto.RouteUpdateRequest
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.launch
import retrofit2.Response
import kotlin.collections.orEmpty

class RoutesViewModel(application: Application) : AndroidViewModel(application) {

    private val routingRepository = RoutingRepository()

    suspend fun calculateWalkingRoute(points: List<RoutePoint>): WalkingRoute =
        routingRepository.calculate(points)

    private val api = RetrofitClient.apiService
    private val appContext = application.applicationContext

    var routes by mutableStateOf<List<RouteData>>(emptyList())
        private set

    var isLoading by mutableStateOf(true)
        private set

    var errorMessage by mutableStateOf<String?>(null)
        private set

    /** Ошибка последнего действия (создание, удаление и т.д.), её можно показать в Snackbar */
    var actionError by mutableStateOf<String?>(null)
        private set

    // id места -> название, чтобы собирать цепочку "A → B → C"
    private var placeNames: Map<Long, String> = emptyMap()

    fun getPlaceName(id: Long): String = placeNames[id] ?: "Место #$id"

    var allPlaces by mutableStateOf<List<PlaceItem>>(emptyList())
        private set

    // id текущего пользователя, обновляется при входе/выходе
    private var userId: Long? = null

    init {
        observeUser()
    }

    private fun observeUser() {
        viewModelScope.launch {
            SessionManager.getUserId(appContext)
                .distinctUntilChanged()
                .collectLatest { id ->
                    userId = id
                    routes = emptyList()          // сбрасываем чужие маршруты
                    if (id != null) {
                        loadRoutes()
                    } else {
                        isLoading = false
                    }
                }
        }
    }

    fun loadAllPlaces() {
        viewModelScope.launch {
            try {
                if (allPlaces.isEmpty()) {
                    val placesResp = api.getDataBase()
                    if (placesResp.isSuccessful) {
                        val body = placesResp.body() ?: emptyList()
                        allPlaces = body
                        placeNames = body.associate { it.id to (it.name ?: "Место #${it.id}") }
                    }
                }
            } catch (e: Exception) {
                Log.e("ROUTE_ERROR", "Failed to load all places", e)
            }
        }
    }

    fun loadRoutes() {
        loadAllPlaces()
        val uid = userId ?: return
        viewModelScope.launch {
            try {
                isLoading = true
                errorMessage = null

                // названия мест нужны один раз, дальше берём из кэша
                if (placeNames.isEmpty()) {
                    val placesResp = api.getDataBase()
                    if (placesResp.isSuccessful) {
                        val body = placesResp.body() ?: emptyList()
                        allPlaces = body
                        placeNames = body.associate { it.id to (it.name ?: "Место #${it.id}") }
                    }
                }

                val response: Response<List<RouteResponse>> = api.getMyRoutes(uid)
                if (response.isSuccessful) {
                    val body: List<RouteResponse> = response.body() ?: emptyList()
                    routes = body.map { toRouteData(it) }
                } else {
                    errorMessage = "Не удалось загрузить маршруты: ${response.code()}"
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                errorMessage = "Ошибка загрузки маршрутов: ${e.message}"
            } finally {
                isLoading = false
            }
        }
    }

    fun createRoute(
        name: String,
        description: String?,
        isPublic: Boolean,
        placeIds: List<Long>,
        onSuccess: () -> Unit = {}
    ) {
        mutate(onSuccess) { uid ->
            api.createRoute(uid, RouteCreateRequest(name, description, isPublic, placeIds))
        }
    }

    fun updateRoute(
        idRoute: Int,
        name: String,
        description: String?,
        isPublic: Boolean,
        onSuccess: () -> Unit = {}
    ) {
        mutate(onSuccess) { uid ->
            api.updateRoute(idRoute, uid, RouteUpdateRequest(name, description, isPublic))
        }
    }

    fun deleteRoute(idRoute: Int) {
        val previous = routes
        // оптимистично убираем с экрана
        routes = routes.filterNot { it.id == idRoute }

        val uid = userId ?: return
        viewModelScope.launch {
            try {
                val response = api.deleteRoute(idRoute, uid)
                if (!response.isSuccessful) {
                    Log.e("ROUTE_ERROR", "Удаление: HTTP ${response.code()}")
                    routes = previous
                    actionError = "Не удалось удалить маршрут"
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e("ROUTE_ERROR", "Удаление маршрута", e)
                routes = previous
                actionError = "Нет соединения с сервером"
            }
        }
    }

    fun addPlace(idRoute: Int, idCustomPlace: Long) {
        mutate { uid -> api.addPlaceToRoute(idRoute, idCustomPlace, uid) }
    }

    fun removePlace(idRoute: Int, idCustomPlace: Long) {
        mutate { uid -> api.removePlaceFromRoute(idRoute, idCustomPlace, uid) }
    }

    fun reorderPlaces(idRoute: Int, orderedPlaceIds: List<Long>) {
        mutate { uid -> api.reorderRoutePlaces(idRoute, uid, orderedPlaceIds) }
    }

    var optimizingRouteId by mutableStateOf<Int?>(null)
        private set
    var optimizationMessage by mutableStateOf<String?>(null)
        private set

    fun optimizeRoute(idRoute: Int) {
        if (optimizingRouteId != null) return
        val uid = userId ?: return
        val ids = routes.find { it.id == idRoute }?.placeIds?.toList() ?: return
        if (ids.size !in 3..50) return
        optimizingRouteId = idRoute
        optimizationMessage = null
        actionError = null
        viewModelScope.launch {
            try {
                val points = ids.map { id ->
                    val place = allPlaces.find { it.id == id } ?: error("Место не загружено")
                    val lat = place.latitude ?: error("Нет широты места")
                    val lon = place.longitude ?: error("Нет долготы места")
                    require(lat in -90.0..90.0 && lon in -180.0..180.0)
                    RoutePoint(lon, lat)
                }
                val order = routingRepository.optimize(points).map { ids[it] }
                check(userId == uid && routes.find { it.id == idRoute }?.placeIds == ids) { "Маршрут изменился, повторите оптимизацию" }
                if (order == ids) {
                    optimizationMessage = "Более короткий порядок не найден"
                    return@launch
                }
                // Verify the actual Directions distance before saving.
                val before = routingRepository.calculate(points)
                val after = routingRepository.calculate(order.map { points[ids.indexOf(it)] })
                if (after.distanceMeters >= before.distanceMeters) {
                    optimizationMessage = "Более короткий маршрут не найден"
                    return@launch
                }
                check(userId == uid && routes.find { it.id == idRoute }?.placeIds == ids)
                val response = api.reorderRoutePlaces(idRoute, uid, order)
                if (!response.isSuccessful) error("Ошибка сохранения: HTTP ${response.code()}")
                val updated = response.body() ?: error("Сервер не вернул маршрут")
                if (userId == uid) {
                    routes = routes.map { if (it.id == idRoute) toRouteData(updated) else it }
                    optimizationMessage = "Маршрут оптимизирован"
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e("ORS_ERROR", "Ошибка оптимизации", e)
                optimizationMessage = "Не удалось оптимизировать маршрут"
            } finally {
                optimizingRouteId = null
            }
        }
    }

    fun clearActionError() {
        actionError = null
    }

    /** Общий шаблон: выполнить запрос, при успехе перезагрузить список, при ошибке показать сообщение */
    private fun mutate(
        onSuccess: () -> Unit = {},
        request: suspend (Long) -> Response<*>
    ) {
        val uid = userId ?: run {
            Log.e("ROUTE_ERROR", "userId равен null! Пользователь не авторизован.")
            actionError = "Войдите в аккаунт"
            return
        }
        viewModelScope.launch {
            try {
                val response = request(uid)
                if (response.isSuccessful) {
                    loadRoutes()
                    onSuccess()
                } else {
                    val body = response.errorBody()?.string()
                    Log.e("ROUTE_ERROR", "HTTP ${response.code()} | Body: $body")
                    actionError = when (response.code()) {
                        403 -> "Это не ваш маршрут"
                        404 -> "Маршрут или место не найдено"
                        409 -> "Место уже есть в маршруте"
                        else -> "Ошибка сервера: ${response.code()}"
                    }
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e("ROUTE_ERROR", "Исключение при запросе маршрута", e)
                actionError = "Нет соединения с сервером"
            }
        }
    }

    private fun toRouteData(route: RouteResponse): RouteData {
        val sorted = route.places.orEmpty().sortedBy { it.position }
        val chain = sorted.joinToString(" → ") {
            placeNames[it.idCustomPlace] ?: "Место #${it.idCustomPlace}"
        }
        return RouteData(
            id = route.idRoute,
            title = route.name,
            description = chain.ifEmpty { route.description.orEmpty() },
            placeIds = sorted.map { it.idCustomPlace }
        )
    }
}