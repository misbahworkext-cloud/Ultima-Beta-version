package com.ultima.matchcardultima.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ultima.matchcardultima.model.TwoPlayerUiState
import com.ultima.matchcardultima.viewmodel.TwoPlayerViewModel

private val TacticalAColor = Color(0xFF38BDF8)
private val TacticalBColor = Color(0xFFF472B6)

/**
 * Tactical 50: two adaptive boards side by side (or stacked on narrow
 * screens) with each player's moves, points and the shared pause button in
 * the center strip between the boards.
 */
@Composable
internal fun TacticalFiftyScreen(
    state: TwoPlayerUiState,
    tpViewModel: TwoPlayerViewModel
) {
    val boardA = state.boardA ?: return
    val boardB = state.boardB ?: return

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    listOf(Color(0xFF312E81), Color(0xFF1E1B4B), Color(0xFF0B1020))
                )
            )
    ) {
        UltimaSceneBackdrop()

        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .padding(horizontal = 10.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                HudPill(text = "\uD83C\uDFAF Tactical 50", highlight = true)
                Spacer(Modifier.width(6.dp))
                HudPill(text = "Level ${boardA.level}")
                Spacer(Modifier.width(6.dp))
                HudPill(text = "50 moves each")
            }

            state.message?.let { message ->
                Text(
                    text = message,
                    color = Color(0xFFFDE68A),
                    fontSize = 11.sp,
                    fontWeight = FontWeight.SemiBold,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth()
                )
            }

            AdaptiveDuelBoards(
                boardA = boardA,
                boardB = boardB,
                centerContent = {
                    TacticalCenterPanel(
                        state = state,
                        onPause = { tpViewModel.pauseRound() }
                    )
                },
                onCardClickA = { cardId ->
                    if (!state.isPaused && !boardA.isChecking) {
                        tpViewModel.onTacticalCardClicked(1, cardId)
                    }
                },
                onCardClickB = { cardId ->
                    if (!state.isPaused && !boardB.isChecking) {
                        tpViewModel.onTacticalCardClicked(2, cardId)
                    }
                },
                modifier = Modifier.weight(1f)
            )
        }

        if (state.isPaused) {
            PausePopup(
                onResume = { tpViewModel.resumeRound() },
                onRestart = { tpViewModel.startRound() },
                onSettings = { tpViewModel.toggleSettings() },
                onHome = { tpViewModel.backToHub() },
                showSettings = state.showSettings,
                settingsContent = {
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        SettingsToggleRow(
                            emoji = "\uD83D\uDD0A",
                            title = "Sound Effects",
                            subtitle = "Flips, matches and rewards",
                            checked = state.soundAndHapticsEnabled,
                            onCheckedChange = { tpViewModel.setSoundEffectsEnabled(it) }
                        )
                        SettingsToggleRow(
                            emoji = "\uD83C\uDFB5",
                            title = "Music",
                            subtitle = "Background soundtrack",
                            checked = state.musicEnabled,
                            onCheckedChange = { tpViewModel.setMusicEnabled(it) }
                        )
                        VolumeSliderCard(
                            label = "\uD83D\uDD0A Effects Volume",
                            volume = state.sfxVolume,
                            onVolumeChange = { tpViewModel.setSfxVolume(it) }
                        )
                        VolumeSliderCard(
                            label = "\uD83C\uDFB5 Music Volume",
                            volume = state.musicVolume,
                            onVolumeChange = { tpViewModel.setMusicVolume(it) }
                        )
                    }
                }
            )
        }
    }
}

@Composable
private fun TacticalCenterPanel(
    state: TwoPlayerUiState,
    onPause: () -> Unit
) {
    val boardA = state.boardA
    val boardB = state.boardB

    BoxWithConstraints(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        if (maxHeight < 96.dp) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                TacticalPlayerMini(
                    label = "A",
                    points = state.roundPointsA,
                    movesLeft = boardA?.movesLeft ?: 0,
                    finished = boardA?.finished ?: false,
                    accent = TacticalAColor
                )
                TacticalPauseButton(onPause = onPause)
                TacticalPlayerMini(
                    label = "B",
                    points = state.roundPointsB,
                    movesLeft = boardB?.movesLeft ?: 0,
                    finished = boardB?.finished ?: false,
                    accent = TacticalBColor
                )
            }
        } else {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                TacticalPlayerMini(
                    label = "A",
                    points = state.roundPointsA,
                    movesLeft = boardA?.movesLeft ?: 0,
                    finished = boardA?.finished ?: false,
                    accent = TacticalAColor
                )
                TacticalPauseButton(onPause = onPause)
                TacticalPlayerMini(
                    label = "B",
                    points = state.roundPointsB,
                    movesLeft = boardB?.movesLeft ?: 0,
                    finished = boardB?.finished ?: false,
                    accent = TacticalBColor
                )
            }
        }
    }
}

@Composable
private fun TacticalPlayerMini(
    label: String,
    points: Int,
    movesLeft: Int,
    finished: Boolean,
    accent: Color
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(1.dp)
    ) {
        Text(
            text = label,
            color = accent,
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold
        )
        Text(
            text = "$points pts",
            color = Color.White,
            fontSize = 13.sp,
            fontWeight = FontWeight.Bold
        )
        Text(
            text = if (finished) "DONE \u2713" else "$movesLeft moves",
            color = if (finished) Color(0xFF6EE7B7) else Color.White.copy(alpha = 0.55f),
            fontSize = 9.sp,
            fontWeight = if (finished) FontWeight.Bold else FontWeight.Normal
        )
    }
}

@Composable
private fun TacticalPauseButton(onPause: () -> Unit) {
    Box(
        modifier = Modifier
            .size(34.dp)
            .clip(CircleShape)
            .background(Color.White.copy(alpha = 0.12f))
            .border(1.dp, Color.White.copy(alpha = 0.18f), CircleShape)
            .clickable(onClick = onPause),
        contentAlignment = Alignment.Center
    ) {
        Text(text = "\u23F8", color = Color.White, fontSize = 12.sp)
    }
}
