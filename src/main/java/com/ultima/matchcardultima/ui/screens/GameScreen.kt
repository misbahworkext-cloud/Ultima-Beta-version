package com.ultima.matchcardultima.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandHorizontally
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkHorizontally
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
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ultima.matchcardultima.model.CardItem
import com.ultima.matchcardultima.model.GameUiState
import com.ultima.matchcardultima.model.LevelConfig
import com.ultima.matchcardultima.model.PowerUpCosts
import com.ultima.matchcardultima.model.ScreenRoute
import com.ultima.matchcardultima.model.StageTwoLevels
import com.ultima.matchcardultima.viewmodel.GameViewModel

private data class LevelVisualTheme(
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

private val LEVEL_THEMES = listOf(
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
        icons = listOf("🤖", "🍌", "👽", "☁️", "🐱", "🦄", "🍩", "🐸", "🚀", "💎")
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
        icons = listOf("🔥", "☀️", "🌋", "🐉", "🦊", "👑", "⚡", "🧨", "🦁", "🏮")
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
        icons = listOf("🍀", "🐸", "🦋", "🌿", "🍃", "🐢", "🌵", "🦚", "🥝", "🌱")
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
        icons = listOf("🌙", "🌟", "🪐", "☄️", "❄️", "🛸", "🔭", "🌌", "⭐", "🧊")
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
        icons = listOf("👑", "🔮", "⚔️", "🛡️", "🎲", "🎯", "🏆", "💠", "🗝️", "⚜️")
    )
)

private fun themeForLevel(levelNumber: Int): LevelVisualTheme {
    val index = ((levelNumber - 1).coerceAtLeast(0)) % LEVEL_THEMES.size
    return LEVEL_THEMES[index]
}

private sealed interface LevelMapEntry {
    data class RealLevel(val config: LevelConfig) : LevelMapEntry
    data class CloudFiller(val index: Int) : LevelMapEntry
}

@Composable
fun GameScreen(viewModel: GameViewModel) {
    val state = viewModel.uiState
    when (state.currentScreen) {
        ScreenRoute.HOME -> UltimaHomeScreen(state = state, viewModel = viewModel)
        ScreenRoute.LEVELS -> UltimaLevelsScreen(state = state, viewModel = viewModel)
        ScreenRoute.SHOP -> UltimaShopScreen(state = state, viewModel = viewModel)
        ScreenRoute.GAME -> UltimaBoardScreen(state = state, viewModel = viewModel)
        ScreenRoute.LEADERBOARD -> UltimaLeaderboardScreen(state = state, viewModel = viewModel)
    }
}

@Composable
private fun UltimaLevelsScreen(
    state: GameUiState,
    viewModel: GameViewModel
) {
    val completedAndUnlockedLevels = remember(state.unlockedLevel) {
        StageTwoLevels.levels.filter { it.levelNumber <= state.unlockedLevel }
    }
    val cappedLockedLevels = remember(state.unlockedLevel) {
        StageTwoLevels.levels
            .filter { it.levelNumber > state.unlockedLevel }
            .take(25)
    }

    val columns = 5
    val baseEntries: List<LevelMapEntry> = remember(completedAndUnlockedLevels, cappedLockedLevels) {
        completedAndUnlockedLevels.map { LevelMapEntry.RealLevel(it) } +
                cappedLockedLevels.map { LevelMapEntry.RealLevel(it) }
    }

    val totalCellsNeeded = ((baseEntries.size + columns - 1) / columns).coerceAtLeast(1) * columns
    val fillerCount = (totalCellsNeeded - baseEntries.size).coerceAtLeast(0)
    val displayEntries: List<LevelMapEntry> = remember(baseEntries, fillerCount) {
        baseEntries + (0 until fillerCount).map { LevelMapEntry.CloudFiller(it) }
    }
    val rows = displayEntries.chunked(columns)

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        Color(0xFF3B1D78),
                        Color(0xFF1E1B4B),
                        Color(0xFF0B1020)
                    )
                )
            )
            .statusBarsPadding()
            .padding(horizontal = 16.dp, vertical = 14.dp)
    ) {
        Column(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                TopCircleButton(onClick = { viewModel.openHome() }) {
                    Text("←", color = Color.White, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                }

                Text(
                    text = "LEVELS",
                    color = Color.White,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Black,
                    letterSpacing = 1.5.sp
                )

                HudPill(text = "🪙 ${state.coins}", highlight = true)
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                rows.forEach { rowItems ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        rowItems.forEach { entry ->
                            when (entry) {
                                is LevelMapEntry.RealLevel -> {
                                    val level = entry.config
                                    val stars = state.levelStars[level.levelNumber] ?: 0
                                    val isCompleted = stars > 0
                                    val isPlaying = level.levelNumber == state.unlockedLevel && !isCompleted
                                    val isUnlocked = level.levelNumber <= state.unlockedLevel

                                    LevelGridCell(
                                        level = level,
                                        stars = stars,
                                        isCompleted = isCompleted,
                                        isPlaying = isPlaying,
                                        isUnlocked = isUnlocked,
                                        onClick = {
                                            if (isUnlocked) {
                                                viewModel.startPlay(level.levelNumber)
                                            }
                                        },
                                        modifier = Modifier
                                            .weight(1f)
                                            .aspectRatio(0.95f)
                                    )
                                }

                                is LevelMapEntry.CloudFiller -> {
                                    CloudedFillerCell(
                                        modifier = Modifier
                                            .weight(1f)
                                            .aspectRatio(0.95f)
                                    )
                                }
                            }
                        }
                    }
                }
            }

            UltimaBottomDrawer(
                currentScreen = ScreenRoute.LEVELS,
                viewModel = viewModel
            )
        }
    }
}

@Composable
private fun CloudedFillerCell(modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(16.dp))
            .background(
                Brush.verticalGradient(
                    listOf(
                        Color.White.copy(alpha = 0.06f),
                        Color(0xFF0B1020).copy(alpha = 0.55f)
                    )
                )
            )
            .border(1.dp, Color.White.copy(alpha = 0.08f), RoundedCornerShape(16.dp)),
        contentAlignment = Alignment.Center
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color(0xFF0E1326).copy(alpha = 0.65f))
                .blur(14.dp)
        )
        Text(
            text = "☁️",
            fontSize = 16.sp,
            modifier = Modifier.alpha(0.42f)
        )
    }
}

@Composable
private fun LevelGridCell(
    level: LevelConfig,
    stars: Int,
    isCompleted: Boolean,
    isPlaying: Boolean,
    isUnlocked: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val cardBg = when {
        isCompleted -> Brush.verticalGradient(listOf(Color(0xFF10B981), Color(0xFF047857)))
        isPlaying -> Brush.verticalGradient(listOf(Color(0xFFFACC15), Color(0xFFCA8A04)))
        isUnlocked -> Brush.verticalGradient(listOf(Color(0xFF4F46E5), Color(0xFF312E81)))
        else -> Brush.verticalGradient(listOf(Color.White.copy(alpha = 0.08f), Color.White.copy(alpha = 0.03f)))
    }
    val borderColor = when {
        isCompleted -> Color(0xFF6EE7B7)
        isPlaying -> Color(0xFFFEF08A)
        isUnlocked -> Color.White.copy(alpha = 0.25f)
        else -> Color.White.copy(alpha = 0.12f)
    }
    val numberColor = when {
        isPlaying -> Color(0xFF14102B)
        else -> Color.White
    }

    Box(
        modifier = modifier
            .clip(RoundedCornerShape(16.dp))
            .background(cardBg)
            .border(1.2.dp, borderColor, RoundedCornerShape(16.dp))
            .clickable(enabled = isUnlocked, onClick = onClick)
    ) {
        if (!isUnlocked) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color(0xFF090D1A).copy(alpha = 0.58f))
                    .blur(12.dp)
            )
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(4.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Text(
                    text = "🔒",
                    fontSize = 15.sp,
                    modifier = Modifier.alpha(0.75f)
                )
                Text(
                    text = "${level.levelNumber}",
                    color = Color.White.copy(alpha = 0.45f),
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        } else {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 4.dp, vertical = 6.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Text(
                    text = "${level.levelNumber}",
                    color = numberColor,
                    fontSize = 17.sp,
                    fontWeight = FontWeight.Black
                )
                if (isCompleted) {
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = "★".repeat(stars.coerceIn(0, 3)) + "☆".repeat((3 - stars).coerceAtLeast(0)),
                        color = Color(0xFFFEF08A),
                        fontSize = 9.sp,
                        maxLines = 1
                    )
                }
            }
        }
    }
}

@Composable
private fun UltimaShopScreen(
    state: GameUiState,
    viewModel: GameViewModel
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        Color(0xFF3B1D78),
                        Color(0xFF1E1B4B),
                        Color(0xFF0B1020)
                    )
                )
            )
            .statusBarsPadding()
            .padding(horizontal = 16.dp, vertical = 14.dp)
    ) {
        Column(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    TopCircleButton(onClick = { viewModel.openHome() }) {
                        Text("←", color = Color.White, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                    }
                    Text(
                        text = "POWER SHOP",
                        color = Color.White,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Black,
                        letterSpacing = 1.5.sp
                    )
                    HudPill(text = "🪙 ${state.coins}", highlight = true)
                }

                if (state.shopMessage != null) {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = Color.White.copy(alpha = 0.08f),
                        modifier = Modifier
                            .fillMaxWidth()
                            .border(1.dp, Color(0xFFFDE68A).copy(alpha = 0.45f), RoundedCornerShape(12.dp))
                    ) {
                        Text(
                            text = state.shopMessage,
                            color = Color(0xFFFDE68A),
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.padding(vertical = 10.dp, horizontal = 14.dp)
                        )
                    }
                }

                ShopItemRow(
                    icon = "👁️",
                    name = "Peek",
                    desc = "Briefly reveals face-down cards to memorize pairs.",
                    owned = state.peekCount,
                    price = PowerUpCosts.PEEK,
                    canAfford = state.coins >= PowerUpCosts.PEEK,
                    onBuy = { viewModel.buyPeek() }
                )

                ShopItemRow(
                    icon = "💡",
                    name = "Hint",
                    desc = "Highlights an unmatched pair with a golden glow.",
                    owned = state.hintCount,
                    price = PowerUpCosts.HINT,
                    canAfford = state.coins >= PowerUpCosts.HINT,
                    onBuy = { viewModel.buyHint() }
                )

                ShopItemRow(
                    icon = "🛡️",
                    name = "Shield",
                    desc = "Protects your combo streak on your next missed pair.",
                    owned = state.shieldCount,
                    price = PowerUpCosts.SHIELD,
                    canAfford = state.coins >= PowerUpCosts.SHIELD,
                    onBuy = { viewModel.buyShield() }
                )
            }

            UltimaBottomDrawer(
                currentScreen = ScreenRoute.SHOP,
                viewModel = viewModel
            )
        }
    }
}

@Composable
private fun ShopItemRow(
    icon: String,
    name: String,
    desc: String,
    owned: Int,
    price: Int,
    canAfford: Boolean,
    onBuy: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(18.dp),
        color = Color.White.copy(alpha = 0.07f),
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, Color.White.copy(alpha = 0.14f), RoundedCornerShape(18.dp))
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.weight(1f)
            ) {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = Color.White.copy(alpha = 0.10f),
                    modifier = Modifier.size(46.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Text(text = icon, fontSize = 22.sp)
                    }
                }
                Spacer(modifier = Modifier.width(12.dp))
                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = name,
                            color = Color.White,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.ExtraBold
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        HudPill(text = "x$owned", highlight = false)
                    }
                    Text(
                        text = desc,
                        color = Color.White.copy(alpha = 0.72f),
                        fontSize = 12.sp
                    )
                }
            }

            Spacer(modifier = Modifier.width(10.dp))

            Button(
                onClick = onBuy,
                enabled = canAfford,
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color(0xFFFCD34D),
                    contentColor = Color(0xFF140D26),
                    disabledContainerColor = Color.White.copy(alpha = 0.08f),
                    disabledContentColor = Color.White.copy(alpha = 0.35f)
                ),
                shape = RoundedCornerShape(12.dp),
                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp)
            ) {
                Text(
                    text = "$price 🪙",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.ExtraBold
                )
            }
        }
    }
}

@Composable
private fun UltimaBoardScreen(
    state: GameUiState,
    viewModel: GameViewModel
) {
    val haptics = LocalHapticFeedback.current
    val levelTheme = remember(state.currentLevel) { themeForLevel(state.currentLevel) }
    var isPaused by remember(state.currentLevel) { mutableStateOf(false) }

    LaunchedEffect(state.moves, state.cards) {
        val matchedCount = state.cards.count { it.isMatched }
        if (matchedCount > 0 && state.moves > 0 && state.soundAndHapticsEnabled) {
            haptics.performHapticFeedback(HapticFeedbackType.LongPress)
        }
    }

    val themedCards = remember(state.cards, levelTheme) {
        val uniqueSymbols = state.cards.map { it.symbol }.distinct()
        val symbolToIcon = uniqueSymbols.mapIndexed { idx, sym ->
            sym to levelTheme.icons[idx % levelTheme.icons.size]
        }.toMap()

        state.cards.map { card ->
            card.copy(symbol = symbolToIcon[card.symbol] ?: card.symbol)
        }
    }

    val safeCols = state.columns.coerceAtLeast(1)
    val cardRows = remember(themedCards, safeCols) { themedCards.chunked(safeCols) }

    val infiniteTransition = rememberInfiniteTransition(label = "ambientOrbs")
    val orbOffsetY by infiniteTransition.animateFloat(
        initialValue = -14f,
        targetValue = 14f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 4800, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "orbY"
    )
    val orbOffsetX by infiniteTransition.animateFloat(
        initialValue = -10f,
        targetValue = 10f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 5600, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "orbX"
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        levelTheme.bgTop,
                        levelTheme.bgMid,
                        levelTheme.bgBottom
                    )
                )
            )
    ) {
        Box(
            modifier = Modifier
                .offset(x = (-48 + orbOffsetX).dp, y = (48 + orbOffsetY).dp)
                .size(220.dp)
                .clip(CircleShape)
                .background(levelTheme.orbPrimary.copy(alpha = 0.18f))
                .blur(64.dp)
        )
        Box(
            modifier = Modifier
                .align(Alignment.CenterEnd)
                .offset(x = 40.dp, y = (-orbOffsetY).dp)
                .size(230.dp)
                .clip(CircleShape)
                .background(levelTheme.orbSecondary.copy(alpha = 0.14f))
                .blur(70.dp)
        )

        if (isPaused && !state.isLevelComplete) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = 0.52f))
                    .clickable { isPaused = false }
            )
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                TopCircleButton(
                    onClick = {
                        isPaused = false
                        viewModel.openHome()
                    }
                ) {
                    Text(
                        text = "⌂",
                        color = Color.White,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold
                    )
                }

                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    HudPill(text = "Lv ${state.currentLevel}", highlight = false)
                    HudPill(
                        text = if (state.isTwoPlayerMode) "P${state.currentPlayer}" else "👣 ${state.moves}",
                        highlight = false
                    )
                    HudPill(text = "🪙 ${state.coins}", highlight = true)
                }

                Row(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    AnimatedVisibility(
                        visible = isPaused,
                        enter = expandHorizontally(expandFrom = Alignment.End) + fadeIn(),
                        exit = shrinkHorizontally(shrinkTowards = Alignment.End) + fadeOut()
                    ) {
                        TopCircleButton(
                            onClick = {
                                isPaused = false
                                viewModel.restartLevel()
                            }
                        ) {
                            Text(
                                text = "↺",
                                color = Color.White,
                                fontSize = 18.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }

                    TopCircleButton(
                        onClick = {
                            if (!state.isLevelComplete) {
                                isPaused = !isPaused
                            }
                        }
                    ) {
                        Text(
                            text = if (isPaused) "▶" else "❚❚",
                            color = Color.White,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.ExtraBold
                        )
                    }
                }
            }

            // Fixed-height Two Player turn strip so board rows never jump or elongate
            if (state.isTwoPlayerMode) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(34.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    HudPill(
                        text = "P1: ${state.playerOneScore}",
                        highlight = state.currentPlayer == 1
                    )
                    Text(
                        text = "Player ${state.currentPlayer}'s Turn",
                        color = Color(0xFFFDE68A),
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1
                    )
                    HudPill(
                        text = "P2: ${state.playerTwoScore}",
                        highlight = state.currentPlayer == 2
                    )
                }
            }

            // Board container using aspectRatio(0.85f) on tiles so cards stay crisp & square-ish
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(26.dp))
                    .background(Color.White.copy(alpha = 0.05f))
                    .border(1.dp, Color.White.copy(alpha = 0.12f), RoundedCornerShape(26.dp))
                    .padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                cardRows.forEach { rowCards ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        rowCards.forEach { card ->
                            ThemedCardTile(
                                card = card,
                                theme = levelTheme,
                                forceReveal = state.isPeeking,
                                enabled = !isPaused && !state.isCheckingMatch && !state.isLevelComplete && !state.isPeeking,
                                onClick = {
                                    viewModel.onCardClicked(card.id)
                                },
                                modifier = Modifier
                                    .weight(1f)
                                    .aspectRatio(0.85f)
                            )
                        }
                        repeat(safeCols - rowCards.size) {
                            Spacer(
                                modifier = Modifier
                                    .weight(1f)
                                    .aspectRatio(0.85f)
                            )
                        }
                    }
                }
            }

            if (state.powerUpMessage != null) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = Color.Black.copy(alpha = 0.45f),
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(1.dp, Color.White.copy(alpha = 0.15f), RoundedCornerShape(12.dp))
                ) {
                    Text(
                        text = state.powerUpMessage,
                        color = Color(0xFFFDE68A),
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.weight(1f))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp, Alignment.CenterHorizontally),
                verticalAlignment = Alignment.CenterVertically
            ) {
                BottomPowerSlot(
                    emoji = "👁️",
                    count = state.peekCount,
                    active = state.isPeeking,
                    enabled = !isPaused && !state.isLevelComplete,
                    onClick = { viewModel.usePeekPowerUp() }
                )
                BottomPowerSlot(
                    emoji = "💡",
                    count = state.hintCount,
                    active = false,
                    enabled = !isPaused && !state.isLevelComplete,
                    onClick = { viewModel.useHintPowerUp() }
                )
                BottomPowerSlot(
                    emoji = "🛡️",
                    count = state.shieldCount,
                    active = state.hasShield,
                    enabled = !isPaused && !state.isLevelComplete,
                    onClick = { viewModel.useShieldPowerUp() }
                )
            }

            UltimaBottomDrawer(
                currentScreen = ScreenRoute.GAME,
                viewModel = viewModel
            )
        }

        if (state.isLevelComplete) {
            val winnerText = when {
                !state.isTwoPlayerMode -> null
                state.playerOneScore > state.playerTwoScore -> "🏆 Player 1 Wins!"
                state.playerTwoScore > state.playerOneScore -> "🏆 Player 2 Wins!"
                else -> "🤝 It's a Tie!"
            }

            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = 0.62f))
                    .padding(24.dp),
                contentAlignment = Alignment.Center
            ) {
                Card(
                    shape = RoundedCornerShape(26.dp),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFF14102B)),
                    elevation = CardDefaults.cardElevation(defaultElevation = 14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(1.dp, Color.White.copy(alpha = 0.16f), RoundedCornerShape(26.dp))
                ) {
                    Column(
                        modifier = Modifier.padding(22.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text(
                            text = winnerText ?: if (state.isAllLevelsComplete) "All 50 Cleared!" else "Level Complete!",
                            color = Color(0xFFFCD34D),
                            fontSize = 24.sp,
                            fontWeight = FontWeight.Black
                        )
                        Text(
                            text = "⭐".repeat(state.lastEarnedStars) + "☆".repeat(3 - state.lastEarnedStars),
                            fontSize = 30.sp
                        )
                        Text(
                            text = if (state.isTwoPlayerMode) {
                                "P1: ${state.playerOneScore} • P2: ${state.playerTwoScore}"
                            } else {
                                "Finished in ${state.moves} moves"
                            },
                            color = Color.White.copy(alpha = 0.78f),
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Medium
                        )
                        Text(
                            text = "🪙 +${state.lastEarnedCoins} coins earned!",
                            color = Color(0xFFFDE68A),
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold
                        )

                        Spacer(modifier = Modifier.height(4.dp))

                        Button(
                            onClick = { viewModel.nextLevel() },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = levelTheme.orbPrimary,
                                contentColor = Color.White
                            ),
                            shape = RoundedCornerShape(16.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(50.dp)
                        ) {
                            Text(
                                text = if (state.isAllLevelsComplete) "Play Again" else "Next Level",
                                fontSize = 15.sp,
                                fontWeight = FontWeight.ExtraBold
                            )
                        }

                        TextButton(onClick = { viewModel.openHome() }) {
                            Text(
                                text = "Back to Home",
                                color = Color.White.copy(alpha = 0.7f),
                                fontSize = 13.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun HudPill(
    text: String,
    highlight: Boolean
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
private fun TopCircleButton(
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
private fun BottomPowerSlot(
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
            modifier = Modifier.alpha(if (count > 0 || active) 1f else 0.55f)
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
private fun ThemedCardTile(
    card: CardItem,
    theme: LevelVisualTheme,
    forceReveal: Boolean,
    enabled: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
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
                    fontSize = 28.sp,
                    modifier = Modifier.graphicsLayer { rotationY = 180f }
                )
            } else {
                Text(
                    text = if (card.isHinted) "💡" else "✦",
                    fontSize = if (card.isHinted) 20.sp else 18.sp,
                    color = if (card.isHinted) Color(0xFFFCD34D) else Color.White.copy(alpha = 0.35f)
                )
            }
        }
    }
}