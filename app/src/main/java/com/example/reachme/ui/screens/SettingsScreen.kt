package com.example.reachme.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.rounded.Logout
import androidx.compose.material.icons.rounded.Bluetooth
import androidx.compose.material.icons.rounded.Contacts
import androidx.compose.material.icons.rounded.DeleteForever
import androidx.compose.material.icons.rounded.Description
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Policy
import androidx.compose.material.icons.rounded.PrivacyTip
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.reachme.data.UserProfile
import com.example.reachme.ui.components.EmergencyDisclaimerBanner

@Composable
fun SettingsScreen(
    profile: UserProfile?,
    notificationsGranted: Boolean,
    contactsGranted: Boolean,
    locationGranted: Boolean,
    bluetoothGranted: Boolean,
    isDeletingAccount: Boolean,
    onRequestNotifications: () -> Unit,
    onRequestContacts: () -> Unit,
    onRequestLocation: () -> Unit,
    onRequestBluetooth: () -> Unit,
    onUpdateLocationConsent: (Boolean, Boolean) -> Unit,
    onOpenPrivacy: () -> Unit,
    onOpenTerms: () -> Unit,
    onOpenCompliance: () -> Unit,
    onEditProfile: () -> Unit,
    onShareInvite: () -> Unit,
    onSignOut: () -> Unit,
    onDeleteAccountConfirmed: () -> Unit
) {
    var showSosConsentDialog by remember { mutableStateOf(false) }
    var showDeleteStepOne by remember { mutableStateOf(false) }
    var showDeleteStepTwo by remember { mutableStateOf(false) }
    var deleteConfirmInput by remember { mutableStateOf("") }

    val locationSharingOn = profile?.locationSharingEnabled == true
    val sosBackgroundOn = profile?.sosBackgroundConsent == true

    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        LazyColumn(
            modifier = Modifier
                .widthIn(max = 680.dp)
                .fillMaxSize(),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text("Settings & Privacy", style = MaterialTheme.typography.headlineMedium)
                    Text(
                        text = profile?.email?.ifBlank { "Signed in to ReachMe" } ?: "Signed in to ReachMe",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            item {
                EmergencyDisclaimerBanner(compact = true)
            }

            // Location & SOS Consent Card
            item {
                Card(
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Text("Location & Status Sharing (Opt-In)", style = MaterialTheme.typography.titleMedium)
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text("Foreground Location Sharing", style = MaterialTheme.typography.titleSmall)
                                Text(
                                    "Only included in check-ins while ReachMe is open. Revocable anytime.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Switch(
                                checked = locationSharingOn,
                                onCheckedChange = { enabled ->
                                    if (enabled && !locationGranted) {
                                        onRequestLocation()
                                    } else {
                                        onUpdateLocationConsent(enabled, false)
                                    }
                                },
                                modifier = Modifier.testTag("settings_location_switch")
                            )
                        }
                        HorizontalDivider()
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text("SOS / Family-Safety Background Consent", style = MaterialTheme.typography.titleSmall)
                                Text(
                                    "Off by default. Requires explicit consent; base Android manifest omits ACCESS_BACKGROUND_LOCATION until Play declaration.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Switch(
                                checked = sosBackgroundOn,
                                enabled = locationSharingOn,
                                onCheckedChange = { enable ->
                                    if (enable) showSosConsentDialog = true
                                    else onUpdateLocationConsent(locationSharingOn, false)
                                },
                                modifier = Modifier.testTag("settings_sos_bg_switch")
                            )
                        }
                    }
                }
            }

            // Incremental Permissions Center
            item {
                Card(
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(vertical = 8.dp)
                    ) {
                        Text(
                            text = "Optional Permissions (App works if declined)",
                            style = MaterialTheme.typography.titleMedium,
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
                        )
                        PermissionRow(
                            icon = Icons.Rounded.Notifications,
                            title = "Notifications",
                            granted = notificationsGranted,
                            onClick = onRequestNotifications
                        )
                        PermissionRow(
                            icon = Icons.Rounded.Contacts,
                            title = "Contacts",
                            granted = contactsGranted,
                            onClick = onRequestContacts
                        )
                        PermissionRow(
                            icon = Icons.Rounded.LocationOn,
                            title = "Location (Foreground)",
                            granted = locationGranted,
                            onClick = onRequestLocation
                        )
                        PermissionRow(
                            icon = Icons.Rounded.Bluetooth,
                            title = "Bluetooth (Nearby Mesh)",
                            granted = bluetoothGranted,
                            onClick = onRequestBluetooth
                        )
                    }
                }
            }

            // Legal, Security & Store Compliance
            item {
                Card(
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(vertical = 6.dp)) {
                        SettingsNavRow(
                            icon = Icons.Rounded.Lock,
                            title = "Security & Encryption",
                            subtitle = stringResource(R.string.reachme_encryption_notice),
                            onClick = onOpenCompliance,
                            testTag = "settings_security_row"
                        )
                        HorizontalDivider()
                        SettingsNavRow(
                            icon = Icons.Rounded.PrivacyTip,
                            title = "ReachMe Privacy Policy",
                            subtitle = "Version ${UserProfile.PRIVACY_POLICY_VERSION} · Public link & in-app copy",
                            onClick = onOpenPrivacy,
                            testTag = "settings_privacy_row"
                        )
                        HorizontalDivider()
                        SettingsNavRow(
                            icon = Icons.Rounded.Description,
                            title = "ReachMe Terms of Service",
                            subtitle = "Rules, rate limits & emergency disclaimer",
                            onClick = onOpenTerms,
                            testTag = "settings_terms_row"
                        )
                        HorizontalDivider()
                        SettingsNavRow(
                            icon = Icons.Rounded.Policy,
                            title = stringResource(R.string.reachme_compliance_center),
                            subtitle = "Play Console, App Store Connect, Data Safety & Deletion URL",
                            onClick = onOpenCompliance,
                            testTag = "settings_compliance_row"
                        )
                    }
                }
            }

            // Account Actions (Sign Out + Delete my ReachMe account)
            item {
                Card(
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.error.copy(alpha = 0.35f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text("Account", style = MaterialTheme.typography.titleMedium)
                        Text(
                            text = "All ReachMe features are free for everyone with a profile—no subscription required.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.secondary
                        )
                        OutlinedButton(
                            onClick = onEditProfile,
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(50.dp)
                                .testTag("edit_profile_button")
                        ) {
                            Icon(Icons.Rounded.Person, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.size(8.dp))
                            Text("Edit ReachMe Profile")
                        }
                        OutlinedButton(
                            onClick = onShareInvite,
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(50.dp)
                                .testTag("settings_share_invite_button")
                        ) {
                            Icon(Icons.Rounded.Share, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.size(8.dp))
                            Text("Invite to ReachMe (Free)")
                        }
                        OutlinedButton(
                            onClick = onSignOut,
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(50.dp)
                                .testTag("sign_out_button")
                        ) {
                            Icon(Icons.AutoMirrored.Rounded.Logout, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.size(8.dp))
                            Text("Sign out of ReachMe")
                        }

                        Button(
                            onClick = { showDeleteStepOne = true },
                            enabled = !isDeletingAccount,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = MaterialTheme.colorScheme.error,
                                contentColor = MaterialTheme.colorScheme.onError
                            ),
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(52.dp)
                                .testTag("delete_account_button")
                        ) {
                            if (isDeletingAccount) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(20.dp),
                                    color = MaterialTheme.colorScheme.onError,
                                    strokeWidth = 2.dp
                                )
                            } else {
                                Icon(Icons.Rounded.DeleteForever, contentDescription = null, modifier = Modifier.size(20.dp))
                                Spacer(Modifier.size(8.dp))
                                Text(stringResource(R.string.reachme_delete_account_label))
                            }
                        }
                        Text(
                            text = "You can also request deletion without installing the app at the public \"ReachMe - Delete Account\" web page included in compliance/web/delete-account.html.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }
    }

    if (showSosConsentDialog) {
        AlertDialog(
            onDismissRequest = { showSosConsentDialog = false },
            title = { Text("SOS / Family-Safety Location Consent") },
            text = {
                Text(
                    "ReachMe only enables background location if you explicitly opt in for SOS or family-safety monitoring. This version keeps location foreground-only by default and does not claim background GPS tracking without your Play Console declaration. Record your opt-in preference now?"
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        showSosConsentDialog = false
                        onUpdateLocationConsent(true, true)
                    }
                ) {
                    Text("I Consent")
                }
            },
            dismissButton = {
                TextButton(onClick = { showSosConsentDialog = false }) { Text("Keep Off") }
            }
        )
    }

    if (showDeleteStepOne) {
        AlertDialog(
            onDismissRequest = { showDeleteStepOne = false },
            icon = {
                Icon(
                    Icons.Rounded.DeleteForever,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.error
                )
            },
            title = { Text(stringResource(R.string.reachme_delete_account_label)) },
            text = { Text(stringResource(R.string.reachme_delete_account_warning)) },
            confirmButton = {
                Button(
                    onClick = {
                        showDeleteStepOne = false
                        deleteConfirmInput = ""
                        showDeleteStepTwo = true
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error),
                    modifier = Modifier.testTag("delete_account_step1_confirm")
                ) {
                    Text("Continue")
                }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteStepOne = false }) { Text("Cancel") }
            }
        )
    }

    if (showDeleteStepTwo) {
        AlertDialog(
            onDismissRequest = { showDeleteStepTwo = false },
            title = { Text("Confirm permanent deletion") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("Type DELETE to permanently erase your ReachMe account and all associated data.")
                    OutlinedTextField(
                        value = deleteConfirmInput,
                        onValueChange = { deleteConfirmInput = it },
                        label = { Text("Type DELETE") },
                        singleLine = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("delete_account_confirm_input")
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        showDeleteStepTwo = false
                        onDeleteAccountConfirmed()
                    },
                    enabled = deleteConfirmInput.trim().equals("DELETE", ignoreCase = true),
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error),
                    modifier = Modifier.testTag("delete_account_final_confirm")
                ) {
                    Text("Delete Forever")
                }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteStepTwo = false }) { Text("Cancel") }
            }
        )
    }
}

@Composable
private fun PermissionRow(
    icon: ImageVector,
    title: String,
    granted: Boolean,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Icon(icon, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
            Text(title, style = MaterialTheme.typography.bodyLarge)
        }
        Text(
            text = if (granted) "Allowed" else "Review",
            style = MaterialTheme.typography.labelLarge,
            color = if (granted) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.primary
        )
    }
}

@Composable
private fun SettingsNavRow(
    icon: ImageVector,
    title: String,
    subtitle: String,
    onClick: () -> Unit,
    testTag: String
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 14.dp)
            .testTag(testTag),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Icon(icon, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
        Column(modifier = Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.titleSmall)
            Text(
                subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        Icon(
            Icons.AutoMirrored.Rounded.KeyboardArrowRight,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}
