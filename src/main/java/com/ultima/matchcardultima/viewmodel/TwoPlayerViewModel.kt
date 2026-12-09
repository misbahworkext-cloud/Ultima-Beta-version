package com.ultima.matchcardultima.viewmodel

import android.app.Application
import android.content.Context
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.ultima.matchcardultima.model.CardItem
import com.ultima.matchcardultima.model.StageTwoLevels
import com.ultima.matchcardultima.model.TpBoard
import com.ultima.matchcardultima.model.TwoPlayerMode
import com.ultima.matchcardultima.model.TwoPlayerPhase
import com.ultima.matchcardultima.model.TwoPlayerUiState
import com.ultima.matchcardultima.model.UltimaSymbols
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

class TwoPlayerViewModel(application: Application) : AndroidViewModel(application) {

    private val prefs = application.getSharedPreferences("ultima_two_player_prefs", Context.MODE_PRIVATE)
    private val savePrefs = application.getSharedPreferences("ultima_save_prefs", Context.MODE_PRIVATE)
    private val statsPrefs = application.getSharedPreferences("ultima_stats_prefs", Context.MODE_PRIVATE)

    private var timerJob: Job? = null
    private var marathonTemplate: List<CardItem> = emptyList()

    var uiState by mutableStateOf(
        TwoPlayerUiState(
            pointsA = 0,
            pointsB = 0,
            soundAndHapticsEnabled = savePrefs.getBoolean("sound_haptics", true),
            musicEnabled = savePrefs.getBoolean("music_enabled", true),
            sfxVolume = savePrefs.getFloat("sfx_volume", 1f),
            musicVolume = savePrefs.getFloat("music_volume", 0.45f)
        )
    )
        private set

    init {
        SoundManager.init(application)
        uiState = uiState.copy(
            pointsA = prefs.getInt("points_a", 0),
            pointsB = prefs.getInt("points_b", 0)
        )
        SoundManager.updateSettings(
            soundEffectsOn = uiState.soundAndHapticsEnabled,
            backgroundMusicOn = uiState.musicEnabled
        )
        SoundManager.updateVolumes(uiState.sfxVolume, uiState.musicVolume)
    }

    override fun onCleared() {
        timerJob?.cancel()
        super.onCleared()
    }

    // ------------------------------------------------------------------
    // Hub & flow
    // ------------------------------------------------------------------

    fun openHub() {
        timerJob?.cancel()
        SoundManager.setGameplayMusicActive(false)
        uiState = uiState.copy(
            phase = TwoPlayerPhase.HUB,
            mode = null,
            board = null,
            boardA = null,
            boardB = null,
            roundPointsA = 0,
            roundPointsB = 0,
            isPaused = false,
            showSettings = false,
            message = null,
            winner = null,
            timeRemaining = 60,
            elapsedA = 0,
            elapsedB = 0,
            finishedMovesA = null,
            finishedTimeA = null
        )
    }

    fun selectMode(mode: TwoPlayerMode) {
        SoundManager.playSfx(SoundEffect.FLIP)
        timerJob?.cancel()
        marathonTemplate = emptyList()
        marathonMovesUsed = 0

        val base = uiState.copy(
            mode = mode,
            phase = TwoPlayerPhase.START_OVERLAY,
            roundPointsA = 0,
            roundPointsB = 0,
            activePlayer = 1,
            board = null,
            boardA = null,
            boardB = null,
            timeRemaining = BLITZ_SECONDS,
            elapsedA = 0,
            elapsedB = 0,
            finishedMovesA = null,
            finishedTimeA = null,
            isPaused = false,
            showSettings = false,
            winner = null,
            message = null
        )

        uiState = when (mode) {
            TwoPlayerMode.CLASSIC_DUEL -> base.copy(
                board = buildClassicBoard(),
                message = "One huge shared board \u2022 Player 1 starts"
            )
            TwoPlayerMode.MARATHON -> base.copy(
                board = buildMarathonBoard(),
                message = "Player A races first \u2014 then Player B plays the same board"
            )
            TwoPlayerMode.TACTICAL_FIFTY -> base.copy(
                boardA = buildTacticalBoard(30),
                boardB = buildTacticalBoard(30),
                message = "Player A takes the left board, Player B the right \u2022 50 moves each"
            )
            TwoPlayerMode.BLITZ -> base.copy(
                board = buildBlitzBoard(BLITZ_START_LEVEL),
                message = "Player A starts the 60 second rush!"
            )
        }
    }

    fun startRound() {
        val mode = uiState.mode ?: return
        marathonMovesUsed = 0
        SoundManager.setGameplayMusicActive(true)
        uiState = uiState.copy(phase = TwoPlayerPhase.PLAYING, isPaused = false, message = null)

        when (mode) {
            TwoPlayerMode.BLITZ -> startBlitzTimer()
            TwoPlayerMode.MARATHON -> startMarathonClock()
            else -> Unit
        }
    }

    fun rematch() {
        val mode = uiState.mode ?: return
        selectMode(mode)
    }

    fun backToHub() {
        openHub()
    }

    fun pauseRound() {
        if (uiState.phase == TwoPlayerPhase.PLAYING) {
            uiState = uiState.copy(isPaused = true)
        }
    }

    fun resumeRound() {
        uiState = uiState.copy(isPaused = false, showSettings = false)
    }

    fun toggleSettings() {
        uiState = uiState.copy(showSettings = !uiState.showSettings)
    }

    // ------------------------------------------------------------------
    // Settings (shared with single player)
    // ------------------------------------------------------------------

    fun setSoundEffectsEnabled(enabled: Boolean) {
        uiState = uiState.copy(soundAndHapticsEnabled = enabled)
        savePrefs.edit().putBoolean("sound_haptics", enabled).apply()
        SoundManager.updateSettings(soundEffectsOn = enabled, backgroundMusicOn = uiState.musicEnabled)
    }

    fun setMusicEnabled(enabled: Boolean) {
        uiState = uiState.copy(musicEnabled = enabled)
        savePrefs.edit().putBoolean("music_enabled", enabled).apply()
        SoundManager.updateSettings(soundEffectsOn = uiState.soundAndHapticsEnabled, backgroundMusicOn = enabled)
    }

    fun setSfxVolume(volume: Float) {
        val safe = volume.coerceIn(0f, 1f)
        uiState = uiState.copy(sfxVolume = safe)
        savePrefs.edit().putFloat("sfx_volume", safe).apply()
        SoundManager.updateVolumes(safe, uiState.musicVolume)
    }

    fun setMusicVolume(volume: Float) {
        val safe = volume.coerceIn(0f, 1f)
        uiState = uiState.copy(musicVolume = safe)
        savePrefs.edit().putFloat("music_volume", safe).apply()
        SoundManager.updateVolumes(uiState.sfxVolume, safe)
    }

    fun resetPlayers() {
        prefs.edit().putInt("points_a", 0).putInt("points_b", 0).apply()
        uiState = uiState.copy(pointsA = 0, pointsB = 0, message = "Player scores reset!")
    }

    // ------------------------------------------------------------------
    // Deck builders
    // ------------------------------------------------------------------

    private fun buildDeck(pairCount: Int, columns: Int, level: Int, movesLeft: Int): TpBoard {
        val symbols = UltimaSymbols.forLevel(level, pairCount)
        val deck = (symbols + symbols).shuffled()
        val rows = kotlin.math.ceil(deck.size.toDouble() / columns.toDouble()).toInt()
        return TpBoard(
            cards = deck.mapIndexed { index, symbol -> CardItem(id = index, symbol = symbol) },
            rows = rows,
            columns = columns,
            level = level,
            movesLeft = movesLeft
        )
    }

    private fun buildTacticalBoard(level: Int): TpBoard {
        val config = StageTwoLevels.configFor(level)
        return buildDeck(
            pairCount = config.pairCount,
            columns = config.columns,
            level = level,
            movesLeft = TACTICAL_MOVES
        )
    }

    private fun buildBlitzBoard(level: Int): TpBoard {
        val config = StageTwoLevels.configFor(level)
        return buildDeck(
            pairCount = config.pairCount,
            columns = config.columns,
            level = level,
            movesLeft = 0
        )
    }

    private fun buildClassicBoard(): TpBoard = buildDeck(
        pairCount = CLASSIC_PAIRS,
        columns = CLASSIC_COLUMNS,
        level = 1,
        movesLeft = 0
    )

    private fun buildMarathonBoard(): TpBoard {
        val config = StageTwoLevels.configFor(MARATHON_LEVEL)
        if (marathonTemplate.isEmpty()) {
            val symbols = UltimaSymbols.forLevel(MARATHON_LEVEL, config.pairCount)
            val deck = (symbols + symbols).shuffled()
            marathonTemplate = deck.mapIndexed { index, symbol -> CardItem(id = index, symbol = symbol) }
        }
        val rows = kotlin.math.ceil(marathonTemplate.size.toDouble() / config.columns.toDouble()).toInt()
        return TpBoard(
            cards = marathonTemplate.map { it.copy(isFaceUp = false, isMatched = false, isHinted = false) },
            rows = rows,
            columns = config.columns,
            level = MARATHON_LEVEL,
            movesLeft = 0
        )
    }

    // ------------------------------------------------------------------
    // Timers
    // ------------------------------------------------------------------

    private fun startBlitzTimer() {
        timerJob?.cancel()
        timerJob = viewModelScope.launch {
            while (uiState.phase == TwoPlayerPhase.PLAYING &&
                uiState.mode == TwoPlayerMode.BLITZ &&
                uiState.timeRemaining > 0
            ) {
                delay(1000L)
                if (uiState.isPaused || uiState.phase != TwoPlayerPhase.PLAYING) continue
                if (uiState.timeRemaining <= 0) break
                val next = uiState.timeRemaining - 1
                uiState = uiState.copy(timeRemaining = next)
                if (next <= 0) {
                    onBlitzTimeUp()
                }
            }
        }
    }

    private fun startMarathonClock() {
        timerJob?.cancel()
        timerJob = viewModelScope.launch {
            while (uiState.phase == TwoPlayerPhase.PLAYING &&
                uiState.mode == TwoPlayerMode.MARATHON
            ) {
                delay(1000L)
                if (uiState.isPaused || uiState.phase != TwoPlayerPhase.PLAYING) continue
                if (uiState.activePlayer == 1) {
                    uiState = uiState.copy(elapsedA = uiState.elapsedA + 1)
                } else {
                    uiState = uiState.copy(elapsedB = uiState.elapsedB + 1)
                }
            }
        }
    }

    private fun onBlitzTimeUp() {
        timerJob?.cancel()
        if (uiState.activePlayer == 1) {
            SoundManager.playSfx(SoundEffect.COMPLETE)
            uiState = uiState.copy(
                activePlayer = 2,
                phase = TwoPlayerPhase.START_OVERLAY,
                timeRemaining = BLITZ_SECONDS,
                board = buildBlitzBoard(BLITZ_START_LEVEL),
                isPaused = false,
                message = "Player A scored ${uiState.roundPointsA} \u2022 now Player B's 60 seconds!"
            )
        } else {
            finishRound(blitzStyle = true)
        }
    }

    // ------------------------------------------------------------------
    // Single board gameplay (Classic Duel / Marathon / Blitz)
    // ------------------------------------------------------------------

    fun onCardClicked(cardId: Int) {
        val s = uiState
        val mode = s.mode ?: return
        if (mode == TwoPlayerMode.TACTICAL_FIFTY) return
        if (s.phase != TwoPlayerPhase.PLAYING || s.isPaused) return
        val board = s.board ?: return
        if (board.isChecking) return
        if (cardId in board.selectedIds) return

        val target = board.cards.firstOrNull { it.id == cardId } ?: return
        if (target.isFaceUp || target.isMatched) return

        SoundManager.playSfx(SoundEffect.FLIP)

        val flippedCards = board.cards.map { card ->
            if (card.id == cardId) card.copy(isFaceUp = true) else card
        }
        val nextSelected = board.selectedIds + cardId

        if (nextSelected.size < 2) {
            uiState = s.copy(board = board.copy(cards = flippedCards, selectedIds = nextSelected))
            return
        }

        val firstId = nextSelected[0]
        val secondId = nextSelected[1]
        val firstCard = flippedCards.firstOrNull { it.id == firstId } ?: return
        val secondCard = flippedCards.firstOrNull { it.id == secondId } ?: return
        if (mode == TwoPlayerMode.MARATHON) {
            marathonMovesUsed += 1
        }

        val isMatch = firstCard.symbol == secondCard.symbol

        if (isMatch) {
            val matchedCards = flippedCards.map { card ->
                if (card.id == firstId || card.id == secondId) {
                    card.copy(isMatched = true, isFaceUp = true)
                } else {
                    card
                }
            }
            val updatedBoard = board.copy(
                cards = matchedCards,
                selectedIds = emptyList(),
                isChecking = false
            )
            val allMatched = matchedCards.all { it.isMatched }

            when (mode) {
                TwoPlayerMode.CLASSIC_DUEL -> {
                    val newPoints = if (s.activePlayer == 1) s.roundPointsA + 1 else s.roundPointsB + 1
                    if (s.activePlayer == 1) {
                        uiState = s.copy(board = updatedBoard, roundPointsA = newPoints)
                    } else {
                        uiState = s.copy(board = updatedBoard, roundPointsB = newPoints)
                    }
                    SoundManager.playSfx(SoundEffect.MATCH)
                    if (allMatched) {
                        finishRound()
                    }
                }

                TwoPlayerMode.MARATHON -> {
                    uiState = s.copy(board = updatedBoard)
                    SoundManager.playSfx(SoundEffect.MATCH)
                    if (allMatched) {
                        onMarathonLevelComplete()
                    }
                }

                TwoPlayerMode.BLITZ -> {
                    uiState = s.copy(board = updatedBoard)
                    SoundManager.playSfx(SoundEffect.MATCH)
                    if (allMatched) {
                        val newPoints = if (s.activePlayer == 1) s.roundPointsA + 1 else s.roundPointsB + 1
                        SoundManager.playSfx(SoundEffect.COMPLETE)
                        val nextLevel = if (board.level >= StageTwoLevels.TOTAL_LEVELS) BLITZ_START_LEVEL else board.level + 1
                        uiState = if (s.activePlayer == 1) {
                            uiState.copy(
                                roundPointsA = newPoints,
                                board = buildBlitzBoard(nextLevel)
                            )
                        } else {
                            uiState.copy(
                                roundPointsB = newPoints,
                                board = buildBlitzBoard(nextLevel)
                            )
                        }
                    }
                }

                else -> Unit
            }
        } else {
            SoundManager.playSfx(SoundEffect.MISS)
            uiState = s.copy(
                board = board.copy(
                    cards = flippedCards,
                    selectedIds = nextSelected,
                    isChecking = true
                )
            )

            viewModelScope.launch {
                delay(650L)
                val resetCards = uiState.board?.cards?.map { card ->
                    if ((card.id == firstId || card.id == secondId) && !card.isMatched) {
                        card.copy(isFaceUp = false)
                    } else {
                        card
                    }
                } ?: return@launch

                val switchTurn = uiState.mode == TwoPlayerMode.CLASSIC_DUEL &&
                    uiState.phase == TwoPlayerPhase.PLAYING
                uiState = uiState.copy(
                    board = uiState.board?.copy(
                        cards = resetCards,
                        selectedIds = emptyList(),
                        isChecking = false
                    ),
                    activePlayer = if (switchTurn) {
                        if (uiState.activePlayer == 1) 2 else 1
                    } else {
                        uiState.activePlayer
                    }
                )
            }
        }
    }

    private fun onMarathonLevelComplete() {
        timerJob?.cancel()
        val actualMoves = marathonMovesUsed

        if (uiState.activePlayer == 1) {
            SoundManager.playSfx(SoundEffect.COMPLETE)
            uiState = uiState.copy(
                finishedMovesA = actualMoves,
                finishedTimeA = uiState.elapsedA,
                activePlayer = 2,
                phase = TwoPlayerPhase.START_OVERLAY,
                board = buildMarathonBoard(),
                isPaused = false,
                message = "Player A finished in $actualMoves moves and ${uiState.elapsedA}s \u2024 pass to Player B!"
            )
        } else {
            val movesA = uiState.finishedMovesA ?: Int.MAX_VALUE
            val timeA = uiState.finishedTimeA ?: Int.MAX_VALUE
            val winner = when {
                actualMoves < movesA -> 2
                actualMoves > movesA -> 1
                uiState.elapsedB < timeA -> 2
                uiState.elapsedB > timeA -> 1
                else -> 0
            }
            finishRound(explicitWinner = winner)
        }
        marathonMovesUsed = 0
    }

    private var marathonMovesUsed: Int = 0

    // ------------------------------------------------------------------
    // Tactical 50 (two boards)
    // ------------------------------------------------------------------

    fun onTacticalCardClicked(player: Int, cardId: Int) {
        val s = uiState
        if (s.mode != TwoPlayerMode.TACTICAL_FIFTY) return
        if (s.phase != TwoPlayerPhase.PLAYING || s.isPaused) return
        val board = if (player == 1) s.boardA ?: return else s.boardB ?: return
        if (board.isChecking || board.finished || board.movesLeft <= 0) return
        if (cardId in board.selectedIds) return

        val target = board.cards.firstOrNull { it.id == cardId } ?: return
        if (target.isFaceUp || target.isMatched) return

        SoundManager.playSfx(SoundEffect.FLIP)

        val flippedCards = board.cards.map { card ->
            if (card.id == cardId) card.copy(isFaceUp = true) else card
        }
        val nextSelected = board.selectedIds + cardId

        if (nextSelected.size < 2) {
            val updated = board.copy(cards = flippedCards, selectedIds = nextSelected)
            uiState = if (player == 1) s.copy(boardA = updated) else s.copy(boardB = updated)
            return
        }

        val firstId = nextSelected[0]
        val secondId = nextSelected[1]
        val firstCard = flippedCards.firstOrNull { it.id == firstId } ?: return
        val secondCard = flippedCards.firstOrNull { it.id == secondId } ?: return
        val nextMovesLeft = (board.movesLeft - 1).coerceAtLeast(0)
        val isMatch = firstCard.symbol == secondCard.symbol

        if (isMatch) {
            val matchedCards = flippedCards.map { card ->
                if (card.id == firstId || card.id == secondId) {
                    card.copy(isMatched = true, isFaceUp = true)
                } else {
                    card
                }
            }
            val allMatched = matchedCards.all { it.isMatched }
            var updated = board.copy(
                cards = matchedCards,
                selectedIds = emptyList(),
                isChecking = false,
                movesLeft = nextMovesLeft
            )
            SoundManager.playSfx(SoundEffect.MATCH)

            var points = if (player == 1) s.roundPointsA else s.roundPointsB
            points += 1

            if (allMatched) {
                SoundManager.playSfx(SoundEffect.COMPLETE)
                points += 5
                val nextLevel = if (board.level >= StageTwoLevels.TOTAL_LEVELS) 20 else board.level + 1
                updated = buildTacticalBoard(nextLevel).copy(movesLeft = nextMovesLeft)
            }

            if (nextMovesLeft <= 0 && !updated.finished) {
                updated = updated.copy(finished = true)
            }

            uiState = if (player == 1) {
                s.copy(boardA = updated, roundPointsA = points)
            } else {
                s.copy(boardB = updated, roundPointsB = points)
            }
            checkTacticalRoundEnd()
        } else {
            SoundManager.playSfx(SoundEffect.MISS)
            val outOfMoves = nextMovesLeft <= 0
            uiState = if (player == 1) {
                s.copy(
                    boardA = board.copy(
                        cards = flippedCards,
                        selectedIds = nextSelected,
                        isChecking = true,
                        movesLeft = nextMovesLeft
                    )
                )
            } else {
                s.copy(
                    boardB = board.copy(
                        cards = flippedCards,
                        selectedIds = nextSelected,
                        isChecking = true,
                        movesLeft = nextMovesLeft
                    )
                )
            }

            viewModelScope.launch {
                delay(650L)
                val currentBoard = if (player == 1) uiState.boardA ?: return@launch else uiState.boardB ?: return@launch
                val resetCards = currentBoard.cards.map { card ->
                    if ((card.id == firstId || card.id == secondId) && !card.isMatched) {
                        card.copy(isFaceUp = false)
                    } else {
                        card
                    }
                }
                var updated = currentBoard.copy(
                    cards = resetCards,
                    selectedIds = emptyList(),
                    isChecking = false
                )
                if (outOfMoves && !updated.finished) {
                    updated = updated.copy(finished = true)
                }
                uiState = if (player == 1) {
                    uiState.copy(boardA = updated)
                } else {
                    uiState.copy(boardB = updated)
                }
                checkTacticalRoundEnd()
            }
        }
    }

    private fun checkTacticalRoundEnd() {
        val a = uiState.boardA ?: return
        val b = uiState.boardB ?: return
        if (a.finished && b.finished && uiState.phase == TwoPlayerPhase.PLAYING) {
            val winner = when {
                uiState.roundPointsA > uiState.roundPointsB -> 1
                uiState.roundPointsB > uiState.roundPointsA -> 2
                else -> 0
            }
            finishRound(explicitWinner = winner)
        }
    }

    // ------------------------------------------------------------------
    // Round completion
    // ------------------------------------------------------------------

    private fun finishRound(explicitWinner: Int? = null, blitzStyle: Boolean = false) {
        timerJob?.cancel()
        SoundManager.setGameplayMusicActive(false)

        val winner = explicitWinner ?: when {
            uiState.roundPointsA > uiState.roundPointsB -> 1
            uiState.roundPointsB > uiState.roundPointsA -> 2
            else -> 0
        }

        var pointsA = uiState.pointsA
        var pointsB = uiState.pointsB
        when (winner) {
            1 -> pointsA += 1
            2 -> pointsB += 1
        }
        if (winner != 0) {
            statsPrefs.edit()
                .putInt("duel_wins_total", statsPrefs.getInt("duel_wins_total", 0) + 1)
                .apply()
        }
        prefs.edit().putInt("points_a", pointsA).putInt("points_b", pointsB).apply()

        val scoreLine = when (uiState.mode) {
            TwoPlayerMode.CLASSIC_DUEL -> "Pairs \u2022 A: ${uiState.roundPointsA}  vs  B: ${uiState.roundPointsB}"
            TwoPlayerMode.MARATHON -> {
                val aMoves = uiState.finishedMovesA ?: 0
                "A: $aMoves moves in ${uiState.finishedTimeA ?: 0}s  vs  B: ${marathonMovesUsed.takeIf { it > 0 } ?: (uiState.board?.cards?.size ?: 0) / 2} moves in ${uiState.elapsedB}s"
            }
            TwoPlayerMode.TACTICAL_FIFTY -> "Points \u2022 A: ${uiState.roundPointsA}  vs  B: ${uiState.roundPointsB}"
            TwoPlayerMode.BLITZ -> "Levels \u2022 A: ${uiState.roundPointsA}  vs  B: ${uiState.roundPointsB}"
            else -> ""
        }

        SoundManager.playSfx(if (winner == 0) SoundEffect.HATRIC else SoundEffect.COMPLETE)

        uiState = uiState.copy(
            phase = TwoPlayerPhase.ROUND_OVER,
            winner = winner,
            pointsA = pointsA,
            pointsB = pointsB,
            isPaused = false,
            showSettings = false,
            message = if (blitzStyle) "Time! $scoreLine" else scoreLine
        )
    }

    companion object {
        const val CLASSIC_PAIRS = 24
        const val CLASSIC_COLUMNS = 6
        const val TACTICAL_MOVES = 50
        const val BLITZ_SECONDS = 60
        const val BLITZ_START_LEVEL = 25
        const val MARATHON_LEVEL = 100
    }
}
