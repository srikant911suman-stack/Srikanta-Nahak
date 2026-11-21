package com.example.ui.screens

import android.Manifest
import android.content.pm.PackageManager
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AddAPhoto
import androidx.compose.material.icons.rounded.Call
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Description
import androidx.compose.material.icons.rounded.LocalHospital
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.MyLocation
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Phone
import androidx.compose.material.icons.rounded.Place
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.Sos
import androidx.compose.material.icons.rounded.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableDoubleStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import coil.compose.AsyncImage
import com.example.R
import com.example.model.RescueFormSubmission
import com.example.model.UrgencyLevel
import com.example.ui.components.CivantaDefaultLocation
import com.example.ui.components.CivantaGoldShimmerSweep
import com.example.ui.components.RescueLocationMapPicker
import com.example.ui.components.fetchCurrentDeviceLocation
import com.example.ui.components.rememberPressScale
import com.example.ui.theme.CivantaCream
import com.example.ui.theme.CivantaForest
import com.example.ui.theme.CivantaForestBorder
import com.example.ui.theme.CivantaForestMuted
import com.example.ui.theme.CivantaForestTint
import com.example.ui.theme.CivantaGold
import com.example.ui.theme.CivantaGoldSoft
import com.example.ui.theme.CivantaTheme
import kotlinx.coroutines.launch

/**
 * Screen 2: Emergency Rescue Request Form for Snake Helpline CIVANTA.
 * Strictly locked to Light Mode 3-color palette:
 * CREAM (#E3DAC9), FOREST (#183630), and GOLD (#E5C690).
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun RescueRequestScreen(
    onSubmitRescue: (RescueFormSubmission) -> Unit,
    onCallHelplineClick: () -> Unit,
    onCallEmergency112Click: () -> Unit,
    onOpenExternalMaps: (Double, Double, String) -> Unit,
    onShowMessage: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()

    // Section 1: Location & Google Maps Pin State
    var latitude by rememberSaveable { mutableDoubleStateOf(CivantaDefaultLocation.LATITUDE) }
    var longitude by rememberSaveable { mutableDoubleStateOf(CivantaDefaultLocation.LONGITUDE) }
    var hasGpsFix by rememberSaveable { mutableStateOf(false) }
    var isFetchingGps by rememberSaveable { mutableStateOf(false) }
    var address by rememberSaveable { mutableStateOf("") }
    var landmark by rememberSaveable { mutableStateOf("") }
    var selectedZone by rememberSaveable { mutableStateOf("Residential House") }

    // Section 2: Contact Details State
    var callerName by rememberSaveable { mutableStateOf("") }
    var callerPhone by rememberSaveable { mutableStateOf("") }
    var alternatePhone by rememberSaveable { mutableStateOf("") }

    // Section 3: Snake Description & Emergency Assessment State
    var suspectedSpecies by rememberSaveable { mutableStateOf("Unknown") }
    var snakeBehaviour by rememberSaveable { mutableStateOf("Stationary / Coiled") }
    var isSnakeVisible by rememberSaveable { mutableStateOf(true) }
    var description by rememberSaveable { mutableStateOf("") }
    var selectedUrgency by rememberSaveable { mutableStateOf(UrgencyLevel.HIGH) }
    var hasBiteIncident by rememberSaveable { mutableStateOf(false) }
    var selectedPhotoUriString by rememberSaveable { mutableStateOf<String?>(null) }

    // Inline Validation State
    var attemptedSubmit by rememberSaveable { mutableStateOf(false) }

    var hasLocationPermission by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.ACCESS_FINE_LOCATION
            ) == PackageManager.PERMISSION_GRANTED ||
                ContextCompat.checkSelfPermission(
                    context,
                    Manifest.permission.ACCESS_COARSE_LOCATION
                ) == PackageManager.PERMISSION_GRANTED
        )
    }

    val triggerGpsFetch: () -> Unit = {
        isFetchingGps = true
        coroutineScope.launch {
            val result = fetchCurrentDeviceLocation(context)
            isFetchingGps = false
            if (result != null) {
                latitude = result.latitude
                longitude = result.longitude
                hasGpsFix = true
                if (!result.resolvedAddress.isNullOrBlank()) {
                    address = result.resolvedAddress
                }
                onShowMessage(context.getString(R.string.gps_location_locked))
            } else {
                onShowMessage(context.getString(R.string.gps_location_unavailable))
            }
        }
    }

    val locationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions()
    ) { grants ->
        val granted = grants[Manifest.permission.ACCESS_FINE_LOCATION] == true ||
            grants[Manifest.permission.ACCESS_COARSE_LOCATION] == true
        hasLocationPermission = granted
        if (granted) {
            triggerGpsFetch()
        } else {
            onShowMessage(context.getString(R.string.gps_permission_denied))
        }
    }

    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri: Uri? ->
        if (uri != null) {
            selectedPhotoUriString = uri.toString()
        }
    }

    val phoneDigits = callerPhone.filter { it.isDigit() }
    val isNameError = attemptedSubmit && callerName.isBlank()
    val isPhoneError = attemptedSubmit && phoneDigits.length < 10
    val isAddressError = attemptedSubmit && address.isBlank()
    val isDescriptionError = attemptedSubmit && description.isBlank()

    val zones = listOf(
        "Residential House",
        "Garden / Backyard",
        "Garage / Vehicle",
        "Farm / Open Plot",
        "Commercial / Public"
    )
    val speciesOptions = listOf(
        "Unknown",
        "Spectacled Cobra",
        "Common Krait",
        "Russell's Viper",
        "Saw-Scaled Viper",
        "Rat Snake",
        "Rock Python"
    )
    val behaviourOptions = listOf(
        "Stationary / Coiled",
        "Moving",
        "Inside Room",
        "Hidden / Under Object"
    )

    val textFieldColors = OutlinedTextFieldDefaults.colors(
        focusedBorderColor = CivantaForest,
        unfocusedBorderColor = CivantaForestBorder,
        focusedLabelColor = CivantaForest,
        unfocusedLabelColor = CivantaForestMuted,
        focusedLeadingIconColor = CivantaForest,
        unfocusedLeadingIconColor = CivantaForestMuted,
        focusedTextColor = CivantaForest,
        unfocusedTextColor = CivantaForest,
        cursorColor = CivantaForest,
        focusedContainerColor = CivantaCream,
        unfocusedContainerColor = CivantaCream,
        errorBorderColor = CivantaForest,
        errorLabelColor = CivantaForest,
        errorSupportingTextColor = CivantaForest,
        errorContainerColor = CivantaGoldSoft
    )

    val chipColors = FilterChipDefaults.filterChipColors(
        containerColor = CivantaCream,
        labelColor = CivantaForest,
        selectedContainerColor = CivantaGold,
        selectedLabelColor = CivantaForest
    )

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
                top = 14.dp,
                bottom = 88.dp
            ),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Form Header
            item(key = "rescue_header") {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = stringResource(R.string.rescue_screen_title),
                                style = MaterialTheme.typography.headlineMedium,
                                color = CivantaForest
                            )
                            Text(
                                text = stringResource(R.string.rescue_screen_subtitle),
                                style = MaterialTheme.typography.bodySmall,
                                color = CivantaForestMuted
                            )
                        }

                        Surface(
                            shape = CircleShape,
                            color = CivantaGold,
                            border = BorderStroke(1.dp, CivantaForest)
                        ) {
                            Text(
                                text = "PRIORITY",
                                style = MaterialTheme.typography.labelSmall,
                                color = CivantaForest,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                            )
                        }
                    }

                    // Safety Reassurance Strip
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = CivantaGoldSoft,
                        border = BorderStroke(1.dp, CivantaForestBorder),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Shield,
                                contentDescription = null,
                                tint = CivantaForest,
                                modifier = Modifier.size(20.dp)
                            )
                            Text(
                                text = stringResource(R.string.rescue_safety_banner),
                                style = MaterialTheme.typography.bodySmall,
                                color = CivantaForest
                            )
                        }
                    }
                }
            }

            // =================================================================
            // SECTION 01: LOCATION & INTERACTIVE GOOGLE MAPS PIN
            // =================================================================
            item(key = "section_location") {
                FormSectionCard(title = stringResource(R.string.rescue_section_location)) {
                    RescueLocationMapPicker(
                        latitude = latitude,
                        longitude = longitude,
                        hasGpsFix = hasGpsFix,
                        hasLocationPermission = hasLocationPermission,
                        interactive = true,
                        onLocationSelected = { lat, lng ->
                            latitude = lat
                            longitude = lng
                            hasGpsFix = true
                        },
                        onOpenInMapsClick = {
                            onOpenExternalMaps(
                                latitude,
                                longitude,
                                address.ifBlank { "CIVANTA Snake Sighting" }
                            )
                        }
                    )

                    FilledTonalButton(
                        onClick = {
                            if (hasLocationPermission) {
                                triggerGpsFetch()
                            } else {
                                locationPermissionLauncher.launch(
                                    arrayOf(
                                        Manifest.permission.ACCESS_FINE_LOCATION,
                                        Manifest.permission.ACCESS_COARSE_LOCATION
                                    )
                                )
                            }
                        },
                        enabled = !isFetchingGps,
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(1.dp, CivantaForest),
                        colors = ButtonDefaults.filledTonalButtonColors(
                            containerColor = CivantaGold,
                            contentColor = CivantaForest
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp)
                            .testTag("rescue_gps_button")
                    ) {
                        if (isFetchingGps) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(18.dp),
                                strokeWidth = 2.dp,
                                color = CivantaForest
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                            Text(
                                text = stringResource(R.string.cta_fetching_gps),
                                style = MaterialTheme.typography.labelLarge
                            )
                        } else {
                            Icon(
                                imageVector = Icons.Rounded.MyLocation,
                                contentDescription = null,
                                tint = CivantaForest,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = stringResource(R.string.cta_use_gps),
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }

                    OutlinedTextField(
                        value = address,
                        onValueChange = { address = it },
                        label = { Text(stringResource(R.string.field_location_label)) },
                        placeholder = { Text(stringResource(R.string.field_location_placeholder)) },
                        leadingIcon = {
                            Icon(Icons.Rounded.LocationOn, contentDescription = null)
                        },
                        isError = isAddressError,
                        supportingText = if (isAddressError) {
                            { Text(stringResource(R.string.validation_address_required), fontWeight = FontWeight.Bold) }
                        } else {
                            null
                        },
                        keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Words),
                        maxLines = 3,
                        shape = RoundedCornerShape(14.dp),
                        colors = textFieldColors,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("rescue_address_input")
                    )

                    OutlinedTextField(
                        value = landmark,
                        onValueChange = { landmark = it },
                        label = { Text(stringResource(R.string.field_landmark_label)) },
                        placeholder = { Text(stringResource(R.string.field_landmark_placeholder)) },
                        leadingIcon = {
                            Icon(Icons.Rounded.Place, contentDescription = null)
                        },
                        keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Words),
                        singleLine = true,
                        shape = RoundedCornerShape(14.dp),
                        colors = textFieldColors,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("rescue_landmark_input")
                    )

                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(
                            text = stringResource(R.string.label_sighting_zone),
                            style = MaterialTheme.typography.labelLarge,
                            color = CivantaForest
                        )
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            zones.forEach { zone ->
                                FilterChip(
                                    selected = selectedZone == zone,
                                    onClick = { selectedZone = zone },
                                    label = { Text(zone, style = MaterialTheme.typography.labelMedium) },
                                    colors = chipColors,
                                    border = FilterChipDefaults.filterChipBorder(
                                        enabled = true,
                                        selected = selectedZone == zone,
                                        borderColor = CivantaForestBorder,
                                        selectedBorderColor = CivantaForest
                                    )
                                )
                            }
                        }
                    }
                }
            }

            // =================================================================
            // SECTION 02: CONTACT DETAILS
            // =================================================================
            item(key = "section_contact") {
                FormSectionCard(title = stringResource(R.string.rescue_section_contact)) {
                    OutlinedTextField(
                        value = callerName,
                        onValueChange = { callerName = it },
                        label = { Text(stringResource(R.string.field_caller_name_label)) },
                        placeholder = { Text(stringResource(R.string.field_caller_name_placeholder)) },
                        leadingIcon = {
                            Icon(Icons.Rounded.Person, contentDescription = null)
                        },
                        isError = isNameError,
                        supportingText = if (isNameError) {
                            { Text(stringResource(R.string.validation_name_required), fontWeight = FontWeight.Bold) }
                        } else {
                            null
                        },
                        keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Words),
                        singleLine = true,
                        shape = RoundedCornerShape(14.dp),
                        colors = textFieldColors,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("rescue_name_input")
                    )

                    OutlinedTextField(
                        value = callerPhone,
                        onValueChange = { input ->
                            if (input.length <= 14) callerPhone = input
                        },
                        label = { Text(stringResource(R.string.field_caller_phone_label)) },
                        placeholder = { Text(stringResource(R.string.field_caller_phone_placeholder)) },
                        leadingIcon = {
                            Icon(Icons.Rounded.Phone, contentDescription = null)
                        },
                        prefix = { Text("+91 ", fontWeight = FontWeight.SemiBold, color = CivantaForest) },
                        isError = isPhoneError,
                        supportingText = if (isPhoneError) {
                            { Text(stringResource(R.string.validation_phone_invalid), fontWeight = FontWeight.Bold) }
                        } else {
                            null
                        },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                        singleLine = true,
                        shape = RoundedCornerShape(14.dp),
                        colors = textFieldColors,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("rescue_phone_input")
                    )

                    OutlinedTextField(
                        value = alternatePhone,
                        onValueChange = { input ->
                            if (input.length <= 14) alternatePhone = input
                        },
                        label = { Text(stringResource(R.string.field_alt_phone_label)) },
                        placeholder = { Text(stringResource(R.string.field_caller_phone_placeholder)) },
                        leadingIcon = {
                            Icon(Icons.Rounded.Call, contentDescription = null)
                        },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                        singleLine = true,
                        shape = RoundedCornerShape(14.dp),
                        colors = textFieldColors,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("rescue_alt_phone_input")
                    )
                }
            }

            // =================================================================
            // SECTION 03: SNAKE DESCRIPTION, PHOTO & EMERGENCY ASSESSMENT
            // =================================================================
            item(key = "section_snake") {
                FormSectionCard(title = stringResource(R.string.rescue_section_snake)) {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(
                            text = stringResource(R.string.label_suspected_species),
                            style = MaterialTheme.typography.labelLarge,
                            color = CivantaForest
                        )
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            speciesOptions.forEach { species ->
                                FilterChip(
                                    selected = suspectedSpecies == species,
                                    onClick = { suspectedSpecies = species },
                                    label = { Text(species, style = MaterialTheme.typography.labelMedium) },
                                    colors = chipColors,
                                    border = FilterChipDefaults.filterChipBorder(
                                        enabled = true,
                                        selected = suspectedSpecies == species,
                                        borderColor = CivantaForestBorder,
                                        selectedBorderColor = CivantaForest
                                    )
                                )
                            }
                        }
                    }

                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(
                            text = stringResource(R.string.label_snake_behaviour),
                            style = MaterialTheme.typography.labelLarge,
                            color = CivantaForest
                        )
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            behaviourOptions.forEach { behaviour ->
                                FilterChip(
                                    selected = snakeBehaviour == behaviour,
                                    onClick = { snakeBehaviour = behaviour },
                                    label = { Text(behaviour, style = MaterialTheme.typography.labelMedium) },
                                    colors = chipColors,
                                    border = FilterChipDefaults.filterChipBorder(
                                        enabled = true,
                                        selected = snakeBehaviour == behaviour,
                                        borderColor = CivantaForestBorder,
                                        selectedBorderColor = CivantaForest
                                    )
                                )
                            }
                        }
                    }

                    // Visibility Switch Row
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = CivantaForestTint,
                        border = BorderStroke(1.dp, CivantaForestBorder),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 14.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = stringResource(R.string.label_snake_visible),
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.SemiBold,
                                color = CivantaForest
                            )
                            Switch(
                                checked = isSnakeVisible,
                                onCheckedChange = { isSnakeVisible = it },
                                colors = SwitchDefaults.colors(
                                    checkedThumbColor = CivantaGold,
                                    checkedTrackColor = CivantaForest,
                                    uncheckedThumbColor = CivantaForest,
                                    uncheckedTrackColor = CivantaCream,
                                    uncheckedBorderColor = CivantaForest
                                )
                            )
                        }
                    }

                    OutlinedTextField(
                        value = description,
                        onValueChange = { description = it },
                        label = { Text(stringResource(R.string.field_notes_label)) },
                        placeholder = { Text(stringResource(R.string.field_notes_placeholder)) },
                        leadingIcon = {
                            Icon(Icons.Rounded.Description, contentDescription = null)
                        },
                        isError = isDescriptionError,
                        supportingText = if (isDescriptionError) {
                            { Text(stringResource(R.string.validation_description_required), fontWeight = FontWeight.Bold) }
                        } else {
                            null
                        },
                        minLines = 3,
                        maxLines = 5,
                        keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Sentences),
                        shape = RoundedCornerShape(14.dp),
                        colors = textFieldColors,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("rescue_description_input")
                    )

                    // Safe-Distance Sighting Photo Picker
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = CivantaForestTint,
                        border = BorderStroke(1.dp, CivantaForestBorder),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = stringResource(R.string.label_safe_photo_title),
                                        style = MaterialTheme.typography.titleSmall,
                                        color = CivantaForest
                                    )
                                    Text(
                                        text = stringResource(R.string.label_safe_photo_subtitle),
                                        style = MaterialTheme.typography.bodySmall,
                                        color = CivantaForestMuted
                                    )
                                }
                                Spacer(modifier = Modifier.width(8.dp))
                                FilledTonalButton(
                                    onClick = {
                                        photoPickerLauncher.launch(
                                            PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                        )
                                    },
                                    shape = RoundedCornerShape(12.dp),
                                    border = BorderStroke(1.dp, CivantaForest),
                                    colors = ButtonDefaults.filledTonalButtonColors(
                                        containerColor = CivantaGold,
                                        contentColor = CivantaForest
                                    ),
                                    modifier = Modifier.testTag("rescue_attach_photo_button")
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.AddAPhoto,
                                        contentDescription = null,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = stringResource(R.string.cta_attach_photo),
                                        style = MaterialTheme.typography.labelMedium
                                    )
                                }
                            }

                            if (selectedPhotoUriString != null) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(140.dp)
                                        .clip(RoundedCornerShape(12.dp))
                                ) {
                                    AsyncImage(
                                        model = Uri.parse(selectedPhotoUriString),
                                        contentDescription = "Attached snake sighting photo",
                                        contentScale = ContentScale.Crop,
                                        modifier = Modifier.fillMaxSize()
                                    )
                                    IconButton(
                                        onClick = { selectedPhotoUriString = null },
                                        modifier = Modifier
                                            .align(Alignment.TopEnd)
                                            .padding(6.dp)
                                            .size(36.dp)
                                            .clip(CircleShape)
                                            .background(CivantaForest)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.Close,
                                            contentDescription = stringResource(R.string.cta_remove_photo),
                                            tint = CivantaGold,
                                            modifier = Modifier.size(18.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }

                    // Priority Assessment Selector
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(
                            text = stringResource(R.string.label_urgency),
                            style = MaterialTheme.typography.labelLarge,
                            color = CivantaForest
                        )
                        UrgencyLevel.entries.forEach { level ->
                            val selected = selectedUrgency == level
                            Surface(
                                onClick = { selectedUrgency = level },
                                shape = RoundedCornerShape(14.dp),
                                color = if (selected) CivantaGold else CivantaCream,
                                border = BorderStroke(
                                    width = if (selected) 1.5.dp else 1.dp,
                                    color = if (selected) CivantaForest else CivantaForestBorder
                                ),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(
                                    text = level.label,
                                    style = MaterialTheme.typography.bodyMedium,
                                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                    color = CivantaForest,
                                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp)
                                )
                            }
                        }
                    }

                    // Snakebite Triage Assessment
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(
                            text = stringResource(R.string.label_bite_question),
                            style = MaterialTheme.typography.labelLarge,
                            color = CivantaForest
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            BiteChoiceButton(
                                label = stringResource(R.string.bite_no),
                                selected = !hasBiteIncident,
                                onClick = { hasBiteIncident = false },
                                modifier = Modifier.weight(1f)
                            )
                            BiteChoiceButton(
                                label = stringResource(R.string.bite_yes),
                                selected = hasBiteIncident,
                                onClick = {
                                    hasBiteIncident = true
                                    selectedUrgency = UrgencyLevel.CRITICAL
                                },
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("rescue_bite_yes_button")
                            )
                        }

                        AnimatedVisibility(
                            visible = hasBiteIncident,
                            enter = fadeIn() + expandVertically(),
                            exit = fadeOut() + shrinkVertically()
                        ) {
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = CivantaGold,
                                border = BorderStroke(2.dp, CivantaForest),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(
                                    modifier = Modifier.padding(14.dp),
                                    verticalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.Top,
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.Warning,
                                            contentDescription = null,
                                            tint = CivantaForest,
                                            modifier = Modifier.size(20.dp)
                                        )
                                        Text(
                                            text = stringResource(R.string.bite_warning_body),
                                            style = MaterialTheme.typography.bodySmall,
                                            color = CivantaForest,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                    Button(
                                        onClick = onCallEmergency112Click,
                                        shape = RoundedCornerShape(12.dp),
                                        colors = ButtonDefaults.buttonColors(
                                            containerColor = CivantaForest,
                                            contentColor = CivantaCream
                                        ),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(48.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.LocalHospital,
                                            contentDescription = null,
                                            tint = CivantaGold,
                                            modifier = Modifier.size(18.dp)
                                        )
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Text(
                                            text = stringResource(R.string.cta_call_ambulance),
                                            style = MaterialTheme.typography.labelLarge,
                                            fontWeight = FontWeight.ExtraBold
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // =================================================================
            // PRIMARY SUBMISSION BUTTON (FOREST) & HELPLINE FALLBACK (GOLD)
            // =================================================================
            item(key = "section_submit") {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    val submitInteraction = remember { MutableInteractionSource() }
                    val submitScale = rememberPressScale(submitInteraction, pressedScale = 0.96f)
                    Surface(
                        onClick = {
                            attemptedSubmit = true
                            val valid = callerName.isNotBlank() &&
                                phoneDigits.length >= 10 &&
                                address.isNotBlank() &&
                                description.isNotBlank()
                            if (valid) {
                                onSubmitRescue(
                                    RescueFormSubmission(
                                        address = address,
                                        landmark = landmark,
                                        sightingZone = selectedZone,
                                        latitude = latitude,
                                        longitude = longitude,
                                        hasGpsFix = hasGpsFix,
                                        callerName = callerName,
                                        callerPhone = callerPhone,
                                        alternatePhone = alternatePhone,
                                        suspectedSpecies = suspectedSpecies,
                                        snakeBehaviour = snakeBehaviour,
                                        isSnakeVisible = isSnakeVisible,
                                        description = description,
                                        urgency = selectedUrgency,
                                        hasBiteIncident = hasBiteIncident,
                                        photoUriString = selectedPhotoUriString
                                    )
                                )
                            }
                        },
                        interactionSource = submitInteraction,
                        shape = RoundedCornerShape(16.dp),
                        color = CivantaForest,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(58.dp)
                            .graphicsLayer {
                                scaleX = submitScale
                                scaleY = submitScale
                            }
                            .testTag("submit_rescue_request_button")
                    ) {
                        Box(
                            modifier = Modifier.fillMaxSize(),
                            contentAlignment = Alignment.Center
                        ) {
                            CivantaGoldShimmerSweep(
                                modifier = Modifier.matchParentSize(),
                                peakAlpha = 0.16f
                            )
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Sos,
                                    contentDescription = null,
                                    tint = CivantaGold,
                                    modifier = Modifier.size(22.dp)
                                )
                                Spacer(modifier = Modifier.width(10.dp))
                                Text(
                                    text = stringResource(R.string.cta_dispatch_rescuer),
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = CivantaCream
                                )
                            }
                        }
                    }

                    val helplineInteraction = remember { MutableInteractionSource() }
                    val helplineScale = rememberPressScale(helplineInteraction, pressedScale = 0.96f)
                    OutlinedButton(
                        onClick = onCallHelplineClick,
                        interactionSource = helplineInteraction,
                        shape = RoundedCornerShape(16.dp),
                        border = BorderStroke(1.2.dp, CivantaForest),
                        colors = ButtonDefaults.outlinedButtonColors(
                            containerColor = CivantaGold,
                            contentColor = CivantaForest
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp)
                            .graphicsLayer {
                                scaleX = helplineScale
                                scaleY = helplineScale
                            }
                            .testTag("rescue_call_helpline_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Call,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "${stringResource(R.string.cta_call_helpline)} • ${stringResource(R.string.helpline_phone_display)}",
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun FormSectionCard(
    title: String,
    content: @Composable () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = CivantaCream),
        border = BorderStroke(1.2.dp, CivantaForestBorder),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = CivantaForest
            )
            content()
        }
    }
}

@Composable
private fun BiteChoiceButton(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(12.dp),
        color = if (selected) CivantaGold else CivantaCream,
        border = BorderStroke(
            width = if (selected) 1.5.dp else 1.dp,
            color = if (selected) CivantaForest else CivantaForestBorder
        ),
        modifier = modifier.height(48.dp)
    ) {
        Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 8.dp)) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                color = CivantaForest
            )
        }
    }
}

@Preview(
    name = "Emergency Rescue Request Form - Strict Light 3-Color",
    showBackground = true,
    showSystemUi = true
)
@Composable
fun RescueRequestScreenPreview() {
    CivantaTheme {
        RescueRequestScreen(
            onSubmitRescue = {},
            onCallHelplineClick = {},
            onCallEmergency112Click = {},
            onOpenExternalMaps = { _, _, _ -> },
            onShowMessage = {}
        )
    }
}
