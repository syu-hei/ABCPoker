package com.example.abcpoker.model

enum class Street {
    PRE_FLOP,
    FLOP,
    TURN,
    RIVER,
    SHOWDOWN
}

data class SidePot(
    val amount: Int,
    val eligiblePlayerIds: List<String>
)

data class GameState(
    val players: List<Player>,
    val communityCards: List<Card> = emptyList(),
    val pot: Int = 0,
    val sidePots: List<SidePot> = emptyList(),
    val street: Street = Street.PRE_FLOP,
    val currentPlayerIndex: Int = 0,
    val dealerIndex: Int = 0,
    val lastAggressorIndex: Int = -1,
    val minRaise: Int = 0,
    val currentMaxBet: Int = 0,
    val playersActedInStreet: Int = 0,
    val chatMessages: List<ChatMessage> = emptyList(),
    val activeProps: List<ThrownProp> = emptyList(),
    val activeEffects: List<GameEffect> = emptyList(),
    val winners: List<Player> = emptyList()
) {
    val currentPlayer: Player?
        get() = players.find { it.seatIndex == currentPlayerIndex }

    fun canPerformAction(playerId: String, action: Action): Boolean {
        val player = players.find { it.id == playerId } ?: return false
        
        return when (action) {
            is Action.FOLD -> true
            is Action.CHECK -> currentMaxBet == player.currentBet
            is Action.CALL -> currentMaxBet > player.currentBet
            is Action.RAISE -> {
                val isAllIn = action.amount == player.balance + player.currentBet
                val isMinRaise = action.amount >= currentMaxBet + minRaise
                (isMinRaise || isAllIn) && action.amount > currentMaxBet
            }
            is Action.ALL_IN -> player.balance > 0
        }
    }
}
