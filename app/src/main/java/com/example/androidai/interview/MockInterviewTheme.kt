package com.example.androidai.interview

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

val NotebookLightColors = lightColorScheme(
    background = Color(0xFFFBF7EE),
    onBackground = Color(0xFF073042),
    surface = Color(0xFFFFFFFF),
    onSurface = Color(0xFF073042),
    surfaceVariant = Color(0xFFF3EDDF),
    onSurfaceVariant = Color(0xFF073042),
    primary = Color(0xFF157447),
    onPrimary = Color(0xFFFFFFFF),
    primaryContainer = Color(0xFFE2F3E9),
    onPrimaryContainer = Color(0xFF0B462A),
    secondary = Color(0xFF2747D4),
    onSecondary = Color(0xFFFFFFFF),
    error = Color(0xFFB3541E),
    onError = Color(0xFFFFFFFF),
    outline = Color(0xFFDCD4C4)
)

val NotebookDarkColors = darkColorScheme(
    background = Color(0xFF0F1A1F),
    onBackground = Color(0xFFE6F1F5),
    surface = Color(0xFF182830),
    onSurface = Color(0xFFE6F1F5),
    surfaceVariant = Color(0xFF20343F),
    onSurfaceVariant = Color(0xFFD0E1E8),
    primary = Color(0xFF2ED885),
    onPrimary = Color(0xFF04341E),
    primaryContainer = Color(0xFF105835),
    onPrimaryContainer = Color(0xFFD0F8E4),
    secondary = Color(0xFF6B82F8),
    onSecondary = Color(0xFF08144D),
    error = Color(0xFFFF8B5E),
    onError = Color(0xFF4E1B00),
    outline = Color(0xFF324D5B)
)

@Composable
fun MockInterviewTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colors = if (darkTheme) NotebookDarkColors else NotebookLightColors
    MaterialTheme(
        colorScheme = colors,
        typography = Typography(),
        content = content
    )
}
