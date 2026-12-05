package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val ColorOutlineSubtle = androidx.compose.ui.graphics.Color(0xFF33476E)

private val HimalayanDarkColorScheme = darkColorScheme(
    primary = MarigoldGold,
    onPrimary = SacredIndigo,
    primaryContainer = HimalayanCrimson,
    onPrimaryContainer = SnowWhite,
    secondary = HimalayanCrimsonBright,
    onSecondary = SnowWhite,
    secondaryContainer = SacredBlue,
    onSecondaryContainer = SnowWhite,
    tertiary = AlpineJade,
    onTertiary = SnowWhite,
    background = SacredIndigo,
    onBackground = SnowWhite,
    surface = AlpineSlate,
    onSurface = SnowWhite,
    surfaceVariant = AlpineSurfaceHigh,
    onSurfaceVariant = MistSilver,
    outline = WarmBrass,
    outlineVariant = ColorOutlineSubtle,
    error = RhododendronRose,
    onError = SnowWhite
)

val HimJodiShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun HimJodiTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = HimalayanDarkColorScheme,
        typography = HimJodiTypography,
        shapes = HimJodiShapes,
        content = content
    )
}
