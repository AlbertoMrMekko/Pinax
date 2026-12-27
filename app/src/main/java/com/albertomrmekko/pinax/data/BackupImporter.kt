package com.albertomrmekko.pinax.data

import android.content.ContentResolver
import android.net.Uri
import java.io.IOException
import java.io.InputStreamReader
import java.nio.charset.CodingErrorAction
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

internal class BackupImporter(private val resolver: ContentResolver, private val repository: PinaxRepository) {
    suspend fun read(uri: Uri): List<ImportCollection> = withContext(Dispatchers.IO) {
        val input = resolver.openInputStream(uri) ?: throw IOException("Unable to open import document")
        val decoder = Charsets.UTF_8.newDecoder().onMalformedInput(CodingErrorAction.REPORT).onUnmappableCharacter(CodingErrorAction.REPORT)
        val json = InputStreamReader(input, decoder).use { it.readText() }
        BackupJsonDecoder.decode(json)
    }

    suspend fun apply(data: List<ImportCollection>, replace: Boolean): Boolean =
        withContext(Dispatchers.IO) { repository.importBackup(data, replace) }
}
