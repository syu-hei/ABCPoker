package com.example.abcpoker.ui.lobby

import androidx.compose.foundation.Image
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Logout
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.res.stringResource
import com.example.abcpoker.R
import com.example.abcpoker.model.GameMode
import com.example.abcpoker.ui.theme.ABCPokerTheme

@Composable
fun LobbyScreen(
    userName: String,
    onNavigateToGame: (GameMode, String) -> Unit,
    onNavigateToProfile: () -> Unit,
    onNavigateToSettings: () -> Unit,
    onNavigateToRanking: () -> Unit,
    onLogout: () -> Unit
) {
    Box(
        modifier = Modifier.fillMaxSize()
    ) {
        // Background Image
        Image(
            painter = painterResource(id = R.drawable.lobby_bg_real),
            contentDescription = null,
            modifier = Modifier.fillMaxSize(),
            contentScale = ContentScale.Crop
        )

        // Logout Button
        LogoutButton(
            modifier = Modifier
                .align(Alignment.TopStart)
                .statusBarsPadding()
                .padding(16.dp),
            onClick = onLogout
        )

        // Entry Buttons - Centered
        EntryButtonsPanel(
            modifier = Modifier.align(Alignment.Center),
            onNormalClick = { onNavigateToGame(GameMode.HEADS_UP, userName) },
            onHundredClick = { onNavigateToGame(GameMode.SIX_MAX, userName) },
            onTournamentClick = { onNavigateToGame(GameMode.FULL_RING, userName) }
        )

        // Bottom Navigation Bar
        LobbyBottomBar(
            modifier = Modifier.align(Alignment.BottomCenter),
            onRankingClick = onNavigateToRanking,
            onSettingsClick = onNavigateToSettings
        )
    }
}

@Composable
fun LogoutButton(
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Surface(
        modifier = modifier.size(48.dp),
        color = Color.Black.copy(alpha = 0.5f),
        shape = RoundedCornerShape(12.dp),
        onClick = onClick
    ) {
        Box(contentAlignment = Alignment.Center) {
            Icon(
                imageVector = Icons.AutoMirrored.Rounded.Logout,
                contentDescription = "Logout",
                tint = Color.White,
                modifier = Modifier.size(24.dp)
            )
        }
    }
}

@Composable
fun EntryButtonsPanel(
    modifier: Modifier = Modifier,
    onNormalClick: () -> Unit,
    onHundredClick: () -> Unit,
    onTournamentClick: () -> Unit
) {
    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(20.dp)
    ) {
        EntryButton(
            text = stringResource(R.string.lobby_mode_normal),
            bgColor = Color(0xFF004000),
            borderColor = Color.White,
            onClick = onNormalClick
        )
        EntryButton(
            text = stringResource(R.string.lobby_mode_hundred),
            bgColor = Color(0xFF000080),
            borderColor = Color.White,
            onClick = onHundredClick
        )
        EntryButton(
            text = stringResource(R.string.lobby_mode_tournament),
            bgColor = Color(0xFF800000),
            borderColor = Color(0xFFFFD700),
            onClick = onTournamentClick
        )
    }
}

@Composable
fun EntryButton(
    text: String,
    bgColor: Color,
    borderColor: Color,
    onClick: () -> Unit
) {
    Surface(
        modifier = Modifier
            .size(width = 200.dp, height = 90.dp)
            .clickable(onClick = onClick)
            .border(2.dp, borderColor, RoundedCornerShape(12.dp)),
        color = bgColor,
        shape = RoundedCornerShape(12.dp)
    ) {
        Box(contentAlignment = Alignment.Center) {
            Text(
                text = text,
                modifier = Modifier
                    .padding(bottom = 4.dp),
                color = Color.White,
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.ExtraBold
            )
        }
    }
}

@Composable
fun LobbyBottomBar(
    modifier: Modifier = Modifier,
    onRankingClick: () -> Unit = {},
    onSettingsClick: () -> Unit = {}
) {
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .windowInsetsPadding(WindowInsets.navigationBars),
        color = Color(0xFF1A1A1A).copy(alpha = 0.95f),
        tonalElevation = 8.dp
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 12.dp, horizontal = 24.dp),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            LobbyNavItem(icon = Icons.Rounded.List, label = stringResource(R.string.lobby_ranking), onClick = onRankingClick)
            Spacer(modifier = Modifier.width(48.dp))
            LobbyNavItem(icon = Icons.Rounded.Settings, label = stringResource(R.string.settings_title), onClick = onSettingsClick)
        }
    }
}

@Composable
fun LobbyNavItem(icon: ImageVector, label: String, onClick: () -> Unit = {}) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier.clickable(onClick = onClick)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = label,
            tint = Color.White,
            modifier = Modifier.size(28.dp)
        )
        Text(
            text = label,
            color = Color.White,
            style = MaterialTheme.typography.labelMedium,
            modifier = Modifier.padding(top = 4.dp)
        )
    }
}

@Preview(showBackground = true, device = "spec:width=1280dp,height=800dp,orientation=landscape")
@Composable
fun LobbyScreenPreview() {
    ABCPokerTheme {
        LobbyScreen("NoName", { _, _ -> }, {}, {}, {}, {})
    }
}

@Preview(showBackground = true, device = "spec:width=411dp,height=891dp")
@Composable
fun LobbyScreenMobilePreview() {
    ABCPokerTheme {
        LobbyScreen("NoName", { _, _ -> }, {}, {}, {}, {})
    }
}
