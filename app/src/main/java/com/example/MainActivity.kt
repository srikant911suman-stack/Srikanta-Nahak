package com.example

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.graphics.Color as AndroidColor
import android.net.Uri
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.border
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Call
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.FloatingActionButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Snackbar
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.model.CivantaTab
import com.example.model.RescueFormSubmission
import com.example.ui.components.CivantaBottomBar
import com.example.ui.components.CivantaNavigationRail
import com.example.ui.components.CivantaPulseHalo
import com.example.ui.components.navigateToCivantaTab
import com.example.ui.components.rememberPressScale
import com.example.ui.screens.AwarenessScreen
import com.example.ui.screens.HomeDashboardScreen
import com.example.ui.screens.ProfileScreen
import com.example.ui.screens.RescueRequestScreen
import com.example.ui.screens.TrackRescueScreen
import com.example.ui.theme.CivantaCream
import com.example.ui.theme.CivantaForest
import com.example.ui.theme.CivantaGold
import com.example.ui.theme.CivantaTheme
import com.example.viewmodel.CivantaUiState
import com.example.viewmodel.CivantaViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.light(
                AndroidColor.TRANSPARENT,
                AndroidColor.TRANSPARENT
            ),
            navigationBarStyle = SystemBarStyle.light(
                AndroidColor.TRANSPARENT,
                AndroidColor.TRANSPARENT
            )
        )
        setContent {
            CivantaTheme {
                CivantaApp()
            }
        }
    }
}

@Composable
fun CivantaApp(
    viewModel: CivantaViewModel = viewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val navController = rememberNavController()
    val context = LocalContext.current
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(uiState.snackbarMessage) {
        val message = uiState.snackbarMessage
        if (message != null) {
            snackbarHostState.showSnackbar(message)
            viewModel.consumeSnackbar()
        }
    }

    val dialPhone: (String) -> Unit = { phoneNumber ->
        openDialerSafely(
            context = context,
            phoneNumber = phoneNumber,
            onUnavailable = {
                viewModel.showMessage(context.getString(R.string.snackbar_dialer_unavailable))
            }
        )
    }

    val openWhatsApp: () -> Unit = {
        openWhatsAppSafely(
            context = context,
            onUnavailable = {
                viewModel.showMessage(context.getString(R.string.snackbar_whatsapp_unavailable))
            }
        )
    }

    val openExternalMaps: (Double, Double, String) -> Unit = { lat, lng, label ->
        openGoogleMapsSafely(
            context = context,
            latitude = lat,
            longitude = lng,
            label = label,
            onUnavailable = {
                viewModel.showMessage("Coordinates: $lat, $lng")
            }
        )
    }

    CivantaAppScaffold(
        navController = navController,
        uiState = uiState,
        snackbarHostState = snackbarHostState,
        onOpenHelplineSheet = { viewModel.setHelplineSheetVisible(true) },
        onDismissHelplineSheet = { viewModel.setHelplineSheetVisible(false) },
        onDirectDialHelpline = { dialPhone(context.getString(R.string.helpline_phone_raw)) },
        onWhatsAppHelpline = openWhatsApp,
        onCallEmergency112 = { dialPhone(context.getString(R.string.emergency_national_number)) },
        onDialNumber = dialPhone,
        onOpenExternalMaps = openExternalMaps,
        onShowMessage = viewModel::showMessage,
        onToggleSafetyTip = viewModel::toggleSafetyTip,
        onOpenFirstAidSheet = { viewModel.setFirstAidSheetVisible(true) },
        onDismissFirstAidSheet = { viewModel.setFirstAidSheetVisible(false) },
        onSubmitRescue = { submission ->
            viewModel.submitRescueRequest(submission)
            navigateToCivantaTab(navController, CivantaTab.TRACK)
        },
        onAdvanceStatus = viewModel::advanceActiveRequestStatus,
        onCloseRequest = viewModel::closeActiveRequest
    )
}

@Composable
private fun CivantaAppScaffold(
    navController: NavHostController,
    uiState: CivantaUiState,
    snackbarHostState: SnackbarHostState,
    onOpenHelplineSheet: () -> Unit,
    onDismissHelplineSheet: () -> Unit,
    onDirectDialHelpline: () -> Unit,
    onWhatsAppHelpline: () -> Unit,
    onCallEmergency112: () -> Unit,
    onDialNumber: (String) -> Unit,
    onOpenExternalMaps: (Double, Double, String) -> Unit,
    onShowMessage: (String) -> Unit,
    onToggleSafetyTip: (String) -> Unit,
    onOpenFirstAidSheet: () -> Unit,
    onDismissFirstAidSheet: () -> Unit,
    onSubmitRescue: (RescueFormSubmission) -> Unit,
    onAdvanceStatus: () -> Unit,
    onCloseRequest: () -> Unit
) {
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentTab = CivantaTab.fromRoute(navBackStackEntry?.destination?.route)

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val useNavigationRail = maxWidth >= 840.dp

        Scaffold(
            modifier = Modifier.fillMaxSize(),
            containerColor = CivantaCream,
            contentColor = CivantaForest,
            contentWindowInsets = WindowInsets.safeDrawing,
            snackbarHost = {
                SnackbarHost(hostState = snackbarHostState) { data ->
                    Snackbar(
                        snackbarData = data,
                        shape = RoundedCornerShape(14.dp),
                        containerColor = CivantaForest,
                        contentColor = CivantaCream,
                        actionColor = CivantaGold
                    )
                }
            },
            floatingActionButton = {
                val fabInteraction = remember { MutableInteractionSource() }
                val fabScale = rememberPressScale(fabInteraction, pressedScale = 0.90f)

                CivantaPulseHalo(
                    ringColor = CivantaGold,
                    baseSize = 56.dp
                ) {
                    FloatingActionButton(
                        onClick = onDirectDialHelpline,
                        interactionSource = fabInteraction,
                        shape = CircleShape,
                        containerColor = CivantaForest,
                        contentColor = CivantaGold,
                        elevation = FloatingActionButtonDefaults.elevation(
                            defaultElevation = 4.dp,
                            pressedElevation = 8.dp
                        ),
                        modifier = Modifier
                            .size(56.dp)
                            .graphicsLayer {
                                scaleX = fabScale
                                scaleY = fabScale
                            }
                            .border(2.dp, CivantaGold, CircleShape)
                            .testTag("floating_call_fab")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Call,
                            contentDescription = stringResource(R.string.cd_floating_call_helpline),
                            modifier = Modifier.size(26.dp)
                        )
                    }
                }
            },
            bottomBar = {
                if (!useNavigationRail) {
                    CivantaBottomBar(
                        navController = navController,
                        hasActiveRescue = uiState.activeRequest != null
                    )
                }
            }
        ) { innerPadding ->
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                if (useNavigationRail) {
                    CivantaNavigationRail(
                        selectedTab = currentTab,
                        onTabSelected = { tab -> navigateToCivantaTab(navController, tab) },
                        hasActiveRescue = uiState.activeRequest != null
                    )
                }

                NavHost(
                    navController = navController,
                    startDestination = CivantaTab.HOME.route,
                    enterTransition = {
                        fadeIn(tween(260, easing = FastOutSlowInEasing)) +
                            slideInVertically(tween(260, easing = FastOutSlowInEasing)) { it / 28 }
                    },
                    exitTransition = {
                        fadeOut(tween(180, easing = FastOutSlowInEasing))
                    },
                    popEnterTransition = {
                        fadeIn(tween(240, easing = FastOutSlowInEasing))
                    },
                    popExitTransition = {
                        fadeOut(tween(180, easing = FastOutSlowInEasing))
                    },
                    modifier = Modifier.weight(1f)
                ) {
                    composable(CivantaTab.HOME.route) {
                        HomeDashboardScreen(
                            uiState = uiState,
                            onEmergencyRescueClick = {
                                navigateToCivantaTab(navController, CivantaTab.RESCUE)
                            },
                            onCallHelplineClick = onOpenHelplineSheet,
                            onDirectDialHelpline = onDirectDialHelpline,
                            onWhatsAppHelpline = onWhatsAppHelpline,
                            onCallEmergency112Click = onCallEmergency112,
                            onSubmitRescueClick = {
                                navigateToCivantaTab(navController, CivantaTab.RESCUE)
                            },
                            onTrackRescueClick = {
                                navigateToCivantaTab(navController, CivantaTab.TRACK)
                            },
                            onViewAwarenessClick = {
                                navigateToCivantaTab(navController, CivantaTab.AWARENESS)
                            },
                            onToggleSafetyTip = onToggleSafetyTip,
                            onOpenFirstAidSheet = onOpenFirstAidSheet,
                            onDismissFirstAidSheet = onDismissFirstAidSheet,
                            onDismissHelplineSheet = onDismissHelplineSheet
                        )
                    }

                    composable(CivantaTab.RESCUE.route) {
                        RescueRequestScreen(
                            onSubmitRescue = onSubmitRescue,
                            onCallHelplineClick = onDirectDialHelpline,
                            onCallEmergency112Click = onCallEmergency112,
                            onOpenExternalMaps = onOpenExternalMaps,
                            onShowMessage = onShowMessage
                        )
                    }

                    composable(CivantaTab.TRACK.route) {
                        TrackRescueScreen(
                            activeRequest = uiState.activeRequest,
                            onStartRescueClick = {
                                navigateToCivantaTab(navController, CivantaTab.RESCUE)
                            },
                            onCallHelplineClick = onDirectDialHelpline,
                            onOpenExternalMaps = onOpenExternalMaps,
                            onAdvanceStatusClick = onAdvanceStatus,
                            onCloseRequestClick = onCloseRequest
                        )
                    }

                    composable(CivantaTab.AWARENESS.route) {
                        AwarenessScreen(
                            speciesList = uiState.speciesLibrary
                        )
                    }

                    composable(CivantaTab.PROFILE.route) {
                        ProfileScreen(
                            emergencyDirectory = uiState.emergencyDirectory,
                            recognitions = uiState.recognitions,
                            onDialNumber = onDialNumber
                        )
                    }
                }
            }
        }
    }
}

private fun openDialerSafely(
    context: Context,
    phoneNumber: String,
    onUnavailable: () -> Unit
) {
    val sanitized = phoneNumber.filter { it.isDigit() || it == '+' }
    val dialIntent = Intent(Intent.ACTION_DIAL, Uri.parse("tel:$sanitized"))
    try {
        context.startActivity(dialIntent)
    } catch (_: ActivityNotFoundException) {
        onUnavailable()
    }
}

private fun openWhatsAppSafely(
    context: Context,
    onUnavailable: () -> Unit
) {
    val uri = Uri.parse(
        "https://wa.me/917975670171?text=" +
            Uri.encode("Hello CIVANTA Snake Helpline, I need urgent snake rescue assistance.")
    )
    val intent = Intent(Intent.ACTION_VIEW, uri)
    try {
        context.startActivity(intent)
    } catch (_: ActivityNotFoundException) {
        onUnavailable()
    }
}

private fun openGoogleMapsSafely(
    context: Context,
    latitude: Double,
    longitude: Double,
    label: String,
    onUnavailable: () -> Unit
) {
    val encodedLabel = Uri.encode(label)
    val geoUri = Uri.parse("geo:$latitude,$longitude?q=$latitude,$longitude($encodedLabel)")
    val mapsIntent = Intent(Intent.ACTION_VIEW, geoUri)
    try {
        context.startActivity(mapsIntent)
    } catch (_: ActivityNotFoundException) {
        val webUri = Uri.parse("https://maps.google.com/?q=$latitude,$longitude")
        try {
            context.startActivity(Intent(Intent.ACTION_VIEW, webUri))
        } catch (_: ActivityNotFoundException) {
            onUnavailable()
        }
    }
}

@Preview(
    name = "CIVANTA App - Strict Light Mode",
    showBackground = true,
    showSystemUi = true
)
@Composable
private fun CivantaAppPreview() {
    CivantaTheme {
        CivantaAppScaffold(
            navController = rememberNavController(),
            uiState = CivantaUiState(),
            snackbarHostState = remember { SnackbarHostState() },
            onOpenHelplineSheet = {},
            onDismissHelplineSheet = {},
            onDirectDialHelpline = {},
            onWhatsAppHelpline = {},
            onCallEmergency112 = {},
            onDialNumber = {},
            onOpenExternalMaps = { _, _, _ -> },
            onShowMessage = {},
            onToggleSafetyTip = {},
            onOpenFirstAidSheet = {},
            onDismissFirstAidSheet = {},
            onSubmitRescue = {},
            onAdvanceStatus = {},
            onCloseRequest = {}
        )
    }
}
