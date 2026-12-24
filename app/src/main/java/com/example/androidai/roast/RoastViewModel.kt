package com.example.androidai.roast

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.androidai.Safety.toAiError
import com.example.androidai.Safety.withRetry
import com.google.firebase.ai.GenerativeModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlin.coroutines.cancellation.CancellationException

data class ParsedRoast(
    val roast: String? = null,
    val fix: String? = null,
    val score: Int? = null,
    val rawText: String = ""
)

data class RoastUiState(
    val isRoasting: Boolean = false,
    val rawReply: String = "",
    val parsedRoast: ParsedRoast? = null,
    val error: String? = null
)

class RoastViewModel : ViewModel() {
    private val models: Map<Style, GenerativeModel> = mapOf(
        Style.PLAIN to modelFor(Style.PLAIN),
        Style.PERSONA to modelFor(Style.PERSONA),
        Style.EXAMPLES to modelFor(Style.EXAMPLES)
    )

    private val _selectedStyle = MutableStateFlow(Style.EXAMPLES)
    val selectedStyle: StateFlow<Style> = _selectedStyle.asStateFlow()

    private val _code = MutableStateFlow(sampleCode)
    val code: StateFlow<String> = _code.asStateFlow()

    private val _uiState = MutableStateFlow(RoastUiState())
    val uiState: StateFlow<RoastUiState> = _uiState.asStateFlow()

    private var roastJob: Job? = null

    fun setStyle(style: Style) {
        _selectedStyle.value = style
    }

    fun setCode(newCode: String) {
        _code.value = newCode
    }

    fun roast() {
        val inputCode = _code.value
        if (inputCode.isBlank()) return

        roastJob?.cancel()
        roastJob = viewModelScope.launch {
            _uiState.value = RoastUiState(isRoasting = true)

            try {
                val model = models[_selectedStyle.value] ?: modelFor(_selectedStyle.value)
                var accumulated = ""
                var hasReceivedText = false

                withRetry {
                    if (hasReceivedText) return@withRetry
                    model.generateContentStream(inputCode).collect { chunk ->
                        chunk.text?.let { text ->
                            hasReceivedText = true
                            accumulated += text
                            val parsed = parseRoastReply(accumulated)
                            _uiState.value = RoastUiState(
                                isRoasting = true,
                                rawReply = accumulated,
                                parsedRoast = parsed
                            )
                        }
                    }
                }

                val finalParsed = parseRoastReply(accumulated)
                _uiState.value = RoastUiState(
                    isRoasting = false,
                    rawReply = accumulated,
                    parsedRoast = finalParsed
                )
            } catch (e: CancellationException) {
                throw e
            } catch (e: Throwable) {
                _uiState.value = RoastUiState(
                    isRoasting = false,
                    error = e.toAiError().message
                )
            }
        }
    }

    private fun parseRoastReply(text: String): ParsedRoast {
        val roastRegex = Regex("""Roast:\s*(.*?)(?=\n\s*(?:Fix:|Score:)|$)""", RegexOption.DOT_MATCHES_ALL)
        val fixRegex = Regex("""Fix:\s*(.*?)(?=\n\s*Score:|$)\s*""", RegexOption.DOT_MATCHES_ALL)
        val scoreRegex = Regex("""Score:\s*(\d+)""", RegexOption.IGNORE_CASE)

        val roastMatch = roastRegex.find(text)?.groupValues?.get(1)?.trim()
        val fixMatch = fixRegex.find(text)?.groupValues?.get(1)?.trim()
        val scoreMatch = scoreRegex.find(text)?.groupValues?.get(1)?.toIntOrNull()

        return if (roastMatch != null || fixMatch != null || scoreMatch != null) {
            ParsedRoast(
                roast = roastMatch,
                fix = fixMatch,
                score = scoreMatch,
                rawText = text
            )
        } else {
            ParsedRoast(rawText = text)
        }
    }
}
