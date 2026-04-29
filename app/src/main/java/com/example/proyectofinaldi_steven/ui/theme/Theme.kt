package com.example.proyectofinaldi_steven.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val DarkColorScheme = darkColorScheme(
    primary = Sand,
    secondary = Color(0xFFFF6B6B),
    tertiary = Color(0xFF60A5FA),
    background = Night,
    surface = Color(0xFF111C2D),
    onPrimary = Night,
    onSecondary = Night,
    onTertiary = Night,
    onBackground = Sand,
    onSurface = Sand,
    primaryContainer = Color(0xFF7A1020),
    secondaryContainer = Color(0xFF123C73),
    surfaceVariant = Color(0xFF18283D),
    onSurfaceVariant = Color(0xFFB3C6E6),
)

private val LightColorScheme = lightColorScheme(
    primary = Bark,
    secondary = Moss,
    tertiary = Pine,
    background = Cream,
    surface = Color(0xFFFFFFFF),
    onPrimary = Cream,
    onSecondary = Cream,
    onTertiary = Cream,
    onBackground = Cocoa,
    onSurface = Cocoa,
    primaryContainer = Color(0xFFFFE1E6),
    secondaryContainer = Color(0xFFDCEBFF),
    surfaceVariant = Color(0xFFF0F5FF),
    onSurfaceVariant = Color(0xFF42526B),
)

@Composable
fun ProyectoFinalDI_StevenTheme(
    darkTheme: Boolean = false,
    content: @Composable () -> Unit,
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content,
    )
}
