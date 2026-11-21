package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.automirrored.rounded.Chat
import androidx.compose.material.icons.rounded.Block
import androidx.compose.material.icons.rounded.Call
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.ExpandLess
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material.icons.rounded.LocalHospital
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material.icons.rounded.MyLocation
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.material.icons.rounded.ReportProblem
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.Sos
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.model.CivantaTab
import com.example.model.RescueRequest
import com.example.model.RescueStatus
import com.example.model.SafetyTip
import com.example.model.UrgencyLevel
import com.example.ui.components.CivantaBottomBar
import com.example.ui.components.CivantaEntrance
import com.example.ui.components.CivantaGoldShimmerSweep
import com.example.ui.components.CivantaPulseBeacon
import com.example.ui.components.RescueStatusIndicatorBar
import com.example.ui.components.rememberPressScale
import com.example.ui.theme.CivantaCream
import com.example.ui.theme.CivantaCreamMuted
import com.example.ui.theme.CivantaForest
import com.example.ui.theme.CivantaForestBorder
import com.example.ui.theme.CivantaForestDivider
import com.example.ui.theme.CivantaForestMuted
import com.example.ui.theme.CivantaForestStrongBorder
import com.example.ui.theme.CivantaForestTint
import com.example.ui.theme.CivantaGold
import com.example.ui.theme.CivantaGoldSoft
import com.example.ui.theme.CivantaTheme
import com.example.viewmodel.CivantaUiState

/**
 * Screen 1: Snake Helpline CIVANTA Home Dashboard.
 * Strictly Light Mode Only using the 3-color palette:
 * CREAM (#E3DAC9), FOREST (#183630), and GOLD (#E5C690).
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeDashboardScreen(
    uiState: CivantaUiState,
    onEmergencyRescueClick: () -> Unit,
    onCallHelplineClick: () -> Unit,
    onDirectDialHelpline: () -> Unit,
    onWhatsAppHelpline: () -> Unit,
    onCallEmergency112Click: () -> Unit,
    onSubmitRescueClick: () -> Unit,
    onTrackRescueClick: () -> Unit,
    onViewAwarenessClick: () -> Unit,
    onToggleSafetyTip: (String) -> Unit,
    onOpenFirstAidSheet: () -> Unit,
    onDismissFirstAidSheet: () -> Unit,
    onDismissHelplineSheet: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(CivantaCream),
        contentAlignment = Alignment.TopCenter
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 680.dp),
            contentPadding = PaddingValues(
                start = 16.dp,
                end = 16.dp,
                top = 12.dp,
                bottom = 88.dp
            ),
            verticalArrangement = Arrangement.spacedBy(18.dp)
        ) {
            // 1. Official Brand Lockup Header
            item(key = "header") {
                CivantaEntrance(index = 0) {
                    CivantaOfficialHeader(
                        hasActiveRescue = uiState.activeRequest != null,
                        onTrackingShortcutClick = onTrackRescueClick
                    )
                }
            }

            // 2. Light-Mode Sanctuary Hero Card with Emergency Rescue & Call Helpline Buttons
            item(key = "hero_emergency") {
                CivantaEntrance(index = 1) {
                    EmergencyHeroCard(
                        onEmergencyRescueClick = onEmergencyRescueClick,
                        onCallHelplineClick = onCallHelplineClick
                    )
                }
            }

            // 3. Active Dispatch Status Banner
            item(key = "active_dispatch") {
                AnimatedVisibility(
                    visible = uiState.activeRequest != null,
                    enter = fadeIn() + expandVertically(),
                    exit = fadeOut() + shrinkVertically()
                ) {
                    uiState.activeRequest?.let { request ->
                        ActiveDispatchBanner(
                            request = request,
                            onClick = onTrackRescueClick
                        )
                    }
                }
            }

            // 4. Quick Action Cards: Submit Rescue & Track Rescue + Knowledge/First-Aid Shortcuts
            item(key = "quick_actions") {
                CivantaEntrance(index = 2) {
                    QuickActionsSection(
                        activeRequest = uiState.activeRequest,
                        onSubmitRescueClick = onSubmitRescueClick,
                        onTrackRescueClick = onTrackRescueClick,
                        onOpenSpeciesGuideClick = onViewAwarenessClick,
                        onOpenFirstAidClick = onOpenFirstAidSheet
                    )
                }
            }

            // 5. Safety Guidance Header & Coexistence Illustration Banner
            item(key = "safety_header") {
                CivantaEntrance(index = 3) {
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = stringResource(R.string.section_safety_guidance),
                                style = MaterialTheme.typography.titleLarge,
                                color = CivantaForest
                            )
                            TextButton(
                                onClick = onViewAwarenessClick,
                                modifier = Modifier.testTag("view_full_safety_guide_button")
                            ) {
                                Text(
                                    text = stringResource(R.string.action_full_guide),
                                    style = MaterialTheme.typography.labelLarge,
                                    color = CivantaForest
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Icon(
                                    imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                                    contentDescription = null,
                                    tint = CivantaForest,
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                        }

                        SafetyCoexistenceBanner()
                    }
                }
            }

            // 6. Safety Guidance Expandable Do's & Don'ts Cards
            items(
                items = uiState.safetyTips,
                key = { it.id }
            ) { tip ->
                SafetyTipCard(
                    tip = tip,
                    isExpanded = tip.id in uiState.expandedSafetyTipIds,
                    onClick = { onToggleSafetyTip(tip.id) }
                )
            }

            // 7. Snakebite Golden-Hour First Aid Card
            item(key = "first_aid_card") {
                CivantaEntrance(index = 4) {
                    FirstAidEmergencyStrip(onClick = onOpenFirstAidSheet)
                }
            }
        }
    }

    // 24/7 Direct Helpline Sheet (Call +91 79756 70171 / WhatsApp / Emergency 112)
    if (uiState.showHelplineSheet) {
        val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        ModalBottomSheet(
            onDismissRequest = onDismissHelplineSheet,
            sheetState = sheetState,
            containerColor = CivantaCream,
            contentColor = CivantaForest,
            shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp)
        ) {
            DirectHelplineSheetContent(
                onDirectCall = {
                    onDismissHelplineSheet()
                    onDirectDialHelpline()
                },
                onWhatsApp = {
                    onDismissHelplineSheet()
                    onWhatsAppHelpline()
                },
                onCall112 = {
                    onDismissHelplineSheet()
                    onCallEmergency112Click()
                }
            )
        }
    }

    // Snakebite First-Aid Protocol Modal Sheet
    if (uiState.showFirstAidSheet) {
        val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        ModalBottomSheet(
            onDismissRequest = onDismissFirstAidSheet,
            sheetState = sheetState,
            containerColor = CivantaCream,
            contentColor = CivantaForest,
            shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp)
        ) {
            SnakebiteFirstAidSheetContent(
                onCallEmergency112Click = {
                    onDismissFirstAidSheet()
                    onCallEmergency112Click()
                },
                onCallHelplineClick = {
                    onDismissFirstAidSheet()
                    onDirectDialHelpline()
                }
            )
        }
    }
}

/**
 * Vector emblem drawn strictly using FOREST (#183630), GOLD (#E5C690), and CREAM (#E3DAC9).
 */
@Composable
fun CivantaVectorEmblem(modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(14.dp))
            .background(CivantaForest)
            .border(1.5.dp, CivantaGold, RoundedCornerShape(14.dp)),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize().padding(8.dp)) {
            val w = size.width
            val h = size.height

            // Shield outline in GOLD
            val shieldPath = Path().apply {
                moveTo(w * 0.5f, h * 0.06f)
                lineTo(w * 0.88f, h * 0.22f)
                lineTo(w * 0.84f, h * 0.62f)
                quadraticTo(w * 0.72f, h * 0.84f, w * 0.5f, h * 0.94f)
                quadraticTo(w * 0.28f, h * 0.84f, w * 0.16f, h * 0.62f)
                lineTo(w * 0.12f, h * 0.22f)
                close()
            }
            drawPath(
                path = shieldPath,
                color = CivantaGold,
                style = Stroke(width = 1.8.dp.toPx(), join = StrokeJoin.Round)
            )

            // Stylized S-curve serpent silhouette in CREAM
            val serpentPath = Path().apply {
                moveTo(w * 0.64f, h * 0.28f)
                cubicTo(w * 0.34f, h * 0.22f, w * 0.28f, h * 0.45f, w * 0.50f, h * 0.51f)
                cubicTo(w * 0.74f, h * 0.57f, w * 0.68f, h * 0.78f, w * 0.36f, h * 0.76f)
            }
            drawPath(
                path = serpentPath,
                color = CivantaCream,
                style = Stroke(
                    width = 3.dp.toPx(),
                    cap = StrokeCap.Round,
                    join = StrokeJoin.Round
                )
            )
            // Serpent head accent in GOLD
            drawCircle(
                color = CivantaGold,
                radius = 2.6.dp.toPx(),
                center = Offset(w * 0.65f, h * 0.28f)
            )
        }
    }
}

@Composable
private fun CivantaOfficialHeader(
    hasActiveRescue: Boolean,
    onTrackingShortcutClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier.weight(1f)
        ) {
            CivantaVectorEmblem(modifier = Modifier.size(48.dp))

            Box(
                modifier = Modifier
                    .width(1.5.dp)
                    .height(38.dp)
                    .background(CivantaForestDivider)
            )

            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = stringResource(R.string.brand_top_line),
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.ExtraBold,
                        letterSpacing = 0.6.sp,
                        color = CivantaForest,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Surface(
                        shape = RoundedCornerShape(6.dp),
                        color = CivantaGold,
                        border = BorderStroke(1.dp, CivantaForest)
                    ) {
                        Text(
                            text = stringResource(R.string.brand_bottom_line),
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.ExtraBold,
                            letterSpacing = 1.sp,
                            color = CivantaForest,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                        )
                    }
                }
                Text(
                    text = stringResource(R.string.brand_tagline),
                    style = MaterialTheme.typography.labelSmall,
                    color = CivantaForestMuted,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }

        // Quick Status / Tracking Bell Button (48.dp accessible target)
        Surface(
            onClick = onTrackingShortcutClick,
            shape = CircleShape,
            color = CivantaCream,
            border = BorderStroke(1.2.dp, CivantaForestBorder),
            modifier = Modifier
                .size(48.dp)
                .testTag("header_tracking_button")
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    imageVector = Icons.Rounded.Notifications,
                    contentDescription = stringResource(R.string.cd_tracking_shortcut),
                    tint = CivantaForest,
                    modifier = Modifier.size(22.dp)
                )
                if (hasActiveRescue) {
                    Box(
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .padding(top = 11.dp, end = 11.dp)
                            .size(9.dp)
                            .clip(CircleShape)
                            .background(CivantaGold)
                            .border(1.5.dp, CivantaForest, CircleShape)
                    )
                }
            }
        }
    }
}

@Composable
private fun EmergencyHeroCard(
    onEmergencyRescueClick: () -> Unit,
    onCallHelplineClick: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = CivantaCream),
        border = BorderStroke(1.5.dp, CivantaForest),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
    ) {
        Box(modifier = Modifier.fillMaxWidth()) {
            // Subtle botanical linework pattern in GOLD & FOREST opacity on light CREAM surface
            Canvas(modifier = Modifier.matchParentSize()) {
                drawCircle(
                    color = CivantaGold.copy(alpha = 0.30f),
                    radius = size.minDimension * 0.42f,
                    center = Offset(size.width * 0.92f, size.height * 0.12f)
                )
                drawCircle(
                    color = CivantaForest.copy(alpha = 0.08f),
                    radius = size.minDimension * 0.56f,
                    center = Offset(size.width * 0.92f, size.height * 0.12f),
                    style = Stroke(width = 1.5.dp.toPx())
                )
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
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
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Shield,
                                contentDescription = null,
                                tint = CivantaForest,
                                modifier = Modifier.size(13.dp)
                            )
                            Text(
                                text = stringResource(R.string.hero_badge_text),
                                style = MaterialTheme.typography.labelSmall,
                                color = CivantaForest
                            )
                        }
                    }

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        CivantaPulseBeacon(
                            coreColor = CivantaForest,
                            ringColor = CivantaForest,
                            coreSize = 7.dp,
                            maxRingSize = 14.dp
                        )
                        Text(
                            text = stringResource(R.string.status_rescuers_ready),
                            style = MaterialTheme.typography.labelSmall,
                            color = CivantaForest
                        )
                    }
                }

                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        text = stringResource(R.string.hero_headline),
                        style = MaterialTheme.typography.headlineMedium,
                        color = CivantaForest
                    )
                    Text(
                        text = stringResource(R.string.hero_subtext),
                        style = MaterialTheme.typography.bodyMedium,
                        color = CivantaForestMuted
                    )
                }

                // Prominent Primary Action Button: FOREST (#183630) with GOLD shimmer sweep & spring press
                val emergencyInteraction = remember { MutableInteractionSource() }
                val emergencyScale = rememberPressScale(emergencyInteraction, pressedScale = 0.96f)
                Surface(
                    onClick = onEmergencyRescueClick,
                    interactionSource = emergencyInteraction,
                    shape = RoundedCornerShape(16.dp),
                    color = CivantaForest,
                    border = BorderStroke(1.dp, CivantaForest),
                    modifier = Modifier
                        .fillMaxWidth()
                        .graphicsLayer {
                            scaleX = emergencyScale
                            scaleY = emergencyScale
                        }
                        .testTag("emergency_rescue_button")
                ) {
                    Box(modifier = Modifier.fillMaxWidth()) {
                        CivantaGoldShimmerSweep(
                            modifier = Modifier.matchParentSize(),
                            peakAlpha = 0.16f
                        )
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 18.dp, vertical = 16.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(14.dp),
                                modifier = Modifier.weight(1f)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(44.dp)
                                        .clip(CircleShape)
                                        .background(CivantaGold),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Sos,
                                        contentDescription = stringResource(R.string.cd_emergency_icon),
                                        tint = CivantaForest,
                                        modifier = Modifier.size(26.dp)
                                    )
                                }
                                Column {
                                    Text(
                                        text = stringResource(R.string.cta_emergency_rescue),
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = CivantaCream
                                    )
                                    Text(
                                        text = stringResource(R.string.cta_emergency_rescue_sub),
                                        style = MaterialTheme.typography.bodySmall,
                                        color = CivantaCreamMuted
                                    )
                                }
                            }

                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                                contentDescription = null,
                                tint = CivantaGold,
                                modifier = Modifier.size(22.dp)
                            )
                        }
                    }
                }

                // Call Helpline Button: GOLD (#E5C690) surface with FOREST (#183630) text & spring press
                val callInteraction = remember { MutableInteractionSource() }
                val callScale = rememberPressScale(callInteraction, pressedScale = 0.96f)
                Button(
                    onClick = onCallHelplineClick,
                    interactionSource = callInteraction,
                    shape = RoundedCornerShape(16.dp),
                    border = BorderStroke(1.2.dp, CivantaForest),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = CivantaGold,
                        contentColor = CivantaForest
                    ),
                    contentPadding = PaddingValues(horizontal = 18.dp, vertical = 14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(54.dp)
                        .graphicsLayer {
                            scaleX = callScale
                            scaleY = callScale
                        }
                        .testTag("call_helpline_button")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Call,
                        contentDescription = stringResource(R.string.cd_call_icon),
                        tint = CivantaForest,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Text(
                        text = "${stringResource(R.string.cta_call_helpline)} • ${stringResource(R.string.helpline_phone_display)}",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = CivantaForest,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                Text(
                    text = stringResource(R.string.service_disclosure_note),
                    style = MaterialTheme.typography.bodySmall,
                    color = CivantaForestMuted
                )
            }
        }
    }
}

@Composable
private fun ActiveDispatchBanner(
    request: RescueRequest,
    onClick: () -> Unit
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(18.dp),
        color = CivantaCream,
        border = BorderStroke(1.5.dp, CivantaForest),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("active_dispatch_banner")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(CircleShape)
                            .background(CivantaForest),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.MyLocation,
                            contentDescription = null,
                            tint = CivantaGold,
                            modifier = Modifier.size(22.dp)
                        )
                    }

                    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text(
                            text = "${stringResource(R.string.active_dispatch_label)} • #${request.ticketId}",
                            style = MaterialTheme.typography.labelSmall,
                            color = CivantaForest
                        )
                        Text(
                            text = request.status.label,
                            style = MaterialTheme.typography.titleMedium,
                            color = CivantaForest
                        )
                        Text(
                            text = if (request.etaMinutes > 0) {
                                "ETA ~${request.etaMinutes} min • ${stringResource(R.string.active_dispatch_tap)}"
                            } else {
                                stringResource(R.string.active_dispatch_tap)
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = CivantaForestMuted
                        )
                    }
                }

                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                    contentDescription = null,
                    tint = CivantaForest
                )
            }

            RescueStatusIndicatorBar(
                completedSteps = request.status.stepIndex + 1,
                totalSteps = RescueStatus.entries.size
            )
        }
    }
}

@Composable
private fun QuickActionsSection(
    activeRequest: RescueRequest?,
    onSubmitRescueClick: () -> Unit,
    onTrackRescueClick: () -> Unit,
    onOpenSpeciesGuideClick: () -> Unit,
    onOpenFirstAidClick: () -> Unit
) {
    val hasActiveRescue = activeRequest != null
    val completedSteps = activeRequest?.let { it.status.stepIndex + 1 } ?: 0

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text(
            text = stringResource(R.string.section_quick_actions),
            style = MaterialTheme.typography.titleLarge,
            color = CivantaForest
        )

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(IntrinsicSize.Min),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            QuickActionCard(
                title = stringResource(R.string.quick_submit_title),
                subtitle = stringResource(R.string.quick_submit_subtitle),
                icon = Icons.Rounded.ReportProblem,
                containerColor = CivantaGoldSoft,
                iconContainerColor = CivantaForest,
                iconTint = CivantaGold,
                badgeText = null,
                onClick = onSubmitRescueClick,
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
                    .testTag("quick_action_submit_rescue")
            )

            QuickActionCard(
                title = stringResource(R.string.quick_track_title),
                subtitle = if (activeRequest != null) {
                    "Ticket #${activeRequest.ticketId} • ${activeRequest.status.label}"
                } else {
                    stringResource(R.string.quick_track_subtitle)
                },
                icon = Icons.Rounded.MyLocation,
                containerColor = CivantaCream,
                iconContainerColor = CivantaForest,
                iconTint = CivantaCream,
                badgeText = if (hasActiveRescue) stringResource(R.string.quick_track_active_badge) else null,
                onClick = onTrackRescueClick,
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
                    .testTag("quick_action_track_rescue"),
                footerContent = {
                    RescueStatusIndicatorBar(
                        completedSteps = completedSteps,
                        totalSteps = RescueStatus.entries.size,
                        compact = true
                    )
                }
            )
        }

        // Secondary compact shortcuts row
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Surface(
                onClick = onOpenSpeciesGuideClick,
                shape = RoundedCornerShape(14.dp),
                color = CivantaCream,
                border = BorderStroke(1.dp, CivantaForestBorder),
                modifier = Modifier
                    .weight(1f)
                    .height(48.dp)
                    .testTag("quick_shortcut_species_guide")
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.MenuBook,
                        contentDescription = null,
                        tint = CivantaForest,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = stringResource(R.string.quick_chip_species),
                        style = MaterialTheme.typography.labelMedium,
                        color = CivantaForest,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            Surface(
                onClick = onOpenFirstAidClick,
                shape = RoundedCornerShape(14.dp),
                color = CivantaGold,
                border = BorderStroke(1.dp, CivantaForest),
                modifier = Modifier
                    .weight(1f)
                    .height(48.dp)
                    .testTag("quick_shortcut_first_aid")
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.LocalHospital,
                        contentDescription = null,
                        tint = CivantaForest,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = stringResource(R.string.quick_chip_first_aid),
                        style = MaterialTheme.typography.labelMedium,
                        color = CivantaForest,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }
}

@Composable
private fun QuickActionCard(
    title: String,
    subtitle: String,
    icon: ImageVector,
    containerColor: Color,
    iconContainerColor: Color,
    iconTint: Color,
    badgeText: String?,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    footerContent: (@Composable () -> Unit)? = null
) {
    val cardInteraction = remember { MutableInteractionSource() }
    val cardScale = rememberPressScale(cardInteraction, pressedScale = 0.96f)

    Card(
        onClick = onClick,
        interactionSource = cardInteraction,
        modifier = modifier.graphicsLayer {
            scaleX = cardScale
            scaleY = cardScale
        },
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = containerColor),
        border = BorderStroke(1.2.dp, CivantaForestBorder),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(iconContainerColor),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = title,
                        tint = iconTint,
                        modifier = Modifier.size(22.dp)
                    )
                }

                if (badgeText != null) {
                    Surface(
                        shape = CircleShape,
                        color = CivantaGold,
                        border = BorderStroke(1.dp, CivantaForest)
                    ) {
                        Text(
                            text = badgeText,
                            style = MaterialTheme.typography.labelSmall,
                            color = CivantaForest,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                        )
                    }
                } else {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                        contentDescription = null,
                        tint = CivantaForest,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }

            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
                    color = CivantaForest,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = CivantaForestMuted,
                    minLines = 2,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }

            footerContent?.invoke()
        }
    }
}

@Composable
private fun SafetyCoexistenceBanner() {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = CivantaForestTint),
        border = BorderStroke(1.2.dp, CivantaForestBorder),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
    ) {
        Box(modifier = Modifier.fillMaxWidth()) {
            // Minimalist botanical coexistence accent strictly in GOLD & FOREST opacity
            Canvas(
                modifier = Modifier
                    .matchParentSize()
                    .padding(end = 12.dp)
            ) {
                drawCircle(
                    color = CivantaGold.copy(alpha = 0.45f),
                    radius = size.height * 0.44f,
                    center = Offset(size.width * 0.88f, size.height * 0.5f)
                )
                drawCircle(
                    color = CivantaForest.copy(alpha = 0.22f),
                    radius = size.height * 0.32f,
                    center = Offset(size.width * 0.88f, size.height * 0.5f),
                    style = Stroke(width = 1.5.dp.toPx())
                )
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(46.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(CivantaGold)
                        .border(1.dp, CivantaForest, RoundedCornerShape(14.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Shield,
                        contentDescription = stringResource(R.string.cd_safety_illustration),
                        tint = CivantaForest,
                        modifier = Modifier.size(24.dp)
                    )
                }

                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(3.dp)
                ) {
                    Text(
                        text = stringResource(R.string.safety_banner_title),
                        style = MaterialTheme.typography.titleMedium,
                        color = CivantaForest
                    )
                    Text(
                        text = stringResource(R.string.safety_banner_subtitle),
                        style = MaterialTheme.typography.bodySmall,
                        color = CivantaForestMuted
                    )
                }
            }
        }
    }
}

@Composable
private fun SafetyTipCard(
    tip: SafetyTip,
    isExpanded: Boolean,
    onClick: () -> Unit
) {
    val badgeLabel = if (tip.isDoAction) {
        stringResource(R.string.safety_badge_do)
    } else {
        stringResource(R.string.safety_badge_dont)
    }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .animateContentSize(animationSpec = spring(stiffness = Spring.StiffnessMediumLow))
            .testTag("safety_tip_${tip.id}"),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = CivantaCream),
        border = BorderStroke(
            width = if (isExpanded) 1.5.dp else 1.dp,
            color = if (isExpanded) CivantaForestStrongBorder else CivantaForestBorder
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clickable(onClick = onClick)
                .padding(horizontal = 16.dp, vertical = 14.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Icon(
                    imageVector = if (tip.isDoAction) Icons.Rounded.CheckCircle else Icons.Rounded.Block,
                    contentDescription = badgeLabel,
                    tint = CivantaForest,
                    modifier = Modifier.size(22.dp)
                )

                Column(modifier = Modifier.weight(1f)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Surface(
                            shape = RoundedCornerShape(6.dp),
                            color = if (tip.isDoAction) CivantaGold else CivantaForest,
                            border = BorderStroke(1.dp, CivantaForest)
                        ) {
                            Text(
                                text = badgeLabel,
                                style = MaterialTheme.typography.labelSmall,
                                color = if (tip.isDoAction) CivantaForest else CivantaGold,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                            )
                        }
                        Text(
                            text = stringResource(tip.titleRes),
                            style = MaterialTheme.typography.titleSmall,
                            color = CivantaForest,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                val chevronRotation by animateFloatAsState(
                    targetValue = if (isExpanded) 180f else 0f,
                    animationSpec = spring(
                        dampingRatio = Spring.DampingRatioMediumBouncy,
                        stiffness = Spring.StiffnessMediumLow
                    ),
                    label = "safety_tip_chevron_${tip.id}"
                )
                Icon(
                    imageVector = Icons.Rounded.ExpandMore,
                    contentDescription = stringResource(R.string.cd_expand_toggle),
                    tint = CivantaForest,
                    modifier = Modifier.rotate(chevronRotation)
                )
            }

            AnimatedVisibility(
                visible = isExpanded,
                enter = fadeIn() + expandVertically(),
                exit = fadeOut() + shrinkVertically()
            ) {
                Column {
                    Spacer(modifier = Modifier.height(10.dp))
                    Text(
                        text = stringResource(tip.descriptionRes),
                        style = MaterialTheme.typography.bodyMedium,
                        color = CivantaForestMuted,
                        modifier = Modifier.padding(start = 34.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun FirstAidEmergencyStrip(onClick: () -> Unit) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(18.dp),
        color = CivantaGold,
        border = BorderStroke(1.5.dp, CivantaForest),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("first_aid_guide_button")
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(CivantaForest),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Rounded.LocalHospital,
                    contentDescription = null,
                    tint = CivantaGold,
                    modifier = Modifier.size(24.dp)
                )
            }

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                Text(
                    text = stringResource(R.string.first_aid_card_title),
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = CivantaForest
                )
                Text(
                    text = stringResource(R.string.first_aid_card_subtitle),
                    style = MaterialTheme.typography.bodySmall,
                    color = CivantaForestMuted
                )
            }

            Icon(
                imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                contentDescription = null,
                tint = CivantaForest
            )
        }
    }
}

@Composable
private fun DirectHelplineSheetContent(
    onDirectCall: () -> Unit,
    onWhatsApp: () -> Unit,
    onCall112: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp)
            .padding(bottom = 32.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(
            text = stringResource(R.string.helpline_sheet_title),
            style = MaterialTheme.typography.headlineSmall,
            color = CivantaForest
        )
        Text(
            text = stringResource(R.string.helpline_sheet_subtitle),
            style = MaterialTheme.typography.bodyMedium,
            color = CivantaForestMuted
        )

        Spacer(modifier = Modifier.height(4.dp))

        Button(
            onClick = onDirectCall,
            shape = RoundedCornerShape(14.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = CivantaForest,
                contentColor = CivantaCream
            ),
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp)
                .testTag("sheet_direct_call_button")
        ) {
            Icon(Icons.Rounded.Call, contentDescription = null, tint = CivantaGold, modifier = Modifier.size(18.dp))
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = stringResource(R.string.cta_direct_call),
                style = MaterialTheme.typography.labelLarge
            )
        }

        Button(
            onClick = onWhatsApp,
            shape = RoundedCornerShape(14.dp),
            border = BorderStroke(1.2.dp, CivantaForest),
            colors = ButtonDefaults.buttonColors(
                containerColor = CivantaGold,
                contentColor = CivantaForest
            ),
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp)
                .testTag("sheet_whatsapp_button")
        ) {
            Icon(
                imageVector = Icons.AutoMirrored.Rounded.Chat,
                contentDescription = null,
                modifier = Modifier.size(18.dp)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = stringResource(R.string.cta_whatsapp_helpline),
                style = MaterialTheme.typography.labelLarge
            )
        }

        OutlinedButton(
            onClick = onCall112,
            shape = RoundedCornerShape(14.dp),
            border = BorderStroke(1.2.dp, CivantaForest),
            colors = ButtonDefaults.outlinedButtonColors(contentColor = CivantaForest),
            modifier = Modifier
                .fillMaxWidth()
                .height(50.dp)
                .testTag("sheet_call_112_button")
        ) {
            Icon(Icons.Rounded.LocalHospital, contentDescription = null, modifier = Modifier.size(18.dp))
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = stringResource(R.string.cta_call_112),
                style = MaterialTheme.typography.labelLarge
            )
        }
    }
}

@Composable
private fun SnakebiteFirstAidSheetContent(
    onCallEmergency112Click: () -> Unit,
    onCallHelplineClick: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp)
            .padding(bottom = 32.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Text(
            text = stringResource(R.string.first_aid_sheet_title),
            style = MaterialTheme.typography.headlineSmall,
            color = CivantaForest
        )
        Text(
            text = stringResource(R.string.first_aid_sheet_subtitle),
            style = MaterialTheme.typography.bodyMedium,
            color = CivantaForestMuted
        )

        HorizontalDivider(color = CivantaForestDivider)

        val steps = listOf(
            true to "Keep the victim calm, completely still, and lying down to slow venom spread.",
            true to "Immobilize the bitten limb gently with a loose splint at or below heart level.",
            true to "Remove rings, watches, bangles, or tight clothing near the bite before swelling begins.",
            false to "NEVER cut the wound, suck out venom, or tie a tight tourniquet.",
            false to "NEVER apply ice, herbal pastes, or delay hospital Anti-Snake Venom (ASV) treatment."
        )

        steps.forEach { (isDo, text) ->
            Row(
                verticalAlignment = Alignment.Top,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Icon(
                    imageVector = if (isDo) Icons.Rounded.CheckCircle else Icons.Rounded.Block,
                    contentDescription = null,
                    tint = CivantaForest,
                    modifier = Modifier
                        .padding(top = 2.dp)
                        .size(20.dp)
                )
                Text(
                    text = text,
                    style = MaterialTheme.typography.bodyMedium,
                    color = CivantaForest
                )
            }
        }

        Spacer(modifier = Modifier.height(6.dp))

        Button(
            onClick = onCallEmergency112Click,
            shape = RoundedCornerShape(14.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = CivantaForest,
                contentColor = CivantaCream
            ),
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp)
                .testTag("sheet_call_ambulance_button")
        ) {
            Icon(
                imageVector = Icons.Rounded.Call,
                contentDescription = null,
                tint = CivantaGold,
                modifier = Modifier.size(18.dp)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = stringResource(R.string.cta_call_ambulance),
                style = MaterialTheme.typography.labelLarge
            )
        }

        OutlinedButton(
            onClick = onCallHelplineClick,
            shape = RoundedCornerShape(14.dp),
            border = BorderStroke(1.2.dp, CivantaForest),
            colors = ButtonDefaults.outlinedButtonColors(contentColor = CivantaForest),
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp)
        ) {
            Text(
                text = "${stringResource(R.string.cta_call_helpline)} (${stringResource(R.string.helpline_phone_display)})",
                style = MaterialTheme.typography.labelLarge,
                color = CivantaForest
            )
        }
    }
}

@Preview(
    name = "CIVANTA Home Dashboard + Bottom Bar (Strict Light 3-Color)",
    showBackground = true,
    showSystemUi = true
)
@Composable
fun HomeDashboardWithBottomBarPreview() {
    CivantaTheme {
        Scaffold(
            containerColor = CivantaCream,
            bottomBar = {
                CivantaBottomBar(
                    selectedTab = CivantaTab.HOME,
                    onTabSelected = {},
                    hasActiveRescue = false
                )
            }
        ) { innerPadding ->
            HomeDashboardScreen(
                uiState = CivantaUiState(),
                onEmergencyRescueClick = {},
                onCallHelplineClick = {},
                onDirectDialHelpline = {},
                onWhatsAppHelpline = {},
                onCallEmergency112Click = {},
                onSubmitRescueClick = {},
                onTrackRescueClick = {},
                onViewAwarenessClick = {},
                onToggleSafetyTip = {},
                onOpenFirstAidSheet = {},
                onDismissFirstAidSheet = {},
                onDismissHelplineSheet = {},
                modifier = Modifier.padding(innerPadding)
            )
        }
    }
}

@Preview(
    name = "CIVANTA Home Dashboard - Active Rescue",
    showBackground = true
)
@Composable
fun HomeDashboardActiveRescuePreview() {
    CivantaTheme {
        HomeDashboardScreen(
            uiState = CivantaUiState(
                activeRequest = RescueRequest(
                    ticketId = "SHC-2026-0842",
                    address = "Nilakantha Nagar 5th Lane, Berhampur",
                    landmark = "Near Shiv Mandir",
                    sightingZone = "Garden / Yard",
                    callerName = "Srikant",
                    callerPhone = "+91 79756 70171",
                    urgency = UrgencyLevel.HIGH,
                    notes = "Coiled near garden boundary",
                    status = RescueStatus.ON_THE_WAY,
                    rescuerName = "CIVANTA Field Responder (Unit BPR-01)",
                    rescuerBadgeId = "CIV-BPR-01",
                    etaMinutes = 8
                )
            ),
            onEmergencyRescueClick = {},
            onCallHelplineClick = {},
            onDirectDialHelpline = {},
            onWhatsAppHelpline = {},
            onCallEmergency112Click = {},
            onSubmitRescueClick = {},
            onTrackRescueClick = {},
            onViewAwarenessClick = {},
            onToggleSafetyTip = {},
            onOpenFirstAidSheet = {},
            onDismissFirstAidSheet = {},
            onDismissHelplineSheet = {}
        )
    }
}
