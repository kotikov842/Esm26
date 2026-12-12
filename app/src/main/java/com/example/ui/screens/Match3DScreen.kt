package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.FastForward
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.Star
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
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.model.GraphicsQuality
import com.example.engine3d.Arena3DMatchState
import com.example.engine3d.Arena3DSurface
import com.example.engine3d.CameraFocusMode
import com.example.engine3d.Player3DState
import com.example.ui.components.HudMetricTile
import com.example.ui.components.OrgCrestBadge
import com.example.ui.components.PillTag
import com.example.ui.components.TacticalCard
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
fun Match3DScreen(
    match: Arena3DMatchState,
    graphicsQuality: GraphicsQuality,
    onTogglePause: () -> Unit,
    onSetSpeed: (Float) -> Unit,
    onSetCameraFocus: (CameraFocusMode) -> Unit,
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

    val user = match.userPlayer
    val timerInt = if (match.bombPlanted) match.bombTimerSeconds.roundToInt() else match.roundTimerSeconds.roundToInt()
    val timerText = if (match.bombPlanted) {
        "C4 0:%02d".format(timerInt.coerceAtLeast(0))
    } else {
        "%d:%02d".format(timerInt / 60, timerInt % 60)
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(ObsidianBg)
            .safeDrawingPadding()
    ) {
        // FULL-BLEED HARDWARE-ACCELERATED 3D OPENGL ES 3.0 ARENA
        Arena3DSurface(
            matchState = match,
            graphicsQuality = graphicsQuality,
            modifier = Modifier
                .fillMaxSize()
                .testTag("arena_3d_surface")
        )

        // TOP BROADCAST SCOREBOARD HUD OVERLAY
        Surface(
            color = ObsidianSurface.copy(alpha = 0.88f),
            shape = RoundedCornerShape(12.dp),
            border = BorderStroke(1.dp, EsportsTeal.copy(alpha = 0.55f)),
            modifier = Modifier
                .align(Alignment.TopCenter)
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 8.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 7.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.weight(0.32f)
                ) {
                    PillTag(if (match.isPlayerCT) "CT" else "T", if (match.isPlayerCT) CtBlue else MajorGold)
                    Column {
                        Text(
                            text = "${match.arenaName} • R${match.roundNumber}",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = match.eventHeadline,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                // Center Score + Timer
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.weight(0.36f)
                ) {
                    Spacer(Modifier.weight(1f))
                    OrgCrestBadge(match.playerTeamTag, match.playerPrimaryHex, "#0F172A", 32.dp)
                    Text(match.playerTeamTag, style = MaterialTheme.typography.titleSmall, color = EsportsTeal, fontWeight = FontWeight.Bold)
                    Surface(
                        color = ObsidianBg,
                        shape = RoundedCornerShape(8.dp),
                        border = BorderStroke(1.dp, if (match.bombPlanted) TerrorRed else EsportsTeal)
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 3.dp)
                        ) {
                            Text(
                                text = "${match.playerScore} : ${match.opponentScore}",
                                fontFamily = MonoFontFamily,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.testTag("match_3d_scoreboard")
                            )
                            Text(
                                text = timerText,
                                fontFamily = MonoFontFamily,
                                style = MaterialTheme.typography.labelSmall,
                                color = if (match.bombPlanted) TerrorRed else MajorGold
                            )
                        }
                    }
                    Text(match.opponentTeamTag, style = MaterialTheme.typography.titleSmall, color = TerrorRed, fontWeight = FontWeight.Bold)
                    OrgCrestBadge(match.opponentTeamTag, match.opponentPrimaryHex, "#18181B", 32.dp)
                    Spacer(Modifier.weight(1f))
                }

                // Live User Telemetry
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(0.32f)
                ) {
                    Spacer(Modifier.weight(1f))
                    PillTag("KDA ${user.kills}-${user.deaths}-${user.assists}", EsportsTeal)
                    PillTag("RTG ${"%.2f".format(user.rating21(match.roundsCompleted))}", FlowEmerald)
                }
            }
        }

        // TOP-RIGHT LIVE KILLFEED OVERLAY
        if (match.killFeed.isNotEmpty()) {
            Column(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(top = 74.dp, end = 14.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp),
                horizontalAlignment = Alignment.End
            ) {
                match.killFeed.take(4).forEach { entry ->
                    Surface(
                        color = ObsidianBg.copy(alpha = 0.84f),
                        shape = RoundedCornerShape(6.dp),
                        border = BorderStroke(1.dp, if (entry.isKillerAlly) FlowEmerald.copy(alpha = 0.55f) else TerrorRed.copy(alpha = 0.55f))
                    ) {
                        Text(
                            text = "${entry.killer} [${entry.weapon}${if (entry.isHeadshot) " HS" else ""}] ${entry.victim}",
                            style = MaterialTheme.typography.labelSmall,
                            color = if (entry.isKillerAlly) FlowEmerald else TerrorRed,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                        )
                    }
                }
            }
        }

        // BOTTOM 3D CAMERA & PLAYBACK CONTROL DOCK
        Surface(
            color = ObsidianSurface.copy(alpha = 0.90f),
            shape = RoundedCornerShape(12.dp),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 8.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                // Playback Controls: Pause/Play + 1x / 2x / 4x
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Button(
                        onClick = onTogglePause,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (match.isPaused) FlowEmerald else EsportsTeal,
                            contentColor = ObsidianBg
                        ),
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("match_3d_pause_button")
                    ) {
                        Icon(if (match.isPaused) Icons.Filled.PlayArrow else Icons.Filled.Pause, contentDescription = "Пауза", modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(4.dp))
                        Text(if (match.isPaused) "Пуск" else "Пауза", fontWeight = FontWeight.Bold)
                    }

                    listOf(1f, 2f, 4f).forEach { spd ->
                        FilterChip(
                            selected = match.speedMultiplier == spd,
                            onClick = { onSetSpeed(spd) },
                            label = { Text("${spd.toInt()}x", fontFamily = MonoFontFamily) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = MajorGold.copy(alpha = 0.24f),
                                selectedLabelColor = MajorGold
                            ),
                            modifier = Modifier.testTag("match_3d_speed_${spd.toInt()}x")
                        )
                    }
                }

                // 3D Camera Focus Presets
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    CameraFocusMode.entries.forEach { cam ->
                        FilterChip(
                            selected = match.cameraFocus == cam,
                            onClick = { onSetCameraFocus(cam) },
                            label = { Text(cam.title, style = MaterialTheme.typography.labelSmall) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = EsportsTeal.copy(alpha = 0.24f),
                                selectedLabelColor = EsportsTeal
                            ),
                            modifier = Modifier.testTag("match_3d_cam_${cam.name.lowercase()}")
                        )
                    }
                }

                // Instant Finish to Results
                OutlinedButton(
                    onClick = onFastSim,
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .testTag("match_3d_fast_sim_button")
                ) {
                    Icon(Icons.Filled.FastForward, contentDescription = "До финала", modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("Итог")
                }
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

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(ObsidianBg)
            .safeDrawingPadding()
            .padding(horizontal = 18.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        // Header Victory/Defeat Banner
        TacticalCard(accentColor = accent, containerColor = ObsidianSurface) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    Icon(
                        imageVector = if (isWin) Icons.Filled.EmojiEvents else Icons.Filled.Shield,
                        contentDescription = "Итог",
                        tint = if (isWin) MajorGold else TerrorRed,
                        modifier = Modifier.size(34.dp)
                    )
                    Column {
                        Text(
                            text = "${if (isWin) "ПОБЕДА" else "ПОРАЖЕНИЕ"} ${match.playerScore}:${match.opponentScore} • ${match.playerTeamName} vs ${match.opponentTeamName}",
                            style = MaterialTheme.typography.headlineSmall,
                            color = accent
                        )
                        Text(
                            text = "${match.tournamentName} (${match.tournamentStage}) • ${match.arenaName} • MVP: ${mvp.nickname} (${"%.2f".format(mvp.rating21(rounds))})",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                Button(
                    onClick = onCompleteMatch,
                    colors = ButtonDefaults.buttonColors(containerColor = accent, contentColor = ObsidianBg),
                    modifier = Modifier
                        .height(50.dp)
                        .testTag("complete_3d_match_button")
                ) {
                    Icon(Icons.Filled.Star, contentDescription = null)
                    Spacer(Modifier.width(6.dp))
                    Text("СОХРАНИТЬ И К ИНТЕРВЬЮ", fontWeight = FontWeight.Bold)
                }
            }
        }

        // 2-Pane Results: Left = Player Impact & Career Changes, Right = Full 10-Player CS2 Scoreboard
        Row(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // LEFT PANE (38%): Your Stats + MVP + Career Impact
            Column(
                modifier = Modifier
                    .weight(0.38f)
                    .fillMaxHeight(),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                TacticalCard(accentColor = EsportsTeal, containerColor = ObsidianSurface) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("ТВОЯ СТАТИСТИКА (${user.nickname})", style = MaterialTheme.typography.titleSmall, color = EsportsTeal)
                        if (mvp.isUser) PillTag("MVP МАТЧА", MajorGold)
                    }
                    Spacer(Modifier.height(8.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        HudMetricTile("RATING 2.1", "%.2f".format(userRating), if (userRating >= 1.05f) FlowEmerald else MajorGold, Modifier.weight(1f))
                        HudMetricTile("K-D-A", "${user.kills}-${user.deaths}-${user.assists}", EsportsTeal, Modifier.weight(1f))
                    }
                    Spacer(Modifier.height(6.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        HudMetricTile("ADR", "%.1f".format(user.adr(rounds)), MaterialTheme.colorScheme.onSurface, Modifier.weight(1f))
                        HudMetricTile("KAST", "${user.kastPct(rounds).roundToInt()}%", FlowEmerald, Modifier.weight(1f))
                        HudMetricTile("HS%", "${user.hsPct()}%", MajorGold, Modifier.weight(1f))
                    }
                }

                TacticalCard(accentColor = MajorGold, containerColor = ObsidianSurface, modifier = Modifier.weight(1f)) {
                    Text("ВЛИЯНИЕ НА КАРЬЕРУ", style = MaterialTheme.typography.titleSmall, color = MajorGold)
                    Spacer(Modifier.height(8.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        HudMetricTile("ФОРМА", "${if (formDelta >= 0) "+" else ""}$formDelta%", if (formDelta >= 0) FlowEmerald else TerrorRed, Modifier.weight(1f))
                        HudMetricTile("РЕПУТАЦИЯ", "+$repDelta", EsportsTeal, Modifier.weight(1f))
                        HudMetricTile("ХИМИЯ", if (isWin) "+3%" else "-2%", if (isWin) FlowEmerald else MajorGold, Modifier.weight(1f))
                    }
                    Spacer(Modifier.height(8.dp))
                    Text(
                        text = if (isWin) {
                            "Команда продвигается дальше по турнирной сетке! Скауты и аналитики отметили твой вклад в матче."
                        } else {
                            "Поражение в серии — стоит провести разбор демки и укрепить химию в раздевалке."
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            // RIGHT PANE (62%): Full 10-Player Match Scoreboard
            TacticalCard(containerColor = ObsidianSurface, modifier = Modifier.weight(0.62f).fillMaxHeight()) {
                Text("ПОЛНАЯ СТАТИСТИКА КОМАНД (10 ИГРОКОВ)", style = MaterialTheme.typography.titleSmall, color = TacticalCyan)
                Spacer(Modifier.height(6.dp))
                LazyColumn(verticalArrangement = Arrangement.spacedBy(5.dp)) {
                    item {
                        Text(match.playerTeamName.uppercase(), style = MaterialTheme.typography.labelSmall, color = EsportsTeal, fontWeight = FontWeight.Bold)
                    }
                    items(match.players.filter { it.isAlly }.sortedByDescending { it.rating21(rounds) }, key = { it.id }) { p ->
                        ScoreboardPlayerRow(p, rounds, isMvp = p.id == mvp.id)
                    }
                    item {
                        Spacer(Modifier.height(6.dp))
                        Text(match.opponentTeamName.uppercase(), style = MaterialTheme.typography.labelSmall, color = TerrorRed, fontWeight = FontWeight.Bold)
                    }
                    items(match.players.filter { !it.isAlly }.sortedByDescending { it.rating21(rounds) }, key = { it.id }) { p ->
                        ScoreboardPlayerRow(p, rounds, isMvp = p.id == mvp.id)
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
        color = if (p.isUser) EsportsTeal.copy(alpha = 0.16f) else ObsidianCard,
        shape = RoundedCornerShape(8.dp),
        border = BorderStroke(1.dp, if (p.isUser) EsportsTeal else MaterialTheme.colorScheme.outline),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(modifier = Modifier.weight(1.3f), horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = if (p.isUser) "${p.nickname} (ТЫ)" else p.nickname,
                    style = MaterialTheme.typography.bodySmall,
                    fontWeight = if (p.isUser) FontWeight.Bold else FontWeight.Medium,
                    color = if (p.isUser) EsportsTeal else MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                if (isMvp) PillTag("MVP", MajorGold)
            }
            Text("${p.kills}-${p.deaths}-${p.assists}", fontFamily = MonoFontFamily, style = MaterialTheme.typography.labelSmall, modifier = Modifier.weight(0.75f))
            Text("ADR ${p.adr(rounds).roundToInt()}", fontFamily = MonoFontFamily, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.weight(0.75f))
            Text("KAST ${p.kastPct(rounds).roundToInt()}%", fontFamily = MonoFontFamily, style = MaterialTheme.typography.labelSmall, color = FlowEmerald, modifier = Modifier.weight(0.8f))
            Text(
                text = "%.2f".format(p.rating21(rounds)),
                fontFamily = MonoFontFamily,
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.Bold,
                color = if (p.rating21(rounds) >= 1.05f) FlowEmerald else MajorGold
            )
        }
    }
}
