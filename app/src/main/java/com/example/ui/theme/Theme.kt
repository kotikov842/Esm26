package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

private val ProCircuitColorScheme = darkColorScheme(
    primary = BroadcastGold,
    onPrimary = GraphiteBg,
    primaryContainer = BroadcastGoldSoft,
    onPrimaryContainer = BroadcastGoldBright,
    secondary = BroadcastGreen,
    onSecondary = GraphiteBg,
    secondaryContainer = BroadcastGreenSoft,
    onSecondaryContainer = BroadcastGreen,
    tertiary = BroadcastCtBlue,
    onTertiary = GraphiteBg,
    tertiaryContainer = BroadcastCtSoft,
    onTertiaryContainer = BroadcastCtBlue,
    error = BroadcastCrimson,
    onError = Color.White,
    errorContainer = BroadcastCrimsonSoft,
    onErrorContainer = BroadcastCrimson,
    background = GraphiteBg,
    onBackground = TextPrimary,
    surface = GraphiteSurface,
    onSurface = TextPrimary,
    surfaceVariant = GraphiteCard,
    onSurfaceVariant = TextSecondary,
    surfaceContainerLowest = GraphiteBg,
    surfaceContainerLow = GraphiteSurface,
    surfaceContainer = GraphiteElevated,
    surfaceContainerHigh = GraphiteHigh,
    outline = BroadcastBorder,
    outlineVariant = BroadcastHairline
)

val ProCircuitShapes = Shapes(
    extraSmall = RoundedCornerShape(4.dp),
    small = RoundedCornerShape(6.dp),
    medium = RoundedCornerShape(10.dp),
    large = RoundedCornerShape(14.dp),
    extraLarge = RoundedCornerShape(20.dp)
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
