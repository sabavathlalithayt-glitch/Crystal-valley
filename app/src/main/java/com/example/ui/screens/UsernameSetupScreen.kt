package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Logout
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.data.CrystalAvatar
import com.example.data.UsernameCheckState
import com.example.ui.components.CrystalAvatarImage
import com.example.ui.components.CrystalBrandEmblem
import com.example.ui.components.CrystalGlowButton
import com.example.ui.components.CrystalValleyBackdrop
import com.example.ui.components.GlassCard
import com.example.ui.theme.AmberWarn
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

@Composable
fun UsernameSetupScreen(
    email: String,
    availabilityState: UsernameCheckState,
    isSaving: Boolean,
    formError: String?,
    onUsernameChanged: (String) -> Unit,
    onConfirm: (String, CrystalAvatar) -> Unit,
    onLogoutClick: () -> Unit
) {
    var usernameInput by remember { mutableStateOf("") }
    var selectedAvatar by remember { mutableStateOf(CrystalAvatar.NEEL) }

    LaunchedEffect(Unit) {
        onUsernameChanged("")
    }

    val canSubmit = availabilityState is UsernameCheckState.Available && !isSaving

    CrystalValleyBackdrop(scrimStrength = 0.62f) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 24.dp),
            contentAlignment = Alignment.Center
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 480.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                CrystalBrandEmblem(size = 64.dp)
                Spacer(Modifier.height(14.dp))
                Text(
                    text = "CLAIM YOUR IDENTITY",
                    style = MaterialTheme.typography.headlineLarge.copy(fontWeight = FontWeight.ExtraBold),
                    color = FrostWhite,
                    textAlign = TextAlign.Center
                )
                if (email.isNotBlank()) {
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = email,
                        style = MaterialTheme.typography.bodyMedium,
                        color = CrystalCyan,
                        textAlign = TextAlign.Center
                    )
                }

                Spacer(Modifier.height(22.dp))

                GlassCard(
                    modifier = Modifier.fillMaxWidth(),
                    backgroundColor = GlassSurfaceStrong,
                    borderColor = StrongBorder
                ) {
                    Text(
                        text = "Choose Your Explorer Avatar",
                        style = MaterialTheme.typography.titleMedium,
                        color = FrostWhite
                    )
                    Spacer(Modifier.height(12.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceEvenly
                    ) {
                        CrystalAvatar.entries.forEach { avatar ->
                            val selected = avatar == selectedAvatar
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                modifier = Modifier
                                    .clip(RoundedCornerShape(14.dp))
                                    .clickable { selectedAvatar = avatar }
                                    .padding(8.dp)
                                    .testTag("setup_avatar_${avatar.key}")
                            ) {
                                CrystalAvatarImage(
                                    avatar = avatar,
                                    size = if (selected) 72.dp else 64.dp,
                                    isSelected = selected
                                )
                                Spacer(Modifier.height(6.dp))
                                Text(
                                    text = avatar.label,
                                    style = MaterialTheme.typography.labelMedium,
                                    color = if (selected) CrystalCyan else MistText
                                )
                            }
                        }
                    }

                    Spacer(Modifier.height(20.dp))

                    Text(
                        text = "Unique Username",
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
                        placeholder = {
                            Text("e.g. Crystal_Runner", color = MistText.copy(alpha = 0.6f))
                        },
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
                                    contentDescription = "Username available",
                                    tint = EmeraldOk
                                )
                                is UsernameCheckState.Taken,
                                is UsernameCheckState.Invalid,
                                is UsernameCheckState.Error -> Icon(
                                    imageVector = Icons.Rounded.ErrorOutline,
                                    contentDescription = "Username unavailable",
                                    tint = CoralError
                                )
                                UsernameCheckState.Idle -> Unit
                            }
                        },
                        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                        keyboardActions = KeyboardActions(
                            onDone = {
                                if (canSubmit) onConfirm(usernameInput, selectedAvatar)
                            }
                        ),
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
                            .testTag("username_input")
                    )

                    Spacer(Modifier.height(10.dp))

                    UsernameStatusBanner(state = availabilityState)

                    if (formError != null) {
                        Spacer(Modifier.height(10.dp))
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

                    Spacer(Modifier.height(14.dp))
                    Text(
                        text = "• 3 to 16 characters\n• Letters, numbers, and underscores only\n• No spaces • Case-insensitive unique lock",
                        style = MaterialTheme.typography.labelSmall,
                        color = MistText
                    )

                    Spacer(Modifier.height(22.dp))

                    CrystalGlowButton(
                        text = "Confirm Username",
                        enabled = canSubmit,
                        isLoading = isSaving,
                        onClick = { onConfirm(usernameInput, selectedAvatar) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("confirm_username_button")
                    )
                }

                Spacer(Modifier.height(12.dp))
                TextButton(
                    onClick = onLogoutClick,
                    modifier = Modifier.testTag("setup_logout_button")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.Logout,
                        contentDescription = null,
                        tint = MistText,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(Modifier.width(6.dp))
                    Text("Sign out", color = MistText)
                }
            }
        }
    }
}

@Composable
fun UsernameStatusBanner(state: UsernameCheckState) {
    when (state) {
        UsernameCheckState.Idle -> Unit
        UsernameCheckState.Checking -> Text(
            text = "Checking availability…",
            style = MaterialTheme.typography.bodyMedium,
            color = CrystalCyan
        )
        is UsernameCheckState.Available -> Text(
            text = "${state.username} is available!",
            style = MaterialTheme.typography.bodyMedium,
            color = EmeraldOk
        )
        is UsernameCheckState.Taken -> Text(
            text = "${state.username} is already taken. Try another name.",
            style = MaterialTheme.typography.bodyMedium,
            color = CoralError
        )
        is UsernameCheckState.Invalid -> Text(
            text = state.message,
            style = MaterialTheme.typography.bodyMedium,
            color = AmberWarn
        )
        is UsernameCheckState.Error -> Text(
            text = state.message,
            style = MaterialTheme.typography.bodyMedium,
            color = CoralError
        )
    }
}
