package com.example.data

import androidx.annotation.Keep
import com.example.R
import com.google.firebase.Timestamp
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp

enum class CrystalAvatar(
    val key: String,
    val label: String,
    val heroIndex: Int,
    val drawableRes: Int
) {
    NEEL("neel", "Neel", 0, R.drawable.img_avatar_neel),
    MIRA("mira", "Mira", 1, R.drawable.img_avatar_mira),
    TARA("tara", "Tara", 2, R.drawable.img_avatar_tara);

    companion object {
        fun fromKey(key: String?): CrystalAvatar =
            entries.firstOrNull { it.key == key } ?: NEEL

        fun fromHeroIndex(index: Int): CrystalAvatar =
            entries.firstOrNull { it.heroIndex == index } ?: NEEL
    }
}

@Keep
@IgnoreExtraProperties
data class UserProfile(
    val uid: String = "",
    val username: String = "",
    val usernameLowercase: String = "",
    val email: String = "",
    val avatar: String = CrystalAvatar.NEEL.key,
    val preferredHero: Int = 0,
    val soundEnabled: Boolean = true,
    val autoDayEnabled: Boolean = false,
    val totalCrystals: Long = 0L,
    val gamesPlayed: Long = 0L,
    val totalPlayTimeSec: Long = 0L,
    val bestTimeSec: Long = 0L,
    val collectedIndices: List<Long> = emptyList(),
    val currentRunTimeSec: Long = 0L,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val lastLoginAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class PublicPlayer(
    val uid: String = "",
    val username: String = "",
    val avatar: String = CrystalAvatar.NEEL.key,
    val totalCrystals: Long = 0L,
    val gamesPlayed: Long = 0L,
    val bestTimeSec: Long = 0L,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class ServerPresence(
    val uid: String = "",
    val username: String = "",
    val hero: Long = 0L,
    val x: Double = 0.0,
    val y: Double = 0.0,
    val z: Double = 0.0,
    val face: Double = 0.0,
    val vehicle: String = "",
    val colorIndex: Long = 0L,
    val crystals: Long = 0L,
    val inServer: Boolean = false,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class ChatMessage(
    val id: String = "",
    val uid: String = "",
    val username: String = "",
    val text: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null
)

sealed interface UsernameCheckState {
    data object Idle : UsernameCheckState
    data object Checking : UsernameCheckState
    data class Available(val username: String) : UsernameCheckState
    data class Taken(val username: String) : UsernameCheckState
    data class Invalid(val message: String) : UsernameCheckState
    data class Error(val message: String) : UsernameCheckState
}

enum class SyncStatus {
    SYNCED,
    SYNCING,
    PENDING_OFFLINE
}

sealed interface UiState<out T> {
    data object Loading : UiState<Nothing>
    data class Success<T>(val data: T) : UiState<T>
    data class Error(val message: String) : UiState<Nothing>
}

object UsernameRules {
    private val pattern = Regex("^[a-zA-Z0-9_]{3,16}$")

    fun validate(raw: String): String? {
        val trimmed = raw.trim()
        return when {
            trimmed.isEmpty() -> "Enter a username to continue."
            trimmed.contains(' ') -> "Spaces are not allowed."
            trimmed.length < 3 -> "Use at least 3 characters."
            trimmed.length > 16 -> "Maximum 16 characters allowed."
            !pattern.matches(trimmed) -> "Use only letters, numbers, and underscores."
            else -> null
        }
    }
}

fun formatDuration(totalSeconds: Long): String {
    val safe = totalSeconds.coerceAtLeast(0L)
    val hours = safe / 3600L
    val minutes = (safe % 3600L) / 60L
    val seconds = safe % 60L
    return if (hours > 0L) {
        "${hours}h ${minutes}m"
    } else if (minutes > 0L) {
        "${minutes}m ${seconds.toString().padStart(2, '0')}s"
    } else {
        "${seconds}s"
    }
}

fun formatClock(totalSeconds: Long): String {
    val safe = totalSeconds.coerceAtLeast(0L)
    if (safe == 0L) return "--:--"
    val minutes = safe / 60L
    val seconds = safe % 60L
    return "$minutes:${seconds.toString().padStart(2, '0')}"
}
