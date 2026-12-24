package com.example.androidai.crorepati

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.androidai.Safety.getSafeModel
import com.example.androidai.Safety.toAiError
import com.example.androidai.Safety.withRetry
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

sealed interface QuizScreenState {
    object Topic : QuizScreenState
    object Question : QuizScreenState
    object Result : QuizScreenState
}

data class CrorepatiUiState(
    val currentScreen: QuizScreenState = QuizScreenState.Topic,
    val selectedTopic: String = "Space",
    val customTopicInput: String = "",
    val difficultyLevel: Int = 5,
    val isLoadingQuestions: Boolean = false,
    val errorMessage: String? = null,
    val currentQuestionIndex: Int = 0,
    val questions: List<Question> = emptyList(),
    val selectedOptionIndex: Int? = null,
    val isAnswerConfirmed: Boolean = false,
    val isFiftyFiftyUsed: Boolean = false,
    val isAskAiUsed: Boolean = false,
    val isAskingAiLoading: Boolean = false,
    val disabledOptionIndices: Set<Int> = emptySet(),
    val aiAdvice: String? = null,
    val isGameOver: Boolean = false,
    val isGameWon: Boolean = false,
    val wonAmount: String = "₹0",
    val reportedMessage: String? = null
)

val presetTopics = listOf(
    "Cricket", "Bollywood", "Space", "Indian history", "Food", "Geography"
)

val previewQuestions = listOf(
    Question(
        question = "Which is the closest planet to the Sun in our Solar System?",
        options = listOf("Venus", "Earth", "Mercury", "Mars"),
        answer = 2,
        explanation = "Mercury is the smallest and closest planet to the Sun.",
        level = "easy"
    ),
    Question(
        question = "What is the name of India's first lunar mission launched in 2008?",
        options = listOf("Mangalyaan", "Chandrayaan-1", "Aditya-L1", "Gaganyaan"),
        answer = 1,
        explanation = "Chandrayaan-1 was India's first mission to the Moon, launched by ISRO in October 2008.",
        level = "medium"
    )
)

val previewCrorepatiUiState = CrorepatiUiState(
    currentScreen = QuizScreenState.Topic,
    selectedTopic = "Space",
    questions = previewQuestions
)

class QuizViewModel : ViewModel() {
    private val _uiState = MutableStateFlow(CrorepatiUiState())
    val uiState: StateFlow<CrorepatiUiState> = _uiState.asStateFlow()

    private val hintModel = getSafeModel("gemini-3.5-flash")

    private val reportedQuestions = mutableListOf<Pair<String, Question>>()

    fun setTopic(topic: String) {
        _uiState.value = _uiState.value.copy(
            selectedTopic = topic,
            customTopicInput = "",
            errorMessage = null
        )
    }

    fun setCustomTopic(customTopic: String) {
        _uiState.value = _uiState.value.copy(
            customTopicInput = customTopic,
            errorMessage = null
        )
    }

    fun setDifficultyLevel(level: Int) {
        _uiState.value = _uiState.value.copy(
            difficultyLevel = level.coerceIn(1, 10)
        )
    }

    fun start(topicInput: String? = null) {
        val activeTopic = topicInput ?: if (_uiState.value.customTopicInput.isNotBlank()) {
            _uiState.value.customTopicInput
        } else {
            _uiState.value.selectedTopic
        }

        if (activeTopic.isBlank()) return

        val difficulty = _uiState.value.difficultyLevel

        _uiState.value = _uiState.value.copy(
            isLoadingQuestions = true,
            errorMessage = null,
            reportedMessage = null
        )

        viewModelScope.launch {
            try {
                val generatedQuestions = newGame(activeTopic, difficulty)
                if (generatedQuestions != null && generatedQuestions.size >= 10) {
                    _uiState.value = _uiState.value.copy(
                        currentScreen = QuizScreenState.Question,
                        isLoadingQuestions = false,
                        currentQuestionIndex = 0,
                        questions = generatedQuestions,
                        selectedOptionIndex = null,
                        isAnswerConfirmed = false,
                        isFiftyFiftyUsed = false,
                        isAskAiUsed = false,
                        disabledOptionIndices = emptySet(),
                        aiAdvice = null,
                        isGameOver = false,
                        isGameWon = false,
                        wonAmount = "₹0"
                    )
                } else {
                    _uiState.value = _uiState.value.copy(
                        isLoadingQuestions = false,
                        errorMessage = "Those questions didn't pass our checks. Try again."
                    )
                }
            } catch (e: Throwable) {
                _uiState.value = _uiState.value.copy(
                    isLoadingQuestions = false,
                    errorMessage = e.toAiError().message
                )
            }
        }
    }

    fun selectOption(index: Int) {
        if (_uiState.value.isAnswerConfirmed) return
        _uiState.value = _uiState.value.copy(
            selectedOptionIndex = index,
            isAnswerConfirmed = true
        )
    }

    fun nextQuestionOrFinish() {
        val state = _uiState.value
        val currentQ = state.questions.getOrNull(state.currentQuestionIndex) ?: return
        val selectedIdx = state.selectedOptionIndex ?: return

        val isCorrect = selectedIdx == currentQ.answer
        if (isCorrect) {
            if (state.currentQuestionIndex == 9) {
                // Question 10 passed - Wins ₹1 crore!
                _uiState.value = state.copy(
                    currentScreen = QuizScreenState.Result,
                    isGameOver = true,
                    isGameWon = true,
                    wonAmount = "₹1 crore"
                )
            } else {
                // Move up the ladder
                _uiState.value = state.copy(
                    currentQuestionIndex = state.currentQuestionIndex + 1,
                    selectedOptionIndex = null,
                    isAnswerConfirmed = false,
                    disabledOptionIndices = emptySet(),
                    aiAdvice = null
                )
            }
        } else {
            // Wrong answer - End game
            val safePrizeIndex = state.currentQuestionIndex - 1
            val achievedPrize = if (safePrizeIndex >= 0) prizes[safePrizeIndex] else "₹0"
            _uiState.value = state.copy(
                currentScreen = QuizScreenState.Result,
                isGameOver = true,
                isGameWon = false,
                wonAmount = achievedPrize
            )
        }
    }

    fun useFiftyFifty() {
        val state = _uiState.value
        if (state.isFiftyFiftyUsed || state.isAnswerConfirmed) return
        val currentQ = state.questions.getOrNull(state.currentQuestionIndex) ?: return

        val disabled = currentQ.fiftyFifty()
        _uiState.value = state.copy(
            isFiftyFiftyUsed = true,
            disabledOptionIndices = disabled
        )
    }

    fun useAskAi() {
        val state = _uiState.value
        if (state.isAskAiUsed || state.isAskingAiLoading || state.isAnswerConfirmed) return
        val currentQ = state.questions.getOrNull(state.currentQuestionIndex) ?: return

        _uiState.value = state.copy(isAskingAiLoading = true)

        viewModelScope.launch {
            val correctAnswerText = currentQ.options.getOrElse(currentQ.answer) { "" }
            try {
                val prompt = """
                You are a smart TV quiz show lifeline assistant.
                Question: "${currentQ.question}"
                Options: ${currentQ.options.joinToString(", ")}
                Correct Answer: "$correctAnswerText"
                Explanation Context: "${currentQ.explanation}"
                
                Give a helpful 1-sentence hint guiding the player toward the correct answer.
                CRITICAL: Do NOT mention the exact word "$correctAnswerText" or state the answer letter directly.
                """.trimIndent()

                val hint = withRetry {
                    hintModel.generateContent(prompt).text?.trim()
                }
                val adviceStr = if (!hint.isNullOrBlank()) {
                    "AI Hint: $hint"
                } else {
                    "AI Hint: ${currentQ.explanation}"
                }

                _uiState.value = _uiState.value.copy(
                    isAskAiUsed = true,
                    isAskingAiLoading = false,
                    aiAdvice = adviceStr
                )
            } catch (_: Throwable) {
                // Smart contextual fallback based on explanation
                val fallbackHint = if (currentQ.explanation.isNotBlank()) {
                    "AI Hint: ${currentQ.explanation}"
                } else {
                    val wrongOpt = currentQ.options.filterIndexed { idx, _ -> idx != currentQ.answer }.randomOrNull() ?: ""
                    "AI Hint: Note that '$wrongOpt' is unlikely to be correct."
                }
                _uiState.value = _uiState.value.copy(
                    isAskAiUsed = true,
                    isAskingAiLoading = false,
                    aiAdvice = fallbackHint
                )
            }
        }
    }

    fun reportWrongAnswer() {
        val state = _uiState.value
        val topic = if (state.customTopicInput.isNotBlank()) state.customTopicInput else state.selectedTopic
        val currentQ = state.questions.getOrNull(state.currentQuestionIndex) ?: return

        reportedQuestions.add(Pair(topic, currentQ))
        _uiState.value = state.copy(
            reportedMessage = "Thank you! Question reported for review."
        )
    }

    fun resetToTopic() {
        _uiState.value = CrorepatiUiState()
    }
}

fun getShareText(wonAmount: String, topic: String): String {
    return """
I reached $wonAmount on my AI Crorepati 💰
Topic: $topic
Can you beat me?
#31DaysOfAndroidAI
""".trimIndent()
}
