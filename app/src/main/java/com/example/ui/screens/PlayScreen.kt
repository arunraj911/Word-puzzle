package com.example.ui.screens

import android.content.Intent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowForward
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.PuzzleStatus
import com.example.ui.ActivePuzzleUiState
import com.example.ui.components.MinimalKeyboard
import com.example.ui.components.WordPuzzleBoard
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.LocalWordGridColors

@Composable
fun PlayScreen(
    puzzle: ActivePuzzleUiState,
    onKeyPressed: (Char) -> Unit,
    onEnterPressed: () -> Unit,
    onDeletePressed: () -> Unit,
    onNextLevel: () -> Unit,
    onReplayLevel: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val palette = LocalWordGridColors.current
    val context = LocalContext.current
    val isFinished = puzzle.status != PuzzleStatus.IN_PROGRESS

    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter,
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 520.dp)
                .padding(bottom = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            // Compact hint / feedback strip with reserved height to avoid board jump
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(44.dp)
                    .padding(horizontal = 16.dp),
                contentAlignment = Alignment.Center,
            ) {
                when {
                    puzzle.feedbackMessage != null -> {
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = if (puzzle.status == PuzzleStatus.WON) palette.correct else palette.ink,
                        ) {
                            Text(
                                text = puzzle.feedbackMessage,
                                color = if (puzzle.status == PuzzleStatus.WON) palette.onCorrect else palette.background,
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.SemiBold,
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp),
                            )
                        }
                    }

                    puzzle.hintStep >= 1 -> {
                        val letterHint = puzzle.revealedLetterIndex?.let { idx ->
                            " · #${idx + 1} is '${puzzle.level.word[idx]}'"
                        }.orEmpty()
                        Text(
                            text = "${puzzle.level.category}: ${puzzle.level.clue}$letterHint",
                            style = MaterialTheme.typography.bodyMedium,
                            color = palette.mutedInk,
                            textAlign = TextAlign.Center,
                            maxLines = 2,
                        )
                    }

                    else -> {
                        Text(
                            text = if (puzzle.isPracticeMode) {
                                stringResource(R.string.endless_badge)
                            } else {
                                "6 tries · 5 letters"
                            },
                            style = MaterialTheme.typography.bodyMedium,
                            color = palette.mutedInk.copy(alpha = 0.72f),
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(6.dp))

            // Responsive 6x5 board fills available vertical space cleanly
            WordPuzzleBoard(
                guesses = puzzle.guesses,
                currentDraft = puzzle.currentDraft,
                targetWord = puzzle.level.word,
                shakeCounter = puzzle.shakeCounter,
                lastCompletedRowIndex = puzzle.lastCompletedRowIndex,
                modifier = Modifier
                    .weight(1f)
                    .padding(horizontal = 16.dp, vertical = 4.dp),
            )

            Spacer(modifier = Modifier.height(10.dp))

            // Completion action card replaces clutter when finished, otherwise keyboard
            AnimatedVisibility(
                visible = isFinished,
                enter = fadeIn() + slideInVertically { it / 3 },
                exit = fadeOut(),
            ) {
                ResultActionCard(
                    puzzle = puzzle,
                    onNextLevel = onNextLevel,
                    onReplayLevel = onReplayLevel,
                    onShare = {
                        val shareIntent = Intent(Intent.ACTION_SEND).apply {
                            type = "text/plain"
                            putExtra(Intent.EXTRA_TEXT, puzzle.shareText)
                        }
                        context.startActivity(
                            Intent.createChooser(shareIntent, "Share WordGrid")
                        )
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 8.dp),
                )
            }

            AnimatedVisibility(
                visible = !isFinished,
                enter = fadeIn(),
                exit = fadeOut(),
            ) {
                MinimalKeyboard(
                    enabled = !isFinished,
                    onKeyClick = onKeyPressed,
                    onEnterClick = onEnterPressed,
                    onDeleteClick = onDeletePressed,
                    modifier = Modifier.padding(bottom = 4.dp),
                )
            }
        }
    }
}

@Composable
private fun ResultActionCard(
    puzzle: ActivePuzzleUiState,
    onNextLevel: () -> Unit,
    onReplayLevel: () -> Unit,
    onShare: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val palette = LocalWordGridColors.current
    val won = puzzle.status == PuzzleStatus.WON

    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(16.dp),
        color = palette.surface,
        border = BorderStroke(1.dp, palette.border),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 18.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Text(
                text = if (won) {
                    "${stringResource(R.string.msg_win)} in ${puzzle.guesses.size}/6"
                } else {
                    stringResource(R.string.msg_loss)
                },
                style = MaterialTheme.typography.titleMedium,
                color = if (won) palette.correct else palette.ink,
                fontWeight = FontWeight.SemiBold,
            )
            Text(
                text = puzzle.level.word,
                fontFamily = JetBrainsMonoFontFamily,
                fontWeight = FontWeight.Bold,
                style = MaterialTheme.typography.headlineSmall,
                color = palette.ink,
                letterSpacing = MaterialTheme.typography.headlineSmall.letterSpacing,
            )
            Text(
                text = "${puzzle.level.category} · ${puzzle.level.clue}",
                style = MaterialTheme.typography.bodyMedium,
                color = palette.mutedInk,
                textAlign = TextAlign.Center,
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                OutlinedButton(
                    onClick = onShare,
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, palette.border),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = palette.ink),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 12.dp),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("share_result_button"),
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Share,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp),
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = stringResource(R.string.action_share),
                        style = MaterialTheme.typography.labelLarge,
                    )
                }

                Button(
                    onClick = if (won) onNextLevel else onReplayLevel,
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = palette.ink,
                        contentColor = palette.background,
                    ),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 12.dp),
                    modifier = Modifier
                        .weight(1.4f)
                        .testTag("next_puzzle_button"),
                ) {
                    Text(
                        text = if (won) {
                            stringResource(R.string.action_next_puzzle)
                        } else {
                            stringResource(R.string.action_play_again)
                        },
                        style = MaterialTheme.typography.labelLarge,
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Icon(
                        imageVector = if (won) {
                            Icons.AutoMirrored.Outlined.ArrowForward
                        } else {
                            Icons.Outlined.Refresh
                        },
                        contentDescription = null,
                        modifier = Modifier.size(18.dp),
                    )
                }
            }
        }
    }
}
