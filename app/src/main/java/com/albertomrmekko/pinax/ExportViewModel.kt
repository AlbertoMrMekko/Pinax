package com.albertomrmekko.pinax

import android.net.Uri
import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.albertomrmekko.pinax.data.BackupExporter
import com.albertomrmekko.pinax.data.PreparedExport
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

internal enum class ExportPhase { IDLE, PREPARING, READY, CHOOSING, WRITING }
internal enum class ExportNotice { SUCCESS, FAILURE }
internal data class ExportState(val phase: ExportPhase = ExportPhase.IDLE, val notice: ExportNotice? = null)

internal class ExportViewModel(private val exporter: BackupExporter) : ViewModel() {
    private val mutable = MutableStateFlow(ExportState())
    val state = mutable.asStateFlow()
    private var prepared: PreparedExport? = null

    fun prepare() {
        if (mutable.value.phase != ExportPhase.IDLE) return
        mutable.value = ExportState(phase = ExportPhase.PREPARING)
        viewModelScope.launch {
            try {
                prepared = exporter.prepare()
                mutable.value = ExportState(phase = ExportPhase.READY)
            } catch (e: CancellationException) { throw e }
            catch (_: Exception) { Log.e(TAG, "Failed to prepare export"); prepared = null; mutable.value = ExportState(notice = ExportNotice.FAILURE) }
        }
    }

    fun beginChoosing(): String? {
        if (mutable.value.phase != ExportPhase.READY) return null
        val filename = prepared?.filename ?: return null
        mutable.update { it.copy(phase = ExportPhase.CHOOSING) }
        return filename
    }

    fun pickerFailed() {
        Log.e(TAG, "Failed to open document picker")
        prepared = null
        mutable.value = ExportState(notice = ExportNotice.FAILURE)
    }

    fun destinationSelected(uri: Uri?) {
        if (uri == null) {
            Log.d(TAG, "Export destination selection cancelled")
            prepared = null
            mutable.value = ExportState()
            return
        }
        val json = prepared?.json
        if (mutable.value.phase != ExportPhase.CHOOSING || json == null) {
            Log.e(TAG, "Export snapshot is unavailable")
            prepared = null
            mutable.value = ExportState(notice = ExportNotice.FAILURE)
            return
        }
        mutable.update { it.copy(phase = ExportPhase.WRITING) }
        viewModelScope.launch {
            try {
                exporter.write(uri, json)
                prepared = null
                mutable.value = ExportState(notice = ExportNotice.SUCCESS)
            } catch (e: CancellationException) { throw e }
            catch (_: Exception) { Log.e(TAG, "Failed to write export"); prepared = null; mutable.value = ExportState(notice = ExportNotice.FAILURE) }
        }
    }

    fun dismissNotice() { mutable.update { it.copy(notice = null) } }

    private companion object { const val TAG = "ExportViewModel" }

    class Factory(private val exporter: BackupExporter) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            require(modelClass.isAssignableFrom(ExportViewModel::class.java))
            return ExportViewModel(exporter) as T
        }
    }
}
