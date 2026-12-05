package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val AstralDarkColorScheme = darkColorScheme(
    primary = ChampagneGold,
    onPrimary = ObsidianVoid,
    primaryContainer = DarkGoldContainer,
    onPrimaryContainer = ChampagneGold,
    secondary = AmethystGlow,
    onSecondary = IvoryMist,
    secondaryContainer = DeepAmethystContainer,
    onSecondaryContainer = IvoryMist,
    tertiary = RoseStardust,
    onTertiary = ObsidianVoid,
    tertiaryContainer = DeepRoseContainer,
    onTertiaryContainer = RoseStardust,
    background = ObsidianVoid,
    onBackground = IvoryMist,
    surface = RoyalAbyss,
    onSurface = IvoryMist,
    surfaceVariant = VelvetPlum,
    onSurfaceVariant = LavenderAsh,
    surfaceContainerLow = RoyalAbyss,
    surfaceContainer = VelvetPlum,
    surfaceContainerHigh = AmethystPanel,
    outline = DeepIndigoBorder,
    outlineVariant = BurnishedGold,
    error = CrimsonDanger,
    onError = ObsidianVoid
)

val AstralShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun AstralMaidensTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = AstralDarkColorScheme,
        typography = AstralTypography,
        shapes = AstralShapes,
        content = content
    )
}
