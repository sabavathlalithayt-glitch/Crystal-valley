package com.example.ui.screens

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.ui.components.GlassCard
import com.example.ui.theme.CoralError
import com.example.ui.theme.CrystalCyan
import com.example.ui.theme.DarkCyan
import com.example.ui.theme.FrostWhite
import com.example.ui.theme.GlassSurfaceStrong
import com.example.ui.theme.MistText
import com.example.ui.theme.StrongBorder

@Composable
fun TextInfoDialog(
    title: String,
    sections: List<Pair<String, String>>,
    onDismiss: () -> Unit
) {
    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        GlassCard(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 28.dp),
            backgroundColor = GlassSurfaceStrong,
            borderColor = StrongBorder,
            contentPadding = PaddingValues(18.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleLarge,
                    color = FrostWhite,
                    modifier = Modifier.weight(1f)
                )
                IconButton(
                    onClick = onDismiss,
                    modifier = Modifier.testTag("info_dialog_close_button")
                ) {
                    Icon(Icons.Rounded.Close, contentDescription = "Close", tint = FrostWhite)
                }
            }
            Spacer(Modifier.height(8.dp))
            Column(modifier = Modifier.verticalScroll(rememberScrollState())) {
                sections.forEach { (heading, body) ->
                    Text(
                        text = heading,
                        style = MaterialTheme.typography.titleMedium,
                        color = CrystalCyan
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = body,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MistText
                    )
                    Spacer(Modifier.height(14.dp))
                }
            }
        }
    }
}

@Composable
fun HowToPlayDialog(onDismiss: () -> Unit) {
    TextInfoDialog(
        title = "HOW TO PLAY",
        sections = listOf(
            "Collect All 10 Crystals" to
                "Follow the glowing cyan dots on the top-right radar and tall light beams across the valley to gather all 10 crystals against the clock.",
            "Move & Look Around" to
                "Use the bottom-left arrows (◀ ▶) to steer or walk, bottom-right ▲ / ▼ / Brake controls to accelerate and stop. Drag on the right side of the screen to orbit the camera.",
            "Vehicles & Showroom" to
                "Visit the Showroom down the road to claim 7 free cars and 3 bikes (Sports car, Jeep, Police car, Banana car, Racer bike & more). Tap 'Start engine' before driving!",
            "Energy & Stops" to
                "Sprinting drains your energy bar. Stop at the Tea Shop for hot tea or relax at the Rest Stop and Park to recharge to 100%.",
            "Crystal City" to
                "Follow the endless winding road toward the pink dot on the radar to reach Crystal City and see the giant Crystal Golem and Sky Serpent statues.",
            "Sun & Hero Controls" to
                "Adjust the Sun Height slider or enable Auto Day for dynamic lighting. Tap Hero to switch between Neel, Mira, and Tara anytime."
        ),
        onDismiss = onDismiss
    )
}

@Composable
fun AboutDialog(onDismiss: () -> Unit) {
    TextInfoDialog(
        title = "ABOUT CRYSTAL VALLEY",
        sections = listOf(
            "The World" to
                "Crystal Valley is a 3D open-world adventure featuring procedural Perlin terrain, winding roads, shimmering water shaders, swaying grass, volumetric clouds, anime-style characters, and Crystal City.",
            "Cloud Accounts" to
                "Your unique username, avatar, collected crystals, best times, and total play time are securely synchronized with Cloud Firestore and protected by owner-only access rules.",
            "Version" to "Crystal Valley v1.0 — Android Edition"
        ),
        onDismiss = onDismiss
    )
}

@Composable
fun PrivacyPolicyDialog(onDismiss: () -> Unit) {
    TextInfoDialog(
        title = "PRIVACY POLICY",
        sections = listOf(
            "Data We Store" to
                "We store your Google account ID, email address (visible strictly to you), chosen username, avatar, settings, and gameplay progress (crystals, runs, best time, play time) in Cloud Firestore.",
            "What Other Players See" to
                "Only your public username, selected avatar, crystal count, completed runs, and best time appear on the Crystal Leaderboard. Your email address is never shared with other players.",
            "Passwords & Security" to
                "Authentication uses Google Sign-In via Android Credential Manager. No passwords are ever collected, logged, or stored by Crystal Valley."
        ),
        onDismiss = onDismiss
    )
}

@Composable
fun TermsDialog(onDismiss: () -> Unit) {
    TextInfoDialog(
        title = "TERMS & CONDITIONS",
        sections = listOf(
            "Player Names" to
                "Choose a respectful, unique username between 3 and 16 characters using only letters, numbers, and underscores.",
            "Fair Play" to
                "Please enjoy Crystal Valley fairly. Cloud save rules validate gameplay metrics and prevent unauthorized modifications to other players' accounts.",
            "Offline Play" to
                "If your connection drops, progress stays safe locally and syncs automatically when you reconnect."
        ),
        onDismiss = onDismiss
    )
}

@Composable
fun LogoutConfirmDialog(
    onConfirm: () -> Unit,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = DarkCyan,
        titleContentColor = FrostWhite,
        textContentColor = MistText,
        title = { Text("Sign out of Crystal Valley?") },
        text = { Text("Your crystals and stats are saved to your account. You can sign back in anytime with Google.") },
        confirmButton = {
            Button(
                onClick = onConfirm,
                colors = ButtonDefaults.buttonColors(
                    containerColor = CoralError,
                    contentColor = FrostWhite
                ),
                modifier = Modifier.testTag("confirm_logout_button")
            ) {
                Text("Logout")
            }
        },
        dismissButton = {
            TextButton(
                onClick = onDismiss,
                modifier = Modifier.testTag("cancel_logout_button")
            ) {
                Text("Cancel", color = CrystalCyan)
            }
        }
    )
}
