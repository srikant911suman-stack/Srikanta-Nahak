package com.example.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Call
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.RadioButtonUnchecked
import androidx.compose.material.icons.rounded.Sos
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.model.RescueRequest
import com.example.model.RescueStatus
import com.example.model.UrgencyLevel
import com.example.ui.components.CivantaEntrance
import com.example.ui.components.CivantaPulseHalo
import com.example.ui.components.RescueLocationMapPicker
import com.example.ui.components.RescueStatusIndicatorBar
import com.example.ui.components.rememberPressScale
import com.example.ui.theme.CivantaCream
import com.example.ui.theme.CivantaForest
import com.example.ui.theme.CivantaForestBorder
import com.example.ui.theme.CivantaForestMuted
import com.example.ui.theme.CivantaForestTint
import com.example.ui.theme.CivantaGold
import com.example.ui.theme.CivantaGoldSoft
import com.example.ui.theme.CivantaTheme

@Composable
fun TrackRescueScreen(
    activeRequest: RescueRequest?,
    onStartRescueClick: () -> Unit,
    onCallHelplineClick: () -> Unit,
    onOpenExternalMaps: (Double, Double, String) -> Unit,
    onAdvanceStatusClick: () -> Unit,
    onCloseRequestClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(CivantaCream),
        contentAlignment = Alignment.TopCenter
    ) {
        AnimatedContent(
            targetState = activeRequest != null,
            transitionSpec = {
                (fadeIn(tween(280, easing = FastOutSlowInEasing)) + slideInVertically { it / 16 })
                    .togetherWith(fadeOut(tween(200)))
            },
            label = "track_rescue_state_transition"
        ) { hasActive ->
            if (!hasActive || activeRequest == null) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .widthIn(max = 520.dp)
                        .padding(24.dp),
                    verticalArrangement = Arrangement.Center,
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    CivantaEntrance(index = 0) {
                        CivantaPulseHalo(
                            ringColor = CivantaGold,
                            baseSize = 76.dp
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(76.dp)
                                    .clip(CircleShape)
                                    .background(CivantaGold)
                                    .border(1.5.dp, CivantaForest, CircleShape),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.LocationOn,
                                    contentDescription = null,
                                    tint = CivantaForest,
                                    modifier = Modifier.size(38.dp)
                                )
                            }
                        }
                    }
                    Spacer(modifier = Modifier.height(16.dp))
                    CivantaEntrance(index = 1) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(
                                text = stringResource(R.string.track_empty_title),
                                style = MaterialTheme.typography.headlineSmall,
                                color = CivantaForest,
                                textAlign = TextAlign.Center
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = stringResource(R.string.track_empty_desc),
                                style = MaterialTheme.typography.bodyMedium,
                                color = CivantaForestMuted,
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(20.dp))
                    CivantaEntrance(index = 2) {
                        Card(
                            shape = RoundedCornerShape(16.dp),
                            colors = CardDefaults.cardColors(containerColor = CivantaCream),
                            border = BorderStroke(1.dp, CivantaForestBorder),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(16.dp),
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Text(
                                    text = stringResource(R.string.status_bar_awaiting_dispatch),
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = CivantaForest
                                )
                                RescueStatusIndicatorBar(
                                    completedSteps = 0,
                                    totalSteps = RescueStatus.entries.size
                                )
                            }
                        }
                    }
                    Spacer(modifier = Modifier.height(20.dp))
                    CivantaEntrance(index = 3) {
                        val ctaInteraction = remember { MutableInteractionSource() }
                        val ctaScale = rememberPressScale(ctaInteraction, pressedScale = 0.96f)
                        Button(
                            onClick = onStartRescueClick,
                            interactionSource = ctaInteraction,
                            shape = RoundedCornerShape(16.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = CivantaForest,
                                contentColor = CivantaCream
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(52.dp)
                                .graphicsLayer {
                                    scaleX = ctaScale
                                    scaleY = ctaScale
                                }
                                .testTag("track_empty_request_button")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Sos,
                                contentDescription = null,
                                tint = CivantaGold,
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = stringResource(R.string.cta_start_rescue),
                                style = MaterialTheme.typography.labelLarge,
                                color = CivantaCream
                            )
                        }
                    }
                }
            } else {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .widthIn(max = 680.dp),
                    contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 88.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    item {
                        CivantaEntrance(index = 0) {
                            Text(
                                text = stringResource(R.string.track_screen_title),
                                style = MaterialTheme.typography.headlineMedium,
                                color = CivantaForest
                            )
                        }
                    }

                    // Active Dispatch Ticket Summary Card (Strict Light Cream + Forest Border + Gold Pills)
                    item {
                        CivantaEntrance(index = 1) {
                            Card(
                                shape = RoundedCornerShape(22.dp),
                                colors = CardDefaults.cardColors(containerColor = CivantaCream),
                                border = BorderStroke(1.5.dp, CivantaForest),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(
                                    modifier = Modifier.padding(20.dp),
                                    verticalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Surface(
                                            shape = CircleShape,
                                            color = CivantaGold,
                                            border = BorderStroke(1.dp, CivantaForest)
                                        ) {
                                            Text(
                                                text = "TICKET #${activeRequest.ticketId}",
                                                style = MaterialTheme.typography.labelSmall,
                                                fontWeight = FontWeight.Bold,
                                                color = CivantaForest,
                                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                            )
                                        }
                                        if (activeRequest.etaMinutes > 0) {
                                            Surface(
                                                shape = CircleShape,
                                                color = CivantaGoldSoft,
                                                border = BorderStroke(1.dp, CivantaForestBorder)
                                            ) {
                                                Text(
                                                    text = "ETA ~${activeRequest.etaMinutes} min",
                                                    style = MaterialTheme.typography.labelMedium,
                                                    fontWeight = FontWeight.Bold,
                                                    color = CivantaForest,
                                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                                )
                                            }
                                        }
                                    }

                                    AnimatedContent(
                                        targetState = activeRequest.status,
                                        transitionSpec = {
                                            (fadeIn(tween(260)) + slideInVertically { -it / 3 })
                                                .togetherWith(fadeOut(tween(180)) + slideOutVertically { it / 3 })
                                        },
                                        label = "active_status_text"
                                    ) { status ->
                                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                            Text(
                                                text = status.label,
                                                style = MaterialTheme.typography.headlineSmall,
                                                color = CivantaForest
                                            )
                                            Text(
                                                text = status.detail,
                                                style = MaterialTheme.typography.bodyMedium,
                                                color = CivantaForestMuted
                                            )
                                        }
                                    }

                                    // Segmented Status Indicator Bar: FOREST for completed, GOLD for pending
                                    RescueStatusIndicatorBar(
                                        completedSteps = activeRequest.status.stepIndex + 1,
                                        totalSteps = RescueStatus.entries.size
                                    )

                                    Surface(
                                        shape = RoundedCornerShape(14.dp),
                                        color = CivantaForestTint,
                                        border = BorderStroke(1.dp, CivantaForestBorder),
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(12.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                                        ) {
                                            val avatarBox: @Composable () -> Unit = {
                                                Box(
                                                    modifier = Modifier
                                                        .size(40.dp)
                                                        .clip(CircleShape)
                                                        .background(CivantaGold)
                                                        .border(1.dp, CivantaForest, CircleShape),
                                                    contentAlignment = Alignment.Center
                                                ) {
                                                    Icon(
                                                        imageVector = Icons.Rounded.Person,
                                                        contentDescription = null,
                                                        tint = CivantaForest
                                                    )
                                                }
                                            }
                                            if (activeRequest.status != RescueStatus.SAFELY_RELEASED) {
                                                CivantaPulseHalo(
                                                    ringColor = CivantaGold,
                                                    baseSize = 40.dp
                                                ) {
                                                    avatarBox()
                                                }
                                            } else {
                                                avatarBox()
                                            }
                                            Column {
                                                Text(
                                                    text = activeRequest.rescuerName,
                                                    style = MaterialTheme.typography.titleSmall,
                                                    fontWeight = FontWeight.Bold,
                                                    color = CivantaForest
                                                )
                                                Text(
                                                    text = "${activeRequest.suspectedSpecies} • ${activeRequest.sightingZone}",
                                                    style = MaterialTheme.typography.bodySmall,
                                                    color = CivantaForestMuted
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }

                    // Live Google Maps Pin Preview of Dispatched Location
                    item {
                        CivantaEntrance(index = 2) {
                            RescueLocationMapPicker(
                                latitude = activeRequest.latitude,
                                longitude = activeRequest.longitude,
                                hasGpsFix = activeRequest.hasGpsFix,
                                hasLocationPermission = false,
                                interactive = false,
                                onOpenInMapsClick = {
                                    onOpenExternalMaps(
                                        activeRequest.latitude,
                                        activeRequest.longitude,
                                        activeRequest.address
                                    )
                                }
                            )
                        }
                    }

                    // Dispatch Timeline Card
                    item {
                        CivantaEntrance(index = 3) {
                            Card(
                                shape = RoundedCornerShape(18.dp),
                                colors = CardDefaults.cardColors(containerColor = CivantaCream),
                                border = BorderStroke(1.dp, CivantaForestBorder),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(
                                    modifier = Modifier.padding(18.dp),
                                    verticalArrangement = Arrangement.spacedBy(14.dp)
                                ) {
                                    Text(
                                        text = "Dispatch Timeline",
                                        style = MaterialTheme.typography.titleMedium,
                                        color = CivantaForest
                                    )

                                    RescueStatus.entries.forEach { stage ->
                                        val isCompleted = stage.stepIndex <= activeRequest.status.stepIndex
                                        val iconScale by animateFloatAsState(
                                            targetValue = if (isCompleted) 1.08f else 0.94f,
                                            animationSpec = spring(
                                                dampingRatio = Spring.DampingRatioMediumBouncy,
                                                stiffness = Spring.StiffnessMedium
                                            ),
                                            label = "timeline_icon_scale_${stage.name}"
                                        )
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            verticalAlignment = Alignment.Top,
                                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                                        ) {
                                            Box(
                                                modifier = Modifier.graphicsLayer {
                                                    scaleX = iconScale
                                                    scaleY = iconScale
                                                }
                                            ) {
                                                if (isCompleted) {
                                                    Icon(
                                                        imageVector = Icons.Rounded.CheckCircle,
                                                        contentDescription = stringResource(R.string.status_bar_completed),
                                                        tint = CivantaForest,
                                                        modifier = Modifier.size(22.dp)
                                                    )
                                                } else {
                                                    Box(
                                                        modifier = Modifier
                                                            .size(22.dp)
                                                            .clip(CircleShape)
                                                            .background(CivantaGold)
                                                            .border(1.5.dp, CivantaForest, CircleShape),
                                                        contentAlignment = Alignment.Center
                                                    ) {
                                                        Icon(
                                                            imageVector = Icons.Rounded.RadioButtonUnchecked,
                                                            contentDescription = stringResource(R.string.status_bar_pending),
                                                            tint = CivantaForest,
                                                            modifier = Modifier.size(14.dp)
                                                        )
                                                    }
                                                }
                                            }

                                            Column(modifier = Modifier.weight(1f)) {
                                                Row(
                                                    modifier = Modifier.fillMaxWidth(),
                                                    horizontalArrangement = Arrangement.SpaceBetween,
                                                    verticalAlignment = Alignment.CenterVertically
                                                ) {
                                                    Text(
                                                        text = stage.label,
                                                        style = MaterialTheme.typography.titleSmall,
                                                        fontWeight = if (isCompleted) FontWeight.Bold else FontWeight.Medium,
                                                        color = CivantaForest,
                                                        modifier = Modifier.weight(1f)
                                                    )
                                                    Surface(
                                                        shape = CircleShape,
                                                        color = if (isCompleted) CivantaForest else CivantaGold,
                                                        border = if (isCompleted) null else BorderStroke(1.dp, CivantaForest)
                                                    ) {
                                                        Text(
                                                            text = if (isCompleted) {
                                                                stringResource(R.string.status_bar_completed).uppercase()
                                                            } else {
                                                                stringResource(R.string.status_bar_pending).uppercase()
                                                            },
                                                            style = MaterialTheme.typography.labelSmall,
                                                            fontWeight = FontWeight.Bold,
                                                            color = if (isCompleted) CivantaCream else CivantaForest,
                                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                                                        )
                                                    }
                                                }
                                                Text(
                                                    text = stage.detail,
                                                    style = MaterialTheme.typography.bodySmall,
                                                    color = CivantaForestMuted
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }

                    // Action Controls
                    item {
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            val callInteraction = remember { MutableInteractionSource() }
                            val callScale = rememberPressScale(callInteraction, pressedScale = 0.96f)
                            Button(
                                onClick = onCallHelplineClick,
                                interactionSource = callInteraction,
                                shape = RoundedCornerShape(14.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = CivantaForest,
                                    contentColor = CivantaCream
                                ),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(50.dp)
                                    .graphicsLayer {
                                        scaleX = callScale
                                        scaleY = callScale
                                    }
                                    .testTag("track_call_helpline_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Call,
                                    contentDescription = null,
                                    tint = CivantaGold,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = stringResource(R.string.cta_call_helpline),
                                    color = CivantaCream
                                )
                            }

                            if (activeRequest.status != RescueStatus.SAFELY_RELEASED) {
                                val advanceInteraction = remember { MutableInteractionSource() }
                                val advanceScale = rememberPressScale(advanceInteraction, pressedScale = 0.96f)
                                OutlinedButton(
                                    onClick = onAdvanceStatusClick,
                                    interactionSource = advanceInteraction,
                                    shape = RoundedCornerShape(14.dp),
                                    colors = ButtonDefaults.outlinedButtonColors(
                                        containerColor = CivantaGold,
                                        contentColor = CivantaForest
                                    ),
                                    border = BorderStroke(1.5.dp, CivantaForest),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(48.dp)
                                        .graphicsLayer {
                                            scaleX = advanceScale
                                            scaleY = advanceScale
                                        }
                                        .testTag("track_advance_stage_button")
                                ) {
                                    Text(
                                        text = stringResource(R.string.cta_update_stage),
                                        fontWeight = FontWeight.Bold,
                                        color = CivantaForest
                                    )
                                }
                            }

                            TextButton(
                                onClick = onCloseRequestClick,
                                colors = ButtonDefaults.textButtonColors(
                                    contentColor = CivantaForest
                                ),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(48.dp)
                                    .testTag("track_close_request_button")
                            ) {
                                Text(
                                    text = stringResource(R.string.cta_cancel_request),
                                    fontWeight = FontWeight.SemiBold,
                                    color = CivantaForest
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Preview(name = "Track Rescue - Active", showBackground = true, showSystemUi = true)
@Composable
private fun TrackRescueScreenPreview() {
    CivantaTheme {
        TrackRescueScreen(
            activeRequest = RescueRequest(
                ticketId = "CIV-4821",
                address = "Sector 7, CDA, Cuttack",
                landmark = "Near Bidanasi Park Gate",
                sightingZone = "Garden / Courtyard",
                latitude = 20.4625,
                longitude = 85.8830,
                hasGpsFix = true,
                callerName = "Ananya Mohanty",
                callerPhone = "+91 98610 12345",
                suspectedSpecies = "Spectacled Cobra",
                snakeBehaviour = "Stationary / Coiled",
                urgency = UrgencyLevel.HIGH,
                notes = "Coiled near veranda steps.",
                hasBiteIncident = false,
                photoUriString = null,
                status = RescueStatus.ON_THE_WAY,
                rescuerName = "R. Pradhan (CIVANTA Certified Rescuer)",
                rescuerBadgeId = "CIV-OD-109",
                etaMinutes = 14
            ),
            onStartRescueClick = {},
            onCallHelplineClick = {},
            onOpenExternalMaps = { _, _, _ -> },
            onAdvanceStatusClick = {},
            onCloseRequestClick = {}
        )
    }
}
