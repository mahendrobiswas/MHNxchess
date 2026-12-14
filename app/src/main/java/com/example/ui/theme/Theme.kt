package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val DarkColorScheme = darkColorScheme(
    primary = NeonCyan,
    secondary = ElectricPink,
    tertiary = CelestialSlate,
    background = DeepSpaceBlack,
    surface = CosmicIndigo,
    onPrimary = DeepSpaceBlack,
    onSecondary = DeepSpaceBlack,
    onBackground = StarryWhite,
    onSurface = StarryWhite,
    surfaceVariant = DarkBorderIndigo,
    onSurfaceVariant = CelestialSlate
)

// We keep a fallback light theme, but default to a premium high-contrast celestial feel
private val LightColorScheme = lightColorScheme(
    primary = Color(0xFF00ADB5),
    secondary = Color(0xFFE040FB),
    tertiary = Color(0xFF625B71),
    background = Color(0xFFF9F7F7),
    surface = Color(0xFFFFFFFF),
    onPrimary = Color.White,
    onSecondary = Color.White,
    onBackground = Color(0xFF112D4E),
    onSurface = Color(0xFF112D4E)
)

@Composable
fun MyApplicationTheme(
    darkTheme: Boolean = true, // Force dark celestial theme for the ultimate aesthetic vibe by default
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}
