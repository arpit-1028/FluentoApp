package com.example.fluentoapp.ui.screens.quiz

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.fluentoapp.data.local.TokenDataStore
import com.example.fluentoapp.data.repository.QuizRepository
import com.example.fluentoapp.ui.components.FluentoButton
import com.example.fluentoapp.ui.theme.*
import com.example.fluentoapp.viewmodel.QuizViewModel
import com.example.fluentoapp.viewmodel.QuizViewModelFactory

@Composable
fun QuizScreen(
    level:    String,
    onBack:   () -> Unit,
    onFinish: () -> Unit
) {
    val context = LocalContext.current
    val viewModel: QuizViewModel = viewModel(
        factory = QuizViewModelFactory(
            QuizRepository(TokenDataStore(context))
        )
    )

    val uiState by viewModel.uiState.collectAsState()

    // Screen open hote hi questions load karo
    LaunchedEffect(level) { viewModel.loadQuestions(level) }

    // Quiz complete hone pe result screen dikhao
    if (uiState.isQuizComplete) {
        ResultScreen(
            correct    = uiState.correctCount,
            total      = uiState.questions.size,
            percentage = uiState.percentage,
            xpEarned   = uiState.xpEarned,
            onRestart  = { viewModel.restartQuiz() },
            onHome     = onFinish
        )
        return // baaki UI mat render karo
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Background)
    ) {
        // Top bar — progress aur back button
        QuizTopBar(
            currentIndex = uiState.currentIndex,
            total        = uiState.questions.size,
            onBack       = onBack
        )

        if (uiState.isLoading) {
            // Loading state
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator(color = Indigo600)
            }
        } else {
            val question = viewModel.currentQuestion

            if (question != null) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 24.dp),
                    verticalArrangement = Arrangement.SpaceBetween
                ) {
                    Column {
                        Spacer(Modifier.height(32.dp))

                        // Question card — Hindi word/phrase
                        Card(
                            modifier  = Modifier.fillMaxWidth(),
                            shape     = RoundedCornerShape(24.dp),
                            colors    = CardDefaults.cardColors(containerColor = Indigo50),
                            elevation = CardDefaults.cardElevation(0.dp)
                        ) {
                            Column(
                                modifier            = Modifier
                                    .fillMaxWidth()
                                    .padding(32.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Text(
                                    text  = "Translate to English",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = Slate400
                                )
                                Spacer(Modifier.height(16.dp))
                                // AnimatedContent — question change hone pe smooth transition
                                AnimatedContent(
                                    targetState  = question.hindi,
                                    transitionSpec = {
                                        fadeIn(tween(300)) togetherWith fadeOut(tween(300))
                                    },
                                    label = "question_text"
                                ) { hindi ->
                                    Text(
                                        text      = hindi,
                                        style     = MaterialTheme.typography.headlineLarge,
                                        color     = Slate900,
                                        textAlign = TextAlign.Center
                                    )
                                }
                            }
                        }

                        Spacer(Modifier.height(32.dp))

                        // 4 MCQ Option buttons
                        question.options.forEachIndexed { index, option ->
                            OptionButton(
                                text           = option,
                                state          = getOptionState(
                                    option         = option,
                                    selected       = uiState.selectedAnswer,
                                    correct        = question.correctAnswer,
                                    isLocked       = uiState.isAnswerLocked
                                ),
                                onClick        = { viewModel.selectAnswer(option) },
                                modifier       = Modifier.padding(bottom = 12.dp)
                            )
                        }
                    }

                    // Next button — sirf answer select hone ke baad dikhao
                    AnimatedVisibility(
                        visible = uiState.isAnswerLocked,
                        enter   = fadeIn() + slideInVertically { 40 }
                    ) {
                        FluentoButton(
                            text     = if (uiState.currentIndex == uiState.questions.size - 1)
                                "See Results 🎉" else "Next Question →",
                            onClick  = { viewModel.nextQuestion() },
                            modifier = Modifier.padding(bottom = 32.dp)
                        )
                    }
                }
            }
        }
    }
}

// Option ka color state — correct/wrong/neutral
enum class OptionState { NEUTRAL, SELECTED_CORRECT, SELECTED_WRONG, CORRECT_UNSELECTED }

fun getOptionState(
    option:   String,
    selected: String?,
    correct:  String,
    isLocked: Boolean
): OptionState {
    if (!isLocked) return OptionState.NEUTRAL
    return when {
        option == correct && selected == option -> OptionState.SELECTED_CORRECT
        option == selected && selected != correct -> OptionState.SELECTED_WRONG
        option == correct -> OptionState.CORRECT_UNSELECTED // correct answer highlight karo
        else -> OptionState.NEUTRAL
    }
}

@Composable
private fun OptionButton(
    text:     String,
    state:    OptionState,
    onClick:  () -> Unit,
    modifier: Modifier = Modifier
) {
    // Color state ke hisaab se change hota hai
    val bgColor = when (state) {
        OptionState.SELECTED_CORRECT   -> Success.copy(alpha = 0.12f)
        OptionState.SELECTED_WRONG     -> Error.copy(alpha = 0.12f)
        OptionState.CORRECT_UNSELECTED -> Success.copy(alpha = 0.08f)
        OptionState.NEUTRAL            -> Color.White
    }
    val borderColor = when (state) {
        OptionState.SELECTED_CORRECT   -> Success
        OptionState.SELECTED_WRONG     -> Error
        OptionState.CORRECT_UNSELECTED -> Success
        OptionState.NEUTRAL            -> Slate100
    }
    val textColor = when (state) {
        OptionState.SELECTED_CORRECT   -> Success
        OptionState.SELECTED_WRONG     -> Error
        OptionState.CORRECT_UNSELECTED -> Success
        OptionState.NEUTRAL            -> Slate900
    }
    val emoji = when (state) {
        OptionState.SELECTED_CORRECT   -> " ✓"
        OptionState.SELECTED_WRONG     -> " ✗"
        OptionState.CORRECT_UNSELECTED -> " ✓"
        OptionState.NEUTRAL            -> ""
    }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(bgColor)
            .border(1.5.dp, borderColor, RoundedCornerShape(16.dp))
            .clickable(enabled = state == OptionState.NEUTRAL) { onClick() }
            .padding(horizontal = 20.dp, vertical = 16.dp)
    ) {
        Text(
            text  = text + emoji,
            style = MaterialTheme.typography.titleLarge,
            color = textColor
        )
    }
}

@Composable
private fun QuizTopBar(
    currentIndex: Int,
    total:        Int,
    onBack:       () -> Unit
) {
    // Progress — 0.0 to 1.0
    val progress by animateFloatAsState(
        targetValue  = if (total > 0) (currentIndex + 1).toFloat() / total else 0f,
        animationSpec = tween(500),
        label        = "progress"
    )

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(Color.White)
            .padding(horizontal = 16.dp, vertical = 8.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onBack) {
                Icon(Icons.Outlined.ArrowBack, contentDescription = "Back", tint = Slate700)
            }
            Spacer(Modifier.width(8.dp))
            Text(
                text  = "${currentIndex + 1} / $total",
                style = MaterialTheme.typography.bodyMedium,
                color = Slate400
            )
            Spacer(Modifier.weight(1f))
        }

        // Animated progress bar
        LinearProgressIndicator(
            progress         = { progress },
            modifier         = Modifier
                .fillMaxWidth()
                .height(6.dp)
                .clip(RoundedCornerShape(3.dp)),
            color            = Indigo600,
            trackColor       = Indigo100
        )
        Spacer(Modifier.height(8.dp))
    }
}