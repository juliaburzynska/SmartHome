package com.example.smarthome.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable

private val LightColorScheme = lightColorScheme(
    primary = ClassicPurple,
    secondary = Lavender,
    tertiary = SoftPink,
    background = LightBackground,
    surface = LightSurface,
    onPrimary = White,
    onSecondary = OnLight,
    onTertiary = OnLight,
    onBackground = OnLight,
    onSurface = OnLight
)

private val DarkColorScheme = darkColorScheme(
    primary = ClassicPurple,
    secondary = PurpleAccent,
    tertiary = TealAccent,
    background = DarkBackground,
    surface = DarkSurface,
    onPrimary = White,
    onSecondary = White,
    onTertiary = DarkBackground,
    onBackground = OnDark,
    onSurface = OnDark
)

@Composable
fun SmartHomeTheme(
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