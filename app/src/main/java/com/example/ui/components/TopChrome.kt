package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.HelpOutline
import androidx.compose.material.icons.outlined.Lightbulb
import androidx.compose.material.icons.outlined.Palette
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.ui.theme.LocalWordGridColors
import com.example.ui.theme.WordGridThemeMode

@Composable
fun WordGridTopBar(
    themeMode: WordGridThemeMode,
    subtitle: String,
    showHintButton: Boolean,
    hintFullyUsed: Boolean,
    onCycleTheme: () -> Unit,
    onHintClick: () -> Unit,
    onHowToPlayClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val palette = LocalWordGridColors.current
    val haptics = LocalHapticFeedback.current
    val themeCd = stringResource(R.string.cd_cycle_theme, themeMode.displayName)

    Row(
        modifier = modifier
            .padding(horizontal = 16.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Row(
            verticalAlignment = Alignment.Bottom,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Text(
                text = stringResource(R.string.app_name),
                style = MaterialTheme.typography.titleLarge,
                color = palette.ink,
                fontWeight = FontWeight.SemiBold,
            )
            if (subtitle.isNotBlank()) {
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.labelMedium,
                    color = palette.mutedInk,
                    modifier = Modifier.padding(bottom = 3.dp),
                )
            }
        }

        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(2.dp),
        ) {
            IconButton(
                onClick = {
                    haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    onHowToPlayClick()
                },
                modifier = Modifier.testTag("how_to_play_button"),
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Outlined.HelpOutline,
                    contentDescription = stringResource(R.string.cd_how_to_play),
                    tint = palette.ink,
                    modifier = Modifier.size(22.dp),
                )
            }

            if (showHintButton) {
                IconButton(
                    onClick = {
                        haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        onHintClick()
                    },
                    enabled = !hintFullyUsed,
                    modifier = Modifier.testTag("hint_button"),
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Lightbulb,
                        contentDescription = stringResource(R.string.cd_hint),
                        tint = if (hintFullyUsed) palette.mutedInk.copy(alpha = 0.4f) else palette.ink,
                        modifier = Modifier.size(22.dp),
                    )
                }
            }

            // One-click theme switcher pill with 48.dp minimum touch target height
            Surface(
                onClick = {
                    haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    onCycleTheme()
                },
                shape = RoundedCornerShape(50),
                color = palette.surface,
                border = BorderStroke(1.dp, palette.border),
                modifier = Modifier
                    .heightIn(min = 48.dp)
                    .testTag("theme_cycle_button")
                    .semantics { contentDescription = themeCd },
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Box(
                        modifier = Modifier
                            .size(12.dp)
                            .clip(CircleShape)
                            .background(palette.swatchDot)
                            .border(1.dp, palette.ink.copy(alpha = 0.25f), CircleShape),
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = themeMode.displayName,
                        style = MaterialTheme.typography.labelMedium,
                        color = palette.ink,
                        fontWeight = FontWeight.Medium,
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Icon(
                        imageVector = Icons.Outlined.Palette,
                        contentDescription = null,
                        tint = palette.mutedInk,
                        modifier = Modifier.size(14.dp),
                    )
                }
            }
        }
    }
}
