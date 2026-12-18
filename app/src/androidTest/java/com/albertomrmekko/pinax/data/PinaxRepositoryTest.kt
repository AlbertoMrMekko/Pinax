package com.albertomrmekko.pinax.data

import androidx.room3.Room
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class PinaxRepositoryTest {
    private lateinit var db: PinaxDatabase
    private lateinit var repository: PinaxRepository

    @Before fun setup() {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        db = Room.inMemoryDatabaseBuilder(context, PinaxDatabase::class.java).build()
        repository = PinaxRepository(db)
    }

    @After fun close() = db.close()

    @Test fun orderAndAssociationsRemainConsistent() = runBlocking {
        val collection = repository.createCollection("Películas")
        val type = repository.createType(collection, "Estado", listOf(NewTag("Vista", "BLUE"), NewTag("Pendiente", "RED")))
        val tags = repository.tags(type)
        assertEquals(listOf("BLUE", "RED"), tags.map { it.color })
        val untagged = repository.createItem(collection, "A", emptyList())
        val tagged = repository.createItem(collection, "B", listOf(tags[1].id))
        assertEquals(listOf(tagged, untagged), repository.items(collection).map { it.id })
        repository.setAssignment(untagged, type, tags[0].id)
        assertEquals(listOf(untagged, tagged), repository.items(collection).map { it.id })
        repository.reorderTags(type, tags.map { it.id }.reversed())
        assertEquals(listOf(tagged, untagged), repository.items(collection).map { it.id })
        repository.deleteTag(tags[1].id)
        assertEquals(listOf(untagged, tagged), repository.items(collection).map { it.id })
        assertEquals(1, repository.assignments(collection).size)
    }

    @Test fun failedCreationDoesNotLeavePartialData() = runBlocking {
        val collection = repository.createCollection("Cine")
        try {
            repository.createType(collection, "Tipo", listOf(NewTag("Azul", "BLUE"), NewTag(" AZÚL ", "RED")))
            throw AssertionError("Se aceptó una etiqueta duplicada")
        } catch (_: IllegalArgumentException) { }
        assertTrue(repository.types(collection).isEmpty())
    }

    @Test fun assignmentsCannotCrossCollectionsAndLastTagCannotBeRemoved() = runBlocking {
        val first = repository.createCollection("Uno")
        val second = repository.createCollection("Dos")
        val type = repository.createType(first, "Tipo", listOf(NewTag("Etiqueta", "GREEN")))
        val tag = repository.tags(type).single()
        val item = repository.createItem(second, "Elemento", emptyList())
        try {
            repository.setAssignment(item, type, tag.id)
            throw AssertionError("Se aceptó una asociación entre colecciones")
        } catch (_: IllegalArgumentException) { }
        try {
            repository.deleteTag(tag.id)
            throw AssertionError("Se eliminó la última etiqueta")
        } catch (_: IllegalArgumentException) { }
        assertTrue(repository.assignments(second).isEmpty())
        assertEquals(1, repository.tags(type).size)
    }
}
