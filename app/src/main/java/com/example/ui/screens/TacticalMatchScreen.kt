package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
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
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowForward
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.FastForward
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.domain.BuyOption
import com.example.domain.MatchPhase
import com.example.domain.MatchState
import com.example.domain.MicroChoice
import com.example.domain.TacticalAction
import com.example.domain.TacticalMatchEngine
import com.example.domain.TacticalZone
import com.example.ui.components.HudMetricTile
import com.example.ui.components.PillTag
import com.example.ui.components.TacticalCard
import com.example.ui.components.tiltColor
import com.example.ui.theme.BorderSubtle
import com.example.ui.theme.FlowEmerald
import com.example.ui.theme.MajorGold
import com.example.ui.theme.MonoFontFamily
import com.example.ui.theme.ObsidianBg
import com.example.ui.theme.SlateSurface
import com.example.ui.theme.SlateSurfaceElevated
import com.example.ui.theme.TacticalCyan
import com.example.ui.theme.TerrorRed

@Composable
fun TacticalMatchScreen(
    match: MatchState,
    onSelectBuy: (BuyOption) -> Unit,
    onSelectTactic: (TacticalAction) -> Unit,
    onSelectMicro: (MicroChoice) -> Unit,
    onNextRound: () -> Unit,
    onFastSim: () -> Unit,
    onCompleteMatch: () -> Unit
) {
    // Handle system Back cleanly: if match complete, finish; otherwise fast-sim to avoid losing match state
    BackHandler {
        if (match.phase == MatchPhase.MATCH_COMPLETE) {
            onCompleteMatch()
        } else {
            onFastSim()
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentAlignment = Alignment.TopCenter
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 660.dp)
                .statusBarsPadding()
                .navigationBarsPadding(),
            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            // Broadcast Scoreboard Header
            item {
                Surface(
                    shape = MaterialTheme.shapes.medium,
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "${match.tournamentName} • ${match.mapSpec.name}",
                                style = MaterialTheme.typography.labelSmall,
                                color = MajorGold
                            )
                            if (match.phase != MatchPhase.MATCH_COMPLETE) {
                                OutlinedButton(
                                    onClick = onFastSim,
                                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                                    modifier = Modifier
                                        .height(34.dp)
                                        .testTag("fast_sim_match_button")
                                ) {
                                    Icon(Icons.Filled.FastForward, contentDescription = null, modifier = Modifier.size(14.dp))
                                    Spacer(Modifier.width(4.dp))
                                    Text("Ускорить", style = MaterialTheme.typography.labelSmall)
                                }
                            }
                        }

                        Spacer(Modifier.height(6.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(horizontalAlignment = Alignment.Start) {
                                Text(
                                    text = match.playerTeamTag,
                                    style = MaterialTheme.typography.headlineMedium,
                                    color = TacticalCyan
                                )
                                PillTag(
                                    text = if (match.isPlayerCT) "ЗАЩИТА CT" else "АТАКА T",
                                    color = if (match.isPlayerCT) TacticalCyan else MajorGold
                                )
                            }

                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text(
                                    text = "${match.playerScore}  :  ${match.opponentScore}",
                                    fontFamily = MonoFontFamily,
                                    style = MaterialTheme.typography.displaySmall,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onBackground
                                )
                                Text(
                                    text = if (match.isOvertime) "ОВЕРТАЙМ • Р${match.roundNumber}" else "РАУНД ${match.roundNumber} / MR12",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }

                            Column(horizontalAlignment = Alignment.End) {
                                Text(
                                    text = match.opponentTeamTag,
                                    style = MaterialTheme.typography.headlineMedium,
                                    color = TerrorRed
                                )
                                PillTag(
                                    text = "СИЛА ${match.opponentPower}",
                                    color = TerrorRed
                                )
                            }
                        }
                    }
                }
            }

            // 2D Interactive Tactical Radar Tablet
            item {
                val radarDesc = stringResource(R.string.cd_tactical_radar)
                Surface(
                    shape = MaterialTheme.shapes.medium,
                    color = SlateSurface,
                    border = BorderStroke(1.dp, TacticalCyan.copy(alpha = 0.35f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .semantics { contentDescription = radarDesc }
                ) {
                    Column(modifier = Modifier.padding(10.dp)) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .aspectRatio(1.62f)
                                .clip(RoundedCornerShape(10.dp))
                                .background(ObsidianBg)
                        ) {
                            TacticalRadarCanvas(
                                match = match,
                                modifier = Modifier.fillMaxSize()
                            )
                            // Map zone labels overlay
                            RadarLegendOverlay(match = match)
                        }

                        if (match.killFeed.isNotEmpty()) {
                            Spacer(Modifier.height(8.dp))
                            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                match.killFeed.forEach { entry ->
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clip(RoundedCornerShape(6.dp))
                                            .background(MaterialTheme.colorScheme.surfaceVariant)
                                            .padding(horizontal = 8.dp, vertical = 4.dp),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = "${entry.killer}  [${entry.weapon}${if (entry.isHeadshot) " HS" else ""}]  ${entry.victim}",
                                            fontFamily = MonoFontFamily,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = if (entry.isKillerAlly) FlowEmerald else TerrorRed
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Live Player Telemetry Strip
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    HudMetricTile("K-D-A", "${match.kills}-${match.deaths}-${match.assists}", MaterialTheme.colorScheme.onSurface, Modifier.weight(1.2f))
                    HudMetricTile("RATING", "%.2f".format(match.rating21), if (match.rating21 >= 1.1f) FlowEmerald else MajorGold, Modifier.weight(1f))
                    HudMetricTile("БАНК", "$${match.playerBank}", MajorGold, Modifier.weight(1f))
                    HudMetricTile("ТИЛЬТ", "${match.liveTilt}%", tiltColor(match.liveTilt), Modifier.weight(0.9f))
                }
            }

            // Round Status Headline
            item {
                TacticalCard(
                    accentColor = when (match.phase) {
                        MatchPhase.MICRO_DECISION -> TerrorRed
                        MatchPhase.MATCH_COMPLETE -> if (match.playerScore > match.opponentScore) FlowEmerald else TerrorRed
                        else -> TacticalCyan
                    },
                    containerColor = MaterialTheme.colorScheme.surfaceVariant
                ) {
                    Text(
                        text = match.roundHeadline,
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Spacer(Modifier.height(3.dp))
                    Text(
                        text = match.roundDetail,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            // Turn-based Decision Controls per Phase
            item {
                when (match.phase) {
                    MatchPhase.BUY_PHASE -> BuyPhasePanel(match = match, onSelectBuy = onSelectBuy)
                    MatchPhase.TACTIC_PHASE -> TacticPhasePanel(match = match, onSelectTactic = onSelectTactic)
                    MatchPhase.MICRO_DECISION -> MicroDecisionPanel(match = match, onSelectMicro = onSelectMicro)
                    MatchPhase.ROUND_RESULT -> RoundResultPanel(match = match, onNextRound = onNextRound)
                    MatchPhase.MATCH_COMPLETE -> MatchCompletePanel(match = match, onCompleteMatch = onCompleteMatch)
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
    val infiniteTransition = rememberInfiniteTransition(label = "radar_pulse")
    val pulse by infiniteTransition.animateFloat(
        initialValue = 0.6f,
        targetValue = 1.4f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1000, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulse_scale"
    )

    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height

        // Tactical Grid
        val gridCols = 10
        val gridRows = 6
        for (c in 1 until gridCols) {
            val x = w * (c.toFloat() / gridCols)
            drawLine(BorderSubtle.copy(alpha = 0.25f), Offset(x, 0f), Offset(x, h), strokeWidth = 1f)
        }
        for (r in 1 until gridRows) {
            val y = h * (r.toFloat() / gridRows)
            drawLine(BorderSubtle.copy(alpha = 0.25f), Offset(0f, y), Offset(w, y), strokeWidth = 1f)
        }

        // Map corridors connecting spawns, mid, A & B
        val aOff = Offset(match.mapSpec.aSite.x * w, match.mapSpec.aSite.y * h)
        val bOff = Offset(match.mapSpec.bSite.x * w, match.mapSpec.bSite.y * h)
        val midOff = Offset(match.mapSpec.midPoint.x * w, match.mapSpec.midPoint.y * h)
        val ctOff = Offset(match.mapSpec.ctSpawn.x * w, match.mapSpec.ctSpawn.y * h)
        val tOff = Offset(match.mapSpec.tSpawn.x * w, match.mapSpec.tSpawn.y * h)

        val laneColor = SlateSurfaceElevated.copy(alpha = 0.9f)
        val laneStroke = w * 0.045f
        drawLine(laneColor, tOff, midOff, strokeWidth = laneStroke)
        drawLine(laneColor, midOff, ctOff, strokeWidth = laneStroke)
        drawLine(laneColor, tOff, aOff, strokeWidth = laneStroke * 0.85f)
        drawLine(laneColor, tOff, bOff, strokeWidth = laneStroke * 0.85f)
        drawLine(laneColor, aOff, ctOff, strokeWidth = laneStroke * 0.85f)
        drawLine(laneColor, bOff, ctOff, strokeWidth = laneStroke * 0.85f)
        drawLine(laneColor, midOff, aOff, strokeWidth = laneStroke * 0.65f)
        drawLine(laneColor, midOff, bOff, strokeWidth = laneStroke * 0.65f)

        // Map Structural Walls / Obstacles
        match.mapSpec.walls.forEach { wall ->
            drawRoundRect(
                color = SlateSurface,
                topLeft = Offset(wall.left * w, wall.top * h),
                size = Size((wall.right - wall.left) * w, (wall.bottom - wall.top) * h),
                cornerRadius = CornerRadius(6f, 6f)
            )
            drawRoundRect(
                color = BorderSubtle.copy(alpha = 0.7f),
                topLeft = Offset(wall.left * w, wall.top * h),
                size = Size((wall.right - wall.left) * w, (wall.bottom - wall.top) * h),
                cornerRadius = CornerRadius(6f, 6f),
                style = Stroke(width = 1.5f)
            )
        }

        // Bombsites A & B zones
        val siteRadius = w * 0.055f
        drawCircle(MajorGold.copy(alpha = 0.16f), radius = siteRadius, center = aOff)
        drawCircle(MajorGold.copy(alpha = 0.6f), radius = siteRadius, center = aOff, style = Stroke(width = 2f))
        drawCircle(MajorGold.copy(alpha = 0.16f), radius = siteRadius, center = bOff)
        drawCircle(MajorGold.copy(alpha = 0.6f), radius = siteRadius, center = bOff, style = Stroke(width = 2f))

        // Active tactical focus highlight
        match.activeZoneHighlight?.let { zone ->
            val target = when (zone) {
                TacticalZone.A_SITE -> aOff
                TacticalZone.B_SITE -> bOff
                TacticalZone.MID -> midOff
                TacticalZone.FLANK -> Offset(w * 0.72f, h * 0.62f)
            }
            drawCircle(
                color = TacticalCyan.copy(alpha = 0.25f),
                radius = siteRadius * 1.3f * pulse,
                center = target,
                style = Stroke(width = 2.5f)
            )
        }

        // Smokes & Flashes
        match.smokes.forEach { s ->
            val pos = Offset(s.position.x * w, s.position.y * h)
            if (s.isFlash) {
                drawCircle(Color.White.copy(alpha = 0.35f), radius = w * 0.025f * pulse, center = pos)
            } else {
                drawCircle(Color(0xFF94A3B8).copy(alpha = 0.38f), radius = w * 0.048f, center = pos)
            }
        }

        // Planted Bomb Beacon
        match.bombPoint?.let { bp ->
            val bPos = Offset(bp.x * w, bp.y * h)
            drawCircle(TerrorRed.copy(alpha = 0.3f), radius = w * 0.04f * pulse, center = bPos)
            drawCircle(TerrorRed, radius = w * 0.014f, center = bPos)
        }

        // Draw all 10 players
        match.actors.forEach { actor ->
            val pt = Offset(actor.position.x * w, actor.position.y * h)
            val baseColor = when {
                actor.isUser -> MajorGold
                actor.isAlly -> TacticalCyan
                else -> TerrorRed
            }
            if (!actor.isAlive) {
                val r = 6f
                drawLine(baseColor.copy(alpha = 0.55f), Offset(pt.x - r, pt.y - r), Offset(pt.x + r, pt.y + r), strokeWidth = 2.5f)
                drawLine(baseColor.copy(alpha = 0.55f), Offset(pt.x + r, pt.y - r), Offset(pt.x - r, pt.y + r), strokeWidth = 2.5f)
            } else {
                if (actor.isUser) {
                    drawCircle(MajorGold.copy(alpha = 0.3f), radius = 14f * pulse, center = pt)
                    drawCircle(MajorGold, radius = 9.5f, center = pt)
                    drawCircle(ObsidianBg, radius = 3.5f, center = pt)
                } else {
                    drawCircle(baseColor, radius = 7.5f, center = pt)
                    drawCircle(ObsidianBg.copy(alpha = 0.5f), radius = 7.5f, center = pt, style = Stroke(width = 1.5f))
                }
            }
        }
    }
}

@Composable
private fun RadarLegendOverlay(match: MatchState) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .padding(8.dp)
    ) {
        PillTag(
            text = "A / B / MID • ${match.mapSpec.name.uppercase()}",
            color = MajorGold,
            modifier = Modifier.align(Alignment.TopStart)
        )
        Row(
            modifier = Modifier.align(Alignment.BottomEnd),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text("● ТЫ", style = MaterialTheme.typography.labelSmall, color = MajorGold)
            Text("● СВОИ", style = MaterialTheme.typography.labelSmall, color = TacticalCyan)
            Text("● ВРАГИ", style = MaterialTheme.typography.labelSmall, color = TerrorRed)
        }
    }
}

@Composable
private fun BuyPhasePanel(
    match: MatchState,
    onSelectBuy: (BuyOption) -> Unit
) {
    val options = TacticalMatchEngine.availableBuyOptions(match)
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(
            text = if (match.survivedWithRifle) "Шаг 1: Перезакуп (оружие сохранено!)" else "Шаг 1: Закуп на раунд (Бюджет $${match.playerBank})",
            style = MaterialTheme.typography.titleSmall,
            color = MajorGold
        )
        options.forEach { option ->
            val cost = TacticalMatchEngine.effectiveBuyCost(match, option)
            val affordable = cost <= match.playerBank
            val accent = when {
                !affordable -> MaterialTheme.colorScheme.outline
                option == BuyOption.AWP_BUY -> MajorGold
                option == BuyOption.FULL_BUY -> FlowEmerald
                option == BuyOption.ECO_SAVE -> TacticalCyan
                else -> MajorGold
            }
            TacticalCard(
                accentColor = if (affordable) accent else null,
                containerColor = if (affordable) MaterialTheme.colorScheme.surface else MaterialTheme.colorScheme.surface.copy(alpha = 0.45f),
                onClick = if (affordable) ({ onSelectBuy(option) }) else null,
                modifier = Modifier
                    .fillMaxWidth()
                    .minimumInteractiveComponentSize()
                    .testTag("buy_${option.name.lowercase()}")
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = option.title,
                            style = MaterialTheme.typography.titleSmall,
                            color = if (affordable) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            text = "${option.weaponLabel} • ${option.description}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = if (cost == 0) "FREE" else "$$cost",
                        fontFamily = MonoFontFamily,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = if (affordable) accent else TerrorRed
                    )
                }
            }
        }
    }
}

@Composable
private fun TacticPhasePanel(
    match: MatchState,
    onSelectTactic: (TacticalAction) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(
            text = "Шаг 2: Выбор тактики на планшете (${match.selectedBuy?.title ?: ""})",
            style = MaterialTheme.typography.titleSmall,
            color = TacticalCyan
        )
        match.availableTactics.forEach { tactic ->
            val accent = when {
                tactic.isHeroPlay -> TerrorRed
                tactic.iglRecommended -> FlowEmerald
                else -> TacticalCyan
            }
            TacticalCard(
                accentColor = accent,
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
                    Row(
                        modifier = Modifier.weight(1f),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        if (tactic.iglRecommended) {
                            Icon(Icons.Filled.Star, contentDescription = "Рекомендация IGL", tint = FlowEmerald, modifier = Modifier.size(16.dp))
                        } else if (tactic.isHeroPlay) {
                            Icon(Icons.Filled.Warning, contentDescription = "Риск", tint = TerrorRed, modifier = Modifier.size(16.dp))
                        }
                        Text(
                            text = tactic.title,
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                    PillTag(text = "ШАНС ${tactic.estimatedWinChance}%", color = accent)
                }
                Spacer(Modifier.height(4.dp))
                Text(
                    text = tactic.subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
private fun MicroDecisionPanel(
    match: MatchState,
    onSelectMicro: (MicroChoice) -> Unit
) {
    val micro = match.microSituation ?: return
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "КЛЮЧЕВОЙ МОМЕНТ (${micro.alliesAlive}v${micro.enemiesAlive})",
                style = MaterialTheme.typography.titleSmall,
                color = TerrorRed
            )
            PillTag(text = "РЕШЕНИЕ ИГРОКА", color = MajorGold)
        }
        micro.choices.forEach { choice ->
            val accent = when {
                choice.saveWeaponMode -> TacticalCyan
                choice.killBonusChance >= 30 -> MajorGold
                else -> FlowEmerald
            }
            TacticalCard(
                accentColor = accent,
                containerColor = MaterialTheme.colorScheme.surface,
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
                    Text(
                        text = choice.title,
                        style = MaterialTheme.typography.titleSmall,
                        color = accent,
                        modifier = Modifier.weight(1f)
                    )
                    PillTag(text = choice.riskTag, color = accent)
                }
                Spacer(Modifier.height(3.dp))
                Text(
                    text = choice.detail,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
private fun RoundResultPanel(
    match: MatchState,
    onNextRound: () -> Unit
) {
    val won = match.lastRoundWon == true
    Button(
        onClick = onNextRound,
        modifier = Modifier
            .fillMaxWidth()
            .height(54.dp)
            .testTag("next_round_button"),
        colors = ButtonDefaults.buttonColors(
            containerColor = if (won) FlowEmerald else MajorGold,
            contentColor = ObsidianBg
        ),
        shape = MaterialTheme.shapes.small
    ) {
        Text(
            text = "СЛЕДУЮЩИЙ РАУНД (${match.roundNumber + 1})",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold
        )
        Spacer(Modifier.width(8.dp))
        Icon(Icons.Filled.ArrowForward, contentDescription = null)
    }
}

@Composable
private fun MatchCompletePanel(
    match: MatchState,
    onCompleteMatch: () -> Unit
) {
    val isWin = match.playerScore > match.opponentScore
    val isMvp = isWin && match.rating21 >= 1.18f
    TacticalCard(
        accentColor = if (isWin) FlowEmerald else TerrorRed
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = if (isWin) "МАТЧ ВЫИГРАН!" else "МАТЧ ЗАВЕРШЁН",
                style = MaterialTheme.typography.headlineSmall,
                color = if (isWin) FlowEmerald else TerrorRed
            )
            if (isMvp) {
                PillTag(text = "MVP МАТЧА", color = MajorGold)
            }
        }
        Spacer(Modifier.height(10.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            HudMetricTile("ADR", "%.1f".format(match.adr), TacticalCyan, Modifier.weight(1f))
            HudMetricTile("HS%", "${match.hsPercent}%", MajorGold, Modifier.weight(1f))
            HudMetricTile("КЛАТЧИ", "${match.clutchesWon}", FlowEmerald, Modifier.weight(1f))
        }
        Spacer(Modifier.height(12.dp))
        Button(
            onClick = onCompleteMatch,
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp)
                .testTag("finish_match_button"),
            colors = ButtonDefaults.buttonColors(
                containerColor = MajorGold,
                contentColor = ObsidianBg
            )
        ) {
            Icon(Icons.Filled.CheckCircle, contentDescription = null)
            Spacer(Modifier.width(8.dp))
            Text(
                text = "ЗАВЕРШИТЬ И ПЕРЕЙТИ К ИНТЕРВЬЮ",
                fontWeight = FontWeight.Bold
            )
        }
    }
}
