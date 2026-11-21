package com.example.ui.components

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.interaction.InteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.ui.theme.CivantaForest
import com.example.ui.theme.CivantaGold

/**
 * Staggered entrance animation (fade + gentle upward slide) for cards and sections.
 * Respects fast emergency usability with crisp 340ms easing and short stagger delays.
 */
@Composable
fun CivantaEntrance(
    index: Int = 0,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit
) {
    var visible by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) {
        visible = true
    }

    val delayMillis = (index * 55).coerceAtMost(280)
    val alpha by animateFloatAsState(
        targetValue = if (visible) 1f else 0f,
        animationSpec = tween(
            durationMillis = 340,
            delayMillis = delayMillis,
            easing = FastOutSlowInEasing
        ),
        label = "entrance_alpha_$index"
    )
    val translationY by animateFloatAsState(
        targetValue = if (visible) 0f else 26f,
        animationSpec = tween(
            durationMillis = 360,
            delayMillis = delayMillis,
            easing = FastOutSlowInEasing
        ),
        label = "entrance_ty_$index"
    )

    Box(
        modifier = modifier.graphicsLayer {
            this.alpha = alpha
            this.translationY = translationY
        }
    ) {
        content()
    }
}

/**
 * Tactile spring press scale tied to a Compose [InteractionSource].
 */
@Composable
fun rememberPressScale(
    interactionSource: InteractionSource,
    pressedScale: Float = 0.96f
): Float {
    val isPressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (isPressed) pressedScale else 1f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMedium
        ),
        label = "civanta_press_scale"
    )
    return scale
}

/**
 * Pulsing radar beacon dot locked strictly to FOREST (#183630) and GOLD (#E5C690).
 */
@Composable
fun CivantaPulseBeacon(
    coreColor: Color = CivantaForest,
    ringColor: Color = CivantaForest,
    coreSize: Dp = 8.dp,
    maxRingSize: Dp = 18.dp,
    borderColor: Color? = null,
    modifier: Modifier = Modifier
) {
    val infiniteTransition = rememberInfiniteTransition(label = "civanta_pulse_beacon")
    val pulseProgress by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1500, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "beacon_progress"
    )

    Box(
        modifier = modifier.size(maxRingSize),
        contentAlignment = Alignment.Center
    ) {
        Box(
            modifier = Modifier
                .size(coreSize)
                .graphicsLayer {
                    val scale = 1f + (pulseProgress * 1.25f)
                    scaleX = scale
                    scaleY = scale
                    alpha = (1f - pulseProgress) * 0.45f
                }
                .clip(CircleShape)
                .background(ringColor)
        )
        Box(
            modifier = Modifier
                .size(coreSize)
                .clip(CircleShape)
                .background(coreColor)
                .then(
                    if (borderColor != null) {
                        Modifier.border(1.2.dp, borderColor, CircleShape)
                    } else {
                        Modifier
                    }
                )
        )
    }
}

/**
 * Soft radiating GOLD (#E5C690) halo ring behind circular action icons (e.g. Floating Call FAB).
 */
@Composable
fun CivantaPulseHalo(
    ringColor: Color = CivantaGold,
    baseSize: Dp = 56.dp,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit
) {
    val infiniteTransition = rememberInfiniteTransition(label = "civanta_pulse_halo")
    val progress by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 2200, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "halo_progress"
    )

    Box(
        modifier = modifier,
        contentAlignment = Alignment.Center
    ) {
        Box(
            modifier = Modifier
                .size(baseSize)
                .graphicsLayer {
                    val scale = 1f + (progress * 0.34f)
                    scaleX = scale
                    scaleY = scale
                    alpha = (1f - progress) * 0.52f
                }
                .clip(CircleShape)
                .border(2.dp, ringColor, CircleShape)
                .background(ringColor.copy(alpha = 0.22f))
        )
        content()
    }
}

/**
 * Subtle diagonal GOLD (#E5C690) sheen sweep overlay for high-priority emergency CTAs.
 * Uses only translucent CivantaGold (strict 3-color compliant).
 */
@Composable
fun CivantaGoldShimmerSweep(
    modifier: Modifier = Modifier,
    peakAlpha: Float = 0.16f
) {
    val infiniteTransition = rememberInfiniteTransition(label = "civanta_gold_shimmer")
    val sweep by infiniteTransition.animateFloat(
        initialValue = -0.6f,
        targetValue = 1.8f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 3200, delayMillis = 800, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "shimmer_sweep"
    )

    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val bandWidth = w * 0.38f
        val startX = (sweep * w) - bandWidth
        val endX = startX + bandWidth

        drawRect(
            brush = Brush.linearGradient(
                colors = listOf(
                    CivantaGold.copy(alpha = 0f),
                    CivantaGold.copy(alpha = peakAlpha),
                    CivantaGold.copy(alpha = 0f)
                ),
                start = Offset(startX, 0f),
                end = Offset(endX, h)
            )
        )
    }
}
