package com.badro.hayatiai.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color


private val LightColors = lightColorScheme(
    primary = PrimaryColor,
    secondary = SecondaryColor,
    background = BackgroundColor,
    surface = SurfaceColor,
    onBackground = TextColor,
    onPrimary = Color.White
)

private val DarkColors = darkColorScheme(
    primary = PrimaryDarkColor,
    secondary = SecondaryDarkColor,
    background = BackgroundDarkColor,
    surface = SurfaceDarkColor,
    onBackground = TextDarkColor,
    onPrimary = Color.Black
)

@Composable
fun HayatiaiTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colors = if (darkTheme) DarkColors else LightColors

    MaterialTheme(
        colorScheme = colors,
        typography = AppTypography, // سنضيفها بعدين إن ما كانت موجودة
        content = content
    )
}
