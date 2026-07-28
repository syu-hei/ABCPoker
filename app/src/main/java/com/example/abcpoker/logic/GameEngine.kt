package com.example.abcpoker.logic

import com.example.abcpoker.model.*
import androidx.compose.ui.geometry.Offset
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import java.util.UUID

class GameEngine(
    initialPlayers: List<Player>,
    private val smallBlindAmount: Int,
    private val bigBlindAmount: Int
) {
    private val _gameState = MutableStateFlow(
        GameState(
            players = initialPlayers.mapIndexed { index, p -> 
                if (p.seatIndex == -1) p.copy(seatIndex = index) else p 
            }, 
            dealerIndex = -1
        )
    )
    val gameState: StateFlow<GameState> = _gameState.asStateFlow()

    fun reset(initialPlayers: List<Player>) {
        _gameState.update {
            GameState(
                players = initialPlayers.mapIndexed { index, p -> 
                    if (p.seatIndex == -1) p.copy(seatIndex = index) else p 
                }, 
                dealerIndex = -1
            )
        }
    }

    private val deck = Deck()

    private fun nextPlayerIdx(currentIndex: Int, activeSeatIndices: List<Int>): Int {
        if (activeSeatIndices.isEmpty()) return -1
        return activeSeatIndices.firstOrNull { it > currentIndex } ?: activeSeatIndices.first()
    }

    fun startHand() {
        deck.reset()
        _gameState.update { state ->
            val updatedPlayers = state.players.map { 
                it.resetForNewHand()
                it 
            }
            
            val activePlayers = updatedPlayers.filter { it.status != PlayerStatus.OUT }
            if (activePlayers.size < 2) return@update state

            val allActiveSeats = updatedPlayers.filter { it.status != PlayerStatus.OUT }
                .map { it.seatIndex }.sorted()

            // Dealer/Blinds logic based on seats
            val nextDealerSeat = if (state.dealerIndex == -1) allActiveSeats.first() else nextPlayerIdx(state.dealerIndex, allActiveSeats)
            
            val dealer = updatedPlayers.find { it.seatIndex == nextDealerSeat }!!
            dealer.isDealer = true
            
            // Find SB/BB based on active players ordered by seat
            val inHandSeats = allActiveSeats
            
            val sbSeat: Int
            val bbSeat: Int
            
            if (inHandSeats.size == 2) {
                sbSeat = nextDealerSeat
                bbSeat = nextPlayerIdx(nextDealerSeat, inHandSeats)
            } else {
                sbSeat = nextPlayerIdx(nextDealerSeat, inHandSeats)
                bbSeat = nextPlayerIdx(sbSeat, inHandSeats)
            }

            val sbPlayer = updatedPlayers.find { it.seatIndex == sbSeat }!!
            val bbPlayer = updatedPlayers.find { it.seatIndex == bbSeat }!!

            // Post Blinds
            val sbActual = minOf(sbPlayer.balance, smallBlindAmount)
            sbPlayer.balance -= sbActual
            sbPlayer.currentBet = sbActual
            sbPlayer.totalContribution = sbActual
            sbPlayer.isSmallBlind = true
            
            val bbActual = minOf(bbPlayer.balance, bigBlindAmount)
            bbPlayer.balance -= bbActual
            bbPlayer.currentBet = bbActual
            bbPlayer.totalContribution = bbActual
            bbPlayer.isBigBlind = true
            
            // Deal hole cards
            for (player in updatedPlayers) {
                if (player.status != PlayerStatus.OUT) {
                    player.holeCards.clear()
                    player.holeCards.add(deck.draw())
                    player.holeCards.add(deck.draw())
                }
            }
            
            val firstToActSeat = if (inHandSeats.size == 2) sbSeat else nextPlayerIdx(bbSeat, inHandSeats)

            state.copy(
                players = updatedPlayers,
                street = Street.PRE_FLOP,
                pot = sbActual + bbActual,
                dealerIndex = nextDealerSeat,
                currentPlayerIndex = firstToActSeat,
                currentMaxBet = bbActual,
                minRaise = bigBlindAmount,
                lastAggressorIndex = bbSeat,
                communityCards = emptyList(),
                playersActedInStreet = 0,
                winners = emptyList()
            )
        }
    }

    fun handleAction(seatIndex: Int, action: Action) {
        val currentState = _gameState.value
        if (seatIndex != currentState.currentPlayerIndex) return
        if (currentState.street == Street.SHOWDOWN) return

        val currentPlayer = currentState.players.find { it.seatIndex == seatIndex } ?: return
        
        // Action Validation
        if (!currentState.canPerformAction(currentPlayer.id, action)) return
        
        _gameState.update { state ->
            val players = state.players.map { it.copy(holeCards = it.holeCards.toMutableList()) }
            val effects = state.activeEffects.toMutableList()
            val player = players.find { it.seatIndex == seatIndex }!!
            var pot = state.pot
            var currentMaxBet = state.currentMaxBet
            var minRaise = state.minRaise
            var lastAggressorIndex = state.lastAggressorIndex
            var playersActedInStreet = state.playersActedInStreet
            
            when (action) {
                is Action.FOLD -> {
                    player.status = PlayerStatus.FOLDED
                }
                is Action.CHECK -> {}
                is Action.CALL -> {
                    val callAmount = currentMaxBet - player.currentBet
                    val actualCall = minOf(player.balance, callAmount)
                    player.balance -= actualCall
                    player.currentBet += actualCall
                    player.totalContribution += actualCall
                    pot += actualCall
                    if (player.balance == 0) player.status = PlayerStatus.ALL_IN
                    effects.add(GameEffect(UUID.randomUUID().toString(), GameEffectType.CHIP_BET, amount = seatIndex))
                }
                is Action.RAISE -> {
                    val raiseTo = action.amount 
                    val addAmount = raiseTo - player.currentBet
                    val actualAdd = minOf(player.balance, addAmount)
                    player.balance -= actualAdd
                    player.currentBet += actualAdd
                    player.totalContribution += actualAdd
                    pot += actualAdd
                    effects.add(GameEffect(UUID.randomUUID().toString(), GameEffectType.CHIP_BET, amount = seatIndex))
                    
                    val raiseIncrement = player.currentBet - currentMaxBet
                    if (raiseIncrement > 0) {
                        minRaise = maxOf(minRaise, raiseIncrement)
                        currentMaxBet = player.currentBet
                        lastAggressorIndex = seatIndex
                    }
                    
                    if (player.balance == 0) {
                        player.status = PlayerStatus.ALL_IN
                        effects.add(GameEffect(UUID.randomUUID().toString(), GameEffectType.ALL_IN, amount = seatIndex))
                    }
                }
                is Action.ALL_IN -> {
                    val allInAmount = player.balance
                    player.balance = 0
                    player.currentBet += allInAmount
                    player.totalContribution += allInAmount
                    pot += allInAmount
                    player.status = PlayerStatus.ALL_IN
                    effects.add(GameEffect(UUID.randomUUID().toString(), GameEffectType.ALL_IN, amount = seatIndex))

                    if (player.currentBet > currentMaxBet) {
                        val raiseIncrement = player.currentBet - currentMaxBet
                        minRaise = maxOf(minRaise, raiseIncrement)
                        currentMaxBet = player.currentBet
                        lastAggressorIndex = seatIndex
                    }
                }
            }
            
            playersActedInStreet++
            
            val activePlayers = players.filter { it.status == PlayerStatus.ACTIVE }
            val activePlayersCount = activePlayers.size
            val inHandCount = players.count { it.isInHand }
            val allActiveCalled = activePlayers.all { it.currentBet == currentMaxBet }
            val everyoneActed = playersActedInStreet >= activePlayersCount
            
            val bettingEnded = (inHandCount <= 1) || 
                               (activePlayersCount == 0 && everyoneActed) ||
                               (activePlayersCount > 0 && allActiveCalled && everyoneActed)
            
            if (bettingEnded) {
                val newStateWithPot = state.copy(
                    players = players,
                    pot = pot,
                    currentMaxBet = currentMaxBet,
                    minRaise = minRaise,
                    lastAggressorIndex = lastAggressorIndex,
                    playersActedInStreet = playersActedInStreet,
                    activeEffects = effects
                )
                advanceToNextStreet(newStateWithPot)
            } else {
                val activeSeats = players.filter { it.status == PlayerStatus.ACTIVE }
                    .map { it.seatIndex }.sorted()
                
                // Find the next seat in activeSeats after the current seatIndex
                val nextSeat = nextPlayerIdx(seatIndex, activeSeats)
                
                state.copy(
                    players = players,
                    pot = pot,
                    currentPlayerIndex = nextSeat,
                    currentMaxBet = currentMaxBet,
                    minRaise = minRaise,
                    lastAggressorIndex = lastAggressorIndex,
                    playersActedInStreet = playersActedInStreet,
                    activeEffects = effects
                )
            }
        }
    }

    private fun advanceToNextStreet(state: GameState): GameState {
        val nextStreet = when (state.street) {
            Street.PRE_FLOP -> Street.FLOP
            Street.FLOP -> Street.TURN
            Street.TURN -> Street.RIVER
            Street.RIVER -> Street.SHOWDOWN
            else -> Street.SHOWDOWN
        }
        
        val newCommunityCards = state.communityCards.toMutableList()
        if (nextStreet != Street.SHOWDOWN) {
            when (nextStreet) {
                Street.FLOP -> {
                    newCommunityCards.add(deck.draw())
                    newCommunityCards.add(deck.draw())
                    newCommunityCards.add(deck.draw())
                }
                Street.TURN, Street.RIVER -> {
                    newCommunityCards.add(deck.draw())
                }
                else -> {}
            }
        }
        
        val updatedPlayers = state.players.map { 
            it.copy(currentBet = 0, holeCards = it.holeCards.toMutableList()) 
        }
        
        val activePlayers = updatedPlayers.filter { it.status == PlayerStatus.ACTIVE }
        val activePlayersCount = activePlayers.size
        val inHandCount = updatedPlayers.count { it.isInHand }

        val nextState = state.copy(
            players = updatedPlayers,
            street = nextStreet,
            communityCards = newCommunityCards,
            currentMaxBet = 0,
            minRaise = bigBlindAmount,
            lastAggressorIndex = -1,
            playersActedInStreet = 0
        )

        if (nextStreet == Street.SHOWDOWN) {
            return determineWinners(nextState)
        }

        if (activePlayersCount <= 1 && inHandCount > 1) {
            return advanceToNextStreet(nextState)
        }

        if (inHandCount <= 1) {
            return determineWinners(nextState.copy(street = Street.SHOWDOWN))
        }

        // First player to act in post-flop is the first active player after dealer
        val inHandSeats = updatedPlayers.filter { it.status == PlayerStatus.ACTIVE }
            .map { it.seatIndex }.sorted()
        
        var firstPlayerSeat = nextPlayerIdx(state.dealerIndex, inHandSeats)
        
        return nextState.copy(currentPlayerIndex = firstPlayerSeat)
    }

    private fun determineWinners(state: GameState): GameState {
        val players = state.players.map { it.copy(holeCards = it.holeCards.toMutableList()) }
        val effects = state.activeEffects.toMutableList()
        val sidePots = calculateSidePots(players)
        val allWinners = mutableListOf<Player>()
        
        for (sidePot in sidePots) {
            val eligiblePlayers = players.filter { it.id in sidePot.eligiblePlayerIds && it.isInHand }
            if (eligiblePlayers.isEmpty()) continue

            if (eligiblePlayers.size == 1) {
                val winner = eligiblePlayers[0]
                winner.balance += sidePot.amount
                allWinners.add(winner)
                continue
            }

            val handResults = eligiblePlayers.map { player ->
                val result = HandEvaluator.evaluate(player.holeCards, state.communityCards)
                player.handResult = result
                player to result
            }

            val bestScore = handResults.maxByOrNull { it.second.score }?.second?.score ?: 0L
            val winnersList = handResults.filter { it.second.score == bestScore }

            val winAmount = sidePot.amount / winnersList.size
            val remainder = sidePot.amount % winnersList.size
            
            winnersList.forEachIndexed { winIdx, winnerPair ->
                val winner = winnerPair.first
                val extra = if (winIdx == 0) remainder else 0
                winner.balance += winAmount + extra
                
                effects.add(GameEffect(UUID.randomUUID().toString(), GameEffectType.CHIP_WIN, amount = winner.seatIndex))
                effects.add(GameEffect(UUID.randomUUID().toString(), GameEffectType.STAR_CELEBRATION, amount = winner.seatIndex))
                allWinners.add(winner)
            }
        }
        
        return state.copy(
            players = players, 
            pot = 0, 
            sidePots = emptyList(), 
            playersActedInStreet = 0, 
            activeEffects = effects,
            winners = allWinners.distinctBy { it.id }
        )
    }

    internal fun calculateSidePots(players: List<Player>): List<SidePot> {
        val sidePots = mutableListOf<SidePot>()
        val relevantPlayers = players.filter { it.totalContribution > 0 }
        if (relevantPlayers.isEmpty()) return emptyList()

        val contributions = relevantPlayers.map { it.totalContribution }.distinct().sorted()
        
        var lastAmount = 0
        for (amount in contributions) {
            val potLevel = amount - lastAmount
            if (potLevel <= 0) continue
            
            val eligibleIds = mutableListOf<String>()
            var potAmount = 0
            
            for (p in players) {
                val contributionToThisLevel = minOf(maxOf(0, p.totalContribution - lastAmount), potLevel)
                if (contributionToThisLevel > 0) {
                    potAmount += contributionToThisLevel
                    if (p.isInHand) {
                        eligibleIds.add(p.id)
                    }
                }
            }
            
            if (potAmount > 0) {
                sidePots.add(SidePot(potAmount, eligibleIds))
            }
            lastAmount = amount
        }
        
        return sidePots
    }

    fun addEffect(effect: GameEffect) {
        _gameState.update { it.copy(activeEffects = it.activeEffects + effect) }
    }

    fun removeEffect(id: String) {
        _gameState.update { it.copy(activeEffects = it.activeEffects.filter { e -> e.id != id }) }
    }

    fun sendChatMessage(message: ChatMessage) {
        _gameState.update { it.copy(chatMessages = (it.chatMessages + message).takeLast(50)) }
    }

    fun addProp(propType: PropType, startOffset: Offset, targetOffset: Offset) {
        val prop = ThrownProp(
            id = UUID.randomUUID().toString(),
            propType = propType,
            startX = startOffset.x,
            startY = startOffset.y,
            endX = targetOffset.x,
            endY = targetOffset.y
        )
        _gameState.update { it.copy(activeProps = it.activeProps + prop) }
    }

    fun removeProp(id: String) {
        _gameState.update { it.copy(activeProps = it.activeProps.filter { p -> p.id != id }) }
    }

    fun removePlayer(playerId: String) {
        _gameState.update { state ->
            val players = state.players
            val newPlayers = players.filter { it.id != playerId }
            if (newPlayers.isEmpty()) return@update state.copy(players = newPlayers, dealerIndex = -1)

            state.copy(players = newPlayers)
        }
    }

    fun clearProps() {
        _gameState.update { it.copy(activeProps = emptyList()) }
    }
}
