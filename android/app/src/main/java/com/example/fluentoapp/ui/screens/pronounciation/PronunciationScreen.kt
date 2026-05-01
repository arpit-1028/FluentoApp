package com.example.fluentoapp.ui.screens.pronunciation
import kotlinx.coroutines.delay
import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.ArrowBack
import androidx.compose.material.icons.outlined.Mic
import androidx.compose.material.icons.outlined.Stop
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.fluentoapp.data.local.TokenDataStore
import com.example.fluentoapp.data.repository.PronunciationRepository
import com.example.fluentoapp.ui.components.FluentoButton
import com.example.fluentoapp.ui.theme.*
import com.example.fluentoapp.viewmodel.PronunciationViewModel
import com.example.fluentoapp.viewmodel.PronunciationViewModelFactory
import com.example.fluentoapp.viewmodel.RecordingState
import androidx.compose.foundation.clickable
import androidx.compose.ui.graphics.Brush

@Composable
fun PronunciationScreen(
    level:    String,
    onBack:   () -> Unit,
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

    // Quiz complete hone pe finish karo
    LaunchedEffect(uiState.isComplete) {
        if (uiState.isComplete) onFinish()
    }

    // Error snackbar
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
                .padding(padding),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Top bar
            Row(
                modifier          = Modifier
                    .fillMaxWidth()
                    .background(Color.White)
                    .padding(horizontal = 8.dp, vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onBack) {
                    Icon(Icons.Outlined.ArrowBack, contentDescription = "Back", tint = Slate700)
                }
                Text(
                    text  = "Pronunciation • ${level.replaceFirstChar { it.uppercase() }}",
                    style = MaterialTheme.typography.titleLarge,
                    color = Slate900
                )
            }

            Spacer(Modifier.height(48.dp))

            // Word display card — jo bolna hai
            AnimatedContent(
                targetState  = uiState.currentWord,
                transitionSpec = { fadeIn(tween(300)) togetherWith fadeOut(tween(300)) },
                label        = "word_display"
            ) { word ->
                Card(
                    modifier  = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 24.dp),
                    shape     = RoundedCornerShape(24.dp),
                    colors    = CardDefaults.cardColors(containerColor = Color.White),
                    elevation = CardDefaults.cardElevation(4.dp)
                ) {
                    Column(
                        modifier            = Modifier
                            .fillMaxWidth()
                            .padding(40.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text  = "Say this aloud:",
                            style = MaterialTheme.typography.bodyMedium,
                            color = Slate400
                        )
                        Spacer(Modifier.height(16.dp))
                        Text(
                            text      = word,
                            style     = MaterialTheme.typography.headlineLarge,
                            color     = Slate900,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }

            Spacer(Modifier.height(48.dp))

            // Recording state ke hisaab se UI change hota hai
            when (uiState.recordingState) {

                RecordingState.IDLE -> {
                    // Mic button — tap karo recording shuru karo
                    MicButton(
                        isRecording = false,
                        onClick     = { viewModel.startRecording() }
                    )
                    Spacer(Modifier.height(16.dp))
                    Text("Tap to speak", style = MaterialTheme.typography.bodyMedium, color = Slate400)
                }

                // PronunciationScreen.kt mein RECORDING state block replace karo:

                RecordingState.RECORDING -> {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {

                        // 3 second countdown — phir bolna shuru karo
                        var countdown by remember { mutableStateOf(3) }
                        LaunchedEffect(Unit) {
                            repeat(3) {
                                delay(1000)
                                countdown--
                            }
                        }

                        MicButton(isRecording = true, onClick = {})
                        Spacer(Modifier.height(24.dp))

                        if (countdown > 0) {
                            // Countdown dikhao — Azure init ho raha hai
                            Text(
                                text  = "Starting in $countdown...",
                                style = MaterialTheme.typography.headlineMedium,
                                color = Indigo600
                            )
                        } else {
                            // Ab waveform dikhao — user bol sakta hai
                            AudioWaveform()
                        }
                    }
                }

                RecordingState.PROCESSING -> {
                    // Azure processing kar raha hai
                    CircularProgressIndicator(color = Indigo600, modifier = Modifier.size(64.dp))
                    Spacer(Modifier.height(16.dp))
                    Text("Analyzing...", style = MaterialTheme.typography.bodyMedium, color = Slate400)
                }

                RecordingState.DONE -> {
                    // Result dikhao
                    uiState.result?.let { result ->
                        ScoreDisplay(result = result)
                        Spacer(Modifier.height(32.dp))
                        FluentoButton(
                            text     = "Next Word →",
                            onClick  = { viewModel.nextWord() },
                            modifier = Modifier.padding(horizontal = 24.dp)
                        )
                    }
                }
            }
        }
    }
}

// Pulsing mic button — recording hone pe ring animate hoti hai
@Composable
private fun AudioWaveform() {
    val infiniteTransition = rememberInfiniteTransition(label = "wave")

    // 15 bars — image jaisa dense waveform
    val barCount = 15

    // Har bar ki height alag speed se animate hogi
    // Middle bars taller honge — natural wave shape
    val animatedHeights = (0 until barCount).map { index ->
        // Center se kitna dur hai — center bar sabse tall
        val distFromCenter = kotlin.math.abs(index - barCount / 2).toFloat()
        val baseHeight     = 48f - (distFromCenter * 2.5f)
        val targetHeight   = 12f + (distFromCenter * 1.5f).coerceAtMost(8f)

        infiniteTransition.animateFloat(
            initialValue  = targetHeight,
            targetValue   = baseHeight.coerceAtLeast(20f),
            animationSpec = infiniteRepeatable(
                animation  = tween(
                    // Har bar ki speed bilkul alag — organic feel
                    durationMillis = 250 + (index * 60) + ((index % 3) * 80),
                    easing         = EaseInOutSine
                ),
                repeatMode = if (index % 2 == 0) RepeatMode.Reverse else RepeatMode.Restart
            ),
            label = "bar_height_$index"
        )
    }

    // Gradient colors — reference image jaisi rainbow effect
    // Green → Yellow → Orange → Red → Pink → Purple → Blue
    val barColors = listOf(
        Color(0xFF22C55E), // green
        Color(0xFF84CC16), // lime
        Color(0xFFEAB308), // yellow
        Color(0xFFF97316), // orange
        Color(0xFFEF4444), // red
        Color(0xFFEC4899), // pink
        Color(0xFFD946EF), // fuchsia
        Color(0xFFA855F7), // purple
        Color(0xFF8B5CF6), // violet
        Color(0xFF6366F1), // indigo
        Color(0xFF3B82F6), // blue
        Color(0xFF06B6D4), // cyan
        Color(0xFF14B8A6), // teal
        Color(0xFF22C55E), // green again
        Color(0xFF84CC16), // lime
    )

    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp)
                .clip(RoundedCornerShape(16.dp))
                .background(Color(0xFF1A1A2E)) // dark bg — reference image jaisa
                .padding(horizontal = 16.dp, vertical = 20.dp)
        ) {
            Row(
                modifier              = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment     = Alignment.CenterVertically
            ) {
                (0 until barCount).forEach { index ->
                    val height = animatedHeights[index].value
                    val color  = barColors[index % barColors.size]

                    Box(
                        modifier = Modifier
                            .width(8.dp)
                            .height(height.dp)
                            .clip(RoundedCornerShape(4.dp))
                            .background(
                                // Gradient effect — top pe bright, bottom pe dim
                                Brush.verticalGradient(
                                    colors = listOf(
                                        color,
                                        color.copy(alpha = 0.4f)
                                    )
                                )
                            )
                    )
                }
            }
        }

        Spacer(Modifier.height(12.dp))

        // Recording indicator dots
        Row(
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalAlignment     = Alignment.CenterVertically
        ) {
            // Blinking red dot
            val dotAlpha by infiniteTransition.animateFloat(
                initialValue  = 1f,
                targetValue   = 0.2f,
                animationSpec = infiniteRepeatable(tween(600), RepeatMode.Reverse),
                label         = "dot_alpha"
            )
            Box(
                modifier = Modifier
                    .size(8.dp)
                    .clip(CircleShape)
                    .background(Error.copy(alpha = dotAlpha))
            )
            Text(
                "Listening... speak clearly",
                style = MaterialTheme.typography.bodyMedium,
                color = Slate700
            )
        }
    }
}
@Composable
private fun MicButton(isRecording: Boolean, onClick: () -> Unit) {
    // Infinite pulse animation sirf recording ke waqt
    val infiniteTransition = rememberInfiniteTransition(label = "pulse")
    val pulseScale by infiniteTransition.animateFloat(
        initialValue  = 1f,
        targetValue   = if (isRecording) 1.3f else 1f,
        animationSpec = infiniteRepeatable(
            animation  = tween(800, easing = EaseInOutSine),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulse_scale"
    )

    Box(contentAlignment = Alignment.Center) {
        // Pulsing outer ring
        if (isRecording) {
            Box(
                modifier = Modifier
                    .size(100.dp)
                    .scale(pulseScale)
                    .clip(CircleShape)
                    .background(Error.copy(alpha = 0.2f))
            )
        }

        // Main mic button
        Box(
            modifier = Modifier
                .size(80.dp)
                .clip(CircleShape)
                .background(if (isRecording) Error else Indigo600)
                .then(
                    if (!isRecording) Modifier.clickable { onClick() }
                    else Modifier
                ),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector        = if (isRecording) Icons.Outlined.Stop else Icons.Outlined.Mic,
                contentDescription = if (isRecording) "Stop" else "Start recording",
                tint               = Color.White,
                modifier           = Modifier.size(36.dp)
            )
        }
    }
}

// Score display — 3 metrics animated
@Composable
private fun ScoreDisplay(
    result: com.example.fluentoapp.data.remote.dto.PronunciationScoreData
) {
    Column(
        modifier            = Modifier
            .fillMaxWidth()
            .padding(horizontal = 24.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Overall score — bada number
        val overallAnim by animateIntAsState(
            targetValue   = result.overallScore,
            animationSpec = tween(1000),
            label         = "overall"
        )

        val overallColor = when {
            result.overallScore >= 80 -> Success
            result.overallScore >= 50 -> Coral500
            else                       -> Error
        }

        Text(
            text  = "$overallAnim%",
            style = MaterialTheme.typography.displayLarge,
            color = overallColor
        )
        Text(
            text  = when {
                result.overallScore >= 80 -> "Excellent! 🏆"
                result.overallScore >= 50 -> "Good job! 👍"
                else                       -> "Keep practicing! 💪"
            },
            style = MaterialTheme.typography.titleLarge,
            color = Slate700
        )

        Spacer(Modifier.height(24.dp))

        // 3 detailed scores row
        Row(
            modifier              = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceEvenly
        ) {
            ScoreChip("Accuracy",     result.accuracyScore,     Indigo600)
            ScoreChip("Fluency",      result.fluencyScore,      Coral500)
            ScoreChip("Completeness", result.completenessScore, Success)
        }

        Spacer(Modifier.height(16.dp))

        // XP earned
        if (result.xpEarned > 0) {
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(12.dp))
                    .background(Indigo50)
                    .padding(horizontal = 16.dp, vertical = 8.dp)
            ) {
                Text(
                    "+${result.xpEarned} XP earned ⭐",
                    style = MaterialTheme.typography.titleLarge,
                    color = Indigo600
                )
            }
        }
    }
}

@Composable
private fun ScoreChip(label: String, score: Int, color: Color) {
    val animScore by animateIntAsState(
        targetValue   = score,
        animationSpec = tween(800),
        label         = label
    )

    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Box(
            modifier = Modifier
                .size(64.dp)
                .clip(CircleShape)
                .background(color.copy(alpha = 0.1f))
                .border(2.dp, color.copy(alpha = 0.4f), CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text  = "$animScore",
                style = MaterialTheme.typography.titleLarge,
                color = color
            )
        }
        Spacer(Modifier.height(4.dp))
        Text(label, style = MaterialTheme.typography.bodyMedium, color = Slate400)
    }
}