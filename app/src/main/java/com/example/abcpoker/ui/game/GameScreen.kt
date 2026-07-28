package com.example.abcpoker.ui.game

import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.res.stringResource
import com.example.abcpoker.model.*
import com.example.abcpoker.ui.theme.*
import com.example.abcpoker.R

@Composable
fun GameScreen(
    viewModel: GameViewModel,
    onBack: () -> Unit,
    onNavigateToRanking: () -> Unit
) {
    val state by viewModel.gameState.collectAsState()
    val context = LocalContext.current
    
    var showChat by remember { mutableStateOf(false) }
    var showPropsMenu by remember { mutableStateOf(false) }
    var selectedPlayerPos by remember { mutableStateOf(Offset.Zero) }

    LaunchedEffect(viewModel.events) {
        viewModel.events.collect { event ->
            when (event) {
                GameEvent.NavigateBack -> onBack()
                is GameEvent.ShowMessage -> {
                    Toast.makeText(context, event.message, Toast.LENGTH_LONG).show()
                }
            }
        }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        GameScreenContent(
            state = state,
            maxCapacity = viewModel.gameMode.maxPlayers,
            onAction = { action -> viewModel.handleAction(action) },
            onBack = onBack,
            onPlayerClick = { index, pos ->
                selectedPlayerPos = pos
                showPropsMenu = true
            },
            onPropFinished = { viewModel.removeProp(it) },
            onEffectFinished = { viewModel.removeEffect(it) },
            onToggleChat = { showChat = !showChat },
            onRankingClick = onNavigateToRanking,
            onSeatPositioned = { index, offset -> viewModel.updateSeatOffset(index, offset) }
        )

        if (showChat) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                ChatOverlay(
                    messages = state.chatMessages,
                    onSendMessage = { viewModel.sendChat(it) },
                    onClose = { showChat = false }
                )
            }
        }

        if (showPropsMenu) {
            PropSelectionDialog(
                targetOffset = selectedPlayerPos,
                onPropSelected = { prop, offset ->
                    viewModel.onThrowProp(prop, offset)
                },
                onDismiss = { showPropsMenu = false }
            )
        }
    }
}

@Composable
fun GameScreenContent(
    state: GameState,
    maxCapacity: Int,
    onAction: (Action) -> Unit,
    onBack: () -> Unit,
    onPlayerClick: (Int, Offset) -> Unit,
    onPropFinished: (String) -> Unit,
    onEffectFinished: (String) -> Unit,
    onToggleChat: () -> Unit,
    onRankingClick: () -> Unit,
    onSeatPositioned: (Int, Offset) -> Unit
) {
    Scaffold(
        modifier = Modifier.fillMaxSize(),
        containerColor = BackgroundDark
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            // 1. The Poker Table
            PokerTable(
                gameState = state,
                maxCapacity = maxCapacity,
                onPlayerClick = onPlayerClick,
                onPropFinished = onPropFinished,
                onEffectFinished = onEffectFinished,
                onSeatPositioned = onSeatPositioned
            )

            // 2. Action Buttons (Bottom)
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .align(Alignment.BottomCenter)
                    .background(
                        Brush.verticalGradient(
                            listOf(Color.Transparent, Color.Black.copy(alpha = 0.8f))
                        )
                    )
                    .padding(16.dp)
            ) {
                if (state.currentPlayer?.isBot == false && state.street != Street.SHOWDOWN) {
                    ActionPanel(
                        onAction = onAction,
                        gameState = state,
                        playerId = state.currentPlayer?.id ?: ""
                    )
                } else if (state.street != Street.SHOWDOWN) {
                    // COM's turn - maybe show a "Thinking..." indicator or just wait
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(100.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "${state.currentPlayer?.name} is thinking...",
                            color = Color.White.copy(alpha = 0.7f),
                            style = MaterialTheme.typography.bodyLarge
                        )
                    }
                }
            }

            // 3. Top Bar / Info
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    IconButton(
                        onClick = onBack,
                        modifier = Modifier.background(Color.Black.copy(alpha = 0.5f), CircleShape)
                    ) {
                        Text("←", color = Gold, fontWeight = FontWeight.Bold)
                    }
                    
                    IconButton(
                        onClick = onToggleChat,
                        modifier = Modifier.background(Color.Black.copy(alpha = 0.5f), CircleShape)
                    ) {
                        Text("💬", color = Gold)
                    }

                    IconButton(
                        onClick = onRankingClick,
                        modifier = Modifier.background(Color.Black.copy(alpha = 0.5f), CircleShape)
                    ) {
                        Text("🏆", color = Gold)
                    }
                }
                
                Surface(
                    color = Color.Black.copy(alpha = 0.5f),
                    shape = RoundedCornerShape(20.dp),
                    border = BorderStroke(1.dp, Gold)
                ) {
                    val streetName = when (state.street) {
                        Street.PRE_FLOP -> stringResource(R.string.game_street_preflop)
                        Street.FLOP -> stringResource(R.string.game_street_flop)
                        Street.TURN -> stringResource(R.string.game_street_turn)
                        Street.RIVER -> stringResource(R.string.game_street_river)
                        Street.SHOWDOWN -> stringResource(R.string.game_street_showdown)
                    }
                    Text(
                        text = streetName,
                        color = Gold,
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp),
                        style = MaterialTheme.typography.labelLarge
                    )
                }
            }
        }
    }
}
