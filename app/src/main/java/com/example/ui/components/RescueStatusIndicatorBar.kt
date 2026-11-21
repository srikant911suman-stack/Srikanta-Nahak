package com.example.ui.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.ui.theme.CivantaCream
import com.example.ui.theme.CivantaForest
import com.example.ui.theme.CivantaForestBorder
import com.example.ui.theme.CivantaGold
import com.example.ui.theme.CivantaTheme

/**
 * Animated Segmented Rescue Status Indicator Bar locked to the strict 3-color palette:
 * - Completed stages: FOREST (#183630) animated left-to-right fill
 * - Pending stages: GOLD (#E5C690) paired with a FOREST border (and soft active pulse on next stage)
 */
@Composable
fun RescueStatusIndicatorBar(
    completedSteps: Int,
    totalSteps: Int,
    modifier: Modifier = Modifier,
    compact: Boolean = false,
    showLegend: Boolean = !compact,
    barHeight: Dp = if (compact) 7.dp else 10.dp
) {
    val safeTotal = totalSteps.coerceAtLeast(1)
    val safeCompleted = completedSteps.coerceIn(0, safeTotal)
    val pendingSteps = safeTotal - safeCompleted
    val accessibilityDescription = stringResource(
        R.string.cd_rescue_status_bar,
        safeCompleted,
        safeTotal,
        pendingSteps
    )

    val pulseTransition = rememberInfiniteTransition(label = "pending_stage_pulse")
    val nextPendingAlpha by pulseTransition.animateFloat(
        initialValue = 0.55f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1000, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "next_pending_alpha"
    )

    Column(
        modifier = modifier
            .fillMaxWidth()
            .semantics(mergeDescendants = true) {
                contentDescription = accessibilityDescription
            }
            .testTag(if (compact) "track_status_bar_compact" else "track_status_bar"),
        verticalArrangement = Arrangement.spacedBy(if (compact) 6.dp else 8.dp)
    ) {
        if (showLegend) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                AnimatedContent(
                    targetState = safeCompleted,
                    transitionSpec = {
                        (fadeIn(tween(220)) + slideInVertically { -it / 2 })
                            .togetherWith(fadeOut(tween(180)) + slideOutVertically { it / 2 })
                    },
                    label = "status_bar_counter"
                ) { count ->
                    Text(
                        text = "$count / $safeTotal ${stringResource(R.string.status_bar_completed)}",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        color = CivantaForest
                    )
                }

                Row(
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    StatusLegendItem(
                        label = stringResource(R.string.status_bar_completed),
                        isCompleted = true
                    )
                    StatusLegendItem(
                        label = stringResource(R.string.status_bar_pending),
                        isCompleted = false
                    )
                }
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(if (compact) 4.dp else 6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            repeat(safeTotal) { index ->
                val isCompleted = index < safeCompleted
                val isNextPending = safeCompleted > 0 && index == safeCompleted
                val fillFraction by animateFloatAsState(
                    targetValue = if (isCompleted) 1f else 0f,
                    animationSpec = tween(
                        durationMillis = 420,
                        easing = FastOutSlowInEasing
                    ),
                    label = "status_segment_fill_$index"
                )
                val borderStroke = when {
                    isCompleted -> BorderStroke(1.dp, CivantaForest)
                    isNextPending -> BorderStroke(1.2.dp, CivantaForest.copy(alpha = nextPendingAlpha))
                    else -> BorderStroke(1.dp, CivantaForestBorder)
                }

                Box(
                    modifier = Modifier
                        .weight(1f)
                        .height(barHeight)
                        .clip(RoundedCornerShape(999.dp))
                        .background(CivantaGold)
                        .border(borderStroke, RoundedCornerShape(999.dp))
                        .testTag(
                            if (isCompleted) {
                                "status_segment_completed_$index"
                            } else {
                                "status_segment_pending_$index"
                            }
                        )
                ) {
                    if (fillFraction > 0f) {
                        Box(
                            modifier = Modifier
                                .fillMaxHeight()
                                .fillMaxWidth(fillFraction)
                                .background(CivantaForest)
                        )
                    }
                }
            }
        }

        if (compact) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = if (safeCompleted == 0) {
                        stringResource(R.string.status_bar_pending)
                    } else if (safeCompleted == safeTotal) {
                        stringResource(R.string.status_bar_completed)
                    } else {
                        "$safeCompleted/$safeTotal ${stringResource(R.string.status_bar_completed)}"
                    },
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.SemiBold,
                    color = CivantaForest
                )
                if (pendingSteps > 0 && safeCompleted > 0) {
                    Text(
                        text = "$pendingSteps ${stringResource(R.string.status_bar_pending)}",
                        style = MaterialTheme.typography.labelSmall,
                        color = CivantaForest
                    )
                }
            }
        }
    }
}

@Composable
private fun StatusLegendItem(
    label: String,
    isCompleted: Boolean
) {
    Row(
        horizontalArrangement = Arrangement.spacedBy(5.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(10.dp)
                .clip(CircleShape)
                .background(if (isCompleted) CivantaForest else CivantaGold)
                .border(1.dp, CivantaForest, CircleShape)
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.SemiBold,
            color = CivantaForest
        )
    }
}

@Preview(name = "Rescue Status Bar - In Progress", showBackground = true)
@Composable
private fun RescueStatusIndicatorBarPreview() {
    CivantaTheme {
        Box(
            modifier = Modifier
                .background(CivantaCream)
                .fillMaxWidth()
        ) {
            RescueStatusIndicatorBar(
                completedSteps = 3,
                totalSteps = 5
            )
        }
    }
}
