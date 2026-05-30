package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable

private val DarkColorScheme = darkColorScheme(
    primary = BrandBlueLight,
    onPrimary = Slate900,
    primaryContainer = Slate900,
    onPrimaryContainer = PurifyColor(PureWhite),
    secondary = OrangeBadge,
    onSecondary = Slate900,
    tertiary = SuccessGreen,
    background = Slate900,
    surface = Slate900,
    onBackground = PurifyColor(PureWhite),
    onSurface = PurifyColor(PureWhite),
    outline = Slate700
)

private val LightColorScheme = lightColorScheme(
    primary = BrandBlue,
    onPrimary = PureWhite,
    primaryContainer = PureWhite,
    onPrimaryContainer = Slate900,
    secondary = OrangeBadge,
    onSecondary = PureWhite,
    secondaryContainer = OrangeContainer,
    onSecondaryContainer = OrangeText,
    tertiary = SuccessGreen,
    background = WarmBackground,
    surface = PureWhite,
    onBackground = Slate900,
    onSurface = Slate900,
    surfaceVariant = Slate100,
    onSurfaceVariant = Slate500,
    outline = Slate200
)

private fun PurifyColor(color: androidx.compose.ui.graphics.Color) = color

@Composable
fun MyApplicationTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    dynamicColor: Boolean = false, // Set to false to preserve the Professional Polish design
    content: @Composable () -> Unit,
) {
    val colorScheme = if (darkTheme) {
        DarkColorScheme
    } else {
        LightColorScheme
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}
