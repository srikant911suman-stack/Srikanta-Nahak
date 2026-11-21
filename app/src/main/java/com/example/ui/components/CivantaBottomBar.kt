package com.example.ui.components

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.currentBackStackEntryAsState
import com.example.model.CivantaTab
import com.example.ui.theme.CivantaCream
import com.example.ui.theme.CivantaForest
import com.example.ui.theme.CivantaForestDivider
import com.example.ui.theme.CivantaForestSubtle
import com.example.ui.theme.CivantaGold
import com.example.ui.theme.CivantaTheme

/**
 * Navigates cleanly between top-level Material 3 destinations while preserving
 * each tab's state and avoiding duplicate copies on the back stack.
 */
fun navigateToCivantaTab(navController: NavController, tab: CivantaTab) {
    navController.navigate(tab.route) {
        popUpTo(navController.graph.findStartDestination().id) {
            saveState = true
        }
        launchSingleTop = true
        restoreState = true
    }
}

/**
 * NavController-connected Material 3 Bottom Navigation Bar for Snake Helpline CIVANTA.
 * Destinations: Home, Rescue, Track, Awareness, and Profile.
 */
@Composable
fun CivantaBottomBar(
    navController: NavController,
    hasActiveRescue: Boolean = false,
    modifier: Modifier = Modifier
) {
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentTab = CivantaTab.fromRoute(navBackStackEntry?.destination?.route)

    CivantaBottomBar(
        selectedTab = currentTab,
        onTabSelected = { target -> navigateToCivantaTab(navController, target) },
        hasActiveRescue = hasActiveRescue,
        modifier = modifier
    )
}

/**
 * Stateless Material 3 Bottom Navigation Bar locked strictly to the 3-color light palette:
 * CREAM (#E3DAC9) surface, FOREST (#183630) text/icons/borders, and GOLD (#E5C690) active indicator.
 * Features spring-animated active icon scaling and a pulsing active-rescue beacon badge.
 */
@Composable
fun CivantaBottomBar(
    selectedTab: CivantaTab,
    onTabSelected: (CivantaTab) -> Unit,
    hasActiveRescue: Boolean = false,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier) {
        HorizontalDivider(
            thickness = 1.dp,
            color = CivantaForestDivider
        )
        NavigationBar(
            containerColor = CivantaCream,
            contentColor = CivantaForest,
            tonalElevation = 0.dp,
            windowInsets = WindowInsets.navigationBars
        ) {
            CivantaTab.entries.forEach { tab ->
                val isSelected = selectedTab == tab
                val label = stringResource(tab.labelRes)
                val iconScale by animateFloatAsState(
                    targetValue = if (isSelected) 1.14f else 1.0f,
                    animationSpec = spring(
                        dampingRatio = Spring.DampingRatioMediumBouncy,
                        stiffness = Spring.StiffnessMedium
                    ),
                    label = "nav_icon_scale_${tab.route}"
                )

                NavigationBarItem(
                    selected = isSelected,
                    onClick = { onTabSelected(tab) },
                    modifier = Modifier.testTag(tab.testTag),
                    icon = {
                        val showTrackDot = tab == CivantaTab.TRACK && hasActiveRescue
                        val iconModifier = Modifier.graphicsLayer {
                            scaleX = iconScale
                            scaleY = iconScale
                        }
                        if (showTrackDot) {
                            BadgedBox(
                                badge = {
                                    CivantaPulseBeacon(
                                        coreColor = CivantaGold,
                                        ringColor = CivantaForest,
                                        borderColor = CivantaForest,
                                        coreSize = 8.dp,
                                        maxRingSize = 14.dp
                                    )
                                }
                            ) {
                                Icon(
                                    imageVector = if (isSelected) tab.selectedIcon else tab.unselectedIcon,
                                    contentDescription = label,
                                    modifier = iconModifier
                                )
                            }
                        } else {
                            Icon(
                                imageVector = if (isSelected) tab.selectedIcon else tab.unselectedIcon,
                                contentDescription = label,
                                modifier = iconModifier
                            )
                        }
                    },
                    label = {
                        Text(
                            text = label,
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    },
                    alwaysShowLabel = true,
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = CivantaForest,
                        selectedTextColor = CivantaForest,
                        indicatorColor = CivantaGold,
                        unselectedIconColor = CivantaForestSubtle,
                        unselectedTextColor = CivantaForestSubtle
                    )
                )
            }
        }
    }
}

/**
 * Adaptive Navigation Rail used on wide/tablet displays (>= 840.dp).
 */
@Composable
fun CivantaNavigationRail(
    selectedTab: CivantaTab,
    onTabSelected: (CivantaTab) -> Unit,
    hasActiveRescue: Boolean = false,
    modifier: Modifier = Modifier
) {
    NavigationRail(
        modifier = modifier,
        containerColor = CivantaCream,
        contentColor = CivantaForest
    ) {
        CivantaTab.entries.forEach { tab ->
            val isSelected = selectedTab == tab
            val label = stringResource(tab.labelRes)
            val iconScale by animateFloatAsState(
                targetValue = if (isSelected) 1.14f else 1.0f,
                animationSpec = spring(
                    dampingRatio = Spring.DampingRatioMediumBouncy,
                    stiffness = Spring.StiffnessMedium
                ),
                label = "rail_icon_scale_${tab.route}"
            )

            NavigationRailItem(
                selected = isSelected,
                onClick = { onTabSelected(tab) },
                modifier = Modifier.testTag(tab.testTag),
                icon = {
                    val iconModifier = Modifier.graphicsLayer {
                        scaleX = iconScale
                        scaleY = iconScale
                    }
                    if (tab == CivantaTab.TRACK && hasActiveRescue) {
                        BadgedBox(
                            badge = {
                                CivantaPulseBeacon(
                                    coreColor = CivantaGold,
                                    ringColor = CivantaForest,
                                    borderColor = CivantaForest,
                                    coreSize = 8.dp,
                                    maxRingSize = 14.dp
                                )
                            }
                        ) {
                            Icon(
                                imageVector = if (isSelected) tab.selectedIcon else tab.unselectedIcon,
                                contentDescription = label,
                                modifier = iconModifier
                            )
                        }
                    } else {
                        Icon(
                            imageVector = if (isSelected) tab.selectedIcon else tab.unselectedIcon,
                            contentDescription = label,
                            modifier = iconModifier
                        )
                    }
                },
                label = {
                    Text(
                        text = label,
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                        maxLines = 1
                    )
                },
                colors = NavigationRailItemDefaults.colors(
                    selectedIconColor = CivantaForest,
                    selectedTextColor = CivantaForest,
                    indicatorColor = CivantaGold,
                    unselectedIconColor = CivantaForestSubtle,
                    unselectedTextColor = CivantaForestSubtle
                )
            )
        }
    }
}

@Preview(name = "CIVANTA Bottom Bar - Home Active", showBackground = true)
@Composable
private fun CivantaBottomBarPreview() {
    CivantaTheme {
        CivantaBottomBar(
            selectedTab = CivantaTab.HOME,
            onTabSelected = {},
            hasActiveRescue = true
        )
    }
}

@Preview(name = "CIVANTA Bottom Bar - Rescue Active", showBackground = true)
@Composable
private fun CivantaBottomBarRescuePreview() {
    CivantaTheme {
        CivantaBottomBar(
            selectedTab = CivantaTab.RESCUE,
            onTabSelected = {},
            hasActiveRescue = false
        )
    }
}
