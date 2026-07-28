package com.example.abcpoker.model

enum class HandType(val rank: Int) {
    HIGH_CARD(1),
    PAIR(2),
    TWO_PAIR(3),
    THREE_OF_A_KIND(4),
    STRAIGHT(5),
    FLUSH(6),
    FULL_HOUSE(7),
    FOUR_OF_A_KIND(8),
    STRAIGHT_FLUSH(9),
    ROYAL_FLUSH(10)
}

data class HandResult(
    val handType: HandType,
    val cards: List<Card>, // Sorted cards contributing to the hand and kickers
    val score: Long = 0 // A numeric score for easy comparison
) : Comparable<HandResult> {
    override fun compareTo(other: HandResult): Int {
        return score.compareTo(other.score)
    }
}
