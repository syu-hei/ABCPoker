package com.example.abcpoker.navigation

import com.example.abcpoker.model.GameMode
import kotlinx.serialization.Serializable
import androidx.navigation3.runtime.NavKey as BaseNavKey

@Serializable
sealed interface NavKey : BaseNavKey

@Serializable
data object Login : NavKey

@Serializable
data class Lobby(val userName: String = "NoName") : NavKey

@Serializable
data class Game(val mode: GameMode, val userName: String = "NoName") : NavKey

@Serializable
data object Profile : NavKey

@Serializable
data object Settings : NavKey

@Serializable
data object Ranking : NavKey
