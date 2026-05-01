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
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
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
fun RegisterScreen(
    onRegisterSuccess: () -> Unit,
    onNavigateToLogin: () -> Unit,
    onBack: () -> Unit
) {
    var name by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }

    var nameError by remember { mutableStateOf<String?>(null) }
    var emailError by remember { mutableStateOf<String?>(null) }
    var passwordError by remember { mutableStateOf<String?>(null) }

    var visible by remember { mutableStateOf(false) }

    val context = LocalContext.current

    val viewModel: AuthViewModel = viewModel(
        factory = AuthViewModelFactory(
            AuthRepository(TokenDataStore(context))
        )
    )

    val uiState by viewModel.uiState.collectAsState()

    // Success navigation
    LaunchedEffect(uiState.isSuccess) {
        if (uiState.isSuccess) onRegisterSuccess()
    }

    // Snackbar error
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(uiState.errorMessage) {
        uiState.errorMessage?.let {
            snackbarHostState.showSnackbar(it)
            viewModel.clearError()
        }
    }

    LaunchedEffect(Unit) {
        delay(100)
        visible = true
    }

    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { padding ->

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
                    .height(200.dp)
                    .clip(RoundedCornerShape(bottomStart = 40.dp, bottomEnd = 40.dp))
                    .background(
                        Brush.verticalGradient(colors = listOf(Coral500, Color(0xFFE8580A)))
                    )
            ) {
                IconButton(onClick = onBack, modifier = Modifier.padding(16.dp)) {
                    Icon(Icons.Outlined.ArrowBack, contentDescription = "Back", tint = Color.White)
                }

                Column(
                    modifier = Modifier.fillMaxSize(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Text("🚀", style = MaterialTheme.typography.displayLarge)
                    Spacer(Modifier.height(8.dp))
                    Text("Create Account", style = MaterialTheme.typography.headlineLarge, color = Color.White)
                    Text(
                        "Start learning today — it's free!",
                        style = MaterialTheme.typography.bodyMedium,
                        color = Color.White.copy(alpha = 0.85f)
                    )
                }
            }

            AnimatedVisibility(
                visible = visible,
                enter = fadeIn(tween(500)) + slideInVertically(tween(500)) { it / 2 }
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
                        value = name,
                        onValueChange = {
                            name = it
                            nameError = null
                        },
                        label = "Full name",
                        leadingIcon = Icons.Outlined.Person,
                        errorMessage = nameError
                    )

                    FluentoTextField(
                        value = email,
                        onValueChange = {
                            email = it
                            emailError = null
                        },
                        label = "Email address",
                        leadingIcon = Icons.Outlined.Email,
                        errorMessage = emailError,
                        keyboardType = KeyboardType.Email
                    )

                    FluentoTextField(
                        value = password,
                        onValueChange = {
                            password = it
                            passwordError = null
                        },
                        label = "Create password",
                        leadingIcon = Icons.Outlined.Lock,
                        isPassword = true,
                        errorMessage = passwordError
                    )

                    if (password.isNotEmpty()) {
                        PasswordStrengthBar(password)
                    }

                    Spacer(Modifier.height(8.dp))

                    FluentoButton(
                        text = "Create Account",
                        isLoading = uiState.isLoading,
                        onClick = {
                            var valid = true

                            if (name.isBlank()) {
                                nameError = "Name is required"
                                valid = false
                            }

                            if (email.isBlank() || !email.contains("@")) {
                                emailError = "Enter a valid email"
                                valid = false
                            }

                            if (password.length < 6) {
                                passwordError = "Minimum 6 characters"
                                valid = false
                            }

                            if (valid) {
                                viewModel.register(
                                    name.trim(),
                                    email.trim(),
                                    password
                                )
                            }
                        }
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.Center
                    ) {
                        Text("Already have an account? ", color = Slate400)
                        Text(
                            "Login",
                            color = Coral500,
                            modifier = Modifier.clickable { onNavigateToLogin() }
                        )
                    }

                    Spacer(Modifier.height(16.dp))
                }
            }
        }
    }
}

@Composable
private fun PasswordStrengthBar(password: String) {
    val strength = when {
        password.length >= 8 && password.any { it.isDigit() } && password.any { it.isUpperCase() } -> 3
        password.length >= 6 -> 2
        else -> 1
    }

    val (label, color) = when (strength) {
        3 -> "Strong 💪" to Success
        2 -> "Medium 👍" to Coral500
        else -> "Weak ⚠️" to Error
    }

    Column {
        Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
            repeat(3) { index ->
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .height(4.dp)
                        .clip(RoundedCornerShape(2.dp))
                        .background(if (index < strength) color else Slate100)
                )
            }
        }
        Spacer(Modifier.height(4.dp))
        Text(label, color = color)
    }
}