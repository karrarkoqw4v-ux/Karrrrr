package com.kariivoi.app.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

val KariiInk = Color(0xFF050407)
val KariiPurple = Color(0xFFC000F2)
val KariiHeaderPurple = Color(0xFF45105C)
val KariiMuted = Color(0xFFB9B4BF)

private val KariiColors = darkColorScheme(
    primary = KariiPurple,
    onPrimary = Color.White,
    background = KariiInk,
    surface = Color(0xFF17131B),
    onBackground = Color.White,
    onSurface = Color.White,
    onSurfaceVariant = KariiMuted
)

@Composable fun KariiTheme(content: @Composable () -> Unit) {
    MaterialTheme(colorScheme = KariiColors, content = content)
}
