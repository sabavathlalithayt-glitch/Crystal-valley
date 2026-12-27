package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val ColorOutlineSoft = androidx.compose.ui.graphics.Color(0x3349E6E0)

private val CrystalColorScheme = darkColorScheme(
    primary = CrystalCyan,
    onPrimary = OnCyan,
    primaryContainer = TurquoiseDeep,
    onPrimaryContainer = FrostWhite,
    secondary = Turquoise,
    onSecondary = OnCyan,
    secondaryContainer = DarkCyanElevated,
    onSecondaryContainer = FrostWhite,
    tertiary = CrystalCyanBright,
    onTertiary = OnCyan,
    background = DeepNavy,
    onBackground = FrostWhite,
    surface = DarkCyan,
    onSurface = FrostWhite,
    surfaceVariant = DeepNavyLight,
    onSurfaceVariant = MistText,
    outline = SubtleBorder,
    outlineVariant = ColorOutlineSoft,
    error = CoralError,
    onError = FrostWhite,
    errorContainer = CoralContainer,
    onErrorContainer = FrostWhite,
    scrim = ScrimDark
)

val CrystalShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun CrystalValleyTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = CrystalColorScheme,
        typography = CrystalTypography,
        shapes = CrystalShapes,
        content = content
    )
}
