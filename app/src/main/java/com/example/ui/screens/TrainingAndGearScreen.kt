package com.example.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.data.local.CareerEntity
import com.example.data.local.TrainingLogEntity
import com.example.data.model.GameCatalog
import com.example.data.model.TrainingIntensity
import com.example.data.model.TrainingType
import com.example.domain.GearBonusCalculator
import com.example.ui.components.PillTag
import com.example.ui.components.SectionHeader
import com.example.ui.components.StatProgressRow
import com.example.ui.components.TacticalCard
import com.example.ui.theme.EsportsTeal
import com.example.ui.theme.FlowEmerald
import com.example.ui.theme.MajorGold
import com.example.ui.theme.TerrorRed
import kotlin.math.roundToInt

@Composable
fun TrainingAndGearScreen(
    career: CareerEntity,
    trainingLogs: List<TrainingLogEntity>,
    onPerformTraining: (TrainingType, TrainingIntensity) -> Unit
) {
    var intensity by rememberSaveable { mutableStateOf(TrainingIntensity.BALANCED) }
    val bonuses = GearBonusCalculator.calculate(career)
    val xpMap = career.skillXpMap()
    val mapMastery = career.mapMasteryMap()

    // 2-Pane Landscape Layout: Left = 11 Core Attributes + Map Pool, Right = 8 Trainings + Intensity + Log
    Row(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 14.dp, vertical = 10.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // LEFT PANE (42%): 11 CS2 Attributes & Gradual XP + Map Pool
        LazyColumn(
            modifier = Modifier
                .weight(0.42f)
                .fillMaxHeight(),
            verticalArrangement = Arrangement.spacedBy(10.dp),
            contentPadding = PaddingValues(bottom = 10.dp)
        ) {
            item {
                TacticalCard(accentColor = EsportsTeal) {
                    SectionHeader(
                        title = "11 характеристик CS2",
                        trailing = "OVR ${career.overallSkill} • ПОТ ${career.potential}"
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = "Постепенный рост через XP (100% XP = +1 очко) • Бонус программ: +${bonuses.xpBonusPct}% XP",
                        style = MaterialTheme.typography.labelSmall,
                        color = FlowEmerald
                    )
                    Spacer(Modifier.height(8.dp))
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        val rows = listOf(
                            Triple("Aim (+${bonuses.aimBonus} дев.)", (career.aim + bonuses.aimBonus).coerceAtMost(99), "aim" to EsportsTeal),
                            Triple("Reflex (+${bonuses.reflexBonus} дев.)", (career.reflex + bonuses.reflexBonus).coerceAtMost(99), "reflex" to EsportsTeal),
                            Triple("Crosshair Placement", career.crosshairPlacement, "crosshairPlacement" to FlowEmerald),
                            Triple("Spray Control", career.sprayControl, "sprayControl" to FlowEmerald),
                            Triple("Movement", career.movement, "movement" to EsportsTeal),
                            Triple("Game Sense", career.gameSense, "gameSense" to MajorGold),
                            Triple("Positioning", career.positioning, "positioning" to MajorGold),
                            Triple("Clutch", career.clutch, "clutch" to MajorGold),
                            Triple("Utility Usage", career.utility, "utilityUsage" to EsportsTeal),
                            Triple("Communication", career.communication, "communication" to FlowEmerald),
                            Triple("Consistency", career.consistency, "consistency" to FlowEmerald)
                        )
                        rows.forEach { (label, value, meta) ->
                            val xp = xpMap[meta.first] ?: 0
                            StatProgressRow(
                                label = "$label  [$xp% XP]",
                                value = value,
                                barColor = meta.second
                            )
                        }
                    }
                }
            }

            item {
                TacticalCard {
                    SectionHeader(title = "Мастерство 7 карт CS2")
                    Spacer(Modifier.height(8.dp))
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        GameCatalog.maps.forEach { map ->
                            val mastery = mapMastery[map.id] ?: 55
                            val isNext = map.id == career.nextMapId
                            StatProgressRow(
                                label = if (isNext) "${map.name} (СЛЕДУЮЩИЙ МАТЧ)" else map.name,
                                value = mastery,
                                barColor = if (isNext) MajorGold else EsportsTeal,
                                suffix = "%"
                            )
                        }
                    }
                }
            }
        }

        // RIGHT PANE (58%): Intensity Selector + 8 Trainings + Recovery + Log
        LazyColumn(
            modifier = Modifier
                .weight(0.58f)
                .fillMaxHeight(),
            verticalArrangement = Arrangement.spacedBy(10.dp),
            contentPadding = PaddingValues(bottom = 10.dp)
        ) {
            item {
                TacticalCard {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Интенсивность тренировок", style = MaterialTheme.typography.titleSmall, color = EsportsTeal)
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            PillTag("СЛОТЫ: ${career.actionPointsLeft}/3", EsportsTeal)
                            PillTag("ЭНЕРГИЯ: ${career.energy}%", if (career.energy < 30) TerrorRed else FlowEmerald)
                        }
                    }
                    Spacer(Modifier.height(6.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        TrainingIntensity.entries.forEach { itemInt ->
                            val selected = itemInt == intensity
                            FilterChip(
                                selected = selected,
                                onClick = { intensity = itemInt },
                                label = { Text(itemInt.title, style = MaterialTheme.typography.labelSmall) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                                    selectedLabelColor = EsportsTeal
                                ),
                                modifier = Modifier
                                    .weight(1f)
                                    .minimumInteractiveComponentSize()
                                    .testTag("intensity_${itemInt.name.lowercase()}")
                            )
                        }
                    }
                    Text(
                        text = intensity.hint,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            // 2-Column Grid of all 8 Trainings + 2 Recovery Sessions
            val pairs = TrainingType.entries.chunked(2)
            items(pairs) { pair ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    pair.forEach { training ->
                        val fatigueCost = (training.baseFatigue * intensity.fatigueMult).roundToInt()
                        val accent = when {
                            training == TrainingType.REST_RECOVERY -> FlowEmerald
                            training == TrainingType.SPORTS_PSYCHOLOGIST -> MajorGold
                            training.cost > 0 -> MajorGold
                            else -> EsportsTeal
                        }
                        TacticalCard(
                            accentColor = accent,
                            onClick = { onPerformTraining(training, intensity) },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("train_${training.name.lowercase()}")
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = training.title,
                                    style = MaterialTheme.typography.titleSmall,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    modifier = Modifier.weight(1f)
                                )
                                val badgeText = when {
                                    training.cost > 0 -> "$${training.cost}"
                                    fatigueCost > 0 -> "-$fatigueCost ЭН"
                                    else -> "ОТДЫХ"
                                }
                                PillTag(text = badgeText, color = accent)
                            }
                            Spacer(Modifier.height(3.dp))
                            Text(
                                text = training.subtitle,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 2
                            )
                        }
                    }
                    if (pair.size == 1) {
                        Spacer(Modifier.weight(1f))
                    }
                }
            }

            if (trainingLogs.isNotEmpty()) {
                item {
                    TacticalCard {
                        SectionHeader(title = "Журнал тренировок", trailing = "${trainingLogs.size} записей")
                        Spacer(Modifier.height(6.dp))
                        trainingLogs.take(5).forEach { log ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 2.dp),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    "${log.trainingTitle} (${log.intensityTitle})",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    log.summary,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = FlowEmerald
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
