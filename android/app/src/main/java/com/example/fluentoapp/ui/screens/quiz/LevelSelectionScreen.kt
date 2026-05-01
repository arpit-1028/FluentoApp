package com.example.fluentoapp.ui.screens.quiz

import androidx.compose.animation.*
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import com.example.fluentoapp.ui.theme.*
import kotlinx.coroutines.delay

// Ek level card ka data
data class LevelInfo(
    val level:       String,
    val emoji:       String,
    val title:       String,
    val description: String,
    val color:       androidx.compose.ui.graphics.Color,
    val xpInfo:      String
)

@Composable
fun LevelSelectionScreen(
    onLevelSelected: (String) -> Unit,
    userName: String = "Learner"
) {
    var visible by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) { delay(100); visible = true }

    val levels = listOf(
        LevelInfo("easy",   "🌱", "Easy",   "Single words — perfect to start", Indigo600, "10 XP per answer"),
        LevelInfo("medium", "🔥", "Medium", "Short phrases — level up!",        Coral500,  "20 XP per answer"),
        LevelInfo("hard",   "⚡", "Hard",   "Full sentences — prove yourself",  Success,   "30 XP per answer"),
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Background)
            .padding(horizontal = 24.dp)
    ) {
        Spacer(Modifier.height(56.dp))

        // Header
        AnimatedVisibility(visible, enter = fadeIn(tween(400))) {
            Column {
                Text(
                    text  = "Hey $userName! 👋",
                    style = MaterialTheme.typography.headlineMedium,
                    color = Slate900
                )
                Text(
                    text  = "Choose your challenge",
                    style = MaterialTheme.typography.bodyLarge,
                    color = Slate400
                )
            }
        }

        Spacer(Modifier.height(36.dp))

        // Level cards — staggered animation (ek ke baad ek aata hai)
        levels.forEachIndexed { index, info ->
            AnimatedVisibility(
                visible = visible,
                enter   = fadeIn(tween(400, delayMillis = 150 * index)) +
                        slideInVertically(tween(400, delayMillis = 150 * index)) { 60 }
            ) {
                LevelCard(
                    info     = info,
                    onClick  = { onLevelSelected(info.level) },
                    modifier = Modifier.padding(bottom = 16.dp)
                )
            }
        }
    }
}

@Composable
private fun LevelCard(
    info:     LevelInfo,
    onClick:  () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier
            .fillMaxWidth()
            .clickable { onClick() },
        shape     = RoundedCornerShape(20.dp),
        colors    = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Row(
            modifier = Modifier.padding(20.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Emoji circle
            Box(
                modifier = Modifier
                    .size(56.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(info.color.copy(alpha = 0.12f)),
                contentAlignment = Alignment.Center
            ) {
                Text(info.emoji, fontSize = 28.sp)
            }

            Spacer(Modifier.width(16.dp))

            // Text content
            Column(modifier = Modifier.weight(1f)) {
                Text(info.title,       style = MaterialTheme.typography.titleLarge, color = Slate900)
                Text(info.description, style = MaterialTheme.typography.bodyMedium, color = Slate400)
                Spacer(Modifier.height(6.dp))

                // XP badge
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .background(info.color.copy(alpha = 0.1f))
                        .padding(horizontal = 8.dp, vertical = 3.dp)
                ) {
                    Text(
                        text  = info.xpInfo,
                        style = MaterialTheme.typography.bodyMedium,
                        color = info.color
                    )
                }
            }

            // Arrow
            Text("→", fontSize = 20.sp, color = Slate400)
        }
    }
}