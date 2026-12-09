package com.ultima.matchcardultima.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ultima.matchcardultima.model.GameUiState
import com.ultima.matchcardultima.model.ScreenRoute
import com.ultima.matchcardultima.viewmodel.GameViewModel
import com.ultima.matchcardultima.viewmodel.TwoPlayerViewModel
import kotlinx.coroutines.delay

/**
 * Single Activity router. Every screen lives in its own file and is routed
 * from here based on the current ScreenRoute.
 */
@Composable
fun GameScreen(
    viewModel: GameViewModel,
    twoPlayerViewModel: TwoPlayerViewModel
) {
    val state = viewModel.uiState

    when (state.currentScreen) {
        ScreenRoute.HOME -> UltimaHomeScreen(state = state, viewModel = viewModel)
        ScreenRoute.LEVELS -> UltimaLevelsScreen(state = state, viewModel = viewModel)
        ScreenRoute.SHOP -> UltimaShopScreen(state = state, viewModel = viewModel)
        ScreenRoute.GAME -> UltimaBoardScreen(state = state, viewModel = viewModel)
        ScreenRoute.LEADERBOARD -> UltimaLeaderboardScreen(state = state, viewModel = viewModel)
        ScreenRoute.TWO_PLAYER -> TwoPlayerScreen(
            gameViewModel = viewModel,
            tpViewModel = twoPlayerViewModel
        )
    }
}

/**
 * The single player game board. All cards are revealed briefly at level
 * start, the HUD shows moves/timer/streak, pause opens a compact popup with
 * Resume / Restart / Settings / Home, and the home widget is gone from the
 * game screen.
 */
@Composable
private fun UltimaBoardScreen(
    state: GameUiState,
    viewModel: GameViewModel
) {
    val theme = themeForLevel(state.currentLevel)
    var showPauseSettings by remember { mutableStateOf(false) }

    LaunchedEffect(state.achievementToast) {
        if (state.achievementToast != null) {
            delay(2800L)
            viewModel.clearAchievementToast()
        }
    }

    LaunchedEffect(state.streakMessage) {
        if (state.streakMessage != null) {
            delay(2600L)
            viewModel.clearStreakMessage()
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(listOf(theme.bgTop, theme.bgMid, theme.bgBottom))
            )
    ) {
        UltimaSceneBackdrop()

        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .padding(horizontal = 12.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    modifier = Modifier
                        .weight(1f)
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    HudPill(text = "LV ${state.currentLevel}", highlight = true)
                    if (state.moveLimit != null) {
                        HudPill(
                            text = "Moves ${state.moves}/${state.moveLimit}",
                            highlight = state.moves >= (state.moveLimit - 3)
                        )
                    } else {
                        HudPill(text = "Moves ${state.moves}")
                    }
                    if (state.timeLimitSeconds != null) {
                        HudPill(
                            text = "\u23F1 ${state.timeRemainingSeconds}s",
                            highlight = state.timeRemainingSeconds <= 10
                        )
                    }
                    HudPill(text = "\uD83D\uDD25 ${state.streak}", highlight = state.streak > 1)
                    HomeCoinPill(coins = state.coins)
                }
                Spacer(Modifier.width(8.dp))
                TopCircleButton(onClick = { showPauseSettings = false; viewModel.setPaused(true) }) {
                    Text(text = "\u23F8", color = Color.White, fontSize = 13.sp)
                }
            }

            Spacer(Modifier.height(6.dp))

            if (state.isPreview) {
                Text(
                    text = "\uD83D\uDC41\uFE0F Memorize the cards!",
                    color = Color(0xFFFDE68A),
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Center,
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(99.dp))
                        .background(Color(0xFFFCD34D).copy(alpha = 0.12f))
                        .padding(vertical = 6.dp)
                )
            } else {
                state.powerUpMessage?.let { message ->
                    Text(
                        text = message,
                        color = Color.White.copy(alpha = 0.85f),
                        fontSize = 11.sp,
                        textAlign = TextAlign.Center,
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(99.dp))
                            .background(Color.White.copy(alpha = 0.08f))
                            .padding(vertical = 5.dp)
                    )
                }
            }

            state.streakMessage?.let { message ->
                Spacer(Modifier.height(4.dp))
                Text(
                    text = message,
                    color = Color(0xFFFDE68A),
                    fontSize = 11.sp,
                    fontWeight = FontWeight.SemiBold,
                    textAlign = TextAlign.Center,
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(99.dp))
                        .background(Color(0xFFF97316).copy(alpha = 0.16f))
                        .padding(vertical = 5.dp)
                )
            }

            state.achievementToast?.let { toast ->
                Spacer(Modifier.height(4.dp))
                Text(
                    text = "\uD83C\uDFC6 $toast",
                    color = Color.White,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Center,
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(99.dp))
                        .background(Color(0xFF7C3AED).copy(alpha = 0.30f))
                        .padding(vertical = 5.dp)
                )
            }

            CenteredCardGrid(
                cards = state.cards,
                columns = state.columns,
                theme = theme,
                forceReveal = state.isPreview || state.isPeeking,
                enabled = !state.isPaused &&
                    !state.isPreview &&
                    !state.isCheckingMatch &&
                    !state.isLevelComplete &&
                    !state.isLevelFailed,
                onCardClick = { viewModel.onCardClicked(it) },
                modifier = Modifier
                    .weight(1f)
                    .padding(vertical = 6.dp)
            )

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 12.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp, Alignment.CenterHorizontally)
            ) {
                val powerUpsEnabled = !state.isPaused &&
                    !state.isPreview &&
                    !state.isCheckingMatch &&
                    !state.isLevelComplete &&
                    !state.isLevelFailed

                BottomPowerSlot(
                    emoji = "\uD83D\uDC41\uFE0F",
                    count = state.peekCount,
                    active = state.isPeeking,
                    enabled = powerUpsEnabled && state.peekCount > 0,
                    onClick = { viewModel.usePeekPowerUp() }
                )
                BottomPowerSlot(
                    emoji = "\uD83D\uDCA1",
                    count = state.hintCount,
                    active = state.cards.any { it.isHinted },
                    enabled = powerUpsEnabled && state.hintCount > 0,
                    onClick = { viewModel.useHintPowerUp() }
                )
                BottomPowerSlot(
                    emoji = "\uD83D\uDEE1\uFE0F",
                    count = state.shieldCount,
                    active = state.hasShield,
                    enabled = powerUpsEnabled && state.shieldCount > 0,
                    onClick = { viewModel.useShieldPowerUp() }
                )
            }
        }

        if (state.isPaused) {
            PausePopup(
                onResume = {
                    showPauseSettings = false
                    viewModel.setPaused(false)
                },
                onRestart = {
                    showPauseSettings = false
                    viewModel.restartLevel()
                },
                onSettings = { showPauseSettings = !showPauseSettings },
                onHome = {
                    showPauseSettings = false
                    viewModel.setPaused(false)
                    viewModel.openHome()
                },
                showSettings = showPauseSettings,
                settingsContent = {
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        SettingsToggleRow(
                            emoji = "\uD83D\uDD0A",
                            title = "Sound Effects",
                            subtitle = "Flips, matches and rewards",
                            checked = state.soundAndHapticsEnabled,
                            onCheckedChange = { viewModel.setSoundEffectsEnabled(it) }
                        )
                        SettingsToggleRow(
                            emoji = "\uD83C\uDFB5",
                            title = "Music",
                            subtitle = "Background soundtrack",
                            checked = state.musicEnabled,
                            onCheckedChange = { viewModel.setMusicEnabled(it) }
                        )
                        VolumeSliderCard(
                            label = "\uD83D\uDD0A Effects Volume",
                            volume = state.sfxVolume,
                            onVolumeChange = { viewModel.setSfxVolume(it) }
                        )
                        VolumeSliderCard(
                            label = "\uD83C\uDFB5 Music Volume",
                            volume = state.musicVolume,
                            onVolumeChange = { viewModel.setMusicVolume(it) }
                        )
                    }
                }
            )
        }

        if (state.isLevelComplete) {
            LevelCompleteOverlay(state = state, viewModel = viewModel)
        }

        if (state.isLevelFailed) {
            LevelFailedOverlay(state = state, viewModel = viewModel)
        }
    }
}

@Composable
private fun LevelCompleteOverlay(
    state: GameUiState,
    viewModel: GameViewModel
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.6f)),
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier
                .widthIn(max = 320.dp)
                .fillMaxWidth(0.86f)
                .clip(RoundedCornerShape(26.dp))
                .background(
                    Brush.verticalGradient(
                        listOf(Color(0xFF312E81).copy(alpha = 0.97f), Color(0xFF111033).copy(alpha = 0.97f))
                    )
                )
                .border(1.dp, Color(0xFFFCD34D).copy(alpha = 0.30f), RoundedCornerShape(26.dp))
                .padding(horizontal = 22.dp, vertical = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text(text = "\uD83C\uDFC6", fontSize = 38.sp)
            Text(
                text = "Level ${state.currentLevel} Complete!",
                color = Color.White,
                fontSize = 19.sp,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center
            )
            Text(
                text = "\u2605".repeat(state.lastEarnedStars),
                color = Color(0xFFFCD34D),
                fontSize = 26.sp
            )
            Text(
                text = "+${state.lastEarnedCoins} \uD83E\uDE99 earned",
                color = Color(0xFFFDE68A),
                fontSize = 13.sp,
                fontWeight = FontWeight.SemiBold
            )
            if (state.streak > 1) {
                Text(
                    text = "\uD83D\uDD25 ${state.streak} level win streak!",
                    color = Color(0xFFFB923C),
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold
                )
            }
            if (state.isAllLevelsComplete) {
                Text(
                    text = "You conquered all 100 levels. You are the Ultima Master!",
                    color = Color.White.copy(alpha = 0.85f),
                    fontSize = 12.sp,
                    textAlign = TextAlign.Center
                )
                Spacer(Modifier.height(6.dp))
                OverlayActionButton(label = "\uD83C\uDFE0 Home", primary = true, onClick = { viewModel.openHome() })
            } else {
                Spacer(Modifier.height(6.dp))
                OverlayActionButton(
                    label = "Next Level \u25B6",
                    primary = true,
                    onClick = { viewModel.nextLevel() }
                )
                OverlayActionButton(
                    label = "\uD83C\uDFE0 Home",
                    primary = false,
                    onClick = { viewModel.openHome() }
                )
            }
        }
    }
}

@Composable
private fun LevelFailedOverlay(
    state: GameUiState,
    viewModel: GameViewModel
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.6f)),
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier
                .widthIn(max = 320.dp)
                .fillMaxWidth(0.86f)
                .clip(RoundedCornerShape(26.dp))
                .background(
                    Brush.verticalGradient(
                        listOf(Color(0xFF7F1D1D).copy(alpha = 0.96f), Color(0xFF1F0A0A).copy(alpha = 0.97f))
                    )
                )
                .border(1.dp, Color(0xFFF87171).copy(alpha = 0.30f), RoundedCornerShape(26.dp))
                .padding(horizontal = 22.dp, vertical = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text(text = "\uD83D\uDCA5", fontSize = 38.sp)
            Text(
                text = "Level ${state.currentLevel} Failed",
                color = Color.White,
                fontSize = 19.sp,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center
            )
            Text(
                text = state.failReason ?: "Better luck next time!",
                color = Color.White.copy(alpha = 0.80f),
                fontSize = 13.sp,
                textAlign = TextAlign.Center
            )
            if (state.streak == 0 && state.bestStreak > 0) {
                Text(
                    text = "Your streak reset. Best: ${state.bestStreak}",
                    color = Color(0xFFFCA5A5),
                    fontSize = 11.sp
                )
            }
            Spacer(Modifier.height(6.dp))
            OverlayActionButton(
                label = "\uD83D\uDD04 Retry",
                primary = true,
                onClick = { viewModel.restartLevel() }
            )
            OverlayActionButton(
                label = "\uD83C\uDFE0 Home",
                primary = false,
                onClick = { viewModel.openHome() }
            )
        }
    }
}

@Composable
private fun OverlayActionButton(
    label: String,
    primary: Boolean,
    onClick: () -> Unit
) {
    val bg = if (primary) {
        Brush.horizontalGradient(listOf(Color(0xFF10B981), Color(0xFF059669)))
    } else {
        Brush.horizontalGradient(listOf(Color.White.copy(alpha = 0.10f), Color.White.copy(alpha = 0.06f)))
    }
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .border(
                width = 1.dp,
                color = if (primary) Color(0xFF6EE7B7).copy(alpha = 0.35f) else Color.White.copy(alpha = 0.12f),
                shape = RoundedCornerShape(14.dp)
            )
            .clip(RoundedCornerShape(14.dp))
            .background(bg)
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = onClick
            )
            .padding(vertical = 12.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = label,
            color = Color.White,
            fontSize = 14.sp,
            fontWeight = FontWeight.SemiBold,
            textAlign = TextAlign.Center
        )
    }
}
