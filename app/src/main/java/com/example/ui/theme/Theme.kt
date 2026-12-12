package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

private val ProCircuitColorScheme = darkColorScheme(
    primary = EsportsTeal,
    onPrimary = ObsidianBg,
    primaryContainer = EsportsTealSoft,
    onPrimaryContainer = EsportsTealBright,
    secondary = FlowEmerald,
    onSecondary = ObsidianBg,
    secondaryContainer = FlowEmeraldSoft,
    onSecondaryContainer = FlowEmerald,
    tertiary = MajorGold,
    onTertiary = ObsidianBg,
    tertiaryContainer = MajorGoldSoft,
    onTertiaryContainer = MajorGoldBright,
    error = TerrorRed,
    onError = Color.White,
    errorContainer = TerrorRedSoft,
    onErrorContainer = TerrorRed,
    background = ObsidianBg,
    onBackground = TextPrimary,
    surface = NavySurface,
    onSurface = TextPrimary,
    surfaceVariant = SlateSurface,
    onSurfaceVariant = TextSecondary,
    surfaceContainerLowest = ObsidianBg,
    surfaceContainerLow = NavySurface,
    surfaceContainer = SlateSurfaceElevated,
    surfaceContainerHigh = SlateSurfaceHigh,
    outline = BorderSubtle,
    outlineVariant = Color(0xFF1B2740)
)

val ProCircuitShapes = Shapes(
    extraSmall = RoundedCornerShape(4.dp),
    small = RoundedCornerShape(8.dp),
    medium = RoundedCornerShape(12.dp),
    large = RoundedCornerShape(16.dp),
    extraLarge = RoundedCornerShape(22.dp)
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
