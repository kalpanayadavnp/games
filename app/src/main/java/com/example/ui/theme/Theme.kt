package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

private val SafariLightColorScheme = lightColorScheme(
    primary = JungleEmerald,
    onPrimary = Color.White,
    primaryContainer = JungleEmeraldContainer,
    onPrimaryContainer = OnJungleEmeraldContainer,
    secondary = MangoSunshine,
    onSecondary = Color.White,
    secondaryContainer = MangoSunshineContainer,
    onSecondaryContainer = OnMangoSunshineContainer,
    tertiary = LagoonTeal,
    onTertiary = Color.White,
    tertiaryContainer = LagoonTealContainer,
    onTertiaryContainer = OnLagoonTealContainer,
    background = JungleBackground,
    onBackground = ForestInk,
    surface = JungleSurface,
    onSurface = ForestInk,
    surfaceVariant = JungleSurfaceVariant,
    onSurfaceVariant = ForestMutedInk,
    outline = JungleSandBorder,
    error = SoftErrorRed,
    onError = Color.White
)

val SafariShapes = Shapes(
    small = RoundedCornerShape(14.dp),
    medium = RoundedCornerShape(22.dp),
    large = RoundedCornerShape(28.dp),
    extraLarge = RoundedCornerShape(32.dp)
)

@Composable
fun SafariSproutsTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = SafariLightColorScheme,
        typography = SafariTypography,
        shapes = SafariShapes,
        content = content
    )
}
