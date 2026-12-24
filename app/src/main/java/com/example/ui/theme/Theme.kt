package com.example.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable

private val StarkColorScheme = darkColorScheme(
    primary = StarkCyan,
    onPrimary = StarkNavyDark,
    primaryContainer = StarkSurfaceVariant,
    onPrimaryContainer = StarkCyan,
    secondary = StarkGold,
    onSecondary = StarkNavyDark,
    secondaryContainer = StarkSurfaceDark,
    onSecondaryContainer = StarkGold,
    tertiary = StarkCrimson,
    onTertiary = StarkNavyDark,
    background = StarkNavyDark,
    onBackground = StarkTextPrimary,
    surface = StarkSurfaceDark,
    onSurface = StarkTextPrimary,
    surfaceVariant = StarkSurfaceVariant,
    onSurfaceVariant = StarkTextSecondary,
    outline = StarkBorder,
    error = StarkCrimson,
    onError = StarkNavyDark
)

@Composable
fun FridayTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = StarkColorScheme,
        typography = Typography,
        content = content
    )
}

@Composable
fun MyApplicationTheme(
    darkTheme: Boolean = true,
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit
) {
    FridayTheme(content = content)
}
