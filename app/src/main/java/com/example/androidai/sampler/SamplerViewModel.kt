package com.example.androidai.sampler

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.firebase.Firebase
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.GenerativeBackend
import com.google.firebase.ai.type.Schema
import com.google.firebase.ai.type.content
import com.google.firebase.ai.type.generationConfig
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import org.json.JSONObject

data class WordProbability(
    val word: String,
    val rawProbability: Double,
    val shortlistedProbability: Double?,
    val isKept: Boolean
)

data class SamplingPlaygroundUiState(
    val promptInput: String = "The best thing about Android is that it's ",
    val temperature: Float = 1.0f,
    val topK: Int = 6,
    val topP: Float = 1.0f,
    val isLoading: Boolean = false,
    val error: String? = null,
    val words: List<WordProbability> = emptyList(),
    val pickCounts: Map<String, Int> = emptyMap()
)

val samplerSchema = Schema.obj(
    mapOf(
        "candidates" to Schema.array(
            Schema.obj(
                mapOf(
                    "word" to Schema.string(),
                    "score" to Schema.double()
                )
            )
        )
    )
)

val samplerModel = Firebase
    .ai(backend = GenerativeBackend.googleAI())
    .generativeModel(
        modelName = "gemini-3.5-flash",
        systemInstruction = content {
            text("Given an incomplete prompt, output 6 likely single-word next continuations with relative logit scores ranging between -2.0 and +4.0.")
        },
        generationConfig = generationConfig {
            responseMimeType = "application/json"
            responseSchema = samplerSchema
        }
    )

class SamplerViewModel : ViewModel() {
    private val _promptInput = MutableStateFlow("The best thing about Android is that it's ")
    val promptInput: StateFlow<String> = _promptInput.asStateFlow()

    private val _temperature = MutableStateFlow(1.0f)
    private val _topK = MutableStateFlow(6)
    private val _topP = MutableStateFlow(1.0f)
    private val _scores = MutableStateFlow<Map<String, Double>>(scores)
    private val _isLoading = MutableStateFlow(false)
    private val _error = MutableStateFlow<String?>(null)
    private val _pickCounts = MutableStateFlow<Map<String, Int>>(emptyMap())

    val uiState: StateFlow<SamplingPlaygroundUiState> = combine(
        _promptInput,
        _temperature,
        _topK,
        _topP,
        _scores,
        _isLoading,
        _error,
        _pickCounts
    ) { args: Array<Any?> ->
        val prompt = args[0] as String
        val temp = args[1] as Float
        val k = args[2] as Int
        val p = args[3] as Float
        @Suppress("UNCHECKED_CAST")
        val currentScores = args[4] as Map<String, Double>
        val loading = args[5] as Boolean
        val err = args[6] as String?
        @Suppress("UNCHECKED_CAST")
        val counts = args[7] as Map<String, Int>

        val rawProbs = probabilities(currentScores, temp.toDouble())
        val shortlisted = shortlist(rawProbs, k, p.toDouble())
        val shortlistedMap = shortlisted.toMap()

        val wordProbs = rawProbs.map { (word, rawProb) ->
            val shortlistedProb = shortlistedMap[word]
            WordProbability(
                word = word,
                rawProbability = rawProb,
                shortlistedProbability = shortlistedProb,
                isKept = shortlistedProb != null
            )
        }

        SamplingPlaygroundUiState(
            promptInput = prompt,
            temperature = temp,
            topK = k,
            topP = p,
            isLoading = loading,
            error = err,
            words = wordProbs,
            pickCounts = counts
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = SamplingPlaygroundUiState()
    )

    fun setPrompt(newPrompt: String) {
        _promptInput.value = newPrompt
    }

    fun setTemperature(temp: Float) { _temperature.value = temp }
    fun setTopK(k: Int) { _topK.value = k }
    fun setTopP(p: Float) { _topP.value = p }

    fun analyzePrompt() {
        val currentPrompt = _promptInput.value
        if (currentPrompt.isBlank()) return

        _isLoading.value = true
        _error.value = null

        viewModelScope.launch {
            try {
                val jsonText = samplerModel.generateContent("Incomplete prompt: \"$currentPrompt\"").text.orEmpty()
                val parsedScores = parseScoresFromJson(jsonText)
                if (parsedScores.isNotEmpty()) {
                    _scores.value = parsedScores
                    _pickCounts.value = emptyMap()
                } else {
                    _error.value = "Failed to parse LLM response. Showing default parameters."
                }
            } catch (e: Exception) {
                _error.value = e.message ?: "Failed to fetch LLM probabilities."
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun pick20Words() {
        val rawProbs = probabilities(_scores.value, _temperature.value.toDouble())
        val shortlisted = shortlist(rawProbs, _topK.value, _topP.value.toDouble())
        if (shortlisted.isEmpty()) return

        val counts = mutableMapOf<String, Int>()
        repeat(20) {
            val word = pick(shortlisted)
            counts[word] = (counts[word] ?: 0) + 1
        }
        _pickCounts.value = counts
    }

    private fun parseScoresFromJson(json: String): Map<String, Double> {
        val result = mutableMapOf<String, Double>()
        try {
            val array = JSONObject(json).getJSONArray("candidates")
            for (i in 0 until array.length()) {
                val obj = array.getJSONObject(i)
                val word = obj.getString("word").trim().lowercase()
                val score = obj.getDouble("score")
                if (word.isNotBlank()) {
                    result[word] = score
                }
            }
        } catch (_: Exception) {}
        return result
    }
}
