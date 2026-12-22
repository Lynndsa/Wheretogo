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
import com.example.wheretogo.data.repository.PlacesRepository
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.launch
import retrofit2.Response
import java.io.IOException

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

    // Детали закрываются сразу после подтверждения. Ошибку показываем в списке.
    var deletionError by mutableStateOf<String?>(null)
        private set

    fun dismissDeletionError() {
        deletionError = null
    }

    /** Ошибка последнего действия */
    var actionError by mutableStateOf<String?>(null)
        private set

    // Общий список мест из репозитория
    var allPlaces by mutableStateOf<List<PlaceItem>>(emptyList())
        private set

    // Исходные данные маршрутов для обновления названий мест
    private var routeResponses: List<RouteResponse> = emptyList()

    // ID текущего пользователя
    private var userId: Long? = null

    // null означает, что статус ещё не получен с сервера.
    var completedRouteIds by mutableStateOf<Set<Int>?>(null)
        private set
    var completionBusy by mutableStateOf(false)
        private set
    var completionError by mutableStateOf<String?>(null)
        private set
    private var completionSession = 0L

    fun isRouteCompleted(idRoute: Int): Boolean = completedRouteIds?.contains(idRoute) == true

    // Загружаем все отметки одним запросом, независимо от списка личных маршрутов.
    fun loadCompletedRoutes() {
        if (userId == null) return
        if (completionBusy || completedRouteIds != null) return

        updateCompletion {
            val response = api.getCompletedRouteIds()

            if (!response.isSuccessful) throw retrofit2.HttpException(response)

            checkNotNull(response.body()).toSet()
        }
    }

    // Меняем локальный статус только после успешного ответа сервера.
    fun toggleRouteCompleted(idRoute: Int) {
        if (userId == null) return

        val ids = completedRouteIds ?: return
        if (completionBusy) return

        updateCompletion {
            val response = if (idRoute in ids)
                api.uncompleteRoute(idRoute)
            else
                api.completeRoute(idRoute)

            if (!response.isSuccessful) throw retrofit2.HttpException(response)

            if (idRoute in ids) ids - idRoute else ids + idRoute
        }
    }

    private fun updateCompletion(request: suspend () -> Set<Int>) {
        val session = completionSession
        completionBusy = true
        completionError = null
        viewModelScope.launch {
            try {
                val ids = request()
                if (session == completionSession) completedRouteIds = ids
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e("ROUTE_ERROR", "Ошибка обновления прохождения", e)
                if (session == completionSession) {
                    completionError = "Не удалось обновить статус маршрута"
                }
            } finally {
                if (session == completionSession) completionBusy = false
            }
        }
    }

    init {
        observePlaces()
        observeUser()
    }

    /**
     * Наблюдаем за общим списком мест.
     * При обновлении списка пересобираем маршруты.
     */
    private fun observePlaces() {
        viewModelScope.launch {
            PlacesRepository.places.collectLatest { places ->
                allPlaces = places
                updateRouteData()
            }
        }
    }

    /**
     * Получаем название места из общего репозитория.
     */
    fun getPlaceName(id: Long): String {
        return PlacesRepository.getPlaceName(id)
    }

    /**
     * Наблюдаем за авторизацией пользователя.
     */
    private fun observeUser() {
        viewModelScope.launch {
            SessionManager.getUserId(appContext)
                .distinctUntilChanged()
                .collectLatest { id ->
                    userId = id
                    completionSession++
                    completedRouteIds = null
                    completionBusy = false
                    completionError = null

                    // Сбрасываем маршруты предыдущего пользователя
                    routeResponses = emptyList()
                    routes = emptyList()
                    errorMessage = null
                    actionError = null
                    deletionError = null

                    if (id != null) {
                        loadRoutes()
                        loadCompletedRoutes()
                    } else {
                        isLoading = false
                    }
                }
        }
    }

    /**
     * Запрашиваем места через общий репозиторий.
     * Если они уже загружены, сетевого запроса не будет.
     */
    fun loadAllPlaces() {
        viewModelScope.launch {
            PlacesRepository.loadPlaces()
        }
    }

    /**
     * Загружаем маршруты текущего пользователя.
     */
    fun loadRoutes() {
        val uid = userId ?: return

        viewModelScope.launch {
            try {
                isLoading = true
                errorMessage = null

                val response: Response<List<RouteResponse>> =
                    api.getMyRoutes()

                // Проверяем, что пользователь не сменился
                if (userId != uid) return@launch

                if (response.isSuccessful) {
                    routeResponses = response.body().orEmpty()
                    updateRouteData()
                } else {
                    Log.e("ROUTE_ERROR", "Ошибка загрузки маршрутов: HTTP ${response.code()}")
                    errorMessage = "Не удалось загрузить маршруты. Попробуйте ещё раз."
                }

            } catch (e: CancellationException) {
                throw e
            } catch (e: IOException) {
                Log.e("ROUTE_ERROR", "Ошибка соединения", e)
                if (userId == uid) {
                    errorMessage = "Нет соединения с сервером. Проверьте интернет и попробуйте ещё раз."
                }
            } catch (e: Exception) {
                Log.e("ROUTE_ERROR", "Ошибка загрузки маршрутов", e)
                if (userId == uid) {
                    errorMessage = "Не удалось загрузить маршруты. Попробуйте ещё раз."
                }
            } finally {
                if (userId == uid) {
                    isLoading = false
                }
            }
        }
    }

    /**
     * Обновляем отображаемые данные маршрутов.
     */
    private fun updateRouteData() {
        routes = routeResponses.map { toRouteData(it) }
    }

    fun createRoute(
        name: String,
        description: String?,
        isPublic: Boolean,
        placeIds: List<Long>,
        onSuccess: () -> Unit = {}
    ) {
        mutate(onSuccess) {
            api.createRoute(
                RouteCreateRequest(
                    name,
                    description,
                    isPublic,
                    placeIds
                )
            )
        }
    }

    fun updateRoute(
        idRoute: Int,
        name: String,
        description: String?,
        isPublic: Boolean,
        onSuccess: () -> Unit = {}
    ) {
        mutate(onSuccess) {
            api.updateRoute(
                idRoute,
                RouteUpdateRequest(
                    name,
                    description,
                    isPublic
                )
            )
        }
    }

    fun deleteRoute(idRoute: Int) {
        val uid = userId ?: return
        val index = routeResponses.indexOfFirst { it.idRoute == idRoute }
        if (index < 0) return
        val deleted = routeResponses[index]
        deletionError = null
        routeResponses = routeResponses.filterNot { it.idRoute == idRoute }
        updateRouteData()

        viewModelScope.launch {
            val failure = try {
                if (api.deleteRoute(idRoute).isSuccessful) null
                else "Не удалось удалить маршрут"
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e("ROUTE_ERROR", "Удаление маршрута", e)
                "Нет соединения с сервером"
            }
            if (userId != uid) return@launch
            // Сохраняем изменения других маршрутов, сделанные во время запроса.
            if (failure != null && routeResponses.none { it.idRoute == idRoute }) {
                routeResponses = routeResponses.toMutableList().apply {
                    add(index.coerceAtMost(size), deleted)
                }
            } else if (failure == null) {
                routeResponses = routeResponses.filterNot { it.idRoute == idRoute }
                completedRouteIds = completedRouteIds?.minus(idRoute)
            }
            updateRouteData()
            deletionError = failure
        }
    }

    fun addPlace(
        idRoute: Int,
        idCustomPlace: Long,
        onSuccess: () -> Unit = {}
    ) {
        mutate(onSuccess) {
            api.addPlaceToRoute(idRoute, idCustomPlace)
        }
    }

    fun removePlace(idRoute: Int, idCustomPlace: Long) {
        mutate {
            api.removePlaceFromRoute(idRoute, idCustomPlace)
        }
    }

    fun reorderPlaces(
        idRoute: Int,
        orderedPlaceIds: List<Long>
    ) {
        mutate {
            api.reorderRoutePlaces(
                idRoute,
                orderedPlaceIds
            )
        }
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
                val response = api.reorderRoutePlaces(idRoute, order)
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

    /**
     * Общий шаблон выполнения запросов.
     * При успехе перезагружаем только маршруты.
     */
    var isMutating by mutableStateOf(false)
        private set

    private fun mutate(
        onSuccess: () -> Unit = {},
        request: suspend () -> Response<*>
    ) {
        if (isMutating) return
        val uid = userId ?: run {
            Log.e(
                "ROUTE_ERROR",
                "userId равен null! Пользователь не авторизован."
            )

            actionError = "Войдите в аккаунт"
            return
        }

        actionError = null
        isMutating = true
        viewModelScope.launch {
            try {
                val response = request()

                if (userId != uid) return@launch

                if (response.isSuccessful) {
                    loadRoutes()
                    onSuccess()
                } else {
                    val body = response.errorBody()?.string()

                    Log.e(
                        "ROUTE_ERROR",
                        "HTTP ${response.code()} | Body: $body"
                    )

                    actionError = when (response.code()) {
                        403 -> "Это не ваш маршрут"
                        404 -> "Маршрут или место не найдено"
                        409 -> "Место уже есть в маршруте"
                        else -> "Не удалось изменить маршрут. Попробуйте ещё раз."
                    }
                }

            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(
                    "ROUTE_ERROR",
                    "Исключение при запросе маршрута",
                    e
                )

                if (userId == uid) {
                    actionError = "Нет соединения с сервером"
                }
            } finally {
                isMutating = false
            }
        }
    }

    /**
     * Преобразуем ответ сервера в данные для интерфейса.
     */
    private fun toRouteData(route: RouteResponse): RouteData {
        val sorted = route.places.orEmpty()
            .sortedBy { it.position }

        val chain = sorted.joinToString(" → ") {
            getPlaceName(it.idCustomPlace)
        }

        return RouteData(
            id = route.idRoute,
            title = route.name,
            description = chain.ifEmpty {
                route.description.orEmpty()
            },
            placeIds = sorted.map { it.idCustomPlace }
        )
    }
}