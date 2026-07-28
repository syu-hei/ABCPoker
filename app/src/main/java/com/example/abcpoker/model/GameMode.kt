package com.example.abcpoker.model

enum class GameMode(val maxPlayers: Int) {
    HEADS_UP(2),
    SIX_MAX(6),
    FULL_RING(9)
}
