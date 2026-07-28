package com.example.abcpoker.ui.game

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Backspace
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.tooling.preview.Preview
import com.example.abcpoker.R
import com.example.abcpoker.model.Action
import com.example.abcpoker.model.GameState
import com.example.abcpoker.ui.theme.Gold

@Composable
fun BettingPanel(
    gameState: GameState,
    playerId: String,
    onRaise: (Int) -> Unit,
    onCancel: () -> Unit
) {
    var betAmountText by remember { mutableStateOf("0") }
    val currentPlayer = gameState.players.find { it.id == playerId } ?: return
    val maxAmount = currentPlayer.balance + currentPlayer.currentBet
    val minRaise = gameState.currentMaxBet + gameState.minRaise
    val currentPot = gameState.pot
    val playerCurrentBet = currentPlayer.currentBet

    // Derived values
    val currentBetInt = betAmountText.toIntOrNull() ?: 0
    val isAmountLegal = gameState.canPerformAction(playerId, Action.RAISE(currentBetInt))
    
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .fillMaxHeight(0.8f) // Increased height for better keypad fit
            .clip(RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp)),
        color = Color.Black.copy(alpha = 0.95f),
        contentColor = Color.White
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Header: Amount Display
            Text(
                text = "$$betAmountText",
                style = MaterialTheme.typography.displayMedium,
                color = Gold,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(vertical = 16.dp)
            )

            // Keypad
            NumericKeypad(
                onDigitClick = { digit ->
                    if (betAmountText == "0" && digit != ".") {
                        betAmountText = digit
                    } else {
                        if (digit == "." && betAmountText.contains(".")) return@NumericKeypad
                        betAmountText += digit
                    }
                    // Clamp to max
                    val newVal = betAmountText.toDoubleOrNull() ?: 0.0
                    if (newVal > maxAmount) {
                        betAmountText = maxAmount.toString()
                    }
                },
                onBackspace = {
                    if (betAmountText.isNotEmpty()) {
                        betAmountText = betAmountText.dropLast(1)
                        if (betAmountText.isEmpty()) betAmountText = "0"
                    }
                },
                modifier = Modifier.weight(1f)
            )

            Spacer(modifier = Modifier.height(16.dp))

            // Pot Presets
            PotPresets(
                currentPot = currentPot,
                playerCurrentBet = playerCurrentBet,
                maxAmount = maxAmount,
                minRaise = minRaise,
                onPresetClick = { amount ->
                    betAmountText = amount.toString()
                }
            )

            Spacer(modifier = Modifier.height(16.dp))

            // Action Buttons
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Button(
                    onClick = onCancel,
                    modifier = Modifier
                        .weight(1f)
                        .height(56.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Color.DarkGray),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text(stringResource(R.string.betting_cancel), fontWeight = FontWeight.Bold)
                }

                Button(
                    onClick = {
                        if (isAmountLegal) {
                            onRaise(currentBetInt)
                        }
                    },
                    enabled = isAmountLegal,
                    modifier = Modifier
                        .weight(2f)
                        .height(56.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Gold, 
                        contentColor = Color.Black,
                        disabledContainerColor = Color.Gray,
                        disabledContentColor = Color.DarkGray
                    ),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    val isBet = gameState.currentMaxBet == 0
                    Text(
                        text = if (isBet) "${stringResource(R.string.betting_bet)} $$currentBetInt" 
                               else "${stringResource(R.string.betting_raise_to)} $$currentBetInt",
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 18.sp
                    )
                }
            }
            
            Spacer(modifier = Modifier.height(8.dp))
        }
    }
}

@Composable
fun NumericKeypad(
    onDigitClick: (String) -> Unit,
    onBackspace: () -> Unit,
    modifier: Modifier = Modifier
) {
    val keys = listOf("1", "2", "3", "4", "5", "6", "7", "8", "9", ".", "0", "DEL")
    
    LazyVerticalGrid(
        columns = GridCells.Fixed(3),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
        userScrollEnabled = false,
        modifier = modifier
    ) {
        items(keys) { key ->
            KeypadButton(
                text = key,
                icon = if (key == "DEL") Icons.AutoMirrored.Rounded.Backspace else null,
                onClick = {
                    if (key == "DEL") onBackspace() else onDigitClick(key)
                }
            )
        }
    }
}

@Composable
fun KeypadButton(
    text: String,
    icon: ImageVector? = null,
    onClick: () -> Unit
) {
    Surface(
        onClick = onClick,
        color = Color.White.copy(alpha = 0.1f),
        shape = RoundedCornerShape(12.dp),
        modifier = Modifier.height(60.dp)
    ) {
        Box(contentAlignment = Alignment.Center) {
            if (icon != null) {
                Icon(icon, contentDescription = null, tint = Gold)
            } else {
                Text(
                    text = text,
                    style = MaterialTheme.typography.titleLarge,
                    color = Color.White,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}


@Composable
fun PotPresets(
    currentPot: Int,
    playerCurrentBet: Int,
    maxAmount: Int,
    minRaise: Int,
    onPresetClick: (Int) -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        val presets = listOf(
            stringResource(R.string.betting_half_pot) to (currentPot / 2),
            stringResource(R.string.betting_two_thirds_pot) to (currentPot * 2 / 3),
            stringResource(R.string.betting_pot) to currentPot,
            stringResource(R.string.betting_all_in) to maxAmount
        )

        presets.forEach { (label, amount) ->
            // In Poker, pot-size bet usually means:
            // The amount needed to call + the size of the pot AFTER calling.
            // Example: Pot is 100, villain bets 50. Pot is 150.
            // NoName call 50. Pot is 200. NoName raise 200 on top of your 50 call. Total bet = 250.
            // But for simplicity here, let's just use the fraction of current pot + currentMaxBet.
            // Wait, the user asked for simple pot presets.
            
            val totalRaiseAmount = if (label == stringResource(R.string.betting_all_in)) {
                maxAmount
            } else {
                (amount + playerCurrentBet).coerceIn(minRaise, maxAmount)
            }
            
            Surface(
                onClick = { onPresetClick(totalRaiseAmount) },
                color = Color.White.copy(alpha = 0.1f),
                shape = RoundedCornerShape(8.dp),
                modifier = Modifier.weight(1f)
            ) {
                Text(
                    text = label,
                    modifier = Modifier.padding(vertical = 12.dp),
                    textAlign = TextAlign.Center,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = Gold
                )
            }
        }
    }
}
