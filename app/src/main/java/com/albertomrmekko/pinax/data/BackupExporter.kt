package com.albertomrmekko.pinax.data

import android.content.ContentResolver
import android.net.Uri
import android.util.Log
import androidx.room3.withReadTransaction
import java.io.IOException
import java.io.OutputStreamWriter
import java.time.Instant
import java.time.ZoneOffset
import java.time.format.DateTimeFormatter
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

internal data class ExportType(val type: TagTypeEntity, val tags: List<TagEntity>)
internal data class ExportCollection(val collection: CollectionEntity, val types: List<ExportType>, val items: List<ItemEntity>, val assignments: List<ItemTagEntity>)
internal data class PreparedExport(val filename: String, val json: String)

internal class BackupExporter(private val database: PinaxDatabase, private val resolver: ContentResolver) {
    suspend fun prepare(): PreparedExport = withContext(Dispatchers.IO) {
        Log.d(TAG, "Preparing export snapshot")
        val dao = database.pinaxDao()
        val collections = database.withReadTransaction {
            dao.collections().map { collection ->
                ExportCollection(
                    collection = collection,
                    types = dao.types(collection.id).map { type -> ExportType(type, dao.tags(type.id)) },
                    items = dao.items(collection.id).sortedBy { it.id },
                    assignments = dao.assignments(collection.id),
                )
            }
        }
        val instant = Instant.now()
        val json = BackupJsonEncoder.encode(collections, instant)
        val date = DateTimeFormatter.ISO_LOCAL_DATE.format(instant.atZone(ZoneOffset.UTC))
        Log.d(TAG, "Export snapshot prepared")
        PreparedExport("pinax_backup_$date.json", json)
    }

    suspend fun write(uri: Uri, json: String) = withContext(Dispatchers.IO) {
        Log.d(TAG, "Writing export document")
        val output = resolver.openOutputStream(uri, "wt") ?: throw IOException("Unable to open export document")
        OutputStreamWriter(output, Charsets.UTF_8).use { it.write(json) }
        Log.d(TAG, "Export document written")
    }

    private companion object { const val TAG = "BackupExporter" }
}
