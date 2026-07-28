package com.example.abcpoker.ui.game

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.ColorMatrix
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.abcpoker.R
import com.example.abcpoker.model.Player
import com.example.abcpoker.model.PlayerStatus
import com.example.abcpoker.ui.theme.Gold
import com.example.abcpoker.ui.theme.Tan

@Composable
fun PlayerSeat(
    player: Player,
    revealCards: Boolean,
    isWinner: Boolean = false,
    isCurrentTurn: Boolean = false,
    isDealer: Boolean = false,
    winningHandName: String? = null,
    showSeatImage: Boolean = true,
    scale: Float = 1f,
    onClick: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    val infiniteTransition = rememberInfiniteTransition(label = "pulsing")
    val pulsingAlpha by infiniteTransition.animateFloat(
        initialValue = 0.3f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(1000, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulsingAlpha"
    )
    
    val isFolded = player.status == PlayerStatus.FOLDED

    Box(
        modifier = modifier
            .width((130 * scale).dp)
            .scale(scale)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Player Info Card using player_frame.png
            Box(
                modifier = Modifier
                    .width((120 * scale).dp)
                    .height((60 * scale).dp)
                    .graphicsLayer {
                        scaleX = if (isCurrentTurn) 1.05f else 1f
                        scaleY = if (isCurrentTurn) 1.05f else 1f
                    },
                contentAlignment = Alignment.Center
            ) {
                Image(
                    painter = painterResource(id = R.drawable.player_frame),
                    contentDescription = null,
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.FillBounds,
                    colorFilter = if (isFolded) ColorFilter.colorMatrix(ColorMatrix().apply { setToSaturation(0f) }) else null,
                    alpha = if (isFolded) 0.5f else 1f
                )
                
                // Pulsing white border for current turn
                if (isCurrentTurn) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .border(2.dp, Color.White.copy(alpha = pulsingAlpha), RoundedCornerShape(4.dp))
                    )
                }
                
                // Golden border for winner
                if (isWinner) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .border(3.dp, Color(0xFFFFD700), RoundedCornerShape(4.dp))
                    )
                }

                // Dealer Button
                if (isDealer) {
                    DealerButton(
                        modifier = Modifier
                            .align(Alignment.TopStart)
                            .offset(x = (-8).dp, y = (-8).dp)
                    )
                }

                // CPU Badge
                if (player.isBot) {
                    Box(
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .padding(4.dp)
                            .background(Color(0xFF1976D2), RoundedCornerShape(2.dp))
                            .padding(horizontal = 4.dp, vertical = 1.dp)
                    ) {
                        Text(
                            text = "CPU",
                            color = Color.White,
                            fontSize = 8.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }

                Column(
                    modifier = Modifier.padding(horizontal = (8 * scale).dp, vertical = (4 * scale).dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Text(
                        text = player.name,
                        color = Color.White,
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp,
                        maxLines = 1
                    )
                    Text(
                        text = "$${player.balance}",
                        color = Gold,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Medium
                    )
                    
                    if (winningHandName != null) {
                        Box(
                            modifier = Modifier
                                .padding(top = 2.dp)
                                .background(Color.Yellow, RoundedCornerShape(2.dp))
                                .padding(horizontal = 4.dp, vertical = 1.dp)
                        ) {
                            Text(
                                text = winningHandName,
                                color = Color.Black,
                                fontSize = 9.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
                
                // FOLDED Badge
                if (isFolded) {
                    Box(
                        modifier = Modifier
                            .background(Color.Red, RoundedCornerShape(4.dp))
                            .padding(horizontal = 6.dp, vertical = 2.dp)
                    ) {
                        Text(
                            text = "FOLDED",
                            color = Color.White,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
            
            // Cards with dealing animation
            Row(
                modifier = Modifier.padding(top = (4 * scale).dp),
                horizontalArrangement = Arrangement.spacedBy((-15 * scale).dp)
            ) {
                player.holeCards.forEachIndexed { index, card ->
                    AnimatedCard(card = if (revealCards) card else null, delay = index * 100, isDimmed = isFolded)
                }
                if (player.holeCards.isEmpty() && player.status != PlayerStatus.OUT) {
                    repeat(2) { index ->
                        AnimatedCard(card = null, delay = index * 100, isDimmed = isFolded)
                    }
                }
            }
            
            // Current Bet
            if (player.currentBet > 0) {
                AnimatedVisibility(
                    visible = true,
                    enter = scaleIn() + fadeIn(),
                    exit = scaleOut() + fadeOut()
                ) {
                    ChipView(amount = player.currentBet)
                }
            }
        }
    }
}

@Composable
fun ChipView(amount: Int) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .padding(top = 4.dp)
            .background(Color.Black.copy(alpha = 0.6f), RoundedCornerShape(10.dp))
            .padding(horizontal = 6.dp, vertical = 2.dp)
    ) {
        Box(
            modifier = Modifier
                .size(12.dp)
                .background(Gold, CircleShape)
                .border(1.dp, Color.White, CircleShape)
        )
        Spacer(modifier = Modifier.width(4.dp))
        Text(text = "$amount", color = Color.White, fontSize = 10.sp, fontWeight = FontWeight.Bold)
    }
}

@Composable
fun DealerButton(size: Dp = 24.dp, modifier: Modifier = Modifier) {
    Image(
        painter = painterResource(id = R.drawable.dealer_button_real),
        contentDescription = "Dealer Button",
        modifier = modifier.size(size)
    )
}
