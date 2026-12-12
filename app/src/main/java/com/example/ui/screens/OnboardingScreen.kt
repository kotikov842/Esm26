package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.SportsEsports
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.model.CareerDifficulty
import com.example.data.model.GameCatalog
import com.example.data.model.PlayStyle
import com.example.data.model.PlayerRole
import com.example.ui.components.ProAvatarBadge
import com.example.ui.components.TacticalCard
import com.example.ui.theme.EsportsTeal
import com.example.ui.theme.FlowEmerald
import com.example.ui.theme.MajorGold
import com.example.ui.theme.ObsidianBg
import kotlin.math.roundToInt

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun OnboardingScreen(
    onBackToMenu: () -> Unit,
    onCreateCareer: (
        nickname: String,
        fullName: String,
        country: String,
        age: Int,
        avatarIndex: Int,
        role: PlayerRole,
        playStyle: PlayStyle,
        startLevel: Int,
        difficulty: CareerDifficulty
    ) -> Unit
) {
    BackHandler { onBackToMenu() }

    var nickname by rememberSaveable { mutableStateOf("") }
    var fullName by rememberSaveable { mutableStateOf("") }
    var selectedCountry by rememberSaveable { mutableStateOf("Россия") }
    var age by rememberSaveable { mutableIntStateOf(17) }
    var avatarIndex by rememberSaveable { mutableIntStateOf(0) }
    var selectedRole by rememberSaveable { mutableStateOf(PlayerRole.RIFLER) }
    var selectedStyle by rememberSaveable { mutableStateOf(PlayStyle.BALANCED) }
    var startLevel by rememberSaveable { mutableIntStateOf(1) }
    var difficulty by rememberSaveable { mutableStateOf(CareerDifficulty.PRO) }
    var nameError by rememberSaveable { mutableStateOf<String?>(null) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .safeDrawingPadding()
            .padding(horizontal = 18.dp, vertical = 10.dp)
    ) {
        // Header Row
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                IconButton(
                    onClick = onBackToMenu,
                    modifier = Modifier.testTag("creator_back_button")
                ) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Назад", tint = EsportsTeal)
                }
                Column {
                    Text("СОЗДАНИЕ ПРО-ИГРОКА CS2", style = MaterialTheme.typography.headlineSmall)
                    Text(
                        "Настрой профиль, роль, стиль игры и сложность карьеры",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            Button(
                onClick = {
                    val trimmed = nickname.trim()
                    if (trimmed.length < 2) {
                        nameError = "Введи никнейм (2–16 символов)"
                    } else {
                        onCreateCareer(
                            trimmed,
                            fullName.trim().ifEmpty { trimmed },
                            selectedCountry,
                            age,
                            avatarIndex,
                            selectedRole,
                            selectedStyle,
                            startLevel,
                            difficulty
                        )
                    }
                },
                colors = ButtonDefaults.buttonColors(containerColor = EsportsTeal, contentColor = ObsidianBg),
                modifier = Modifier
                    .height(48.dp)
                    .testTag("create_career_button")
            ) {
                Icon(Icons.Filled.SportsEsports, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(8.dp))
                Text("НАЧАТЬ КАРЬЕРУ", fontWeight = FontWeight.Bold)
            }
        }

        // 2-Column Landscape Split
        Row(
            modifier = Modifier.fillMaxSize(),
            horizontalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Left Pane: Identity, Avatar, Country, Age, Difficulty
            LazyColumn(
                modifier = Modifier
                    .weight(0.46f)
                    .fillMaxHeight(),
                verticalArrangement = Arrangement.spacedBy(10.dp),
                contentPadding = PaddingValues(bottom = 12.dp)
            ) {
                item {
                    TacticalCard {
                        Text("Профиль и аватар", style = MaterialTheme.typography.titleSmall, color = EsportsTeal)
                        Spacer(Modifier.height(8.dp))
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            (0..3).forEach { idx ->
                                ProAvatarBadge(
                                    avatarIndex = idx,
                                    size = if (avatarIndex == idx) 52.dp else 44.dp,
                                    modifier = Modifier
                                        .clickable { avatarIndex = idx }
                                        .testTag("avatar_preset_$idx")
                                )
                            }
                        }
                        Spacer(Modifier.height(10.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedTextField(
                                value = nickname,
                                onValueChange = {
                                    if (it.length <= 16) {
                                        nickname = it
                                        nameError = null
                                    }
                                },
                                label = { Text("Nickname *") },
                                placeholder = { Text("s1mple26") },
                                singleLine = true,
                                isError = nameError != null,
                                supportingText = nameError?.let { e -> { Text(e) } },
                                colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = EsportsTeal),
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("nickname_input")
                            )
                            OutlinedTextField(
                                value = fullName,
                                onValueChange = { if (it.length <= 28) fullName = it },
                                label = { Text("Имя и фамилия") },
                                placeholder = { Text("Алексей Волков") },
                                singleLine = true,
                                colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = EsportsTeal),
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("fullname_input")
                            )
                        }
                        Spacer(Modifier.height(6.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("Возраст: $age лет", style = MaterialTheme.typography.bodySmall)
                            Text("Старт. ур.: $startLevel", style = MaterialTheme.typography.bodySmall, color = FlowEmerald)
                        }
                        Slider(
                            value = age.toFloat(),
                            onValueChange = { age = it.roundToInt() },
                            valueRange = 16f..25f,
                            steps = 8,
                            colors = SliderDefaults.colors(thumbColor = EsportsTeal, activeTrackColor = EsportsTeal)
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            listOf(1 to "Академия (Ур. 1)", 2 to "FACEIT 3000 (Ур. 2)", 3 to "Полупро (Ур. 3)").forEach { (lvl, lbl) ->
                                FilterChip(
                                    selected = startLevel == lvl,
                                    onClick = { startLevel = lvl },
                                    label = { Text(lbl, style = MaterialTheme.typography.labelSmall) },
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = MaterialTheme.colorScheme.secondaryContainer,
                                        selectedLabelColor = FlowEmerald
                                    ),
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }
                    }
                }

                item {
                    TacticalCard {
                        Text("Страна", style = MaterialTheme.typography.titleSmall, color = FlowEmerald)
                        Spacer(Modifier.height(6.dp))
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            GameCatalog.countries.forEach { country ->
                                FilterChip(
                                    selected = selectedCountry == country,
                                    onClick = { selectedCountry = country },
                                    label = { Text(country, style = MaterialTheme.typography.labelSmall) },
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                                        selectedLabelColor = EsportsTeal
                                    )
                                )
                            }
                        }
                    }
                }
            }

            // Right Pane: 6 Roles, 4 Playstyles, Career Difficulty
            LazyColumn(
                modifier = Modifier
                    .weight(0.54f)
                    .fillMaxHeight(),
                verticalArrangement = Arrangement.spacedBy(10.dp),
                contentPadding = PaddingValues(bottom = 12.dp)
            ) {
                item {
                    TacticalCard {
                        Text("Игровая роль CS2 (6 ролей)", style = MaterialTheme.typography.titleSmall, color = EsportsTeal)
                        Spacer(Modifier.height(8.dp))
                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            PlayerRole.entries.chunked(2).forEach { pair ->
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    pair.forEach { role ->
                                        val active = role == selectedRole
                                        TacticalCard(
                                            accentColor = if (active) EsportsTeal else null,
                                            containerColor = if (active) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f) else MaterialTheme.colorScheme.surfaceVariant,
                                            onClick = { selectedRole = role },
                                            modifier = Modifier
                                                .weight(1f)
                                                .testTag("role_${role.name.lowercase()}")
                                        ) {
                                            Row(
                                                modifier = Modifier.fillMaxWidth(),
                                                horizontalArrangement = Arrangement.SpaceBetween
                                            ) {
                                                Text(
                                                    role.displayName,
                                                    style = MaterialTheme.typography.titleSmall,
                                                    color = if (active) EsportsTeal else MaterialTheme.colorScheme.onSurface
                                                )
                                                Text(role.shortTag, style = MaterialTheme.typography.labelSmall, color = MajorGold)
                                            }
                                            Spacer(Modifier.height(2.dp))
                                            Text(
                                                role.description,
                                                style = MaterialTheme.typography.bodySmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                                maxLines = 2
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                item {
                    TacticalCard {
                        Text("Стиль игры", style = MaterialTheme.typography.titleSmall, color = FlowEmerald)
                        Spacer(Modifier.height(8.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            PlayStyle.entries.forEach { style ->
                                val active = style == selectedStyle
                                FilterChip(
                                    selected = active,
                                    onClick = { selectedStyle = style },
                                    label = { Text(style.title, style = MaterialTheme.typography.labelSmall) },
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = MaterialTheme.colorScheme.secondaryContainer,
                                        selectedLabelColor = FlowEmerald
                                    ),
                                    modifier = Modifier
                                        .weight(1f)
                                        .minimumInteractiveComponentSize()
                                )
                            }
                        }
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = selectedStyle.subtitle,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                item {
                    TacticalCard {
                        Text("Сложность карьеры", style = MaterialTheme.typography.titleSmall, color = MajorGold)
                        Spacer(Modifier.height(8.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            CareerDifficulty.entries.forEach { diff ->
                                val active = diff == difficulty
                                TacticalCard(
                                    accentColor = if (active) MajorGold else null,
                                    containerColor = if (active) MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.5f) else MaterialTheme.colorScheme.surfaceVariant,
                                    onClick = { difficulty = diff },
                                    modifier = Modifier
                                        .weight(1f)
                                        .testTag("difficulty_${diff.name.lowercase()}")
                                ) {
                                    Text(
                                        diff.title,
                                        style = MaterialTheme.typography.titleSmall,
                                        color = if (active) MajorGold else MaterialTheme.colorScheme.onSurface
                                    )
                                    Text(
                                        diff.subtitle,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        maxLines = 2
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
