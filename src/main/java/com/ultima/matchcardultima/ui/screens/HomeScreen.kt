package com.ultima.matchcardultima.ui.screens

import android.content.Context
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.StartOffset
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import com.ultima.matchcardultima.model.GameUiState
import com.ultima.matchcardultima.model.ScreenRoute
import com.ultima.matchcardultima.viewmodel.GameViewModel
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.text.NumberFormat
import java.util.Locale
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

// ============================================================================
// 1. CONFIG, PREFS & DATA
// ============================================================================
private const val PROFILE_PREFS_NAME = "ultima_profile_prefs"
private const val KEY_PROFILE_NAME = "profile_nickname"
private const val KEY_PROFILE_AVATAR = "profile_avatar"

private enum class HomeSubView {
    MAIN,
    SETTINGS,
    PROFILE,
    DAILY_CHALLENGE
}

// Which launch animation is currently playing over the screen.
private enum class LaunchMode {
    NONE,
    SOLO,   // START / CONTINUE: immersive layered wipe
    DUEL    // TWO PLAYER: zoom with sonar pings + VS avatars
}

private data class DrawerNavItem(
    val id: String,
    val label: String,
    val emoji: String
)

private data class LeaderboardRowData(
    val avatar: String,
    val name: String,
    val score: Int
)

private data class AchievementEntry(
    val emoji: String,
    val name: String,
    val desc: String,
    val coins: Int,
    val unlocked: Boolean
)

private data class SceneMascot(
    val emoji: String,
    val leftFraction: Float,
    val topFraction: Float,
    val sizeSp: Int,
    val durationMs: Int
)

private val LEVEL_THEMES = listOf(
    "Shadow Meadow",
    "Astral Violet",
    "Solar Ember",
    "Emerald Grove",
    "Deep Cosmos",
    "Royal Arcane"
)

private fun themeForLevel(level: Int): String {
    val safeIndex = ((level.coerceAtLeast(1) - 1) % LEVEL_THEMES.size)
    return LEVEL_THEMES[safeIndex]
}

private val DRAWER_ITEMS = listOf(
    DrawerNavItem("home", "Home", "🏠"),
    DrawerNavItem("daily", "Daily Challenge", "📅"),
    DrawerNavItem("shop", "Shop", "🛍️"),
    DrawerNavItem("board", "Leaderboard", "🥇")
)

private val BOARD_DRAWER_ITEMS = listOf(
    DrawerNavItem("leaderboard", "Leaderboard", "🥇"),
    DrawerNavItem("achievements", "Achievements", "🏆")
)

private val LEADERBOARD_DATA: Map<String, List<LeaderboardRowData>> = mapOf(
    "Daily" to listOf(
        LeaderboardRowData("🐼", "PandaKing", 4820),
        LeaderboardRowData("🦊", "Guest_7042", 4310),
        LeaderboardRowData("🐸", "HopMaster", 3950),
        LeaderboardRowData("🤖", "CircuitSam", 3410),
        LeaderboardRowData("🦄", "StarLulu", 2870)
    ),
    "Weekly" to listOf(
        LeaderboardRowData("🦄", "StarLulu", 21500),
        LeaderboardRowData("🐼", "PandaKing", 19800),
        LeaderboardRowData("🐸", "HopMaster", 15400),
        LeaderboardRowData("🦊", "Guest_7042", 13250),
        LeaderboardRowData("🍩", "DollyDunk", 11900)
    ),
    "All-time" to listOf(
        LeaderboardRowData("🐸", "HopMaster", 98400),
        LeaderboardRowData("🦄", "StarLulu", 91200),
        LeaderboardRowData("🤖", "CircuitSam", 87600),
        LeaderboardRowData("🐼", "PandaKing", 64300),
        LeaderboardRowData("🦊", "Guest_7042", 45100)
    )
)

private val ACHIEVEMENTS = listOf(
    AchievementEntry("🃏", "First Match", "Match your first pair", 20, true),
    AchievementEntry("🧠", "Perfect Memory", "3 stars with zero mistakes", 50, true),
    AchievementEntry("⚡", "Speed Master", "Win a level in under 30s", 40, false),
    AchievementEntry("🪙", "Coin Collector", "Collect 1000 coins total", 60, false),
    AchievementEntry("🗺️", "Level Explorer", "Complete 10 levels", 50, true),
    AchievementEntry("📅", "Daily Champion", "5 daily challenges in a row", 80, false),
    AchievementEntry("👑", "Ultima Master", "Complete every level", 200, false)
)

private val AVATAR_CHOICES = listOf("🦊", "🐉", "🦄", "🤖", "🦁", "🌙", "💎", "🔥")

private val SCENE_CHARACTERS = listOf(
    SceneMascot("🤖", 0.19f, 0.08f, 34, 9000),
    SceneMascot("🍌", 0.74f, 0.06f, 28, 11000),
    SceneMascot("👽", 0.21f, 0.55f, 28, 10000),
    SceneMascot("🦄", 0.78f, 0.51f, 32, 12000),
    SceneMascot("🐸", 0.28f, 0.80f, 26, 9500),
    SceneMascot("☁️", 0.64f, 0.78f, 32, 13000)
)

// ============================================================================
// 2. LIFECYCLE MUSIC GUARD, BACKDROPS, ICONS & SHARED PIECES
// ============================================================================
@Composable
fun MusicBackgroundLifecycleObserver(
    musicEnabled: Boolean,
    onSetMusicEnabled: (Boolean) -> Unit
) {
    val lifecycleOwner = LocalLifecycleOwner.current
    var wasPlayingBeforeBackground by rememberSaveable { mutableStateOf(false) }

    DisposableEffect(lifecycleOwner, musicEnabled) {
        val observer = LifecycleEventObserver { _, event ->
            when (event) {
                Lifecycle.Event.ON_PAUSE, Lifecycle.Event.ON_STOP -> {
                    if (musicEnabled) {
                        wasPlayingBeforeBackground = true
                        onSetMusicEnabled(false)
                    }
                }
                Lifecycle.Event.ON_START -> {
                    if (wasPlayingBeforeBackground) {
                        wasPlayingBeforeBackground = false
                        onSetMusicEnabled(true)
                    }
                }
                else -> Unit
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
        }
    }
}

@Composable
private fun UltimaSceneBackdrop() {
    val transition = rememberInfiniteTransition(label = "backdropOrbMotion")
    val orbOneDrift by transition.animateFloat(
        initialValue = -26f,
        targetValue = 26f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 7000, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "orbOneDrift"
    )
    val orbTwoDrift by transition.animateFloat(
        initialValue = 20f,
        targetValue = -20f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 8200, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "orbTwoDrift"
    )
    val orbThreeDrift by transition.animateFloat(
        initialValue = -14f,
        targetValue = 14f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 9500, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "orbThreeDrift"
    )

    Box(modifier = Modifier.fillMaxSize()) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            drawRect(
                brush = Brush.radialGradient(
                    colors = listOf(
                        Color(0xFF34186B),
                        Color(0xFF17143B),
                        Color(0xFF0A0E1E)
                    ),
                    center = Offset(size.width * 0.42f, size.height * 0.04f),
                    radius = size.maxDimension * 1.15f
                )
            )
            drawRect(
                brush = Brush.radialGradient(
                    colorStops = arrayOf(
                        0.0f to Color.Transparent,
                        0.60f to Color.Transparent,
                        1.0f to Color.Black.copy(alpha = 0.42f)
                    ),
                    center = Offset(size.width * 0.5f, size.height * 0.5f),
                    radius = size.maxDimension * 0.75f
                )
            )
        }

        Box(
            modifier = Modifier
                .offset(x = (-70).dp, y = (60 + orbOneDrift).dp)
                .size(300.dp)
                .clip(CircleShape)
                .background(Color(0xFFD946EF).copy(alpha = 0.13f))
                .blur(85.dp)
        )
        Box(
            modifier = Modifier
                .align(Alignment.CenterEnd)
                .offset(x = 64.dp, y = orbTwoDrift.dp)
                .size(320.dp)
                .clip(CircleShape)
                .background(Color(0xFF22D3EE).copy(alpha = 0.10f))
                .blur(88.dp)
        )
        Box(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .offset(y = 80.dp + orbThreeDrift.dp)
                .size(280.dp)
                .clip(CircleShape)
                .background(Color(0xFF7C3AED).copy(alpha = 0.12f))
                .blur(90.dp)
        )
    }
}

@Composable
private fun ProfileAuroraBackdrop() {
    val transition = rememberInfiniteTransition(label = "profileAuroraMotion")
    val tealDrift by transition.animateFloat(
        initialValue = -18f,
        targetValue = 18f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 6800, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "profileTealDrift"
    )
    val skyDrift by transition.animateFloat(
        initialValue = 18f,
        targetValue = -18f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 7600, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "profileSkyDrift"
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        Color(0xFF0B2536),
                        Color(0xFF101F36),
                        Color(0xFF070C18)
                    )
                )
            )
    ) {
        Box(
            modifier = Modifier
                .align(Alignment.TopEnd)
                .offset(x = 44.dp, y = (24 + tealDrift).dp)
                .size(260.dp)
                .clip(CircleShape)
                .background(Color(0xFF14B8A6).copy(alpha = 0.18f))
                .blur(76.dp)
        )
        Box(
            modifier = Modifier
                .align(Alignment.BottomStart)
                .offset(x = (-48).dp, y = (-24 + skyDrift).dp)
                .size(280.dp)
                .clip(CircleShape)
                .background(Color(0xFF38BDF8).copy(alpha = 0.15f))
                .blur(80.dp)
        )
    }
}

// Each mascot drifts on its OWN clock, with a soft glow halo and slow rotation.
@Composable
private fun DriftingMascot(
    mascot: SceneMascot,
    index: Int,
    areaWidth: Dp,
    areaHeight: Dp
) {
    val transition = rememberInfiniteTransition(label = "mascotMotion_$index")
    val driftX by transition.animateFloat(
        initialValue = -10f,
        targetValue = 10f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = mascot.durationMs, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "mascotDriftX"
    )
    val driftY by transition.animateFloat(
        initialValue = -14f,
        targetValue = 14f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = (mascot.durationMs * 4) / 5, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "mascotDriftY"
    )
    val rotation by transition.animateFloat(
        initialValue = -4f,
        targetValue = 4f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = mascot.durationMs * 2, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "mascotRotation"
    )

    val sign = if (index % 2 == 0) 1f else -1f

    Box(
        modifier = Modifier
            .offset(
                x = areaWidth * mascot.leftFraction + (driftX * sign).dp,
                y = areaHeight * mascot.topFraction + (driftY * sign).dp
            )
    ) {
        Box(
            modifier = Modifier
                .size((mascot.sizeSp + 26).dp)
                .offset(x = (-9).dp, y = (-7).dp)
                .clip(CircleShape)
                .background(Color(0xFFA78BFA).copy(alpha = 0.10f))
                .blur(14.dp)
        )
        Text(
            text = mascot.emoji,
            fontSize = mascot.sizeSp.sp,
            modifier = Modifier
                .graphicsLayer { rotationZ = rotation * sign }
                .alpha(0.42f)
                .blur(0.5.dp)
        )
    }
}

@Composable
private fun HomeSettingsIcon(modifier: Modifier = Modifier) {
    Canvas(modifier = modifier.size(20.dp)) {
        val center = Offset(size.width / 2f, size.height / 2f)
        val outerR = size.minDimension * 0.36f
        val innerR = size.minDimension * 0.24f
        val holeR = size.minDimension * 0.12f
        val teeth = 8
        val step = (2.0 * PI) / teeth
        val halfTooth = step * 0.22

        val path = Path()
        for (i in 0 until teeth) {
            val baseAngle = i * step - PI / 2.0
            val a1 = baseAngle - halfTooth * 1.35
            val a2 = baseAngle - halfTooth * 0.75
            val a3 = baseAngle + halfTooth * 0.75
            val a4 = baseAngle + halfTooth * 1.35

            val p1 = Offset(center.x + (innerR * cos(a1)).toFloat(), center.y + (innerR * sin(a1)).toFloat())
            val p2 = Offset(center.x + (outerR * cos(a2)).toFloat(), center.y + (outerR * sin(a2)).toFloat())
            val p3 = Offset(center.x + (outerR * cos(a3)).toFloat(), center.y + (outerR * sin(a3)).toFloat())
            val p4 = Offset(center.x + (innerR * cos(a4)).toFloat(), center.y + (innerR * sin(a4)).toFloat())

            if (i == 0) path.moveTo(p1.x, p1.y) else path.lineTo(p1.x, p1.y)
            path.lineTo(p2.x, p2.y)
            path.lineTo(p3.x, p3.y)
            path.lineTo(p4.x, p4.y)
        }
        path.close()

        val strokeColor = Color.White.copy(alpha = 0.88f)
        drawPath(
            path = path,
            color = strokeColor,
            style = Stroke(width = 1.8.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)
        )
        drawCircle(
            color = strokeColor,
            radius = holeR,
            center = center,
            style = Stroke(width = 1.8.dp.toPx())
        )
    }
}

@Composable
private fun HomePlayTriangleIcon(modifier: Modifier = Modifier) {
    Canvas(modifier = modifier.size(20.dp)) {
        val w = size.width
        val h = size.height
        val path = Path().apply {
            moveTo(w * 0.30f, h * 0.20f)
            lineTo(w * 0.82f, h * 0.50f)
            lineTo(w * 0.30f, h * 0.80f)
            close()
        }
        drawPath(path = path, color = Color(0xFF0A1F1A))
    }
}

@Composable
private fun HomeIconButton(
    onClick: () -> Unit,
    content: @Composable () -> Unit
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (isPressed) 0.95f else 1f,
        animationSpec = tween(120),
        label = "homeIconScale"
    )

    Surface(
        shape = CircleShape,
        color = Color.White.copy(alpha = if (isPressed) 0.18f else 0.09f),
        modifier = Modifier
            .size(40.dp)
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .border(1.dp, Color.White.copy(alpha = 0.12f), CircleShape)
            .clip(CircleShape)
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                onClick = onClick
            )
    ) {
        Box(contentAlignment = Alignment.Center) {
            content()
        }
    }
}

@Composable
private fun HomeCoinPill(coins: Int) {
    Row(
        modifier = Modifier
            .clip(CircleShape)
            .background(Color(0xFF3E311D).copy(alpha = 0.85f))
            .border(1.dp, Color(0xFFFBBF24).copy(alpha = 0.28f), CircleShape)
            .padding(horizontal = 12.dp, vertical = 7.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Box(
            modifier = Modifier
                .size(16.dp)
                .clip(CircleShape)
                .background(Color(0xFFFBBF24)),
            contentAlignment = Alignment.Center
        ) {
            Box(
                modifier = Modifier
                    .size(10.dp)
                    .border(1.5.dp, Color(0xFFB45309), CircleShape)
            )
        }
        Text(
            text = coins.toString(),
            color = Color(0xFFFDE68A),
            fontSize = 12.sp,
            fontWeight = FontWeight.Bold,
            maxLines = 1
        )
    }
}

@Composable
private fun HomeStatChip(
    emoji: String,
    value: String,
    accent: Boolean = false
) {
    Box(
        modifier = Modifier
            .clip(CircleShape)
            .background(
                if (accent) Color(0xFFFCD34D).copy(alpha = 0.15f)
                else Color.White.copy(alpha = 0.10f)
            )
            .border(
                width = 1.dp,
                color = if (accent) Color(0xFFFDE68A).copy(alpha = 0.30f)
                else Color.White.copy(alpha = 0.12f),
                shape = CircleShape
            )
            .padding(horizontal = 12.dp, vertical = 7.dp)
    ) {
        Text(
            text = "$emoji $value",
            color = if (accent) Color(0xFFFDE68A) else Color.White.copy(alpha = 0.90f),
            fontSize = 12.sp,
            fontWeight = FontWeight.Bold,
            maxLines = 1
        )
    }
}

@Composable
private fun HomeLogo() {
    val ultimaGradientText = remember {
        buildAnnotatedString {
            val letters = listOf(
                "U" to Color(0xFFFBBF24),
                "L" to Color(0xFFF59E0B),
                "T" to Color(0xFFF87171),
                "I" to Color(0xFFEC4899),
                "M" to Color(0xFFA78BFA),
                "A" to Color(0xFFC4B5FD)
            )
            letters.forEach { (char, color) ->
                withStyle(SpanStyle(color = color)) {
                    append(char)
                }
            }
        }
    }

    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            text = "MATCH CARD",
            color = Color(0xFF67E8F9),
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold,
            letterSpacing = 4.5.sp
        )
        Text(
            text = ultimaGradientText,
            fontSize = 44.sp,
            fontWeight = FontWeight.Black,
            letterSpacing = 2.5.sp
        )
    }
}

@Composable
private fun HomeAvatarBadge(
    avatar: String,
    sizeDp: Int,
    fontSp: Int
) {
    Box(
        modifier = Modifier
            .size(sizeDp.dp)
            .clip(CircleShape)
            .background(Brush.linearGradient(listOf(Color(0xFFEC4899), Color(0xFF7C3AED))))
            .padding(2.dp),
        contentAlignment = Alignment.Center
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .clip(CircleShape)
                .background(Color(0xFF1E1B4B)),
            contentAlignment = Alignment.Center
        ) {
            Text(text = avatar, fontSize = fontSp.sp)
        }
    }
}

@Composable
internal fun UltimaBottomDrawer(
    currentScreen: ScreenRoute,
    viewModel: GameViewModel,
    isDailySelected: Boolean = false,
    onSelectDaily: () -> Unit = {},
    onSelectHome: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    val activeDrawerId = when {
        isDailySelected && currentScreen == ScreenRoute.HOME -> "daily"
        currentScreen == ScreenRoute.HOME -> "home"
        currentScreen == ScreenRoute.SHOP -> "shop"
        currentScreen == ScreenRoute.LEADERBOARD -> "board"
        else -> "home"
    }

    Row(
        modifier = modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .padding(horizontal = 6.dp, vertical = 6.dp)
            .clip(RoundedCornerShape(26.dp))
            .background(Color(0xFF201A42).copy(alpha = 0.85f))
            .border(1.dp, Color.White.copy(alpha = 0.12f), RoundedCornerShape(26.dp))
            .padding(horizontal = 8.dp, vertical = 8.dp),
        horizontalArrangement = Arrangement.SpaceEvenly,
        verticalAlignment = Alignment.CenterVertically
    ) {
        DRAWER_ITEMS.forEach { item ->
            val selected = item.id == activeDrawerId
            val dotScale by animateFloatAsState(
                targetValue = if (selected) 1f else 0f,
                animationSpec = tween(200),
                label = "drawerDotScale"
            )

            Column(
                modifier = Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(18.dp))
                    .clickable {
                        when (item.id) {
                            "home" -> {
                                onSelectHome()
                                viewModel.openHome()
                            }
                            "daily" -> onSelectDaily()
                            "shop" -> {
                                onSelectHome()
                                viewModel.openShop()
                            }
                            "board" -> {
                                onSelectHome()
                                viewModel.openLeaderboard()
                            }
                        }
                    }
                    .padding(vertical = 4.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(3.dp)
            ) {
                Text(
                    text = item.emoji,
                    fontSize = 18.sp,
                    modifier = Modifier.graphicsLayer {
                        val s = if (selected) 1.08f else 1f
                        scaleX = s
                        scaleY = s
                    }
                )
                Text(
                    text = item.label,
                    color = if (selected) Color(0xFF38BDF8) else Color.White.copy(alpha = 0.62f),
                    fontSize = 10.sp,
                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Box(
                    modifier = Modifier
                        .size(4.dp)
                        .graphicsLayer {
                            scaleX = dotScale
                            scaleY = dotScale
                        }
                        .clip(CircleShape)
                        .background(Color(0xFF38BDF8))
                )
            }
        }
    }
}

// ============================================================================
// 3. HOME SCREEN (+ SETTINGS, PROFILE & DAILY CHALLENGE)
// ============================================================================
@Composable
fun UltimaHomeScreen(
    state: GameUiState,
    viewModel: GameViewModel
) {
    val context = LocalContext.current
    val prefs = remember(context) {
        context.getSharedPreferences(PROFILE_PREFS_NAME, Context.MODE_PRIVATE)
    }

    MusicBackgroundLifecycleObserver(
        musicEnabled = state.musicEnabled,
        onSetMusicEnabled = { viewModel.setMusicEnabled(it) }
    )

    var subView by rememberSaveable { mutableStateOf(HomeSubView.MAIN) }
    var nickname by rememberSaveable {
        mutableStateOf(prefs.getString(KEY_PROFILE_NAME, "Guest_7042") ?: "Guest_7042")
    }
    var avatar by rememberSaveable {
        mutableStateOf(prefs.getString(KEY_PROFILE_AVATAR, "🦊") ?: "🦊")
    }
    var difficulty by rememberSaveable { mutableStateOf("Normal") }

    var sfxVolume by rememberSaveable { mutableFloatStateOf(1f) }
    var musicVolume by rememberSaveable { mutableFloatStateOf(0.45f) }
    var autoHintReminder by rememberSaveable { mutableStateOf(false) }

    var launchMode by rememberSaveable { mutableStateOf(LaunchMode.NONE) }
    var profilePopVisible by remember { mutableStateOf(false) }

    val saveProfile: (String, String) -> Unit = { newName, newAvatar ->
        val cleanedName = newName.trim().ifBlank { "Guest_7042" }.take(18)
        nickname = cleanedName
        avatar = newAvatar
        prefs.edit()
            .putString(KEY_PROFILE_NAME, cleanedName)
            .putString(KEY_PROFILE_AVATAR, newAvatar)
            .apply()
    }

    val activeLevel = state.currentLevel.coerceAtLeast(1)
    val hasMidLevelProgress = state.hasInProgressGame && !state.isLevelComplete && state.cards.isNotEmpty()
    val targetPlayLevel = if (hasMidLevelProgress) activeLevel else state.unlockedLevel.coerceAtLeast(1)
    val actionTitle = if (hasMidLevelProgress) "CONTINUE" else "START"
    val currentThemeName = themeForLevel(targetPlayLevel)
    val totalStars = state.levelStars.values.sum().coerceAtLeast(14)
    val streakDays = 3

    val totalPairs = (state.cards.size / 2).coerceAtLeast(10)
    val matchedPairs = if (hasMidLevelProgress) {
        (state.cards.count { it.isMatched } / 2).coerceAtMost(totalPairs)
    } else {
        8.coerceAtMost(totalPairs)
    }
    val earnedStars = (state.levelStars[targetPlayLevel] ?: 2).coerceIn(0, 3)
    val starsDisplay = buildString {
        repeat(earnedStars) { append("★") }
        repeat(3 - earnedStars) { append("☆") }
    }

    val ringTarget = if (hasMidLevelProgress) {
        (matchedPairs.toFloat() / totalPairs.toFloat()).coerceIn(0.12f, 1f)
    } else {
        0.24f
    }

    var targetRingProgress by remember { mutableFloatStateOf(0f) }
    LaunchedEffect(ringTarget, targetPlayLevel) {
        targetRingProgress = ringTarget
    }
    val animatedRingProgress by animateFloatAsState(
        targetValue = targetRingProgress,
        animationSpec = tween(durationMillis = 1000, easing = FastOutSlowInEasing),
        label = "levelRingSweep"
    )

    // ---- Launch flows ----
    // START / CONTINUE -> immersive wipe (~0.84s), then the game opens.
    val requestSoloLaunch: () -> Unit = {
        if (launchMode == LaunchMode.NONE && !profilePopVisible) {
            subView = HomeSubView.MAIN
            launchMode = LaunchMode.SOLO
        }
    }

    // TWO PLAYER -> zoom with sonar pings (~0.76s), then the game opens.
    val requestDuelLaunch: () -> Unit = {
        if (launchMode == LaunchMode.NONE && !profilePopVisible) {
            subView = HomeSubView.MAIN
            launchMode = LaunchMode.DUEL
        }
    }

    // PROFILE -> quick pop badge (~0.48s), then the profile page fades in.
    val requestProfileOpen: () -> Unit = {
        if (launchMode == LaunchMode.NONE && !profilePopVisible && subView == HomeSubView.MAIN) {
            profilePopVisible = true
        }
    }

    LaunchedEffect(profilePopVisible) {
        if (profilePopVisible) {
            delay(480)
            subView = HomeSubView.PROFILE
            profilePopVisible = false
        }
    }

    LaunchedEffect(launchMode) {
        when (launchMode) {
            LaunchMode.SOLO -> {
                delay(840)
                if (hasMidLevelProgress) {
                    viewModel.continueGame()
                } else {
                    viewModel.setTwoPlayerMode(false)
                    viewModel.startPlay(targetPlayLevel)
                }
                launchMode = LaunchMode.NONE
            }
            LaunchMode.DUEL -> {
                delay(760)
                viewModel.setTwoPlayerMode(true)
                viewModel.startPlay(targetPlayLevel)
                launchMode = LaunchMode.NONE
            }
            LaunchMode.NONE -> { /* nothing to do */ }
        }
    }

    // ---- Ambient animations for the main screen ----
    val infiniteTransition = rememberInfiniteTransition(label = "homeScreenMotion")
    val sonarScale by infiniteTransition.animateFloat(
        initialValue = 1f,
        targetValue = 1.38f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 2000, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "sonarScale"
    )
    val sonarAlpha by infiniteTransition.animateFloat(
        initialValue = 0.45f,
        targetValue = 0f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 2000, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "sonarAlpha"
    )
    val widgetFloatY by infiniteTransition.animateFloat(
        initialValue = -3f,
        targetValue = 3f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 2600, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "widgetFloatY"
    )
    val flameScale by infiniteTransition.animateFloat(
        initialValue = 1f,
        targetValue = 1.12f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1100, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "flamePulse"
    )
    val flameGlowScale by infiniteTransition.animateFloat(
        initialValue = 1f,
        targetValue = 1.32f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1100, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "flameGlowPulse"
    )
    val mascotTilt by infiniteTransition.animateFloat(
        initialValue = -5f,
        targetValue = 5f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 4400, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "mascotTilt"
    )

    val openLevelsAction: () -> Unit = {
        if (launchMode == LaunchMode.NONE && !profilePopVisible) {
            subView = HomeSubView.MAIN
            viewModel.openLevels()
        }
    }

    val openBoardAction: () -> Unit = {
        if (launchMode == LaunchMode.NONE && !profilePopVisible) {
            subView = HomeSubView.MAIN
            viewModel.openLeaderboard()
        }
    }

    // ---- Page-change animations (final setup) ----
    // Settings: plain zoom (its original animation, no overlay).
    // Profile: fades in after the pop badge.
    // Daily & Main: instant slide-up from the bottom, no overlay.
    fun subViewEnter(target: HomeSubView): EnterTransition = when (target) {
        HomeSubView.SETTINGS ->
            scaleIn(tween(260, easing = FastOutSlowInEasing), initialScale = 0.90f) +
                    fadeIn(tween(260))
        HomeSubView.PROFILE -> fadeIn(tween(150))
        HomeSubView.DAILY_CHALLENGE ->
            slideInVertically(tween(200, easing = FastOutSlowInEasing)) { it / 8 } +
                    fadeIn(tween(180))
        HomeSubView.MAIN ->
            slideInVertically(tween(200, easing = FastOutSlowInEasing)) { it / 8 } +
                    fadeIn(tween(180))
    }

    fun subViewExit(target: HomeSubView): ExitTransition = fadeOut(tween(120))

    Box(modifier = Modifier.fillMaxSize()) {
        if (subView != HomeSubView.PROFILE) {
            UltimaSceneBackdrop()
        }

        AnimatedContent(
            targetState = subView,
            transitionSpec = {
                subViewEnter(targetState).togetherWith(subViewExit(targetState))
            },
            label = "homeSubViewTransition"
        ) { activeSubView ->
            when (activeSubView) {
                HomeSubView.SETTINGS -> {
                    HomeSettingsPage(
                        soundEnabled = state.soundAndHapticsEnabled,
                        musicEnabled = state.musicEnabled,
                        hapticsEnabled = state.soundAndHapticsEnabled,
                        sfxVolume = sfxVolume,
                        musicVolume = musicVolume,
                        autoHintReminder = autoHintReminder,
                        difficulty = difficulty,
                        onToggleSound = { viewModel.setSoundEffectsEnabled(it) },
                        onSfxVolumeChange = { vol ->
                            sfxVolume = vol
                            if (vol > 0f && !state.soundAndHapticsEnabled) viewModel.setSoundEffectsEnabled(true)
                            else if (vol == 0f && state.soundAndHapticsEnabled) viewModel.setSoundEffectsEnabled(false)
                        },
                        onToggleMusic = { viewModel.setMusicEnabled(it) },
                        onMusicVolumeChange = { vol ->
                            musicVolume = vol
                            if (vol > 0f && !state.musicEnabled) viewModel.setMusicEnabled(true)
                            else if (vol == 0f && state.musicEnabled) viewModel.setMusicEnabled(false)
                        },
                        onToggleHaptics = { viewModel.setSoundEffectsEnabled(it) },
                        onToggleAutoHintReminder = { autoHintReminder = it },
                        onSelectDifficulty = { difficulty = it },
                        onBack = { subView = HomeSubView.MAIN }
                    )
                }

                HomeSubView.PROFILE -> {
                    HomeProfilePage(
                        nickname = nickname,
                        avatar = avatar,
                        level = targetPlayLevel,
                        xpProgress = 0.65f,
                        difficulty = difficulty,
                        coins = state.coins,
                        totalStars = totalStars,
                        unlockedLevel = state.unlockedLevel,
                        onSaveProfile = { updatedName, updatedAvatar ->
                            saveProfile(updatedName, updatedAvatar)
                            subView = HomeSubView.MAIN
                        },
                        onBack = { subView = HomeSubView.MAIN }
                    )
                }

                HomeSubView.DAILY_CHALLENGE -> {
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
                            HomeIconButton(onClick = { subView = HomeSubView.MAIN }) {
                                Text("←", color = Color.White, fontSize = 18.sp, fontWeight = FontWeight.Bold)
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
                            Text(text = "📅", fontSize = 56.sp)
                            Text(
                                text = "Daily Challenge",
                                color = Color.White,
                                fontSize = 24.sp,
                                fontWeight = FontWeight.Black
                            )
                            Text(
                                text = "A fresh special challenge every day, with bonus coins and streak rewards.",
                                color = Color.White.copy(alpha = 0.65f),
                                fontSize = 13.sp,
                                textAlign = TextAlign.Center,
                                modifier = Modifier.padding(horizontal = 18.dp)
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Button(
                                onClick = requestSoloLaunch,
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = Color(0xFF10B981),
                                    contentColor = Color(0xFF0F172A)
                                ),
                                shape = RoundedCornerShape(18.dp),
                                modifier = Modifier.height(48.dp)
                            ) {
                                Text(
                                    text = "▶  PLAY TODAY'S STAGE",
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Black,
                                    letterSpacing = 0.8.sp,
                                    modifier = Modifier.padding(horizontal = 16.dp)
                                )
                            }
                        }

                        UltimaBottomDrawer(
                            currentScreen = ScreenRoute.HOME,
                            viewModel = viewModel,
                            isDailySelected = true,
                            onSelectDaily = { subView = HomeSubView.DAILY_CHALLENGE },
                            onSelectHome = { subView = HomeSubView.MAIN }
                        )
                    }
                }

                HomeSubView.MAIN -> {
                    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
                        val areaWidth = maxWidth
                        val areaHeight = maxHeight

                        SCENE_CHARACTERS.forEachIndexed { index, mascot ->
                            DriftingMascot(
                                mascot = mascot,
                                index = index,
                                areaWidth = areaWidth,
                                areaHeight = areaHeight
                            )
                        }

                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .statusBarsPadding()
                                .padding(horizontal = 20.dp, vertical = 14.dp),
                            verticalArrangement = Arrangement.SpaceBetween,
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            // Top bar
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(
                                    modifier = Modifier.clickable(onClick = requestProfileOpen),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    HomeAvatarBadge(avatar = avatar, sizeDp = 42, fontSp = 18)
                                    Column {
                                        Text(
                                            text = nickname.ifBlank { "Guest_7042" },
                                            color = Color.White,
                                            fontSize = 14.sp,
                                            fontWeight = FontWeight.Bold
                                        )
                                        Text(
                                            text = "Lv $targetPlayLevel",
                                            color = Color.White.copy(alpha = 0.55f),
                                            fontSize = 11.sp
                                        )
                                    }
                                }
                                Row(
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    HomeCoinPill(coins = state.coins)
                                    HomeIconButton(onClick = { subView = HomeSubView.SETTINGS }) {
                                        HomeSettingsIcon()
                                    }
                                }
                            }

                            // Center stack
                            Column(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(18.dp)
                            ) {
                                HomeLogo()

                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth(0.76f)
                                        .clip(RoundedCornerShape(26.dp))
                                        .background(Color.White.copy(alpha = 0.06f))
                                        .border(1.dp, Color.White.copy(alpha = 0.14f), RoundedCornerShape(26.dp))
                                        .clickable(onClick = requestSoloLaunch)
                                        .padding(horizontal = 20.dp, vertical = 22.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.spacedBy(5.dp)
                                ) {
                                    Text(
                                        text = actionTitle,
                                        color = Color(0xFF67E8F9),
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.Bold,
                                        letterSpacing = 3.sp
                                    )
                                    Text(
                                        text = currentThemeName,
                                        color = Color.White,
                                        fontSize = 20.sp,
                                        fontWeight = FontWeight.Black,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        Text(
                                            text = "Level $targetPlayLevel ·",
                                            color = Color.White.copy(alpha = 0.65f),
                                            fontSize = 12.sp,
                                            fontWeight = FontWeight.Medium
                                        )
                                        Text(
                                            text = starsDisplay,
                                            color = Color(0xFFFBBF24),
                                            fontSize = 12.sp
                                        )
                                        Text(
                                            text = "$matchedPairs/$totalPairs pairs",
                                            color = Color.White.copy(alpha = 0.65f),
                                            fontSize = 12.sp,
                                            fontWeight = FontWeight.Medium
                                        )
                                    }
                                    Spacer(modifier = Modifier.height(10.dp))

                                    Box(
                                        contentAlignment = Alignment.Center,
                                        modifier = Modifier.size(72.dp)
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .size(64.dp)
                                                .graphicsLayer {
                                                    scaleX = sonarScale
                                                    scaleY = sonarScale
                                                    alpha = sonarAlpha
                                                }
                                                .clip(CircleShape)
                                                .background(Color(0xFF2DD4BF).copy(alpha = 0.45f))
                                        )
                                        Box(
                                            modifier = Modifier
                                                .size(60.dp)
                                                .clip(CircleShape)
                                                .background(
                                                    Brush.linearGradient(
                                                        listOf(Color(0xFF34D399), Color(0xFF14B8A6))
                                                    )
                                                )
                                                .clickable(onClick = requestSoloLaunch),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            HomePlayTriangleIcon()
                                        }
                                    }
                                }

                                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                    Row(
                                        modifier = Modifier
                                            .clip(CircleShape)
                                            .background(Color.White.copy(alpha = 0.06f))
                                            .border(1.dp, Color.White.copy(alpha = 0.12f), CircleShape)
                                            .clickable(onClick = requestDuelLaunch)
                                            .padding(horizontal = 16.dp, vertical = 8.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Text(text = "🤝", fontSize = 13.sp)
                                        Text(
                                            text = "Two Player",
                                            color = Color.White.copy(alpha = 0.90f),
                                            fontSize = 12.sp,
                                            fontWeight = FontWeight.SemiBold
                                        )
                                    }
                                    Row(
                                        modifier = Modifier
                                            .clip(CircleShape)
                                            .background(Color(0xFF3E311D).copy(alpha = 0.72f))
                                            .border(1.dp, Color(0xFFFBBF24).copy(alpha = 0.25f), CircleShape)
                                            .clickable(onClick = openBoardAction)
                                            .padding(horizontal = 16.dp, vertical = 8.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Text(text = "🏆", fontSize = 13.sp)
                                        Text(
                                            text = "League",
                                            color = Color(0xFFFDE68A),
                                            fontSize = 12.sp,
                                            fontWeight = FontWeight.SemiBold
                                        )
                                    }
                                }

                                // Two widgets, FORCED equal width AND height:
                                // Row uses IntrinsicSize.Min and each widget fills that height.
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth(0.84f)
                                        .height(IntrinsicSize.Min)
                                        .offset(y = widgetFloatY.dp),
                                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    Row(
                                        modifier = Modifier
                                            .weight(1f)
                                            .fillMaxHeight()
                                            .clip(RoundedCornerShape(22.dp))
                                            .background(Color(0xFF172C42).copy(alpha = 0.68f))
                                            .border(1.dp, Color(0xFF38BDF8).copy(alpha = 0.28f), RoundedCornerShape(22.dp))
                                            .clickable(onClick = openLevelsAction)
                                            .padding(horizontal = 12.dp, vertical = 12.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                                    ) {
                                        Box(
                                            contentAlignment = Alignment.Center,
                                            modifier = Modifier.size(46.dp)
                                        ) {
                                            Canvas(modifier = Modifier.size(46.dp)) {
                                                val strokeWidth = 3.5.dp.toPx()
                                                val inset = strokeWidth / 2f
                                                val arcSize = Size(size.width - strokeWidth, size.height - strokeWidth)
                                                drawArc(
                                                    color = Color.White.copy(alpha = 0.14f),
                                                    startAngle = -90f,
                                                    sweepAngle = 360f,
                                                    useCenter = false,
                                                    topLeft = Offset(inset, inset),
                                                    size = arcSize,
                                                    style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
                                                )
                                                drawArc(
                                                    brush = Brush.linearGradient(
                                                        listOf(Color(0xFF38BDF8), Color(0xFFA78BFA))
                                                    ),
                                                    startAngle = -90f,
                                                    sweepAngle = 360f * animatedRingProgress,
                                                    useCenter = false,
                                                    topLeft = Offset(inset, inset),
                                                    size = arcSize,
                                                    style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
                                                )
                                            }
                                            Text(
                                                text = "$targetPlayLevel",
                                                color = Color(0xFF7DD3FC),
                                                fontSize = 13.sp,
                                                fontWeight = FontWeight.Black
                                            )
                                        }
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = "Level",
                                                color = Color.White,
                                                fontSize = 13.sp,
                                                fontWeight = FontWeight.Bold,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                            Text(
                                                text = "Stage $targetPlayLevel",
                                                color = Color.White.copy(alpha = 0.55f),
                                                fontSize = 10.sp,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                        }
                                    }

                                    Row(
                                        modifier = Modifier
                                            .weight(1f)
                                            .fillMaxHeight()
                                            .clip(RoundedCornerShape(22.dp))
                                            .background(Color(0xFF38192C).copy(alpha = 0.68f))
                                            .border(1.dp, Color(0xFFF472B6).copy(alpha = 0.28f), RoundedCornerShape(22.dp))
                                            .clickable { subView = HomeSubView.DAILY_CHALLENGE }
                                            .padding(horizontal = 12.dp, vertical = 12.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        Box(
                                            contentAlignment = Alignment.Center,
                                            modifier = Modifier.size(38.dp)
                                        ) {
                                            Box(
                                                modifier = Modifier
                                                    .size(30.dp)
                                                    .graphicsLayer {
                                                        scaleX = flameGlowScale
                                                        scaleY = flameGlowScale
                                                    }
                                                    .clip(CircleShape)
                                                    .background(Color(0xFFF97316).copy(alpha = 0.32f))
                                                    .blur(8.dp)
                                            )
                                            Text(
                                                text = "🔥",
                                                fontSize = 22.sp,
                                                modifier = Modifier.graphicsLayer {
                                                    scaleX = flameScale
                                                    scaleY = flameScale
                                                    rotationZ = mascotTilt * 0.6f
                                                }
                                            )
                                        }
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = "$streakDays Day",
                                                color = Color.White,
                                                fontSize = 13.sp,
                                                fontWeight = FontWeight.Bold
                                            )
                                            Spacer(modifier = Modifier.height(4.dp))
                                            Row(horizontalArrangement = Arrangement.spacedBy(3.dp)) {
                                                listOf("M", "T", "W", "T", "F", "S", "S").forEachIndexed { idx, day ->
                                                    val lit = idx < streakDays
                                                    Box(
                                                        modifier = Modifier
                                                            .size(11.dp)
                                                            .clip(CircleShape)
                                                            .background(
                                                                if (lit) Color(0xFFFB7185)
                                                                else Color.White.copy(alpha = 0.14f)
                                                            ),
                                                        contentAlignment = Alignment.Center
                                                    ) {
                                                        Text(
                                                            text = day,
                                                            color = if (lit) Color.White else Color.Transparent,
                                                            fontSize = 6.sp,
                                                            fontWeight = FontWeight.Bold
                                                        )
                                                    }
                                                }
                                            }
                                        }
                                    }
                                }
                            }

                            UltimaBottomDrawer(
                                currentScreen = ScreenRoute.HOME,
                                viewModel = viewModel,
                                isDailySelected = false,
                                onSelectDaily = { subView = HomeSubView.DAILY_CHALLENGE },
                                onSelectHome = { subView = HomeSubView.MAIN }
                            )
                        }
                    }
                }
            }
        }

        // Launch overlays: immersive wipe (solo) / zoom (two player)
        AnimatedContent(
            targetState = launchMode,
            transitionSpec = {
                fadeIn(tween(80)).togetherWith(fadeOut(tween(160)))
            },
            label = "launchOverlayTransition"
        ) { mode ->
            when (mode) {
                LaunchMode.SOLO -> ImmersiveWipeLaunch(
                    level = targetPlayLevel,
                    themeName = currentThemeName
                )
                LaunchMode.DUEL -> DuelZoomLaunch(playerAvatar = avatar)
                LaunchMode.NONE -> Box(modifier = Modifier.fillMaxSize())
            }
        }

        // Profile pop badge
        AnimatedVisibility(
            visible = profilePopVisible,
            enter = fadeIn(tween(100)),
            exit = fadeOut(tween(150))
        ) {
            ProfilePopBadge(avatar = avatar)
        }
    }
}

// ============================================================================
// 3b. LAUNCH & POP OVERLAYS (final setup)
// ============================================================================
// START / CONTINUE: layered immersive wipe sweeping up from the bottom,
// with a glowing orb, one-shot light ring, rising sparkles and texts.
@Composable
private fun ImmersiveWipeLaunch(
    level: Int,
    themeName: String
) {
    val density = LocalDensity.current

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        // Capture these once, outside any nested lambda, so they can be used
        // everywhere below without receiver issues.
        val availWidth = maxWidth
        val availHeight = maxHeight
        val screenHpx = with(density) { availHeight.toPx() }

        val darkPanel = remember { Animatable(1.05f) }
        val mainPanel = remember { Animatable(1.05f) }
        val orbScale = remember { Animatable(0.5f) }
        val orbAlpha = remember { Animatable(0f) }
        val ringScale = remember { Animatable(0.4f) }
        val ringAlpha = remember { Animatable(0f) }
        val textProgress = remember { Animatable(0f) }
        val pillAlpha = remember { Animatable(0f) }

        LaunchedEffect(Unit) {
            launch {
                darkPanel.animateTo(0f, tween(durationMillis = 320, easing = FastOutSlowInEasing))
            }
            delay(40)
            mainPanel.animateTo(0f, tween(durationMillis = 320, easing = FastOutSlowInEasing))
        }
        LaunchedEffect(Unit) {
            delay(180)
            launch { orbAlpha.animateTo(1f, tween(durationMillis = 120)) }
            orbScale.animateTo(1f, spring(dampingRatio = 0.55f, stiffness = 460f))
        }
        LaunchedEffect(Unit) {
            delay(220)
            launch { ringAlpha.animateTo(0f, tween(durationMillis = 450)) }
            ringScale.animateTo(2.2f, tween(durationMillis = 550, easing = FastOutSlowInEasing))
        }
        LaunchedEffect(Unit) {
            delay(260)
            textProgress.animateTo(1f, tween(durationMillis = 200, easing = FastOutSlowInEasing))
        }
        LaunchedEffect(Unit) {
            delay(360)
            pillAlpha.animateTo(1f, tween(durationMillis = 150))
        }

        // Trailing dark panel (depth layer)
        Box(
            modifier = Modifier
                .fillMaxSize()
                .graphicsLayer { translationY = darkPanel.value * screenHpx }
                .background(Color(0xFF0B1020))
        )

        // Main emerald panel with content
        Box(
            modifier = Modifier
                .fillMaxSize()
                .graphicsLayer { translationY = mainPanel.value * screenHpx }
                .background(
                    Brush.verticalGradient(
                        listOf(Color(0xFF34D399), Color(0xFF0F766E), Color(0xFF0B1020))
                    )
                ),
            contentAlignment = Alignment.Center
        ) {
            // Rising sparkles
            val sparkleTransition = rememberInfiniteTransition(label = "wipeSparkles")
            listOf(0.18f, 0.32f, 0.50f, 0.68f, 0.84f).forEachIndexed { i, xFraction ->
                val sparkle by sparkleTransition.animateFloat(
                    initialValue = 0f,
                    targetValue = 1f,
                    animationSpec = infiniteRepeatable(
                        animation = tween(durationMillis = 900, easing = LinearEasing),
                        repeatMode = RepeatMode.Restart,
                        initialStartOffset = StartOffset(200 + i * 60)
                    ),
                    label = "sparkle_$i"
                )
                val sparkleAlpha = if (sparkle < 0.2f) sparkle / 0.2f
                else ((1f - sparkle) / 0.8f).coerceIn(0f, 1f)
                Box(
                    modifier = Modifier
                        .offset(
                            x = ((availWidth.value - 32) * xFraction).dp,
                            y = (-(sparkle * availHeight.value * 0.75f)).dp
                        )
                        .size(5.dp)
                        .graphicsLayer { alpha = sparkleAlpha * 0.75f }
                        .clip(CircleShape)
                        .background(Color.White)
                )
            }

            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Box(contentAlignment = Alignment.Center, modifier = Modifier.size(110.dp)) {
                    if (ringAlpha.value > 0.01f) {
                        Box(
                            modifier = Modifier
                                .size(76.dp)
                                .graphicsLayer {
                                    scaleX = ringScale.value
                                    scaleY = ringScale.value
                                    alpha = ringAlpha.value
                                }
                                .clip(CircleShape)
                                .border(2.dp, Color.White.copy(alpha = 0.8f), CircleShape)
                        )
                    }
                    Box(
                        modifier = Modifier
                            .size(76.dp)
                            .graphicsLayer {
                                scaleX = orbScale.value
                                scaleY = orbScale.value
                                alpha = orbAlpha.value
                            }
                            .clip(CircleShape)
                            .background(
                                Brush.linearGradient(listOf(Color(0xFF34D399), Color(0xFF14B8A6)))
                            )
                            .border(2.dp, Color.White.copy(alpha = 0.4f), CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        HomePlayTriangleIcon(modifier = Modifier.size(28.dp))
                    }
                }
                Spacer(modifier = Modifier.height(14.dp))
                Text(
                    text = "LEVEL $level · $themeName",
                    color = Color.White,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Black,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier
                        .graphicsLayer {
                            alpha = textProgress.value
                            translationY = (1f - textProgress.value) * 40f
                        }
                )
                Spacer(modifier = Modifier.height(10.dp))
                Text(
                    text = "GET READY",
                    color = Color.White,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Black,
                    letterSpacing = 2.sp,
                    modifier = Modifier
                        .graphicsLayer { alpha = pillAlpha.value }
                        .clip(CircleShape)
                        .background(Color.White.copy(alpha = 0.16f))
                        .border(1.dp, Color.White.copy(alpha = 0.3f), CircleShape)
                        .padding(horizontal = 14.dp, vertical = 5.dp)
                )
            }
        }
    }
}

// TWO PLAYER: zoom with sonar pings and VS avatars.
@Composable
private fun DuelZoomLaunch(playerAvatar: String) {
    var entered by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) { entered = true }

    val scrimAlpha by animateFloatAsState(
        targetValue = if (entered) 0.72f else 0f,
        animationSpec = tween(durationMillis = 100),
        label = "duelScrim"
    )
    val p1X = remember { Animatable(-320f) }
    val p2X = remember { Animatable(320f) }
    val vsScale = remember { Animatable(0.3f) }
    val textAlpha = remember { Animatable(0f) }

    LaunchedEffect(Unit) {
        launch { p1X.animateTo(0f, tween(durationMillis = 200, easing = FastOutSlowInEasing)) }
        launch { p2X.animateTo(0f, tween(durationMillis = 200, easing = FastOutSlowInEasing)) }
    }
    LaunchedEffect(Unit) {
        delay(80)
        vsScale.animateTo(1f, spring(dampingRatio = 0.45f, stiffness = 520f))
    }
    LaunchedEffect(Unit) {
        delay(100)
        textAlpha.animateTo(1f, tween(durationMillis = 160))
    }

    val ringTransition = rememberInfiniteTransition(label = "duelRings")
    val ringScale by ringTransition.animateFloat(
        initialValue = 0.5f,
        targetValue = 1.9f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 550, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "duelRingScale"
    )
    val ringAlpha by ringTransition.animateFloat(
        initialValue = 0.8f,
        targetValue = 0f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 550, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "duelRingAlpha"
    )
    val ringScale2 by ringTransition.animateFloat(
        initialValue = 0.5f,
        targetValue = 1.9f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 550, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Restart,
            initialStartOffset = StartOffset(250)
        ),
        label = "duelRingScale2"
    )
    val ringAlpha2 by ringTransition.animateFloat(
        initialValue = 0.8f,
        targetValue = 0f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 550, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Restart,
            initialStartOffset = StartOffset(250)
        ),
        label = "duelRingAlpha2"
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF0B1020).copy(alpha = scrimAlpha)),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Box(contentAlignment = Alignment.Center, modifier = Modifier.size(200.dp)) {
                Box(
                    modifier = Modifier
                        .size(160.dp)
                        .graphicsLayer {
                            scaleX = ringScale
                            scaleY = ringScale
                            alpha = ringAlpha
                        }
                        .clip(CircleShape)
                        .border(2.dp, Color(0xFF34D399), CircleShape)
                )
                Box(
                    modifier = Modifier
                        .size(160.dp)
                        .graphicsLayer {
                            scaleX = ringScale2
                            scaleY = ringScale2
                            alpha = ringAlpha2
                        }
                        .clip(CircleShape)
                        .border(2.dp, Color(0xFF34D399), CircleShape)
                )
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    Box(
                        modifier = Modifier.graphicsLayer { translationX = p1X.value }
                    ) {
                        HomeAvatarBadge(avatar = playerAvatar, sizeDp = 64, fontSp = 30)
                    }
                    Text(
                        text = "VS",
                        color = Color(0xFFFBBF24),
                        fontSize = 28.sp,
                        fontWeight = FontWeight.Black,
                        modifier = Modifier.graphicsLayer {
                            scaleX = vsScale.value
                            scaleY = vsScale.value
                        }
                    )
                    Box(
                        modifier = Modifier.graphicsLayer { translationX = p2X.value }
                    ) {
                        HomeAvatarBadge(avatar = "🤖", sizeDp = 64, fontSp = 30)
                    }
                }
            }
            Spacer(modifier = Modifier.height(14.dp))
            Text(
                text = "TWO PLAYER MODE",
                color = Color.White,
                fontSize = 15.sp,
                fontWeight = FontWeight.Black,
                letterSpacing = 1.2.sp,
                modifier = Modifier.graphicsLayer {
                    alpha = textAlpha.value
                    translationY = (1f - textAlpha.value) * 24f
                }
            )
        }
    }
}

// PROFILE: quick pop badge.
@Composable
private fun ProfilePopBadge(avatar: String) {
    var entered by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) { entered = true }

    val scrimAlpha by animateFloatAsState(
        targetValue = if (entered) 0.4f else 0f,
        animationSpec = tween(durationMillis = 100),
        label = "popScrim"
    )
    val badgeScale by animateFloatAsState(
        targetValue = if (entered) 1f else 0.4f,
        animationSpec = spring(dampingRatio = 0.55f, stiffness = 500f),
        label = "popBadge"
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF0B1020).copy(alpha = scrimAlpha)),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Box(
                modifier = Modifier
                    .size(84.dp)
                    .graphicsLayer {
                        scaleX = badgeScale
                        scaleY = badgeScale
                    }
                    .clip(CircleShape)
                    .background(Brush.linearGradient(listOf(Color(0xFFEC4899), Color(0xFF7C3AED))))
                    .border(2.dp, Color.White.copy(alpha = 0.3f), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Text(text = avatar, fontSize = 40.sp)
            }
            Spacer(modifier = Modifier.height(10.dp))
            Text(
                text = "PROFILE",
                color = Color.White,
                fontSize = 14.sp,
                fontWeight = FontWeight.Black,
                letterSpacing = 1.2.sp
            )
        }
    }
}

// ============================================================================
// 4. LEADERBOARD + ACHIEVEMENTS SCREEN (drawer pinned to the bottom)
// ============================================================================
@Composable
internal fun UltimaLeaderboardScreen(
    state: GameUiState,
    viewModel: GameViewModel
) {
    var boardView by rememberSaveable { mutableStateOf("leaderboard") }
    var period by rememberSaveable { mutableStateOf("Daily") }
    val formatter = remember { NumberFormat.getNumberInstance(Locale.US) }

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
                    Text("←", color = Color.White, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                }
                Text(
                    text = if (boardView == "leaderboard") "Leaderboard" else "Achievements",
                    color = Color.White,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Black
                )
                HomeStatChip(emoji = "🪙", value = state.coins.toString(), accent = true)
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
                        val medals = listOf("🥇", "🥈", "🥉")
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
                    } else {
                        ACHIEVEMENTS.chunked(2).forEach { pair ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                pair.forEach { ach ->
                                    Column(
                                        modifier = Modifier
                                            .weight(1f)
                                            .clip(RoundedCornerShape(22.dp))
                                            .background(
                                                if (ach.unlocked) Color(0xFFFCD34D).copy(alpha = 0.15f)
                                                else Color.White.copy(alpha = 0.04f)
                                            )
                                            .border(
                                                width = 1.dp,
                                                color = if (ach.unlocked) Color(0xFFFDE68A).copy(alpha = 0.40f)
                                                else Color.White.copy(alpha = 0.10f),
                                                shape = RoundedCornerShape(22.dp)
                                            )
                                            .alpha(if (ach.unlocked) 1f else 0.65f)
                                            .padding(12.dp),
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        verticalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        Text(text = ach.emoji, fontSize = 28.sp)
                                        Text(
                                            text = ach.name,
                                            color = Color.White,
                                            fontSize = 12.sp,
                                            fontWeight = FontWeight.Black,
                                            textAlign = TextAlign.Center
                                        )
                                        Text(
                                            text = ach.desc,
                                            color = Color.White.copy(alpha = 0.55f),
                                            fontSize = 10.sp,
                                            textAlign = TextAlign.Center
                                        )
                                        Text(
                                            text = if (ach.unlocked) "🪙 ${ach.coins}" else "🔒 🪙 ${ach.coins}",
                                            color = if (ach.unlocked) Color(0xFFFDE68A) else Color.White.copy(alpha = 0.45f),
                                            fontSize = 10.sp,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                }
                                if (pair.size == 1) {
                                    Spacer(modifier = Modifier.weight(1f))
                                }
                            }
                        }
                    }
                }
            }

            // This spacer pushes the drawer down so it stays pinned at the
            // bottom of the screen no matter how long the content above is.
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
                BOARD_DRAWER_ITEMS.forEach { item ->
                    val selected = boardView == item.id
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(18.dp))
                            .background(
                                if (selected) Color(0xFF22D3EE).copy(alpha = 0.14f)
                                else Color.Transparent
                            )
                            .clickable { boardView = item.id }
                            .padding(vertical = 8.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(2.dp)
                    ) {
                        Text(text = item.emoji, fontSize = 18.sp)
                        Text(
                            text = item.label,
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

// ============================================================================
// 5. SETTINGS & PROFILE SUB-PAGES
// ============================================================================
@Composable
private fun HomeSettingsPage(
    soundEnabled: Boolean,
    musicEnabled: Boolean,
    hapticsEnabled: Boolean,
    sfxVolume: Float,
    musicVolume: Float,
    autoHintReminder: Boolean,
    difficulty: String,
    onToggleSound: (Boolean) -> Unit,
    onSfxVolumeChange: (Float) -> Unit,
    onToggleMusic: (Boolean) -> Unit,
    onMusicVolumeChange: (Float) -> Unit,
    onToggleHaptics: (Boolean) -> Unit,
    onToggleAutoHintReminder: (Boolean) -> Unit,
    onSelectDifficulty: (String) -> Unit,
    onBack: () -> Unit
) {
    val difficulties = listOf("Relaxed", "Normal", "Challenge")

    Column(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            HomeIconButton(onClick = onBack) {
                Text("←", color = Color.White, fontSize = 18.sp, fontWeight = FontWeight.Bold)
            }
            Text(
                text = "SETTINGS",
                color = Color.White,
                fontSize = 18.sp,
                fontWeight = FontWeight.Black,
                letterSpacing = 1.5.sp
            )
            Spacer(modifier = Modifier.size(40.dp))
        }

        SettingsToggleRow(
            emoji = "🔊",
            title = "Sound Effects",
            subtitle = "Card flip, match chimes, and power-ups",
            checked = soundEnabled,
            onCheckedChange = onToggleSound
        )

        VolumeSliderCard(
            label = "SFX Volume (${(sfxVolume * 100).toInt()}%)",
            volume = sfxVolume,
            onVolumeChange = onSfxVolumeChange
        )

        SettingsToggleRow(
            emoji = "🎵",
            title = "Background Music",
            subtitle = "Pauses automatically when app goes to background",
            checked = musicEnabled,
            onCheckedChange = onToggleMusic
        )

        VolumeSliderCard(
            label = "Music Volume (${(musicVolume * 100).toInt()}%)",
            volume = musicVolume,
            onVolumeChange = onMusicVolumeChange
        )

        SettingsToggleRow(
            emoji = "📳",
            title = "Match Vibration",
            subtitle = "Vibrate when a matching pair is found",
            checked = hapticsEnabled,
            onCheckedChange = onToggleHaptics
        )

        SettingsToggleRow(
            emoji = "💡",
            title = "Combo Streak Alerts",
            subtitle = "Highlight combo milestones on the board",
            checked = autoHintReminder,
            onCheckedChange = onToggleAutoHintReminder
        )

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(24.dp))
                .background(Color.White.copy(alpha = 0.06f))
                .border(1.dp, Color.White.copy(alpha = 0.10f), RoundedCornerShape(24.dp))
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text(
                text = "Difficulty Mode",
                color = Color.White,
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                difficulties.forEach { mode ->
                    val selected = difficulty == mode
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(14.dp))
                            .background(
                                if (selected) Color(0xFFFCD34D).copy(alpha = 0.20f)
                                else Color.White.copy(alpha = 0.06f)
                            )
                            .border(
                                width = 1.dp,
                                color = if (selected) Color(0xFFFDE68A) else Color.White.copy(alpha = 0.12f),
                                shape = RoundedCornerShape(14.dp)
                            )
                            .clickable { onSelectDifficulty(mode) }
                            .padding(vertical = 10.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = mode,
                            color = if (selected) Color(0xFFFDE68A) else Color.White.copy(alpha = 0.80f),
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun VolumeSliderCard(
    label: String,
    volume: Float,
    onVolumeChange: (Float) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .background(Color.White.copy(alpha = 0.05f))
            .border(1.dp, Color.White.copy(alpha = 0.08f), RoundedCornerShape(20.dp))
            .padding(horizontal = 16.dp, vertical = 10.dp)
    ) {
        Text(
            text = label,
            color = Color.White.copy(alpha = 0.85f),
            fontSize = 12.sp,
            fontWeight = FontWeight.Bold
        )
        Slider(
            value = volume.coerceIn(0f, 1f),
            onValueChange = onVolumeChange,
            colors = SliderDefaults.colors(
                thumbColor = Color(0xFFFCD34D),
                activeTrackColor = Color(0xFFFCD34D),
                inactiveTrackColor = Color.White.copy(alpha = 0.16f)
            )
        )
    }
}

@Composable
private fun SettingsToggleRow(
    emoji: String,
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(24.dp))
            .background(Color.White.copy(alpha = 0.06f))
            .border(1.dp, Color.White.copy(alpha = 0.10f), RoundedCornerShape(24.dp))
            .clickable { onCheckedChange(!checked) }
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(text = emoji, fontSize = 22.sp)
        Column(modifier = Modifier.weight(1f)) {
            Text(text = title, color = Color.White, fontSize = 15.sp, fontWeight = FontWeight.Bold)
            Text(text = subtitle, color = Color.White.copy(alpha = 0.60f), fontSize = 12.sp)
        }
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(
                checkedThumbColor = Color(0xFF140D26),
                checkedTrackColor = Color(0xFFFCD34D),
                uncheckedThumbColor = Color.White.copy(alpha = 0.7f),
                uncheckedTrackColor = Color.White.copy(alpha = 0.14f)
            )
        )
    }
}

@Composable
private fun HomeProfilePage(
    nickname: String,
    avatar: String,
    level: Int,
    xpProgress: Float,
    difficulty: String,
    coins: Int,
    totalStars: Int,
    unlockedLevel: Int,
    onSaveProfile: (String, String) -> Unit,
    onBack: () -> Unit
) {
    var draftName by remember(nickname) { mutableStateOf(nickname) }
    var draftAvatar by remember(avatar) { mutableStateOf(avatar) }

    Box(modifier = Modifier.fillMaxSize()) {
        ProfileAuroraBackdrop()

        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                HomeIconButton(onClick = onBack) {
                    Text("←", color = Color.White, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                }
                Text(
                    text = "PROFILE",
                    color = Color.White,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Black,
                    letterSpacing = 1.5.sp
                )
                Spacer(modifier = Modifier.size(40.dp))
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(24.dp))
                    .background(Color(0xFF5EEAD4).copy(alpha = 0.08f))
                    .border(1.dp, Color(0xFF5EEAD4).copy(alpha = 0.24f), RoundedCornerShape(24.dp))
                    .padding(18.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                HomeAvatarBadge(avatar = draftAvatar, sizeDp = 76, fontSp = 34)
                Text(
                    text = draftName.ifBlank { "Guest_7042" },
                    color = Color.White,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Black
                )
                Text(
                    text = "Player Level $level • Card Explorer",
                    color = Color(0xFF99F6E4),
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold
                )
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(24.dp))
                    .background(Color.White.copy(alpha = 0.06f))
                    .border(1.dp, Color.White.copy(alpha = 0.12f), RoundedCornerShape(24.dp))
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(text = "Choose Avatar", color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                AVATAR_CHOICES.chunked(4).forEach { rowAvatars ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        rowAvatars.forEach { emoji ->
                            val isSelected = emoji == draftAvatar
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .height(50.dp)
                                    .clip(RoundedCornerShape(16.dp))
                                    .background(
                                        if (isSelected) Color(0xFF2DD4BF).copy(alpha = 0.24f)
                                        else Color.White.copy(alpha = 0.06f)
                                    )
                                    .border(
                                        width = 1.5.dp,
                                        color = if (isSelected) Color(0xFF5EEAD4) else Color.White.copy(alpha = 0.12f),
                                        shape = RoundedCornerShape(16.dp)
                                    )
                                    .clickable { draftAvatar = emoji },
                                contentAlignment = Alignment.Center
                            ) {
                                Text(text = emoji, fontSize = 22.sp)
                            }
                        }
                    }
                }
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(24.dp))
                    .background(Color.White.copy(alpha = 0.06f))
                    .border(1.dp, Color.White.copy(alpha = 0.12f), RoundedCornerShape(24.dp))
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(text = "Nickname", color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                OutlinedTextField(
                    value = draftName,
                    onValueChange = { updated ->
                        if (updated.length <= 18 && !updated.contains('\n')) {
                            draftName = updated
                        }
                    },
                    singleLine = true,
                    placeholder = {
                        Text(
                            text = "Enter nickname",
                            color = Color.White.copy(alpha = 0.40f),
                            fontSize = 14.sp
                        )
                    },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = Color.White,
                        unfocusedTextColor = Color.White,
                        focusedContainerColor = Color.White.copy(alpha = 0.04f),
                        unfocusedContainerColor = Color.White.copy(alpha = 0.03f),
                        focusedBorderColor = Color(0xFF5EEAD4),
                        unfocusedBorderColor = Color.White.copy(alpha = 0.20f),
                        cursorColor = Color(0xFF5EEAD4)
                    )
                )
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(24.dp))
                    .background(Color.White.copy(alpha = 0.06f))
                    .border(1.dp, Color.White.copy(alpha = 0.12f), RoundedCornerShape(24.dp))
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(text = "Player Details", color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                ProfileSummaryRow("Player Level", "Lv $level")
                ProfileSummaryRow("XP Progress", "${(xpProgress * 100).toInt()}%")
                ProfileSummaryRow("Difficulty", difficulty)
                ProfileSummaryRow("Coins Balance", "🪙 $coins")
                ProfileSummaryRow("Total Stars", "★ $totalStars")
                ProfileSummaryRow("Unlocked Stage", "Level $unlockedLevel")
            }

            Button(
                onClick = { onSaveProfile(draftName, draftAvatar) },
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color(0xFF2DD4BF),
                    contentColor = Color(0xFF071A1A)
                ),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
            ) {
                Text(text = "Save & Done", fontSize = 15.sp, fontWeight = FontWeight.Black)
            }
        }
    }
}

@Composable
private fun ProfileSummaryRow(
    label: String,
    value: String
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(text = label, color = Color.White.copy(alpha = 0.65f), fontSize = 12.sp)
        Text(text = value, color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Bold)
    }
}