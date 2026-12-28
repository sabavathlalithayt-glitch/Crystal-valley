package com.example.data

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
import java.util.Locale

class CrystalValleyRepository(private val db: FirebaseFirestore) {

    constructor(context: Context) : this(
        FirebaseFirestore.getInstance(
            context.applicationContext.getString(R.string.firestore_database_id)
        )
    )

    private val auth = Firebase.auth

    private fun requireUserId(): String =
        auth.currentUser?.uid
            ?: throw IllegalStateException("Please sign in with Google to continue.")

    fun observeUserProfile(uid: String): Flow<UserProfile?> = flow {
        require(uid.isNotBlank()) { "User ID must not be blank." }
        val path = "users/$uid"
        emitAll(
            db.collection("users").document(uid)
                .snapshots()
                .map { snapshot ->
                    if (!snapshot.exists()) {
                        null
                    } else {
                        snapshot.toObject(
                            UserProfile::class.java,
                            DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                        )
                    }
                }
                .catch { error ->
                    val fsErr = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (fsErr == null && error is CancellationException) throw error
                    val toLog = fsErr ?: (error as? Exception)
                    if (toLog != null && auth.currentUser?.uid == uid) {
                        handleFirestoreError(toLog, OperationType.GET, path)
                    }
                    throw error
                }
        )
    }

    fun observeLeaderboard(uid: String): Flow<List<PublicPlayer>> = flow {
        require(uid.isNotBlank()) { "User ID must not be blank." }
        val path = "publicPlayers"
        emitAll(
            db.collection("publicPlayers")
                .orderBy("totalCrystals", Query.Direction.DESCENDING)
                .limit(50)
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(
                        PublicPlayer::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    )
                }
                .catch { error ->
                    val fsErr = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (fsErr == null && error is CancellationException) throw error
                    val toLog = fsErr ?: (error as? Exception)
                    if (toLog != null && auth.currentUser?.uid == uid) {
                        handleFirestoreError(toLog, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    suspend fun checkUsernameAvailable(rawUsername: String): Result<Boolean> {
        val cleaned = rawUsername.trim()
        val validationError = UsernameRules.validate(cleaned)
        if (validationError != null) {
            return Result.failure(IllegalArgumentException(validationError))
        }
        val lower = cleaned.lowercase(Locale.ROOT)
        val path = "usernames/$lower"
        return try {
            requireUserId()
            val snap = db.collection("usernames").document(lower).get().await()
            Result.success(!snap.exists())
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.GET, path)
            Result.failure(e)
        }
    }

    suspend fun createProfileWithUsername(
        rawUsername: String,
        avatar: CrystalAvatar
    ): Result<Unit> {
        val cleaned = rawUsername.trim()
        val validationError = UsernameRules.validate(cleaned)
        if (validationError != null) {
            return Result.failure(IllegalArgumentException(validationError))
        }
        val lower = cleaned.lowercase(Locale.ROOT)
        var activePath = "usernames/$lower"
        return try {
            val user = auth.currentUser
                ?: return Result.failure(IllegalStateException("Please sign in with Google first."))
            val uid = user.uid
            val email = user.email.orEmpty().take(200)

            val usernameRef = db.collection("usernames").document(lower)
            val userRef = db.collection("users").document(uid)
            val publicRef = db.collection("publicPlayers").document(uid)
            activePath = userRef.path

            db.runTransaction { txn ->
                val existingLock = txn.get(usernameRef)
                if (existingLock.exists()) {
                    throw FirebaseFirestoreException(
                        "Username is already taken.",
                        FirebaseFirestoreException.Code.ALREADY_EXISTS
                    )
                }
                val existingProfile = txn.get(userRef)
                if (existingProfile.exists()) {
                    throw FirebaseFirestoreException(
                        "Profile already configured.",
                        FirebaseFirestoreException.Code.ALREADY_EXISTS
                    )
                }

                val now = FieldValue.serverTimestamp()
                txn.set(
                    usernameRef,
                    mapOf(
                        "uid" to uid,
                        "username" to cleaned,
                        "createdAt" to now
                    )
                )
                txn.set(
                    userRef,
                    mapOf(
                        "uid" to uid,
                        "username" to cleaned,
                        "usernameLowercase" to lower,
                        "email" to email,
                        "avatar" to avatar.key,
                        "preferredHero" to avatar.heroIndex,
                        "soundEnabled" to true,
                        "autoDayEnabled" to false,
                        "totalCrystals" to 0L,
                        "gamesPlayed" to 0L,
                        "totalPlayTimeSec" to 0L,
                        "bestTimeSec" to 0L,
                        "collectedIndices" to emptyList<Long>(),
                        "currentRunTimeSec" to 0L,
                        "createdAt" to now,
                        "lastLoginAt" to now,
                        "updatedAt" to now
                    )
                )
                txn.set(
                    publicRef,
                    mapOf(
                        "uid" to uid,
                        "username" to cleaned,
                        "avatar" to avatar.key,
                        "totalCrystals" to 0L,
                        "gamesPlayed" to 0L,
                        "bestTimeSec" to 0L,
                        "updatedAt" to now
                    )
                )
            }.await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, activePath)
            Result.failure(e)
        }
    }

    suspend fun recordLoginTimestamp(): Result<Unit> {
        var path = "users/unknown"
        return try {
            val uid = requireUserId()
            val ref = db.collection("users").document(uid)
            path = ref.path
            val now = FieldValue.serverTimestamp()
            ref.update(
                mapOf(
                    "lastLoginAt" to now,
                    "updatedAt" to now
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun updateProfile(
        currentProfile: UserProfile,
        newRawUsername: String,
        newAvatar: CrystalAvatar
    ): Result<Unit> {
        val cleaned = newRawUsername.trim()
        val validationError = UsernameRules.validate(cleaned)
        if (validationError != null) {
            return Result.failure(IllegalArgumentException(validationError))
        }
        val newLower = cleaned.lowercase(Locale.ROOT)
        val oldLower = currentProfile.usernameLowercase
        val renameRequested = newLower != oldLower
        var path = "users/${currentProfile.uid}"

        return try {
            val uid = requireUserId()
            val userRef = db.collection("users").document(uid)
            val publicRef = db.collection("publicPlayers").document(uid)
            val newLockRef = db.collection("usernames").document(newLower)
            val oldLockRef = if (oldLower.isNotBlank()) {
                db.collection("usernames").document(oldLower)
            } else null
            path = userRef.path

            db.runTransaction { txn ->
                if (renameRequested) {
                    val lockSnap = txn.get(newLockRef)
                    if (lockSnap.exists()) {
                        throw FirebaseFirestoreException(
                            "Username is already taken.",
                            FirebaseFirestoreException.Code.ALREADY_EXISTS
                        )
                    }
                }
                val now = FieldValue.serverTimestamp()
                if (renameRequested) {
                    txn.set(
                        newLockRef,
                        mapOf(
                            "uid" to uid,
                            "username" to cleaned,
                            "createdAt" to now
                        )
                    )
                }
                txn.update(
                    userRef,
                    mapOf(
                        "username" to cleaned,
                        "usernameLowercase" to newLower,
                        "avatar" to newAvatar.key,
                        "updatedAt" to now
                    )
                )
                txn.update(
                    publicRef,
                    mapOf(
                        "username" to cleaned,
                        "avatar" to newAvatar.key,
                        "updatedAt" to now
                    )
                )
                if (renameRequested && oldLockRef != null) {
                    txn.delete(oldLockRef)
                }
            }.await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun updateSettings(
        preferredHero: Int,
        soundEnabled: Boolean,
        autoDayEnabled: Boolean
    ): Result<Unit> {
        var path = "users/unknown"
        return try {
            val uid = requireUserId()
            val ref = db.collection("users").document(uid)
            path = ref.path
            ref.update(
                mapOf(
                    "preferredHero" to preferredHero.coerceIn(0, 2),
                    "soundEnabled" to soundEnabled,
                    "autoDayEnabled" to autoDayEnabled,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun saveProgress(
        currentProfile: UserProfile,
        crystalsDelta: Long,
        gamesPlayedDelta: Long,
        playTimeDeltaSec: Long,
        newBestCandidateSec: Long,
        collectedIndices: List<Long>,
        currentRunTimeSec: Long
    ): Result<UserProfile> {
        var path = "users/${currentProfile.uid}"
        return try {
            val uid = requireUserId()
            val userRef = db.collection("users").document(uid)
            val publicRef = db.collection("publicPlayers").document(uid)
            path = userRef.path

            val clampedCrystalDelta = crystalsDelta.coerceIn(0L, 10L)
            val clampedGamesDelta = gamesPlayedDelta.coerceIn(0L, 1L)
            val clampedPlayDelta = playTimeDeltaSec.coerceIn(0L, 3600L)

            val newTotalCrystals = (currentProfile.totalCrystals + clampedCrystalDelta)
                .coerceIn(currentProfile.totalCrystals, 1_000_000L)
            val newGamesPlayed = (currentProfile.gamesPlayed + clampedGamesDelta)
                .coerceIn(currentProfile.gamesPlayed, 100_000L)
            val newTotalPlayTime = (currentProfile.totalPlayTimeSec + clampedPlayDelta)
                .coerceIn(currentProfile.totalPlayTimeSec, 100_000_000L)

            val safeCandidate = newBestCandidateSec.coerceIn(0L, 86_400L)
            val newBest = when {
                safeCandidate == 0L -> currentProfile.bestTimeSec
                currentProfile.bestTimeSec == 0L -> safeCandidate
                safeCandidate < currentProfile.bestTimeSec -> safeCandidate
                else -> currentProfile.bestTimeSec
            }

            val safeIndices = collectedIndices
                .filter { it in 0L..9L }
                .distinct()
                .sorted()
                .take(10)
            val safeRunTime = currentRunTimeSec.coerceIn(0L, 86_400L)

            val now = FieldValue.serverTimestamp()
            val batch = db.batch()
            batch.update(
                userRef,
                mapOf(
                    "totalCrystals" to newTotalCrystals,
                    "gamesPlayed" to newGamesPlayed,
                    "totalPlayTimeSec" to newTotalPlayTime,
                    "bestTimeSec" to newBest,
                    "collectedIndices" to safeIndices,
                    "currentRunTimeSec" to safeRunTime,
                    "updatedAt" to now
                )
            )
            batch.update(
                publicRef,
                mapOf(
                    "totalCrystals" to newTotalCrystals,
                    "gamesPlayed" to newGamesPlayed,
                    "bestTimeSec" to newBest,
                    "updatedAt" to now
                )
            )
            batch.commit().await()

            Result.success(
                currentProfile.copy(
                    totalCrystals = newTotalCrystals,
                    gamesPlayed = newGamesPlayed,
                    totalPlayTimeSec = newTotalPlayTime,
                    bestTimeSec = newBest,
                    collectedIndices = safeIndices,
                    currentRunTimeSec = safeRunTime
                )
            )
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    fun observeServerPresence(uid: String): Flow<List<ServerPresence>> = flow {
        require(uid.isNotBlank()) { "User ID must not be blank." }
        val path = "serverPresence"
        emitAll(
            db.collection("serverPresence")
                .whereEqualTo("inServer", true)
                .limit(30)
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(
                        ServerPresence::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    )
                }
                .catch { error ->
                    val fsErr = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (fsErr == null && error is CancellationException) throw error
                    val toLog = fsErr ?: (error as? Exception)
                    if (toLog != null && auth.currentUser?.uid == uid) {
                        handleFirestoreError(toLog, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    suspend fun updateServerPresence(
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
    ): Result<Unit> {
        var path = "serverPresence/unknown"
        return try {
            val uid = requireUserId()
            val ref = db.collection("serverPresence").document(uid)
            path = ref.path
            val safeName = username.trim().takeIf { UsernameRules.validate(it) == null } ?: "Player"
            val safeVehicle = if (vehicle == "bike" || vehicle == "car") vehicle else ""
            val wrappedFace = kotlin.math.atan2(kotlin.math.sin(face), kotlin.math.cos(face))
                .coerceIn(-100.0, 100.0)
            ref.set(
                mapOf(
                    "uid" to uid,
                    "username" to safeName,
                    "hero" to hero.coerceIn(0L, 2L),
                    "x" to x.coerceIn(-250.0, 250.0),
                    "y" to y.coerceIn(-20.0, 120.0),
                    "z" to z.coerceIn(-100000.0, 100000.0),
                    "face" to wrappedFace,
                    "vehicle" to safeVehicle,
                    "colorIndex" to colorIndex.coerceIn(0L, 7L),
                    "crystals" to crystals.coerceIn(0L, 10L),
                    "inServer" to inServer,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    suspend fun leaveServerPresence(): Result<Unit> {
        var path = "serverPresence/unknown"
        return try {
            val uid = auth.currentUser?.uid ?: return Result.success(Unit)
            val ref = db.collection("serverPresence").document(uid)
            path = ref.path
            ref.delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }

    fun observeServerChat(uid: String): Flow<List<ChatMessage>> = flow {
        require(uid.isNotBlank()) { "User ID must not be blank." }
        val path = "serverChat"
        emitAll(
            db.collection("serverChat")
                .orderBy("createdAt", Query.Direction.DESCENDING)
                .limit(30)
                .snapshots()
                .map { snapshot ->
                    snapshot.documents.mapNotNull { doc ->
                        doc.toObject(
                            ChatMessage::class.java,
                            DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                        )?.copy(id = doc.id)
                    }.reversed()
                }
                .catch { error ->
                    val fsErr = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (fsErr == null && error is CancellationException) throw error
                    val toLog = fsErr ?: (error as? Exception)
                    if (toLog != null && auth.currentUser?.uid == uid) {
                        handleFirestoreError(toLog, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    suspend fun sendServerChat(username: String, rawText: String): Result<Unit> {
        val text = rawText.trim().take(160)
        if (text.isEmpty()) return Result.success(Unit)
        var path = "serverChat/new"
        return try {
            val uid = requireUserId()
            val safeName = username.trim().takeIf { UsernameRules.validate(it) == null } ?: "Player"
            val docRef = db.collection("serverChat").document()
            path = docRef.path
            docRef.set(
                mapOf(
                    "uid" to uid,
                    "username" to safeName,
                    "text" to text,
                    "createdAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }
}
