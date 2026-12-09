package com.ultima.matchcardultima.ui.screens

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
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import com.ultima.matchcardultima.model.ScreenRoute
import com.ultima.matchcardultima.viewmodel.GameViewModel
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

internal data class SceneMascot(
    val emoji: String,
    val leftFraction: Float,
    val topFraction: Float,
    val sizeSp: Int,
    val durationMs: Int
)

internal data class DrawerNavItem(
    val id: String,
    val label: String,
    val emoji: String
)

internal val SCENE_CHARACTERS = listOf(
    SceneMascot("\uD83E\uDD16", 0.19f, 0.08f, 34, 9000),
    SceneMascot("\uD83C\uDF4C", 0.74f, 0.06f, 28, 11000),
    SceneMascot("\uD83D\uDC7D", 0.21f, 0.55f, 28, 10000),
    SceneMascot("\uD83E\uDD84", 0.78f, 0.51f, 32, 12000),
    SceneMascot("\uD83D\uDC38", 0.28f, 0.80f, 26, 9500),
    SceneMascot("\u2601\uFE0F", 0.64f, 0.78f, 32, 13000)
)

internal val DRAWER_ITEMS = listOf(
    DrawerNavItem("home", "Home", "\uD83C\uDFE0"),
    DrawerNavItem("daily", "Daily Challenge", "\uD83D\uDCC5"),
    DrawerNavItem("shop", "Shop", "\uD83D\uDECD\uFE0F"),
    DrawerNavItem("board", "Leaderboard", "\uD83C\uDFC6")
)

internal val AVATAR_CHOICES = listOf(
    "\uD83E\uDD8A", "\uD83D\uDC09", "\uD83E\uDD84", "\uD83E\uDD16",
    "\uD83E\uDD81", "\uD83C\uDF19", "\uD83D\uDC8E", "\uD83D\uDD25"
)

@Composable
internal fun MusicBackgroundLifecycleObserver(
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
internal fun UltimaSceneBackdrop() {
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
internal fun DriftingMascot(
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
internal fun HomeSettingsIcon(modifier: Modifier = Modifier) {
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
internal fun HomePlayTriangleIcon(modifier: Modifier = Modifier) {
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
internal fun HomeIconButton(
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
internal fun HomeCoinPill(coins: Int) {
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
internal fun HomeStatChip(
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
internal fun HomeLogo() {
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
internal fun HomeAvatarBadge(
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
                    .padding(vertical = 6.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(2.dp)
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

@Composable
internal fun ImmersiveWipeLaunch(
    level: Int,
    themeName: String
) {
    val density = LocalDensity.current

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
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

        Box(
            modifier = Modifier
                .fillMaxSize()
                .graphicsLayer { translationY = darkPanel.value * screenHpx }
                .background(Color(0xFF0B1020))
        )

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
                    text = "LEVEL $level \u00B7 $themeName",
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

@Composable
internal fun ProfilePopBadge(avatar: String) {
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
