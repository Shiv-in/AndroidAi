package com.example.androidai.crorepati

import android.content.Intent
import android.content.res.Configuration
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlin.math.roundToInt

@Composable
fun CrorepatiContainer(
    vm: QuizViewModel = remember { QuizViewModel() }
) {
    val state by vm.uiState.collectAsState()

    CrorepatiTheme {
        Surface(
            modifier = Modifier.fillMaxSize(),
            color = MaterialTheme.colorScheme.background
        ) {
            when (state.currentScreen) {
                QuizScreenState.Topic -> TopicSetupScreen(
                    state = state,
                    onTopicSelected = { vm.setTopic(it) },
                    onCustomTopicChanged = { vm.setCustomTopic(it) },
                    onDifficultyChanged = { vm.setDifficultyLevel(it) },
                    onStartClick = { vm.start() },
                    onRetryClick = { vm.start() }
                )
                QuizScreenState.Question -> QuestionPlayScreen(
                    state = state,
                    onOptionClick = { index -> vm.selectOption(index) },
                    onNextClick = { vm.nextQuestionOrFinish() },
                    onFiftyFiftyClick = { vm.useFiftyFifty() },
                    onAskAiClick = { vm.useAskAi() },
                    onReportClick = { vm.reportWrongAnswer() }
                )
                QuizScreenState.Result -> ResultScreen(
                    state = state,
                    onPlayAgainClick = { vm.resetToTopic() }
                )
            }
        }
    }
}

// -------------------------------------------------------------
// SCREEN 1: TOPIC SETUP
// -------------------------------------------------------------
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun TopicSetupScreen(
    state: CrorepatiUiState,
    onTopicSelected: (String) -> Unit,
    onCustomTopicChanged: (String) -> Unit,
    onDifficultyChanged: (Int) -> Unit,
    onStartClick: () -> Unit,
    onRetryClick: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .safeDrawingPadding()
            .imePadding()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Header Card
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            elevation = CardDefaults.cardElevation(0.dp)
        ) {
            Column(modifier = Modifier.padding(20.dp)) {
                Text(
                    text = "AI Crorepati",
                    style = MaterialTheme.typography.headlineMedium.copy(fontSize = 28.sp),
                    fontWeight = FontWeight.Bold,
                    color = GoldColor
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "Pick any topic & hardness level. The AI writes custom questions.",
                    style = MaterialTheme.typography.bodyMedium.copy(fontSize = 16.sp),
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        // Preset Topics & Custom Input Card
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            elevation = CardDefaults.cardElevation(0.dp)
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = "Preset Topics",
                    style = MaterialTheme.typography.titleMedium.copy(fontSize = 18.sp),
                    fontWeight = FontWeight.Bold
                )

                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    presetTopics.forEach { topic ->
                        val isSelected = state.selectedTopic == topic && state.customTopicInput.isBlank()
                        FilterChip(
                            selected = isSelected,
                            onClick = { onTopicSelected(topic) },
                            label = { Text(topic, fontSize = 16.sp) },
                            modifier = Modifier.heightIn(min = 48.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(4.dp))

                OutlinedTextField(
                    value = state.customTopicInput,
                    onValueChange = onCustomTopicChanged,
                    label = { Text("Or type your own", fontSize = 16.sp) },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    textStyle = MaterialTheme.typography.bodyMedium.copy(fontSize = 16.sp)
                )
            }
        }

        // Hardness / Difficulty Level Slider (1 to 10) - Placed under "Or type your own"
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            elevation = CardDefaults.cardElevation(0.dp)
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                val levelDesc = when (state.difficultyLevel) {
                    in 1..3 -> "Easy"
                    in 4..6 -> "Medium"
                    in 7..8 -> "Hard"
                    else -> "Master"
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Hardness Level",
                        style = MaterialTheme.typography.titleMedium.copy(fontSize = 18.sp),
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "${state.difficultyLevel} / 10 ($levelDesc)",
                        style = MaterialTheme.typography.bodyMedium.copy(fontSize = 15.sp),
                        fontWeight = FontWeight.Bold,
                        color = GoldColor
                    )
                }

                Slider(
                    value = state.difficultyLevel.toFloat(),
                    onValueChange = { onDifficultyChanged(it.roundToInt()) },
                    valueRange = 1f..10f,
                    steps = 8,
                    colors = SliderDefaults.colors(
                        thumbColor = GoldColor,
                        activeTrackColor = GoldColor,
                        inactiveTrackColor = MaterialTheme.colorScheme.surfaceVariant
                    )
                )
            }
        }

        if (state.errorMessage != null) {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.errorContainer)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = state.errorMessage,
                        style = MaterialTheme.typography.bodyMedium.copy(fontSize = 14.sp),
                        color = MaterialTheme.colorScheme.onErrorContainer,
                        modifier = Modifier.weight(1f)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Button(
                        onClick = onRetryClick,
                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)
                    ) {
                        Text("Retry", fontSize = 14.sp)
                    }
                }
            }
        }

        Spacer(modifier = Modifier.weight(1f))

        val activeTopic = if (state.customTopicInput.isNotBlank()) state.customTopicInput else state.selectedTopic
        Button(
            onClick = onStartClick,
            enabled = activeTopic.isNotBlank() && !state.isLoadingQuestions,
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp),
            shape = RoundedCornerShape(16.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = GoldColor,
                contentColor = Color(0xFF0B1D3A)
            )
        ) {
            Text(
                text = if (state.isLoadingQuestions) "Writing Level ${state.difficultyLevel} questions…" else "Start the game",
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

// -------------------------------------------------------------
// SCREEN 2: QUESTION PLAY
// -------------------------------------------------------------
@Composable
fun QuestionPlayScreen(
    state: CrorepatiUiState,
    onOptionClick: (Int) -> Unit,
    onNextClick: () -> Unit,
    onFiftyFiftyClick: () -> Unit,
    onAskAiClick: () -> Unit,
    onReportClick: () -> Unit
) {
    val currentQ = state.questions.getOrNull(state.currentQuestionIndex) ?: previewQuestions[0]
    val currentPrize = prizes.getOrElse(state.currentQuestionIndex) { "₹1,000" }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .safeDrawingPadding()
            .imePadding()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Prize & Step Ladder Header
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            elevation = CardDefaults.cardElevation(0.dp)
        ) {
            Column(
                modifier = Modifier.padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Question ${state.currentQuestionIndex + 1} for $currentPrize",
                        style = MaterialTheme.typography.titleMedium.copy(fontSize = 17.sp),
                        fontWeight = FontWeight.Bold,
                        color = GoldColor
                    )
                }

                // 10-Step Slim Ladder
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(3.dp)
                ) {
                    for (step in 0 until 10) {
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .height(6.dp)
                                .clip(RoundedCornerShape(3.dp))
                                .background(
                                    if (step <= state.currentQuestionIndex) GoldColor
                                    else MaterialTheme.colorScheme.surfaceVariant
                                )
                        )
                    }
                }
            }
        }

        // Lifelines Row
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            OutlinedButton(
                onClick = onFiftyFiftyClick,
                enabled = !state.isFiftyFiftyUsed && !state.isAnswerConfirmed,
                modifier = Modifier
                    .weight(1f)
                    .height(48.dp),
                shape = RoundedCornerShape(12.dp)
            ) {
                Text(
                    text = if (state.isFiftyFiftyUsed) "50:50 (Used)" else "Lifeline: 50:50",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold
                )
            }

            OutlinedButton(
                onClick = onAskAiClick,
                enabled = !state.isAskAiUsed && !state.isAskingAiLoading && !state.isAnswerConfirmed,
                modifier = Modifier
                    .weight(1f)
                    .height(48.dp),
                shape = RoundedCornerShape(12.dp)
            ) {
                Text(
                    text = when {
                        state.isAskingAiLoading -> "Asking AI..."
                        state.isAskAiUsed -> "Ask AI (Used)"
                        else -> "Ask the AI"
                    },
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }

        // AI Advice Hint Card
        if (state.aiAdvice != null) {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)
            ) {
                Text(
                    text = state.aiAdvice,
                    style = MaterialTheme.typography.bodyMedium.copy(fontSize = 14.sp),
                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                    modifier = Modifier.padding(12.dp)
                )
            }
        }

        // Large Question Card
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            elevation = CardDefaults.cardElevation(0.dp)
        ) {
            Text(
                text = currentQ.question,
                style = MaterialTheme.typography.titleMedium.copy(fontSize = 18.sp),
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.padding(20.dp)
            )
        }

        // Four Options A-D
        val optionLetters = listOf("A", "B", "C", "D")
        currentQ.options.forEachIndexed { index, optionText ->
            val isDisabled = state.disabledOptionIndices.contains(index)
            val isSelected = state.selectedOptionIndex == index
            val isCorrect = index == currentQ.answer

            val containerColor = when {
                state.isAnswerConfirmed && isCorrect -> CorrectColor
                state.isAnswerConfirmed && isSelected && !isCorrect -> WrongColor
                isSelected -> MaterialTheme.colorScheme.primaryContainer
                else -> MaterialTheme.colorScheme.surface
            }

            val textColor = when {
                state.isAnswerConfirmed && (isCorrect || isSelected) -> Color.White
                isDisabled -> MaterialTheme.colorScheme.onSurface.copy(alpha = 0.38f)
                else -> MaterialTheme.colorScheme.onSurface
            }

            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 52.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .clickable(enabled = !isDisabled && !state.isAnswerConfirmed) {
                        onOptionClick(index)
                    },
                shape = RoundedCornerShape(16.dp),
                border = BorderStroke(
                    1.dp,
                    if (isSelected) GoldColor else MaterialTheme.colorScheme.outline
                ),
                colors = CardDefaults.cardColors(containerColor = containerColor),
                elevation = CardDefaults.cardElevation(0.dp)
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(32.dp)
                            .clip(CircleShape)
                            .background(GoldColor),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = optionLetters.getOrElse(index) { "" },
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF0B1D3A),
                            fontSize = 16.sp
                        )
                    }

                    Text(
                        text = optionText,
                        style = MaterialTheme.typography.bodyMedium.copy(fontSize = 16.sp),
                        fontWeight = if (isSelected || (state.isAnswerConfirmed && isCorrect)) FontWeight.Bold else FontWeight.Normal,
                        color = textColor,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }

        // Action Button or Next Question
        if (state.isAnswerConfirmed) {
            Button(
                onClick = onNextClick,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp),
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(containerColor = GoldColor, contentColor = Color(0xFF0B1D3A))
            ) {
                Text(
                    text = if (state.selectedOptionIndex == currentQ.answer) "Next Question →" else "See Result",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }

        Spacer(modifier = Modifier.weight(1f))

        // Report wrong answer button
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.Center
        ) {
            TextButton(onClick = onReportClick) {
                Text(
                    text = state.reportedMessage ?: "Report a wrong answer",
                    fontSize = 14.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

// -------------------------------------------------------------
// SCREEN 3: RESULT
// -------------------------------------------------------------
@Composable
fun ResultScreen(
    state: CrorepatiUiState,
    onPlayAgainClick: () -> Unit
) {
    val topic = if (state.customTopicInput.isNotBlank()) state.customTopicInput else state.selectedTopic
    val lastQ = state.questions.getOrNull(state.currentQuestionIndex) ?: previewQuestions[0]
    val context = LocalContext.current

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .safeDrawingPadding()
            .imePadding()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Result Prize Header
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            elevation = CardDefaults.cardElevation(0.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = if (state.isGameWon) "CONGRATULATIONS!" else "GAME OVER",
                    style = MaterialTheme.typography.titleMedium.copy(fontSize = 16.sp),
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "You won ${state.wonAmount}",
                    fontSize = 36.sp,
                    fontWeight = FontWeight.Black,
                    color = GoldColor,
                    textAlign = TextAlign.Center
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "Topic: $topic (Level ${state.difficultyLevel})",
                    style = MaterialTheme.typography.bodyMedium.copy(fontSize = 16.sp),
                    color = MaterialTheme.colorScheme.onSurface
                )
            }
        }

        // Loss Details if Game Over
        if (!state.isGameWon) {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                elevation = CardDefaults.cardElevation(0.dp)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = "Question Review",
                        style = MaterialTheme.typography.titleSmall.copy(fontSize = 14.sp),
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.error
                    )

                    Text(
                        text = lastQ.question,
                        style = MaterialTheme.typography.bodyMedium.copy(fontSize = 16.sp),
                        fontWeight = FontWeight.Bold
                    )

                    HorizontalDivider(color = MaterialTheme.colorScheme.outline)

                    Column {
                        Text(
                            text = "Right Answer:",
                            style = MaterialTheme.typography.labelMedium.copy(fontSize = 13.sp),
                            color = CorrectColor,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = lastQ.options.getOrElse(lastQ.answer) { "" },
                            style = MaterialTheme.typography.bodyMedium.copy(fontSize = 16.sp),
                            fontWeight = FontWeight.Bold
                        )
                    }

                    Column {
                        Text(
                            text = "Explanation:",
                            style = MaterialTheme.typography.labelMedium.copy(fontSize = 13.sp),
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            text = lastQ.explanation,
                            style = MaterialTheme.typography.bodyMedium.copy(fontSize = 15.sp)
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.weight(1f))

        // Action Buttons
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            OutlinedButton(
                onClick = {
                    val shareText = getShareText(state.wonAmount, "$topic (Level ${state.difficultyLevel})")
                    val shareIntent = Intent(Intent.ACTION_SEND).apply {
                        type = "text/plain"
                        putExtra(Intent.EXTRA_TEXT, shareText)
                    }
                    context.startActivity(Intent.createChooser(shareIntent, "Share Result"))
                },
                modifier = Modifier
                    .weight(1f)
                    .height(52.dp),
                shape = RoundedCornerShape(16.dp)
            ) {
                Text("Share", fontSize = 16.sp, fontWeight = FontWeight.Bold)
            }

            Button(
                onClick = onPlayAgainClick,
                modifier = Modifier
                    .weight(1f)
                    .height(52.dp),
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(containerColor = GoldColor, contentColor = Color(0xFF0B1D3A))
            ) {
                Text("Play again", fontSize = 16.sp, fontWeight = FontWeight.Bold)
            }
        }
    }
}

// -------------------------------------------------------------
// PREVIEWS (LIGHT & DARK MODE)
// -------------------------------------------------------------
@Preview(name = "Topic - Light", showBackground = true)
@Preview(name = "Topic - Dark", uiMode = Configuration.UI_MODE_NIGHT_YES, showBackground = true)
@Composable
fun PreviewTopicSetupScreen() {
    CrorepatiTheme {
        Surface {
            TopicSetupScreen(
                state = previewCrorepatiUiState,
                onTopicSelected = {},
                onCustomTopicChanged = {},
                onDifficultyChanged = {},
                onStartClick = {},
                onRetryClick = {}
            )
        }
    }
}

@Preview(name = "Question - Light", showBackground = true)
@Preview(name = "Question - Dark", uiMode = Configuration.UI_MODE_NIGHT_YES, showBackground = true)
@Composable
fun PreviewQuestionPlayScreen() {
    CrorepatiTheme {
        Surface {
            QuestionPlayScreen(
                state = previewCrorepatiUiState.copy(currentScreen = QuizScreenState.Question),
                onOptionClick = {},
                onNextClick = {},
                onFiftyFiftyClick = {},
                onAskAiClick = {},
                onReportClick = {}
            )
        }
    }
}

@Preview(name = "Result - Light", showBackground = true)
@Preview(name = "Result - Dark", uiMode = Configuration.UI_MODE_NIGHT_YES, showBackground = true)
@Composable
fun PreviewResultScreen() {
    CrorepatiTheme {
        Surface {
            ResultScreen(
                state = previewCrorepatiUiState.copy(currentScreen = QuizScreenState.Result),
                onPlayAgainClick = {}
            )
        }
    }
}
