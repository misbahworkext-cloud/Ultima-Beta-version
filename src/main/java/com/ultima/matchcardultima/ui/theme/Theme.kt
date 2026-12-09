package com.ultima.matchcardultima.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val UltimaColorScheme = lightColorScheme(
    primary = Color(0xFF6C4AB6),       // Playful Royal Purple
    onPrimary = Color.White,
    secondary = Color(0xFFFF8C42),     // Warm Tangerine Accent
    onSecondary = Color.White,
    background = Color(0xFFF6F4FF),    // Soft Lavender Tint Background
    surface = Color.White,
    onBackground = Color(0xFF1E1B2E),
    onSurface = Color(0xFF1E1B2E)
)

@Composable
fun MatchCardUltimaTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = UltimaColorScheme,
        content = content
    )
}