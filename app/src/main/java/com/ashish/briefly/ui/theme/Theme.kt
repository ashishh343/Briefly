package com.ashish.briefly.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val LightColorScheme = lightColorScheme(
    primary = Coral,
    onPrimary = White,
    primaryContainer = CoralLight,
    onPrimaryContainer = White,
    secondary = DeepNavy,
    onSecondary = White,
    background = White,
    onBackground = DeepNavy,
    surface = White,
    onSurface = DeepNavy,
    surfaceVariant = LightGray,
    onSurfaceVariant = Slate,
    outline = BorderGray,
    tertiary = Mint,
    onTertiary = White
)

@Composable
fun BrieflyTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = LightColorScheme,
        typography = BrieflyTypography,
        content = content
    )
}
