package com.example.fluentoapp.ui.screens.quiz

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.fluentoapp.ui.components.FluentoButton
import com.example.fluentoapp.ui.theme.*
import kotlinx.coroutines.delay

@Composable
fun ResultScreen(
    correct:    Int,
    total:      Int,
    percentage: Int,
    xpEarned:   Int,
    onRestart:  () -> Unit,
    onHome:     () -> Unit
) {
    var visible by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) { delay(200); visible = true }

    // Score ke hisaab se emoji aur message
    val (emoji, message, color) = when {
        percentage >= 80 -> Triple("🏆", "Excellent!", Success)
        percentage >= 50 -> Triple("👍", "Good job!",  Coral500)
        else             -> Triple("💪", "Keep going!", Indigo600)
    }

    // Score ring animation — 0 se percentage tak
    val animatedScore by animateIntAsState(
        targetValue  = if (visible) percentage else 0,
        animationSpec = tween(1200, easing = EaseOutCubic),
        label        = "score_anim"
    )

    Column(
        modifier            = Modifier
            .fillMaxSize()
            .background(Background)
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Spacer(Modifier.height(40.dp))

        AnimatedVisibility(visible, enter = fadeIn(tween(600)) + scaleIn(tween(600))) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(emoji, fontSize = 72.sp)
                Spacer(Modifier.height(8.dp))
                Text(
                    text  = message,
                    style = MaterialTheme.typography.headlineLarge,
                    color = color
                )
            }
        }

        // Animated score circle
        AnimatedVisibility(visible, enter = fadeIn(tween(800, 200))) {
            Box(contentAlignment = Alignment.Center) {
                // Score text
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text  = "$animatedScore%",
                        style = MaterialTheme.typography.displayLarge,
                        color = Slate900
                    )
                    Text(
                        text  = "$correct of $total correct",
                        style = MaterialTheme.typography.bodyMedium,
                        color = Slate400
                    )
                }
            }
        }

        // XP Earned card
        AnimatedVisibility(visible, enter = fadeIn(tween(600, 400)) + slideInVertically(tween(600, 400)) { 40 }) {
            Card(
                modifier  = Modifier.fillMaxWidth(),
                shape     = RoundedCornerShape(20.dp),
                colors    = CardDefaults.cardColors(containerColor = Color.White),
                elevation = CardDefaults.cardElevation(2.dp)
            ) {
                Row(
                    modifier            = Modifier
                        .fillMaxWidth()
                        .padding(24.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment   = Alignment.CenterVertically
                ) {
                    Column {
                        Text("XP Earned", style = MaterialTheme.typography.bodyMedium, color = Slate400)
                        Text("+$xpEarned XP", style = MaterialTheme.typography.headlineMedium, color = Indigo600)
                    }
                    Text("⭐", fontSize = 40.sp)
                }
            }
        }

        // Buttons
        AnimatedVisibility(visible, enter = fadeIn(tween(600, 600))) {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                FluentoButton(text = "Play Again 🔄", onClick = onRestart)
                FluentoButton(text = "Home",          onClick = onHome, isOutlined = true)
            }
        }

        Spacer(Modifier.height(16.dp))
    }
}