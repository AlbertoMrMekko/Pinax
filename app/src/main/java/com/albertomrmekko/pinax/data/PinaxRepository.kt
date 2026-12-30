package com.albertomrmekko.pinax.data

import androidx.room3.withWriteTransaction

internal data class NewTag(val name: String, val color: String)
internal data class EditedTag(val id: Long?, val name: String, val color: String)

internal interface CollectionRepository {
    suspend fun collections(): List<CollectionEntity>
    suspend fun createCollection(name: String): Long
    suspend fun renameCollection(id: Long, name: String)
    suspend fun deleteCollection(id: Long)
}

internal class PinaxRepository(private val database: PinaxDatabase) : CollectionRepository {
    private val dao = database.pinaxDao()
    private val colors = TagColor.entries.map { it.name }.toSet()

    override suspend fun collections() = dao.collections()
    suspend fun types(collectionId: Long) = dao.types(collectionId)
    suspend fun tags(typeId: Long) = dao.tags(typeId)
    suspend fun items(collectionId: Long) = dao.items(collectionId)
    suspend fun assignments(collectionId: Long) = dao.assignments(collectionId)

    override suspend fun createCollection(name: String): Long = database.withWriteTransaction {
        val valid = validName(name)
        unique(valid, dao.collections().map { it.name })
        dao.insertCollection(CollectionEntity(name = valid))
    }

    override suspend fun renameCollection(id: Long, name: String) = database.withWriteTransaction {
        val current = requireNotNull(dao.collection(id))
        val valid = validName(name)
        unique(valid, dao.collections().filter { it.id != id }.map { it.name })
        dao.updateCollection(current.copy(name = valid))
    }

    override suspend fun deleteCollection(id: Long) = database.withWriteTransaction { dao.deleteCollection(id) }

    /** Returns false without modifying data when replacement has not been confirmed. */
    suspend fun importBackup(collections: List<ImportCollection>, replace: Boolean): Boolean = database.withWriteTransaction {
        val existing = dao.collections()
        if (existing.isNotEmpty() && !replace) return@withWriteTransaction false
        existing.forEach { dao.deleteCollection(it.id) }
        val collectionIds = mutableMapOf<Long, Long>()
        val typeIds = mutableMapOf<Long, Long>()
        val tagIds = mutableMapOf<Long, Long>()
        collections.sortedBy { it.id }.forEach { collection ->
            collectionIds[collection.id] = dao.insertCollection(CollectionEntity(name = collection.name))
        }
        val types = collections.flatMap { c -> c.types.map { c to it } }
        types.sortedBy { it.second.id }.forEach { (collection, type) ->
            val priority = collection.types.sortedBy { it.priority }.indexOf(type).toLong() + 1
            typeIds[type.id] = dao.insertType(TagTypeEntity(collectionId = collectionIds.getValue(collection.id), name = type.name, priorityOrder = priority))
        }
        val tags = types.flatMap { (_, type) -> type.tags.map { type to it } }
        tags.sortedBy { it.second.id }.forEach { (type, tag) ->
            val newType = typeIds.getValue(type.id)
            val priority = type.tags.sortedBy { it.priority }.indexOf(tag).toLong() + 1
            val newTag = dao.insertTag(TagEntity(tagTypeId = newType, name = tag.name, color = tag.color, priorityOrder = priority))
            tagIds[tag.id] = newTag
        }
        val tagsByCollection = collectionIds.values.associateWith { collectionId ->
            dao.tagsInCollection(collectionId).associateBy { it.id }
        }
        collections.flatMap { c -> c.items.map { c to it } }.sortedBy { it.second.id }.forEach { (collection, item) ->
            val collectionId = collectionIds.getValue(collection.id)
            val newTagIds = item.tagIds.map { requireNotNull(tagIds[it]) }
            val selected = resolveItemTags(newTagIds, tagsByCollection.getValue(collectionId))
            val itemId = dao.insertItem(ItemEntity(collectionId = collectionId, name = item.name, position = 0))
            selected.forEach { dao.upsertAssignment(ItemTagEntity(itemId, it.tagTypeId, it.id)) }
        }
        collectionIds.values.forEach { reorderItems(it) }
        true
    }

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
        require(existingIds.distinct().size == existingIds.size && oldTags.map { it.id }.toSet().containsAll(existingIds))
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
        val removed = oldTags.filter { it.id !in existingIds }
        removed.forEach { dao.deleteTag(it.id) }
        var next = (oldTags.maxOfOrNull { it.priorityOrder } ?: 0) + 1
        prepared.forEach { tag ->
            if (tag.id == null) {
                dao.insertTag(TagEntity(tagTypeId = typeId, name = tag.name, color = tag.color, priorityOrder = next++))
            } else {
                dao.updateTag(byId.getValue(tag.id).copy(name = tag.name, color = tag.color))
            }
        }
        if (removed.isNotEmpty()) reorderItems(type.collectionId)
    }

    suspend fun createItem(collectionId: Long, name: String, tagIds: List<Long>): Long = database.withWriteTransaction {
        requireNotNull(dao.collection(collectionId))
        val valid = validName(name)
        unique(valid, dao.items(collectionId).map { it.name })
        val selected = resolveItemTags(tagIds, dao.tagsInCollection(collectionId).associateBy { it.id })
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

    suspend fun saveSortOrder(collectionId: Long, orderedTypeIds: List<Long>, orderedTagIds: Map<Long, List<Long>>) = database.withWriteTransaction {
        requireNotNull(dao.collection(collectionId))
        val types = dao.types(collectionId)
        val typeById = types.associateBy { it.id }
        require(orderedTypeIds.size == types.size && orderedTypeIds.toSet() == typeById.keys)
        require(orderedTagIds.keys == typeById.keys)
        val tagsByType = types.associate { type -> type.id to dao.tags(type.id).associateBy { it.id } }
        orderedTypeIds.forEach { typeId ->
            val ids = orderedTagIds.getValue(typeId)
            val tags = tagsByType.getValue(typeId)
            require(ids.size == tags.size && ids.toSet() == tags.keys)
        }
        orderedTypeIds.forEachIndexed { index, typeId ->
            dao.updateType(typeById.getValue(typeId).copy(priorityOrder = index.toLong() + 1))
            orderedTagIds.getValue(typeId).forEachIndexed { tagIndex, tagId ->
                dao.updateTag(tagsByType.getValue(typeId).getValue(tagId).copy(priorityOrder = tagIndex.toLong() + 1))
            }
        }
        reorderItems(collectionId)
    }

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
        require(existing.none { NameRules.normalize(it) == NameRules.normalize(name) })
    }

    private fun validName(name: String): String {
        return NameRules.validate(name)
    }
}

internal fun resolveItemTags(tagIds: List<Long>, tagsInCollection: Map<Long, TagEntity>): List<TagEntity> {
    val selected = tagIds.map { id ->
        requireNotNull(tagsInCollection[id]) { "Tag does not belong to the item's collection" }
    }
    require(selected.distinctBy { it.tagTypeId }.size == selected.size) { "Multiple tags from the same group" }
    return selected
}
