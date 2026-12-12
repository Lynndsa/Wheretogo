package com.example.wheretogo.data.remote

import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit

/** Клиент пешеходных маршрутов использует отдельный адрес OpenRouteService. */
object RoutingClient {
    val api: RoutingApi by lazy {
        Retrofit.Builder().baseUrl("https://api.heigit.org/openrouteservice/")
            .client(OkHttpClient.Builder().callTimeout(30, TimeUnit.SECONDS).build())
            .addConverterFactory(GsonConverterFactory.create())
            .build().create(RoutingApi::class.java)
    }
}
