package com.example.androidai.interview

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.androidai.Safety.toAiError
import com.google.firebase.ai.type.GenerateContentResponse
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.util.Locale

enum class InterviewTopic(val label: String) {
    COMPOSE("Compose"),
    COROUTINES("Coroutines"),
    ARCHITECTURE("Architecture"),
    PERFORMANCE("Performance"),
    TESTING("Testing")
}

enum class InterviewLevel(val label: String) {
    JUNIOR("Junior"),
    MID("Mid"),
    SENIOR("Senior")
}

enum class MessageSender {
    INTERVIEWER,
    USER
}

data class InterviewMessage(
    val id: String,
    val sender: MessageSender,
    val text: String
)

data class TokenBarItem(
    val tokens: Int
)

data class ParsedScorecard(
    val score: Int? = null,
    val strongest: String? = null,
    val weakest: String? = null,
    val studyNext: String? = null,
    val rawText: String = "",
    val inputTokens: Int = 0,
    val outputTokens: Int = 0,
    val costUsd: Double = 0.0
)

sealed interface InterviewScreen {
    object Setup : InterviewScreen
    object Interview : InterviewScreen
    object Scorecard : InterviewScreen
}

data class MockInterviewUiState(
    val currentScreen: InterviewScreen = InterviewScreen.Setup,
    val selectedTopic: InterviewTopic = InterviewTopic.COROUTINES,
    val selectedLevel: InterviewLevel = InterviewLevel.MID,
    val questionNumber: Int = 1,
    val totalQuestions: Int = 5,
    val totalInputTokens: Int = 0,
    val totalOutputTokens: Int = 0,
    val totalCostUsd: Double = 0.0,
    val tokenBars: List<TokenBarItem> = emptyList(),
    val messages: List<InterviewMessage> = emptyList(),
    val isWaitingForReply: Boolean = false,
    val currentAnswerInput: String = "",
    val error: String? = null,
    val fullMemoryScorecard: ParsedScorecard? = null,
    val last3MemoryScorecard: ParsedScorecard? = null
)

val previewMessages = listOf(
    InterviewMessage(
        id = "1",
        sender = MessageSender.INTERVIEWER,
        text = "Welcome! Question 1: What is the main difference between launch and async in Kotlin Coroutines?"
    ),
    InterviewMessage(
        id = "2",
        sender = MessageSender.USER,
        text = "Answer 1 of 5: launch returns a Job and does not return a result, whereas async returns a Deferred<T> which can await a value."
    ),
    InterviewMessage(
        id = "3",
        sender = MessageSender.INTERVIEWER,
        text = "Good. Question 2: What happens if an exception is thrown inside a launch block without a handler?"
    )
)

val previewUiState = MockInterviewUiState(
    currentScreen = InterviewScreen.Setup,
    selectedTopic = InterviewTopic.COROUTINES,
    selectedLevel = InterviewLevel.MID,
    questionNumber = 3,
    totalQuestions = 5,
    totalInputTokens = 1240,
    totalCostUsd = 0.0009,
    tokenBars = listOf(TokenBarItem(300), TokenBarItem(450), TokenBarItem(490)),
    messages = previewMessages,
    fullMemoryScorecard = ParsedScorecard(
        score = 8,
        strongest = "Answer 2 of 5: Explained structured concurrency cleanly with SupervisorJob.",
        weakest = "Answer 4 of 5: Confused Dispatchers.Main with Dispatchers.Main.immediate.",
        studyNext = "Coroutine Exception Handling & Cancellation Hierarchy",
        inputTokens = 3450,
        outputTokens = 210,
        costUsd = 0.0025
    ),
    last3MemoryScorecard = ParsedScorecard(
        score = 7,
        strongest = "Answer 2 of 5: Clear understanding of async await.",
        weakest = "Answer 4 of 5: Missed immediate dispatcher nuances.",
        studyNext = "Dispatchers and Threading in Android",
        inputTokens = 1820,
        outputTokens = 180,
        costUsd = 0.0013
    )
)

class InterviewViewModel : ViewModel() {
    private val _uiState = MutableStateFlow(MockInterviewUiState())
    val uiState: StateFlow<MockInterviewUiState> = _uiState.asStateFlow()

    private var currentInterview: Interview? = null

    fun setTopic(topic: InterviewTopic) {
        _uiState.value = _uiState.value.copy(selectedTopic = topic)
    }

    fun setLevel(level: InterviewLevel) {
        _uiState.value = _uiState.value.copy(selectedLevel = level)
    }

    fun onAnswerInputChanged(input: String) {
        _uiState.value = _uiState.value.copy(currentAnswerInput = input)
    }

    fun start() {
        val topic = _uiState.value.selectedTopic
        val level = _uiState.value.selectedLevel

        _uiState.value = _uiState.value.copy(
            currentScreen = InterviewScreen.Interview,
            questionNumber = 1,
            messages = emptyList(),
            tokenBars = emptyList(),
            totalInputTokens = 0,
            totalOutputTokens = 0,
            totalCostUsd = 0.0,
            isWaitingForReply = true,
            error = null,
            fullMemoryScorecard = null,
            last3MemoryScorecard = null
        )

        viewModelScope.launch {
            try {
                val model = interviewerModelFor(topic.label, level.label)
                val interview = Interview(model)
                currentInterview = interview

                val initialPrompt = "I'm ready. Ask question 1."
                val reply = interview.ask(initialPrompt, Memory.FULL)
                interview.remember(initialPrompt, reply)

                val usage = reply.usage()
                val replyText = reply.text ?: "Ready! Please answer question 1."

                _uiState.value = _uiState.value.copy(
                    isWaitingForReply = false,
                    questionNumber = 1,
                    totalInputTokens = usage.input,
                    totalOutputTokens = usage.output,
                    totalCostUsd = usage.usd,
                    tokenBars = listOf(TokenBarItem(usage.input + usage.output)),
                    messages = listOf(
                        InterviewMessage(
                            id = System.currentTimeMillis().toString(),
                            sender = MessageSender.INTERVIEWER,
                            text = replyText
                        )
                    )
                )
            } catch (e: Throwable) {
                _uiState.value = _uiState.value.copy(
                    isWaitingForReply = false,
                    error = e.toAiError().message
                )
            }
        }
    }

    fun submit(answer: String) {
        val interview = currentInterview
        if (interview == null || answer.isBlank() || _uiState.value.isWaitingForReply) return

        val currentN = _uiState.value.questionNumber
        val formattedAnswer = "Answer $currentN of 5: $answer"

        val userMessage = InterviewMessage(
            id = System.currentTimeMillis().toString(),
            sender = MessageSender.USER,
            text = formattedAnswer
        )

        _uiState.value = _uiState.value.copy(
            isWaitingForReply = true,
            error = null,
            messages = _uiState.value.messages + userMessage
        )

        viewModelScope.launch {
            try {
                if (currentN < 5) {
                    val reply = interview.ask(formattedAnswer, Memory.FULL)
                    interview.remember(formattedAnswer, reply)

                    val usage = reply.usage()
                    val replyText = reply.text ?: ""

                    _uiState.value = _uiState.value.copy(
                        isWaitingForReply = false,
                        questionNumber = currentN + 1,
                        currentAnswerInput = "",
                        totalInputTokens = _uiState.value.totalInputTokens + usage.input,
                        totalOutputTokens = _uiState.value.totalOutputTokens + usage.output,
                        totalCostUsd = _uiState.value.totalCostUsd + usage.usd,
                        tokenBars = _uiState.value.tokenBars + TokenBarItem(usage.input + usage.output),
                        messages = _uiState.value.messages + InterviewMessage(
                            id = (System.currentTimeMillis() + 1).toString(),
                            sender = MessageSender.INTERVIEWER,
                            text = replyText
                        )
                    )
                } else {
                    // Question 5 of 5: Ask both FULL and LAST_3, remember neither
                    val fullReply = interview.ask(formattedAnswer, Memory.FULL)
                    val last3Reply = interview.ask(formattedAnswer, Memory.LAST_3)

                    val fullUsage = fullReply.usage()
                    val last3Usage = last3Reply.usage()

                    val fullScorecard = parseScorecard(fullReply)
                    val last3Scorecard = parseScorecard(last3Reply)

                    val addInput = fullUsage.input + last3Usage.input
                    val addOutput = fullUsage.output + last3Usage.output
                    val addUsd = fullUsage.usd + last3Usage.usd

                    _uiState.value = _uiState.value.copy(
                        isWaitingForReply = false,
                        currentAnswerInput = "",
                        totalInputTokens = _uiState.value.totalInputTokens + addInput,
                        totalOutputTokens = _uiState.value.totalOutputTokens + addOutput,
                        totalCostUsd = _uiState.value.totalCostUsd + addUsd,
                        tokenBars = _uiState.value.tokenBars + TokenBarItem(addInput + addOutput),
                        fullMemoryScorecard = fullScorecard,
                        last3MemoryScorecard = last3Scorecard,
                        currentScreen = InterviewScreen.Scorecard
                    )
                }
            } catch (e: Throwable) {
                _uiState.value = _uiState.value.copy(
                    isWaitingForReply = false,
                    currentAnswerInput = answer,
                    error = e.toAiError().message
                )
            }
        }
    }

    fun retry() {
        val err = _uiState.value.error
        if (err != null) {
            val pendingAnswer = _uiState.value.currentAnswerInput
            if (currentInterview == null) {
                start()
            } else if (pendingAnswer.isNotBlank()) {
                submit(pendingAnswer)
            }
        }
    }

    fun resetToSetup() {
        _uiState.value = MockInterviewUiState()
        currentInterview = null
    }

    private fun parseScorecard(response: GenerateContentResponse): ParsedScorecard {
        val text = response.text ?: ""
        val usage = response.usage()

        val scoreMatch = Regex("""Score:\s*(\d+)""", RegexOption.IGNORE_CASE).find(text)?.groupValues?.get(1)?.toIntOrNull()
        val strongestMatch = Regex("""Strongest:\s*(.*?)(?=\n\s*(?:Weakest:|Study next:)|$)""", setOf(RegexOption.DOT_MATCHES_ALL, RegexOption.IGNORE_CASE)).find(text)?.groupValues?.get(1)?.trim()
        val weakestMatch = Regex("""Weakest:\s*(.*?)(?=\n\s*(?:Study next:)|$)""", setOf(RegexOption.DOT_MATCHES_ALL, RegexOption.IGNORE_CASE)).find(text)?.groupValues?.get(1)?.trim()
        val studyNextMatch = Regex("""Study next:\s*(.*)""", RegexOption.IGNORE_CASE).find(text)?.groupValues?.get(1)?.trim()

        return ParsedScorecard(
            score = scoreMatch,
            strongest = strongestMatch,
            weakest = weakestMatch,
            studyNext = studyNextMatch,
            rawText = text,
            inputTokens = usage.input,
            outputTokens = usage.output,
            costUsd = usage.usd
        )
    }
}

fun formatUsd(usd: Double): String {
    return String.format(Locale.US, "$%.4f", usd)
}
