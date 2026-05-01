package com.example.fluentoapp.ui.screens.auth

import androidx.compose.animation.*
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.fluentoapp.data.local.TokenDataStore
import com.example.fluentoapp.data.repository.AuthRepository
import com.example.fluentoapp.ui.components.FluentoButton
import com.example.fluentoapp.ui.components.FluentoTextField
import com.example.fluentoapp.ui.theme.*
import com.example.fluentoapp.viewmodel.AuthViewModel
import com.example.fluentoapp.viewmodel.AuthViewModelFactory
import kotlinx.coroutines.delay

@Composable
fun LoginScreen(
    onLoginSuccess:       () -> Unit,
    onNavigateToRegister: () -> Unit,
    onBack:               () -> Unit
) {
    val context = LocalContext.current
    val viewModel: AuthViewModel = viewModel(
        factory = AuthViewModelFactory(
            AuthRepository(TokenDataStore(context))
        )
    )

    val uiState by viewModel.uiState.collectAsState()
    var email    by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var visible  by remember { mutableStateOf(false) }

    // Success hone pe navigate karo
    LaunchedEffect(uiState.isSuccess) {
        if (uiState.isSuccess) onLoginSuccess()
    }

    LaunchedEffect(Unit) { delay(100); visible = true }

    // Error Snackbar
    val snackbarHostState = remember { SnackbarHostState() }
    LaunchedEffect(uiState.errorMessage) {
        uiState.errorMessage?.let {
            snackbarHostState.showSnackbar(it)
            viewModel.clearError()
        }
    }

    Scaffold(snackbarHost = { SnackbarHost(snackbarHostState) }) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(Background)
                .padding(padding)
        ) {
            // Header
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(220.dp)
                    .clip(RoundedCornerShape(bottomStart = 40.dp, bottomEnd = 40.dp))
                    .background(Brush.verticalGradient(colors = listOf(Indigo600, Indigo500)))
            ) {
                IconButton(onClick = onBack, modifier = Modifier.padding(16.dp)) {
                    Icon(Icons.Outlined.ArrowBack, contentDescription = "Back", tint = Color.White)
                }
                Column(
                    modifier = Modifier.fillMaxSize(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Text("👋", style = MaterialTheme.typography.displayLarge)
                    Spacer(Modifier.height(8.dp))
                    Text("Welcome back!", style = MaterialTheme.typography.headlineLarge, color = Color.White)
                    Text("Continue your learning journey",
                        style = MaterialTheme.typography.bodyMedium,
                        color = Color.White.copy(alpha = 0.8f))
                }
            }

            AnimatedVisibility(
                visible = visible,
                enter   = fadeIn(tween(500)) + slideInVertically(tween(500)) { it / 2 }
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState())
                        .padding(horizontal = 28.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    Spacer(Modifier.height(32.dp))

                    FluentoTextField(
                        value         = email,
                        onValueChange = { email = it },
                        label         = "Email address",
                        leadingIcon   = Icons.Outlined.Email,
                        keyboardType  = KeyboardType.Email
                    )

                    FluentoTextField(
                        value         = password,
                        onValueChange = { password = it },
                        label         = "Password",
                        leadingIcon   = Icons.Outlined.Lock,
                        isPassword    = true
                    )

                    Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.CenterEnd) {
                        Text("Forgot password?", color = Indigo600,
                            style = MaterialTheme.typography.bodyMedium,
                            modifier = Modifier.clickable { })
                    }

                    Spacer(Modifier.height(8.dp))

                    FluentoButton(
                        text      = "Login",
                        isLoading = uiState.isLoading,
                        enabled   = email.isNotBlank() && password.isNotBlank(),
                        onClick   = { viewModel.login(email.trim(), password) }
                    )

                    HorizontalDivider(color = Slate100)

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.Center
                    ) {
                        Text("Don't have an account? ", color = Slate400,
                            style = MaterialTheme.typography.bodyMedium)
                        Text("Sign up", color = Indigo600,
                            style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                            modifier = Modifier.clickable { onNavigateToRegister() })
                    }
                    Spacer(Modifier.height(16.dp))
                }
            }
        }
    }
}