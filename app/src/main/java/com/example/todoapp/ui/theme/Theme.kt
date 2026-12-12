package com.example.todoapp.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val LightColorScheme = lightColorScheme(
    primary = Indigo600,
    onPrimary = Color.White,
    primaryContainer = Indigo50,
    onPrimaryContainer = Indigo900,
    secondary = Sky500,
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFE0F2FE),
    onSecondaryContainer = Color(0xFF075985),
    tertiary = Amber500,
    onTertiary = Color(0xFF3B2500),
    background = Color(0xFFF6F7FB),
    onBackground = Color(0xFF1B1B21),
    surface = Color(0xFFF6F7FB),
    onSurface = Color(0xFF1B1B21),
    surfaceVariant = Color(0xFFE6E8F0),
    onSurfaceVariant = Color(0xFF4A4D57),
    outline = Color(0xFF8E919B),
    outlineVariant = Color(0xFFD9DBE3),
    error = Color(0xFFBA1A1A),
    onError = Color.White,
    errorContainer = Color(0xFFFFDAD6),
    onErrorContainer = Color(0xFF410002),
    surfaceContainerLowest = Color.White,
    surfaceContainerLow = Color.White,
    surfaceContainer = Color(0xFFF1F2F8),
    surfaceContainerHigh = Color(0xFFEBECF3),
    surfaceContainerHighest = Color(0xFFE5E6EE)
)

private val DarkColorScheme = darkColorScheme(
    primary = Indigo300,
    onPrimary = Color(0xFF1B2478),
    primaryContainer = Indigo800,
    onPrimaryContainer = Indigo50,
    secondary = Sky300,
    onSecondary = Color(0xFF003246),
    secondaryContainer = Sky900,
    onSecondaryContainer = Color(0xFFE0F2FE),
    tertiary = Amber300,
    onTertiary = Color(0xFF3B2500),
    background = Color(0xFF111318),
    onBackground = Color(0xFFE6E7EC),
    surface = Color(0xFF111318),
    onSurface = Color(0xFFE6E7EC),
    surfaceVariant = Color(0xFF44464F),
    onSurfaceVariant = Color(0xFFC4C6D0),
    outline = Color(0xFF8E909A),
    outlineVariant = Color(0xFF383A42),
    error = Color(0xFFFFB4AB),
    onError = Color(0xFF690005),
    errorContainer = Color(0xFF93000A),
    onErrorContainer = Color(0xFFFFDAD6),
    surfaceContainerLowest = Color(0xFF0C0E13),
    surfaceContainerLow = Color(0xFF191C22),
    surfaceContainer = Color(0xFF1D2026),
    surfaceContainerHigh = Color(0xFF272A31),
    surfaceContainerHighest = Color(0xFF32353C)
)

@Composable
fun TodoAppTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme,
        typography = AppTypography,
        content = content
    )
}
