package com.example.abcpoker

import com.example.abcpoker.logic.GameEngine
import com.example.abcpoker.model.Action
import com.example.abcpoker.model.Player
import com.example.abcpoker.model.Street
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class GameEngineTest {

    @Test
    fun testInitialHandSetup() = runBlocking {
        val players = listOf(
            Player("1", "P1", 1000, seatIndex = 0),
            Player("2", "P2", 1000, seatIndex = 1),
            Player("3", "P3", 1000, seatIndex = 2)
        )
        val engine = GameEngine(players, 10, 20)
        engine.startHand()
        
        val state = engine.gameState.value
        assertEquals(Street.PRE_FLOP, state.street)
        assertEquals(30, state.pot)
        assertEquals(2, state.players[1].holeCards.size)
        // Dealer is P1 (seat 0), SB is P2 (seat 1), BB is P3 (seat 2)
        // Current player should be P1 (next after BB in 3-way)
        assertEquals(0, state.currentPlayerIndex)
    }

    @Test
    fun testFullBettingRoundPreFlop() = runBlocking {
        val players = listOf(
            Player("1", "P1", 1000, seatIndex = 0),
            Player("2", "P2", 1000, seatIndex = 1),
            Player("3", "P3", 1000, seatIndex = 2)
        )
        val engine = GameEngine(players, 10, 20)
        engine.startHand()
        
        // P1 calls 20
        engine.handleAction(0, Action.CALL)
        // P2 (SB) calls 10 more
        engine.handleAction(1, Action.CALL)
        // P3 (BB) checks
        engine.handleAction(2, Action.CHECK)
        
        val state = engine.gameState.value
        // Should move to Flop
        assertEquals(Street.FLOP, state.street)
        assertEquals(60, state.pot)
    }

    @Test
    fun testAllInDoesNotHang() = runBlocking {
        val players = listOf(
            Player("1", "P1", 100, seatIndex = 0),
            Player("2", "P2", 1000, seatIndex = 1)
        )
        val engine = GameEngine(players, 10, 20)
        engine.startHand()
        
        // Heads-up: P1 is Dealer/SB (seat 0), P2 is BB (seat 1)
        // P1 acts first pre-flop
        engine.handleAction(0, Action.ALL_IN)
        
        // Now P2 must call.
        engine.handleAction(1, Action.CALL)
        
        val state = engine.gameState.value
        // Should advance to SHOWDOWN because P1 is ALL_IN and P2 called
        assertEquals(Street.SHOWDOWN, state.street)
    }

    @Test
    fun testRemovePlayerAdjustsIndices() = runBlocking {
        val players = listOf(
            Player("1", "P1", 1000, seatIndex = 0),
            Player("2", "P2", 1000, seatIndex = 1),
            Player("3", "P3", 1000, seatIndex = 2)
        )
        val engine = GameEngine(players, 10, 20)
        engine.startHand() // Dealer is P1 (seat 0)
        
        var state = engine.gameState.value
        assertEquals(0, state.dealerIndex)
        assertEquals(3, state.players.size)

        // Remove P2 (seat 1)
        engine.removePlayer("2")
        state = engine.gameState.value
        assertEquals(2, state.players.size)
        // P1 is seat 0, P3 is seat 2.
        assertEquals(0, state.dealerIndex)

        // Now start new hand. Dealer moves from 0 -> (0+1)%3 = 1.
        // Seat 1 is empty. Next is (1+1)%3 = 2 (P3).
        engine.startHand()
        state = engine.gameState.value
        assertEquals(2, state.dealerIndex)
        assertEquals("3", state.players.find { it.isDealer }?.id)
    }

    @Test
    fun testRemoveDealerAdjustsIndices() = runBlocking {
        val players = listOf(
            Player("1", "P1", 1000, seatIndex = 0),
            Player("2", "P2", 1000, seatIndex = 1),
            Player("3", "P3", 1000, seatIndex = 2)
        )
        val engine = GameEngine(players, 10, 20)
        engine.startHand() // Dealer is P1 (seat 0)
        
        // Remove P1 (seat 0)
        engine.removePlayer("1")
        val state = engine.gameState.value
        assertEquals(2, state.players.size)
        // dealerIndex remains 0 (but P1 is gone)
        assertEquals(0, state.dealerIndex)

        // Start new hand. Dealer moves from 0 -> (0+1)%3 = 1 (P2).
        engine.startHand()
        val newState = engine.gameState.value
        assertEquals(1, newState.dealerIndex)
        assertEquals("2", newState.players.find { it.isDealer }?.id)
    }
}
