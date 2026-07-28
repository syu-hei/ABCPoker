package com.example.abcpoker.engine

import com.example.abcpoker.model.Card
import com.example.abcpoker.model.Rank
import kotlin.math.ceil

object ChenFormula {
    /**
     * Calculates the score of a starting hand using the Chen Formula.
     * 1. High card: Ace=10, K=8, Q=7, J=6, 10-2=Rank/2.
     * 2. Pairs: Double the score of the highest card (min 5).
     * 3. Suited: +2 points.
     * 4. Closeness (Gaps): 0 gaps=0, 1 gap=-1, 2 gaps=-2, 3 gaps=-4, 4+ gaps=-5.
     * 5. Small cards bonus: If highest card < Q and they are connectors (0 gaps), +1.
     */
    fun calculateScore(cards: List<Card>): Double {
        if (cards.size != 2) return 0.0

        val sorted = cards.sortedByDescending { it.rank.value }
        val high = sorted[0]
        val low = sorted[1]

        // 1. High card score
        var score = getRankScore(high.rank)

        // 2. Pairs
        if (high.rank == low.rank) {
            score *= 2.0
            if (score < 5.0) score = 5.0
        }

        // 3. Suited
        if (high.suit == low.suit) {
            score += 2.0
        }

        // 4. Closeness (Gaps)
        val gap = high.rank.value - low.rank.value - 1
        when (gap) {
            0 -> {} // +0
            1 -> score -= 1.0
            2 -> score -= 2.0
            3 -> score -= 4.0
            else -> if (gap >= 4) score -= 5.0
        }

        // 5. Small cards bonus
        // Connector bonus: If highest card < Q and 0 gaps, +1
        if (high.rank.value < Rank.QUEEN.value && gap == 0) {
            score += 1.0
        }

        return ceil(score)
    }

    private fun getRankScore(rank: Rank): Double {
        return when (rank) {
            Rank.ACE -> 10.0
            Rank.KING -> 8.0
            Rank.QUEEN -> 7.0
            Rank.JACK -> 6.0
            else -> rank.value / 2.0
        }
    }
}
