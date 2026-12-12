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
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.FastForward
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.Nightlight
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Psychology
import androidx.compose.material.icons.filled.SwapHoriz
import androidx.compose.material.icons.filled.TrackChanges
import androidx.compose.material.icons.filled.Videocam
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.local.CareerEntity
import com.example.data.local.LeagueTeamEntity
import com.example.data.model.GameCatalog
import com.example.data.model.PlayerRole
import com.example.domain.GearBonusCalculator
import com.example.ui.components.HudMetricTile
import com.example.ui.components.PillTag
import com.example.ui.components.SectionHeader
import com.example.ui.components.StatProgressRow
import com.example.ui.components.TacticalCard
import com.example.ui.components.TierBadge
import com.example.ui.components.energyColor
import com.example.ui.components.tiltColor
import com.example.ui.theme.FlowEmerald
import com.example.ui.theme.MajorGold
import com.example.ui.theme.MonoFontFamily
import com.example.ui.theme.ObsidianBg
import com.example.ui.theme.TacticalCyan
import com.example.viewmodel.TrainingAction

@Composable
fun HubScreen(
    career: CareerEntity,
    opponent: LeagueTeamEntity?,
    offersCount: Int,
    onStartMatch: () -> Unit,
    onNextWeek: () -> Unit,
    onQuickAction: (TrainingAction) -> Unit,
    onSwitchCareer: () -> Unit
) {
    val role = PlayerRole.entries.find { it.name == career.roleName } ?: PlayerRole.ENTRY
    val nextMap = GameCatalog.mapById(career.nextMapId)
    val mapMastery = career.mapMasteryMap()[nextMap.id] ?: 55
    val effPower = GearBonusCalculator.effectiveCombatPower(career, nextMap.id)

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Player Broadcast Hero Card
        item {
            Surface(
                shape = MaterialTheme.shapes.large,
                border = BorderStroke(
                    1.dp,
                    if (career.isInFlowState) FlowEmerald.copy(alpha = 0.7f) else MaterialTheme.colorScheme.outline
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
                            .height(172.dp)
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(172.dp)
                            .background(
                                Brush.verticalGradient(
                                    colors = listOf(
                                        ObsidianBg.copy(alpha = 0.45f),
                                        ObsidianBg.copy(alpha = 0.92f)
                                    )
                                )
                            )
                    )
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Image(
                                painter = painterResource(id = R.drawable.img_player_avatar_1797083563358),
                                contentDescription = stringResource(R.string.cd_player_avatar),
                                contentScale = ContentScale.Crop,
                                modifier = Modifier
                                    .size(64.dp)
                                    .clip(RoundedCornerShape(14.dp))
                            )
                            Spacer(Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Text(
                                        text = career.nickname,
                                        style = MaterialTheme.typography.headlineMedium,
                                        color = MaterialTheme.colorScheme.onBackground
                                    )
                                    TierBadge(tierLevel = career.teamTierLevel)
                                }
                                Text(
                                    text = "[${career.teamTag}] ${career.teamName} • ${role.shortTag} • ${career.age} лет",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Spacer(Modifier.height(6.dp))
                                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    PillTag(
                                        text = "С${career.season} • НЕД ${career.week}",
                                        color = TacticalCyan
                                    )
                                    if (career.isInFlowState) {
                                        PillTag(text = "В ПОТОКЕ +6", color = FlowEmerald)
                                    }
                                    if (offersCount > 0) {
                                        PillTag(text = "ОФФЕРЫ: $offersCount", color = MajorGold)
                                    }
                                }
                            }
                            IconButton(
                                onClick = onSwitchCareer,
                                modifier = Modifier.testTag("switch_career_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.SwapHoriz,
                                    contentDescription = "Сменить слот карьеры",
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }

                        Spacer(Modifier.height(12.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            HudMetricTile(
                                label = "RATING 2.1",
                                value = "%.2f".format(career.averageRating),
                                valueColor = if (career.averageRating >= 1.10f) FlowEmerald else MajorGold,
                                modifier = Modifier.weight(1f)
                            )
                            HudMetricTile(
                                label = "СИЛА",
                                value = "$effPower",
                                valueColor = TacticalCyan,
                                modifier = Modifier.weight(1f)
                            )
                            HudMetricTile(
                                label = "БАЛАНС",
                                value = "$${career.money}",
                                valueColor = MajorGold,
                                modifier = Modifier.weight(1.25f)
                            )
                        }
                    }
                }
            }
        }

        // Upcoming Match / Week Transition Card
        item {
            TacticalCard(
                accentColor = if (!career.weekMatchPlayed) MajorGold else FlowEmerald,
                containerColor = MaterialTheme.colorScheme.surface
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
                            text = career.currentTournamentStage,
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                    PillTag(
                        text = "СЛОТЫ: ${career.actionPointsLeft}/3",
                        color = if (career.actionPointsLeft > 0) TacticalCyan else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                Spacer(Modifier.height(12.dp))
                Surface(
                    color = MaterialTheme.colorScheme.surfaceVariant,
                    shape = MaterialTheme.shapes.small,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = "${career.teamTag}  VS  ${opponent?.tag ?: "OPP"}",
                                fontFamily = MonoFontFamily,
                                style = MaterialTheme.typography.titleLarge,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = "Соперник: ${opponent?.name ?: "Команда лиги"} (Сила ${opponent?.power ?: 58})",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Column(horizontalAlignment = Alignment.End) {
                            Text(
                                text = nextMap.name,
                                style = MaterialTheme.typography.titleSmall,
                                color = TacticalCyan
                            )
                            Text(
                                text = "Опыт: $mapMastery%",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }

                if (career.demoPrepBonus > 0) {
                    Spacer(Modifier.height(8.dp))
                    Text(
                        text = "Разбор демок активен: +${career.demoPrepBonus} к чтению соперника в этом матче",
                        style = MaterialTheme.typography.bodySmall,
                        color = FlowEmerald
                    )
                }

                Spacer(Modifier.height(12.dp))
                if (!career.weekMatchPlayed) {
                    Button(
                        onClick = onStartMatch,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp)
                            .testTag("start_match_button"),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MajorGold,
                            contentColor = ObsidianBg
                        ),
                        shape = MaterialTheme.shapes.small
                    ) {
                        Icon(Icons.Filled.PlayArrow, contentDescription = null)
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = "НАЧАТЬ МАТЧ НА ПЛАНШЕТЕ (MR12)",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold
                        )
                    }
                } else {
                    Button(
                        onClick = onNextWeek,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp)
                            .testTag("next_week_button"),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = FlowEmerald,
                            contentColor = ObsidianBg
                        ),
                        shape = MaterialTheme.shapes.small
                    ) {
                        Icon(Icons.Filled.FastForward, contentDescription = null)
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = "СЛЕДУЮЩАЯ НЕДЕЛЯ (+$${career.weeklySalary})",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }

        // Psychophysiology Card
        item {
            TacticalCard {
                SectionHeader(
                    title = "Состояние и психология",
                    trailing = if (career.isInFlowState) "ПИК ФОРМЫ" else "НОРМА"
                )
                Spacer(Modifier.height(10.dp))
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    StatProgressRow(
                        label = "Энергия (усталость снижает точность)",
                        value = career.energy,
                        barColor = energyColor(career.energy),
                        suffix = "%"
                    )
                    StatProgressRow(
                        label = "Тильт и стресс (выше 60 — риск провала)",
                        value = career.tilt,
                        barColor = tiltColor(career.tilt),
                        suffix = "%"
                    )
                    StatProgressRow(
                        label = "Игровая форма (78+ и низкий тильт = Поток)",
                        value = career.form,
                        barColor = if (career.form >= 78) FlowEmerald else MajorGold,
                        suffix = "%"
                    )
                    StatProgressRow(
                        label = "Командная химия и доверие тренера (${career.coachTrust}%)",
                        value = career.teamChemistry,
                        barColor = TacticalCyan,
                        suffix = "%"
                    )
                }
            }
        }

        // Quick Weekly Routine Actions
        item {
            SectionHeader(
                title = "Быстрые действия недели",
                trailing = "${career.actionPointsLeft} слот(а)"
            )
        }

        item {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    QuickActionTile(
                        icon = Icons.Filled.TrackChanges,
                        title = "Аим-тренировка",
                        detail = "+2 Аим, -22 эн.",
                        accent = MajorGold,
                        onClick = { onQuickAction(TrainingAction.AIM_LAB) },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("quick_aim_button")
                    )
                    QuickActionTile(
                        icon = Icons.Filled.Videocam,
                        title = "Разбор демок",
                        detail = "+6 к матчу",
                        accent = TacticalCyan,
                        onClick = { onQuickAction(TrainingAction.DEMO_REVIEW) },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("quick_demo_button")
                    )
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    QuickActionTile(
                        icon = Icons.Filled.Nightlight,
                        title = "Сон и отдых",
                        detail = "+30 Эн., -15 Тильт",
                        accent = FlowEmerald,
                        onClick = { onQuickAction(TrainingAction.REST_SLEEP) },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("quick_rest_button")
                    )
                    QuickActionTile(
                        icon = Icons.Filled.Psychology,
                        title = "Психолог ($250)",
                        detail = "-28 Тильт, +Форма",
                        accent = MajorGold,
                        onClick = { onQuickAction(TrainingAction.PSYCHOLOGIST) },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("quick_psych_button")
                    )
                }
            }
        }

        // Career Totals Strip
        item {
            TacticalCard {
                SectionHeader(title = "Статистика карьеры")
                Spacer(Modifier.height(10.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    HudMetricTile("МАТЧИ", "${career.matchesWon}/${career.matchesPlayed}", TacticalCyan, Modifier.weight(1f))
                    HudMetricTile("MVP", "${career.mvpCount}", MajorGold, Modifier.weight(1f))
                    HudMetricTile("КУБКИ", "${career.trophiesCount}", FlowEmerald, Modifier.weight(1f))
                    HudMetricTile("ФАНАТЫ", formatCompact(career.fanbase), MajorGold, Modifier.weight(1f))
                }
                Spacer(Modifier.height(8.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "Зарплата: $${career.weeklySalary}/нед • Контракт: ${career.contractWeeksLeft} нед.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = "ADR: ${"%.1f".format(career.averageAdr)}",
                        style = MaterialTheme.typography.labelSmall,
                        color = TacticalCyan
                    )
                }
            }
        }
    }
}

@Composable
private fun QuickActionTile(
    icon: ImageVector,
    title: String,
    detail: String,
    accent: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    TacticalCard(
        accentColor = accent,
        containerColor = MaterialTheme.colorScheme.surfaceVariant,
        onClick = onClick,
        modifier = modifier.minimumInteractiveComponentSize()
    ) {
        Icon(
            imageVector = icon,
            contentDescription = title,
            tint = accent,
            modifier = Modifier.size(22.dp)
        )
        Spacer(Modifier.height(6.dp))
        Text(
            text = title,
            style = MaterialTheme.typography.titleSmall,
            color = MaterialTheme.colorScheme.onSurface
        )
        Text(
            text = detail,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

fun formatCompact(value: Int): String = when {
    value >= 1_000_000 -> "${"%.1f".format(value / 1_000_000f)}M"
    value >= 1_000 -> "${"%.1f".format(value / 1_000f)}K"
    else -> value.toString()
}
