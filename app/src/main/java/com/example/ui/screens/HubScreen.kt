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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.FitnessCenter
import androidx.compose.material.icons.filled.Flag
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Save
import androidx.compose.material.icons.filled.SportsEsports
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.local.CareerEntity
import com.example.data.local.LeagueTeamEntity
import com.example.data.local.SocialPostEntity
import com.example.data.local.TeammateEntity
import com.example.data.model.GameCatalog
import com.example.data.model.PlayerRole
import com.example.data.model.PreferredPosition
import com.example.data.model.TeamStatus
import com.example.data.roster.RosterDatabaseSnapshot
import com.example.domain.GearBonusCalculator
import com.example.ui.components.HudMetricTile
import com.example.ui.components.OrgCrestBadge
import com.example.ui.components.PillTag
import com.example.ui.components.ProAvatarBadge
import com.example.ui.components.SectionHeader
import com.example.ui.components.StatProgressRow
import com.example.ui.components.TacticalCard
import com.example.ui.components.TierBadge
import com.example.ui.components.energyColor
import com.example.ui.components.formatCompact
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
fun HubScreen(
    career: CareerEntity,
    opponent: LeagueTeamEntity?,
    teammates: List<TeammateEntity>,
    rosterDb: RosterDatabaseSnapshot,
    recentNews: List<SocialPostEntity>,
    offersCount: Int,
    onOpenPreMatchPrep: () -> Unit,
    onGoToTraining: () -> Unit,
    onGoToTeam: () -> Unit,
    onNextWeek: () -> Unit,
    onQuickBackup: () -> Unit
) {
    val role = PlayerRole.entries.find { it.name == career.roleName } ?: PlayerRole.RIFLER
    val position = PreferredPosition.entries.find { it.name == career.preferredPositionName } ?: PreferredPosition.MID_ROTATOR
    val status = TeamStatus.entries.find { it.name == career.teamStatusName } ?: TeamStatus.STARTER
    val nextMap = GameCatalog.mapById(career.nextMapId)
    val mapMastery = career.mapMasteryMap()[nextMap.id] ?: 55
    val effPower = GearBonusCalculator.effectiveCombatPower(career, nextMap.id)
    val myTeamColors = rosterDb.teams.find { it.teamId == career.teamId }
    val oppTeamColors = rosterDb.teams.find { it.teamId == opponent?.teamId }
    val coach = teammates.firstOrNull { it.isCoach }
    val squadPlayers = teammates.filter { !it.isCoach }

    // 2-Column Premium Dark Esports Dashboard (+12% readability & spacing)
    Row(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp, vertical = 12.dp),
        horizontalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // LEFT COLUMN (45%): Player Dossier + Contract & Goals + Form/Condition + Squad & Coach
        LazyColumn(
            modifier = Modifier
                .weight(0.45f)
                .fillMaxHeight(),
            verticalArrangement = Arrangement.spacedBy(10.dp),
            contentPadding = PaddingValues(bottom = 12.dp)
        ) {
            // Player Profile & Contract Card
            item {
                Surface(
                    shape = MaterialTheme.shapes.medium,
                    border = BorderStroke(
                        1.dp,
                        if (career.isInFlowState) FlowEmerald.copy(alpha = 0.75f) else MaterialTheme.colorScheme.outline
                    ),
                    color = ObsidianSurface
                ) {
                    Box(modifier = Modifier.fillMaxWidth()) {
                        Image(
                            painter = painterResource(id = R.drawable.img_arena_hero_1797083562870),
                            contentDescription = stringResource(R.string.cd_arena_banner),
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(118.dp)
                        )
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(118.dp)
                                .background(
                                    Brush.verticalGradient(
                                        listOf(ObsidianBg.copy(alpha = 0.35f), ObsidianSurface)
                                    )
                                )
                        )
                        Column(modifier = Modifier.padding(14.dp)) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                ProAvatarBadge(avatarIndex = career.avatarIndex, size = 62.dp)
                                Column(modifier = Modifier.weight(1f)) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Text(
                                            text = career.nickname,
                                            style = MaterialTheme.typography.headlineSmall,
                                            color = MaterialTheme.colorScheme.onBackground,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        PillTag(text = "УР.${career.playerLevel}", color = EsportsTeal)
                                    }
                                    Text(
                                        text = "${career.fullName.ifEmpty { career.nickname }} • ${career.country}, ${career.age} л.",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Spacer(Modifier.height(5.dp))
                                    Row(horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                                        PillTag(text = role.shortTag, color = EsportsTeal)
                                        PillTag(text = position.shortLabel, color = TacticalCyan)
                                        PillTag(
                                            text = status.badge,
                                            color = when (status) {
                                                TeamStatus.STARTER -> FlowEmerald
                                                TeamStatus.TRIAL -> MajorGold
                                                TeamStatus.BENCHED -> TerrorRed
                                                TeamStatus.FREE_AGENT -> MaterialTheme.colorScheme.onSurfaceVariant
                                            }
                                        )
                                    }
                                }
                            }

                            Spacer(Modifier.height(10.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                HudMetricTile("RATING", "%.2f".format(career.averageRating), if (career.averageRating >= 1.05f) FlowEmerald else MajorGold, Modifier.weight(1f))
                                HudMetricTile("OVR", "${career.overallSkill}", EsportsTeal, Modifier.weight(0.85f))
                                HudMetricTile("СИЛА", "$effPower", FlowEmerald, Modifier.weight(0.85f))
                                HudMetricTile("БАЛАНС", "$${career.money}", MajorGold, Modifier.weight(1.25f))
                            }

                            Spacer(Modifier.height(8.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = if (status == TeamStatus.FREE_AGENT) {
                                        "Свободный агент • Выбери клуб"
                                    } else {
                                        "${career.teamName} • ${career.contractWeeksLeft} нед. ($${career.weeklySalary}/н)"
                                    },
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.weight(1f)
                                )
                                TierBadge(tierLevel = career.teamTierLevel)
                            }
                        }
                    }
                }
            }

            // Short-term Goals & Contract Expectation Card
            item {
                TacticalCard(accentColor = MajorGold, containerColor = ObsidianSurface) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(Icons.Filled.Flag, contentDescription = "Цели", tint = MajorGold, modifier = Modifier.size(18.dp))
                        Text("Цели и ожидания клуба", style = MaterialTheme.typography.titleSmall, color = MajorGold)
                    }
                    Spacer(Modifier.height(6.dp))
                    Text(
                        text = "Ближайшая цель: ${career.shortTermGoal}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = "Ожидания по контракту: ${career.contractExpectation}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            // Condition & Psychology
            item {
                TacticalCard(containerColor = ObsidianSurface) {
                    SectionHeader(
                        title = "Форма и состояние",
                        trailing = "${career.formattedDate} • AP ${career.actionPointsLeft}/3"
                    )
                    Spacer(Modifier.height(8.dp))
                    Column(verticalArrangement = Arrangement.spacedBy(7.dp)) {
                        StatProgressRow("Игровая форма", career.form, barColor = if (career.form >= 75) FlowEmerald else MajorGold, suffix = "%")
                        StatProgressRow("Энергия (Усталость ${career.fatigue}%)", career.energy, barColor = energyColor(career.energy), suffix = "%")
                        StatProgressRow("Мораль", career.morale, barColor = EsportsTeal, suffix = "%")
                        StatProgressRow("Тильт / Стресс", career.tilt, barColor = tiltColor(career.tilt), suffix = "%")
                        StatProgressRow("Командная химия (Тренер ${career.coachTrust}%)", career.teamChemistry, barColor = FlowEmerald, suffix = "%")
                    }
                }
            }

            // Squad & Head Coach Preview (First Days in Team!)
            item {
                TacticalCard(containerColor = ObsidianSurface) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            Icon(Icons.Filled.Groups, contentDescription = "Состав", tint = EsportsTeal, modifier = Modifier.size(18.dp))
                            Text("Состав и главный тренер", style = MaterialTheme.typography.titleSmall, color = EsportsTeal)
                        }
                        OutlinedButton(
                            onClick = onGoToTeam,
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                            modifier = Modifier.height(34.dp)
                        ) {
                            Text("Раздевалка", style = MaterialTheme.typography.labelSmall)
                        }
                    }
                    Spacer(Modifier.height(6.dp))
                    if (status == TeamStatus.FREE_AGENT) {
                        Text(
                            text = "Ты пока без клуба. Открой вкладку «Контракт», чтобы рассмотреть предложения.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MajorGold
                        )
                    } else {
                        coach?.let { c ->
                            Text(
                                text = "Главный тренер: ${c.nickname} (${c.country}) • Доверие ${career.coachTrust}%",
                                style = MaterialTheme.typography.bodySmall,
                                color = MajorGold,
                                fontWeight = FontWeight.SemiBold
                            )
                            Spacer(Modifier.height(6.dp))
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            squadPlayers.take(4).forEach { mate ->
                                Surface(
                                    color = ObsidianCard,
                                    shape = RoundedCornerShape(8.dp),
                                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Column(modifier = Modifier.padding(6.dp)) {
                                        Text(mate.nickname, style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                        Text("${mate.roleName.take(4)} • ${mate.rating}", style = MaterialTheme.typography.labelSmall, color = EsportsTeal, maxLines = 1)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        // RIGHT COLUMN (55%): Next Match Control Center (Opens Pre-Match Prep -> 3D Arena) + Training Schedule + Org News
        LazyColumn(
            modifier = Modifier
                .weight(0.55f)
                .fillMaxHeight(),
            verticalArrangement = Arrangement.spacedBy(10.dp),
            contentPadding = PaddingValues(bottom = 12.dp)
        ) {
            // Next Match Card
            item {
                TacticalCard(
                    accentColor = if (!career.weekMatchPlayed) EsportsTeal else FlowEmerald,
                    containerColor = ObsidianSurface
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = career.currentTournamentName.uppercase(),
                                style = MaterialTheme.typography.labelSmall,
                                color = MajorGold
                            )
                            Text(
                                text = "Следующий матч • ${career.currentTournamentStage}",
                                style = MaterialTheme.typography.titleMedium
                            )
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            if (offersCount > 0) PillTag("ОФФЕРЫ: $offersCount", MajorGold)
                            OutlinedButton(
                                onClick = onQuickBackup,
                                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                                modifier = Modifier
                                    .height(36.dp)
                                    .testTag("hub_quick_backup_button")
                            ) {
                                Icon(Icons.Filled.Save, contentDescription = null, modifier = Modifier.size(15.dp))
                                Spacer(Modifier.width(4.dp))
                                Text("Бэкап", style = MaterialTheme.typography.labelSmall)
                            }
                        }
                    }

                    Spacer(Modifier.height(10.dp))
                    Surface(
                        color = ObsidianCard,
                        shape = MaterialTheme.shapes.small,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 14.dp, vertical = 12.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                OrgCrestBadge(
                                    tag = career.teamTag,
                                    primaryHex = myTeamColors?.primaryColorHex ?: "#14B8A6",
                                    secondaryHex = myTeamColors?.secondaryColorHex ?: "#0F172A",
                                    size = 44.dp
                                )
                                Column {
                                    Text(career.teamName, style = MaterialTheme.typography.titleSmall)
                                    Text("Твой клуб", style = MaterialTheme.typography.labelSmall, color = EsportsTeal)
                                }
                            }

                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text("VS", fontFamily = MonoFontFamily, style = MaterialTheme.typography.titleLarge, color = MajorGold)
                                Text("Bastion 3D • ${nextMap.name} ($mapMastery%)", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }

                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Column(horizontalAlignment = Alignment.End) {
                                    Text(opponent?.name ?: "Соперник", style = MaterialTheme.typography.titleSmall)
                                    Text("Сила ${opponent?.power ?: 62}", style = MaterialTheme.typography.labelSmall, color = TerrorRed)
                                }
                                OrgCrestBadge(
                                    tag = opponent?.tag ?: "OPP",
                                    primaryHex = oppTeamColors?.primaryColorHex ?: "#EF4444",
                                    secondaryHex = oppTeamColors?.secondaryColorHex ?: "#18181B",
                                    size = 44.dp
                                )
                            }
                        }
                    }

                    if (career.demoPrepBonus > 0) {
                        Spacer(Modifier.height(6.dp))
                        Text(
                            text = "Разбор демок готов: +${career.demoPrepBonus} к контр-тактике в этом матче",
                            style = MaterialTheme.typography.bodySmall,
                            color = FlowEmerald
                        )
                    }

                    Spacer(Modifier.height(12.dp))
                    if (!career.weekMatchPlayed) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Button(
                                onClick = onOpenPreMatchPrep,
                                colors = ButtonDefaults.buttonColors(containerColor = EsportsTeal, contentColor = ObsidianBg),
                                modifier = Modifier
                                    .weight(1.45f)
                                    .height(52.dp)
                                    .testTag("start_match_button")
                            ) {
                                Icon(Icons.Filled.SportsEsports, contentDescription = null, modifier = Modifier.size(20.dp))
                                Spacer(Modifier.width(8.dp))
                                Text("ПОДГОТОВКА И 3D МАТЧ", fontWeight = FontWeight.Bold)
                            }
                            OutlinedButton(
                                onClick = onGoToTraining,
                                modifier = Modifier
                                    .weight(1f)
                                    .height(52.dp)
                                    .testTag("hub_go_training_button")
                            ) {
                                Icon(Icons.Filled.FitnessCenter, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(6.dp))
                                Text("Тренировка (${career.actionPointsLeft})")
                            }
                        }
                    } else {
                        Button(
                            onClick = onNextWeek,
                            colors = ButtonDefaults.buttonColors(containerColor = FlowEmerald, contentColor = ObsidianBg),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(52.dp)
                                .testTag("next_week_button")
                        ) {
                            Icon(Icons.Filled.PlayArrow, contentDescription = null)
                            Spacer(Modifier.width(8.dp))
                            Text(
                                text = "СЛЕДУЮЩАЯ НЕДЕЛЯ (+$${career.weeklySalary} зарплата)",
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }

            // Weekly Training Schedule & Career Summary
            item {
                TacticalCard(containerColor = ObsidianSurface) {
                    SectionHeader(
                        title = "Расписание недели и статистика",
                        trailing = "Сезон ${career.season} • Нед ${career.week}/12"
                    )
                    Spacer(Modifier.height(8.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        HudMetricTile("МАТЧИ", "${career.matchesWon}/${career.matchesPlayed}", EsportsTeal, Modifier.weight(1f))
                        HudMetricTile("ADR / KAST", "${"%.0f".format(career.averageAdr)} / ${"%.0f".format(career.averageKast)}%", FlowEmerald, Modifier.weight(1.3f))
                        HudMetricTile("MVP / КУБКИ", "${career.mvpCount} / ${career.trophiesCount}", MajorGold, Modifier.weight(1.1f))
                        HudMetricTile("ФАНАТЫ", formatCompact(career.fanbase), EsportsTeal, Modifier.weight(1f))
                    }
                    Spacer(Modifier.height(8.dp))
                    Text(
                        text = when {
                            career.matchesPlayed == 0 -> "Рекомендация тренера: проведи 1–2 тренировки и разбор демки перед первым официальным матчем."
                            career.energy < 40 -> "Высокая усталость (${career.fatigue}%): запланируй «Восстановление и сон» перед матчем."
                            career.tilt > 50 -> "Повышенный тильт: сходи к спортивному психологу или пообщайся с командой."
                            else -> "Свободные слоты на неделю: ${career.actionPointsLeft}/3 — распределяй между тренировками, раздевалкой и стримами."
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            // Organization & Scene News
            item {
                SectionHeader(title = "Новости организации и сцены")
            }
            items(recentNews.take(3), key = { it.id }) { post ->
                TacticalCard(containerColor = ObsidianSurface) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text(post.authorName, style = MaterialTheme.typography.titleSmall)
                            PillTag(post.badge, EsportsTeal)
                        }
                        Text(post.weekLabel, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    Spacer(Modifier.height(4.dp))
                    Text(post.content, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurface)
                }
            }
        }
    }
}
