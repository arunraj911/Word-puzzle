package com.example.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(entities = [PuzzleProgressEntity::class], version = 1, exportSchema = false)
abstract class WordGridDatabase : RoomDatabase() {
    abstract fun puzzleProgressDao(): PuzzleProgressDao

    companion object {
        @Volatile
        private var instance: WordGridDatabase? = null

        fun getInstance(context: Context): WordGridDatabase {
            return instance ?: synchronized(this) {
                instance ?: Room.databaseBuilder(
                    context.applicationContext,
                    WordGridDatabase::class.java,
                    "wordgrid_local.db"
                ).build().also { instance = it }
            }
        }
    }
}
