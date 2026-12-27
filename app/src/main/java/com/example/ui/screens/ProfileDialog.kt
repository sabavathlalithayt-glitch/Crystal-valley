package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Logout
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.data.CrystalAvatar
import com.example.data.UserProfile
import com.example.data.UsernameCheckState
import com.example.data.formatClock
import com.example.data.formatDuration
import com.example.ui.components.CrystalAvatarImage
import com.example.ui.components.CrystalGlowButton
import com.example.ui.components.GlassCard
import com.example.ui.theme.CoralContainer
import com.example.ui.theme.CoralError
import com.example.ui.theme.CrystalCyan
import com.example.ui.theme.DarkCyan
import com.example.ui.theme.EmeraldOk
import com.example.ui.theme.FrostWhite
import com.example.ui.theme.GlassSurfaceStrong
import com.example.ui.theme.MistText
import com.example.ui.theme.StrongBorder
import com.example.ui.theme.SubtleBorder
import java.text.DateFormat
import java.util.Locale

@Composable
fun ProfileDialog(
    profile: UserProfile,
    availabilityState: UsernameCheckState,
    isSaving: Boolean,
    formError: String?,
    onUsernameChanged: (String) -> Unit,
    onSaveProfile: (String, CrystalAvatar) -> Unit,
    onLogoutClick: () -> Unit,
    onDismiss: () -> Unit
) {
    var usernameInput by remember(profile.username) { mutableStateOf(profile.username) }
    var selectedAvatar by remember(profile.avatar) { mutableStateOf(CrystalAvatar.fromKey(profile.avatar)) }

    val changed = usernameInput.trim() != profile.username || selectedAvatar.key != profile.avatar
    val usernameValid = usernameInput.trim().lowercase(Locale.ROOT) == profile.usernameLowercase ||
        availabilityState is UsernameCheckState.Available

    LaunchedEffect(Unit) {
        onUsernameChanged(profile.username)
    }

    val createdDateLabel = remember(profile.createdAt) {
        profile.createdAt?.toDate()?.let {
            DateFormat.getDateInstance(DateFormat.MEDIUM, Locale.getDefault()).format(it)
        } ?: "Today"
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        GlassCard(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 18.dp, vertical = 24.dp),
            backgroundColor = GlassSurfaceStrong,
            borderColor = StrongBorder,
            contentPadding = PaddingValues(18.dp)
        ) {
            Column(modifier = Modifier.verticalScroll(rememberScrollState())) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "PLAYER PROFILE",
                        style = MaterialTheme.typography.headlineMedium,
                        color = FrostWhite,
                        modifier = Modifier.weight(1f)
                    )
                    IconButton(
                        onClick = onDismiss,
                        modifier = Modifier.testTag("profile_close_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Close,
                            contentDescription = "Close profile",
                            tint = FrostWhite
                        )
                    }
                }

                Spacer(Modifier.height(10.dp))

                // Identity summary
                Row(verticalAlignment = Alignment.CenterVertically) {
                    CrystalAvatarImage(
                        avatar = selectedAvatar,
                        size = 68.dp,
                        isSelected = true
                    )
                    Spacer(Modifier.width(14.dp))
                    Column {
                        Text(
                            text = profile.username,
                            style = MaterialTheme.typography.titleLarge,
                            color = FrostWhite
                        )
                        Text(
                            text = profile.email.ifBlank { "Signed in with Google" },
                            style = MaterialTheme.typography.bodyMedium,
                            color = CrystalCyan
                        )
                        Text(
                            text = "Member since $createdDateLabel",
                            style = MaterialTheme.typography.labelSmall,
                            color = MistText
                        )
                    }
                }

                Spacer(Modifier.height(16.dp))
                HorizontalDivider(color = SubtleBorder)
                Spacer(Modifier.height(14.dp))

                // Stats row
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    ProfileStatItem("Crystals", profile.totalCrystals.toString())
                    ProfileStatItem("Games", profile.gamesPlayed.toString())
                    ProfileStatItem("Play Time", formatDuration(profile.totalPlayTimeSec))
                    ProfileStatItem("Best", formatClock(profile.bestTimeSec))
                }

                Spacer(Modifier.height(16.dp))
                HorizontalDivider(color = SubtleBorder)
                Spacer(Modifier.height(14.dp))

                // Edit Avatar
                Text(
                    text = "Edit Avatar",
                    style = MaterialTheme.typography.titleMedium,
                    color = FrostWhite
                )
                Spacer(Modifier.height(10.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceEvenly
                ) {
                    CrystalAvatar.entries.forEach { avatar ->
                        val selected = avatar == selectedAvatar
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier
                                .clip(RoundedCornerShape(12.dp))
                                .clickable { selectedAvatar = avatar }
                                .padding(6.dp)
                                .testTag("profile_avatar_${avatar.key}")
                        ) {
                            CrystalAvatarImage(
                                avatar = avatar,
                                size = if (selected) 58.dp else 50.dp,
                                isSelected = selected
                            )
                            Spacer(Modifier.height(4.dp))
                            Text(
                                text = avatar.label,
                                style = MaterialTheme.typography.labelSmall,
                                color = if (selected) CrystalCyan else MistText
                            )
                        }
                    }
                }

                Spacer(Modifier.height(16.dp))

                // Change Username
                Text(
                    text = "Change Username",
                    style = MaterialTheme.typography.titleMedium,
                    color = FrostWhite
                )
                Spacer(Modifier.height(8.dp))
                OutlinedTextField(
                    value = usernameInput,
                    onValueChange = { next ->
                        if (next.length <= 16) {
                            usernameInput = next
                            onUsernameChanged(next)
                        }
                    },
                    singleLine = true,
                    enabled = !isSaving,
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Rounded.Person,
                            contentDescription = null,
                            tint = CrystalCyan
                        )
                    },
                    trailingIcon = {
                        when (availabilityState) {
                            UsernameCheckState.Checking -> CircularProgressIndicator(
                                modifier = Modifier.size(18.dp),
                                color = CrystalCyan,
                                strokeWidth = 2.dp
                            )
                            is UsernameCheckState.Available -> Icon(
                                imageVector = Icons.Rounded.CheckCircle,
                                contentDescription = "Available",
                                tint = EmeraldOk
                            )
                            is UsernameCheckState.Taken,
                            is UsernameCheckState.Invalid,
                            is UsernameCheckState.Error -> Icon(
                                imageVector = Icons.Rounded.ErrorOutline,
                                contentDescription = "Unavailable",
                                tint = CoralError
                            )
                            UsernameCheckState.Idle -> Unit
                        }
                    },
                    shape = RoundedCornerShape(14.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = CrystalCyan,
                        unfocusedBorderColor = SubtleBorder,
                        focusedTextColor = FrostWhite,
                        unfocusedTextColor = FrostWhite,
                        cursorColor = CrystalCyan,
                        focusedContainerColor = DarkCyan.copy(alpha = 0.5f),
                        unfocusedContainerColor = DarkCyan.copy(alpha = 0.35f)
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("profile_username_input")
                )

                if (usernameInput.trim().lowercase(Locale.ROOT) != profile.usernameLowercase) {
                    Spacer(Modifier.height(6.dp))
                    UsernameStatusBanner(state = availabilityState)
                }

                if (formError != null) {
                    Spacer(Modifier.height(8.dp))
                    Surface(
                        color = CoralContainer,
                        shape = RoundedCornerShape(10.dp),
                        border = BorderStroke(1.dp, CoralError.copy(alpha = 0.5f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = formError,
                            style = MaterialTheme.typography.bodyMedium,
                            color = FrostWhite,
                            modifier = Modifier.padding(10.dp)
                        )
                    }
                }

                Spacer(Modifier.height(18.dp))

                CrystalGlowButton(
                    text = "Save Changes",
                    enabled = changed && usernameValid && !isSaving,
                    isLoading = isSaving,
                    onClick = { onSaveProfile(usernameInput, selectedAvatar) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("profile_save_button")
                )

                Spacer(Modifier.height(10.dp))

                OutlinedButton(
                    onClick = onLogoutClick,
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.dp, CoralError.copy(alpha = 0.6f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("profile_logout_button")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.Logout,
                        contentDescription = null,
                        tint = CoralError,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(Modifier.width(8.dp))
                    Text("Logout", color = CoralError)
                }
            }
        }
    }
}

@Composable
private fun ProfileStatItem(label: String, value: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            text = value,
            style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
            color = CrystalCyan
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = MistText
        )
    }
}
