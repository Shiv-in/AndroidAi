package com.example.androidai.roast

import android.content.Intent
import android.graphics.Bitmap
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asAndroidBitmap
import androidx.compose.ui.graphics.layer.drawLayer
import androidx.compose.ui.graphics.rememberGraphicsLayer
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.FileProvider
import kotlinx.coroutines.launch
import java.io.File
import java.io.FileOutputStream
import kotlin.math.roundToInt

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RoastMyCodeScreen(
    vm: RoastViewModel = remember { RoastViewModel() }
) {
    val code by vm.code.collectAsState()
    val selectedStyle by vm.selectedStyle.collectAsState()
    val uiState by vm.uiState.collectAsState()

    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()
    val graphicsLayer = rememberGraphicsLayer()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .safeDrawingPadding()
            .imePadding()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text(
            text = "Roast My Code",
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Bold
        )

        OutlinedTextField(
            value = code,
            onValueChange = { vm.setCode(it) },
            label = { Text("Paste your Kotlin code") },
            modifier = Modifier
                .fillMaxWidth()
                .height(140.dp),
            textStyle = MaterialTheme.typography.bodyMedium.copy(fontFamily = FontFamily.Monospace)
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            FilterChip(
                selected = selectedStyle == Style.PLAIN,
                onClick = { vm.setStyle(Style.PLAIN) },
                label = { Text("Plain") }
            )
            FilterChip(
                selected = selectedStyle == Style.PERSONA,
                onClick = { vm.setStyle(Style.PERSONA) },
                label = { Text("Persona") }
            )
            FilterChip(
                selected = selectedStyle == Style.EXAMPLES,
                onClick = { vm.setStyle(Style.EXAMPLES) },
                label = { Text("Persona + examples") }
            )
        }

        Button(
            onClick = { vm.roast() },
            enabled = code.isNotBlank() && !uiState.isRoasting,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(if (uiState.isRoasting) "Roasting..." else "Roast me")
        }

        if (uiState.error != null) {
            Text(
                text = "Error: ${uiState.error}",
                color = MaterialTheme.colorScheme.error,
                style = MaterialTheme.typography.bodyMedium
            )
        }

        if (uiState.rawReply.isNotBlank()) {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .drawWithContent {
                        graphicsLayer.record {
                            this@drawWithContent.drawContent()
                        }
                        drawLayer(graphicsLayer)
                    },
                colors = CardDefaults.cardColors(containerColor = Color(0xFF1E1E1E)),
                shape = RoundedCornerShape(16.dp)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    // Code snippet at the top (max 6 lines)
                    Surface(
                        color = Color(0xFF2A2A2A),
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = code,
                            fontFamily = FontFamily.Monospace,
                            fontSize = 12.sp,
                            color = Color(0xFFCCCCCC),
                            maxLines = 6,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.padding(10.dp)
                        )
                    }

                    val parsed = uiState.parsedRoast
                    if (parsed != null && (parsed.roast != null || parsed.fix != null || parsed.score != null)) {
                        // Roast text
                        parsed.roast?.let { roastText ->
                            Text(
                                text = roastText,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = Color.White
                            )
                        }

                        // Fix text in code block
                        parsed.fix?.let { fixText ->
                            Column {
                                Text(
                                    text = "Fix:",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = Color(0xFFAAAAAA)
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Surface(
                                    color = Color(0xFF2D2D2D),
                                    shape = RoundedCornerShape(8.dp),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Text(
                                        text = fixText,
                                        fontFamily = FontFamily.Monospace,
                                        fontSize = 13.sp,
                                        color = Color(0xFF9CDCFE),
                                        modifier = Modifier.padding(12.dp)
                                    )
                                }
                            }
                        }

                        // Score count-up
                        parsed.score?.let { scoreVal ->
                            val scoreAnim = remember { Animatable(0f) }
                            LaunchedEffect(scoreVal) {
                                scoreAnim.animateTo(
                                    targetValue = scoreVal.toFloat(),
                                    animationSpec = tween(durationMillis = 1000)
                                )
                            }
                            val currentScore = scoreAnim.value.roundToInt()
                            val scoreColor = when {
                                currentScore <= 4 -> Color(0xFFE53935)
                                currentScore <= 7 -> Color(0xFFFFB300)
                                else -> Color(0xFF4CAF50)
                            }

                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Text(
                                    text = "Score:",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = Color.White
                                )
                                Text(
                                    text = "$currentScore/10",
                                    fontSize = 36.sp,
                                    fontWeight = FontWeight.Black,
                                    color = scoreColor
                                )
                            }
                        }
                    } else {
                        // Plain response fallback
                        Text(
                            text = uiState.rawReply,
                            style = MaterialTheme.typography.bodyMedium,
                            color = Color.White
                        )
                    }

                    HorizontalDivider(color = Color(0xFF333333))

                    // Footer
                    Text(
                        text = "Roasted by my own AI app #31DaysOfAndroidAI",
                        style = MaterialTheme.typography.labelSmall,
                        color = Color(0xFF888888)
                    )
                }
            }

            OutlinedButton(
                onClick = {
                    coroutineScope.launch {
                        try {
                            val bitmap = graphicsLayer.toImageBitmap()
                            val androidBitmap = bitmap.asAndroidBitmap()
                            val file = File(context.cacheDir, "roast_card.png")
                            FileOutputStream(file).use { out ->
                                androidBitmap.compress(Bitmap.CompressFormat.PNG, 100, out)
                            }
                            val uri = FileProvider.getUriForFile(
                                context,
                                "${context.packageName}.fileprovider",
                                file
                            )
                            val shareIntent = Intent(Intent.ACTION_SEND).apply {
                                type = "image/png"
                                putExtra(Intent.EXTRA_STREAM, uri)
                                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                            }
                            context.startActivity(Intent.createChooser(shareIntent, "Share Roast Card"))
                        } catch (_: Exception) {
                        }
                    }
                },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Share Roast Card")
            }
        }
    }
}
