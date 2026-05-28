package com.example.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val CyberpunkColorScheme = darkColorScheme(
    primary = CyberOrange,
    onPrimary = PureBlack,
    primaryContainer = DarkNeonOrange,
    onPrimaryContainer = TextWhite,
    secondary = SoftNeonOrange,
    onSecondary = PureBlack,
    tertiary = CyberGold,
    background = PureBlack,
    onBackground = TextWhite,
    surface = CyberGray,
    onSurface = TextWhite,
    surfaceVariant = DarkGray,
    onSurfaceVariant = TextGray,
    error = ErrorRed,
    onError = PureBlack,
    outline = HighContrastGray
)

@Composable
fun MyApplicationTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = CyberpunkColorScheme,
        typography = Typography,
        content = content
    )
}
