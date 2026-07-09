package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable

private val DarkColorScheme = darkColorScheme(
    primary = DarkSleekIndigo,
    secondary = DarkSleekOrange,
    tertiary = SleekBlue,
    background = DarkSleekBackground,
    surface = DarkSleekSurface,
    onPrimary = DarkSleekBackground,
    onSecondary = DarkSleekBackground,
    onTertiary = DarkSleekBackground,
    onBackground = DarkTextWhite,
    onSurface = DarkTextWhite,
    error = SleekRed
)

private val LightColorScheme = lightColorScheme(
    primary = SleekIndigo,
    secondary = SleekOrange,
    tertiary = SleekBlue,
    background = SleekBackground,
    surface = SleekSurface,
    onPrimary = SleekBackground,
    onSecondary = SleekBackground,
    onTertiary = SleekBackground,
    onBackground = SleekSlate900,
    onSurface = SleekSlate900,
    error = SleekRed
)

@Composable
fun MyApplicationTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit,
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}
