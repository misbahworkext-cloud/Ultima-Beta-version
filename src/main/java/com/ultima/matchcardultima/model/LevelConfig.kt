package com.ultima.matchcardultima.model

import kotlin.random.Random

object UltimaSymbols {

    val pool: List<String> = listOf(
        "\uD83E\uDD8A", "\uD83D\uDC09", "\uD83D\uDC51", "\uD83D\uDC8E", "\uD83D\uDD25", "\u26A1",
        "\uD83C\uDF19", "\u2600\uFE0F", "\uD83C\uDF40", "\uD83C\uDFAF", "\uD83C\uDFB2", "\u2660\uFE0F",
        "\u2665\uFE0F", "\u2666\uFE0F", "\u2663\uFE0F", "\uD83C\uDFAD", "\uD83E\uDEED", "\u2693",
        "\uD83C\uDFC6", "\uD83E\uDE99", "\uD83E\uDD8B", "\uD83D\uDC19", "\uD83E\uDD84", "\uD83E\uDD89",
        "\uD83C\uDF44", "\uD83C\uDF0A", "\u2744\uFE0F", "\uD83E\uDE90", "\uD83C\uDFB9", "\uD83C\uDFBB",
        "\uD83D\uDC31", "\uD83D\uDC38", "\uD83D\uDC7D", "\uD83C\uDF4C", "\uD83D\uDE80", "\uD83C\uDF69",
        "\uD83E\uDDE8", "\uD83D\uDD2E", "\uD83C\uDF0B", "\uD83E\uDDCA"
    )

    fun forLevel(levelNumber: Int, pairCount: Int): List<String> {
        val safePairs = pairCount.coerceIn(1, pool.size)
        val random = Random(levelNumber * 7919)
        return pool.shuffled(random).take(safePairs)
    }
}
