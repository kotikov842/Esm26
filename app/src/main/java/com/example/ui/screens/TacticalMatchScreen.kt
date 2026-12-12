package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.FastForward
import androidx.compose.material.icons.filled.GpsFixed
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.roster.RosterDatabaseSnapshot
import com.example.domain.BuyOption
import com.example.domain.MatchCommentaryLine
import com.example.domain.MatchPhase
import com.example.domain.MatchState
import com.example.domain.MatchViewMode
import com.example.domain.MicroChoice
import com.example.domain.TacticalAction
import com.example.domain.TacticalMatchEngine
import com.example.domain.TacticalZone
import com.example.ui.components.HudMetricTile
import com.example.ui.components.OrgCrestBadge
import com.example.ui.components.PillTag
import com.example.ui.components.TacticalCard
import com.example.ui.components.tiltColor
import com.example.ui.theme.CtBlue
import com.example.ui.theme.EsportsTeal
import com.example.ui.theme.FlowEmerald
import com.example.ui.theme.MajorGold
import com.example.ui.theme.MonoFontFamily
import com.example.ui.theme.ObsidianBg
import com.example.ui.theme.ObsidianCard
import com.example.ui.theme.ObsidianSurface
import com.example.ui.theme.TacticalCyan
import com.example.ui.theme.TerrorRed
import kotlin.math.roundToInt

@Composable
fun TacticalMatchScreen(
    match: MatchState,
    rosterDb: RosterDatabaseSnapshot,
    onSwitchMode: (MatchViewMode) -> Unit,
    onSelectBuy: (BuyOption) -> Unit,
    onSelectTactic: (TacticalAction) -> Unit,
    onSelectMicro: (MicroChoice) -> Unit,
    onNextRound: () -> Unit,
    onBroadcastNextRound: () -> Unit,
    onFastSim: () -> Unit,
    onCompleteMatch: () -> Unit
) {
    BackHandler {
        if (match.phase == MatchPhase.MATCH_COMPLETE) {
            onCompleteMatch()
        } else {
            onFastSim()
        }
    }

    val myTeamMeta = rosterDb.teams.find { it.tag.equals(match.playerTeamTag, ignoreCase = true) }
    val oppTeamMeta = rosterDb.teams.find { it.teamId == match.opponentTeamId }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(ObsidianBg)
            .safeDrawingPadding()
            .padding(horizontal = 14.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        // TOP BROADCAST SCOREBOARD + MODE SWITCHER
        BroadcastScoreboardHeader(
            match = match,
            myPrimary = myTeamMeta?.primaryColorHex ?: "#14B8A6",
            mySecondary = myTeamMeta?.secondaryColorHex ?: "#0F172A",
            oppPrimary = oppTeamMeta?.primaryColorHex ?: "#EF4444",
            oppSecondary = oppTeamMeta?.secondaryColorHex ?: "#1E1B2E",
            onSwitchMode = onSwitchMode
        )

        // MAIN 2-PANE LANDSCAPE MATCH WORKSPACE
        Row(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // LEFT PANE (47%): 2D Radar + KillFeed + Live CS2 Telemetry
            Column(
                modifier = Modifier
                    .weight(0.47f)
                    .fillMaxHeight(),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                TacticalRadarCard(
                    match = match,
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                )
                LiveTelemetryStrip(match = match)
            }

            // RIGHT PANE (53%): Interactive Phase Deck / Text Broadcast / Post-Match Summary
            Column(
                modifier = Modifier
                    .weight(0.53f)
                    .fillMaxHeight()
            ) {
                AnimatedContent(
                    targetState = Pair(match.phase, match.viewMode),
                    label = "match_phase_pane",
                    modifier = Modifier.fillMaxSize()
                ) { (phase, mode) ->
                    when {
                        phase == MatchPhase.MATCH_COMPLETE -> {
                            MatchCompleteReportPane(
                                match = match,
                                onCompleteMatch = onCompleteMatch
                            )
                        }
                        mode == MatchViewMode.TEXT_BROADCAST -> {
                            TextBroadcastPane(
                                match = match,
                                onBroadcastNextRound = onBroadcastNextRound,
                                onFastSim = onFastSim
                            )
                        }
                        else -> {
                            TacticalDecisionDeckPane(
                                match = match,
                                onSelectBuy = onSelectBuy,
                                onSelectTactic = onSelectTactic,
                                onSelectMicro = onSelectMicro,
                                onNextRound = onNextRound,
                                onFastSim = onFastSim
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun BroadcastScoreboardHeader(
    match: MatchState,
    myPrimary: String,
    mySecondary: String,
    oppPrimary: String,
    oppSecondary: String,
    onSwitchMode: (MatchViewMode) -> Unit
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        color = ObsidianSurface,
        shape = MaterialTheme.shapes.medium,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            // Match & Map info
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.weight(0.32f)
            ) {
                PillTag(
                    text = if (match.isPlayerCT) "CT" else "T",
                    color = if (match.isPlayerCT) CtBlue else MajorGold
                )
                Column {
                    Text(
                        text = "${match.mapSpec.name} • R${match.roundNumber}${if (match.isOvertime) " OT" else ""}",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = "${match.tournamentName} (${match.tournamentStage})",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            // Center Score Bug
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.weight(0.34f),
            ) {
                Spacer(Modifier.weight(1f))
                OrgCrestBadge(
                    tag = match.playerTeamTag,
                    primaryHex = myPrimary,
                    secondaryHex = mySecondary,
                    size = 34.dp
                )
                Text(
                    text = match.playerTeamTag,
                    style = MaterialTheme.typography.titleSmall,
                    color = EsportsTeal,
                    fontWeight = FontWeight.Bold
                )
                Surface(
                    color = ObsidianCard,
                    shape = RoundedCornerShape(8.dp),
                    border = BorderStroke(1.dp, EsportsTeal.copy(alpha = 0.5f))
                ) {
                    Text(
                        text = "${match.playerScore} : ${match.opponentScore}",
                        fontFamily = MonoFontFamily,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier
                            .padding(horizontal = 12.dp, vertical = 4.dp)
                            .testTag("match_scoreboard_text")
                    )
                }
                Text(
                    text = match.opponentTeamTag,
                    style = MaterialTheme.typography.titleSmall,
                    color = TerrorRed,
                    fontWeight = FontWeight.Bold
                )
                OrgCrestBadge(
                    tag = match.opponentTeamTag,
                    primaryHex = oppPrimary,
                    secondaryHex = oppSecondary,
                    size = 34.dp
                )
                Spacer(Modifier.weight(1f))
            }

            // Right: Mode Switcher Chips
            Row(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.weight(0.34f)
            ) {
                Spacer(Modifier.weight(1f))
                val modes = listOf(
                    MatchViewMode.TACTICAL_TABLET to "Планшет",
                    MatchViewMode.TEXT_BROADCAST to "Эфир",
                    MatchViewMode.FAST_SIM to "Сим"
                )
                modes.forEach { (mode, label) ->
                    val selected = match.viewMode == mode
                    FilterChip(
                        selected = selected,
                        onClick = { onSwitchMode(mode) },
                        enabled = match.phase != MatchPhase.MATCH_COMPLETE,
                        label = {
                            Text(
                                text = label,
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1
                            )
                        },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = EsportsTeal.copy(alpha = 0.22f),
                            selectedLabelColor = EsportsTeal
                        ),
                        modifier = Modifier.testTag("mode_chip_${mode.name.lowercase()}")
                    )
                }
            }
        }
    }
}

@Composable
private fun TacticalRadarCard(
    match: MatchState,
    modifier: Modifier = Modifier
) {
    TacticalCard(
        modifier = modifier,
        accentColor = if (match.isPlayerCT) CtBlue else MajorGold,
        containerColor = ObsidianCard
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "2D ТАКТИЧЕСКИЙ РАДАР • ${match.mapSpec.name.uppercase()}",
                style = MaterialTheme.typography.labelMedium,
                color = EsportsTeal,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = "Банк: $${match.playerBank}",
                fontFamily = MonoFontFamily,
                style = MaterialTheme.typography.labelMedium,
                color = FlowEmerald,
                fontWeight = FontWeight.Bold
            )
        }
        Spacer(Modifier.height(6.dp))
        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .clip(RoundedCornerShape(10.dp))
                .background(
                    Brush.radialGradient(
                        listOf(Color(0xFF142136), Color(0xFF080D17))
                    )
                )
        ) {
            TacticalRadarCanvas(
                match = match,
                modifier = Modifier.fillMaxSize()
            )
            // Compact Killfeed overlay at top-right of radar
            if (match.killFeed.isNotEmpty()) {
                Column(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(6.dp),
                    verticalArrangement = Arrangement.spacedBy(3.dp),
                    horizontalAlignment = Alignment.End
                ) {
                    match.killFeed.take(3).forEach { entry ->
                        Surface(
                            color = ObsidianBg.copy(alpha = 0.85f),
                            shape = RoundedCornerShape(4.dp),
                            border = BorderStroke(
                                1.dp,
                                if (entry.isKillerAlly) FlowEmerald.copy(alpha = 0.5f) else TerrorRed.copy(alpha = 0.5f)
                            )
                        ) {
                            Text(
                                text = "${entry.killer} [${entry.weapon}${if (entry.isHeadshot) " HS" else ""}] ${entry.victim}",
                                style = MaterialTheme.typography.labelSmall,
                                color = if (entry.isKillerAlly) FlowEmerald else TerrorRed,
                                maxLines = 1,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun TacticalRadarCanvas(
    match: MatchState,
    modifier: Modifier = Modifier
) {
    val map = match.mapSpec
    val animProgress by animateFloatAsState(
        targetValue = match.roundNumber.toFloat(),
        animationSpec = tween(350),
        label = "radar_anim"
    )
    // Use animProgress subtly to keep animation smoothly bound
    val pulseRadius = 18f + (animProgress % 2f) * 3f

    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height

        // Tactical Grid lines
        val gridColor = Color(0xFF1E2D45)
        for (i in 1..7) {
            val gx = w * i / 8f
            drawLine(gridColor, Offset(gx, 0f), Offset(gx, h), strokeWidth = 1f)
        }
        for (j in 1..4) {
            val gy = h * j / 5f
            drawLine(gridColor, Offset(0f, gy), Offset(w, gy), strokeWidth = 1f)
        }

        // Map Corridors connecting spawns, mid, A and B
        val aPt = Offset(map.aSite.x * w, map.aSite.y * h)
        val bPt = Offset(map.bSite.x * w, map.bSite.y * h)
        val midPt = Offset(map.midPoint.x * w, map.midPoint.y * h)
        val ctPt = Offset(map.ctSpawn.x * w, map.ctSpawn.y * h)
        val tPt = Offset(map.tSpawn.x * w, map.tSpawn.y * h)

        val corridorColor = Color(0xFF233654)
        val laneStroke = 14f
        drawLine(corridorColor, ctPt, aPt, strokeWidth = laneStroke)
        drawLine(corridorColor, ctPt, bPt, strokeWidth = laneStroke)
        drawLine(corridorColor, ctPt, midPt, strokeWidth = laneStroke * 0.8f)
        drawLine(corridorColor, tPt, aPt, strokeWidth = laneStroke)
        drawLine(corridorColor, tPt, bPt, strokeWidth = laneStroke)
        drawLine(corridorColor, tPt, midPt, strokeWidth = laneStroke)
        drawLine(corridorColor, midPt, aPt, strokeWidth = laneStroke * 0.7f)
        drawLine(corridorColor, midPt, bPt, strokeWidth = laneStroke * 0.7f)

        // Active zone highlight ring
        val highlightPt = when (match.activeZoneHighlight) {
            TacticalZone.A_SITE -> aPt
            TacticalZone.B_SITE -> bPt
            TacticalZone.MID -> midPt
            TacticalZone.FLANK -> Offset((midPt.x + aPt.x) / 2f, (midPt.y + tPt.y) / 2f)
            null -> null
        }
        if (highlightPt != null) {
            drawCircle(
                color = EsportsTeal.copy(alpha = 0.16f),
                radius = pulseRadius * 2.2f,
                center = highlightPt
            )
            drawCircle(
                color = EsportsTeal.copy(alpha = 0.65f),
                radius = pulseRadius * 2.2f,
                center = highlightPt,
                style = Stroke(
                    width = 2f,
                    pathEffect = PathEffect.dashPathEffect(floatArrayOf(8f, 6f), 0f)
                )
            )
        }

        // Bombsite squares
        fun drawSiteBox(pt: Offset, color: Color) {
            val boxSize = 30f
            drawRoundRect(
                color = color.copy(alpha = 0.22f),
                topLeft = Offset(pt.x - boxSize / 2f, pt.y - boxSize / 2f),
                size = Size(boxSize, boxSize),
                cornerRadius = CornerRadius(6f, 6f)
            )
            drawRoundRect(
                color = color,
                topLeft = Offset(pt.x - boxSize / 2f, pt.y - boxSize / 2f),
                size = Size(boxSize, boxSize),
                cornerRadius = CornerRadius(6f, 6f),
                style = Stroke(width = 2f)
            )
        }
        drawSiteBox(aPt, MajorGold)
        drawSiteBox(bPt, TacticalCyan)

        // Smokes & flashes
        match.smokes.forEach { smoke ->
            val sp = Offset(smoke.position.x * w, smoke.position.y * h)
            drawCircle(
                color = if (smoke.isFlash) Color(0x88FFF59D) else Color(0x6694A3B8),
                radius = if (smoke.isFlash) 12f else 22f,
                center = sp
            )
        }

        // Bomb planted indicator
        match.bombPoint?.let { bp ->
            val bOffset = Offset(bp.x * w, bp.y * h)
            drawCircle(color = TerrorRed.copy(alpha = 0.35f), radius = 16f, center = bOffset)
            drawCircle(color = TerrorRed, radius = 6f, center = bOffset)
        }

        // Actors (Allies & Enemies)
        match.actors.forEach { actor ->
            val pt = Offset(actor.position.x * w, actor.position.y * h)
            val baseColor = when {
                !actor.isAlive -> Color(0xFF475569)
                actor.isUser -> FlowEmerald
                actor.isAlly -> CtBlue
                else -> TerrorRed
            }
            if (actor.isUser && actor.isAlive) {
                drawCircle(color = FlowEmerald.copy(alpha = 0.3f), radius = 14f, center = pt)
                drawCircle(color = FlowEmerald, radius = 11f, center = pt, style = Stroke(width = 2f))
            }
            drawCircle(color = baseColor, radius = if (actor.isUser) 7f else 5.5f, center = pt)
        }
    }
}

@Composable
private fun LiveTelemetryStrip(match: MatchState) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        HudMetricTile(
            label = "K-D-A",
            value = "${match.kills}-${match.deaths}-${match.assists}",
            valueColor = EsportsTeal,
            modifier = Modifier.weight(1f)
        )
        HudMetricTile(
            label = "ADR",
            value = "${match.adr.roundToInt()}",
            valueColor = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.weight(0.85f)
        )
        HudMetricTile(
            label = "KAST",
            value = "${match.kastPercent.roundToInt()}%",
            valueColor = FlowEmerald,
            modifier = Modifier.weight(0.85f)
        )
        HudMetricTile(
            label = "HS%",
            value = "${match.hsPercent}%",
            valueColor = MajorGold,
            modifier = Modifier.weight(0.8f)
        )
        HudMetricTile(
            label = "RTG 2.1",
            value = "%.2f".format(match.rating21),
            valueColor = if (match.rating21 >= 1.05f) FlowEmerald else MajorGold,
            modifier = Modifier.weight(0.9f)
        )
        HudMetricTile(
            label = "ТИЛЬТ",
            value = "${match.liveTilt}%",
            valueColor = tiltColor(match.liveTilt),
            modifier = Modifier.weight(0.8f)
        )
    }
}

@Composable
private fun TacticalDecisionDeckPane(
    match: MatchState,
    onSelectBuy: (BuyOption) -> Unit,
    onSelectTactic: (TacticalAction) -> Unit,
    onSelectMicro: (MicroChoice) -> Unit,
    onNextRound: () -> Unit,
    onFastSim: () -> Unit
) {
    TacticalCard(
        modifier = Modifier.fillMaxSize(),
        accentColor = EsportsTeal,
        containerColor = ObsidianSurface
    ) {
        // Phase Headline Banner
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = match.roundHeadline,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = match.roundDetail,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Spacer(Modifier.width(8.dp))
            OutlinedButton(
                onClick = onFastSim,
                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .testTag("match_fast_sim_button")
            ) {
                Icon(Icons.Filled.FastForward, contentDescription = "Быстрая симуляция", modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(4.dp))
                Text("До конца", style = MaterialTheme.typography.labelMedium)
            }
        }

        Spacer(Modifier.height(10.dp))

        // Phase Body
        LazyColumn(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            when (match.phase) {
                MatchPhase.BUY_PHASE -> {
                    val options = TacticalMatchEngine.availableBuyOptions(match)
                    items(options, key = { it.name }) { opt ->
                        val effCost = TacticalMatchEngine.effectiveBuyCost(match, opt)
                        val canAfford = effCost <= match.playerBank
                        TacticalCard(
                            accentColor = if (canAfford) EsportsTeal else MaterialTheme.colorScheme.outline,
                            containerColor = ObsidianCard,
                            onClick = if (canAfford) ({ onSelectBuy(opt) }) else null,
                            modifier = Modifier
                                .fillMaxWidth()
                                .minimumInteractiveComponentSize()
                                .testTag("buy_option_${opt.name.lowercase()}")
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = opt.title,
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = if (canAfford) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    Text(
                                        text = "${opt.weaponLabel} • ${opt.description}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        maxLines = 2
                                    )
                                }
                                Spacer(Modifier.width(8.dp))
                                PillTag(
                                    text = if (effCost == 0) "БЕСПЛАТНО" else "$$effCost",
                                    color = if (canAfford) FlowEmerald else TerrorRed
                                )
                            }
                        }
                    }
                }

                MatchPhase.TACTIC_PHASE -> {
                    items(match.availableTactics, key = { it.id }) { tactic ->
                        val accent = when {
                            tactic.isHeroPlay -> MajorGold
                            tactic.iglRecommended -> FlowEmerald
                            else -> EsportsTeal
                        }
                        TacticalCard(
                            accentColor = accent,
                            containerColor = ObsidianCard,
                            onClick = { onSelectTactic(tactic) },
                            modifier = Modifier
                                .fillMaxWidth()
                                .minimumInteractiveComponentSize()
                                .testTag("tactic_${tactic.id}")
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Row(
                                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = tactic.title,
                                            style = MaterialTheme.typography.titleSmall,
                                            fontWeight = FontWeight.Bold,
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                        if (tactic.iglRecommended) {
                                            PillTag("КОЛЛ IGL", FlowEmerald)
                                        }
                                        if (tactic.isHeroPlay) {
                                            PillTag("HERO PLAY", MajorGold)
                                        }
                                    }
                                    Spacer(Modifier.height(2.dp))
                                    Text(
                                        text = tactic.subtitle,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                Spacer(Modifier.width(8.dp))
                                Column(horizontalAlignment = Alignment.End) {
                                    Text(
                                        text = "${tactic.estimatedWinChance}%",
                                        fontFamily = MonoFontFamily,
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = accent
                                    )
                                    Text(
                                        text = tactic.riskLabel,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }
                    }
                }

                MatchPhase.MICRO_DECISION -> {
                    val micro = match.microSituation
                    if (micro != null) {
                        item {
                            Surface(
                                color = TerrorRed.copy(alpha = 0.14f),
                                shape = RoundedCornerShape(8.dp),
                                border = BorderStroke(1.dp, TerrorRed.copy(alpha = 0.45f)),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier.padding(10.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Icon(Icons.Filled.GpsFixed, contentDescription = "Клач", tint = MajorGold)
                                    Text(
                                        text = "Ситуация ${micro.alliesAlive}v${micro.enemiesAlive}: ${micro.description}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                }
                            }
                        }
                        items(micro.choices, key = { it.id }) { choice ->
                            TacticalCard(
                                accentColor = if (choice.saveWeaponMode) MajorGold else EsportsTeal,
                                containerColor = ObsidianCard,
                                onClick = { onSelectMicro(choice) },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .minimumInteractiveComponentSize()
                                    .testTag("micro_${choice.id}")
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = choice.title,
                                            style = MaterialTheme.typography.titleSmall,
                                            fontWeight = FontWeight.Bold,
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                        Text(
                                            text = choice.detail,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                    Spacer(Modifier.width(8.dp))
                                    PillTag(choice.riskTag, if (choice.saveWeaponMode) MajorGold else TacticalCyan)
                                }
                            }
                        }
                    }
                }

                MatchPhase.ROUND_RESULT -> {
                    val won = match.lastRoundWon == true
                    item {
                        TacticalCard(
                            accentColor = if (won) FlowEmerald else TerrorRed,
                            containerColor = ObsidianCard,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Icon(
                                    imageVector = if (won) Icons.Filled.CheckCircle else Icons.Filled.Warning,
                                    contentDescription = "Итог раунда",
                                    tint = if (won) FlowEmerald else TerrorRed,
                                    modifier = Modifier.size(28.dp)
                                )
                                Column {
                                    Text(
                                        text = match.roundHeadline,
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = if (won) FlowEmerald else TerrorRed
                                    )
                                    Text(
                                        text = match.roundDetail,
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                }
                            }
                            Spacer(Modifier.height(12.dp))
                            Button(
                                onClick = onNextRound,
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = EsportsTeal,
                                    contentColor = ObsidianBg
                                ),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .minimumInteractiveComponentSize()
                                    .testTag("next_round_button")
                            ) {
                                Text("СЛЕДУЮЩИЙ РАУНД", fontWeight = FontWeight.Bold)
                                Spacer(Modifier.width(6.dp))
                                Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = null)
                            }
                        }
                    }
                    items(match.commentaryLog.take(4)) { line ->
                        CommentaryLogRow(line)
                    }
                }

                MatchPhase.MATCH_COMPLETE -> Unit
            }
        }
    }
}

@Composable
private fun TextBroadcastPane(
    match: MatchState,
    onBroadcastNextRound: () -> Unit,
    onFastSim: () -> Unit
) {
    TacticalCard(
        modifier = Modifier.fillMaxSize(),
        accentColor = TacticalCyan,
        containerColor = ObsidianSurface
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "ТЕКСТОВЫЙ ЭФИР HLTV LIVE",
                    style = MaterialTheme.typography.titleMedium,
                    color = TacticalCyan,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "Пошаговый контроль темпа матча без ручного закупа",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(
                    onClick = onBroadcastNextRound,
                    colors = ButtonDefaults.buttonColors(containerColor = EsportsTeal, contentColor = ObsidianBg),
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .testTag("broadcast_next_round_button")
                ) {
                    Icon(Icons.Filled.PlayArrow, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("Раунд", fontWeight = FontWeight.Bold)
                }
                OutlinedButton(
                    onClick = onFastSim,
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .testTag("broadcast_fast_sim_button")
                ) {
                    Icon(Icons.Filled.FastForward, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("До конца")
                }
            }
        }
        Spacer(Modifier.height(10.dp))
        if (match.commentaryLog.isEmpty()) {
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "Нажми «Раунд» для запуска прямой текстовой трансляции матча.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        } else {
            LazyColumn(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                items(match.commentaryLog) { line ->
                    CommentaryLogRow(line)
                }
            }
        }
    }
}

@Composable
private fun CommentaryLogRow(line: MatchCommentaryLine) {
    Surface(
        color = ObsidianCard,
        shape = RoundedCornerShape(8.dp),
        border = BorderStroke(
            1.dp,
            if (line.isPositive) FlowEmerald.copy(alpha = 0.35f) else TerrorRed.copy(alpha = 0.35f)
        ),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            PillTag(
                text = "R${line.roundNumber} (${line.scoreAfter})",
                color = if (line.isPositive) FlowEmerald else TerrorRed
            )
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = line.headline,
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = line.detail,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
private fun MatchCompleteReportPane(
    match: MatchState,
    onCompleteMatch: () -> Unit
) {
    val isWin = match.playerScore > match.opponentScore
    val isMvp = isWin && match.rating21 >= 1.16f
    val accent = if (isWin) FlowEmerald else TerrorRed

    TacticalCard(
        modifier = Modifier.fillMaxSize(),
        accentColor = accent,
        containerColor = ObsidianSurface
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Icon(
                    imageVector = if (isWin) Icons.Filled.EmojiEvents else Icons.Filled.Shield,
                    contentDescription = "Итог матча",
                    tint = if (isWin) MajorGold else TerrorRed,
                    modifier = Modifier.size(30.dp)
                )
                Column {
                    Text(
                        text = if (isWin) "МАТЧ ВЫИГРАН (${match.playerScore}:${match.opponentScore})" else "ПОРАЖЕНИЕ (${match.playerScore}:${match.opponentScore})",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = accent
                    )
                    Text(
                        text = "${match.playerTeamName} vs ${match.opponentTeamName} • ${match.mapSpec.name}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            if (isMvp) {
                PillTag("MVP МАТЧА", MajorGold)
            }
        }

        Spacer(Modifier.height(10.dp))

        // Full CS2 Stat Matrix
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            HudMetricTile("RATING 2.1", "%.2f".format(match.rating21), if (match.rating21 >= 1.1f) FlowEmerald else MajorGold, Modifier.weight(1f))
            HudMetricTile("K / D", "%.2f".format(match.kdRatio), EsportsTeal, Modifier.weight(1f))
            HudMetricTile("ADR", "%.1f".format(match.adr), MaterialTheme.colorScheme.onSurface, Modifier.weight(1f))
            HudMetricTile("KAST", "${match.kastPercent.roundToInt()}%", FlowEmerald, Modifier.weight(1f))
        }
        Spacer(Modifier.height(6.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            HudMetricTile("ФРАГИ / СМЕРТИ", "${match.kills} / ${match.deaths}", MaterialTheme.colorScheme.onSurface, Modifier.weight(1f))
            HudMetricTile("АССИСТЫ", "${match.assists}", TacticalCyan, Modifier.weight(1f))
            HudMetricTile("HEADSHOT", "${match.hsPercent}%", MajorGold, Modifier.weight(1f))
            HudMetricTile("КЛАТЧИ / ЭНТРИ", "${match.clutchesWon} / ${match.openingKills}", EsportsTeal, Modifier.weight(1f))
        }

        Spacer(Modifier.height(10.dp))

        // Recent key rounds feed
        LazyColumn(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            items(match.commentaryLog.take(6)) { line ->
                CommentaryLogRow(line)
            }
        }

        Spacer(Modifier.height(10.dp))

        Button(
            onClick = onCompleteMatch,
            colors = ButtonDefaults.buttonColors(containerColor = accent, contentColor = ObsidianBg),
            modifier = Modifier
                .fillMaxWidth()
                .minimumInteractiveComponentSize()
                .testTag("complete_match_button")
        ) {
            Icon(Icons.Filled.Star, contentDescription = null)
            Spacer(Modifier.width(8.dp))
            Text("ЗАВЕРШИТЬ МАТЧ И ПЕРЕЙТИ К ИНТЕРВЬЮ", fontWeight = FontWeight.Bold)
        }
    }
}
