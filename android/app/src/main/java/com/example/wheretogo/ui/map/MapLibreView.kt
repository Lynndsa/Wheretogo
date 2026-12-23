
package com.example.wheretogo.ui.map

import android.Manifest
import android.content.pm.PackageManager
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Text
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.TextButton
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import androidx.core.graphics.toColorInt
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.example.wheretogo.data.model.PlaceItem
import org.maplibre.android.MapLibre
import org.maplibre.android.camera.CameraPosition
import org.maplibre.android.camera.CameraUpdateFactory
import org.maplibre.android.geometry.LatLng
import org.maplibre.android.location.LocationComponentActivationOptions
import org.maplibre.android.location.modes.CameraMode
import org.maplibre.android.location.modes.RenderMode
import org.maplibre.android.maps.MapLibreMap
import org.maplibre.android.maps.MapView
import org.maplibre.android.style.expressions.Expression
import org.maplibre.android.style.layers.CircleLayer
import org.maplibre.android.style.layers.Property.TEXT_ANCHOR_TOP
import org.maplibre.android.style.layers.PropertyFactory.circleColor
import org.maplibre.android.style.layers.PropertyFactory.circleRadius
import org.maplibre.android.style.layers.PropertyFactory.circleStrokeColor
import org.maplibre.android.style.layers.PropertyFactory.circleStrokeWidth
import org.maplibre.android.style.layers.PropertyFactory.textAllowOverlap
import org.maplibre.android.style.layers.PropertyFactory.textAnchor
import org.maplibre.android.style.layers.PropertyFactory.textColor
import org.maplibre.android.style.layers.PropertyFactory.textField
import org.maplibre.android.style.layers.PropertyFactory.textHaloColor
import org.maplibre.android.style.layers.PropertyFactory.textHaloWidth
import org.maplibre.android.style.layers.PropertyFactory.textIgnorePlacement
import org.maplibre.android.style.layers.PropertyFactory.textOffset
import org.maplibre.android.style.layers.PropertyFactory.textOptional
import org.maplibre.android.style.layers.PropertyFactory.textSize
import org.maplibre.android.style.layers.SymbolLayer
import org.maplibre.android.style.sources.GeoJsonOptions
import org.maplibre.android.style.sources.GeoJsonSource
import org.maplibre.geojson.Feature
import org.maplibre.geojson.FeatureCollection
import org.maplibre.geojson.Point
import org.maplibre.geojson.LineString
import org.maplibre.android.style.layers.LineLayer
import org.maplibre.android.style.layers.PropertyFactory.lineColor
import org.maplibre.android.style.layers.PropertyFactory.lineWidth
import org.maplibre.android.style.layers.PropertyFactory.lineCap
import org.maplibre.android.style.layers.PropertyFactory.lineJoin
import org.maplibre.android.geometry.LatLngBounds
import com.example.wheretogo.data.repository.RoutePoint
import kotlin.math.asin
import kotlin.math.cos
import kotlin.math.pow
import kotlin.math.sin
import kotlin.math.sqrt

// Идентификаторы источника данных и слоёв карты.
private const val PLACES_SOURCE = "places-source"
private const val PLACES_LAYER = "places-layer"
private const val LABELS_LAYER = "places-labels-layer"
private const val CLUSTER_LAYER = "places-cluster-layer"
private const val CLUSTER_COUNT_LAYER = "places-cluster-count-layer"

// Начальные координаты карты.
private const val DEFAULT_LATITUDE = 59.9386
private const val DEFAULT_LONGITUDE = 30.3141

// Ограничения радиуса видимой области.
private const val MIN_RADIUS_METERS = 1000
private const val MAX_RADIUS_METERS = 50000
private const val DUPLICATE_DISTANCE_METERS = 30.0

// Настройки кластеризации.
private const val CLUSTER_RADIUS = 60
private const val CLUSTER_MAX_ZOOM = 14
private const val ROUTE_CLUSTER_MAX_ZOOM = 21
private const val ROUTE_SOURCE_MAX_ZOOM = 22
private const val SMALL_CLUSTER_LIMIT = 10
private const val LARGE_CLUSTER_LIMIT = 50

// Размеры и оформление кластеров.
private const val SMALL_CLUSTER_RADIUS = 16f
private const val MEDIUM_CLUSTER_RADIUS = 22f
private const val LARGE_CLUSTER_RADIUS = 28f
private const val CLUSTER_STROKE_WIDTH = 2f
private const val CLUSTER_TEXT_SIZE = 13f

// Оформление одиночных точек.
private const val PLACE_RADIUS = 8f
private const val PLACE_STROKE_WIDTH = 2f
private const val PLACE_LABEL_TEXT_SIZE = 12f
private const val PLACE_LABEL_HALO_WIDTH = 1.5f

// Анимация приближения к кластеру.
private const val CLUSTER_ZOOM_INCREMENT = 2.0
private const val CLUSTER_ANIMATION_DURATION_MS = 400

// Расчёт расстояния.
private const val EARTH_RADIUS_METERS = 6_371_000.0
private const val MIN_LATITUDE = -90.0
private const val MAX_LATITUDE = 90.0
private const val MIN_LONGITUDE = -180.0
private const val MAX_LONGITUDE = 180.0
private const val ROUTE_SINGLE_POINT_ZOOM = 15.0
private const val ROUTE_CAMERA_PADDING = 48
private const val ROUTE_OUTLINE_WIDTH = 8f
private const val ROUTE_LINE_WIDTH = 5f
private const val ROUTE_MARKER_RADIUS = 13f
private const val ROUTE_LABEL_SIZE = 13f
private const val MIN_ROUTE_LINE_POINTS = 2

/**
 * Компонент карты на основе MapLibre.
 *
 * Компонент не загружает данные с сервера и не запрашивает разрешения.
 * Данные и события передаются через параметры и callback-функции.
 */
@Suppress("LongParameterList")
@Composable
fun MapLibreView(
    modifier: Modifier = Modifier,
    styleUrl: String,
    places: List<PlaceItem> = emptyList(),
    initialCenter: LatLng = LatLng(
        DEFAULT_LATITUDE,
        DEFAULT_LONGITUDE
    ),
    initialZoom: Double = 11.0,
    isLocationGranted: Boolean = false,
    onCameraCenterChanged: (LatLng, Int) -> Unit = { _, _ -> },
    onPlaceClick: (PlaceItem) -> Unit = {},
    onMapClick: () -> Unit = {},
    routeMode: Boolean = false,
    routeLine: List<RoutePoint> = emptyList()
) {
    if (LocalInspectionMode.current) {
        MapPreview(modifier)
        return
    }

    val currentOnPlaceClick by rememberUpdatedState(onPlaceClick)
    val currentOnMapClick by rememberUpdatedState(onMapClick)
    val currentOnCameraCenterChanged by rememberUpdatedState(onCameraCenterChanged)

    var displayedPlaces by remember {
        mutableStateOf(emptyList<PlaceItem>())
    }
    val currentDisplayedPlaces by rememberUpdatedState(displayedPlaces)

    val state = rememberMapState(MapSettings(styleUrl, initialCenter, initialZoom, routeMode))
    val map = state.map
    val styleReady = state.styleReady
    val mapView = state.view
    MapLifecycleEffect(LocalLifecycleOwner.current, mapView)

    LaunchedEffect(places, styleReady, map, routeMode) {
        if (styleReady) {
            displayedPlaces = updatePlaces(
                map = map,
                places = places,
                routeMode = routeMode
            )
        }
    }

    RouteEffects(mapView, map, styleReady, RouteData(places, routeLine, routeMode))

    var group by remember(places) { mutableStateOf(emptyList<Pair<Int, PlaceItem>>()) }
    val showGroup by rememberUpdatedState<(List<Pair<Int, PlaceItem>>) -> Unit> { group = it }
    if (group.isNotEmpty()) {
        RouteGroupDialog(group, { group = emptyList() }, currentOnPlaceClick)
    }

    MapListenerEffects(
        map, styleReady, { currentDisplayedPlaces },
        if (routeMode) ({ stops -> showGroup(stops) }) else null,
        MapCallbacks(
            { currentOnPlaceClick(it) },
            { currentOnMapClick() },
            { center, radius -> currentOnCameraCenterChanged(center, radius) }
        )
    )
    LocationEffect(map, styleReady, isLocationGranted)

    AndroidView(
        factory = { mapView },
        modifier = modifier.fillMaxSize()
    )
}

@Composable
private fun RouteGroupDialog(
    group: List<Pair<Int, PlaceItem>>,
    onDismiss: () -> Unit,
    onPlaceClick: (PlaceItem) -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Остановки маршрута") },
        text = {
            LazyColumn {
                items(group) { (number, place) ->
                    TextButton(onClick = {
                        onDismiss()
                        onPlaceClick(place)
                    }) { Text("№ $number · ${place.name.orEmpty()}") }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) { Text("Закрыть") }
        }
    )
}

private data class MapSettings(
    val styleUrl: String,
    val initialCenter: LatLng,
    val initialZoom: Double,
    val routeMode: Boolean
)

private class MapState(val view: MapView, val readiness: MapReadiness) {
    val map get() = readiness.map
    val styleReady get() = readiness.styleReady
}

private class MapReadiness {
    var map by mutableStateOf<MapLibreMap?>(null)
    var styleReady by mutableStateOf(false)
}

@Composable
private fun rememberMapState(settings: MapSettings): MapState {
    val context = LocalContext.current
    return remember {
        MapLibre.getInstance(context)
        MapLibre.setConnected(true)
        val readiness = MapReadiness()
        val view = createMapView(
            context, settings,
            onMapReady = { readiness.map = it },
            onStyleReady = { readiness.styleReady = true }
        )
        MapState(view, readiness)
    }
}

private data class RouteData(
    val places: List<PlaceItem>,
    val line: List<RoutePoint>,
    val enabled: Boolean
)

private data class MapCallbacks(
    val onPlaceClick: (PlaceItem) -> Unit,
    val onMapClick: () -> Unit,
    val onCameraCenterChanged: (LatLng, Int) -> Unit
)

@Composable
private fun RouteEffects(mapView: MapView, map: MapLibreMap?, styleReady: Boolean, route: RouteData) {
    LaunchedEffect(route.line, styleReady, map, route.enabled) {
        if (route.enabled && styleReady) updateRouteLine(map, route.line)
    }
    LaunchedEffect(route.places, route.line, styleReady, map, route.enabled) {
        if (map != null && route.enabled && styleReady) {
            fitRouteCamera(mapView, map, route)
        }
    }
}

private fun updateRouteLine(map: MapLibreMap?, routeLine: List<RoutePoint>) {
    val features = if (routeLine.size >= MIN_ROUTE_LINE_POINTS) {
        listOf(Feature.fromGeometry(LineString.fromLngLats(
            routeLine.map { Point.fromLngLat(it.longitude, it.latitude) }
        )))
    } else emptyList()
    map?.style?.getSourceAs<GeoJsonSource>("walking-source")
        ?.setGeoJson(FeatureCollection.fromFeatures(features))
}

private fun hasValidCoordinates(place: PlaceItem): Boolean {
    val lat = place.latitude
    val lon = place.longitude

    return lat != null && lon != null &&
            lat in MIN_LATITUDE..MAX_LATITUDE &&
            lon in MIN_LONGITUDE..MAX_LONGITUDE
}

private fun fitRouteCamera(mapView: MapView, map: MapLibreMap, route: RouteData) {
    val points = (route.places.filter(::hasValidCoordinates).map {
        LatLng(it.latitude!!, it.longitude!!)
    } + route.line.map { LatLng(it.latitude, it.longitude) }).distinct()
    if (points.isEmpty()) return
    mapView.post {
        if (mapView.width > 0 && mapView.height > 0) {
            val update = if (points.size == 1) {
                CameraUpdateFactory.newLatLngZoom(points.first(), ROUTE_SINGLE_POINT_ZOOM)
            } else {
                CameraUpdateFactory.newLatLngBounds(
                    LatLngBounds.Builder().includes(points).build(), ROUTE_CAMERA_PADDING
                )
            }
            map.moveCamera(update)
        }
    }
}

@Composable
private fun MapListenerEffects(
    map: MapLibreMap?, styleReady: Boolean,
    displayedPlaces: () -> List<PlaceItem>,
    onRouteGroup: ((List<Pair<Int, PlaceItem>>) -> Unit)?, callbacks: MapCallbacks
) {
    LaunchedEffect(styleReady, map) {
        val currentMap = map ?: return@LaunchedEffect
        if (!styleReady) return@LaunchedEffect
        registerMapClickListener(
            currentMap, displayedPlaces, onRouteGroup, callbacks.onPlaceClick, callbacks.onMapClick
        )
    }
    LaunchedEffect(styleReady, map) {
        val currentMap = map ?: return@LaunchedEffect
        if (!styleReady) return@LaunchedEffect
        registerCameraIdleListener(currentMap) {
            callbacks.onCameraCenterChanged(it.first, it.second)
        }
    }
}

@Composable
private fun LocationEffect(map: MapLibreMap?, styleReady: Boolean, isLocationGranted: Boolean) {
    val context = LocalContext.current
    LaunchedEffect(isLocationGranted, styleReady, map) {
        val currentMap = map ?: return@LaunchedEffect
        if (!styleReady || !isLocationGranted) return@LaunchedEffect
        enableLocationComponent(currentMap, context)
    }
}

@Composable
private fun MapPreview(modifier: Modifier) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(Color.LightGray),
        contentAlignment = Alignment.Center
    ) {
        Text(text = "Map Preview")
    }
}

private fun createMapView(
    context: android.content.Context,
    settings: MapSettings,
    onMapReady: (MapLibreMap) -> Unit,
    onStyleReady: () -> Unit
): MapView {
    return MapView(context).apply {
        onCreate(null)

        getMapAsync { map ->
            onMapReady(map)

            map.cameraPosition = CameraPosition.Builder()
                .target(settings.initialCenter)
                .zoom(settings.initialZoom)
                .build()

            map.setStyle(settings.styleUrl) { style ->
                configureMapStyle(style, settings.routeMode)
                onStyleReady()
            }
        }
    }
}

private fun configureMapStyle(
    style: org.maplibre.android.maps.Style,
    routeMode: Boolean
) {
    if (routeMode) {
        style.addSource(GeoJsonSource("walking-source"))
        style.addLayer(LineLayer("walking-outline", "walking-source").withProperties(
            lineColor("#FFFFFF"), lineWidth(ROUTE_OUTLINE_WIDTH),
            lineCap("round"), lineJoin("round")))
        style.addLayer(LineLayer("walking-line", "walking-source").withProperties(
            lineColor("#315D46"), lineWidth(ROUTE_LINE_WIDTH),
            lineCap("round"), lineJoin("round")))
    }
    style.addSource(
        GeoJsonSource(
            PLACES_SOURCE,
            GeoJsonOptions()
                .withCluster(true)
                .withClusterRadius(CLUSTER_RADIUS)
                .withClusterMaxZoom(if (routeMode) ROUTE_CLUSTER_MAX_ZOOM else CLUSTER_MAX_ZOOM)
                .apply { if (routeMode) withMaxZoom(ROUTE_SOURCE_MAX_ZOOM) }
        )
    )

    addClusterLayers(style)
    if (routeMode) {
        val singleStop = Expression.not(Expression.has("point_count"))
        style.addLayer(CircleLayer(PLACES_LAYER, PLACES_SOURCE).withFilter(singleStop).withProperties(
            circleRadius(ROUTE_MARKER_RADIUS), circleColor("#315D46"),
            circleStrokeColor("#FFFFFF"), circleStrokeWidth(PLACE_STROKE_WIDTH)))
        style.addLayer(SymbolLayer(LABELS_LAYER, PLACES_SOURCE).withFilter(singleStop).withProperties(
            textField(Expression.get("number")), textSize(ROUTE_LABEL_SIZE), textColor("#FFFFFF"),
            textAllowOverlap(true), textIgnorePlacement(true)))
    } else {
        addPlaceLayers(style)
    }
}

private fun addClusterLayers(
    style: org.maplibre.android.maps.Style
) {
    val isCluster = Expression.has("point_count")

    style.addLayer(
        CircleLayer(CLUSTER_LAYER, PLACES_SOURCE)
            .withFilter(isCluster)
            .withProperties(
                circleColor(
                    Expression.step(
                        Expression.get("point_count"),
                        Expression.color("#42A5F5".toColorInt()),
                        Expression.stop(
                            SMALL_CLUSTER_LIMIT,
                            Expression.color("#FB8C00".toColorInt())
                        ),
                        Expression.stop(
                            LARGE_CLUSTER_LIMIT,
                            Expression.color("#E53935".toColorInt())
                        )
                    )
                ),
                circleRadius(
                    Expression.step(
                        Expression.get("point_count"),
                        Expression.literal(SMALL_CLUSTER_RADIUS),
                        Expression.stop(
                            SMALL_CLUSTER_LIMIT,
                            MEDIUM_CLUSTER_RADIUS
                        ),
                        Expression.stop(
                            LARGE_CLUSTER_LIMIT,
                            LARGE_CLUSTER_RADIUS
                        )
                    )
                ),
                circleStrokeWidth(CLUSTER_STROKE_WIDTH),
                circleStrokeColor("#FFFFFF")
            )
    )

    style.addLayer(
        SymbolLayer(CLUSTER_COUNT_LAYER, PLACES_SOURCE)
            .withFilter(isCluster)
            .withProperties(
                textField(
                    Expression.toString(
                        Expression.get("point_count_abbreviated")
                    )
                ),
                textSize(CLUSTER_TEXT_SIZE),
                textColor("#FFFFFF"),
                textAllowOverlap(true),
                textIgnorePlacement(true)
            )
    )
}

private fun addPlaceLayers(
    style: org.maplibre.android.maps.Style
) {
    val isNotCluster = Expression.not(
        Expression.has("point_count")
    )

    style.addLayer(
        CircleLayer(PLACES_LAYER, PLACES_SOURCE)
            .withFilter(isNotCluster)
            .withProperties(
                circleRadius(PLACE_RADIUS),
                circleColor("#E53935"),
                circleStrokeWidth(PLACE_STROKE_WIDTH),
                circleStrokeColor("#FFFFFF")
            )
    )

    style.addLayer(
        SymbolLayer(LABELS_LAYER, PLACES_SOURCE)
            .withFilter(isNotCluster)
            .withProperties(
                textField(Expression.get("title")),
                textSize(PLACE_LABEL_TEXT_SIZE),
                textColor("#212121"),
                textHaloColor("#FFFFFF"),
                textHaloWidth(PLACE_LABEL_HALO_WIDTH),
                textAnchor(TEXT_ANCHOR_TOP),
                textOffset(arrayOf(0f, 1f)),
                textOptional(true)
            )
    )
}

@Composable
private fun MapLifecycleEffect(
    lifecycleOwner: androidx.lifecycle.LifecycleOwner,
    mapView: MapView
) {
    DisposableEffect(lifecycleOwner, mapView) {
        val observer = LifecycleEventObserver { _, event ->
            when (event) {
                Lifecycle.Event.ON_START -> mapView.onStart()
                Lifecycle.Event.ON_RESUME -> mapView.onResume()
                Lifecycle.Event.ON_PAUSE -> mapView.onPause()
                Lifecycle.Event.ON_STOP -> mapView.onStop()
                Lifecycle.Event.ON_DESTROY -> mapView.onDestroy()
                else -> Unit
            }
        }

        lifecycleOwner.lifecycle.addObserver(observer)

        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
        }
    }
}

private fun updatePlaces(
    map: MapLibreMap?,
    places: List<PlaceItem>,
    routeMode: Boolean = false
): List<PlaceItem> {
    val uniquePlaces = if (routeMode) {
        places.filter(::hasValidCoordinates)
    } else {
        removeDuplicatePlaces(places)
    }

    val features = uniquePlaces.mapIndexed { index, place ->
        Feature.fromGeometry(
            Point.fromLngLat(
                place.longitude!!,
                place.latitude!!
            )
        ).apply {
            addNumberProperty("index", index)
            addStringProperty("number", (places.indexOf(place) + 1).toString())
            addStringProperty("title", place.name ?: "")
        }
    }

    map?.style
        ?.getSourceAs<GeoJsonSource>(PLACES_SOURCE)
        ?.setGeoJson(
            FeatureCollection.fromFeatures(features)
        )

    return uniquePlaces
}

private fun removeDuplicatePlaces(
    places: List<PlaceItem>
): List<PlaceItem> {
    val uniquePlaces = mutableListOf<PlaceItem>()

    places.forEach { place ->
        val latitude = place.latitude ?: return@forEach
        val longitude = place.longitude ?: return@forEach
        val title = place.name
            ?.trim()
            ?.lowercase()
            ?.takeIf { it.isNotEmpty() }
            ?: return@forEach

        val isDuplicate = uniquePlaces.any { existing ->
            val existingTitle = existing.name
                ?.trim()
                ?.lowercase()

            if (existingTitle != title) {
                false
            } else {
                val existingLatitude = existing.latitude ?: return@any false
                val existingLongitude = existing.longitude ?: return@any false

                distanceMeters(
                    latitude,
                    longitude,
                    existingLatitude,
                    existingLongitude
                ) <= DUPLICATE_DISTANCE_METERS
            }
        }

        if (!isDuplicate) {
            uniquePlaces.add(place)
        }
    }

    return uniquePlaces
}

private fun registerMapClickListener(
    map: MapLibreMap,
    displayedPlaces: () -> List<PlaceItem>,
    onRouteGroup: ((List<Pair<Int, PlaceItem>>) -> Unit)?,
    onPlaceClick: (PlaceItem) -> Unit,
    onMapClick: () -> Unit
) {
    map.addOnMapClickListener { latLng ->
        val screenPoint = map.projection.toScreenLocation(latLng)

        val cluster = map.queryRenderedFeatures(
            screenPoint,
            CLUSTER_LAYER
        ).firstOrNull()

        if (cluster != null) {
            val center = cluster.geometry() as? Point
            if (onRouteGroup != null) {
                val source = map.style?.getSourceAs<GeoJsonSource>(PLACES_SOURCE)
                val count = cluster.getNumberProperty("point_count").toLong()
                val leaves = source?.getClusterLeaves(cluster, count, 0L)?.features().orEmpty()
                if (leaves.isNotEmpty() && (leaves.map { it.geometry() }.distinct().size == 1 ||
                        map.cameraPosition.zoom >= map.maxZoomLevel - 1)) {
                    val stops = leaves.mapNotNull { leaf ->
                        val index = leaf.getNumberProperty("index").toInt()
                        displayedPlaces().getOrNull(index)?.let { leaf.getStringProperty("number").toInt() to it }
                    }.sortedBy { it.first }
                    if (stops.isNotEmpty()) {
                        onRouteGroup(stops)
                        return@addOnMapClickListener true
                    }
                }
            }
            zoomIntoCluster(map, center?.let { LatLng(it.latitude(), it.longitude()) } ?: latLng)
            return@addOnMapClickListener true
        }

        val hit = map.queryRenderedFeatures(
            screenPoint,
            PLACES_LAYER
        ).firstOrNull()

        val index = hit
            ?.getNumberProperty("index")
            ?.toInt()

        if (index != null) {
            displayedPlaces()
                .getOrNull(index)
                ?.let(onPlaceClick)

            true
        } else {
            onMapClick()
            false
        }
    }
}

private fun zoomIntoCluster(
    map: MapLibreMap,
    latLng: LatLng
) {
    val zoom = map.cameraPosition.zoom + CLUSTER_ZOOM_INCREMENT

    map.animateCamera(
        CameraUpdateFactory.newLatLngZoom(latLng, zoom),
        CLUSTER_ANIMATION_DURATION_MS
    )
}

private fun registerCameraIdleListener(
    map: MapLibreMap,
    onCameraCenterChanged: (Pair<LatLng, Int>) -> Unit
) {
    map.addOnCameraIdleListener {
        val center = map.cameraPosition.target
            ?: return@addOnCameraIdleListener

        val bounds = map.projection.visibleRegion.latLngBounds

        val radiusMeters = center
            .distanceTo(bounds.northEast)
            .toInt()
            .coerceIn(
                MIN_RADIUS_METERS,
                MAX_RADIUS_METERS
            )

        onCameraCenterChanged(center to radiusMeters)
    }
}

private fun enableLocationComponent(
    map: MapLibreMap,
    context: android.content.Context
) {
    val style = map.style ?: return

    val hasFinePermission = ContextCompat.checkSelfPermission(
        context,
        Manifest.permission.ACCESS_FINE_LOCATION
    ) == PackageManager.PERMISSION_GRANTED

    val hasCoarsePermission = ContextCompat.checkSelfPermission(
        context,
        Manifest.permission.ACCESS_COARSE_LOCATION
    ) == PackageManager.PERMISSION_GRANTED

    if (!hasFinePermission && !hasCoarsePermission) {
        return
    }

    try {
        val locationComponent = map.locationComponent

        if (!locationComponent.isLocationComponentActivated) {
            locationComponent.activateLocationComponent(
                LocationComponentActivationOptions.builder(
                    context,
                    style
                ).build()
            )
        }

        locationComponent.isLocationComponentEnabled = true
        locationComponent.cameraMode = CameraMode.TRACKING
        locationComponent.renderMode = RenderMode.NORMAL
    } catch (_: Exception) {
        // Геолокация недоступна — карта продолжает работать.
    }
}

// Расстояние между двумя координатами в метрах.
private fun distanceMeters(
    lat1: Double,
    lon1: Double,
    lat2: Double,
    lon2: Double
): Double {
    val dLat = Math.toRadians(lat2 - lat1)
    val dLon = Math.toRadians(lon2 - lon1)

    val a = sin(dLat / 2).pow(2.0) +
            cos(Math.toRadians(lat1)) *
            cos(Math.toRadians(lat2)) *
            sin(dLon / 2).pow(2.0)

    return 2 * EARTH_RADIUS_METERS * asin(sqrt(a))
}
