package com.example.wheretogo.data.remote

import com.example.wheretogo.BuildConfig
import okhttp3.Interceptor
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Protocol
import okhttp3.Request
import okhttp3.Response
import okhttp3.ResponseBody.Companion.toResponseBody
import java.io.IOException
import java.util.concurrent.atomic.AtomicInteger

class FaultInjectionInterceptor(
    private val scenario: String = BuildConfig.FAULT,
    private val passFirst: Int = 0
) : Interceptor {
    private val calls = AtomicInteger(0)

    override fun intercept(chain: Interceptor.Chain): Response {
        val request = chain.request()
        if (!request.url.encodedPath.endsWith("custom-places")) return chain.proceed(request)
        if (calls.incrementAndGet() <= passFirst) return chain.proceed(request)
        return when (scenario) {
            "FI-01" -> fake(request, 500, "Internal Server Error", "{}")
            "FI-02" -> throw IOException("FI-02: injected network failure")
            "FI-03" -> fake(request, 200, "OK", """[{"id":"abc","title":"X"}]""")
            "FI-04" -> fake(request, 204, "No Content", "")
            else -> chain.proceed(request)
        }
    }

    private fun fake(request: Request, code: Int, message: String, body: String) =
        Response.Builder()
            .request(request)
            .protocol(Protocol.HTTP_1_1)
            .code(code)
            .message(message)
            .body(body.toResponseBody("application/json".toMediaType()))
            .build()
}

fun OkHttpClient.Builder.withFaults(): OkHttpClient.Builder = addInterceptor(FaultInjectionInterceptor())