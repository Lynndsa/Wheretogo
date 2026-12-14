package com.example.wheretogo.ui.routes

internal data class TourClip(val stop: Int, val asset: String? = null, val speech: String? = null)

internal object AudioGuideTextBuilder {
    fun playlist(places: List<com.example.wheretogo.data.model.PlaceItem>, guides: Set<String>) = buildList {
        places.forEachIndexed { index, place ->
            val transition = when (index) {
                0 -> "intro"
                places.lastIndex -> "last"
                else -> "next${1 + (index - 1) % 3}"
            }
            add(TourClip(index, "tour/$transition.mp3"))
            val file = "id_custom_place=${place.id}.mp3"
            if (file in guides) {
                add(TourClip(index, "guides/$file"))
            } else {
                val name = place.name.orEmpty().trim()
                val description = place.description.orEmpty().ifBlank { "Описание пока недоступно." }
                val text = if (name.isBlank()) description else "$name. $description"
                // Короткие фрагменты позволяют продолжить речь после паузы.
                text.split(Regex("""(?<=[.!?])\s+""")).forEach { sentence ->
                    sentence.chunked(1000).filter { it.isNotBlank() }.forEach {
                        add(TourClip(index, speech = it))
                    }
                }
            }
        }
        if (places.isNotEmpty()) add(TourClip(places.lastIndex, "tour/end.mp3"))
    }
}
