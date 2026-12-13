package com.example.ui.screens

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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Groups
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
import androidx.compose.runtime.mutableIntStateOf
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
import com.example.data.local.TeammateEntity
import com.example.data.model.FacilityActivity
import com.example.data.model.GameCatalog
import com.example.data.model.PersonalityTrait
import com.example.data.model.PlayerRole
import com.example.data.model.TeamStatus
import com.example.data.roster.RosterDatabaseSnapshot
import com.example.ui.components.BroadcastSubTabBar
import com.example.ui.components.ChemistryDonutGauge
import com.example.ui.components.FormBarsIndicator
import com.example.ui.components.HudMetricTile
import com.example.ui.components.OrgCrestBadge
import com.example.ui.components.PillTag
import com.example.ui.components.ProAvatarBadge
import com.example.ui.components.SectionHeader
import com.example.ui.components.StaffPortraitAvatar
import com.example.ui.components.StatProgressRow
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
import com.example.ui.theme.GraphiteSurface
import com.example.ui.theme.MonoFontFamily
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.viewmodel.LockerRoomAction
import kotlin.math.roundToInt

/**
 * SECTION 3 — TEAM LIFE, ROSTER, STAFF, RELATIONSHIPS & TRAINING BASE
 * Sub-tabs: Состав | База команды | Отношения | Статистика команды
 */
@Composable
fun TeamClubScreen(
    career: CareerEntity,
    teammates: List<TeammateEntity>,
    rosterDb: RosterDatabaseSnapshot,
    onInteractTeammate: (TeammateEntity, LockerRoomAction) -> Unit,
    onPerformFacilityActivity: (FacilityActivity) -> Unit
) {
    var selectedSubTab by rememberSaveable { mutableIntStateOf(0) }
    val myTeamMeta = rosterDb.teams.find { it.teamId == career.teamId }
    val coach = teammates.firstOrNull { it.isCoach }
    val activeMates = teammates.filter { !it.isCoach }.take(4)
    val teamAvgOvr = ((career.overallSkill + activeMates.sumOf { it.rating }) / (1 + activeMates.size).toFloat())
    val avgSynergy = if (activeMates.isEmpty()) career.teamChemistry else activeMates.map { it.synergy }.average().roundToInt()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(GraphiteBg)
            .padding(horizontal = 16.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        // Sub-Tab Header matching Reference Image 2 Top-Right
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = "КОМАНДА",
                fontFamily = DisplayFontFamily,
                fontSize = 22.sp,
                color = TextPrimary
            )
            BroadcastSubTabBar(
                tabs = listOf("Состав", "База команды", "Отношения", "Статистика"),
                selectedIndex = selectedSubTab,
                onSelect = { selectedSubTab = it },
                modifier = Modifier.weight(1f).padding(start = 24.dp)
            )
        }

        when (selectedSubTab) {
            0 -> TeamLineupTab(
                career = career,
                myTeamMeta = myTeamMeta,
                coach = coach,
                activeMates = activeMates,
                teamAvgOvr = teamAvgOvr,
                avgSynergy = avgSynergy
            )
            1 -> TrainingBaseFacilityTab(
                career = career,
                onPerformFacilityActivity = onPerformFacilityActivity
            )
            2 -> TeamRelationshipsTab(
                career = career,
                teammates = teammates,
                onInteractTeammate = onInteractTeammate
            )
            else -> TeamAnalyticsTab(
                career = career,
                activeMates = activeMates,
                teamAvgOvr = teamAvgOvr,
                avgSynergy = avgSynergy
            )
        }
    }
}

@Composable
private fun TeamLineupTab(
    career: CareerEntity,
    myTeamMeta: com.example.data.roster.ProTeamRecord?,
    coach: TeammateEntity?,
    activeMates: List<TeammateEntity>,
    teamAvgOvr: Float,
    avgSynergy: Int
) {
    val userRole = PlayerRole.entries.find { it.name == career.roleName } ?: PlayerRole.RIFLER
    val status = TeamStatus.entries.find { it.name == career.teamStatusName } ?: TeamStatus.STARTER

    // Derived club Analyst & Manager names (consistent per club)
    val analystName = when (career.teamTierLevel) {
        4 -> "Андрей «StratLab»"
        3 -> "Лукас «DataMind»"
        else -> "Денис «DemoRead»"
    }
    val managerName = when (career.teamTierLevel) {
        4 -> "Александр Громов"
        3 -> "Виктор Шмидт"
        else -> "Артём Соколов"
    }
    val reserveNick = when (career.teamTierLevel) {
        4 -> "k1ng_sub"
        3 -> "nx_reserve"
        else -> "young_sixth"
    }

    Column(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // TOP CLUB + STAFF HEADER BAR (Matches Reference Image 2!)
        Surface(
            shape = RoundedCornerShape(12.dp),
            color = GraphiteCard,
            border = BorderStroke(1.dp, BroadcastBorder),
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    OrgCrestBadge(
                        tag = career.teamTag,
                        primaryHex = myTeamMeta?.primaryColorHex ?: "#F5B700",
                        secondaryHex = myTeamMeta?.secondaryColorHex ?: "#181D27",
                        size = 54.dp
                    )
                    Column {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                text = career.teamName,
                                fontFamily = DisplayFontFamily,
                                fontSize = 22.sp,
                                color = TextPrimary
                            )
                            TierBadge(tierLevel = career.teamTierLevel)
                        }
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(14.dp)
                        ) {
                            Column {
                                Text("Рейтинг команды", style = MaterialTheme.typography.labelSmall, color = TextSecondary)
                                Text(
                                    text = "%.1f".format(teamAvgOvr),
                                    fontFamily = DisplayFontFamily,
                                    fontSize = 22.sp,
                                    color = BroadcastGold
                                )
                            }
                            Column {
                                Text("Форма", style = MaterialTheme.typography.labelSmall, color = TextSecondary)
                                Spacer(Modifier.height(3.dp))
                                FormBarsIndicator(formPercent = career.form)
                            }
                            Column {
                                Text("Сыгранность", style = MaterialTheme.typography.labelSmall, color = TextSecondary)
                                Text("$avgSynergy%", fontFamily = MonoFontFamily, style = MaterialTheme.typography.titleMedium, color = BroadcastCtBlue, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }

                // Coaching & Organization Staff: Head Coach, Analyst, Manager
                Row(horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                    StaffMiniBlock(
                        roleLabel = "Тренер",
                        name = coach?.nickname ?: (myTeamMeta?.coachName ?: "Главный тренер"),
                        accent = BroadcastGold
                    )
                    StaffMiniBlock(
                        roleLabel = "Аналитик",
                        name = analystName,
                        accent = BroadcastCtBlue
                    )
                    StaffMiniBlock(
                        roleLabel = "Менеджер",
                        name = managerName,
                        accent = BroadcastGreen
                    )
                }
            }
        }

        // MAIN ROSTER CARDS (LEFT 76%) + CHEMISTRY DONUT & MORALE (RIGHT 24%)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // 5 Starters + 6th Substitute Card
            LazyRow(
                modifier = Modifier
                    .weight(0.76f)
                    .fillMaxHeight(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                // Card 1: The User's Pro Player (Gold-highlighted!)
                item {
                    RosterBroadcastCard(
                        nickname = career.nickname,
                        roleTitle = userRole.title,
                        country = career.country,
                        rating10 = "%.1f".format(career.broadcastRating10),
                        ovr = career.overallSkill,
                        contractText = if (status == TeamStatus.FREE_AGENT) "Свободный агент" else "${career.contractWeeksLeft} нед • $${career.weeklySalary}",
                        isUser = true,
                        isReserve = false,
                        avatarIndex = career.avatarIndex
                    )
                }
                // Cards 2..5: Active Starting Teammates
                items(activeMates, key = { it.id }) { mate ->
                    val r = PlayerRole.entries.find { it.name == mate.roleName }?.title ?: mate.roleName
                    val r10 = (mate.rating / 10.6f).coerceIn(5.8f, 9.5f)
                    RosterBroadcastCard(
                        nickname = mate.nickname,
                        roleTitle = r,
                        country = mate.country,
                        rating10 = "%.1f".format(r10),
                        ovr = mate.rating,
                        contractText = "Доверие ${mate.trust}% • Син. ${mate.synergy}%",
                        isUser = false,
                        isReserve = false,
                        avatarIndex = (mate.id % 4).toInt()
                    )
                }
                // Card 6: Club Reserve / Substitute Player
                item {
                    RosterBroadcastCard(
                        nickname = reserveNick,
                        roleTitle = "Запасной (6-й)",
                        country = myTeamMeta?.country ?: "Европа",
                        rating10 = "6.8",
                        ovr = (teamAvgOvr.roundToInt() - 7).coerceIn(52, 84),
                        contractText = "Скамейка клуба",
                        isUser = false,
                        isReserve = true,
                        avatarIndex = 3
                    )
                }
            }

            // Right Side: Team Chemistry Ring + Morale + Coach Trust
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = GraphiteCard,
                border = BorderStroke(1.dp, BroadcastBorder),
                modifier = Modifier
                    .weight(0.24f)
                    .fillMaxHeight()
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(14.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.SpaceBetween
                ) {
                    ChemistryDonutGauge(
                        percent = career.teamChemistry,
                        label = "Командная химия",
                        size = 112.dp
                    )

                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        val moraleLabel = when {
                            career.morale >= 80 -> "Отличная"
                            career.morale >= 60 -> "Хорошая"
                            career.morale >= 40 -> "Напряжённая"
                            else -> "Кризис"
                        }
                        val moraleColor = when {
                            career.morale >= 75 -> BroadcastGreen
                            career.morale >= 50 -> BroadcastGold
                            else -> BroadcastCrimson
                        }
                        Surface(
                            color = GraphiteElevated,
                            shape = RoundedCornerShape(8.dp),
                            border = BorderStroke(1.dp, moraleColor.copy(alpha = 0.4f)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(10.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Text("Мораль команды", style = MaterialTheme.typography.labelSmall, color = TextSecondary)
                                Text(
                                    text = "$moraleLabel (${career.morale}%)",
                                    style = MaterialTheme.typography.titleSmall,
                                    color = moraleColor,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                        StatProgressRow(
                            label = "Доверие тренера",
                            value = career.coachTrust,
                            barColor = BroadcastGold,
                            suffix = "%"
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun StaffMiniBlock(roleLabel: String, name: String, accent: Color) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        StaffPortraitAvatar(initials = name.take(2), accentColor = accent, size = 40.dp)
        Column {
            Text(roleLabel, style = MaterialTheme.typography.labelSmall, color = TextSecondary)
            Text(
                text = name,
                style = MaterialTheme.typography.titleSmall,
                color = TextPrimary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun RosterBroadcastCard(
    nickname: String,
    roleTitle: String,
    country: String,
    rating10: String,
    ovr: Int,
    contractText: String,
    isUser: Boolean,
    isReserve: Boolean,
    avatarIndex: Int
) {
    val borderColor = when {
        isUser -> BroadcastGold
        isReserve -> BroadcastBorder
        else -> BroadcastBorder
    }
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = if (isUser) GraphiteElevated else GraphiteCard,
        border = BorderStroke(if (isUser) 1.6.dp else 1.dp, borderColor),
        modifier = Modifier
            .width(156.dp)
            .fillMaxHeight()
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(10.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (isUser) {
                    Icon(Icons.Filled.Star, contentDescription = "Вы", tint = BroadcastGold, modifier = Modifier.size(18.dp))
                } else if (isReserve) {
                    PillTag("ЗАПАС", TextSecondary)
                } else {
                    Text("OVR $ovr", fontFamily = MonoFontFamily, style = MaterialTheme.typography.labelSmall, color = TextSecondary)
                }
                Text(
                    text = country.take(3).uppercase(),
                    fontFamily = MonoFontFamily,
                    style = MaterialTheme.typography.labelSmall,
                    color = TextMuted
                )
            }

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .padding(vertical = 6.dp),
                contentAlignment = Alignment.Center
            ) {
                if (isUser) {
                    ProAvatarBadge(avatarIndex = avatarIndex, size = 94.dp, highlighted = true)
                } else {
                    StaffPortraitAvatar(
                        initials = nickname.take(2),
                        accentColor = if (isReserve) TextSecondary else BroadcastCtBlue,
                        size = 80.dp
                    )
                }
            }

            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = nickname,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = if (isUser) BroadcastGold else TextPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = roleTitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = TextSecondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(Modifier.height(4.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.Bottom
                ) {
                    Text(
                        text = rating10,
                        fontFamily = DisplayFontFamily,
                        fontSize = 22.sp,
                        color = if (isUser) BroadcastGold else TextPrimary
                    )
                    Text(
                        text = "OVR $ovr",
                        fontFamily = MonoFontFamily,
                        style = MaterialTheme.typography.labelSmall,
                        color = BroadcastGreen
                    )
                }
                Text(
                    text = contractText,
                    style = MaterialTheme.typography.labelSmall,
                    color = TextMuted,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
private fun TrainingBaseFacilityTab(
    career: CareerEntity,
    onPerformFacilityActivity: (FacilityActivity) -> Unit
) {
    Column(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        // Atmospheric Pro Gaming House / Bootcamp Facility Header
        Surface(
            shape = RoundedCornerShape(12.dp),
            color = GraphiteCard,
            border = BorderStroke(1.dp, BroadcastBorder),
            modifier = Modifier
                .fillMaxWidth()
                .height(88.dp)
        ) {
            Box(modifier = Modifier.fillMaxSize()) {
                Image(
                    painter = painterResource(id = R.drawable.img_gear_banner_1797098871867),
                    contentDescription = "Тренировочная база команды",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .fillMaxSize()
                        .alpha(0.32f)
                )
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.horizontalGradient(
                                listOf(GraphiteBg.copy(alpha = 0.92f), GraphiteSurface.copy(alpha = 0.72f))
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
                    Column {
                        Text(
                            text = "ТРЕНИРОВОЧНАЯ БАЗА • ${career.teamName.uppercase()}",
                            fontFamily = DisplayFontFamily,
                            fontSize = 18.sp,
                            color = BroadcastGold
                        )
                        Text(
                            text = "Выберите зону буткемпа: командные праки, тактика с аналитиком, физио-восстановление или ужин состава.",
                            style = MaterialTheme.typography.bodySmall,
                            color = TextSecondary
                        )
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        HudMetricTile("СЛОТЫ (AP)", "${career.actionPointsLeft}/3", BroadcastGold)
                        HudMetricTile("ЭНЕРГИЯ", "${career.energy}%", BroadcastGreen)
                        HudMetricTile("МОТИВАЦИЯ", "${career.motivation}%", BroadcastCtBlue)
                    }
                }
            }
        }

        // 6 Interactive Facility Rooms Grid (3x2 in Landscape)
        LazyVerticalGrid(
            columns = GridCells.Fixed(3),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
            modifier = Modifier.weight(1f)
        ) {
            items(FacilityActivity.entries) { activity ->
                val accent = when (activity) {
                    FacilityActivity.RECOVERY_ZONE -> BroadcastGreen
                    FacilityActivity.TEAM_BUILDING -> BroadcastGold
                    FacilityActivity.TACTICAL_MEETING -> BroadcastCtBlue
                    else -> BroadcastGold
                }
                TacticalCard(
                    accentColor = accent,
                    containerColor = GraphiteCard,
                    modifier = Modifier.testTag("facility_${activity.name.lowercase()}")
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        PillTag(activity.wing, accent)
                        Text(
                            text = if (activity.energyCost == 0) "+Энергия" else "-${activity.energyCost} Энерг.",
                            fontFamily = MonoFontFamily,
                            style = MaterialTheme.typography.labelSmall,
                            color = if (activity.energyCost == 0) BroadcastGreen else TextSecondary
                        )
                    }
                    Spacer(Modifier.height(6.dp))
                    Text(activity.title, style = MaterialTheme.typography.titleSmall, color = TextPrimary, fontWeight = FontWeight.Bold)
                    Text(activity.subtitle, style = MaterialTheme.typography.bodySmall, color = TextSecondary, maxLines = 2)
                    Spacer(Modifier.height(8.dp))
                    Text(
                        text = buildString {
                            if (activity.chemistryDelta > 0) append("+${activity.chemistryDelta} Химия  ")
                            if (activity.moraleDelta > 0) append("+${activity.moraleDelta} Мораль  ")
                            if (activity.formDelta > 0) append("+${activity.formDelta} Форма  ")
                            if (activity.recoveryDelta > 0) append("+${activity.recoveryDelta} Восст.")
                        }.trim(),
                        fontFamily = MonoFontFamily,
                        style = MaterialTheme.typography.labelSmall,
                        color = BroadcastGreen
                    )
                    Spacer(Modifier.height(8.dp))
                    Button(
                        onClick = { onPerformFacilityActivity(activity) },
                        enabled = career.actionPointsLeft > 0,
                        colors = ButtonDefaults.buttonColors(containerColor = accent, contentColor = GraphiteBg),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(42.dp)
                    ) {
                        Text("Провести занятие", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

@Composable
private fun TeamRelationshipsTab(
    career: CareerEntity,
    teammates: List<TeammateEntity>,
    onInteractTeammate: (TeammateEntity, LockerRoomAction) -> Unit
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(10.dp),
        contentPadding = PaddingValues(bottom = 10.dp)
    ) {
        items(teammates, key = { it.id }) { mate ->
            val trait = PersonalityTrait.entries.find { it.name == mate.personalityName } ?: PersonalityTrait.SUPPORTIVE_VET
            val hasConflict = !mate.isCoach && mate.trust < 40
            TacticalCard(
                accentColor = if (hasConflict) BroadcastCrimson else if (mate.isCoach) BroadcastGold else null
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        StaffPortraitAvatar(
                            initials = mate.nickname.take(2),
                            accentColor = if (mate.isCoach) BroadcastGold else BroadcastCtBlue,
                            size = 44.dp
                        )
                        Column {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Text(mate.nickname, style = MaterialTheme.typography.titleMedium, color = TextPrimary)
                                PillTag(
                                    text = if (mate.isCoach) "ТРЕНЕР" else mate.roleName,
                                    color = if (mate.isCoach) BroadcastGold else BroadcastCtBlue
                                )
                                if (hasConflict) {
                                    PillTag("КОНФЛИКТ", BroadcastCrimson)
                                }
                            }
                            Text(
                                text = "${mate.country} • ${trait.title}: ${trait.hint}",
                                style = MaterialTheme.typography.bodySmall,
                                color = TextSecondary
                            )
                        }
                    }

                    Row(
                        modifier = Modifier.width(240.dp),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        StatProgressRow("Доверие", mate.trust, barColor = if (hasConflict) BroadcastCrimson else BroadcastGreen, suffix = "%", modifier = Modifier.weight(1f))
                        StatProgressRow("Синергия", mate.synergy, barColor = BroadcastGold, suffix = "%", modifier = Modifier.weight(1f))
                    }
                }

                Spacer(Modifier.height(10.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    LockerRoomAction.entries.forEach { action ->
                        OutlinedButton(
                            onClick = { onInteractTeammate(mate, action) },
                            enabled = !mate.interactedThisWeek && career.actionPointsLeft > 0,
                            border = BorderStroke(1.dp, BroadcastBorder),
                            modifier = Modifier
                                .weight(1f)
                                .minimumInteractiveComponentSize()
                        ) {
                            Text(
                                text = "${action.title} (-${action.energyCost} эн.)",
                                style = MaterialTheme.typography.labelSmall,
                                color = if (mate.interactedThisWeek) TextMuted else TextPrimary,
                                maxLines = 1
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun TeamAnalyticsTab(
    career: CareerEntity,
    activeMates: List<TeammateEntity>,
    teamAvgOvr: Float,
    avgSynergy: Int
) {
    val mapMastery = career.mapMasteryMap()
    Row(
        modifier = Modifier.fillMaxSize(),
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        TacticalCard(modifier = Modifier.weight(0.5f)) {
            SectionHeader("Пул карт состава", trailing = "7 карт CS2")
            Spacer(Modifier.height(10.dp))
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                GameCatalog.maps.forEach { m ->
                    val valPct = mapMastery[m.id] ?: 55
                    StatProgressRow(
                        label = m.name,
                        value = valPct,
                        barColor = if (valPct >= 70) BroadcastGreen else if (valPct >= 58) BroadcastGold else BroadcastCrimson,
                        suffix = "%"
                    )
                }
            }
        }
        TacticalCard(modifier = Modifier.weight(0.5f)) {
            SectionHeader("Обязательства и статус клуба")
            Spacer(Modifier.height(10.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                HudMetricTile("СРЕДНИЙ OVR", "%.1f".format(teamAvgOvr), BroadcastGold, Modifier.weight(1f))
                HudMetricTile("ХИМИЯ", "${career.teamChemistry}%", BroadcastGreen, Modifier.weight(1f))
                HudMetricTile("СЫГРАННОСТЬ", "$avgSynergy%", BroadcastCtBlue, Modifier.weight(1f))
            }
            Spacer(Modifier.height(12.dp))
            Text("Ожидания организации", style = MaterialTheme.typography.titleSmall, color = BroadcastGold)
            Text(career.contractExpectation, style = MaterialTheme.typography.bodyMedium, color = TextPrimary)
            Spacer(Modifier.height(10.dp))
            Text("Обязательства по контракту", style = MaterialTheme.typography.titleSmall, color = BroadcastCtBlue)
            Text(career.contractObligation, style = MaterialTheme.typography.bodyMedium, color = TextSecondary)
            Spacer(Modifier.height(10.dp))
            Text("Текущая цель недели", style = MaterialTheme.typography.titleSmall, color = BroadcastGreen)
            Text(career.shortTermGoal, style = MaterialTheme.typography.bodyMedium, color = TextSecondary)
        }
    }
}
