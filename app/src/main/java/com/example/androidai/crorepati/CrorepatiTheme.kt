package com.example.androidai.crorepati

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

val GoldColor = Color(0xFFF2C14E)
val CorrectColor = Color(0xFF2E9E62)
val WrongColor = Color(0xFFD9534F)

val CrorepatiDarkColors = darkColorScheme(
    background = Color(0xFF0B1D3A),
    onBackground = Color(0xFFFFFFFF),
    surface = Color(0xFF13294B),
    onSurface = Color(0xFFFFFFFF),
    surfaceVariant = Color(0xFF1C3A68),
    onSurfaceVariant = Color(0xFFDCDCDC),
    primary = Color(0xFFF2C14E),
    onPrimary = Color(0xFF0B1D3A),
    primaryContainer = Color(0xFF2B4D7E),
    onPrimaryContainer = Color(0xFFF2C14E),
    secondary = Color(0xFF2E9E62),
    onSecondary = Color(0xFFFFFFFF),
    error = Color(0xFFD9534F),
    onError = Color(0xFFFFFFFF),
    outline = Color(0xFF2B4D7E)
)

val CrorepatiLightColors = lightColorScheme(
    background = Color(0xFFF0F4F8),
    onBackground = Color(0xFF0B1D3A),
    surface = Color(0xFFFFFFFF),
    onSurface = Color(0xFF0B1D3A),
    surfaceVariant = Color(0xFFE2E8F0),
    onSurfaceVariant = Color(0xFF334155),
    primary = Color(0xFFD9A01C),
    onPrimary = Color(0xFFFFFFFF),
    primaryContainer = Color(0xFFFEF3C7),
    onPrimaryContainer = Color(0xFF78350F),
    secondary = Color(0xFF2E9E62),
    onSecondary = Color(0xFFFFFFFF),
    error = Color(0xFFD9534F),
    onError = Color(0xFFFFFFFF),
    outline = Color(0xFFCBD5E1)
)

@Composable
fun CrorepatiTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colors = if (darkTheme) CrorepatiDarkColors else CrorepatiLightColors
    MaterialTheme(
        colorScheme = colors,
        typography = Typography(),
        content = content
    )
}
