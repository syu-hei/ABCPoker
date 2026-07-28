package com.example.abcpoker.engine

import com.example.abcpoker.logic.HandEvaluator
import com.example.abcpoker.model.*
import kotlin.random.Random

class BotBrain {
    fun decideAction(player: Player, gameState: GameState): Action {
        val rand = Random.nextFloat()
        val costToCall = gameState.currentMaxBet - player.currentBet

        if (gameState.street == Street.PRE_FLOP) {
            val score = ChenFormula.calculateScore(player.holeCards)
            return when {
                score > 9 -> {
                    // Score > 9: High chance to RAISE (Aggressive).
                    if (rand < 0.7f && canRaise(player, gameState)) {
                        Action.RAISE(calculateRaiseAmount(player, gameState))
                    } else if (costToCall > 0) {
                        Action.CALL
                    } else {
                        Action.CHECK
                    }
                }
                score > 7 -> {
                    // Score > 7: CALL.
                    if (costToCall > 0) Action.CALL else Action.CHECK
                }
                else -> {
                    // Score < 7: FOLD (if facing a bet) or CHECK.
                    if (costToCall > 0) Action.FOLD else Action.CHECK
                }
            }
        } else {
            // Post-flop
            val handResult = HandEvaluator.evaluate(player.holeCards, gameState.communityCards)
            val handType = handResult.handType
            
            // Calculate winProbability (approximate based on HandType rank)
            val winProbability = handType.rank / 10.0
            
            // Calculate potOdds = costToCall / (gameState.pot + costToCall)
            val totalPotAfterCall = gameState.pot + costToCall
            val potOdds = if (totalPotAfterCall > 0) {
                costToCall.toDouble() / totalPotAfterCall
            } else {
                0.0
            }

            // Add 5% chance of "Aggressive Bluff" and 10% chance of "Semi-bluff" (with a Pair)
            val isSemiBluff = handType == HandType.PAIR && rand < 0.10f
            val isAggressiveBluff = rand < 0.05f

            return when {
                isAggressiveBluff || isSemiBluff -> {
                    if (canRaise(player, gameState)) {
                        Action.RAISE(calculateRaiseAmount(player, gameState))
                    } else if (costToCall > 0) {
                        Action.CALL
                    } else {
                        Action.CHECK
                    }
                }
                winProbability > potOdds -> {
                    // If winProbability > potOdds, then CALL or RAISE.
                    if (winProbability > 0.6 && rand < 0.3f && canRaise(player, gameState)) {
                        Action.RAISE(calculateRaiseAmount(player, gameState))
                    } else if (costToCall > 0) {
                        Action.CALL
                    } else {
                        Action.CHECK
                    }
                }
                else -> {
                    if (costToCall > 0) Action.FOLD else Action.CHECK
                }
            }
        }
    }

    private fun canRaise(player: Player, gameState: GameState): Boolean {
        val minRaiseAmount = gameState.currentMaxBet + gameState.minRaise
        val allInAmount = player.balance + player.currentBet
        return allInAmount > gameState.currentMaxBet && (allInAmount >= minRaiseAmount || player.balance > 0)
    }

    private fun calculateRaiseAmount(player: Player, gameState: GameState): Int {
        val minRaiseAmount = gameState.currentMaxBet + gameState.minRaise
        val allInAmount = player.balance + player.currentBet
        return if (allInAmount <= minRaiseAmount) allInAmount else minRaiseAmount
    }
}
