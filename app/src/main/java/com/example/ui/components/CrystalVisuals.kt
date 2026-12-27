package com.example.ui.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CloudDone
import androidx.compose.material.icons.rounded.CloudOff
import androidx.compose.material.icons.rounded.CloudSync
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.R
import com.example.data.CrystalAvatar
import com.example.data.SyncStatus
import com.example.ui.theme.AmberContainer
import com.example.ui.theme.AmberWarn
import com.example.ui.theme.CrystalCyan
import com.example.ui.theme.CrystalCyanBright
import com.example.ui.theme.DarkCyan
import com.example.ui.theme.DeepNavy
import com.example.ui.theme.EmeraldOk
import com.example.ui.theme.FrostWhite
import com.example.ui.theme.GlassSurface
import com.example.ui.theme.OnCyan
import com.example.ui.theme.ScrimDark
import com.example.ui.theme.StrongBorder
import com.example.ui.theme.SubtleBorder
import com.example.ui.theme.Turquoise
import kotlin.math.sin
import kotlin.random.Random

private data class ParticleSpec(
    val xFrac: Float,
    val yOffset: Float,
    val speed: Float,
    val radiusDp: Float,
    val alpha: Float,
    val sway: Float
)

@Composable
fun CrystalValleyBackdrop(
    modifier: Modifier = Modifier,
    scrimStrength: Float = 0.56f,
    content: @Composable BoxScope.() -> Unit
) {
    val previewPainter = if (LocalInspectionMode.current) {
        painterResource(R.drawable.img_crystal_valley_bg)
    } else {
        null
    }

    val particles = remember {
        val rng = Random(42)
        List(24) {
            ParticleSpec(
                xFrac = rng.nextFloat(),
                yOffset = rng.nextFloat(),
                speed = 0.4f + rng.nextFloat() * 0.9f,
                radiusDp = 1.6f + rng.nextFloat() * 2.8f,
                alpha = 0.25f + rng.nextFloat() * 0.55f,
                sway = rng.nextFloat() * 6.283f
            )
        }
    }

    val transition = rememberInfiniteTransition(label = "particles")
    val drift by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 16000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "drift"
    )

    Box(modifier = modifier.fillMaxSize().background(DeepNavy)) {
        AsyncImage(
            model = R.drawable.img_crystal_valley_bg,
            contentDescription = null,
            placeholder = previewPainter,
            error = previewPainter,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize()
        )

        // Atmospheric twilight gradient scrim for crisp glassmorphism readability
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        0f to DeepNavy.copy(alpha = scrimStrength * 0.85f),
                        0.45f to DarkCyan.copy(alpha = scrimStrength * 0.6f),
                        1f to DeepNavy.copy(alpha = (scrimStrength + 0.34f).coerceAtMost(0.95f))
                    )
                )
        )

        // Subtle animated drifting cyan crystal embers
        Canvas(modifier = Modifier.fillMaxSize()) {
            particles.forEach { p ->
                val progress = (p.yOffset - drift * p.speed) % 1f
                val yNorm = if (progress < 0f) progress + 1f else progress
                val swayX = sin((drift * 6.283f + p.sway).toDouble()).toFloat() * 14.dp.toPx()
                val center = Offset(
                    x = size.width * p.xFrac + swayX,
                    y = size.height * yNorm
                )
                val r = p.radiusDp.dp.toPx()
                drawCircle(
                    color = CrystalCyan.copy(alpha = p.alpha * 0.35f),
                    radius = r * 2.4f,
                    center = center
                )
                drawCircle(
                    color = CrystalCyanBright.copy(alpha = p.alpha),
                    radius = r,
                    center = center
                )
            }
        }

        content()
    }
}

@Composable
fun GlassCard(
    modifier: Modifier = Modifier,
    borderColor: Color = SubtleBorder,
    backgroundColor: Color = GlassSurface,
    cornerRadius: Dp = 22.dp,
    contentPadding: PaddingValues = PaddingValues(20.dp),
    content: @Composable ColumnScope.() -> Unit
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(cornerRadius),
        color = backgroundColor,
        border = BorderStroke(1.dp, borderColor),
        tonalElevation = 0.dp
    ) {
        Column(
            modifier = Modifier.padding(contentPadding),
            content = content
        )
    }
}

@Composable
fun CrystalBrandEmblem(
    size: Dp = 44.dp,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .size(size)
            .clip(RoundedCornerShape(size * 0.28f))
            .background(
                Brush.linearGradient(
                    listOf(DarkCyan, DeepNavy)
                )
            )
            .border(1.dp, StrongBorder, RoundedCornerShape(size * 0.28f)),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.size(size * 0.64f)) {
            val w = this.size.width
            val h = this.size.height
            val outer = Path().apply {
                moveTo(w * 0.5f, 0f)
                lineTo(w * 0.88f, h * 0.38f)
                lineTo(w * 0.5f, h)
                lineTo(w * 0.12f, h * 0.38f)
                close()
            }
            drawPath(
                path = outer,
                brush = Brush.linearGradient(
                    colors = listOf(CrystalCyanBright, CrystalCyan, Turquoise),
                    start = Offset(0f, 0f),
                    end = Offset(w, h)
                )
            )
            val facet = Path().apply {
                moveTo(w * 0.5f, 0f)
                lineTo(w * 0.5f, h)
                lineTo(w * 0.12f, h * 0.38f)
                close()
            }
            drawPath(path = facet, color = FrostWhite.copy(alpha = 0.28f))
        }
    }
}

@Composable
fun CrystalAvatarImage(
    avatar: CrystalAvatar,
    size: Dp = 48.dp,
    isSelected: Boolean = false,
    modifier: Modifier = Modifier
) {
    val previewPainter = if (LocalInspectionMode.current) {
        painterResource(avatar.drawableRes)
    } else {
        null
    }
    Box(
        modifier = modifier
            .size(size)
            .clip(CircleShape)
            .border(
                width = if (isSelected) 2.5.dp else 1.5.dp,
                color = if (isSelected) CrystalCyanBright else SubtleBorder,
                shape = CircleShape
            )
            .background(DarkCyan)
    ) {
        AsyncImage(
            model = avatar.drawableRes,
            contentDescription = "${avatar.label} avatar",
            placeholder = previewPainter,
            error = previewPainter,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize()
        )
    }
}

@Composable
fun CrystalGlowButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    isLoading: Boolean = false,
    height: Dp = 56.dp,
    leadingIcon: (@Composable () -> Unit)? = null
) {
    val shape = RoundedCornerShape(16.dp)
    Button(
        onClick = onClick,
        enabled = enabled && !isLoading,
        shape = shape,
        colors = ButtonDefaults.buttonColors(
            containerColor = Color.Transparent,
            contentColor = OnCyan,
            disabledContainerColor = DarkCyan.copy(alpha = 0.7f),
            disabledContentColor = FrostWhite.copy(alpha = 0.45f)
        ),
        contentPadding = PaddingValues(0.dp),
        modifier = modifier
            .height(height)
            .shadow(
                elevation = if (enabled) 12.dp else 0.dp,
                shape = shape,
                ambientColor = CrystalCyan,
                spotColor = CrystalCyan
            )
            .background(
                brush = if (enabled && !isLoading) {
                    Brush.horizontalGradient(
                        listOf(CrystalCyanBright, CrystalCyan, Turquoise)
                    )
                } else {
                    Brush.horizontalGradient(
                        listOf(DarkCyan, DarkCyan)
                    )
                },
                shape = shape
            )
            .border(
                width = 1.dp,
                color = if (enabled) FrostWhite.copy(alpha = 0.65f) else SubtleBorder,
                shape = shape
            )
    ) {
        if (isLoading) {
            CircularProgressIndicator(
                modifier = Modifier.size(22.dp),
                color = OnCyan,
                strokeWidth = 2.5.dp
            )
        } else {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.padding(horizontal = 20.dp)
            ) {
                if (leadingIcon != null) {
                    leadingIcon()
                    Spacer(Modifier.width(10.dp))
                }
                Text(
                    text = text,
                    style = MaterialTheme.typography.labelLarge.copy(
                        fontWeight = FontWeight.ExtraBold
                    )
                )
            }
        }
    }
}

@Composable
fun SyncStatusBadge(
    status: SyncStatus,
    modifier: Modifier = Modifier
) {
    val (icon, label, tint, bg) = when (status) {
        SyncStatus.SYNCED -> Quad(Icons.Rounded.CloudDone, "Synced", EmeraldOk, DarkCyan.copy(alpha = 0.85f))
        SyncStatus.SYNCING -> Quad(Icons.Rounded.CloudSync, "Syncing…", CrystalCyan, DarkCyan.copy(alpha = 0.85f))
        SyncStatus.PENDING_OFFLINE -> Quad(Icons.Rounded.CloudOff, "Pending sync", AmberWarn, AmberContainer)
    }
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(999.dp),
        color = bg,
        border = BorderStroke(1.dp, tint.copy(alpha = 0.5f))
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = tint,
                modifier = Modifier.size(14.dp)
            )
            Spacer(Modifier.width(5.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = tint
            )
        }
    }
}

private data class Quad<A, B, C, D>(val first: A, val second: B, val third: C, val fourth: D)
