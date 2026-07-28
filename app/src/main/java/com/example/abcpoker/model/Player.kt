package com.example.abcpoker.model

enum class PlayerStatus {
    ACTIVE,   // Still in the current hand
    FOLDED,   // Folded in the current hand
    ALL_IN,   // All-in in the current hand
    OUT       // Out of chips or not in the hand
}

data class Player(
    val id: String,
    val name: String,
    var balance: Int,
    var currentBet: Int = 0,
    var totalContribution: Int = 0,
    val holeCards: MutableList<Card> = mutableListOf(),
    var status: PlayerStatus = PlayerStatus.ACTIVE,
    var isDealer: Boolean = false,
    var isSmallBlind: Boolean = false,
    var isBigBlind: Boolean = false,
    val isBot: Boolean = false,
    var handResult: HandResult? = null,
    val seatIndex: Int = -1
) {
    val isInHand: Boolean
        get() = status == PlayerStatus.ACTIVE || status == PlayerStatus.ALL_IN

    fun resetForNewHand() {
        holeCards.clear()
        currentBet = 0
        totalContribution = 0
        status = if (balance > 0) PlayerStatus.ACTIVE else PlayerStatus.OUT
        isDealer = false
        isSmallBlind = false
        isBigBlind = false
    }
}
