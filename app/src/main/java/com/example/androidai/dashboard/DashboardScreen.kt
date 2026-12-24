package com.example.androidai.dashboard

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

enum class AppScreen {
    DASHBOARD,
    CHAT,
    SAMPLING_PLAYGROUND,
    ROAST_MY_CODE,
    MOCK_INTERVIEWER,
    AI_CROREPATI
}

@Composable
fun AndroidAiLogo(modifier: Modifier = Modifier) {
    Surface(
        modifier = modifier.size(48.dp),
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.primary
    ) {
        Box(contentAlignment = Alignment.Center) {
            Text(
                text = "🤖✨",
                fontSize = 24.sp
            )
        }
    }
}

@Composable
fun DashboardScreen(
    onNavigateToScreen: (AppScreen) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .safeDrawingPadding()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Hero Header Card with App Logo
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp),
                horizontalArrangement = Arrangement.spacedBy(14.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                AndroidAiLogo()
                Column(
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Text(
                        text = "AndroidAI",
                        style = MaterialTheme.typography.headlineMedium.copy(fontSize = 26.sp),
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                    Text(
                        text = "Interactive AI features built with Jetpack Compose & Firebase AI",
                        style = MaterialTheme.typography.bodyMedium.copy(fontSize = 14.sp),
                        color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.85f)
                    )
                }
            }
        }

        Text(
            text = "Select a Feature",
            style = MaterialTheme.typography.titleMedium.copy(fontSize = 18.sp),
            fontWeight = FontWeight.Bold
        )

        // Row 1: Sampling Playground & Chat
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            GridDashboardCard(
                modifier = Modifier.weight(1f),
                title = "Sampling Playground",
                description = "Tweak Temp, Top-K & Top-P parameters live.",
                badge = "LLM Parameters",
                emoji = "🎛️",
                onClick = { onNavigateToScreen(AppScreen.SAMPLING_PLAYGROUND) }
            )

            GridDashboardCard(
                modifier = Modifier.weight(1f),
                title = "Chat with Gemini",
                description = "Real-time streaming replies with TTFT metrics.",
                badge = "Streaming API",
                emoji = "💬",
                onClick = { onNavigateToScreen(AppScreen.CHAT) }
            )
        }

        // Row 2: Roast My Code & Mock Interviewer
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            GridDashboardCard(
                modifier = Modifier.weight(1f),
                title = "Roast My Code",
                description = "Senior AI code reviewer & score cards.",
                badge = "Code Review",
                emoji = "🔥",
                onClick = { onNavigateToScreen(AppScreen.ROAST_MY_CODE) }
            )

            GridDashboardCard(
                modifier = Modifier.weight(1f),
                title = "Mock Interviewer",
                description = "5-question interview & memory comparison.",
                badge = "Interview",
                emoji = "🎯",
                onClick = { onNavigateToScreen(AppScreen.MOCK_INTERVIEWER) }
            )
        }

        // Row 3: AI Crorepati Quiz Game
        GridDashboardCard(
            modifier = Modifier.fillMaxWidth(),
            title = "AI Crorepati Quiz Game",
            description = "TV quiz show game with AI questions, 10-step prize ladder, 50:50 and Ask AI lifelines.",
            badge = "Quiz Game",
            emoji = "🏆",
            onClick = { onNavigateToScreen(AppScreen.AI_CROREPATI) }
        )
    }
}

@Composable
fun GridDashboardCard(
    modifier: Modifier = Modifier,
    title: String,
    description: String,
    badge: String,
    emoji: String,
    onClick: () -> Unit
) {
    Card(
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = 160.dp)
            .clickable { onClick() },
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(2.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(14.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = MaterialTheme.colorScheme.secondaryContainer
                ) {
                    Text(
                        text = emoji,
                        fontSize = 18.sp,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }

                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = MaterialTheme.colorScheme.tertiaryContainer
                ) {
                    Text(
                        text = badge,
                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                        color = MaterialTheme.colorScheme.onTertiaryContainer,
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                    )
                }
            }

            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium.copy(fontSize = 16.sp),
                    fontWeight = FontWeight.Bold,
                    maxLines = 1
                )
                Text(
                    text = description,
                    style = MaterialTheme.typography.bodySmall.copy(fontSize = 13.sp),
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 3
                )
            }
        }
    }
}
