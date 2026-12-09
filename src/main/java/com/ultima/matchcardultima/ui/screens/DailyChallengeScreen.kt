package com.ultima.matchcardultima.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ultima.matchcardultima.model.GameUiState
import com.ultima.matchcardultima.model.ScreenRoute
import com.ultima.matchcardultima.viewmodel.GameViewModel
import java.time.LocalDate
import kotlinx.coroutines.delay

private fun todayChallengeLevel(): Int {
    return try {
        val dayOfYear = LocalDate.now().dayOfYear
        (dayOfYear % 100) + 1
    } catch (_: Exception) {
        1
    }
}

@Composable
internal fun DailyChallengePage(
    state: GameUiState,
    viewModel: GameViewModel,
    onBack: () -> Unit
) {
    val challengeLevel = todayChallengeLevel()

    LaunchedEffect(state.streakMessage) {
        if (state.streakMessage != null) {
            delay(2600L)
            viewModel.clearStreakMessage()
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            HomeIconButton(onClick = onBack) {
                Text("\u2190", color = Color.White, fontSize = 18.sp, fontWeight = FontWeight.Bold)
            }
            Text(
                text = "DAILY CHALLENGE",
                color = Color.White,
                fontSize = 18.sp,
                fontWeight = FontWeight.Black,
                letterSpacing = 1.2.sp
            )
            HomeCoinPill(coins = state.coins)
        }

        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(text = "\uD83D\uDCC5", fontSize = 56.sp)
            Text(
                text = "Daily Challenge",
                color = Color.White,
                fontSize = 24.sp,
                fontWeight = FontWeight.Black
            )
            Text(
                text = "A fresh special stage every day. Level $challengeLevel is today's challenge \u2014 every clear feeds your streak, and streaks pay bonus coins.",
                color = Color.White.copy(alpha = 0.65f),
                fontSize = 13.sp,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(horizontal = 18.dp)
            )
            Spacer(modifier = Modifier.height(4.dp))
            Button(
                onClick = { viewModel.startPlay(challengeLevel) },
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color(0xFF10B981),
                    contentColor = Color(0xFF0F172A)
                ),
                shape = RoundedCornerShape(18.dp),
                modifier = Modifier.height(48.dp)
            ) {
                Text(
                    text = "\u25B6  PLAY TODAY'S STAGE",
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Black,
                    letterSpacing = 0.8.sp,
                    modifier = Modifier.padding(horizontal = 16.dp)
                )
            }
        }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(22.dp))
                .background(Color(0xFF38192C).copy(alpha = 0.68f))
                .border(1.dp, Color(0xFFF472B6).copy(alpha = 0.28f), RoundedCornerShape(22.dp))
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                text = "\uD83D\uDD25 ${state.streak} Day Streak",
                color = Color.White,
                fontSize = 16.sp,
                fontWeight = FontWeight.Black
            )
            Text(
                text = "Best: ${state.bestStreak} \u2022 Bonus coins at every 3rd, 5th and 10th clear in a row",
                color = Color.White.copy(alpha = 0.60f),
                fontSize = 11.sp
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                repeat(7) { idx ->
                    val lit = idx < state.streak.coerceAtMost(7)
                    Box(
                        modifier = Modifier
                            .height(11.dp)
                            .weight(1f)
                            .clip(RoundedCornerShape(6.dp))
                            .background(
                                if (lit) Color(0xFFFB7185) else Color.White.copy(alpha = 0.14f)
                            )
                    )
                }
            }
        }

        UltimaBottomDrawer(
            currentScreen = ScreenRoute.HOME,
            viewModel = viewModel,
            isDailySelected = true,
            onSelectDaily = { },
            onSelectHome = onBack
        )
    }
}
