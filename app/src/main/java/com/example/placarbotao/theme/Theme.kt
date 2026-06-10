package com.example.placarbotao.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable

private val PremiumDarkColorScheme = darkColorScheme(
    primary = PremiumAccent,
    onPrimary = PremiumText,
    secondary = PremiumAccentGlow,
    onSecondary = PremiumText,
    tertiary = PremiumSuccess,
    onTertiary = PremiumText,
    background = PremiumBackground,
    onBackground = PremiumText,
    surface = PremiumCard,
    onSurface = PremiumText,
    outline = PremiumOutline,
    error = PremiumDanger,
    onError = PremiumText
)

private val LightColorScheme = lightColorScheme(
    primary = LightAccent,
    onPrimary = LightCard,
    secondary = LightAccentGlow,
    onSecondary = LightCard,
    tertiary = LightSuccess,
    onTertiary = LightCard,
    background = LightBackground,
    onBackground = LightText,
    surface = LightCard,
    onSurface = LightText,
    outline = LightOutline,
    error = LightDanger,
    onError = LightCard
)

private val GrassColorScheme = darkColorScheme(
    primary = GrassAccent,
    onPrimary = GrassText,
    secondary = GrassAccentGlow,
    onSecondary = GrassText,
    tertiary = GrassSuccess,
    onTertiary = GrassText,
    background = GrassBackground,
    onBackground = GrassText,
    surface = GrassCard,
    onSurface = GrassText,
    outline = GrassOutline,
    error = GrassDanger,
    onError = GrassText
)

private val NeonColorScheme = darkColorScheme(
    primary = NeonAccent,
    onPrimary = NeonText,
    secondary = NeonAccentGlow,
    onSecondary = NeonText,
    tertiary = NeonSuccess,
    onTertiary = NeonText,
    background = NeonBackground,
    onBackground = NeonText,
    surface = NeonCard,
    onSurface = NeonText,
    outline = NeonOutline,
    error = NeonDanger,
    onError = NeonText
)

@Composable
fun PlacarBotaoTheme(
    themeName: String = "PREMIUM",
    content: @Composable () -> Unit
) {
    val colorScheme = when (themeName) {
        "TV_LIGHT" -> LightColorScheme
        "GRASS_GREEN" -> GrassColorScheme
        "DARK_NEON" -> NeonColorScheme
        else -> PremiumDarkColorScheme // "PREMIUM" or default
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}
