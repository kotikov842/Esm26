package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

private val ProCircuitColorScheme = darkColorScheme(
    primary = MajorGold,
    onPrimary = ObsidianBg,
    primaryContainer = MajorGoldSoft,
    onPrimaryContainer = MajorGoldBright,
    secondary = TacticalCyan,
    onSecondary = ObsidianBg,
    secondaryContainer = TacticalCyanSoft,
    onSecondaryContainer = TacticalCyan,
    tertiary = FlowEmerald,
    onTertiary = ObsidianBg,
    tertiaryContainer = FlowEmeraldSoft,
    onTertiaryContainer = FlowEmerald,
    error = TerrorRed,
    onError = Color.White,
    errorContainer = TerrorRedSoft,
    onErrorContainer = TerrorRed,
    background = ObsidianBg,
    onBackground = TextPrimary,
    surface = SlateSurface,
    onSurface = TextPrimary,
    surfaceVariant = SlateSurfaceElevated,
    onSurfaceVariant = TextSecondary,
    surfaceContainerLowest = ObsidianBg,
    surfaceContainerLow = SlateSurface,
    surfaceContainer = SlateSurfaceElevated,
    surfaceContainerHigh = SlateSurfaceHigh,
    outline = BorderSubtle,
    outlineVariant = Color(0xFF1F293B)
)

val ProCircuitShapes = Shapes(
    extraSmall = RoundedCornerShape(6.dp),
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(14.dp),
    large = RoundedCornerShape(18.dp),
    extraLarge = RoundedCornerShape(24.dp)
)

@Composable
fun ProCircuitTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = ProCircuitColorScheme,
        typography = Typography,
        shapes = ProCircuitShapes,
        content = content
    )
}
