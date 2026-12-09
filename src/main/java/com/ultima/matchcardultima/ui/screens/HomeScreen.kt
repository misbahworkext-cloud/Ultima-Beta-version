package com.ultima.matchcardultima.ui.screens

import android.content.Context
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ultima.matchcardultima.model.GameUiState
import com.ultima.matchcardultima.model.ScreenRoute
import com.ultima.matchcardultima.viewmodel.GameViewModel
import kotlinx.coroutines.delay

private const val PROFILE_PREFS_NAME = "ultima_profile_prefs"
private const val KEY_PROFILE_NAME = "profile_nickname"
private const val KEY_PROFILE_AVATAR = "profile_avatar"

private enum class HomeSubView {
    MAIN,
    SETTINGS,
    PROFILE,
    DAILY_CHALLENGE
}

private enum class LaunchMode {
    NONE,
    SOLO
}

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
        mutableStateOf(prefs.getString(KEY_PROFILE_AVATAR, "\uD83E\uDD8A") ?: "\uD83E\uDD8A")
    }
    var difficulty by rememberSaveable { mutableStateOf("Normal") }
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
    val totalStars = state.levelStars.values.sum()
    val streakDays = state.streak.coerceAtMost(7)

    val totalPairs = (state.cards.size / 2).coerceAtLeast(10)
    val matchedPairs = if (hasMidLevelProgress) {
        (state.cards.count { it.isMatched } / 2).coerceAtMost(totalPairs)
    } else {
        0
    }
    val earnedStars = (state.levelStars[targetPlayLevel] ?: 0).coerceIn(0, 3)
    val starsDisplay = buildString {
        repeat(earnedStars) { append("\u2605") }
        repeat(3 - earnedStars) { append("\u2606") }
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

    val requestSoloLaunch: () -> Unit = {
        if (launchMode == LaunchMode.NONE && !profilePopVisible) {
            subView = HomeSubView.MAIN
            launchMode = LaunchMode.SOLO
        }
    }

    LaunchedEffect(launchMode) {
        when (launchMode) {
            LaunchMode.SOLO -> {
                delay(840)
                if (hasMidLevelProgress) {
                    viewModel.continueGame()
                } else {
                    viewModel.startPlay(targetPlayLevel)
                }
                launchMode = LaunchMode.NONE
            }
            LaunchMode.NONE -> Unit
        }
    }

    LaunchedEffect(state.achievementToast) {
        if (state.achievementToast != null) {
            delay(3200L)
            viewModel.clearAchievementToast()
        }
    }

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

    fun subViewEnter(target: HomeSubView) = when (target) {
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

    Box(modifier = Modifier.fillMaxSize()) {
        if (subView != HomeSubView.PROFILE) {
            UltimaSceneBackdrop()
        }

        AnimatedContent(
            targetState = subView,
            transitionSpec = {
                subViewEnter(targetState).togetherWith(fadeOut(tween(120)))
            },
            label = "homeSubViewTransition"
        ) { activeSubView ->
            when (activeSubView) {
                HomeSubView.SETTINGS -> {
                    HomeSettingsPage(
                        soundEnabled = state.soundAndHapticsEnabled,
                        musicEnabled = state.musicEnabled,
                        hapticsEnabled = state.soundAndHapticsEnabled,
                        sfxVolume = state.sfxVolume,
                        musicVolume = state.musicVolume,
                        autoHintReminder = autoHintReminder,
                        difficulty = difficulty,
                        onToggleSound = { viewModel.setSoundEffectsEnabled(it) },
                        onSfxVolumeChange = { vol ->
                            viewModel.setSfxVolume(vol)
                        },
                        onToggleMusic = { viewModel.setMusicEnabled(it) },
                        onMusicVolumeChange = { vol ->
                            viewModel.setMusicVolume(vol)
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
                        bestStreak = state.bestStreak,
                        totalStars = totalStars,
                        difficulty = difficulty,
                        coins = state.coins,
                        unlockedLevel = state.unlockedLevel,
                        onSaveProfile = { updatedName, updatedAvatar ->
                            saveProfile(updatedName, updatedAvatar)
                            subView = HomeSubView.MAIN
                        },
                        onBack = { subView = HomeSubView.MAIN }
                    )
                }

                HomeSubView.DAILY_CHALLENGE -> {
                    DailyChallengePage(
                        state = state,
                        viewModel = viewModel,
                        onBack = { subView = HomeSubView.MAIN }
                    )
                }

                HomeSubView.MAIN -> {
                    MainHomeLayout(
                        state = state,
                        viewModel = viewModel,
                        nickname = nickname,
                        avatar = avatar,
                        actionTitle = actionTitle,
                        currentThemeName = currentThemeName,
                        targetPlayLevel = targetPlayLevel,
                        starsDisplay = starsDisplay,
                        matchedPairs = matchedPairs,
                        totalPairs = totalPairs,
                        totalStars = totalStars,
                        streakDays = streakDays,
                        animatedRingProgress = animatedRingProgress,
                        sonarScale = sonarScale,
                        sonarAlpha = sonarAlpha,
                        widgetFloatY = widgetFloatY,
                        flameScale = flameScale,
                        flameGlowScale = flameGlowScale,
                        mascotTilt = mascotTilt,
                        onProfileOpen = { profilePopVisible = true },
                        onSoloLaunch = requestSoloLaunch,
                        onTwoPlayer = { viewModel.openTwoPlayer() },
                        onOpenLevels = openLevelsAction,
                        onOpenBoard = openBoardAction,
                        onOpenSettings = { subView = HomeSubView.SETTINGS },
                        onOpenDaily = { subView = HomeSubView.DAILY_CHALLENGE }
                    )
                }
            }
        }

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
                LaunchMode.NONE -> Box(modifier = Modifier.fillMaxSize())
            }
        }

        AnimatedVisibility(
            visible = profilePopVisible,
            enter = fadeIn(tween(100)),
            exit = fadeOut(tween(150))
        ) {
            LaunchedEffect(Unit) {
                delay(480)
                subView = HomeSubView.PROFILE
                profilePopVisible = false
            }
            ProfilePopBadge(avatar = avatar)
        }
    }
}

@Composable
private fun MainHomeLayout(
    state: GameUiState,
    viewModel: GameViewModel,
    nickname: String,
    avatar: String,
    actionTitle: String,
    currentThemeName: String,
    targetPlayLevel: Int,
    starsDisplay: String,
    matchedPairs: Int,
    totalPairs: Int,
    totalStars: Int,
    streakDays: Int,
    animatedRingProgress: Float,
    sonarScale: Float,
    sonarAlpha: Float,
    widgetFloatY: Float,
    flameScale: Float,
    flameGlowScale: Float,
    mascotTilt: Float,
    onProfileOpen: () -> Unit,
    onSoloLaunch: () -> Unit,
    onTwoPlayer: () -> Unit,
    onOpenLevels: () -> Unit,
    onOpenBoard: () -> Unit,
    onOpenSettings: () -> Unit,
    onOpenDaily: () -> Unit
) {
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
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    modifier = Modifier.clickable(onClick = onProfileOpen),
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
                            text = "\u2605 $totalStars \u2022 \uD83D\uDD25 ${state.streak}",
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
                    HomeIconButton(onClick = onOpenSettings) {
                        HomeSettingsIcon()
                    }
                }
            }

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
                        .clickable(onClick = onSoloLaunch)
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
                            text = "Level $targetPlayLevel \u00B7",
                            color = Color.White.copy(alpha = 0.65f),
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Medium
                        )
                        Text(
                            text = starsDisplay,
                            color = Color(0xFFFBBF24),
                            fontSize = 12.sp
                        )
                        if (matchedPairs > 0) {
                            Text(
                                text = "$matchedPairs/$totalPairs pairs",
                                color = Color.White.copy(alpha = 0.65f),
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Medium
                            )
                        }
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
                                .clickable(onClick = onSoloLaunch),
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
                            .clickable(onClick = onTwoPlayer)
                            .padding(horizontal = 16.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(text = "\uD83E\uDD1D", fontSize = 13.sp)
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
                            .clickable(onClick = onOpenBoard)
                            .padding(horizontal = 16.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(text = "\uD83C\uDFC6", fontSize = 13.sp)
                        Text(
                            text = "League",
                            color = Color(0xFFFDE68A),
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }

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
                            .clickable(onClick = onOpenLevels)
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
                            .clickable(onClick = onOpenDaily)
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
                                text = "\uD83D\uDD25",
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
                                text = "$streakDays Day Streak",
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
                onSelectDaily = onOpenDaily,
                onSelectHome = { }
            )
        }
    }
}
