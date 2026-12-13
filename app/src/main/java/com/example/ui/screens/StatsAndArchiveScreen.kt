package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Restore
import androidx.compose.material.icons.filled.Save
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.local.CareerBackupEntity
import com.example.data.local.CareerEntity
import com.example.data.local.MatchHistoryEntity
import com.example.data.model.GameCatalog
import com.example.domain.GearBonusCalculator
import com.example.ui.components.BroadcastGoldButton
import com.example.ui.components.BroadcastSubTabBar
import com.example.ui.components.HudMetricTile
import com.example.ui.components.PillTag
import com.example.ui.components.SectionHeader
import com.example.ui.components.StatProgressRow
import com.example.ui.components.TacticalCard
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
import kotlin.math.roundToInt

/**
 * PRO SPORTS MANAGER PLAYER STATISTICS, ATTRIBUTE DOSSIER, FORM GRAPH & BACKUPS
 */
@Composable
fun StatsAndArchiveScreen(
    career: CareerEntity,
    matchHistory: List<MatchHistoryEntity>,
    backups: List<CareerBackupEntity>,
    autoSaveEnabled: Boolean,
    onCreateBackup: (String) -> Unit,
    onRestoreBackup: (CareerBackupEntity) -> Unit,
    onDeleteBackup: (Long) -> Unit
) {
    var selectedSubTab by rememberSaveable { mutableIntStateOf(0) }
    val bonuses = GearBonusCalculator.calculate(career)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(GraphiteBg)
            .padding(horizontal = 16.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = "СТАТИСТИКА И ДОСЬЕ",
                fontFamily = DisplayFontFamily,
                fontSize = 22.sp,
                color = TextPrimary
            )
            BroadcastSubTabBar(
                tabs = listOf("Навыки и Профиль", "Форма и Карты", "Сохранения (${backups.size})"),
                selectedIndex = selectedSubTab,
                onSelect = { selectedSubTab = it },
                modifier = Modifier.weight(1f).padding(start = 24.dp)
            )
        }

        when (selectedSubTab) {
            0 -> {
                val kd = if (career.totalDeaths == 0) career.totalKills.toFloat() else career.totalKills.toFloat() / career.totalDeaths
                val winRate = if (career.matchesPlayed == 0) 0 else ((career.matchesWon * 100f) / career.matchesPlayed).roundToInt()

                Column(
                    modifier = Modifier.fillMaxSize(),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    // Career Summary KPI Row
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        HudMetricTile("RATING 2.1", "%.2f".format(career.averageRating), BroadcastGold, Modifier.weight(1f))
                        HudMetricTile("K/D RATIO", "%.2f".format(kd), BroadcastGreen, Modifier.weight(1f))
                        HudMetricTile("ADR", "%.1f".format(career.averageAdr), BroadcastCtBlue, Modifier.weight(1f))
                        HudMetricTile("KAST", "${career.averageKast.roundToInt()}%", TextPrimary, Modifier.weight(1f))
                        HudMetricTile("WINRATE", "$winRate% (${career.matchesPlayed})", BroadcastGold, Modifier.weight(1f))
                        HudMetricTile("MVP / КУБКИ", "${career.mvpCount} / ${career.trophiesCount}", BroadcastGreen, Modifier.weight(1f))
                    }

                    // 3-Column Pro Sports Manager Attribute Breakdown (Mechanical / Tactical / Mental)
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        TacticalCard(accentColor = BroadcastGold, modifier = Modifier.weight(1f).fillMaxHeight()) {
                            SectionHeader("Механика", trailing = "+${bonuses.aimBonus}/${bonuses.reflexBonus} дев.")
                            Spacer(Modifier.height(10.dp))
                            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                StatProgressRow("Aim", (career.aim + bonuses.aimBonus).coerceAtMost(99), barColor = BroadcastGold)
                                StatProgressRow("Reflex", (career.reflex + bonuses.reflexBonus).coerceAtMost(99), barColor = BroadcastGold)
                                StatProgressRow("Crosshair Placement", career.crosshairPlacement, barColor = BroadcastGreen)
                                StatProgressRow("Spray Control", career.sprayControl, barColor = BroadcastGreen)
                                StatProgressRow("Movement", career.movement, barColor = BroadcastCtBlue)
                            }
                        }

                        TacticalCard(accentColor = BroadcastCtBlue, modifier = Modifier.weight(1f).fillMaxHeight()) {
                            SectionHeader("Тактика и IQ")
                            Spacer(Modifier.height(10.dp))
                            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                StatProgressRow("Game Sense", career.gameSense, barColor = BroadcastCtBlue)
                                StatProgressRow("Positioning", career.positioning, barColor = BroadcastCtBlue)
                                StatProgressRow("Utility Usage", career.utility, barColor = BroadcastGreen)
                                StatProgressRow("Потенциал роста", career.potential, barColor = BroadcastGold)
                            }
                        }

                        TacticalCard(accentColor = BroadcastGreen, modifier = Modifier.weight(1f).fillMaxHeight()) {
                            SectionHeader("Ментальность и Физика")
                            Spacer(Modifier.height(10.dp))
                            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                StatProgressRow("Clutch", career.clutch, barColor = BroadcastGold)
                                StatProgressRow("Communication", career.communication, barColor = BroadcastGreen)
                                StatProgressRow("Consistency", career.consistency, barColor = BroadcastGreen)
                                StatProgressRow("Мотивация", career.motivation, barColor = BroadcastCtBlue, suffix = "%")
                                StatProgressRow("Восстановление", career.recoveryRate, barColor = BroadcastGreen, suffix = "%")
                            }
                        }
                    }
                }
            }

            1 -> {
                val mapMastery = career.mapMasteryMap()
                Row(
                    modifier = Modifier.fillMaxSize(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    // Form Bar Chart across last 10 matches (matches Reference Image 1 right-side green form chart!)
                    TacticalCard(modifier = Modifier.weight(0.55f).fillMaxHeight()) {
                        SectionHeader("График формы (Последние 10 матчей)", trailing = "Rating 2.1")
                        Spacer(Modifier.height(12.dp))
                        val recent = matchHistory.take(10).reversed()
                        if (recent.isEmpty()) {
                            Text("Сыграйте хотя бы 1 матч, чтобы построить график формы.", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                        } else {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(150.dp)
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(GraphiteElevated)
                                    .padding(horizontal = 10.dp, vertical = 12.dp),
                                horizontalArrangement = Arrangement.SpaceEvenly,
                                verticalAlignment = Alignment.Bottom
                            ) {
                                recent.forEach { m ->
                                    val hFraction = (m.rating / 1.85f).coerceIn(0.18f, 1f)
                                    val barColor = if (m.rating >= 1.10f) BroadcastGreen else if (m.rating >= 0.92f) BroadcastGold else BroadcastCrimson
                                    Column(
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        verticalArrangement = Arrangement.Bottom,
                                        modifier = Modifier.fillMaxHeight()
                                    ) {
                                        Text(
                                            text = "%.2f".format(m.rating),
                                            fontFamily = MonoFontFamily,
                                            fontSize = 10.sp,
                                            color = barColor
                                        )
                                        Spacer(Modifier.height(3.dp))
                                        Box(
                                            modifier = Modifier
                                                .width(18.dp)
                                                .fillMaxHeight(hFraction * 0.72f)
                                                .clip(RoundedCornerShape(topStart = 4.dp, topEnd = 4.dp))
                                                .background(barColor)
                                        )
                                        Spacer(Modifier.height(3.dp))
                                        Text(m.opponentTag.take(3), fontFamily = MonoFontFamily, fontSize = 9.sp, color = TextMuted)
                                    }
                                }
                            }
                        }
                        Spacer(Modifier.height(12.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            HudMetricTile("ПРИЗОВЫЕ", "$${career.totalPrizeMoney}", BroadcastGold, Modifier.weight(1f))
                            HudMetricTile("РАСХОДЫ", "$${career.totalExpenses}", TextSecondary, Modifier.weight(1f))
                            HudMetricTile("СЕРИЯ FLOW", "${career.flowStreak}", BroadcastGreen, Modifier.weight(1f))
                        }
                    }

                    // 7-Map Familiarity Panel
                    TacticalCard(modifier = Modifier.weight(0.45f).fillMaxHeight()) {
                        SectionHeader("Владение 7 картами пула")
                        Spacer(Modifier.height(10.dp))
                        Column(verticalArrangement = Arrangement.spacedBy(9.dp)) {
                            GameCatalog.maps.forEach { m ->
                                val mastery = mapMastery[m.id] ?: 55
                                StatProgressRow(
                                    label = "${m.name} (${m.themeHint.take(26)}...)",
                                    value = mastery,
                                    barColor = if (mastery >= 72) BroadcastGreen else if (mastery >= 58) BroadcastGold else BroadcastCrimson,
                                    suffix = "%"
                                )
                            }
                        }
                    }
                }
            }

            else -> {
                // Save Snapshots & Restore Manager
                Column(
                    modifier = Modifier.fillMaxSize(),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        PillTag(
                            text = if (autoSaveEnabled) "АВТО-БЭКАПЫ ВКЛЮЧЕНЫ" else "РУЧНОЙ РЕЖИМ БЭКАПОВ",
                            color = if (autoSaveEnabled) BroadcastGreen else BroadcastGold
                        )
                        BroadcastGoldButton(
                            text = "Создать снимок сейчас",
                            onClick = { onCreateBackup("Снимок ${career.formattedDate}") },
                            showArrow = false,
                            modifier = Modifier.testTag("stats_create_backup_button")
                        )
                    }
                    LazyColumn(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        items(backups, key = { it.id }) { b ->
                            TacticalCard {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(b.label, style = MaterialTheme.typography.titleSmall, color = TextPrimary)
                                        Text("${b.nickname} • ${b.teamName} • ${b.dateLabel}", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                                    }
                                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                        Button(
                                            onClick = { onRestoreBackup(b) },
                                            colors = ButtonDefaults.buttonColors(containerColor = BroadcastGold, contentColor = GraphiteBg),
                                            modifier = Modifier.height(40.dp)
                                        ) {
                                            Icon(Icons.Filled.Restore, contentDescription = null, modifier = Modifier.size(16.dp))
                                            Spacer(Modifier.width(4.dp))
                                            Text("Восстановить", fontWeight = FontWeight.Bold)
                                        }
                                        IconButton(onClick = { onDeleteBackup(b.id) }) {
                                            Icon(Icons.Filled.Delete, contentDescription = "Удалить", tint = BroadcastCrimson)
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
}
