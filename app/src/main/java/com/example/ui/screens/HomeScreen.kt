package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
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
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.HelpOutline
import androidx.compose.material.icons.automirrored.rounded.Logout
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.Groups
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Leaderboard
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.SportsEsports
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.CrystalAvatar
import com.example.data.SyncStatus
import com.example.data.UserProfile
import com.example.data.formatClock
import com.example.data.formatDuration
import com.example.ui.components.CrystalAvatarImage
import com.example.ui.components.CrystalBrandEmblem
import com.example.ui.components.CrystalGlowButton
import com.example.ui.components.CrystalValleyBackdrop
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
import com.example.ui.theme.Turquoise

@Composable
fun HomeScreen(
    profile: UserProfile,
    syncStatus: SyncStatus,
    onPlaySinglePlayer: () -> Unit,
    onPlayMultiplayer: () -> Unit,
    onProfileClick: () -> Unit,
    onSettingsClick: () -> Unit,
    onLeaderboardClick: () -> Unit,
    onHowToPlayClick: () -> Unit,
    onAboutClick: () -> Unit,
    onLogoutClick: () -> Unit
) {
    val avatar = CrystalAvatar.fromKey(profile.avatar)

    CrystalValleyBackdrop(scrimStrength = 0.50f) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.safeDrawing),
            contentAlignment = Alignment.TopCenter
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .widthIn(max = 640.dp)
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 18.dp, vertical = 12.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // Header bar
                GlassCard(
                    modifier = Modifier.fillMaxWidth(),
                    cornerRadius = 20.dp,
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp),
                    backgroundColor = GlassSurfaceStrong
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        CrystalBrandEmblem(size = 38.dp)
                        Spacer(Modifier.width(10.dp))
                        Row(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(12.dp))
                                .clickable(onClick = onProfileClick)
                                .padding(vertical = 2.dp, horizontal = 4.dp)
                                .testTag("header_profile_button"),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            CrystalAvatarImage(
                                avatar = avatar,
                                size = 38.dp,
                                isSelected = true
                            )
                            Spacer(Modifier.width(10.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = profile.username,
                                    style = MaterialTheme.typography.titleMedium,
                                    color = FrostWhite,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                SyncStatusBadge(status = syncStatus)
                            }
                        }

                        IconButton(
                            onClick = onProfileClick,
                            modifier = Modifier.testTag("profile_icon_button")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Person,
                                contentDescription = "Player Profile",
                                tint = CrystalCyan
                            )
                        }
                        IconButton(
                            onClick = onSettingsClick,
                            modifier = Modifier.testTag("settings_icon_button")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Settings,
                                contentDescription = "Settings",
                                tint = FrostWhite
                            )
                        }
                    }
                }

                Spacer(Modifier.height(34.dp))

                // Main Hero Section
                Text(
                    text = "CRYSTAL VALLEY",
                    style = MaterialTheme.typography.labelLarge,
                    color = CrystalCyan,
                    textAlign = TextAlign.Center
                )
                Spacer(Modifier.height(8.dp))
                Text(
                    text = "WELCOME BACK,\n${profile.username.uppercase()}",
                    style = MaterialTheme.typography.displayMedium.copy(fontWeight = FontWeight.ExtraBold),
                    color = FrostWhite,
                    textAlign = TextAlign.Center
                )
                Spacer(Modifier.height(8.dp))
                Text(
                    text = "Your adventure awaits.",
                    style = MaterialTheme.typography.bodyLarge,
                    color = MistText,
                    textAlign = TextAlign.Center
                )

                Spacer(Modifier.height(26.dp))

                // Minecraft-style Single Player & Multiplayer CTAs
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = 320.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    CrystalGlowButton(
                        text = "SINGLE PLAYER",
                        onClick = onPlaySinglePlayer,
                        height = 60.dp,
                        leadingIcon = {
                            Icon(
                                imageVector = Icons.Rounded.PlayArrow,
                                contentDescription = null,
                                tint = OnCyan,
                                modifier = Modifier.size(28.dp)
                            )
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("single_player_button")
                    )

                    Surface(
                        onClick = onPlayMultiplayer,
                        shape = RoundedCornerShape(16.dp),
                        color = DarkCyan.copy(alpha = 0.92f),
                        border = BorderStroke(1.5.dp, CrystalCyan),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(58.dp)
                            .testTag("multiplayer_button")
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center,
                            modifier = Modifier.fillMaxSize()
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Groups,
                                contentDescription = null,
                                tint = CrystalCyan,
                                modifier = Modifier.size(24.dp)
                            )
                            Spacer(Modifier.width(10.dp))
                            Text(
                                text = "MULTIPLAYER",
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold),
                                color = FrostWhite
                            )
                        }
                    }
                }

                if (profile.collectedIndices.isNotEmpty()) {
                    Spacer(Modifier.height(10.dp))
                    Surface(
                        color = DarkCyan.copy(alpha = 0.85f),
                        shape = RoundedCornerShape(999.dp),
                        border = BorderStroke(1.dp, StrongBorder)
                    ) {
                        Text(
                            text = "Current run: ${profile.collectedIndices.size} / 10 crystals • ${formatClock(profile.currentRunTimeSec)}",
                            style = MaterialTheme.typography.labelMedium,
                            color = CrystalCyan,
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp)
                        )
                    }
                }

                Spacer(Modifier.height(30.dp))

                // Stats grid (2 x 2)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    StatCard(
                        icon = Icons.Rounded.AutoAwesome,
                        label = "Total Crystals",
                        value = profile.totalCrystals.toString(),
                        modifier = Modifier.weight(1f)
                    )
                    StatCard(
                        icon = Icons.Rounded.SportsEsports,
                        label = "Games Played",
                        value = profile.gamesPlayed.toString(),
                        modifier = Modifier.weight(1f)
                    )
                }
                Spacer(Modifier.height(12.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    StatCard(
                        icon = Icons.Rounded.Schedule,
                        label = "Total Play Time",
                        value = formatDuration(profile.totalPlayTimeSec),
                        modifier = Modifier.weight(1f)
                    )
                    StatCard(
                        icon = Icons.Rounded.Timer,
                        label = "Best Time",
                        value = formatClock(profile.bestTimeSec),
                        modifier = Modifier.weight(1f)
                    )
                }

                Spacer(Modifier.height(18.dp))

                // Menu Actions Grid
                GlassCard(
                    modifier = Modifier.fillMaxWidth(),
                    contentPadding = PaddingValues(12.dp)
                ) {
                    HomeMenuRow(
                        icon = Icons.Rounded.Leaderboard,
                        title = "Crystal Leaderboard",
                        subtitle = "Compare crystals & fastest times",
                        onClick = onLeaderboardClick,
                        testTag = "menu_leaderboard_button"
                    )
                    HomeMenuRow(
                        icon = Icons.Rounded.Person,
                        title = "Player Profile",
                        subtitle = "Edit avatar, change username & account info",
                        onClick = onProfileClick,
                        testTag = "menu_profile_button"
                    )
                    HomeMenuRow(
                        icon = Icons.Rounded.Settings,
                        title = "Settings",
                        subtitle = "Controls, steering wheel, audio & default hero",
                        onClick = onSettingsClick,
                        testTag = "menu_settings_button"
                    )
                    HomeMenuRow(
                        icon = Icons.AutoMirrored.Rounded.HelpOutline,
                        title = "How to Play",
                        subtitle = "Controls, vehicles, landmarks & radar guide",
                        onClick = onHowToPlayClick,
                        testTag = "menu_how_to_play_button"
                    )
                    HomeMenuRow(
                        icon = Icons.Rounded.Info,
                        title = "About Crystal Valley",
                        subtitle = "Explore the valley & Crystal City statues",
                        onClick = onAboutClick,
                        testTag = "menu_about_button"
                    )
                    HomeMenuRow(
                        icon = Icons.AutoMirrored.Rounded.Logout,
                        title = "Logout",
                        subtitle = "Sign out of your account safely",
                        iconTint = CoralError,
                        titleColor = CoralError,
                        onClick = onLogoutClick,
                        testTag = "menu_logout_button"
                    )
                }

                Spacer(Modifier.height(20.dp))
            }
        }
    }
}

@Composable
private fun StatCard(
    icon: ImageVector,
    label: String,
    value: String,
    modifier: Modifier = Modifier
) {
    GlassCard(
        modifier = modifier,
        cornerRadius = 18.dp,
        contentPadding = PaddingValues(14.dp),
        borderColor = SubtleBorder
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Surface(
                color = Turquoise.copy(alpha = 0.2f),
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier.size(34.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = icon,
                        contentDescription = label,
                        tint = CrystalCyan,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
            Spacer(Modifier.width(10.dp))
            Column {
                Text(
                    text = value,
                    style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                    color = FrostWhite,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelSmall,
                    color = MistText,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
private fun HomeMenuRow(
    icon: ImageVector,
    title: String,
    subtitle: String,
    onClick: () -> Unit,
    testTag: String,
    iconTint: androidx.compose.ui.graphics.Color = CrystalCyan,
    titleColor: androidx.compose.ui.graphics.Color = FrostWhite
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 12.dp)
            .testTag(testTag),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Surface(
            color = DarkCyan.copy(alpha = 0.9f),
            shape = RoundedCornerShape(12.dp),
            border = BorderStroke(1.dp, SubtleBorder),
            modifier = Modifier.size(40.dp)
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    imageVector = icon,
                    contentDescription = title,
                    tint = iconTint,
                    modifier = Modifier.size(20.dp)
                )
            }
        }
        Spacer(Modifier.width(14.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                color = titleColor
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodyMedium,
                color = MistText,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}
