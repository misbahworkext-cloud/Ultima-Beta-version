package com.ultima.matchcardultima.viewmodel

import android.app.Application
import android.content.Context
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.ultima.matchcardultima.model.AchievementDef
import com.ultima.matchcardultima.model.Achievements
import com.ultima.matchcardultima.model.CardItem
import com.ultima.matchcardultima.model.GameUiState
import com.ultima.matchcardultima.model.PowerUpCosts
import com.ultima.matchcardultima.model.ScreenRoute
import com.ultima.matchcardultima.model.StageTwoLevels
import com.ultima.matchcardultima.model.UltimaSymbols
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import org.json.JSONArray
import org.json.JSONObject

class GameViewModel(application: Application) : AndroidViewModel(application) {

    private val prefs = application.getSharedPreferences("ultima_save_prefs", Context.MODE_PRIVATE)
    private val statsPrefs = application.getSharedPreferences("ultima_stats_prefs", Context.MODE_PRIVATE)
    private var timerJob: Job? = null

    var uiState by mutableStateOf(GameUiState())
        private set

    init {
        SoundManager.init(application)
        restoreSavedProgress()
        SoundManager.setGameplayMusicActive(uiState.currentScreen == ScreenRoute.GAME)
        SoundManager.updateSettings(
            soundEffectsOn = uiState.soundAndHapticsEnabled,
            backgroundMusicOn = uiState.musicEnabled
        )
        SoundManager.updateVolumes(uiState.sfxVolume, uiState.musicVolume)
    }

    override fun onCleared() {
        timerJob?.cancel()
        SoundManager.release()
        super.onCleared()
    }

    // ------------------------------------------------------------------
    // Sound & volume
    // ------------------------------------------------------------------

    fun setSoundEffectsEnabled(enabled: Boolean) {
        uiState = uiState.copy(soundAndHapticsEnabled = enabled)
        prefs.edit().putBoolean("sound_haptics", enabled).apply()
        SoundManager.updateSettings(
            soundEffectsOn = enabled,
            backgroundMusicOn = uiState.musicEnabled
        )
        if (enabled) {
            SoundManager.playSfx(SoundEffect.FLIP)
        }
    }

    fun setMusicEnabled(enabled: Boolean) {
        uiState = uiState.copy(musicEnabled = enabled)
        prefs.edit().putBoolean("music_enabled", enabled).apply()
        SoundManager.updateSettings(
            soundEffectsOn = uiState.soundAndHapticsEnabled,
            backgroundMusicOn = enabled
        )
    }

    fun setSfxVolume(volume: Float) {
        val safe = volume.coerceIn(0f, 1f)
        uiState = uiState.copy(sfxVolume = safe)
        prefs.edit().putFloat("sfx_volume", safe).apply()
        SoundManager.updateVolumes(safe, uiState.musicVolume)
        if (safe > 0f && !uiState.soundAndHapticsEnabled) {
            setSoundEffectsEnabled(true)
        }
        if (safe > 0f) {
            SoundManager.playSfx(SoundEffect.FLIP)
        }
    }

    fun setMusicVolume(volume: Float) {
        val safe = volume.coerceIn(0f, 1f)
        uiState = uiState.copy(musicVolume = safe)
        prefs.edit().putFloat("music_volume", safe).apply()
        SoundManager.updateVolumes(uiState.sfxVolume, safe)
        if (safe > 0f && !uiState.musicEnabled) {
            setMusicEnabled(true)
        } else if (safe == 0f && uiState.musicEnabled) {
            setMusicEnabled(false)
        }
    }

    fun onAppPaused() {
        SoundManager.pauseMusic()
    }

    fun onAppResumed() {
        SoundManager.onAppForeground()
    }

    fun clearAchievementToast() {
        if (uiState.achievementToast != null) {
            uiState = uiState.copy(achievementToast = null)
        }
    }

    fun clearStreakMessage() {
        if (uiState.streakMessage != null) {
            uiState = uiState.copy(streakMessage = null)
        }
    }

    // ------------------------------------------------------------------
    // Navigation
    // ------------------------------------------------------------------

    fun openHome() {
        SoundManager.playSfx(SoundEffect.FLIP)
        saveSavedProgress()
        SoundManager.setGameplayMusicActive(false)
        uiState = uiState.copy(
            currentScreen = ScreenRoute.HOME,
            shopMessage = null,
            powerUpMessage = null
        )
    }

    fun openLevels() {
        SoundManager.playSfx(SoundEffect.FLIP)
        saveSavedProgress()
        SoundManager.setGameplayMusicActive(false)
        uiState = uiState.copy(
            currentScreen = ScreenRoute.LEVELS,
            shopMessage = null,
            powerUpMessage = null
        )
    }

    fun openShop() {
        SoundManager.playSfx(SoundEffect.FLIP)
        saveSavedProgress()
        SoundManager.setGameplayMusicActive(false)
        uiState = uiState.copy(
            currentScreen = ScreenRoute.SHOP,
            shopMessage = null,
            powerUpMessage = null
        )
    }

    fun openLeaderboard() {
        SoundManager.playSfx(SoundEffect.FLIP)
        saveSavedProgress()
        SoundManager.setGameplayMusicActive(false)
        uiState = uiState.copy(
            currentScreen = ScreenRoute.LEADERBOARD,
            shopMessage = null,
            powerUpMessage = null
        )
    }

    fun openTwoPlayer() {
        SoundManager.playSfx(SoundEffect.FLIP)
        saveSavedProgress()
        SoundManager.setGameplayMusicActive(false)
        uiState = uiState.copy(
            currentScreen = ScreenRoute.TWO_PLAYER,
            shopMessage = null,
            powerUpMessage = null
        )
    }

    // ------------------------------------------------------------------
    // Level lifecycle
    // ------------------------------------------------------------------

    fun startPlay(levelNumber: Int = uiState.unlockedLevel.coerceAtLeast(1)) {
        SoundManager.playSfx(SoundEffect.FLIP)
        SoundManager.setGameplayMusicActive(true)
        timerJob?.cancel()

        val config = StageTwoLevels.configFor(levelNumber)
        val symbols = UltimaSymbols.forLevel(config.levelNumber, config.pairCount)
        val deckSymbols = (symbols + symbols).shuffled()

        val newCards = deckSymbols.mapIndexed { index, symbol ->
            CardItem(id = index, symbol = symbol)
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
            isLevelFailed = false,
            isAllLevelsComplete = false,
            hasInProgressGame = false,
            lastEarnedStars = 0,
            lastEarnedCoins = 0,
            isPeeking = false,
            hasShield = false,
            comboStreak = 0,
            powerUpMessage = null,
            shopMessage = null,
            isPreview = true,
            isPaused = false,
            timeLimitSeconds = config.timeLimitSeconds,
            timeRemainingSeconds = config.timeLimitSeconds ?: 0,
            moveLimit = config.moveLimit,
            failReason = null,
            streakMessage = null
        )

        clearMidGameSnapshot()
        saveSavedProgress()

        viewModelScope.launch {
            val previewMs = if (newCards.size >= 36) 1500L else 1200L
            delay(previewMs)
            if (uiState.currentLevel == config.levelNumber && uiState.currentScreen == ScreenRoute.GAME) {
                uiState = uiState.copy(isPreview = false)
                startTimerIfNeeded()
                saveSavedProgress()
            }
        }
    }

    fun continueGame() {
        SoundManager.playSfx(SoundEffect.FLIP)
        if (uiState.hasInProgressGame && !uiState.isLevelComplete && uiState.cards.isNotEmpty()) {
            SoundManager.setGameplayMusicActive(true)
            uiState = uiState.copy(
                currentScreen = ScreenRoute.GAME,
                isPreview = false,
                isPaused = false,
                shopMessage = null,
                powerUpMessage = null
            )
            startTimerIfNeeded()
        } else {
            startPlay(uiState.unlockedLevel.coerceAtLeast(1))
        }
    }

    fun restartLevel() {
        if (uiState.streak > 0) {
            uiState = uiState.copy(
                streak = 0,
                streakMessage = "Streak reset \u2014 start a new run!"
            )
        }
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

    fun setPaused(paused: Boolean) {
        if (uiState.isLevelComplete || uiState.isLevelFailed) return
        uiState = uiState.copy(isPaused = paused)
    }

    private fun startTimerIfNeeded() {
        timerJob?.cancel()
        if (uiState.timeLimitSeconds == null) return
        if (uiState.isLevelComplete || uiState.isLevelFailed) return

        timerJob = viewModelScope.launch {
            while (uiState.timeRemainingSeconds > 0 &&
                !uiState.isLevelComplete &&
                !uiState.isLevelFailed &&
                uiState.currentScreen == ScreenRoute.GAME
            ) {
                delay(1000L)
                if (uiState.isPaused || uiState.isPreview) continue
                if (uiState.timeRemainingSeconds <= 0) break
                uiState = uiState.copy(timeRemainingSeconds = uiState.timeRemainingSeconds - 1)
                if (uiState.timeRemainingSeconds <= 0) {
                    failLevel("Time ran out!")
                }
            }
        }
    }

    private fun failLevel(reason: String) {
        timerJob?.cancel()
        SoundManager.playSfx(SoundEffect.LOSE)
        SoundManager.setGameplayMusicActive(false)
        uiState = uiState.copy(
            isLevelFailed = true,
            hasInProgressGame = false,
            failReason = reason,
            isPaused = false,
            streak = 0,
            streakMessage = "Streak lost \u2014 try again!"
        )
        clearMidGameSnapshot()
        saveSavedProgress()
    }

    // ------------------------------------------------------------------
    // Gameplay
    // ------------------------------------------------------------------

    fun onCardClicked(cardId: Int) {
        val s = uiState
        if (s.isCheckingMatch || s.isLevelComplete || s.isLevelFailed || s.isPeeking || s.isPreview || s.isPaused) return
        if (cardId in s.selectedCardIds) return

        val target = s.cards.firstOrNull { it.id == cardId } ?: return
        if (target.isFaceUp || target.isMatched) return

        SoundManager.playSfx(SoundEffect.FLIP)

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
            val allMatched = matchedCards.all { it.isMatched }

            if (allMatched) {
                completeLevel(matchedCards, nextMoves, nextCombo)
            } else {
                if (nextCombo >= 3) {
                    SoundManager.playSfx(SoundEffect.HATRIC)
                } else {
                    SoundManager.playSfx(SoundEffect.MATCH)
                }
                uiState = s.copy(
                    cards = matchedCards,
                    selectedCardIds = emptyList(),
                    moves = nextMoves,
                    isCheckingMatch = false,
                    hasInProgressGame = true,
                    comboStreak = nextCombo
                )
                saveSavedProgress()
            }
        } else {
            SoundManager.playSfx(SoundEffect.MISS)
            val shieldProtected = s.hasShield
            val nextCombo = if (shieldProtected) s.comboStreak else 0

            uiState = s.copy(
                cards = flippedCards,
                selectedCardIds = nextSelected,
                moves = nextMoves,
                isCheckingMatch = true,
                hasInProgressGame = true,
                hasShield = false,
                comboStreak = nextCombo,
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
                val moveLimit = uiState.moveLimit
                val outOfMoves = moveLimit != null && nextMoves >= moveLimit &&
                    resetCards.any { !it.isMatched }
                if (outOfMoves) {
                    uiState = uiState.copy(
                        cards = resetCards,
                        selectedCardIds = emptyList(),
                        isCheckingMatch = false
                    )
                    failLevel("Out of moves!")
                } else {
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
    }

    private fun completeLevel(matchedCards: List<CardItem>, nextMoves: Int, nextCombo: Int) {
        timerJob?.cancel()
        SoundManager.playSfx(SoundEffect.COMPLETE)
        SoundManager.setGameplayMusicActive(false)

        val levelNumber = uiState.currentLevel
        val config = StageTwoLevels.configFor(levelNumber)
        val earnedStars = StageTwoLevels.starsFor(levelNumber, nextMoves)

        val starBonus = when (earnedStars) {
            3 -> 6
            2 -> 3
            else -> 0
        }
        val comboBonus = (nextCombo * 2).coerceAtMost(12)

        val nextStreak = uiState.streak + 1
        val streakBonus = when {
            nextStreak % 10 == 0 -> 50
            nextStreak % 5 == 0 -> 25
            nextStreak % 3 == 0 -> 10
            else -> 0
        }
        val streakMessage = when {
            streakBonus > 0 -> "\uD83D\uDD25 $nextStreak in a row! +$streakBonus bonus coins"
            nextStreak >= 2 -> "\uD83D\uDD25 $nextStreak level streak"
            else -> null
        }

        val earnedCoins = config.rewardCoins + starBonus + comboBonus + streakBonus
        val prevStars = uiState.levelStars[levelNumber] ?: 0
        val updatedStars = uiState.levelStars + (levelNumber to maxOf(prevStars, earnedStars))
        val nextUnlocked = if (levelNumber < StageTwoLevels.levels.size) {
            maxOf(uiState.unlockedLevel, levelNumber + 1)
        } else {
            uiState.unlockedLevel
        }
        val isAllComplete = levelNumber == StageTwoLevels.levels.size
        val bestStreak = maxOf(uiState.bestStreak, nextStreak)

        uiState = uiState.copy(
            cards = matchedCards,
            selectedCardIds = emptyList(),
            moves = nextMoves,
            isCheckingMatch = false,
            isLevelComplete = true,
            isAllLevelsComplete = isAllComplete,
            hasInProgressGame = false,
            lastEarnedStars = earnedStars,
            lastEarnedCoins = earnedCoins,
            coins = uiState.coins + earnedCoins,
            levelStars = updatedStars,
            unlockedLevel = nextUnlocked,
            comboStreak = nextCombo,
            streak = nextStreak,
            bestStreak = bestStreak,
            streakMessage = streakMessage,
            powerUpMessage = null,
            isPaused = false
        )

        statsPrefs.edit()
            .putInt("total_coins_earned", statsPrefs.getInt("total_coins_earned", 0) + earnedCoins)
            .putInt("best_streak", bestStreak)
            .apply()

        clearMidGameSnapshot()
        checkAchievements()
        saveSavedProgress()
    }

    // ------------------------------------------------------------------
    // Power-ups
    // ------------------------------------------------------------------

    fun buyPeek() {
        if (uiState.coins < PowerUpCosts.PEEK) {
            uiState = uiState.copy(shopMessage = "Not enough coins for Peek!")
            return
        }
        SoundManager.playSfx(SoundEffect.PURCHASE)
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
        SoundManager.playSfx(SoundEffect.PURCHASE)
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
        SoundManager.playSfx(SoundEffect.PURCHASE)
        uiState = uiState.copy(
            coins = uiState.coins - PowerUpCosts.SHIELD,
            shieldCount = uiState.shieldCount + 1,
            shopMessage = "Bought 1x Shield!"
        )
        saveSavedProgress()
    }

    fun usePeekPowerUp() {
        val s = uiState
        if (s.peekCount <= 0 || s.isPeeking || s.isLevelComplete || s.isLevelFailed || s.isPaused) {
            uiState = s.copy(powerUpMessage = "No Peek power-ups left.")
            return
        }

        SoundManager.playSfx(SoundEffect.VIEW)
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
        if (s.hintCount <= 0 || s.isLevelComplete || s.isLevelFailed) {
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

        SoundManager.playSfx(SoundEffect.HINT)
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
        if (s.shieldCount <= 0 || s.hasShield || s.isLevelComplete || s.isLevelFailed) {
            uiState = s.copy(
                powerUpMessage = if (s.hasShield) "Shield is already active!" else "No Shield power-ups left."
            )
            return
        }

        SoundManager.playSfx(SoundEffect.SHIELD)
        uiState = s.copy(
            shieldCount = s.shieldCount - 1,
            hasShield = true,
            powerUpMessage = "Shield active for your next miss!"
        )
        saveSavedProgress()
    }

    // ------------------------------------------------------------------
    // Achievements
    // ------------------------------------------------------------------

    val achievementDefs: List<AchievementDef> = Achievements.ALL

    fun isAchievementUnlocked(id: String): Boolean {
        return statsPrefs.getStringSet("unlocked_achievements", emptySet())?.contains(id) == true
    }

    val levelsCompleted: Int
        get() = uiState.levelStars.count { it.value > 0 }

    val totalStars: Int
        get() = uiState.levelStars.values.sum()

    private val threeStarLevels: Int
        get() = uiState.levelStars.count { it.value == 3 }

    private fun achievementCondition(id: String): Boolean = when (id) {
        "first_match" -> levelsCompleted >= 1
        "warming_up" -> levelsCompleted >= 5
        "level_explorer" -> levelsCompleted >= 10
        "half_way" -> levelsCompleted >= 50
        "ultima_master" -> levelsCompleted >= StageTwoLevels.TOTAL_LEVELS
        "star_collector" -> totalStars >= 30
        "star_master" -> totalStars >= 90
        "coin_collector" -> statsPrefs.getInt("total_coins_earned", 0) >= 1000
        "on_fire" -> uiState.bestStreak >= 5
        "unstoppable" -> uiState.bestStreak >= 10
        "sharp_shooter" -> threeStarLevels >= 10
        "duelist" -> statsPrefs.getInt("duel_wins_total", 0) >= 5
        else -> false
    }

    fun achievementProgressLabel(id: String): String = when (id) {
        "first_match" -> "${levelsCompleted.coerceAtLeast(1)}/1"
        "warming_up" -> "${levelsCompleted.coerceAtMost(5)}/5"
        "level_explorer" -> "${levelsCompleted.coerceAtMost(10)}/10"
        "half_way" -> "${levelsCompleted.coerceAtMost(50)}/50"
        "ultima_master" -> "${levelsCompleted.coerceAtMost(StageTwoLevels.TOTAL_LEVELS)}/${StageTwoLevels.TOTAL_LEVELS}"
        "star_collector" -> "${totalStars.coerceAtMost(30)}/30"
        "star_master" -> "${totalStars.coerceAtMost(90)}/90"
        "coin_collector" -> "${statsPrefs.getInt("total_coins_earned", 0).coerceAtMost(1000)}/1000"
        "on_fire" -> "${uiState.bestStreak.coerceAtMost(5)}/5"
        "unstoppable" -> "${uiState.bestStreak.coerceAtMost(10)}/10"
        "sharp_shooter" -> "${threeStarLevels.coerceAtMost(10)}/10"
        "duelist" -> "${statsPrefs.getInt("duel_wins_total", 0).coerceAtMost(5)}/5"
        else -> ""
    }

    private fun checkAchievements() {
        val unlocked = statsPrefs.getStringSet("unlocked_achievements", emptySet())?.toMutableSet()
            ?: mutableSetOf()
        var newlyUnlocked: AchievementDef? = null

        Achievements.ALL.forEach { def ->
            if (def.id !in unlocked && achievementCondition(def.id)) {
                unlocked.add(def.id)
                if (newlyUnlocked == null) {
                    newlyUnlocked = def
                }
                uiState = uiState.copy(coins = uiState.coins + def.coins)
                statsPrefs.edit()
                    .putInt("total_coins_earned", statsPrefs.getInt("total_coins_earned", 0) + def.coins)
                    .apply()
            }
        }

        if (unlocked.isNotEmpty()) {
            statsPrefs.edit().putStringSet("unlocked_achievements", unlocked).apply()
        }

        newlyUnlocked?.let { def ->
            uiState = uiState.copy(
                achievementToast = "\uD83C\uDFC6 Achievement: ${def.name} (+${def.coins} \uD83E\uDE99)"
            )
        }
    }

    // ------------------------------------------------------------------
    // Persistence
    // ------------------------------------------------------------------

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
            .putFloat("sfx_volume", s.sfxVolume)
            .putFloat("music_volume", s.musicVolume)
            .putInt("best_streak", s.bestStreak)

        if (s.hasInProgressGame && !s.isLevelComplete && !s.isLevelFailed && s.cards.isNotEmpty()) {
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
                .putInt("saved_time_left", s.timeRemainingSeconds)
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
        val savedLevel = if (validMidGame) prefs.getInt("saved_level", 1) else 1
        val savedConfig = StageTwoLevels.configFor(savedLevel)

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
            sfxVolume = prefs.getFloat("sfx_volume", 1f),
            musicVolume = prefs.getFloat("music_volume", 0.45f),
            streak = 0,
            bestStreak = statsPrefs.getInt("best_streak", 0),
            currentLevel = savedLevel,
            moves = if (validMidGame) prefs.getInt("saved_moves", 0) else 0,
            rows = if (validMidGame) prefs.getInt("saved_rows", 4) else savedConfig.rows,
            columns = if (validMidGame) prefs.getInt("saved_columns", 4) else savedConfig.columns,
            comboStreak = if (validMidGame) prefs.getInt("saved_combo", 0) else 0,
            hasShield = if (validMidGame) prefs.getBoolean("saved_shield", false) else false,
            cards = if (validMidGame) restoredCards else emptyList(),
            hasInProgressGame = validMidGame,
            isLevelComplete = false,
            isLevelFailed = false,
            timeLimitSeconds = savedConfig.timeLimitSeconds,
            timeRemainingSeconds = if (validMidGame) prefs.getInt("saved_time_left", savedConfig.timeLimitSeconds ?: 0) else 0,
            moveLimit = savedConfig.moveLimit
        )
    }
}
