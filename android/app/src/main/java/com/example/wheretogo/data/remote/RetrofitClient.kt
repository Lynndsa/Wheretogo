package com.example.wheretogo.data.remote

import android.content.Context
import com.example.wheretogo.data.local.SessionManager
import com.example.wheretogo.data.remote.dto.RefreshTokenRequest
import kotlinx.coroutines.runBlocking
import okhttp3.Interceptor
import okhttp3.OkHttpClient
import okhttp3.Request
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.converter.scalars.ScalarsConverterFactory
import java.io.IOException
import java.util.concurrent.TimeUnit

object RetrofitClient {

    /*Для того чтобы определить адрес для локального тестирования, необходимо запустить cmd и ввести команду ipconfig.
    * Там находим параметр "Адаптер беспроводной локальной сети Беспроводная сеть"*/
    //const val BASE_URL = "http://172.25.25.219:8080/"
    const val BASE_URL = "https://wheretogo-00tp.onrender.com/"
    private lateinit var appContext: Context

    private val refreshLock = Any()

    fun init(context: Context) {
        appContext = context.applicationContext
    }

    private val refreshClient = OkHttpClient.Builder()
        .retryOnConnectionFailure(false)
        .followRedirects(false)
        .connectTimeout(15, TimeUnit.SECONDS)
        .readTimeout(20, TimeUnit.SECONDS)
        .callTimeout(30, TimeUnit.SECONDS)
        .build()
    private fun isPublicRequest(request: Request): Boolean {

        val path = request.url.encodedPath

        return path.startsWith("/api/auth/") ||
                path == "/api/v1/custom-places" ||
                path == "/api/routes/public" ||
                path.startsWith("/audio/")
    }
    private fun refreshAccessToken(
        previous: SessionManager.Tokens
    ): String? = synchronized(refreshLock) {

        val current = runBlocking {
            SessionManager.readTokens(appContext)
        } ?: return@synchronized null

        // Пользователь успел сменить аккаунт
        if (current.sessionId != previous.sessionId) {
            return@synchronized null
        }

        // Другой запрос уже обновил токены
        if (current.refresh != previous.refresh) {
            return@synchronized current.access
        }

        val response = authApi.refreshToken(
            RefreshTokenRequest(current.refresh)
        ).execute()

        if (response.code() == 401) {

            response.errorBody()?.close()

            runBlocking {
                SessionManager.clearSession(
                    appContext,
                    current.sessionId
                )
            }

            return@synchronized null
        }

        if (!response.isSuccessful) {
            response.errorBody()?.close()
            throw IOException(
                "Не удалось обновить сессию: ${response.code()}"
            )
        }

        val result = response.body()
            ?: throw IOException("Сервер не вернул токены")

        if (result.token.isBlank() ||
            result.refreshToken.isBlank()
        ) {
            throw IOException("Получены некорректные токены")
        }

        val saved = runBlocking {
            SessionManager.updateTokens(
                appContext,
                current.sessionId,
                result
            )
        }

        if (saved) result.token else null
    }

    private val authInterceptor = Interceptor { chain ->

        val original = chain.request()

        val request = original.newBuilder()
            .header("Accept-Language", "ru")
            .build()

        if (isPublicRequest(request)) {
            return@Interceptor chain.proceed(request)
        }

        val tokens = runBlocking {
            SessionManager.readTokens(appContext)
        }

        if (tokens == null) {
            return@Interceptor chain.proceed(request)
        }

        val authorizedRequest = request.newBuilder()
            .header("Authorization", "Bearer ${tokens.access}")
            .build()

        val response = chain.proceed(authorizedRequest)

        if (response.code != 401) {
            return@Interceptor response
        }

        val newToken = try {
            refreshAccessToken(tokens)
        } catch (e: Exception) {
            response.close()
            throw IOException("Ошибка обновления сессии", e)
        }

        if (newToken == null) {
            return@Interceptor response
        }

        response.close()

        val retryRequest = request.newBuilder()
            .header("Authorization", "Bearer $newToken")
            .build()

        chain.proceed(retryRequest)
    }

    val authApi: ApiService by lazy {
        createApi(BASE_URL, refreshClient)
    }

    private val okHttpClient = OkHttpClient.Builder()
        .addInterceptor(authInterceptor)
        .withFaults()
        .connectTimeout(200, TimeUnit.SECONDS)
        .readTimeout(200, TimeUnit.SECONDS)
        .writeTimeout(200, TimeUnit.SECONDS)
        .build()

    /** Для произвольного адреса по умолчанию не используем сессию приложения. */
    fun createApi(baseUrl: String, client: OkHttpClient = OkHttpClient()): ApiService =
        Retrofit.Builder()
            .baseUrl(baseUrl)
            .client(client)
            .addConverterFactory(ScalarsConverterFactory.create()) // Добавление конвертера для простых типов данных
            .addConverterFactory(GsonConverterFactory.create()) // Добавление конвертера для объектов
            .build()
            .create(ApiService::class.java)

    val apiService: ApiService by lazy { createApi(BASE_URL, okHttpClient) }
}
