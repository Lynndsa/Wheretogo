package com.example.wheretogo.data.repository

import com.example.wheretogo.BuildConfig
import com.example.wheretogo.data.remote.MatrixRequest
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import com.example.wheretogo.data.remote.RoutingClient
import com.example.wheretogo.data.remote.RoutingRequest

/** В запросах маршрутизации долгота идёт перед широтой. */
data class RoutePoint(val longitude: Double, val latitude: Double)
data class WalkingRoute(val points: List<RoutePoint>, val distanceMeters: Double, val durationSeconds: Double)

class RoutingRepository {
    private val cache = object : LinkedHashMap<List<RoutePoint>, WalkingRoute>(16, 0.75f, true) {
        override fun removeEldestEntry(eldest: MutableMap.MutableEntry<List<RoutePoint>, WalkingRoute>?): Boolean = size > 20
    }
    suspend fun optimize(points: List<RoutePoint>): List<Int> {
        require(points.size in 3..50) { "Для оптимизации нужно от 3 до 50 мест" }
        check(BuildConfig.ORS_API_KEY.isNotBlank()) { "Не задан ORS_API_KEY" }
        val matrix = RoutingClient.api.walkingMatrix(
            BuildConfig.ORS_API_KEY,
            MatrixRequest(points.map { listOf(it.longitude, it.latitude) })
        ).distances ?: error("Сервис не вернул матрицу расстояний")
        return withContext(Dispatchers.Default) { RouteOptimizer.optimize(matrix, points.size) }
    }

    suspend fun calculate(points: List<RoutePoint>): WalkingRoute {
        require(points.size >= 2)
        cache[points]?.let { return it }
        check(BuildConfig.ORS_API_KEY.isNotBlank()) { "Не задан ORS_API_KEY" }
        val feature = RoutingClient.api.walkingRoute(BuildConfig.ORS_API_KEY,
            RoutingRequest(points.map { listOf(it.longitude, it.latitude) })).features.first()
        val result = WalkingRoute(feature.geometry.coordinates.map { RoutePoint(it[0], it[1]) },
            feature.properties.summary.distance, feature.properties.summary.duration)
        check(result.points.size >= 2)
        cache[points.toList()] = result
        return result
    }
}
