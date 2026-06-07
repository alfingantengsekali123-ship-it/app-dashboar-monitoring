package com.example.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val DarkGlassColorScheme = darkColorScheme(
    primary = DarkPrimary,
    onPrimary = OnPrimaryGreen,
    secondary = DlhkGreenSecondary,
    background = SolidDarkBackground,
    surface = DarkSurface,
    onBackground = Color.White,
    onSurface = Color.White,
    surfaceVariant = DarkSurface,
    onSurfaceVariant = Color.White
)

@Composable
fun MyApplicationTheme(
    darkTheme: Boolean = true, // We always default to the beautiful Dark Glassmorphism theme as requested
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = DarkGlassColorScheme,
        typography = Typography,
        content = content
    )
}
