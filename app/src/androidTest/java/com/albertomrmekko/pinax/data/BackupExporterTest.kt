package com.albertomrmekko.pinax.data

import android.net.Uri
import androidx.room3.Room
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.albertomrmekko.pinax.ExportNotice
import com.albertomrmekko.pinax.ExportPhase
import com.albertomrmekko.pinax.ExportViewModel
import java.io.File
import java.time.Instant
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeout
import org.json.JSONObject
import org.junit.After
import org.junit.Assert.*
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class BackupExporterTest {
    private val context = InstrumentationRegistry.getInstrumentation().targetContext
    private lateinit var db: PinaxDatabase
    private lateinit var repository: PinaxRepository
    private lateinit var exporter: BackupExporter

    @Before fun setup() {
        db = Room.inMemoryDatabaseBuilder(context, PinaxDatabase::class.java).build()
        repository = PinaxRepository(db)
        exporter = BackupExporter(db, context.contentResolver)
    }

    @After fun close() = db.close()

    @Test fun exportContainsCompleteGraphAndNoDerivedOrThemeFields() = runBlocking {
        val collection = repository.createCollection("Películas \"favoritas\"")
        val type = repository.createType(collection, "Visualización", listOf(NewTag("Vista", "GREEN"), NewTag("Por ver", "RED")))
        val tags = repository.tags(type)
        val item = repository.createItem(collection, "Año uno", listOf(tags[0].id))
        val withoutTags = repository.createItem(collection, "Otra", emptyList())
        repository.createCollection("Vacía")

        val prepared = exporter.prepare()
        assertTrue(prepared.filename.matches(Regex("pinax_backup_\\d{4}-\\d{2}-\\d{2}\\.json")))
        val root = JSONObject(prepared.json)
        assertEquals(setOf("format", "schemaVersion", "exportedAt", "collections"), root.keys().asSequence().toSet())
        assertEquals("pinax-backup", root.getString("format"))
        assertEquals(1, root.getInt("schemaVersion"))
        val timestamp = root.getString("exportedAt")
        assertTrue(timestamp.matches(Regex("\\d{4}-\\d{2}-\\d{2}T\\d{2}:\\d{2}:\\d{2}\\.\\d{3}Z")))
        Instant.parse(timestamp)
        val collections = root.getJSONArray("collections")
        assertEquals(2, collections.length())
        val first = collections.getJSONObject(0)
        assertEquals(setOf("id", "name", "tagTypes", "items"), first.keys().asSequence().toSet())
        assertEquals(collection, first.getLong("id"))
        assertEquals("Películas \"favoritas\"", first.getString("name"))
        val typeJson = first.getJSONArray("tagTypes").getJSONObject(0)
        assertEquals(setOf("id", "name", "priorityOrder", "tags"), typeJson.keys().asSequence().toSet())
        assertEquals(type, typeJson.getLong("id"))
        assertEquals(1L, typeJson.getLong("priorityOrder"))
        val firstTag = typeJson.getJSONArray("tags").getJSONObject(0)
        assertEquals(setOf("id", "name", "color", "priorityOrder"), firstTag.keys().asSequence().toSet())
        assertEquals(tags[0].id, firstTag.getLong("id"))
        assertEquals("GREEN", firstTag.getString("color"))
        val items = first.getJSONArray("items")
        assertEquals(2, items.length())
        val firstItem = items.getJSONObject(0)
        assertEquals(setOf("id", "name", "tagIds"), firstItem.keys().asSequence().toSet())
        assertEquals(item, firstItem.getLong("id"))
        assertEquals(tags[0].id, firstItem.getJSONArray("tagIds").getLong(0))
        assertEquals(withoutTags, items.getJSONObject(1).getLong("id"))
        assertEquals(0, items.getJSONObject(1).getJSONArray("tagIds").length())
        assertEquals(0, collections.getJSONObject(1).getJSONArray("tagTypes").length())
        assertEquals(0, collections.getJSONObject(1).getJSONArray("items").length())
    }

    @Test fun emptyExportAndDestinationCancellationAndWriting() = runBlocking {
        val model = withContext(Dispatchers.Main) { ExportViewModel(exporter) }
        withContext(Dispatchers.Main) { model.prepare() }
        withTimeout(5000) { model.state.first { it.phase == ExportPhase.READY } }
        withContext(Dispatchers.Main) { assertNotNull(model.beginChoosing()); model.destinationSelected(null) }
        assertEquals(ExportPhase.IDLE, model.state.value.phase)
        assertNull(model.state.value.notice)
        withContext(Dispatchers.Main) { model.prepare() }
        withTimeout(5000) { model.state.first { it.phase == ExportPhase.READY } }
        val output = File.createTempFile("pinax-export-test-", ".json", context.cacheDir)
        try {
            withContext(Dispatchers.Main) { assertNotNull(model.beginChoosing()); model.destinationSelected(Uri.fromFile(output)) }
            withTimeout(5000) { model.state.first { it.notice == ExportNotice.SUCCESS } }
            val root = JSONObject(output.readText(Charsets.UTF_8))
            assertEquals(0, root.getJSONArray("collections").length())
        } finally { output.delete() }
    }

    @Test fun inaccessibleDestinationReportsFailureWithoutChangingData() = runBlocking {
        repository.createCollection("Colección")
        val model = withContext(Dispatchers.Main) { ExportViewModel(exporter) }
        withContext(Dispatchers.Main) { model.prepare() }
        withTimeout(5000) { model.state.first { it.phase == ExportPhase.READY } }
        withContext(Dispatchers.Main) { model.beginChoosing(); model.destinationSelected(Uri.parse("content://invalid.pinax.test/document")) }
        withTimeout(5000) { model.state.first { it.notice == ExportNotice.FAILURE } }
        assertEquals(listOf("Colección"), repository.collections().map { it.name })
    }

    @Test fun exportPreservesLongIdentifiersWithoutFloatingPointConversion() = runBlocking {
        val id = 9_007_199_254_740_993L
        db.pinaxDao().insertCollection(CollectionEntity(id = id, name = "Grande"))
        val root = JSONObject(exporter.prepare().json)
        assertEquals(id, root.getJSONArray("collections").getJSONObject(0).getLong("id"))
    }
}
