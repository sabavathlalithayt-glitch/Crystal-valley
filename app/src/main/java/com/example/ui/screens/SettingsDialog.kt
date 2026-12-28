package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.Album
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.SportsEsports
import androidx.compose.material.icons.rounded.WbSunny
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.data.ControlPrefs
import com.example.data.CrystalAvatar
import com.example.data.SyncStatus
import com.example.data.UserProfile
import com.example.ui.components.CrystalGlowButton
import com.example.ui.components.GlassCard
import com.example.ui.components.SyncStatusBadge
import com.example.ui.theme.CoralError
import com.example.ui.theme.CrystalCyan
import com.example.ui.theme.DarkCyan
import com.example.ui.theme.FrostWhite
import com.example.ui.theme.GlassSurfaceStrong
import com.example.ui.theme.MistText
import com.example.ui.theme.OnCyan
import com.example.ui.theme.StrongBorder
import com.example.ui.theme.SubtleBorder

@Composable
fun SettingsDialog(
    profile: UserProfile,
    syncStatus: SyncStatus,
    initialControlMode: String,
    onSave: (preferredHero: Int, soundEnabled: Boolean, autoDayEnabled: Boolean, controlMode: String) -> Unit,
    onShowPrivacy: () -> Unit,
    onShowTerms: () -> Unit,
    onLogoutClick: () -> Unit,
    onDismiss: () -> Unit
) {
    var heroIndex by remember(profile.preferredHero) { mutableIntStateOf(profile.preferredHero.coerceIn(0, 2)) }
    var soundEnabled by remember(profile.soundEnabled) { mutableStateOf(profile.soundEnabled) }
    var autoDayEnabled by remember(profile.autoDayEnabled) { mutableStateOf(profile.autoDayEnabled) }
    var controlMode by remember(initialControlMode) { mutableStateOf(initialControlMode) }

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
                        text = "SETTINGS",
                        style = MaterialTheme.typography.headlineMedium,
                        color = FrostWhite,
                        modifier = Modifier.weight(1f)
                    )
                    IconButton(
                        onClick = onDismiss,
                        modifier = Modifier.testTag("settings_close_button")
                    ) {
                        Icon(Icons.Rounded.Close, contentDescription = "Close settings", tint = FrostWhite)
                    }
                }

                Spacer(Modifier.height(8.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text("Cloud Progress Status", style = MaterialTheme.typography.bodyLarge, color = MistText)
                    SyncStatusBadge(status = syncStatus)
                }

                Spacer(Modifier.height(14.dp))
                HorizontalDivider(color = SubtleBorder)
                Spacer(Modifier.height(14.dp))

                // Sound toggle
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.VolumeUp,
                        contentDescription = null,
                        tint = CrystalCyan
                    )
                    Spacer(Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Game Sound Effects", style = MaterialTheme.typography.titleMedium, color = FrostWhite)
                        Text("Crystal chimes & vehicle engine audio", style = MaterialTheme.typography.labelSmall, color = MistText)
                    }
                    Switch(
                        checked = soundEnabled,
                        onCheckedChange = { soundEnabled = it },
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = OnCyan,
                            checkedTrackColor = CrystalCyan,
                            uncheckedThumbColor = MistText,
                            uncheckedTrackColor = DarkCyan
                        ),
                        modifier = Modifier.testTag("settings_sound_switch")
                    )
                }

                Spacer(Modifier.height(14.dp))

                // Auto day toggle
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Rounded.WbSunny,
                        contentDescription = null,
                        tint = CrystalCyan
                    )
                    Spacer(Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Default Auto Day Cycle", style = MaterialTheme.typography.titleMedium, color = FrostWhite)
                        Text("Automatically shift sun height while exploring", style = MaterialTheme.typography.labelSmall, color = MistText)
                    }
                    Switch(
                        checked = autoDayEnabled,
                        onCheckedChange = { autoDayEnabled = it },
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = OnCyan,
                            checkedTrackColor = CrystalCyan,
                            uncheckedThumbColor = MistText,
                            uncheckedTrackColor = DarkCyan
                        ),
                        modifier = Modifier.testTag("settings_autoday_switch")
                    )
                }

                Spacer(Modifier.height(16.dp))
                Text("Default 3D Hero", style = MaterialTheme.typography.titleMedium, color = FrostWhite)
                Spacer(Modifier.height(8.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    CrystalAvatar.entries.forEach { hero ->
                        FilterChip(
                            selected = heroIndex == hero.heroIndex,
                            onClick = { heroIndex = hero.heroIndex },
                            label = { Text(hero.label) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = CrystalCyan,
                                selectedLabelColor = OnCyan,
                                containerColor = DarkCyan,
                                labelColor = FrostWhite
                            ),
                            modifier = Modifier
                                .weight(1f)
                                .testTag("settings_hero_${hero.key}")
                        )
                    }
                }

                Spacer(Modifier.height(16.dp))
                Text("Driving Controls", style = MaterialTheme.typography.titleMedium, color = FrostWhite)
                Text(
                    "Choose Normal Buttons or Round Steering Wheel (with Horn)",
                    style = MaterialTheme.typography.labelSmall,
                    color = MistText
                )
                Spacer(Modifier.height(8.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    FilterChip(
                        selected = controlMode == ControlPrefs.MODE_BUTTONS,
                        onClick = { controlMode = ControlPrefs.MODE_BUTTONS },
                        leadingIcon = {
                            Icon(
                                imageVector = Icons.Rounded.SportsEsports,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                        },
                        label = { Text("Buttons") },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = CrystalCyan,
                            selectedLabelColor = OnCyan,
                            selectedLeadingIconColor = OnCyan,
                            containerColor = DarkCyan,
                            labelColor = FrostWhite,
                            iconColor = CrystalCyan
                        ),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("settings_control_buttons")
                    )
                    FilterChip(
                        selected = controlMode == ControlPrefs.MODE_STEERING,
                        onClick = { controlMode = ControlPrefs.MODE_STEERING },
                        leadingIcon = {
                            Icon(
                                imageVector = Icons.Rounded.Album,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                        },
                        label = { Text("Steering Wheel") },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = CrystalCyan,
                            selectedLabelColor = OnCyan,
                            selectedLeadingIconColor = OnCyan,
                            containerColor = DarkCyan,
                            labelColor = FrostWhite,
                            iconColor = CrystalCyan
                        ),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("settings_control_steering")
                    )
                }

                Spacer(Modifier.height(18.dp))
                CrystalGlowButton(
                    text = "Save Settings",
                    onClick = {
                        onSave(heroIndex, soundEnabled, autoDayEnabled, controlMode)
                        onDismiss()
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("settings_save_button")
                )

                Spacer(Modifier.height(14.dp))
                HorizontalDivider(color = SubtleBorder)
                Spacer(Modifier.height(8.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceEvenly
                ) {
                    TextButton(onClick = onShowPrivacy) {
                        Text("Privacy Policy", color = CrystalCyan)
                    }
                    TextButton(onClick = onShowTerms) {
                        Text("Terms & Conditions", color = CrystalCyan)
                    }
                }

                Spacer(Modifier.height(6.dp))
                OutlinedButton(
                    onClick = onLogoutClick,
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.dp, CoralError.copy(alpha = 0.6f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("settings_logout_button")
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
