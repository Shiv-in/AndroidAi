package com.example.androidai.Safety

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlin.coroutines.cancellation.CancellationException

sealed interface UiState {
    data object Idle : UiState
    data object Loading : UiState
    data class Reply(val text: String) : UiState
    data class Error(val message: String) : UiState
}

class SafeViewModel : ViewModel() {
    private val _state = MutableStateFlow<UiState>(UiState.Idle)
    val state: StateFlow<UiState> = _state.asStateFlow()

    private var lastPrompt: String = ""

    fun send(context: Context, prompt: String) {
        if (prompt.isBlank()) return
        lastPrompt = prompt

        if (!context.isNetworkAvailable()) {
            _state.value = UiState.Error("No internet. Connect and Retry.")
            return
        }

        viewModelScope.launch {
            _state.value = UiState.Loading
            _state.value = try {
                val text = withRetry {
                    safeModel.generateContent(prompt).text.orEmpty()
                }
                UiState.Reply(text)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Throwable) {
                UiState.Error(e.toAiError().message)
            }
        }
    }

    fun retry(context: Context) {
        send(context, lastPrompt)
    }
}
