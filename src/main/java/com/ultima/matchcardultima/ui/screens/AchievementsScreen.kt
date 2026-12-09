package com.ultima.matchcardultima.ui.screens

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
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
import com.ultima.matchcardultima.model.AchievementDef
import com.ultima.matchcardultima.model.GameUiState
import com.ultima.matchcardultima.viewmodel.GameViewModel

@Composable
internal fun UltimaAchievementsContent(
    state: GameUiState,
    viewModel: GameViewModel
) {
    val unlockedCount = viewModel.achievementDefs.count { viewModel.isAchievementUnlocked(it.id) }

    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(20.dp))
                .background(
                    Brush.horizontalGradient(
                        listOf(Color(0xFF7C3AED).copy(alpha = 0.35f), Color(0xFFD946EF).copy(alpha = 0.22f))
                    )
                )
                .border(1.dp, Color(0xFFE9D5FF).copy(alpha = 0.30f), RoundedCornerShape(20.dp))
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column {
                Text(
                    text = "Trophy Cabinet",
                    color = Color.White,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Black
                )
                Text(
                    text = "Play to unlock real rewards",
                    color = Color.White.copy(alpha = 0.72f),
                    fontSize = 11.sp
                )
            }
            Box(
                modifier = Modifier
                    .size(54.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(Color.Black.copy(alpha = 0.25f)),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = "$unlockedCount",
                        color = Color(0xFFFDE68A),
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Black
                    )
                    Text(
                        text = "/${viewModel.achievementDefs.size}",
                        color = Color.White.copy(alpha = 0.6f),
                        fontSize = 9.sp
                    )
                }
            }
        }

        viewModel.achievementDefs.chunked(2).forEach { pair ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                pair.forEach { achievement ->
                    AchievementCard(
                        achievement = achievement,
                        unlocked = viewModel.isAchievementUnlocked(achievement.id),
                        progress = viewModel.achievementProgressLabel(achievement.id),
                        modifier = Modifier.weight(1f)
                    )
                }
                if (pair.size == 1) {
                    Spacer(modifier = Modifier.weight(1f))
                }
            }
        }
    }
}

@Composable
private fun AchievementCard(
    achievement: AchievementDef,
    unlocked: Boolean,
    progress: String,
    modifier: Modifier = Modifier
) {
    val background by animateColorAsState(
        targetValue = if (unlocked) Color(0xFFFCD34D).copy(alpha = 0.16f) else Color.White.copy(alpha = 0.04f),
        label = "achBg"
    )
    val borderColor by animateColorAsState(
        targetValue = if (unlocked) Color(0xFFFDE68A).copy(alpha = 0.45f) else Color.White.copy(alpha = 0.10f),
        label = "achBorder"
    )

    Column(
        modifier = modifier
            .clip(RoundedCornerShape(22.dp))
            .background(background)
            .border(1.dp, borderColor, RoundedCornerShape(22.dp))
            .alpha(if (unlocked) 1f else 0.72f)
            .padding(14.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Box(
            modifier = Modifier
                .size(44.dp)
                .clip(RoundedCornerShape(14.dp))
                .background(
                    if (unlocked) Color(0xFFFDE68A).copy(alpha = 0.20f)
                    else Color.White.copy(alpha = 0.06f)
                ),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = if (unlocked) achievement.emoji else "\uD83D\uDD12",
                fontSize = 22.sp
            )
        }
        Text(
            text = achievement.name,
            color = if (unlocked) Color(0xFFFDE68A) else Color.White,
            fontSize = 12.sp,
            fontWeight = FontWeight.Black,
            textAlign = TextAlign.Center
        )
        Text(
            text = achievement.desc,
            color = Color.White.copy(alpha = 0.58f),
            fontSize = 10.sp,
            textAlign = TextAlign.Center
        )
        Spacer(modifier = Modifier.height(2.dp))
        if (unlocked) {
            Text(
                text = "\u2713 UNLOCKED  \uD83E\uDE99 ${achievement.coins}",
                color = Color(0xFFFDE68A),
                fontSize = 10.sp,
                fontWeight = FontWeight.Bold
            )
        } else {
            Text(
                text = progress,
                color = Color(0xFF7DD3FC),
                fontSize = 10.sp,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = "Reward \uD83E\uDE99 ${achievement.coins}",
                color = Color.White.copy(alpha = 0.45f),
                fontSize = 9.sp
            )
        }
    }
}
