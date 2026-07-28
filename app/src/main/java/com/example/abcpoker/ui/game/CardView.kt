package com.example.abcpoker.ui.game

import androidx.compose.animation.*
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.abcpoker.R
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.ColorMatrix
import androidx.compose.ui.graphics.graphicsLayer
import com.example.abcpoker.model.Card
import com.example.abcpoker.model.Suit
import com.example.abcpoker.ui.theme.OldLace

@Composable
fun PlayingCard(card: Card, modifier: Modifier = Modifier, isDimmed: Boolean = false) {
    val suitColor = when (card.suit) {
        Suit.HEARTS, Suit.DIAMONDS -> Color(0xFFB71C1C)
        else -> Color.Black
    }
    
    Surface(
        modifier = modifier
            .size(width = 45.dp, height = 65.dp)
            .graphicsLayer {
                alpha = if (isDimmed) 0.5f else 1f
            },
        shape = RoundedCornerShape(4.dp),
        color = OldLace,
        shadowElevation = 4.dp,
        border = BorderStroke(1.dp, Color.Gray)
    ) {
        Box(modifier = Modifier.padding(4.dp)) {
            Text(
                text = card.rank.displayName,
                color = suitColor,
                fontWeight = FontWeight.ExtraBold,
                fontSize = 14.sp,
                modifier = Modifier.align(Alignment.TopStart)
            )
            Text(
                text = card.suit.symbol.toString(),
                color = suitColor,
                fontSize = 20.sp,
                modifier = Modifier.align(Alignment.Center)
            )
        }
    }
}

@Composable
fun CardBack(modifier: Modifier = Modifier, isDimmed: Boolean = false) {
    Image(
        painter = painterResource(id = R.drawable.card_back_real),
        contentDescription = "Card Back",
        modifier = modifier
            .size(width = 45.dp, height = 65.dp)
            .clip(RoundedCornerShape(4.dp))
            .border(0.5.dp, Color.Black.copy(alpha = 0.2f), RoundedCornerShape(4.dp)),
        alpha = if (isDimmed) 0.5f else 1f,
        colorFilter = if (isDimmed) ColorFilter.colorMatrix(ColorMatrix().apply { setToSaturation(0f) }) else null
    )
}

@Composable
fun AnimatedCard(card: Card?, delay: Int, isDimmed: Boolean = false) {
    var visible by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) {
        kotlinx.coroutines.delay(delay.toLong())
        visible = true
    }
    
    AnimatedVisibility(
        visible = visible,
        enter = slideInVertically { -it } + fadeIn(),
        label = "CardDeal"
    ) {
        AnimatedContent(
            targetState = card,
            transitionSpec = {
                fadeIn(animationSpec = tween(300)) togetherWith fadeOut(animationSpec = tween(300))
            },
            label = "CardReveal"
        ) { targetCard ->
            if (targetCard != null) {
                PlayingCard(card = targetCard, isDimmed = isDimmed)
            } else {
                CardBack(isDimmed = isDimmed)
            }
        }
    }
}

@Composable
fun CommunityCardsView(cards: List<Card>, scale: Float = 1f) {
    Row(
        modifier = Modifier.scale(scale),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        cards.forEachIndexed { index, card ->
            var visible by remember(card) { mutableStateOf(false) }
            LaunchedEffect(card) {
                kotlinx.coroutines.delay(index * 150L)
                visible = true
            }
            AnimatedVisibility(visible = visible, enter = fadeIn() + expandHorizontally()) {
                PlayingCard(card = card, modifier = Modifier.size(width = 50.dp, height = 75.dp))
            }
        }
        // Placeholders
        repeat(5 - cards.size) {
            Surface(
                modifier = Modifier
                    .size(width = 50.dp, height = 75.dp),
                shape = RoundedCornerShape(4.dp),
                color = Color.Black.copy(alpha = 0.2f),
                border = BorderStroke(1.dp, Color.White.copy(alpha = 0.3f))
            ) {}
        }
    }
}
