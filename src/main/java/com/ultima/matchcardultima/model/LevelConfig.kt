package com.ultima.matchcardultima.model

import kotlin.math.ceil
import kotlin.math.max
import kotlin.math.roundToInt

data class UltimaStageConfig(
    val levelNumber: Int,
    val title: String,
    val themeName: String,
    val columns: Int,
    val rows: Int,
    val pairCount: Int,
    val threeStarMaxMoves: Int,
    val twoStarMaxMoves: Int
) {
    val totalCards: Int
        get() = pairCount * 2
}

object UltimaLevelCatalog {
    val symbolPool: List<String> = listOf(
        "🦊", "🐉", "👑", "💎", "🔥", "⚡", "🌙", "☀️",
        "🍀", "🎯", "🎲", "♠️", "♥️", "♦️", "♣️", "🎭",
        "🧭", "⚓", "🏆", "🪙", "🦋", "🐙", "🦄", "🦉",
        "🍄", "🌊", "❄️", "🪐", "🎹", "🎻"
    )

    private val levelThemes: List<String> = listOf(
        "Warm-Up", "First Spark", "Twin Echo", "Velvet Pair", "Amber Deck",
        "Silver Folio", "Night Watch", "Gilded Edge", "Royal Flush", "Emerald Vault",
        "Solar Crest", "Lunar Tide", "Obsidian Run", "Crimson Seal", "Compass Rose",
        "Cobalt Mirror", "Crown Trial", "Starlight Grid", "Harbor Drift", "Saffron Gate",
        "Aurora Pair", "Iron Vault", "Jade Lattice", "Mirage Deck", "Summit Trial",
        "Thunder Crest", "Velvet Crown", "Glacier Grid", "Phoenix Wing", "Meridian Set",
        "Citadel Run", "Solstice Pair", "Prism Deck", "Cascade Matrix", "Vanguard Vault",
        "Sapphire Seal", "Horizon Grid", "Eclipse Trial", "Monarch Folio", "Zenith Pair",
        "Titan Board", "Nebula Run", "Regent Deck", "Aether Matrix", "Oracle Vault",
        "Vortex Trial", "Imperial Grid", "Apex Folio", "Grandmaster", "Ultima Finale"
    )

    private data class LayoutSpec(
        val columns: Int,
        val pairCount: Int
    )

    private fun getLayoutForLevel(levelNumber: Int): LayoutSpec = when {
        levelNumber == 1 -> LayoutSpec(columns = 2, pairCount = 2)
        levelNumber == 2 -> LayoutSpec(columns = 3, pairCount = 3)
        levelNumber <= 4 -> LayoutSpec(columns = 4, pairCount = 4)
        levelNumber <= 8 -> LayoutSpec(columns = 4, pairCount = 6)
        levelNumber <= 16 -> LayoutSpec(columns = 4, pairCount = 8)
        levelNumber <= 24 -> LayoutSpec(columns = 5, pairCount = 10)
        levelNumber <= 32 -> LayoutSpec(columns = 6, pairCount = 12)
        levelNumber <= 40 -> LayoutSpec(columns = 6, pairCount = 15)
        levelNumber <= 46 -> LayoutSpec(columns = 6, pairCount = 18)
        else -> LayoutSpec(columns = 6, pairCount = 20)
    }

    val stages: List<UltimaStageConfig> = List(50) { index ->
        val levelNumber = index + 1
        val layout = getLayoutForLevel(levelNumber)
        val rows = max(1, ceil((layout.pairCount * 2).toDouble() / layout.columns.toDouble()).toInt())
        val themeName = levelThemes.getOrElse(index) { "Stage $levelNumber" }

        val threeStarMaxMoves = max(layout.pairCount, (layout.pairCount * 1.35).roundToInt())
        val twoStarMaxMoves = max(threeStarMaxMoves + 2, (layout.pairCount * 1.85).roundToInt())

        UltimaStageConfig(
            levelNumber = levelNumber,
            title = "$themeName (${layout.columns}×$rows)",
            themeName = themeName,
            columns = layout.columns,
            rows = rows,
            pairCount = layout.pairCount,
            threeStarMaxMoves = threeStarMaxMoves,
            twoStarMaxMoves = twoStarMaxMoves
        )
    }

    fun stageForLevel(levelNumber: Int): UltimaStageConfig {
        val clamped = levelNumber.coerceIn(1, stages.size)
        return stages[clamped - 1]
    }

    fun symbolsForLevel(levelNumber: Int): List<String> {
        val stage = stageForLevel(levelNumber)
        val startOffset = ((levelNumber - 1) * 3) % symbolPool.size
        return List(stage.pairCount) { idx ->
            symbolPool[(startOffset + idx) % symbolPool.size]
        }
    }

    fun calculateStars(levelNumber: Int, movesUsed: Int): Int {
        val stage = stageForLevel(levelNumber)
        return when {
            movesUsed <= stage.threeStarMaxMoves -> 3
            movesUsed <= stage.twoStarMaxMoves -> 2
            else -> 1
        }
    }
}