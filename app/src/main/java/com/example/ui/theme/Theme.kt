package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val NeemaChristmasColorScheme = darkColorScheme(
    primary = CrimsonPrimary,
    onPrimary = CreamWhite,
    primaryContainer = CrimsonDark,
    onPrimaryContainer = CreamWhite,
    secondary = GoldStar,
    onSecondary = NightSkyDeep,
    secondaryContainer = NightButton,
    onSecondaryContainer = CreamWhite,
    tertiary = HeartPink,
    onTertiary = NightSkyDeep,
    background = NightSkyBase,
    onBackground = CreamWhite,
    surface = NightSkyNav,
    onSurface = CreamWhite,
    surfaceVariant = NightButton,
    onSurfaceVariant = SnowNear,
    outline = GoldStar.copy(alpha = 0.45f),
    error = OrnamentRed,
    onError = CreamWhite
)

private val AppShapes = Shapes(
    small = RoundedCornerShape(8.dp),
    medium = RoundedCornerShape(14.dp),
    large = RoundedCornerShape(20.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun NeemaChristmasTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = NeemaChristmasColorScheme,
        typography = AppTypography,
        shapes = AppShapes,
        content = content
    )
}
