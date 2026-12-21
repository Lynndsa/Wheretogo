package com.example.wheretogo.data.remote

import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.converter.scalars.ScalarsConverterFactory
import java.util.concurrent.TimeUnit

object RetrofitClient {

    /*Для того чтобы определить адрес для локального тестирования, необходимо запустить cmd и ввести команду ipconfig.
    * Там находим параметр "Адаптер беспроводной локальной сети Беспроводная сеть"*/
    const val BASE_URL = "http://172.25.25.219:8080/"
    //const val BASE_URL = "https://wheretogo-00tp.onrender.com/"
    @Volatile
    private var accessToken: String? = null

    fun setToken(token: String?) {
        accessToken = token
    }
    private val okHttpClient = OkHttpClient.Builder()
        .addInterceptor { chain ->

            val original = chain.request()

            val requestBuilder = original.newBuilder()
                .header("Accept-Language", "ru")

            val token = accessToken

            if (!token.isNullOrBlank() &&
                !original.url.encodedPath.startsWith("/api/auth/")
            ) {
                requestBuilder.header(
                    "Authorization",
                    "Bearer $token"
                )
            }
            chain.proceed(requestBuilder.build())
        }
        .withFaults()
        .connectTimeout(200, TimeUnit.SECONDS)
        .readTimeout(200, TimeUnit.SECONDS)
        .writeTimeout(200, TimeUnit.SECONDS)
        .build()

    /** Фабрика с подменяемым адресом: в тестах сюда подставляется MockWebServer. */
    fun createApi(baseUrl: String, client: OkHttpClient = okHttpClient): ApiService =
        Retrofit.Builder()
            .baseUrl(baseUrl)
            .client(client)
            .addConverterFactory(ScalarsConverterFactory.create()) // Добавление конвертера для простых типов данных
            .addConverterFactory(GsonConverterFactory.create()) // Добавление конвертера для объектов
            .build()
            .create(ApiService::class.java)

    val apiService: ApiService by lazy { createApi(BASE_URL) }
}