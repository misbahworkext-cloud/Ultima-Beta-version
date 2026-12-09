package com.ultima.matchcardultima.ui.screens

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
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
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ultima.matchcardultima.model.CardItem
import kotlin.math.ceil
import kotlin.math.min

private data class BoardGridSpec(
    val columns: Int,
    val rows: Int,
    val cardWidth: Dp,
    val cardHeight: Dp,
    val spacing: Dp
)

private fun resolveOptimalBoardGrid(
    cardCount: Int,
    availableWidth: Dp,
    availableHeight: Dp
): BoardGridSpec {
    val safeCount = cardCount.coerceAtLeast(2)
    val maxCols = when {
        safeCount <= 6 -> 3
        safeCount <= 20 -> 4
        else -> 5
    }
    val minCols = if (safeCount <= 4) 2 else 3
    var bestSpec: BoardGridSpec? = null

    for (cols in minCols..maxCols) {
        val rows = ceil(safeCount.toDouble() / cols.toDouble()).toInt().coerceAtLeast(1)
        val spacing = when {
            safeCount >= 24 -> 6.dp
            safeCount >= 16 -> 8.dp
            else -> 10.dp
        }
        val totalHSpacing = spacing * (cols - 1).coerceAtLeast(0)
        val totalVSpacing = spacing * (rows - 1).coerceAtLeast(0)

        val widthByCol = (availableWidth - totalHSpacing) / cols
        val maxHeightByRow = ((availableHeight - totalVSpacing) / rows).coerceAtLeast(48.dp)

        val desiredHeight = widthByCol * 1.22f
        val finalCardHeight = min(desiredHeight.value, maxHeightByRow.value).dp.coerceAtLeast(48.dp)
        val finalCardWidth = widthByCol.coerceAtLeast(36.dp)

        val areaScore = finalCardWidth.value * finalCardHeight.value
        if (bestSpec == null || areaScore > bestSpec.cardWidth.value * bestSpec.cardHeight.value) {
            bestSpec = BoardGridSpec(
                columns = cols,
                rows = rows,
                cardWidth = finalCardWidth,
                cardHeight = finalCardHeight,
                spacing = spacing
            )
        }
    }

    return bestSpec ?: BoardGridSpec(
        columns = 4,
        rows = ceil(safeCount / 4.0).toInt().coerceAtLeast(1),
        cardWidth = 72.dp,
        cardHeight = 88.dp,
        spacing = 8.dp
    )
}

@Composable
fun AdaptiveCardBoard(
    cards: List<CardItem>,
    onCardClick: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    BoxWithConstraints(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 12.dp, vertical = 8.dp),
        contentAlignment = Alignment.Center
    ) {
        val spec = resolveOptimalBoardGrid(
            cardCount = cards.size,
            availableWidth = maxWidth,
            availableHeight = maxHeight
        )
        val rowsChunked = cards.withIndex().chunked(spec.columns)
        val needsScroll = (spec.cardHeight + spec.spacing) * spec.rows > maxHeight

        if (needsScroll) {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(vertical = 4.dp),
                verticalArrangement = Arrangement.spacedBy(spec.spacing),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                itemsIndexed(rowsChunked) { _, rowItems ->
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(spec.spacing),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        rowItems.forEach { (index, card) ->
                            AdaptiveMatchCard(
                                card = card,
                                width = spec.cardWidth,
                                height = spec.cardHeight,
                                onClick = { onCardClick(index) }
                            )
                        }
                    }
                }
            }
        } else {
            Column(
                verticalArrangement = Arrangement.spacedBy(spec.spacing),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                rowsChunked.forEach { rowItems ->
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(spec.spacing),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        rowItems.forEach { (index, card) ->
                            AdaptiveMatchCard(
                                card = card,
                                width = spec.cardWidth,
                                height = spec.cardHeight,
                                onClick = { onCardClick(index) }
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun AdaptiveMatchCard(
    card: CardItem,
    width: Dp,
    height: Dp,
    onClick: () -> Unit
) {
    val revealed = card.isFaceUp || card.isMatched
    val flipScale by animateFloatAsState(
        targetValue = if (revealed) 1f else 0.96f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMedium
        ),
        label = "adaptiveCardScale"
    )
    val density = LocalDensity.current
    val emojiSizeSp = with(density) {
        val minSidePx = min(width.toPx(), height.toPx())
        (minSidePx * 0.44f).toSp().value.coerceIn(18f, 34f).sp
    }

    val shape = RoundedCornerShape(16.dp)
    val cardBg = when {
        card.isMatched -> Brush.linearGradient(
            listOf(Color(0xFF10B981).copy(alpha = 0.28f), Color(0xFF059669).copy(alpha = 0.18f))
        )
        card.isFaceUp -> Brush.linearGradient(
            listOf(Color(0xFF312E81).copy(alpha = 0.92f), Color(0xFF1E1B4B).copy(alpha = 0.92f))
        )
        else -> Brush.linearGradient(
            listOf(Color(0xFF241B4C).copy(alpha = 0.86f), Color(0xFF161133).copy(alpha = 0.86f))
        )
    }
    val borderColor = when {
        card.isMatched -> Color(0xFF34D399).copy(alpha = 0.65f)
        card.isFaceUp -> Color(0xFF67E8F9).copy(alpha = 0.55f)
        else -> Color.White.copy(alpha = 0.14f)
    }

    Box(
        modifier = Modifier
            .width(width)
            .height(height)
            .graphicsLayer {
                scaleX = flipScale
                scaleY = flipScale
            }
            .alpha(if (card.isMatched) 0.72f else 1f)
            .clip(shape)
            .background(cardBg)
            .border(1.2.dp, borderColor, shape)
            .clickable(
                enabled = !card.isMatched,
                onClick = onClick
            ),
        contentAlignment = Alignment.Center
    ) {
        if (revealed) {
            Text(
                text = card.symbol,
                fontSize = emojiSizeSp,
                fontWeight = FontWeight.Bold
            )
        } else {
            Box(
                modifier = Modifier
                    .size(26.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(Color(0xFF67E8F9).copy(alpha = 0.12f)),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "✦",
                    color = Color(0xFF67E8F9).copy(alpha = 0.85f),
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Black
                )
            }
        }
    }
}