package com.example.abcpoker.model

class Deck {
    private val cards = mutableListOf<Card>()

    init {
        reset()
    }

    fun reset() {
        cards.clear()
        for (suit in Suit.values()) {
            for (rank in Rank.values()) {
                cards.add(Card(rank, suit))
            }
        }
        cards.shuffle()
    }

    fun draw(): Card {
        if (cards.isEmpty()) throw IllegalStateException("Deck is empty")
        return cards.removeAt(0)
    }
}
