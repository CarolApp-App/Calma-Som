package com.example.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [SoundPresetEntity::class, DiaryEntryEntity::class],
    version = 1,
    exportSchema = false
)
abstract class CalmaSomDatabase : RoomDatabase() {
    abstract fun soundPresetDao(): SoundPresetDao
    abstract fun diaryEntryDao(): DiaryEntryDao

    companion object {
        @Volatile
        private var instance: CalmaSomDatabase? = null

        fun getInstance(context: Context): CalmaSomDatabase {
            return instance ?: synchronized(this) {
                instance ?: Room.databaseBuilder(
                    context.applicationContext,
                    CalmaSomDatabase::class.java,
                    "calma_som_local.db"
                ).build().also { instance = it }
            }
        }
    }
}
