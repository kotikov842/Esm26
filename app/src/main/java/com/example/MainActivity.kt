package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.animation.AnimatedContent
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.Campaign
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.FitnessCenter
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Save
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.SportsEsports
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.SwapHoriz
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.local.CareerEntity
import com.example.data.model.TeamStatus
import com.example.data.roster.RosterDatabaseSnapshot
import com.example.ui.components.BroadcastGoldButton
import com.example.ui.components.OrgCrestBadge
import com.example.ui.components.PillTag
import com.example.ui.components.PostMatchInterviewDialog
import com.example.ui.components.TacticalCard
import com.example.ui.components.energyColor
import com.example.ui.screens.CreditsScreen
import com.example.ui.screens.DatabaseScreen
import com.example.ui.screens.HubScreen
import com.example.ui.screens.LoadCareerScreen
import com.example.ui.screens.MainMenuScreen
import com.example.ui.screens.Match3DScreen
import com.example.ui.screens.MediaAndSponsorsScreen
import com.example.ui.screens.OnboardingScreen
import com.example.ui.screens.PreMatchPrepScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.screens.StatsAndArchiveScreen
import com.example.ui.screens.TacticalMatchScreen
import com.example.ui.screens.TeamClubScreen
import com.example.ui.screens.TournamentsScreen
import com.example.ui.screens.TrainingAndGearScreen
import com.example.ui.screens.TransfersAgentScreen
import com.example.ui.theme.BroadcastGold
import com.example.ui.theme.BroadcastGoldDarkInk
import com.example.ui.theme.CtBlue
import com.example.ui.theme.FlowEmerald
import com.example.ui.theme.GraphiteBg
import com.example.ui.theme.GraphiteBorder
import com.example.ui.theme.GraphiteCard
import com.example.ui.theme.GraphiteSurface
import com.example.ui.theme.MonoFontFamily
import com.example.ui.theme.ProCircuitTheme
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.viewmodel.AppScreen
import com.example.viewmodel.CareerViewModel
import com.example.viewmodel.MainTab

class MainActivity : ComponentActivity() {
    private val viewModel: CareerViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            ProCircuitTheme {
                ProCircuitAppRoot(viewModel = viewModel)
            }
        }
    }
}

@Composable
fun ProCircuitAppRoot(viewModel: CareerViewModel) {
    val currentScreen by viewModel.currentScreen.collectAsStateWithLifecycle()
    val allCareers by viewModel.allCareers.collectAsStateWithLifecycle()
    val activeCareer by viewModel.activeCareer.collectAsStateWithLifecycle()
    val teammates by viewModel.teammates.collectAsStateWithLifecycle()
    val offers by viewModel.transferOffers.collectAsStateWithLifecycle()
    val matchHistory by viewModel.matchHistory.collectAsStateWithLifecycle()
    val socialPosts by viewModel.socialPosts.collectAsStateWithLifecycle()
    val leagueTeams by viewModel.leagueTeams.collectAsStateWithLifecycle()
    val trainingLogs by viewModel.trainingLogs.collectAsStateWithLifecycle()
    val tournamentBracket by viewModel.tournamentBracket.collectAsStateWithLifecycle()
    val careerBackups by viewModel.careerBackups.collectAsStateWithLifecycle()
    val rosterDb by viewModel.rosterDatabase.collectAsStateWithLifecycle()
    val settings by viewModel.settings.collectAsStateWithLifecycle()
    val selectedTab by viewModel.selectedTab.collectAsStateWithLifecycle()
    val activeMatch by viewModel.activeMatch.collectAsStateWithLifecycle()
    val preMatchPrepOpen by viewModel.preMatchPrepOpen.collectAsStateWithLifecycle()
    val active3DMatch by viewModel.active3DMatch.collectAsStateWithLifecycle()
    val pendingInterview by viewModel.pendingInterview.collectAsStateWithLifecycle()
    val statusBanner by viewModel.statusBanner.collectAsStateWithLifecycle()

    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(statusBanner) {
        statusBanner?.let { msg ->
            snackbarHostState.showSnackbar(msg)
            viewModel.clearBanner()
        }
    }

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        containerColor = GraphiteBg,
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) }
    ) { _ ->
        Box(modifier = Modifier.fillMaxSize()) {
            val current3DMatch = active3DMatch
            val currentMatch = activeMatch
            val currentCareer = activeCareer
            val currentOpponent = currentCareer?.let { c ->
                leagueTeams.find { it.teamId == c.currentOpponentTeamId }
                    ?: leagueTeams.firstOrNull { it.teamId != c.teamId }
            }

            if (current3DMatch != null) {
                Match3DScreen(
                    match = current3DMatch,
                    graphicsQuality = settings.graphicsQuality,
                    onTogglePause = viewModel::toggle3DPause,
                    onSetSpeed = viewModel::set3DSpeed,
                    onSetCameraFocus = viewModel::set3DCameraFocus,
                    onOpenTacticalTimeout = viewModel::openTacticalTimeout,
                    onApplyTacticalTimeout = viewModel::applyTacticalTimeout,
                    onDismissTacticalTimeout = viewModel::dismissTacticalTimeout,
                    onFastSim = viewModel::fastSim3DMatch,
                    onCompleteMatch = viewModel::complete3DMatchAndSave
                )
            } else if (currentMatch != null) {
                TacticalMatchScreen(
                    match = currentMatch,
                    rosterDb = rosterDb,
                    onSwitchMode = viewModel::switchActiveMatchMode,
                    onSelectBuy = viewModel::onSelectBuyOption,
                    onSelectTactic = viewModel::onSelectTacticalAction,
                    onSelectMicro = viewModel::onSelectMicroChoice,
                    onNextRound = viewModel::onNextRound,
                    onBroadcastNextRound = viewModel::onBroadcastNextRound,
                    onFastSim = viewModel::onFastSimMatch,
                    onCompleteMatch = viewModel::completeMatchAndSave
                )
            } else if (preMatchPrepOpen && currentCareer != null && currentOpponent != null) {
                PreMatchPrepScreen(
                    career = currentCareer,
                    teammates = teammates,
                    opponent = currentOpponent,
                    rosterDb = rosterDb,
                    graphicsQuality = settings.graphicsQuality,
                    onBack = viewModel::closePreMatchPrep,
                    onCompleteMapVeto = viewModel::completeMapVeto,
                    onCompletePrepStep = viewModel::completePrepStep,
                    onStart3DMatch = viewModel::launch3DMatch
                )
            } else {
                AnimatedContent(
                    targetState = currentScreen,
                    label = "root_screen_transition"
                ) { screen ->
                    when (screen) {
                        AppScreen.MAIN_MENU -> MainMenuScreen(
                            latestCareer = allCareers.firstOrNull(),
                            totalSaves = allCareers.size,
                            rosterDb = rosterDb,
                            onContinueCareer = viewModel::continueLatestCareer,
                            onNewCareer = { viewModel.navigateTo(AppScreen.NEW_CAREER) },
                            onLoadCareer = { viewModel.navigateTo(AppScreen.LOAD_CAREER) },
                            onOpenDatabase = { viewModel.navigateTo(AppScreen.DATABASE) },
                            onOpenSettings = { viewModel.navigateTo(AppScreen.SETTINGS) },
                            onOpenCredits = { viewModel.navigateTo(AppScreen.CREDITS) }
                        )

                        AppScreen.NEW_CAREER -> OnboardingScreen(
                            rosterDb = rosterDb,
                            onBackToMenu = { viewModel.navigateTo(AppScreen.MAIN_MENU) },
                            onCreateCareer = { nick, full, country, age, avatarIdx, role, style, startLvl, diff, prefPos, startPath, allocation, contract ->
                                viewModel.createCareer(
                                    nickname = nick,
                                    fullName = full,
                                    country = country,
                                    age = age,
                                    avatarIndex = avatarIdx,
                                    role = role,
                                    playStyle = style,
                                    startLevel = startLvl,
                                    difficulty = diff,
                                    preferredPosition = prefPos,
                                    startPath = startPath,
                                    allocation = allocation,
                                    negotiatedContract = contract
                                )
                            }
                        )

                        AppScreen.LOAD_CAREER -> LoadCareerScreen(
                            careers = allCareers,
                            onOpenCareer = viewModel::openCareer,
                            onDeleteCareer = viewModel::deleteCareer,
                            onNewCareer = { viewModel.navigateTo(AppScreen.NEW_CAREER) },
                            onBack = { viewModel.navigateTo(AppScreen.MAIN_MENU) }
                        )

                        AppScreen.DATABASE -> DatabaseScreen(
                            rosterDb = rosterDb,
                            onRefreshDatabase = { viewModel.refreshRosterDatabase() },
                            onBack = { viewModel.navigateTo(AppScreen.MAIN_MENU) }
                        )

                        AppScreen.SETTINGS -> SettingsScreen(
                            settings = settings,
                            onUpdateSettings = viewModel::updateSettings,
                            onTestEndpointRefresh = { url -> viewModel.refreshRosterDatabase(url) },
                            onBack = { viewModel.navigateTo(AppScreen.MAIN_MENU) }
                        )

                        AppScreen.CREDITS -> CreditsScreen(
                            onBack = { viewModel.navigateTo(AppScreen.MAIN_MENU) }
                        )

                        AppScreen.IN_CAREER -> {
                            val career = activeCareer
                            if (career == null) {
                                MainMenuScreen(
                                    latestCareer = allCareers.firstOrNull(),
                                    totalSaves = allCareers.size,
                                    rosterDb = rosterDb,
                                    onContinueCareer = viewModel::continueLatestCareer,
                                    onNewCareer = { viewModel.navigateTo(AppScreen.NEW_CAREER) },
                                    onLoadCareer = { viewModel.navigateTo(AppScreen.LOAD_CAREER) },
                                    onOpenDatabase = { viewModel.navigateTo(AppScreen.DATABASE) },
                                    onOpenSettings = { viewModel.navigateTo(AppScreen.SETTINGS) },
                                    onOpenCredits = { viewModel.navigateTo(AppScreen.CREDITS) }
                                )
                            } else {
                                BackHandler {
                                    if (selectedTab != MainTab.HUB) {
                                        viewModel.selectTab(MainTab.HUB)
                                    } else {
                                        viewModel.returnToMainMenu()
                                    }
                                }

                                BroadcastCareerShell(
                                    career = career,
                                    rosterDb = rosterDb,
                                    selectedTab = selectedTab,
                                    offersCount = offers.size,
                                    onSelectTab = viewModel::selectTab,
                                    onQuickSave = { viewModel.createManualBackup("Быстрое сохранение ${career.formattedDate}") },
                                    onOpenSettings = { viewModel.navigateTo(AppScreen.SETTINGS) },
                                    onReturnToMenu = viewModel::returnToMainMenu
                                ) {
                                    val opponent = leagueTeams.find { it.teamId == career.currentOpponentTeamId }
                                        ?: leagueTeams.firstOrNull { it.teamId != career.teamId }

                                    when (selectedTab) {
                                        MainTab.HUB -> HubScreen(
                                            career = career,
                                            opponent = opponent,
                                            teammates = teammates,
                                            matchHistory = matchHistory,
                                            rosterDb = rosterDb,
                                            recentNews = socialPosts,
                                            offersCount = offers.size,
                                            onOpenPreMatchPrep = viewModel::openPreMatchPrep,
                                            onGoToTraining = { viewModel.selectTab(MainTab.TRAIN) },
                                            onGoToTeam = { viewModel.selectTab(MainTab.TEAM) },
                                            onGoToTransfers = { viewModel.selectTab(MainTab.TRANSFERS) },
                                            onAdvanceDay = viewModel::advanceDay,
                                            onQuickRest = viewModel::quickRest,
                                            onNextWeek = viewModel::advanceToNextWeek,
                                            onQuickBackup = { viewModel.createManualBackup("Снимок ${career.formattedDate}") }
                                        )

                                        MainTab.TEAM -> TeamClubScreen(
                                            career = career,
                                            teammates = teammates,
                                            rosterDb = rosterDb,
                                            onInteractTeammate = viewModel::interactWithTeammate,
                                            onPerformFacilityActivity = viewModel::performFacilityActivity
                                        )

                                        MainTab.TRAIN -> TrainingAndGearScreen(
                                            career = career,
                                            trainingLogs = trainingLogs,
                                            onPerformTraining = viewModel::performTraining
                                        )

                                        MainTab.MATCHES -> {
                                            if (opponent != null && !career.weekMatchPlayed &&
                                                career.teamStatusName != TeamStatus.FREE_AGENT.name &&
                                                career.teamStatusName != TeamStatus.BENCHED.name
                                            ) {
                                                PreMatchPrepScreen(
                                                    career = career,
                                                    teammates = teammates,
                                                    opponent = opponent,
                                                    rosterDb = rosterDb,
                                                    graphicsQuality = settings.graphicsQuality,
                                                    onBack = { viewModel.selectTab(MainTab.HUB) },
                                                    onCompleteMapVeto = viewModel::completeMapVeto,
                                                    onCompletePrepStep = viewModel::completePrepStep,
                                                    onStart3DMatch = viewModel::launch3DMatch
                                                )
                                            } else {
                                                MatchCenterStatusPane(
                                                    career = career,
                                                    onNextWeek = viewModel::advanceToNextWeek,
                                                    onGoToTransfers = { viewModel.selectTab(MainTab.TRANSFERS) },
                                                    onGoToTraining = { viewModel.selectTab(MainTab.TRAIN) }
                                                )
                                            }
                                        }

                                        MainTab.TOURNEY -> TournamentsScreen(
                                            career = career,
                                            leagueTeams = leagueTeams,
                                            matchHistory = matchHistory,
                                            tournamentBracket = tournamentBracket,
                                            socialPosts = socialPosts,
                                            rosterDb = rosterDb
                                        )

                                        MainTab.TRANSFERS -> TransfersAgentScreen(
                                            career = career,
                                            offers = offers,
                                            rosterDb = rosterDb,
                                            onRequestScoutShowcase = viewModel::requestScoutShowcase,
                                            onUpgradeAgent = viewModel::upgradeAgent,
                                            onNegotiateOffer = viewModel::negotiateOffer,
                                            onAcceptOffer = viewModel::acceptTransferOffer,
                                            onDeclineOffer = viewModel::declineTransferOffer,
                                            onRenewContract = viewModel::renewCurrentContract,
                                            onTerminateContract = viewModel::terminateContractToFreeAgent
                                        )

                                        MainTab.MEDIA -> MediaAndSponsorsScreen(
                                            career = career,
                                            socialPosts = socialPosts,
                                            onBuyEquipment = viewModel::buyEquipment,
                                            onRunStream = viewModel::runStream,
                                            onRunAdCampaign = viewModel::runAdCampaign,
                                            onGiveMediaInterview = viewModel::giveMediaInterview,
                                            onSignSponsor = viewModel::signSponsor
                                        )

                                        MainTab.STATS -> StatsAndArchiveScreen(
                                            career = career,
                                            matchHistory = matchHistory,
                                            backups = careerBackups,
                                            autoSaveEnabled = settings.autoSaveEnabled,
                                            onCreateBackup = viewModel::createManualBackup,
                                            onRestoreBackup = viewModel::restoreBackup,
                                            onDeleteBackup = viewModel::deleteBackup
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            pendingInterview?.let { interview ->
                PostMatchInterviewDialog(
                    interview = interview,
                    onSelectTone = viewModel::answerInterview
                )
            }
        }
    }
}

@Composable
private fun MatchCenterStatusPane(
    career: CareerEntity,
    onNextWeek: () -> Unit,
    onGoToTransfers: () -> Unit,
    onGoToTraining: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(GraphiteBg)
            .padding(20.dp),
        contentAlignment = Alignment.Center
    ) {
        TacticalCard(accentColor = BroadcastGold, containerColor = GraphiteSurface, modifier = Modifier.width(460.dp)) {
            Text("МАТЧ-ЦЕНТР", style = MaterialTheme.typography.headlineSmall, color = BroadcastGold)
            Spacer(Modifier.height(8.dp))
            val msg = when {
                career.teamStatusName == TeamStatus.FREE_AGENT.name ->
                    "Ты сейчас свободный агент. Подпиши контракт через своего агента, чтобы выступать в официальных матчах."
                career.teamStatusName == TeamStatus.BENCHED.name ->
                    "Ты на скамейке запасных. Проведи тренировки, чтобы поднять доверие тренера выше 65% и вернуться в основу."
                else ->
                    "Официальный матч этой недели уже завершён! Отдохни, проведи тренировку или перейди к следующей игровой неделе."
            }
            Text(msg, style = MaterialTheme.typography.bodyMedium, color = TextSecondary)
            Spacer(Modifier.height(14.dp))
            when {
                career.teamStatusName == TeamStatus.FREE_AGENT.name ->
                    BroadcastGoldButton("Открыть трансферы", onClick = onGoToTransfers, modifier = Modifier.fillMaxWidth())
                career.teamStatusName == TeamStatus.BENCHED.name ->
                    BroadcastGoldButton("Перейти к тренировкам", onClick = onGoToTraining, modifier = Modifier.fillMaxWidth())
                else ->
                    BroadcastGoldButton("Следующая неделя", onClick = onNextWeek, modifier = Modifier.fillMaxWidth())
            }
        }
    }
}

@Composable
private fun BroadcastCareerShell(
    career: CareerEntity,
    rosterDb: RosterDatabaseSnapshot,
    selectedTab: MainTab,
    offersCount: Int,
    onSelectTab: (MainTab) -> Unit,
    onQuickSave: () -> Unit,
    onOpenSettings: () -> Unit,
    onReturnToMenu: () -> Unit,
    content: @Composable () -> Unit
) {
    val myTeamMeta = rosterDb.teams.find { it.teamId == career.teamId }

    Row(
        modifier = Modifier
            .fillMaxSize()
            .background(GraphiteBg)
            .safeDrawingPadding()
    ) {
        // PRO BROADCAST LEFT SIDEBAR (168.dp — 8 Career Sections + Brand + Settings)
        Surface(
            color = GraphiteSurface,
            border = BorderStroke(1.dp, GraphiteBorder),
            modifier = Modifier
                .fillMaxHeight()
                .width(168.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 8.dp, vertical = 10.dp),
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                // Brand Header
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 6.dp, vertical = 2.dp)
                ) {
                    Surface(
                        color = BroadcastGold.copy(alpha = 0.16f),
                        shape = RoundedCornerShape(7.dp),
                        border = BorderStroke(1.dp, BroadcastGold),
                        modifier = Modifier.size(30.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Text("PC", fontFamily = MonoFontFamily, fontSize = 11.sp, fontWeight = FontWeight.Bold, color = BroadcastGold)
                        }
                    }
                    Column {
                        Text("ProCircuit 26", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = TextPrimary)
                        Text("CS2 PRO CAREER", fontSize = 9.sp, letterSpacing = 0.8.sp, color = TextMuted)
                    }
                }

                Spacer(Modifier.height(8.dp))

                // 8 Main Career Sections
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(3.dp)
                ) {
                    MainTab.entries.forEach { tab ->
                        val selected = selectedTab == tab
                        SidebarNavItem(
                            icon = tabIcon(tab),
                            label = tab.title,
                            selected = selected,
                            badgeCount = if (tab == MainTab.TRANSFERS) offersCount else 0,
                            onClick = { onSelectTab(tab) },
                            modifier = Modifier.testTag("nav_tab_${tab.name.lowercase()}")
                        )
                    }
                }

                HorizontalDivider(color = GraphiteBorder, modifier = Modifier.padding(vertical = 6.dp))

                // Bottom Utility Links (Settings & Main Menu)
                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    SidebarNavItem(
                        icon = Icons.Filled.Settings,
                        label = "Настройки",
                        selected = false,
                        badgeCount = 0,
                        onClick = onOpenSettings,
                        modifier = Modifier.testTag("nav_settings_button")
                    )
                    SidebarNavItem(
                        icon = Icons.Filled.Home,
                        label = "Главное меню",
                        selected = false,
                        badgeCount = 0,
                        onClick = onReturnToMenu,
                        modifier = Modifier.testTag("nav_main_menu_button")
                    )
                }
            }
        }

        // MAIN CONTENT COLUMN (Broadcast Top Telemetry Bar + Active Section)
        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxHeight()
        ) {
            Surface(
                color = GraphiteSurface,
                border = BorderStroke(1.dp, GraphiteBorder),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        OrgCrestBadge(
                            tag = career.teamTag,
                            primaryHex = myTeamMeta?.primaryColorHex ?: "#F5B700",
                            secondaryHex = myTeamMeta?.secondaryColorHex ?: "#12161E",
                            size = 28.dp
                        )
                        Text(
                            text = "${career.nickname} • ${career.teamName}",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = TextPrimary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        PillTag("${career.dayOfWeekShort} • ${career.formattedDate}", BroadcastGold)
                        PillTag("AP ${career.actionPointsLeft}/3", FlowEmerald)
                    }

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        TopMetricChip("$", "${career.money}", BroadcastGold)
                        TopMetricChip("★", "${career.fanbase}", CtBlue)
                        TopMetricChip("ЭН", "${career.energy}%", energyColor(career.energy))
                        IconButton(
                            onClick = onQuickSave,
                            modifier = Modifier
                                .size(38.dp)
                                .testTag("topbar_quick_save_button")
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Save,
                                contentDescription = "Быстрое сохранение",
                                tint = BroadcastGold,
                                modifier = Modifier.size(19.dp)
                            )
                        }
                        Image(
                            painter = painterResource(id = R.drawable.img_player_avatar_1797083563358),
                            contentDescription = "Аватар игрока",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .size(30.dp)
                                .clip(CircleShape)
                                .clickable { onSelectTab(MainTab.STATS) }
                        )
                    }
                }
            }

            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
            ) {
                content()
            }
        }
    }
}

@Composable
private fun SidebarNavItem(
    icon: ImageVector,
    label: String,
    selected: Boolean,
    badgeCount: Int,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        color = if (selected) BroadcastGold else Color.Transparent,
        shape = RoundedCornerShape(8.dp),
        modifier = modifier
            .fillMaxWidth()
            .height(38.dp)
            .clickable(onClick = onClick)
    ) {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(9.dp)
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = label,
                    tint = if (selected) BroadcastGoldDarkInk else TextSecondary,
                    modifier = Modifier.size(18.dp)
                )
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                    color = if (selected) BroadcastGoldDarkInk else TextSecondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            if (badgeCount > 0) {
                Surface(
                    color = if (selected) BroadcastGoldDarkInk else BroadcastGold,
                    shape = CircleShape
                ) {
                    Text(
                        text = "$badgeCount",
                        fontFamily = MonoFontFamily,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (selected) BroadcastGold else BroadcastGoldDarkInk,
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 1.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun TopMetricChip(symbol: String, value: String, color: Color) {
    Surface(
        color = GraphiteCard,
        shape = RoundedCornerShape(7.dp),
        border = BorderStroke(1.dp, GraphiteBorder)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
            horizontalArrangement = Arrangement.spacedBy(4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(symbol, style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold, color = color)
            Text(value, fontFamily = MonoFontFamily, style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold, color = TextPrimary)
        }
    }
}

private fun tabIcon(tab: MainTab): ImageVector = when (tab) {
    MainTab.HUB -> Icons.Filled.Person
    MainTab.TEAM -> Icons.Filled.Groups
    MainTab.TRAIN -> Icons.Filled.FitnessCenter
    MainTab.MATCHES -> Icons.Filled.SportsEsports
    MainTab.TOURNEY -> Icons.Filled.EmojiEvents
    MainTab.TRANSFERS -> Icons.Filled.SwapHoriz
    MainTab.MEDIA -> Icons.Filled.Campaign
    MainTab.STATS -> Icons.Filled.BarChart
}
