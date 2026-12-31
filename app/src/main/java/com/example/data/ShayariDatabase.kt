package com.example.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [ShayariEntity::class],
    version = 1,
    exportSchema = false
)
abstract class ShayariDatabase : RoomDatabase() {

    abstract fun shayariDao(): ShayariDao

    companion object {
        @Volatile
        private var INSTANCE: ShayariDatabase? = null

        fun getInstance(context: Context): ShayariDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    ShayariDatabase::class.java,
                    "shayari_mahal.db"
                )
                    .fallbackToDestructiveMigration(true)
                    .build()
                    .also { INSTANCE = it }
            }
        }
    }
}
