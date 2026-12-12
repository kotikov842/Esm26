package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Leaderboard
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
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
import com.example.data.local.MatchHistoryEntity
import com.example.data.local.TournamentMatchEntity
import com.example.data.model.CompetitiveTier
import com.example.data.roster.RosterDatabaseSnapshot
import com.example.ui.components.HudMetricTile
import com.example.ui.components.OrgCrestBadge
import com.example.ui.components.PillTag
import com.example.ui.components.SectionHeader
import com.example.ui.components.TacticalCard
import com.example.ui.components.TierBadge
import com.example.ui.theme.EsportsTeal
import com.example.ui.theme.FlowEmerald
import com.example.ui.theme.MajorGold
import com.example.ui.theme.MonoFontFamily
import com.example.ui.theme.ObsidianCard
import com.example.ui.theme.ObsidianSurface
import com.example.ui.theme.TerrorRed
import kotlin.math.roundToInt

@Composable
fun TournamentsScreen(
    career: CareerEntity,
    leagueTeams: List<LeagueTeamEntity>,
    matchHistory: List<MatchHistoryEntity>,
    tournamentBracket: List<TournamentMatchEntity>,
    rosterDb: RosterDatabaseSnapshot
) {
    var rightSubTab by rememberSaveable { mutableIntStateOf(0) } // 0 = World Ranking, 1 = Match History
    val sortedTeams = leagueTeams.sortedByDescending { it.points }
    val myRank = (sortedTeams.indexOfFirst { it.teamId == career.teamId } + 1).coerceAtLeast(1)
    val tier = CompetitiveTier.fromLevel(career.teamTierLevel)

    // 2-Pane Landscape Layout: Left = Tournament Bracket + Career Ladder, Right = HLTV Top-16 & Match History
    Row(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 14.dp, vertical = 10.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // LEFT PANE (53%): Active Tournament & 8-Team Bracket Tree
        LazyColumn(
            modifier = Modifier
                .weight(0.53f)
                .fillMaxHeight(),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            item {
                TacticalCard(
                    accentColor = MajorGold,
                    containerColor = ObsidianSurface,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(Icons.Filled.EmojiEvents, contentDescription = "Турнир", tint = MajorGold, modifier = Modifier.size(20.dp))
                                Text(
                                    text = career.currentTournamentName,
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            Spacer(Modifier.height(2.dp))
                            Text(
                                text = "Стадия: ${career.currentTournamentStage} • Призовой пул за кубок: $${tier.prizePoolPerWin}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        TierBadge(tierLevel = career.teamTierLevel)
                    }

                    Spacer(Modifier.height(10.dp))

                    // Career Trophy & Rank Summary
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        HudMetricTile("МЕСТО В МИРЕ", "#$myRank", EsportsTeal, Modifier.weight(1f))
                        HudMetricTile("КУБКИ", "${career.trophiesCount}", MajorGold, Modifier.weight(1f))
                        HudMetricTile("МЕЙДЖОРЫ", "${career.majorTrophies}", MajorGold, Modifier.weight(1f))
                        HudMetricTile("ПОБЕД В СЕТКЕ", "${career.tournamentWinsInRun}/3", FlowEmerald, Modifier.weight(1f))
                    }

                    Spacer(Modifier.height(10.dp))

                    // Competitive Ladder Bar (Tier-3 -> Tier-2 -> Tier-1 -> Major)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        CompetitiveTier.entries.forEach { t ->
                            val reached = career.teamTierLevel >= t.level
                            val active = career.teamTierLevel == t.level
                            Surface(
                                modifier = Modifier.weight(1f),
                                color = when {
                                    active -> EsportsTeal.copy(alpha = 0.22f)
                                    reached -> FlowEmerald.copy(alpha = 0.12f)
                                    else -> ObsidianCard
                                },
                                shape = RoundedCornerShape(6.dp),
                                border = BorderStroke(
                                    1.dp,
                                    when {
                                        active -> EsportsTeal
                                        reached -> FlowEmerald.copy(alpha = 0.4f)
                                        else -> MaterialTheme.colorScheme.outline
                                    }
                                )
                            ) {
                                Text(
                                    text = t.shortLabel,
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = if (active) EsportsTeal else if (reached) FlowEmerald else MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 5.dp),
                                    maxLines = 1
                                )
                            }
                        }
                    }
                }
            }

            // 8-TEAM PLAYOFF BRACKET CARD
            item {
                TacticalCard(
                    accentColor = EsportsTeal,
                    containerColor = ObsidianSurface,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("tournament_bracket_card")
                ) {
                    SectionHeader(
                        title = "ТУРНИРНАЯ СЕТКА PLAYOFF (8 КОМАНД)",
                        trailing = career.currentTournamentStage
                    )
                    Spacer(Modifier.height(10.dp))

                    val qfMatches = tournamentBracket.filter { it.roundStage == 0 }.sortedBy { it.slotIndex }
                    val sfMatches = tournamentBracket.filter { it.roundStage == 1 }.sortedBy { it.slotIndex }
                    val gfMatches = tournamentBracket.filter { it.roundStage == 2 }.sortedBy { it.slotIndex }

                    if (tournamentBracket.isEmpty()) {
                        Text(
                            text = "Сетка обновится перед стартом следующего турнира.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    } else {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            // Column 1: Quarterfinals
                            Column(
                                modifier = Modifier.weight(1f),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Text("1/4 ФИНАЛА", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant, fontWeight = FontWeight.Bold)
                                qfMatches.forEach { m -> BracketMatchMiniCard(m) }
                            }
                            // Column 2: Semifinals
                            Column(
                                modifier = Modifier.weight(1f),
                                verticalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Text("1/2 ФИНАЛА", style = MaterialTheme.typography.labelSmall, color = EsportsTeal, fontWeight = FontWeight.Bold)
                                sfMatches.forEach { m -> BracketMatchMiniCard(m) }
                            }
                            // Column 3: Grand Final
                            Column(
                                modifier = Modifier.weight(1f),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Text("ГРАНД-ФИНАЛ", style = MaterialTheme.typography.labelSmall, color = MajorGold, fontWeight = FontWeight.Bold)
                                gfMatches.forEach { m -> BracketMatchMiniCard(m, isFinal = true) }
                            }
                        }
                    }
                }
            }
        }

        // RIGHT PANE (47%): Toggle between World Ranking & Match History
        Column(
            modifier = Modifier
                .weight(0.47f)
                .fillMaxHeight(),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                FilterChip(
                    selected = rightSubTab == 0,
                    onClick = { rightSubTab = 0 },
                    leadingIcon = { Icon(Icons.Filled.Leaderboard, contentDescription = null, modifier = Modifier.size(16.dp)) },
                    label = { Text("Мировой рейтинг (${sortedTeams.size})") },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = EsportsTeal.copy(alpha = 0.2f),
                        selectedLabelColor = EsportsTeal
                    ),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("tourney_tab_rankings")
                )
                FilterChip(
                    selected = rightSubTab == 1,
                    onClick = { rightSubTab = 1 },
                    leadingIcon = { Icon(Icons.Filled.History, contentDescription = null, modifier = Modifier.size(16.dp)) },
                    label = { Text("История матчей (${matchHistory.size})") },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = EsportsTeal.copy(alpha = 0.2f),
                        selectedLabelColor = EsportsTeal
                    ),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("tourney_tab_history")
                )
            }

            if (rightSubTab == 0) {
                LazyColumn(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    itemsIndexed(sortedTeams, key = { _, t -> t.teamId }) { index, team ->
                        val isMine = team.teamId == career.teamId
                        val meta = rosterDb.teams.find { it.teamId == team.teamId }
                        TacticalCard(
                            accentColor = if (isMine) EsportsTeal else null,
                            containerColor = if (isMine) EsportsTeal.copy(alpha = 0.12f) else ObsidianSurface,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Text(
                                    text = "#${index + 1}",
                                    fontFamily = MonoFontFamily,
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = if (index < 3) MajorGold else if (isMine) EsportsTeal else MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.width(30.dp)
                                )
                                OrgCrestBadge(
                                    tag = team.tag,
                                    primaryHex = meta?.primaryColorHex ?: "#14B8A6",
                                    secondaryHex = meta?.secondaryColorHex ?: "#0F172A",
                                    size = 34.dp
                                )
                                Column(modifier = Modifier.weight(1f)) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Text(
                                            text = team.name,
                                            style = MaterialTheme.typography.titleSmall,
                                            fontWeight = FontWeight.Bold,
                                            color = if (isMine) EsportsTeal else MaterialTheme.colorScheme.onSurface,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        if (isMine) PillTag("ТЫ", EsportsTeal)
                                    }
                                    Text(
                                        text = "W-L: ${team.wins}-${team.losses} • Сила: ${team.power}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                Column(horizontalAlignment = Alignment.End) {
                                    Text(
                                        text = "${team.points} pts",
                                        fontFamily = MonoFontFamily,
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    TierBadge(tierLevel = team.tierLevel)
                                }
                            }
                        }
                    }
                }
            } else {
                if (matchHistory.isEmpty()) {
                    TacticalCard(containerColor = ObsidianSurface, modifier = Modifier.fillMaxWidth()) {
                        Text(
                            text = "Ты ещё не сыграл официальных матчей. Выйди на сервер из Хаба!",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                } else {
                    LazyColumn(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        items(matchHistory, key = { it.id }) { m ->
                            val accent = if (m.isWin) FlowEmerald else TerrorRed
                            val kd = if (m.deaths == 0) m.kills.toFloat() else m.kills.toFloat() / m.deaths.toFloat()
                            TacticalCard(
                                accentColor = accent,
                                containerColor = ObsidianSurface,
                                modifier = Modifier.fillMaxWidth()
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
                                                text = "vs ${m.opponentName} (${m.playerScore}:${m.opponentScore})",
                                                style = MaterialTheme.typography.titleSmall,
                                                fontWeight = FontWeight.Bold,
                                                color = accent,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                            if (m.isMvp) {
                                                Icon(Icons.Filled.Star, contentDescription = "MVP", tint = MajorGold, modifier = Modifier.size(16.dp))
                                            }
                                        }
                                        Text(
                                            text = "${m.tournamentName} • ${m.mapName} • S${m.season} W${m.week}",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                    PillTag("RTG ${"%.2f".format(m.rating)}", if (m.rating >= 1.05f) FlowEmerald else MajorGold)
                                }
                                Spacer(Modifier.height(6.dp))
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text("KDA: ${m.kills}-${m.deaths}-${m.assists}", style = MaterialTheme.typography.labelSmall, fontFamily = MonoFontFamily, color = MaterialTheme.colorScheme.onSurface)
                                    Text("K/D: ${"%.2f".format(kd)}", style = MaterialTheme.typography.labelSmall, fontFamily = MonoFontFamily, color = EsportsTeal)
                                    Text("ADR: ${m.adr.roundToInt()}", style = MaterialTheme.typography.labelSmall, fontFamily = MonoFontFamily, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    Text("KAST: ${m.kast.roundToInt()}%", style = MaterialTheme.typography.labelSmall, fontFamily = MonoFontFamily, color = FlowEmerald)
                                    Text("HS: ${m.hsPercent}%", style = MaterialTheme.typography.labelSmall, fontFamily = MonoFontFamily, color = MajorGold)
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
private fun BracketMatchMiniCard(
    match: TournamentMatchEntity,
    isFinal: Boolean = false
) {
    val border = when {
        match.isPlayerMatch -> EsportsTeal
        isFinal -> MajorGold
        else -> MaterialTheme.colorScheme.outline
    }
    Surface(
        color = if (match.isPlayerMatch) EsportsTeal.copy(alpha = 0.14f) else ObsidianCard,
        shape = RoundedCornerShape(8.dp),
        border = BorderStroke(1.dp, border.copy(alpha = if (match.isPlayerMatch || isFinal) 0.8f else 0.45f)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp),
            verticalArrangement = Arrangement.spacedBy(3.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = match.teamATag,
                    fontFamily = MonoFontFamily,
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold,
                    color = if (match.isPlayerMatch) EsportsTeal else MaterialTheme.colorScheme.onSurface,
                    maxLines = 1
                )
                Text(
                    text = match.scoreA?.toString() ?: "-",
                    fontFamily = MonoFontFamily,
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold,
                    color = FlowEmerald
                )
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = match.teamBTag,
                    fontFamily = MonoFontFamily,
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1
                )
                Text(
                    text = match.scoreB?.toString() ?: "-",
                    fontFamily = MonoFontFamily,
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}
