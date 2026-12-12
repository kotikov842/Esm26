package com.example.ui.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.model.CompetitiveTier
import com.example.ui.theme.EsportsTeal
import com.example.ui.theme.FlowEmerald
import com.example.ui.theme.MajorGold
import com.example.ui.theme.MonoFontFamily
import com.example.ui.theme.ObsidianBg
import com.example.ui.theme.TacticalCyan
import com.example.ui.theme.TerrorRed
import com.example.viewmodel.InterviewTone
import com.example.viewmodel.PendingInterview

@Composable
fun TacticalCard(
    modifier: Modifier = Modifier,
    accentColor: Color? = null,
    containerColor: Color = MaterialTheme.colorScheme.surface,
    onClick: (() -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit
) {
    val border = BorderStroke(
        width = 1.dp,
        color = accentColor?.copy(alpha = 0.5f) ?: MaterialTheme.colorScheme.outline
    )
    if (onClick != null) {
        Card(
            onClick = onClick,
            modifier = modifier,
            shape = MaterialTheme.shapes.medium,
            colors = CardDefaults.cardColors(containerColor = containerColor),
            border = border
        ) {
            Column(modifier = Modifier.padding(12.dp), content = content)
        }
    } else {
        Card(
            modifier = modifier,
            shape = MaterialTheme.shapes.medium,
            colors = CardDefaults.cardColors(containerColor = containerColor),
            border = border
        ) {
            Column(modifier = Modifier.padding(12.dp), content = content)
        }
    }
}

@Composable
fun OrgCrestBadge(
    tag: String,
    primaryHex: String = "#14B8A6",
    secondaryHex: String = "#0F172A",
    size: Dp = 42.dp,
    modifier: Modifier = Modifier
) {
    val primary = parseHexColor(primaryHex, EsportsTeal)
    val secondary = parseHexColor(secondaryHex, ObsidianBg)

    Box(
        modifier = modifier.size(size),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = this.size.width
            val h = this.size.height
            val shield = Path().apply {
                moveTo(w * 0.5f, h * 0.04f)
                lineTo(w * 0.92f, h * 0.20f)
                lineTo(w * 0.86f, h * 0.68f)
                lineTo(w * 0.5f, h * 0.96f)
                lineTo(w * 0.14f, h * 0.68f)
                lineTo(w * 0.08f, h * 0.20f)
                close()
            }
            drawPath(
                path = shield,
                brush = Brush.verticalGradient(listOf(secondary, ObsidianBg))
            )
            drawPath(
                path = shield,
                color = primary,
                style = Stroke(width = w * 0.06f)
            )
        }
        Text(
            text = tag.take(4),
            fontFamily = MonoFontFamily,
            fontWeight = FontWeight.Bold,
            fontSize = (size.value * 0.26f).sp,
            color = primary,
            maxLines = 1
        )
    }
}

@Composable
fun ProAvatarBadge(
    avatarIndex: Int,
    size: Dp = 56.dp,
    modifier: Modifier = Modifier
) {
    val rimColor = when (avatarIndex % 4) {
        0 -> EsportsTeal
        1 -> FlowEmerald
        2 -> MajorGold
        else -> TacticalCyan
    }
    Box(
        modifier = modifier
            .size(size)
            .clip(RoundedCornerShape(12.dp))
            .border(2.dp, rimColor, RoundedCornerShape(12.dp))
    ) {
        Image(
            painter = painterResource(id = R.drawable.img_player_avatar_1797083563358),
            contentDescription = stringResource(R.string.cd_player_avatar),
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize()
        )
    }
}

@Composable
fun TierBadge(
    tierLevel: Int,
    modifier: Modifier = Modifier
) {
    val tier = CompetitiveTier.fromLevel(tierLevel)
    val bg = when (tier) {
        CompetitiveTier.MAJOR -> MaterialTheme.colorScheme.tertiaryContainer
        CompetitiveTier.TIER_1 -> MaterialTheme.colorScheme.primaryContainer
        CompetitiveTier.TIER_2 -> MaterialTheme.colorScheme.secondaryContainer
        CompetitiveTier.TIER_3 -> MaterialTheme.colorScheme.surfaceContainerHigh
    }
    val fg = when (tier) {
        CompetitiveTier.MAJOR -> MajorGold
        CompetitiveTier.TIER_1 -> EsportsTeal
        CompetitiveTier.TIER_2 -> FlowEmerald
        CompetitiveTier.TIER_3 -> MaterialTheme.colorScheme.onSurfaceVariant
    }
    Surface(
        modifier = modifier,
        color = bg,
        shape = RoundedCornerShape(6.dp),
        border = BorderStroke(1.dp, fg.copy(alpha = 0.45f))
    ) {
        Text(
            text = tier.shortLabel,
            style = MaterialTheme.typography.labelSmall,
            color = fg,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
        )
    }
}

@Composable
fun PillTag(
    text: String,
    color: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        color = color.copy(alpha = 0.14f),
        shape = RoundedCornerShape(6.dp),
        border = BorderStroke(1.dp, color.copy(alpha = 0.45f))
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelSmall,
            color = color,
            fontWeight = FontWeight.Bold,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp)
        )
    }
}

@Composable
fun StatProgressRow(
    label: String,
    value: Int,
    maxValue: Int = 100,
    barColor: Color,
    suffix: String = "",
    modifier: Modifier = Modifier
) {
    val fraction by animateFloatAsState(
        targetValue = (value.toFloat() / maxValue.coerceAtLeast(1)).coerceIn(0f, 1f),
        animationSpec = spring(dampingRatio = 0.8f),
        label = "stat_bar"
    )
    Column(modifier = modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f)
            )
            Text(
                text = "$value$suffix",
                style = MaterialTheme.typography.labelMedium,
                color = barColor,
                fontWeight = FontWeight.Bold
            )
        }
        Spacer(Modifier.height(4.dp))
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(6.dp)
                .clip(RoundedCornerShape(3.dp))
                .background(MaterialTheme.colorScheme.surfaceContainerHigh)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth(fraction)
                    .height(6.dp)
                    .clip(RoundedCornerShape(3.dp))
                    .background(barColor)
            )
        }
    }
}

@Composable
fun HudMetricTile(
    label: String,
    value: String,
    valueColor: Color = MaterialTheme.colorScheme.onSurface,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        color = MaterialTheme.colorScheme.surfaceVariant,
        shape = MaterialTheme.shapes.small,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
            horizontalAlignment = Alignment.Start
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(Modifier.height(2.dp))
            Text(
                text = value,
                fontFamily = MonoFontFamily,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                color = valueColor,
                maxLines = 1
            )
        }
    }
}

@Composable
fun SectionHeader(
    title: String,
    trailing: String? = null,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onBackground,
            fontWeight = FontWeight.Bold
        )
        if (trailing != null) {
            Text(
                text = trailing,
                style = MaterialTheme.typography.labelMedium,
                color = EsportsTeal
            )
        }
    }
}

@Composable
fun PostMatchInterviewDialog(
    interview: PendingInterview,
    onSelectTone: (InterviewTone) -> Unit
) {
    AlertDialog(
        onDismissRequest = { onSelectTone(InterviewTone.HUMBLE) },
        containerColor = MaterialTheme.colorScheme.surface,
        icon = {
            Icon(
                imageVector = Icons.Filled.Mic,
                contentDescription = "Интервью",
                tint = EsportsTeal
            )
        },
        title = {
            Text(
                text = "Эфир после матча (${interview.scoreLine})",
                style = MaterialTheme.typography.headlineSmall,
                color = MaterialTheme.colorScheme.onSurface
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = interview.question,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    InterviewTone.entries.forEach { tone ->
                        val accent = when (tone) {
                            InterviewTone.HUMBLE -> FlowEmerald
                            InterviewTone.SHOWMAN -> MajorGold
                            InterviewTone.COLD_GRINDER -> EsportsTeal
                        }
                        TacticalCard(
                            accentColor = accent,
                            containerColor = MaterialTheme.colorScheme.surfaceVariant,
                            onClick = { onSelectTone(tone) },
                            modifier = Modifier
                                .weight(1f)
                                .minimumInteractiveComponentSize()
                                .testTag("interview_${tone.name.lowercase()}")
                        ) {
                            Text(
                                text = tone.title,
                                style = MaterialTheme.typography.titleSmall,
                                color = accent
                            )
                            Spacer(Modifier.height(2.dp))
                            Text(
                                text = tone.subtitle,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
        },
        confirmButton = {}
    )
}

fun parseHexColor(hex: String, fallback: Color): Color = runCatching {
    Color(android.graphics.Color.parseColor(hex))
}.getOrDefault(fallback)

fun tiltColor(tilt: Int): Color = when {
    tilt >= 65 -> TerrorRed
    tilt >= 35 -> MajorGold
    else -> FlowEmerald
}

fun energyColor(energy: Int): Color = when {
    energy <= 25 -> TerrorRed
    energy <= 50 -> MajorGold
    else -> EsportsTeal
}

fun formatCompact(value: Int): String = when {
    value >= 1_000_000 -> "${"%.1f".format(value / 1_000_000f)}M"
    value >= 1_000 -> "${"%.1f".format(value / 1_000f)}K"
    else -> value.toString()
}
