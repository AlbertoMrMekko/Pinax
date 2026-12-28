package com.albertomrmekko.pinax.tags

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.toPixelMap
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.room3.Room
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.albertomrmekko.pinax.collections.CollectionsViewModel
import com.albertomrmekko.pinax.data.PinaxDatabase
import com.albertomrmekko.pinax.data.PinaxRepository
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class NavigationThemeTest {
    @get:Rule val compose = createComposeRule()
    private val context = InstrumentationRegistry.getInstrumentation().targetContext
    private lateinit var database: PinaxDatabase
    private var isDark by mutableStateOf(true)

    @Before fun setup() {
        database = Room.inMemoryDatabaseBuilder(context, PinaxDatabase::class.java).build()
        val repository = PinaxRepository(database)
        runBlocking { repository.createCollection("Colección") }
        val collections = CollectionsViewModel(repository)
        val tags = TagTypesViewModel(repository)
        compose.setContent {
            MaterialTheme(colorScheme = if (isDark) darkColorScheme() else lightColorScheme()) {
                Surface {
                    PinaxNavigation(collections, tags, isDark, {}, true, {}, true) { isDark = it }
                }
            }
        }
        compose.waitUntil(10_000) { compose.onAllNodesWithText("Colección").fetchSemanticsNodes().isNotEmpty() }
    }

    @After fun cleanup() { database.close() }

    @Test fun changingThemeUpdatesMenuAndEditIconWithoutNavigating() {
        compose.onNodeWithText("Editar colección").performClick()
        assertIconHasContrastingPixels(light = true)
        compose.onNodeWithContentDescription("Terminar edición de colecciones").performClick()
        compose.onNodeWithContentDescription("Ajustes").performClick()
        compose.onNodeWithText("Modo claro").performClick()
        compose.onNodeWithText("Editar colección").performClick()
        assertIconHasContrastingPixels(light = false)
        compose.onNodeWithContentDescription("Terminar edición de colecciones").performClick()
        compose.onNodeWithContentDescription("Ajustes").performClick()
        compose.onNodeWithText("Modo oscuro").performClick()
        compose.onNodeWithText("Editar colección").performClick()
        assertIconHasContrastingPixels(light = true)
        compose.onNodeWithContentDescription("Terminar edición de colecciones").performClick()
        compose.onNodeWithContentDescription("Ajustes").performClick()
        compose.onNodeWithText("Modo claro").assertExists()
    }

    private fun assertIconHasContrastingPixels(light: Boolean) {
        val pixels = compose.onNodeWithContentDescription("Editar").captureToImage().toPixelMap()
        var matching = 0
        for (y in 0 until pixels.height) for (x in 0 until pixels.width) {
            val color = pixels[x, y]
            if (if (light) color.red > 0.9f && color.green > 0.9f && color.blue > 0.9f
                else color.red < 0.1f && color.green < 0.1f && color.blue < 0.1f) matching++
        }
        assertTrue("The edit icon should contrast with the current theme", matching > 5)
    }
}
