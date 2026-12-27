package com.albertomrmekko.pinax

import android.net.Uri
import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.albertomrmekko.pinax.data.BackupImporter
import com.albertomrmekko.pinax.data.ImportCollection
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

internal enum class ImportPhase { IDLE, CHOOSING, READING, CONFIRMING, WRITING }
internal enum class ImportNotice { SUCCESS, FAILURE }
internal data class ImportState(val phase: ImportPhase = ImportPhase.IDLE, val notice: ImportNotice? = null)

internal class ImportViewModel(private val importer: BackupImporter, private val onImported: () -> Unit) : ViewModel() {
    private val mutable = MutableStateFlow(ImportState())
    val state = mutable.asStateFlow()
    private var prepared: List<ImportCollection>? = null

    fun beginChoosing(): Boolean {
        if (mutable.value.phase != ImportPhase.IDLE) return false
        mutable.value = ImportState(ImportPhase.CHOOSING)
        return true
    }

    fun pickerFailed() { fail("Failed to open import picker") }

    fun selected(uri: Uri?) {
        if (uri == null) { prepared = null; mutable.value = ImportState(); return }
        if (mutable.value.phase != ImportPhase.CHOOSING && mutable.value.phase != ImportPhase.IDLE) return
        mutable.value = ImportState(ImportPhase.READING)
        viewModelScope.launch {
            try {
                prepared = importer.read(uri)
                apply(false)
            } catch (e: CancellationException) { throw e }
            catch (_: Exception) { fail("Failed to read or validate import") }
        }
    }

    fun confirm() {
        if (mutable.value.phase != ImportPhase.CONFIRMING) return
        mutable.value = ImportState(ImportPhase.WRITING)
        viewModelScope.launch { apply(true) }
    }
    fun cancel() { if (mutable.value.phase == ImportPhase.CONFIRMING) { prepared = null; mutable.value = ImportState() } }
    fun dismissNotice() { mutable.value = ImportState() }

    private suspend fun apply(replace: Boolean) {
        val data = prepared ?: return fail("Import data unavailable")
        mutable.value = ImportState(ImportPhase.WRITING)
        try {
            if (!importer.apply(data, replace)) {
                mutable.value = ImportState(ImportPhase.CONFIRMING)
            } else {
                prepared = null
                onImported()
                mutable.value = ImportState(notice = ImportNotice.SUCCESS)
            }
        } catch (e: CancellationException) { throw e }
        catch (_: Exception) { fail("Failed to import data") }
    }
    private fun fail(message: String) { Log.e("ImportViewModel", message); prepared = null; mutable.value = ImportState(notice = ImportNotice.FAILURE) }

    class Factory(private val importer: BackupImporter, private val onImported: () -> Unit) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            require(modelClass.isAssignableFrom(ImportViewModel::class.java))
            return ImportViewModel(importer, onImported) as T
        }
    }
}
