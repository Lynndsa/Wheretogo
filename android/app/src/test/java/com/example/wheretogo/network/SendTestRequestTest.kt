package com.example.wheretogo.network

import com.example.wheretogo.data.remote.RetrofitClient
import kotlinx.coroutines.test.runTest
import okhttp3.mockwebserver.MockResponse
import okhttp3.mockwebserver.MockWebServer
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class SendTestRequestTest {

    @Test
    fun `клиент без сессии возвращает 401 без попытки обновить токен`() = runTest {
        MockWebServer().use { server ->
            server.enqueue(MockResponse().setResponseCode(401))
            val api = RetrofitClient.createApi(server.url("/").toString())

            val response = api.getProfile()

            assertEquals(401, response.code())
            assertEquals(1, server.requestCount)
            assertNull(server.takeRequest().getHeader("Authorization"))
        }
    }
}
