package com.example.ui.theme

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.unit.dp

val LocalWordGridColors = staticCompositionLocalOf { PaperPalette }

private val AppShapes = Shapes(
    extraSmall = RoundedCornerShape(4.dp),
    small = RoundedCornerShape(8.dp),
    medium = RoundedCornerShape(12.dp),
    large = RoundedCornerShape(16.dp),
    extraLarge = RoundedCornerShape(24.dp),
)

private fun WordGridPalette.toColorScheme(): ColorScheme {
    return if (mode.isDark) {
        darkColorScheme(
            primary = accent,
            onPrimary = onAccent,
            secondary = present,
            onSecondary = onPresent,
            background = background,
            onBackground = ink,
            surface = surface,
            onSurface = ink,
            surfaceVariant = surfaceVariant,
            onSurfaceVariant = mutedInk,
            outline = border,
            outlineVariant = border,
        )
    } else {
        lightColorScheme(
            primary = accent,
            onPrimary = onAccent,
            secondary = present,
            onSecondary = onPresent,
            background = background,
            onBackground = ink,
            surface = surface,
            onSurface = ink,
            surfaceVariant = surfaceVariant,
            onSurfaceVariant = mutedInk,
            outline = border,
            outlineVariant = border,
        )
    }
}

@Composable
fun WordGridTheme(
    themeMode: WordGridThemeMode = WordGridThemeMode.PAPER,
    content: @Composable () -> Unit,
) {
    val target = themeMode.palette()
    val animSpec = tween<androidx.compose.ui.graphics.Color>(durationMillis = 180)
    val animatedPalette = WordGridPalette(
        mode = themeMode,
        background = animateColorAsState(target.background, animSpec, label = "bg").value,
        surface = animateColorAsState(target.surface, animSpec, label = "surface").value,
        surfaceVariant = animateColorAsState(target.surfaceVariant, animSpec, label = "sv").value,
        ink = animateColorAsState(target.ink, animSpec, label = "ink").value,
        mutedInk = animateColorAsState(target.mutedInk, animSpec, label = "mutedInk").value,
        border = animateColorAsState(target.border, animSpec, label = "border").value,
        activeTileBorder = animateColorAsState(target.activeTileBorder, animSpec, label = "ab").value,
        accent = animateColorAsState(target.accent, animSpec, label = "accent").value,
        onAccent = animateColorAsState(target.onAccent, animSpec, label = "onAccent").value,
        correct = animateColorAsState(target.correct, animSpec, label = "correct").value,
        onCorrect = animateColorAsState(target.onCorrect, animSpec, label = "onCorrect").value,
        present = animateColorAsState(target.present, animSpec, label = "present").value,
        onPresent = animateColorAsState(target.onPresent, animSpec, label = "onPresent").value,
        presentBorder = animateColorAsState(target.presentBorder, animSpec, label = "pBorder").value,
        absent = animateColorAsState(target.absent, animSpec, label = "absent").value,
        onAbsent = animateColorAsState(target.onAbsent, animSpec, label = "onAbsent").value,
        keyDefault = animateColorAsState(target.keyDefault, animSpec, label = "key").value,
        onKeyDefault = animateColorAsState(target.onKeyDefault, animSpec, label = "onKey").value,
        swatchDot = animateColorAsState(target.swatchDot, animSpec, label = "dot").value,
    )

    CompositionLocalProvider(LocalWordGridColors provides animatedPalette) {
        MaterialTheme(
            colorScheme = animatedPalette.toColorScheme(),
            typography = AppTypography,
            shapes = AppShapes,
            content = content,
        )
    }
}
