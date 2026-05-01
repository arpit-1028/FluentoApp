package com.example.fluentoapp.ui.screens.splash

import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.fluentoapp.data.local.TokenDataStore
import com.example.fluentoapp.ui.theme.*
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.first

@Composable
fun SplashScreen(
    tokenDataStore: TokenDataStore,
    onLoggedIn:     () -> Unit,  // token hai → Home
    onNotLoggedIn:  () -> Unit   // token nahi → Welcome
) {
    // Logo pulse animation
    val infiniteTransition = rememberInfiniteTransition(label = "pulse")
    val scale by infiniteTransition.animateFloat(
        initialValue  = 0.95f,
        targetValue   = 1.05f,
        animationSpec = infiniteRepeatable(
            tween(800, easing = EaseInOutSine),
            RepeatMode.Reverse
        ),
        label = "scale"
    )

    LaunchedEffect(Unit) {
        delay(1200) // splash dikhao

        // DataStore se token check karo
        val token = tokenDataStore.tokenFlow.first()

        if (!token.isNullOrBlank()) {
            onLoggedIn()   // already logged in → Home
        } else {
            onNotLoggedIn() // fresh user → Welcome
        }
    }

    Box(
        modifier            = Modifier
            .fillMaxSize()
            .background(Indigo600),
        contentAlignment    = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text     = "🇮🇳→🇺🇸",
                fontSize = 64.sp,
                modifier = Modifier.scale(scale)
            )
            Spacer(Modifier.height(16.dp))
            Text(
                text  = "FluentoApp",
                style = MaterialTheme.typography.headlineLarge,
                color = androidx.compose.ui.graphics.Color.White
            )
            Text(
                text  = "Learn English Daily",
                style = MaterialTheme.typography.bodyLarge,
                color = androidx.compose.ui.graphics.Color.White.copy(alpha = 0.7f)
            )
        }
    }
}