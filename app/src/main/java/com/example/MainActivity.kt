package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.credentials.CredentialManager
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.auth.performSignOut
import com.example.data.ControlPrefs
import com.example.data.CrystalValleyRepository
import com.example.data.UiState
import com.example.game.CrystalValleyGameScreen
import com.example.ui.components.CrystalGlowButton
import com.example.ui.components.CrystalValleyBackdrop
import com.example.ui.components.GlassCard
import com.example.ui.screens.AboutDialog
import com.example.ui.screens.AuthScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.HowToPlayDialog
import com.example.ui.screens.LeaderboardDialog
import com.example.ui.screens.LogoutConfirmDialog
import com.example.ui.screens.PrivacyPolicyDialog
import com.example.ui.screens.ProfileDialog
import com.example.ui.screens.SettingsDialog
import com.example.ui.screens.TermsDialog
import com.example.ui.screens.UsernameSetupScreen
import com.example.ui.theme.CrystalCyan
import com.example.ui.theme.CrystalValleyTheme
import com.example.ui.theme.FrostWhite
import com.example.ui.theme.MistText
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            CrystalValleyTheme {
                CrystalValleyApp()
            }
        }
    }
}

@Composable
private fun CrystalValleyApp() {
    var currentUser by remember { mutableStateOf(Firebase.auth.currentUser) }
    var showPrivacy by remember { mutableStateOf(false) }
    var showTerms by remember { mutableStateOf(false) }

    DisposableEffect(Unit) {
        val listener = FirebaseAuth.AuthStateListener { auth ->
            currentUser = auth.currentUser
        }
        Firebase.auth.addAuthStateListener(listener)
        onDispose { Firebase.auth.removeAuthStateListener(listener) }
    }

    val user = currentUser
    if (user == null) {
        AuthScreen(
            onAuthSuccess = { currentUser = Firebase.auth.currentUser },
            onShowPrivacy = { showPrivacy = true },
            onShowTerms = { showTerms = true }
        )
    } else {
        key(user.uid) {
            AuthenticatedCrystalValley(
                uid = user.uid,
                email = user.email.orEmpty(),
                onShowPrivacy = { showPrivacy = true },
                onShowTerms = { showTerms = true },
                onSignedOut = { currentUser = null }
            )
        }
    }

    if (showPrivacy) {
        PrivacyPolicyDialog(onDismiss = { showPrivacy = false })
    }
    if (showTerms) {
        TermsDialog(onDismiss = { showTerms = false })
    }
}

@Composable
private fun AuthenticatedCrystalValley(
    uid: String,
    email: String,
    onShowPrivacy: () -> Unit,
    onShowTerms: () -> Unit,
    onSignedOut: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember { CredentialManager.create(context) }
    val repository = remember(context) { CrystalValleyRepository(context) }

    val vm: CrystalValleyViewModel = viewModel(
        key = uid,
        factory = viewModelFactory {
            initializer { CrystalValleyViewModel(uid = uid, repository = repository) }
        }
    )

    val profileState by vm.profileState.collectAsStateWithLifecycle()
    val leaderboardState by vm.leaderboardState.collectAsStateWithLifecycle()
    val usernameCheckState by vm.usernameCheckState.collectAsStateWithLifecycle()
    val isSaving by vm.isSaving.collectAsStateWithLifecycle()
    val syncStatus by vm.syncStatus.collectAsStateWithLifecycle()
    val statusMessage by vm.statusMessage.collectAsStateWithLifecycle()
    val formError by vm.formError.collectAsStateWithLifecycle()

    var isPlaying by remember { mutableStateOf(false) }
    var launchMultiplayer by remember { mutableStateOf(false) }
    var controlMode by remember(context) { mutableStateOf(ControlPrefs.getControlMode(context)) }
    var showProfile by remember { mutableStateOf(false) }
    var showSettings by remember { mutableStateOf(false) }
    var showLeaderboard by remember { mutableStateOf(false) }
    var showHowToPlay by remember { mutableStateOf(false) }
    var showAbout by remember { mutableStateOf(false) }
    var showLogoutConfirm by remember { mutableStateOf(false) }

    val snackbarHostState = remember { SnackbarHostState() }
    LaunchedEffect(statusMessage) {
        val msg = statusMessage ?: return@LaunchedEffect
        snackbarHostState.showSnackbar(msg)
        vm.clearStatusMessage()
    }

    fun executeSignOut() {
        showLogoutConfirm = false
        showProfile = false
        showSettings = false
        isPlaying = false
        performSignOut(
            credentialManager = credentialManager,
            scope = scope,
            onComplete = onSignedOut
        )
    }

    val currentRoute = when (val s = profileState) {
        UiState.Loading -> "loading"
        is UiState.Error -> "error"
        is UiState.Success -> when {
            s.data == null -> "setup"
            isPlaying -> "playing"
            else -> "home"
        }
    }

    Scaffold(
        snackbarHost = {
            SnackbarHost(
                hostState = snackbarHostState,
                modifier = Modifier.safeDrawingPadding()
            )
        },
        containerColor = MaterialTheme.colorScheme.background
    ) { _ ->
        AnimatedContent(
            targetState = currentRoute,
            transitionSpec = { fadeIn() togetherWith fadeOut() },
            label = "app_screen_transition"
        ) { route ->
            when (route) {
                "loading" -> CrystalValleyBackdrop {
                    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            CircularProgressIndicator(color = CrystalCyan)
                            Spacer(Modifier.height(14.dp))
                            Text(
                                text = "Loading your Crystal Valley account…",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MistText
                            )
                        }
                    }
                }

                "error" -> {
                    val errorMsg = (profileState as? UiState.Error)?.message ?: "Connection error."
                    CrystalValleyBackdrop {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(24.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            GlassCard {
                                Text(
                                    text = "Connection Issue",
                                    style = MaterialTheme.typography.headlineMedium,
                                    color = FrostWhite,
                                    textAlign = TextAlign.Center
                                )
                                Spacer(Modifier.height(8.dp))
                                Text(
                                    text = errorMsg,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MistText,
                                    textAlign = TextAlign.Center
                                )
                                Spacer(Modifier.height(18.dp))
                                CrystalGlowButton(
                                    text = "Sign Out",
                                    onClick = { executeSignOut() }
                                )
                            }
                        }
                    }
                }

                "setup" -> UsernameSetupScreen(
                    email = email,
                    availabilityState = usernameCheckState,
                    isSaving = isSaving,
                    formError = formError,
                    onUsernameChanged = { vm.checkUsernameDebounced(it) },
                    onConfirm = { name, avatar -> vm.confirmInitialUsername(name, avatar) },
                    onLogoutClick = { showLogoutConfirm = true }
                )

                "playing" -> {
                    val profile = (profileState as? UiState.Success)?.data
                    val serverPeers by vm.serverPeersState.collectAsStateWithLifecycle()
                    val serverChat by vm.serverChatState.collectAsStateWithLifecycle()
                    if (profile != null) {
                        CrystalValleyGameScreen(
                            profile = profile,
                            serverPeers = serverPeers,
                            chatMessages = serverChat,
                            startMultiplayer = launchMultiplayer,
                            controlMode = controlMode,
                            onControlModeChanged = { newMode ->
                                ControlPrefs.setControlMode(context, newMode)
                                controlMode = ControlPrefs.getControlMode(context)
                            },
                            onSendChatMessage = { msg -> vm.sendChatMessage(msg) },
                            onCrystalCollected = { indices, runTime ->
                                vm.onGameCrystalCollected(indices, runTime)
                            },
                            onRunCompleted = { runTime ->
                                vm.onGameRunCompleted(runTime)
                            },
                            onProgressTick = { runTime, delta, indices ->
                                vm.onGameProgressTick(runTime, delta, indices)
                            },
                            onPresenceUpdate = { name, hero, x, y, z, face, vehicle, colorIdx, crystals, inServer ->
                                vm.onGamePresenceUpdate(name, hero, x, y, z, face, vehicle, colorIdx, crystals, inServer)
                            },
                            onLeaveServer = { vm.onGameLeaveServer() },
                            onOpenLeaderboard = { showLeaderboard = true },
                            onExitToHome = {
                                vm.onGameLeaveServer()
                                vm.flushPendingProgress(profile)
                                isPlaying = false
                            }
                        )
                    }
                }

                else -> {
                    val profile = (profileState as? UiState.Success)?.data
                    if (profile != null) {
                        HomeScreen(
                            profile = profile,
                            syncStatus = syncStatus,
                            onPlaySinglePlayer = {
                                launchMultiplayer = false
                                isPlaying = true
                            },
                            onPlayMultiplayer = {
                                launchMultiplayer = true
                                isPlaying = true
                            },
                            onProfileClick = {
                                vm.resetUsernameCheck()
                                showProfile = true
                            },
                            onSettingsClick = { showSettings = true },
                            onLeaderboardClick = { showLeaderboard = true },
                            onHowToPlayClick = { showHowToPlay = true },
                            onAboutClick = { showAbout = true },
                            onLogoutClick = { showLogoutConfirm = true }
                        )
                    }
                }
            }
        }
    }

    val loadedProfile = (profileState as? UiState.Success)?.data
    if (showProfile && loadedProfile != null) {
        ProfileDialog(
            profile = loadedProfile,
            availabilityState = usernameCheckState,
            isSaving = isSaving,
            formError = formError,
            onUsernameChanged = { vm.checkUsernameDebounced(it, loadedProfile.usernameLowercase) },
            onSaveProfile = { newName, newAvatar ->
                vm.updateProfile(newName, newAvatar) { showProfile = false }
            },
            onLogoutClick = { showLogoutConfirm = true },
            onDismiss = {
                vm.resetUsernameCheck()
                showProfile = false
            }
        )
    }

    if (showSettings && loadedProfile != null) {
        SettingsDialog(
            profile = loadedProfile,
            syncStatus = syncStatus,
            initialControlMode = controlMode,
            onSave = { hero, sound, autoDay, newControlMode ->
                ControlPrefs.setControlMode(context, newControlMode)
                controlMode = ControlPrefs.getControlMode(context)
                vm.updateSettings(hero, sound, autoDay)
            },
            onShowPrivacy = onShowPrivacy,
            onShowTerms = onShowTerms,
            onLogoutClick = { showLogoutConfirm = true },
            onDismiss = { showSettings = false }
        )
    }

    if (showLeaderboard) {
        LeaderboardDialog(
            state = leaderboardState,
            currentUid = uid,
            onDismiss = { showLeaderboard = false }
        )
    }

    if (showHowToPlay) {
        HowToPlayDialog(onDismiss = { showHowToPlay = false })
    }

    if (showAbout) {
        AboutDialog(onDismiss = { showAbout = false })
    }

    if (showLogoutConfirm) {
        LogoutConfirmDialog(
            onConfirm = { executeSignOut() },
            onDismiss = { showLogoutConfirm = false }
        )
    }
}
