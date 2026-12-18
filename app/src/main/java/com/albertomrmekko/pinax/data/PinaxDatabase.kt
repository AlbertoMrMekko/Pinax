package com.albertomrmekko.pinax.data

import androidx.room3.Database
import androidx.room3.RoomDatabase

@Database(entities = [CollectionEntity::class, TagTypeEntity::class, TagEntity::class, ItemEntity::class, ItemTagEntity::class], version = 1, exportSchema = true)
internal abstract class PinaxDatabase : RoomDatabase() {
    abstract fun pinaxDao(): PinaxDao
}
