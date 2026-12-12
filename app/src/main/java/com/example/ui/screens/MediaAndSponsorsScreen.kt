package com.example.ui.screens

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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.LiveTv
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.local.CareerEntity
import com.example.data.model.EquipmentCategory
import com.example.data.model.EquipmentItem
import com.example.data.model.GameCatalog
import com.example.data.model.SponsorBlueprint
import com.example.domain.GearBonusCalculator
import com.example.ui.components.HudMetricTile
import com.example.ui.components.PillTag
import com.example.ui.components.SectionHeader
import com.example.ui.components.TacticalCard
import com.example.ui.components.formatCompact
import com.example.ui.theme.EsportsTeal
import com.example.ui.theme.FlowEmerald
import com.example.ui.theme.MajorGold
import com.example.ui.theme.MonoFontFamily
import com.example.ui.theme.ObsidianBg
import com.example.ui.theme.TerrorRed
import com.example.viewmodel.StreamOption

@Composable
fun MediaAndSponsorsScreen(
    career: CareerEntity,
    onBuyEquipment: (EquipmentItem) -> Unit,
    onRunStream: (StreamOption) -> Unit,
    onSignSponsor: (SponsorBlueprint) -> Unit
) {
    var selectedCategory by rememberSaveable { mutableStateOf<EquipmentCategory?>(null) }
    val bonuses = GearBonusCalculator.calculate(career)
    val ownedSet = career.ownedEquipmentSet()
    val activeSponsor = GameCatalog.sponsors.find { it.id == career.activeSponsorId }
    val visibleItems = if (selectedCategory == null) {
        GameCatalog.equipmentCatalog
    } else {
        GameCatalog.equipmentCatalog.filter { it.category == selectedCategory }
    }

    // 2-Column Landscape Economy & Equipment + Streams/Sponsors
    Row(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 14.dp, vertical = 10.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // LEFT PANE (56%): Personal Economy + Pro Equipment & Programs Shop
        LazyColumn(
            modifier = Modifier
                .weight(0.56f)
                .fillMaxHeight(),
            verticalArrangement = Arrangement.spacedBy(10.dp),
            contentPadding = PaddingValues(bottom = 10.dp)
        ) {
            item {
                Surface(
                    shape = MaterialTheme.shapes.medium,
                    color = MaterialTheme.colorScheme.surface
                ) {
                    Box(modifier = Modifier.fillMaxWidth()) {
                        Image(
                            painter = painterResource(id = R.drawable.img_gear_banner_1797098871867),
                            contentDescription = "Игровой сетап и периферия",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(106.dp)
                                .clip(MaterialTheme.shapes.medium)
                        )
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(106.dp)
                                .background(
                                    Brush.horizontalGradient(
                                        listOf(ObsidianBg.copy(alpha = 0.90f), ObsidianBg.copy(alpha = 0.45f))
                                    )
                                )
                        )
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(12.dp)
                        ) {
                            Text("ЛИЧНАЯ ЭКОНОМИКА И СЕТАП", style = MaterialTheme.typography.titleMedium, color = EsportsTeal)
                            Spacer(Modifier.height(6.dp))
                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                HudMetricTile("БАЛАНС", "$${career.money}", MajorGold, Modifier.weight(1.1f))
                                HudMetricTile("ПРИЗОВЫЕ", "$${career.totalPrizeMoney}", FlowEmerald, Modifier.weight(1f))
                                HudMetricTile("РАСХОДЫ", "$${career.totalExpenses}", TerrorRed, Modifier.weight(1f))
                                HudMetricTile("XP БОНУС", "+${bonuses.xpBonusPct}%", EsportsTeal, Modifier.weight(0.9f))
                            }
                        }
                    }
                }
            }

            item {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    item {
                        FilterChip(
                            selected = selectedCategory == null,
                            onClick = { selectedCategory = null },
                            label = { Text("Все", style = MaterialTheme.typography.labelSmall) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                                selectedLabelColor = EsportsTeal
                            )
                        )
                    }
                    items(EquipmentCategory.entries) { cat ->
                        FilterChip(
                            selected = selectedCategory == cat,
                            onClick = { selectedCategory = cat },
                            label = { Text(cat.title, style = MaterialTheme.typography.labelSmall) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                                selectedLabelColor = EsportsTeal
                            )
                        )
                    }
                }
            }

            items(visibleItems, key = { it.id }) { item ->
                val owned = item.id in ownedSet
                val isBest = bonuses.activeByCategory[item.category]?.id == item.id
                val canAfford = career.money >= item.price
                TacticalCard(accentColor = if (isBest) FlowEmerald else if (owned) EsportsTeal else null) {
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
                                Text(item.name, style = MaterialTheme.typography.titleSmall)
                                PillTag(item.tierLabel, MajorGold)
                            }
                            Text(
                                item.description,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            val stats = buildList {
                                if (item.aimBonus > 0) add("+${item.aimBonus} Aim")
                                if (item.reflexBonus > 0) add("+${item.reflexBonus} Reflex")
                                if (item.xpBonusPct > 0) add("+${item.xpBonusPct}% XP")
                                if (item.energyRecoveryBonus > 0) add("+${item.energyRecoveryBonus} Восст.")
                                if (item.moraleResistBonus > 0) add("+${item.moraleResistBonus} Анти-тильт")
                                if (item.streamIncomeBonus > 0) add("+$${item.streamIncomeBonus} Стрим")
                            }.joinToString(" • ")
                            if (stats.isNotEmpty()) {
                                Text(stats, style = MaterialTheme.typography.labelSmall, color = FlowEmerald)
                            }
                        }
                        Spacer(Modifier.width(8.dp))
                        if (owned) {
                            PillTag(if (isBest) "АКТИВНО" else "КУПЛЕНО", FlowEmerald)
                        } else {
                            Button(
                                onClick = { onBuyEquipment(item) },
                                enabled = canAfford,
                                colors = ButtonDefaults.buttonColors(containerColor = MajorGold, contentColor = ObsidianBg),
                                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .testTag("buy_gear_${item.id}")
                            ) {
                                Text("$${item.price}", fontFamily = MonoFontFamily, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }
        }

        // RIGHT PANE (44%): Streams & Personal Sponsors
        LazyColumn(
            modifier = Modifier
                .weight(0.44f)
                .fillMaxHeight(),
            verticalArrangement = Arrangement.spacedBy(10.dp),
            contentPadding = PaddingValues(bottom = 10.dp)
        ) {
            item {
                TacticalCard(accentColor = EsportsTeal) {
                    SectionHeader("Стримы и медиа", "Фанаты ${formatCompact(career.fanbase)}")
                    if (activeSponsor != null && career.sponsorWeeksLeft > 0) {
                        Spacer(Modifier.height(4.dp))
                        Text(
                            "Спонсор: ${activeSponsor.brandName} (+$${activeSponsor.weeklyPayout}/нед, ещё ${career.sponsorWeeksLeft} нед.)",
                            style = MaterialTheme.typography.bodySmall,
                            color = FlowEmerald
                        )
                    }
                }
            }

            items(StreamOption.entries, key = { it.name }) { opt ->
                TacticalCard(
                    accentColor = EsportsTeal,
                    onClick = { onRunStream(opt) },
                    modifier = Modifier.testTag("stream_${opt.name.lowercase()}")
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
                                Icon(Icons.Filled.LiveTv, contentDescription = null, tint = TerrorRed, modifier = Modifier.size(16.dp))
                                Text(opt.title, style = MaterialTheme.typography.titleSmall)
                            }
                            Text(opt.subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        PillTag("-${opt.energyCost} ЭН", EsportsTeal)
                    }
                }
            }

            item {
                SectionHeader("Личные спонсоры")
            }

            items(GameCatalog.sponsors, key = { it.id }) { sponsor ->
                val isCurrent = career.activeSponsorId == sponsor.id && career.sponsorWeeksLeft > 0
                val eligible = career.fanbase >= sponsor.minFans && career.averageRating >= sponsor.minRating
                TacticalCard(accentColor = if (isCurrent) FlowEmerald else if (eligible) MajorGold else null) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("${sponsor.brandName} • ${sponsor.category}", style = MaterialTheme.typography.titleSmall)
                            Text(
                                "Нужно: ${formatCompact(sponsor.minFans)} фан. • Rating ${"%.2f".format(sponsor.minRating)}+",
                                style = MaterialTheme.typography.labelSmall,
                                color = if (eligible) FlowEmerald else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        if (isCurrent) {
                            PillTag("АКТИВЕН", FlowEmerald)
                        } else {
                            Button(
                                onClick = { onSignSponsor(sponsor) },
                                enabled = eligible,
                                colors = ButtonDefaults.buttonColors(containerColor = MajorGold, contentColor = ObsidianBg),
                                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .testTag("sign_sponsor_${sponsor.id}")
                            ) {
                                Text("+$${sponsor.weeklyPayout}", fontFamily = MonoFontFamily, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }
        }
    }
}
