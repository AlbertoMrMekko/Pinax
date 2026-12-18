package com.albertomrmekko.pinax.data

import androidx.room3.ColumnInfo
import androidx.room3.Entity
import androidx.room3.ForeignKey
import androidx.room3.Index
import androidx.room3.PrimaryKey

@Entity(tableName = "collections")
data class CollectionEntity(@PrimaryKey(autoGenerate = true) val id: Long = 0, val name: String)

@Entity(tableName = "tag_types", foreignKeys = [ForeignKey(entity = CollectionEntity::class, parentColumns = ["id"], childColumns = ["collection_id"], onDelete = ForeignKey.CASCADE)], indices = [Index("collection_id")])
data class TagTypeEntity(@PrimaryKey(autoGenerate = true) val id: Long = 0, @ColumnInfo(name = "collection_id") val collectionId: Long, val name: String, @ColumnInfo(name = "priority_order") val priorityOrder: Long)

@Entity(tableName = "tags", foreignKeys = [ForeignKey(entity = TagTypeEntity::class, parentColumns = ["id"], childColumns = ["tag_type_id"], onDelete = ForeignKey.CASCADE)], indices = [Index("tag_type_id"), Index(value = ["id", "tag_type_id"], unique = true)])
data class TagEntity(@PrimaryKey(autoGenerate = true) val id: Long = 0, @ColumnInfo(name = "tag_type_id") val tagTypeId: Long, val name: String, val color: String, @ColumnInfo(name = "priority_order") val priorityOrder: Long)

@Entity(tableName = "items", foreignKeys = [ForeignKey(entity = CollectionEntity::class, parentColumns = ["id"], childColumns = ["collection_id"], onDelete = ForeignKey.CASCADE)], indices = [Index(value = ["collection_id", "position"])])
data class ItemEntity(@PrimaryKey(autoGenerate = true) val id: Long = 0, @ColumnInfo(name = "collection_id") val collectionId: Long, val name: String, val position: Long)

@Entity(tableName = "item_tags", primaryKeys = ["item_id", "tag_type_id"], foreignKeys = [ForeignKey(entity = ItemEntity::class, parentColumns = ["id"], childColumns = ["item_id"], onDelete = ForeignKey.CASCADE), ForeignKey(entity = TagEntity::class, parentColumns = ["id", "tag_type_id"], childColumns = ["tag_id", "tag_type_id"], onDelete = ForeignKey.CASCADE)], indices = [Index(value = ["tag_id", "tag_type_id"])])
data class ItemTagEntity(@ColumnInfo(name = "item_id") val itemId: Long, @ColumnInfo(name = "tag_type_id") val tagTypeId: Long, @ColumnInfo(name = "tag_id") val tagId: Long)
