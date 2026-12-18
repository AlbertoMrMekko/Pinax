package com.albertomrmekko.pinax.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertThrows
import org.junit.Test

class NameRulesTest {
    @Test fun normalizationPreservesSpanishEnyeAndInternalSpaces() {
        assertEquals(NameRules.normalize("Canción"), NameRules.normalize(" CANCIÓN "))
        assertEquals(NameRules.normalize("Año"), NameRules.normalize("AN\u0303O"))
        assertNotEquals(NameRules.normalize("Año"), NameRules.normalize("Ano"))
        assertNotEquals(NameRules.normalize("Toy Story"), NameRules.normalize("Toy  Story"))
    }

    @Test fun validationChecksLengthAfterTrimming() {
        assertEquals("Árbol (1)", NameRules.validate("  Árbol (1)  "))
        assertEquals("a".repeat(50), NameRules.validate("  " + "a".repeat(50) + "  "))
        assertThrows(IllegalArgumentException::class.java) { NameRules.validate("   ") }
        assertThrows(IllegalArgumentException::class.java) { NameRules.validate("a".repeat(51)) }
        assertThrows(IllegalArgumentException::class.java) { NameRules.validate("😀") }
        assertThrows(IllegalArgumentException::class.java) { NameRules.validate("1\uFE0F\u20E3") }
    }
}
