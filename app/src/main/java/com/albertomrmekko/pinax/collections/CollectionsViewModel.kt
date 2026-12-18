package com.albertomrmekko.pinax.collections

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.albertomrmekko.pinax.data.CollectionEntity
import com.albertomrmekko.pinax.data.CollectionRepository
import com.albertomrmekko.pinax.data.NameRules
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

internal enum class CollectionError { INVALID_NAME, DUPLICATE_NAME, OPERATION_FAILED }

internal data class CollectionsState(
    val collections: List<CollectionEntity> = emptyList(),
    val loading: Boolean = true,
    val busy: Boolean = false,
    val error: CollectionError? = null,
)

internal class CollectionsViewModel(private val repository: CollectionRepository) : ViewModel() {
    private val mutableState = MutableStateFlow(CollectionsState())
    val state = mutableState.asStateFlow()

    init { refresh() }

    fun refresh() = viewModelScope.launch {
        try {
            Log.d(TAG, "Loading collections")
            val collections = repository.collections()
            Log.d(TAG, "Collections loaded")
            mutableState.update { it.copy(collections = collections, loading = false, error = null) }
        } catch (e: CancellationException) {
            throw e
        } catch (_: Exception) {
            Log.e(TAG, "Failed to load collections")
            mutableState.update { it.copy(loading = false, error = CollectionError.OPERATION_FAILED) }
        }
    }

    fun save(id: Long?, name: String, onSaved: () -> Unit) {
        if (mutableState.value.busy) return
        if (runCatching { NameRules.validate(name) }.isFailure) {
            mutableState.update { it.copy(error = CollectionError.INVALID_NAME) }
            return
        }
        mutableState.update { it.copy(busy = true, error = null) }
        viewModelScope.launch {
            try {
                Log.d(TAG, if (id == null) "Creating collection" else "Renaming collection")
                if (id == null) repository.createCollection(name) else repository.renameCollection(id, name)
                val collections = repository.collections()
                Log.d(TAG, "Collection saved and list reloaded")
                mutableState.update { it.copy(collections = collections, busy = false) }
                onSaved()
            } catch (e: CancellationException) {
                throw e
            } catch (_: IllegalArgumentException) {
                Log.d(TAG, "Collection name rejected as duplicate")
                mutableState.update { it.copy(busy = false, error = CollectionError.DUPLICATE_NAME) }
            } catch (_: Exception) {
                Log.e(TAG, "Failed to save collection")
                mutableState.update { it.copy(busy = false, error = CollectionError.OPERATION_FAILED) }
            }
        }
    }

    fun delete(id: Long, onDeleted: () -> Unit) {
        if (mutableState.value.busy) return
        mutableState.update { it.copy(busy = true, error = null) }
        viewModelScope.launch {
            try {
                Log.d(TAG, "Deleting collection")
                repository.deleteCollection(id)
                val collections = repository.collections()
                Log.d(TAG, "Collection deleted and list reloaded")
                mutableState.update { it.copy(collections = collections, busy = false) }
                onDeleted()
            } catch (e: CancellationException) {
                throw e
            } catch (_: Exception) {
                Log.e(TAG, "Failed to delete collection")
                mutableState.update { it.copy(busy = false, error = CollectionError.OPERATION_FAILED) }
            }
        }
    }

    fun clearError() { mutableState.update { it.copy(error = null) } }

    private companion object { const val TAG = "CollectionsViewModel" }

    class Factory(private val repository: CollectionRepository) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            require(modelClass.isAssignableFrom(CollectionsViewModel::class.java))
            return CollectionsViewModel(repository) as T
        }
    }
}
