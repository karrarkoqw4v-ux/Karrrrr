package com.kariivoi.app.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val KariiColors = darkColorScheme(
    primary = Color(0xFF9B83FF), onPrimary = Color(0xFF160D32),
    secondary = Color(0xFF61C7F2), background = Color(0xFF090A10),
    surface = Color(0xFF12141D), surfaceVariant = Color(0xFF202331),
    onBackground = Color(0xFFF4F3FA), onSurface = Color(0xFFF4F3FA),
    onSurfaceVariant = Color(0xFFA5A8B8), outline = Color(0xFF343747)
)

@Composable fun KariiTheme(content: @Composable () -> Unit) {
    MaterialTheme(colorScheme = KariiColors, content = content)
}
