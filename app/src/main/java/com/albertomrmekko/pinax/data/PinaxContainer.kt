package com.albertomrmekko.pinax.data

import android.content.Context
import android.util.Log
import androidx.room3.Room

internal class PinaxContainer(context: Context) {
    private val database = Room.databaseBuilder(context.applicationContext, PinaxDatabase::class.java, "pinax.db").build().also {
        Log.d("PinaxDatabase", "Database instance initialized")
    }
    val repository = PinaxRepository(database)
    val backupExporter = BackupExporter(database, context.applicationContext.contentResolver)
    val backupImporter = BackupImporter(context.applicationContext.contentResolver, repository)
    val themeRepository = ThemeRepository(context.applicationContext)
}
