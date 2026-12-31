package com.example.reachme.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Bluetooth
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.PhoneInTalk
import androidx.compose.material.icons.rounded.Send
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.Sms
import androidx.compose.material.icons.rounded.WifiOff
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.reachme.data.ReachMeChannel
import com.example.reachme.data.SituationMode
import com.example.reachme.data.TrustedContact
import com.example.reachme.data.UserProfile
import com.example.reachme.ui.components.EmergencyDisclaimerBanner
import com.example.reachme.ui.components.QueuedDeliveryNotice
import com.example.reachme.ui.components.ReachMeLogoMark
import com.example.reachme.ui.components.SecurityBadgeRow
import java.text.DateFormat
import java.util.Date

@Composable
fun HomeScreen(
    profile: UserProfile?,
    contacts: List<TrustedContact>,
    meshRelayActive: Boolean,
    onSelectMode: (SituationMode) -> Unit,
    onSendHeartbeat: (SituationMode, Boolean, String?) -> Unit,
    onSendCheckIn: (String, SituationMode, ReachMeChannel, Boolean, Boolean, String?) -> Unit,
    onToggleMeshRelay: (Boolean) -> Unit,
    onOpenContacts: () -> Unit,
    onRequestLocationPermission: () -> Unit,
    onShareInvite: () -> Unit
) {
    val activeMode = SituationMode.fromRaw(profile?.situationMode)
    val locationEnabled = profile?.locationSharingEnabled == true
    var messageText by remember { mutableStateOf("I'm safe and checking in via ReachMe.") }
    var selectedChannel by remember { mutableStateOf(ReachMeChannel.PUSH) }
    var recipientOffline by remember { mutableStateOf(false) }

    val pulseTransition = rememberInfiniteTransition(label = "heartbeat_pulse")
    val pulseRadius by pulseTransition.animateFloat(
        initialValue = 0.65f,
        targetValue = 1.0f,
        animationSpec = infiniteRepeatable(
            animation = tween(1800, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "pulse_radius"
    )
    val pulseAlpha by pulseTransition.animateFloat(
        initialValue = 0.45f,
        targetValue = 0f,
        animationSpec = infiniteRepeatable(
            animation = tween(1800, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "pulse_alpha"
    )

    val lastHeartbeatLabel = remember(profile?.lastHeartbeatAt) {
        val date: Date? = profile?.lastHeartbeatAt?.toDate()
        if (date != null) DateFormat.getTimeInstance(DateFormat.SHORT).format(date) else "Not sent yet"
    }

    val activeContacts = remember(contacts) {
        contacts.filter { !it.blocked }.sortedBy { it.priorityOrder }
    }

    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        LazyColumn(
            modifier = Modifier
                .widthIn(max = 680.dp)
                .fillMaxSize(),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        ReachMeLogoMark(size = 40.dp)
                        Column {
                            Text(
                                text = "ReachMe",
                                style = MaterialTheme.typography.headlineMedium
                            )
                            Text(
                                text = "Hi, ${profile?.displayName?.ifBlank { "there" } ?: "there"} · ${activeMode.label} mode",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        SecurityBadgeRow()
                        androidx.compose.material3.IconButton(
                            onClick = onShareInvite,
                            modifier = Modifier.testTag("home_share_invite_button")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Share,
                                contentDescription = "Invite friends to ReachMe",
                                tint = MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                }
            }

            item {
                EmergencyDisclaimerBanner(compact = true)
            }

            // Heartbeat Status Hero Card
            item {
                Card(
                    shape = RoundedCornerShape(24.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primary),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(20.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        val ringColor = MaterialTheme.colorScheme.primaryContainer
                        Box(
                            modifier = Modifier.size(76.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Canvas(modifier = Modifier.fillMaxSize()) {
                                val r = size.minDimension / 2f
                                drawCircle(
                                    color = ringColor.copy(alpha = pulseAlpha),
                                    radius = r * pulseRadius,
                                    style = Stroke(width = 4.dp.toPx())
                                )
                                drawCircle(
                                    color = ringColor.copy(alpha = 0.25f),
                                    radius = r * 0.65f
                                )
                            }
                            Icon(
                                imageVector = Icons.Rounded.Favorite,
                                contentDescription = "ReachMe heartbeat status",
                                tint = ringColor,
                                modifier = Modifier.size(28.dp)
                            )
                        }
                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Text(
                                text = "Heartbeat · ${activeMode.defaultIntervalMinutes}m cadence",
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onPrimary
                            )
                            Text(
                                text = "Last beat: $lastHeartbeatLabel",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.85f)
                            )
                            Spacer(Modifier.height(4.dp))
                            Surface(
                                onClick = {
                                    onSendHeartbeat(
                                        activeMode,
                                        locationEnabled,
                                        if (locationEnabled) "Foreground location opted in" else null
                                    )
                                },
                                shape = RoundedCornerShape(12.dp),
                                color = MaterialTheme.colorScheme.primaryContainer,
                                modifier = Modifier.testTag("send_heartbeat_button")
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Icon(
                                        Icons.Rounded.CheckCircle,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.onPrimaryContainer,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Text(
                                        text = "Tap Heartbeat",
                                        style = MaterialTheme.typography.labelLarge,
                                        color = MaterialTheme.colorScheme.onPrimaryContainer
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Situation Modes
            item {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Situation Modes", style = MaterialTheme.typography.titleMedium)
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        SituationMode.entries.forEach { mode ->
                            FilterChip(
                                selected = activeMode == mode,
                                onClick = { onSelectMode(mode) },
                                label = { Text(mode.label) },
                                modifier = Modifier.testTag("situation_mode_${mode.name.lowercase()}")
                            )
                        }
                    }
                    Text(
                        text = activeMode.shortHint,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            // Quick Check-In Composer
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
                        Text("Send ReachMe Check-In", style = MaterialTheme.typography.titleMedium)
                        OutlinedTextField(
                            value = messageText,
                            onValueChange = { if (it.length <= 400) messageText = it },
                            label = { Text("Message to trusted contacts") },
                            maxLines = 3,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("checkin_message_input")
                        )

                        Text(
                            text = "Delivery channel",
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            ReachMeChannel.entries.forEach { channel ->
                                val icon = when (channel) {
                                    ReachMeChannel.PUSH -> Icons.Rounded.NotificationsActive
                                    ReachMeChannel.SMS -> Icons.Rounded.Sms
                                    ReachMeChannel.VOICE -> Icons.Rounded.PhoneInTalk
                                    ReachMeChannel.MESH -> Icons.Rounded.Bluetooth
                                }
                                FilterChip(
                                    selected = selectedChannel == channel,
                                    onClick = { selectedChannel = channel },
                                    leadingIcon = { Icon(icon, contentDescription = null, modifier = Modifier.size(16.dp)) },
                                    label = { Text(channel.label) },
                                    modifier = Modifier.testTag("channel_chip_${channel.name.lowercase()}")
                                )
                            }
                        }

                        Text(
                            text = selectedChannel.backendNote,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                modifier = Modifier.weight(1f)
                            ) {
                                Icon(
                                    Icons.Rounded.WifiOff,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.tertiary,
                                    modifier = Modifier.size(18.dp)
                                )
                                Text(
                                    "Recipient phone switched off / offline",
                                    style = MaterialTheme.typography.bodySmall
                                )
                            }
                            Switch(
                                checked = recipientOffline,
                                onCheckedChange = { recipientOffline = it },
                                modifier = Modifier.testTag("offline_recipient_switch")
                            )
                        }

                        AnimatedVisibility(visible = recipientOffline || selectedChannel == ReachMeChannel.SMS || selectedChannel == ReachMeChannel.VOICE) {
                            QueuedDeliveryNotice()
                        }

                        Button(
                            onClick = {
                                onSendCheckIn(
                                    messageText,
                                    activeMode,
                                    selectedChannel,
                                    recipientOffline,
                                    locationEnabled,
                                    if (locationEnabled) "Opted-in foreground location" else null
                                )
                            },
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(50.dp)
                                .testTag("send_checkin_button")
                        ) {
                            Icon(Icons.Rounded.Send, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.size(8.dp))
                            Text("Send Check-In")
                        }
                    }
                }
            }

            // Fallback Chain Preview
            item {
                Card(
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text("Fallback Chain", style = MaterialTheme.typography.titleMedium)
                            TextButton(
                                onClick = onOpenContacts,
                                modifier = Modifier.testTag("manage_contacts_button")
                            ) {
                                Text("Manage (${activeContacts.size})")
                            }
                        }
                        if (activeContacts.isEmpty()) {
                            Text(
                                text = "Add trusted contacts to build your Push → SMS (Backend) → Voice (Backend) → Nearby Mesh fallback chain.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        } else {
                            activeContacts.take(3).forEachIndexed { idx, contact ->
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    Surface(
                                        shape = RoundedCornerShape(8.dp),
                                        color = MaterialTheme.colorScheme.secondaryContainer
                                    ) {
                                        Text(
                                            text = "#${idx + 1}",
                                            style = MaterialTheme.typography.labelMedium,
                                            color = MaterialTheme.colorScheme.onSecondaryContainer,
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                        )
                                    }
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = contact.name,
                                            style = MaterialTheme.typography.titleSmall,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Text(
                                            text = contact.channels.joinToString(" → ") { ReachMeChannel.fromRaw(it).label },
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Nearby Mesh Relay + Opt-In Location cards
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
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                                modifier = Modifier.weight(1f)
                            ) {
                                Icon(
                                    Icons.Rounded.Bluetooth,
                                    contentDescription = null,
                                    tint = if (meshRelayActive) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Column {
                                    Text("Nearby Mesh Relay", style = MaterialTheme.typography.titleSmall)
                                    Text(
                                        if (meshRelayActive) "Foreground notification active (connectedDevice)" else "Off · starts only when you toggle on",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                            Switch(
                                checked = meshRelayActive,
                                onCheckedChange = onToggleMeshRelay,
                                modifier = Modifier.testTag("mesh_relay_switch")
                            )
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                                modifier = Modifier.weight(1f)
                            ) {
                                Icon(
                                    Icons.Rounded.LocationOn,
                                    contentDescription = null,
                                    tint = if (locationEnabled) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Column {
                                    Text("Location Sharing", style = MaterialTheme.typography.titleSmall)
                                    Text(
                                        if (locationEnabled) "Opted in (revocable anytime)" else "Off by default · optional",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                            TextButton(
                                onClick = onRequestLocationPermission,
                                modifier = Modifier.testTag("home_location_optin_button")
                            ) {
                                Text(if (locationEnabled) "Manage" else "Opt In")
                            }
                        }
                    }
                }
            }
        }
    }
}
