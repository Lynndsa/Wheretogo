package com.example.wheretogo.ui.routes

import com.example.wheretogo.data.model.PlaceItem
import org.junit.Assert.assertEquals
import org.junit.Test

class TourPlaylistTest {
    private fun place(id: Long) = PlaceItem(id, "Музей", "Первое. Второе.", null, null, null, null, null, null, null, null)

    @Test fun mixedRoute() {
        val clips = AudioGuideTextBuilder.playlist(listOf(place(8), place(20), place(2)),
            setOf("id_custom_place=2.mp3", "id_custom_place=8.mp3"))
        assertEquals(listOf("tour/intro.mp3", "guides/id_custom_place=8.mp3", "tour/next1.mp3",
            "Музей.", "Первое.", "Второе.", "tour/last.mp3", "guides/id_custom_place=2.mp3",
            "tour/end.mp3"), clips.map { it.asset ?: it.speech })
        assertEquals(listOf(0,0,1,1,1,1,2,2,2), clips.map { it.stop })
    }

    @Test fun singleStop() {
        val clips = AudioGuideTextBuilder.playlist(listOf(place(2)), setOf("id_custom_place=2.mp3"))
        assertEquals(3, clips.size)
        assertEquals("tour/end.mp3", clips.last().asset)
    }
}
