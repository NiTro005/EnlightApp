package com.example.enlightapp.presentation.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val EnlightDarkColorScheme = darkColorScheme(
    primary = EnlightPrimary,
    onPrimary = Color.White,
    primaryContainer = EnlightPrimaryContainer,
    onPrimaryContainer = EnlightOnPrimaryContainer,
    secondary = Color(0xFFC4B5FD),
    onSecondary = Color(0xFF211735),
    secondaryContainer = EnlightSurfaceElevated,
    onSecondaryContainer = EnlightText,
    tertiary = Color(0xFF8BD8D0),
    background = EnlightBackground,
    onBackground = EnlightText,
    surface = EnlightSurface,
    onSurface = EnlightText,
    surfaceVariant = EnlightSurfaceVariant,
    onSurfaceVariant = EnlightTextSecondary,
    outline = EnlightOutline,
    error = EnlightError
)

@Composable
fun EnlightAppTheme(
    darkTheme: Boolean = true,
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = EnlightDarkColorScheme,
        typography = Typography,
        content = content
    )
}
