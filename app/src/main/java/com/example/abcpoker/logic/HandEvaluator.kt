package com.example.abcpoker.logic

import com.example.abcpoker.model.*

object HandEvaluator {

    fun evaluate(holeCards: List<Card>, communityCards: List<Card>): HandResult {
        val allCards = (holeCards + communityCards).sortedByDescending { it.rank.value }
        
        // Generate all 5-card combinations
        val combinations = getCombinations(allCards, 5)
        
        return combinations.map { evaluateFiveCards(it) }.maxOrNull()!!
    }

    private fun getCombinations(cards: List<Card>, k: Int): List<List<Card>> {
        val result = mutableListOf<List<Card>>()
        fun generate(start: Int, current: MutableList<Card>) {
            if (current.size == k) {
                result.add(current.toList())
                return
            }
            for (i in start until cards.size) {
                current.add(cards[i])
                generate(i + 1, current)
                current.removeAt(current.size - 1)
            }
        }
        generate(0, mutableListOf())
        return result
    }

    private fun evaluateFiveCards(cards: List<Card>): HandResult {
        val sorted = cards.sortedByDescending { it.rank.value }
        val isFlush = sorted.all { it.suit == sorted[0].suit }
        val isStraight = isStraight(sorted)
        
        val rankCounts = sorted.groupBy { it.rank }.mapValues { it.value.size }
        val counts = rankCounts.values.sortedDescending()
        
        val type = when {
            isFlush && isStraight && sorted[0].rank == Rank.ACE && sorted[4].rank == Rank.TEN -> HandType.ROYAL_FLUSH
            isFlush && isStraight -> HandType.STRAIGHT_FLUSH
            counts[0] == 4 -> HandType.FOUR_OF_A_KIND
            counts[0] == 3 && counts[1] == 2 -> HandType.FULL_HOUSE
            isFlush -> HandType.FLUSH
            isStraight -> HandType.STRAIGHT
            counts[0] == 3 -> HandType.THREE_OF_A_KIND
            counts[0] == 2 && counts[1] == 2 -> HandType.TWO_PAIR
            counts[0] == 2 -> HandType.PAIR
            else -> HandType.HIGH_CARD
        }

        val score = calculateScore(type, sorted, rankCounts)
        return HandResult(handType = type, cards = sorted, score = score)
    }

    private fun isStraight(cards: List<Card>): Boolean {
        // Special case for A-2-3-4-5
        if (cards[0].rank == Rank.ACE && 
            cards[1].rank == Rank.FIVE && 
            cards[2].rank == Rank.FOUR && 
            cards[3].rank == Rank.THREE && 
            cards[4].rank == Rank.TWO) {
            return true
        }
        for (i in 0 until cards.size - 1) {
            if (cards[i].rank.value != cards[i + 1].rank.value + 1) return false
        }
        return true
    }

    private fun calculateScore(type: HandType, cards: List<Card>, rankCounts: Map<Rank, Int>): Long {
        var score = type.ordinal.toLong()
        
        // Use a base-15 system to encode card values for comparison (since Rank values go up to 14)
        // Hand type is the most significant part.
        // Then the ranks that make up the hand, then the kickers.
        
        val sortedRanks = rankCounts.entries
            .sortedWith(compareByDescending<Map.Entry<Rank, Int>> { it.value }.thenByDescending { it.key.value })
            .map { it.key.value }

        // Special case for A-2-3-4-5 straight
        val finalRanks = if (type == HandType.STRAIGHT || type == HandType.STRAIGHT_FLUSH) {
            if (cards[0].rank == Rank.ACE && cards[1].rank == Rank.FIVE) {
                listOf(5, 4, 3, 2, 1) // Treat Ace as 1
            } else {
                cards.map { it.rank.value }
            }
        } else {
            sortedRanks
        }

        score = score shl 25 // Hand type
        var multiplier = 1L
        for (i in finalRanks.indices.reversed()) {
            score += finalRanks[i].toLong() * multiplier
            multiplier *= 15
        }
        
        return score
    }
}
