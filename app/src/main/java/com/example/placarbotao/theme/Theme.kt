package com.example.placarbotao.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val StadiumColorScheme = darkColorScheme(
    primary = NeonLime,
    onPrimary = Color.Black,
    secondary = NeonGreen,
    onSecondary = Color.Black,
    tertiary = NeonBlue,
    onTertiary = Color.White,
    background = StadiumDarkBg,
    onBackground = StadiumWhite,
    surface = StadiumDarkCard,
    onSurface = StadiumWhite,
    outline = StadiumDarkOutline,
    error = NeonRed,
    onError = Color.White
)

@Composable
fun PlacarBotaoTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = StadiumColorScheme,
        typography = Typography,
        content = content
    )
}
