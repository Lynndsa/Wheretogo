package com.example.wheretogo.ui.routes

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.wheretogo.data.model.RouteData
import com.example.wheretogo.data.remote.ApiService
import com.example.wheretogo.data.remote.RetrofitClient
import com.example.wheretogo.ui.theme.*
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch
import retrofit2.HttpException
import java.io.IOException

/** Сервер преобразует routes.is_public в publicRoute. Личные маршруты в каталог не попадают. */
internal suspend fun loadReadyRoutes(api: ApiService): List<RouteData> {
    val response = api.getPublicRoutes()
    if (!response.isSuccessful) throw HttpException(response)
    val routes = checkNotNull(response.body()) { "Отсутствует список маршрутов" }
    return routes.filter { it.publicRoute }.map { route ->
        RouteData(
            id = route.idRoute,
            title = route.name,
            description = route.description.orEmpty(),
            placeIds = route.places.orEmpty().sortedBy { it.position }.map { it.idCustomPlace }
        )
    }
}

/** Каталог живёт в пределах пункта меню и сохраняется при переходе к карточке места. */
class ReadyRoutesViewModel : ViewModel() {
    var routes by mutableStateOf<List<RouteData>>(emptyList())
        private set
    var loading by mutableStateOf(false)
        private set
    var error by mutableStateOf<String?>(null)
        private set

    init { reload() }

    fun reload() {
        if (loading) return
        loading = true
        error = null
        viewModelScope.launch {
            try {
                routes = loadReadyRoutes(RetrofitClient.apiService)
            } catch (e: CancellationException) {
                throw e
            } catch (e: HttpException) {
                error = "Не удалось загрузить маршруты. Код ответа — ${e.code()}."
            } catch (e: IOException) {
                error = "Не удалось связаться с сервером. Проверьте подключение к интернету."
            } catch (e: Exception) {
                error = "Не удалось прочитать список маршрутов."
            } finally {
                loading = false
            }
        }
    }
}

@Composable
fun ReadyRoutesScreen(
    routesViewModel: RoutesViewModel,
    catalog: ReadyRoutesViewModel = viewModel(),
    onPlaceClick: (Long) -> Unit
) {
    var selectedId by rememberSaveable { mutableStateOf<Int?>(null) }
    val listState = rememberLazyListState()
    val selected = catalog.routes.firstOrNull { it.id == selectedId }
    BackHandler(enabled = selected != null) { selectedId = null }

    Box(Modifier.fillMaxSize().background(BackgroundColor), contentAlignment = Alignment.Center) {
        when {
            catalog.loading -> CircularProgressIndicator(color = ButtonColor)
            catalog.error != null || catalog.routes.isEmpty() -> Column(
                modifier = Modifier.padding(AppDimens.RouteListPadding),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(AppDimens.RouteSpacing)
            ) {
                Text(
                    catalog.error ?: "Готовых маршрутов пока нет",
                    style = RouteEmptyTitleStyle,
                    color = if (catalog.error == null) ButtonColor else ErrorColor
                )
                Button(onClick = catalog::reload, colors = primaryButtonColors(), shape = AppShapes.Button) {
                    Text(if (catalog.error == null) "Обновить" else "Повторить", style = ProfileButtonStyle)
                }
            }
            selected != null -> RouteDetailScreen(
                routeId = selected.id,
                routesViewModel = routesViewModel,
                onBackClick = { selectedId = null },
                onPlaceClick = onPlaceClick,
                readyRoute = selected
            )
            else -> LazyColumn(
                state = listState,
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(AppDimens.RouteListPadding),
                verticalArrangement = Arrangement.spacedBy(AppDimens.RouteSpacing)
            ) {
                item {
                    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                        Text("Маршрутов: ${catalog.routes.size}", Modifier.weight(1f), style = RouteMetaStyle)
                        TextButton(onClick = catalog::reload) { Text("Обновить") }
                    }
                }
                items(catalog.routes, key = { it.id }) { route ->
                    RouteScreen(route, Modifier.clickable { selectedId = route.id },
                        completed = routesViewModel.isRouteCompleted(route.id))
                }
            }
        }
    }
}
