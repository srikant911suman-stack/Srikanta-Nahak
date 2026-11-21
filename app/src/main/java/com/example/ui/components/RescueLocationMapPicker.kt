package com.example.ui.components

import android.annotation.SuppressLint
import android.content.Context
import android.location.Geocoder
import android.location.Location
import android.os.Build
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.OpenInNew
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.MyLocation
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.BuildConfig
import com.example.R
import com.example.ui.theme.CivantaCream
import com.example.ui.theme.CivantaForest
import com.example.ui.theme.CivantaForestBorder
import com.example.ui.theme.CivantaForestStrongBorder
import com.example.ui.theme.CivantaGold
import com.example.ui.theme.CivantaTheme
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.Priority
import com.google.android.gms.maps.CameraUpdateFactory
import com.google.android.gms.maps.model.CameraPosition
import com.google.android.gms.maps.model.LatLng
import com.google.android.gms.tasks.CancellationTokenSource
import com.google.maps.android.compose.GoogleMap
import com.google.maps.android.compose.MapProperties
import com.google.maps.android.compose.MapUiSettings
import com.google.maps.android.compose.Marker
import com.google.maps.android.compose.rememberCameraPositionState
import com.google.maps.android.compose.rememberMarkerState
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withContext
import java.util.Locale
import kotlin.coroutines.resume

/**
 * Default CIVANTA service center coordinates: Berhampur (Brahmapur), Ganjam, Odisha.
 */
object CivantaDefaultLocation {
    const val LATITUDE = 19.3149
    const val LONGITUDE = 84.7941
}

fun isGoogleMapsApiKeyConfigured(): Boolean {
    val key = BuildConfig.MAPS_API_KEY
    return key.isNotBlank() && key != "MY_MAPS_API_KEY"
}

/**
 * Interactive Google Maps Platform location picker styled strictly in CREAM (#E3DAC9),
 * FOREST (#183630), and GOLD (#E5C690).
 */
@Composable
fun RescueLocationMapPicker(
    latitude: Double,
    longitude: Double,
    hasGpsFix: Boolean,
    hasLocationPermission: Boolean,
    interactive: Boolean = true,
    onLocationSelected: (lat: Double, lng: Double) -> Unit = { _, _ -> },
    onOpenInMapsClick: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    val isPreview = LocalInspectionMode.current
    val useRealGoogleMap = !isPreview && isGoogleMapsApiKeyConfigured()
    val targetLatLng = remember(latitude, longitude) { LatLng(latitude, longitude) }

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .height(210.dp)
            .testTag("rescue_google_map_picker"),
        shape = RoundedCornerShape(18.dp),
        border = BorderStroke(1.5.dp, CivantaForestStrongBorder),
        color = CivantaCream
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            if (useRealGoogleMap) {
                val cameraPositionState = rememberCameraPositionState {
                    position = CameraPosition.fromLatLngZoom(targetLatLng, 15.5f)
                }
                val markerState = rememberMarkerState(position = targetLatLng)

                LaunchedEffect(latitude, longitude) {
                    val updated = LatLng(latitude, longitude)
                    markerState.position = updated
                    cameraPositionState.animate(
                        update = CameraUpdateFactory.newLatLngZoom(updated, 16f),
                        durationMs = 450
                    )
                }

                GoogleMap(
                    modifier = Modifier.fillMaxSize(),
                    cameraPositionState = cameraPositionState,
                    properties = MapProperties(
                        isMyLocationEnabled = hasLocationPermission
                    ),
                    uiSettings = MapUiSettings(
                        zoomControlsEnabled = interactive,
                        myLocationButtonEnabled = false,
                        compassEnabled = false,
                        scrollGesturesEnabled = interactive,
                        zoomGesturesEnabled = interactive
                    ),
                    onMapClick = { tappedLatLng ->
                        if (interactive) {
                            onLocationSelected(tappedLatLng.latitude, tappedLatLng.longitude)
                        }
                    }
                ) {
                    Marker(
                        state = markerState,
                        title = "Snake Sighting Pin",
                        snippet = if (interactive) "Tap map to adjust location" else "Rescue destination"
                    )
                }
            } else {
                InteractiveLightMapCanvas(
                    latitude = latitude,
                    longitude = longitude,
                    interactive = interactive,
                    onLocationSelected = onLocationSelected
                )
            }

            // Top-left live coordinates badge: GOLD fill + FOREST text & border
            Surface(
                shape = CircleShape,
                color = CivantaGold,
                border = BorderStroke(1.dp, CivantaForest),
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .padding(10.dp)
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    Icon(
                        imageVector = if (hasGpsFix) Icons.Rounded.MyLocation else Icons.Rounded.LocationOn,
                        contentDescription = null,
                        tint = CivantaForest,
                        modifier = Modifier.size(13.dp)
                    )
                    Text(
                        text = String.format(Locale.US, "%.4f° N, %.4f° E", latitude, longitude),
                        style = MaterialTheme.typography.labelSmall,
                        color = CivantaForest,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            // Top-right Open in Google Maps handoff button: CREAM + FOREST border/text
            if (onOpenInMapsClick != null) {
                Surface(
                    onClick = onOpenInMapsClick,
                    shape = CircleShape,
                    color = CivantaCream,
                    border = BorderStroke(1.dp, CivantaForest),
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(10.dp)
                        .testTag("open_external_maps_button")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text(
                            text = stringResource(R.string.cta_open_google_maps),
                            style = MaterialTheme.typography.labelSmall,
                            color = CivantaForest
                        )
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.OpenInNew,
                            contentDescription = null,
                            tint = CivantaForest,
                            modifier = Modifier.size(12.dp)
                        )
                    }
                }
            }

            // Bottom helper caption: CREAM with FOREST border & text
            Surface(
                shape = RoundedCornerShape(10.dp),
                color = CivantaCream.copy(alpha = 0.94f),
                border = BorderStroke(1.dp, CivantaForestBorder),
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .padding(10.dp)
            ) {
                Text(
                    text = if (useRealGoogleMap) {
                        stringResource(R.string.rescue_map_tap_hint)
                    } else {
                        stringResource(R.string.rescue_map_key_hint)
                    },
                    style = MaterialTheme.typography.labelSmall,
                    color = CivantaForest,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                )
            }
        }
    }
}

@Composable
private fun InteractiveLightMapCanvas(
    latitude: Double,
    longitude: Double,
    interactive: Boolean,
    onLocationSelected: (Double, Double) -> Unit
) {
    var pinFraction by remember { mutableStateOf(Offset(0.5f, 0.50f)) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(CivantaCream)
            .pointerInput(interactive, latitude, longitude) {
                if (interactive) {
                    detectTapGestures { offset ->
                        if (size.width > 0 && size.height > 0) {
                            val fx = (offset.x / size.width).coerceIn(0.12f, 0.88f)
                            val fy = (offset.y / size.height).coerceIn(0.20f, 0.78f)
                            pinFraction = Offset(fx, fy)
                            val deltaLat = (0.5f - fy) * 0.015
                            val deltaLng = (fx - 0.5f) * 0.015
                            onLocationSelected(
                                CivantaDefaultLocation.LATITUDE + deltaLat,
                                CivantaDefaultLocation.LONGITUDE + deltaLng
                            )
                        }
                    }
                }
            }
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val gridColor = CivantaForest.copy(alpha = 0.12f)
            val roadColor = CivantaForest.copy(alpha = 0.28f)
            val stepX = size.width / 6f
            val stepY = size.height / 5f

            for (i in 1..5) {
                drawLine(
                    color = gridColor,
                    start = Offset(stepX * i, 0f),
                    end = Offset(stepX * i, size.height),
                    strokeWidth = 1.dp.toPx()
                )
            }
            for (j in 1..4) {
                drawLine(
                    color = gridColor,
                    start = Offset(0f, stepY * j),
                    end = Offset(size.width, stepY * j),
                    strokeWidth = 1.dp.toPx()
                )
            }

            // Cartographic route lines in FOREST opacity
            drawLine(
                color = roadColor,
                start = Offset(0f, size.height * 0.72f),
                end = Offset(size.width, size.height * 0.28f),
                strokeWidth = 2.5.dp.toPx()
            )
            drawLine(
                color = roadColor.copy(alpha = 0.18f),
                start = Offset(size.width * 0.25f, 0f),
                end = Offset(size.width * 0.78f, size.height),
                strokeWidth = 2.dp.toPx()
            )

            // Sighting pin radar rings in GOLD + FOREST
            val center = Offset(size.width * pinFraction.x, size.height * pinFraction.y)
            drawCircle(
                color = CivantaGold.copy(alpha = 0.55f),
                radius = 34.dp.toPx(),
                center = center
            )
            drawCircle(
                color = CivantaForest.copy(alpha = 0.65f),
                radius = 34.dp.toPx(),
                center = center,
                style = Stroke(
                    width = 1.5.dp.toPx(),
                    pathEffect = PathEffect.dashPathEffect(floatArrayOf(10f, 8f))
                )
            )
            drawCircle(
                color = CivantaForest,
                radius = 11.dp.toPx(),
                center = center
            )
            drawCircle(
                color = CivantaGold,
                radius = 5.dp.toPx(),
                center = center
            )
        }
    }
}

data class GpsLocationResult(
    val latitude: Double,
    val longitude: Double,
    val resolvedAddress: String?
)

/**
 * Retrieves real device GPS coordinates using Google Play Services FusedLocationProviderClient
 * and reverse-geocodes a readable street/locality line using Android Geocoder.
 */
@SuppressLint("MissingPermission")
suspend fun fetchCurrentDeviceLocation(context: Context): GpsLocationResult? {
    val fusedClient = LocationServices.getFusedLocationProviderClient(context)
    val location: Location = suspendCancellableCoroutine<Location?> { cont ->
        val cts = CancellationTokenSource()
        cont.invokeOnCancellation { cts.cancel() }

        fusedClient.getCurrentLocation(Priority.PRIORITY_HIGH_ACCURACY, cts.token)
            .addOnSuccessListener { current ->
                if (current != null) {
                    if (cont.isActive) cont.resume(current)
                } else {
                    fusedClient.lastLocation
                        .addOnSuccessListener { last -> if (cont.isActive) cont.resume(last) }
                        .addOnFailureListener { if (cont.isActive) cont.resume(null) }
                }
            }
            .addOnFailureListener {
                fusedClient.lastLocation
                    .addOnSuccessListener { last -> if (cont.isActive) cont.resume(last) }
                    .addOnFailureListener { if (cont.isActive) cont.resume(null) }
            }
    } ?: return null

    val addressLine = reverseGeocodeAddress(context, location.latitude, location.longitude)
    return GpsLocationResult(
        latitude = location.latitude,
        longitude = location.longitude,
        resolvedAddress = addressLine
    )
}

@Suppress("DEPRECATION")
private suspend fun reverseGeocodeAddress(
    context: Context,
    latitude: Double,
    longitude: Double
): String? = withContext(Dispatchers.IO) {
    if (!Geocoder.isPresent()) return@withContext null
    try {
        val geocoder = Geocoder(context, Locale.getDefault())
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            suspendCancellableCoroutine<String?> { cont ->
                geocoder.getFromLocation(latitude, longitude, 1) { addresses ->
                    if (cont.isActive) cont.resume(addresses.firstOrNull()?.getAddressLine(0))
                }
            }
        } else {
            geocoder.getFromLocation(latitude, longitude, 1)
                ?.firstOrNull()
                ?.getAddressLine(0)
        }
    } catch (_: Exception) {
        null
    }
}

@Preview(showBackground = true)
@Composable
private fun RescueLocationMapPickerPreview() {
    CivantaTheme {
        Column(
            modifier = Modifier
                .background(CivantaCream)
                .padding(16.dp)
        ) {
            RescueLocationMapPicker(
                latitude = CivantaDefaultLocation.LATITUDE,
                longitude = CivantaDefaultLocation.LONGITUDE,
                hasGpsFix = true,
                hasLocationPermission = false,
                onOpenInMapsClick = {}
            )
            Spacer(modifier = Modifier.height(8.dp))
        }
    }
}
