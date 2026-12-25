package com.albertomrmekko.pinax.data

import com.google.gson.JsonParser
import java.time.Instant
import org.junit.Assert.*
import org.junit.Test

class BackupJsonEncoderTest {
    @Test fun encodesCompleteVersionedGraphAndEscapesNames() {
        val largeId = 9_007_199_254_740_993L
        val collection = CollectionEntity(id = 1, name = "Películas \"favoritas\"")
        val type = TagTypeEntity(id = 3, collectionId = 1, name = "Estado", priorityOrder = 2)
        val tag = TagEntity(id = largeId, tagTypeId = 3, name = "Vista", color = "GREEN", priorityOrder = 5)
        val item = ItemEntity(id = 7, collectionId = 1, name = "Año uno", position = 4)
        val other = ItemEntity(id = 8, collectionId = 1, name = "Sin etiqueta", position = 7)
        val input = listOf(ExportCollection(collection, listOf(ExportType(type, listOf(tag))), listOf(item, other), listOf(ItemTagEntity(7, 3, largeId))))
        val root = JsonParser.parseString(BackupJsonEncoder.encode(input, Instant.parse("2026-11-25T14:00:00Z"))).asJsonObject

        assertEquals(setOf("format", "schemaVersion", "exportedAt", "collections"), root.keySet())
        assertEquals("pinax-backup", root["format"].asString)
        assertEquals(1, root["schemaVersion"].asInt)
        assertEquals("2026-11-25T14:00:00.000Z", root["exportedAt"].asString)
        val collectionJson = root["collections"].asJsonArray[0].asJsonObject
        assertEquals(setOf("id", "name", "tagTypes", "items"), collectionJson.keySet())
        assertEquals("Películas \"favoritas\"", collectionJson["name"].asString)
        val typeJson = collectionJson["tagTypes"].asJsonArray[0].asJsonObject
        assertEquals(setOf("id", "name", "priorityOrder", "tags"), typeJson.keySet())
        assertEquals(2L, typeJson["priorityOrder"].asLong)
        val tagJson = typeJson["tags"].asJsonArray[0].asJsonObject
        assertEquals(setOf("id", "name", "color", "priorityOrder"), tagJson.keySet())
        assertEquals(largeId, tagJson["id"].asLong)
        assertEquals("GREEN", tagJson["color"].asString)
        assertEquals(5L, tagJson["priorityOrder"].asLong)
        val items = collectionJson["items"].asJsonArray
        val first = items[0].asJsonObject
        assertEquals(setOf("id", "name", "tagIds"), first.keySet())
        assertEquals(largeId, first["tagIds"].asJsonArray[0].asLong)
        assertEquals(0, items[1].asJsonObject["tagIds"].asJsonArray.size())
    }

    @Test fun encodesAnEmptyApplicationWithRequiredCollectionsArray() {
        val root = JsonParser.parseString(BackupJsonEncoder.encode(emptyList(), Instant.EPOCH)).asJsonObject
        assertEquals(0, root["collections"].asJsonArray.size())
        assertEquals("1970-01-01T00:00:00.000Z", root["exportedAt"].asString)
    }
}
