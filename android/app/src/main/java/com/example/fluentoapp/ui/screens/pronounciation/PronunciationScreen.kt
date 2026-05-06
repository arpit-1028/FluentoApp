package com.example.fluentoapp.ui.screens.pronunciation

import kotlinx.coroutines.delay
import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.*
import androidx.compose.ui.draw.*
import androidx.compose.ui.graphics.*
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.fluentoapp.data.local.TokenDataStore
import com.example.fluentoapp.data.repository.PronunciationRepository
import com.example.fluentoapp.ui.components.FluentoButton
import com.example.fluentoapp.ui.theme.*
import com.example.fluentoapp.viewmodel.*

@Composable
fun PronunciationScreen(
    level: String,
    onBack: () -> Unit,
    onFinish: () -> Unit
) {
    val context = LocalContext.current
    val viewModel: PronunciationViewModel = viewModel(
        factory = PronunciationViewModelFactory(
            PronunciationRepository(TokenDataStore(context)),
            level
        )
    )

    val uiState by viewModel.uiState.collectAsState()

    LaunchedEffect(uiState.isComplete) {
        if (uiState.isComplete) onFinish()
    }

    val snackbarHostState = remember { SnackbarHostState() }
    LaunchedEffect(uiState.errorMessage) {
        uiState.errorMessage?.let {
            snackbarHostState.showSnackbar(it)
            viewModel.clearError()
        }
    }

    Scaffold(snackbarHost = { SnackbarHost(snackbarHostState) }) { padding ->

        Column(
            modifier = Modifier.fillMaxSize().background(Background).padding(padding),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {

            // 🔝 TOP BAR
            Row(
                modifier = Modifier.fillMaxWidth().background(Color.White).padding(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onBack) {
                    Icon(Icons.Outlined.ArrowBack, contentDescription = null)
                }
                Text(
                    "Pronunciation • ${level.replaceFirstChar { it.uppercase() }}",
                    style = MaterialTheme.typography.titleLarge
                )
            }

            Spacer(Modifier.height(40.dp))

            // 📝 WORD CARD
            AnimatedContent(
                targetState = uiState.currentWord,
                transitionSpec = { fadeIn() togetherWith fadeOut() },
                label = ""
            ) { word ->
                Card(
                    modifier = Modifier.fillMaxWidth().padding(24.dp),
                    shape = RoundedCornerShape(20.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(32.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text("Say this aloud:")
                        Spacer(Modifier.height(12.dp))
                        Text(word, style = MaterialTheme.typography.headlineLarge)
                    }
                }
            }

            Spacer(Modifier.height(40.dp))

            // 🎤 STATE HANDLING
            when (uiState.recordingState) {

                RecordingState.IDLE -> {
                    MicButton { viewModel.startRecording() }
                    Spacer(Modifier.height(12.dp))
                    Text("Tap to speak")
                }

                RecordingState.RECORDING -> {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {

                        AudioWaveform()

                        Spacer(Modifier.height(20.dp))

                        // 🔴 STOP BUTTON
                        Box(
                            modifier = Modifier
                                .size(80.dp)
                                .clip(CircleShape)
                                .background(Error)
                                .clickable { viewModel.stopRecording() },
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Outlined.Stop, null, tint = Color.White)
                        }

                        Spacer(Modifier.height(10.dp))
                        Text("Tap red button when done speaking")
                    }
                }

                RecordingState.PROCESSING -> {
                    CircularProgressIndicator()
                    Spacer(Modifier.height(10.dp))
                    Text("Analyzing your speech...")
                }

                RecordingState.DONE -> {
                    uiState.result?.let { result ->
                        ScoreDisplay(
                            result = result,
                            transcript = uiState.transcript,
                            targetWord = uiState.currentWord
                        )

                        Spacer(Modifier.height(20.dp))

                        FluentoButton(
                            text = "Next Word →",
                            onClick = { viewModel.nextWord() }
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun MicButton(onClick: () -> Unit) {
    Box(
        modifier = Modifier.size(80.dp)
            .clip(CircleShape)
            .background(Indigo600)
            .clickable { onClick() },
        contentAlignment = Alignment.Center
    ) {
        Icon(Icons.Outlined.Mic, null, tint = Color.White)
    }
}

@Composable
fun AudioWaveform() {
    val infiniteTransition = rememberInfiniteTransition()
    val scale by infiniteTransition.animateFloat(
        0.5f, 1f,
        animationSpec = infiniteRepeatable(tween(500), RepeatMode.Reverse)
    )

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(120.dp)
            .background(Color.Black)
            .scale(scale)
    )
}

@Composable
fun ScoreDisplay(
    result: PronunciationScoreData,
    transcript: String,
    targetWord: String
) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {

        val overallColor = when {
            result.overallScore >= 80 -> Success
            result.overallScore >= 50 -> Color.Yellow
            else -> Error
        }

        Text("${result.overallScore}%", color = overallColor,
            style = MaterialTheme.typography.displayLarge)

        Spacer(Modifier.height(10.dp))

        Text("You said: \"$transcript\"")

        Spacer(Modifier.height(16.dp))

        Row(horizontalArrangement = Arrangement.SpaceEvenly) {
            ScoreChip("Accuracy", result.accuracyScore, Indigo600)
            ScoreChip("Fluency", result.fluencyScore, Color.Yellow)
            ScoreChip("Complete", result.completenessScore, Success)
        }

        Spacer(Modifier.height(20.dp))

        FeedbackCard(result, transcript, targetWord)
    }
}

@Composable
fun FeedbackCard(
    result: PronunciationScoreData,
    transcript: String,
    word: String
) {
    val feedback = buildList {
        if (result.accuracyScore < 70) add("🔤 Improve clarity")
        if (result.fluencyScore < 60) add("⏱ Speak smoothly")
        if (transcript.isBlank()) add("🎤 No speech detected")
        if (!transcript.contains(word, true)) add("❌ Wrong word")
        if (isEmpty()) add("🌟 Excellent!")
    }

    Column {
        feedback.forEach {
            Text(it)
        }
    }
}

@Composable
fun ScoreChip(label: String, score: Int, color: Color) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Box(
            modifier = Modifier.size(60.dp)
                .clip(CircleShape)
                .background(color.copy(0.2f)),
            contentAlignment = Alignment.Center
        ) {
            Text("$score", color = color)
        }
        Text(label)
    }
}