package com.ultima.matchcardultima.model

enum class TwoPlayerMode(
    val label: String,
    val emoji: String,
    val tagline: String,
    val description: String
) {
    CLASSIC_DUEL(
        "Classic Duel",
        "\u2694\uFE0F",
        "One board \u2022 alternating turns",
        "A huge shared board. Take turns flipping cards; every match is yours. Most pairs when the board is clear wins."
    ),
    MARATHON(
        "Marathon",
        "\uD83C\uDFC5",
        "Same hard level \u2022 one after another",
        "Player A races a hard level first, then Player B plays the exact same board. Fewest moves (and fastest time) wins."
    ),
    TACTICAL_FIFTY(
        "Tactical 50",
        "\uD83C\uDFAF",
        "Two boards \u2022 50 moves each",
        "Side-by-side boards, 50 moves each. Clear a level and the next one loads instantly. Most points when moves run out wins."
    ),
    BLITZ(
        "Blitz",
        "\u26A1",
        "60 seconds each \u2022 level rush",
        "Player A has 60 seconds to clear as many levels as possible, then Player B gets the same. Most levels wins."
    )
}

enum class TwoPlayerPhase {
    HUB,
    START_OVERLAY,
    PLAYING,
    ROUND_OVER
}

data class TpBoard(
    val cards: List<CardItem> = emptyList(),
    val rows: Int = 0,
    val columns: Int = 0,
    val selectedIds: List<Int> = emptyList(),
    val isChecking: Boolean = false,
    val level: Int = 1,
    val movesLeft: Int = 50,
    val finished: Boolean = false
) {
    val matchedPairs: Int get() = cards.count { it.isMatched } / 2
}

data class TwoPlayerUiState(
    val phase: TwoPlayerPhase = TwoPlayerPhase.HUB,
    val mode: TwoPlayerMode? = null,
    val pointsA: Int = 0,
    val pointsB: Int = 0,
    val roundPointsA: Int = 0,
    val roundPointsB: Int = 0,
    val activePlayer: Int = 1,
    val board: TpBoard? = null,
    val boardA: TpBoard? = null,
    val boardB: TpBoard? = null,
    val timeRemaining: Int = 60,
    val elapsedA: Int = 0,
    val elapsedB: Int = 0,
    val finishedMovesA: Int? = null,
    val finishedTimeA: Int? = null,
    val isPaused: Boolean = false,
    val showSettings: Boolean = false,
    val message: String? = null,
    val winner: Int? = null,
    val soundAndHapticsEnabled: Boolean = true,
    val musicEnabled: Boolean = true,
    val sfxVolume: Float = 1f,
    val musicVolume: Float = 0.45f
)
