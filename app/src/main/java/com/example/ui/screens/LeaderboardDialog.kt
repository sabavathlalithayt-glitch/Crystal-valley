package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.data.CrystalAvatar
import com.example.data.PublicPlayer
import com.example.data.UiState
import com.example.data.formatClock
import com.example.ui.components.CrystalAvatarImage
import com.example.ui.components.GlassCard
import com.example.ui.theme.AmberWarn
import com.example.ui.theme.CrystalCyan
import com.example.ui.theme.DarkCyan
import com.example.ui.theme.FrostWhite
import com.example.ui.theme.GlassSurfaceStrong
import com.example.ui.theme.MistText
import com.example.ui.theme.StrongBorder
import com.example.ui.theme.SubtleBorder

@Composable
fun LeaderboardDialog(
    state: UiState<List<PublicPlayer>>,
    currentUid: String,
    onDismiss: () -> Unit
) {
    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        GlassCard(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 18.dp, vertical = 28.dp),
            backgroundColor = GlassSurfaceStrong,
            borderColor = StrongBorder,
            contentPadding = PaddingValues(18.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Rounded.EmojiEvents,
                    contentDescription = null,
                    tint = AmberWarn,
                    modifier = Modifier.size(26.dp)
                )
                Spacer(Modifier.width(10.dp))
                Text(
                    text = "CRYSTAL LEADERBOARD",
                    style = MaterialTheme.typography.titleLarge,
                    color = FrostWhite,
                    modifier = Modifier.weight(1f)
                )
                IconButton(
                    onClick = onDismiss,
                    modifier = Modifier.testTag("leaderboard_close_button")
                ) {
                    Icon(Icons.Rounded.Close, contentDescription = "Close leaderboard", tint = FrostWhite)
                }
            }
            Text(
                text = "Public explorer rankings — emails remain private.",
                style = MaterialTheme.typography.labelSmall,
                color = MistText
            )

            Spacer(Modifier.height(14.dp))

            when (state) {
                UiState.Loading -> Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(180.dp),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator(color = CrystalCyan)
                }
                is UiState.Error -> Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(160.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = state.message,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MistText,
                        textAlign = TextAlign.Center
                    )
                }
                is UiState.Success -> {
                    val players = state.data
                    if (players.isEmpty()) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(160.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "Be the first explorer to collect crystals and claim #1!",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MistText,
                                textAlign = TextAlign.Center
                            )
                        }
                    } else {
                        LazyColumn(
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(max = 380.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            itemsIndexed(players, key = { _, p -> p.uid }) { index, player ->
                                val isMe = player.uid == currentUid
                                Surface(
                                    color = if (isMe) DarkCyan else DarkCyan.copy(alpha = 0.55f),
                                    shape = RoundedCornerShape(14.dp),
                                    border = BorderStroke(
                                        width = if (isMe) 1.5.dp else 1.dp,
                                        color = if (isMe) CrystalCyan else SubtleBorder
                                    ),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = "#${index + 1}",
                                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                            color = if (index < 3) AmberWarn else MistText,
                                            modifier = Modifier.width(34.dp)
                                        )
                                        CrystalAvatarImage(
                                            avatar = CrystalAvatar.fromKey(player.avatar),
                                            size = 38.dp,
                                            isSelected = isMe
                                        )
                                        Spacer(Modifier.width(10.dp))
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = if (isMe) "${player.username} (You)" else player.username,
                                                style = MaterialTheme.typography.titleMedium,
                                                color = FrostWhite,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                            Text(
                                                text = "${player.gamesPlayed} runs • Best ${formatClock(player.bestTimeSec)}",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = MistText
                                            )
                                        }
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Icon(
                                                imageVector = Icons.Rounded.AutoAwesome,
                                                contentDescription = null,
                                                tint = CrystalCyan,
                                                modifier = Modifier.size(16.dp)
                                            )
                                            Spacer(Modifier.width(4.dp))
                                            Text(
                                                text = player.totalCrystals.toString(),
                                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                                color = CrystalCyan
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
