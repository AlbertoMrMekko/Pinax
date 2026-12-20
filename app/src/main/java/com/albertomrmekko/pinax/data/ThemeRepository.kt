package com.albertomrmekko.pinax.data

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.preferencesDataStore
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import kotlinx.coroutines.flow.map

private val Context.themeDataStore by preferencesDataStore(name = "visual_preferences")

internal class ThemeRepository(private val store: DataStore<Preferences>) {
    constructor(context: Context) : this(context.themeDataStore)
    private val darkKey = booleanPreferencesKey("dark_theme")
    val isDark = store.data.map { preferences -> preferences[darkKey] ?: true }
    suspend fun setDark(isDark: Boolean) { store.edit { it[darkKey] = isDark } }
}
