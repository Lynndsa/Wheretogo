package com.example.wheretogo.data.remote

import com.example.wheretogo.data.remote.dto.LoginResponse
import com.example.wheretogo.data.model.PlaceItem
import com.example.wheretogo.data.remote.dto.ProfileResponse
import com.example.wheretogo.data.remote.dto.ProfileUpdateRequest
import com.example.wheretogo.data.remote.dto.LoginRequest
import com.example.wheretogo.data.remote.dto.RefreshTokenRequest
import com.example.wheretogo.data.remote.dto.RegisterRequest
import com.example.wheretogo.data.remote.dto.RouteCreateRequest
import com.example.wheretogo.data.remote.dto.RouteResponse
import com.example.wheretogo.data.remote.dto.RouteUpdateRequest
import retrofit2.Call
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path
import retrofit2.http.Query

interface ApiService {
    @POST("api/test")
    suspend fun sendTestData(@Body request: TestRequest): Response<TestResponse>


    @POST("api/auth/login")
    suspend fun login(
        @Body request: LoginRequest
    ): Response<LoginResponse>

    @POST("api/auth/register")
    suspend fun register(
        @Body request: RegisterRequest
    ): Response<LoginResponse>

    // Получение профиля по ID
    @GET("api/profile/me")
    suspend fun getProfile(): Response<ProfileResponse>

    // Обновление профиля по ID
    @PUT("api/profile/me")
    suspend fun updateProfile(
        @Body request: ProfileUpdateRequest
    ): Response<ProfileResponse>

    // Получение всех достопримечательностей из MySQL
    @GET("api/v1/custom-places")
    suspend fun getDataBase(): Response<List<PlaceItem>>

    @GET("api/favorites")
    suspend fun getFavorites(): Response<List<Long>>

    @POST("api/favorites/{customPlaceId}")
    suspend fun addFavorite(
        @Path("customPlaceId") customPlaceId: Long
    ): Response<Unit>

    @DELETE("api/favorites/{customPlaceId}")
    suspend fun removeFavorite(
        @Path("customPlaceId") customPlaceId: Long
    ): Response<Unit>

    // ---------- Маршруты ----------

    @POST("api/routes")
    suspend fun createRoute(
        @Body request: RouteCreateRequest
    ): Response<RouteResponse>

    @GET("api/routes/my")
    suspend fun getMyRoutes(): Response<List<RouteResponse>>

    @GET("api/routes/public")
    suspend fun getPublicRoutes(): Response<List<RouteResponse>>

    @GET("api/routes/{idRoute}")
    suspend fun getRoute(): Response<RouteResponse>

    @PUT("api/routes/{idRoute}")
    suspend fun updateRoute(
        @Path("idRoute") idRoute: Int,
        @Body request: RouteUpdateRequest
    ): Response<RouteResponse>

    @DELETE("api/routes/{idRoute}")
    suspend fun deleteRoute(
        @Path("idRoute") idRoute: Int
    ): Response<Unit>

    @POST("api/routes/{idRoute}/places/{idCustomPlace}")
    suspend fun addPlaceToRoute(
        @Path("idRoute") idRoute: Int,
        @Path("idCustomPlace") idCustomPlace: Long
    ): Response<RouteResponse>

    @DELETE("api/routes/{idRoute}/places/{idCustomPlace}")
    suspend fun removePlaceFromRoute(
        @Path("idRoute") idRoute: Int,
        @Path("idCustomPlace") idCustomPlace: Long
    ): Response<RouteResponse>

    @PUT("api/routes/{idRoute}/places/order")
    suspend fun reorderRoutePlaces(
        @Path("idRoute") idRoute: Int,
        @Body orderedPlaceIds: List<Long>
    ): Response<RouteResponse>
    // ---------- Пройденные маршруты ----------

    @GET("api/completed-routes")
    suspend fun getCompletedRouteIds(): Response<List<Int>>

    @PUT("api/completed-routes/{idRoute}")
    suspend fun completeRoute(
        @Path("idRoute") idRoute: Int
    ): Response<Unit>

    @DELETE("api/completed-routes/{idRoute}")
    suspend fun uncompleteRoute(
        @Path("idRoute") idRoute: Int
    ): Response<Unit>

    // Обновление пары токенов
    @POST("api/auth/refresh")
    fun refreshToken(
        @Body request: RefreshTokenRequest
    ): Call<LoginResponse>

    // Выход из аккаунта
    @POST("api/auth/logout")
    suspend fun logout(
        @Body request: RefreshTokenRequest
    ): Response<Unit>
}
