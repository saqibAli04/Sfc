package com.example.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val DarkColorScheme = darkColorScheme(
    primary = VibrantGreenDark,
    secondary = TurfGreen,
    tertiary = AccentGold,
    background = VibrantBg,
    surface = VibrantCardWhite,
    onPrimary = Color.White,
    onSecondary = Color.White,
    onTertiary = Color.Black,
    onBackground = VibrantText,
    onSurface = VibrantText,
    primaryContainer = VibrantGreenHeader,
    onPrimaryContainer = VibrantText
)

private val LightColorScheme = lightColorScheme(
    primary = VibrantGreenDark,
    secondary = TurfGreen,
    tertiary = AccentGold,
    background = VibrantBg,
    surface = VibrantCardWhite,
    onPrimary = Color.White,
    onSecondary = Color.White,
    onTertiary = Color.Black,
    onBackground = VibrantText,
    onSurface = VibrantText,
    primaryContainer = VibrantGreenHeader,
    onPrimaryContainer = VibrantText
)

@Composable
fun MyApplicationTheme(
    darkTheme: Boolean = false, // Vibrant Palette is light/vibrant by default
    content: @Composable () -> Unit,
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}
