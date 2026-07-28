package com.example.abcpoker.ui.login

import androidx.appcompat.app.AppCompatDelegate
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.res.stringResource
import androidx.core.os.LocaleListCompat
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.text.input.PasswordVisualTransformation
import com.example.abcpoker.R
import com.example.abcpoker.ui.theme.ABCPokerTheme

@Composable
fun LoginScreen(
    onLoginSuccess: (String) -> Unit
) {
    var showRegisterDialog by rememberSaveable { mutableStateOf(false) }
    var showLoginDialog by rememberSaveable { mutableStateOf(false) }

    Box(
        modifier = Modifier
            .fillMaxSize()
    ) {
        Image(
            painter = painterResource(id = R.drawable.login_bg_new),
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize()
        )

        // Language Selector
        LanguageSelector(
            modifier = Modifier.align(Alignment.TopEnd)
        )

        // ABCPoker Header
        Text(
            text = "ABCPoker",
            style = TextStyle(
                fontSize = 48.sp,
                fontWeight = FontWeight.Bold,
                brush = Brush.linearGradient(
                    colors = listOf(Color(0xFFFFD700), Color(0xFFB8860B))
                ),
                shadow = Shadow(
                    color = Color.Black.copy(alpha = 0.5f),
                    offset = Offset(4f, 4f),
                    blurRadius = 8f
                )
            ),
            modifier = Modifier
                .align(Alignment.TopCenter)
                .padding(top = 80.dp)
        )

        Column(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(horizontal = 24.dp, vertical = 40.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Login buttons
            Row(
                modifier = Modifier
                    .fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Guest Login Button
                LoginButton(
                    text = stringResource(R.string.login_guest),
                    gradient = Brush.verticalGradient(
                        colors = listOf(Color(0xFF808080), Color(0xFFC0C0C0))
                    ),
                    modifier = Modifier.weight(1f),
                    onClick = { onLoginSuccess("NoName") }
                )

                // Register Button
                LoginButton(
                    text = stringResource(R.string.login_register),
                    gradient = Brush.verticalGradient(
                        colors = listOf(Color(0xFF06AD56), Color(0xFF07C160))
                    ),
                    modifier = Modifier.weight(1f),
                    onClick = { showRegisterDialog = true }
                )

                // Sign-in Button
                LoginButton(
                    text = stringResource(R.string.login_signin),
                    gradient = Brush.verticalGradient(
                        colors = listOf(Color(0xFFFF8C00), Color(0xFFFFD700))
                    ),
                    modifier = Modifier.weight(1f),
                    onClick = { showLoginDialog = true }
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            Text(
                text = stringResource(R.string.login_agreement),
                color = Color.White,
                fontSize = 12.sp,
                modifier = Modifier.padding(horizontal = 16.dp)
            )
        }
    }

    if (showRegisterDialog) {
        AuthDialog(
            title = stringResource(R.string.dialog_register_title),
            onDismiss = { showRegisterDialog = false },
            onConfirm = { name ->
                showRegisterDialog = false
                onLoginSuccess(name)
            }
        )
    }

    if (showLoginDialog) {
        AuthDialog(
            title = stringResource(R.string.dialog_login_title),
            onDismiss = { showLoginDialog = false },
            onConfirm = { name ->
                showLoginDialog = false
                onLoginSuccess(name)
            }
        )
    }
}

@Composable
fun AuthDialog(
    title: String,
    onDismiss: () -> Unit,
    onConfirm: (String) -> Unit
) {
    var username by rememberSaveable { mutableStateOf("") }
    var password by rememberSaveable { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(text = title) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = username,
                    onValueChange = { username = it },
                    label = { Text(stringResource(R.string.label_username)) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = password,
                    onValueChange = { password = it },
                    label = { Text(stringResource(R.string.label_password)) },
                    visualTransformation = PasswordVisualTransformation(),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            TextButton(
                onClick = {
                    if (username.isNotBlank()) {
                        onConfirm(username)
                    }
                }
            ) {
                Text(stringResource(R.string.btn_confirm))
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(stringResource(R.string.btn_cancel))
            }
        }
    )
}

@Composable
fun LanguageSelector(modifier: Modifier = Modifier) {
    Row(
        modifier = modifier
            .statusBarsPadding()
            .padding(16.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        LanguageButton("EN", "en")
        LanguageButton("DE", "de")
        LanguageButton("JA", "ja")
    }
}

@Composable
fun LanguageButton(label: String, langCode: String) {
    Surface(
        onClick = {
            val appLocale: LocaleListCompat = LocaleListCompat.forLanguageTags(langCode)
            AppCompatDelegate.setApplicationLocales(appLocale)
        },
        shape = RoundedCornerShape(16.dp),
        color = Color.Transparent,
        border = BorderStroke(1.dp, Color.White),
        modifier = Modifier.size(width = 48.dp, height = 32.dp)
    ) {
        Box(contentAlignment = Alignment.Center) {
            Text(
                text = label,
                color = Color.White,
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

@Composable
fun LoginButton(
    text: String,
    gradient: Brush,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Button(
        onClick = onClick,
        modifier = modifier
            .height(56.dp)
            .border(2.dp, Color.White, RoundedCornerShape(28.dp)),
        contentPadding = PaddingValues(0.dp),
        shape = RoundedCornerShape(28.dp),
        colors = ButtonDefaults.buttonColors(containerColor = Color.Transparent)
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(gradient),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = text,
                color = Color.White,
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

@Preview(showBackground = true, device = "spec:width=411dp,height=891dp")
@Composable
fun LoginScreenPreview() {
    ABCPokerTheme {
        LoginScreen(onLoginSuccess = { _ -> })
    }
}
