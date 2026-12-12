package com.example.wheretogo.network

import com.example.wheretogo.data.remote.ApiService
import com.example.wheretogo.data.remote.RetrofitClient
import com.example.wheretogo.data.remote.TestRequest
import com.example.wheretogo.data.remote.TestResponse
import com.example.wheretogo.ui.routes.loadReadyRoutes
import com.google.gson.Gson
import kotlinx.coroutines.test.runTest
import okhttp3.mockwebserver.MockResponse
import okhttp3.mockwebserver.MockWebServer
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

/**
 * Сеть заменена MockWebServer: тесты проверяют контракт клиента (метод, путь, JSON, разбор ответа,
 * поведение при ошибках), но НЕ проверяют реальный сервер и реальную сеть.
 */
class ApiServiceTest {
    private lateinit var server: MockWebServer
    private lateinit var api: ApiService

    @Before fun setUp() {
        server = MockWebServer().also { it.start() }
        api = RetrofitClient.createApi(server.url("/").toString())
    }

    @After fun tearDown() = server.shutdown()

    @Test fun `отправляет POST на api-test с JSON-телом`() = runTest {
        server.enqueue(MockResponse().setBody("""{"success":true,"responseMessage":"ok"}"""))

        api.sendTestData(TestRequest(title = "t", message = "m"))

        val request = server.takeRequest()
        assertEquals("POST", request.method)
        assertEquals("/api/test", request.path)
        val sent = Gson().fromJson(request.body.readUtf8(), TestRequest::class.java)
        assertEquals(TestRequest("t", "m"), sent)
    }

    @Test fun `разбирает успешный ответ`() = runTest {
        server.enqueue(MockResponse().setBody("""{"success":true,"responseMessage":"принято"}"""))

        val response = api.sendTestData(TestRequest("t", "m"))

        assertTrue(response.isSuccessful)
        assertEquals(TestResponse(true, "принято"), response.body())
    }

    @Test fun `ответ 500 не бросает исключение и не содержит тела`() = runTest {
        server.enqueue(MockResponse().setResponseCode(500).setBody("""{"error":"boom"}"""))

        val response = api.sendTestData(TestRequest("t", "m"))

        assertFalse(response.isSuccessful)
        assertEquals(500, response.code())
        assertNull(response.body())
    }

    @Test fun `ответ 404 помечается как неуспешный`() = runTest {
        server.enqueue(MockResponse().setResponseCode(404))

        val response = api.sendTestData(TestRequest("t", "m"))

        assertFalse(response.isSuccessful)
        assertEquals(404, response.code())
    }

    @Test fun `битый JSON в успешном ответе приводит к исключению`() = runTest {
        server.enqueue(MockResponse().setBody("""{"success":"""))

        val result = runCatching { api.sendTestData(TestRequest("t", "m")) }

        assertTrue(result.isFailure)
    }

    @Test fun `готовые маршруты загружаются без userId и сохраняют порядок остановок`() = runTest {
        server.enqueue(MockResponse().setBody("""
            [
              {"idRoute":1,"name":"Личный","publicRoute":false,"places":[]},
              {"idRoute":2,"name":"Старый город","publicRoute":true,"description":"На полдня",
               "places":[{"idCustomPlace":5,"position":2},{"idCustomPlace":8,"position":1}]}
            ]
        """.trimIndent()))
        val route = loadReadyRoutes(api).single()
        val request = server.takeRequest()
        assertEquals("GET", request.method)
        assertEquals("/api/routes/public", request.path)
        assertEquals(2, route.id)
        assertEquals("Старый город", route.title)
        assertEquals("На полдня", route.description)
        assertEquals(listOf(8L, 5L), route.placeIds)
    }

    @Test fun `пустой каталог возвращает пустой список`() = runTest {
        server.enqueue(MockResponse().setBody("[]"))
        assertTrue(loadReadyRoutes(api).isEmpty())
    }

    @Test fun `готовый маршрут может не иметь описания и остановок`() = runTest {
        server.enqueue(MockResponse().setBody(
            """[{"idRoute":3,"name":"Парк","publicRoute":true,"description":null,"places":[]}]"""
        ))
        val route = loadReadyRoutes(api).single()
        assertEquals("", route.description)
        assertTrue(route.placeIds.isEmpty())
    }

    @Test fun `ошибка загрузки каталога отличается от пустого списка`() = runTest {
        server.enqueue(MockResponse().setResponseCode(503))
        val error = runCatching { loadReadyRoutes(api) }.exceptionOrNull()
        assertEquals(503, (error as? retrofit2.HttpException)?.code())
    }
}
