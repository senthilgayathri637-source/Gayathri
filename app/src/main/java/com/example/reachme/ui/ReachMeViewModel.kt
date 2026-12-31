package com.example.reachme.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.reachme.data.CheckInEvent
import com.example.reachme.data.DeliveryStatus
import com.example.reachme.data.ReachMeChannel
import com.example.reachme.data.ReachMePreferences
import com.example.reachme.data.ReachMeRateLimiter
import com.example.reachme.data.ReachMeRepository
import com.example.reachme.data.ReportReason
import com.example.reachme.data.SafetyReport
import com.example.reachme.data.SituationMode
import com.example.reachme.data.TrustedContact
import com.example.reachme.data.UiState
import com.example.reachme.data.UserProfile
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class ReachMeViewModel(
    private val repository: ReachMeRepository,
    private val preferences: ReachMePreferences,
    val initialDisplayName: String,
    val accountEmail: String
) : ViewModel() {

    private val rateLimiter = ReachMeRateLimiter(maxActions = 5, windowMillis = 60_000L)

    private val _statusBanner = MutableStateFlow<String?>(null)
    val statusBanner: StateFlow<String?> = _statusBanner.asStateFlow()

    private val _isDeletingAccount = MutableStateFlow(false)
    val isDeletingAccount: StateFlow<Boolean> = _isDeletingAccount.asStateFlow()

    private val _isSavingProfile = MutableStateFlow(false)
    val isSavingProfile: StateFlow<Boolean> = _isSavingProfile.asStateFlow()

    private val _needsProfileSetup = MutableStateFlow<Boolean?>(null)
    val needsProfileSetup: StateFlow<Boolean?> = _needsProfileSetup.asStateFlow()

    val profileState: StateFlow<UiState<UserProfile?>> = repository.observeProfile()
        .map<UserProfile?, UiState<UserProfile?>> { UiState.Success(it) }
        .catch { error -> emit(handleStreamError(error, "Unable to load your ReachMe profile.")) }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000L),
            initialValue = UiState.Loading
        )

    val contactsState: StateFlow<UiState<List<TrustedContact>>> = repository.observeContacts()
        .map<List<TrustedContact>, UiState<List<TrustedContact>>> { UiState.Success(it) }
        .catch { error -> emit(handleStreamError(error, "Unable to load trusted contacts.")) }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000L),
            initialValue = UiState.Loading
        )

    val checkInsState: StateFlow<UiState<List<CheckInEvent>>> = repository.observeCheckIns()
        .map<List<CheckInEvent>, UiState<List<CheckInEvent>>> { UiState.Success(it) }
        .catch { error -> emit(handleStreamError(error, "Unable to load check-in history.")) }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000L),
            initialValue = UiState.Loading
        )

    val reportsState: StateFlow<UiState<List<SafetyReport>>> = repository.observeReports()
        .map<List<SafetyReport>, UiState<List<SafetyReport>>> { UiState.Success(it) }
        .catch { error -> emit(handleStreamError(error, "Unable to load safety reports.")) }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000L),
            initialValue = UiState.Loading
        )

    init {
        viewModelScope.launch {
            repository.hasUserProfile()
                .onSuccess { exists -> _needsProfileSetup.value = !exists }
                .onFailure { _needsProfileSetup.value = true }
        }
    }

    fun saveUserProfile(displayName: String, mode: SituationMode, onSaved: () -> Unit = {}) {
        val cleanName = displayName.trim()
        if (cleanName.isEmpty()) {
            _statusBanner.value = "Please enter your name for your ReachMe profile."
            return
        }
        _isSavingProfile.value = true
        viewModelScope.launch {
            repository.createOrUpdateUserProfile(cleanName, accountEmail, mode)
                .onSuccess {
                    _isSavingProfile.value = false
                    _needsProfileSetup.value = false
                    _statusBanner.value = "Welcome to ReachMe, $cleanName! All features are free to use."
                    onSaved()
                }
                .onFailure { err ->
                    _isSavingProfile.value = false
                    _statusBanner.value = err.localizedMessage ?: "Couldn't save your ReachMe profile."
                }
        }
    }

    private fun handleStreamError(error: Throwable, fallback: String): UiState.Error {
        val firestoreError = generateSequence(error) { it.cause }
            .filterIsInstance<FirebaseFirestoreException>()
            .firstOrNull()
        if (firestoreError == null && error is CancellationException) throw error
        val rootError = firestoreError ?: error
        return UiState.Error(rootError.localizedMessage ?: fallback)
    }

    fun clearBanner() {
        _statusBanner.value = null
    }

    fun selectSituationMode(mode: SituationMode) {
        viewModelScope.launch {
            repository.updateSituationMode(mode)
                .onSuccess { _statusBanner.value = "ReachMe mode set to ${mode.label} (${mode.defaultIntervalMinutes}m heartbeat)." }
                .onFailure { _statusBanner.value = "Failed to switch mode: ${it.localizedMessage}" }
        }
    }

    fun sendHeartbeat(mode: SituationMode, locationSharingEnabled: Boolean, locationLabel: String?) {
        if (!rateLimiter.record()) {
            val wait = rateLimiter.retryAfterSeconds()
            _statusBanner.value = "Rate limit active to prevent alert spam. Please wait ${wait}s."
            return
        }
        viewModelScope.launch {
            repository.recordHeartbeat(mode, locationSharingEnabled, locationLabel)
                .onSuccess { _statusBanner.value = "ReachMe heartbeat recorded." }
                .onFailure { _statusBanner.value = "Heartbeat failed: ${it.localizedMessage}" }
        }
    }

    fun sendCheckIn(
        message: String,
        mode: SituationMode,
        channel: ReachMeChannel,
        simulateOfflineRecipient: Boolean,
        locationSharingEnabled: Boolean,
        locationLabel: String?
    ) {
        val trimmed = message.trim()
        if (trimmed.isEmpty()) {
            _statusBanner.value = "Write a short check-in message first."
            return
        }
        if (!rateLimiter.record()) {
            val wait = rateLimiter.retryAfterSeconds()
            _statusBanner.value = "Rate limit reached (max 5 alerts/min). Retry in ${wait}s."
            return
        }
        val status = when {
            channel == ReachMeChannel.MESH -> DeliveryStatus.MESH_RELAYED
            channel == ReachMeChannel.SMS -> DeliveryStatus.FALLBACK_SMS_REQUESTED
            channel == ReachMeChannel.VOICE -> DeliveryStatus.FALLBACK_VOICE_REQUESTED
            simulateOfflineRecipient -> DeliveryStatus.QUEUED_OFFLINE
            else -> DeliveryStatus.DELIVERED
        }
        val label = if (locationSharingEnabled) locationLabel else null
        viewModelScope.launch {
            repository.sendCheckIn(trimmed, mode, channel, status, label)
                .onSuccess {
                    _statusBanner.value = when (status) {
                        DeliveryStatus.QUEUED_OFFLINE -> "Queued securely. Switched-off phones receive it when back online."
                        DeliveryStatus.FALLBACK_SMS_REQUESTED -> "Queued for ReachMe backend SMS gateway (Twilio/MSG91)."
                        DeliveryStatus.FALLBACK_VOICE_REQUESTED -> "Queued for ReachMe backend Voice gateway (Twilio/MSG91)."
                        DeliveryStatus.MESH_RELAYED -> "Handed to ReachMe Nearby Mesh Relay queue."
                        DeliveryStatus.DELIVERED -> "Check-in recorded & encrypted on ReachMe."
                    }
                }
                .onFailure { _statusBanner.value = "Failed to send check-in: ${it.localizedMessage}" }
        }
    }

    fun addTrustedContact(
        name: String,
        phone: String,
        relationship: String,
        nextPriority: Int,
        channels: List<ReachMeChannel>
    ) {
        viewModelScope.launch {
            repository.addContact(name, phone, relationship, nextPriority, channels)
                .onSuccess { _statusBanner.value = "${name.trim()} added to your fallback chain." }
                .onFailure { _statusBanner.value = it.localizedMessage ?: "Couldn't add contact." }
        }
    }

    fun moveContactPriority(contacts: List<TrustedContact>, index: Int, delta: Int) {
        val targetIndex = index + delta
        if (targetIndex !in contacts.indices) return
        val current = contacts[index]
        val other = contacts[targetIndex]
        viewModelScope.launch {
            val a = repository.updateContactPriority(current.id, targetIndex + 1)
            val b = repository.updateContactPriority(other.id, index + 1)
            if (a.isFailure || b.isFailure) {
                _statusBanner.value = "Could not reorder fallback chain."
            }
        }
    }

    fun toggleBlockContact(contact: TrustedContact) {
        val newBlocked = !contact.blocked
        viewModelScope.launch {
            repository.toggleBlockContact(contact.id, newBlocked)
                .onSuccess {
                    _statusBanner.value = if (newBlocked) {
                        "${contact.name} is blocked in ReachMe."
                    } else {
                        "${contact.name} was unblocked."
                    }
                }
                .onFailure { _statusBanner.value = "Could not update block setting." }
        }
    }

    fun deleteContact(contact: TrustedContact) {
        viewModelScope.launch {
            repository.deleteContact(contact.id)
                .onSuccess { _statusBanner.value = "${contact.name} removed from ReachMe." }
                .onFailure { _statusBanner.value = "Could not remove contact." }
        }
    }

    fun reportContact(contact: TrustedContact, reason: ReportReason, details: String) {
        viewModelScope.launch {
            repository.submitSafetyReport(contact.id, contact.name, reason, details)
                .onSuccess { _statusBanner.value = "Safety report submitted to ReachMe Trust & Safety." }
                .onFailure { _statusBanner.value = "Failed to submit report." }
        }
    }

    fun updateLocationConsent(locationEnabled: Boolean, sosBackgroundConsent: Boolean) {
        viewModelScope.launch {
            repository.updateLocationConsent(locationEnabled, sosBackgroundConsent)
                .onSuccess {
                    _statusBanner.value = when {
                        !locationEnabled -> "Location sharing turned off and revoked."
                        sosBackgroundConsent -> "Foreground & SOS background consent recorded."
                        else -> "Foreground-only location sharing enabled."
                    }
                }
                .onFailure { _statusBanner.value = "Failed to update location consent." }
        }
    }

    fun markPermissionRationaleSeen(key: String) {
        viewModelScope.launch { preferences.markRationaleSeen(key) }
    }

    fun setMeshRelayActive(active: Boolean) {
        viewModelScope.launch { preferences.setMeshRelayActive(active) }
    }

    fun deleteMyReachMeAccount(onDeleted: () -> Unit) {
        _isDeletingAccount.value = true
        viewModelScope.launch {
            repository.deleteMyReachMeAccount(preferences)
                .onSuccess {
                    _isDeletingAccount.value = false
                    onDeleted()
                }
                .onFailure { err ->
                    _isDeletingAccount.value = false
                    _statusBanner.value = err.localizedMessage
                        ?: "Account deletion needs recent sign-in. Sign out and sign back in, then retry."
                }
        }
    }
}
