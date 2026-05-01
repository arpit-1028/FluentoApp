package com.example.fluentoapp.ui.screens.pronunciation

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
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.fluentoapp.ui.theme.*
import kotlinx.coroutines.delay

@Composable
fun PronunciationLevelScreen(onLevelSelected: (String) -> Unit) {
    var visible by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) { delay(100); visible = true }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Background)
            .padding(24.dp)
    ) {
        Spacer(Modifier.height(56.dp))

        AnimatedVisibility(visible, enter = fadeIn(tween(400))) {
            Column {
                Text("🎤", fontSize = 48.sp)
                Spacer(Modifier.height(8.dp))
                Text(
                    "Pronunciation Test",
                    style = MaterialTheme.typography.headlineLarge,
                    color = Slate900
                )
                Text(
                    "Speak clearly into your microphone",
                    style = MaterialTheme.typography.bodyLarge,
                    color = Slate400
                )
            }
        }

        Spacer(Modifier.height(40.dp))

        // How it works — user ko process samjhao
        AnimatedVisibility(visible, enter = fadeIn(tween(400, 200))) {
            Card(
                modifier  = Modifier.fillMaxWidth(),
                shape     = RoundedCornerShape(16.dp),
                colors    = CardDefaults.cardColors(containerColor = Indigo50),
                elevation = CardDefaults.cardElevation(0.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("How it works", style = MaterialTheme.typography.titleLarge, color = Indigo600)
                    Spacer(Modifier.height(8.dp))
                    listOf(
                        "1️⃣  A word or phrase will appear",
                        "2️⃣  Tap the mic and say it clearly",
                        "3️⃣  Get instant accuracy score",
                        "4️⃣  Earn XP for good pronunciation"
                    ).forEach { step ->
                        Text(
                            step,
                            style    = MaterialTheme.typography.bodyMedium,
                            color    = Slate700,
                            modifier = Modifier.padding(vertical = 3.dp)
                        )
                    }
                }
            }
        }

        Spacer(Modifier.height(32.dp))

        // Level cards — same pattern as quiz
        listOf(
            Triple("easy",   "🌱", "Easy — Single words\n10 words • 15 XP each"),
            Triple("medium", "🔥", "Medium — Short phrases\n10 phrases • 25 XP each"),
            Triple("hard",   "⚡", "Hard — Full sentences\n5 sentences • 40 XP each"),
        ).forEachIndexed { index, (level, emoji, desc) ->

            val color = when (level) {
                "easy"   -> Indigo600
                "medium" -> Coral500
                else     -> Success
            }

            AnimatedVisibility(
                visible = visible,
                enter   = fadeIn(tween(400, 300 + index * 100)) +
                        slideInVertically(tween(400, 300 + index * 100)) { 50 }
            ) {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 12.dp)
                        .clickable { onLevelSelected(level) },
                    shape     = RoundedCornerShape(16.dp),
                    colors    = CardDefaults.cardColors(containerColor = Color.White),
                    elevation = CardDefaults.cardElevation(2.dp)
                ) {
                    Row(
                        modifier          = Modifier.padding(20.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(52.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .background(color.copy(alpha = 0.1f)),
                            contentAlignment = Alignment.Center
                        ) { Text(emoji, fontSize = 26.sp) }

                        Spacer(Modifier.width(16.dp))

                        Column(modifier = Modifier.weight(1f)) {
                            desc.split("\n").forEachIndexed { i, line ->
                                Text(
                                    text  = line,
                                    style = if (i == 0) MaterialTheme.typography.titleLarge
                                    else        MaterialTheme.typography.bodyMedium,
                                    color = if (i == 0) Slate900 else Slate400
                                )
                            }
                        }
                        Text("→", fontSize = 20.sp, color = Slate400)
                    }
                }
            }
        }
    }
}