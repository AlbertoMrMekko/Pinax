package com.albertomrmekko.pinax.collections

import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.DeviceConfigurationOverride
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.ForcedSize
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsEnabled
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.assertTextContains
import androidx.compose.ui.test.hasAnyAncestor
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.isDialog
import androidx.compose.ui.test.getUnclippedBoundsInRoot
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextClearance
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.DpSize
import androidx.room3.Room
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.albertomrmekko.pinax.data.PinaxDatabase
import com.albertomrmekko.pinax.data.PinaxRepository
import org.junit.After
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.Assert.assertTrue
import org.junit.runner.RunWith
import java.util.UUID

@RunWith(AndroidJUnit4::class)
@OptIn(ExperimentalTestApi::class)
class CollectionsScreenTest {
    @get:Rule val compose = createComposeRule()
    private val context = InstrumentationRegistry.getInstrumentation().targetContext
    private val databaseName = "collections-test-${UUID.randomUUID()}.db"
    private lateinit var database: PinaxDatabase
    private var viewModel by mutableStateOf<CollectionsViewModel?>(null)
    private var screenSize by mutableStateOf(DpSize(360.dp, 640.dp))
    private var isDark by mutableStateOf(true)
    private var exportsRequested = 0
    private var importsRequested = 0

    @Before fun setup() {
        database = Room.databaseBuilder(context, PinaxDatabase::class.java, databaseName).build()
        viewModel = CollectionsViewModel(PinaxRepository(database))
        compose.setContent {
            DeviceConfigurationOverride(DeviceConfigurationOverride.ForcedSize(screenSize)) {
                MaterialTheme { CollectionsScreen(checkNotNull(viewModel), isDark, onThemeChange = { isDark = it }, onExport = { exportsRequested++ }, exportEnabled = true, onImport = { importsRequested++ }, importEnabled = true) }
            }
        }
        waitForText("Crear colección")
    }

    @After fun cleanup() {
        database.close()
        context.deleteDatabase(databaseName)
    }

    @Test fun createValidateRenameReopenAndDelete() {
        compose.onNodeWithText("Crear colección").performClick()
        compose.onNodeWithText("Cancelar").performClick()
        compose.onNodeWithText("Todavía no hay colecciones.").assertIsDisplayed()
        compose.onNodeWithText("Crear colección").performClick()
        compose.onNodeWithText("Guardar").performClick()
        compose.onNodeWithText("Introduce un nombre válido de hasta 50 caracteres, sin emojis.").assertIsDisplayed()
        compose.onNodeWithText("Nombre").performTextInput("Árbol")
        compose.onNodeWithText("Guardar").performClick()
        waitForText("Árbol")

        compose.onNodeWithText("Crear colección").performClick()
        compose.onNodeWithText("Nombre").performTextInput("arbol")
        compose.onNodeWithText("Guardar").performClick()
        waitForText("Ya existe una colección con ese nombre.")
        compose.onNodeWithText("Cancelar").performClick()
        waitForText("Árbol")

        compose.onNodeWithContentDescription("Editar").assertDoesNotExist()
        compose.onNodeWithText("Árbol").assertIsEnabled()
        compose.onNodeWithText("Editar colección").performClick()
        compose.onNodeWithText("Árbol").assertIsNotEnabled()
        compose.onNodeWithText("Crear colección").assertDoesNotExist()
        compose.onNodeWithContentDescription("Ajustes").assertDoesNotExist()
        compose.onNodeWithContentDescription("Terminar edición de colecciones").performClick()
        compose.onNodeWithText("Árbol").assertIsEnabled()
        compose.onNodeWithText("Crear colección").assertIsDisplayed()
        compose.onNodeWithContentDescription("Ajustes").assertIsDisplayed()
        compose.onNodeWithContentDescription("Eliminar").assertDoesNotExist()
        compose.onNodeWithText("Editar colección").performClick()
        compose.onNodeWithContentDescription("Editar").performClick()
        compose.onNodeWithText("Nombre").assertTextContains("Árbol")
        compose.onNodeWithText("Nombre").performTextClearance()
        compose.onNodeWithText("Nombre").performTextInput("Bosque")
        compose.onNodeWithText("Guardar").performClick()
        waitForText("Bosque")

        compose.runOnIdle {
            database.close()
            database = Room.databaseBuilder(context, PinaxDatabase::class.java, databaseName).build()
            viewModel = CollectionsViewModel(PinaxRepository(database))
        }
        compose.waitUntil(10_000) { viewModel?.state?.value?.let { !it.loading && it.collections.singleOrNull()?.name == "Bosque" } == true }
        waitForText("Bosque")
        compose.onNodeWithContentDescription("Eliminar").performClick()
        compose.onNodeWithText("Cancelar").performClick()
        compose.onNodeWithText("Bosque").assertIsDisplayed()
        compose.onNodeWithContentDescription("Eliminar").performClick()
        compose.onNode(hasText("Eliminar") and hasAnyAncestor(isDialog())).performClick()
        waitForText("Todavía no hay colecciones.")
    }

    @Test fun createFormFitsTwoPhoneSizes() {
        for (size in listOf(DpSize(320.dp, 568.dp), DpSize(412.dp, 892.dp))) {
            compose.runOnIdle { screenSize = size }
            compose.onNodeWithText("Crear colección").performClick()
            val nameBounds = compose.onNodeWithText("Nombre").assertIsDisplayed().getUnclippedBoundsInRoot()
            val saveBounds = compose.onNodeWithText("Guardar").assertIsDisplayed().getUnclippedBoundsInRoot()
            val cancelBounds = compose.onNodeWithText("Cancelar").assertIsDisplayed().getUnclippedBoundsInRoot()
            assertTrue(nameBounds.bottom <= saveBounds.top)
            assertTrue(saveBounds.right <= cancelBounds.left || cancelBounds.right <= saveBounds.left || saveBounds.bottom <= cancelBounds.top || cancelBounds.bottom <= saveBounds.top)
            compose.onNodeWithText("Cancelar").performClick()
        }
    }

    @Test fun settingsSwitchThemeAndOfferExport() {
        compose.onNodeWithContentDescription("Ajustes").performClick()
        compose.onNodeWithText("Importar datos").assertIsEnabled().performClick()
        compose.runOnIdle { assertTrue(importsRequested == 1) }
        compose.onNodeWithContentDescription("Ajustes").performClick()
        compose.onNodeWithText("Exportar datos").assertIsEnabled().performClick()
        compose.runOnIdle { assertTrue(exportsRequested == 1) }
        compose.onNodeWithContentDescription("Ajustes").performClick()
        compose.onNodeWithText("Modo oscuro").assertDoesNotExist()
        compose.onNodeWithText("Modo claro").performClick()
        compose.runOnIdle { assertTrue(!isDark) }
        compose.onNodeWithContentDescription("Ajustes").performClick()
        compose.onNodeWithText("Modo claro").assertDoesNotExist()
        compose.onNodeWithText("Modo oscuro").performClick()
        compose.runOnIdle { assertTrue(isDark) }
    }

    private fun waitForText(text: String) {
        compose.waitUntil(10_000) { compose.onAllNodesWithText(text).fetchSemanticsNodes().isNotEmpty() }
    }
}
