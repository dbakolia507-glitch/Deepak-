package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val DarkColorScheme = darkColorScheme(
    primary = EcoPrimaryGreen,
    onPrimary = Color.Black,
    primaryContainer = EcoPrimaryDark,
    onPrimaryContainer = Color.White,
    secondary = EcoSecondaryGold,
    onSecondary = Color.Black,
    secondaryContainer = Color(0xFF78350F),
    onSecondaryContainer = Color.White,
    tertiary = EcoTertiaryCyan,
    background = EcoDarkBackground,
    onBackground = TextPrimaryLight,
    surface = EcoDarkSurface,
    onSurface = TextPrimaryLight,
    surfaceVariant = EcoDarkSurfaceVariant,
    onSurfaceVariant = TextSecondaryLight,
    outline = EcoDarkCardBorder
)

private val LightColorScheme = lightColorScheme(
    primary = EcoPrimaryDark,
    onPrimary = Color.White,
    primaryContainer = Color(0xFFD1FAE5),
    onPrimaryContainer = Color(0xFF064E3B),
    secondary = EcoSecondaryGold,
    onSecondary = Color.Black,
    tertiary = EcoTertiaryCyan,
    background = Color(0xFFF0FDF4),
    onBackground = TextDark,
    surface = Color.White,
    onSurface = TextDark,
    surfaceVariant = Color(0xFFDCFCE7),
    onSurfaceVariant = Color(0xFF166534),
    outline = Color(0xFFA7F3D0)
)

@Composable
fun EcoRecycleTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else DarkColorScheme // Force dark game aesthetic for rich tycoon vibe

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}
