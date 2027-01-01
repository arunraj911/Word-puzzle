package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Shuffle
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.PuzzleProgressEntity
import com.example.data.PuzzleStatus
import com.example.game.WordBank
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.LocalWordGridColors

@Composable
fun LevelsScreen(
    activeLevelNumber: Int,
    progressByLevel: Map<Int, PuzzleProgressEntity>,
    onSelectLevel: (Int) -> Unit,
    onStartPractice: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val palette = LocalWordGridColors.current
    val solvedCount = progressByLevel.values.count { it.parsedStatus() == PuzzleStatus.WON }

    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter,
    ) {
        LazyVerticalGrid(
            columns = GridCells.Adaptive(minSize = 58.dp),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 600.dp),
        ) {
            item(span = { GridItemSpan(maxLineSpan) }) {
                Column(
                    modifier = Modifier.padding(bottom = 8.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.Bottom,
                    ) {
                        Text(
                            text = stringResource(R.string.levels_header),
                            style = MaterialTheme.typography.headlineSmall,
                            color = palette.ink,
                        )
                        Text(
                            text = "$solvedCount / ${WordBank.levels.size}",
                            style = MaterialTheme.typography.labelMedium,
                            color = palette.mutedInk,
                        )
                    }
                    Text(
                        text = stringResource(R.string.levels_subtitle),
                        style = MaterialTheme.typography.bodyMedium,
                        color = palette.mutedInk,
                    )
                }
            }

            item(span = { GridItemSpan(maxLineSpan) }) {
                val practiceCd = stringResource(R.string.cd_endless_mode)
                Surface(
                    onClick = onStartPractice,
                    shape = RoundedCornerShape(12.dp),
                    color = palette.surface,
                    border = BorderStroke(1.dp, palette.border),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 8.dp)
                        .testTag("practice_word_button")
                        .semantics { contentDescription = practiceCd },
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Text(
                                text = stringResource(R.string.practice_label),
                                style = MaterialTheme.typography.titleMedium,
                                color = palette.ink,
                            )
                            Text(
                                text = "Quick random word · Doesn't affect level streak",
                                style = MaterialTheme.typography.bodyMedium,
                                color = palette.mutedInk,
                            )
                        }
                        Icon(
                            imageVector = Icons.Outlined.Shuffle,
                            contentDescription = null,
                            tint = palette.accent,
                            modifier = Modifier.size(22.dp),
                        )
                    }
                }
            }

            items(WordBank.levels, key = { it.levelNumber }) { level ->
                val progress = progressByLevel[level.levelNumber]
                val status = progress?.parsedStatus()
                val isCurrent = level.levelNumber == activeLevelNumber
                val attempts = progress?.attemptsUsed ?: 0

                val bg = when (status) {
                    PuzzleStatus.WON -> palette.correct
                    PuzzleStatus.LOST -> palette.absent
                    else -> palette.surface
                }
                val fg = when (status) {
                    PuzzleStatus.WON -> palette.onCorrect
                    PuzzleStatus.LOST -> palette.onAbsent
                    else -> palette.ink
                }
                val borderColor = when {
                    isCurrent -> palette.ink
                    status == PuzzleStatus.WON -> palette.correct
                    status == PuzzleStatus.IN_PROGRESS && attempts > 0 -> palette.presentBorder
                    else -> palette.border
                }
                val borderWidth = if (isCurrent) 2.dp else 1.dp

                Surface(
                    onClick = { onSelectLevel(level.levelNumber) },
                    shape = RoundedCornerShape(10.dp),
                    color = bg,
                    border = BorderStroke(borderWidth, borderColor),
                    modifier = Modifier
                        .aspectRatio(1f)
                        .testTag("level_tile_${level.levelNumber}"),
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center,
                        modifier = Modifier.padding(4.dp),
                    ) {
                        Text(
                            text = level.levelNumber.toString(),
                            fontFamily = JetBrainsMonoFontFamily,
                            fontWeight = FontWeight.SemiBold,
                            style = MaterialTheme.typography.titleMedium,
                            color = fg,
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        when {
                            status == PuzzleStatus.WON -> {
                                Text(
                                    text = "$attempts/6",
                                    fontFamily = JetBrainsMonoFontFamily,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = fg.copy(alpha = 0.85f),
                                )
                            }
                            status == PuzzleStatus.IN_PROGRESS && attempts > 0 -> {
                                Box(
                                    modifier = Modifier
                                        .size(6.dp)
                                        .clip(CircleShape)
                                        .background(palette.present),
                                )
                            }
                            status == PuzzleStatus.LOST -> {
                                Text(
                                    text = "X/6",
                                    fontFamily = JetBrainsMonoFontFamily,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = fg.copy(alpha = 0.85f),
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
