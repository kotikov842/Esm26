package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.local.CareerEntity
import com.example.data.model.GraphicsQuality
import com.example.data.roster.RosterDatabaseSnapshot
import com.example.domain.MatchViewMode
import com.example.ui.components.HudMetricTile
import com.example.ui.components.OrgCrestBadge
import com.example.ui.components.PillTag
import com.example.ui.components.ProAvatarBadge
import com.example.ui.components.TacticalCard
import com.example.ui.components.TierBadge
import com.example.ui.theme.EsportsTeal
import com.example.ui.theme.FlowEmerald
import com.example.ui.theme.MajorGold
import com.example.ui.theme.MonoFontFamily
import com.example.ui.theme.ObsidianBg
import com.example.ui.theme.TerrorRed
import com.example.viewmodel.AppSettings

@Composable
private fun SubScreenTopBar(
    title: String,
    subtitle: String,
    onBack: () -> Unit,
    trailing: @Composable () -> Unit = {}
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(bottom = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            IconButton(
                onClick = onBack,
                modifier = Modifier.testTag("subscreen_back_button")
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = "Назад в меню",
                    tint = EsportsTeal
                )
            }
            Column {
                Text(text = title, style = MaterialTheme.typography.headlineSmall)
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
        trailing()
    }
}

@Composable
fun LoadCareerScreen(
    careers: List<CareerEntity>,
    onOpenCareer: (Long) -> Unit,
    onDeleteCareer: (Long) -> Unit,
    onNewCareer: () -> Unit,
    onBack: () -> Unit
) {
    BackHandler { onBack() }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .safeDrawingPadding()
            .padding(horizontal = 20.dp, vertical = 12.dp)
    ) {
        SubScreenTopBar(
            title = "ЗАГРУЗКА КАРЬЕРЫ",
            subtitle = "Локальные слоты сохранения на устройстве (Room SQLite)",
            onBack = onBack,
            trailing = {
                Button(
                    onClick = onNewCareer,
                    colors = ButtonDefaults.buttonColors(containerColor = EsportsTeal, contentColor = ObsidianBg),
                    modifier = Modifier.minimumInteractiveComponentSize()
                ) {
                    Text("Новая карьера", fontWeight = FontWeight.Bold)
                }
            }
        )

        if (careers.isEmpty()) {
            TacticalCard(modifier = Modifier.fillMaxWidth()) {
                Text("Нет сохранённых карьер", style = MaterialTheme.typography.titleMedium)
                Spacer(Modifier.height(4.dp))
                Text(
                    "Нажми «Новая карьера», чтобы создать первого игрока CS2.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        } else {
            LazyVerticalGrid(
                columns = GridCells.Fixed(2),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.fillMaxSize()
            ) {
                items(careers, key = { it.id }) { career ->
                    TacticalCard(
                        accentColor = EsportsTeal,
                        onClick = { onOpenCareer(career.id) },
                        modifier = Modifier.testTag("load_slot_${career.id}")
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            ProAvatarBadge(avatarIndex = career.avatarIndex, size = 48.dp)
                            Column(modifier = Modifier.weight(1f)) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Text(career.nickname, style = MaterialTheme.typography.titleMedium)
                                    TierBadge(tierLevel = career.teamTierLevel)
                                }
                                Text(
                                    "${career.teamName} • ${career.formattedDate}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Text(
                                    "OVR ${career.overallSkill} • Rating ${"%.2f".format(career.averageRating)} • $${career.money}",
                                    fontFamily = MonoFontFamily,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = FlowEmerald
                                )
                            }
                            IconButton(onClick = { onDeleteCareer(career.id) }) {
                                Icon(Icons.Filled.Delete, contentDescription = "Удалить", tint = TerrorRed)
                            }
                        }
                        Spacer(Modifier.height(8.dp))
                        Button(
                            onClick = { onOpenCareer(career.id) },
                            colors = ButtonDefaults.buttonColors(containerColor = EsportsTeal, contentColor = ObsidianBg),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(42.dp)
                        ) {
                            Icon(Icons.Filled.PlayArrow, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Загрузить", fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun DatabaseScreen(
    rosterDb: RosterDatabaseSnapshot,
    onRefreshDatabase: () -> Unit,
    onBack: () -> Unit
) {
    BackHandler { onBack() }
    var selectedTeamId by rememberSaveable { mutableStateOf(rosterDb.teams.firstOrNull()?.teamId ?: "") }
    val selectedTeam = remember(rosterDb, selectedTeamId) {
        rosterDb.teams.find { it.teamId == selectedTeamId } ?: rosterDb.teams.firstOrNull()
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .safeDrawingPadding()
            .padding(horizontal = 20.dp, vertical = 10.dp)
    ) {
        SubScreenTopBar(
            title = "БАЗА КОМАНД И ИГРОКОВ CS2",
            subtitle = "${rosterDb.teams.size} организаций • Актуальность: ${rosterDb.databaseUpdatedAt}",
            onBack = onBack,
            trailing = {
                OutlinedButton(
                    onClick = onRefreshDatabase,
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .testTag("refresh_database_button")
                ) {
                    Icon(Icons.Filled.Refresh, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Обновить базу")
                }
            }
        )

        // Landscape Master-Detail Split
        Row(
            modifier = Modifier.fillMaxSize(),
            horizontalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Left Pane: Team Selector List
            LazyColumn(
                modifier = Modifier
                    .weight(0.38f)
                    .fillMaxHeight(),
                verticalArrangement = Arrangement.spacedBy(8.dp),
                contentPadding = PaddingValues(bottom = 12.dp)
            ) {
                items(rosterDb.teams, key = { it.teamId }) { team ->
                    val active = team.teamId == selectedTeam?.teamId
                    TacticalCard(
                        accentColor = if (active) EsportsTeal else null,
                        containerColor = if (active) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f) else MaterialTheme.colorScheme.surface,
                        onClick = { selectedTeamId = team.teamId },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("db_team_${team.teamId}")
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            OrgCrestBadge(
                                tag = team.tag,
                                primaryHex = team.primaryColorHex,
                                secondaryHex = team.secondaryColorHex,
                                size = 38.dp
                            )
                            Column(modifier = Modifier.weight(1f)) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Text(
                                        text = team.name,
                                        style = MaterialTheme.typography.titleSmall,
                                        color = if (active) EsportsTeal else MaterialTheme.colorScheme.onSurface
                                    )
                                    if (team.isFictional) {
                                        PillTag("ИГРОВАЯ", MajorGold)
                                    }
                                }
                                Text(
                                    text = "#${team.worldRank} • ${team.region} • OVR ${team.averageRating}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            TierBadge(tierLevel = team.tier.level)
                        }
                    }
                }
            }

            // Right Pane: Detailed Roster Inspector
            if (selectedTeam != null) {
                LazyColumn(
                    modifier = Modifier
                        .weight(0.62f)
                        .fillMaxHeight(),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    contentPadding = PaddingValues(bottom = 12.dp)
                ) {
                    item {
                        TacticalCard(accentColor = EsportsTeal) {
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
                                    OrgCrestBadge(
                                        tag = selectedTeam.tag,
                                        primaryHex = selectedTeam.primaryColorHex,
                                        secondaryHex = selectedTeam.secondaryColorHex,
                                        size = 48.dp
                                    )
                                    Column {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                                        ) {
                                            Text(selectedTeam.name, style = MaterialTheme.typography.headlineSmall)
                                            PillTag(
                                                text = if (selectedTeam.isFictional) "ИГРОВАЯ ОРГАНИЗАЦИЯ" else "РЕАЛЬНАЯ CS2",
                                                color = if (selectedTeam.isFictional) MajorGold else FlowEmerald
                                            )
                                        }
                                        Text(
                                            "${selectedTeam.country} (${selectedTeam.region}) • #${selectedTeam.worldRank} • Тренер: ${selectedTeam.coachName} (${selectedTeam.coachCountry})",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                                Column(horizontalAlignment = Alignment.End) {
                                    TierBadge(tierLevel = selectedTeam.tier.level)
                                    Spacer(Modifier.height(4.dp))
                                    Text(
                                        "Состав от ${selectedTeam.rosterUpdatedAt}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = FlowEmerald
                                    )
                                }
                            }
                        }
                    }

                    items(selectedTeam.players, key = { it.nickname }) { p ->
                        TacticalCard {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        Text(p.nickname, style = MaterialTheme.typography.titleMedium)
                                        PillTag(text = p.role.shortTag, color = EsportsTeal)
                                        Text(
                                            text = p.country,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                    Text(
                                        text = p.fullName,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    HudMetricTile("AIM", "${p.aim}", EsportsTeal)
                                    HudMetricTile("RFLX", "${p.reflex}", FlowEmerald)
                                    HudMetricTile("IQ", "${p.gameSense}", MajorGold)
                                    HudMetricTile("OVR", "${p.overall}", MajorGold)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun SettingsScreen(
    settings: AppSettings,
    onUpdateSettings: ((AppSettings) -> AppSettings) -> Unit,
    onTestEndpointRefresh: (String) -> Unit,
    onBack: () -> Unit
) {
    BackHandler { onBack() }
    var endpointDraft by rememberSaveable { mutableStateOf(settings.rosterEndpointUrl) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .safeDrawingPadding()
            .padding(horizontal = 20.dp, vertical = 12.dp)
    ) {
        SubScreenTopBar(
            title = "НАСТРОЙКИ",
            subtitle = "Режим матчей, автосохранение и источник базы составов",
            onBack = onBack
        )

        Row(
            modifier = Modifier.fillMaxSize(),
            horizontalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            TacticalCard(modifier = Modifier.weight(1f)) {
                Text("Качество 3D-графики (OpenGL ES 3.0)", style = MaterialTheme.typography.titleSmall, color = EsportsTeal)
                Spacer(Modifier.height(6.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    GraphicsQuality.entries.forEach { quality ->
                        FilterChip(
                            selected = settings.graphicsQuality == quality,
                            onClick = { onUpdateSettings { it.copy(graphicsQuality = quality) } },
                            label = { Text(quality.title) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                                selectedLabelColor = EsportsTeal
                            ),
                            modifier = Modifier
                                .weight(1f)
                                .minimumInteractiveComponentSize()
                                .testTag("settings_3d_${quality.name.lowercase()}")
                        )
                    }
                }
                Text(
                    text = settings.graphicsQuality.subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                Spacer(Modifier.height(12.dp))
                Text("Запасной режим тактического планшета", style = MaterialTheme.typography.titleSmall, color = MajorGold)
                Spacer(Modifier.height(6.dp))
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    MatchViewMode.entries.forEach { mode ->
                        FilterChip(
                            selected = settings.defaultMatchMode == mode,
                            onClick = { onUpdateSettings { it.copy(defaultMatchMode = mode) } },
                            label = { Text("${mode.title} — ${mode.subtitle}") },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                                selectedLabelColor = EsportsTeal
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .minimumInteractiveComponentSize()
                        )
                    }
                }
            }

            TacticalCard(modifier = Modifier.weight(1f)) {
                Text("Сохранения и база составов", style = MaterialTheme.typography.titleSmall, color = FlowEmerald)
                Spacer(Modifier.height(8.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Авто-бэкапы каждые 4 недели", style = MaterialTheme.typography.bodyMedium)
                    Switch(
                        checked = settings.autoSaveEnabled,
                        onCheckedChange = { checked -> onUpdateSettings { it.copy(autoSaveEnabled = checked) } }
                    )
                }
                Spacer(Modifier.height(6.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Подробная телеметрия KAST / ADR", style = MaterialTheme.typography.bodyMedium)
                    Switch(
                        checked = settings.showDetailedTelemetry,
                        onCheckedChange = { checked -> onUpdateSettings { it.copy(showDetailedTelemetry = checked) } }
                    )
                }
                Spacer(Modifier.height(10.dp))
                OutlinedTextField(
                    value = endpointDraft,
                    onValueChange = {
                        endpointDraft = it
                        onUpdateSettings { s -> s.copy(rosterEndpointUrl = it) }
                    },
                    label = { Text("JSON URL базы составов (необязательно)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(Modifier.height(8.dp))
                Button(
                    onClick = { onTestEndpointRefresh(endpointDraft) },
                    colors = ButtonDefaults.buttonColors(containerColor = EsportsTeal, contentColor = ObsidianBg),
                    modifier = Modifier.minimumInteractiveComponentSize()
                ) {
                    Text("Проверить / обновить базу", fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@Composable
fun CreditsScreen(onBack: () -> Unit) {
    BackHandler { onBack() }
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .safeDrawingPadding()
            .padding(horizontal = 20.dp, vertical = 12.dp)
    ) {
        SubScreenTopBar(
            title = "О ПРОЕКТЕ / CREDITS",
            subtitle = "ProCircuit 26 — CS2 Pro Career Simulator",
            onBack = onBack
        )
        Row(
            modifier = Modifier.fillMaxSize(),
            horizontalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            TacticalCard(accentColor = EsportsTeal, modifier = Modifier.weight(1f)) {
                Text("Архитектура и геймплей", style = MaterialTheme.typography.titleMedium, color = EsportsTeal)
                Spacer(Modifier.height(8.dp))
                Text(
                    "• Горизонтальный Landscape интерфейс (16:9, 19.5:9, 20:9)\n" +
                        "• 11 игровых характеристик и постепенная система XP\n" +
                        "• 3 режима симуляции матчей CS2 (Планшет, Репортаж, Быстрая)\n" +
                        "• Контракты, испытательный срок, скамейка и трансферы\n" +
                        "• Полностью локальное хранилище Room SQLite + бэкапы",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            TacticalCard(accentColor = FlowEmerald, modifier = Modifier.weight(1f)) {
                Text("База команд и визуальный стиль", style = MaterialTheme.typography.titleMedium, color = FlowEmerald)
                Spacer(Modifier.height(8.dp))
                Text(
                    "• Отделённая JSON-база реальных CS2 составов 2026 года\n" +
                        "• Оригинальные векторные щиты клубов без нарушения прав\n" +
                        "• Тёмная киберспортивная палитра Dark Esports\n" +
                        "• Полная работа в офлайн-режиме без обязательного входа",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}
