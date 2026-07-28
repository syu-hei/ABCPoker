package com.example.abcpoker.ui.game

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInParent
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.res.stringResource
import com.example.abcpoker.R
import com.example.abcpoker.model.*
import com.example.abcpoker.ui.theme.*

@Composable
fun PokerTable(
    gameState: GameState,
    maxCapacity: Int,
    onPlayerClick: (Int, Offset) -> Unit = { _, _ -> },
    onPropFinished: (String) -> Unit = {},
    onEffectFinished: (String) -> Unit = {},
    onSeatPositioned: (Int, Offset) -> Unit = { _, _ -> },
    modifier: Modifier = Modifier
) {
    val seatOffsets = remember { mutableStateMapOf<Int, Offset>() }
    
    BoxWithConstraints(
        modifier = modifier
            .fillMaxSize()
            .background(BackgroundDark)
            .padding(8.dp)
            .padding(bottom = 160.dp)
    ) {
        val tableWidth = maxWidth
        val tableHeight = maxHeight
        
        // 1. Pot and Community Cards (Center)
        Column(
            modifier = Modifier
                .align(Alignment.Center)
                .offset(y = 10.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            AnimatedContent(
                targetState = gameState.pot,
                transitionSpec = {
                    slideInVertically { it } + fadeIn() togetherWith slideOutVertically { -it } + fadeOut()
                },
                label = "PotAnimation"
            ) { targetPot ->
                Text(
                    text = stringResource(id = R.string.pot_label, targetPot),
                    color = Gold,
                    style = MaterialTheme.typography.headlineSmall.copy(
                        fontWeight = FontWeight.Bold,
                        shadow = Shadow(color = Color.Black, blurRadius = 4f)
                    )
                )
            }
            Spacer(modifier = Modifier.height(16.dp))
            val cardsScale = if (maxCapacity > 6) 0.9f else 1.0f
            CommunityCardsView(cards = gameState.communityCards, scale = cardsScale)
        }

        // 2. Players Seats
        val seatPositions = getSeatPositions(maxCapacity)

        gameState.players.forEach { player ->
            val index = player.seatIndex
            val pos = seatPositions.getOrElse(index) { 
                // Fallback for missing seat positions or unassigned seats
                if (maxCapacity == 2 && index == -1) Offset(0.5f, 0.85f)
                else if (index >= 0 && index < seatPositions.size) seatPositions[index]
                else Offset(0.5f, 0.5f) 
            }
            val seatScale = if (maxCapacity > 6) 0.78f else if (maxCapacity > 2) 0.9f else 1.0f
            val xOffset = tableWidth * pos.x - (65.dp * seatScale)
            val yOffset = tableHeight * pos.y - (30.dp * seatScale)
            
            val revealCards = !player.isBot || (gameState.street == Street.SHOWDOWN && player.status != PlayerStatus.FOLDED)
            val isWinner = gameState.winners.any { it.id == player.id }
            val winningHandName = if (gameState.street == Street.SHOWDOWN && isWinner) player.handResult?.handType?.name else null
            val isCurrentTurn = gameState.currentPlayerIndex == index
            val isDealer = player.seatIndex == gameState.dealerIndex

            PlayerSeat(
                player = player,
                revealCards = revealCards,
                isWinner = isWinner,
                isCurrentTurn = isCurrentTurn,
                isDealer = isDealer,
                winningHandName = winningHandName,
                scale = seatScale,
                onClick = { 
                    val capturedOffset = seatOffsets[index] ?: Offset.Zero
                    onPlayerClick(index, capturedOffset) 
                },
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .offset(x = xOffset, y = yOffset)
                    .onGloballyPositioned { coords ->
                        val centerLocal = Offset(coords.size.width / 2f, coords.size.height / 2f)
                        val centerInParent = coords.positionInParent() + centerLocal
                        seatOffsets[index] = centerInParent
                        onSeatPositioned(index, centerInParent)
                    }
            )
        }
        
        
        // 3. Props Animation Layer
        gameState.activeProps.forEach { propState ->
            key(propState.id) {
                PropAnimation(
                    state = propState,
                    onFinished = { onPropFinished(propState.id) }
                )
            }
        }

        // 4. Effects Layer
        gameState.activeEffects.forEach { effect ->
            key(effect.id) {
                val playerIdx = effect.amount
                val pos = seatPositions.getOrElse(playerIdx) { Offset(0.5f, 0.5f) }

                when (effect.type) {
                    GameEffectType.CHIP_BET -> {
                        ChipAnimation(
                            startX = tableWidth * pos.x,
                            startY = tableHeight * pos.y,
                            endX = tableWidth * 0.5f,
                            endY = tableHeight * 0.5f,
                            onFinished = { onEffectFinished(effect.id) }
                        )
                    }
                    GameEffectType.CHIP_WIN -> {
                        ChipAnimation(
                            startX = tableWidth * 0.5f,
                            startY = tableHeight * 0.5f,
                            endX = tableWidth * pos.x,
                            endY = tableHeight * pos.y,
                            onFinished = { onEffectFinished(effect.id) }
                        )
                    }
                    GameEffectType.STAR_CELEBRATION -> {
                        StarAnimation(
                            x = tableWidth * pos.x,
                            y = tableHeight * pos.y,
                            onFinished = { onEffectFinished(effect.id) }
                        )
                    }
                    GameEffectType.ALL_IN -> {
                        AllInAnimation(
                            modifier = Modifier
                                .align(Alignment.TopStart)
                                .offset(
                                    x = tableWidth * pos.x - 50.dp,
                                    y = tableHeight * pos.y - 120.dp
                                )
                                .size(100.dp),
                            onFinished = { onEffectFinished(effect.id) }
                        )
                    }
                }
            }
        }
    }
}

private fun getSeatPositions(count: Int): List<Offset> {
    return when (count) {
        2 -> listOf(
            Offset(0.5f, 0.85f), // NoName
            Offset(0.5f, 0.15f)  // Opponent
        )
        6 -> listOf(
            Offset(0.5f, 0.85f),  // NoName
            Offset(0.12f, 0.68f), // Bottom Left
            Offset(0.12f, 0.25f), // Top Left
            Offset(0.5f, 0.15f),  // Top Center
            Offset(0.88f, 0.25f), // Top Right
            Offset(0.88f, 0.68f)  // Bottom Right
        )
        else -> listOf(
            Offset(0.5f, 0.88f),  // NoName
            Offset(0.18f, 0.84f), // COM 1
            Offset(0.08f, 0.60f), // COM 2
            Offset(0.08f, 0.28f), // COM 3
            Offset(0.38f, 0.15f), // COM 4
            Offset(0.62f, 0.15f), // COM 5
            Offset(0.92f, 0.28f), // COM 6
            Offset(0.92f, 0.60f), // COM 7
            Offset(0.82f, 0.84f)  // COM 8
        )
    }
}
