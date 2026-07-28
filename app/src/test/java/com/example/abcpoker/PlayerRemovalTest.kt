package com.example.abcpoker

import com.example.abcpoker.logic.GameEngine
import com.example.abcpoker.model.Player
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Test

class PlayerRemovalTest {

    @Test
    fun testRemovePlayerBeforeDealer() = runBlocking {
        val players = listOf(
            Player("0", "P0", 1000, seatIndex = 0),
            Player("1", "P1", 1000, seatIndex = 1),
            Player("2", "P2", 1000, seatIndex = 2)
        )
        val engine = GameEngine(players, 10, 20)
        
        // Initial dealerIndex is -1. startHand moves it to 0.
        engine.startHand()
        assertEquals(0, engine.gameState.value.dealerIndex) // P0 is dealer
        
        // Remove P0 (seat 0).
        engine.removePlayer("0")
        // dealerIndex remains 0.
        assertEquals(0, engine.gameState.value.dealerIndex)
        
        // Next hand: (0 + 1) % 3 = 1. P1 becomes dealer.
        engine.startHand()
        assertEquals(1, engine.gameState.value.dealerIndex)
        assertEquals("P1", engine.gameState.value.players.find { it.isDealer }?.name)
    }

    @Test
    fun testRemovePlayerAfterDealer() = runBlocking {
        val players = listOf(
            Player("0", "P0", 1000, seatIndex = 0),
            Player("1", "P1", 1000, seatIndex = 1),
            Player("2", "P2", 1000, seatIndex = 2)
        )
        val engine = GameEngine(players, 10, 20)
        
        engine.startHand() // Dealer is 0 (P0)
        assertEquals(0, engine.gameState.value.dealerIndex)
        
        // Remove P2 (seat 2).
        engine.removePlayer("2")
        // dealerIndex stays 0.
        assertEquals(0, engine.gameState.value.dealerIndex)
        
        // Next hand: (0 + 1) % 3 = 1. P1 becomes dealer.
        engine.startHand()
        assertEquals(1, engine.gameState.value.dealerIndex)
        assertEquals("P1", engine.gameState.value.players.find { it.isDealer }?.name)
    }

    @Test
    fun testRemovePlayerWhoIsDealer() = runBlocking {
        val players = listOf(
            Player("0", "P0", 1000, seatIndex = 0),
            Player("1", "P1", 1000, seatIndex = 1),
            Player("2", "P2", 1000, seatIndex = 2),
            Player("3", "P3", 1000, seatIndex = 3)
        )
        val engine = GameEngine(players, 10, 20)
        
        engine.startHand() // Dealer 0
        engine.startHand() // Dealer 1 (P1)
        assertEquals(1, engine.gameState.value.dealerIndex)
        
        // Remove P1 (seat 1).
        engine.removePlayer("1")
        // dealerIndex remains 1.
        assertEquals(1, engine.gameState.value.dealerIndex)
        
        // Next hand: (1 + 1) % 4 = 2. P2 (seat 2) becomes dealer.
        engine.startHand()
        assertEquals(2, engine.gameState.value.dealerIndex)
        assertEquals("P2", engine.gameState.value.players.find { it.isDealer }?.name)
    }
}
