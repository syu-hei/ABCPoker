package com.example.abcpoker.model

import androidx.compose.ui.geometry.Offset

enum class GameEffectType {
    CHIP_BET,
    CHIP_WIN,
    STAR_CELEBRATION,
    ALL_IN
}

data class GameEffect(
    val id: String,
    val type: GameEffectType,
    val fromPos: Offset = Offset.Zero,
    val toPos: Offset = Offset.Zero,
    val amount: Int = 0
)
