package com.example

import com.example.game.GuessValidationError
import com.example.game.LetterState
import com.example.game.WordBank
import com.example.game.WordPuzzleEngine
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class WordPuzzleEngineTest {

    @Test
    fun allBankWordsAreFiveUppercaseLetters() {
        WordBank.levels.forEach { level ->
            assertEquals("Level ${level.levelNumber}", 5, level.word.length)
            assertTrue("Level ${level.levelNumber} uppercase", level.word.all { it in 'A'..'Z' })
        }
        WordBank.practicePool.forEach { entry ->
            assertEquals("Practice ${entry.word}", 5, entry.word.length)
            assertTrue("Practice ${entry.word} uppercase", entry.word.all { it in 'A'..'Z' })
        }
    }

    @Test
    fun exactMatchReturnsAllCorrect() {
        val result = WordPuzzleEngine.evaluateGuess("PLANT", "PLANT")
        assertTrue(result.all { it.state == LetterState.CORRECT })
    }

    @Test
    fun duplicateLettersEvaluatedAccurately() {
        // Target GLASS has two S's at indices 3, 4. Guess SASSY has S at 0, 2, 3.
        // Index 3 is exact match (CORRECT). Only 1 remaining S -> index 0 gets PRESENT, index 2 gets ABSENT.
        val result = WordPuzzleEngine.evaluateGuess("SASSY", "GLASS")
        assertEquals(LetterState.PRESENT, result[0].state)
        assertEquals(LetterState.PRESENT, result[1].state) // A
        assertEquals(LetterState.ABSENT, result[2].state)  // extra S
        assertEquals(LetterState.CORRECT, result[3].state) // S
        assertEquals(LetterState.ABSENT, result[4].state)  // Y
    }

    @Test
    fun validationChecksLengthAndVowels() {
        assertEquals(GuessValidationError.TOO_SHORT, WordPuzzleEngine.validateGuess("CAT"))
        assertEquals(GuessValidationError.NEEDS_VOWEL, WordPuzzleEngine.validateGuess("BCDFG"))
        assertNull(WordPuzzleEngine.validateGuess("CRISP"))
    }

    @Test
    fun keyboardStatesKeepHighestPriority() {
        val states = WordPuzzleEngine.computeKeyboardStates(
            guesses = listOf("STAIN", "PLANT"),
            target = "PLANT",
        )
        assertEquals(LetterState.CORRECT, states['P'])
        assertEquals(LetterState.CORRECT, states['T'])
        assertEquals(LetterState.ABSENT, states['S'])
    }
}
