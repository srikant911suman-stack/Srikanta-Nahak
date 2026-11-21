package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.model.SpeciesGuideItem
import com.example.ui.components.CivantaEntrance
import com.example.ui.theme.CivantaCream
import com.example.ui.theme.CivantaForest
import com.example.ui.theme.CivantaForestBorder
import com.example.ui.theme.CivantaForestDivider
import com.example.ui.theme.CivantaForestMuted
import com.example.ui.theme.CivantaForestTint
import com.example.ui.theme.CivantaGold
import com.example.ui.theme.CivantaTheme

@Composable
fun AwarenessScreen(
    speciesList: List<SpeciesGuideItem>,
    modifier: Modifier = Modifier
) {
    var selectedFilter by rememberSaveable { mutableStateOf("All") }
    val filters = listOf("All", "Venomous", "Non-Venomous")

    val filteredSpecies = when (selectedFilter) {
        "Venomous" -> speciesList.filter { it.isVenomous }
        "Non-Venomous" -> speciesList.filter { !it.isVenomous }
        else -> speciesList
    }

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
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                CivantaEntrance(index = 0) {
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(
                            text = stringResource(R.string.awareness_screen_title),
                            style = MaterialTheme.typography.headlineMedium,
                            color = CivantaForest
                        )
                        Text(
                            text = stringResource(R.string.awareness_screen_subtitle),
                            style = MaterialTheme.typography.bodyMedium,
                            color = CivantaForestMuted
                        )
                    }
                }
            }

            item {
                CivantaEntrance(index = 1) {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        filters.forEach { label ->
                            val isSelected = selectedFilter == label
                            FilterChip(
                                selected = isSelected,
                                onClick = { selectedFilter = label },
                                label = {
                                    Text(
                                        text = label,
                                        style = MaterialTheme.typography.labelMedium,
                                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium
                                    )
                                },
                                colors = FilterChipDefaults.filterChipColors(
                                    containerColor = CivantaCream,
                                    labelColor = CivantaForest,
                                    selectedContainerColor = CivantaGold,
                                    selectedLabelColor = CivantaForest
                                ),
                                border = FilterChipDefaults.filterChipBorder(
                                    enabled = true,
                                    selected = isSelected,
                                    borderColor = CivantaForestBorder,
                                    selectedBorderColor = CivantaForest,
                                    borderWidth = 1.dp,
                                    selectedBorderWidth = 1.5.dp
                                ),
                                modifier = Modifier.testTag("awareness_filter_${label.lowercase()}")
                            )
                        }
                    }
                }
            }

            items(items = filteredSpecies, key = { it.id }) { species ->
                val badgeBg = if (species.isVenomous) CivantaForest else CivantaGold
                val badgeColor = if (species.isVenomous) CivantaGold else CivantaForest
                val badgeBorder = if (species.isVenomous) null else BorderStroke(1.dp, CivantaForest)

                Card(
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = CivantaCream),
                    border = BorderStroke(1.dp, CivantaForestBorder),
                    modifier = Modifier
                        .fillMaxWidth()
                        .animateItem()
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = species.commonName,
                                    style = MaterialTheme.typography.titleMedium,
                                    color = CivantaForest
                                )
                                Text(
                                    text = species.scientificName,
                                    style = MaterialTheme.typography.bodySmall,
                                    fontStyle = FontStyle.Italic,
                                    color = CivantaForestMuted
                                )
                            }

                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = badgeBg,
                                border = badgeBorder
                            ) {
                                Text(
                                    text = if (species.isVenomous) "VENOMOUS" else "NON-VENOMOUS",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = badgeColor,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                )
                            }
                        }

                        Text(
                            text = "Habitat: ${species.habitat}",
                            style = MaterialTheme.typography.bodySmall,
                            color = CivantaForest,
                            fontWeight = FontWeight.SemiBold
                        )
                        Text(
                            text = species.identifyingTrait,
                            style = MaterialTheme.typography.bodyMedium,
                            color = CivantaForest
                        )
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = CivantaForestTint,
                            border = BorderStroke(1.dp, CivantaForestDivider),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = species.safetyAdvice,
                                style = MaterialTheme.typography.bodySmall,
                                color = CivantaForest,
                                modifier = Modifier.padding(10.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Preview(name = "Awareness Guide - Strict Light", showBackground = true, showSystemUi = true)
@Composable
private fun AwarenessScreenPreview() {
    CivantaTheme {
        AwarenessScreen(
            speciesList = listOf(
                SpeciesGuideItem(
                    id = "cobra",
                    commonName = "Spectacled Cobra",
                    scientificName = "Naja naja",
                    isVenomous = true,
                    habitat = "Agricultural fields, gardens, rural & urban compounds",
                    identifyingTrait = "Distinct spectacle-shaped hood mark when threatened.",
                    safetyAdvice = "Maintain 6+ feet distance. Never attempt to corner or provoke."
                ),
                SpeciesGuideItem(
                    id = "rat_snake",
                    commonName = "Indian Rat Snake",
                    scientificName = "Ptyas mucosa",
                    isVenomous = false,
                    habitat = "Gardens, agricultural zones, residential compounds",
                    identifyingTrait = "Long, fast-moving olive-brown body; harmless rodent controller.",
                    safetyAdvice = "Beneficial to farms. Keep pets indoors and call CIVANTA for relocation."
                )
            )
        )
    }
}
