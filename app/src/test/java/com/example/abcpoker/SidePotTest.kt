package com.example.abcpoker

import com.example.abcpoker.logic.GameEngine
import com.example.abcpoker.model.Player
import com.example.abcpoker.model.PlayerStatus
import org.junit.Assert.assertEquals
import org.junit.Test

class SidePotTest {

    @Test
    fun testCalculateSidePotsBasic() {
        val players = listOf(
            Player("1", "P1", 0, totalContribution = 100, status = PlayerStatus.ALL_IN),
            Player("2", "P2", 500, totalContribution = 200, status = PlayerStatus.ACTIVE),
            Player("3", "P3", 500, totalContribution = 200, status = PlayerStatus.ACTIVE)
        )
        
        val engine = GameEngine(emptyList(), 10, 20)
        val sidePots = engine.calculateSidePots(players)
        
        // Expected Side Pots:
        // Pot 1: 100 from P1, 100 from P2, 100 from P3 = 300. Eligible: {P1, P2, P3}
        // Pot 2: 100 from P2, 100 from P3 = 200. Eligible: {P2, P3}
        
        assertEquals(2, sidePots.size)
        
        assertEquals(300, sidePots[0].amount)
        assertEquals(setOf("1", "2", "3"), sidePots[0].eligiblePlayerIds.toSet())
        
        assertEquals(200, sidePots[1].amount)
        assertEquals(setOf("2", "3"), sidePots[1].eligiblePlayerIds.toSet())
    }

    @Test
    fun testCalculateSidePotsMultipleAllIns() {
        val players = listOf(
            Player("1", "P1", 0, totalContribution = 50, status = PlayerStatus.ALL_IN),
            Player("2", "P2", 0, totalContribution = 100, status = PlayerStatus.ALL_IN),
            Player("3", "P3", 500, totalContribution = 200, status = PlayerStatus.ACTIVE),
            Player("4", "P4", 500, totalContribution = 200, status = PlayerStatus.ACTIVE)
        )
        
        val engine = GameEngine(emptyList(), 10, 20)
        val sidePots = engine.calculateSidePots(players)
        
        // Pot 1: 50*4 = 200. Eligible: {"1", "2", "3", "4"}
        // Pot 2: 50*3 = 150. Eligible: {"2", "3", "4"}
        // Pot 3: 100*2 = 200. Eligible: {"3", "4"}
        
        assertEquals(3, sidePots.size)
        
        assertEquals(200, sidePots[0].amount)
        assertEquals(150, sidePots[1].amount)
        assertEquals(200, sidePots[2].amount)
    }

    @Test
    fun testCalculateSidePotsWithFold() {
        val players = listOf(
            Player("1", "P1", 0, totalContribution = 100, status = PlayerStatus.ALL_IN),
            Player("2", "P2", 500, totalContribution = 200, status = PlayerStatus.FOLDED),
            Player("3", "P3", 500, totalContribution = 200, status = PlayerStatus.ACTIVE)
        )
        
        val engine = GameEngine(emptyList(), 10, 20)
        val sidePots = engine.calculateSidePots(players)
        
        // Pot 1: 100*3 = 300. Eligible: {"1", "3"} (2 is folded)
        // Pot 2: 100*2 = 200. Eligible: {"3"} (2 is folded)
        
        assertEquals(2, sidePots.size)
        
        assertEquals(300, sidePots[0].amount)
        assertEquals(setOf("1", "3"), sidePots[0].eligiblePlayerIds.toSet())
        
        assertEquals(200, sidePots[1].amount)
        assertEquals(setOf("3"), sidePots[1].eligiblePlayerIds.toSet())
    }
}
