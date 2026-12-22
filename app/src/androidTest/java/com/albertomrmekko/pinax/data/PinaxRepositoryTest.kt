package com.albertomrmekko.pinax.data

import androidx.room3.Room
import androidx.room3.executeSQL
import androidx.room3.useWriterConnection
import androidx.room3.withWriteTransaction
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.albertomrmekko.pinax.collections.CollectionError
import com.albertomrmekko.pinax.collections.CollectionsViewModel
import com.albertomrmekko.pinax.tags.TagTypesViewModel
import com.albertomrmekko.pinax.tags.ItemError
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeout
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Assert.assertFalse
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
        repository.editType(type, "Estado", listOf(EditedTag(tags[0].id, tags[0].name, tags[0].color)))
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
            repository.editType(type, "Tipo", emptyList())
            throw AssertionError("Se eliminó la última etiqueta")
        } catch (_: IllegalArgumentException) { }
        assertTrue(repository.assignments(second).isEmpty())
        assertEquals(1, repository.tags(type).size)
    }

    @Test fun namesAreNormalizedWithinTheirRespectiveScopes() = runBlocking {
        val first = repository.createCollection("  Canción  ")
        assertEquals("Canción", repository.collections().single().name)
        assertTrue(runCatching { repository.createCollection(" CANCION ") }.isFailure)
        repository.createCollection("Año")
        assertTrue(runCatching { repository.createCollection("An\u0303o") }.isFailure)
        val second = repository.createCollection("Ano")
        repository.createCollection("Toy Story")
        repository.createCollection("Toy  Story")
        val type = repository.createType(first, "Estado", listOf(NewTag("Vista", "BLUE")))
        assertTrue(runCatching { repository.createType(first, "ÉSTADO", listOf(NewTag("Otro", "BLUE"))) }.isFailure)
        assertTrue(runCatching { repository.createType(first, "Otro", listOf(NewTag("VÍSTA", "RED"))) }.isFailure)
        repository.createType(second, "Estado", listOf(NewTag("Vista", "BLUE")))
        repository.createItem(first, "Matrix", emptyList())
        assertTrue(runCatching { repository.createItem(first, "MÁTRIX", emptyList()) }.isFailure)
        repository.createItem(second, "Matrix", emptyList())
        assertEquals(1, repository.tags(type).size)
    }

    @Test fun namesValidateLimitsAndPreserveAllowedText() = runBlocking {
        assertTrue(runCatching { repository.createCollection("  ") }.isFailure)
        assertTrue(runCatching { repository.createCollection("a".repeat(51)) }.isFailure)
        assertTrue(runCatching { repository.createCollection("Título 😀") }.isFailure)
        repository.createCollection(" (Año 2026) ")
        repository.createCollection("a".repeat(50))
        assertEquals("(Año 2026)", repository.collections().first().name)
    }

    @Test fun sqliteRejectsDuplicateTypeAndMismatchedForeignKey() = runBlocking {
        val collection = repository.createCollection("C")
        val firstType = repository.createType(collection, "T1", listOf(NewTag("A", "BLUE"), NewTag("B", "RED")))
        val secondType = repository.createType(collection, "T2", listOf(NewTag("C", "GREEN")))
        val tags = repository.tags(firstType)
        val item = repository.createItem(collection, "I", listOf(tags[0].id))
        val duplicate = runCatching { db.useWriterConnection { it.executeSQL("INSERT INTO item_tags(item_id, tag_type_id, tag_id) VALUES ($item, $firstType, ${tags[1].id})") } }
        val mismatch = runCatching { db.useWriterConnection { it.executeSQL("INSERT INTO item_tags(item_id, tag_type_id, tag_id) VALUES ($item, $secondType, ${tags[0].id})") } }
        assertTrue(duplicate.isFailure)
        assertTrue(mismatch.isFailure)
        assertEquals(tags[0].id, repository.assignments(collection).single().tagId)
    }

    @Test fun cascadesAndAutoincrementSurviveDeletes() = runBlocking {
        val collection = repository.createCollection("C")
        val type = repository.createType(collection, "T", listOf(NewTag("A", "BLUE"), NewTag("B", "RED")))
        val tags = repository.tags(type)
        val item = repository.createItem(collection, "I", listOf(tags[0].id))
        repository.editType(type, "T", listOf(EditedTag(tags[1].id, tags[1].name, tags[1].color)))
        assertTrue(repository.assignments(collection).isEmpty())
        repository.setAssignment(item, type, tags[1].id)
        repository.deleteType(type)
        assertTrue(repository.assignments(collection).isEmpty())
        val nextType = repository.createType(collection, "Nuevo", listOf(NewTag("Nueva", "GREEN")))
        assertTrue(nextType > type)
        assertTrue(repository.tags(nextType).single().id > tags.last().id)
        repository.deleteItem(item)
        assertTrue(repository.createItem(collection, "I2", emptyList()) > item)
        repository.deleteCollection(collection)
        assertTrue(repository.items(collection).isEmpty())
        assertTrue(repository.types(collection).isEmpty())
        assertTrue(repository.createCollection("C2") > collection)
    }

    @Test fun exceptionAfterWritesRollsBackTransaction() = runBlocking {
        val collection = repository.createCollection("Original")
        val dao = db.pinaxDao()
        val result = runCatching {
            db.withWriteTransaction {
                dao.updateCollection(CollectionEntity(collection, "Cambiada"))
                dao.insertItem(ItemEntity(collectionId = collection, name = "Temporal", position = 1))
                error("Fallo inducido")
            }
        }
        assertTrue(result.isFailure)
        assertEquals("Original", repository.collections().single().name)
        assertTrue(repository.items(collection).isEmpty())
    }

    @Test fun multipleTypesUseLexicographicPriorityAndIdTieBreak() = runBlocking {
        val collection = repository.createCollection("C")
        val first = repository.createType(collection, "Primero", listOf(NewTag("A", "BLUE")))
        val second = repository.createType(collection, "Segundo", listOf(NewTag("B", "RED")))
        val a = repository.tags(first).single().id
        val b = repository.tags(second).single().id
        val neither = repository.createItem(collection, "Ninguna", emptyList())
        val secondOnly = repository.createItem(collection, "Segunda", listOf(b))
        val firstOnly = repository.createItem(collection, "Primera", listOf(a))
        val both = repository.createItem(collection, "Ambas", listOf(a, b))
        val bothLater = repository.createItem(collection, "Ambas después", listOf(a, b))
        assertEquals(listOf(both, bothLater, firstOnly, secondOnly, neither), repository.items(collection).map { it.id })
        repository.reorderTypes(collection, listOf(second, first))
        assertEquals(listOf(both, bothLater, secondOnly, firstOnly, neither), repository.items(collection).map { it.id })
        repository.setAssignment(both, second, null)
        assertEquals(listOf(bothLater, secondOnly, firstOnly, both, neither), repository.items(collection).map { it.id })
        assertEquals(repository.items(collection).size, repository.items(collection).map { it.position }.toSet().size)
        assertFalse(repository.items(collection).any { it.position <= 0 })
    }

    @Test fun collectionViewModelCreatesRenamesValidatesAndDeletes() = runBlocking {
        val viewModel = withContext(Dispatchers.Main) { CollectionsViewModel(repository) }
        withTimeout(5000) { viewModel.state.first { !it.loading } }
        withContext(Dispatchers.Main) { viewModel.save(null, "  Películas  ") {} }
        val created = withTimeout(5000) { viewModel.state.first { it.collections.size == 1 && !it.busy } }.collections.single()
        assertEquals("Películas", created.name)
        withContext(Dispatchers.Main) { viewModel.save(null, "peliculas") {} }
        withTimeout(5000) { viewModel.state.first { it.error == CollectionError.DUPLICATE_NAME } }
        withContext(Dispatchers.Main) { viewModel.save(created.id, "Series") {} }
        withTimeout(5000) { viewModel.state.first { it.collections.singleOrNull()?.name == "Series" && !it.busy } }
        assertEquals(created.id, repository.collections().single().id)
        withContext(Dispatchers.Main) { viewModel.delete(created.id) {} }
        withTimeout(5000) { viewModel.state.first { it.collections.isEmpty() && !it.busy } }
        assertTrue(repository.collections().isEmpty())
    }

    @Test fun editingTypePreservesTagIdentityAssignmentsAndAddsNewTagsAtEnd() = runBlocking {
        val collection = repository.createCollection("Colección")
        val type = repository.createType(collection, "Estado", listOf(NewTag("Pendiente", "BLUE"), NewTag("Vista", "GREEN")))
        val original = repository.tags(type)
        val item = repository.createItem(collection, "Elemento", listOf(original[0].id))

        repository.editType(type, "Situación", listOf(
            EditedTag(original[0].id, "Por ver", "RED"),
            EditedTag(original[1].id, "Vista", "GREEN"),
            EditedTag(null, "En curso", "YELLOW"),
        ))

        val edited = repository.tags(type)
        assertEquals(listOf("Por ver", "Vista", "En curso"), edited.map { it.name })
        assertEquals(original.map { it.id }, edited.take(2).map { it.id })
        assertEquals("RED", edited.first().color)
        assertEquals(original[0].id, repository.assignments(collection).single { it.itemId == item }.tagId)
        assertEquals(listOf(1L, 2L, 3L), edited.map { it.priorityOrder })
        assertEquals("Situación", repository.types(collection).single().name)
    }

    @Test fun invalidTypeEditDoesNotChangeTypeOrTags() = runBlocking {
        val collection = repository.createCollection("Colección")
        val type = repository.createType(collection, "Estado", listOf(NewTag("Pendiente", "BLUE")))
        val original = repository.tags(type).single()
        val result = runCatching {
            repository.editType(type, "Cambiado", listOf(
                EditedTag(original.id, "Pendiente", "BLUE"),
                EditedTag(null, "PENDIENTE", "RED"),
            ))
        }
        assertTrue(result.isFailure)
        assertEquals("Estado", repository.types(collection).single().name)
        assertEquals(listOf(original), repository.tags(type))
    }

    @Test fun savedTypeEditRemovesOmittedTagAndItsAssignmentsAtomically() = runBlocking {
        val collection = repository.createCollection("Colección")
        val type = repository.createType(collection, "Estado", listOf(NewTag("Pendiente", "BLUE"), NewTag("Vista", "GREEN")))
        val tags = repository.tags(type)
        val item = repository.createItem(collection, "Elemento", listOf(tags[0].id))
        assertTrue(runCatching { repository.editType(type, "Cambio", emptyList()) }.isFailure)
        assertEquals(tags, repository.tags(type))
        assertEquals(tags[0].id, repository.assignments(collection).single { it.itemId == item }.tagId)

        repository.editType(type, "Situación", listOf(EditedTag(tags[1].id, "Vista", "GREEN")))
        assertEquals(listOf(tags[1].id), repository.tags(type).map { it.id })
        assertTrue(repository.assignments(collection).isEmpty())
        assertEquals("Situación", repository.types(collection).single().name)
    }

    @Test fun removingDraftTagDoesNotWriteUntilSaving() = runBlocking {
        val collection = repository.createCollection("Colección")
        val type = repository.createType(collection, "Estado", listOf(NewTag("Pendiente", "BLUE"), NewTag("Vista", "GREEN")))
        val original = repository.tags(type)
        val item = repository.createItem(collection, "Elemento", listOf(original[0].id))
        val model = withContext(Dispatchers.Main) { TagTypesViewModel(repository).also { it.open(collection) } }
        val loaded = withTimeout(5000) { model.state.first { !it.loading && it.rows.isNotEmpty() } }
        withContext(Dispatchers.Main) { model.edit(loaded.rows.single()); model.removeTag(0) }
        assertEquals(original, repository.tags(type))
        assertEquals(original[0].id, repository.assignments(collection).single { it.itemId == item }.tagId)
        withContext(Dispatchers.Main) { model.edit(loaded.rows.single()) }
        assertEquals(2, model.state.value.tags.size)
        withContext(Dispatchers.Main) { model.removeTag(0); model.save {} }
        withTimeout(5000) { model.state.first { !it.busy && it.rows.single().tags.size == 1 } }
        assertEquals(listOf(original[1].id), repository.tags(type).map { it.id })
        assertTrue(repository.assignments(collection).isEmpty())
    }

    @Test fun itemViewModelCreatesWithoutTagsRejectsDuplicatesAndDeletes() = runBlocking {
        val collection = repository.createCollection("Colección")
        val model = withContext(Dispatchers.Main) { TagTypesViewModel(repository).also { it.open(collection) } }
        withTimeout(5000) { model.state.first { !it.loading } }
        val createdCallback = CompletableDeferred<Boolean>()
        withContext(Dispatchers.Main) { model.startItem(); model.setItemName("  Película  "); model.createItem { createdCallback.complete(model.state.value.busy) } }
        assertFalse(withTimeout(5000) { createdCallback.await() })
        val created = withTimeout(5000) { model.state.first { !it.busy && it.items.size == 1 } }.items.single()
        assertEquals("Película", created.name)
        assertTrue(repository.assignments(collection).isEmpty())
        withContext(Dispatchers.Main) { model.startItem(); model.setItemName("PELICULA"); model.createItem {} }
        withTimeout(5000) { model.state.first { it.itemError == ItemError.DUPLICATE_NAME } }
        assertEquals(1, repository.items(collection).size)
        val deletedCallback = CompletableDeferred<Boolean>()
        withContext(Dispatchers.Main) { model.deleteItem(created.id) { deletedCallback.complete(model.state.value.busy) } }
        assertFalse(withTimeout(5000) { deletedCallback.await() })
        withTimeout(5000) { model.state.first { !it.busy && it.items.isEmpty() } }
        assertTrue(repository.items(collection).isEmpty())
    }

    @Test fun itemAssignmentsAreDraftedCreatedChangedRemovedAndReordered() = runBlocking {
        val collection = repository.createCollection("Colección")
        val type = repository.createType(collection, "Estado", listOf(NewTag("Primera", "BLUE"), NewTag("Segunda", "RED")))
        val tags = repository.tags(type)
        val otherType = repository.createType(collection, "Clase", listOf(NewTag("Otra", "GREEN")))
        val otherTag = repository.tags(otherType).single()
        val existing = repository.createItem(collection, "Existente", listOf(tags[1].id))
        val model = withContext(Dispatchers.Main) { TagTypesViewModel(repository).also { it.open(collection) } }
        withTimeout(5000) { model.state.first { !it.loading } }
        withContext(Dispatchers.Main) {
            model.startItem()
            model.selectDraftTag(type, tags[0].id)
            model.selectDraftTag(otherType, otherTag.id)
        }
        assertEquals(1, repository.assignments(collection).size)
        withContext(Dispatchers.Main) { model.startItem() }
        assertTrue(model.state.value.itemDraftAssignments.isEmpty())
        withContext(Dispatchers.Main) {
            model.setItemName("Nuevo")
            model.selectDraftTag(type, tags[0].id)
            model.selectDraftTag(otherType, otherTag.id)
            model.createItem {}
        }
        val created = withTimeout(5000) { model.state.first { !it.busy && it.items.size == 2 } }.items.first { it.id != existing }
        assertEquals(listOf(created.id, existing), repository.items(collection).map { it.id })
        assertEquals(setOf(tags[0].id, otherTag.id), repository.assignments(collection).filter { it.itemId == created.id }.map { it.tagId }.toSet())
        withContext(Dispatchers.Main) { model.selectItemTag(created.id, type, tags[1].id) }
        withTimeout(5000) { model.state.first { !it.busy && it.assignments.any { a -> a.itemId == created.id && a.tagId == tags[1].id } } }
        assertEquals(tags[1].id, repository.assignments(collection).single { it.itemId == created.id && it.tagTypeId == type }.tagId)
        withContext(Dispatchers.Main) { model.selectItemTag(created.id, type, null) }
        withTimeout(5000) { model.state.first { !it.busy && it.assignments.none { a -> a.itemId == created.id && a.tagTypeId == type } } }
        assertEquals(listOf(existing, created.id), repository.items(collection).map { it.id })
        val reopened = withContext(Dispatchers.Main) { TagTypesViewModel(repository).also { it.open(collection) } }
        val loaded = withTimeout(5000) { reopened.state.first { !it.loading } }
        assertEquals(listOf(otherTag.id), loaded.assignments.filter { it.itemId == created.id }.map { it.tagId })
        assertTrue(runCatching { repository.createItem(collection, "Inválido", listOf(tags[0].id, tags[1].id)) }.isFailure)
        assertEquals(2, repository.items(collection).size)
    }

    @Test fun sortDraftCanBeDiscardedAndSavedWithAllPrioritiesAndPositions() = runBlocking {
        val collection = repository.createCollection("Colección")
        val first = repository.createType(collection, "Estado", listOf(NewTag("Pendiente", "BLUE"), NewTag("Vista", "GREEN")))
        val second = repository.createType(collection, "Clase", listOf(NewTag("Película", "RED")))
        val tags = repository.tags(first)
        val secondTag = repository.tags(second).single()
        val firstItem = repository.createItem(collection, "Primero", listOf(tags[0].id))
        val secondItem = repository.createItem(collection, "Segundo", listOf(tags[1].id, secondTag.id))
        val noTags = repository.createItem(collection, "Sin etiquetas", emptyList())
        val model = withContext(Dispatchers.Main) { TagTypesViewModel(repository).also { it.open(collection) } }
        withTimeout(5000) { model.state.first { !it.loading } }
        withContext(Dispatchers.Main) { model.startSort(); model.moveSortType(second, -1); model.moveSortTag(first, tags[1].id, -1) }
        assertEquals(listOf(first, second), repository.types(collection).map { it.id })
        assertEquals(tags.map { it.id }, repository.tags(first).map { it.id })
        withContext(Dispatchers.Main) { model.startSort() }
        assertEquals(listOf(first, second), model.state.value.sortDraft.map { it.type.id })
        withContext(Dispatchers.Main) { model.moveSortType(second, -1); model.moveSortTag(first, tags[1].id, -1) }
        val saved = CompletableDeferred<Unit>()
        withContext(Dispatchers.Main) { model.saveSort { saved.complete(Unit) } }
        withTimeout(5000) { saved.await() }
        assertEquals(listOf(second, first), repository.types(collection).map { it.id })
        assertEquals(tags.map { it.id }.reversed(), repository.tags(first).map { it.id })
        assertEquals(listOf(1L, 2L), repository.types(collection).map { it.priorityOrder })
        assertEquals(listOf(1L, 2L), repository.tags(first).map { it.priorityOrder })
        assertEquals(listOf(secondItem, firstItem, noTags), repository.items(collection).map { it.id })
        assertEquals(listOf(1L, 2L, 3L), repository.items(collection).map { it.position })
        val reopened = withContext(Dispatchers.Main) { TagTypesViewModel(repository).also { it.open(collection) } }
        val loaded = withTimeout(5000) { reopened.state.first { !it.loading } }
        assertEquals(listOf(second, first), loaded.rows.map { it.type.id })
        assertEquals(tags.map { it.id }.reversed(), loaded.rows.single { it.type.id == first }.tags.map { it.id })
    }

    @Test fun sortSaveRollsBackAllPrioritiesIfPositionUpdateFails() = runBlocking {
        val collection = repository.createCollection("Colección")
        val first = repository.createType(collection, "Primero", listOf(NewTag("A", "BLUE"), NewTag("B", "RED")))
        val second = repository.createType(collection, "Segundo", listOf(NewTag("C", "GREEN")))
        val firstTags = repository.tags(first)
        val secondTags = repository.tags(second)
        repository.createItem(collection, "Elemento", listOf(firstTags.first().id))
        val originalItems = repository.items(collection)
        db.useWriterConnection { it.executeSQL("CREATE TRIGGER fail_sort BEFORE UPDATE OF position ON items BEGIN SELECT RAISE(ABORT, 'forced failure'); END") }
        val result = runCatching { repository.saveSortOrder(collection, listOf(second, first), mapOf(first to firstTags.map { it.id }.reversed(), second to secondTags.map { it.id })) }
        assertTrue(result.isFailure)
        assertEquals(listOf(first, second), repository.types(collection).map { it.id })
        assertEquals(firstTags, repository.tags(first))
        assertEquals(originalItems, repository.items(collection))
    }

    @Test fun searchAndFiltersFollowDraftApplicationAndDetailUpdates() = runBlocking {
        val collection = repository.createCollection("Colección")
        val type = repository.createType(collection, "Estado", listOf(NewTag("Vista", "BLUE"), NewTag("Pendiente", "RED")))
        val tags = repository.tags(type)
        val matching = repository.createItem(collection, "Canción de año", listOf(tags[0].id))
        val other = repository.createItem(collection, "Canción de ano", listOf(tags[1].id))
        val model = withContext(Dispatchers.Main) { TagTypesViewModel(repository).also { it.open(collection) } }
        withTimeout(5000) { model.state.first { !it.loading } }
        withContext(Dispatchers.Main) {
            model.setSearch("cancion")
            model.openFilters()
            model.selectFilter(type, TagFilter.Tagged(tags[0].id))
        }
        assertEquals(listOf(matching, other), model.state.value.visibleItems.map { it.id })
        withContext(Dispatchers.Main) { model.cancelFilters() }
        assertTrue(model.state.value.filters.isEmpty())
        withContext(Dispatchers.Main) { model.openFilters(); model.selectFilter(type, TagFilter.Tagged(tags[0].id)); model.applyFilters() }
        assertEquals(listOf(matching), model.state.value.visibleItems.map { it.id })
        withContext(Dispatchers.Main) { model.openFilters() }
        assertEquals(TagFilter.Tagged(tags[0].id), model.state.value.filterDraft[type])
        withContext(Dispatchers.Main) { model.selectFilter(type, TagFilter.Untagged); model.cancelFilters(); model.openFilters() }
        assertEquals(TagFilter.Tagged(tags[0].id), model.state.value.filterDraft[type])
        withContext(Dispatchers.Main) { model.applyFilters(); model.openFilters() }
        assertEquals(TagFilter.Tagged(tags[0].id), model.state.value.filterDraft[type])
        withContext(Dispatchers.Main) { model.selectFilter(type, TagFilter.Untagged); model.applyFilters(); model.openFilters() }
        assertEquals(TagFilter.Untagged, model.state.value.filterDraft[type])
        withContext(Dispatchers.Main) { model.selectFilter(type, TagFilter.Tagged(tags[0].id)); model.applyFilters() }
        withContext(Dispatchers.Main) { model.cancelFilters(); model.selectItemTag(matching, type, tags[1].id) }
        val changed = withTimeout(5000) { model.state.first { !it.busy && it.assignments.any { a -> a.itemId == matching && a.tagId == tags[1].id } } }
        assertEquals("cancion", changed.search)
        assertEquals(TagFilter.Tagged(tags[0].id), changed.filters[type])
        assertTrue(changed.visibleItems.isEmpty())
        withContext(Dispatchers.Main) { model.clearSearchAndFilters() }
        assertEquals("", model.state.value.search)
        assertTrue(model.state.value.filters.isEmpty())
        assertEquals(repository.items(collection).map { it.id }, model.state.value.visibleItems.map { it.id })
        withContext(Dispatchers.Main) { model.setSearch("año"); model.open(collection) }
        withTimeout(5000) { model.state.first { !it.loading } }
        assertFalse(model.state.value.hasActiveCriteria)
    }
}
