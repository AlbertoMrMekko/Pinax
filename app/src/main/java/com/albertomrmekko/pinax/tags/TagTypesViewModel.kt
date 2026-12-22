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
internal data class TagDraft(val id: Long?, val name: String, val color: String)
internal enum class ItemError { INVALID_NAME, DUPLICATE_NAME, OPERATION_FAILED }
internal data class TagTypesState(val collectionId: Long = 0, val rows: List<TypeRow> = emptyList(), val items: List<ItemEntity> = emptyList(), val editing: Long? = null, val name: String = "", val tags: List<TagDraft> = emptyList(), val loading: Boolean = true, val busy: Boolean = false, val error: Boolean = false, val itemName: String = "", val itemError: ItemError? = null)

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
            if (mutable.value.collectionId != id) return@launch
            mutable.update { it.copy(rows = rows, items = items, loading = false, error = false) }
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
    fun startItem() { mutable.update { it.copy(itemName = "", itemError = null) } }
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
                repository.createItem(snapshot.collectionId, snapshot.itemName, emptyList())
                val items = repository.items(snapshot.collectionId)
                mutable.update { it.copy(items = items, busy = false) }
                Log.d("TagTypesViewModel", "Item created")
                done()
            } catch (e: CancellationException) { throw e }
            catch (_: IllegalArgumentException) { mutable.update { it.copy(busy = false, itemError = ItemError.DUPLICATE_NAME) } }
            catch (_: Exception) { Log.e("TagTypesViewModel", "Failed to create item"); mutable.update { it.copy(busy = false, itemError = ItemError.OPERATION_FAILED) } }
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
                mutable.update { it.copy(items = items, busy = false) }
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
                mutable.update { it.copy(rows = rows, items = items, busy = false) }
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
                mutable.update { it.copy(rows = rows, items = items, busy = false) }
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
