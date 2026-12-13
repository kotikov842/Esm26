package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.FastForward
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.GraphicsQuality
import com.example.data.model.TacticalGameplan
import com.example.engine3d.Arena3DMatchEngine
import com.example.engine3d.Arena3DMatchState
import com.example.engine3d.Arena3DSurface
import com.example.engine3d.ArenaWeaponType
import com.example.engine3d.CameraFocusMode
import com.example.engine3d.Player3DState
import com.example.ui.components.BroadcastGoldButton
import com.example.ui.components.HudMetricTile
import com.example.ui.components.OrgCrestBadge
import com.example.ui.components.PillTag
import com.example.ui.components.TacticalCard
import com.example.ui.theme.BroadcastGold
import com.example.ui.theme.BroadcastGoldDarkInk
import com.example.ui.theme.CtBlue
import com.example.ui.theme.FlowEmerald
import com.example.ui.theme.GraphiteBg
import com.example.ui.theme.GraphiteBorder
import com.example.ui.theme.GraphiteCard
import com.example.ui.theme.GraphiteElevated
import com.example.ui.theme.GraphiteSurface
import com.example.ui.theme.MonoFontFamily
import com.example.ui.theme.TerrorRed
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import kotlin.math.roundToInt

@Composable
fun Match3DScreen(
    match: Arena3DMatchState,
    graphicsQuality: GraphicsQuality,
    onTogglePause: () -> Unit,
    onSetSpeed: (Float) -> Unit,
    onSetCameraFocus: (CameraFocusMode) -> Unit,
    onOpenTacticalTimeout: () -> Unit,
    onApplyTacticalTimeout: (TacticalGameplan) -> Unit,
    onDismissTacticalTimeout: () -> Unit,
    onFastSim: () -> Unit,
    onCompleteMatch: () -> Unit
) {
    BackHandler {
        if (match.isMatchComplete) onCompleteMatch() else onFastSim()
    }

    if (match.isMatchComplete) {
        PostMatch3DResultsScreen(
            match = match,
            onCompleteMatch = onCompleteMatch
        )
        return
    }

    var showHighlightsOverlay by remember { mutableStateOf(false) }

    val timerInt = if (match.bombPlanted) match.bombTimerSeconds.roundToInt() else match.roundTimerSeconds.roundToInt()
    val timerText = if (match.bombPlanted) {
        "C4 0:%02d".format(timerInt.coerceAtLeast(0))
    } else {
        "%d:%02d".format(timerInt / 60, timerInt % 60)
    }

    val allies = match.players.filter { it.isAlly }
    val enemies = match.players.filter { !it.isAlly }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(GraphiteBg)
            .safeDrawingPadding()
    ) {
        // 1. FULL-BLEED OPENGL ES 3.0 BROADCAST 3D ARENA
        Arena3DSurface(
            matchState = match,
            graphicsQuality = graphicsQuality,
            modifier = Modifier
                .fillMaxSize()
                .testTag("arena_3d_surface")
        )

        // 2. TOP-LEFT SYNCHRONIZED LIVE TACTICAL MINI-RADAR
        LiveTacticalMiniRadar(
            match = match,
            modifier = Modifier
                .align(Alignment.TopStart)
                .padding(start = 12.dp, top = 10.dp)
                .size(width = 136.dp, height = 98.dp)
        )

        // 3. TOP-CENTER ESPORTS BROADCAST SCOREBOARD + LIVE ECONOMY STRIP
        Column(
            modifier = Modifier
                .align(Alignment.TopCenter)
                .padding(top = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Surface(
                color = GraphiteBg.copy(alpha = 0.90f),
                shape = RoundedCornerShape(10.dp),
                border = BorderStroke(1.dp, if (match.bombPlanted) TerrorRed else GraphiteBorder)
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    // Ally Team + Economy
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        OrgCrestBadge(match.playerTeamTag, match.playerPrimaryHex, "#0F172A", 28.dp)
                        Column(horizontalAlignment = Alignment.End) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                Text(match.playerTeamTag, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = BroadcastGold)
                                Text(if (match.isPlayerCT) "CT" else "T", style = MaterialTheme.typography.labelSmall, color = if (match.isPlayerCT) CtBlue else BroadcastGold)
                            }
                            Text(
                                text = "${match.allyBuyTier.label} • $${match.allyBank}",
                                fontFamily = MonoFontFamily,
                                fontSize = 9.sp,
                                color = FlowEmerald
                            )
                        }
                    }

                    // Score A
                    Text(
                        text = "${match.playerScore}",
                        fontFamily = MonoFontFamily,
                        style = MaterialTheme.typography.headlineMedium,
                        fontWeight = FontWeight.Bold,
                        color = BroadcastGold,
                        modifier = Modifier.testTag("match_3d_scoreboard")
                    )

                    // Center Timer + Round
                    Surface(
                        color = GraphiteSurface,
                        shape = RoundedCornerShape(6.dp),
                        border = BorderStroke(1.dp, if (match.bombPlanted) TerrorRed else BroadcastGold.copy(alpha = 0.45f))
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 2.dp)
                        ) {
                            Text(
                                text = timerText,
                                fontFamily = MonoFontFamily,
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.Bold,
                                color = if (match.bombPlanted) TerrorRed else TextPrimary
                            )
                            Text(
                                text = "Раунд ${match.roundNumber}/24",
                                style = MaterialTheme.typography.labelSmall,
                                fontSize = 9.sp,
                                color = TextMuted
                            )
                        }
                    }

                    // Score B
                    Text(
                        text = "${match.opponentScore}",
                        fontFamily = MonoFontFamily,
                        style = MaterialTheme.typography.headlineMedium,
                        fontWeight = FontWeight.Bold,
                        color = TextPrimary
                    )

                    // Enemy Team + Economy
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        Column(horizontalAlignment = Alignment.Start) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                Text(if (match.isPlayerCT) "T" else "CT", style = MaterialTheme.typography.labelSmall, color = if (match.isPlayerCT) BroadcastGold else CtBlue)
                                Text(match.opponentTeamTag, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = TerrorRed)
                            }
                            Text(
                                text = "${match.enemyBuyTier.label} • $${match.enemyBank}",
                                fontFamily = MonoFontFamily,
                                fontSize = 9.sp,
                                color = TextSecondary
                            )
                        }
                        OrgCrestBadge(match.opponentTeamTag, match.opponentPrimaryHex, "#18181B", 28.dp)
                    }
                }
            }

            // Live Event Ticker + Timeout Boost indicator
            Surface(
                color = GraphiteBg.copy(alpha = 0.80f),
                shape = RoundedCornerShape(6.dp)
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 3.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = match.eventHeadline,
                        style = MaterialTheme.typography.labelSmall,
                        color = TextSecondary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    if (match.activeTimeoutBoostRounds > 0) {
                        PillTag("ТАКТИКА +${match.activeTimeoutBoostRounds}R", BroadcastGold)
                    }
                }
            }
        }

        // 4. TOP-RIGHT LIVE KILLFEED + KEY HIGHLIGHTS TOGGLE
        Column(
            modifier = Modifier
                .align(Alignment.TopEnd)
                .padding(top = 10.dp, end = 12.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp),
            horizontalAlignment = Alignment.End
        ) {
            Surface(
                color = GraphiteSurface.copy(alpha = 0.88f),
                shape = RoundedCornerShape(7.dp),
                border = BorderStroke(1.dp, if (showHighlightsOverlay) BroadcastGold else GraphiteBorder),
                modifier = Modifier
                    .clickable { showHighlightsOverlay = !showHighlightsOverlay }
                    .testTag("match_3d_highlights_toggle")
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Icon(Icons.Filled.Bolt, contentDescription = null, tint = BroadcastGold, modifier = Modifier.size(13.dp))
                    Text(
                        text = "Эпизоды (${match.keyHighlights.size})",
                        style = MaterialTheme.typography.labelSmall,
                        color = if (showHighlightsOverlay) BroadcastGold else TextPrimary,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            if (showHighlightsOverlay && match.keyHighlights.isNotEmpty()) {
                Surface(
                    color = GraphiteBg.copy(alpha = 0.92f),
                    shape = RoundedCornerShape(8.dp),
                    border = BorderStroke(1.dp, BroadcastGold.copy(alpha = 0.55f)),
                    modifier = Modifier.width(235.dp)
                ) {
                    Column(modifier = Modifier.padding(8.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        match.keyHighlights.take(4).forEach { hl ->
                            Text(
                                text = "R${hl.roundNumber} • ${hl.title}",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = if (hl.isAllyHighlight) BroadcastGold else TerrorRed,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = hl.detail,
                                fontSize = 10.sp,
                                color = TextSecondary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            } else {
                match.killFeed.take(4).forEach { entry ->
                    Surface(
                        color = GraphiteBg.copy(alpha = 0.84f),
                        shape = RoundedCornerShape(6.dp),
                        border = BorderStroke(1.dp, if (entry.isKillerAlly) CtBlue.copy(alpha = 0.55f) else TerrorRed.copy(alpha = 0.55f))
                    ) {
                        Text(
                            text = "${entry.killer} [${entry.weapon}${if (entry.isHeadshot) " HS" else ""}] ${entry.victim}",
                            style = MaterialTheme.typography.labelSmall,
                            color = if (entry.isKillerAlly) CtBlue else TerrorRed,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                        )
                    }
                }
            }
        }

        // 5. LEFT SIDEBAR (ALLIES 5 LIVE HP / WEAPON BARS)
        Column(
            modifier = Modifier
                .align(Alignment.BottomStart)
                .padding(start = 10.dp, bottom = 68.dp)
                .width(156.dp),
            verticalArrangement = Arrangement.spacedBy(3.dp)
        ) {
            allies.forEach { p ->
                BroadcastPlayerHpStrip(player = p, isLeftTeam = true)
            }
        }

        // 6. RIGHT SIDEBAR (ENEMIES 5 LIVE HP / WEAPON BARS)
        Column(
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(end = 10.dp, bottom = 68.dp)
                .width(156.dp),
            verticalArrangement = Arrangement.spacedBy(3.dp)
        ) {
            enemies.forEach { p ->
                BroadcastPlayerHpStrip(player = p, isLeftTeam = false)
            }
        }

        // 7. BOTTOM BROADCAST PLAYBACK, TACTICAL PAUSE & CAMERA DOCK
        Surface(
            color = GraphiteBg.copy(alpha = 0.92f),
            shape = RoundedCornerShape(10.dp),
            border = BorderStroke(1.dp, GraphiteBorder),
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .padding(horizontal = 10.dp, vertical = 6.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 10.dp, vertical = 5.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                // Playback Controls: Pause/Play + 1x / 2x / 4x
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    Button(
                        onClick = onTogglePause,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (match.isPaused) FlowEmerald else BroadcastGold,
                            contentColor = BroadcastGoldDarkInk
                        ),
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier
                            .height(40.dp)
                            .testTag("match_3d_pause_button")
                    ) {
                        Icon(if (match.isPaused) Icons.Filled.PlayArrow else Icons.Filled.Pause, contentDescription = "Пауза", modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(3.dp))
                        Text(if (match.isPaused) "Пуск" else "Пауза", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold)
                    }

                    listOf(1f, 2f, 4f).forEach { spd ->
                        FilterChip(
                            selected = match.speedMultiplier == spd,
                            onClick = { onSetSpeed(spd) },
                            label = { Text("${spd.toInt()}x", fontFamily = MonoFontFamily, style = MaterialTheme.typography.labelSmall) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = BroadcastGold.copy(alpha = 0.22f),
                                selectedLabelColor = BroadcastGold
                            ),
                            modifier = Modifier.testTag("match_3d_speed_${spd.toInt()}x")
                        )
                    }
                }

                // 3D Camera Focus Presets
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    CameraFocusMode.entries.forEach { cam ->
                        FilterChip(
                            selected = match.cameraFocus == cam,
                            onClick = { onSetCameraFocus(cam) },
                            label = { Text(cam.title, style = MaterialTheme.typography.labelSmall, fontSize = 10.sp) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = CtBlue.copy(alpha = 0.22f),
                                selectedLabelColor = CtBlue
                            ),
                            modifier = Modifier.testTag("match_3d_cam_${cam.name.lowercase()}")
                        )
                    }
                }

                // Tactical Pause + Instant Finish
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    OutlinedButton(
                        onClick = onOpenTacticalTimeout,
                        enabled = match.timeoutsLeft > 0,
                        border = BorderStroke(1.dp, if (match.timeoutsLeft > 0) BroadcastGold else GraphiteBorder),
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier
                            .height(40.dp)
                            .testTag("match_3d_tactical_pause_button")
                    ) {
                        Icon(Icons.Filled.Timer, contentDescription = null, tint = BroadcastGold, modifier = Modifier.size(15.dp))
                        Spacer(Modifier.width(4.dp))
                        Text(
                            text = "Тактическая пауза (${match.timeoutsLeft})",
                            style = MaterialTheme.typography.labelSmall,
                            color = if (match.timeoutsLeft > 0) BroadcastGold else TextMuted,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    OutlinedButton(
                        onClick = onFastSim,
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier
                            .height(40.dp)
                            .testTag("match_3d_fast_sim_button")
                    ) {
                        Icon(Icons.Filled.FastForward, contentDescription = "До финала", modifier = Modifier.size(15.dp))
                        Spacer(Modifier.width(3.dp))
                        Text("Итог", style = MaterialTheme.typography.labelSmall)
                    }
                }
            }
        }

        // TACTICAL PAUSE MODAL (LIVE COACHING ADJUSTMENT)
        if (match.isTacticalTimeoutOpen) {
            AlertDialog(
                onDismissRequest = onDismissTacticalTimeout,
                containerColor = GraphiteSurface,
                title = {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Icon(Icons.Filled.Timer, contentDescription = null, tint = BroadcastGold)
                        Text("ТАКТИЧЕСКАЯ ПАУЗА (осталось ${match.timeoutsLeft})", style = MaterialTheme.typography.titleMedium, color = BroadcastGold)
                    }
                },
                text = {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(
                            text = "Счёт ${match.playerScore}:${match.opponentScore} • Тильт ${match.liveTilt}%. Выбери корректировку тренера — снимает -10 тильта и даёт тактический буст на 3 раунда:",
                            style = MaterialTheme.typography.bodySmall,
                            color = TextSecondary
                        )
                        TacticalGameplan.entries.forEach { plan ->
                            Surface(
                                color = if (plan == match.gameplan) BroadcastGold.copy(alpha = 0.14f) else GraphiteCard,
                                shape = RoundedCornerShape(8.dp),
                                border = BorderStroke(1.dp, if (plan == match.gameplan) BroadcastGold else GraphiteBorder),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { onApplyTacticalTimeout(plan) }
                                    .testTag("timeout_plan_${plan.name.lowercase()}")
                            ) {
                                Column(modifier = Modifier.padding(10.dp)) {
                                    Text(plan.title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = TextPrimary)
                                    Text(plan.subtitle, style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                                }
                            }
                        }
                    }
                },
                confirmButton = {},
                dismissButton = {
                    TextButton(onClick = onDismissTacticalTimeout) {
                        Text("Отмена", color = TextSecondary)
                    }
                }
            )
        }
    }
}

@Composable
private fun LiveTacticalMiniRadar(
    match: Arena3DMatchState,
    modifier: Modifier = Modifier
) {
    Surface(
        color = GraphiteBg.copy(alpha = 0.88f),
        shape = RoundedCornerShape(8.dp),
        border = BorderStroke(1.dp, GraphiteBorder),
        modifier = modifier
    ) {
        Box(modifier = Modifier.fillMaxSize().padding(4.dp)) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val w = size.width
                val h = size.height
                fun mapX(wx: Float): Float = ((wx + 20.5f) / 41f) * w
                fun mapZ(wz: Float): Float = ((wz + 14.5f) / 29f) * h

                // Draw Arena Boxes & Sites
                Arena3DMatchEngine.arenaBoxes.forEach { box ->
                    val left = mapX(box.cx - box.sx / 2f)
                    val top = mapZ(box.cz - box.sz / 2f)
                    val bw = (box.sx / 41f) * w
                    val bh = (box.sz / 29f) * h
                    val c = if (box.isSiteMarker) BroadcastGold.copy(alpha = 0.25f) else Color(0xFF334155).copy(alpha = 0.72f)
                    drawRect(color = c, topLeft = Offset(left, top), size = Size(bw, bh))
                }

                // Draw Smokes
                match.smokes.forEach { s ->
                    drawCircle(
                        color = Color(0xFFCBD5E1).copy(alpha = 0.35f),
                        radius = (s.radius / 41f) * w,
                        center = Offset(mapX(s.x), mapZ(s.z))
                    )
                }

                // Draw 10 Live Players
                match.players.forEach { p ->
                    val px = mapX(p.x)
                    val pz = mapZ(p.z)
                    if (!p.isAlive) {
                        drawCircle(color = TextMuted.copy(alpha = 0.45f), radius = 2.2f, center = Offset(px, pz))
                    } else {
                        val dotColor = when {
                            p.isUser -> BroadcastGold
                            p.isAlly -> CtBlue
                            else -> TerrorRed
                        }
                        if (p.isUser) {
                            drawCircle(color = BroadcastGold.copy(alpha = 0.38f), radius = 6.5f, center = Offset(px, pz))
                        }
                        drawCircle(color = dotColor, radius = if (p.isUser) 4.0f else 3.2f, center = Offset(px, pz))
                    }
                }

                // Planted Bomb Dot
                if (match.bombPlanted) {
                    drawCircle(
                        color = TerrorRed,
                        radius = 4.6f,
                        center = Offset(mapX(match.bombX), mapZ(match.bombZ))
                    )
                }
            }
            Text(
                text = match.mapName.uppercase(),
                fontSize = 8.sp,
                fontFamily = MonoFontFamily,
                color = BroadcastGold,
                modifier = Modifier.align(Alignment.BottomStart).padding(2.dp)
            )
        }
    }
}

@Composable
private fun BroadcastPlayerHpStrip(
    player: Player3DState,
    isLeftTeam: Boolean
) {
    val hpFrac = (player.hp / 100f).coerceIn(0f, 1f)
    val barColor = when {
        !player.isAlive -> GraphiteElevated
        player.isUser -> BroadcastGold
        isLeftTeam -> CtBlue
        else -> TerrorRed
    }
    Surface(
        color = GraphiteBg.copy(alpha = if (player.isAlive) 0.88f else 0.55f),
        shape = RoundedCornerShape(6.dp),
        border = BorderStroke(1.dp, if (player.isUser) BroadcastGold else GraphiteBorder.copy(alpha = 0.7f)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = if (player.isUser) "★ ${player.nickname}" else player.nickname,
                    fontSize = 10.sp,
                    fontWeight = if (player.isUser) FontWeight.Bold else FontWeight.Medium,
                    color = if (!player.isAlive) TextMuted else if (player.isUser) BroadcastGold else TextPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )
                Text(
                    text = if (player.isAlive) "${player.hp}" else "✕",
                    fontFamily = MonoFontFamily,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    color = if (player.isAlive) barColor else TextMuted
                )
            }
            Spacer(Modifier.height(2.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                LinearProgressIndicator(
                    progress = { hpFrac },
                    color = barColor,
                    trackColor = GraphiteElevated,
                    modifier = Modifier
                        .weight(1f)
                        .height(3.dp)
                        .clip(RoundedCornerShape(2.dp))
                )
                Spacer(Modifier.width(6.dp))
                Text(
                    text = "${when (player.weapon) { ArenaWeaponType.AWP -> "AWP"; ArenaWeaponType.RIFLE -> "RIF"; ArenaWeaponType.PISTOL -> "PST" }} ${player.kills}/${player.deaths}",
                    fontFamily = MonoFontFamily,
                    fontSize = 9.sp,
                    color = TextMuted
                )
            }
        }
    }
}

@Composable
private fun PostMatch3DResultsScreen(
    match: Arena3DMatchState,
    onCompleteMatch: () -> Unit
) {
    val isWin = match.playerScore > match.opponentScore
    val accent = if (isWin) FlowEmerald else TerrorRed
    val user = match.userPlayer
    val mvp = match.mvpPlayer
    val rounds = match.roundsCompleted.coerceAtLeast(1)
    val userRating = user.rating21(rounds)
    val formDelta = if (isWin) ((userRating - 0.9f) * 14f).roundToInt().coerceIn(2, 12) else -5
    val repDelta = if (mvp.isUser) +4 else if (isWin) +2 else 0
    val popDelta = if (mvp.isUser) +5 else if (isWin) +3 else if (userRating >= 1.1f) +1 else -1

    val orgReaction = when {
        isWin && mvp.isUser -> "Тренер и менеджмент в восторге: «${user.nickname} закрыл серию как настоящий франчайз-игрок. Такие перформансы приносят трофеи!»"
        isWin -> "Комментарий тренера: «Отличная дисциплина по экономике и раундам. Закрепляем результат на тренировках перед следующим этапом.»"
        userRating >= 1.10f -> "Комментарий аналитика: «Ты выдал сильный индивидуальный рейтинг (${"%.2f".format(userRating)}), но команде не хватило синергии в клатчах.»"
        else -> "Реакция клуба: «Сложный матч для всей пятёрки. Назначен обязательный разбор демки на ${match.mapName}.»"
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(GraphiteBg)
            .safeDrawingPadding()
            .padding(horizontal = 16.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        // 1. HEADER VICTORY/DEFEAT BANNER
        TacticalCard(accentColor = accent, containerColor = GraphiteSurface) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    Icon(
                        imageVector = if (isWin) Icons.Filled.EmojiEvents else Icons.Filled.Shield,
                        contentDescription = "Итог",
                        tint = if (isWin) BroadcastGold else TerrorRed,
                        modifier = Modifier.size(34.dp)
                    )
                    Column {
                        Text(
                            text = "${if (isWin) "ПОБЕДА" else "ПОРАЖЕНИЕ"} ${match.playerScore}:${match.opponentScore} • ${match.playerTeamName} vs ${match.opponentTeamName}",
                            style = MaterialTheme.typography.headlineSmall,
                            color = accent
                        )
                        Text(
                            text = "${match.tournamentName} (${match.tournamentStage}) • ${match.mapName} • MVP: ${mvp.nickname} (${"%.2f".format(mvp.rating21(rounds))})",
                            style = MaterialTheme.typography.bodySmall,
                            color = TextSecondary
                        )
                    }
                }

                BroadcastGoldButton(
                    text = "К интервью и итогам",
                    onClick = onCompleteMatch,
                    modifier = Modifier.testTag("complete_3d_match_button")
                )
            }
        }

        // 2. ROUND-BY-ROUND TIMELINE STRIP
        if (match.roundHistory.isNotEmpty()) {
            Surface(
                color = GraphiteSurface,
                shape = RoundedCornerShape(10.dp),
                border = BorderStroke(1.dp, GraphiteBorder),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState())
                        .padding(horizontal = 10.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text("РАУНДЫ:", style = MaterialTheme.typography.labelSmall, color = TextMuted, fontWeight = FontWeight.Bold)
                    match.roundHistory.forEachIndexed { idx, rec ->
                        if (idx == 12) {
                            Text("| HT |", fontFamily = MonoFontFamily, fontSize = 10.sp, color = BroadcastGold, modifier = Modifier.padding(horizontal = 3.dp))
                        }
                        Surface(
                            color = if (rec.allyWon) FlowEmerald.copy(alpha = 0.22f) else TerrorRed.copy(alpha = 0.22f),
                            shape = RoundedCornerShape(4.dp),
                            border = BorderStroke(1.dp, if (rec.allyWon) FlowEmerald else TerrorRed)
                        ) {
                            Text(
                                text = "${rec.roundNumber}",
                                fontFamily = MonoFontFamily,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (rec.allyWon) FlowEmerald else TerrorRed,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                            )
                        }
                    }
                }
            }
        }

        // 3. 2-PANE RESULTS: LEFT = PLAYER IMPACT + ORG REACTION, RIGHT = 10-PLAYER SCOREBOARD + HIGHLIGHTS
        Row(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Column(
                modifier = Modifier
                    .weight(0.40f)
                    .fillMaxHeight(),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                TacticalCard(accentColor = BroadcastGold, containerColor = GraphiteSurface) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Text("ТВОЯ СТАТИСТИКА (${user.nickname})", style = MaterialTheme.typography.titleSmall, color = BroadcastGold)
                        if (mvp.isUser) PillTag("MVP МАТЧА", BroadcastGold)
                    }
                    Spacer(Modifier.height(6.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        HudMetricTile("RATING 2.1", "%.2f".format(userRating), if (userRating >= 1.05f) FlowEmerald else BroadcastGold, Modifier.weight(1f))
                        HudMetricTile("K-D-A", "${user.kills}-${user.deaths}-${user.assists}", TextPrimary, Modifier.weight(1f))
                    }
                    Spacer(Modifier.height(5.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        HudMetricTile("ADR", "%.1f".format(user.adr(rounds)), TextPrimary, Modifier.weight(1f))
                        HudMetricTile("KAST", "${user.kastPct(rounds).roundToInt()}%", FlowEmerald, Modifier.weight(1f))
                        HudMetricTile("HS%", "${user.hsPct()}%", BroadcastGold, Modifier.weight(1f))
                    }
                }

                TacticalCard(containerColor = GraphiteSurface, modifier = Modifier.weight(1f)) {
                    Text("ВЛИЯНИЕ НА КАРЬЕРУ И РЕАКЦИЯ КЛУБА", style = MaterialTheme.typography.titleSmall, color = BroadcastGold)
                    Spacer(Modifier.height(6.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                        HudMetricTile("ФОРМА", "${if (formDelta >= 0) "+" else ""}$formDelta%", if (formDelta >= 0) FlowEmerald else TerrorRed, Modifier.weight(1f))
                        HudMetricTile("РЕПУТ.", "+$repDelta", BroadcastGold, Modifier.weight(1f))
                        HudMetricTile("МЕДИА", "${if (popDelta >= 0) "+" else ""}$popDelta", CtBlue, Modifier.weight(1f))
                        HudMetricTile("ХИМИЯ", if (isWin) "+3%" else "-2%", if (isWin) FlowEmerald else TerrorRed, Modifier.weight(1f))
                    }
                    Spacer(Modifier.height(8.dp))
                    Surface(
                        color = GraphiteCard,
                        shape = RoundedCornerShape(8.dp),
                        border = BorderStroke(1.dp, GraphiteBorder),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = orgReaction,
                            style = MaterialTheme.typography.bodySmall,
                            color = TextSecondary,
                            modifier = Modifier.padding(10.dp)
                        )
                    }
                }
            }

            TacticalCard(containerColor = GraphiteSurface, modifier = Modifier.weight(0.60f).fillMaxHeight()) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("СТАТИСТИКА МАТЧА (10 ИГРОКОВ)", style = MaterialTheme.typography.titleSmall, color = BroadcastGold)
                    if (match.keyHighlights.isNotEmpty()) {
                        PillTag("${match.keyHighlights.size} ХАЙЛАЙТА", CtBlue)
                    }
                }
                Spacer(Modifier.height(6.dp))
                LazyColumn(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    item {
                        Text(match.playerTeamName.uppercase(), style = MaterialTheme.typography.labelSmall, color = BroadcastGold, fontWeight = FontWeight.Bold)
                    }
                    items(match.players.filter { it.isAlly }.sortedByDescending { it.rating21(rounds) }, key = { it.id }) { p ->
                        ScoreboardPlayerRow(p, rounds, isMvp = p.id == mvp.id)
                    }
                    item {
                        Spacer(Modifier.height(5.dp))
                        Text(match.opponentTeamName.uppercase(), style = MaterialTheme.typography.labelSmall, color = TerrorRed, fontWeight = FontWeight.Bold)
                    }
                    items(match.players.filter { !it.isAlly }.sortedByDescending { it.rating21(rounds) }, key = { it.id }) { p ->
                        ScoreboardPlayerRow(p, rounds, isMvp = p.id == mvp.id)
                    }
                    if (match.keyHighlights.isNotEmpty()) {
                        item {
                            Spacer(Modifier.height(6.dp))
                            Text("КЛЮЧЕВЫЕ ЭПИЗОДЫ", style = MaterialTheme.typography.labelSmall, color = CtBlue, fontWeight = FontWeight.Bold)
                        }
                        items(match.keyHighlights.take(4)) { hl ->
                            Surface(
                                color = GraphiteCard,
                                shape = RoundedCornerShape(6.dp),
                                border = BorderStroke(1.dp, GraphiteBorder),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    PillTag("R${hl.roundNumber}", if (hl.isAllyHighlight) BroadcastGold else TerrorRed)
                                    Column {
                                        Text(hl.title, style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold, color = TextPrimary)
                                        Text(hl.detail, style = MaterialTheme.typography.labelSmall, color = TextSecondary)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ScoreboardPlayerRow(
    p: Player3DState,
    rounds: Int,
    isMvp: Boolean
) {
    Surface(
        color = if (p.isUser) BroadcastGold.copy(alpha = 0.14f) else GraphiteCard,
        shape = RoundedCornerShape(7.dp),
        border = BorderStroke(1.dp, if (p.isUser) BroadcastGold else GraphiteBorder),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(modifier = Modifier.weight(1.3f), horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = if (p.isUser) "${p.nickname} (ТЫ)" else p.nickname,
                    style = MaterialTheme.typography.bodySmall,
                    fontWeight = if (p.isUser) FontWeight.Bold else FontWeight.Medium,
                    color = if (p.isUser) BroadcastGold else TextPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                if (isMvp) PillTag("MVP", BroadcastGold)
            }
            Text("${p.kills}-${p.deaths}-${p.assists}", fontFamily = MonoFontFamily, style = MaterialTheme.typography.labelSmall, modifier = Modifier.weight(0.75f))
            Text("ADR ${p.adr(rounds).roundToInt()}", fontFamily = MonoFontFamily, style = MaterialTheme.typography.labelSmall, color = TextSecondary, modifier = Modifier.weight(0.75f))
            Text("KAST ${p.kastPct(rounds).roundToInt()}%", fontFamily = MonoFontFamily, style = MaterialTheme.typography.labelSmall, color = FlowEmerald, modifier = Modifier.weight(0.8f))
            Text(
                text = "%.2f".format(p.rating21(rounds)),
                fontFamily = MonoFontFamily,
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.Bold,
                color = if (p.rating21(rounds) >= 1.05f) FlowEmerald else BroadcastGold
            )
        }
    }
}
