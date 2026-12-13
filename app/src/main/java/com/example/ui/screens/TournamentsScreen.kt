package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Public
import androidx.compose.material.icons.filled.Stadium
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
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.local.CareerEntity
import com.example.data.local.LeagueTeamEntity
import com.example.data.local.MatchHistoryEntity
import com.example.data.local.SocialPostEntity
import com.example.data.local.TournamentMatchEntity
import com.example.data.model.CompetitiveTier
import com.example.data.model.TournamentEventType
import com.example.data.roster.RosterDatabaseSnapshot
import com.example.ui.components.BroadcastSubTabBar
import com.example.ui.components.HudMetricTile
import com.example.ui.components.OrgCrestBadge
import com.example.ui.components.PillTag
import com.example.ui.components.SectionHeader
import com.example.ui.components.TacticalCard
import com.example.ui.components.TierBadge
import com.example.ui.theme.BroadcastBorder
import com.example.ui.theme.BroadcastCrimson
import com.example.ui.theme.BroadcastCtBlue
import com.example.ui.theme.BroadcastGold
import com.example.ui.theme.BroadcastGreen
import com.example.ui.theme.DisplayFontFamily
import com.example.ui.theme.GraphiteBg
import com.example.ui.theme.GraphiteCard
import com.example.ui.theme.GraphiteElevated
import com.example.ui.theme.MonoFontFamily
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

/**
 * SECTION 9 — TOURNAMENTS, LAN ARENA ATMOSPHERE, PLAYOFF BRACKET & WORLD RANKINGS
 * Styled after Reference Image 2 Bottom-Right (Broadcast Arena + Bracket Tree + Trophy).
 */
@Composable
fun TournamentsScreen(
    career: CareerEntity,
    leagueTeams: List<LeagueTeamEntity>,
    matchHistory: List<MatchHistoryEntity>,
    tournamentBracket: List<TournamentMatchEntity>,
    socialPosts: List<SocialPostEntity>,
    rosterDb: RosterDatabaseSnapshot
) {
    var selectedSubTab by rememberSaveable { mutableIntStateOf(0) }
    val sortedTeams = leagueTeams.sortedByDescending { it.points }
    val myRank = (sortedTeams.indexOfFirst { it.teamId == career.teamId } + 1).coerceAtLeast(1)
    val tier = CompetitiveTier.fromLevel(career.teamTierLevel)
    val eventType = TournamentEventType.entries.find { it.name == career.currentEventType } ?: TournamentEventType.REGIONAL

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(GraphiteBg)
            .padding(horizontal = 16.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        // Sub-Tab Header + Event Title
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Icon(
                    imageVector = if (eventType.isLan) Icons.Filled.Stadium else Icons.Filled.Public,
                    contentDescription = null,
                    tint = BroadcastGold,
                    modifier = Modifier.size(22.dp)
                )
                Text(
                    text = "ТУРНИР: ${career.currentTournamentName.uppercase()}",
                    fontFamily = DisplayFontFamily,
                    fontSize = 19.sp,
                    color = TextPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            BroadcastSubTabBar(
                tabs = listOf("Сетка и LAN", "Рейтинг мира", "История и Составы"),
                selectedIndex = selectedSubTab,
                onSelect = { selectedSubTab = it },
                modifier = Modifier.width(380.dp)
            )
        }

        when (selectedSubTab) {
            0 -> BroadcastBracketAndLanTab(
                career = career,
                tier = tier,
                eventType = eventType,
                myRank = myRank,
                tournamentBracket = tournamentBracket,
                rosterDb = rosterDb
            )
            1 -> WorldRankingsTab(
                career = career,
                sortedTeams = sortedTeams,
                rosterDb = rosterDb
            )
            else -> HistoryAndSceneMovesTab(
                matchHistory = matchHistory,
                socialPosts = socialPosts
            )
        }
    }
}

@Composable
private fun BroadcastBracketAndLanTab(
    career: CareerEntity,
    tier: CompetitiveTier,
    eventType: TournamentEventType,
    myRank: Int,
    tournamentBracket: List<TournamentMatchEntity>,
    rosterDb: RosterDatabaseSnapshot
) {
    val qf = tournamentBracket.filter { it.roundStage == 0 }.sortedBy { it.slotIndex }
    val sf = tournamentBracket.filter { it.roundStage == 1 }.sortedBy { it.slotIndex }
    val gf = tournamentBracket.filter { it.roundStage == 2 }.sortedBy { it.slotIndex }

    Column(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        // LAN / Broadcast Event Atmosphere Banner
        Surface(
            shape = RoundedCornerShape(14.dp),
            color = GraphiteCard,
            border = BorderStroke(1.2.dp, BroadcastGold.copy(alpha = 0.55f)),
            modifier = Modifier
                .fillMaxWidth()
                .height(94.dp)
        ) {
            Box(modifier = Modifier.fillMaxSize()) {
                Image(
                    painter = painterResource(id = R.drawable.img_menu_stage_1797098873765),
                    contentDescription = "Сцена турнира",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .fillMaxSize()
                        .alpha(0.36f)
                )
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.horizontalGradient(
                                listOf(GraphiteBg.copy(alpha = 0.90f), GraphiteCard.copy(alpha = 0.70f), GraphiteBg.copy(alpha = 0.85f))
                            )
                        )
                )
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            PillTag(eventType.badge, if (eventType.isLan) BroadcastGold else BroadcastCtBlue)
                            TierBadge(tierLevel = career.teamTierLevel)
                            PillTag("СТАДИЯ: ${career.currentTournamentStage.uppercase()}", BroadcastGreen)
                        }
                        Text(
                            text = "${eventType.title} • ${eventType.venue}",
                            style = MaterialTheme.typography.bodyMedium,
                            color = TextPrimary,
                            fontWeight = FontWeight.SemiBold
                        )
                        Text(
                            text = "Лестница сезона: Квалификации → Региональные → Онлайн-лига → LAN / Major",
                            style = MaterialTheme.typography.labelSmall,
                            color = TextSecondary
                        )
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        HudMetricTile("ПРИЗОВЫЕ", "$${tier.prizePoolPerWin}", BroadcastGold)
                        HudMetricTile("РАНГ", "#$myRank", BroadcastCtBlue)
                        HudMetricTile("ТРОФЕИ", "${career.trophiesCount} (M:${career.majorTrophies})", BroadcastGreen)
                    }
                }
            }
        }

        // Visual Left-to-Right Broadcast Playoff Tree (1/4 -> 1/2 -> Grand Final -> Trophy)
        Surface(
            shape = RoundedCornerShape(14.dp),
            color = GraphiteCard,
            border = BorderStroke(1.dp, BroadcastBorder),
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(14.dp),
                horizontalArrangement = Arrangement.spacedBy(14.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Stage 1: Quarterfinals (1/4 финала)
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight(),
                    verticalArrangement = Arrangement.SpaceEvenly
                ) {
                    Text("1/4 ФИНАЛА", style = MaterialTheme.typography.labelMedium, color = BroadcastGold, fontWeight = FontWeight.Bold)
                    qf.forEach { m ->
                        BracketMatchBox(m, career.teamTag, rosterDb)
                    }
                }

                // Stage 2: Semifinals (1/2 финала)
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight(),
                    verticalArrangement = Arrangement.SpaceEvenly
                ) {
                    Text("1/2 ФИНАЛА", style = MaterialTheme.typography.labelMedium, color = BroadcastGold, fontWeight = FontWeight.Bold)
                    sf.forEach { m ->
                        BracketMatchBox(m, career.teamTag, rosterDb)
                    }
                }

                // Stage 3: Grand Final + Trophy Card
                Column(
                    modifier = Modifier
                        .weight(1.05f)
                        .fillMaxHeight(),
                    verticalArrangement = Arrangement.Center,
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text("ГРАНД-ФИНАЛ", style = MaterialTheme.typography.labelMedium, color = BroadcastGold, fontWeight = FontWeight.Bold)
                    Spacer(Modifier.height(10.dp))
                    gf.forEach { m ->
                        BracketMatchBox(m, career.teamTag, rosterDb, highlightFinal = true)
                    }
                    Spacer(Modifier.height(14.dp))
                    Surface(
                        color = GraphiteElevated,
                        shape = RoundedCornerShape(10.dp),
                        border = BorderStroke(1.dp, BroadcastGold.copy(alpha = 0.6f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Icon(Icons.Filled.EmojiEvents, contentDescription = "Трофей", tint = BroadcastGold, modifier = Modifier.size(34.dp))
                            Column {
                                Text("ЧЕМПИОНСКИЙ КУБОК", style = MaterialTheme.typography.labelSmall, color = BroadcastGold, fontWeight = FontWeight.Bold)
                                Text(
                                    text = "+$${tier.prizePoolPerWin} и +${eventType.popularityBonus} к популярности",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = TextSecondary
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun BracketMatchBox(
    match: TournamentMatchEntity,
    myTeamTag: String,
    rosterDb: RosterDatabaseSnapshot,
    highlightFinal: Boolean = false
) {
    val involvesPlayer = match.isPlayerMatch || match.teamATag == myTeamTag || match.teamBTag == myTeamTag
    val metaA = rosterDb.teams.find { it.tag == match.teamATag }
    val metaB = rosterDb.teams.find { it.tag == match.teamBTag }

    Surface(
        color = GraphiteElevated,
        shape = RoundedCornerShape(8.dp),
        border = BorderStroke(
            width = if (involvesPlayer || highlightFinal) 1.4.dp else 1.dp,
            color = when {
                involvesPlayer -> BroadcastGold
                highlightFinal -> BroadcastGold.copy(alpha = 0.6f)
                else -> BroadcastBorder
            }
        ),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            BracketTeamRow(
                tag = match.teamATag,
                name = match.teamAName,
                score = match.scoreA,
                isMyTeam = match.teamATag == myTeamTag,
                primaryHex = metaA?.primaryColorHex ?: "#F5B700"
            )
            Box(modifier = Modifier.fillMaxWidth().height(1.dp).background(BroadcastBorder.copy(alpha = 0.6f)))
            BracketTeamRow(
                tag = match.teamBTag,
                name = match.teamBName,
                score = match.scoreB,
                isMyTeam = match.teamBTag == myTeamTag,
                primaryHex = metaB?.primaryColorHex ?: "#38BDF8"
            )
        }
    }
}

@Composable
private fun BracketTeamRow(
    tag: String,
    name: String,
    score: Int?,
    isMyTeam: Boolean,
    primaryHex: String
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            modifier = Modifier.weight(1f)
        ) {
            OrgCrestBadge(tag = tag, primaryHex = primaryHex, secondaryHex = "#181D27", size = 22.dp)
            Text(
                text = name,
                style = MaterialTheme.typography.bodySmall,
                fontWeight = if (isMyTeam) FontWeight.Bold else FontWeight.Normal,
                color = if (isMyTeam) BroadcastGold else TextPrimary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
        Text(
            text = score?.toString() ?: "—",
            fontFamily = MonoFontFamily,
            style = MaterialTheme.typography.labelMedium,
            fontWeight = FontWeight.Bold,
            color = if (score != null && score >= 13) BroadcastGreen else TextSecondary
        )
    }
}

@Composable
private fun WorldRankingsTab(
    career: CareerEntity,
    sortedTeams: List<LeagueTeamEntity>,
    rosterDb: RosterDatabaseSnapshot
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(6.dp),
        contentPadding = PaddingValues(bottom = 10.dp)
    ) {
        itemsIndexed(sortedTeams, key = { _, t -> t.teamId }) { idx, team ->
            val isMyTeam = team.teamId == career.teamId
            val meta = rosterDb.teams.find { it.teamId == team.teamId }
            TacticalCard(
                accentColor = if (isMyTeam) BroadcastGold else null,
                containerColor = if (isMyTeam) GraphiteElevated else GraphiteCard
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Text(
                            text = "#${idx + 1}",
                            fontFamily = DisplayFontFamily,
                            fontSize = 18.sp,
                            color = if (idx < 3 || isMyTeam) BroadcastGold else TextSecondary,
                            modifier = Modifier.width(36.dp)
                        )
                        OrgCrestBadge(
                            tag = team.tag,
                            primaryHex = meta?.primaryColorHex ?: "#F5B700",
                            secondaryHex = meta?.secondaryColorHex ?: "#181D27",
                            size = 34.dp
                        )
                        Column {
                            Text(
                                text = team.name,
                                style = MaterialTheme.typography.titleSmall,
                                color = if (isMyTeam) BroadcastGold else TextPrimary
                            )
                            Text(
                                text = "Сила ${team.power} • W/L ${team.wins}-${team.losses}",
                                style = MaterialTheme.typography.labelSmall,
                                color = TextSecondary
                            )
                        }
                    }
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        TierBadge(tierLevel = team.tierLevel)
                        Text(
                            text = "${team.points} pts",
                            fontFamily = MonoFontFamily,
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = BroadcastGold
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun HistoryAndSceneMovesTab(
    matchHistory: List<MatchHistoryEntity>,
    socialPosts: List<SocialPostEntity>
) {
    val sceneMoves = socialPosts.filter { it.badge in listOf("МЕЖСЕЗОНЬЕ", "ТРАНСФЕР", "ТРОФЕЙ", "СОСТАВ", "ИНТЕРЕС") }

    Row(
        modifier = Modifier.fillMaxSize(),
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        LazyColumn(
            modifier = Modifier.weight(0.55f).fillMaxHeight(),
            verticalArrangement = Arrangement.spacedBy(8.dp),
            contentPadding = PaddingValues(bottom = 10.dp)
        ) {
            item { SectionHeader("История матчей", trailing = "${matchHistory.size} матчей") }
            if (matchHistory.isEmpty()) {
                item {
                    TacticalCard {
                        Text("Сыгранных матчей пока нет", style = MaterialTheme.typography.titleSmall, color = TextPrimary)
                    }
                }
            } else {
                items(matchHistory, key = { it.id }) { m ->
                    val c = if (m.isWin) BroadcastGreen else BroadcastCrimson
                    TacticalCard(accentColor = c) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text("vs ${m.opponentName} • ${m.mapName}", style = MaterialTheme.typography.titleSmall, color = TextPrimary)
                                Text("${m.tournamentName} (С${m.season} Н${m.week})", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                            }
                            Column(horizontalAlignment = Alignment.End) {
                                Text("${m.playerScore}:${m.opponentScore}", fontFamily = DisplayFontFamily, fontSize = 18.sp, color = c)
                                Text("K-D ${m.kills}-${m.deaths} • Rating ${"%.2f".format(m.rating)}", fontFamily = MonoFontFamily, style = MaterialTheme.typography.labelSmall, color = BroadcastGold)
                            }
                        }
                    }
                }
            }
        }

        LazyColumn(
            modifier = Modifier.weight(0.45f).fillMaxHeight(),
            verticalArrangement = Arrangement.spacedBy(8.dp),
            contentPadding = PaddingValues(bottom = 10.dp)
        ) {
            item { SectionHeader("Перестановки составов и хроника") }
            if (sceneMoves.isEmpty()) {
                item {
                    TacticalCard {
                        Text("Крупные переходы и новости межсезонья появятся здесь по ходу карьеры.", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                    }
                }
            } else {
                items(sceneMoves, key = { it.id }) { p ->
                    TacticalCard {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            PillTag(p.badge, BroadcastGold)
                            Text(p.weekLabel, style = MaterialTheme.typography.labelSmall, color = TextMuted)
                        }
                        Spacer(Modifier.height(4.dp))
                        Text(p.content, style = MaterialTheme.typography.bodySmall, color = TextPrimary)
                    }
                }
            }
        }
    }
}
