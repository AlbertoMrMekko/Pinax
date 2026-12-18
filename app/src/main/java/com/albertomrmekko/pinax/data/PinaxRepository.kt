package com.albertomrmekko.pinax.data

import androidx.room3.withWriteTransaction
import java.text.Normalizer
import java.util.Locale

internal data class NewTag(val name: String, val color: String)
internal data class EditedTag(val id: Long?, val name: String, val color: String)

internal class PinaxRepository(private val database: PinaxDatabase) {
    private val dao = database.pinaxDao()
    private val colors = setOf("YELLOW", "RED", "BLUE", "GREEN", "PURPLE", "ORANGE", "BROWN", "PINK")

    suspend fun collections() = dao.collections()
    suspend fun types(collectionId: Long) = dao.types(collectionId)
    suspend fun tags(typeId: Long) = dao.tags(typeId)
    suspend fun items(collectionId: Long) = dao.items(collectionId)
    suspend fun assignments(collectionId: Long) = dao.assignments(collectionId)

    suspend fun createCollection(name: String): Long = database.withWriteTransaction {
        val valid = validName(name)
        unique(valid, dao.collections().map { it.name })
        dao.insertCollection(CollectionEntity(name = valid))
    }

    suspend fun renameCollection(id: Long, name: String) = database.withWriteTransaction {
        val current = requireNotNull(dao.collection(id))
        val valid = validName(name)
        unique(valid, dao.collections().filter { it.id != id }.map { it.name })
        dao.updateCollection(current.copy(name = valid))
    }

    suspend fun deleteCollection(id: Long) = database.withWriteTransaction { dao.deleteCollection(id) }

    suspend fun createType(collectionId: Long, name: String, tags: List<NewTag>): Long = database.withWriteTransaction {
        requireNotNull(dao.collection(collectionId))
        require(tags.isNotEmpty())
        val valid = validName(name)
        val types = dao.types(collectionId)
        unique(valid, types.map { it.name })
        val existingNames = dao.tagsInCollection(collectionId).map { it.name }.toMutableList()
        val prepared = tags.map { tag ->
            val tagName = validName(tag.name)
            require(tag.color in colors)
            unique(tagName, existingNames)
            existingNames.add(tagName)
            tag.copy(name = tagName)
        }
        val typeId = dao.insertType(TagTypeEntity(collectionId = collectionId, name = valid, priorityOrder = (types.maxOfOrNull { it.priorityOrder } ?: 0) + 1))
        prepared.forEachIndexed { index, tag -> dao.insertTag(TagEntity(tagTypeId = typeId, name = tag.name, color = tag.color, priorityOrder = index.toLong() + 1)) }
        typeId
    }

    suspend fun deleteType(typeId: Long) = database.withWriteTransaction {
        val type = requireNotNull(dao.type(typeId))
        dao.deleteType(typeId)
        reorderItems(type.collectionId)
    }

    suspend fun editType(typeId: Long, name: String, tags: List<EditedTag>) = database.withWriteTransaction {
        val type = requireNotNull(dao.type(typeId))
        val oldTags = dao.tags(typeId)
        require(tags.isNotEmpty())
        val existingIds = tags.mapNotNull { it.id }
        require(existingIds.distinct().size == existingIds.size && existingIds.toSet() == oldTags.map { it.id }.toSet())
        val valid = validName(name)
        unique(valid, dao.types(type.collectionId).filter { it.id != typeId }.map { it.name })
        val names = dao.tagsInCollection(type.collectionId).filter { it.tagTypeId != typeId }.map { it.name }.toMutableList()
        val prepared = tags.map { tag ->
            val tagName = validName(tag.name)
            require(tag.color in colors)
            unique(tagName, names)
            names.add(tagName)
            tag.copy(name = tagName)
        }
        dao.updateType(type.copy(name = valid))
        val byId = oldTags.associateBy { it.id }
        var next = (oldTags.maxOfOrNull { it.priorityOrder } ?: 0) + 1
        prepared.forEach { tag ->
            if (tag.id == null) {
                dao.insertTag(TagEntity(tagTypeId = typeId, name = tag.name, color = tag.color, priorityOrder = next++))
            } else {
                dao.updateTag(byId.getValue(tag.id).copy(name = tag.name, color = tag.color))
            }
        }
    }

    suspend fun deleteTag(tagId: Long) = database.withWriteTransaction {
        val tag = requireNotNull(dao.tag(tagId))
        val type = requireNotNull(dao.type(tag.tagTypeId))
        require(dao.tags(type.id).size > 1)
        dao.deleteTag(tagId)
        reorderItems(type.collectionId)
    }

    suspend fun createItem(collectionId: Long, name: String, tagIds: List<Long>): Long = database.withWriteTransaction {
        requireNotNull(dao.collection(collectionId))
        val valid = validName(name)
        unique(valid, dao.items(collectionId).map { it.name })
        val selected = tagIds.map { requireNotNull(dao.tag(it)) }
        require(selected.map { it.tagTypeId }.distinct().size == selected.size)
        selected.forEach { require(requireNotNull(dao.type(it.tagTypeId)).collectionId == collectionId) }
        val id = dao.insertItem(ItemEntity(collectionId = collectionId, name = valid, position = (dao.items(collectionId).maxOfOrNull { it.position } ?: 0) + 1))
        selected.forEach { dao.upsertAssignment(ItemTagEntity(id, it.tagTypeId, it.id)) }
        reorderItems(collectionId)
        id
    }

    suspend fun setAssignment(itemId: Long, typeId: Long, tagId: Long?) = database.withWriteTransaction {
        val item = requireNotNull(dao.item(itemId))
        val type = requireNotNull(dao.type(typeId))
        require(type.collectionId == item.collectionId)
        if (tagId == null) dao.deleteAssignment(itemId, typeId) else {
            val tag = requireNotNull(dao.tag(tagId))
            require(tag.tagTypeId == typeId)
            dao.upsertAssignment(ItemTagEntity(itemId, typeId, tagId))
        }
        reorderItems(item.collectionId)
    }

    suspend fun deleteItem(id: Long) = database.withWriteTransaction { dao.deleteItem(id) }

    suspend fun reorderTypes(collectionId: Long, orderedIds: List<Long>) = database.withWriteTransaction {
        val types = dao.types(collectionId)
        require(orderedIds.size == types.size && orderedIds.toSet() == types.map { it.id }.toSet())
        val byId = types.associateBy { it.id }
        orderedIds.forEachIndexed { index, id -> dao.updateType(byId.getValue(id).copy(priorityOrder = index.toLong() + 1)) }
        reorderItems(collectionId)
    }

    suspend fun reorderTags(typeId: Long, orderedIds: List<Long>) = database.withWriteTransaction {
        val type = requireNotNull(dao.type(typeId))
        val tags = dao.tags(typeId)
        require(orderedIds.size == tags.size && orderedIds.toSet() == tags.map { it.id }.toSet())
        val byId = tags.associateBy { it.id }
        orderedIds.forEachIndexed { index, id -> dao.updateTag(byId.getValue(id).copy(priorityOrder = index.toLong() + 1)) }
        reorderItems(type.collectionId)
    }

    private suspend fun reorderItems(collectionId: Long) {
        val types = dao.types(collectionId)
        val ranks = dao.tagsInCollection(collectionId).associate { it.id to it.priorityOrder }
        val assignments = dao.assignments(collectionId).associateBy { it.itemId to it.tagTypeId }
        val comparator = Comparator<ItemEntity> { a, b ->
            var result = 0
            for (type in types) {
                val aRank = assignments[a.id to type.id]?.let { ranks.getValue(it.tagId) }
                val bRank = assignments[b.id to type.id]?.let { ranks.getValue(it.tagId) }
                result = when { aRank == null && bRank == null -> 0; aRank == null -> 1; bRank == null -> -1; else -> aRank.compareTo(bRank) }
                if (result != 0) break
            }
            if (result == 0) a.id.compareTo(b.id) else result
        }
        dao.items(collectionId).sortedWith(comparator).forEachIndexed { index, item -> dao.updatePosition(item.id, index.toLong() + 1) }
    }

    private fun unique(name: String, existing: List<String>) {
        require(existing.none { normalize(it) == normalize(name) })
    }

    private fun validName(name: String): String {
        val trimmed = name.trim()
        require(trimmed.isNotEmpty() && trimmed.length <= 50)
        require(trimmed.codePoints().noneMatch { Character.getType(it) == Character.OTHER_SYMBOL.toInt() })
        return trimmed
    }

    private fun normalize(value: String): String {
        val decomposed = Normalizer.normalize(value.trim().lowercase(Locale.ROOT), Normalizer.Form.NFD)
        val result = StringBuilder()
        decomposed.forEach { char ->
            if (char == '\u0303' && result.lastOrNull() == 'n') result.append(char)
            else if (Character.getType(char) !in listOf(Character.NON_SPACING_MARK.toInt(), Character.COMBINING_SPACING_MARK.toInt(), Character.ENCLOSING_MARK.toInt())) result.append(char)
        }
        return result.toString()
    }
}
