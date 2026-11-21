package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Call
import androidx.compose.material.icons.rounded.VerifiedUser
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.model.EmergencyContactItem
import com.example.model.FieldRecognitionItem
import com.example.ui.components.CivantaEntrance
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
fun ProfileScreen(
    emergencyDirectory: List<EmergencyContactItem>,
    recognitions: List<FieldRecognitionItem>,
    onDialNumber: (String) -> Unit,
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
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 88.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item {
                CivantaEntrance(index = 0) {
                    Text(
                        text = stringResource(R.string.profile_screen_title),
                        style = MaterialTheme.typography.headlineMedium,
                        color = CivantaForest
                    )
                }
            }

            // Heritage & 15+ Years Impact Banner (Strict Light Cream + Forest Border + Gold Impact Tiles)
            item {
                CivantaEntrance(index = 1) {
                    Card(
                        shape = RoundedCornerShape(22.dp),
                        colors = CardDefaults.cardColors(containerColor = CivantaCream),
                        border = BorderStroke(1.5.dp, CivantaForest),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(20.dp),
                            verticalArrangement = Arrangement.spacedBy(16.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(16.dp)
                            ) {
                                CivantaVectorEmblem(modifier = Modifier.size(60.dp))
                                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                    Text(
                                        text = stringResource(R.string.profile_mission_title),
                                        style = MaterialTheme.typography.titleMedium,
                                        color = CivantaForest
                                    )
                                    Surface(
                                        shape = RoundedCornerShape(6.dp),
                                        color = CivantaGold,
                                        border = BorderStroke(1.dp, CivantaForest)
                                    ) {
                                        Text(
                                            text = stringResource(R.string.brand_portal),
                                            style = MaterialTheme.typography.labelSmall,
                                            fontWeight = FontWeight.Bold,
                                            color = CivantaForest,
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                                        )
                                    }
                                    Text(
                                        text = stringResource(R.string.profile_mission_desc),
                                        style = MaterialTheme.typography.bodySmall,
                                        color = CivantaForestMuted
                                    )
                                }
                            }

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                ImpactStatTile(
                                    value = "Since 2011",
                                    label = "15+ Yrs Service",
                                    modifier = Modifier.weight(1f)
                                )
                                ImpactStatTile(
                                    value = "1,420+",
                                    label = "Rescues",
                                    modifier = Modifier.weight(1f)
                                )
                                ImpactStatTile(
                                    value = "98.4%",
                                    label = "Safe Release",
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }
                    }
                }
            }

            item {
                CivantaEntrance(index = 2) {
                    Text(
                        text = stringResource(R.string.section_emergency_directory),
                        style = MaterialTheme.typography.titleLarge,
                        color = CivantaForest
                    )
                }
            }

            items(items = emergencyDirectory, key = { it.phoneNumber }) { contact ->
                val contactInteraction = remember { MutableInteractionSource() }
                val contactScale = rememberPressScale(contactInteraction, pressedScale = 0.97f)
                Card(
                    onClick = { onDialNumber(contact.phoneNumber) },
                    interactionSource = contactInteraction,
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = if (contact.isPrimary) CivantaGoldSoft else CivantaCream
                    ),
                    border = BorderStroke(
                        width = if (contact.isPrimary) 1.5.dp else 1.dp,
                        color = if (contact.isPrimary) CivantaForest else CivantaForestBorder
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .graphicsLayer {
                            scaleX = contactScale
                            scaleY = contactScale
                        }
                        .testTag("profile_contact_${contact.phoneNumber.filter { it.isDigit() }}")
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(2.dp)
                        ) {
                            Text(
                                text = contact.title,
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                color = CivantaForest
                            )
                            Text(
                                text = contact.subtitle,
                                style = MaterialTheme.typography.bodySmall,
                                color = CivantaForestMuted
                            )
                            Text(
                                text = contact.phoneNumber,
                                style = MaterialTheme.typography.titleSmall,
                                color = CivantaForest,
                                fontWeight = FontWeight.ExtraBold
                            )
                        }

                        FilledTonalIconButton(
                            onClick = { onDialNumber(contact.phoneNumber) },
                            shape = CircleShape,
                            colors = IconButtonDefaults.filledTonalIconButtonColors(
                                containerColor = CivantaForest,
                                contentColor = CivantaGold
                            ),
                            modifier = Modifier.size(48.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Call,
                                contentDescription = "Call ${contact.title}"
                            )
                        }
                    }
                }
            }

            item {
                Text(
                    text = stringResource(R.string.section_recognitions),
                    style = MaterialTheme.typography.titleLarge,
                    color = CivantaForest
                )
            }

            items(items = recognitions, key = { it.id }) { item ->
                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = CivantaCream),
                    border = BorderStroke(1.dp, CivantaForestBorder),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Surface(
                                shape = RoundedCornerShape(6.dp),
                                color = CivantaGold,
                                border = BorderStroke(1.dp, CivantaForest)
                            ) {
                                Text(
                                    text = item.badge,
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = CivantaForest,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                )
                            }
                            Text(
                                text = item.dateOrLocation,
                                style = MaterialTheme.typography.bodySmall,
                                color = CivantaForestMuted
                            )
                        }
                        Text(
                            text = item.title,
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = CivantaForest
                        )
                        Text(
                            text = item.summary,
                            style = MaterialTheme.typography.bodySmall,
                            color = CivantaForestMuted
                        )
                    }
                }
            }

            item {
                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = CivantaForestTint),
                    border = BorderStroke(1.dp, CivantaForestBorder),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.VerifiedUser,
                            contentDescription = null,
                            tint = CivantaForest,
                            modifier = Modifier.size(28.dp)
                        )
                        Column {
                            Text(
                                text = "Wildlife (Protection) Act, 1972",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                color = CivantaForest
                            )
                            Text(
                                text = "All native Indian snakes are legally protected wildlife. Every CIVANTA rescue & forest habitat release is documented per Odisha wildlife protocols.",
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

@Composable
private fun ImpactStatTile(
    value: String,
    label: String,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = CivantaGold,
        border = BorderStroke(1.dp, CivantaForest),
        modifier = modifier
    ) {
        Column(
            modifier = Modifier.padding(vertical = 10.dp, horizontal = 6.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Text(
                text = value,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.ExtraBold,
                color = CivantaForest,
                textAlign = TextAlign.Center
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.Medium,
                color = CivantaForest,
                textAlign = TextAlign.Center
            )
        }
    }
}

@Preview(name = "Profile Screen - Strict Light", showBackground = true, showSystemUi = true)
@Composable
private fun ProfileScreenPreview() {
    CivantaTheme {
        ProfileScreen(
            emergencyDirectory = listOf(
                EmergencyContactItem(
                    title = "CIVANTA 24/7 Snake Helpline",
                    subtitle = "Direct rescue dispatch & WhatsApp coordination",
                    phoneNumber = "+91 79756 70171",
                    isPrimary = true
                ),
                EmergencyContactItem(
                    title = "National Emergency Response",
                    subtitle = "Snakebite medical ambulance & police support",
                    phoneNumber = "112",
                    isPrimary = false
                )
            ),
            recognitions = listOf(
                FieldRecognitionItem(
                    id = "state_award",
                    badge = "OFFICIAL HONOR",
                    title = "Odisha Forest & Wildlife Appreciation",
                    dateOrLocation = "Odisha • 2024",
                    summary = "Recognized for ethical urban snake rescue and zero-harm habitat relocation."
                )
            ),
            onDialNumber = {}
        )
    }
}
