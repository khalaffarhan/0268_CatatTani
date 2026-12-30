package com.example.frontend.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val LightColors = lightColorScheme(
    primary = HijauTua,
    onPrimary = Color.White,
    primaryContainer = HijauPucat,
    onPrimaryContainer = Color(0xFF0B2A0D),
    secondary = Cokelat,
    onSecondary = Color.White,
    background = Krem,
    surface = Krem
)

private val DarkColors = darkColorScheme(
    primary = HijauMuda,
    onPrimary = Color(0xFF0B2A0D),
    primaryContainer = Color(0xFF1F4A22),
    onPrimaryContainer = HijauPucat,
    secondary = Color(0xFFE5C09A),
    background = Gelap,
    surface = Gelap
)

@Composable
fun FrontendTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = if (darkTheme) DarkColors else LightColors,
        typography = Typography,
        content = content
    )
}