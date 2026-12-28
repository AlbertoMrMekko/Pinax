package com.albertomrmekko.pinax.tags

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.albertomrmekko.pinax.data.*
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

internal data class TypeRow(val type: TagTypeEntity, val tags: List<TagEntity>)
internal fun assignedTagsByItem(rows: List<TypeRow>, assignments: List<ItemTagEntity>): Map<Long, List<TagEntity>> {
    val tagsByType = rows.associate { row -> row.type.id to row.tags.associateBy { it.id } }
    val groupOrder = rows.mapIndexed { index, row -> row.type.id to index }.toMap()
    return assignments.groupBy { it.itemId }.mapValues { (_, itemAssignments) ->
        itemAssignments.sortedBy { groupOrder[it.tagTypeId] ?: Int.MAX_VALUE }
            .mapNotNull { tagsByType[it.tagTypeId]?.get(it.tagId) }
    }
}

internal data class TagDraft(val id: Long?, val name: String, val color: String)
internal enum class ItemError { INVALID_NAME, DUPLICATE_NAME, OPERATION_FAILED }
internal data class TagTypesState(val collectionId: Long = 0, val rows: List<TypeRow> = emptyList(), val sortDraft: List<TypeRow> = emptyList(), val sortError: Boolean = false, val items: List<ItemEntity> = emptyList(), val assignments: List<ItemTagEntity> = emptyList(), val search: String = "", val filters: Map<Long, TagFilter> = emptyMap(), val filterDraft: Map<Long, TagFilter> = emptyMap(), val filterPanelOpen: Boolean = false, val itemDraftAssignments: Map<Long, Long> = emptyMap(), val editing: Long? = null, val name: String = "", val tags: List<TagDraft> = emptyList(), val loading: Boolean = true, val busy: Boolean = false, val error: Boolean = false, val itemName: String = "", val itemError: ItemError? = null) {
    val visibleItems: List<ItemEntity> get() = ItemFilters.apply(items, assignments, search, filters)
    val hasActiveCriteria: Boolean get() = search.isNotEmpty() || filters.isNotEmpty()
}

internal class TagTypesViewModel(private val repository: PinaxRepository) : ViewModel() {
    private val mutable = MutableStateFlow(TagTypesState())
    val state = mutable.asStateFlow()

    fun open(collectionId: Long) {
        mutable.value = TagTypesState(collectionId = collectionId)
        reload()
    }
    fun reload() = viewModelScope.launch {
        val id = mutable.value.collectionId
        try {
            Log.d("TagTypesViewModel", "Loading collection data")
            val rows = repository.types(id).map { TypeRow(it, repository.tags(it.id)) }
            val items = repository.items(id)
            val assignments = repository.assignments(id)
            if (mutable.value.collectionId != id) return@launch
            mutable.update { it.copy(rows = rows, items = items, assignments = assignments, loading = false, error = false) }
            Log.d("TagTypesViewModel", "Collection data loaded")
        } catch (e: CancellationException) { throw e }
        catch (_: Exception) { Log.e("TagTypesViewModel", "Failed to load collection data"); if (mutable.value.collectionId == id) mutable.update { it.copy(loading = false, error = true) } }
    }
    fun edit(row: TypeRow?) {
        mutable.update { it.copy(editing = row?.type?.id, name = row?.type?.name ?: "", tags = row?.tags?.map { tag -> TagDraft(tag.id, tag.name, tag.color) } ?: emptyList(), error = false) }
    }
    fun setName(name: String) { mutable.update { it.copy(name = name, error = false) } }
    fun addTag() { mutable.update { it.copy(tags = it.tags + TagDraft(null, "", TagColor.YELLOW.name), error = false) } }
    fun updateTag(index: Int, tag: TagDraft) { mutable.update { it.copy(tags = it.tags.toMutableList().apply { set(index, tag) }, error = false) } }
    fun removeTag(index: Int) { mutable.update { it.copy(tags = it.tags.filterIndexed { i, _ -> i != index }, error = false) } }
    fun setSearch(value: String) { mutable.update { it.copy(search = value) } }
    fun openFilters() { mutable.update { it.copy(filterDraft = it.filters.toMap(), filterPanelOpen = true) } }
    fun selectFilter(typeId: Long, filter: TagFilter?) {
        mutable.update { state ->
            val row = state.rows.firstOrNull { it.type.id == typeId }
            if (row == null || (filter is TagFilter.Tagged && row.tags.none { it.id == filter.tagId })) state
            else state.copy(filterDraft = if (filter == null) state.filterDraft - typeId else state.filterDraft + (typeId to filter))
        }
    }
    fun applyFilters() {
        Log.d("TagTypesViewModel", "Applying item filters")
        mutable.update { it.copy(filters = it.filterDraft, filterPanelOpen = false) }
    }
    fun cancelFilters() { mutable.update { it.copy(filterDraft = emptyMap(), filterPanelOpen = false) } }
    fun clearSearchAndFilters() {
        Log.d("TagTypesViewModel", "Clearing item search and filters")
        mutable.update { it.copy(search = "", filters = emptyMap(), filterDraft = emptyMap(), filterPanelOpen = false) }
    }
    fun startSort() { mutable.update { it.copy(sortDraft = it.rows, sortError = false) } }
    fun moveSortType(typeId: Long, direction: Int) {
        mutable.update { state ->
            if (state.busy) state else state.copy(sortDraft = state.sortDraft.moveOne(state.sortDraft.indexOfFirst { it.type.id == typeId }, direction))
        }
    }
    fun moveSortTag(typeId: Long, tagId: Long, direction: Int) {
        mutable.update { state ->
            if (state.busy) state else state.copy(sortDraft = state.sortDraft.map { row ->
                if (row.type.id != typeId) row else row.copy(tags = row.tags.moveOne(row.tags.indexOfFirst { it.id == tagId }, direction))
            })
        }
    }
    fun saveSort(done: () -> Unit) {
        val snapshot = mutable.value
        if (snapshot.busy || snapshot.loading) return
        mutable.update { it.copy(busy = true, sortError = false) }
        viewModelScope.launch {
            try {
                Log.d("TagTypesViewModel", "Saving sort order")
                repository.saveSortOrder(snapshot.collectionId, snapshot.sortDraft.map { it.type.id }, snapshot.sortDraft.associate { it.type.id to it.tags.map { tag -> tag.id } })
                val rows = repository.types(snapshot.collectionId).map { TypeRow(it, repository.tags(it.id)) }
                val items = repository.items(snapshot.collectionId)
                mutable.update { it.copy(rows = rows, items = items, busy = false) }
                Log.d("TagTypesViewModel", "Sort order saved")
                done()
            } catch (e: CancellationException) { throw e }
            catch (_: Exception) { Log.e("TagTypesViewModel", "Failed to save sort order"); mutable.update { it.copy(busy = false, sortError = true) } }
        }
    }
    fun startItem() { mutable.update { it.copy(itemName = "", itemDraftAssignments = emptyMap(), itemError = null) } }
    fun selectDraftTag(typeId: Long, tagId: Long?) {
        mutable.update { state ->
            if (state.busy || state.rows.none { it.type.id == typeId && (tagId == null || it.tags.any { tag -> tag.id == tagId }) }) state
            else state.copy(itemDraftAssignments = if (tagId == null) state.itemDraftAssignments - typeId else state.itemDraftAssignments + (typeId to tagId), itemError = null)
        }
    }
    fun clearItemError() { mutable.update { it.copy(itemError = null) } }
    fun setItemName(name: String) { mutable.update { it.copy(itemName = name, itemError = null) } }
    fun createItem(done: () -> Unit) {
        val snapshot = mutable.value
        if (snapshot.busy) return
        if (runCatching { NameRules.validate(snapshot.itemName) }.isFailure) {
            mutable.update { it.copy(itemError = ItemError.INVALID_NAME) }
            return
        }
        mutable.update { it.copy(busy = true, itemError = null) }
        viewModelScope.launch {
            try {
                Log.d("TagTypesViewModel", "Creating item")
                repository.createItem(snapshot.collectionId, snapshot.itemName, snapshot.itemDraftAssignments.values.toList())
                val items = repository.items(snapshot.collectionId)
                val assignments = repository.assignments(snapshot.collectionId)
                mutable.update { it.copy(items = items, assignments = assignments, busy = false) }
                Log.d("TagTypesViewModel", "Item created")
                done()
            } catch (e: CancellationException) { throw e }
            catch (_: IllegalArgumentException) { mutable.update { it.copy(busy = false, itemError = ItemError.DUPLICATE_NAME) } }
            catch (_: Exception) { Log.e("TagTypesViewModel", "Failed to create item"); mutable.update { it.copy(busy = false, itemError = ItemError.OPERATION_FAILED) } }
        }
    }
    fun selectItemTag(itemId: Long, typeId: Long, tagId: Long?) {
        val snapshot = mutable.value
        if (snapshot.busy || snapshot.items.none { it.id == itemId } || snapshot.rows.none { it.type.id == typeId && (tagId == null || it.tags.any { tag -> tag.id == tagId }) }) return
        if (snapshot.assignments.firstOrNull { it.itemId == itemId && it.tagTypeId == typeId }?.tagId == tagId) return
        mutable.update { it.copy(busy = true, itemError = null) }
        viewModelScope.launch {
            try {
                Log.d("TagTypesViewModel", "Updating item assignment")
                repository.setAssignment(itemId, typeId, tagId)
                val items = repository.items(snapshot.collectionId)
                val assignments = repository.assignments(snapshot.collectionId)
                mutable.update { it.copy(items = items, assignments = assignments, busy = false) }
                Log.d("TagTypesViewModel", "Item assignment updated")
            } catch (e: CancellationException) { throw e }
            catch (_: Exception) { Log.e("TagTypesViewModel", "Failed to update item assignment"); mutable.update { it.copy(busy = false, itemError = ItemError.OPERATION_FAILED) } }
        }
    }
    fun deleteItem(id: Long, done: () -> Unit) {
        if (mutable.value.busy) return
        mutable.update { it.copy(busy = true, itemError = null) }
        viewModelScope.launch {
            try {
                Log.d("TagTypesViewModel", "Deleting item")
                val item = mutable.value.items.firstOrNull { it.id == id }
                requireNotNull(item)
                repository.deleteItem(id)
                val items = repository.items(mutable.value.collectionId)
                val assignments = repository.assignments(mutable.value.collectionId)
                mutable.update { it.copy(items = items, assignments = assignments, busy = false) }
                Log.d("TagTypesViewModel", "Item deleted")
                done()
            } catch (e: CancellationException) { throw e }
            catch (_: Exception) { Log.e("TagTypesViewModel", "Failed to delete item"); mutable.update { it.copy(busy = false, itemError = ItemError.OPERATION_FAILED) } }
        }
    }
    fun save(done: () -> Unit) {
        val snapshot = mutable.value
        if (snapshot.busy) return
        mutable.update { it.copy(busy = true, error = false) }
        viewModelScope.launch {
            try {
                Log.d("TagTypesViewModel", "Saving tag type")
                if (snapshot.editing == null) repository.createType(snapshot.collectionId, snapshot.name, snapshot.tags.map { NewTag(it.name, it.color) })
                else repository.editType(snapshot.editing, snapshot.name, snapshot.tags.map { EditedTag(it.id, it.name, it.color) })
                val rows = repository.types(snapshot.collectionId).map { TypeRow(it, repository.tags(it.id)) }
                val items = repository.items(snapshot.collectionId)
                val assignments = repository.assignments(snapshot.collectionId)
                mutable.update { it.copy(rows = rows, items = items, assignments = assignments, busy = false) }
                Log.d("TagTypesViewModel", "Tag type saved")
                done()
            } catch (e: CancellationException) { throw e }
            catch (_: Exception) { Log.e("TagTypesViewModel", "Failed to save tag type"); mutable.update { it.copy(busy = false, error = true) } }
        }
    }
    fun delete(id: Long, done: () -> Unit) {
        if (mutable.value.busy) return
        mutable.update { it.copy(busy = true, error = false) }
        viewModelScope.launch {
            try {
                Log.d("TagTypesViewModel", "Deleting tag type")
                repository.deleteType(id)
                val rows = repository.types(mutable.value.collectionId).map { TypeRow(it, repository.tags(it.id)) }
                val items = repository.items(mutable.value.collectionId)
                val assignments = repository.assignments(mutable.value.collectionId)
                mutable.update { it.copy(rows = rows, items = items, assignments = assignments, busy = false) }
                Log.d("TagTypesViewModel", "Tag type deleted")
                done()
            } catch (e: CancellationException) { throw e }
            catch (_: Exception) { Log.e("TagTypesViewModel", "Failed to delete tag type"); mutable.update { it.copy(busy = false, error = true) } }
        }
    }

    class Factory(private val repository: PinaxRepository) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            require(modelClass.isAssignableFrom(TagTypesViewModel::class.java))
            return TagTypesViewModel(repository) as T
        }
    }
}

private fun <T> List<T>.moveOne(index: Int, direction: Int): List<T> {
    if (index !in indices || direction !in listOf(-1, 1) || index + direction !in indices) return this
    return toMutableList().apply { add(index + direction, removeAt(index)) }
}
