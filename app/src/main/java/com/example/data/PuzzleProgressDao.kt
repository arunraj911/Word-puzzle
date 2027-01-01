package com.example.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface PuzzleProgressDao {

    @Query("SELECT * FROM puzzle_progress ORDER BY levelNumber ASC")
    fun observeAll(): Flow<List<PuzzleProgressEntity>>

    @Query("SELECT * FROM puzzle_progress WHERE levelNumber = :levelNumber LIMIT 1")
    suspend fun getByLevel(levelNumber: Int): PuzzleProgressEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(entity: PuzzleProgressEntity)

    @Query("DELETE FROM puzzle_progress")
    suspend fun clearAll()
}
