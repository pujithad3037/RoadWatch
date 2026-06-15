package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val DarkColorScheme = darkColorScheme(
    primary = SafetyOrange,
    onPrimary = Color.White,
    primaryContainer = SafetyOrangeDark,
    onPrimaryContainer = Color.White,
    secondary = OrangeAccent,
    onSecondary = Color.White,
    background = SlateDark,
    surface = SlateMedium,
    onBackground = OffBlack,
    onSurface = OffBlack,
    error = HazardRed,
    onError = Color.White,
    surfaceVariant = SlateLight,
    onSurfaceVariant = OffBlack
)

private val LightColorScheme = lightColorScheme(
    primary = SafetyOrange,
    onPrimary = Color.White,
    primaryContainer = SafetyOrangeDark,
    onPrimaryContainer = Color.White,
    secondary = OrangeAccent,
    onSecondary = Color.White,
    background = SlateDark,
    surface = SlateMedium,
    onBackground = OffBlack,
    onSurface = OffBlack,
    error = HazardRed,
    onError = Color.White,
    surfaceVariant = SlateLight,
    onSurfaceVariant = OffBlack
)

@Composable
fun MyApplicationTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}
