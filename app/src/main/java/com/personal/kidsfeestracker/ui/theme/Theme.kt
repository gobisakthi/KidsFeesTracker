package com.personal.kidsfeestracker.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val LightColors = lightColorScheme(
    primary = PlumPrimary,
    onPrimary = Color.White,
    primaryContainer = LavenderSurface,
    onPrimaryContainer = PlumDark,
    secondary = RoseAccent,
    onSecondary = Color.White,
    tertiary = CoralGold,
    background = WarmBackground,
    surface = Color.White,
    onSurfaceVariant = Color(0xFF6B7280),
)

@Composable
fun KidsFeesTrackerTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = LightColors,
        content = content,
    )
}