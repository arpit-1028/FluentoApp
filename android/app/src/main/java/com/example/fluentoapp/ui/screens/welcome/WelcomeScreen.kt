package com.example.fluentoapp.ui.screens.welcome

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.fluentoapp.ui.components.FluentoButton
import com.example.fluentoapp.ui.theme.*
import kotlinx.coroutines.delay

@Composable
fun WelcomeScreen(
    onGetStarted: () -> Unit,
    onAlreadyHaveAccount: () -> Unit
) {
    // Animation states
    var visible by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) {
        delay(200)
        visible = true
    }

    // Floating animation for the illustration
    val infiniteTransition = rememberInfiniteTransition(label = "float")
    val floatY by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue  = -12f,
        animationSpec = infiniteRepeatable(
            animation = tween(2000, easing = EaseInOutSine),
            repeatMode = RepeatMode.Reverse
        ),
        label = "float_y"
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Background)
    ) {
        // Top decorative blob
        Box(
            modifier = Modifier
                .size(320.dp)
                .offset(x = (-60).dp, y = (-60).dp)
                .background(
                    brush = Brush.radialGradient(
                        colors = listOf(Indigo100, Color.Transparent)
                    ),
                    shape = CircleShape
                )
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 28.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Spacer(modifier = Modifier.height(60.dp))

            // Illustration area (floating)
            AnimatedVisibility(
                visible = visible,
                enter   = fadeIn(tween(600)) + scaleIn(tween(600), initialScale = 0.85f)
            ) {
                Box(
                    modifier = Modifier
                        .offset(y = floatY.dp)
                        .size(260.dp)
                        .clip(RoundedCornerShape(40.dp))
                        .background(
                            Brush.linearGradient(
                                colors = listOf(Indigo100, Coral100)
                            )
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("🇮🇳", fontSize = 72.sp)
                        Spacer(Modifier.height(8.dp))
                        Text("→", fontSize = 32.sp, color = Indigo600)
                        Spacer(Modifier.height(8.dp))
                        Text("🇺🇸", fontSize = 72.sp)
                    }
                }
            }

            // Text content
            AnimatedVisibility(
                visible = visible,
                enter   = fadeIn(tween(600, delayMillis = 200)) + slideInVertically(
                    tween(600, delayMillis = 200), initialOffsetY = { 40 }
                )
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = buildAnnotatedString {
                            withStyle(SpanStyle(color = Slate900)) { append("Learn English\n") }
                            withStyle(SpanStyle(color = Indigo600)) { append("The Fun Way") }
                        },
                        style     = MaterialTheme.typography.displayLarge,
                        textAlign = TextAlign.Center
                    )
                    Spacer(Modifier.height(16.dp))
                    Text(
                        text      = "Practice pronunciation, translation\nand build real fluency — daily.",
                        style     = MaterialTheme.typography.bodyLarge,
                        color     = Slate400,
                        textAlign = TextAlign.Center
                    )
                }
            }

            // Buttons
            AnimatedVisibility(
                visible = visible,
                enter   = fadeIn(tween(600, delayMillis = 400)) + slideInVertically(
                    tween(600, delayMillis = 400), initialOffsetY = { 40 }
                )
            ) {
                Column(
                    modifier = Modifier.padding(bottom = 48.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    FluentoButton(
                        text    = "Get Started →",
                        onClick = onGetStarted
                    )
                    FluentoButton(
                        text       = "I already have an account",
                        onClick    = onAlreadyHaveAccount,
                        isOutlined = true
                    )
                }
            }
        }
    }
}