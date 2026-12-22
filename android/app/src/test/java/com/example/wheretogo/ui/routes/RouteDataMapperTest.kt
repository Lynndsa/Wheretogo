package com.example.wheretogo.ui.routes

import com.example.wheretogo.data.remote.dto.RoutePlaceDto
import com.example.wheretogo.data.remote.dto.RouteResponse
import org.junit.Assert.assertEquals
import org.junit.Test

class RouteDataMapperTest {
    private val route = RouteResponse(
        idRoute = 1,
        name = "Прогулка",
        description = "Встречаемся у фонтана",
        publicRoute = false,
        places = listOf(RoutePlaceDto(1L, 2), RoutePlaceDto(2L, 1))
    )

    @Test
    fun keepsPersonalDescriptionWhenPlacesAreSelected() {
        val data = route.toRouteData { error("Названия мест не нужны") }
        assertEquals(route.description, data.description)
        assertEquals(listOf(2L, 1L), data.placeIds)
    }

    @Test
    fun showsOrderedPlacesWhenDescriptionIsMissingOrBlank() {
        for (description in listOf(null, "", "   ")) {
            val data = route.copy(description = description).toRouteData { "Место $it" }
            assertEquals("Место 2 → Место 1", data.description)
        }
    }
}
