package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

enum class PuzzleStatus {
    IN_PROGRESS,
    WON,
    LOST
}

@Entity(tableName = "puzzle_progress")
data class PuzzleProgressEntity(
    @PrimaryKey val levelNumber: Int,
    val guessesCsv: String = "",
    val currentDraft: String = "",
    val status: String = PuzzleStatus.IN_PROGRESS.name,
    val hintStep: Int = 0,
    val attemptsUsed: Int = 0,
    val updatedAtMillis: Long = System.currentTimeMillis(),
) {
    fun parsedGuesses(): List<String> =
        if (guessesCsv.isBlank()) emptyList() else guessesCsv.split(",")

    fun parsedStatus(): PuzzleStatus =
        PuzzleStatus.entries.firstOrNull { it.name == status } ?: PuzzleStatus.IN_PROGRESS
}
