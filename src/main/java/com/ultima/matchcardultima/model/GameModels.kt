package com.ultima.matchcardultima.model

enum class ScreenRoute {
    HOME,
    LEVELS,
    SHOP,
    GAME,
    LEADERBOARD,
    TWO_PLAYER
}

data class CardItem(
    val id: Int,
    val symbol: String,
    val isFaceUp: Boolean = false,
    val isMatched: Boolean = false,
    val isHinted: Boolean = false
)

data class LevelConfig(
    val levelNumber: Int,
    val rows: Int,
    val columns: Int,
    val pairCount: Int,
    val threeStarMaxMoves: Int,
    val twoStarMaxMoves: Int,
    val timeLimitSeconds: Int? = null,
    val moveLimit: Int? = null,
    val rewardCoins: Int = 10
) {
    val totalCards: Int get() = pairCount * 2
    val hasTimer: Boolean get() = timeLimitSeconds != null
    val hasMoveLimit: Boolean get() = moveLimit != null
    val difficultyTag: String
        get() = when {
            hasTimer && hasMoveLimit -> "\u23f1\ud83c\udfaf"
            hasTimer -> "\u23f1"
            hasMoveLimit -> "\ud83c\udfaf"
            else -> ""
        }
}

data class GameUiState(
    val currentScreen: ScreenRoute = ScreenRoute.HOME,
    val currentLevel: Int = 1,
    val unlockedLevel: Int = 1,
    val levelStars: Map<Int, Int> = emptyMap(),
    val coins: Int = 150,
    val moves: Int = 0,
    val rows: Int = 4,
    val columns: Int = 4,
    val cards: List<CardItem> = emptyList(),
    val selectedCardIds: List<Int> = emptyList(),
    val isCheckingMatch: Boolean = false,
    val isLevelComplete: Boolean = false,
    val isLevelFailed: Boolean = false,
    val isAllLevelsComplete: Boolean = false,
    val hasInProgressGame: Boolean = false,
    val lastEarnedStars: Int = 0,
    val lastEarnedCoins: Int = 0,
    val peekCount: Int = 1,
    val hintCount: Int = 1,
    val shieldCount: Int = 1,
    val isPeeking: Boolean = false,
    val hasShield: Boolean = false,
    val comboStreak: Int = 0,
    val powerUpMessage: String? = null,
    val shopMessage: String? = null,
    val soundAndHapticsEnabled: Boolean = true,
    val musicEnabled: Boolean = true,
    val sfxVolume: Float = 1f,
    val musicVolume: Float = 0.45f,
    val isPreview: Boolean = false,
    val isPaused: Boolean = false,
    val timeLimitSeconds: Int? = null,
    val timeRemainingSeconds: Int = 0,
    val moveLimit: Int? = null,
    val streak: Int = 0,
    val bestStreak: Int = 0,
    val streakMessage: String? = null,
    val achievementToast: String? = null,
    val failReason: String? = null
)

object PowerUpCosts {
    const val PEEK = 50
    const val HINT = 40
    const val SHIELD = 70
}

object StageTwoLevels {

    const val TOTAL_LEVELS = 100

    val levels: List<LevelConfig> = (1..TOTAL_LEVELS).map { levelNum ->
        val layout = layoutForLevel(levelNum)
        val pairs = layout.pairCount
        val rows = if (pairs == 0) 1 else kotlin.math.ceil((pairs * 2).toDouble() / layout.columns.toDouble()).toInt()
        val threeStar = kotlin.math.max(pairs, (pairs * 1.35).toInt())
        val twoStar = kotlin.math.max(threeStar + 2, (pairs * 1.85).toInt())

        val timeLimit: Int? = when {
            levelNum in 20..39 -> (pairs * 8 - levelNum).coerceAtLeast(30)
            levelNum >= 70 -> (pairs * 9 - levelNum / 2).coerceAtLeast(45)
            else -> null
        }
        val moveLimit: Int? = when {
            levelNum in 40..69 -> (pairs * 2.1).toInt() + 4
            levelNum >= 70 -> (pairs * 2.0).toInt() + 3
            else -> null
        }

        LevelConfig(
            levelNumber = levelNum,
            rows = rows,
            columns = layout.columns,
            pairCount = pairs,
            threeStarMaxMoves = threeStar,
            twoStarMaxMoves = twoStar,
            timeLimitSeconds = timeLimit,
            moveLimit = moveLimit,
            rewardCoins = 10 + levelNum / 2
        )
    }

    private data class LayoutSpec(val columns: Int, val pairCount: Int)

    private fun layoutForLevel(levelNumber: Int): LayoutSpec = when {
        levelNumber == 1 -> LayoutSpec(columns = 2, pairCount = 2)
        levelNumber == 2 -> LayoutSpec(columns = 3, pairCount = 3)
        levelNumber <= 4 -> LayoutSpec(columns = 4, pairCount = 4)
        levelNumber <= 8 -> LayoutSpec(columns = 4, pairCount = 6)
        levelNumber <= 16 -> LayoutSpec(columns = 4, pairCount = 8)
        levelNumber <= 24 -> LayoutSpec(columns = 5, pairCount = 10)
        levelNumber <= 32 -> LayoutSpec(columns = 6, pairCount = 12)
        levelNumber <= 40 -> LayoutSpec(columns = 6, pairCount = 15)
        levelNumber <= 46 -> LayoutSpec(columns = 6, pairCount = 18)
        levelNumber <= 60 -> LayoutSpec(columns = 6, pairCount = 20)
        levelNumber <= 75 -> LayoutSpec(columns = 6, pairCount = 21)
        else -> LayoutSpec(columns = 6, pairCount = 24)
    }

    fun configFor(levelNumber: Int): LevelConfig {
        val clamped = levelNumber.coerceIn(1, levels.size)
        return levels[clamped - 1]
    }

    fun starsFor(levelNumber: Int, movesUsed: Int): Int {
        val config = configFor(levelNumber)
        return when {
            movesUsed <= config.threeStarMaxMoves -> 3
            movesUsed <= config.twoStarMaxMoves -> 2
            else -> 1
        }
    }
}
