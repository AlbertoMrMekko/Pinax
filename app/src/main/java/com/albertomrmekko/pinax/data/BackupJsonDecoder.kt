package com.albertomrmekko.pinax.data

import com.google.gson.stream.JsonReader
import com.google.gson.stream.JsonToken
import java.io.StringReader
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter
import java.time.format.ResolverStyle

internal data class ImportTag(val id: Long, val name: String, val color: String, val priority: Long)
internal data class ImportType(val id: Long, val name: String, val priority: Long, val tags: List<ImportTag>)
internal data class ImportItem(val id: Long, val name: String, val tagIds: List<Long>)
internal data class ImportCollection(val id: Long, val name: String, val types: List<ImportType>, val items: List<ImportItem>)

/** Strictly validates the complete interchange graph before any database operation. */
internal object BackupJsonDecoder {
    private val timestampFormat = DateTimeFormatter.ofPattern("uuuu-MM-dd'T'HH:mm:ss.SSS'Z'")
        .withResolverStyle(ResolverStyle.STRICT)

    fun decode(input: String): List<ImportCollection> {
        // JsonReader tolerates literal control characters inside quoted strings even in strict mode.
        var inString = false
        var escaped = false
        input.forEach { char ->
            if (inString) {
                require(char >= ' ')
                if (escaped) escaped = false
                else if (char == '\\') escaped = true
                else if (char == '"') inString = false
            } else if (char == '"') inString = true
        }
        val reader = JsonReader(StringReader(input))
        reader.isLenient = false
        val root = readValue(reader) as? Map<*, *> ?: error("Invalid root")
        require(reader.peek() == JsonToken.END_DOCUMENT)
        root.fields("format", "schemaVersion", "exportedAt", "collections")
        require(root.string("format") == "pinax-backup" && root.number("schemaVersion") == 1L)
        val date = root.string("exportedAt")
        require(Regex("[0-9]{4}-[0-9]{2}-[0-9]{2}T[0-9]{2}:[0-9]{2}:[0-9]{2}\\.[0-9]{3}Z").matches(date))
        LocalDateTime.parse(date, timestampFormat)
        val ids = List(4) { mutableSetOf<Long>() }
        val collectionNames = mutableSetOf<String>()
        return root.array("collections").map { value ->
            val c = value.obj().fields("id", "name", "tagTypes", "items")
            val id = c.id(ids[0]); val name = c.name(collectionNames)
            val typeNames = mutableSetOf<String>(); val tagNames = mutableSetOf<String>()
            val typePriorities = mutableSetOf<Long>()
            val types = c.array("tagTypes").map { typeValue ->
                val t = typeValue.obj().fields("id", "name", "priorityOrder", "tags")
                val typeId = t.id(ids[1]); val typeName = t.name(typeNames)
                val priority = t.priority(typePriorities)
                val tagPriorities = mutableSetOf<Long>()
                val tags = t.array("tags").map { tagValue ->
                    val tag = tagValue.obj().fields("id", "name", "color", "priorityOrder")
                    val color = tag.string("color")
                    require(TagColor.entries.any { it.name == color })
                    ImportTag(tag.id(ids[2]), tag.name(tagNames), color, tag.priority(tagPriorities))
                }
                require(tags.isNotEmpty())
                ImportType(typeId, typeName, priority, tags)
            }
            val tagTypes = types.flatMap { type -> type.tags.map { it.id to type.id } }.toMap()
            val itemNames = mutableSetOf<String>()
            val items = c.array("items").map { itemValue ->
                val item = itemValue.obj().fields("id", "name", "tagIds")
                val refs = item.array("tagIds").map { it.long() }
                val assignedTypes = refs.map { tagTypes[it] ?: error("Invalid tag reference") }
                require(assignedTypes.distinct().size == assignedTypes.size)
                ImportItem(item.id(ids[3]), item.name(itemNames), refs)
            }
            ImportCollection(id, name, types, items)
        }
    }

    private fun readValue(r: JsonReader): Any = when (r.peek()) {
        JsonToken.BEGIN_OBJECT -> {
            r.beginObject(); val map = linkedMapOf<String, Any>()
            while (r.hasNext()) { val key = r.nextName(); require(!map.containsKey(key)); map[key] = readValue(r) }
            r.endObject(); map
        }
        JsonToken.BEGIN_ARRAY -> {
            r.beginArray(); val values = mutableListOf<Any>()
            while (r.hasNext()) values.add(readValue(r))
            r.endArray(); values
        }
        JsonToken.STRING -> r.nextString()
        JsonToken.NUMBER -> NumberToken(r.nextString())
        else -> error("Invalid JSON value")
    }
    private data class NumberToken(val value: String)
    private fun Any?.long(): Long {
        val raw = (this as? NumberToken)?.value ?: error("Expected integer")
        require(Regex("-?(0|[1-9][0-9]*)").matches(raw))
        return raw.toLong()
    }
    private fun Any?.obj(): Map<*, *> = this as? Map<*, *> ?: error("Expected object")
    private fun Map<*, *>.fields(vararg keys: String): Map<*, *> { require(this.keys == keys.toSet()); return this }
    private fun Map<*, *>.string(key: String) = this[key] as? String ?: error("Expected string")
    private fun Map<*, *>.number(key: String) = (this[key] ?: error("Missing number")).long()
    private fun Map<*, *>.array(key: String) = this[key] as? List<*> ?: error("Expected array")
    private fun Map<*, *>.id(ids: MutableSet<Long>): Long = number("id").also { require(ids.add(it)) }
    private fun Map<*, *>.priority(values: MutableSet<Long>): Long = number("priorityOrder").also { require(it > 0 && values.add(it)) }
    private fun Map<*, *>.name(names: MutableSet<String>): String = NameRules.validate(string("name")).also { require(names.add(NameRules.normalize(it))) }
}

