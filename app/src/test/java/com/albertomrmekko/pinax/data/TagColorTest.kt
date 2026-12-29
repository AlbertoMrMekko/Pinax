package com.albertomrmekko.pinax.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class TagColorTest {
    @Test fun paletteUsesApprovedStableKeysAndRgbValues() {
        assertEquals(setOf("YELLOW", "RED", "BLUE", "GREEN", "PURPLE", "ORANGE", "BROWN", "PINK"), TagColor.entries.map { it.name }.toSet())
        assertEquals(0x5CE6E9L, TagColor.BLUE.lightRgb)
        assertEquals(0x5CE6E9L, TagColor.BLUE.darkRgb)
        assertTrue(TagColor.entries.all { it.lightRgb in 0L..0xFFFFFFL && it.darkRgb in 0L..0xFFFFFFL })
    }
}
