package com.example.reachme.ui

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Contacts
import androidx.compose.material.icons.outlined.History
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.rounded.Bluetooth
import androidx.compose.material.icons.rounded.Contacts
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.credentials.CredentialManager
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.reachme.auth.signOutReachMe
import com.example.reachme.data.ReachMePreferences
import com.example.reachme.data.ReachMeRepository
import com.example.reachme.data.SituationMode
import com.example.reachme.data.UiState
import com.example.reachme.service.ReachMeMeshService
import com.example.reachme.ui.components.PermissionReasonDialog
import com.example.reachme.ui.screens.ActivityScreen
import com.example.reachme.ui.screens.AuthScreen
import com.example.reachme.ui.screens.ContactsScreen
import com.example.reachme.ui.screens.CreateProfileScreen
import com.example.reachme.ui.screens.HomeScreen
import com.example.reachme.ui.screens.ReachMePrivacyPolicyScreen
import com.example.reachme.ui.screens.ReachMeTermsScreen
import com.example.reachme.ui.screens.SettingsScreen
import com.example.reachme.ui.screens.SplashConsentScreen
import com.example.reachme.ui.screens.StoreComplianceScreen
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import kotlinx.coroutines.launch

private enum class TopDestination(
    val route: String,
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val testTag: String
) {
    HOME(ReachMeRoutes.ROUTE_HOME, "Home", Icons.Rounded.Home, Icons.Outlined.Home, "nav_home"),
    CONTACTS(ReachMeRoutes.ROUTE_CONTACTS, "Contacts", Icons.Rounded.Contacts, Icons.Outlined.Contacts, "nav_contacts"),
    ACTIVITY(ReachMeRoutes.ROUTE_ACTIVITY, "Activity", Icons.Rounded.History, Icons.Outlined.History, "nav_activity"),
    SETTINGS(ReachMeRoutes.ROUTE_SETTINGS, "Settings", Icons.Rounded.Settings, Icons.Outlined.Settings, "nav_settings")
}

private enum class PendingPermissionReason {
    NOTIFICATIONS, CONTACTS, LOCATION, BLUETOOTH
}

@Composable
fun ReachMeApp() {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val preferences = remember(context) { ReachMePreferences(context) }
    val consent by preferences.consentFlow.collectAsStateWithLifecycle(initialValue = null)

    var currentUser by remember { mutableStateOf(Firebase.auth.currentUser) }
    var standaloneDoc by remember { mutableStateOf<String?>(null) }

    DisposableEffect(Unit) {
        val listener = FirebaseAuth.AuthStateListener { auth ->
            currentUser = auth.currentUser
        }
        Firebase.auth.addAuthStateListener(listener)
        onDispose { Firebase.auth.removeAuthStateListener(listener) }
    }

    // Legal / compliance pages reachable before consent or login too
    when (standaloneDoc) {
        ReachMeRoutes.ROUTE_PRIVACY -> {
            ReachMePrivacyPolicyScreen(onBack = { standaloneDoc = null })
            return
        }
        ReachMeRoutes.ROUTE_TERMS -> {
            ReachMeTermsScreen(onBack = { standaloneDoc = null })
            return
        }
        ReachMeRoutes.ROUTE_COMPLIANCE -> {
            StoreComplianceScreen(
                onBack = { standaloneDoc = null },
                completedPublishSteps = consent?.completedPublishSteps.orEmpty(),
                onTogglePublishStep = { stepId ->
                    scope.launch { preferences.togglePublishStep(stepId) }
                },
                onShareInvite = { ReachMeShareHelper.shareInvite(context) }
            )
            return
        }
    }

    val loadedConsent = consent
    if (loadedConsent == null) {
        Box(modifier = Modifier.fillMaxSize())
        return
    }

    if (!loadedConsent.acceptedPrivacyAndTerms) {
        SplashConsentScreen(
            onAccept = { scope.launch { preferences.acceptConsent() } },
            onOpenPrivacy = { standaloneDoc = ReachMeRoutes.ROUTE_PRIVACY },
            onOpenTerms = { standaloneDoc = ReachMeRoutes.ROUTE_TERMS }
        )
        return
    }

    val signedInUser = currentUser
    if (signedInUser == null) {
        AuthScreen(
            onAuthSuccess = { currentUser = Firebase.auth.currentUser },
            onOpenPrivacy = { standaloneDoc = ReachMeRoutes.ROUTE_PRIVACY },
            onOpenTerms = { standaloneDoc = ReachMeRoutes.ROUTE_TERMS },
            onOpenCompliance = { standaloneDoc = ReachMeRoutes.ROUTE_COMPLIANCE }
        )
        return
    }

    val uid = signedInUser.uid
    key(uid) {
        val vm: ReachMeViewModel = viewModel(
            key = uid,
            factory = viewModelFactory {
                initializer {
                    ReachMeViewModel(
                        repository = ReachMeRepository(context),
                        preferences = preferences,
                        initialDisplayName = signedInUser.displayName ?: "",
                        accountEmail = signedInUser.email ?: ""
                    )
                }
            }
        )
        AuthenticatedReachMeShell(
            vm = vm,
            preferences = preferences,
            meshRelayActive = loadedConsent.meshRelayActive,
            completedPublishSteps = loadedConsent.completedPublishSteps,
            onSignedOut = {
                ReachMeMeshService.stop(context)
                currentUser = Firebase.auth.currentUser
            }
        )
    }
}

@Composable
private fun AuthenticatedReachMeShell(
    vm: ReachMeViewModel,
    preferences: ReachMePreferences,
    meshRelayActive: Boolean,
    completedPublishSteps: Set<String>,
    onSignedOut: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) { CredentialManager.create(context) }
    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route ?: ReachMeRoutes.ROUTE_HOME
    val snackbarHostState = remember { SnackbarHostState() }

    val profileState by vm.profileState.collectAsStateWithLifecycle()
    val contactsState by vm.contactsState.collectAsStateWithLifecycle()
    val checkInsState by vm.checkInsState.collectAsStateWithLifecycle()
    val reportsState by vm.reportsState.collectAsStateWithLifecycle()
    val statusBanner by vm.statusBanner.collectAsStateWithLifecycle()
    val isDeletingAccount by vm.isDeletingAccount.collectAsStateWithLifecycle()
    val isSavingProfile by vm.isSavingProfile.collectAsStateWithLifecycle()
    val needsProfileSetup by vm.needsProfileSetup.collectAsStateWithLifecycle()

    val profile = (profileState as? UiState.Success)?.data
    val contacts = (contactsState as? UiState.Success)?.data.orEmpty()
    val checkIns = (checkInsState as? UiState.Success)?.data.orEmpty()
    val reports = (reportsState as? UiState.Success)?.data.orEmpty()

    var pendingReason by remember { mutableStateOf<PendingPermissionReason?>(null) }

    fun hasPerm(perm: String): Boolean =
        ContextCompat.checkSelfPermission(context, perm) == PackageManager.PERMISSION_GRANTED

    var notifGranted by remember {
        mutableStateOf(
            Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU ||
                hasPerm(Manifest.permission.POST_NOTIFICATIONS)
        )
    }
    var contactsGranted by remember { mutableStateOf(hasPerm(Manifest.permission.READ_CONTACTS)) }
    var locationGranted by remember {
        mutableStateOf(
            hasPerm(Manifest.permission.ACCESS_COARSE_LOCATION) ||
                hasPerm(Manifest.permission.ACCESS_FINE_LOCATION)
        )
    }
    var bluetoothGranted by remember {
        mutableStateOf(
            Build.VERSION.SDK_INT < Build.VERSION_CODES.S ||
                (hasPerm(Manifest.permission.BLUETOOTH_SCAN) &&
                    hasPerm(Manifest.permission.BLUETOOTH_CONNECT))
        )
    }

    val notifLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        notifGranted = granted
        scope.launch {
            snackbarHostState.showSnackbar(
                if (granted) "ReachMe notifications enabled."
                else "Notifications declined. Check-ins still work in-app."
            )
        }
    }

    val contactsLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        contactsGranted = granted
        scope.launch {
            snackbarHostState.showSnackbar(
                if (granted) "Contacts access allowed for quick selection."
                else "Contacts declined. You can still add trusted contacts manually."
            )
        }
    }

    val locationLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { result ->
        val granted = result[Manifest.permission.ACCESS_COARSE_LOCATION] == true ||
            result[Manifest.permission.ACCESS_FINE_LOCATION] == true
        locationGranted = granted
        if (granted) {
            vm.updateLocationConsent(locationEnabled = true, sosBackgroundConsent = false)
        } else {
            scope.launch {
                snackbarHostState.showSnackbar("Location declined. ReachMe continues without location sharing.")
            }
        }
    }

    val bluetoothLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { result ->
        val granted = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            result[Manifest.permission.BLUETOOTH_SCAN] == true &&
                result[Manifest.permission.BLUETOOTH_CONNECT] == true
        } else {
            true
        }
        bluetoothGranted = granted
        if (granted) {
            vm.setMeshRelayActive(true)
            ReachMeMeshService.start(context)
            scope.launch {
                snackbarHostState.showSnackbar("ReachMe Nearby Mesh Relay started with visible notification.")
            }
        } else {
            scope.launch {
                snackbarHostState.showSnackbar("Bluetooth declined. Online & backend fallback channels remain active.")
            }
        }
    }

    LaunchedEffect(statusBanner) {
        statusBanner?.let { msg ->
            snackbarHostState.showSnackbar(msg)
            vm.clearBanner()
        }
    }

    if (needsProfileSetup == null) {
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = androidx.compose.ui.Alignment.Center
        ) {
            androidx.compose.material3.CircularProgressIndicator()
        }
        return
    }

    if (needsProfileSetup == true) {
        CreateProfileScreen(
            initialDisplayName = profile?.displayName?.ifBlank { vm.initialDisplayName } ?: vm.initialDisplayName,
            email = vm.accountEmail,
            initialMode = SituationMode.fromRaw(profile?.situationMode),
            isEditingExisting = false,
            isSaving = isSavingProfile,
            onSaveProfile = { name, mode -> vm.saveUserProfile(name, mode) }
        )
        return
    }

    val showChrome = currentRoute in TopDestination.entries.map { it.route }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val useRail = maxWidth >= 600.dp

        Scaffold(
            snackbarHost = { SnackbarHost(snackbarHostState) },
            bottomBar = {
                if (showChrome && !useRail) {
                    NavigationBar {
                        TopDestination.entries.forEach { dest ->
                            val selected = currentRoute == dest.route
                            NavigationBarItem(
                                selected = selected,
                                onClick = {
                                    navController.navigate(dest.route) {
                                        popUpTo(ReachMeRoutes.ROUTE_HOME) { saveState = true }
                                        launchSingleTop = true
                                        restoreState = true
                                    }
                                },
                                icon = {
                                    Icon(
                                        if (selected) dest.selectedIcon else dest.unselectedIcon,
                                        contentDescription = dest.label
                                    )
                                },
                                label = { Text(dest.label) },
                                modifier = Modifier.testTag(dest.testTag)
                            )
                        }
                    }
                }
            }
        ) { innerPadding ->
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                if (showChrome && useRail) {
                    NavigationRail {
                        TopDestination.entries.forEach { dest ->
                            val selected = currentRoute == dest.route
                            NavigationRailItem(
                                selected = selected,
                                onClick = {
                                    navController.navigate(dest.route) {
                                        popUpTo(ReachMeRoutes.ROUTE_HOME) { saveState = true }
                                        launchSingleTop = true
                                        restoreState = true
                                    }
                                },
                                icon = {
                                    Icon(
                                        if (selected) dest.selectedIcon else dest.unselectedIcon,
                                        contentDescription = dest.label
                                    )
                                },
                                label = { Text(dest.label) },
                                modifier = Modifier.testTag(dest.testTag)
                            )
                        }
                    }
                }

                NavHost(
                    navController = navController,
                    startDestination = ReachMeRoutes.ROUTE_HOME,
                    modifier = Modifier.weight(1f)
                ) {
                    composable(ReachMeRoutes.ROUTE_HOME) {
                        HomeScreen(
                            profile = profile,
                            contacts = contacts,
                            meshRelayActive = meshRelayActive,
                            onSelectMode = vm::selectSituationMode,
                            onSendHeartbeat = vm::sendHeartbeat,
                            onSendCheckIn = vm::sendCheckIn,
                            onToggleMeshRelay = { enabled ->
                                if (enabled) {
                                    if (bluetoothGranted) {
                                        vm.setMeshRelayActive(true)
                                        ReachMeMeshService.start(context)
                                    } else {
                                        pendingReason = PendingPermissionReason.BLUETOOTH
                                    }
                                } else {
                                    vm.setMeshRelayActive(false)
                                    ReachMeMeshService.stop(context)
                                }
                            },
                            onOpenContacts = {
                                navController.navigate(ReachMeRoutes.ROUTE_CONTACTS) {
                                    launchSingleTop = true
                                }
                            },
                            onRequestLocationPermission = {
                                if (locationGranted) {
                                    navController.navigate(ReachMeRoutes.ROUTE_SETTINGS) {
                                        launchSingleTop = true
                                    }
                                } else {
                                    pendingReason = PendingPermissionReason.LOCATION
                                }
                            },
                            onShareInvite = {
                                ReachMeShareHelper.shareInvite(context).onFailure { err ->
                                    scope.launch {
                                        snackbarHostState.showSnackbar(err.localizedMessage ?: "Unable to open share sheet.")
                                    }
                                }
                            }
                        )
                    }

                    composable(ReachMeRoutes.ROUTE_CONTACTS) {
                        ContactsScreen(
                            contacts = contacts,
                            onAddContact = vm::addTrustedContact,
                            onMovePriority = { idx, delta -> vm.moveContactPriority(contacts, idx, delta) },
                            onToggleBlock = vm::toggleBlockContact,
                            onDeleteContact = vm::deleteContact,
                            onReportContact = vm::reportContact,
                            onRequestContactsPermission = {
                                pendingReason = PendingPermissionReason.CONTACTS
                            }
                        )
                    }

                    composable(ReachMeRoutes.ROUTE_ACTIVITY) {
                        ActivityScreen(checkIns = checkIns, reports = reports)
                    }

                    composable(ReachMeRoutes.ROUTE_SETTINGS) {
                        SettingsScreen(
                            profile = profile,
                            notificationsGranted = notifGranted,
                            contactsGranted = contactsGranted,
                            locationGranted = locationGranted,
                            bluetoothGranted = bluetoothGranted,
                            isDeletingAccount = isDeletingAccount,
                            onRequestNotifications = {
                                pendingReason = PendingPermissionReason.NOTIFICATIONS
                            },
                            onRequestContacts = {
                                pendingReason = PendingPermissionReason.CONTACTS
                            },
                            onRequestLocation = {
                                pendingReason = PendingPermissionReason.LOCATION
                            },
                            onRequestBluetooth = {
                                pendingReason = PendingPermissionReason.BLUETOOTH
                            },
                            onUpdateLocationConsent = vm::updateLocationConsent,
                            onOpenPrivacy = { navController.navigate(ReachMeRoutes.ROUTE_PRIVACY) },
                            onOpenTerms = { navController.navigate(ReachMeRoutes.ROUTE_TERMS) },
                            onOpenCompliance = { navController.navigate(ReachMeRoutes.ROUTE_COMPLIANCE) },
                            onEditProfile = { navController.navigate(ReachMeRoutes.ROUTE_EDIT_PROFILE) },
                            onShareInvite = {
                                ReachMeShareHelper.shareInvite(context).onFailure { err ->
                                    scope.launch {
                                        snackbarHostState.showSnackbar(err.localizedMessage ?: "Unable to open share sheet.")
                                    }
                                }
                            },
                            onSignOut = {
                                ReachMeMeshService.stop(context)
                                signOutReachMe(credentialManager, scope, onSignedOut)
                            },
                            onDeleteAccountConfirmed = {
                                ReachMeMeshService.stop(context)
                                vm.deleteMyReachMeAccount {
                                    signOutReachMe(credentialManager, scope, onSignedOut)
                                }
                            }
                        )
                    }

                    composable(ReachMeRoutes.ROUTE_EDIT_PROFILE) {
                        CreateProfileScreen(
                            initialDisplayName = profile?.displayName?.ifBlank { vm.initialDisplayName } ?: vm.initialDisplayName,
                            email = vm.accountEmail,
                            initialMode = SituationMode.fromRaw(profile?.situationMode),
                            isEditingExisting = true,
                            isSaving = isSavingProfile,
                            onSaveProfile = { name, mode ->
                                vm.saveUserProfile(name, mode) {
                                    navController.popBackStack()
                                }
                            },
                            onCancel = { navController.popBackStack() }
                        )
                    }

                    composable(ReachMeRoutes.ROUTE_PRIVACY) {
                        ReachMePrivacyPolicyScreen(onBack = { navController.popBackStack() })
                    }
                    composable(ReachMeRoutes.ROUTE_TERMS) {
                        ReachMeTermsScreen(onBack = { navController.popBackStack() })
                    }
                    composable(ReachMeRoutes.ROUTE_COMPLIANCE) {
                        StoreComplianceScreen(
                            onBack = { navController.popBackStack() },
                            completedPublishSteps = completedPublishSteps,
                            onTogglePublishStep = { stepId ->
                                scope.launch { preferences.togglePublishStep(stepId) }
                            },
                            onShareInvite = {
                                ReachMeShareHelper.shareInvite(context).onFailure { err ->
                                    scope.launch {
                                        snackbarHostState.showSnackbar(err.localizedMessage ?: "Unable to open share sheet.")
                                    }
                                }
                            }
                        )
                    }
                }
            }
        }
    }

    pendingReason?.let { reason ->
        when (reason) {
            PendingPermissionReason.NOTIFICATIONS -> PermissionReasonDialog(
                icon = Icons.Rounded.Notifications,
                title = "Allow ReachMe Notifications",
                reason = "ReachMe uses high-priority notifications to deliver urgent check-in alerts, heartbeat reminders, and fallback status updates.",
                onConfirm = {
                    pendingReason = null
                    vm.markPermissionRationaleSeen("notifications")
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                        notifLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                    } else {
                        notifGranted = true
                    }
                },
                onDismiss = { pendingReason = null }
            )

            PendingPermissionReason.CONTACTS -> PermissionReasonDialog(
                icon = Icons.Rounded.Contacts,
                title = "Optional Contacts Access",
                reason = "ReachMe can read your contacts only when you choose to pick trusted contacts quickly. ReachMe never uploads your entire address book.",
                onConfirm = {
                    pendingReason = null
                    vm.markPermissionRationaleSeen("contacts")
                    contactsLauncher.launch(Manifest.permission.READ_CONTACTS)
                },
                onDismiss = { pendingReason = null }
            )

            PendingPermissionReason.LOCATION -> PermissionReasonDialog(
                icon = Icons.Rounded.LocationOn,
                title = "Opt-In Foreground Location",
                reason = "ReachMe attaches your approximate location only when you opt into location sharing and send a check-in. Background location stays off unless you explicitly enable SOS/family-safety.",
                onConfirm = {
                    pendingReason = null
                    vm.markPermissionRationaleSeen("location")
                    locationLauncher.launch(
                        arrayOf(
                            Manifest.permission.ACCESS_COARSE_LOCATION,
                            Manifest.permission.ACCESS_FINE_LOCATION
                        )
                    )
                },
                onDismiss = { pendingReason = null }
            )

            PendingPermissionReason.BLUETOOTH -> PermissionReasonDialog(
                icon = Icons.Rounded.Bluetooth,
                title = "Nearby Mesh Bluetooth",
                reason = "ReachMe uses Bluetooth strictly for nearby encrypted message relay when cellular or Wi-Fi is unavailable. ReachMe sets neverForLocation so Bluetooth is never used to infer location.",
                onConfirm = {
                    pendingReason = null
                    vm.markPermissionRationaleSeen("bluetooth")
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                        bluetoothLauncher.launch(
                            arrayOf(
                                Manifest.permission.BLUETOOTH_SCAN,
                                Manifest.permission.BLUETOOTH_CONNECT,
                                Manifest.permission.BLUETOOTH_ADVERTISE
                            )
                        )
                    } else {
                        bluetoothGranted = true
                        vm.setMeshRelayActive(true)
                        ReachMeMeshService.start(context)
                    }
                },
                onDismiss = { pendingReason = null }
            )
        }
    }
}
