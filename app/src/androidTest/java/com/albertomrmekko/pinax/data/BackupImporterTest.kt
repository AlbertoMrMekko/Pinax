package com.albertomrmekko.pinax.data

import android.net.Uri
import androidx.room3.Room
import androidx.room3.useWriterConnection
import androidx.room3.executeSQL
import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.albertomrmekko.pinax.ImportNotice
import com.albertomrmekko.pinax.ImportPhase
import com.albertomrmekko.pinax.ImportViewModel
import java.io.File
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.cancelAndJoin
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeout
import org.junit.After
import org.junit.Assert.*
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class BackupImporterTest {
    private val context = InstrumentationRegistry.getInstrumentation().targetContext
    private lateinit var db: PinaxDatabase
    private lateinit var repository: PinaxRepository
    private lateinit var importer: BackupImporter
    private lateinit var file: File
    private val fixture = """{"format":"pinax-backup","schemaVersion":1,"exportedAt":"2026-11-25T14:00:00.000Z","collections":[{"id":30,"name":"Cine","tagTypes":[{"id":90,"name":"Estado","priorityOrder":9,"tags":[{"id":80,"name":"Vista","color":"GREEN","priorityOrder":8},{"id":70,"name":"Pendiente","color":"RED","priorityOrder":3}]},{"id":20,"name":"Género","priorityOrder":2,"tags":[{"id":10,"name":"Drama","color":"BLUE","priorityOrder":5}]}],"items":[{"id":99,"name":"Segunda","tagIds":[]},{"id":40,"name":"Primera","tagIds":[80,10]}]}]}"""

    @Before fun setup() {
        db = Room.inMemoryDatabaseBuilder(context, PinaxDatabase::class.java).build()
        repository = PinaxRepository(db)
        importer = BackupImporter(context.contentResolver, repository)
        file = File.createTempFile("pinax-import-", ".json", context.cacheDir)
    }
    @After fun close() { db.close(); file.delete() }

    @Test fun importsIndependentFixtureWithNewIdsRelationsAndOrder() = runBlocking {
        val old = repository.createCollection("Anterior")
        repository.deleteCollection(old)
        file.writeText(fixture, Charsets.UTF_8)
        assertTrue(importer.apply(importer.read(Uri.fromFile(file)), false))
        val collection = repository.collections().single()
        assertTrue(collection.id > old)
        assertEquals("Cine", collection.name)
        val types = repository.types(collection.id)
        assertEquals(listOf("Género", "Estado"), types.map { it.name })
        assertEquals(listOf(1L, 2L), types.map { it.priorityOrder })
        assertEquals(listOf("Pendiente", "Vista"), repository.tags(types[1].id).map { it.name })
        assertEquals(listOf(1L, 2L), repository.tags(types[1].id).map { it.priorityOrder })
        val items = repository.items(collection.id)
        assertEquals(listOf("Primera", "Segunda"), items.map { it.name })
        assertEquals(listOf(1L, 2L), items.map { it.position })
        assertEquals(2, repository.assignments(collection.id).count { it.itemId == items[0].id })
        assertTrue(repository.assignments(collection.id).all { assignment -> repository.tags(assignment.tagTypeId).any { it.id == assignment.tagId } })
    }

    @Test fun cancellationInvalidInputAndRollbackKeepExistingData() = runBlocking {
        val old = repository.createCollection("Anterior")
        file.writeText(fixture, Charsets.UTF_8)
        val data = importer.read(Uri.fromFile(file))
        assertFalse(importer.apply(data, false))
        assertEquals(old, repository.collections().single().id)
        file.writeText(fixture.dropLast(1), Charsets.UTF_8)
        assertTrue(runCatching { importer.read(Uri.fromFile(file)) }.isFailure)
        assertEquals(old, repository.collections().single().id)
        file.writeText(fixture.replace("2026-11-25T14:00:00.000Z", "2026-11-25T24:00:00.000Z"), Charsets.UTF_8)
        assertTrue(runCatching { importer.read(Uri.fromFile(file)) }.isFailure)
        assertEquals(old, repository.collections().single().id)
        db.useWriterConnection { it.executeSQL("CREATE TRIGGER fail_import BEFORE INSERT ON tag_types BEGIN SELECT RAISE(ABORT, 'forced failure'); END") }
        assertTrue(runCatching { importer.apply(data, true) }.isFailure)
        assertEquals(old, repository.collections().single().id)
        assertEquals("Anterior", repository.collections().single().name)
    }

    @Test fun modelConfirmsAndCancelsReplacement() = runBlocking {
        repository.createCollection("Anterior")
        file.writeText(fixture, Charsets.UTF_8)
        val model = withContext(Dispatchers.Main) { ImportViewModel(importer) {} }
        withContext(Dispatchers.Main) { model.beginChoosing(); model.selected(Uri.fromFile(file)) }
        withTimeout(5000) { model.state.first { it.phase == ImportPhase.CONFIRMING } }
        withContext(Dispatchers.Main) { model.cancel() }
        assertEquals("Anterior", repository.collections().single().name)
        withContext(Dispatchers.Main) { model.beginChoosing(); model.selected(Uri.fromFile(file)) }
        withTimeout(5000) { model.state.first { it.phase == ImportPhase.CONFIRMING } }
        withContext(Dispatchers.Main) { model.confirm() }
        withTimeout(5000) { model.state.first { it.notice == ImportNotice.SUCCESS } }
        assertEquals("Cine", repository.collections().single().name)
    }

    @Test fun invalidUtf8AndPickerCancellationKeepData() = runBlocking {
        repository.createCollection("Anterior")
        file.writeBytes(byteArrayOf(0xc3.toByte(), 0x28))
        assertTrue(runCatching { importer.read(Uri.fromFile(file)) }.isFailure)
        val model = withContext(Dispatchers.Main) { ImportViewModel(importer) {} }
        withContext(Dispatchers.Main) { model.beginChoosing(); model.selected(null) }
        assertEquals(ImportPhase.IDLE, model.state.value.phase)
        assertEquals("Anterior", repository.collections().single().name)
    }

    @Test fun importKeepsLocalTheme() = runBlocking {
        val themeFile = File(context.cacheDir, "import-theme-${System.nanoTime()}.preferences_pb")
        val job = Job()
        try {
            val theme = ThemeRepository(PreferenceDataStoreFactory.create(scope = CoroutineScope(job + Dispatchers.IO), produceFile = { themeFile }))
            theme.setDark(false)
            file.writeText(fixture, Charsets.UTF_8)
            assertTrue(importer.apply(importer.read(Uri.fromFile(file)), false))
            assertFalse(theme.isDark.first())
        } finally { job.cancelAndJoin(); themeFile.delete() }
    }

    @Test fun exportThenImportRestoresGraph() = runBlocking {
        val collection = repository.createCollection("Libros")
        val type = repository.createType(collection, "Estado", listOf(NewTag("Leído", "GREEN")))
        repository.createItem(collection, "Uno", listOf(repository.tags(type).single().id))
        val exported = BackupExporter(db, context.contentResolver).prepare().json
        file.writeText(exported, Charsets.UTF_8)
        assertTrue(importer.apply(importer.read(Uri.fromFile(file)), true))
        val restored = repository.collections().single()
        assertTrue(restored.id > collection)
        assertEquals("Libros", restored.name)
        assertEquals("Uno", repository.items(restored.id).single().name)
        assertEquals(1, repository.assignments(restored.id).size)
    }
}

