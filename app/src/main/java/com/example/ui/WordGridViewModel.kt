package com.example.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.PreferencesRepository
import com.example.data.PuzzleProgressEntity
import com.example.data.PuzzleRepository
import com.example.data.PuzzleStatus
import com.example.game.GuessValidationError
import com.example.game.LetterState
import com.example.game.WordBank
import com.example.game.WordPuzzleEngine
import com.example.game.WordPuzzleLevel
import com.example.ui.theme.WordGridThemeMode
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

enum class AppTab {
    PLAY,
    LEVELS,
    STATS,
}

data class ActivePuzzleUiState(
    val level: WordPuzzleLevel = WordBank.levels.first(),
    val isPracticeMode: Boolean = false,
    val guesses: List<String> = emptyList(),
    val currentDraft: String = "",
    val status: PuzzleStatus = PuzzleStatus.IN_PROGRESS,
    val hintStep: Int = 0, // 0 = none, 1 = category + clue, 2 = + one revealed position
    val revealedLetterIndex: Int? = null,
    val feedbackMessage: String? = null,
    val shakeCounter: Int = 0,
    val lastCompletedRowIndex: Int? = null,
) {
    val keyboardStates: Map<Char, LetterState>
        get() = WordPuzzleEngine.computeKeyboardStates(guesses, level.word)

    val shareText: String
        get() {
            val label = if (isPracticeMode) "Practice" else "#${level.levelNumber}"
            return WordPuzzleEngine.buildShareText(
                label = label,
                guesses = guesses,
                target = level.word,
                won = status == PuzzleStatus.WON,
            )
        }
}

data class StatsUiState(
    val solvedCount: Int = 0,
    val playedCount: Int = 0,
    val winRatePercent: Int = 0,
    val currentStreak: Int = 0,
    val bestStreak: Int = 0,
    val distribution: List<Int> = List(WordPuzzleEngine.MAX_ATTEMPTS) { 0 },
)

data class WordGridUiState(
    val isLoaded: Boolean = false,
    val activeTab: AppTab = AppTab.PLAY,
    val themeMode: WordGridThemeMode = WordGridThemeMode.PAPER,
    val activePuzzle: ActivePuzzleUiState = ActivePuzzleUiState(),
    val progressByLevel: Map<Int, PuzzleProgressEntity> = emptyMap(),
    val stats: StatsUiState = StatsUiState(),
    val showResetDialog: Boolean = false,
)

class WordGridViewModel(
    private val puzzleRepository: PuzzleRepository,
    private val preferencesRepository: PreferencesRepository,
) : ViewModel() {

    private val activeTabFlow = MutableStateFlow(AppTab.PLAY)
    private val activePuzzleFlow = MutableStateFlow(ActivePuzzleUiState())
    private val isLoadedFlow = MutableStateFlow(false)
    private val showResetDialogFlow = MutableStateFlow(false)

    private var practiceCounter = 0

    val uiState: StateFlow<WordGridUiState> = combine(
        isLoadedFlow,
        activeTabFlow,
        preferencesRepository.themeMode,
        activePuzzleFlow,
        puzzleRepository.allProgress,
        preferencesRepository.streakPair,
        showResetDialogFlow,
    ) { values ->
        val isLoaded = values[0] as Boolean
        val tab = values[1] as AppTab
        val theme = values[2] as WordGridThemeMode
        val activePuzzle = values[3] as ActivePuzzleUiState
        @Suppress("UNCHECKED_CAST")
        val progressList = values[4] as List<PuzzleProgressEntity>
        @Suppress("UNCHECKED_CAST")
        val streaks = values[5] as Pair<Int, Int>
        val showReset = values[6] as Boolean

        val progressMap = progressList.associateBy { it.levelNumber }
        val completed = progressList.filter { it.parsedStatus() != PuzzleStatus.IN_PROGRESS }
        val won = completed.filter { it.parsedStatus() == PuzzleStatus.WON }
        val dist = MutableList(WordPuzzleEngine.MAX_ATTEMPTS) { 0 }
        won.forEach { entity ->
            val idx = (entity.attemptsUsed - 1).coerceIn(0, WordPuzzleEngine.MAX_ATTEMPTS - 1)
            dist[idx]++
        }
        val winRate = if (completed.isEmpty()) 0 else (won.size * 100) / completed.size

        WordGridUiState(
            isLoaded = isLoaded,
            activeTab = tab,
            themeMode = theme,
            activePuzzle = activePuzzle,
            progressByLevel = progressMap,
            stats = StatsUiState(
                solvedCount = won.size,
                playedCount = completed.size,
                winRatePercent = winRate,
                currentStreak = streaks.first,
                bestStreak = streaks.second,
                distribution = dist,
            ),
            showResetDialog = showReset,
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = WordGridUiState(),
    )

    init {
        viewModelScope.launch {
            val savedLevelNum = preferencesRepository.lastLevelNumber.first()
            loadLevelInternal(savedLevelNum)
            isLoadedFlow.value = true
        }
    }

    fun selectTab(tab: AppTab) {
        activeTabFlow.value = tab
    }

    fun cycleTheme() {
        viewModelScope.launch {
            val current = preferencesRepository.themeMode.first()
            preferencesRepository.setThemeMode(current.next())
        }
    }

    fun selectLevel(levelNumber: Int) {
        viewModelScope.launch {
            loadLevelInternal(levelNumber)
            preferencesRepository.setLastLevelNumber(levelNumber)
            activeTabFlow.value = AppTab.PLAY
        }
    }

    fun startPracticeWord() {
        val pool = WordBank.practicePool
        val nextWord = pool[practiceCounter % pool.size]
        practiceCounter++
        activePuzzleFlow.value = ActivePuzzleUiState(
            level = nextWord,
            isPracticeMode = true,
        )
        activeTabFlow.value = AppTab.PLAY
    }

    fun playNextLevel() {
        val current = activePuzzleFlow.value
        if (current.isPracticeMode) {
            startPracticeWord()
            return
        }
        val nextNumber = if (current.level.levelNumber < WordBank.levels.size) {
            current.level.levelNumber + 1
        } else {
            1
        }
        selectLevel(nextNumber)
    }

    fun replayCurrentLevel() {
        val current = activePuzzleFlow.value
        if (current.isPracticeMode) {
            startPracticeWord()
            return
        }
        val fresh = ActivePuzzleUiState(
            level = current.level,
            isPracticeMode = false,
        )
        activePuzzleFlow.value = fresh
        persistCurrentPuzzle(fresh)
    }

    fun onKeyPressed(letter: Char) {
        val upper = letter.uppercaseChar()
        if (upper !in 'A'..'Z') return
        val current = activePuzzleFlow.value
        if (current.status != PuzzleStatus.IN_PROGRESS) return
        if (current.currentDraft.length >= WordPuzzleEngine.WORD_LENGTH) return

        val updated = current.copy(
            currentDraft = current.currentDraft + upper,
            feedbackMessage = null,
        )
        activePuzzleFlow.value = updated
        persistCurrentPuzzle(updated)
    }

    fun onDeletePressed() {
        val current = activePuzzleFlow.value
        if (current.status != PuzzleStatus.IN_PROGRESS) return
        if (current.currentDraft.isEmpty()) return

        val updated = current.copy(
            currentDraft = current.currentDraft.dropLast(1),
            feedbackMessage = null,
        )
        activePuzzleFlow.value = updated
        persistCurrentPuzzle(updated)
    }

    fun onEnterPressed() {
        val current = activePuzzleFlow.value
        if (current.status != PuzzleStatus.IN_PROGRESS) return

        val error = WordPuzzleEngine.validateGuess(current.currentDraft)
        if (error != null) {
            val msg = when (error) {
                GuessValidationError.TOO_SHORT -> "Need 5 letters"
                GuessValidationError.NEEDS_VOWEL -> "Include a vowel"
            }
            activePuzzleFlow.update {
                it.copy(
                    feedbackMessage = msg,
                    shakeCounter = it.shakeCounter + 1,
                )
            }
            clearFeedbackLater()
            return
        }

        val guess = current.currentDraft.uppercase()
        val newGuesses = current.guesses + guess
        val target = current.level.word.uppercase()
        val newStatus = when {
            guess == target -> PuzzleStatus.WON
            newGuesses.size >= WordPuzzleEngine.MAX_ATTEMPTS -> PuzzleStatus.LOST
            else -> PuzzleStatus.IN_PROGRESS
        }
        val winMessage = when (newStatus) {
            PuzzleStatus.WON -> praiseForAttempts(newGuesses.size)
            PuzzleStatus.LOST -> target
            PuzzleStatus.IN_PROGRESS -> null
        }

        val updated = current.copy(
            guesses = newGuesses,
            currentDraft = "",
            status = newStatus,
            feedbackMessage = winMessage,
            lastCompletedRowIndex = newGuesses.lastIndex,
        )
        activePuzzleFlow.value = updated
        persistCurrentPuzzle(updated)

        if (!current.isPracticeMode && newStatus != PuzzleStatus.IN_PROGRESS) {
            viewModelScope.launch {
                preferencesRepository.recordStreakResult(won = newStatus == PuzzleStatus.WON)
            }
        }
    }

    fun revealHint() {
        val current = activePuzzleFlow.value
        if (current.status != PuzzleStatus.IN_PROGRESS) return
        val updated = when (current.hintStep) {
            0 -> current.copy(hintStep = 1)
            1 -> {
                val idx = WordPuzzleEngine.findHintLetterIndex(current.guesses, current.level.word)
                current.copy(hintStep = 2, revealedLetterIndex = idx)
            }
            else -> current
        }
        activePuzzleFlow.value = updated
        persistCurrentPuzzle(updated)
    }

    fun setResetDialogVisible(visible: Boolean) {
        showResetDialogFlow.value = visible
    }

    fun resetAllProgress() {
        viewModelScope.launch {
            puzzleRepository.clearAllProgress()
            preferencesRepository.resetStats()
            showResetDialogFlow.value = false
            loadLevelInternal(1)
            activeTabFlow.value = AppTab.PLAY
        }
    }

    private suspend fun loadLevelInternal(levelNumber: Int) {
        val level = WordBank.levelByNumber(levelNumber)
        val saved = puzzleRepository.getProgress(level.levelNumber)
        val guesses = saved?.parsedGuesses().orEmpty()
        val hintStep = saved?.hintStep ?: 0
        val revealedIdx = if (hintStep >= 2) {
            WordPuzzleEngine.findHintLetterIndex(guesses, level.word)
        } else {
            null
        }
        activePuzzleFlow.value = ActivePuzzleUiState(
            level = level,
            isPracticeMode = false,
            guesses = guesses,
            currentDraft = saved?.currentDraft.orEmpty().take(WordPuzzleEngine.WORD_LENGTH),
            status = saved?.parsedStatus() ?: PuzzleStatus.IN_PROGRESS,
            hintStep = hintStep,
            revealedLetterIndex = revealedIdx,
            feedbackMessage = null,
            lastCompletedRowIndex = null,
        )
    }

    private fun persistCurrentPuzzle(state: ActivePuzzleUiState) {
        if (state.isPracticeMode) return
        viewModelScope.launch {
            puzzleRepository.saveProgress(
                PuzzleProgressEntity(
                    levelNumber = state.level.levelNumber,
                    guessesCsv = state.guesses.joinToString(","),
                    currentDraft = state.currentDraft,
                    status = state.status.name,
                    hintStep = state.hintStep,
                    attemptsUsed = state.guesses.size,
                    updatedAtMillis = System.currentTimeMillis(),
                )
            )
        }
    }

    private fun clearFeedbackLater() {
        viewModelScope.launch {
            delay(1600)
            activePuzzleFlow.update { state ->
                if (state.status == PuzzleStatus.IN_PROGRESS) {
                    state.copy(feedbackMessage = null)
                } else {
                    state
                }
            }
        }
    }

    private fun praiseForAttempts(attempts: Int): String = when (attempts) {
        1 -> "Genius"
        2 -> "Magnificent"
        3 -> "Impressive"
        4 -> "Splendid"
        5 -> "Great"
        else -> "Phew"
    }

    class Factory(
        private val puzzleRepository: PuzzleRepository,
        private val preferencesRepository: PreferencesRepository,
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return WordGridViewModel(puzzleRepository, preferencesRepository) as T
        }
    }
}
