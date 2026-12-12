package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.SportsEsports
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.local.CareerEntity
import com.example.data.model.PlayerArchetype
import com.example.data.model.PlayerRole
import com.example.ui.components.HudMetricTile
import com.example.ui.components.TacticalCard
import com.example.ui.components.TierBadge
import com.example.ui.theme.FlowEmerald
import com.example.ui.theme.MajorGold
import com.example.ui.theme.ObsidianBg
import com.example.ui.theme.TacticalCyan
import com.example.ui.theme.TerrorRed

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun OnboardingScreen(
    existingCareers: List<CareerEntity>,
    onOpenCareer: (Long) -> Unit,
    onCreateCareer: (nickname: String, role: PlayerRole, archetype: PlayerArchetype, region: String) -> Unit,
    onDeleteCareer: (Long) -> Unit
) {
    var showCreateForm by rememberSaveable(existingCareers.isEmpty()) {
        mutableStateOf(existingCareers.isEmpty())
    }
    var nickname by rememberSaveable { mutableStateOf("") }
    var selectedRole by rememberSaveable { mutableStateOf(PlayerRole.ENTRY) }
    var selectedArchetype by rememberSaveable { mutableStateOf(PlayerArchetype.PRODIGY) }
    var selectedRegion by rememberSaveable { mutableStateOf("СНГ") }
    var nameError by rememberSaveable { mutableStateOf<String?>(null) }

    val regions = listOf("СНГ", "Европа", "Азия", "Америка")

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentAlignment = Alignment.TopCenter
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 640.dp)
                .statusBarsPadding()
                .navigationBarsPadding(),
            contentPadding = PaddingValues(bottom = 32.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Cinematic Arena Hero Header
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(220.dp)
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.img_arena_hero_1797083562870),
                        contentDescription = stringResource(R.string.cd_arena_banner),
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                Brush.verticalGradient(
                                    colors = listOf(
                                        ObsidianBg.copy(alpha = 0.25f),
                                        ObsidianBg.copy(alpha = 0.72f),
                                        ObsidianBg
                                    )
                                )
                            )
                    )
                    Column(
                        modifier = Modifier
                            .align(Alignment.BottomStart)
                            .padding(horizontal = 20.dp, vertical = 14.dp)
                    ) {
                        Surface(
                            color = MaterialTheme.colorScheme.primaryContainer,
                            shape = RoundedCornerShape(6.dp),
                            border = BorderStroke(1.dp, MajorGold.copy(alpha = 0.5f))
                        ) {
                            Text(
                                text = "СЕЗОН 2026 • ОФЛАЙН КАРЬЕРА ИГРОКА",
                                style = MaterialTheme.typography.labelSmall,
                                color = MajorGold,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                            )
                        }
                        Spacer(Modifier.height(8.dp))
                        Text(
                            text = "PROCIRCUIT 26",
                            style = MaterialTheme.typography.displaySmall,
                            color = MaterialTheme.colorScheme.onBackground
                        )
                        Text(
                            text = "От 17-летнего микса до чемпионского кубка Мейджора",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            if (existingCareers.isNotEmpty() && !showCreateForm) {
                item {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Сохранённые карьеры",
                            style = MaterialTheme.typography.headlineSmall
                        )
                        OutlinedButton(
                            onClick = { showCreateForm = true },
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .testTag("new_career_toggle_button")
                        ) {
                            Icon(Icons.Filled.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Новая")
                        }
                    }
                }

                items(existingCareers, key = { it.id }) { career ->
                    TacticalCard(
                        accentColor = MajorGold,
                        onClick = { onOpenCareer(career.id) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp)
                            .testTag("career_slot_${career.id}")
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
                                    .size(54.dp)
                                    .clip(RoundedCornerShape(12.dp))
                            )
                            Spacer(Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Text(
                                        text = career.nickname,
                                        style = MaterialTheme.typography.headlineSmall,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    TierBadge(tierLevel = career.teamTierLevel)
                                }
                                Text(
                                    text = "${career.teamName} • Сезон ${career.season}, Нед ${career.week}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Text(
                                    text = "Rating ${"%.2f".format(career.averageRating)} • Баланс $${career.money} • Трофеи: ${career.trophiesCount}",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = TacticalCyan
                                )
                            }
                            IconButton(
                                onClick = { onDeleteCareer(career.id) },
                                modifier = Modifier.testTag("delete_career_${career.id}")
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Delete,
                                    contentDescription = "Удалить карьеру",
                                    tint = TerrorRed.copy(alpha = 0.8f)
                                )
                            }
                        }
                        Spacer(Modifier.height(10.dp))
                        Button(
                            onClick = { onOpenCareer(career.id) },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .testTag("continue_career_${career.id}"),
                            colors = ButtonDefaults.buttonColors(containerColor = MajorGold)
                        ) {
                            Icon(Icons.Filled.PlayArrow, contentDescription = null)
                            Spacer(Modifier.width(6.dp))
                            Text(
                                text = "Продолжить карьеру",
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            } else {
                item {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Создание про-игрока",
                                style = MaterialTheme.typography.headlineMedium
                            )
                            if (existingCareers.isNotEmpty()) {
                                OutlinedButton(
                                    onClick = { showCreateForm = false },
                                    modifier = Modifier.minimumInteractiveComponentSize()
                                ) {
                                    Text("К слотам")
                                }
                            }
                        }

                        // Nickname & Region
                        TacticalCard {
                            Text(
                                text = "Игровой никнейм",
                                style = MaterialTheme.typography.titleSmall,
                                color = MajorGold
                            )
                            Spacer(Modifier.height(8.dp))
                            OutlinedTextField(
                                value = nickname,
                                onValueChange = {
                                    if (it.length <= 16) {
                                        nickname = it
                                        nameError = null
                                    }
                                },
                                placeholder = { Text("Например: k0stya, s1mple26, Vex") },
                                singleLine = true,
                                isError = nameError != null,
                                supportingText = nameError?.let { err -> { Text(err) } },
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedBorderColor = MajorGold,
                                    unfocusedBorderColor = MaterialTheme.colorScheme.outline
                                ),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("nickname_input")
                            )
                            Spacer(Modifier.height(10.dp))
                            Text(
                                text = "Регион сцены",
                                style = MaterialTheme.typography.titleSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Spacer(Modifier.height(6.dp))
                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                regions.forEach { reg ->
                                    FilterChip(
                                        selected = selectedRegion == reg,
                                        onClick = { selectedRegion = reg },
                                        label = { Text(reg) },
                                        colors = FilterChipDefaults.filterChipColors(
                                            selectedContainerColor = MaterialTheme.colorScheme.secondaryContainer,
                                            selectedLabelColor = TacticalCyan
                                        ),
                                        modifier = Modifier.minimumInteractiveComponentSize()
                                    )
                                }
                            }
                        }

                        // Role Selector
                        TacticalCard {
                            Text(
                                text = "Роль в команде 5v5",
                                style = MaterialTheme.typography.titleSmall,
                                color = TacticalCyan
                            )
                            Spacer(Modifier.height(8.dp))
                            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                PlayerRole.entries.forEach { role ->
                                    val active = role == selectedRole
                                    TacticalCard(
                                        accentColor = if (active) TacticalCyan else null,
                                        containerColor = if (active) MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.65f) else MaterialTheme.colorScheme.surfaceVariant,
                                        onClick = { selectedRole = role },
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .testTag("role_${role.name.lowercase()}")
                                    ) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Text(
                                                text = role.displayName,
                                                style = MaterialTheme.typography.titleSmall,
                                                color = if (active) TacticalCyan else MaterialTheme.colorScheme.onSurface
                                            )
                                            Text(
                                                text = role.shortTag,
                                                style = MaterialTheme.typography.labelMedium,
                                                color = if (active) MajorGold else MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                        Spacer(Modifier.height(2.dp))
                                        Text(
                                            text = role.description,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                            }
                        }

                        // Archetype Selector
                        TacticalCard {
                            Text(
                                text = "Стартовый архетип",
                                style = MaterialTheme.typography.titleSmall,
                                color = FlowEmerald
                            )
                            Spacer(Modifier.height(8.dp))
                            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                PlayerArchetype.entries.forEach { arch ->
                                    val active = arch == selectedArchetype
                                    TacticalCard(
                                        accentColor = if (active) FlowEmerald else null,
                                        containerColor = if (active) MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.6f) else MaterialTheme.colorScheme.surfaceVariant,
                                        onClick = { selectedArchetype = arch },
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .testTag("archetype_${arch.name.lowercase()}")
                                    ) {
                                        Text(
                                            text = arch.title,
                                            style = MaterialTheme.typography.titleSmall,
                                            color = if (active) FlowEmerald else MaterialTheme.colorScheme.onSurface
                                        )
                                        Text(
                                            text = arch.subtitle,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                            }
                            Spacer(Modifier.height(10.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                HudMetricTile("АИМ", "${selectedArchetype.aim}", MajorGold, Modifier.weight(1f))
                                HudMetricTile("РЕАКЦ", "${selectedArchetype.reflex}", TacticalCyan, Modifier.weight(1f))
                                HudMetricTile("МОЗГ", "${selectedArchetype.gameSense}", FlowEmerald, Modifier.weight(1f))
                                HudMetricTile("КЛАТЧ", "${selectedArchetype.clutch}", MajorGold, Modifier.weight(1f))
                            }
                        }

                        Button(
                            onClick = {
                                val trimmed = nickname.trim()
                                if (trimmed.length < 2) {
                                    nameError = "Введи никнейм от 2 до 16 символов"
                                } else {
                                    onCreateCareer(trimmed, selectedRole, selectedArchetype, selectedRegion)
                                }
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(54.dp)
                                .testTag("create_career_button"),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = MajorGold,
                                contentColor = ObsidianBg
                            ),
                            shape = MaterialTheme.shapes.medium
                        ) {
                            Icon(Icons.Filled.SportsEsports, contentDescription = null)
                            Spacer(Modifier.width(8.dp))
                            Text(
                                text = "ПОДПИСАТЬ ПЕРВЫЙ КОНТРАКТ",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }
        }
    }
}
