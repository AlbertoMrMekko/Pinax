package com.albertomrmekko.pinax.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Test

class ItemTagsTest {
    private val seen = TagEntity(8, 3, "Vista", "GREEN", 1)
    private val pending = TagEntity(9, 3, "Pendiente", "RED", 2)
    private val drama = TagEntity(10, 4, "Drama", "BLUE", 1)
    private val tags = listOf(seen, pending, drama).associateBy { it.id }

    @Test fun allowsNoSelectionOrOneTagPerGroup() {
        assertEquals(emptyList<TagEntity>(), resolveItemTags(emptyList(), tags))
        assertEquals(listOf(drama, seen), resolveItemTags(listOf(drama.id, seen.id), tags))
    }

    @Test fun rejectsTagsOutsideTheItemsCollection() {
        assertThrows(IllegalArgumentException::class.java) {
            resolveItemTags(listOf(seen.id, 11L), tags)
        }
    }

    @Test fun rejectsRepeatedGroupsEvenWhenTheTagIsTheSame() {
        assertThrows(IllegalArgumentException::class.java) { resolveItemTags(listOf(seen.id, pending.id), tags) }
        assertThrows(IllegalArgumentException::class.java) { resolveItemTags(listOf(seen.id, seen.id), tags) }
    }
}
