package com.albertomrmekko.pinax.data

import com.google.gson.stream.JsonWriter
import java.io.StringWriter
import java.time.Instant
import java.time.format.DateTimeFormatterBuilder

internal object BackupJsonEncoder {
    fun encode(collections: List<ExportCollection>, instant: Instant): String {
        val output = StringWriter()
        JsonWriter(output).use { json ->
            json.setIndent("  ")
            json.beginObject()
            json.name("format").value("pinax-backup")
            json.name("schemaVersion").value(1)
            json.name("exportedAt").value(DateTimeFormatterBuilder().appendInstant(3).toFormatter().format(instant))
            json.name("collections").beginArray()
            collections.forEach { collection ->
                json.beginObject()
                json.name("id").value(collection.collection.id)
                json.name("name").value(collection.collection.name)
                json.name("tagTypes").beginArray()
                collection.types.forEach { row ->
                    json.beginObject()
                    json.name("id").value(row.type.id)
                    json.name("name").value(row.type.name)
                    json.name("priorityOrder").value(row.type.priorityOrder)
                    json.name("tags").beginArray()
                    row.tags.forEach { tag ->
                        json.beginObject()
                        json.name("id").value(tag.id)
                        json.name("name").value(tag.name)
                        json.name("color").value(tag.color)
                        json.name("priorityOrder").value(tag.priorityOrder)
                        json.endObject()
                    }
                    json.endArray()
                    json.endObject()
                }
                json.endArray()
                val assignments = collection.assignments.groupBy { it.itemId }
                json.name("items").beginArray()
                collection.items.forEach { item ->
                    json.beginObject()
                    json.name("id").value(item.id)
                    json.name("name").value(item.name)
                    json.name("tagIds").beginArray()
                    assignments[item.id].orEmpty().map { it.tagId }.sorted().forEach { json.value(it) }
                    json.endArray()
                    json.endObject()
                }
                json.endArray()
                json.endObject()
            }
            json.endArray()
            json.endObject()
        }
        return output.toString()
    }
}
