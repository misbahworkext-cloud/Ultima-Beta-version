package com.ultima.matchcardultima.viewmodel

import android.app.Application
import android.content.Context
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.ultima.matchcardultima.model.CardItem
import com.ultima.matchcardultima.model.GameUiState
import com.ultima.matchcardultima.model.PowerUpCosts
import com.ultima.matchcardultima.model.ScreenRoute
import com.ultima.matchcardultima.model.StageTwoLevels
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import org.json.JSONArray
import org.json.JSONObject

class GameViewModel(application: Application) : AndroidViewModel(application) {

    private val prefs = application.getSharedPreferences("ultima_save_prefs", Context.MODE_PRIVATE)
    private val soundManager = SoundManager(application)

    var uiState by mutableStateOf(GameUiState())
        private set

    private val baseSymbols = listOf(
        "A", "B", "C", "D", "E", "F", "G", "H", "I", "J", "K", "L"
    )

    init {
        restoreSavedProgress()
        soundManager.setGameplayMusicActive(uiState.currentScreen == ScreenRoute.GAME)
        soundManager.updateSettings(
            soundEffectsOn = uiState.soundAndHapticsEnabled,
            backgroundMusicOn = uiState.musicEnabled
        )
    }

    fun setSoundEffectsEnabled(enabled: Boolean) {
        uiState = uiState.copy(soundAndHapticsEnabled = enabled)
        prefs.edit().putBoolean("sound_haptics", enabled).apply()
        soundManager.updateSettings(
            soundEffectsOn = enabled,
            backgroundMusicOn = uiState.musicEnabled
        )
        if (enabled) {
            soundManager.playSfx(SoundEffect.FLIP)
        }
    }

    fun setMusicEnabled(enabled: Boolean) {
        uiState = uiState.copy(musicEnabled = enabled)
        prefs.edit().putBoolean("music_enabled", enabled).apply()
        soundManager.updateSettings(
            soundEffectsOn = uiState.soundAndHapticsEnabled,
            backgroundMusicOn = enabled
        )
    }

    fun onAppPaused() {
        soundManager.pauseMusic()
    }

    fun onAppResumed() {
        soundManager.startOrResumeMusic()
    }

    override fun onCleared() {
        soundManager.release()
        super.onCleared()
    }

    fun openHome() {
        soundManager.playSfx(SoundEffect.FLIP)
        saveSavedProgress()
        soundManager.setGameplayMusicActive(false)
        uiState = uiState.copy(
            currentScreen = ScreenRoute.HOME,
            shopMessage = null,
            powerUpMessage = null
        )
    }

    fun openLevels() {
        soundManager.playSfx(SoundEffect.FLIP)
        saveSavedProgress()
        soundManager.setGameplayMusicActive(false)
        uiState = uiState.copy(
            currentScreen = ScreenRoute.LEVELS,
            shopMessage = null,
            powerUpMessage = null
        )
    }

    fun openShop() {
        soundManager.playSfx(SoundEffect.FLIP)
        saveSavedProgress()
        soundManager.setGameplayMusicActive(false)
        uiState = uiState.copy(
            currentScreen = ScreenRoute.SHOP,
            shopMessage = null,
            powerUpMessage = null
        )
    }

    fun openLeaderboard() {
        soundManager.playSfx(SoundEffect.FLIP)
        saveSavedProgress()
        soundManager.setGameplayMusicActive(false)
        uiState = uiState.copy(
            currentScreen = ScreenRoute.LEADERBOARD,
            shopMessage = null,
            powerUpMessage = null
        )
    }

    fun setTwoPlayerMode(enabled: Boolean) {
        uiState = uiState.copy(isTwoPlayerMode = enabled)
        saveSavedProgress()
    }

    fun toggleSoundAndHaptics() {
        setSoundEffectsEnabled(!uiState.soundAndHapticsEnabled)
    }

    fun startPlay(levelNumber: Int = uiState.unlockedLevel.coerceAtLeast(1)) {
        soundManager.playSfx(SoundEffect.FLIP)
        soundManager.setGameplayMusicActive(true)
        val safeLevelNumber = levelNumber.coerceIn(1, StageTwoLevels.levels.size)
        val config = StageTwoLevels.levels.firstOrNull { it.levelNumber == safeLevelNumber }
            ?: StageTwoLevels.levels.first()

        val pairCount = ((config.rows * config.columns) / 2).coerceIn(2, baseSymbols.size)
        val deckSymbols = (baseSymbols.take(pairCount) + baseSymbols.take(pairCount))
            .shuffled()
            .take(config.rows * config.columns)

        val newCards = deckSymbols.mapIndexed { index, symbol ->
            CardItem(
                id = index,
                symbol = symbol,
                isFaceUp = false,
                isMatched = false,
                isHinted = false
            )
        }

        uiState = uiState.copy(
            currentScreen = ScreenRoute.GAME,
            currentLevel = config.levelNumber,
            moves = 0,
            rows = config.rows,
            columns = config.columns,
            cards = newCards,
            selectedCardIds = emptyList(),
            isCheckingMatch = false,
            isLevelComplete = false,
            isAllLevelsComplete = false,
            hasInProgressGame = false,
            lastEarnedStars = 0,
            lastEarnedCoins = 0,
            isPeeking = false,
            hasShield = false,
            comboStreak = 0,
            powerUpMessage = null,
            shopMessage = null,
            currentPlayer = 1,
            playerOneScore = 0,
            playerTwoScore = 0
        )

        clearMidGameSnapshot()
        saveSavedProgress()
    }

    fun continueGame() {
        soundManager.playSfx(SoundEffect.FLIP)
        if (uiState.hasInProgressGame && !uiState.isLevelComplete && uiState.cards.isNotEmpty()) {
            soundManager.setGameplayMusicActive(true)
            uiState = uiState.copy(
                currentScreen = ScreenRoute.GAME,
                isTwoPlayerMode = false,
                shopMessage = null,
                powerUpMessage = null
            )
        } else {
            startPlay(uiState.unlockedLevel.coerceAtLeast(1))
        }
    }

    fun restartLevel() {
        startPlay(uiState.currentLevel)
    }

    fun nextLevel() {
        val nextNum = if (uiState.currentLevel < StageTwoLevels.levels.size) {
            uiState.currentLevel + 1
        } else {
            1
        }
        startPlay(nextNum)
    }

    fun onCardClicked(cardId: Int) {
        val s = uiState
        if (s.isCheckingMatch || s.isLevelComplete || s.isPeeking) return
        if (cardId in s.selectedCardIds) return

        val target = s.cards.firstOrNull { it.id == cardId } ?: return
        if (target.isFaceUp || target.isMatched) return

        soundManager.playSfx(SoundEffect.FLIP)

        val flippedCards = s.cards.map { card ->
            if (card.id == cardId) card.copy(isFaceUp = true, isHinted = false) else card
        }
        val nextSelected = s.selectedCardIds + cardId

        if (nextSelected.size < 2) {
            uiState = s.copy(
                cards = flippedCards,
                selectedCardIds = nextSelected,
                hasInProgressGame = true
            )
            saveSavedProgress()
            return
        }

        val firstId = nextSelected[0]
        val secondId = nextSelected[1]
        val firstCard = flippedCards.firstOrNull { it.id == firstId }
        val secondCard = flippedCards.firstOrNull { it.id == secondId }

        if (firstCard == null || secondCard == null) {
            uiState = s.copy(
                cards = flippedCards,
                selectedCardIds = emptyList(),
                isCheckingMatch = false,
                hasInProgressGame = true
            )
            saveSavedProgress()
            return
        }

        val nextMoves = s.moves + 1
        val isMatch = firstCard.symbol == secondCard.symbol

        if (isMatch) {
            val matchedCards = flippedCards.map { card ->
                if (card.id == firstId || card.id == secondId) {
                    card.copy(isMatched = true, isFaceUp = true, isHinted = false)
                } else {
                    card
                }
            }
            val nextCombo = s.comboStreak + 1
            val p1Score = if (s.isTwoPlayerMode && s.currentPlayer == 1) s.playerOneScore + 1 else s.playerOneScore
            val p2Score = if (s.isTwoPlayerMode && s.currentPlayer == 2) s.playerTwoScore + 1 else s.playerTwoScore
            val allMatched = matchedCards.all { it.isMatched }

            if (allMatched) {
                soundManager.playSfx(SoundEffect.COMPLETE)
                soundManager.setGameplayMusicActive(false)
                val levelConfig = StageTwoLevels.levels.firstOrNull { it.levelNumber == s.currentLevel }
                val targetMoves = levelConfig?.targetMoves ?: 12
                val earnedStars = when {
                    nextMoves <= targetMoves -> 3
                    nextMoves <= targetMoves + 5 -> 2
                    else -> 1
                }
                val bonusComboCoins = (nextCombo * 3).coerceAtMost(24)
                val earnedCoins = (levelConfig?.rewardCoins ?: 25) + bonusComboCoins
                val prevStars = s.levelStars[s.currentLevel] ?: 0
                val updatedStars = s.levelStars + (s.currentLevel to maxOf(prevStars, earnedStars))
                val nextUnlocked = if (s.currentLevel < StageTwoLevels.levels.size) {
                    maxOf(s.unlockedLevel, s.currentLevel + 1)
                } else {
                    s.unlockedLevel
                }
                val isAllComplete = s.currentLevel == StageTwoLevels.levels.size

                uiState = s.copy(
                    cards = matchedCards,
                    selectedCardIds = emptyList(),
                    moves = nextMoves,
                    isCheckingMatch = false,
                    isLevelComplete = true,
                    isAllLevelsComplete = isAllComplete,
                    hasInProgressGame = false,
                    lastEarnedStars = earnedStars,
                    lastEarnedCoins = earnedCoins,
                    coins = s.coins + earnedCoins,
                    levelStars = updatedStars,
                    unlockedLevel = nextUnlocked,
                    comboStreak = nextCombo,
                    playerOneScore = p1Score,
                    playerTwoScore = p2Score,
                    powerUpMessage = null
                )
                clearMidGameSnapshot()
                saveSavedProgress()
            } else {
                if (nextCombo >= 3) {
                    soundManager.playSfx(SoundEffect.HATRIC)
                } else {
                    soundManager.playSfx(SoundEffect.MATCH)
                }
                uiState = s.copy(
                    cards = matchedCards,
                    selectedCardIds = emptyList(),
                    moves = nextMoves,
                    isCheckingMatch = false,
                    hasInProgressGame = true,
                    comboStreak = nextCombo,
                    playerOneScore = p1Score,
                    playerTwoScore = p2Score
                )
                saveSavedProgress()
            }
        } else {
            soundManager.playSfx(SoundEffect.MISS)
            val shieldProtected = s.hasShield
            val nextCombo = if (shieldProtected) s.comboStreak else 0
            val nextTurnPlayer = if (s.isTwoPlayerMode) {
                if (s.currentPlayer == 1) 2 else 1
            } else {
                s.currentPlayer
            }

            uiState = s.copy(
                cards = flippedCards,
                selectedCardIds = nextSelected,
                moves = nextMoves,
                isCheckingMatch = true,
                hasInProgressGame = true,
                hasShield = false,
                comboStreak = nextCombo,
                currentPlayer = nextTurnPlayer,
                powerUpMessage = if (shieldProtected) "Shield protected your combo streak!" else s.powerUpMessage
            )

            viewModelScope.launch {
                delay(650L)
                val resetCards = uiState.cards.map { card ->
                    if ((card.id == firstId || card.id == secondId) && !card.isMatched) {
                        card.copy(isFaceUp = false)
                    } else {
                        card
                    }
                }
                uiState = uiState.copy(
                    cards = resetCards,
                    selectedCardIds = emptyList(),
                    isCheckingMatch = false,
                    hasInProgressGame = true
                )
                saveSavedProgress()
            }
        }
    }

    fun buyPeek() {
        if (uiState.coins < PowerUpCosts.PEEK) {
            uiState = uiState.copy(shopMessage = "Not enough coins for Peek!")
            return
        }
        soundManager.playSfx(SoundEffect.PURCHASE)
        uiState = uiState.copy(
            coins = uiState.coins - PowerUpCosts.PEEK,
            peekCount = uiState.peekCount + 1,
            shopMessage = "Bought 1x Peek!"
        )
        saveSavedProgress()
    }

    fun buyHint() {
        if (uiState.coins < PowerUpCosts.HINT) {
            uiState = uiState.copy(shopMessage = "Not enough coins for Hint!")
            return
        }
        soundManager.playSfx(SoundEffect.PURCHASE)
        uiState = uiState.copy(
            coins = uiState.coins - PowerUpCosts.HINT,
            hintCount = uiState.hintCount + 1,
            shopMessage = "Bought 1x Hint!"
        )
        saveSavedProgress()
    }

    fun buyShield() {
        if (uiState.coins < PowerUpCosts.SHIELD) {
            uiState = uiState.copy(shopMessage = "Not enough coins for Shield!")
            return
        }
        soundManager.playSfx(SoundEffect.PURCHASE)
        uiState = uiState.copy(
            coins = uiState.coins - PowerUpCosts.SHIELD,
            shieldCount = uiState.shieldCount + 1,
            shopMessage = "Bought 1x Shield!"
        )
        saveSavedProgress()
    }

    fun usePeekPowerUp() {
        val s = uiState
        if (s.peekCount <= 0 || s.isPeeking || s.isLevelComplete) {
            uiState = s.copy(powerUpMessage = "No Peek power-ups left.")
            return
        }

        soundManager.playSfx(SoundEffect.VIEW)
        uiState = s.copy(
            peekCount = s.peekCount - 1,
            isPeeking = true,
            selectedCardIds = emptyList(),
            powerUpMessage = "Peeking at cards..."
        )

        viewModelScope.launch {
            delay(1500L)
            uiState = uiState.copy(
                isPeeking = false,
                powerUpMessage = null
            )
            saveSavedProgress()
        }
    }

    fun useHintPowerUp() {
        val s = uiState
        if (s.hintCount <= 0 || s.isLevelComplete) {
            uiState = s.copy(powerUpMessage = "No Hint power-ups left.")
            return
        }

        val unmatched = s.cards.filter { !it.isMatched }
        val pairSymbol = unmatched.groupBy { it.symbol }
            .values
            .firstOrNull { it.size >= 2 }
            ?.firstOrNull()
            ?.symbol

        if (pairSymbol == null) {
            uiState = s.copy(powerUpMessage = "No unmatched pairs left.")
            return
        }

        soundManager.playSfx(SoundEffect.HINT)
        val hintPairIds = unmatched.filter { it.symbol == pairSymbol }.take(2).map { it.id }.toSet()
        val updatedCards = s.cards.map { card ->
            if (card.id in hintPairIds) card.copy(isHinted = true) else card
        }

        uiState = s.copy(
            hintCount = s.hintCount - 1,
            cards = updatedCards,
            powerUpMessage = "Matching pair highlighted!"
        )
        saveSavedProgress()
    }

    fun useShieldPowerUp() {
        val s = uiState
        if (s.shieldCount <= 0 || s.hasShield || s.isLevelComplete) {
            uiState = s.copy(
                powerUpMessage = if (s.hasShield) "Shield is already active!" else "No Shield power-ups left."
            )
            return
        }

        soundManager.playSfx(SoundEffect.SHIELD)
        uiState = s.copy(
            shieldCount = s.shieldCount - 1,
            hasShield = true,
            powerUpMessage = "Shield active for your next miss!"
        )
        saveSavedProgress()
    }

    private fun saveSavedProgress() {
        val s = uiState
        val starsObj = JSONObject()
        s.levelStars.forEach { (lvl, starCount) ->
            starsObj.put(lvl.toString(), starCount)
        }

        val editor = prefs.edit()
            .putInt("coins", s.coins)
            .putInt("unlocked_level", s.unlockedLevel)
            .putString("level_stars_json", starsObj.toString())
            .putInt("peek_count", s.peekCount)
            .putInt("hint_count", s.hintCount)
            .putInt("shield_count", s.shieldCount)
            .putBoolean("sound_haptics", s.soundAndHapticsEnabled)
            .putBoolean("music_enabled", s.musicEnabled)

        if (s.hasInProgressGame && !s.isLevelComplete && s.cards.isNotEmpty() && !s.isTwoPlayerMode) {
            val cardsArray = JSONArray()
            s.cards.forEach { card ->
                cardsArray.put(
                    JSONObject().apply {
                        put("id", card.id)
                        put("symbol", card.symbol)
                        put("isFaceUp", card.isFaceUp)
                        put("isMatched", card.isMatched)
                        put("isHinted", card.isHinted)
                    }
                )
            }
            editor
                .putBoolean("has_in_progress", true)
                .putInt("saved_level", s.currentLevel)
                .putInt("saved_moves", s.moves)
                .putInt("saved_rows", s.rows)
                .putInt("saved_columns", s.columns)
                .putInt("saved_combo", s.comboStreak)
                .putBoolean("saved_shield", s.hasShield)
                .putString("saved_cards_json", cardsArray.toString())
        } else {
            editor
                .putBoolean("has_in_progress", false)
                .remove("saved_cards_json")
        }

        editor.apply()
    }

    private fun clearMidGameSnapshot() {
        prefs.edit()
            .putBoolean("has_in_progress", false)
            .remove("saved_cards_json")
            .apply()
    }

    private fun restoreSavedProgress() {
        val restoredStars = mutableMapOf<Int, Int>()
        val starsJson = prefs.getString("level_stars_json", null)
        if (!starsJson.isNullOrBlank()) {
            try {
                val obj = JSONObject(starsJson)
                obj.keys().forEach { key ->
                    val lvl = key.toIntOrNull()
                    if (lvl != null) {
                        restoredStars[lvl] = obj.optInt(key, 0)
                    }
                }
            } catch (_: Exception) {
            }
        }

        val restoredCards = mutableListOf<CardItem>()
        val hasSavedMidGame = prefs.getBoolean("has_in_progress", false)
        val savedCardsJson = prefs.getString("saved_cards_json", null)

        if (hasSavedMidGame && !savedCardsJson.isNullOrBlank()) {
            try {
                val array = JSONArray(savedCardsJson)
                for (i in 0 until array.length()) {
                    val item = array.getJSONObject(i)
                    restoredCards.add(
                        CardItem(
                            id = item.getInt("id"),
                            symbol = item.getString("symbol"),
                            isFaceUp = item.getBoolean("isFaceUp"),
                            isMatched = item.getBoolean("isMatched"),
                            isHinted = item.optBoolean("isHinted", false)
                        )
                    )
                }
            } catch (_: Exception) {
                restoredCards.clear()
            }
        }

        val validMidGame = hasSavedMidGame && restoredCards.isNotEmpty()

        uiState = uiState.copy(
            currentScreen = ScreenRoute.HOME,
            coins = prefs.getInt("coins", 150),
            unlockedLevel = prefs.getInt("unlocked_level", 1).coerceIn(1, StageTwoLevels.levels.size),
            levelStars = restoredStars,
            peekCount = prefs.getInt("peek_count", 1),
            hintCount = prefs.getInt("hint_count", 1),
            shieldCount = prefs.getInt("shield_count", 1),
            soundAndHapticsEnabled = prefs.getBoolean("sound_haptics", true),
            musicEnabled = prefs.getBoolean("music_enabled", true),
            currentLevel = if (validMidGame) prefs.getInt("saved_level", 1) else 1,
            moves = if (validMidGame) prefs.getInt("saved_moves", 0) else 0,
            rows = if (validMidGame) prefs.getInt("saved_rows", 4) else 4,
            columns = if (validMidGame) prefs.getInt("saved_columns", 4) else 4,
            comboStreak = if (validMidGame) prefs.getInt("saved_combo", 0) else 0,
            hasShield = if (validMidGame) prefs.getBoolean("saved_shield", false) else false,
            cards = if (validMidGame) restoredCards else emptyList(),
            hasInProgressGame = validMidGame,
            isLevelComplete = false,
            isTwoPlayerMode = false
        )
    }
}