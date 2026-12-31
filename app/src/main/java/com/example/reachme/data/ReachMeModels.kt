package com.example.reachme.data

import androidx.annotation.Keep
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp

enum class SituationMode(val label: String, val shortHint: String, val defaultIntervalMinutes: Int) {
    NORMAL("Normal", "Routine check-ins on schedule", 60),
    TRAVEL("Travel", "Frequent pings while away", 30),
    COMMUTE("Commute", "Shorter window until arrival", 15),
    QUIET("Quiet", "Low-noise passive heartbeat", 180),
    EMERGENCY_PREP("Emergency Prep", "Ready fallback chain & alerts", 5);

    companion object {
        fun fromRaw(raw: String?): SituationMode =
            entries.firstOrNull { it.name == raw } ?: NORMAL
    }
}

enum class ReachMeChannel(val label: String, val backendNote: String) {
    PUSH("Push Alert", "FCM high-priority notification"),
    SMS("SMS Fallback", "Sent by ReachMe backend (Twilio/MSG91)"),
    VOICE("Voice Call", "Placed by ReachMe backend (Twilio/MSG91)"),
    MESH("Nearby Mesh", "Bluetooth relay for offline proximity");

    companion object {
        fun fromRaw(raw: String?): ReachMeChannel =
            entries.firstOrNull { it.name == raw } ?: PUSH
    }
}

enum class DeliveryStatus(val label: String, val description: String) {
    DELIVERED("Delivered", "Confirmed reached online device"),
    QUEUED_OFFLINE("Queued (Offline)", "Queued securely; switched-off phones receive it when back online"),
    FALLBACK_SMS_REQUESTED("SMS Requested", "Dispatched to ReachMe backend SMS gateway"),
    FALLBACK_VOICE_REQUESTED("Voice Requested", "Dispatched to ReachMe backend voice gateway"),
    MESH_RELAYED("Mesh Relayed", "Handed off to nearby ReachMe Bluetooth relay");

    companion object {
        fun fromRaw(raw: String?): DeliveryStatus =
            entries.firstOrNull { it.name == raw } ?: QUEUED_OFFLINE
    }
}

enum class ReportReason(val label: String) {
    HARASSMENT("Harassment or abuse"),
    SPAM("Unwanted or spam alerts"),
    IMPERSONATION("Impersonation"),
    OTHER("Other safety concern");

    companion object {
        fun fromRaw(raw: String?): ReportReason =
            entries.firstOrNull { it.name == raw } ?: OTHER
    }
}

@Keep
@IgnoreExtraProperties
data class UserProfile(
    @DocumentId val id: String = "",
    val userId: String = "",
    val displayName: String = "",
    val email: String = "",
    val situationMode: String = SituationMode.NORMAL.name,
    val heartbeatIntervalMinutes: Long = 30L,
    val lastHeartbeatAt: Timestamp? = null,
    val locationSharingEnabled: Boolean = false,
    val sosBackgroundConsent: Boolean = false,
    val privacyPolicyVersion: String = PRIVACY_POLICY_VERSION,
    val termsAcceptedAt: Timestamp? = null,
    val blockedContactIds: List<String> = emptyList(),
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    companion object {
        const val PRIVACY_POLICY_VERSION = "1.0"
    }
}

@Keep
@IgnoreExtraProperties
data class TrustedContact(
    @DocumentId val id: String = "",
    val userId: String = "",
    val name: String = "",
    val phoneNumber: String = "",
    val relationship: String = "",
    val priorityOrder: Long = 1L,
    val channels: List<String> = listOf(ReachMeChannel.PUSH.name, ReachMeChannel.SMS.name),
    val blocked: Boolean = false,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class CheckInEvent(
    @DocumentId val id: String = "",
    val userId: String = "",
    val message: String = "",
    val situationMode: String = SituationMode.NORMAL.name,
    val deliveryStatus: String = DeliveryStatus.QUEUED_OFFLINE.name,
    val channel: String = ReachMeChannel.PUSH.name,
    val locationLabel: String = "",
    val encryptedPayload: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class SafetyReport(
    @DocumentId val id: String = "",
    val userId: String = "",
    val targetContactId: String = "",
    val targetName: String = "",
    val reason: String = ReportReason.OTHER.name,
    val details: String = "",
    val status: String = "SUBMITTED",
    @ServerTimestamp val createdAt: Timestamp? = null
)

sealed interface UiState<out T> {
    data object Loading : UiState<Nothing>
    data class Success<T>(val data: T) : UiState<T>
    data class Error(val message: String) : UiState<Nothing>
}

/**
 * Simple client-side sliding-window rate limiter to prevent check-in/alert spam
 * before requests hit the ReachMe backend or Twilio/MSG91 fallback gateways.
 */
class ReachMeRateLimiter(
    private val maxActions: Int = 5,
    private val windowMillis: Long = 60_000L
) {
    private val timestamps = ArrayDeque<Long>()

    @Synchronized
    fun canProceed(nowMillis: Long = System.currentTimeMillis()): Boolean {
        prune(nowMillis)
        return timestamps.size < maxActions
    }

    @Synchronized
    fun record(nowMillis: Long = System.currentTimeMillis()): Boolean {
        prune(nowMillis)
        if (timestamps.size >= maxActions) return false
        timestamps.addLast(nowMillis)
        return true
    }

    @Synchronized
    fun retryAfterSeconds(nowMillis: Long = System.currentTimeMillis()): Int {
        prune(nowMillis)
        if (timestamps.size < maxActions) return 0
        val oldest = timestamps.firstOrNull() ?: return 0
        return (((oldest + windowMillis) - nowMillis).coerceAtLeast(0L) / 1000L).toInt() + 1
    }

    private fun prune(nowMillis: Long) {
        while (timestamps.isNotEmpty() && nowMillis - timestamps.first() > windowMillis) {
            timestamps.removeFirst()
        }
    }
}
