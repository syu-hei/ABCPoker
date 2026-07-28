package com.example.abcpoker.ui.game

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Send
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.res.stringResource
import com.example.abcpoker.R
import com.example.abcpoker.model.ChatMessage
import com.example.abcpoker.model.ThrownProp
import com.example.abcpoker.model.PropType
import com.example.abcpoker.ui.theme.Gold
import com.example.abcpoker.ui.theme.Tan
import kotlin.math.roundToInt

@Composable
fun ChatOverlay(
    messages: List<ChatMessage>,
    onSendMessage: (String) -> Unit,
    onClose: () -> Unit
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth(0.8f)
            .fillMaxHeight(0.5f)
            .padding(16.dp),
        color = Color.Black.copy(alpha = 0.8f),
        shape = RoundedCornerShape(16.dp),
        border = androidx.compose.foundation.BorderStroke(1.dp, Gold)
    ) {
        Column(modifier = Modifier.padding(8.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(stringResource(R.string.game_table_chat), color = Gold, fontWeight = FontWeight.Bold)
                IconButton(onClick = onClose) {
                    Text("✕", color = Gold)
                }
            }
            
            LazyColumn(
                modifier = Modifier.weight(1f),
                reverseLayout = true
            ) {
                items(messages.reversed()) { msg ->
                    ChatBubble(msg)
                }
            }
            
            Row(
                modifier = Modifier.padding(top = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                var text by remember { mutableStateOf("") }
                TextField(
                    value = text,
                    onValueChange = { text = it },
                    modifier = Modifier.weight(1f),
                    colors = TextFieldDefaults.colors(
                        focusedContainerColor = Color.DarkGray,
                        unfocusedContainerColor = Color.DarkGray,
                        focusedTextColor = Color.White,
                        unfocusedTextColor = Color.White
                    ),
                    placeholder = { Text(stringResource(R.string.game_say_something), color = Color.Gray) }
                )
                IconButton(onClick = {
                    if (text.isNotBlank()) {
                        onSendMessage(text)
                        text = ""
                    }
                }) {
                    Icon(Icons.Default.Send, contentDescription = "Send", tint = Gold)
                }
            }
            
            // Emoji Quick Select
            Row(
                modifier = Modifier.fillMaxWidth().padding(top = 4.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                listOf("😎", "😂", "😡", "🤔", "🍀", "🔥").forEach { emoji ->
                    Text(
                        text = emoji,
                        modifier = Modifier
                            .clickable { onSendMessage(emoji) }
                            .padding(4.dp),
                        fontSize = 20.sp
                    )
                }
            }
        }
    }
}

@Composable
fun ChatBubble(msg: ChatMessage) {
    Column(modifier = Modifier.padding(vertical = 4.dp)) {
        Text(
            text = if (msg.senderName == "NoName") stringResource(R.string.common_you) else msg.senderName,
            color = Tan,
            fontSize = 10.sp,
            fontWeight = FontWeight.Bold
        )
        Surface(
            color = if (msg.senderName == "NoName") Gold.copy(alpha = 0.2f) else Color.Gray.copy(alpha = 0.2f),
            shape = RoundedCornerShape(8.dp)
        ) {
            Text(
                text = msg.message,
                color = Color.White,
                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                fontSize = 14.sp
            )
        }
    }
}

@Composable
fun PropSelectionDialog(
    targetOffset: Offset,
    onPropSelected: (PropType, Offset) -> Unit,
    onDismiss: () -> Unit
) {
    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = RoundedCornerShape(16.dp),
            color = Color.Black.copy(alpha = 0.9f),
            border = androidx.compose.foundation.BorderStroke(2.dp, Gold)
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(stringResource(R.string.game_throw_prop), color = Gold, fontWeight = FontWeight.Bold, fontSize = 18.sp)
                Spacer(modifier = Modifier.height(16.dp))
                Row(
                    horizontalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    PropType.values().forEach { prop ->
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier.clickable { 
                                onPropSelected(prop, targetOffset)
                                onDismiss()
                            }
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(50.dp)
                                    .background(Color.DarkGray, CircleShape),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(prop.icon, fontSize = 30.sp)
                            }
                            Text(prop.displayName, color = Tan, fontSize = 10.sp)
                        }
                    }
                }
            }
        }
    }
}
