package com.example.abcpoker.model

import androidx.compose.ui.geometry.Offset

data class ChatMessage(
    val id: String,
    val senderName: String,
    val message: String,
    val isEmoji: Boolean = false,
    val timestamp: Long = System.currentTimeMillis()
)

enum class PropType(val displayName: String, val icon: String) {
    TOMATO("Tomato", "🍅"),
    WINE("Wine", "🍷"),
    EGG("Egg", "🥚"),
    HEART("Heart", "❤️"),
    BEER("Beer", "🍺")
}

data class ThrownProp(
    val id: String,
    val propType: PropType,
    val startX: Float,
    val startY: Float,
    val endX: Float,
    val endY: Float,
    val startTime: Long = System.currentTimeMillis()
)
