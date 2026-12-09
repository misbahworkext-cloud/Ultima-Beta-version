package com.ultima.matchcardultima.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.ultima.matchcardultima.model.TwoPlayerMode
import com.ultima.matchcardultima.model.TwoPlayerPhase
import com.ultima.matchcardultima.model.TwoPlayerUiState
import com.ultima.matchcardultima.viewmodel.GameViewModel
import com.ultima.matchcardultima.viewmodel.TwoPlayerViewModel

private val PlayerAColor = Color(0xFF38BDF8)
private val PlayerBColor = Color(0xFFF472B6)

/**
 * Dedicated Two Player page. Phases: HUB (mode selection + persistent
 * player points), START_OVERLAY, PLAYING (single shared board modes or the
 * Tactical 50 duel boards) and ROUND_OVER.
 */
@Composable
fun TwoPlayerScreen(gameViewModel: GameViewModel) {
    val tpViewModel: TwoPlayerViewModel = viewModel()
    val state = tpViewModel.uiState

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

        when (state.phase) {
            TwoPlayerPhase.HUB ->
                TwoPlayerHub(
                    state = state,
                    tpViewModel = tpViewModel,
                    onBack = { gameViewModel.openHome() }
                )

            TwoPlayerPhase.START_OVERLAY ->
                TwoPlayerStartOverlay(
                    state = state,
                    tpViewModel = tpViewModel,
                    onBack = { tpViewModel.backToHub() }
                )

            TwoPlayerPhase.PLAYING ->
                if (state.mode == TwoPlayerMode.TACTICAL_FIFTY) {
                    TacticalFiftyScreen(state = state, tpViewModel = tpViewModel)
                } else {
                    TwoPlayerDuelScreen(state = state, tpViewModel = tpViewModel)
                }

            TwoPlayerPhase.ROUND_OVER ->
                TwoPlayerRoundOver(
                    state = state,
                    tpViewModel = tpViewModel
                )
        }
    }
}

@Composable
private fun TwoPlayerHub(
    state: TwoPlayerUiState,
    tpViewModel: TwoPlayerViewModel,
    onBack: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            TopCircleButton(onClick = onBack) {
                Text(text = "\u2190", color = Color.White, fontSize = 16.sp, fontWeight = FontWeight.Bold)
            }
            Spacer(Modifier.width(10.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "Two Player",
                    color = Color.White,
                    fontSize = 22.sp,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "Pass & play on one device",
                    color = Color.White.copy(alpha = 0.55f),
                    fontSize = 11.sp
                )
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            PlayerPointCard(
                label = "Player A",
                points = state.pointsA,
                accent = PlayerAColor,
                modifier = Modifier.weight(1f)
            )
            PlayerPointCard(
                label = "Player B",
                points = state.pointsB,
                accent = PlayerBColor,
                modifier = Modifier.weight(1f)
            )
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(14.dp))
                .background(Color.White.copy(alpha = 0.05f))
                .padding(horizontal = 12.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Winner of every round earns 1 point",
                color = Color.White.copy(alpha = 0.6f),
                fontSize = 11.sp,
                modifier = Modifier.weight(1f)
            )
            Text(
                text = "Reset Players",
                color = Color(0xFFF87171),
                fontSize = 12.sp,
                fontWeight = FontWeight.SemiBold,
                modifier = Modifier
                    .clip(RoundedCornerShape(10.dp))
                    .clickable { tpViewModel.resetPlayers() }
                    .padding(horizontal = 8.dp, vertical = 4.dp)
            )
        }

        state.message?.let { message ->
            Text(
                text = message,
                color = Color(0xFFFDE68A),
                fontSize = 12.sp,
                fontWeight = FontWeight.SemiBold
            )
        }

        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            TwoPlayerMode.values().forEach { mode ->
                TwoPlayerModeCard(
                    mode = mode,
                    onClick = { tpViewModel.selectMode(mode) }
                )
            }
        }
    }
}

@Composable
private fun PlayerPointCard(
    label: String,
    points: Int,
    accent: Color,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(18.dp))
            .background(Color.White.copy(alpha = 0.07f))
            .border(1.dp, accent.copy(alpha = 0.35f), RoundedCornerShape(18.dp))
            .padding(horizontal = 14.dp, vertical = 10.dp)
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
            fontSize = 19.sp,
            fontWeight = FontWeight.Bold
        )
    }
}

@Composable
private fun TwoPlayerModeCard(
    mode: TwoPlayerMode,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .background(Color.White.copy(alpha = 0.07f))
            .border(1.dp, Color.White.copy(alpha = 0.12f), RoundedCornerShape(20.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Box(
            modifier = Modifier
                .size(46.dp)
                .clip(RoundedCornerShape(14.dp))
                .background(
                    Brush.linearGradient(
                        listOf(Color(0xFF7C3AED).copy(alpha = 0.35f), Color(0xFFD946EF).copy(alpha = 0.22f))
                    )
                ),
            contentAlignment = Alignment.Center
        ) {
            Text(text = mode.emoji, fontSize = 22.sp)
        }
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = mode.label,
                color = Color.White,
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = mode.tagline,
                color = Color(0xFFFDE68A),
                fontSize = 10.sp,
                fontWeight = FontWeight.SemiBold
            )
            Spacer(Modifier.height(2.dp))
            Text(
                text = mode.description,
                color = Color.White.copy(alpha = 0.60f),
                fontSize = 10.sp
            )
        }
        Text(
            text = "\u25B6",
            color = Color.White.copy(alpha = 0.5f),
            fontSize = 14.sp
        )
    }
}

@Composable
private fun TwoPlayerStartOverlay(
    state: TwoPlayerUiState,
    tpViewModel: TwoPlayerViewModel,
    onBack: () -> Unit
) {
    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        Column(
            modifier = Modifier
                .fillMaxWidth(0.86f)
                .clip(RoundedCornerShape(26.dp))
                .background(Color(0xFF111033).copy(alpha = 0.95f))
                .border(1.dp, Color.White.copy(alpha = 0.14f), RoundedCornerShape(26.dp))
                .padding(horizontal = 22.dp, vertical = 26.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text(text = state.mode?.emoji ?: "\uD83C\uDFAE", fontSize = 40.sp)
            Text(
                text = state.mode?.label ?: "",
                color = Color.White,
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = state.message ?: "Player A goes first",
                color = Color(0xFFFDE68A),
                fontSize = 13.sp,
                textAlign = TextAlign.Center
            )
            Spacer(Modifier.height(6.dp))
            TpActionButton(label = "\u25B6 Ready", primary = true, onClick = { tpViewModel.startRound() })
            TpActionButton(label = "\u2190 Back", primary = false, onClick = onBack)
        }
    }
}

@Composable
private fun TwoPlayerDuelScreen(
    state: TwoPlayerUiState,
    tpViewModel: TwoPlayerViewModel
) {
    val board = state.board ?: return
    val turnColor = if (state.activePlayer == 1) PlayerAColor else PlayerBColor

    Column(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .padding(horizontal = 12.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = state.mode?.label ?: "",
                    color = Color.White.copy(alpha = 0.55f),
                    fontSize = 11.sp
                )
                Text(
                    text = "Player ${if (state.activePlayer == 1) "A" else "B"}'s turn",
                    color = turnColor,
                    fontSize = 17.sp,
                    fontWeight = FontWeight.Bold
                )
            }
            when (state.mode) {
                TwoPlayerMode.BLITZ -> {
                    HudPill(
                        text = "\u23F1 ${state.timeRemaining}s",
                        highlight = state.timeRemaining <= 10
                    )
                    Spacer(Modifier.width(6.dp))
                    HudPill(text = "A ${state.roundPointsA} \u2022 B ${state.roundPointsB}")
                }
                TwoPlayerMode.MARATHON -> {
                    HudPill(text = "Level ${board.level}", highlight = true)
                    Spacer(Modifier.width(6.dp))
                    val elapsed = if (state.activePlayer == 1) state.elapsedA else state.elapsedB
                    HudPill(text = "\u23F1 ${elapsed}s")
                }
                else -> {
                    HudPill(text = "Pairs ${board.matchedPairs}", highlight = true)
                }
            }
            Spacer(Modifier.width(8.dp))
            TopCircleButton(onClick = { tpViewModel.pauseRound() }) {
                Text(text = "\u23F8", color = Color.White, fontSize = 13.sp)
            }
        }

        Box(modifier = Modifier.weight(1f)) {
            AdaptiveCardBoard(
                cards = board.cards,
                onCardClick = { cardId ->
                    if (!state.isPaused && !board.isChecking) {
                        tpViewModel.onCardClicked(cardId)
                    }
                },
                modifier = Modifier.fillMaxSize()
            )
        }

        Text(
            text = when (state.mode) {
                TwoPlayerMode.BLITZ -> "Clear levels until the clock runs out \u2022 +1 pt per level"
                TwoPlayerMode.MARATHON -> "Fewest moves and fastest time wins \u2022 same hard board for both"
                else -> "Every pair you match is yours \u2022 most pairs wins"
            },
            color = Color.White.copy(alpha = 0.45f),
            fontSize = 10.sp,
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth()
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

@Composable
private fun TwoPlayerRoundOver(
    state: TwoPlayerUiState,
    tpViewModel: TwoPlayerViewModel
) {
    val title = when (state.winner) {
        1 -> "Player A wins! \uD83C\uDFC6"
        2 -> "Player B wins! \uD83C\uDFC6"
        else -> "It's a draw!"
    }
    val accent = when (state.winner) {
        1 -> PlayerAColor
        2 -> PlayerBColor
        else -> Color(0xFFFCD34D)
    }

    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        Column(
            modifier = Modifier
                .fillMaxWidth(0.86f)
                .clip(RoundedCornerShape(26.dp))
                .background(Color(0xFF111033).copy(alpha = 0.95f))
                .border(1.dp, accent.copy(alpha = 0.40f), RoundedCornerShape(26.dp))
                .padding(horizontal = 22.dp, vertical = 26.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text(text = "\uD83C\uDFC6", fontSize = 40.sp)
            Text(
                text = title,
                color = accent,
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center
            )
            state.message?.let { message ->
                Text(
                    text = message,
                    color = Color.White.copy(alpha = 0.80f),
                    fontSize = 12.sp,
                    textAlign = TextAlign.Center
                )
            }
            Spacer(Modifier.height(4.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                PlayerPointCard(
                    label = "Player A",
                    points = state.pointsA,
                    accent = PlayerAColor,
                    modifier = Modifier.weight(1f)
                )
                PlayerPointCard(
                    label = "Player B",
                    points = state.pointsB,
                    accent = PlayerBColor,
                    modifier = Modifier.weight(1f)
                )
            }
            Spacer(Modifier.height(6.dp))
            TpActionButton(label = "\uD83D\uDD01 Rematch", primary = true, onClick = { tpViewModel.rematch() })
            TpActionButton(label = "\uD83C\uDFE0 Modes Hub", primary = false, onClick = { tpViewModel.openHub() })
        }
    }
}

@Composable
private fun TpActionButton(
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
