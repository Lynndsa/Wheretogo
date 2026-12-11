package com.example.wheretogo.ui.routes

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.wheretogo.BuildConfig
import com.example.wheretogo.data.repository.RoutePoint
import com.example.wheretogo.data.repository.WalkingRoute
import kotlinx.coroutines.CancellationException
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.ui.platform.LocalConfiguration
import androidx.core.os.ConfigurationCompat
import androidx.compose.runtime.mutableIntStateOf
import android.util.Log
import retrofit2.HttpException
import java.util.Locale
import com.example.wheretogo.ui.map.MapLibreView
import com.example.wheretogo.ui.theme.BackgroundColor
import com.example.wheretogo.ui.theme.ButtonColor

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RouteDetailScreen(
    routeId: Int,
    routesViewModel: RoutesViewModel,
    onBackClick: () -> Unit
) {
    val locale = ConfigurationCompat.getLocales(LocalConfiguration.current)[0] ?: Locale.ROOT
    val route = routesViewModel.routes.find { it.id == routeId }
    val allPlaces = routesViewModel.allPlaces
    val actionError = routesViewModel.actionError
    val optimizing = routesViewModel.optimizingRouteId != null

    var showAddPlaceDialog by remember { mutableStateOf(false) }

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

    // Places currently in this route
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

    // Places available to add (not yet in route)
    val availablePlaces = allPlaces.filter { it.id !in route.placeIds }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(BackgroundColor)
            .padding(20.dp)
    ) {
        Column(
            modifier = Modifier.fillMaxSize()
        ) {
            Text(
                text = route.title,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
                fontSize = 22.sp,
                fontWeight = FontWeight.Bold,
                color = ButtonColor
            )

            Spacer(Modifier.height(8.dp))

            if (actionError != null) {
                Text(
                    text = actionError,
                    color = Color.Red,
                    fontSize = 14.sp,
                    modifier = Modifier.padding(bottom = 8.dp)
                )
            }

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1.3f)
                    .clip(RoundedCornerShape(20.dp))
            ) {
                MapLibreView(
                    modifier = Modifier.fillMaxSize(),
                    styleUrl = mapStyleUrl,
                    places = mapPlaces,
                    routeMode = true,
                    routeLine = walkingRoute?.points.orEmpty()
                )
            }

            when {
                !complete -> Text("Ожидание координат мест или координаты отсутствуют", color = ButtonColor, fontSize = 13.sp)
                routingLoading -> Text("Построение маршрута…", color = ButtonColor)
                routingError != null -> Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(routingError.orEmpty(), modifier = Modifier.weight(1f), color = Color.Red, fontSize = 13.sp)
                    TextButton(onClick = { retry++ }) { Text("Повторить") }
                }
                walkingRoute != null -> walkingRoute?.let { result ->
                    Text(String.format(locale, "%.1f км  ·  %d мин пешком", result.distanceMeters / 1000, kotlin.math.ceil(result.durationSeconds / 60).toInt()),
                        color = ButtonColor, fontWeight = FontWeight.SemiBold, modifier = Modifier.padding(top = 8.dp))
                }
            }
            OutlinedButton(
                onClick = { routesViewModel.optimizeRoute(routeId) },
                enabled = !optimizing && !routingLoading && complete && walkingRoute != null && coordinates.size in 3..50,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(if (optimizing) "Оптимизация…" else "Оптимизировать маршрут")
            }
            routesViewModel.optimizationMessage?.let {
                Text(it, color = ButtonColor, fontSize = 13.sp)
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
                    fontSize = 16.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = ButtonColor
                )

                Button(
                    enabled = !optimizing,
                    onClick = { showAddPlaceDialog = true }
                ) {
                    Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("Добавить")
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
                    Text("В этом маршруте пока нет мест", color = ButtonColor, fontSize = 15.sp)
                }
            } else {
                LazyColumn(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    itemsIndexed(routePlaces, key = { _, item -> item.first }) { index, (placeId, placeName) ->
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(12.dp),
                            colors = CardDefaults.cardColors(containerColor = Color.White)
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
                                        color = Color.White,
                                        fontWeight = FontWeight.SemiBold,
                                        fontSize = 14.sp
                                    )
                                }
                                Spacer(Modifier.width(12.dp))
                                Text(
                                    text = placeName,
                                    fontSize = 14.sp,
                                    color = ButtonColor,
                                    modifier = Modifier.weight(1f)
                                )
                                IconButton(
                                    enabled = !optimizing,
                                    onClick = {
                                        routesViewModel.removePlace(route.id, placeId)
                                    }
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Delete,
                                        contentDescription = "Удалить из маршрута",
                                        tint = Color(0xFFE53935)
                                    )
                                }
                            }
                        }
                    }
                }
            }

            Spacer(Modifier.height(16.dp))

            OutlinedButton(
                enabled = !optimizing,
                onClick = {
                    routesViewModel.deleteRoute(route.id)
                    onBackClick()
                },
                border = BorderStroke(1.dp, Color(0xFFE53935)),
                colors = ButtonDefaults.outlinedButtonColors(contentColor = Color(0xFFE53935)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Удалить маршрут")
            }
        }
    }

    if (showAddPlaceDialog) {
        AddPlaceBottomSheet(
            availablePlaces = availablePlaces,
            actionError = actionError,
            onAddPlace = { place -> routesViewModel.addPlace(route.id, place.id) },
            onDismiss = { showAddPlaceDialog = false }
        )
    }
}
