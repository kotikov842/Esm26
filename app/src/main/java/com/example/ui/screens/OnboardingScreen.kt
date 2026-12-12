package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Handshake
import androidx.compose.material.icons.filled.Remove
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
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.model.CareerDifficulty
import com.example.data.model.CareerStartPath
import com.example.data.model.GameCatalog
import com.example.data.model.PlayStyle
import com.example.data.model.PlayerRole
import com.example.data.model.PreferredPosition
import com.example.data.repository.NegotiatedContractTerms
import com.example.data.repository.StartingAttributeAllocation
import com.example.data.roster.ProTeamRecord
import com.example.data.roster.RosterDatabaseSnapshot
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
import com.example.ui.theme.ObsidianCard
import com.example.ui.theme.ObsidianSurface
import com.example.ui.theme.TacticalCyan
import com.example.ui.theme.TerrorRed
import kotlin.math.roundToInt

private const val TOTAL_STAT_POINTS_BUDGET = 12
private const val MAX_BONUS_PER_STAT = 4

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun OnboardingScreen(
    rosterDb: RosterDatabaseSnapshot,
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
        difficulty: CareerDifficulty,
        preferredPosition: PreferredPosition,
        startPath: CareerStartPath,
        allocation: StartingAttributeAllocation,
        negotiatedContract: NegotiatedContractTerms?
    ) -> Unit
) {
    // 0 = Player Profile & Balanced Stats, 1 = Starting Path, 2 = Organization Selection, 3 = Contract Negotiation
    var step by rememberSaveable { mutableIntStateOf(0) }

    // Step 1 State
    var nickname by rememberSaveable { mutableStateOf("") }
    var fullName by rememberSaveable { mutableStateOf("") }
    var selectedCountry by rememberSaveable { mutableStateOf("Россия") }
    var age by rememberSaveable { mutableIntStateOf(17) }
    var avatarIndex by rememberSaveable { mutableIntStateOf(0) }
    var selectedRole by rememberSaveable { mutableStateOf(PlayerRole.RIFLER) }
    var selectedPosition by rememberSaveable { mutableStateOf(PreferredPosition.MID_ROTATOR) }
    var selectedStyle by rememberSaveable { mutableStateOf(PlayStyle.BALANCED) }
    var difficulty by rememberSaveable { mutableStateOf(CareerDifficulty.PRO) }
    var nameError by rememberSaveable { mutableStateOf<String?>(null) }

    // Balanced Starting Attributes Point Pool (max 12 pts, max +4 per stat)
    var aimPts by rememberSaveable { mutableIntStateOf(2) }
    var reflexPts by rememberSaveable { mutableIntStateOf(2) }
    var gameSensePts by rememberSaveable { mutableIntStateOf(2) }
    var clutchPts by rememberSaveable { mutableIntStateOf(2) }
    var utilityPts by rememberSaveable { mutableIntStateOf(2) }
    var movementPts by rememberSaveable { mutableIntStateOf(2) }
    val usedPts = aimPts + reflexPts + gameSensePts + clutchPts + utilityPts + movementPts
    val remainingPts = TOTAL_STAT_POINTS_BUDGET - usedPts

    // Step 2 State
    var startPath by rememberSaveable { mutableStateOf(CareerStartPath.ACADEMY_PLAYER) }

    // Step 3 State
    var selectedTeamId by rememberSaveable { mutableStateOf<String?>(null) }

    // Step 4 State (Contract Negotiation)
    var askedSalary by rememberSaveable { mutableIntStateOf(500) }
    var askedWinBonus by rememberSaveable { mutableIntStateOf(200) }
    var askedWeeks by rememberSaveable { mutableIntStateOf(12) }
    var askedRole by rememberSaveable { mutableStateOf(PlayerRole.RIFLER) }
    var negotiationMessage by rememberSaveable { mutableStateOf<String?>(null) }
    var clubAcceptedOffer by rememberSaveable { mutableStateOf(true) }

    val startLevel = when (startPath) {
        CareerStartPath.ACADEMY_PLAYER -> 1
        CareerStartPath.FREE_AGENT -> 2
        CareerStartPath.PROSPECT_TALENT -> 3
    }

    val eligibleTeams = remember(rosterDb, startPath) {
        rosterDb.teams.filter { it.tier.level in startPath.eligibleTierRange }
            .ifEmpty { rosterDb.teams.filter { it.tier.level <= 2 } }
            .ifEmpty { rosterDb.teams }
    }
    val selectedTeam: ProTeamRecord? = remember(eligibleTeams, selectedTeamId) {
        eligibleTeams.find { it.teamId == selectedTeamId } ?: eligibleTeams.firstOrNull()
    }

    fun initializeNegotiation(team: ProTeamRecord) {
        selectedTeamId = team.teamId
        askedSalary = team.baseSalary
        askedWinBonus = (team.baseSalary / 4).coerceAtLeast(150)
        askedWeeks = if (team.tier.level >= 2) 10 else 12
        askedRole = selectedRole
        negotiationMessage = "Клуб ${team.name} прислал стартовое предложение. Ты можешь скорректировать условия или подписать сразу."
        clubAcceptedOffer = true
    }

    BackHandler {
        if (step > 0) step -= 1 else onBackToMenu()
    }

    val stepTitles = listOf("1. Игрок", "2. Путь", "3. Организация", "4. Контракт")

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(ObsidianBg)
            .safeDrawingPadding()
            .padding(horizontal = 20.dp, vertical = 12.dp)
    ) {
        // TOP PROGRESS STEPPER & ACTION BAR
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
                    onClick = { if (step > 0) step -= 1 else onBackToMenu() },
                    modifier = Modifier.testTag("creator_back_button")
                ) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Назад", tint = EsportsTeal)
                }
                Column {
                    Text("НОВАЯ КАРЬЕРА • PROCIRCUIT 26", style = MaterialTheme.typography.headlineSmall)
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        stepTitles.forEachIndexed { idx, label ->
                            val isCurrent = idx == step
                            val isDone = idx < step
                            PillTag(
                                text = label,
                                color = when {
                                    isCurrent -> EsportsTeal
                                    isDone -> FlowEmerald
                                    else -> MaterialTheme.colorScheme.onSurfaceVariant
                                }
                            )
                        }
                    }
                }
            }

            // Right primary stepper CTA
            when (step) {
                0 -> Button(
                    onClick = {
                        if (nickname.trim().length < 2) {
                            nameError = "Введи никнейм (2–16 символов)"
                        } else {
                            nameError = null
                            step = 1
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = EsportsTeal, contentColor = ObsidianBg),
                    modifier = Modifier
                        .height(50.dp)
                        .testTag("onboarding_next_step_1")
                ) {
                    Text("ДАЛЕЕ: СТАРТОВЫЙ ПУТЬ", fontWeight = FontWeight.Bold)
                    Spacer(Modifier.width(6.dp))
                    Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = null)
                }

                1 -> Button(
                    onClick = {
                        selectedTeamId = eligibleTeams.firstOrNull()?.teamId
                        step = 2
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = EsportsTeal, contentColor = ObsidianBg),
                    modifier = Modifier
                        .height(50.dp)
                        .testTag("onboarding_next_step_2")
                ) {
                    Text("ДАЛЕЕ: ВЫБОР ОРГАНИЗАЦИИ", fontWeight = FontWeight.Bold)
                    Spacer(Modifier.width(6.dp))
                    Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = null)
                }

                2 -> Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    if (startPath == CareerStartPath.FREE_AGENT) {
                        OutlinedButton(
                            onClick = {
                                onCreateCareer(
                                    nickname.trim(),
                                    fullName.trim().ifEmpty { nickname.trim() },
                                    selectedCountry,
                                    age,
                                    avatarIndex,
                                    selectedRole,
                                    selectedStyle,
                                    startLevel,
                                    difficulty,
                                    selectedPosition,
                                    startPath,
                                    StartingAttributeAllocation(aimPts, reflexPts, gameSensePts, clutchPts, utilityPts, movementPts),
                                    null
                                )
                            },
                            modifier = Modifier
                                .height(50.dp)
                                .testTag("start_as_free_agent_button")
                        ) {
                            Text("Без контракта (FA)", fontWeight = FontWeight.Bold)
                        }
                    }
                    Button(
                        onClick = {
                            selectedTeam?.let {
                                initializeNegotiation(it)
                                step = 3
                            }
                        },
                        enabled = selectedTeam != null,
                        colors = ButtonDefaults.buttonColors(containerColor = EsportsTeal, contentColor = ObsidianBg),
                        modifier = Modifier
                            .height(50.dp)
                            .testTag("onboarding_next_step_3")
                    ) {
                        Icon(Icons.Filled.Handshake, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("К ПЕРЕГОВОРАМ", fontWeight = FontWeight.Bold)
                    }
                }

                3 -> Button(
                    onClick = {
                        val team = selectedTeam ?: return@Button
                        val isTrial = team.tier.level >= 2 && startPath != CareerStartPath.PROSPECT_TALENT
                        val targetRating = if (team.tier.level >= 2) 1.05f else 1.00f
                        val expectation = if (isTrial) {
                            "Пройти просмотр (3 матча) и показать Rating ${"%.2f".format(targetRating)}+"
                        } else {
                            "Выход в полуфинал турнира и стабильный Rating ${"%.2f".format(targetRating)}+"
                        }
                        onCreateCareer(
                            nickname.trim(),
                            fullName.trim().ifEmpty { nickname.trim() },
                            selectedCountry,
                            age,
                            avatarIndex,
                            askedRole,
                            selectedStyle,
                            startLevel,
                            difficulty,
                            selectedPosition,
                            startPath,
                            StartingAttributeAllocation(aimPts, reflexPts, gameSensePts, clutchPts, utilityPts, movementPts),
                            NegotiatedContractTerms(
                                teamId = team.teamId,
                                weeklySalary = askedSalary,
                                winBonus = askedWinBonus,
                                signingBonus = (askedSalary * 1.5f).roundToInt(),
                                contractWeeks = askedWeeks,
                                promisedRole = askedRole,
                                isTrial = isTrial,
                                targetRating = targetRating,
                                expectationText = expectation
                            )
                        )
                    },
                    enabled = clubAcceptedOffer && selectedTeam != null,
                    colors = ButtonDefaults.buttonColors(containerColor = FlowEmerald, contentColor = ObsidianBg),
                    modifier = Modifier
                        .height(50.dp)
                        .testTag("sign_contract_start_career_button")
                ) {
                    Icon(Icons.Filled.SportsEsports, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(8.dp))
                    Text("ПОДПИСАТЬ КОНТРАКТ", fontWeight = FontWeight.Bold)
                }
            }
        }

        // STEP CONTENT BODY
        AnimatedContent(
            targetState = step,
            label = "onboarding_wizard_step",
            modifier = Modifier.weight(1f)
        ) { currentStep ->
            when (currentStep) {
                0 -> Step1PlayerProfile(
                    nickname = nickname,
                    onNicknameChange = {
                        if (it.length <= 16) {
                            nickname = it
                            nameError = null
                        }
                    },
                    nameError = nameError,
                    fullName = fullName,
                    onFullNameChange = { if (it.length <= 28) fullName = it },
                    selectedCountry = selectedCountry,
                    onCountrySelect = { selectedCountry = it },
                    age = age,
                    onAgeChange = { age = it },
                    avatarIndex = avatarIndex,
                    onAvatarSelect = { avatarIndex = it },
                    selectedRole = selectedRole,
                    onRoleSelect = { selectedRole = it },
                    selectedPosition = selectedPosition,
                    onPositionSelect = { selectedPosition = it },
                    selectedStyle = selectedStyle,
                    onStyleSelect = { selectedStyle = it },
                    difficulty = difficulty,
                    onDifficultySelect = { difficulty = it },
                    remainingPts = remainingPts,
                    aimPts = aimPts,
                    onAimPts = { aimPts = it },
                    reflexPts = reflexPts,
                    onReflexPts = { reflexPts = it },
                    gameSensePts = gameSensePts,
                    onGameSensePts = { gameSensePts = it },
                    clutchPts = clutchPts,
                    onClutchPts = { clutchPts = it },
                    utilityPts = utilityPts,
                    onUtilityPts = { utilityPts = it },
                    movementPts = movementPts,
                    onMovementPts = { movementPts = it }
                )

                1 -> Step2StartPathSelection(
                    selectedPath = startPath,
                    onSelectPath = { startPath = it },
                    nickname = nickname.trim(),
                    role = selectedRole,
                    position = selectedPosition
                )

                2 -> Step3OrganizationSelection(
                    startPath = startPath,
                    teams = eligibleTeams,
                    allTeamsCount = rosterDb.teams.size,
                    selectedTeam = selectedTeam,
                    playerRole = selectedRole,
                    onSelectTeam = { selectedTeamId = it.teamId }
                )

                3 -> Step4ContractNegotiation(
                    team = selectedTeam,
                    startPath = startPath,
                    askedSalary = askedSalary,
                    onSalaryChange = {
                        askedSalary = it
                        clubAcceptedOffer = false
                    },
                    askedWinBonus = askedWinBonus,
                    onWinBonusChange = {
                        askedWinBonus = it
                        clubAcceptedOffer = false
                    },
                    askedWeeks = askedWeeks,
                    onWeeksChange = {
                        askedWeeks = it
                        clubAcceptedOffer = false
                    },
                    askedRole = askedRole,
                    onRoleChange = {
                        askedRole = it
                        clubAcceptedOffer = false
                    },
                    negotiationMessage = negotiationMessage,
                    clubAcceptedOffer = clubAcceptedOffer,
                    onSubmitCounterOffer = {
                        val team = selectedTeam ?: return@Step4ContractNegotiation
                        val maxSalary = (team.baseSalary * 1.25f).roundToInt()
                        val maxBonus = ((team.baseSalary / 3) * 1.3f).roundToInt().coerceAtLeast(250)
                        if (askedSalary <= maxSalary && askedWinBonus <= maxBonus) {
                            clubAcceptedOffer = true
                            negotiationMessage = "Руководство ${team.name} согласовало твои условия ($${askedSalary}/нед, бонус +$${askedWinBonus}, ${askedWeeks} нед.)! Можно подписывать."
                        } else {
                            askedSalary = askedSalary.coerceAtMost(maxSalary)
                            askedWinBonus = askedWinBonus.coerceAtMost(maxBonus)
                            clubAcceptedOffer = true
                            negotiationMessage = "${team.name} посчитали запрос завышенным и предложили компромисс: $${askedSalary}/нед и бонус $${askedWinBonus}."
                        }
                    },
                    onDeclineBackToTeams = { step = 2 }
                )
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun Step1PlayerProfile(
    nickname: String,
    onNicknameChange: (String) -> Unit,
    nameError: String?,
    fullName: String,
    onFullNameChange: (String) -> Unit,
    selectedCountry: String,
    onCountrySelect: (String) -> Unit,
    age: Int,
    onAgeChange: (Int) -> Unit,
    avatarIndex: Int,
    onAvatarSelect: (Int) -> Unit,
    selectedRole: PlayerRole,
    onRoleSelect: (PlayerRole) -> Unit,
    selectedPosition: PreferredPosition,
    onPositionSelect: (PreferredPosition) -> Unit,
    selectedStyle: PlayStyle,
    onStyleSelect: (PlayStyle) -> Unit,
    difficulty: CareerDifficulty,
    onDifficultySelect: (CareerDifficulty) -> Unit,
    remainingPts: Int,
    aimPts: Int,
    onAimPts: (Int) -> Unit,
    reflexPts: Int,
    onReflexPts: (Int) -> Unit,
    gameSensePts: Int,
    onGameSensePts: (Int) -> Unit,
    clutchPts: Int,
    onClutchPts: (Int) -> Unit,
    utilityPts: Int,
    onUtilityPts: (Int) -> Unit,
    movementPts: Int,
    onMovementPts: (Int) -> Unit
) {
    Row(
        modifier = Modifier.fillMaxSize(),
        horizontalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // LEFT PANE (48%): Profile Identity, Avatar, Country, Age, Balanced Attribute Allocator
        LazyColumn(
            modifier = Modifier
                .weight(0.48f)
                .fillMaxHeight(),
            verticalArrangement = Arrangement.spacedBy(10.dp),
            contentPadding = PaddingValues(bottom = 12.dp)
        ) {
            item {
                TacticalCard(containerColor = ObsidianSurface) {
                    Text("Личные данные и аватар", style = MaterialTheme.typography.titleSmall, color = EsportsTeal)
                    Spacer(Modifier.height(8.dp))
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        (0..3).forEach { idx ->
                            ProAvatarBadge(
                                avatarIndex = idx,
                                size = if (avatarIndex == idx) 58.dp else 48.dp,
                                modifier = Modifier
                                    .clickable { onAvatarSelect(idx) }
                                    .testTag("avatar_preset_$idx")
                            )
                        }
                        Spacer(Modifier.width(4.dp))
                        Column {
                            Text("Возраст: $age лет", style = MaterialTheme.typography.titleSmall, color = FlowEmerald)
                            Slider(
                                value = age.toFloat(),
                                onValueChange = { onAgeChange(it.roundToInt()) },
                                valueRange = 16f..25f,
                                steps = 8,
                                colors = SliderDefaults.colors(thumbColor = EsportsTeal, activeTrackColor = EsportsTeal)
                            )
                        }
                    }
                    Spacer(Modifier.height(8.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = nickname,
                            onValueChange = onNicknameChange,
                            label = { Text("Nickname *") },
                            placeholder = { Text("kestrel") },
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
                            onValueChange = onFullNameChange,
                            label = { Text("Имя и фамилия") },
                            placeholder = { Text("Алексей Волков") },
                            singleLine = true,
                            colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = EsportsTeal),
                            modifier = Modifier
                                .weight(1f)
                                .testTag("fullname_input")
                        )
                    }
                }
            }

            item {
                TacticalCard(accentColor = MajorGold, containerColor = ObsidianSurface) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Стартовые характеристики", style = MaterialTheme.typography.titleSmall, color = MajorGold)
                        PillTag("ОСТАЛОСЬ ОЧКОВ: $remainingPts / $TOTAL_STAT_POINTS_BUDGET", if (remainingPts == 0) FlowEmerald else MajorGold)
                    }
                    Text(
                        text = "Сбалансированное распределение (макс. +$MAX_BONUS_PER_STAT в навык — без имбового старта)",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(Modifier.height(8.dp))
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        StatAllocatorRow("Aim (Стрельба)", 52 + aimPts * 2, aimPts, remainingPts, onAimPts)
                        StatAllocatorRow("Reflex (Реакция)", 52 + reflexPts * 2, reflexPts, remainingPts, onReflexPts)
                        StatAllocatorRow("Game Sense (Интеллект)", 51 + gameSensePts * 2, gameSensePts, remainingPts, onGameSensePts)
                        StatAllocatorRow("Clutch (Хладнокровие)", 51 + clutchPts * 2, clutchPts, remainingPts, onClutchPts)
                        StatAllocatorRow("Utility (Гранаты)", 50 + utilityPts * 2, utilityPts, remainingPts, onUtilityPts)
                        StatAllocatorRow("Movement (Передвижение)", 51 + movementPts * 2, movementPts, remainingPts, onMovementPts)
                    }
                }
            }

            item {
                TacticalCard(containerColor = ObsidianSurface) {
                    Text("Страна", style = MaterialTheme.typography.titleSmall, color = FlowEmerald)
                    Spacer(Modifier.height(6.dp))
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        GameCatalog.countries.forEach { country ->
                            FilterChip(
                                selected = selectedCountry == country,
                                onClick = { onCountrySelect(country) },
                                label = { Text(country, style = MaterialTheme.typography.labelSmall) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = EsportsTeal.copy(alpha = 0.22f),
                                    selectedLabelColor = EsportsTeal
                                )
                            )
                        }
                    }
                }
            }
        }

        // RIGHT PANE (52%): 6 Roles, Preferred Position, Playstyle, Difficulty
        LazyColumn(
            modifier = Modifier
                .weight(0.52f)
                .fillMaxHeight(),
            verticalArrangement = Arrangement.spacedBy(10.dp),
            contentPadding = PaddingValues(bottom = 12.dp)
        ) {
            item {
                TacticalCard(containerColor = ObsidianSurface) {
                    Text("Основная роль CS2", style = MaterialTheme.typography.titleSmall, color = EsportsTeal)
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
                                        containerColor = if (active) EsportsTeal.copy(alpha = 0.16f) else ObsidianCard,
                                        onClick = { onRoleSelect(role) },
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
                TacticalCard(containerColor = ObsidianSurface) {
                    Text("Предпочитаемая позиция в команде", style = MaterialTheme.typography.titleSmall, color = TacticalCyan)
                    Spacer(Modifier.height(6.dp))
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        PreferredPosition.entries.forEach { pos ->
                            FilterChip(
                                selected = selectedPosition == pos,
                                onClick = { onPositionSelect(pos) },
                                label = { Text("${pos.title} (${pos.shortLabel})", style = MaterialTheme.typography.labelSmall) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = TacticalCyan.copy(alpha = 0.22f),
                                    selectedLabelColor = TacticalCyan
                                ),
                                modifier = Modifier.testTag("position_${pos.name.lowercase()}")
                            )
                        }
                    }
                    Spacer(Modifier.height(4.dp))
                    Text(selectedPosition.hint, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }

            item {
                TacticalCard(containerColor = ObsidianSurface) {
                    Text("Стиль игры и сложность", style = MaterialTheme.typography.titleSmall, color = FlowEmerald)
                    Spacer(Modifier.height(6.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        PlayStyle.entries.forEach { style ->
                            FilterChip(
                                selected = style == selectedStyle,
                                onClick = { onStyleSelect(style) },
                                label = { Text(style.title, style = MaterialTheme.typography.labelSmall, maxLines = 1) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = FlowEmerald.copy(alpha = 0.2f),
                                    selectedLabelColor = FlowEmerald
                                ),
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                    Spacer(Modifier.height(8.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        CareerDifficulty.entries.forEach { diff ->
                            val active = diff == difficulty
                            TacticalCard(
                                accentColor = if (active) MajorGold else null,
                                containerColor = if (active) MajorGold.copy(alpha = 0.14f) else ObsidianCard,
                                onClick = { onDifficultySelect(diff) },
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

@Composable
private fun StatAllocatorRow(
    label: String,
    previewValue: Int,
    allocated: Int,
    remaining: Int,
    onChange: (Int) -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(label, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurface, modifier = Modifier.weight(1f))
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            IconButton(
                onClick = { if (allocated > 0) onChange(allocated - 1) },
                enabled = allocated > 0,
                modifier = Modifier.size(34.dp)
            ) {
                Icon(Icons.Filled.Remove, contentDescription = "Уменьшить", tint = if (allocated > 0) TerrorRed else MaterialTheme.colorScheme.outline)
            }
            Text(
                text = "$previewValue (+${allocated * 2})",
                fontFamily = MonoFontFamily,
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.Bold,
                color = EsportsTeal,
                modifier = Modifier.width(74.dp)
            )
            IconButton(
                onClick = { if (allocated < MAX_BONUS_PER_STAT && remaining > 0) onChange(allocated + 1) },
                enabled = allocated < MAX_BONUS_PER_STAT && remaining > 0,
                modifier = Modifier.size(34.dp)
            ) {
                Icon(Icons.Filled.Add, contentDescription = "Увеличить", tint = if (allocated < MAX_BONUS_PER_STAT && remaining > 0) FlowEmerald else MaterialTheme.colorScheme.outline)
            }
        }
    }
}

@Composable
private fun Step2StartPathSelection(
    selectedPath: CareerStartPath,
    onSelectPath: (CareerStartPath) -> Unit,
    nickname: String,
    role: PlayerRole,
    position: PreferredPosition
) {
    Column(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        TacticalCard(accentColor = EsportsTeal, containerColor = ObsidianSurface) {
            Text(
                text = "Выбери стартовый путь для $nickname (${role.displayName} • ${position.title})",
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = "От выбранного сценария зависят доступные стартовые организации, бюджет и интерес скаутов.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        Row(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            CareerStartPath.entries.forEach { path ->
                val active = path == selectedPath
                val accent = when (path) {
                    CareerStartPath.FREE_AGENT -> TacticalCyan
                    CareerStartPath.ACADEMY_PLAYER -> FlowEmerald
                    CareerStartPath.PROSPECT_TALENT -> MajorGold
                }
                TacticalCard(
                    accentColor = if (active) accent else null,
                    containerColor = if (active) accent.copy(alpha = 0.14f) else ObsidianSurface,
                    onClick = { onSelectPath(path) },
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        .testTag("start_path_${path.name.lowercase()}")
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        PillTag(path.badge, accent)
                        if (active) Icon(Icons.Filled.CheckCircle, contentDescription = "Выбрано", tint = accent)
                    }
                    Spacer(Modifier.height(10.dp))
                    Text(path.title, style = MaterialTheme.typography.titleLarge, color = if (active) accent else MaterialTheme.colorScheme.onSurface)
                    Spacer(Modifier.height(6.dp))
                    Text(path.subtitle, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Spacer(Modifier.weight(1f))
                    HudMetricTile("БОНУС КАПИТАЛА", "+$${path.startingMoneyBonus}", MajorGold, Modifier.fillMaxWidth())
                    Spacer(Modifier.height(6.dp))
                    HudMetricTile("СТАРТОВАЯ РЕПУТАЦИЯ", "+${path.startingRepBonus}", EsportsTeal, Modifier.fillMaxWidth())
                }
            }
        }
    }
}

@Composable
private fun Step3OrganizationSelection(
    startPath: CareerStartPath,
    teams: List<ProTeamRecord>,
    allTeamsCount: Int,
    selectedTeam: ProTeamRecord?,
    playerRole: PlayerRole,
    onSelectTeam: (ProTeamRecord) -> Unit
) {
    Row(
        modifier = Modifier.fillMaxSize(),
        horizontalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // LEFT PANE (46%): Eligible Organizations List
        LazyColumn(
            modifier = Modifier
                .weight(0.46f)
                .fillMaxHeight(),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            item {
                Text(
                    text = "ДОСТУПНЫЕ ОРГАНИЗАЦИИ (${teams.size} из $allTeamsCount • путь «${startPath.title}»)",
                    style = MaterialTheme.typography.labelMedium,
                    color = EsportsTeal
                )
            }
            items(teams, key = { it.teamId }) { org ->
                val isSelected = selectedTeam?.teamId == org.teamId
                val roleMatch = playerRole in org.openPositions
                val interestPct = (65 + (if (roleMatch) 22 else 0) + (if (startPath == CareerStartPath.PROSPECT_TALENT) 10 else 0))
                    .coerceAtMost(98)

                TacticalCard(
                    accentColor = if (isSelected) EsportsTeal else null,
                    containerColor = if (isSelected) EsportsTeal.copy(alpha = 0.16f) else ObsidianSurface,
                    onClick = { onSelectTeam(org) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("select_org_${org.teamId}")
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        OrgCrestBadge(org.tag, org.primaryColorHex, org.secondaryColorHex, size = 46.dp)
                        Column(modifier = Modifier.weight(1f)) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Text(org.name, style = MaterialTheme.typography.titleMedium, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                PillTag(
                                    text = if (org.isFictional) "ИГРОВАЯ" else "РЕАЛЬНАЯ CS2",
                                    color = if (org.isFictional) TacticalCyan else MajorGold
                                )
                            }
                            Text(
                                text = "Рейтинг #${org.worldRank} • Ср. сила ${org.averageRating} • ${org.financesLabel}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Column(horizontalAlignment = Alignment.End) {
                            TierBadge(org.tier.level)
                            Spacer(Modifier.height(4.dp))
                            Text("Интерес $interestPct%", style = MaterialTheme.typography.labelSmall, color = FlowEmerald, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }

        // RIGHT PANE (54%): Full Club Dossier (Roster, Finances, Open Positions, Interest)
        val team = selectedTeam
        if (team != null) {
            LazyColumn(
                modifier = Modifier
                    .weight(0.54f)
                    .fillMaxHeight(),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                item {
                    TacticalCard(accentColor = EsportsTeal, containerColor = ObsidianSurface) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            OrgCrestBadge(team.tag, team.primaryColorHex, team.secondaryColorHex, size = 56.dp)
                            Column(modifier = Modifier.weight(1f)) {
                                Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                                    Text(team.name, style = MaterialTheme.typography.headlineSmall)
                                    PillTag(if (team.isFictional) "ИГРОВАЯ ОРГАНИЗАЦИЯ" else "ОФИЦ. КЛУБ CS2", if (team.isFictional) TacticalCyan else MajorGold)
                                }
                                Text(
                                    text = "${team.country} (${team.region}) • Главный тренер: ${team.coachName}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                        Spacer(Modifier.height(10.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            HudMetricTile("МИР. РЕЙТИНГ", "#${team.worldRank}", MajorGold, Modifier.weight(1f))
                            HudMetricTile("СР. РЕЙТИНГ", "${team.averageRating}", EsportsTeal, Modifier.weight(1f))
                            HudMetricTile("БАЗ. ЗАРПЛАТА", "$${team.baseSalary}/н", FlowEmerald, Modifier.weight(1.2f))
                            HudMetricTile("ФИНАНСЫ", team.financesLabel, TacticalCyan, Modifier.weight(1.3f))
                        }
                        Spacer(Modifier.height(8.dp))
                        Text(
                            text = "Открытые позиции: ${team.openPositions.joinToString(", ") { it.displayName }}",
                            style = MaterialTheme.typography.bodySmall,
                            color = FlowEmerald
                        )
                    }
                }

                item {
                    TacticalCard(containerColor = ObsidianSurface) {
                        Text("Текущий состав организации", style = MaterialTheme.typography.titleSmall, color = EsportsTeal)
                        Spacer(Modifier.height(6.dp))
                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            team.players.forEach { p ->
                                Surface(
                                    color = ObsidianCard,
                                    shape = RoundedCornerShape(8.dp),
                                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                                ) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(horizontal = 10.dp, vertical = 7.dp),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Column {
                                            Text("${p.nickname} (${p.fullName})", style = MaterialTheme.typography.titleSmall)
                                            Text("${p.country} • ${p.role.displayName}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                        }
                                        PillTag("OVR ${p.overall}", if (p.overall >= 80) MajorGold else EsportsTeal)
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

@Composable
private fun Step4ContractNegotiation(
    team: ProTeamRecord?,
    startPath: CareerStartPath,
    askedSalary: Int,
    onSalaryChange: (Int) -> Unit,
    askedWinBonus: Int,
    onWinBonusChange: (Int) -> Unit,
    askedWeeks: Int,
    onWeeksChange: (Int) -> Unit,
    askedRole: PlayerRole,
    onRoleChange: (PlayerRole) -> Unit,
    negotiationMessage: String?,
    clubAcceptedOffer: Boolean,
    onSubmitCounterOffer: () -> Unit,
    onDeclineBackToTeams: () -> Unit
) {
    if (team == null) return
    val isTrial = team.tier.level >= 2 && startPath != CareerStartPath.PROSPECT_TALENT
    val minSal = (team.baseSalary * 0.8f).roundToInt().coerceAtLeast(250)
    val maxSal = (team.baseSalary * 1.45f).roundToInt().coerceAtLeast(minSal + 200)
    val targetRating = if (team.tier.level >= 2) 1.05f else 1.00f

    Row(
        modifier = Modifier.fillMaxSize(),
        horizontalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // LEFT PANE (54%): Negotiable Contract Clauses
        LazyColumn(
            modifier = Modifier
                .weight(0.54f)
                .fillMaxHeight(),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            item {
                TacticalCard(accentColor = EsportsTeal, containerColor = ObsidianSurface) {
                    Text("Условия контракта с ${team.name}", style = MaterialTheme.typography.titleMedium, color = EsportsTeal)
                    Spacer(Modifier.height(8.dp))

                    // Weekly Salary Slider
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("Еженедельная зарплата", style = MaterialTheme.typography.bodyMedium)
                        Text("$$askedSalary / нед", fontFamily = MonoFontFamily, color = MajorGold, fontWeight = FontWeight.Bold)
                    }
                    Slider(
                        value = askedSalary.toFloat().coerceIn(minSal.toFloat(), maxSal.toFloat()),
                        onValueChange = { onSalaryChange((it / 25f).roundToInt() * 25) },
                        valueRange = minSal.toFloat()..maxSal.toFloat(),
                        colors = SliderDefaults.colors(thumbColor = MajorGold, activeTrackColor = MajorGold)
                    )

                    // Win Bonus Slider
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("Бонус за победу в матче", style = MaterialTheme.typography.bodyMedium)
                        Text("+$askedWinBonus $", fontFamily = MonoFontFamily, color = FlowEmerald, fontWeight = FontWeight.Bold)
                    }
                    Slider(
                        value = askedWinBonus.toFloat().coerceIn(100f, (team.baseSalary * 0.6f).coerceAtLeast(400f)),
                        onValueChange = { onWinBonusChange((it / 25f).roundToInt() * 25) },
                        valueRange = 100f..(team.baseSalary * 0.6f).coerceAtLeast(400f),
                        colors = SliderDefaults.colors(thumbColor = FlowEmerald, activeTrackColor = FlowEmerald)
                    )

                    // Contract Length
                    Spacer(Modifier.height(6.dp))
                    Text("Длительность контракта", style = MaterialTheme.typography.bodyMedium)
                    Spacer(Modifier.height(4.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf(8, 12, 16).forEach { w ->
                            FilterChip(
                                selected = askedWeeks == w,
                                onClick = { onWeeksChange(w) },
                                label = { Text("$w недель") },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = EsportsTeal.copy(alpha = 0.22f),
                                    selectedLabelColor = EsportsTeal
                                ),
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }

                    // Promised Role
                    Spacer(Modifier.height(6.dp))
                    Text("Игровая роль по контракту", style = MaterialTheme.typography.bodyMedium)
                    Spacer(Modifier.height(4.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        PlayerRole.entries.take(4).forEach { r ->
                            FilterChip(
                                selected = askedRole == r,
                                onClick = { onRoleChange(r) },
                                label = { Text(r.shortTag, style = MaterialTheme.typography.labelSmall) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = TacticalCyan.copy(alpha = 0.22f),
                                    selectedLabelColor = TacticalCyan
                                ),
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }
            }
        }

        // RIGHT PANE (46%): Club Expectations, Negotiation Response & Buttons
        Column(
            modifier = Modifier
                .weight(0.46f)
                .fillMaxHeight(),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            TacticalCard(accentColor = MajorGold, containerColor = ObsidianSurface) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    OrgCrestBadge(team.tag, team.primaryColorHex, team.secondaryColorHex, size = 46.dp)
                    Column {
                        Text("Ожидания организации", style = MaterialTheme.typography.titleMedium, color = MajorGold)
                        Text("Тренер: ${team.coachName} • ${team.tier.title}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
                Spacer(Modifier.height(10.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    HudMetricTile("СТАТУС", if (isTrial) "ПРОСМОТР (3)" else "ОСНОВА", if (isTrial) MajorGold else FlowEmerald, Modifier.weight(1f))
                    HudMetricTile("ЦЕЛЬ RATING", "${"%.2f".format(targetRating)}+", EsportsTeal, Modifier.weight(1f))
                    HudMetricTile("ПОДПИСНОЙ", "+$${(askedSalary * 1.5f).roundToInt()}", MajorGold, Modifier.weight(1f))
                }
                Spacer(Modifier.height(8.dp))
                Text(
                    text = if (isTrial) {
                        "• Испытательный срок 3 официальных матча\n• Поддерживать Rating 2.1 не ниже ${"%.2f".format(targetRating)}\n• Участвовать в командных тренировках"
                    } else {
                        "• Место в основном составе на позиции ${askedRole.displayName}\n• Регулярные тренировки и рост командной химии\n• Выход в полуфинал ближайшего турнира"
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }

            TacticalCard(
                accentColor = if (clubAcceptedOffer) FlowEmerald else MajorGold,
                containerColor = ObsidianCard,
                modifier = Modifier.weight(1f)
            ) {
                Text(
                    text = if (clubAcceptedOffer) "ПОЗИЦИЯ КЛУБА: СОГЛАСОВАНО" else "ТРЕБУЕТСЯ СОГЛАСОВАНИЕ УСЛОВИЙ",
                    style = MaterialTheme.typography.labelMedium,
                    color = if (clubAcceptedOffer) FlowEmerald else MajorGold,
                    fontWeight = FontWeight.Bold
                )
                Spacer(Modifier.height(6.dp))
                Text(
                    text = negotiationMessage ?: "Отправь условия менеджменту клуба или подпиши базовый контракт.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Spacer(Modifier.weight(1f))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Button(
                        onClick = onSubmitCounterOffer,
                        colors = ButtonDefaults.buttonColors(containerColor = EsportsTeal, contentColor = ObsidianBg),
                        modifier = Modifier
                            .weight(1f)
                            .minimumInteractiveComponentSize()
                            .testTag("submit_counter_offer_button")
                    ) {
                        Text("Согласовать условия", fontWeight = FontWeight.Bold)
                    }
                    OutlinedButton(
                        onClick = onDeclineBackToTeams,
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("decline_negotiation_button")
                    ) {
                        Text("Отклонить")
                    }
                }
            }
        }
    }
}
