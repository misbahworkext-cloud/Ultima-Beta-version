package com.ultima.matchcardultima.model

enum class ScreenRoute {
    HOME,
    LEVELS,
    SHOP,
    GAME,
    LEADERBOARD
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
    val targetMoves: Int = 20,
    val rewardCoins: Int = 25
)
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
    val isTwoPlayerMode: Boolean = false,
    val currentPlayer: Int = 1,
    val playerOneScore: Int = 0,
    val playerTwoScore: Int = 0
)

object PowerUpCosts {
    const val PEEK = 40
    const val HINT = 35
    const val SHIELD = 50
}

object StageTwoLevels {
    val levels: List<LevelConfig> = (1..50).map { levelNum ->
        val pairs = when {
            levelNum <= 3 -> 4
            levelNum <= 8 -> 6
            levelNum <= 15 -> 8
            levelNum <= 25 -> 10
            else -> 12
        }
        val totalCards = pairs * 2
        val columns = when {
            totalCards <= 8 -> 4
            totalCards <= 12 -> 4
            totalCards <= 16 -> 4
            totalCards <= 20 -> 5
            else -> 6
        }
        val rows = (totalCards + columns - 1) / columns
        LevelConfig(
            levelNumber = levelNum,
            rows = rows,
            columns = columns,
            targetMoves = pairs + 4 + (levelNum / 5),
            rewardCoins = 20 + (levelNum * 3)
        )
    }
}