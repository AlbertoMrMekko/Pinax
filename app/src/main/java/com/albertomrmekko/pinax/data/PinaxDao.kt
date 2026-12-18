package com.albertomrmekko.pinax.data

import androidx.room3.Dao
import androidx.room3.Insert
import androidx.room3.Query
import androidx.room3.Update
import androidx.room3.Upsert

@Dao
internal interface PinaxDao {
    @Query("SELECT * FROM collections ORDER BY id ASC") suspend fun collections(): List<CollectionEntity>
    @Query("SELECT * FROM collections WHERE id = :id") suspend fun collection(id: Long): CollectionEntity?
    @Query("SELECT * FROM tag_types WHERE collection_id = :collectionId ORDER BY priority_order ASC") suspend fun types(collectionId: Long): List<TagTypeEntity>
    @Query("SELECT * FROM tag_types WHERE id = :id") suspend fun type(id: Long): TagTypeEntity?
    @Query("SELECT tags.* FROM tags JOIN tag_types ON tags.tag_type_id = tag_types.id WHERE tag_types.collection_id = :collectionId ORDER BY tags.priority_order ASC") suspend fun tagsInCollection(collectionId: Long): List<TagEntity>
    @Query("SELECT * FROM tags WHERE tag_type_id = :typeId ORDER BY priority_order ASC") suspend fun tags(typeId: Long): List<TagEntity>
    @Query("SELECT * FROM tags WHERE id = :id") suspend fun tag(id: Long): TagEntity?
    @Query("SELECT * FROM items WHERE collection_id = :collectionId ORDER BY position ASC") suspend fun items(collectionId: Long): List<ItemEntity>
    @Query("SELECT * FROM items WHERE id = :id") suspend fun item(id: Long): ItemEntity?
    @Query("SELECT item_tags.* FROM item_tags JOIN items ON items.id = item_tags.item_id WHERE items.collection_id = :collectionId") suspend fun assignments(collectionId: Long): List<ItemTagEntity>
    @Insert suspend fun insertCollection(value: CollectionEntity): Long
    @Insert suspend fun insertType(value: TagTypeEntity): Long
    @Insert suspend fun insertTag(value: TagEntity): Long
    @Insert suspend fun insertItem(value: ItemEntity): Long
    @Upsert suspend fun upsertAssignment(value: ItemTagEntity)
    @Update suspend fun updateCollection(value: CollectionEntity)
    @Update suspend fun updateType(value: TagTypeEntity)
    @Update suspend fun updateTag(value: TagEntity)
    @Query("UPDATE items SET position = :position WHERE id = :id") suspend fun updatePosition(id: Long, position: Long)
    @Query("DELETE FROM collections WHERE id = :id") suspend fun deleteCollection(id: Long)
    @Query("DELETE FROM tag_types WHERE id = :id") suspend fun deleteType(id: Long)
    @Query("DELETE FROM tags WHERE id = :id") suspend fun deleteTag(id: Long)
    @Query("DELETE FROM items WHERE id = :id") suspend fun deleteItem(id: Long)
    @Query("DELETE FROM item_tags WHERE item_id = :itemId AND tag_type_id = :typeId") suspend fun deleteAssignment(itemId: Long, typeId: Long)
}
