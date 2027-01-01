package com.example.ui

import androidx.activity.compose.BackHandler
import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.GridView
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.outlined.BarChart
import androidx.compose.material.icons.outlined.GridView
import androidx.compose.material.icons.outlined.PlayArrow
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.VerticalDivider
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.R
import com.example.data.PuzzleStatus
import com.example.ui.components.HowToPlayDialog
import com.example.ui.components.WordGridTopBar
import com.example.ui.screens.LevelsScreen
import com.example.ui.screens.PlayScreen
import com.example.ui.screens.StatsScreen
import com.example.ui.theme.LocalWordGridColors
import com.example.ui.theme.WordGridTheme

@Composable
fun WordGridApp(viewModel: WordGridViewModel) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    var showHowToPlay by rememberSaveable { mutableStateOf(false) }

    if (uiState.activeTab != AppTab.PLAY) {
        BackHandler {
            viewModel.selectTab(AppTab.PLAY)
        }
    }

    WordGridTheme(themeMode = uiState.themeMode) {
        val palette = LocalWordGridColors.current
        val subtitle = when (uiState.activeTab) {
            AppTab.PLAY -> {
                if (uiState.activePuzzle.isPracticeMode) {
                    stringResource(R.string.practice_label)
                } else {
                    "#${uiState.activePuzzle.level.levelNumber}"
                }
            }
            AppTab.LEVELS -> ""
            AppTab.STATS -> ""
        }

        BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
            val useSideRail = maxWidth >= 680.dp

            Scaffold(
                modifier = Modifier.fillMaxSize(),
                containerColor = palette.background,
                contentWindowInsets = WindowInsets.safeDrawing,
                bottomBar = {
                    if (!useSideRail) {
                        Column {
                            HorizontalDivider(color = palette.border.copy(alpha = 0.7f))
                            NavigationBar(
                                containerColor = palette.background,
                                tonalElevation = 0.dp,
                            ) {
                                AppTab.entries.forEach { tab ->
                                    val selected = uiState.activeTab == tab
                                    NavigationBarItem(
                                        selected = selected,
                                        onClick = { viewModel.selectTab(tab) },
                                        icon = { TabIcon(tab, selected) },
                                        label = {
                                            Text(
                                                text = tabLabel(tab),
                                                style = MaterialTheme.typography.labelSmall,
                                            )
                                        },
                                        colors = NavigationBarItemDefaults.colors(
                                            selectedIconColor = palette.ink,
                                            selectedTextColor = palette.ink,
                                            indicatorColor = palette.surfaceVariant,
                                            unselectedIconColor = palette.mutedInk,
                                            unselectedTextColor = palette.mutedInk,
                                        ),
                                        modifier = Modifier.testTag("nav_tab_${tab.name.lowercase()}"),
                                    )
                                }
                            }
                        }
                    }
                },
            ) { innerPadding ->
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding),
                ) {
                    if (useSideRail) {
                        NavigationRail(
                            containerColor = palette.background,
                            modifier = Modifier
                                .fillMaxHeight()
                                .windowInsetsPadding(WindowInsets(0, 0, 0, 0)),
                        ) {
                            AppTab.entries.forEach { tab ->
                                val selected = uiState.activeTab == tab
                                NavigationRailItem(
                                    selected = selected,
                                    onClick = { viewModel.selectTab(tab) },
                                    icon = { TabIcon(tab, selected) },
                                    label = {
                                        Text(
                                            text = tabLabel(tab),
                                            style = MaterialTheme.typography.labelSmall,
                                        )
                                    },
                                    colors = NavigationRailItemDefaults.colors(
                                        selectedIconColor = palette.ink,
                                        selectedTextColor = palette.ink,
                                        indicatorColor = palette.surfaceVariant,
                                        unselectedIconColor = palette.mutedInk,
                                        unselectedTextColor = palette.mutedInk,
                                    ),
                                    modifier = Modifier.testTag("rail_tab_${tab.name.lowercase()}"),
                                )
                            }
                        }
                        VerticalDivider(color = palette.border.copy(alpha = 0.7f))
                    }

                    Column(modifier = Modifier.weight(1f).fillMaxHeight()) {
                        WordGridTopBar(
                            themeMode = uiState.themeMode,
                            subtitle = subtitle,
                            showHintButton = uiState.activeTab == AppTab.PLAY &&
                                uiState.activePuzzle.status == PuzzleStatus.IN_PROGRESS,
                            hintFullyUsed = uiState.activePuzzle.hintStep >= 2,
                            onCycleTheme = viewModel::cycleTheme,
                            onHintClick = viewModel::revealHint,
                            onHowToPlayClick = { showHowToPlay = true },
                            modifier = Modifier.fillMaxWidth(),
                        )
                        HorizontalDivider(color = palette.border.copy(alpha = 0.55f))

                        Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
                            Crossfade(
                                targetState = uiState.activeTab,
                                animationSpec = tween(160),
                                label = "tabCrossfade",
                            ) { tab ->
                                when (tab) {
                                    AppTab.PLAY -> PlayScreen(
                                        puzzle = uiState.activePuzzle,
                                        onKeyPressed = viewModel::onKeyPressed,
                                        onEnterPressed = viewModel::onEnterPressed,
                                        onDeletePressed = viewModel::onDeletePressed,
                                        onNextLevel = viewModel::playNextLevel,
                                        onReplayLevel = viewModel::replayCurrentLevel,
                                    )
                                    AppTab.LEVELS -> LevelsScreen(
                                        activeLevelNumber = if (uiState.activePuzzle.isPracticeMode) {
                                            -1
                                        } else {
                                            uiState.activePuzzle.level.levelNumber
                                        },
                                        progressByLevel = uiState.progressByLevel,
                                        onSelectLevel = viewModel::selectLevel,
                                        onStartPractice = viewModel::startPracticeWord,
                                    )
                                    AppTab.STATS -> StatsScreen(
                                        stats = uiState.stats,
                                        showResetDialog = uiState.showResetDialog,
                                        onRequestReset = { viewModel.setResetDialogVisible(true) },
                                        onDismissReset = { viewModel.setResetDialogVisible(false) },
                                        onConfirmReset = viewModel::resetAllProgress,
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        if (showHowToPlay) {
            HowToPlayDialog(onDismiss = { showHowToPlay = false })
        }
    }
}

@Composable
private fun TabIcon(tab: AppTab, selected: Boolean) {
    val icon = when (tab) {
        AppTab.PLAY -> if (selected) Icons.Filled.PlayArrow else Icons.Outlined.PlayArrow
        AppTab.LEVELS -> if (selected) Icons.Filled.GridView else Icons.Outlined.GridView
        AppTab.STATS -> if (selected) Icons.Filled.BarChart else Icons.Outlined.BarChart
    }
    Icon(imageVector = icon, contentDescription = null)
}

@Composable
private fun tabLabel(tab: AppTab): String = when (tab) {
    AppTab.PLAY -> stringResource(R.string.tab_play)
    AppTab.LEVELS -> stringResource(R.string.tab_levels)
    AppTab.STATS -> stringResource(R.string.tab_stats)
}
