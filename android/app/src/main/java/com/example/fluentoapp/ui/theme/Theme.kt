package com.example.fluentoapp.ui.theme

import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val LightColorScheme = lightColorScheme(
    primary          = Indigo600,
    onPrimary        = White,
    primaryContainer = Indigo100,
    onPrimaryContainer = Indigo600,
    secondary        = Coral500,
    onSecondary      = White,
    secondaryContainer = Coral100,
    background       = Background,
    onBackground     = Slate900,
    surface          = White,
    onSurface        = Slate900,
    onSurfaceVariant = Slate400,
    error            = Error,
    outline          = Slate100
)

@Composable
fun FluentoAppTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = LightColorScheme,
        typography  = Typography,
        content     = content
    )
}