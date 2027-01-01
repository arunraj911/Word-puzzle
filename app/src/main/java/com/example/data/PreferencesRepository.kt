package com.example.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.ui.theme.WordGridThemeMode
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.wordGridDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "wordgrid_prefs"
)

class PreferencesRepository(private val context: Context) {

    private object Keys {
        val THEME_MODE = stringPreferencesKey("theme_mode")
        val LAST_LEVEL_NUMBER = intPreferencesKey("last_level_number")
        val CURRENT_STREAK = intPreferencesKey("current_streak")
        val BEST_STREAK = intPreferencesKey("best_streak")
    }

    val themeMode: Flow<WordGridThemeMode> = context.wordGridDataStore.data.map { prefs ->
        val raw = prefs[Keys.THEME_MODE]
        WordGridThemeMode.entries.firstOrNull { it.name == raw } ?: WordGridThemeMode.PAPER
    }

    val lastLevelNumber: Flow<Int> = context.wordGridDataStore.data.map { prefs ->
        prefs[Keys.LAST_LEVEL_NUMBER] ?: 1
    }

    val streakPair: Flow<Pair<Int, Int>> = context.wordGridDataStore.data.map { prefs ->
        val current = prefs[Keys.CURRENT_STREAK] ?: 0
        val best = prefs[Keys.BEST_STREAK] ?: 0
        current to best
    }

    suspend fun setThemeMode(mode: WordGridThemeMode) {
        context.wordGridDataStore.edit { prefs ->
            prefs[Keys.THEME_MODE] = mode.name
        }
    }

    suspend fun setLastLevelNumber(levelNumber: Int) {
        context.wordGridDataStore.edit { prefs ->
            prefs[Keys.LAST_LEVEL_NUMBER] = levelNumber
        }
    }

    suspend fun recordStreakResult(won: Boolean) {
        context.wordGridDataStore.edit { prefs ->
            if (won) {
                val next = (prefs[Keys.CURRENT_STREAK] ?: 0) + 1
                val best = maxOf(prefs[Keys.BEST_STREAK] ?: 0, next)
                prefs[Keys.CURRENT_STREAK] = next
                prefs[Keys.BEST_STREAK] = best
            } else {
                prefs[Keys.CURRENT_STREAK] = 0
            }
        }
    }

    suspend fun resetStats() {
        context.wordGridDataStore.edit { prefs ->
            prefs[Keys.LAST_LEVEL_NUMBER] = 1
            prefs[Keys.CURRENT_STREAK] = 0
            prefs[Keys.BEST_STREAK] = 0
        }
    }
}
