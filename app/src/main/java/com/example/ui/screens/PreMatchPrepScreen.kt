package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Block
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.Map
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.local.CareerEntity
import com.example.data.local.LeagueTeamEntity
import com.example.data.local.TeammateEntity
import com.example.data.model.GameCatalog
import com.example.data.model.GraphicsQuality
import com.example.data.model.MatchFormat
import com.example.data.model.PlayerRole
import com.example.data.model.TacticalGameplan
import com.example.data.model.TournamentEventType
import com.example.data.roster.ProTeamRecord
import com.example.data.roster.RosterDatabaseSnapshot
import com.example.ui.components.BroadcastGoldButton
import com.example.ui.components.BroadcastSubTabBar
import com.example.ui.components.FormBarsIndicator
import com.example.ui.components.HudMetricTile
import com.example.ui.components.OrgCrestBadge
import com.example.ui.components.PillTag
import com.example.ui.components.SectionHeader
import com.example.ui.components.TacticalCard
import com.example.ui.components.energyColor
import com.example.ui.components.tiltColor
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
import com.example.ui.theme.MonoFontFamily
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import kotlin.math.abs

enum class MapVetoStatus { AVAILABLE, BANNED_BY_US, BANNED_BY_OPP, DECIDER }

/**
 * SECTION 5 & 6 — TACTICAL PREPARATION + INTERACTIVE 7-MAP VETO
 * Styled after Reference Image 2 (Middle-Left) & Reference Image 1 (Bottom-Left Map Veto).
 * Sub-tabs: Анализ соперника | Выбор карты (Map Veto) | Стратегия | Подготовка
 */
@Composable
fun PreMatchPrepScreen(
    career: CareerEntity,
    teammates: List<TeammateEntity>,
    opponent: LeagueTeamEntity,
    rosterDb: RosterDatabaseSnapshot,
    graphicsQuality: GraphicsQuality,
    onBack: () -> Unit,
    onCompleteMapVeto: (String) -> Unit,
    onCompletePrepStep: (Int, String) -> Unit,
    onStart3DMatch: (MatchFormat, TacticalGameplan, String) -> Unit
) {
    BackHandler { onBack() }

    var selectedSubTab by rememberSaveable { mutableIntStateOf(0) }
    var selectedFormat by rememberSaveable { mutableStateOf(MatchFormat.BO1) }
    var selectedGameplan by rememberSaveable { mutableStateOf(TacticalGameplan.DEFAULT_CONTROL) }

    val myTeamMeta = rosterDb.teams.find { it.teamId == career.teamId }
    val oppTeamMeta = rosterDb.teams.find { it.teamId == opponent.teamId }
    val eventType = TournamentEventType.entries.find { it.name == career.currentEventType } ?: TournamentEventType.REGIONAL
    val myMapMastery = career.mapMasteryMap()

    // Deterministic opponent map winrates derived from opponent ID + power
    val oppMapWinrates = remember(opponent.teamId, opponent.power) {
        GameCatalog.maps.associate { m ->
            val hash = abs((opponent.teamId + m.id).hashCode()) % 28
            val pct = (opponent.power - 16 + hash).coerceIn(46, 86)
            m.id to pct
        }
    }

    // Interactive 7-Map Veto state
    val vetoMapState = remember(career.week, opponent.teamId) {
        mutableStateMapOf<String, MapVetoStatus>().apply {
            GameCatalog.maps.forEach { put(it.id, MapVetoStatus.AVAILABLE) }
            if (career.vetoCompletedWeek == career.week && career.selectedMapVetoId.isNotBlank()) {
                GameCatalog.maps.forEach { m ->
                    put(m.id, if (m.id == career.selectedMapVetoId) MapVetoStatus.DECIDER else MapVetoStatus.BANNED_BY_OPP)
                }
            }
        }
    }

    val decidedMapId = vetoMapState.entries.firstOrNull { it.value == MapVetoStatus.DECIDER }?.key
        ?: career.activeMatchMapId
    val decidedMapSpec = GameCatalog.mapById(decidedMapId)
    val isVetoDone = vetoMapState.values.any { it == MapVetoStatus.DECIDER }

    fun banMapByUser(mapId: String) {
        if (vetoMapState[mapId] != MapVetoStatus.AVAILABLE || isVetoDone) return
        vetoMapState[mapId] = MapVetoStatus.BANNED_BY_US

        val remainingAfterUser = GameCatalog.maps.map { it.id }.filter { vetoMapState[it] == MapVetoStatus.AVAILABLE }
        if (remainingAfterUser.size == 1) {
            val decider = remainingAfterUser.first()
            vetoMapState[decider] = MapVetoStatus.DECIDER
            onCompleteMapVeto(decider)
            return
        }

        // AI Opponent smartly bans the map where the user has highest mastery advantage
        val aiBan = remainingAfterUser.maxByOrNull { id ->
            (myMapMastery[id] ?: 55) - (oppMapWinrates[id] ?: 60)
        } ?: remainingAfterUser.first()
        vetoMapState[aiBan] = MapVetoStatus.BANNED_BY_OPP

        val remainingAfterAi = GameCatalog.maps.map { it.id }.filter { vetoMapState[it] == MapVetoStatus.AVAILABLE }
        if (remainingAfterAi.size == 1) {
            val decider = remainingAfterAi.first()
            vetoMapState[decider] = MapVetoStatus.DECIDER
            onCompleteMapVeto(decider)
        }
    }

    fun autoFinishVeto() {
        while (vetoMapState.values.none { it == MapVetoStatus.DECIDER }) {
            val avail = GameCatalog.maps.map { it.id }.filter { vetoMapState[it] == MapVetoStatus.AVAILABLE }
            if (avail.size <= 1) {
                avail.firstOrNull()?.let {
                    vetoMapState[it] = MapVetoStatus.DECIDER
                    onCompleteMapVeto(it)
                }
                break
            }
            // User auto-bans opponent's highest winrate map
            val bestBan = avail.maxByOrNull { oppMapWinrates[it] ?: 60 } ?: avail.first()
            banMapByUser(bestBan)
        }
    }

    val prepCount = Integer.bitCount(career.prepCompletedMask)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(GraphiteBg)
            .safeDrawingPadding()
            .padding(horizontal = 16.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        // TOP HEADER BAR WITH BACK + TITLE + 4 TACTICAL SUB-TABS
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                IconButton(
                    onClick = onBack,
                    modifier = Modifier.testTag("prematch_back_button")
                ) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Назад", tint = TextPrimary)
                }
                Column {
                    Text(
                        text = "ТАКТИЧЕСКАЯ ПОДГОТОВКА",
                        fontFamily = DisplayFontFamily,
                        fontSize = 20.sp,
                        color = TextPrimary
                    )
                    Text(
                        text = "${career.currentTournamentName} • ${career.currentTournamentStage} • ${eventType.badge}",
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondary
                    )
                }
            }

            BroadcastSubTabBar(
                tabs = listOf("Анализ соперника", "Выбор карты", "Стратегия", "Тренировка"),
                selectedIndex = selectedSubTab,
                onSelect = { selectedSubTab = it },
                modifier = Modifier.weight(1f).padding(start = 18.dp)
            )

            BroadcastGoldButton(
                text = "Начать матч",
                onClick = { onStart3DMatch(selectedFormat, selectedGameplan, decidedMapId) },
                modifier = Modifier.testTag("start_3d_match_button")
            )
        }

        // MAIN CONTENT AREA PER SUB-TAB
        Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
            when (selectedSubTab) {
                0 -> OpponentAnalysisTab(
                    career = career,
                    teammates = teammates,
                    opponent = opponent,
                    oppTeamMeta = oppTeamMeta,
                    oppMapWinrates = oppMapWinrates,
                    decidedMapName = decidedMapSpec.name,
                    isVetoDone = isVetoDone,
                    selectedGameplan = selectedGameplan,
                    prepCount = prepCount,
                    onGoToVeto = { selectedSubTab = 1 }
                )

                1 -> MapVetoBroadcastTab(
                    career = career,
                    opponent = opponent,
                    myTeamMeta = myTeamMeta,
                    oppTeamMeta = oppTeamMeta,
                    myMapMastery = myMapMastery,
                    oppMapWinrates = oppMapWinrates,
                    vetoState = vetoMapState,
                    isVetoDone = isVetoDone,
                    onBanMap = ::banMapByUser,
                    onAutoVeto = ::autoFinishVeto
                )

                2 -> StrategySelectionTab(
                    selectedFormat = selectedFormat,
                    selectedGameplan = selectedGameplan,
                    decidedMap = decidedMapSpec,
                    graphicsQuality = graphicsQuality,
                    onSelectFormat = { selectedFormat = it },
                    onSelectGameplan = { selectedGameplan = it }
                )

                else -> PreMatchDrillsTab(
                    career = career,
                    decidedMapName = decidedMapSpec.name,
                    opponentName = opponent.name,
                    onCompletePrepStep = onCompletePrepStep
                )
            }
        }
    }
}

@Composable
private fun OpponentAnalysisTab(
    career: CareerEntity,
    teammates: List<TeammateEntity>,
    opponent: LeagueTeamEntity,
    oppTeamMeta: ProTeamRecord?,
    oppMapWinrates: Map<String, Int>,
    decidedMapName: String,
    isVetoDone: Boolean,
    selectedGameplan: TacticalGameplan,
    prepCount: Int,
    onGoToVeto: () -> Unit
) {
    val top3Maps = GameCatalog.maps.sortedByDescending { oppMapWinrates[it.id] ?: 55 }.take(3)
    val recentFormDots = remember(opponent.teamId, opponent.wins, opponent.losses) {
        listOf(true, true, opponent.wins >= opponent.losses, true, opponent.power >= 78)
    }

    Row(
        modifier = Modifier.fillMaxSize(),
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // LEFT (32%): Opponent Profile + Last 5 Matches + Enemy Roster
        LazyColumn(
            modifier = Modifier.weight(0.34f).fillMaxHeight(),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            item {
                TacticalCard(accentColor = BroadcastCrimson) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        OrgCrestBadge(
                            tag = opponent.tag,
                            primaryHex = oppTeamMeta?.primaryColorHex ?: "#EF4444",
                            secondaryHex = oppTeamMeta?.secondaryColorHex ?: "#181D27",
                            size = 52.dp
                        )
                        Column {
                            Text(opponent.name, style = MaterialTheme.typography.titleLarge, color = TextPrimary)
                            Text("Рейтинг силы: ${opponent.power}.0", style = MaterialTheme.typography.bodySmall, color = BroadcastGold)
                            Spacer(Modifier.height(4.dp))
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Text("Форма:", style = MaterialTheme.typography.labelSmall, color = TextSecondary)
                                FormBarsIndicator(formPercent = (opponent.power + 4).coerceAtMost(96))
                            }
                        }
                    }
                    Spacer(Modifier.height(10.dp))
                    Text("Последние 5 матчей", style = MaterialTheme.typography.labelSmall, color = TextSecondary)
                    Spacer(Modifier.height(4.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        recentFormDots.forEach { win ->
                            Box(
                                modifier = Modifier
                                    .size(24.dp)
                                    .clip(CircleShape)
                                    .background(if (win) BroadcastGreen else BroadcastCrimson),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = if (win) "W" else "L",
                                    fontFamily = MonoFontFamily,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = GraphiteBg
                                )
                            }
                        }
                    }
                }
            }

            item {
                TacticalCard {
                    SectionHeader("Состав соперника (5)")
                    Spacer(Modifier.height(6.dp))
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        val enemyPlayers = oppTeamMeta?.players.orEmpty()
                        if (enemyPlayers.isNotEmpty()) {
                            enemyPlayers.forEach { p ->
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text("${p.nickname} (${p.role.shortTag})", style = MaterialTheme.typography.bodyMedium, color = TextPrimary)
                                    Text("OVR ${p.overall}", fontFamily = MonoFontFamily, style = MaterialTheme.typography.labelMedium, color = BroadcastCrimson)
                                }
                            }
                        } else {
                            repeat(5) { idx ->
                                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                    Text("${opponent.tag}_Player${idx + 1}", style = MaterialTheme.typography.bodyMedium, color = TextPrimary)
                                    Text("OVR ${opponent.power}", fontFamily = MonoFontFamily, style = MaterialTheme.typography.labelMedium, color = BroadcastCrimson)
                                }
                            }
                        }
                    }
                }
            }
        }

        // CENTER (35%): Opponent Preferred Maps + Current Map Veto Status
        Column(
            modifier = Modifier.weight(0.35f).fillMaxHeight(),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            TacticalCard(modifier = Modifier.fillMaxWidth()) {
                SectionHeader("Предпочтительные карты соперника")
                Spacer(Modifier.height(10.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    top3Maps.forEach { m ->
                        val wr = oppMapWinrates[m.id] ?: 62
                        Surface(
                            color = GraphiteElevated,
                            shape = RoundedCornerShape(10.dp),
                            border = BorderStroke(1.dp, BroadcastBorder),
                            modifier = Modifier.weight(1f)
                        ) {
                            Column(
                                modifier = Modifier.padding(10.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(54.dp)
                                        .clip(RoundedCornerShape(6.dp))
                                        .background(
                                            Brush.verticalGradient(
                                                listOf(BroadcastGold.copy(alpha = 0.25f), GraphiteBg)
                                            )
                                        ),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(Icons.Filled.Map, contentDescription = null, tint = BroadcastGold, modifier = Modifier.size(26.dp))
                                }
                                Text(m.name, style = MaterialTheme.typography.labelMedium, color = TextPrimary, fontWeight = FontWeight.Bold, maxLines = 1)
                                Text("$wr%", fontFamily = DisplayFontFamily, fontSize = 18.sp, color = BroadcastGold)
                            }
                        }
                    }
                }
            }

            TacticalCard(accentColor = if (isVetoDone) BroadcastGreen else BroadcastGold, modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = if (isVetoDone) "Карта выбрана через Map Veto" else "Map Veto ещё не проведён",
                            style = MaterialTheme.typography.titleSmall,
                            color = if (isVetoDone) BroadcastGreen else BroadcastGold
                        )
                        Text(
                            text = "Текущая карта: $decidedMapName (3D-арена Bastion)",
                            style = MaterialTheme.typography.bodySmall,
                            color = TextSecondary
                        )
                    }
                    OutlinedButton(
                        onClick = onGoToVeto,
                        border = BorderStroke(1.dp, BroadcastGold),
                        modifier = Modifier.height(40.dp)
                    ) {
                        Text(if (isVetoDone) "Посмотреть" else "Открыть Veto", color = BroadcastGold)
                    }
                }
            }

            // Condition Summary
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                HudMetricTile("ЭНЕРГИЯ", "${career.energy}%", energyColor(career.energy), Modifier.weight(1f))
                HudMetricTile("ФОРМА", "${career.form}%", BroadcastGreen, Modifier.weight(1f))
                HudMetricTile("ТИЛЬТ", "${career.tilt}%", tiltColor(career.tilt), Modifier.weight(1f))
                HudMetricTile("ХИМИЯ", "${career.teamChemistry}%", BroadcastCtBlue, Modifier.weight(1f))
            }
        }

        // RIGHT (31%): Our Tactical Plan Checklist + Team Roster Ready
        TacticalCard(
            accentColor = BroadcastGold,
            modifier = Modifier.weight(0.31f).fillMaxHeight()
        ) {
            SectionHeader("Наш план на игру", trailing = "$prepCount/4 этапов")
            Spacer(Modifier.height(10.dp))
            val planItems = listOf(
                "Тактика: ${selectedGameplan.title}",
                "Карта: $decidedMapName (${if (isVetoDone) "Вето +3%" else "По умолчанию"})",
                "Контроль ключевых зон (Плэнт A / Мид)",
                "Учёт экономики и тактических пауз (3 тайм-аута)",
                "Бонус разбора демок: +${career.demoPrepBonus}% к раундам"
            )
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                planItems.forEach { bullet ->
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(Icons.Filled.CheckCircle, contentDescription = null, tint = BroadcastGreen, modifier = Modifier.size(18.dp))
                        Text(bullet, style = MaterialTheme.typography.bodySmall, color = TextPrimary)
                    }
                }
            }
            Spacer(Modifier.height(12.dp))
            SectionHeader("Наш состав (5)")
            Spacer(Modifier.height(6.dp))
            val mates = teammates.filter { !it.isCoach }.take(4)
            Text(
                text = (listOf(career.nickname) + mates.map { it.nickname }).joinToString(" • "),
                style = MaterialTheme.typography.bodySmall,
                color = BroadcastGold,
                fontWeight = FontWeight.SemiBold
            )
        }
    }
}

/**
 * Interactive 7-Map Vertical Broadcast Veto Strip (Matches Reference Image 1 Bottom-Left!)
 */
@Composable
private fun MapVetoBroadcastTab(
    career: CareerEntity,
    opponent: LeagueTeamEntity,
    myTeamMeta: ProTeamRecord?,
    oppTeamMeta: ProTeamRecord?,
    myMapMastery: Map<String, Int>,
    oppMapWinrates: Map<String, Int>,
    vetoState: Map<String, MapVetoStatus>,
    isVetoDone: Boolean,
    onBanMap: (String) -> Unit,
    onAutoVeto: () -> Unit
) {
    Column(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        // Broadcast Veto Matchup Header Bar
        Surface(
            shape = RoundedCornerShape(10.dp),
            color = GraphiteCard,
            border = BorderStroke(1.dp, BroadcastBorder),
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OrgCrestBadge(career.teamTag, myTeamMeta?.primaryColorHex ?: "#F5B700", "#181D27", 34.dp)
                    Text(career.teamName.uppercase(), fontFamily = DisplayFontFamily, fontSize = 16.sp, color = BroadcastGold)
                }
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("MAP VETO", fontFamily = DisplayFontFamily, fontSize = 20.sp, color = TextPrimary)
                    Text(
                        text = if (isVetoDone) "ФИНАЛЬНАЯ КАРТА ОПРЕДЕЛЕНА" else "ВАШ ХОД — НАЖМИТЕ НА КАРТУ ДЛЯ БАНА",
                        style = MaterialTheme.typography.labelSmall,
                        color = if (isVetoDone) BroadcastGreen else BroadcastGold
                    )
                }
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    if (!isVetoDone) {
                        OutlinedButton(
                            onClick = onAutoVeto,
                            border = BorderStroke(1.dp, BroadcastGold),
                            modifier = Modifier.height(36.dp).testTag("map_veto_auto_button")
                        ) {
                            Text("Авто-вето", style = MaterialTheme.typography.labelSmall, color = BroadcastGold)
                        }
                    }
                    Text(opponent.name.uppercase(), fontFamily = DisplayFontFamily, fontSize = 16.sp, color = TextPrimary)
                    OrgCrestBadge(opponent.tag, oppTeamMeta?.primaryColorHex ?: "#EF4444", "#181D27", 34.dp)
                }
            }
        }

        // 7 Tall Vertical Map Veto Columns
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            GameCatalog.maps.forEach { map ->
                val status = vetoState[map.id] ?: MapVetoStatus.AVAILABLE
                val myPct = myMapMastery[map.id] ?: 55
                val oppPct = oppMapWinrates[map.id] ?: 60

                val borderColor = when (status) {
                    MapVetoStatus.DECIDER -> BroadcastGreen
                    MapVetoStatus.BANNED_BY_US -> BroadcastCrimson.copy(alpha = 0.55f)
                    MapVetoStatus.BANNED_BY_OPP -> BroadcastBorder
                    MapVetoStatus.AVAILABLE -> BroadcastGold.copy(alpha = 0.65f)
                }

                Surface(
                    onClick = { onBanMap(map.id) },
                    enabled = status == MapVetoStatus.AVAILABLE && !isVetoDone,
                    shape = RoundedCornerShape(10.dp),
                    color = GraphiteCard,
                    border = BorderStroke(if (status == MapVetoStatus.DECIDER) 2.dp else 1.dp, borderColor),
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        .testTag("veto_map_${map.id}")
                ) {
                    Box(modifier = Modifier.fillMaxSize()) {
                        // Subtle map backdrop
                        Image(
                            painter = painterResource(id = R.drawable.img_arena_hero_1797083562870),
                            contentDescription = map.name,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .fillMaxSize()
                                .alpha(if (status == MapVetoStatus.DECIDER) 0.42f else if (status == MapVetoStatus.AVAILABLE) 0.24f else 0.08f)
                        )
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(
                                    Brush.verticalGradient(
                                        listOf(GraphiteBg.copy(alpha = 0.88f), Color.Transparent, GraphiteBg.copy(alpha = 0.94f))
                                    )
                                )
                        )

                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(horizontal = 6.dp, vertical = 10.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = map.name.uppercase(),
                                fontFamily = DisplayFontFamily,
                                fontSize = 13.sp,
                                color = if (status == MapVetoStatus.DECIDER) BroadcastGreen else if (status == MapVetoStatus.AVAILABLE) TextPrimary else TextMuted,
                                maxLines = 1
                            )

                            // Center status emblem
                            Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                when (status) {
                                    MapVetoStatus.DECIDER -> {
                                        Icon(Icons.Filled.CheckCircle, contentDescription = "Выбрана", tint = BroadcastGreen, modifier = Modifier.size(34.dp))
                                        PillTag("DECIDER", BroadcastGreen)
                                    }
                                    MapVetoStatus.BANNED_BY_US -> {
                                        Icon(Icons.Filled.Block, contentDescription = "Бан", tint = BroadcastCrimson, modifier = Modifier.size(28.dp))
                                        PillTag("BAN ${career.teamTag}", BroadcastCrimson)
                                    }
                                    MapVetoStatus.BANNED_BY_OPP -> {
                                        Icon(Icons.Filled.Block, contentDescription = "Бан", tint = TextMuted, modifier = Modifier.size(28.dp))
                                        PillTag("BAN ${opponent.tag}", TextMuted)
                                    }
                                    MapVetoStatus.AVAILABLE -> {
                                        Text("МЫ $myPct%", fontFamily = MonoFontFamily, style = MaterialTheme.typography.labelSmall, color = BroadcastGreen)
                                        Text("ВРАГ $oppPct%", fontFamily = MonoFontFamily, style = MaterialTheme.typography.labelSmall, color = BroadcastCrimson)
                                    }
                                }
                            }

                            // Bottom Banner Strip
                            Surface(
                                color = when (status) {
                                    MapVetoStatus.DECIDER -> BroadcastGreen
                                    MapVetoStatus.BANNED_BY_US, MapVetoStatus.BANNED_BY_OPP -> GraphiteHigh
                                    MapVetoStatus.AVAILABLE -> BroadcastGold
                                },
                                shape = RoundedCornerShape(4.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(
                                    text = when (status) {
                                        MapVetoStatus.DECIDER -> "ИГРАЕМ"
                                        MapVetoStatus.BANNED_BY_US, MapVetoStatus.BANNED_BY_OPP -> "BAN"
                                        MapVetoStatus.AVAILABLE -> "ЗАБАНИТЬ"
                                    },
                                    fontFamily = DisplayFontFamily,
                                    fontSize = 12.sp,
                                    color = if (status == MapVetoStatus.AVAILABLE || status == MapVetoStatus.DECIDER) GraphiteBg else TextMuted,
                                    modifier = Modifier.padding(vertical = 5.dp),
                                    textAlign = androidx.compose.ui.text.style.TextAlign.Center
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
private fun StrategySelectionTab(
    selectedFormat: MatchFormat,
    selectedGameplan: TacticalGameplan,
    decidedMap: com.example.data.model.TacticalMapSpec,
    graphicsQuality: GraphicsQuality,
    onSelectFormat: (MatchFormat) -> Unit,
    onSelectGameplan: (TacticalGameplan) -> Unit
) {
    Row(
        modifier = Modifier.fillMaxSize(),
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        TacticalCard(accentColor = BroadcastGold, modifier = Modifier.weight(0.55f).fillMaxHeight()) {
            SectionHeader("Индивидуальная и командная стратегия")
            Spacer(Modifier.height(8.dp))
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                TacticalGameplan.entries.forEach { plan ->
                    val active = plan == selectedGameplan
                    TacticalCard(
                        accentColor = if (active) BroadcastGold else null,
                        containerColor = if (active) GraphiteElevated else GraphiteCard,
                        onClick = { onSelectGameplan(plan) },
                        modifier = Modifier.testTag("gameplan_${plan.name.lowercase()}")
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(plan.title, style = MaterialTheme.typography.titleSmall, color = if (active) BroadcastGold else TextPrimary)
                            if (active) PillTag("АКТИВНО", BroadcastGold)
                        }
                        Text(plan.subtitle, style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                    }
                }
            }
        }

        TacticalCard(modifier = Modifier.weight(0.45f).fillMaxHeight()) {
            SectionHeader("Параметры матча и 3D-арены")
            Spacer(Modifier.height(10.dp))
            Text("Формат серии", style = MaterialTheme.typography.titleSmall, color = TextPrimary)
            Spacer(Modifier.height(6.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                MatchFormat.entries.forEach { fmt ->
                    FilterChip(
                        selected = selectedFormat == fmt,
                        onClick = { onSelectFormat(fmt) },
                        label = { Text("${fmt.title} — ${fmt.subtitle}") },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = BroadcastGold,
                            selectedLabelColor = GraphiteBg
                        ),
                        modifier = Modifier.weight(1f)
                    )
                }
            }
            Spacer(Modifier.height(12.dp))
            Text("Выбранная карта: ${decidedMap.name}", style = MaterialTheme.typography.titleSmall, color = BroadcastGold)
            Text(decidedMap.themeHint, style = MaterialTheme.typography.bodySmall, color = TextSecondary)
            Spacer(Modifier.height(10.dp))
            Text(
                text = "3D-движок: OpenGL ES 3.0 (Качество: ${graphicsQuality.title}) • Экономика раундов, 3 тактические паузы, переключение скорости и мини-радар.",
                style = MaterialTheme.typography.bodySmall,
                color = BroadcastCtBlue
            )
        }
    }
}

@Composable
private fun PreMatchDrillsTab(
    career: CareerEntity,
    decidedMapName: String,
    opponentName: String,
    onCompletePrepStep: (Int, String) -> Unit
) {
    val steps = listOf(
        Triple(1, "Разбор соперника ($opponentName)", "Изучение демок и паттернов выходов (+3% к победе в раундах)"),
        Triple(2, "Командное собрание с тренером", "Синхронизация ролей и коллов (+4 Химия и +4 Мотивация)"),
        Triple(4, "Отработка карты $decidedMapName", "Смоки, флешки и ретейки на выбранной карте (+3 к владению картой)"),
        Triple(8, "Индивидуальная разминка Aim/DM", "Разогрев перед выходом на арену (+4 Форма, -5 Тильт)")
    )

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(10.dp),
        contentPadding = PaddingValues(bottom = 10.dp)
    ) {
        item {
            SectionHeader("Предматчевая подготовка", trailing = "Влияет на 3D-симуляцию")
        }
        items(steps) { (bit, title, desc) ->
            val done = (career.prepCompletedMask and bit) != 0
            TacticalCard(accentColor = if (done) BroadcastGreen else BroadcastGold) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(title, style = MaterialTheme.typography.titleSmall, color = TextPrimary)
                        Text(desc, style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                    }
                    Spacer(Modifier.width(12.dp))
                    Button(
                        onClick = { onCompletePrepStep(bit, title) },
                        enabled = !done,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (done) BroadcastGreen else BroadcastGold,
                            contentColor = GraphiteBg
                        ),
                        modifier = Modifier
                            .height(42.dp)
                            .testTag("prep_step_$bit")
                    ) {
                        Text(if (done) "Выполнено" else "Выполнить", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}
