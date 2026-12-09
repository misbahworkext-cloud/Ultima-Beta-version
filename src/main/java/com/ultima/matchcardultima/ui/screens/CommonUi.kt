package com.ultima.matchcardultima.ui.screens

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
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
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ultima.matchcardultima.model.CardItem
import kotlin.math.ceil
import kotlin.math.min

internal data class LevelVisualTheme(
    val name: String,
    val bgTop: Color,
    val bgMid: Color,
    val bgBottom: Color,
    val orbPrimary: Color,
    val orbSecondary: Color,
    val cardBackStart: Color,
    val cardBackEnd: Color,
    val cardFaceTint: Color,
    val icons: List<String>
)

internal val LEVEL_THEMES = listOf(
    LevelVisualTheme(
        name = "Astral Violet",
        bgTop = Color(0xFF3B1D78),
        bgMid = Color(0xFF1E1B4B),
        bgBottom = Color(0xFF0B1020),
        orbPrimary = Color(0xFFD946EF),
        orbSecondary = Color(0xFF22D3EE),
        cardBackStart = Color(0xFF4F46E5),
        cardBackEnd = Color(0xFF312E81),
        cardFaceTint = Color(0xFFF8FAFC),
        icons = listOf("\uD83E\uDD16", "\uD83C\uDF4C", "\uD83D\uDC7D", "\u2601\uFE0F", "\uD83D\uDC31", "\uD83E\uDD84", "\uD83C\uDF69", "\uD83D\uDC38", "\uD83D\uDE80", "\uD83D\uDC8E")
    ),
    LevelVisualTheme(
        name = "Solar Ember",
        bgTop = Color(0xFF7C2D12),
        bgMid = Color(0xFF3B131E),
        bgBottom = Color(0xFF120810),
        orbPrimary = Color(0xFFF97316),
        orbSecondary = Color(0xFFFACC15),
        cardBackStart = Color(0xFFEA580C),
        cardBackEnd = Color(0xFF7C2D12),
        cardFaceTint = Color(0xFFFFFBEB),
        icons = listOf("\uD83D\uDD25", "\u2600\uFE0F", "\uD83C\uDF0B", "\uD83D\uDC09", "\uD83E\uDD8A", "\uD83D\uDC51", "\u26A1", "\uD83E\uDDE8", "\uD83E\uDD81", "\uD83C\uDFEE")
    ),
    LevelVisualTheme(
        name = "Emerald Grove",
        bgTop = Color(0xFF065F46),
        bgMid = Color(0xFF0F292E),
        bgBottom = Color(0xFF071318),
        orbPrimary = Color(0xFF10B981),
        orbSecondary = Color(0xFFA3E635),
        cardBackStart = Color(0xFF059669),
        cardBackEnd = Color(0xFF064E3B),
        cardFaceTint = Color(0xFFECFDF5),
        icons = listOf("\uD83C\uDF40", "\uD83D\uDC38", "\uD83E\uDD8B", "\uD83C\uDF3F", "\uD83C\uDF43", "\uD83D\uDC22", "\uD83C\uDF35", "\uD83E\uDD9A", "\uD83E\uDD5D", "\uD83C\uDF31")
    ),
    LevelVisualTheme(
        name = "Deep Cosmos",
        bgTop = Color(0xFF0E4A7A),
        bgMid = Color(0xFF0D1F3C),
        bgBottom = Color(0xFF060B17),
        orbPrimary = Color(0xFF38BDF8),
        orbSecondary = Color(0xFFA855F7),
        cardBackStart = Color(0xFF0284C7),
        cardBackEnd = Color(0xFF1E3A8A),
        cardFaceTint = Color(0xFFF0F9FF),
        icons = listOf("\uD83C\uDF19", "\uD83C\uDF1F", "\uD83E\uDE90", "\u2604\uFE0F", "\u2744\uFE0F", "\uD83D\uDEF8", "\uD83D\uDD2D", "\uD83C\uDF0C", "\u2B50", "\uD83E\uDDCA")
    ),
    LevelVisualTheme(
        name = "Royal Arcane",
        bgTop = Color(0xFF6D28D9),
        bgMid = Color(0xFF2E1065),
        bgBottom = Color(0xFF0D071C),
        orbPrimary = Color(0xFFF43F5E),
        orbSecondary = Color(0xFFFBBF24),
        cardBackStart = Color(0xFF7C3AED),
        cardBackEnd = Color(0xFF4C1D95),
        cardFaceTint = Color(0xFFFAF5FF),
        icons = listOf("\uD83D\uDC51", "\uD83D\uDD2E", "\u2694\uFE0F", "\uD83D\uDEE1\uFE0F", "\uD83C\uDFB2", "\uD83C\uDFAF", "\uD83C\uDFC6", "\uD83D\uDCA0", "\uD83D\uDDDD\uFE0F", "\u269C\uFE0F")
    )
)

internal fun themeForLevel(levelNumber: Int): LevelVisualTheme {
    val index = ((levelNumber - 1).coerceAtLeast(0)) % LEVEL_THEMES.size
    return LEVEL_THEMES[index]
}

@Composable
internal fun HudPill(
    text: String,
    highlight: Boolean = false
) {
    Surface(
        shape = RoundedCornerShape(99.dp),
        color = if (highlight) Color(0xFFFCD34D).copy(alpha = 0.16f) else Color.White.copy(alpha = 0.10f),
        modifier = Modifier.border(
            width = 1.dp,
            color = if (highlight) Color(0xFFFDE68A).copy(alpha = 0.35f) else Color.White.copy(alpha = 0.12f),
            shape = RoundedCornerShape(99.dp)
        )
    ) {
        Text(
            text = text,
            color = if (highlight) Color(0xFFFDE68A) else Color.White.copy(alpha = 0.92f),
            fontSize = 12.sp,
            fontWeight = FontWeight.SemiBold,
            modifier = Modifier.padding(horizontal = 11.dp, vertical = 6.dp)
        )
    }
}

@Composable
internal fun TopCircleButton(
    onClick: () -> Unit,
    content: @Composable () -> Unit
) {
    Surface(
        shape = CircleShape,
        color = Color.White.copy(alpha = 0.10f),
        modifier = Modifier
            .size(40.dp)
            .border(1.dp, Color.White.copy(alpha = 0.14f), CircleShape)
            .clip(CircleShape)
            .clickable(onClick = onClick)
    ) {
        Box(contentAlignment = Alignment.Center) {
            content()
        }
    }
}

@Composable
internal fun BottomPowerSlot(
    emoji: String,
    count: Int,
    active: Boolean,
    enabled: Boolean,
    onClick: () -> Unit
) {
    val borderColor = when {
        active -> Color(0xFF34D399)
        count > 0 -> Color.White.copy(alpha = 0.26f)
        else -> Color.White.copy(alpha = 0.14f)
    }
    val bgColor = when {
        active -> Color(0xFF10B981).copy(alpha = 0.22f)
        count > 0 -> Color.White.copy(alpha = 0.08f)
        else -> Color.White.copy(alpha = 0.04f)
    }

    Surface(
        shape = RoundedCornerShape(16.dp),
        color = bgColor,
        modifier = Modifier
            .size(width = 64.dp, height = 58.dp)
            .border(1.dp, borderColor, RoundedCornerShape(16.dp))
            .clip(RoundedCornerShape(16.dp))
            .clickable(enabled = enabled, onClick = onClick)
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
            modifier = Modifier
                .fillMaxSize()
                .alpha(if (count > 0 || active) 1f else 0.55f)
        ) {
            Text(text = emoji, fontSize = 18.sp)
            Text(
                text = if (active) "ON" else "x$count",
                color = if (active) Color(0xFF6EE7B7) else Color.White.copy(alpha = 0.72f),
                fontSize = 10.sp,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

@Composable
internal fun ThemedCardTile(
    card: CardItem,
    theme: LevelVisualTheme,
    forceReveal: Boolean,
    enabled: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    emojiFontSize: Int = 28
) {
    val faceUp = card.isFaceUp || card.isMatched || forceReveal
    val rotation by animateFloatAsState(
        targetValue = if (faceUp) 180f else 0f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMediumLow
        ),
        label = "tileFlip"
    )
    val matchScale by animateFloatAsState(
        targetValue = if (card.isMatched) 0.96f else 1f,
        animationSpec = tween(durationMillis = 240),
        label = "tileMatched"
    )
    val showFront = rotation > 90f

    Card(
        shape = RoundedCornerShape(18.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = if (card.isMatched) 2.dp else 6.dp),
        modifier = modifier
            .graphicsLayer {
                scaleX = matchScale
                scaleY = matchScale
                rotationY = rotation
                cameraDistance = 12f * density
            }
            .then(
                if (card.isHinted && !card.isMatched) {
                    Modifier.border(2.5.dp, Color(0xFFFCD34D), RoundedCornerShape(18.dp))
                } else if (card.isMatched) {
                    Modifier.border(1.5.dp, Color(0xFF34D399).copy(alpha = 0.85f), RoundedCornerShape(18.dp))
                } else {
                    Modifier.border(1.dp, Color.White.copy(alpha = 0.16f), RoundedCornerShape(18.dp))
                }
            )
            .clickable(enabled = enabled && !card.isFaceUp && !card.isMatched, onClick = onClick)
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    if (showFront) {
                        if (card.isMatched) {
                            Brush.verticalGradient(listOf(Color(0xFFECFDF5), Color(0xFFD1FAE5)))
                        } else {
                            Brush.verticalGradient(listOf(theme.cardFaceTint, Color.White))
                        }
                    } else {
                        Brush.linearGradient(listOf(theme.cardBackStart, theme.cardBackEnd))
                    }
                ),
            contentAlignment = Alignment.Center
        ) {
            if (showFront) {
                Text(
                    text = card.symbol,
                    fontSize = emojiFontSize.sp,
                    modifier = Modifier.graphicsLayer { rotationY = 180f }
                )
            } else {
                Text(
                    text = if (card.isHinted) "\uD83D\uDCA1" else "\u2726",
                    fontSize = if (card.isHinted) 20.sp else 18.sp,
                    color = if (card.isHinted) Color(0xFFFCD34D) else Color.White.copy(alpha = 0.35f)
                )
            }
        }
    }
}

/**
 * Advanced single-player board: computes the biggest possible tiles for the
 * available space, keeps the whole grid centered (horizontal AND vertical),
 * and never scrolls.
 */
@Composable
internal fun CenteredCardGrid(
    cards: List<CardItem>,
    columns: Int,
    theme: LevelVisualTheme,
    forceReveal: Boolean,
    enabled: Boolean,
    onCardClick: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    BoxWithConstraints(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        val safeCols = columns.coerceAtLeast(1)
        val rows = ceil(cards.size.toDouble() / safeCols.toDouble()).toInt().coerceAtLeast(1)
        val hGap = 8.dp
        val vGap = 8.dp

        val widthPerTile = ((maxWidth - hGap * (safeCols - 1)) / safeCols).coerceAtLeast(0.dp)
        val heightPerTile = ((maxHeight - vGap * (rows - 1)) / rows).coerceAtLeast(0.dp)
        val tileWidth = min(widthPerTile.value, (heightPerTile * 0.85f).value).dp
        val tileHeight = tileWidth / 0.85f

        val rowsChunked = cards.chunked(safeCols)

        Column(
            verticalArrangement = Arrangement.spacedBy(vGap),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            rowsChunked.forEach { rowCards ->
                Row(
                    horizontalArrangement = Arrangement.spacedBy(hGap)
                ) {
                    rowCards.forEach { card ->
                        ThemedCardTile(
                            card = card,
                            theme = theme,
                            forceReveal = forceReveal,
                            enabled = enabled,
                            onClick = { onCardClick(card.id) },
                            emojiFontSize = ((tileWidth.value * 0.42f).coerceIn(14f, 30f)).toInt(),
                            modifier = Modifier
                                .width(tileWidth)
                                .height(tileHeight)
                        )
                    }
                    repeat(safeCols - rowCards.size) {
                        Spacer(
                            modifier = Modifier
                                .width(tileWidth)
                                .height(tileHeight)
                        )
                    }
                }
            }
        }
    }
}
