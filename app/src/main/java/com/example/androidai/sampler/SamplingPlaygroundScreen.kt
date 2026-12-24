package com.example.androidai.sampler

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import java.util.Locale
import kotlin.math.roundToInt

@Composable
fun SamplingPlaygroundScreen(
    vm: SamplerViewModel = remember { SamplerViewModel() }
) {
    val uiState by vm.uiState.collectAsState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .safeDrawingPadding()
            .imePadding()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Prompt Input Card
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = "Sampling Playground",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onPrimaryContainer
                )

                OutlinedTextField(
                    value = uiState.promptInput,
                    onValueChange = { vm.setPrompt(it) },
                    label = { Text("Enter prompt to analyze LLM next-word probabilities") },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp)
                )

                Button(
                    onClick = { vm.analyzePrompt() },
                    enabled = uiState.promptInput.isNotBlank() && !uiState.isLoading,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text(if (uiState.isLoading) "Analyzing with Gemini..." else "Analyze LLM Next Words")
                }
            }
        }

        if (uiState.error != null) {
            Text(
                text = "Notice: ${uiState.error}",
                color = MaterialTheme.colorScheme.error,
                style = MaterialTheme.typography.bodySmall
            )
        }

        Card(modifier = Modifier.fillMaxWidth()) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(text = "Controls", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)

                Column {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("Temperature")
                        Text(String.format(Locale.US, "%.2f", uiState.temperature))
                    }
                    Slider(
                        value = uiState.temperature,
                        onValueChange = { vm.setTemperature(it) },
                        valueRange = 0.1f..2.0f
                    )
                }

                Column {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("Top-K")
                        Text("${uiState.topK}")
                    }
                    Slider(
                        value = uiState.topK.toFloat(),
                        onValueChange = { vm.setTopK(it.roundToInt()) },
                        valueRange = 1f..6f,
                        steps = 4
                    )
                }

                Column {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("Top-P")
                        Text(String.format(Locale.US, "%.2f", uiState.topP))
                    }
                    Slider(
                        value = uiState.topP,
                        onValueChange = { vm.setTopP(it) },
                        valueRange = 0.1f..1.0f
                    )
                }
            }
        }

        Card(modifier = Modifier.fillMaxWidth()) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(text = "Word Probabilities", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                uiState.words.forEach { wordProb ->
                    WordProbabilityRow(
                        wordProb = wordProb,
                        pickCount = uiState.pickCounts[wordProb.word] ?: 0
                    )
                }
            }
        }

        Button(
            onClick = { vm.pick20Words() },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Pick 20 words")
        }

        if (uiState.pickCounts.isNotEmpty()) {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "Sampled Word Counts (20 picks):",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSecondaryContainer
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    uiState.pickCounts.entries
                        .sortedByDescending { it.value }
                        .forEach { (word, count) ->
                            Text(
                                text = "• $word: $count times",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSecondaryContainer
                            )
                        }
                }
            }
        }
    }
}

@Composable
fun WordProbabilityRow(
    wordProb: WordProbability,
    pickCount: Int
) {
    val isKept = wordProb.isKept
    val displayProb = if (isKept) wordProb.shortlistedProbability ?: wordProb.rawProbability else wordProb.rawProbability
    val percentageStr = String.format(Locale.US, "%.1f%%", displayProb * 100)

    val textColor = if (isKept) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.outline
    val barColor = if (isKept) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant

    Column(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = wordProb.word,
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = if (isKept) FontWeight.Bold else FontWeight.Normal,
                color = textColor
            )
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                if (pickCount > 0 && isKept) {
                    Text(
                        text = "[$pickCount picks]",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
                Text(
                    text = if (isKept) percentageStr else "$percentageStr (filtered)",
                    style = MaterialTheme.typography.bodyMedium,
                    color = textColor
                )
            }
        }
        Spacer(modifier = Modifier.height(4.dp))
        LinearProgressIndicator(
            progress = { displayProb.toFloat().coerceIn(0f, 1f) },
            modifier = Modifier
                .fillMaxWidth()
                .height(8.dp)
                .clip(RoundedCornerShape(4.dp)),
            color = barColor,
            trackColor = MaterialTheme.colorScheme.surfaceVariant
        )
    }
}
