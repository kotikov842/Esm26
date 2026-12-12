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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.FastForward
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Save
import androidx.compose.material.icons.filled.Subject
import androidx.compose.material.icons.filled.TabletMac
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.local.CareerEntity
import com.example.data.local.LeagueTeamEntity
import com.example.data.local.SocialPostEntity
import com.example.data.model.GameCatalog
import com.example.data.model.PlayerRole
import com.example.data.model.TeamStatus
import com.example.data.roster.RosterDatabaseSnapshot
import com.example.domain.GearBonusCalculator
import com.example.domain.MatchViewMode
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
import com.example.ui.theme.TerrorRed

@Composable
fun HubScreen(
    career: CareerEntity,
    opponent: LeagueTeamEntity?,
    rosterDb: RosterDatabaseSnapshot,
    recentNews: List<SocialPostEntity>,
    offersCount: Int,
    onStartMatch: (MatchViewMode) -> Unit,
    onNextWeek: () -> Unit,
    onQuickBackup: () -> Unit
) {
    val role = PlayerRole.entries.find { it.name == career.roleName } ?: PlayerRole.RIFLER
    val status = TeamStatus.entries.find { it.name == career.teamStatusName } ?: TeamStatus.STARTER
    val nextMap = GameCatalog.mapById(career.nextMapId)
    val mapMastery = career.mapMasteryMap()[nextMap.id] ?: 55
    val effPower = GearBonusCalculator.effectiveCombatPower(career, nextMap.id)
    val myTeamColors = rosterDb.teams.find { it.teamId == career.teamId }
    val oppTeamColors = rosterDb.teams.find { it.teamId == opponent?.teamId }

    // 2-Column Landscape Broadcast Dashboard
    Row(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 14.dp, vertical = 10.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // LEFT COLUMN (44%): Player Card + Condition & Psychology
        LazyColumn(
            modifier = Modifier
                .weight(0.44f)
                .fillMaxHeight(),
            verticalArrangement = Arrangement.spacedBy(10.dp),
            contentPadding = PaddingValues(bottom = 10.dp)
        ) {
            item {
                Surface(
                    shape = MaterialTheme.shapes.medium,
                    border = BorderStroke(
                        1.dp,
                        if (career.isInFlowState) FlowEmerald.copy(alpha = 0.75f) else MaterialTheme.colorScheme.outline
                    ),
                    color = MaterialTheme.colorScheme.surface
                ) {
                    Box(modifier = Modifier.fillMaxWidth()) {
                        Image(
                            painter = painterResource(id = R.drawable.img_arena_hero_1797083562870),
                            contentDescription = stringResource(R.string.cd_arena_banner),
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(110.dp)
                        )
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(110.dp)
                                .background(
                                    Brush.verticalGradient(
                                        listOf(ObsidianBg.copy(alpha = 0.35f), MaterialTheme.colorScheme.surface)
                                    )
                                )
                        )
                        Column(modifier = Modifier.padding(12.dp)) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                ProAvatarBadge(avatarIndex = career.avatarIndex, size = 56.dp)
                                Column(modifier = Modifier.weight(1f)) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Text(
                                            text = career.nickname,
                                            style = MaterialTheme.typography.headlineSmall,
                                            color = MaterialTheme.colorScheme.onBackground
                                        )
                                        PillTag(text = "УР.${career.playerLevel}", color = EsportsTeal)
                                    }
                                    Text(
                                        text = "${career.fullName.ifEmpty { career.nickname }} • ${career.country}, ${career.age} л.",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    Spacer(Modifier.height(4.dp))
                                    Row(horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                                        PillTag(text = role.shortTag, color = EsportsTeal)
                                        PillTag(
                                            text = status.badge,
                                            color = when (status) {
                                                TeamStatus.STARTER -> FlowEmerald
                                                TeamStatus.TRIAL -> MajorGold
                                                TeamStatus.BENCHED -> TerrorRed
                                                TeamStatus.FREE_AGENT -> MaterialTheme.colorScheme.onSurfaceVariant
                                            }
                                        )
                                        if (career.isInFlowState) {
                                            PillTag(text = "ПОТОК", color = FlowEmerald)
                                        }
                                    }
                                }
                            }

                            Spacer(Modifier.height(10.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                HudMetricTile("RATING", "%.2f".format(career.averageRating), if (career.averageRating >= 1.1f) FlowEmerald else MajorGold, Modifier.weight(1f))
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
                                    text = "${career.teamName} • Контракт ${career.contractWeeksLeft} нед. ($${career.weeklySalary}/н)",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                TierBadge(tierLevel = career.teamTierLevel)
                            }
                        }
                    }
                }
            }

            // Condition & Psychology
            item {
                TacticalCard {
                    SectionHeader(
                        title = "Форма и состояние",
                        trailing = "${career.formattedDate} • Слоты ${career.actionPointsLeft}/3"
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
        }

        // RIGHT COLUMN (56%): Next Match Control Center + Upcoming Events + Latest News
        LazyColumn(
            modifier = Modifier
                .weight(0.56f)
                .fillMaxHeight(),
            verticalArrangement = Arrangement.spacedBy(10.dp),
            contentPadding = PaddingValues(bottom = 10.dp)
        ) {
            // Next Match / Calendar Progression Card
            item {
                TacticalCard(
                    accentColor = if (!career.weekMatchPlayed) EsportsTeal else FlowEmerald
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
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
                                    .height(34.dp)
                                    .testTag("hub_quick_backup_button")
                            ) {
                                Icon(Icons.Filled.Save, contentDescription = null, modifier = Modifier.size(14.dp))
                                Spacer(Modifier.width(4.dp))
                                Text("Бэкап", style = MaterialTheme.typography.labelSmall)
                            }
                        }
                    }

                    Spacer(Modifier.height(10.dp))
                    // Club vs Club Banner
                    Surface(
                        color = MaterialTheme.colorScheme.surfaceVariant,
                        shape = MaterialTheme.shapes.small,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 12.dp, vertical = 10.dp),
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
                                    size = 38.dp
                                )
                                Column {
                                    Text(career.teamName, style = MaterialTheme.typography.titleSmall)
                                    Text("Твоя команда", style = MaterialTheme.typography.labelSmall, color = EsportsTeal)
                                }
                            }

                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text("VS", fontFamily = MonoFontFamily, style = MaterialTheme.typography.titleMedium, color = MajorGold)
                                Text("${nextMap.name} ($mapMastery%)", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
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
                                    size = 38.dp
                                )
                            }
                        }
                    }

                    if (career.demoPrepBonus > 0) {
                        Spacer(Modifier.height(6.dp))
                        Text(
                            text = "Разбор демок готов: +${career.demoPrepBonus} к чтению соперника в этом матче",
                            style = MaterialTheme.typography.bodySmall,
                            color = FlowEmerald
                        )
                    }

                    Spacer(Modifier.height(10.dp))
                    if (!career.weekMatchPlayed) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Button(
                                onClick = { onStartMatch(MatchViewMode.TACTICAL_TABLET) },
                                colors = ButtonDefaults.buttonColors(containerColor = EsportsTeal, contentColor = ObsidianBg),
                                modifier = Modifier
                                    .weight(1.35f)
                                    .height(48.dp)
                                    .testTag("start_match_button")
                            ) {
                                Icon(Icons.Filled.TabletMac, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(6.dp))
                                Text("ПЛАНШЕТ MR12", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.labelLarge)
                            }
                            OutlinedButton(
                                onClick = { onStartMatch(MatchViewMode.TEXT_BROADCAST) },
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                                    .testTag("start_match_broadcast_button")
                            ) {
                                Icon(Icons.Filled.Subject, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(4.dp))
                                Text("Репортаж", style = MaterialTheme.typography.labelMedium)
                            }
                            OutlinedButton(
                                onClick = { onStartMatch(MatchViewMode.FAST_SIM) },
                                modifier = Modifier
                                    .weight(0.85f)
                                    .height(48.dp)
                                    .testTag("start_match_fast_button")
                            ) {
                                Icon(Icons.Filled.FastForward, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(4.dp))
                                Text("Быстро", style = MaterialTheme.typography.labelMedium)
                            }
                        }
                    } else {
                        Button(
                            onClick = onNextWeek,
                            colors = ButtonDefaults.buttonColors(containerColor = FlowEmerald, contentColor = ObsidianBg),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .testTag("next_week_button")
                        ) {
                            Icon(Icons.Filled.PlayArrow, contentDescription = null)
                            Spacer(Modifier.width(6.dp))
                            Text(
                                text = "СЛЕДУЮЩАЯ НЕДЕЛЯ (+$${career.weeklySalary} зарплата)",
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }

            // Upcoming Events & Career Milestones
            item {
                TacticalCard {
                    SectionHeader(title = "Предстоящие события и карьера", trailing = "Сезон ${career.season} • Нед ${career.week}")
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
                    if (status == TeamStatus.TRIAL && career.trialMatchesLeft > 0) {
                        Spacer(Modifier.height(6.dp))
                        Text(
                            text = "Испытательный срок: осталось ${career.trialMatchesLeft} официальных матча для закрепления в основе!",
                            style = MaterialTheme.typography.bodySmall,
                            color = MajorGold
                        )
                    } else if (status == TeamStatus.BENCHED) {
                        Spacer(Modifier.height(6.dp))
                        Text(
                            text = "Ты на скамейке запасных — тренируйся, чтобы поднять доверие тренера до 65% или рассмотри трансфер.",
                            style = MaterialTheme.typography.bodySmall,
                            color = TerrorRed
                        )
                    }
                }
            }

            // Latest Event-Driven News
            item {
                SectionHeader(title = "Последние новости сцены")
            }
            items(recentNews.take(3), key = { it.id }) { post ->
                TacticalCard {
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
