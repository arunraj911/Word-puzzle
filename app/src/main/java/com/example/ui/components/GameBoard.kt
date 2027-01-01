package com.example.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.game.LetterState
import com.example.game.WordPuzzleEngine
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.LocalWordGridColors
import kotlinx.coroutines.delay
import kotlin.math.roundToInt

@Composable
fun WordPuzzleBoard(
    guesses: List<String>,
    currentDraft: String,
    targetWord: String,
    shakeCounter: Int,
    lastCompletedRowIndex: Int?,
    modifier: Modifier = Modifier,
) {
    val shakeOffset = remember { Animatable(0f) }

    LaunchedEffect(shakeCounter) {
        if (shakeCounter > 0) {
            val offsets = listOf(-14f, 14f, -10f, 10f, -6f, 6f, 0f)
            for (target in offsets) {
                shakeOffset.animateTo(target, animationSpec = tween(durationMillis = 36))
            }
        }
    }

    BoxWithConstraints(
        modifier = modifier.fillMaxWidth(),
        contentAlignment = Alignment.Center,
    ) {
        val spacing = 6.dp
        val maxTileByWidth = (maxWidth - spacing * (WordPuzzleEngine.WORD_LENGTH - 1)) / WordPuzzleEngine.WORD_LENGTH
        val maxTileByHeight = (maxHeight - spacing * (WordPuzzleEngine.MAX_ATTEMPTS - 1)) / WordPuzzleEngine.MAX_ATTEMPTS
        val tileSize = minOf(maxTileByWidth, maxTileByHeight, 64.dp).coerceAtLeast(36.dp)

        Column(
            verticalArrangement = Arrangement.spacedBy(spacing),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            for (row in 0 until WordPuzzleEngine.MAX_ATTEMPTS) {
                val isSubmitted = row < guesses.size
                val isCurrentRow = row == guesses.size
                val evaluated = if (isSubmitted) {
                    WordPuzzleEngine.evaluateGuess(guesses[row], targetWord)
                } else {
                    null
                }
                val rowShake = if (isCurrentRow) {
                    Modifier.offset { IntOffset(shakeOffset.value.roundToInt(), 0) }
                } else {
                    Modifier
                }

                Row(
                    horizontalArrangement = Arrangement.spacedBy(spacing),
                    modifier = rowShake,
                ) {
                    for (col in 0 until WordPuzzleEngine.WORD_LENGTH) {
                        val char = when {
                            evaluated != null -> evaluated[col].char
                            isCurrentRow && col < currentDraft.length -> currentDraft[col]
                            else -> null
                        }
                        val state = evaluated?.get(col)?.state ?: LetterState.UNUSED
                        val shouldFlip = lastCompletedRowIndex == row

                        LetterTile(
                            char = char,
                            state = state,
                            size = tileSize,
                            flipDelayMs = if (shouldFlip) col * 70 else 0,
                            animateFlip = shouldFlip,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun LetterTile(
    char: Char?,
    state: LetterState,
    size: Dp,
    flipDelayMs: Int,
    animateFlip: Boolean,
) {
    val palette = LocalWordGridColors.current
    val isFilledDraft = char != null && state == LetterState.UNUSED

    val popScale by animateFloatAsState(
        targetValue = if (isFilledDraft) 1.0f else 1.0f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy),
        label = "pop",
    )

    val typedPulse = remember { Animatable(1f) }
    LaunchedEffect(char, state) {
        if (char != null && state == LetterState.UNUSED) {
            typedPulse.snapTo(1.1f)
            typedPulse.animateTo(1f, spring(dampingRatio = 0.55f, stiffness = Spring.StiffnessMedium))
        }
    }

    val flipScaleY = remember { Animatable(1f) }
    LaunchedEffect(animateFlip, state) {
        if (animateFlip && state != LetterState.UNUSED) {
            flipScaleY.snapTo(1f)
            delay(flipDelayMs.toLong())
            flipScaleY.animateTo(0.08f, tween(100))
            flipScaleY.animateTo(1f, tween(140))
        }
    }

    val bgTarget = when (state) {
        LetterState.CORRECT -> palette.correct
        LetterState.PRESENT -> palette.present
        LetterState.ABSENT -> palette.absent
        LetterState.UNUSED -> palette.surface
    }
    val textTarget = when (state) {
        LetterState.CORRECT -> palette.onCorrect
        LetterState.PRESENT -> palette.onPresent
        LetterState.ABSENT -> palette.onAbsent
        LetterState.UNUSED -> palette.ink
    }
    val borderTarget = when (state) {
        LetterState.CORRECT -> palette.correct
        LetterState.PRESENT -> palette.presentBorder
        LetterState.ABSENT -> palette.absent
        LetterState.UNUSED -> if (isFilledDraft) palette.activeTileBorder else palette.border
    }

    val bg by animateColorAsState(bgTarget, tween(160), label = "tileBg")
    val textColor by animateColorAsState(textTarget, tween(160), label = "tileText")
    val borderColor by animateColorAsState(borderTarget, tween(160), label = "tileBorder")
    val borderWidth = if (state == LetterState.PRESENT || isFilledDraft) 2.dp else 1.25.dp
    val fontSize = (size.value * 0.45f).coerceIn(16f, 28f).sp

    Surface(
        shape = RoundedCornerShape(8.dp),
        color = bg,
        border = BorderStroke(borderWidth, borderColor),
        modifier = Modifier
            .size(size)
            .graphicsLayer {
                scaleX = typedPulse.value * popScale
                scaleY = typedPulse.value * flipScaleY.value
            },
    ) {
        Box(contentAlignment = Alignment.Center) {
            if (char != null) {
                Text(
                    text = char.toString(),
                    color = textColor,
                    fontFamily = JetBrainsMonoFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = fontSize,
                )
            }
            // Non-color cue for "Present (wrong spot)" — aids accessibility and Mono E-Ink theme
            if (state == LetterState.PRESENT) {
                Box(
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .offset(y = (-4).dp)
                        .size(5.dp)
                        .clip(CircleShape)
                        .background(textColor.copy(alpha = 0.85f)),
                )
            }
        }
    }
}
