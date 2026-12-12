package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.local.CareerEntity
import com.example.data.local.LeagueTeamEntity
import com.example.data.local.TeammateEntity
import com.example.data.model.GameCatalog
import com.example.data.model.GraphicsQuality
import com.example.data.model.MatchFormat
import com.example.data.model.PlayerRole
import com.example.data.model.TacticalGameplan
import com.example.data.roster.RosterDatabaseSnapshot
import com.example.ui.components.HudMetricTile
import com.example.ui.components.OrgCrestBadge
import com.example.ui.components.PillTag
import com.example.ui.components.TacticalCard
import com.example.ui.components.energyColor
import com.example.ui.components.tiltColor
import com.example.ui.theme.EsportsTeal
import com.example.ui.theme.FlowEmerald
import com.example.ui.theme.MajorGold
import com.example.ui.theme.MonoFontFamily
import com.example.ui.theme.ObsidianBg
import com.example.ui.theme.ObsidianCard
import com.example.ui.theme.ObsidianSurface
import com.example.ui.theme.TacticalCyan
import com.example.ui.theme.TerrorRed

@Composable
fun PreMatchPrepScreen(
    career: CareerEntity,
    teammates: List<TeammateEntity>,
    opponent: LeagueTeamEntity,
    rosterDb: RosterDatabaseSnapshot,
    graphicsQuality: GraphicsQuality,
    onBack: () -> Unit,
    onStart3DMatch: (MatchFormat, TacticalGameplan) -> Unit
) {
    BackHandler { onBack() }

    var selectedFormat by rememberSaveable { mutableStateOf(MatchFormat.BO1) }
    var selectedGameplan by rememberSaveable { mutableStateOf(TacticalGameplan.DEFAULT_CONTROL) }

    val mapSpec = GameCatalog.mapById(career.nextMapId)
    val myTeamMeta = rosterDb.teams.find { it.teamId == career.teamId }
    val oppTeamMeta = rosterDb.teams.find { it.teamId == opponent.teamId }
    val userRole = PlayerRole.entries.find { it.name == career.roleName } ?: PlayerRole.RIFLER
    val allyPlayers = teammates.filter { !it.isCoach }.take(4)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(ObsidianBg)
            .safeDrawingPadding()
            .padding(horizontal = 18.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        // Header Row
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                IconButton(onClick = onBack, modifier = Modifier.testTag("prematch_back_button")) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Назад", tint = EsportsTeal)
                }
                Column {
                    Text("ПРЕДМАТЧЕВАЯ ПОДГОТОВКА • 3D АРЕНА", style = MaterialTheme.typography.headlineSmall)
                    Text(
                        text = "${career.currentTournamentName} (${career.currentTournamentStage}) • Bastion 3D (${mapSpec.name})",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                PillTag("3D: ${graphicsQuality.title}", TacticalCyan)
                Button(
                    onClick = { onStart3DMatch(selectedFormat, selectedGameplan) },
                    colors = ButtonDefaults.buttonColors(containerColor = FlowEmerald, contentColor = ObsidianBg),
                    modifier = Modifier
                        .height(52.dp)
                        .testTag("launch_3d_match_button")
                ) {
                    Icon(Icons.Filled.PlayArrow, contentDescription = null)
                    Spacer(Modifier.width(6.dp))
                    Text("НАЧАТЬ МАТЧ (3D)", fontWeight = FontWeight.Bold)
                }
            }
        }

        // 2-Pane Landscape Pre-Match Briefing
        Row(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // LEFT PANE (52%): Both Rosters Side-by-Side + Team Condition
            LazyColumn(
                modifier = Modifier
                    .weight(0.52f)
                    .fillMaxHeight(),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                item {
                    TacticalCard(accentColor = EsportsTeal, containerColor = ObsidianSurface) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                OrgCrestBadge(career.teamTag, myTeamMeta?.primaryColorHex ?: "#14B8A6", myTeamMeta?.secondaryColorHex ?: "#0F172A", 42.dp)
                                Column {
                                    Text(career.teamName, style = MaterialTheme.typography.titleMedium, color = EsportsTeal)
                                    Text("Твой состав", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                            }
                            Text("VS", fontFamily = MonoFontFamily, style = MaterialTheme.typography.titleLarge, color = MajorGold)
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                Column(horizontalAlignment = Alignment.End) {
                                    Text(opponent.name, style = MaterialTheme.typography.titleMedium, color = TerrorRed)
                                    Text("Сила ${opponent.power}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                                OrgCrestBadge(opponent.tag, oppTeamMeta?.primaryColorHex ?: "#EF4444", oppTeamMeta?.secondaryColorHex ?: "#18181B", 42.dp)
                            }
                        }
                        Spacer(Modifier.height(10.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            // Your 5 players
                            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(5.dp)) {
                                RosterRowChip(career.nickname, userRole.shortTag, career.overallSkill, highlight = true)
                                allyPlayers.forEach { tm ->
                                    RosterRowChip(tm.nickname, tm.roleName.take(4), tm.rating, highlight = false)
                                }
                            }
                            // Opponent 5 players
                            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(5.dp)) {
                                val oppPlayers = oppTeamMeta?.players.orEmpty()
                                for (i in 0 until 5) {
                                    val op = oppPlayers.getOrNull(i)
                                    RosterRowChip(
                                        op?.nickname ?: "${opponent.tag} #${i + 1}",
                                        op?.role?.shortTag ?: "RFL",
                                        op?.overall ?: opponent.power,
                                        highlight = false,
                                        isEnemy = true
                                    )
                                }
                            }
                        }
                    }
                }

                item {
                    TacticalCard(containerColor = ObsidianSurface) {
                        Text("Состояние твоей команды перед сервером", style = MaterialTheme.typography.titleSmall, color = FlowEmerald)
                        Spacer(Modifier.height(8.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            HudMetricTile("ФОРМА", "${career.form}%", FlowEmerald, Modifier.weight(1f))
                            HudMetricTile("ЭНЕРГИЯ", "${career.energy}%", energyColor(career.energy), Modifier.weight(1f))
                            HudMetricTile("ХИМИЯ", "${career.teamChemistry}%", EsportsTeal, Modifier.weight(1f))
                            HudMetricTile("ТИЛЬТ", "${career.tilt}%", tiltColor(career.tilt), Modifier.weight(1f))
                        }
                    }
                }
            }

            // RIGHT PANE (48%): Format, Arena Info & Tactical Gameplan Selection
            LazyColumn(
                modifier = Modifier
                    .weight(0.48f)
                    .fillMaxHeight(),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                item {
                    TacticalCard(accentColor = MajorGold, containerColor = ObsidianSurface) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            Icon(Icons.Filled.Visibility, contentDescription = "3D Арена", tint = MajorGold, modifier = Modifier.size(18.dp))
                            Text("Карта и формат серии", style = MaterialTheme.typography.titleSmall, color = MajorGold)
                        }
                        Spacer(Modifier.height(6.dp))
                        Text(
                            text = "Тестовая 3D арена: Bastion 3D Arena (сценарий ${mapSpec.name})",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = "Свободная 3D-камера сверху под углом, пауза, ускорение 1x/2x/4x и переключение точек обзора A / B / Мид / Игрок.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(Modifier.height(8.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            MatchFormat.entries.forEach { fmt ->
                                FilterChip(
                                    selected = selectedFormat == fmt,
                                    onClick = { selectedFormat = fmt },
                                    label = { Text(fmt.title) },
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = MajorGold.copy(alpha = 0.22f),
                                        selectedLabelColor = MajorGold
                                    ),
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }
                    }
                }

                item {
                    TacticalCard(containerColor = ObsidianSurface) {
                        Text("Тактическая подготовка на матч", style = MaterialTheme.typography.titleSmall, color = EsportsTeal)
                        Spacer(Modifier.height(8.dp))
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            TacticalGameplan.entries.forEach { plan ->
                                val active = plan == selectedGameplan
                                TacticalCard(
                                    accentColor = if (active) EsportsTeal else null,
                                    containerColor = if (active) EsportsTeal.copy(alpha = 0.16f) else ObsidianCard,
                                    onClick = { selectedGameplan = plan },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("gameplan_${plan.name.lowercase()}")
                                ) {
                                    Text(
                                        text = plan.title,
                                        style = MaterialTheme.typography.titleSmall,
                                        color = if (active) EsportsTeal else MaterialTheme.colorScheme.onSurface
                                    )
                                    Text(
                                        text = plan.subtitle,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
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
private fun RosterRowChip(
    nick: String,
    roleTag: String,
    rating: Int,
    highlight: Boolean,
    isEnemy: Boolean = false
) {
    Surface(
        color = if (highlight) EsportsTeal.copy(alpha = 0.16f) else ObsidianCard,
        shape = RoundedCornerShape(8.dp),
        border = BorderStroke(
            1.dp,
            when {
                highlight -> EsportsTeal
                isEnemy -> TerrorRed.copy(alpha = 0.3f)
                else -> MaterialTheme.colorScheme.outline
            }
        ),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 9.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = if (highlight) "$nick (ТЫ)" else nick,
                style = MaterialTheme.typography.bodySmall,
                fontWeight = if (highlight) FontWeight.Bold else FontWeight.Medium,
                color = if (highlight) EsportsTeal else MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f)
            )
            Text(
                text = "$roleTag • $rating",
                fontFamily = MonoFontFamily,
                style = MaterialTheme.typography.labelSmall,
                color = if (isEnemy) TerrorRed else FlowEmerald
            )
        }
    }
}
