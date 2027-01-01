package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.LockOpen
import androidx.compose.material.icons.outlined.PhoneAndroid
import androidx.compose.material.icons.outlined.RestartAlt
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.ui.StatsUiState
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.LocalWordGridColors

@Composable
fun StatsScreen(
    stats: StatsUiState,
    showResetDialog: Boolean,
    onRequestReset: () -> Unit,
    onDismissReset: () -> Unit,
    onConfirmReset: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val palette = LocalWordGridColors.current
    val maxDist = (stats.distribution.maxOrNull() ?: 1).coerceAtLeast(1)

    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter,
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 520.dp)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(20.dp),
        ) {
            Text(
                text = stringResource(R.string.tab_stats),
                style = MaterialTheme.typography.headlineSmall,
                color = palette.ink,
            )

            // Minimal typographic KPI band
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = palette.surface,
                border = BorderStroke(1.dp, palette.border),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 18.dp, horizontal = 8.dp),
                    horizontalArrangement = Arrangement.SpaceEvenly,
                ) {
                    StatCell(stats.solvedCount.toString(), stringResource(R.string.stats_solved))
                    StatCell("${stats.winRatePercent}", stringResource(R.string.stats_win_rate))
                    StatCell(stats.currentStreak.toString(), stringResource(R.string.stats_streak))
                    StatCell(stats.bestStreak.toString(), stringResource(R.string.stats_best))
                }
            }

            // Pure Compose guess distribution chart
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = stringResource(R.string.stats_distribution),
                    style = MaterialTheme.typography.titleMedium,
                    color = palette.ink,
                )

                if (stats.solvedCount == 0) {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = palette.surfaceVariant,
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Text(
                            text = stringResource(R.string.stats_empty_hint),
                            style = MaterialTheme.typography.bodyMedium,
                            color = palette.mutedInk,
                            modifier = Modifier.padding(16.dp),
                        )
                    }
                } else {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        stats.distribution.forEachIndexed { index, count ->
                            val fraction = (count.toFloat() / maxDist.toFloat()).coerceIn(0f, 1f)
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                            ) {
                                Text(
                                    text = "${index + 1}",
                                    fontFamily = JetBrainsMonoFontFamily,
                                    fontWeight = FontWeight.SemiBold,
                                    color = palette.ink,
                                    style = MaterialTheme.typography.labelMedium,
                                    modifier = Modifier.width(14.dp),
                                )
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(26.dp)
                                        .clip(RoundedCornerShape(6.dp))
                                        .background(palette.surfaceVariant),
                                ) {
                                    if (count > 0) {
                                        Box(
                                            modifier = Modifier
                                                .fillMaxWidth(fraction.coerceAtLeast(0.12f))
                                                .height(26.dp)
                                                .clip(RoundedCornerShape(6.dp))
                                                .background(palette.correct)
                                                .padding(end = 8.dp),
                                            contentAlignment = Alignment.CenterEnd,
                                        ) {
                                            Text(
                                                text = count.toString(),
                                                fontFamily = JetBrainsMonoFontFamily,
                                                fontWeight = FontWeight.Bold,
                                                color = palette.onCorrect,
                                                style = MaterialTheme.typography.labelSmall,
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            HorizontalDivider(color = palette.border)

            // Calm local-storage assurance notes
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Icon(
                        imageVector = Icons.Outlined.PhoneAndroid,
                        contentDescription = null,
                        tint = palette.mutedInk,
                        modifier = Modifier.size(18.dp),
                    )
                    Text(
                        text = stringResource(R.string.msg_local_only),
                        style = MaterialTheme.typography.bodyMedium,
                        color = palette.mutedInk,
                    )
                }
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Icon(
                        imageVector = Icons.Outlined.LockOpen,
                        contentDescription = null,
                        tint = palette.mutedInk,
                        modifier = Modifier.size(18.dp),
                    )
                    Text(
                        text = stringResource(R.string.msg_no_login),
                        style = MaterialTheme.typography.bodyMedium,
                        color = palette.mutedInk,
                    )
                }
            }

            Spacer(modifier = Modifier.height(4.dp))

            OutlinedButton(
                onClick = onRequestReset,
                shape = RoundedCornerShape(12.dp),
                border = BorderStroke(1.dp, palette.border),
                colors = ButtonDefaults.outlinedButtonColors(contentColor = palette.mutedInk),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("reset_progress_button"),
            ) {
                Icon(
                    imageVector = Icons.Outlined.RestartAlt,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp),
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = stringResource(R.string.action_reset_progress),
                    style = MaterialTheme.typography.labelLarge,
                )
            }
        }
    }

    if (showResetDialog) {
        AlertDialog(
            onDismissRequest = onDismissReset,
            containerColor = palette.surface,
            titleContentColor = palette.ink,
            textContentColor = palette.mutedInk,
            title = {
                Text(
                    text = stringResource(R.string.reset_title),
                    style = MaterialTheme.typography.titleLarge,
                )
            },
            text = {
                Text(
                    text = stringResource(R.string.reset_message),
                    style = MaterialTheme.typography.bodyLarge,
                )
            },
            confirmButton = {
                TextButton(
                    onClick = onConfirmReset,
                    modifier = Modifier.testTag("confirm_reset_button"),
                ) {
                    Text(
                        text = stringResource(R.string.action_reset),
                        color = palette.ink,
                        fontWeight = FontWeight.SemiBold,
                    )
                }
            },
            dismissButton = {
                TextButton(
                    onClick = onDismissReset,
                    modifier = Modifier.testTag("cancel_reset_button"),
                ) {
                    Text(
                        text = stringResource(R.string.action_cancel),
                        color = palette.mutedInk,
                    )
                }
            },
        )
    }
}

@Composable
private fun StatCell(value: String, label: String) {
    val palette = LocalWordGridColors.current
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(2.dp),
    ) {
        Text(
            text = value,
            fontFamily = JetBrainsMonoFontFamily,
            fontWeight = FontWeight.Bold,
            style = MaterialTheme.typography.headlineSmall,
            color = palette.ink,
            textAlign = TextAlign.Center,
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = palette.mutedInk,
            textAlign = TextAlign.Center,
        )
    }
}
