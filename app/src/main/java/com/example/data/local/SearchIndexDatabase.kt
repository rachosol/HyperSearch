package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [
        IndexedAppEntity::class,
        IndexedContactEntity::class,
        IndexedContactFts::class,
        IndexedFileEntity::class,
        IndexedFileFts::class
    ],
    version = 1,
    exportSchema = false
)
abstract class SearchIndexDatabase : RoomDatabase() {

    abstract fun searchIndexDao(): SearchIndexDao

    companion object {
        @Volatile
        private var INSTANCE: SearchIndexDatabase? = null

        fun getInstance(context: Context): SearchIndexDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    SearchIndexDatabase::class.java,
                    "hypersearch_index.db"
                )
                    .setJournalMode(JournalMode.WRITE_AHEAD_LOGGING)
                    .fallbackToDestructiveMigration(dropAllTables = true)
                    .build()
                    .also { INSTANCE = it }
            }
        }
    }
}
