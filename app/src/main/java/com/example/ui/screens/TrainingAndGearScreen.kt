package com.example.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.local.CareerEntity
import com.example.data.model.EquipmentCategory
import com.example.data.model.EquipmentItem
import com.example.data.model.GameCatalog
import com.example.domain.GearBonusCalculator
import com.example.ui.components.HudMetricTile
import com.example.ui.components.PillTag
import com.example.ui.components.SectionHeader
import com.example.ui.components.StatProgressRow
import com.example.ui.components.TacticalCard
import com.example.ui.theme.FlowEmerald
import com.example.ui.theme.MajorGold
import com.example.ui.theme.MonoFontFamily
import com.example.ui.theme.ObsidianBg
import com.example.ui.theme.TacticalCyan
import com.example.viewmodel.TrainingAction

@Composable
fun TrainingAndGearScreen(
    career: CareerEntity,
    onPerformTraining: (TrainingAction) -> Unit,
    onBuyEquipment: (EquipmentItem) -> Unit
) {
    var subTab by rememberSaveable { mutableIntStateOf(0) }
    val bonuses = GearBonusCalculator.calculate(career)
    val ownedSet = career.ownedEquipmentSet()
    val mapMastery = career.mapMasteryMap()

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                FilterChip(
                    selected = subTab == 0,
                    onClick = { subTab = 0 },
                    label = { Text("Тренировки и Карты") },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                        selectedLabelColor = MajorGold
                    ),
                    modifier = Modifier
                        .weight(1f)
                        .minimumInteractiveComponentSize()
                        .testTag("subtab_training")
                )
                FilterChip(
                    selected = subTab == 1,
                    onClick = { subTab = 1 },
                    label = { Text("Девайсы и ПК ($${career.money})") },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = MaterialTheme.colorScheme.secondaryContainer,
                        selectedLabelColor = TacticalCyan
                    ),
                    modifier = Modifier
                        .weight(1f)
                        .minimumInteractiveComponentSize()
                        .testTag("subtab_gear")
                )
            }
        }

        if (subTab == 0) {
            // Core 6 Skills
            item {
                TacticalCard {
                    SectionHeader(
                        title = "Атрибуты игрока",
                        trailing = "Слоты: ${career.actionPointsLeft}/3"
                    )
                    Spacer(Modifier.height(10.dp))
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        StatProgressRow(
                            label = "Аим (Стрельба)" + if (bonuses.aimBonus > 0) " (+${bonuses.aimBonus} девайсы)" else "",
                            value = (career.aim + bonuses.aimBonus).coerceAtMost(99),
                            barColor = MajorGold
                        )
                        StatProgressRow(
                            label = "Реакция" + if (bonuses.reflexBonus > 0) " (+${bonuses.reflexBonus} Гц/мышь)" else "",
                            value = (career.reflex + bonuses.reflexBonus).coerceAtMost(99),
                            barColor = TacticalCyan
                        )
                        StatProgressRow("Геймсенс (Чтение игры)", career.gameSense, barColor = FlowEmerald)
                        StatProgressRow("Гранаты и раскидки", career.utility, barColor = TacticalCyan)
                        StatProgressRow("Клатч и хладнокровие", career.clutch, barColor = MajorGold)
                        StatProgressRow("Командная игра", career.teamplay, barColor = FlowEmerald)
                    }
                }
            }

            item {
                SectionHeader(title = "Недельные тренировки", trailing = "Энергия ${career.energy}%")
            }

            items(TrainingAction.entries, key = { it.name }) { action ->
                val accent = when (action) {
                    TrainingAction.REST_SLEEP -> FlowEmerald
                    TrainingAction.PSYCHOLOGIST -> MajorGold
                    TrainingAction.DEMO_REVIEW -> TacticalCyan
                    else -> MajorGold
                }
                TacticalCard(
                    accentColor = accent,
                    onClick = { onPerformTraining(action) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("train_${action.name.lowercase()}")
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = action.title,
                                style = MaterialTheme.typography.titleSmall,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Spacer(Modifier.height(2.dp))
                            Text(
                                text = action.subtitle,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Spacer(Modifier.width(8.dp))
                        val costLabel = when {
                            action.moneyCost > 0 -> "$${action.moneyCost}"
                            action.energyCost > 0 -> "-${action.energyCost} ЭН"
                            else -> "ВОССТ."
                        }
                        PillTag(text = costLabel, color = accent)
                    }
                }
            }

            // 7-Map Pool Mastery
            item {
                TacticalCard {
                    SectionHeader(title = "Пул из 7 турнирных карт")
                    Spacer(Modifier.height(10.dp))
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        GameCatalog.maps.forEach { map ->
                            val mastery = mapMastery[map.id] ?: 55
                            val isNext = map.id == career.nextMapId
                            StatProgressRow(
                                label = if (isNext) "${map.name} (СЛЕДУЮЩИЙ МАТЧ)" else map.name,
                                value = mastery,
                                barColor = if (isNext) MajorGold else TacticalCyan,
                                suffix = "%"
                            )
                        }
                    }
                }
            }
        } else {
            // Gear Bonus Summary
            item {
                TacticalCard(accentColor = TacticalCyan) {
                    SectionHeader(title = "Бонусы текущего сетапа", trailing = "$${career.money}")
                    Spacer(Modifier.height(10.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        HudMetricTile("АИМ", "+${bonuses.aimBonus}", MajorGold, Modifier.weight(1f))
                        HudMetricTile("РЕАКЦ", "+${bonuses.reflexBonus}", TacticalCyan, Modifier.weight(1f))
                        HudMetricTile("ОТДЫХ", "+${bonuses.energyRecoveryBonus}", FlowEmerald, Modifier.weight(1f))
                        HudMetricTile("СТРИМ", "+$${bonuses.streamIncomeBonus}", MajorGold, Modifier.weight(1f))
                    }
                }
            }

            EquipmentCategory.entries.forEach { category ->
                item {
                    SectionHeader(title = category.title)
                }
                val itemsInCat = GameCatalog.equipmentCatalog.filter { it.category == category }
                items(itemsInCat, key = { it.id }) { item ->
                    val owned = item.id in ownedSet
                    val isActiveBest = bonuses.activeByCategory[category]?.id == item.id
                    val canAfford = career.money >= item.price
                    TacticalCard(
                        accentColor = when {
                            isActiveBest -> FlowEmerald
                            owned -> TacticalCyan
                            else -> null
                        }
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Text(
                                        text = item.name,
                                        style = MaterialTheme.typography.titleSmall,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    PillTag(text = item.tierLabel, color = MajorGold)
                                }
                                Spacer(Modifier.height(3.dp))
                                Text(
                                    text = item.description,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                val bonusText = buildList {
                                    if (item.aimBonus > 0) add("+${item.aimBonus} Аим")
                                    if (item.reflexBonus > 0) add("+${item.reflexBonus} Реакция")
                                    if (item.energyRecoveryBonus > 0) add("+${item.energyRecoveryBonus} Восст.")
                                    if (item.tiltResistBonus > 0) add("+${item.tiltResistBonus} Анти-тильт")
                                    if (item.streamIncomeBonus > 0) add("+$${item.streamIncomeBonus} Стрим")
                                }.joinToString(" • ")
                                if (bonusText.isNotEmpty()) {
                                    Spacer(Modifier.height(4.dp))
                                    Text(
                                        text = bonusText,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = FlowEmerald
                                    )
                                }
                            }
                            Spacer(Modifier.width(10.dp))
                            if (owned) {
                                PillTag(
                                    text = if (isActiveBest) "АКТИВНО" else "КУПЛЕНО",
                                    color = FlowEmerald
                                )
                            } else {
                                Button(
                                    onClick = { onBuyEquipment(item) },
                                    enabled = canAfford,
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = MajorGold,
                                        contentColor = ObsidianBg
                                    ),
                                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                                    modifier = Modifier
                                        .minimumInteractiveComponentSize()
                                        .testTag("buy_gear_${item.id}")
                                ) {
                                    Text(
                                        text = "$${item.price}",
                                        fontFamily = MonoFontFamily,
                                        fontWeight = FontWeight.Bold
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
