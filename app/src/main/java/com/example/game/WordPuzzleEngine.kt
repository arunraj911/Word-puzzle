package com.example.game

enum class LetterState(val priority: Int) {
    UNUSED(0),
    ABSENT(1),
    PRESENT(2),
    CORRECT(3),
}

data class EvaluatedLetter(
    val char: Char,
    val state: LetterState,
)

enum class GuessValidationError {
    TOO_SHORT,
    NEEDS_VOWEL,
}

object WordPuzzleEngine {
    const val WORD_LENGTH = 5
    const val MAX_ATTEMPTS = 6

    private val VOWELS = setOf('A', 'E', 'I', 'O', 'U', 'Y')

    fun validateGuess(rawGuess: String): GuessValidationError? {
        val guess = rawGuess.trim().uppercase()
        if (guess.length != WORD_LENGTH || !guess.all { it in 'A'..'Z' }) {
            return GuessValidationError.TOO_SHORT
        }
        if (guess.none { it in VOWELS }) {
            return GuessValidationError.NEEDS_VOWEL
        }
        return null
    }

    /**
     * Two-pass Wordle evaluation that handles duplicate letters accurately.
     */
    fun evaluateGuess(rawGuess: String, rawTarget: String): List<EvaluatedLetter> {
        val guess = rawGuess.uppercase()
        val target = rawTarget.uppercase()
        val states = Array(WORD_LENGTH) { LetterState.ABSENT }
        val remainingCounts = IntArray(26)

        for (i in 0 until WORD_LENGTH) {
            val tChar = target[i]
            if (guess[i] == tChar) {
                states[i] = LetterState.CORRECT
            } else {
                remainingCounts[tChar - 'A']++
            }
        }

        for (i in 0 until WORD_LENGTH) {
            if (states[i] != LetterState.CORRECT) {
                val idx = guess[i] - 'A'
                if (idx in 0..25 && remainingCounts[idx] > 0) {
                    states[i] = LetterState.PRESENT
                    remainingCounts[idx]--
                }
            }
        }

        return (0 until WORD_LENGTH).map { idx ->
            EvaluatedLetter(char = guess[idx], state = states[idx])
        }
    }

    fun computeKeyboardStates(guesses: List<String>, target: String): Map<Char, LetterState> {
        val result = mutableMapOf<Char, LetterState>()
        for (guess in guesses) {
            val evaluated = evaluateGuess(guess, target)
            for (letter in evaluated) {
                val existing = result[letter.char] ?: LetterState.UNUSED
                if (letter.state.priority > existing.priority) {
                    result[letter.char] = letter.state
                }
            }
        }
        return result
    }

    fun findHintLetterIndex(guesses: List<String>, target: String): Int {
        val upperTarget = target.uppercase()
        val solvedIndices = mutableSetOf<Int>()
        for (guess in guesses) {
            val evaluated = evaluateGuess(guess, upperTarget)
            evaluated.forEachIndexed { idx, letter ->
                if (letter.state == LetterState.CORRECT) solvedIndices.add(idx)
            }
        }
        return (0 until WORD_LENGTH).firstOrNull { it !in solvedIndices } ?: 0
    }

    fun buildShareText(
        label: String,
        guesses: List<String>,
        target: String,
        won: Boolean,
    ): String {
        val score = if (won) "${guesses.size}/$MAX_ATTEMPTS" else "X/$MAX_ATTEMPTS"
        val grid = guesses.joinToString("\n") { guess ->
            evaluateGuess(guess, target).joinToString("") { evaluated ->
                when (evaluated.state) {
                    LetterState.CORRECT -> "\uD83D\uDFE9"
                    LetterState.PRESENT -> "\uD83D\uDFE8"
                    LetterState.ABSENT -> "\u2B1C"
                    LetterState.UNUSED -> "\u2B1C"
                }
            }
        }
        return "WordGrid $label · $score\n\n$grid"
    }
}
