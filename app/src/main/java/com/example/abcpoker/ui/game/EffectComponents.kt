package com.example.abcpoker.ui.game

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.abcpoker.R
import com.example.abcpoker.model.ThrownProp
import com.example.abcpoker.ui.theme.Gold
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.roundToInt

@Composable
fun AllInAnimation(modifier: Modifier = Modifier, onFinished: () -> Unit = {}) {
    val frames = listOf(
        R.drawable.allin_1, R.drawable.allin_2, R.drawable.allin_3,
        R.drawable.allin_4, R.drawable.allin_5, R.drawable.allin_6,
        R.drawable.allin_7, R.drawable.allin_8, R.drawable.allin_9,
        R.drawable.allin_91, R.drawable.allin_92, R.drawable.allin_93
    )
    var currentFrameIndex by remember { mutableIntStateOf(0) }

    LaunchedEffect(Unit) {
        frames.forEachIndexed { index, _ ->
            currentFrameIndex = index
            delay(80)
        }
        onFinished()
    }

    Image(
        painter = painterResource(id = frames[currentFrameIndex]),
        contentDescription = "All In Animation",
        modifier = modifier
    )
}

@Composable
fun ChipAnimation(
    startX: Dp,
    startY: Dp,
    endX: Dp,
    endY: Dp,
    durationMillis: Int = 500,
    onFinished: () -> Unit = {}
) {
    val progress = remember { Animatable(0f) }

    LaunchedEffect(Unit) {
        progress.animateTo(
            targetValue = 1f,
            animationSpec = tween(durationMillis, easing = FastOutSlowInEasing)
        )
        onFinished()
    }

    val currentX = startX + (endX - startX) * progress.value
    val currentY = startY + (endY - startY) * progress.value

    Box(
        modifier = Modifier
            .offset(x = currentX, y = currentY)
            .size(16.dp)
            .background(Gold, CircleShape)
            .border(1.dp, androidx.compose.ui.graphics.Color.White, CircleShape)
    )
}

@Composable
fun StarAnimation(
    x: Dp,
    y: Dp,
    onFinished: () -> Unit = {}
) {
    val scale = remember { Animatable(0f) }
    val alphaAnim = remember { Animatable(1f) }

    LaunchedEffect(Unit) {
        launch {
            scale.animateTo(1.5f, tween(600, easing = LinearOutSlowInEasing))
        }
        launch {
            delay(400)
            alphaAnim.animateTo(0f, tween(200))
        }
        delay(600)
        onFinished()
    }

    Image(
        painter = painterResource(id = R.drawable.eff_star),
        contentDescription = "Star Effect",
        modifier = Modifier
            .offset(x = x, y = y)
            .size(40.dp)
            .graphicsLayer {
                scaleX = scale.value
                scaleY = scale.value
                alpha = alphaAnim.value
            }
    )
}

@Composable
fun PropAnimation(
    state: ThrownProp,
    onFinished: () -> Unit
) {
    val infiniteTransition = rememberInfiniteTransition(label = "PropRotate")
    val rotation by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(1000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "Rotation"
    )

    val animProgress = remember { Animatable(0f) }
    
    LaunchedEffect(state) {
        animProgress.animateTo(
            targetValue = 1f,
            animationSpec = tween(durationMillis = 800, easing = FastOutSlowInEasing)
        )
        onFinished()
    }

    val currentX = state.startX + (state.endX - state.startX) * animProgress.value
    val currentY = state.startY + (state.endY - state.startY) * animProgress.value

    Box(
        modifier = Modifier
            .offset { IntOffset(currentX.roundToInt(), currentY.roundToInt()) }
            .size(40.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = state.propType.icon,
            fontSize = 32.sp,
            modifier = Modifier.graphicsLayer {
                rotationZ = rotation
            }
        )
    }
}
