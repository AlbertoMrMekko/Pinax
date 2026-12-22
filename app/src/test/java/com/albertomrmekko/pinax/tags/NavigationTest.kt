package com.albertomrmekko.pinax.tags

import org.junit.Assert.assertEquals
import org.junit.Test

class NavigationTest {
    @Test fun itemScreensReturnToListAndRootIsPreserved() {
        val backStack = mutableListOf("collections", "items", "item_create")
        popBackStack(backStack, busy = true)
        assertEquals("item_create", backStack.last())
        popBackStack(backStack, busy = false)
        assertEquals("items", backStack.last())
        backStack.add("item_detail")
        popBackStack(backStack, busy = false)
        assertEquals("items", backStack.last())
        popBackStack(backStack, busy = false)
        popBackStack(backStack, busy = false)
        assertEquals(listOf("collections"), backStack)
    }
}
