package com.example.abcpoker

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.navigation3.rememberViewModelStoreNavEntryDecorator
import androidx.navigation3.runtime.NavEntry
import androidx.navigation3.ui.NavDisplay
import androidx.navigation3.runtime.rememberNavBackStack
import com.example.abcpoker.navigation.Game
import com.example.abcpoker.navigation.Lobby
import com.example.abcpoker.navigation.Login
import com.example.abcpoker.navigation.NavKey
import com.example.abcpoker.navigation.Profile
import com.example.abcpoker.navigation.Settings
import com.example.abcpoker.navigation.Ranking
import com.example.abcpoker.ui.lobby.LobbyScreen
import com.example.abcpoker.ui.login.LoginScreen
import com.example.abcpoker.ui.game.GameScreen
import com.example.abcpoker.ui.game.GameViewModel
import com.example.abcpoker.ui.ranking.RankingScreen
import com.example.abcpoker.ui.settings.SettingsScreen
import com.example.abcpoker.ui.theme.ABCPokerTheme

class MainActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            ABCPokerTheme {
                MainApp()
            }
        }
    }
}

@Composable
fun MainApp() {
    val backStack = rememberNavBackStack(Login)

    NavDisplay(
        backStack = backStack,
        entryDecorators = listOf(rememberViewModelStoreNavEntryDecorator())
    ) { key ->
        NavEntry(key) {
            when (key) {
                is Login -> LoginScreen(
                    onLoginSuccess = { name -> backStack.add(Lobby(name)) }
                )
                is Lobby -> LobbyScreen(
                    userName = key.userName,
                    onNavigateToGame = { gameMode, name -> backStack.add(Game(gameMode, name)) },
                    onNavigateToProfile = { backStack.add(Profile) },
                    onNavigateToSettings = { backStack.add(Settings) },
                    onNavigateToRanking = { backStack.add(Ranking) },
                    onLogout = {
                        if (backStack.size > 1) backStack.removeAt(backStack.size - 1)
                    }
                )
                is Game -> {
                    val viewModel: GameViewModel = viewModel(
                        factory = object : ViewModelProvider.Factory {
                            @Suppress("UNCHECKED_CAST")
                            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                                return GameViewModel(
                                    gameMode = key.mode,
                                    userName = key.userName
                                ) as T
                            }
                        }
                    )
                    GameScreen(viewModel,
                        onBack = {
                            if (backStack.isNotEmpty()) backStack.removeAt(backStack.size - 1)
                        },
                        onNavigateToRanking = { backStack.add(Ranking) }
                    )
                }
                is Ranking -> RankingScreen {
                    if (backStack.isNotEmpty()) backStack.removeAt(backStack.size - 1)
                }
                is Profile -> TextScreen("Profile Screen") { 
                    if (backStack.isNotEmpty()) backStack.removeAt(backStack.size - 1) 
                }
                is Settings -> SettingsScreen { 
                    if (backStack.isNotEmpty()) backStack.removeAt(backStack.size - 1) 
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TextScreen(text: String, onBack: () -> Unit) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(text) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back"
                        )
                    }
                }
            )
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentAlignment = Alignment.Center
        ) {
            Text(text)
        }
    }
}
