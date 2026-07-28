package com.example.abcpoker.ui.ranking

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.abcpoker.R
import androidx.compose.ui.res.stringResource

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RankingScreen(onBack: () -> Unit) {
    var selectedTab by remember { mutableIntStateOf(0) }
    val tabs = listOf(
        stringResource(R.string.ranking_wealth),
        stringResource(R.string.ranking_wins),
        stringResource(R.string.ranking_levels)
    )

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.ranking_title)) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        }
    ) { innerPadding ->
        Column(modifier = Modifier.padding(innerPadding)) {
            TabRow(selectedTabIndex = selectedTab) {
                tabs.forEachIndexed { index, title ->
                    Tab(
                        selected = selectedTab == index,
                        onClick = { selectedTab = index },
                        text = { Text(title) }
                    )
                }
            }

            RankingList(selectedTab)
        }
    }
}

@Composable
fun RankingList(tabIndex: Int) {
    val wealthLabel = stringResource(R.string.ranking_gold)
    val winsLabel = stringResource(R.string.ranking_wins)
    
    val mockData = remember(tabIndex) {
        List(20) { i ->
            RankingItemData(
                rank = i + 1,
                name = "Player ${100 - i}",
                value = when (tabIndex) {
                    0 -> "${(20 - i) * 10000} $wealthLabel"
                    1 -> "${200 - i * 5} $winsLabel"
                    else -> "Lv.${50 - i}"
                }
            )
        }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        items(mockData) { item ->
            RankingItem(item)
        }
    }
}

data class RankingItemData(val rank: Int, val name: String, val value: String)

@Composable
fun RankingItem(item: RankingItemData) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .height(70.dp),
        shape = RoundedCornerShape(12.dp),
        color = Color(0xFF2C2C2E),
        border = BorderStroke(1.dp, Color(0xFF3A3A3C))
    ) {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = item.rank.toString(),
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                color = Color.Yellow,
                modifier = Modifier.width(40.dp)
            )
            Column(modifier = Modifier.weight(1f)) {
                Text(text = item.name, fontSize = 16.sp, color = Color.White)
                Text(text = item.value, fontSize = 14.sp, color = Color.LightGray)
            }
        }
    }
}
