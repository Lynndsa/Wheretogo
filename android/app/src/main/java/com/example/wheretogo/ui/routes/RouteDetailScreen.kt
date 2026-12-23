package com.example.wheretogo.ui.routes

import android.util.Log
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.DirectionsWalk
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.Route
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import com.example.wheretogo.data.model.RouteData
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.core.os.ConfigurationCompat
import com.example.wheretogo.BuildConfig
import com.example.wheretogo.data.repository.RoutePoint
import com.example.wheretogo.data.repository.WalkingRoute
import com.example.wheretogo.ui.map.MapLibreView
import com.example.wheretogo.ui.theme.*
import java.util.Locale
import kotlinx.coroutines.CancellationException
import retrofit2.HttpException

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RouteDetailScreen(
    routeId: Int,
    routesViewModel: RoutesViewModel,
    onBackClick: () -> Unit
) = RouteDetailScreen(routeId, routesViewModel, onBackClick, null)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RouteDetailScreen(
    routeId: Int,
    routesViewModel: RoutesViewModel,
    onBackClick: () -> Unit,
    onPlaceClick: ((Long) -> Unit)?,
    readyRoute: RouteData? = null
) {
    val locale = ConfigurationCompat.getLocales(LocalConfiguration.current)[0] ?: Locale.ROOT
    // Публичный маршрут может отсутствовать в личном списке даже у вошедшего пользователя.
    val readOnly = readyRoute != null
    val route = readyRoute ?: routesViewModel.routes.find { it.id == routeId }
    val allPlaces = routesViewModel.allPlaces
    val actionError = if (readOnly) null else routesViewModel.actionError
    val optimizing = !readOnly && routesViewModel.optimizingRouteId != null

    var showAddPlaceDialog by remember(routeId) { mutableStateOf(false) }
    var editMode by rememberSaveable(routeId, readOnly) { mutableStateOf(false) }
    val editing = !readOnly && editMode
    var menuExpanded by remember(routeId) { mutableStateOf(false) }
    var confirmDelete by remember(routeId) { mutableStateOf(false) }
    var selectedPlaceId by remember(routeId) { mutableStateOf<Long?>(null) }

    LaunchedEffect(Unit) {
        if (routesViewModel.allPlaces.isEmpty()) {
            routesViewModel.loadAllPlaces()
        }
    }

    if (route == null) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(BackgroundColor),
            contentAlignment = Alignment.Center
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text("Маршрут не найден или был удален", color = ButtonColor)
                Spacer(Modifier.height(12.dp))
                Button(onClick = onBackClick) { Text("Назад") }
            }
        }
        return
    }

    // Сохраняем порядок остановок, заданный автором маршрута.
    val routePlaces = route.placeIds.map { placeId ->
        placeId to routesViewModel.getPlaceName(placeId)
    }

    val mapPlaces = route.placeIds.mapNotNull { placeId ->
        allPlaces.find { it.id == placeId }
    }
    val coordinates = mapPlaces.mapNotNull { place ->
        val lat = place.latitude ?: return@mapNotNull null
        val lon = place.longitude ?: return@mapNotNull null
        if (lat in -90.0..90.0 && lon in -180.0..180.0) RoutePoint(lon, lat) else null
    }
    val complete = coordinates.size == route.placeIds.size
    var walkingRoute by remember(routeId, coordinates, complete) { mutableStateOf<WalkingRoute?>(null) }
    var routingError by remember(routeId, coordinates, complete) { mutableStateOf<String?>(null) }
    var routingLoading by remember(routeId, coordinates, complete) { mutableStateOf(false) }
    var retry by remember(routeId) { mutableIntStateOf(0) }
    LaunchedEffect(routeId, coordinates, complete, retry) {
        if (!complete || coordinates.size < 2) return@LaunchedEffect
        routingLoading = true
        routingError = null
        try {
            walkingRoute = routesViewModel.calculateWalkingRoute(coordinates)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.e("ORS_ERROR", "Ошибка маршрутизации", e)
            if (e is HttpException) {
                Log.e("ORS_ERROR", "HTTP ${e.code()}: ${e.response()?.errorBody()?.string()}")
            }
            routingError = "Не удалось построить пешеходный маршрут"
        } finally {
            routingLoading = false
        }
    }
    val mapStyleUrl = remember {
        "https://api.maptiler.com/maps/base-v4/style.json?key=${BuildConfig.MAPTILER_API_KEY}"
    }

    val availablePlaces = if (readOnly) emptyList() else allPlaces.filter { it.id !in route.placeIds }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(BackgroundColor)
            .padding(
                start = 20.dp,
                end = 20.dp,
                top = 0.dp,
                bottom = 20.dp
            )
    )  {
        Column(
            modifier = Modifier.fillMaxSize()
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    if (editing) Text("Редактирование", color = ButtonColor, style = RouteCaptionStyle)
                    Text(route.title, maxLines = 2, overflow = TextOverflow.Ellipsis,
                        style = RouteHeadingStyle, color = ButtonColor)
                }
                if (readOnly) {
                    TextButton(onClick = onBackClick) { Text("К списку") }
                } else if (editing) {
                    IconButton(onClick = { editMode = false }, enabled = !optimizing) {
                        Icon(Icons.Default.Check, "Завершить редактирование", tint = ButtonColor)
                    }
                } else {
                    Box {
                        IconButton(onClick = { menuExpanded = true }, enabled = !optimizing) {
                            Icon(Icons.Default.MoreVert, "Меню маршрута", tint = ButtonColor)
                        }
                        DropdownMenu(expanded = menuExpanded, onDismissRequest = { menuExpanded = false }) {
                            DropdownMenuItem(text = { Text("Редактировать маршрут") },
                                leadingIcon = { Icon(Icons.Default.Edit, null) },
                                onClick = { menuExpanded = false; editMode = true })
                            DropdownMenuItem(text = { Text("Оптимизировать маршрут") },
                                leadingIcon = { Icon(Icons.Default.Route, null) },
                                enabled = !optimizing && !routingLoading && complete && walkingRoute != null && coordinates.size in 3..50,
                                onClick = { menuExpanded = false; routesViewModel.optimizeRoute(routeId) })
                            DropdownMenuItem(text = { Text("Удалить маршрут", color = ErrorColor) },
                                leadingIcon = { Icon(Icons.Default.Delete, null, tint = ErrorColor) },
                                onClick = { menuExpanded = false; confirmDelete = true })
                        }
                    }
                }
            }

            Spacer(Modifier.height(8.dp))

            if (actionError != null) {
                Text(
                    text = actionError,
                    color = ErrorColor,
                    style = RouteDescriptionStyle,
                    modifier = Modifier.padding(bottom = 8.dp)
                )
            }

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1.3f)
                    .clip(AppShapes.Card)
            ) {
                MapLibreView(
                    modifier = Modifier.fillMaxSize(),
                    styleUrl = mapStyleUrl,
                    places = mapPlaces,
                    onPlaceClick = { place ->
                        if (onPlaceClick != null) onPlaceClick(place.id) else selectedPlaceId = place.id
                    },
                    routeMode = true,
                    routeLine = walkingRoute?.points.orEmpty()
                )
            }

            when {
                !complete -> Text("Ожидание координат мест или координаты отсутствуют", color = ButtonColor, style = RouteMetaStyle)
                routingLoading -> Text("Построение маршрута…", color = ButtonColor)
                routingError != null -> Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(routingError.orEmpty(), modifier = Modifier.weight(1f), color = ErrorColor, style = RouteMetaStyle)
                    TextButton(onClick = { retry++ }) { Text("Повторить") }
                }
                walkingRoute != null -> walkingRoute?.let { result ->
                    val minutes = kotlin.math.ceil(result.durationSeconds / 60).toInt()
                    val duration = if (minutes >= 60) "${minutes / 60} ч ${minutes % 60} мин" else "$minutes мин"
                    Card(modifier = Modifier.fillMaxWidth().padding(top = 8.dp),
                        colors = CardDefaults.cardColors(containerColor = SurfaceColor),
                        shape = AppShapes.Card) {
                        Row(Modifier.fillMaxWidth().padding(vertical = 10.dp), verticalAlignment = Alignment.CenterVertically) {
                            Column(Modifier.weight(1f), horizontalAlignment = Alignment.CenterHorizontally) {
                                Icon(Icons.Default.DirectionsWalk, null, tint = ButtonColor)
                                Text(String.format(locale, "%.1f км", result.distanceMeters / 1000), color = ButtonColor, style = RouteTitleStyle)
                                Text("Расстояние", color = ButtonColor, style = RouteCaptionStyle)
                            }
                            Box(Modifier.width(1.dp).height(40.dp).background(ButtonColor.copy(alpha = 0.15f)))
                            Column(Modifier.weight(1f), horizontalAlignment = Alignment.CenterHorizontally) {
                                Icon(Icons.Default.Schedule, null, tint = ButtonColor)
                                Text(duration, color = ButtonColor, style = RouteTitleStyle)
                                Text("Пешком", color = ButtonColor, style = RouteCaptionStyle)
                            }
                        }
                    }
                }
            }
            if (!editing && route.placeIds.isNotEmpty()) {
                // Озвучка использует тот же порядок мест, что и карта.
                if (mapPlaces.size == route.placeIds.size) {
                    RouteAudioGuide(route.title, mapPlaces)
                } else {
                    Text("Ожидание описаний для аудиоэкскурсии", style = RouteMetaStyle)
                }
            }
            if (!editing) {
                RouteCompletionButton(route.id, routesViewModel)
            }
            if (optimizing) Text("Оптимизация маршрута…", color = ButtonColor, style = RouteMetaStyle)
            if (!readOnly) routesViewModel.optimizationFeedback?.takeIf { it.routeId == routeId }?.let { feedback ->
                Text(feedback.message, color = ButtonColor, style = RouteMetaStyle)
                if (feedback.canRetry) {
                    TextButton(
                        enabled = !optimizing && !editing && (feedback.orderToVerify != null ||
                            (!routingLoading && complete && walkingRoute != null && coordinates.size in 3..50)),
                        onClick = { routesViewModel.optimizeRoute(routeId) }
                    ) {
                        Text(if (feedback.orderToVerify != null) "Повторить проверку" else "Повторить")
                    }
                }
            }
            Spacer(Modifier.height(16.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Места маршрута · ${routePlaces.size}",
                    modifier = Modifier.weight(1f).padding(end = 8.dp),
                    style = RouteTitleStyle,
                    color = ButtonColor
                )

                if (editing) {
                    IconButton(enabled = !optimizing, onClick = { showAddPlaceDialog = true },
                        modifier = Modifier.size(40.dp).background(ButtonColor, CircleShape)) {
                        Icon(Icons.Default.Add, "Добавить место", tint = SurfaceColor)
                    }
                }

            }

            Spacer(Modifier.height(8.dp))

            if (routePlaces.isEmpty()) {
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth(),
                    contentAlignment = Alignment.Center
                ) {
                    LazyColumn(verticalArrangement = Arrangement.spacedBy(AppDimens.RouteSpacing)) {
                        if (readOnly && route.description.isNotBlank()) {
                            item { Text(route.description, style = RouteDescriptionStyle) }
                        }
                        item { Text("В этом маршруте пока нет мест", style = RouteDescriptionStyle) }
                    }
                }
            } else {
                LazyColumn(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    if (readOnly && route.description.isNotBlank()) {
                        item { Text(route.description, style = RouteDescriptionStyle) }
                    }
                    itemsIndexed(routePlaces, key = { _, item -> item.first }) { index, (placeId, placeName) ->
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = AppShapes.Card,
                            colors = CardDefaults.cardColors(containerColor = SurfaceColor)
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(32.dp)
                                        .background(ButtonColor, CircleShape),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = (index + 1).toString(),
                                        color = SurfaceColor,
                                        style = RouteStopStyle
                                    )
                                }
                                Spacer(Modifier.width(12.dp))
                                Text(
                                    text = placeName,
                                    style = RouteDescriptionStyle,
                                    color = ButtonColor,
                                    modifier = Modifier.weight(1f)
                                )
                                IconButton(
                                    enabled = !optimizing,
                                    onClick = {
                                        if (editing) routesViewModel.removePlace(route.id, placeId)
                                        else if (onPlaceClick != null) onPlaceClick(placeId)
                                        else selectedPlaceId = placeId
                                    }
                                ) {
                                    Icon(
                                        imageVector = if (editing) Icons.Default.Delete else Icons.Default.Visibility,
                                        contentDescription = if (editing) "Удалить из маршрута" else "Информация о месте",
                                        tint = if (editing) ErrorColor else ButtonColor
                                    )
                                }
                            }
                        }
                    }
                }
            }

        }
    }

    if (!readOnly && confirmDelete) {
        AlertDialog(onDismissRequest = { confirmDelete = false },
            title = { Text("Удалить маршрут?") },
            text = { Text("Маршрут будет удалён. Сами достопримечательности останутся в приложении.") },
            confirmButton = { TextButton(onClick = { confirmDelete = false; routesViewModel.deleteRoute(route.id); onBackClick() }) { Text("Удалить", color = ErrorColor) } },
            dismissButton = { TextButton(onClick = { confirmDelete = false }) { Text("Отмена") } })
    }
    selectedPlaceId?.let { id ->
        val place = allPlaces.find { it.id == id }
        AlertDialog(onDismissRequest = { selectedPlaceId = null },
            title = { Text(place?.name ?: routesViewModel.getPlaceName(id)) },
            text = { Column { Text(place?.address.orEmpty()); Text(place?.description?.take(350).orEmpty()) } },
            confirmButton = { TextButton(onClick = { selectedPlaceId = null }) { Text("Закрыть") } })
    }

    if (!readOnly && showAddPlaceDialog) {
        AddPlaceBottomSheet(
            availablePlaces = availablePlaces,
            actionError = actionError,
            busy = routesViewModel.isMutating || routesViewModel.isLoading,
            onAddPlace = { place -> routesViewModel.addPlace(route.id, place.id) },
            onDismiss = { showAddPlaceDialog = false }
        )
    }
}


/** Отметка прохождения доступна и для публичных маршрутов. */
@Composable
private fun RouteCompletionButton(routeId: Int, viewModel: RoutesViewModel) {
    val known = viewModel.completedRouteIds != null
    val completed = viewModel.isRouteCompleted(routeId)
    val busy = viewModel.completionBusy
    Column(Modifier.fillMaxWidth()) {
        Button(
            onClick = {
                if (known) viewModel.toggleRouteCompleted(routeId)
                else viewModel.loadCompletedRoutes()
            },
            enabled = !busy,
            modifier = Modifier.fillMaxWidth().padding(top = 8.dp),
            colors = primaryButtonColors(),
            shape = AppShapes.Button
        ) {
            if (completed) {
                Icon(Icons.Default.Check, contentDescription = null)
                Spacer(Modifier.width(8.dp))
            }
            Text(when {
                busy -> "Обновление статуса…"
                !known -> "Загрузить статус прохождения"
                completed -> "Маршрут пройден · Отменить"
                else -> "Отметить пройденным"
            })
        }
        viewModel.completionError?.let {
            Text(it, color = ErrorColor, style = RouteMetaStyle)
        }
    }
}
