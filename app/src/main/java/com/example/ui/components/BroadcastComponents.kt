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
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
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
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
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
import com.example.ui.theme.BroadcastBorder
import com.example.ui.theme.BroadcastCrimson
import com.example.ui.theme.BroadcastCtBlue
import com.example.ui.theme.BroadcastGold
import com.example.ui.theme.BroadcastGreen
import com.example.ui.theme.DisplayFontFamily
import com.example.ui.theme.GraphiteBg
import com.example.ui.theme.GraphiteCard
import com.example.ui.theme.GraphiteElevated
import com.example.ui.theme.GraphiteHigh
import com.example.ui.theme.GraphiteSurface
import com.example.ui.theme.MonoFontFamily
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.viewmodel.InterviewTone
import com.example.viewmodel.PendingInterview

/**
 * Refined Broadcast Panel — graphite charcoal surface with hairline border
 * and optional crisp top/side highlight strip instead of heavy glowing frames.
 */
@Composable
fun TacticalCard(
    modifier: Modifier = Modifier,
    accentColor: Color? = null,
    containerColor: Color = GraphiteCard,
    onClick: (() -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit
) {
    val border = BorderStroke(
        width = if (accentColor != null) 1.2.dp else 1.dp,
        color = accentColor?.copy(alpha = 0.55f) ?: BroadcastBorder
    )
    if (onClick != null) {
        Card(
            onClick = onClick,
            modifier = modifier,
            shape = MaterialTheme.shapes.medium,
            colors = CardDefaults.cardColors(containerColor = containerColor),
            border = border
        ) {
            Column(modifier = Modifier.padding(14.dp), content = content)
        }
    } else {
        Card(
            modifier = modifier,
            shape = MaterialTheme.shapes.medium,
            colors = CardDefaults.cardColors(containerColor = containerColor),
            border = border
        ) {
            Column(modifier = Modifier.padding(14.dp), content = content)
        }
    }
}

/**
 * Primary Esports Broadcast Gold CTA Button (high-contrast dark ink on #F5B700).
 */
@Composable
fun BroadcastGoldButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    showArrow: Boolean = true
) {
    Button(
        onClick = onClick,
        enabled = enabled,
        shape = RoundedCornerShape(8.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = BroadcastGold,
            contentColor = GraphiteBg,
            disabledContainerColor = GraphiteHigh,
            disabledContentColor = TextMuted
        ),
        contentPadding = PaddingValues(horizontal = 20.dp, vertical = 12.dp),
        modifier = modifier
            .height(50.dp)
            .minimumInteractiveComponentSize()
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.Bold,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        if (showArrow) {
            Spacer(Modifier.width(8.dp))
            Icon(
                imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                contentDescription = null,
                modifier = Modifier.size(18.dp)
            )
        }
    }
}

/**
 * Broadcast Circular Chemistry Gauge (Esports Manager / Pro Sports Broadcast style).
 */
@Composable
fun ChemistryDonutGauge(
    percent: Int,
    label: String = "Командная химия",
    size: Dp = 112.dp,
    modifier: Modifier = Modifier
) {
    val clamped = percent.coerceIn(0, 100)
    val animatedSweep by animateFloatAsState(
        targetValue = (clamped / 100f) * 360f,
        animationSpec = spring(dampingRatio = 0.8f),
        label = "chemistry_gauge"
    )
    val ringColor = when {
        clamped >= 75 -> BroadcastGreen
        clamped >= 50 -> BroadcastGold
        else -> BroadcastCrimson
    }

    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.titleSmall,
            color = TextPrimary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        Spacer(Modifier.height(10.dp))
        Box(
            modifier = Modifier.size(size),
            contentAlignment = Alignment.Center
        ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val strokeWidth = 10.dp.toPx()
                val pad = strokeWidth / 2f
                val arcSize = Size(this.size.width - strokeWidth, this.size.height - strokeWidth)
                drawArc(
                    color = GraphiteHigh,
                    startAngle = 0f,
                    sweepAngle = 360f,
                    useCenter = false,
                    topLeft = Offset(pad, pad),
                    size = arcSize,
                    style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
                )
                drawArc(
                    color = ringColor,
                    startAngle = -90f,
                    sweepAngle = animatedSweep,
                    useCenter = false,
                    topLeft = Offset(pad, pad),
                    size = arcSize,
                    style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
                )
            }
            Text(
                text = "$clamped%",
                fontFamily = DisplayFontFamily,
                fontSize = 24.sp,
                color = TextPrimary
            )
        }
    }
}

/**
 * 5-Bar Ascending Broadcast Form Indicator (like Esports Broadcast team cards).
 */
@Composable
fun FormBarsIndicator(
    formPercent: Int,
    modifier: Modifier = Modifier,
    barColor: Color = BroadcastGreen
) {
    val filledBars = when {
        formPercent >= 85 -> 5
        formPercent >= 70 -> 4
        formPercent >= 55 -> 3
        formPercent >= 40 -> 2
        else -> 1
    }
    Row(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(3.dp),
        verticalAlignment = Alignment.Bottom
    ) {
        for (i in 1..5) {
            val h = (7 + i * 3).dp
            Box(
                modifier = Modifier
                    .width(6.dp)
                    .height(h)
                    .clip(RoundedCornerShape(2.dp))
                    .background(if (i <= filledBars) barColor else GraphiteHigh)
            )
        }
    }
}

/**
 * Clean Broadcast Horizontal Sub-Tab Strip with Gold bottom underline.
 */
@Composable
fun BroadcastSubTabBar(
    tabs: List<String>,
    selectedIndex: Int,
    onSelect: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(20.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        tabs.forEachIndexed { idx, title ->
            val active = idx == selectedIndex
            Surface(
                onClick = { onSelect(idx) },
                color = Color.Transparent,
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .testTag("subtab_$idx")
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.padding(horizontal = 4.dp, vertical = 6.dp)
                ) {
                    Text(
                        text = title,
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = if (active) FontWeight.Bold else FontWeight.Medium,
                        color = if (active) BroadcastGold else TextSecondary,
                        maxLines = 1
                    )
                    Spacer(Modifier.height(6.dp))
                    Box(
                        modifier = Modifier
                            .width(if (active) 56.dp else 0.dp)
                            .height(2.5.dp)
                            .clip(RoundedCornerShape(2.dp))
                            .background(if (active) BroadcastGold else Color.Transparent)
                    )
                }
            }
        }
    }
}

@Composable
fun OrgCrestBadge(
    tag: String,
    primaryHex: String = "#F5B700",
    secondaryHex: String = "#181D27",
    size: Dp = 44.dp,
    modifier: Modifier = Modifier
) {
    val primary = parseHexColor(primaryHex, BroadcastGold)
    val secondary = parseHexColor(secondaryHex, GraphiteCard)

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
                brush = Brush.verticalGradient(listOf(secondary, GraphiteBg))
            )
            drawPath(
                path = shield,
                color = primary,
                style = Stroke(width = w * 0.065f)
            )
        }
        Text(
            text = tag.take(4),
            fontFamily = MonoFontFamily,
            fontWeight = FontWeight.Bold,
            fontSize = (size.value * 0.25f).sp,
            color = primary,
            maxLines = 1
        )
    }
}

@Composable
fun ProAvatarBadge(
    avatarIndex: Int,
    size: Dp = 56.dp,
    modifier: Modifier = Modifier,
    highlighted: Boolean = true
) {
    val rimColor = if (highlighted) {
        BroadcastGold
    } else {
        when (avatarIndex % 4) {
            0 -> BroadcastBorder
            1 -> BroadcastCtBlue.copy(alpha = 0.65f)
            2 -> BroadcastGreen.copy(alpha = 0.65f)
            else -> BroadcastGold.copy(alpha = 0.65f)
        }
    }
    Box(
        modifier = modifier
            .size(size)
            .clip(RoundedCornerShape(10.dp))
            .background(GraphiteElevated)
            .border(1.5.dp, rimColor, RoundedCornerShape(10.dp))
    ) {
        Image(
            painter = painterResource(id = R.drawable.img_player_avatar_1797083563358),
            contentDescription = stringResource(R.string.cd_player_avatar),
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize()
        )
    }
}

/**
 * Stylized Circular Staff/Agent Portrait Avatar with subtle initial/role badge.
 */
@Composable
fun StaffPortraitAvatar(
    initials: String,
    accentColor: Color = BroadcastGold,
    size: Dp = 48.dp,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .size(size)
            .clip(CircleShape)
            .background(
                Brush.linearGradient(
                    listOf(GraphiteElevated, GraphiteSurface)
                )
            )
            .border(1.5.dp, accentColor.copy(alpha = 0.7f), CircleShape),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = initials.take(2).uppercase(),
            fontFamily = DisplayFontFamily,
            fontSize = (size.value * 0.34f).sp,
            color = accentColor,
            maxLines = 1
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
        CompetitiveTier.MAJOR -> BroadcastGold.copy(alpha = 0.16f)
        CompetitiveTier.TIER_1 -> BroadcastCtBlue.copy(alpha = 0.15f)
        CompetitiveTier.TIER_2 -> BroadcastGreen.copy(alpha = 0.15f)
        CompetitiveTier.TIER_3 -> GraphiteHigh
    }
    val fg = when (tier) {
        CompetitiveTier.MAJOR -> BroadcastGold
        CompetitiveTier.TIER_1 -> BroadcastCtBlue
        CompetitiveTier.TIER_2 -> BroadcastGreen
        CompetitiveTier.TIER_3 -> TextSecondary
    }
    Surface(
        modifier = modifier,
        color = bg,
        shape = RoundedCornerShape(5.dp),
        border = BorderStroke(1.dp, fg.copy(alpha = 0.45f))
    ) {
        Text(
            text = tier.shortLabel,
            style = MaterialTheme.typography.labelSmall,
            color = fg,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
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
        shape = RoundedCornerShape(5.dp),
        border = BorderStroke(1.dp, color.copy(alpha = 0.4f))
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelSmall,
            color = color,
            fontWeight = FontWeight.Bold,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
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
                color = TextSecondary,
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
                .background(GraphiteHigh)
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
    valueColor: Color = TextPrimary,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        color = GraphiteElevated,
        shape = RoundedCornerShape(7.dp),
        border = BorderStroke(1.dp, BroadcastBorder)
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 11.dp, vertical = 8.dp),
            horizontalAlignment = Alignment.Start
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = TextSecondary,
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
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Box(
                modifier = Modifier
                    .width(3.dp)
                    .height(18.dp)
                    .clip(RoundedCornerShape(2.dp))
                    .background(BroadcastGold)
            )
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                color = TextPrimary,
                fontWeight = FontWeight.Bold
            )
        }
        if (trailing != null) {
            Text(
                text = trailing,
                style = MaterialTheme.typography.labelMedium,
                color = BroadcastGold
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
        containerColor = GraphiteSurface,
        icon = {
            Icon(
                imageVector = Icons.Filled.Mic,
                contentDescription = "Интервью",
                tint = BroadcastGold
            )
        },
        title = {
            Text(
                text = "Прямой эфир • Интервью (${interview.scoreLine})",
                style = MaterialTheme.typography.headlineSmall,
                color = TextPrimary
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = interview.question,
                    style = MaterialTheme.typography.bodyMedium,
                    color = TextSecondary
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    InterviewTone.entries.forEach { tone ->
                        val accent = when (tone) {
                            InterviewTone.HUMBLE -> BroadcastGreen
                            InterviewTone.SHOWMAN -> BroadcastGold
                            InterviewTone.COLD_GRINDER -> BroadcastCtBlue
                        }
                        TacticalCard(
                            accentColor = accent,
                            containerColor = GraphiteElevated,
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
                            Spacer(Modifier.height(4.dp))
                            Text(
                                text = tone.subtitle,
                                style = MaterialTheme.typography.bodySmall,
                                color = TextSecondary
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
    tilt >= 65 -> BroadcastCrimson
    tilt >= 35 -> BroadcastGold
    else -> BroadcastGreen
}

fun energyColor(energy: Int): Color = when {
    energy <= 25 -> BroadcastCrimson
    energy <= 50 -> BroadcastGold
    else -> BroadcastGreen
}

fun formatCompact(value: Int): String = when {
    value >= 1_000_000 -> "${"%.1f".format(value / 1_000_000f)}M"
    value >= 1_000 -> "${"%.1f".format(value / 1_000f)}K"
    else -> value.toString()
}
