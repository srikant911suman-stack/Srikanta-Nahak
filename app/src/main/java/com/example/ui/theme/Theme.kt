package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

/**
 * Strict Light-Mode-Only Material 3 ColorScheme locked exclusively to:
 * - CREAM (#E3DAC9)
 * - FOREST (#183630)
 * - GOLD (#E5C690)
 */
private val CivantaStrictLightColorScheme = lightColorScheme(
    primary = CivantaForest,
    onPrimary = CivantaCream,
    primaryContainer = CivantaGold,
    onPrimaryContainer = CivantaForest,
    secondary = CivantaForest,
    onSecondary = CivantaGold,
    secondaryContainer = CivantaForestTint,
    onSecondaryContainer = CivantaForest,
    tertiary = CivantaGold,
    onTertiary = CivantaForest,
    tertiaryContainer = CivantaGoldSoft,
    onTertiaryContainer = CivantaForest,
    error = CivantaForest,
    onError = CivantaGold,
    errorContainer = CivantaGold,
    onErrorContainer = CivantaForest,
    background = CivantaCream,
    onBackground = CivantaForest,
    surface = CivantaCream,
    onSurface = CivantaForest,
    surfaceVariant = CivantaForestTint,
    onSurfaceVariant = CivantaForestMuted,
    surfaceContainerLowest = CivantaCream,
    surfaceContainerLow = CivantaCream,
    surfaceContainer = CivantaForestTint,
    surfaceContainerHigh = CivantaForestTintStrong,
    surfaceContainerHighest = CivantaGoldSoft,
    inverseSurface = CivantaForest,
    inverseOnSurface = CivantaCream,
    inversePrimary = CivantaGold,
    outline = CivantaForestBorder,
    outlineVariant = CivantaForestDivider,
    scrim = CivantaForest
)

val CivantaShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun CivantaTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = CivantaStrictLightColorScheme,
        typography = CivantaTypography,
        shapes = CivantaShapes,
        content = content
    )
}
