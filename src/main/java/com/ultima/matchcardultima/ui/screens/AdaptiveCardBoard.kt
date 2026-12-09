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
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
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
import com.ultima.matchcardultima.model.TpBoard
import kotlin.math.ceil
import kotlin.math.min

internal data class BoardGridSpec(
    val columns: Int,
    val rows: Int,
    val cardWidth: Dp,
    val cardHeight: Dp,
    val spacing: Dp
)

/**
 * Advanced fitting engine: tries every column count and keeps the layout that
 * produces the biggest cards while guaranteeing the WHOLE board fits inside the
 * available area with zero scrolling.
 */
internal fun resolveOptimalBoardGrid(
    cardCount: Int,
    availableWidth: Dp,
    availableHeight: Dp,
    maxColumns: Int = 6,
    cardAspect: Float = 0.85f,
    minCardWidth: Dp = 30.dp
): BoardGridSpec {
    val safeCount = cardCount.coerceAtLeast(2)
    val minCols = if (safeCount <= 4) 2 else 3
    var bestSpec: BoardGridSpec? = null

    for (cols in minCols..maxColumns) {
        val rows = ceil(safeCount.toDouble() / cols.toDouble()).toInt().coerceAtLeast(1)
        val spacing = when {
            safeCount >= 40 -> 4.dp
            safeCount >= 24 -> 5.dp
            safeCount >= 16 -> 7.dp
            else -> 9.dp
        }
        val totalHSpacing = spacing * (cols - 1).coerceAtLeast(0)
        val totalVSpacing = spacing * (rows - 1).coerceAtLeast(0)

        val widthByCol = ((availableWidth - totalHSpacing) / cols).coerceAtLeast(0.dp)
        val heightByRow = ((availableHeight - totalVSpacing) / rows).coerceAtLeast(0.dp)

        val cardWidth = min(widthByCol.value, (heightByRow * cardAspect).value).dp
        val cardHeight = cardWidth / cardAspect

        if (cardWidth < minCardWidth) continue

        val areaScore = cardWidth.value * cardHeight.value
        val best = bestSpec
        if (best == null || areaScore > best.cardWidth.value * best.cardHeight.value) {
            bestSpec = BoardGridSpec(
                columns = cols,
                rows = rows,
                cardWidth = cardWidth,
                cardHeight = cardHeight,
                spacing = spacing
            )
        }
    }

    return bestSpec ?: BoardGridSpec(
        columns = minCols,
        rows = ceil(safeCount.toDouble() / minCols.toDouble()).toInt(),
        cardWidth = minCardWidth,
        cardHeight = minCardWidth / cardAspect,
        spacing = 4.dp
    )
}

/**
 * A perfectly centered, never-scrolling adaptive card board.
 */
@Composable
fun AdaptiveCardBoard(
    cards: List<CardItem>,
    onCardClick: (Int) -> Unit,
    modifier: Modifier = Modifier,
    maxColumns: Int = 6,
    forcedReveal: Boolean = false
) {
    BoxWithConstraints(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        val spec = resolveOptimalBoardGrid(
            cardCount = cards.size,
            availableWidth = maxWidth,
            availableHeight = maxHeight,
            maxColumns = maxColumns
        )
        val rowsChunked = cards.withIndex().chunked(spec.columns)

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
                            forceReveal = forcedReveal,
                            onClick = { onCardClick(index) }
                        )
                    }
                }
            }
        }
    }
}

/**
 * Side-by-side adaptive duel layout for Tactical 50: keeps both boards on one
 * screen (horizontal on wide devices, stacked vertically on narrow ones) with
 * the biggest possible cards on any screen size.
 */
@Composable
fun AdaptiveDuelBoards(
    boardA: TpBoard,
    boardB: TpBoard,
    centerContent: @Composable () -> Unit,
    onCardClickA: (Int) -> Unit,
    onCardClickB: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    BoxWithConstraints(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        val useSideBySide = maxWidth >= 560.dp

        if (useSideBySide) {
            Row(
                modifier = Modifier.fillMaxSize(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    FittedBoard(board = boardA, onCardClick = onCardClickA)
                }
                Box(
                    modifier = Modifier
                        .width(92.dp)
                        .fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    centerContent()
                }
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    FittedBoard(board = boardB, onCardClick = onCardClickB)
                }
            }
        } else {
            Column(
                modifier = Modifier.fillMaxSize(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    FittedBoard(board = boardA, onCardClick = onCardClickA)
                }
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(72.dp),
                    contentAlignment = Alignment.Center
                ) {
                    centerContent()
                }
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    FittedBoard(board = boardB, onCardClick = onCardClickB)
                }
            }
        }
    }
}

@Composable
private fun FittedBoard(
    board: TpBoard,
    onCardClick: (Int) -> Unit
) {
    BoxWithConstraints(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        val spec = resolveOptimalBoardGrid(
            cardCount = board.cards.size,
            availableWidth = maxWidth,
            availableHeight = maxHeight,
            maxColumns = 6,
            minCardWidth = 26.dp
        )
        val rowsChunked = board.cards.withIndex().chunked(spec.columns)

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
                            forceReveal = false,
                            onClick = { onCardClick(index) }
                        )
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
    forceReveal: Boolean,
    onClick: () -> Unit
) {
    val revealed = card.isFaceUp || card.isMatched || forceReveal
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
        (minSidePx * 0.44f).toSp().value.coerceIn(14f, 34f).sp
    }

    val shape = RoundedCornerShape(14.dp)
    val cardBg = when {
        card.isMatched -> Brush.linearGradient(
            listOf(Color(0xFF10B981).copy(alpha = 0.28f), Color(0xFF059669).copy(alpha = 0.18f))
        )
        revealed -> Brush.linearGradient(
            listOf(Color(0xFF312E81).copy(alpha = 0.92f), Color(0xFF1E1B4B).copy(alpha = 0.92f))
        )
        else -> Brush.linearGradient(
            listOf(Color(0xFF241B4C).copy(alpha = 0.86f), Color(0xFF161133).copy(alpha = 0.86f))
        )
    }
    val borderColor = when {
        card.isMatched -> Color(0xFF34D399).copy(alpha = 0.65f)
        revealed -> Color(0xFF67E8F9).copy(alpha = 0.55f)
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
                enabled = !card.isMatched && !forceReveal,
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
            Text(
                text = "\u2726",
                color = Color(0xFF67E8F9).copy(alpha = 0.85f),
                fontSize = 14.sp,
                fontWeight = FontWeight.Black
            )
        }
    }
}
