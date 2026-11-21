package com.example.ui.theme

import androidx.compose.ui.graphics.Color

/**
 * STRICT 3-COLOR CIVANTA LIGHT-MODE PALETTE.
 * No other hex colors (no pure white, pure black, gray, red, blue, or extra greens) are permitted.
 */
val CivantaCream = Color(0xFFE3DAC9)
val CivantaForest = Color(0xFF183630)
val CivantaGold = Color(0xFFE5C690)

// Opacity-only hierarchy tokens strictly derived from the 3 official colors
val CivantaForestMuted = CivantaForest.copy(alpha = 0.72f)
val CivantaForestSubtle = CivantaForest.copy(alpha = 0.56f)
val CivantaForestDivider = CivantaForest.copy(alpha = 0.18f)
val CivantaForestBorder = CivantaForest.copy(alpha = 0.28f)
val CivantaForestStrongBorder = CivantaForest.copy(alpha = 0.65f)
val CivantaForestTint = CivantaForest.copy(alpha = 0.06f)
val CivantaForestTintStrong = CivantaForest.copy(alpha = 0.11f)
val CivantaGoldSoft = CivantaGold.copy(alpha = 0.45f)
val CivantaCreamMuted = CivantaCream.copy(alpha = 0.85f)
