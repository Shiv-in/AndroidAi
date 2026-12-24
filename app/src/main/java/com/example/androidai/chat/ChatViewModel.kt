package com.example.androidai.chat

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.androidai.Safety.safeModel
import com.example.androidai.Safety.toAiError
import com.example.androidai.Safety.withRetry
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.launch
import java.util.Locale
import kotlin.coroutines.cancellation.CancellationException
import kotlin.time.DurationUnit
import kotlin.time.TimeSource

class chatViewModel : ViewModel() {
    private val model = safeModel

    val uiState = MutableStateFlow("")
    val isGenerating = MutableStateFlow(false)
    val metrics = MutableStateFlow("")

    private var sendJob: Job? = null
    private var lastPrompt: String = ""

    fun send(prompt: String) {
        if (prompt.isBlank()) return
        lastPrompt = prompt

        sendJob?.cancel()
        sendJob = viewModelScope.launch {
            isGenerating.value = true
            metrics.value = ""
            uiState.value = "Thinking..."

            val startTime = TimeSource.Monotonic.markNow()
            var ttftMs: Long? = null
            var tokenCountPrefix = ""

            // Fetch token count asynchronously with retry
            val tokenJob = launch {
                try {
                    val tokens = withRetry {
                        model.countTokens(prompt).totalTokens
                    }
                    tokenCountPrefix = "($tokens tokens) "
                } catch (_: Throwable) {
                }
            }

            try {
                var responseBuffer = ""
                var hasReceivedText = false

                withRetry {
                    if (hasReceivedText) return@withRetry
                    model.generateContentStream(prompt).collect { chunk ->
                        chunk.text?.let { text ->
                            if (ttftMs == null) {
                                ttftMs = startTime.elapsedNow().inWholeMilliseconds
                            }
                            hasReceivedText = true
                            responseBuffer += text
                            uiState.value = "$tokenCountPrefix$responseBuffer"
                            val currentTotalSec = String.format(Locale.US, "%.2f", startTime.elapsedNow().toDouble(DurationUnit.SECONDS))
                            metrics.value = "TTFT : $ttftMs ms. Total: $currentTotalSec s"
                        }
                    }
                }

                tokenJob.join()
                uiState.value = "$tokenCountPrefix$responseBuffer"

                val totalSec = String.format(Locale.US, "%.2f", startTime.elapsedNow().toDouble(DurationUnit.SECONDS))
                metrics.value = "TTFT : ${ttftMs ?: 0} ms. Total: $totalSec s"
            } catch (e: CancellationException) {
                val totalSec = String.format(Locale.US, "%.2f", startTime.elapsedNow().toDouble(DurationUnit.SECONDS))
                metrics.value = "TTFT : ${ttftMs ?: 0} ms. Total: $totalSec s"
                throw e
            } catch (e: Throwable) {
                uiState.value = e.toAiError().message
            } finally {
                isGenerating.value = false
            }
        }
    }

    fun retry() {
        if (lastPrompt.isNotBlank()) {
            send(lastPrompt)
        }
    }

    fun cancel() {
        sendJob?.cancel()
    }
}
