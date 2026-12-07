package com.upchiapas.travelsnap.data.local

import androidx.room.Database
import androidx.room.RoomDatabase

@Database(entities = [LugarEntity::class], version = 2, exportSchema = false)
abstract class AppDatabase : RoomDatabase() {
    abstract fun lugarDao(): LugarDao
}
