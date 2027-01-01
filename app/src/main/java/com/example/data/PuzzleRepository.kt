package com.example.data

import kotlinx.coroutines.flow.Flow

class PuzzleRepository(private val dao: PuzzleProgressDao) {
    val allProgress: Flow<List<PuzzleProgressEntity>> = dao.observeAll()

    suspend fun getProgress(levelNumber: Int): PuzzleProgressEntity? =
        dao.getByLevel(levelNumber)

    suspend fun saveProgress(entity: PuzzleProgressEntity) =
        dao.upsert(entity)

    suspend fun clearAllProgress() =
        dao.clearAll()
}
