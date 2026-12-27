package com.albertomrmekko.pinax.data

import java.time.Instant
import org.junit.Assert.*
import org.junit.Test

class BackupJsonDecoderTest {
    private val valid = """{"format":"pinax-backup","schemaVersion":1,"exportedAt":"2026-11-25T14:00:00.000Z","collections":[{"id":9,"name":"Cine","tagTypes":[{"id":7,"name":"Estado","priorityOrder":3,"tags":[{"id":8,"name":"Vista","color":"GREEN","priorityOrder":5}]}],"items":[{"id":6,"name":"Una película","tagIds":[8]}]}]}"""

    @Test fun readsIndependentValidFixture() {
        val result = BackupJsonDecoder.decode(valid).single()
        assertEquals("Cine", result.name)
        assertEquals(3L, result.types.single().priority)
        assertEquals(listOf(8L), result.items.single().tagIds)
    }

    @Test fun rejectsInvalidDocumentsAndGraph() {
        val invalid = listOf(
            valid.dropLast(1),
            valid.replace("\"schemaVersion\":1", "\"schemaVersion\":2"),
            valid.replace("\"format\":\"pinax-backup\"", "\"format\":\"pinax-backup\",\"format\":\"pinax-backup\""),
            valid.replace("\"tagIds\":[8]", "\"tagIds\":[99]"),
            valid.replace("\"tagIds\":[8]", "\"tagIds\":[8,8]"),
            valid.replace("\"color\":\"GREEN\"", "\"color\":\"UNKNOWN\""),
            valid.replace("\"priorityOrder\":3", "\"priorityOrder\":0"),
            valid.replace("\"id\":9", "\"id\":9.0"),
            valid.replace("\"name\":\"Cine\"", "\"name\":null"),
            valid.replace("\"id\":9", "\"id\":9,\"extra\":true"),
            valid.replace("2026-11-25T14:00:00.000Z", "2026-02-30T14:00:00.000Z"),
            valid.replace("2026-11-25T14:00:00.000Z", "2026-11-25T24:00:00.000Z"),
            valid.replace("2026-11-25T14:00:00.000Z", "2026-11-25T23:59:60.000Z"),
            valid.replace("2026-11-25T14:00:00.000Z", "2026-11-25T23:60:00.000Z"),
            valid.replace("Cine", "Ci\nne"),
            valid.replace("\"tags\":[{\"id\":8,\"name\":\"Vista\",\"color\":\"GREEN\",\"priorityOrder\":5}]", "\"tags\":[]"),
            valid.replace("\"items\":[{\"id\":6,\"name\":\"Una película\",\"tagIds\":[8]}]", "\"items\":[{\"id\":6,\"name\":\"Canción\",\"tagIds\":[]},{\"id\":7,\"name\":\"cancion\",\"tagIds\":[]}]"),
            valid.replace("\"items\":[{\"id\":6,\"name\":\"Una película\",\"tagIds\":[8]}]", "\"items\":[{\"id\":6,\"name\":\"Uno\",\"tagIds\":[]},{\"id\":6,\"name\":\"Dos\",\"tagIds\":[]}]"),
        )
        invalid.forEach { document -> assertTrue("Accepted: $document", runCatching { BackupJsonDecoder.decode(document) }.isFailure) }
    }

    @Test fun acceptsValidLeapDayAndLastMomentOfDay() {
        val date = "2024-02-29T23:59:59.999Z"
        assertEquals("Cine", BackupJsonDecoder.decode(valid.replace("2026-11-25T14:00:00.000Z", date)).single().name)
    }

    @Test fun acceptsEncoderOutput() {
        val collection = CollectionEntity(id = 4, name = "Cine")
        val encoded = BackupJsonEncoder.encode(listOf(ExportCollection(collection, emptyList(), emptyList(), emptyList())), Instant.EPOCH)
        assertEquals("Cine", BackupJsonDecoder.decode(encoded).single().name)
    }
}
