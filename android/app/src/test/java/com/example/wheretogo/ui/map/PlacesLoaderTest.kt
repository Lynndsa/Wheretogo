package com.example.wheretogo.ui.map

import com.example.wheretogo.data.model.PlaceItem
import com.example.wheretogo.data.remote.ApiService
import com.example.wheretogo.data.remote.RetrofitClient
import kotlinx.coroutines.test.runTest
import okhttp3.mockwebserver.MockResponse
import okhttp3.mockwebserver.MockWebServer
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Before
import org.junit.Test

class PlacesLoaderTest {
    private lateinit var server: MockWebServer
    private lateinit var api: ApiService
    private val previous = listOf(place(1, "Старое место"))

    @Before
    fun setUp() {
        server = MockWebServer()
        server.start()
        api = RetrofitClient.createApi(server.url("/").toString())
    }

    @After
    fun tearDown() {
        runCatching { server.shutdown() }
    }

    @Test
    fun loadPlaces_invalidBody_keepsPreviousPlaces() = runTest {
        server.enqueue(MockResponse().setResponseCode(200).setBody("""[{"id":"abc","title":"X"}]"""))
        val result = loadPlaces(api, previous)
        assertEquals(previous, result.places)
        assertNotNull(result.error)
    }

    @Test
    fun loadPlaces_noBody_keepsPreviousPlaces() = runTest {
        server.enqueue(MockResponse().setResponseCode(204))
        val result = loadPlaces(api, previous)
        assertEquals(previous, result.places)
        assertNotNull(result.error)
    }

    @Test
    fun loadPlaces_serverError_keepsPreviousPlaces() = runTest {
        server.enqueue(MockResponse().setResponseCode(500).setBody("{}"))
        val result = loadPlaces(api, previous)
        assertEquals(previous, result.places)
        assertNotNull(result.error)
    }

    @Test
    fun loadPlaces_noConnection_keepsPreviousPlaces() = runTest {
        server.shutdown()
        val result = loadPlaces(api, previous)
        assertEquals(previous, result.places)
        assertNotNull(result.error)
    }

    @Test
    fun loadPlaces_success_replacesPlaces() = runTest {
        server.enqueue(MockResponse().setResponseCode(200)
            .setBody("""[{"id":2,"title":"Новое место","latitude":59.9,"longitude":30.3}]"""))
        val result = loadPlaces(api, previous)
        assertEquals(listOf(2L), result.places.map { it.id })
        assertNull(result.error)
    }

    private fun place(id: Long, title: String) = PlaceItem(
        id = id,
        name = title,
        description = null,
        address = null,
        latitude = 59.9,
        longitude = 30.3,
        category = null,
        imageUrl = null,
        websiteUrl = null,
        wikipediaUrl = null,
        audioUrl = null
    )
}