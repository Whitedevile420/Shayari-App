package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val RoyalDarkColorScheme = darkColorScheme(
    primary = AntiqueGold,
    onPrimary = ObsidianVoid,
    primaryContainer = ColorHolder.GoldContainer,
    onPrimaryContainer = BrightGold,
    secondary = CrimsonHeart,
    onSecondary = WarmIvory,
    secondaryContainer = DeepCrimson,
    onSecondaryContainer = BrightRose,
    tertiary = RoyalEmerald,
    onTertiary = WarmIvory,
    background = ObsidianVoid,
    onBackground = WarmIvory,
    surface = VelvetCharcoal,
    onSurface = WarmIvory,
    surfaceVariant = PlumShadow,
    onSurfaceVariant = MutedParchment,
    surfaceContainerLowest = ObsidianVoid,
    surfaceContainerLow = MidnightBase,
    surfaceContainer = VelvetCharcoal,
    surfaceContainerHigh = PlumShadow,
    surfaceContainerHighest = DeepSlateVelvet,
    outline = GoldHairline,
    outlineVariant = ColorHolder.SubtleDivider,
    error = CrimsonHeart,
    onError = WarmIvory
)

private object ColorHolder {
    val GoldContainer = androidx.compose.ui.graphics.Color(0xFF312714)
    val SubtleDivider = androidx.compose.ui.graphics.Color(0xFF2B2435)
}

val ShayariShapes = Shapes(
    extraSmall = RoundedCornerShape(6.dp),
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun ShayariMahalTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = RoyalDarkColorScheme,
        typography = ShayariTypography,
        shapes = ShayariShapes,
        content = content
    )
}
