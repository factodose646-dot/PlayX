package com.zaidiinteractive.playx.app.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable

private val PlayXDarkColorScheme = darkColorScheme(
    primary = PlayXColors.PurplePrimary,
    onPrimary = PlayXColors.TextPrimary,
    primaryContainer = PlayXColors.PurpleContainer,
    onPrimaryContainer = PlayXColors.PurpleBright,
    secondary = PlayXColors.CyanSecondary,
    onSecondary = PlayXColors.Obsidian,
    secondaryContainer = PlayXColors.CyanContainer,
    onSecondaryContainer = PlayXColors.CyanBright,
    tertiary = PlayXColors.CyanBright,
    background = PlayXColors.Obsidian,
    onBackground = PlayXColors.TextPrimary,
    surface = PlayXColors.Charcoal,
    onSurface = PlayXColors.TextPrimary,
    surfaceVariant = PlayXColors.SurfaceElevated,
    onSurfaceVariant = PlayXColors.TextSecondary,
    outline = PlayXColors.SurfaceBorder,
    error = PlayXColors.ErrorRed,
    onError = PlayXColors.TextPrimary
)

@Composable
fun PlayXTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = PlayXDarkColorScheme,
        typography = PlayXTypography,
        content = content
    )
}
