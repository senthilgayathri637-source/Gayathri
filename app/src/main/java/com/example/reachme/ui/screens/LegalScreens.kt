package com.example.reachme.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.RadioButtonUnchecked
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.reachme.ui.components.EmergencyDisclaimerBanner
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LegalDocumentScreen(
    title: String,
    sections: List<Pair<String, String>>,
    onBack: () -> Unit
) {
    BackHandler(onBack = onBack)
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(title, style = MaterialTheme.typography.titleLarge) },
                navigationIcon = {
                    IconButton(
                        onClick = onBack,
                        modifier = Modifier.testTag("legal_back_button")
                    ) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            horizontalAlignment = Alignment.CenterHorizontally,
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                EmergencyDisclaimerBanner(
                    modifier = Modifier.widthIn(max = 680.dp),
                    compact = true
                )
            }
            sections.forEach { (heading, body) ->
                item {
                    Card(
                        modifier = Modifier
                            .widthIn(max = 680.dp)
                            .fillMaxWidth(),
                        shape = RoundedCornerShape(18.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text(heading, style = MaterialTheme.typography.titleMedium)
                            Text(
                                text = body,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun ReachMePrivacyPolicyScreen(onBack: () -> Unit) {
    val dev = stringResource(R.string.reachme_developer_name)
    val email = stringResource(R.string.reachme_support_email)
    LegalDocumentScreen(
        title = "ReachMe Privacy Policy",
        onBack = onBack,
        sections = listOf(
            "1. Who We Are" to
                "ReachMe is operated by $dev. ReachMe is free for everyone—just create a profile to access trusted contacts, fallback alerts, situation modes, heartbeats, check-ins, and optional nearby Bluetooth relay. Contact: $email.",
            "2. Data ReachMe Collects" to
                "• Account info: Google Sign-In display name, email address, and Firebase Auth UID.\n• Trusted contacts: Names, phone numbers, relationship tags, and fallback order you enter or optionally select.\n• Check-ins & heartbeats: Short messages, situation mode, delivery status, and timestamps.\n• Optional location: Only if you explicitly opt in; foreground-only by default. Background location requires explicit SOS/family-safety consent.\n• Safety reports & blocks: Contact IDs, report reason, and optional details.",
            "3. Permissions We Do NOT Use" to
                "ReachMe NEVER requests READ_SMS, SEND_SMS, RECEIVE_SMS, READ_CALL_LOG, WRITE_CALL_LOG, PROCESS_OUTGOING_CALLS, or broad storage permissions. SMS and Voice fallback messages are sent exclusively by ReachMe's HTTPS backend (Twilio / MSG91).",
            "4. Security & Storage" to
                "All ReachMe network traffic uses TLS 1.2+ (cleartext HTTP disabled via network_security_config.xml). Check-in payloads stored by ReachMe are encrypted at rest with Android Keystore AES-256-GCM. Data is isolated strictly per user account under Firestore security rules.",
            "5. Offline & Queued Delivery" to
                "Messages sent to switched-off or offline phones are queued securely and are NOT delivered instantly. ReachMe displays honest queued delivery statuses.",
            "6. Account & Data Deletion" to
                "You can permanently delete your ReachMe account and all associated data anytime under Settings > \"Delete my ReachMe account\", or without installing the app on the public \"ReachMe - Delete Account\" web page (compliance/web/delete-account.html)."
        )
    )
}

@Composable
fun ReachMeTermsScreen(onBack: () -> Unit) {
    val dev = stringResource(R.string.reachme_developer_name)
    val email = stringResource(R.string.reachme_support_email)
    LegalDocumentScreen(
        title = "ReachMe Terms of Service",
        onBack = onBack,
        sections = listOf(
            "1. Emergency Disclaimer" to
                "ReachMe is not a replacement for official emergency services (such as 911, 112, or 999). If you are in immediate danger, contact your local emergency authority directly.",
            "2. Free Access & Service Description" to
                "Provided free by $dev, ReachMe offers trusted-contact fallback messaging, situation modes, heartbeats, check-ins, and optional Bluetooth nearby relay with no ads or subscriptions. Delivery to switched-off phones is queued and depends on carrier, device power, and network availability.",
            "3. Acceptable Use, Rate Limits & Reporting" to
                "You may not use ReachMe to harass, spam, stalk, or impersonate others. ReachMe enforces rate limits (5 alerts per minute per client) and provides in-app Block and Report tools for all contacts.",
            "4. Privacy & Opt-In Sharing" to
                "Location and status sharing are strictly opt-in and revocable anytime. You must obtain consent from people before adding them to your trusted-contact fallback chain.",
            "5. Termination & Deletion" to
                "You may stop using ReachMe and permanently delete your ReachMe account at any time in Settings or via the public ReachMe deletion web page. Support: $email."
        )
    )
}

private data class PublishStep(val id: String, val title: String, val detail: String)
private data class CopyableListingField(val id: String, val label: String, val content: String)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StoreComplianceScreen(
    onBack: () -> Unit,
    completedPublishSteps: Set<String> = emptySet(),
    onTogglePublishStep: (String) -> Unit = {},
    onShareInvite: (() -> Unit)? = null
) {
    BackHandler(onBack = onBack)
    val clipboard = LocalClipboardManager.current
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    val builtInChecks = remember {
        listOf(
            "Branding" to "Name \"ReachMe\" used everywhere (launcher, splash, login, profile, legal, notifications, store kit, deletion page).",
            "Free Profile Access" to "Zero paywalls, ads, or subscriptions. Users create a quick ReachMe profile to access every feature.",
            "No Restricted SMS / Call-Log Perms" to "Zero READ_SMS, SEND_SMS, RECEIVE_SMS, or CALL_LOG permissions in AndroidManifest.xml.",
            "Incremental Permission Rationales" to "Reason dialogs shown before Notifications, Contacts, Location, and Bluetooth. App works if declined.",
            "Foreground Service & Security" to "Typed connectedDevice service with visible notification + Stop button. TLS 1.2+ & AES-256-GCM storage.",
            "In-App & Web Account Deletion" to "Settings > \"Delete my ReachMe account\" wipes all user data + Auth record. Public HTML page in compliance/web/."
        )
    }

    val externalSteps = remember {
        listOf(
            PublishStep(
                "no_payment_profile",
                "Confirm Free / No Ads / No IAP (no payment profile)",
                "ReachMe has zero billing SDK, ads, or subscriptions. No Merchant / Payments Profile is needed to share a free app."
            ),
            PublishStep(
                "host_web",
                "Host the ReachMe website bundle ($0 free)",
                "Deploy compliance/web/ (landing page, APK download, Privacy, Terms & Delete Account) free on GitHub Pages or Firebase Hosting Spark."
            ),
            PublishStep(
                "export_apk",
                "Export the free Android APK",
                "Export the APK from AI Studio's Settings menu and drop it into compliance/web/downloads/reachme-latest.apk (or GitHub Releases)."
            ),
            PublishStep(
                "share_apk",
                "Share your ReachMe website link ($0)",
                "Replace https://reachme-safety.example with your live website URL so Invite to ReachMe sends people straight to your APK download page."
            ),
            PublishStep(
                "firebase_sha1",
                "Add your APK signing SHA-1 to Firebase",
                "Copy the signing SHA-1 into Firebase Console so Google Sign-In works for everyone who installs the APK."
            )
        )
    }

    val copyableFields = remember {
        listOf(
            CopyableListingField("title", "App Title (7 / 30 chars)", "ReachMe"),
            CopyableListingField(
                "short_desc",
                "Play Store Short Description (78 / 80 chars)",
                "Free trusted-contact check-ins, fallback alerts, heartbeats & offline relay."
            ),
            CopyableListingField(
                "full_desc",
                "Full Store Description",
                "ReachMe helps you stay connected with the people who matter—online or offline.\n\n" +
                    "ReachMe is free for everyone: sign in and create your ReachMe profile to unlock all features with no ads, no subscriptions, and no paywalls.\n\n" +
                    "• Trusted Contacts & Fallback Chain (Push, backend SMS/Voice, Nearby Mesh)\n" +
                    "• Situation Modes (Normal, Travel, Commute, Quiet, Emergency Prep)\n" +
                    "• Heartbeats & Quick Check-Ins with honest offline-queued status\n" +
                    "• Optional Bluetooth Nearby Mesh Relay with visible notification\n" +
                    "• Zero SMS/call-log permissions · TLS 1.2+ & AES-256-GCM protection\n" +
                    "• Block, Report, rate limits & instant in-app + web account deletion\n\n" +
                    "Disclaimer: ReachMe is not a replacement for official emergency services (911, 112, 999)."
            ),
            CopyableListingField(
                "keywords",
                "App Store Keywords (97 / 100 chars)",
                "reachme,check-in,heartbeat,trusted contacts,family safety,offline relay,fallback alert,beacon"
            ),
            CopyableListingField(
                "release_notes",
                "Release Notes (v1.0)",
                "Welcome to ReachMe 1.0! Free for everyone with a quick ReachMe profile—no ads or subscriptions. Includes trusted contacts fallback chain, situation modes, heartbeats, offline-queued check-ins, one-tap Invite sharing, and full Play/App Store privacy & deletion controls."
            )
        )
    }

    val doneCount = externalSteps.count { it.id in completedPublishSteps }
    val progress = if (externalSteps.isNotEmpty()) doneCount.toFloat() / externalSteps.size else 0f

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Publish & Compliance Hub", style = MaterialTheme.typography.titleLarge) },
                navigationIcon = {
                    IconButton(
                        onClick = onBack,
                        modifier = Modifier.testTag("legal_back_button")
                    ) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        },
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            horizontalAlignment = Alignment.CenterHorizontally,
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                EmergencyDisclaimerBanner(
                    modifier = Modifier.widthIn(max = 680.dp),
                    compact = true
                )
            }

            // Publish Progress Card
            item {
                Card(
                    modifier = Modifier
                        .widthIn(max = 680.dp)
                        .fillMaxWidth(),
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)
                ) {
                    Column(
                        modifier = Modifier.padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                "$0 Free Publish · No Payment Profile",
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onPrimaryContainer,
                                modifier = Modifier.weight(1f)
                            )
                            Text(
                                "$doneCount / ${externalSteps.size} done",
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.onPrimaryContainer
                            )
                        }
                        LinearProgressIndicator(
                            progress = { progress },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(8.dp)
                                .clip(RoundedCornerShape(4.dp))
                        )
                        Text(
                            "No merchant profile, billing SDK, or store fee is required for direct APK distribution. Check off each $0 step below.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.85f)
                        )
                        if (onShareInvite != null) {
                            Spacer(Modifier.height(4.dp))
                            FilledTonalButton(
                                onClick = onShareInvite,
                                modifier = Modifier.testTag("compliance_share_invite_button")
                            ) {
                                Icon(Icons.Rounded.Share, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.size(8.dp))
                                Text("Share ReachMe Invite")
                            }
                        }
                    }
                }
            }

            // Honest external payment-prompt explainer card
            item {
                Card(
                    modifier = Modifier
                        .widthIn(max = 680.dp)
                        .fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f)),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text("Seeing a payment prompt externally?", style = MaterialTheme.typography.titleSmall)
                        Text(
                            "ReachMe itself has no billing code or payment profile. Google Play does NOT require a Merchant/Payments Profile for free apps with no in-app purchases—leave monetization skipped. External developer account fees ($25 one-time on Google Play, $99/yr on Apple) belong to those stores and cannot be removed by code; use the $0 direct APK steps above to publish completely free.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            // Interactive $0 checklist
            item {
                Text(
                    "$0 Free Distribution Steps (Tap to Check Off)",
                    style = MaterialTheme.typography.titleMedium,
                    modifier = Modifier
                        .widthIn(max = 680.dp)
                        .fillMaxWidth()
                        .padding(top = 4.dp)
                )
            }
            items(externalSteps, key = { it.id }) { step ->
                val checked = step.id in completedPublishSteps
                Card(
                    modifier = Modifier
                        .widthIn(max = 680.dp)
                        .fillMaxWidth()
                        .clickable { onTogglePublishStep(step.id) }
                        .testTag("publish_step_${step.id}"),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = if (checked) {
                            MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.65f)
                        } else {
                            MaterialTheme.colorScheme.surface
                        }
                    ),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.Top,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Icon(
                            imageVector = if (checked) Icons.Rounded.CheckCircle else Icons.Rounded.RadioButtonUnchecked,
                            contentDescription = if (checked) "Completed" else "Pending",
                            tint = if (checked) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(22.dp)
                        )
                        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Text(step.title, style = MaterialTheme.typography.titleSmall)
                            Text(
                                step.detail,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }

            // Copy-Ready Store Listing Pack
            item {
                Text(
                    "Ready-to-Paste Store Listing Copy",
                    style = MaterialTheme.typography.titleMedium,
                    modifier = Modifier
                        .widthIn(max = 680.dp)
                        .fillMaxWidth()
                        .padding(top = 8.dp)
                )
            }
            items(copyableFields, key = { it.id }) { field ->
                Card(
                    modifier = Modifier
                        .widthIn(max = 680.dp)
                        .fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(field.label, style = MaterialTheme.typography.titleSmall, modifier = Modifier.weight(1f))
                            IconButton(
                                onClick = {
                                    clipboard.setText(AnnotatedString(field.content))
                                    scope.launch {
                                        snackbarHostState.showSnackbar("Copied ${field.label}")
                                    }
                                },
                                modifier = Modifier.testTag("copy_listing_${field.id}")
                            ) {
                                Icon(
                                    Icons.Rounded.ContentCopy,
                                    contentDescription = "Copy ${field.label}",
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        }
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = field.content,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(10.dp)
                            )
                        }
                    }
                }
            }

            // Built-In Compliance Verified
            item {
                Text(
                    "Already Built Into ReachMe",
                    style = MaterialTheme.typography.titleMedium,
                    modifier = Modifier
                        .widthIn(max = 680.dp)
                        .fillMaxWidth()
                        .padding(top = 8.dp)
                )
            }
            items(builtInChecks) { (heading, body) ->
                Card(
                    modifier = Modifier
                        .widthIn(max = 680.dp)
                        .fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text("✓ $heading", style = MaterialTheme.typography.titleSmall)
                        Text(
                            body,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }
    }
}
