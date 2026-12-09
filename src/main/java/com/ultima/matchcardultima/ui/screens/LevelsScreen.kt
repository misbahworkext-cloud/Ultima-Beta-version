package com.ultima.matchcardultima.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ultima.matchcardultima.model.GameUiState
import com.ultima.matchcardultima.model.StageTwoLevels
import com.ultima.matchcardultima.viewmodel.GameViewModel

/**
 * Levels page: green tiles for completed levels (with earned stars),
 * a yellow tile for the level currently being played, indigo tiles for
 * unlocked-but-unplayed levels and dark locked tiles. Only a window of
 * upcoming levels is shown and the rest is hidden behind clouded cells.
 */
@Composable
internal fun UltimaLevelsScreen(
    state: GameUiState,
    viewModel: GameViewModel
) {
    val visibleCount = minOf(StageTwoLevels.TOTAL_LEVELS, state.unlockedLevel + 8)
    val cloudCount = (5 - (visibleCount % 5)) % 5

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
                .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                TopCircleButton(onClick = { viewModel.openHome() }) {
                    Text(text = "\u2190", color = Color.White, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                }
                Spacer(Modifier.width(10.dp))
                Text(
                    text = "Levels",
                    color = Color.White,
                    fontSize = 22.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.weight(1f)
                )
                HomeCoinPill(coins = state.coins)
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .background(Color.White.copy(alpha = 0.07f))
                    .border(1.dp, Color.White.copy(alpha = 0.10f), RoundedCornerShape(14.dp))
                    .padding(horizontal = 12.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                LegendDot(color = Color(0xFF10B981), label = "Completed")
                LegendDot(color = Color(0xFFFACC15), label = "Playing")
                LegendDot(color = Color(0xFF6366F1), label = "Unlocked")
                LegendDot(color = Color.White.copy(alpha = 0.18f), label = "Locked")
            }

            LazyVerticalGrid(
                columns = GridCells.Fixed(5),
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
                contentPadding = PaddingValues(bottom = 8.dp)
            ) {
                items(visibleCount) { index ->
                    val levelNumber = index + 1
                    val stars = state.levelStars[levelNumber] ?: 0
                    LevelCell(
                        levelNumber = levelNumber,
                        stars = stars,
                        unlocked = levelNumber <= state.unlockedLevel,
                        isCurrent = levelNumber == state.unlockedLevel && stars == 0,
                        unlockedLevel = state.unlockedLevel,
                        onClick = { viewModel.startPlay(levelNumber) }
                    )
                }
                if (cloudCount > 0) {
                    items(cloudCount) { _ ->
                        CloudCell()
                    }
                }
            }

            Text(
                text = "\u2601\uFE0F More mysterious levels arrive in the next version",
                color = Color.White.copy(alpha = 0.45f),
                fontSize = 11.sp,
                textAlign = TextAlign.Center,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 6.dp)
            )
        }
    }
}

@Composable
private fun LegendDot(
    color: Color,
    label: String
) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(
            modifier = Modifier
                .height(10.dp)
                .width(10.dp)
                .clip(RoundedCornerShape(3.dp))
                .background(color)
        )
        Spacer(Modifier.width(4.dp))
        Text(
            text = label,
            color = Color.White.copy(alpha = 0.6f),
            fontSize = 10.sp
        )
    }
}

@Composable
private fun LevelCell(
    levelNumber: Int,
    stars: Int,
    unlocked: Boolean,
    isCurrent: Boolean,
    unlockedLevel: Int,
    onClick: () -> Unit
) {
    val gradient: Brush
    val badge: String
    val badgeColor: Color

    when {
        isCurrent -> {
            gradient = Brush.verticalGradient(listOf(Color(0xFFFACC15), Color(0xFFD97706)))
            badge = "\u25B6"
            badgeColor = Color(0xFF7C2D12)
        }
        stars > 0 || levelNumber < unlockedLevel -> {
            gradient = Brush.verticalGradient(listOf(Color(0xFF34D399), Color(0xFF047857)))
            badge = if (stars > 0) "\u2605".repeat(stars) else "\u2713"
            badgeColor = Color(0xFF064E3B)
        }
        unlocked -> {
            gradient = Brush.verticalGradient(listOf(Color(0xFF818CF8), Color(0xFF4338CA)))
            badge = "\u2022"
            badgeColor = Color(0xFF312E81)
        }
        else -> {
            gradient = Brush.verticalGradient(
                listOf(Color.White.copy(alpha = 0.07f), Color.White.copy(alpha = 0.04f))
            )
            badge = "\uD83D\uDD12"
            badgeColor = Color.White.copy(alpha = 0.5f)
        }
    }

    Box(
        modifier = Modifier
            .aspectRatio(1f)
            .clip(RoundedCornerShape(16.dp))
            .background(gradient)
            .border(
                width = 1.dp,
                color = if (unlocked) Color.White.copy(alpha = 0.18f) else Color.White.copy(alpha = 0.06f),
                shape = RoundedCornerShape(16.dp)
            )
            .alpha(if (unlocked) 1f else 0.75f)
            .clickable(enabled = unlocked, onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text(
                text = levelNumber.toString(),
                color = Color.White,
                fontSize = 17.sp,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = badge,
                color = badgeColor,
                fontSize = 9.sp,
                fontWeight = FontWeight.Bold,
                maxLines = 1
            )
        }
    }
}

@Composable
private fun CloudCell() {
    Box(
        modifier = Modifier
            .aspectRatio(1f)
            .alpha(0.35f),
        contentAlignment = Alignment.Center
    ) {
        Text(text = "\u2601\uFE0F", fontSize = 16.sp)
    }
}
