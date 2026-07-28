package com.example.abcpoker.ui.game

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.ColorMatrix
import com.example.abcpoker.model.GameState
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.res.stringResource
import com.example.abcpoker.R
import com.example.abcpoker.model.Action
import com.example.abcpoker.ui.theme.Brown900
import com.example.abcpoker.ui.theme.Gold

@Composable
fun ActionPanel(
    onAction: (Action) -> Unit,
    gameState: GameState,
    playerId: String
) {
    var isBettingMode by remember { mutableStateOf(false) }
    val currentPlayer = gameState.players.find { it.id == playerId } ?: return
    
    val canCheck = gameState.canPerformAction(playerId, Action.CHECK)
    val canCall = gameState.canPerformAction(playerId, Action.CALL)
    val canFold = gameState.canPerformAction(playerId, Action.FOLD)
    
    // Check if any raise is possible (at least min raise or all-in)
    val minRaiseAmount = gameState.currentMaxBet + gameState.minRaise
    val allInAmount = currentPlayer.balance + currentPlayer.currentBet
    val canRaise = gameState.canPerformAction(playerId, Action.RAISE(minRaiseAmount)) || 
                   gameState.canPerformAction(playerId, Action.RAISE(allInAmount))

    if (isBettingMode) {
        BettingPanel(
            gameState = gameState,
            playerId = playerId,
            onRaise = { amount ->
                onAction(Action.RAISE(amount))
                isBettingMode = false
            },
            onCancel = { isBettingMode = false }
        )
    } else {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = 16.dp, vertical = 8.dp)
                .height(IntrinsicSize.Min),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.Bottom
        ) {
            // Fold - Using red variant of btn_green_base
            GameButton(
                text = stringResource(R.string.game_fold),
                onClick = { onAction(Action.FOLD) },
                backgroundImageRes = R.drawable.btn_green_base,
                colorFilter = ColorFilter.tint(Color(0xFFB71C1C).copy(alpha = 0.8f)),
                enabled = canFold,
                modifier = Modifier.weight(1f)
            )
            
            // Check/Call - Using btn_green_base
            val callAmount = gameState.currentMaxBet - currentPlayer.currentBet
            GameButton(
                text = if (canCheck) stringResource(R.string.game_check) else "${stringResource(R.string.game_call)}\n$${callAmount}",
                onClick = { onAction(if (canCheck) Action.CHECK else Action.CALL) },
                backgroundImageRes = R.drawable.btn_green_base,
                enabled = canCheck || canCall,
                modifier = Modifier.weight(1.2f)
            )
            
            // Raise/Bet - Using btn_yellow_base
            val isBet = gameState.currentMaxBet == 0
            GameButton(
                text = stringResource(if (isBet) R.string.game_bet else R.string.game_raise),
                onClick = { isBettingMode = true }, 
                backgroundImageRes = R.drawable.btn_yellow_base,
                textColor = Brown900,
                enabled = canRaise,
                modifier = Modifier.weight(1.5f)
            )
        }
    }
}

@Composable
fun GameButton(
    text: String,
    onClick: () -> Unit,
    backgroundImageRes: Int,
    modifier: Modifier = Modifier,
    colorFilter: ColorFilter? = null,
    textColor: Color = Color.White,
    enabled: Boolean = true
) {
    val grayscaleFilter = remember {
        ColorFilter.colorMatrix(ColorMatrix().apply { setToSaturation(0f) })
    }

    Box(
        modifier = modifier
            .height(60.dp)
            .alpha(if (enabled) 1f else 0.5f)
            .clickable(enabled = enabled, onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Image(
            painter = painterResource(id = backgroundImageRes),
            contentDescription = null,
            modifier = Modifier.fillMaxSize(),
            contentScale = ContentScale.FillBounds,
            colorFilter = if (enabled) colorFilter else grayscaleFilter
        )
        Text(
            text = text,
            style = MaterialTheme.typography.titleMedium.copy(
                fontWeight = FontWeight.ExtraBold,
                letterSpacing = 1.sp
            ),
            color = textColor,
            textAlign = TextAlign.Center,
            lineHeight = 18.sp
        )
    }
}
