package com.example.abcpoker.ui.components

import androidx.compose.animation.core.*
import androidx.compose.foundation.Image
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource

/**
 * A composable that displays an animated character with an idle animation.
 * The character subtly breathes (scaleY) and floats (translationY).
 *
 * @param drawableId The resource ID of the character image.
 * @param modifier The modifier to be applied to the character.
 * @param contentDescription The description of the character for accessibility.
 */
@Composable
fun AnimatedCharacter(
    drawableId: Int,
    modifier: Modifier = Modifier,
    contentDescription: String? = "Character"
) {
    val infiniteTransition = rememberInfiniteTransition(label = "CharacterIdleTransition")

    // Animate scaleY between 1.0f and 1.015f for a subtler 2D manga effect
    val scaleY by infiniteTransition.animateFloat(
        initialValue = 1.0f,
        targetValue = 1.015f,
        animationSpec = infiniteRepeatable(
            animation = tween(4000, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "CharacterScaleY"
    )

    // Animate translationY between 0f and 4f for a subtler floating effect
    val translationY by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 4f,
        animationSpec = infiniteRepeatable(
            animation = tween(4000, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "CharacterTranslationY"
    )

    Image(
        painter = painterResource(id = drawableId),
        contentDescription = contentDescription,
        modifier = modifier.graphicsLayer {
            this.scaleY = scaleY
            this.translationY = translationY
            // We can also set the transform origin to the bottom center so it looks like it's breathing from the ground
            transformOrigin = androidx.compose.ui.graphics.TransformOrigin(0.5f, 1f)
        },
        contentScale = ContentScale.Fit
    )
}
