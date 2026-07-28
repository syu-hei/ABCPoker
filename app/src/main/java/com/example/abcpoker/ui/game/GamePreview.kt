package com.example.abcpoker.ui.game

import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import com.example.abcpoker.model.*
import com.example.abcpoker.ui.theme.ABCPokerTheme

@Preview(showBackground = true, device = "spec:width=411dp,height=891dp,navigation=buttons")
@Composable
fun PokerTablePreview() {
    val mockPlayers = listOf(
        Player("1", "Wyatt Earp", 1200, currentBet = 50, seatIndex = 0).apply {
            holeCards.add(Card(Rank.ACE, Suit.SPADES))
            holeCards.add(Card(Rank.ACE, Suit.DIAMONDS))
        },
        Player("2", "Doc Holliday", 800, currentBet = 100, seatIndex = 1),
        Player("3", "Calamity Jane", 1500, seatIndex = 2),
        Player("4", "Billy the Kid", 600, status = PlayerStatus.FOLDED, seatIndex = 3),
        Player("5", "Jesse James", 2000, seatIndex = 4),
        Player("6", "Butch Cassidy", 400, seatIndex = 5)
    )
    
    val mockState = GameState(
        players = mockPlayers,
        communityCards = listOf(
            Card(Rank.KING, Suit.HEARTS),
            Card(Rank.QUEEN, Suit.HEARTS),
            Card(Rank.JACK, Suit.HEARTS)
        ),
        pot = 450,
        street = Street.FLOP,
        currentPlayerIndex = 0,
        dealerIndex = 1,
        currentMaxBet = 100
    )

    ABCPokerTheme {
        PokerTable(gameState = mockState, maxCapacity = 6)
    }
}

@Preview(showBackground = true, device = "spec:width=411dp,height=891dp,navigation=buttons")
@Composable
fun GameScreenPreview() {
    val mockPlayers = listOf(
        Player("1", "NoName", 1000, currentBet = 20, seatIndex = 0).apply {
            holeCards.add(Card(Rank.TEN, Suit.CLUBS))
            holeCards.add(Card(Rank.TEN, Suit.SPADES))
        },
        Player("2", "COM 1", 980, currentBet = 20, seatIndex = 1),
        Player("3", "COM 2", 1000, seatIndex = 2)
    )
    
    val mockState = GameState(
        players = mockPlayers,
        pot = 40,
        street = Street.PRE_FLOP,
        currentPlayerIndex = 0,
        currentMaxBet = 20
    )

    ABCPokerTheme {
        GameScreenContent(
            state = mockState,
            maxCapacity = 6,
            onAction = { },
            onBack = {},
            onPlayerClick = { _, _ -> },
            onPropFinished = {},
            onEffectFinished = {},
            onToggleChat = {},
            onRankingClick = {},
            onSeatPositioned = { _, _ -> }
        )
    }
}
