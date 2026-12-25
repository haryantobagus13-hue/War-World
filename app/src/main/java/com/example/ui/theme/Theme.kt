package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val WarWorldColorScheme = darkColorScheme(
    primary = RoyalGold,
    onPrimary = TextOnGold,
    primaryContainer = RoyalGoldDeep,
    onPrimaryContainer = TextPrimary,
    secondary = ArcaneSapphire,
    onSecondary = ObsidianBg,
    secondaryContainer = ArcaneSapphireDeep,
    onSecondaryContainer = TextPrimary,
    tertiary = ImperialCrimson,
    onTertiary = TextPrimary,
    tertiaryContainer = ImperialCrimsonDeep,
    onTertiaryContainer = TextPrimary,
    background = ObsidianBg,
    onBackground = TextPrimary,
    surface = ObsidianSurface,
    onSurface = TextPrimary,
    surfaceVariant = ObsidianSurfaceElevated,
    onSurfaceVariant = TextSecondary,
    surfaceContainerLowest = ObsidianBg,
    surfaceContainerLow = ObsidianSurface,
    surfaceContainer = ObsidianSurfaceElevated,
    surfaceContainerHigh = ObsidianSurfaceHigh,
    surfaceContainerHighest = ObsidianBorder,
    outline = ObsidianBorder,
    outlineVariant = GoldBorderSubtle,
    error = ImperialCrimson,
    onError = TextPrimary,
)

val WarWorldShapes = Shapes(
    extraSmall = RoundedCornerShape(8.dp),
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(20.dp),
    extraLarge = RoundedCornerShape(28.dp),
)

@Composable
fun WarWorldTheme(
    content: @Composable () -> Unit,
) {
    MaterialTheme(
        colorScheme = WarWorldColorScheme,
        typography = WarWorldTypography,
        shapes = WarWorldShapes,
        content = content,
    )
}
