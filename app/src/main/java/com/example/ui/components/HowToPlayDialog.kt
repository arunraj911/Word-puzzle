package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.game.LetterState
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.LocalWordGridColors

@Composable
fun HowToPlayDialog(
    onDismiss: () -> Unit,
) {
    val palette = LocalWordGridColors.current

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = palette.surface,
        titleContentColor = palette.ink,
        textContentColor = palette.mutedInk,
        modifier = Modifier.testTag("how_to_play_dialog"),
        title = {
            Text(
                text = stringResource(R.string.how_to_play_title),
                style = MaterialTheme.typography.headlineSmall,
                color = palette.ink,
            )
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                Text(
                    text = stringResource(R.string.how_to_play_intro),
                    style = MaterialTheme.typography.bodyMedium,
                    color = palette.ink.copy(alpha = 0.85f),
                )

                HorizontalDivider(color = palette.border.copy(alpha = 0.7f))

                ExampleRow(
                    word = "PLANT",
                    highlightIndex = 0,
                    highlightState = LetterState.CORRECT,
                    caption = stringResource(R.string.how_to_play_correct_desc),
                )
                ExampleRow(
                    word = "CLOUD",
                    highlightIndex = 2,
                    highlightState = LetterState.PRESENT,
                    caption = stringResource(R.string.how_to_play_present_desc),
                )
                ExampleRow(
                    word = "BRISK",
                    highlightIndex = 4,
                    highlightState = LetterState.ABSENT,
                    caption = stringResource(R.string.how_to_play_absent_desc),
                )

                HorizontalDivider(color = palette.border.copy(alpha = 0.7f))

                Text(
                    text = stringResource(R.string.how_to_play_tip),
                    style = MaterialTheme.typography.bodyMedium,
                    color = palette.mutedInk,
                )
            }
        },
        confirmButton = {
            Button(
                onClick = onDismiss,
                shape = RoundedCornerShape(10.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = palette.ink,
                    contentColor = palette.background,
                ),
                modifier = Modifier.testTag("how_to_play_close_button"),
            ) {
                Text(
                    text = stringResource(R.string.action_got_it),
                    style = MaterialTheme.typography.labelLarge,
                )
            }
        },
    )
}

@Composable
private fun ExampleRow(
    word: String,
    highlightIndex: Int,
    highlightState: LetterState,
    caption: String,
) {
    val palette = LocalWordGridColors.current

    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Row(horizontalArrangement = Arrangement.spacedBy(5.dp)) {
            word.forEachIndexed { idx, ch ->
                val state = if (idx == highlightIndex) highlightState else LetterState.UNUSED
                val bg = when (state) {
                    LetterState.CORRECT -> palette.correct
                    LetterState.PRESENT -> palette.present
                    LetterState.ABSENT -> palette.absent
                    LetterState.UNUSED -> palette.surface
                }
                val fg = when (state) {
                    LetterState.CORRECT -> palette.onCorrect
                    LetterState.PRESENT -> palette.onPresent
                    LetterState.ABSENT -> palette.onAbsent
                    LetterState.UNUSED -> palette.ink
                }
                val border = when (state) {
                    LetterState.CORRECT -> palette.correct
                    LetterState.PRESENT -> palette.presentBorder
                    LetterState.ABSENT -> palette.absent
                    LetterState.UNUSED -> palette.border
                }

                Surface(
                    shape = RoundedCornerShape(6.dp),
                    color = bg,
                    border = BorderStroke(if (state == LetterState.PRESENT) 1.5.dp else 1.dp, border),
                    modifier = Modifier.size(34.dp),
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Text(
                            text = ch.toString(),
                            color = fg,
                            fontFamily = JetBrainsMonoFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 15.sp,
                        )
                        if (state == LetterState.PRESENT) {
                            Box(
                                modifier = Modifier
                                    .align(Alignment.BottomCenter)
                                    .offset(y = (-3).dp)
                                    .size(4.dp)
                                    .clip(CircleShape)
                                    .background(fg.copy(alpha = 0.85f)),
                            )
                        }
                    }
                }
            }
        }
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            Text(
                text = word[highlightIndex].toString(),
                fontFamily = JetBrainsMonoFontFamily,
                fontWeight = FontWeight.Bold,
                style = MaterialTheme.typography.labelMedium,
                color = palette.ink,
            )
            Text(
                text = "— $caption",
                style = MaterialTheme.typography.bodyMedium,
                color = palette.mutedInk,
            )
        }
    }
}
