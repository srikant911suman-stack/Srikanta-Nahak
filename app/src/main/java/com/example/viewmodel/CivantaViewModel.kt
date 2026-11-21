package com.example.viewmodel

import androidx.lifecycle.ViewModel
import com.example.R
import com.example.model.EmergencyContactItem
import com.example.model.FieldRecognitionItem
import com.example.model.RescueRequest
import com.example.model.RescueStatus
import com.example.model.SafetyTip
import com.example.model.SpeciesGuideItem
import com.example.model.UrgencyLevel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlin.random.Random

data class CivantaUiState(
    val activeRequest: RescueRequest? = null,
    val safetyTips: List<SafetyTip> = defaultSafetyTips(),
    val expandedSafetyTipIds: Set<String> = setOf("tip_distance"),
    val speciesLibrary: List<SpeciesGuideItem> = defaultSpeciesLibrary(),
    val emergencyDirectory: List<EmergencyContactItem> = defaultEmergencyDirectory(),
    val recognitions: List<FieldRecognitionItem> = defaultFieldRecognitions(),
    val showFirstAidSheet: Boolean = false,
    val showHelplineSheet: Boolean = false,
    val snackbarMessage: String? = null
)

class CivantaViewModel : ViewModel() {

    private val _uiState = MutableStateFlow(CivantaUiState())
    val uiState: StateFlow<CivantaUiState> = _uiState.asStateFlow()

    fun toggleSafetyTip(tipId: String) {
        _uiState.update { current ->
            val updated = if (tipId in current.expandedSafetyTipIds) {
                current.expandedSafetyTipIds - tipId
            } else {
                current.expandedSafetyTipIds + tipId
            }
            current.copy(expandedSafetyTipIds = updated)
        }
    }

    fun setFirstAidSheetVisible(visible: Boolean) {
        _uiState.update { it.copy(showFirstAidSheet = visible) }
    }

    fun setHelplineSheetVisible(visible: Boolean) {
        _uiState.update { it.copy(showHelplineSheet = visible) }
    }

    fun submitRescueRequest(submission: com.example.model.RescueFormSubmission): String {
        val ticketNumber = Random.nextInt(1000, 9999)
        val ticketId = "SHC-2026-$ticketNumber"
        val effectiveUrgency = if (submission.hasBiteIncident) {
            UrgencyLevel.CRITICAL
        } else {
            submission.urgency
        }
        val newRequest = RescueRequest(
            ticketId = ticketId,
            address = submission.address.trim(),
            landmark = submission.landmark.trim(),
            sightingZone = submission.sightingZone,
            latitude = submission.latitude,
            longitude = submission.longitude,
            hasGpsFix = submission.hasGpsFix,
            callerName = submission.callerName.trim().ifEmpty { "Caller" },
            callerPhone = submission.callerPhone.trim(),
            alternatePhone = submission.alternatePhone.trim(),
            suspectedSpecies = submission.suspectedSpecies,
            snakeBehaviour = submission.snakeBehaviour,
            isSnakeVisible = submission.isSnakeVisible,
            urgency = effectiveUrgency,
            notes = submission.description.trim(),
            hasBiteIncident = submission.hasBiteIncident,
            photoUriString = submission.photoUriString,
            status = RescueStatus.VERIFIED,
            rescuerName = "CIVANTA Field Responder (Unit BPR-01)",
            rescuerBadgeId = "CIV-BPR-01",
            etaMinutes = when (effectiveUrgency) {
                UrgencyLevel.CRITICAL -> 10
                UrgencyLevel.HIGH -> 15
                UrgencyLevel.MODERATE -> 20
            }
        )
        _uiState.update {
            it.copy(
                activeRequest = newRequest,
                snackbarMessage = "Rescue request #$ticketId logged with CIVANTA control room."
            )
        }
        return ticketId
    }

    fun advanceActiveRequestStatus() {
        _uiState.update { current ->
            val req = current.activeRequest ?: return@update current
            val nextStatus = when (req.status) {
                RescueStatus.SUBMITTED -> RescueStatus.VERIFIED
                RescueStatus.VERIFIED -> RescueStatus.ASSIGNED
                RescueStatus.ASSIGNED -> RescueStatus.ON_THE_WAY
                RescueStatus.ON_THE_WAY -> RescueStatus.SAFELY_RELEASED
                RescueStatus.SAFELY_RELEASED -> RescueStatus.SAFELY_RELEASED
            }
            val nextEta = when (nextStatus) {
                RescueStatus.ASSIGNED -> 12
                RescueStatus.ON_THE_WAY -> 6
                RescueStatus.SAFELY_RELEASED -> 0
                else -> req.etaMinutes
            }
            current.copy(
                activeRequest = req.copy(status = nextStatus, etaMinutes = nextEta)
            )
        }
    }

    fun closeActiveRequest() {
        _uiState.update {
            it.copy(
                activeRequest = null,
                snackbarMessage = "Rescue ticket closed."
            )
        }
    }

    fun showMessage(message: String) {
        _uiState.update { it.copy(snackbarMessage = message) }
    }

    fun consumeSnackbar() {
        _uiState.update { it.copy(snackbarMessage = null) }
    }
}

private fun defaultSafetyTips(): List<SafetyTip> = listOf(
    SafetyTip(
        id = "tip_distance",
        titleRes = R.string.safety_tip_1_title,
        descriptionRes = R.string.safety_tip_1_desc,
        isDoAction = true
    ),
    SafetyTip(
        id = "tip_visual",
        titleRes = R.string.safety_tip_2_title,
        descriptionRes = R.string.safety_tip_2_desc,
        isDoAction = true
    ),
    SafetyTip(
        id = "tip_indoors",
        titleRes = R.string.safety_tip_3_title,
        descriptionRes = R.string.safety_tip_3_desc,
        isDoAction = true
    ),
    SafetyTip(
        id = "tip_no_capture",
        titleRes = R.string.safety_tip_4_title,
        descriptionRes = R.string.safety_tip_4_desc,
        isDoAction = false
    )
)

private fun defaultSpeciesLibrary(): List<SpeciesGuideItem> = listOf(
    SpeciesGuideItem(
        id = "spectacled_cobra",
        commonName = "Indian Spectacled Cobra",
        scientificName = "Naja naja",
        isVenomous = true,
        habitat = "Termite mounds, woodpiles, peri-urban settlements",
        identifyingTrait = "Distinct expandable hood displaying spectacle-shaped dorsal markings when alarmed.",
        safetyAdvice = "Maintain 10+ ft distance immediately and call +91 79756 70171 for certified rescue."
    ),
    SpeciesGuideItem(
        id = "common_krait",
        commonName = "Common Indian Krait",
        scientificName = "Bungarus caeruleus",
        isVenomous = true,
        habitat = "Nocturnal; brick stacks, ground crevices, low bedding",
        identifyingTrait = "Glossy bluish-black body with thin paired white crossbands along the back.",
        safetyAdvice = "Use a torch at night and sleep off the floor with tucked nets. Bites require immediate hospital ASV."
    ),
    SpeciesGuideItem(
        id = "russells_viper",
        commonName = "Russell's Viper",
        scientificName = "Daboia russelii",
        isVenomous = true,
        habitat = "Tall grass, rocky scrub, paddy edges, coconut groves",
        identifyingTrait = "Heavy-bodied tan/brown snake with three chains of dark oval spots and loud defensive hiss.",
        safetyAdvice = "Remain still, back away slowly, and avoid tall grass without footwear and flashlight."
    ),
    SpeciesGuideItem(
        id = "saw_scaled_viper",
        commonName = "Saw-Scaled Viper",
        scientificName = "Echis carinatus",
        isVenomous = true,
        habitat = "Laterite outcrops, coastal scrub, under stones & bark",
        identifyingTrait = "Compact viper with rough keeled scales that rub together producing a sizzling rasp.",
        safetyAdvice = "Wear gloves and boots around stone piles or firewood; dispatch rescue if spotted near homes."
    ),
    SpeciesGuideItem(
        id = "rat_snake",
        commonName = "Indian Rat Snake",
        scientificName = "Ptyas mucosa",
        isVenomous = false,
        habitat = "Gardens, farmlands, storage sheds, urban green belts",
        identifyingTrait = "Slender, agile olive-brown or yellowish body with black-edged lip scales; fast diurnal mover.",
        safetyAdvice = "Completely non-venomous and vital for agricultural rodent control. Allow it to exit safely."
    ),
    SpeciesGuideItem(
        id = "rock_python",
        commonName = "Indian Rock Python",
        scientificName = "Python molurus",
        isVenomous = false,
        habitat = "Forested foothills, riverbanks, rocky crevices, coastal fringes",
        identifyingTrait = "Heavy-bodied constrictor with irregular dark-bordered blotches; Schedule I protected wildlife.",
        safetyAdvice = "Non-venomous protected species. Keep crowds and pets away until CIVANTA rescuers arrive."
    )
)

private fun defaultEmergencyDirectory(): List<EmergencyContactItem> = listOf(
    EmergencyContactItem(
        title = "CIVANTA 24/7 Snake Helpline",
        subtitle = "Berhampur & Odisha direct rescue control room",
        phoneNumber = "+91 79756 70171",
        isPrimary = true
    ),
    EmergencyContactItem(
        title = "National Emergency Response",
        subtitle = "Immediate medical, police & fire emergency (India)",
        phoneNumber = "112",
        isPrimary = false
    ),
    EmergencyContactItem(
        title = "Emergency Medical Ambulance",
        subtitle = "Urgent hospital transport for snakebite cases",
        phoneNumber = "108",
        isPrimary = false
    ),
    EmergencyContactItem(
        title = "Odisha Forest Wildlife Control",
        subtitle = "Protected species & sanctuary coordination",
        phoneNumber = "1926",
        isPrimary = false
    )
)

private fun defaultFieldRecognitions(): List<FieldRecognitionItem> = listOf(
    FieldRecognitionItem(
        id = "ani_king_cobra",
        badge = "ANI NATIONAL NEWS",
        title = "10-Foot King Cobra Rescued at Shiv Mandir",
        dateOrLocation = "06 Aug 2020 • Brahmapur",
        summary = "Joint late-night rescue by Srikanta Nahak and Forest Department rangers, safely released into reserve forest habitat."
    ),
    FieldRecognitionItem(
        id = "bp_homoeopathic",
        badge = "APPRECIATION LETTER",
        title = "B.P. Homoeopathic Medical College & Hospital",
        dateOrLocation = "24 Aug 2019 • Berhampur",
        summary = "Recognized by CHMO Out Patient Dept for prompt, safe rescue of a snake inside the SPM OPD wing."
    ),
    FieldRecognitionItem(
        id = "rb_division",
        badge = "GOVT. RECOGNITION",
        title = "Executive Engineer, Ganjam (R&B) Div-I",
        dateOrLocation = "21 Aug 2019 • Berhampur",
        summary = "Commended Swadhin Kumar Sahu & Srikanta Nahak for rapid young cobra rescue from government office premises."
    ),
    FieldRecognitionItem(
        id = "gopalpur_python",
        badge = "WILDLIFE RESCUE",
        title = "Indian Rock Python Freed from Fishing Net",
        dateOrLocation = "Gopalpur Beach • Ganjam",
        summary = "Carefully disentangled a 4-foot Rock Python without injury near Gopalpur hatchery for safe forest rehabilitation."
    )
)
