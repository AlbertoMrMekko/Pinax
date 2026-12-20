package com.albertomrmekko.pinax

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.albertomrmekko.pinax.data.ThemeRepository
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

internal class ThemeViewModel(private val repository: ThemeRepository) : ViewModel() {
    val isDark = repository.isDark.catch { error ->
        if (error is CancellationException) throw error
        Log.e("ThemeViewModel", "Failed to read theme preference")
        emit(true)
    }.stateIn(viewModelScope, SharingStarted.Eagerly, true)

    fun setDark(isDark: Boolean) = viewModelScope.launch {
        try {
            Log.d("ThemeViewModel", "Saving theme preference")
            repository.setDark(isDark)
            Log.d("ThemeViewModel", "Theme preference saved")
        } catch (e: CancellationException) { throw e }
        catch (_: Exception) { Log.e("ThemeViewModel", "Failed to save theme preference") }
    }

    class Factory(private val repository: ThemeRepository) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            require(modelClass.isAssignableFrom(ThemeViewModel::class.java))
            return ThemeViewModel(repository) as T
        }
    }
}
