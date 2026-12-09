package com.ultima.matchcardultima.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ultima.matchcardultima.model.GameUiState
import com.ultima.matchcardultima.viewmodel.GameViewModel
import java.text.NumberFormat
import java.util.Locale

private data class LeaderboardRowData(
    val avatar: String,
    val name: String,
    val score: Int
)

private data class BoardTab(
    val id: String,
    val label: String,
    val emoji: String
)

private val BOARD_TABS = listOf(
    BoardTab("leaderboard", "Leaderboard", "\uD83C\uDFC6"),
    BoardTab("achievements", "Achievements", "\uD83C\uDFC5")
)

private val LEADERBOARD_DATA: Map<String, List<LeaderboardRowData>> = mapOf(
    "Daily" to listOf(
        LeaderboardRowData("\uD83D\uDC3C", "PandaKing", 4820),
        LeaderboardRowData("\uD83E\uDD8A", "Guest_7042", 4310),
        LeaderboardRowData("\uD83D\uDC38", "HopMaster", 3950),
        LeaderboardRowData("\uD83E\uDD16", "CircuitSam", 3410),
        LeaderboardRowData("\uD83E\uDD84", "StarLulu", 2870)
    ),
    "Weekly" to listOf(
        LeaderboardRowData("\uD83E\uDD84", "StarLulu", 21500),
        LeaderboardRowData("\uD83D\uDC3C", "PandaKing", 19800),
        LeaderboardRowData("\uD83D\uDC38", "HopMaster", 15400),
        LeaderboardRowData("\uD83E\uDD8A", "Guest_7042", 13250),
        LeaderboardRowData("\uD83C\uDF69", "DollyDunk", 11900)
    ),
    "All-time" to listOf(
        LeaderboardRowData("\uD83D\uDC38", "HopMaster", 98400),
        LeaderboardRowData("\uD83E\uDD84", "StarLulu", 91200),
        LeaderboardRowData("\uD83E\uDD16", "CircuitSam", 87600),
        LeaderboardRowData("\uD83D\uDC3C", "PandaKing", 64300),
        LeaderboardRowData("\uD83E\uDD8A", "Guest_7042", 45100)
    )
)

@Composable
internal fun UltimaLeaderboardScreen(
    state: GameUiState,
    viewModel: GameViewModel
) {
    var boardView by rememberSaveable { mutableStateOf("leaderboard") }
    var period by rememberSaveable { mutableStateOf("Daily") }
    val formatter = NumberFormat.getNumberInstance(Locale.US)

    Box(modifier = Modifier.fillMaxSize()) {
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
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                HomeIconButton(onClick = { viewModel.openHome() }) {
                    Text("\u2190", color = Color.White, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                }
                Text(
                    text = if (boardView == "leaderboard") "Leaderboard" else "Achievements",
                    color = Color.White,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Black
                )
                HomeStatChip(emoji = "\uD83E\uDE99", value = state.coins.toString(), accent = true)
            }

            AnimatedContent(
                targetState = boardView,
                transitionSpec = {
                    val slideFromRight = targetState == "achievements"
                    (
                            fadeIn(tween(280, easing = FastOutSlowInEasing)) +
                                    slideInHorizontally(tween(280, easing = FastOutSlowInEasing)) {
                                        if (slideFromRight) it / 7 else -it / 7
                                    }
                            ).togetherWith(
                            fadeOut(tween(180)) +
                                    slideOutHorizontally(tween(180)) {
                                        if (slideFromRight) -it / 10 else it / 10
                                    }
                        )
                },
                label = "boardViewTransition"
            ) { activeBoardView ->
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    if (activeBoardView == "leaderboard") {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(16.dp))
                                .background(Color.White.copy(alpha = 0.05f))
                                .border(1.dp, Color.White.copy(alpha = 0.10f), RoundedCornerShape(16.dp))
                                .padding(4.dp),
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            listOf("Daily", "Weekly", "All-time").forEach { tabPeriod ->
                                val selected = period == tabPeriod
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .clip(RoundedCornerShape(12.dp))
                                        .background(
                                            if (selected) Brush.horizontalGradient(listOf(Color(0xFF67E8F9), Color(0xFF6EE7B7)))
                                            else Brush.horizontalGradient(listOf(Color.Transparent, Color.Transparent))
                                        )
                                        .clickable { period = tabPeriod }
                                        .padding(vertical = 8.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = tabPeriod,
                                        color = if (selected) Color(0xFF0F172A) else Color.White.copy(alpha = 0.60f),
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }

                        val rows = LEADERBOARD_DATA[period].orEmpty()
                        val medals = listOf("\uD83E\uDD47", "\uD83E\uDD48", "\uD83E\uDD49")
                        rows.forEachIndexed { index, row ->
                            val isMe = row.name == "Guest_7042"
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(18.dp))
                                    .background(
                                        if (isMe) Color(0xFF22D3EE).copy(alpha = 0.10f)
                                        else Color.White.copy(alpha = 0.05f)
                                    )
                                    .border(
                                        width = 1.dp,
                                        color = if (isMe) Color(0xFF67E8F9).copy(alpha = 0.40f)
                                        else Color.White.copy(alpha = 0.10f),
                                        shape = RoundedCornerShape(18.dp)
                                    )
                                    .padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Text(
                                    text = medals.getOrElse(index) { "${index + 1}" },
                                    color = Color.White,
                                    fontSize = 15.sp,
                                    fontWeight = FontWeight.Black,
                                    modifier = Modifier.width(28.dp),
                                    textAlign = TextAlign.Center
                                )
                                Text(text = row.avatar, fontSize = 20.sp)
                                Row(
                                    modifier = Modifier.weight(1f),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Text(
                                        text = row.name,
                                        color = Color.White,
                                        fontSize = 14.sp,
                                        fontWeight = FontWeight.Bold,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    if (isMe) {
                                        Text(
                                            text = "YOU",
                                            color = Color(0xFFA5F3FC),
                                            fontSize = 9.sp,
                                            fontWeight = FontWeight.Black,
                                            modifier = Modifier
                                                .clip(CircleShape)
                                                .background(Color(0xFF22D3EE).copy(alpha = 0.20f))
                                                .padding(horizontal = 6.dp, vertical = 2.dp)
                                        )
                                    }
                                }
                                Text(
                                    text = formatter.format(row.score),
                                    color = Color(0xFFFDE68A),
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Black
                                )
                            }
                        }

                        Text(
                            text = "Online leaderboards arrive in the next version \u2014 your personal records are already counted.",
                            color = Color.White.copy(alpha = 0.45f),
                            fontSize = 10.sp,
                            textAlign = TextAlign.Center,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = 4.dp)
                        )
                    } else {
                        UltimaAchievementsContent(state = state, viewModel = viewModel)
                    }
                }
            }

            Spacer(modifier = Modifier.weight(1f))

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .padding(horizontal = 4.dp, vertical = 4.dp)
                    .clip(RoundedCornerShape(24.dp))
                    .background(Color(0xFF1E1B4B).copy(alpha = 0.78f))
                    .border(1.dp, Color.White.copy(alpha = 0.12f), RoundedCornerShape(24.dp))
                    .padding(6.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                BOARD_TABS.forEach { tab ->
                    val selected = boardView == tab.id
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(18.dp))
                            .background(
                                if (selected) Color(0xFF22D3EE).copy(alpha = 0.14f)
                                else Color.Transparent
                            )
                            .clickable { boardView = tab.id }
                            .padding(vertical = 8.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(2.dp)
                    ) {
                        Text(text = tab.emoji, fontSize = 18.sp)
                        Text(
                            text = tab.label,
                            color = if (selected) Color(0xFF67E8F9) else Color.White.copy(alpha = 0.60f),
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }
    }
}
