package com.example.reachme.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.reachMeDataStore: DataStore<Preferences> by preferencesDataStore(name = "reachme_prefs")

data class ConsentPreferences(
    val acceptedPrivacyAndTerms: Boolean = false,
    val acceptedVersion: String = "",
    val notificationsRationaleSeen: Boolean = false,
    val contactsRationaleSeen: Boolean = false,
    val locationRationaleSeen: Boolean = false,
    val bluetoothRationaleSeen: Boolean = false,
    val meshRelayActive: Boolean = false,
    val completedPublishSteps: Set<String> = emptySet()
)

class ReachMePreferences(private val context: Context) {
    private val dataStore = context.applicationContext.reachMeDataStore

    private object Keys {
        val ACCEPTED_TERMS = booleanPreferencesKey("accepted_privacy_and_terms")
        val ACCEPTED_VERSION = stringPreferencesKey("accepted_policy_version")
        val NOTIF_RATIONALE = booleanPreferencesKey("notif_rationale_seen")
        val CONTACTS_RATIONALE = booleanPreferencesKey("contacts_rationale_seen")
        val LOCATION_RATIONALE = booleanPreferencesKey("location_rationale_seen")
        val BLUETOOTH_RATIONALE = booleanPreferencesKey("bluetooth_rationale_seen")
        val MESH_ACTIVE = booleanPreferencesKey("mesh_relay_active")
        val PUBLISH_STEPS = androidx.datastore.preferences.core.stringSetPreferencesKey("completed_publish_steps")
    }

    val consentFlow: Flow<ConsentPreferences> = dataStore.data.map { prefs ->
        ConsentPreferences(
            acceptedPrivacyAndTerms = prefs[Keys.ACCEPTED_TERMS] ?: false,
            acceptedVersion = prefs[Keys.ACCEPTED_VERSION] ?: "",
            notificationsRationaleSeen = prefs[Keys.NOTIF_RATIONALE] ?: false,
            contactsRationaleSeen = prefs[Keys.CONTACTS_RATIONALE] ?: false,
            locationRationaleSeen = prefs[Keys.LOCATION_RATIONALE] ?: false,
            bluetoothRationaleSeen = prefs[Keys.BLUETOOTH_RATIONALE] ?: false,
            meshRelayActive = prefs[Keys.MESH_ACTIVE] ?: false,
            completedPublishSteps = prefs[Keys.PUBLISH_STEPS] ?: emptySet()
        )
    }

    suspend fun acceptConsent(version: String = UserProfile.PRIVACY_POLICY_VERSION) {
        dataStore.edit {
            it[Keys.ACCEPTED_TERMS] = true
            it[Keys.ACCEPTED_VERSION] = version
        }
    }

    suspend fun revokeConsent() {
        dataStore.edit {
            it[Keys.ACCEPTED_TERMS] = false
            it[Keys.ACCEPTED_VERSION] = ""
        }
    }

    suspend fun markRationaleSeen(permissionKey: String) {
        dataStore.edit {
            when (permissionKey) {
                "notifications" -> it[Keys.NOTIF_RATIONALE] = true
                "contacts" -> it[Keys.CONTACTS_RATIONALE] = true
                "location" -> it[Keys.LOCATION_RATIONALE] = true
                "bluetooth" -> it[Keys.BLUETOOTH_RATIONALE] = true
            }
        }
    }

    suspend fun setMeshRelayActive(active: Boolean) {
        dataStore.edit { it[Keys.MESH_ACTIVE] = active }
    }

    suspend fun togglePublishStep(stepId: String) {
        dataStore.edit { prefs ->
            val current = prefs[Keys.PUBLISH_STEPS] ?: emptySet()
            prefs[Keys.PUBLISH_STEPS] = if (stepId in current) current - stepId else current + stepId
        }
    }

    suspend fun clearAll() {
        dataStore.edit { it.clear() }
    }
}
