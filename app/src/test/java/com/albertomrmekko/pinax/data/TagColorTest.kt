package com.albertomrmekko.pinax.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class TagColorTest {
    @Test fun paletteUsesApprovedStableKeysAndRgbValues() {
        assertEquals(setOf("YELLOW", "RED", "BLUE", "GREEN", "PURPLE", "ORANGE", "BROWN", "PINK"), TagColor.entries.map { it.name }.toSet())
        val expected = mapOf(
            TagColor.YELLOW to (0xE5E917L to 0xFFDA00L),
            TagColor.RED to (0xFF0000L to 0xFF0000L),
            TagColor.BLUE to (0x5CE6E9L to 0x5CE6E9L),
            TagColor.GREEN to (0x80E638L to 0x80E638L),
            TagColor.PURPLE to (0xA027D6L to 0xB14DDDL),
            TagColor.ORANGE to (0xFF6E24L to 0xFF681BL),
            TagColor.BROWN to (0xB64D17L to 0x73441EL),
            TagColor.PINK to (0xEE22CAL to 0xF63FD6L),
        )
        assertEquals(expected, TagColor.entries.associateWith { it.lightRgb to it.darkRgb })
        assertTrue(TagColor.entries.all { it.lightRgb in 0L..0xFFFFFFL && it.darkRgb in 0L..0xFFFFFFL })
    }
}
