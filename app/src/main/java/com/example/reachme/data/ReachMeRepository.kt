package com.example.reachme.data

import android.content.Context
import com.example.R
import com.google.firebase.Firebase
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.Query
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await

class ReachMeRepository(private val db: FirebaseFirestore) {

    constructor(context: Context) : this(
        FirebaseFirestore.getInstance(
            context.applicationContext.getString(R.string.firestore_database_id)
        )
    )

    private val auth = Firebase.auth

    private fun requireUserId(): String =
        auth.currentUser?.uid
            ?: throw IllegalStateException("Please sign in to ReachMe with Google first.")

    private fun userDocRef(uid: String) = db.collection("users").document(uid)

    fun observeProfile(): Flow<UserProfile?> = flow {
        val uid = requireUserId()
        val path = "users/$uid"
        emitAll(
            userDocRef(uid).snapshots()
                .map { snapshot ->
                    snapshot.toObject(UserProfile::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val exceptionToLog = firestoreError ?: (error as? Exception)
                    if (exceptionToLog != null && auth.currentUser?.uid == uid) {
                        handleFirestoreError(exceptionToLog, OperationType.GET, path)
                    }
                    throw error
                }
        )
    }

    fun observeContacts(): Flow<List<TrustedContact>> = flow {
        val uid = requireUserId()
        val path = "users/$uid/contacts"
        emitAll(
            userDocRef(uid).collection("contacts")
                .orderBy("priorityOrder", Query.Direction.ASCENDING)
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(
                        TrustedContact::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    )
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val exceptionToLog = firestoreError ?: (error as? Exception)
                    if (exceptionToLog != null && auth.currentUser?.uid == uid) {
                        handleFirestoreError(exceptionToLog, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    fun observeCheckIns(): Flow<List<CheckInEvent>> = flow {
        val uid = requireUserId()
        val path = "users/$uid/checkins"
        emitAll(
            userDocRef(uid).collection("checkins")
                .orderBy("createdAt", Query.Direction.DESCENDING)
                .limit(50)
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(
                        CheckInEvent::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    )
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val exceptionToLog = firestoreError ?: (error as? Exception)
                    if (exceptionToLog != null && auth.currentUser?.uid == uid) {
                        handleFirestoreError(exceptionToLog, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    fun observeReports(): Flow<List<SafetyReport>> = flow {
        val uid = requireUserId()
        val path = "users/$uid/reports"
        emitAll(
            userDocRef(uid).collection("reports")
                .orderBy("createdAt", Query.Direction.DESCENDING)
                .limit(30)
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(
                        SafetyReport::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    )
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val exceptionToLog = firestoreError ?: (error as? Exception)
                    if (exceptionToLog != null && auth.currentUser?.uid == uid) {
                        handleFirestoreError(exceptionToLog, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    suspend fun hasUserProfile(): Result<Boolean> {
        val docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}"
        return try {
            val uid = requireUserId()
            val snapshot = userDocRef(uid).get().await()
            Result.success(snapshot.exists())
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.GET, docPath)
            Result.failure(e)
        }
    }

    suspend fun createOrUpdateUserProfile(
        displayName: String,
        email: String,
        situationMode: SituationMode
    ): Result<Unit> {
        var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}"
        return try {
            val uid = requireUserId()
            val docRef = userDocRef(uid)
            docPath = docRef.path
            val safeName = displayName.trim().ifBlank { "ReachMe User" }.take(80)
            val snapshot = docRef.get().await()
            if (!snapshot.exists()) {
                val payload = buildMap<String, Any> {
                    put("userId", uid)
                    put("displayName", safeName)
                    if (email.isNotBlank()) put("email", email.trim().take(120))
                    put("situationMode", situationMode.name)
                    put("heartbeatIntervalMinutes", situationMode.defaultIntervalMinutes.toLong())
                    put("locationSharingEnabled", false)
                    put("sosBackgroundConsent", false)
                    put("privacyPolicyVersion", UserProfile.PRIVACY_POLICY_VERSION)
                    put("termsAcceptedAt", FieldValue.serverTimestamp())
                    put("blockedContactIds", emptyList<String>())
                    put("createdAt", FieldValue.serverTimestamp())
                    put("updatedAt", FieldValue.serverTimestamp())
                }
                docRef.set(payload).await()
            } else {
                val updatePayload = buildMap<String, Any> {
                    put("displayName", safeName)
                    if (email.isNotBlank()) put("email", email.trim().take(120))
                    put("situationMode", situationMode.name)
                    put("heartbeatIntervalMinutes", situationMode.defaultIntervalMinutes.toLong())
                    put("updatedAt", FieldValue.serverTimestamp())
                }
                docRef.update(updatePayload).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, docPath)
            Result.failure(e)
        }
    }

    suspend fun ensureUserProfile(displayName: String, email: String): Result<Unit> =
        createOrUpdateUserProfile(displayName, email, SituationMode.NORMAL)

    suspend fun updateSituationMode(mode: SituationMode): Result<Unit> {
        var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}"
        return try {
            val uid = requireUserId()
            val docRef = userDocRef(uid)
            docPath = docRef.path
            docRef.update(
                mapOf(
                    "situationMode" to mode.name,
                    "heartbeatIntervalMinutes" to mode.defaultIntervalMinutes.toLong(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun recordHeartbeat(
        mode: SituationMode,
        locationSharingEnabled: Boolean,
        locationLabel: String?
    ): Result<Unit> {
        var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}"
        return try {
            val uid = requireUserId()
            val docRef = userDocRef(uid)
            docPath = docRef.path
            docRef.update(
                mapOf(
                    "lastHeartbeatAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()

            val checkinRef = docRef.collection("checkins").document()
            val msg = "Heartbeat check-in (${mode.label})"
            val encrypted = ReachMeCrypto.encrypt(msg)
            val payload = buildMap<String, Any> {
                put("userId", uid)
                put("message", msg)
                put("situationMode", mode.name)
                put("deliveryStatus", DeliveryStatus.DELIVERED.name)
                put("channel", ReachMeChannel.PUSH.name)
                if (locationSharingEnabled && !locationLabel.isNullOrBlank()) {
                    put("locationLabel", locationLabel.take(120))
                }
                if (encrypted.isNotBlank()) put("encryptedPayload", encrypted)
                put("createdAt", FieldValue.serverTimestamp())
                put("updatedAt", FieldValue.serverTimestamp())
            }
            checkinRef.set(payload).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, docPath)
            Result.failure(e)
        }
    }

    suspend fun updateLocationConsent(
        locationSharingEnabled: Boolean,
        sosBackgroundConsent: Boolean
    ): Result<Unit> {
        var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}"
        return try {
            val uid = requireUserId()
            val docRef = userDocRef(uid)
            docPath = docRef.path
            docRef.update(
                mapOf(
                    "locationSharingEnabled" to locationSharingEnabled,
                    "sosBackgroundConsent" to (locationSharingEnabled && sosBackgroundConsent),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun sendCheckIn(
        message: String,
        mode: SituationMode,
        channel: ReachMeChannel,
        deliveryStatus: DeliveryStatus,
        locationLabel: String?
    ): Result<Unit> {
        var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}/checkins"
        return try {
            val uid = requireUserId()
            val cleanMessage = message.trim().take(400)
            require(cleanMessage.isNotEmpty()) { "Check-in message cannot be empty." }
            val docRef = userDocRef(uid).collection("checkins").document()
            docPath = docRef.path
            val encrypted = ReachMeCrypto.encrypt(cleanMessage)
            val payload = buildMap<String, Any> {
                put("userId", uid)
                put("message", cleanMessage)
                put("situationMode", mode.name)
                put("deliveryStatus", deliveryStatus.name)
                put("channel", channel.name)
                if (!locationLabel.isNullOrBlank()) {
                    put("locationLabel", locationLabel.trim().take(120))
                }
                if (encrypted.isNotBlank()) put("encryptedPayload", encrypted)
                put("createdAt", FieldValue.serverTimestamp())
                put("updatedAt", FieldValue.serverTimestamp())
            }
            docRef.set(payload).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun addContact(
        name: String,
        phoneNumber: String,
        relationship: String,
        priorityOrder: Int,
        channels: List<ReachMeChannel>
    ): Result<Unit> {
        var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}/contacts"
        return try {
            val uid = requireUserId()
            val cleanName = name.trim().take(80)
            val cleanPhone = phoneNumber.trim().take(30)
            require(cleanName.isNotEmpty()) { "Contact name is required." }
            require(cleanPhone.length >= 3) { "Enter a valid phone number." }
            val safeChannels = channels.ifEmpty { listOf(ReachMeChannel.PUSH) }
                .distinct()
                .take(4)
                .map { it.name }
            val docRef = userDocRef(uid).collection("contacts").document()
            docPath = docRef.path
            val payload = buildMap<String, Any> {
                put("userId", uid)
                put("name", cleanName)
                put("phoneNumber", cleanPhone)
                if (relationship.isNotBlank()) put("relationship", relationship.trim().take(40))
                put("priorityOrder", priorityOrder.coerceIn(1, 20).toLong())
                put("channels", safeChannels)
                put("blocked", false)
                put("createdAt", FieldValue.serverTimestamp())
                put("updatedAt", FieldValue.serverTimestamp())
            }
            docRef.set(payload).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun updateContactPriority(contactId: String, newPriority: Int): Result<Unit> {
        var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}/contacts/$contactId"
        return try {
            val uid = requireUserId()
            require(contactId.isNotBlank()) { "Contact ID required" }
            val docRef = userDocRef(uid).collection("contacts").document(contactId)
            docPath = docRef.path
            docRef.update(
                mapOf(
                    "priorityOrder" to newPriority.coerceIn(1, 20).toLong(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun toggleBlockContact(contactId: String, blocked: Boolean): Result<Unit> {
        var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}/contacts/$contactId"
        return try {
            val uid = requireUserId()
            require(contactId.isNotBlank()) { "Contact ID required" }
            val contactRef = userDocRef(uid).collection("contacts").document(contactId)
            docPath = contactRef.path
            contactRef.update(
                mapOf(
                    "blocked" to blocked,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            userDocRef(uid).update(
                mapOf(
                    "blockedContactIds" to if (blocked) {
                        FieldValue.arrayUnion(contactId)
                    } else {
                        FieldValue.arrayRemove(contactId)
                    },
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun deleteContact(contactId: String): Result<Unit> {
        var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}/contacts/$contactId"
        return try {
            val uid = requireUserId()
            val docRef = userDocRef(uid).collection("contacts").document(contactId)
            docPath = docRef.path
            docRef.delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, docPath)
            Result.failure(e)
        }
    }

    suspend fun submitSafetyReport(
        targetContactId: String,
        targetName: String,
        reason: ReportReason,
        details: String
    ): Result<Unit> {
        var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}/reports"
        return try {
            val uid = requireUserId()
            val docRef = userDocRef(uid).collection("reports").document()
            docPath = docRef.path
            val payload = mapOf(
                "userId" to uid,
                "targetContactId" to targetContactId.take(128).ifBlank { "unknown" },
                "targetName" to targetName.trim().take(80).ifBlank { "Unknown" },
                "reason" to reason.name,
                "details" to details.trim().take(500),
                "status" to "SUBMITTED",
                "createdAt" to FieldValue.serverTimestamp()
            )
            docRef.set(payload).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docPath)
            Result.failure(e)
        }
    }

    /**
     * Permanently deletes the current ReachMe account and all associated cloud data:
     * contacts, check-ins, safety reports, profile document, local encryption key,
     * and Firebase Auth user record.
     */
    suspend fun deleteMyReachMeAccount(preferences: ReachMePreferences): Result<Unit> {
        var currentPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}"
        return try {
            val user = auth.currentUser
                ?: return Result.failure(IllegalStateException("No signed-in ReachMe account found."))
            val uid = user.uid
            val userRef = userDocRef(uid)

            val subcollections = listOf("contacts", "checkins", "reports")
            for (sub in subcollections) {
                currentPath = "users/$uid/$sub"
                val snapshot = userRef.collection(sub).get().await()
                if (!snapshot.isEmpty) {
                    val batch = db.batch()
                    snapshot.documents.forEach { batch.delete(it.reference) }
                    batch.commit().await()
                }
            }

            currentPath = "users/$uid"
            userRef.delete().await()

            preferences.clearAll()
            ReachMeCrypto.destroyKey()

            // Attempt Firebase Auth account deletion; if recent-login is required, inform caller clearly.
            user.delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, currentPath)
            Result.failure(e)
        }
    }
}
