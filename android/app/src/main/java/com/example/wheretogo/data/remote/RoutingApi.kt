package com.example.wheretogo.data.remote

import retrofit2.http.Body
import retrofit2.http.Header
import retrofit2.http.POST

/** Каждая точка передаётся парой координат в порядке долгота, широта. */
data class RoutingRequest(val coordinates: List<List<Double>>)
data class RoutingResponse(val features: List<RoutingFeature>)
data class RoutingFeature(val geometry: RoutingGeometry, val properties: RoutingProperties)
data class RoutingGeometry(val coordinates: List<List<Double>>)
data class RoutingProperties(val summary: RoutingSummary)
data class RoutingSummary(val distance: Double, val duration: Double)

data class MatrixRequest(
    val locations: List<List<Double>>,
    val metrics: List<String> = listOf("distance"),
    val units: String = "m"
)
data class MatrixResponse(val distances: List<List<Double?>>?)

interface RoutingApi {
    @POST("v2/matrix/foot-walking")
    suspend fun walkingMatrix(@Header("Authorization") key: String, @Body request: MatrixRequest): MatrixResponse

    @POST("v2/directions/foot-walking/geojson")
    suspend fun walkingRoute(@Header("Authorization") key: String, @Body request: RoutingRequest): RoutingResponse
}
