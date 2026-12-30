package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val DepthXDarkColorScheme = darkColorScheme(
    primary = ElectricIndigo,
    onPrimary = OnAccentDark,
    primaryContainer = ObsidianSurfaceHigh,
    onPrimaryContainer = TextPrimary,
    secondary = IceCyan,
    onSecondary = OnAccentDark,
    secondaryContainer = ObsidianSurfaceElevated,
    onSecondaryContainer = IceCyan,
    tertiary = ChampagneGold,
    onTertiary = OnAccentDark,
    background = ObsidianBg,
    onBackground = TextPrimary,
    surface = ObsidianSurface,
    onSurface = TextPrimary,
    surfaceVariant = ObsidianSurfaceElevated,
    onSurfaceVariant = TextSecondary,
    outline = HairlineBorder,
    outlineVariant = SubtleGlass
)

val DepthXShapes = Shapes(
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(18.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(30.dp)
)

@Composable
fun DepthXTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = DepthXDarkColorScheme,
        typography = AppTypography,
        shapes = DepthXShapes,
        content = content
    )
}
