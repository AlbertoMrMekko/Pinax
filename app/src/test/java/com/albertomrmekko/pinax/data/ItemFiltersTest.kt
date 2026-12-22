package com.albertomrmekko.pinax.data

import org.junit.Assert.assertEquals
import org.junit.Test

class ItemFiltersTest {
    private val items = listOf(
        ItemEntity(id = 1, collectionId = 1, name = "Canción de Año", position = 1),
        ItemEntity(id = 2, collectionId = 1, name = "Cancion de Ano", position = 2),
        ItemEntity(id = 3, collectionId = 1, name = "Toy  Story", position = 3),
        ItemEntity(id = 4, collectionId = 1, name = "Toy Story", position = 4),
    )
    private val assignments = listOf(
        ItemTagEntity(1, 10, 100), ItemTagEntity(1, 20, 200),
        ItemTagEntity(2, 10, 101), ItemTagEntity(3, 10, 100),
    )
    private fun ids(search: String = "", filters: Map<Long, TagFilter> = emptyMap()) =
        ItemFilters.apply(items, assignments, search, filters).map { it.id }

    @Test fun searchNormalizesAccentsCaseAndEnyeWithoutCollapsingInternalSpaces() {
        assertEquals(listOf(1L, 2L), ids("  CANCIÓN  "))
        assertEquals(listOf(1L), ids("AN\u0303O"))
        assertEquals(listOf(2L), ids("ano"))
        assertEquals(listOf(3L, 4L), ids("toy"))
        assertEquals(listOf(3L), ids("toy  story"))
        assertEquals(listOf(4L), ids("toy story"))
        assertEquals(listOf(1L, 2L, 3L, 4L), ids("  "))
        assertEquals(emptyList<Long>(), ids("inexistente"))
    }

    @Test fun filtersCombineWithSearchAndPreserveInputOrder() {
        assertEquals(listOf(1L, 2L, 3L, 4L), ids())
        assertEquals(listOf(1L, 3L), ids(filters = mapOf(10L to TagFilter.Tagged(100))))
        assertEquals(listOf(4L), ids(filters = mapOf(10L to TagFilter.Untagged)))
        assertEquals(listOf(1L), ids("cancion", mapOf(10L to TagFilter.Tagged(100), 20L to TagFilter.Tagged(200))))
        assertEquals(listOf(3L), ids(filters = mapOf(10L to TagFilter.Tagged(100), 20L to TagFilter.Untagged)))
        assertEquals(emptyList<Long>(), ids("toy", mapOf(20L to TagFilter.Tagged(200))))
    }
}
