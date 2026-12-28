package com.albertomrmekko.pinax.tags

import com.albertomrmekko.pinax.data.ItemTagEntity
import com.albertomrmekko.pinax.data.TagEntity
import com.albertomrmekko.pinax.data.TagTypeEntity
import org.junit.Assert.assertEquals
import org.junit.Test

class AssignedTagsTest {
    @Test fun groupsDetermineOrderAndUnassignedGroupsAreOmitted() {
        val rating = TagEntity(10, 1, "5 estrellas", "YELLOW", 0)
        val seen = TagEntity(20, 2, "Vista", "GREEN", 0)
        val rows = listOf(TypeRow(TagTypeEntity(1, 1, "Valoración", 0), listOf(rating)), TypeRow(TagTypeEntity(2, 1, "Visualización", 1), listOf(seen)), TypeRow(TagTypeEntity(3, 1, "Otro", 2), emptyList()))
        val assignments = listOf(ItemTagEntity(7, 2, 20), ItemTagEntity(8, 2, 20), ItemTagEntity(7, 1, 10))
        assertEquals(listOf(rating, seen), assignedTagsByItem(rows, assignments)[7])
        assertEquals(listOf(seen), assignedTagsByItem(rows, assignments)[8])
        assertEquals(null, assignedTagsByItem(rows, assignments)[9])
        assertEquals(listOf(seen, rating), assignedTagsByItem(rows.reversed(), assignments)[7])
    }
}
