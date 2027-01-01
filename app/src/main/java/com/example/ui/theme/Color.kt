package com.example.ui.theme

import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color

enum class WordGridThemeMode(val displayName: String, val isDark: Boolean) {
    PAPER("Paper", false),
    INK("Ink", true),
    SEPIA("Sepia", false),
    MONO("Mono", false);

    fun next(): WordGridThemeMode {
        val entries = entries
        return entries[(ordinal + 1) % entries.size]
    }
}

@Immutable
data class WordGridPalette(
    val mode: WordGridThemeMode,
    val background: Color,
    val surface: Color,
    val surfaceVariant: Color,
    val ink: Color,
    val mutedInk: Color,
    val border: Color,
    val activeTileBorder: Color,
    val accent: Color,
    val onAccent: Color,
    val correct: Color,
    val onCorrect: Color,
    val present: Color,
    val onPresent: Color,
    val presentBorder: Color,
    val absent: Color,
    val onAbsent: Color,
    val keyDefault: Color,
    val onKeyDefault: Color,
    val swatchDot: Color,
)

val PaperPalette = WordGridPalette(
    mode = WordGridThemeMode.PAPER,
    background = Color(0xFFF6F4EF),
    surface = Color(0xFFFFFFFF),
    surfaceVariant = Color(0xFFECE8DF),
    ink = Color(0xFF1B1A17),
    mutedInk = Color(0xFF6A655C),
    border = Color(0xFFD3CCC0),
    activeTileBorder = Color(0xFF47433C),
    accent = Color(0xFF2E6F4E),
    onAccent = Color(0xFFFFFFFF),
    correct = Color(0xFF2E6F4E),
    onCorrect = Color(0xFFFFFFFF),
    present = Color(0xFFC98A1C),
    onPresent = Color(0xFFFFFFFF),
    presentBorder = Color(0xFFC98A1C),
    absent = Color(0xFF7D786E),
    onAbsent = Color(0xFFFFFFFF),
    keyDefault = Color(0xFFE5DFD5),
    onKeyDefault = Color(0xFF1B1A17),
    swatchDot = Color(0xFF2E6F4E),
)

val InkPalette = WordGridPalette(
    mode = WordGridThemeMode.INK,
    background = Color(0xFF121417),
    surface = Color(0xFF1A1D22),
    surfaceVariant = Color(0xFF242830),
    ink = Color(0xFFECEEF1),
    mutedInk = Color(0xFF939AA6),
    border = Color(0xFF343A44),
    activeTileBorder = Color(0xFF8B93A1),
    accent = Color(0xFF56B481),
    onAccent = Color(0xFF0E1A13),
    correct = Color(0xFF4CA976),
    onCorrect = Color(0xFF0D1912),
    present = Color(0xFFDF9F32),
    onPresent = Color(0xFF1E1404),
    presentBorder = Color(0xFFDF9F32),
    absent = Color(0xFF3B414B),
    onAbsent = Color(0xFFB8BFC9),
    keyDefault = Color(0xFF2B3038),
    onKeyDefault = Color(0xFFECEEF1),
    swatchDot = Color(0xFF56B481),
)

val SepiaPalette = WordGridPalette(
    mode = WordGridThemeMode.SEPIA,
    background = Color(0xFFF1E8D8),
    surface = Color(0xFFF8F1E4),
    surfaceVariant = Color(0xFFE4D7C0),
    ink = Color(0xFF2C221A),
    mutedInk = Color(0xFF73624F),
    border = Color(0xFFCBBBA0),
    activeTileBorder = Color(0xFF5B4A38),
    accent = Color(0xFF8C4A27),
    onAccent = Color(0xFFF8F1E4),
    correct = Color(0xFF3B6A48),
    onCorrect = Color(0xFFF8F1E4),
    present = Color(0xFFBC7425),
    onPresent = Color(0xFFF8F1E4),
    presentBorder = Color(0xFFBC7425),
    absent = Color(0xFF857461),
    onAbsent = Color(0xFFF8F1E4),
    keyDefault = Color(0xFFDFD1B8),
    onKeyDefault = Color(0xFF2C221A),
    swatchDot = Color(0xFF8C4A27),
)

val MonoPalette = WordGridPalette(
    mode = WordGridThemeMode.MONO,
    background = Color(0xFFFFFFFF),
    surface = Color(0xFFFFFFFF),
    surfaceVariant = Color(0xFFF0F0F0),
    ink = Color(0xFF0A0A0A),
    mutedInk = Color(0xFF585858),
    border = Color(0xFFBBBBBB),
    activeTileBorder = Color(0xFF0A0A0A),
    accent = Color(0xFF0A0A0A),
    onAccent = Color(0xFFFFFFFF),
    correct = Color(0xFF0A0A0A),
    onCorrect = Color(0xFFFFFFFF),
    present = Color(0xFFEFEFEF),
    onPresent = Color(0xFF0A0A0A),
    presentBorder = Color(0xFF0A0A0A),
    absent = Color(0xFFDCDCDC),
    onAbsent = Color(0xFF555555),
    keyDefault = Color(0xFFEDEDED),
    onKeyDefault = Color(0xFF0A0A0A),
    swatchDot = Color(0xFF0A0A0A),
)

fun WordGridThemeMode.palette(): WordGridPalette = when (this) {
    WordGridThemeMode.PAPER -> PaperPalette
    WordGridThemeMode.INK -> InkPalette
    WordGridThemeMode.SEPIA -> SepiaPalette
    WordGridThemeMode.MONO -> MonoPalette
}
