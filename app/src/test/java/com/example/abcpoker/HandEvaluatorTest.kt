package com.example.abcpoker

import com.example.abcpoker.logic.HandEvaluator
import com.example.abcpoker.model.Card
import com.example.abcpoker.model.HandType
import com.example.abcpoker.model.Rank
import com.example.abcpoker.model.Suit
import org.junit.Assert.assertEquals
import org.junit.Test

class HandEvaluatorTest {

    @Test
    fun testHighCard() {
        val holeCards = listOf(Card(Rank.ACE, Suit.SPADES), Card(Rank.TWO, Suit.HEARTS))
        val communityCards = listOf(
            Card(Rank.FOUR, Suit.DIAMONDS),
            Card(Rank.SIX, Suit.CLUBS),
            Card(Rank.EIGHT, Suit.SPADES),
            Card(Rank.TEN, Suit.HEARTS),
            Card(Rank.QUEEN, Suit.DIAMONDS)
        )
        val result = HandEvaluator.evaluate(holeCards, communityCards)
        assertEquals(HandType.HIGH_CARD, result.handType)
        assertEquals(Rank.ACE, result.cards[0].rank)
    }

    @Test
    fun testPair() {
        val holeCards = listOf(Card(Rank.ACE, Suit.SPADES), Card(Rank.ACE, Suit.HEARTS))
        val communityCards = listOf(
            Card(Rank.FOUR, Suit.DIAMONDS),
            Card(Rank.SIX, Suit.CLUBS),
            Card(Rank.EIGHT, Suit.SPADES),
            Card(Rank.TEN, Suit.HEARTS),
            Card(Rank.QUEEN, Suit.DIAMONDS)
        )
        val result = HandEvaluator.evaluate(holeCards, communityCards)
        assertEquals(HandType.PAIR, result.handType)
        assertEquals(Rank.ACE, result.cards[0].rank)
    }

    @Test
    fun testTwoPair() {
        val holeCards = listOf(Card(Rank.ACE, Suit.SPADES), Card(Rank.QUEEN, Suit.HEARTS))
        val communityCards = listOf(
            Card(Rank.ACE, Suit.DIAMONDS),
            Card(Rank.QUEEN, Suit.CLUBS),
            Card(Rank.EIGHT, Suit.SPADES),
            Card(Rank.TEN, Suit.HEARTS),
            Card(Rank.SIX, Suit.DIAMONDS)
        )
        val result = HandEvaluator.evaluate(holeCards, communityCards)
        assertEquals(HandType.TWO_PAIR, result.handType)
    }

    @Test
    fun testThreeOfAKind() {
        val holeCards = listOf(Card(Rank.ACE, Suit.SPADES), Card(Rank.ACE, Suit.HEARTS))
        val communityCards = listOf(
            Card(Rank.ACE, Suit.DIAMONDS),
            Card(Rank.SIX, Suit.CLUBS),
            Card(Rank.EIGHT, Suit.SPADES),
            Card(Rank.TEN, Suit.HEARTS),
            Card(Rank.QUEEN, Suit.DIAMONDS)
        )
        val result = HandEvaluator.evaluate(holeCards, communityCards)
        assertEquals(HandType.THREE_OF_A_KIND, result.handType)
    }

    @Test
    fun testStraight() {
        val holeCards = listOf(Card(Rank.NINE, Suit.SPADES), Card(Rank.EIGHT, Suit.HEARTS))
        val communityCards = listOf(
            Card(Rank.SEVEN, Suit.DIAMONDS),
            Card(Rank.SIX, Suit.CLUBS),
            Card(Rank.FIVE, Suit.SPADES),
            Card(Rank.TEN, Suit.HEARTS),
            Card(Rank.QUEEN, Suit.DIAMONDS)
        )
        val result = HandEvaluator.evaluate(holeCards, communityCards)
        assertEquals(HandType.STRAIGHT, result.handType)
    }

    @Test
    fun testFlush() {
        val holeCards = listOf(Card(Rank.ACE, Suit.SPADES), Card(Rank.TEN, Suit.SPADES))
        val communityCards = listOf(
            Card(Rank.EIGHT, Suit.SPADES),
            Card(Rank.SIX, Suit.SPADES),
            Card(Rank.FOUR, Suit.SPADES),
            Card(Rank.TWO, Suit.HEARTS),
            Card(Rank.QUEEN, Suit.DIAMONDS)
        )
        val result = HandEvaluator.evaluate(holeCards, communityCards)
        assertEquals(HandType.FLUSH, result.handType)
    }

    @Test
    fun testFullHouse() {
        val holeCards = listOf(Card(Rank.ACE, Suit.SPADES), Card(Rank.ACE, Suit.HEARTS))
        val communityCards = listOf(
            Card(Rank.ACE, Suit.DIAMONDS),
            Card(Rank.SIX, Suit.CLUBS),
            Card(Rank.SIX, Suit.SPADES),
            Card(Rank.TEN, Suit.HEARTS),
            Card(Rank.QUEEN, Suit.DIAMONDS)
        )
        val result = HandEvaluator.evaluate(holeCards, communityCards)
        assertEquals(HandType.FULL_HOUSE, result.handType)
    }

    @Test
    fun testFourOfAKind() {
        val holeCards = listOf(Card(Rank.ACE, Suit.SPADES), Card(Rank.ACE, Suit.HEARTS))
        val communityCards = listOf(
            Card(Rank.ACE, Suit.DIAMONDS),
            Card(Rank.ACE, Suit.CLUBS),
            Card(Rank.EIGHT, Suit.SPADES),
            Card(Rank.TEN, Suit.HEARTS),
            Card(Rank.QUEEN, Suit.DIAMONDS)
        )
        val result = HandEvaluator.evaluate(holeCards, communityCards)
        assertEquals(HandType.FOUR_OF_A_KIND, result.handType)
    }

    @Test
    fun testStraightFlush() {
        val holeCards = listOf(Card(Rank.NINE, Suit.SPADES), Card(Rank.EIGHT, Suit.SPADES))
        val communityCards = listOf(
            Card(Rank.SEVEN, Suit.SPADES),
            Card(Rank.SIX, Suit.SPADES),
            Card(Rank.FIVE, Suit.SPADES),
            Card(Rank.TEN, Suit.HEARTS),
            Card(Rank.QUEEN, Suit.DIAMONDS)
        )
        val result = HandEvaluator.evaluate(holeCards, communityCards)
        assertEquals(HandType.STRAIGHT_FLUSH, result.handType)
    }
}
