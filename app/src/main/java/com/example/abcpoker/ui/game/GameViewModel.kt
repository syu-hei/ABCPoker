package com.example.abcpoker.ui.game

import androidx.compose.ui.geometry.Offset
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.abcpoker.engine.BotBrain
import com.example.abcpoker.logic.GameEngine
import com.example.abcpoker.model.*
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.util.UUID

sealed class GameEvent {
    object NavigateBack : GameEvent()
    data class ShowMessage(val message: String) : GameEvent()
}

class GameViewModel(
    val gameMode: GameMode,
    val userName: String = "NoName"
) : ViewModel() {
    private val engine = GameEngine(
        initialPlayers = createInitialPlayers(gameMode, userName),
        smallBlindAmount = 10,
        bigBlindAmount = 20
    )
    
    private val botBrain = BotBrain()

    private val _events = MutableSharedFlow<GameEvent>()
    val events = _events.asSharedFlow()

    companion object {
        fun createInitialPlayers(gameMode: GameMode, userName: String): List<Player> {
            val players = mutableListOf<Player>()
            players.add(Player("0", userName, 1000, isBot = false, seatIndex = 0))
            for (i in 1 until gameMode.maxPlayers) {
                players.add(Player(i.toString(), "COM $i", 1000, isBot = true, seatIndex = i))
            }
            return players
        }
    }

    val gameState = engine.gameState

    init {
        startNewGame()
        observeCOMTurns()
        observeShowdown()
    }

    private fun observeShowdown() {
        viewModelScope.launch {
            gameState
                .map { it.street }
                .distinctUntilChanged()
                .collectLatest { street ->
                    if (street == Street.SHOWDOWN) {
                        delay(5000)
                        
                        // Identify and remove bankrupt COMs
                        val stateBeforeRemoval = gameState.value
                        val bankruptBots = stateBeforeRemoval.players.filter { it.isBot && it.balance <= 0 }
                        bankruptBots.forEach { bot ->
                            engine.removePlayer(bot.id)
                        }

                        // Check if the user is bankrupt
                        val user = stateBeforeRemoval.players.find { !it.isBot }
                        if (user != null && user.balance <= 0) {
                            _events.emit(GameEvent.ShowMessage("Game Over: NoName ran out of chips!"))
                            delay(2000)
                            exitGame()
                            return@collectLatest
                        }
                        
                        // Check if game can continue
                        val finalState = engine.gameState.value
                        if (finalState.players.size < 2) {
                            exitGame()
                        } else {
                            startNewHand()
                        }
                    }
                }
        }
    }

    private fun observeCOMTurns() {
        viewModelScope.launch {
            gameState
                .map { it.currentPlayerIndex to it.street }
                .distinctUntilChanged()
                .collectLatest { (playerIndex, street) ->
                    val state = gameState.value
                    val currentPlayer = state.currentPlayer
                    if (currentPlayer != null && currentPlayer.isBot && street != Street.SHOWDOWN) {
                        delay(2000) // Thinking time: 2 seconds as requested
                        val action = botBrain.decideAction(currentPlayer, state)
                        engine.handleAction(playerIndex, action)
                    }
                }
        }
    }

    fun handleAction(action: Action) {
        val currentState = gameState.value
        engine.handleAction(currentState.currentPlayerIndex, action)
    }

    fun removeCOM(playerId: String) {
        engine.removePlayer(playerId)
    }

    fun exitGame() {
        viewModelScope.launch {
            _events.emit(GameEvent.NavigateBack)
        }
    }

    fun startNewGame() {
        val freshPlayers = createInitialPlayers(gameMode, userName)
        engine.reset(freshPlayers)
        engine.startHand()
    }

    fun startNewHand() {
        engine.startHand()
    }

    fun sendChat(text: String, isEmoji: Boolean = false) {
        val msg = ChatMessage(
            id = UUID.randomUUID().toString(),
            senderName = userName,
            message = text,
            isEmoji = isEmoji
        )
        engine.sendChatMessage(msg)
    }

    private val seatOffsets = mutableMapOf<Int, Offset>()

    fun updateSeatOffset(index: Int, offset: Offset) {
        seatOffsets[index] = offset
    }

    fun onThrowProp(propType: PropType, targetOffset: Offset) {
        val startOffset = seatOffsets[0] ?: Offset(500f, 1000f)
        engine.addProp(propType, startOffset, targetOffset)
    }

    fun removeProp(id: String) {
        engine.removeProp(id)
    }

    fun removeEffect(id: String) {
        engine.removeEffect(id)
    }
}
