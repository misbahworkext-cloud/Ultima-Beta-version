package com.ultima.matchcardultima.ui.screens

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
import androidx.compose.foundation.layout.height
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
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ultima.matchcardultima.model.GameUiState
import com.ultima.matchcardultima.model.PowerUpCosts
import com.ultima.matchcardultima.viewmodel.GameViewModel

/**
 * Shop page: a bold coin header, gradient power-up tiles with owned badges
 * and clear price buttons. Coin grants are intentionally modest, so every
 * purchase feels earned.
 */
@Composable
internal fun UltimaShopScreen(
    state: GameUiState,
    viewModel: GameViewModel
) {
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
                .padding(horizontal = 16.dp, vertical = 12.dp),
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
                    text = "Shop",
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
                    .clip(RoundedCornerShape(22.dp))
                    .background(
                        Brush.horizontalGradient(
                            listOf(Color(0xFFFBBF24).copy(alpha = 0.30f), Color(0xFFD97706).copy(alpha = 0.20f))
                        )
                    )
                    .border(1.dp, Color(0xFFFBBF24).copy(alpha = 0.35f), RoundedCornerShape(22.dp))
                    .padding(horizontal = 18.dp, vertical = 16.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(46.dp)
                        .clip(CircleShape)
                        .background(Color(0xFFFBBF24)),
                    contentAlignment = Alignment.Center
                ) {
                    Text(text = "\uD83E\uDE99", fontSize = 22.sp)
                }
                Column {
                    Text(
                        text = "${state.coins} coins",
                        color = Color(0xFFFDE68A),
                        fontSize = 19.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "Earn coins by completing levels and streaks",
                        color = Color.White.copy(alpha = 0.75f),
                        fontSize = 11.sp
                    )
                }
            }

            state.shopMessage?.let { message ->
                Text(
                    text = message,
                    color = Color(0xFFFDE68A),
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(Color(0xFFFBBF24).copy(alpha = 0.12f))
                        .padding(horizontal = 12.dp, vertical = 8.dp)
                )
            }

            ShopItemCard(
                emoji = "\uD83D\uDC41\uFE0F",
                title = "Peek",
                description = "Reveals every card on the board for a short moment.",
                price = PowerUpCosts.PEEK,
                owned = state.peekCount,
                affordable = state.coins >= PowerUpCosts.PEEK,
                tileGradient = listOf(Color(0xFF38BDF8).copy(alpha = 0.28f), Color(0xFF0284C7).copy(alpha = 0.22f)),
                onBuy = { viewModel.buyPeek() }
            )

            ShopItemCard(
                emoji = "\uD83D\uDCA1",
                title = "Hint",
                description = "Flashes one matching pair so you never stay stuck.",
                price = PowerUpCosts.HINT,
                owned = state.hintCount,
                affordable = state.coins >= PowerUpCosts.HINT,
                tileGradient = listOf(Color(0xFFFCD34D).copy(alpha = 0.28f), Color(0xFFD97706).copy(alpha = 0.22f)),
                onBuy = { viewModel.buyHint() }
            )

            ShopItemCard(
                emoji = "\uD83D\uDEE1\uFE0F",
                title = "Shield",
                description = "Protects you from one wrong pair on the next level.",
                price = PowerUpCosts.SHIELD,
                owned = state.shieldCount,
                affordable = state.coins >= PowerUpCosts.SHIELD,
                tileGradient = listOf(Color(0xFF34D399).copy(alpha = 0.28f), Color(0xFF059669).copy(alpha = 0.22f)),
                onBuy = { viewModel.buyShield() }
            )

            Spacer(Modifier.weight(1f))

            Text(
                text = "Power-ups are used from the bottom of the game board.",
                color = Color.White.copy(alpha = 0.45f),
                fontSize = 11.sp,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 6.dp),
                textAlign = androidx.compose.ui.text.style.TextAlign.Center
            )
        }
    }
}

@Composable
private fun ShopItemCard(
    emoji: String,
    title: String,
    description: String,
    price: Int,
    owned: Int,
    affordable: Boolean,
    tileGradient: List<Color>,
    onBuy: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .background(Color.White.copy(alpha = 0.07f))
            .border(1.dp, Color.White.copy(alpha = 0.12f), RoundedCornerShape(20.dp))
            .padding(14.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Box(
            modifier = Modifier
                .size(52.dp)
                .clip(RoundedCornerShape(16.dp))
                .background(Brush.linearGradient(tileGradient))
                .border(1.dp, Color.White.copy(alpha = 0.16f), RoundedCornerShape(16.dp)),
            contentAlignment = Alignment.Center
        ) {
            Text(text = emoji, fontSize = 24.sp)
        }
        Column(modifier = Modifier.weight(1f)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = title,
                    color = Color.White,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold
                )
                Spacer(Modifier.width(6.dp))
                Text(
                    text = "owned x$owned",
                    color = Color(0xFF6EE7B7),
                    fontSize = 10.sp,
                    fontWeight = FontWeight.SemiBold
                )
            }
            Spacer(Modifier.height(2.dp))
            Text(
                text = description,
                color = Color.White.copy(alpha = 0.65f),
                fontSize = 11.sp
            )
        }
        Box(
            modifier = Modifier
                .clip(RoundedCornerShape(14.dp))
                .background(
                    if (affordable) {
                        Brush.horizontalGradient(listOf(Color(0xFFFBBF24), Color(0xFFD97706)))
                    } else {
                        Brush.horizontalGradient(listOf(Color.White.copy(alpha = 0.08f), Color.White.copy(alpha = 0.05f)))
                    }
                )
                .border(
                    1.dp,
                    if (affordable) Color(0xFFFDE68A).copy(alpha = 0.45f) else Color.White.copy(alpha = 0.10f),
                    RoundedCornerShape(14.dp)
                )
                .clickable(enabled = affordable, onClick = onBuy)
                .padding(horizontal = 14.dp, vertical = 10.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = "$price \uD83E\uDE99",
                color = if (affordable) Color(0xFF451A03) else Color.White.copy(alpha = 0.45f),
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold
            )
        }
    }
}
