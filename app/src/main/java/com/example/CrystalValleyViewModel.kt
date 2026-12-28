package com.example

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.ChatMessage
import com.example.data.CrystalAvatar
import com.example.data.CrystalValleyRepository
import com.example.data.PublicPlayer
import com.example.data.ServerPresence
import com.example.data.SyncStatus
import com.example.data.UiState
import com.example.data.UserProfile
import com.example.data.UsernameCheckState
import com.example.data.UsernameRules
import com.example.data.friendlyFirestoreMessage
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class CrystalValleyViewModel(
    private val uid: String,
    private val repository: CrystalValleyRepository
) : ViewModel() {

    val profileState: StateFlow<UiState<UserProfile?>> = repository.observeUserProfile(uid)
        .map<UserProfile?, UiState<UserProfile?>> { UiState.Success(it) }
        .catch { error ->
            val fsErr = generateSequence(error) { it.cause }
                .filterIsInstance<FirebaseFirestoreException>()
                .firstOrNull()
            if (fsErr == null && error is CancellationException) throw error
            val root = fsErr ?: error
            emit(UiState.Error(friendlyFirestoreMessage(root, "Could not load your profile.")))
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000L),
            initialValue = UiState.Loading
        )

    val leaderboardState: StateFlow<UiState<List<PublicPlayer>>> = repository.observeLeaderboard(uid)
        .map<List<PublicPlayer>, UiState<List<PublicPlayer>>> { UiState.Success(it) }
        .catch { error ->
            val fsErr = generateSequence(error) { it.cause }
                .filterIsInstance<FirebaseFirestoreException>()
                .firstOrNull()
            if (fsErr == null && error is CancellationException) throw error
            val root = fsErr ?: error
            emit(UiState.Error(friendlyFirestoreMessage(root, "Could not load leaderboard.")))
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000L),
            initialValue = UiState.Loading
        )

    val serverPeersState: StateFlow<List<ServerPresence>> = repository.observeServerPresence(uid)
        .map { list ->
            val nowMs = System.currentTimeMillis()
            list.filter { peer ->
                peer.uid != uid &&
                    peer.inServer &&
                    (peer.updatedAt == null || (nowMs - peer.updatedAt.toDate().time) < 30_000L)
            }
        }
        .catch { error ->
            val fsErr = generateSequence(error) { it.cause }
                .filterIsInstance<FirebaseFirestoreException>()
                .firstOrNull()
            if (fsErr == null && error is CancellationException) throw error
            emit(emptyList())
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000L),
            initialValue = emptyList()
        )

    val serverChatState: StateFlow<List<ChatMessage>> = repository.observeServerChat(uid)
        .catch { error ->
            val fsErr = generateSequence(error) { it.cause }
                .filterIsInstance<FirebaseFirestoreException>()
                .firstOrNull()
            if (fsErr == null && error is CancellationException) throw error
            emit(emptyList())
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000L),
            initialValue = emptyList()
        )

    private val _usernameCheckState = MutableStateFlow<UsernameCheckState>(UsernameCheckState.Idle)
    val usernameCheckState: StateFlow<UsernameCheckState> = _usernameCheckState.asStateFlow()

    private val _isSaving = MutableStateFlow(false)
    val isSaving: StateFlow<Boolean> = _isSaving.asStateFlow()

    private val _syncStatus = MutableStateFlow(SyncStatus.SYNCED)
    val syncStatus: StateFlow<SyncStatus> = _syncStatus.asStateFlow()

    private val _statusMessage = MutableStateFlow<String?>(null)
    val statusMessage: StateFlow<String?> = _statusMessage.asStateFlow()

    private val _formError = MutableStateFlow<String?>(null)
    val formError: StateFlow<String?> = _formError.asStateFlow()

    private var loginRecorded = false
    private var checkJob: Job? = null

    // Local cache of latest known profile for delta calculations during gameplay
    private var cachedProfile: UserProfile? = null
    private var pendingCrystalsDelta: Long = 0L
    private var pendingGamesDelta: Long = 0L
    private var pendingPlayTimeDelta: Long = 0L
    private var pendingBestCandidate: Long = 0L
    private var pendingIndices: List<Long>? = null
    private var pendingRunTime: Long? = null

    init {
        viewModelScope.launch {
            profileState.collect { state ->
                if (state is UiState.Success) {
                    val profile = state.data
                    if (profile != null) {
                        cachedProfile = profile
                        if (!loginRecorded) {
                            loginRecorded = true
                            repository.recordLoginTimestamp()
                        }
                    }
                }
            }
        }
    }

    fun clearStatusMessage() {
        _statusMessage.value = null
    }

    fun clearFormError() {
        _formError.value = null
    }

    fun resetUsernameCheck() {
        checkJob?.cancel()
        _usernameCheckState.value = UsernameCheckState.Idle
        _formError.value = null
    }

    fun checkUsernameDebounced(rawInput: String, currentUsernameLower: String? = null) {
        checkJob?.cancel()
        _formError.value = null
        val trimmed = rawInput.trim()
        val validationError = UsernameRules.validate(trimmed)
        if (trimmed.isEmpty()) {
            _usernameCheckState.value = UsernameCheckState.Idle
            return
        }
        if (validationError != null) {
            _usernameCheckState.value = UsernameCheckState.Invalid(validationError)
            return
        }
        if (currentUsernameLower != null && trimmed.lowercase() == currentUsernameLower) {
            _usernameCheckState.value = UsernameCheckState.Available(trimmed)
            return
        }
        _usernameCheckState.value = UsernameCheckState.Checking
        checkJob = viewModelScope.launch {
            delay(350L)
            repository.checkUsernameAvailable(trimmed)
                .onSuccess { available ->
                    _usernameCheckState.value = if (available) {
                        UsernameCheckState.Available(trimmed)
                    } else {
                        UsernameCheckState.Taken(trimmed)
                    }
                }
                .onFailure { err ->
                    _usernameCheckState.value = UsernameCheckState.Error(
                        friendlyFirestoreMessage(err, "Unable to verify username right now.")
                    )
                }
        }
    }

    fun confirmInitialUsername(username: String, avatar: CrystalAvatar) {
        if (_isSaving.value) return
        val error = UsernameRules.validate(username)
        if (error != null) {
            _formError.value = error
            return
        }
        viewModelScope.launch {
            _isSaving.value = true
            _formError.value = null
            repository.createProfileWithUsername(username, avatar)
                .onSuccess {
                    _syncStatus.value = SyncStatus.SYNCED
                    _statusMessage.value = "Welcome to Crystal Valley, ${username.trim()}!"
                }
                .onFailure { err ->
                    val msg = friendlyFirestoreMessage(err, "Could not reserve that username.")
                    _formError.value = msg
                    if (err is FirebaseFirestoreException &&
                        err.code == FirebaseFirestoreException.Code.ALREADY_EXISTS
                    ) {
                        _usernameCheckState.value = UsernameCheckState.Taken(username.trim())
                    }
                }
            _isSaving.value = false
        }
    }

    fun updateProfile(
        newUsername: String,
        newAvatar: CrystalAvatar,
        onSuccess: () -> Unit
    ) {
        val profile = cachedProfile ?: return
        if (_isSaving.value) return
        val error = UsernameRules.validate(newUsername)
        if (error != null) {
            _formError.value = error
            return
        }
        viewModelScope.launch {
            _isSaving.value = true
            _formError.value = null
            _syncStatus.value = SyncStatus.SYNCING
            repository.updateProfile(profile, newUsername, newAvatar)
                .onSuccess {
                    _syncStatus.value = SyncStatus.SYNCED
                    _statusMessage.value = "Profile updated."
                    onSuccess()
                }
                .onFailure { err ->
                    _syncStatus.value = SyncStatus.PENDING_OFFLINE
                    val msg = friendlyFirestoreMessage(err, "Failed to update profile.")
                    _formError.value = msg
                }
            _isSaving.value = false
        }
    }

    fun updateSettings(
        preferredHero: Int,
        soundEnabled: Boolean,
        autoDayEnabled: Boolean
    ) {
        viewModelScope.launch {
            _syncStatus.value = SyncStatus.SYNCING
            repository.updateSettings(preferredHero, soundEnabled, autoDayEnabled)
                .onSuccess {
                    _syncStatus.value = SyncStatus.SYNCED
                    _statusMessage.value = "Settings saved."
                }
                .onFailure { err ->
                    _syncStatus.value = SyncStatus.PENDING_OFFLINE
                    _statusMessage.value = friendlyFirestoreMessage(
                        err,
                        "Saved locally. Will sync when online."
                    )
                }
        }
    }

    fun onGameCrystalCollected(collectedIndices: List<Long>, runTimeSec: Long) {
        val base = cachedProfile ?: return
        pendingCrystalsDelta = (pendingCrystalsDelta + 1L).coerceAtMost(10L)
        pendingIndices = collectedIndices
        pendingRunTime = runTimeSec
        flushPendingProgress(base)
    }

    fun onGameRunCompleted(runTimeSec: Long) {
        val base = cachedProfile ?: return
        pendingGamesDelta = (pendingGamesDelta + 1L).coerceAtMost(1L)
        if (runTimeSec > 0L) {
            pendingBestCandidate = if (pendingBestCandidate == 0L) {
                runTimeSec
            } else {
                minOf(pendingBestCandidate, runTimeSec)
            }
        }
        pendingIndices = emptyList()
        pendingRunTime = 0L
        flushPendingProgress(base)
    }

    fun onGameProgressTick(runTimeSec: Long, playTimeDeltaSec: Long, collectedIndices: List<Long>) {
        val base = cachedProfile ?: return
        pendingPlayTimeDelta = (pendingPlayTimeDelta + playTimeDeltaSec.coerceAtLeast(0L))
            .coerceAtMost(3600L)
        pendingRunTime = runTimeSec
        pendingIndices = collectedIndices
        flushPendingProgress(base)
    }

    fun flushPendingProgress(explicitProfile: UserProfile? = null) {
        val base = explicitProfile ?: cachedProfile ?: return
        val hasChange = pendingCrystalsDelta > 0L ||
            pendingGamesDelta > 0L ||
            pendingPlayTimeDelta > 0L ||
            pendingBestCandidate > 0L ||
            pendingIndices != null ||
            pendingRunTime != null
        if (!hasChange) return

        val cDelta = pendingCrystalsDelta
        val gDelta = pendingGamesDelta
        val pDelta = pendingPlayTimeDelta
        val bestCand = pendingBestCandidate
        val idx = pendingIndices ?: base.collectedIndices
        val runT = pendingRunTime ?: base.currentRunTimeSec

        pendingCrystalsDelta = 0L
        pendingGamesDelta = 0L
        pendingPlayTimeDelta = 0L
        pendingBestCandidate = 0L
        pendingIndices = null
        pendingRunTime = null

        viewModelScope.launch {
            _syncStatus.value = SyncStatus.SYNCING
            repository.saveProgress(
                currentProfile = base,
                crystalsDelta = cDelta,
                gamesPlayedDelta = gDelta,
                playTimeDeltaSec = pDelta,
                newBestCandidateSec = bestCand,
                collectedIndices = idx,
                currentRunTimeSec = runT
            ).onSuccess { updated ->
                cachedProfile = updated
                _syncStatus.value = SyncStatus.SYNCED
            }.onFailure {
                // Re-queue pending deltas so next sync retries cleanly
                pendingCrystalsDelta = (pendingCrystalsDelta + cDelta).coerceAtMost(10L)
                pendingGamesDelta = (pendingGamesDelta + gDelta).coerceAtMost(1L)
                pendingPlayTimeDelta = (pendingPlayTimeDelta + pDelta).coerceAtMost(3600L)
                if (bestCand > 0L) {
                    pendingBestCandidate = if (pendingBestCandidate == 0L) {
                        bestCand
                    } else {
                        minOf(pendingBestCandidate, bestCand)
                    }
                }
                if (pendingIndices == null) pendingIndices = idx
                if (pendingRunTime == null) pendingRunTime = runT
                _syncStatus.value = SyncStatus.PENDING_OFFLINE
            }
        }
    }

    fun onGamePresenceUpdate(
        username: String,
        hero: Long,
        x: Double,
        y: Double,
        z: Double,
        face: Double,
        vehicle: String,
        colorIndex: Long,
        crystals: Long,
        inServer: Boolean
    ) {
        if (!inServer) {
            onGameLeaveServer()
            return
        }
        val activeName = username.takeIf { UsernameRules.validate(it) == null }
            ?: cachedProfile?.username
            ?: "Player"
        viewModelScope.launch {
            repository.updateServerPresence(
                username = activeName,
                hero = hero,
                x = x,
                y = y,
                z = z,
                face = face,
                vehicle = vehicle,
                colorIndex = colorIndex,
                crystals = crystals,
                inServer = true
            )
        }
    }

    fun onGameLeaveServer() {
        viewModelScope.launch {
            repository.leaveServerPresence()
        }
    }

    fun sendChatMessage(rawText: String) {
        val text = rawText.trim().take(160)
        if (text.isEmpty()) return
        val name = cachedProfile?.username
            ?.takeIf { UsernameRules.validate(it) == null }
            ?: "Player"
        viewModelScope.launch {
            repository.sendServerChat(username = name, rawText = text)
        }
    }
}
