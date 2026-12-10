package com.example.bandrehearsal.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val BandRehearsalColors = darkColorScheme(
    primary = Color(0xFFB9A7FF),
    onPrimary = Color(0xFF1E1147),
    background = Color(0xFF111318),
    onBackground = Color(0xFFF2F3F5),
    surface = Color(0xFF1A1D24),
    onSurface = Color(0xFFF2F3F5),
    surfaceVariant = Color(0xFF343945),
    onSurfaceVariant = Color(0xFFB6BBC6),
    outline = Color(0xFF343945),
)

@Composable
fun BandRehearsalTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = BandRehearsalColors,
        content = content,
    )
}
