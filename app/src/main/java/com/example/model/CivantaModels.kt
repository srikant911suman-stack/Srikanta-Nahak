package com.example.model

import androidx.annotation.StringRes
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.LocationOn
import androidx.compose.material.icons.outlined.MenuBook
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.Sos
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Sos
import androidx.compose.ui.graphics.vector.ImageVector
import com.example.R

/**
 * Primary Material 3 Navigation destinations for Snake Helpline CIVANTA.
 */
enum class CivantaTab(
    val route: String,
    @StringRes val labelRes: Int,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val testTag: String
) {
    HOME(
        route = "home",
        labelRes = R.string.nav_home,
        selectedIcon = Icons.Rounded.Home,
        unselectedIcon = Icons.Outlined.Home,
        testTag = "nav_tab_home"
    ),
    RESCUE(
        route = "rescue",
        labelRes = R.string.nav_rescue,
        selectedIcon = Icons.Rounded.Sos,
        unselectedIcon = Icons.Outlined.Sos,
        testTag = "nav_tab_rescue"
    ),
    TRACK(
        route = "track",
        labelRes = R.string.nav_track,
        selectedIcon = Icons.Rounded.LocationOn,
        unselectedIcon = Icons.Outlined.LocationOn,
        testTag = "nav_tab_track"
    ),
    AWARENESS(
        route = "awareness",
        labelRes = R.string.nav_awareness,
        selectedIcon = Icons.Rounded.MenuBook,
        unselectedIcon = Icons.Outlined.MenuBook,
        testTag = "nav_tab_awareness"
    ),
    PROFILE(
        route = "profile",
        labelRes = R.string.nav_profile,
        selectedIcon = Icons.Rounded.Person,
        unselectedIcon = Icons.Outlined.Person,
        testTag = "nav_tab_profile"
    );

    companion object {
        fun fromRoute(route: String?): CivantaTab =
            entries.firstOrNull { it.route == route } ?: HOME
    }
}

enum class RescueStatus(val label: String, val detail: String, val stepIndex: Int) {
    SUBMITTED(
        label = "Request Submitted",
        detail = "Emergency sighting logged in CIVANTA dispatch queue.",
        stepIndex = 0
    ),
    VERIFIED(
        label = "Request Verified",
        detail = "Control room desk verified location, priority & landmarks.",
        stepIndex = 1
    ),
    ASSIGNED(
        label = "Rescuer Assigned",
        detail = "Authorized CIVANTA wildlife responder allocated to your case.",
        stepIndex = 2
    ),
    ON_THE_WAY(
        label = "Rescuer En Route",
        detail = "Responder is travelling to your location with safe rescue gear.",
        stepIndex = 3
    ),
    SAFELY_RELEASED(
        label = "Rescued & Relocated",
        detail = "Snake safely rescued and documented for forest habitat release.",
        stepIndex = 4
    )
}

enum class UrgencyLevel(val label: String) {
    CRITICAL("Critical — Inside Home / Immediate Risk"),
    HIGH("Urgent — Entryway / Residential Yard"),
    MODERATE("Standard — Garden / Open Plot")
}

data class RescueFormSubmission(
    val address: String,
    val landmark: String,
    val sightingZone: String,
    val latitude: Double,
    val longitude: Double,
    val hasGpsFix: Boolean,
    val callerName: String,
    val callerPhone: String,
    val alternatePhone: String,
    val suspectedSpecies: String,
    val snakeBehaviour: String,
    val isSnakeVisible: Boolean,
    val description: String,
    val urgency: UrgencyLevel,
    val hasBiteIncident: Boolean,
    val photoUriString: String?
)

data class RescueRequest(
    val ticketId: String,
    val address: String,
    val landmark: String,
    val sightingZone: String,
    val latitude: Double = 19.3149,
    val longitude: Double = 84.7941,
    val hasGpsFix: Boolean = false,
    val callerName: String,
    val callerPhone: String,
    val alternatePhone: String = "",
    val suspectedSpecies: String = "Unknown",
    val snakeBehaviour: String = "Stationary / Coiled",
    val isSnakeVisible: Boolean = true,
    val urgency: UrgencyLevel,
    val notes: String,
    val hasBiteIncident: Boolean = false,
    val photoUriString: String? = null,
    val status: RescueStatus,
    val rescuerName: String,
    val rescuerBadgeId: String,
    val etaMinutes: Int
)

data class SafetyTip(
    val id: String,
    @StringRes val titleRes: Int,
    @StringRes val descriptionRes: Int,
    val isDoAction: Boolean
)

data class SpeciesGuideItem(
    val id: String,
    val commonName: String,
    val scientificName: String,
    val isVenomous: Boolean,
    val habitat: String,
    val identifyingTrait: String,
    val safetyAdvice: String
)

data class EmergencyContactItem(
    val title: String,
    val subtitle: String,
    val phoneNumber: String,
    val isPrimary: Boolean = false
)

data class FieldRecognitionItem(
    val id: String,
    val badge: String,
    val title: String,
    val dateOrLocation: String,
    val summary: String
)
