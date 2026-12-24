package com.example.androidai

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.androidai.chat.chatViewModel
import com.example.androidai.crorepati.CrorepatiContainer
import com.example.androidai.dashboard.AppScreen
import com.example.androidai.dashboard.DashboardScreen
import com.example.androidai.interview.MockInterviewContainer
import com.example.androidai.roast.RoastMyCodeScreen
import com.example.androidai.sampler.SamplingPlaygroundScreen

class MainActivity : ComponentActivity() {
    private val vm: chatViewModel by viewModels()
    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme {
                Surface(modifier = Modifier.fillMaxSize()) {
                    MainContainer(chatVm = vm)
                }
            }
        }
    }
}

@Composable
fun MainContainer(chatVm: chatViewModel) {
    var currentScreen by remember { mutableStateOf(AppScreen.DASHBOARD) }

    // Intercept system back button to return to Dashboard
    BackHandler(enabled = currentScreen != AppScreen.DASHBOARD) {
        currentScreen = AppScreen.DASHBOARD
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .windowInsetsPadding(WindowInsets.statusBars)
    ) {
        if (currentScreen != AppScreen.DASHBOARD) {
            Surface(
                color = MaterialTheme.colorScheme.surfaceVariant,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 8.dp, vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    TextButton(onClick = { currentScreen = AppScreen.DASHBOARD }) {
                        Text("← Dashboard", fontWeight = FontWeight.Bold, fontSize = 15.sp)
                    }
                    Spacer(modifier = Modifier.weight(1f))
                    Text(
                        text = when (currentScreen) {
                            AppScreen.CHAT -> "Chat with Gemini"
                            AppScreen.SAMPLING_PLAYGROUND -> "Sampling Playground"
                            AppScreen.ROAST_MY_CODE -> "Roast My Code"
                            AppScreen.MOCK_INTERVIEWER -> "Mock Interviewer"
                            AppScreen.AI_CROREPATI -> "AI Crorepati"
                            else -> ""
                        },
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(end = 16.dp)
                    )
                }
            }
        }

        Box(modifier = Modifier.weight(1f)) {
            when (currentScreen) {
                AppScreen.DASHBOARD -> DashboardScreen(
                    onNavigateToScreen = { screen -> currentScreen = screen }
                )
                AppScreen.CHAT -> ChatScreen(vm = chatVm)
                AppScreen.SAMPLING_PLAYGROUND -> SamplingPlaygroundScreen()
                AppScreen.ROAST_MY_CODE -> RoastMyCodeScreen()
                AppScreen.MOCK_INTERVIEWER -> MockInterviewContainer()
                AppScreen.AI_CROREPATI -> CrorepatiContainer()
            }
        }
    }
}

@Composable
fun ChatScreen(vm: chatViewModel) {
    val reply by vm.uiState.collectAsState()
    val isGenerating by vm.isGenerating.collectAsState()
    val metrics by vm.metrics.collectAsState()
    var prompt by remember { mutableStateOf("") }

    Column(
        Modifier
            .fillMaxSize()
            .imePadding()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        OutlinedTextField(
            value = prompt,
            onValueChange = { prompt = it },
            label = { Text("Ask Gemini") },
            modifier = Modifier.fillMaxWidth()
        )
        Row(
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Button(
                onClick = { vm.send(prompt) },
                enabled = prompt.isNotBlank() && !isGenerating
            ) {
                Text("Send")
            }
            if (isGenerating) {
                OutlinedButton(
                    onClick = { vm.cancel() }
                ) {
                    Text("Cancel")
                }
            }
        }
        Text(text = reply)
        if (metrics.isNotBlank()) {
            Text(
                text = metrics,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}
