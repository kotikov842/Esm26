package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.animation.AnimatedContent
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.Dashboard
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.FitnessCenter
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Newspaper
import androidx.compose.material.icons.filled.Save
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.local.CareerEntity
import com.example.data.roster.RosterDatabaseSnapshot
import com.example.ui.components.OrgCrestBadge
import com.example.ui.components.PillTag
import com.example.ui.components.PostMatchInterviewDialog
import com.example.ui.components.energyColor
import com.example.ui.components.tiltColor
import com.example.ui.screens.CreditsScreen
import com.example.ui.screens.DatabaseScreen
import com.example.ui.screens.HubScreen
import com.example.ui.screens.LoadCareerScreen
import com.example.ui.screens.MainMenuScreen
import com.example.ui.screens.Match3DScreen
import com.example.ui.screens.MediaAndSponsorsScreen
import com.example.ui.screens.NewsAndBackupsScreen
import com.example.ui.screens.OnboardingScreen
import com.example.ui.screens.PreMatchPrepScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.screens.TacticalMatchScreen
import com.example.ui.screens.TeamAndTransfersScreen
import com.example.ui.screens.TournamentsScreen
import com.example.ui.screens.TrainingAndGearScreen
import com.example.ui.theme.EsportsTeal
import com.example.ui.theme.FlowEmerald
import com.example.ui.theme.MajorGold
import com.example.ui.theme.MonoFontFamily
import com.example.ui.theme.ObsidianBg
import com.example.ui.theme.ObsidianSurface
import com.example.ui.theme.ProCircuitTheme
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
        containerColor = ObsidianBg,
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
                // Full-screen OpenGL ES 3.0 Top-Down 3D Match Viewer & Post-Match Scoreboard
                Match3DScreen(
                    match = current3DMatch,
                    graphicsQuality = settings.graphicsQuality,
                    onTogglePause = viewModel::toggle3DPause,
                    onSetSpeed = viewModel::set3DSpeed,
                    onSetCameraFocus = viewModel::set3DCameraFocus,
                    onFastSim = viewModel::fastSim3DMatch,
                    onCompleteMatch = viewModel::complete3DMatchAndSave
                )
            } else if (currentMatch != null) {
                // Legacy 2D Tactical Tablet Simulator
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
                // Pre-Match Preparation Screen before launching the 3D Arena
                PreMatchPrepScreen(
                    career = currentCareer,
                    teammates = teammates,
                    opponent = currentOpponent,
                    rosterDb = rosterDb,
                    graphicsQuality = settings.graphicsQuality,
                    onBack = viewModel::closePreMatchPrep,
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

                                LandscapeCareerShell(
                                    career = career,
                                    rosterDb = rosterDb,
                                    selectedTab = selectedTab,
                                    offersCount = offers.size,
                                    onSelectTab = viewModel::selectTab,
                                    onQuickSave = { viewModel.createManualBackup("Быстрое сохранение ${career.formattedDate}") },
                                    onReturnToMenu = viewModel::returnToMainMenu
                                ) {
                                    val opponent = leagueTeams.find { it.teamId == career.currentOpponentTeamId }
                                        ?: leagueTeams.firstOrNull { it.teamId != career.teamId }

                                    when (selectedTab) {
                                        MainTab.HUB -> HubScreen(
                                            career = career,
                                            opponent = opponent,
                                            teammates = teammates,
                                            rosterDb = rosterDb,
                                            recentNews = socialPosts,
                                            offersCount = offers.size,
                                            onOpenPreMatchPrep = viewModel::openPreMatchPrep,
                                            onGoToTraining = { viewModel.selectTab(MainTab.TRAIN) },
                                            onGoToTeam = { viewModel.selectTab(MainTab.TEAM) },
                                            onNextWeek = viewModel::advanceToNextWeek,
                                            onQuickBackup = { viewModel.createManualBackup("Снимок ${career.formattedDate}") }
                                        )

                                        MainTab.TRAIN -> TrainingAndGearScreen(
                                            career = career,
                                            trainingLogs = trainingLogs,
                                            onPerformTraining = viewModel::performTraining
                                        )

                                        MainTab.TEAM -> TeamAndTransfersScreen(
                                            career = career,
                                            teammates = teammates,
                                            offers = offers,
                                            rosterDb = rosterDb,
                                            onInteractTeammate = viewModel::interactWithTeammate,
                                            onRenewContract = viewModel::renewCurrentContract,
                                            onTerminateContract = viewModel::terminateContractToFreeAgent,
                                            onRequestScoutShowcase = viewModel::requestScoutShowcase,
                                            onNegotiateOffer = viewModel::negotiateOffer,
                                            onAcceptOffer = viewModel::acceptTransferOffer,
                                            onDeclineOffer = viewModel::declineTransferOffer
                                        )

                                        MainTab.TOURNEY -> TournamentsScreen(
                                            career = career,
                                            leagueTeams = leagueTeams,
                                            matchHistory = matchHistory,
                                            tournamentBracket = tournamentBracket,
                                            rosterDb = rosterDb
                                        )

                                        MainTab.ECONOMY -> MediaAndSponsorsScreen(
                                            career = career,
                                            onBuyEquipment = viewModel::buyEquipment,
                                            onRunStream = viewModel::runStream,
                                            onSignSponsor = viewModel::signSponsor
                                        )

                                        MainTab.NEWS -> NewsAndBackupsScreen(
                                            career = career,
                                            posts = socialPosts,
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

            // Post-Match Press Interview Dialog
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
private fun LandscapeCareerShell(
    career: CareerEntity,
    rosterDb: RosterDatabaseSnapshot,
    selectedTab: MainTab,
    offersCount: Int,
    onSelectTab: (MainTab) -> Unit,
    onQuickSave: () -> Unit,
    onReturnToMenu: () -> Unit,
    content: @Composable () -> Unit
) {
    val myTeamMeta = rosterDb.teams.find { it.teamId == career.teamId }

    Row(
        modifier = Modifier
            .fillMaxSize()
            .background(ObsidianBg)
            .safeDrawingPadding()
    ) {
        // COMPACT LEFT SIDEBAR NAVIGATION RAIL (+12% legibility & touch target sizing)
        NavigationRail(
            modifier = Modifier
                .fillMaxHeight()
                .width(90.dp),
            containerColor = ObsidianSurface,
            header = {
                IconButton(
                    onClick = onReturnToMenu,
                    modifier = Modifier
                        .padding(top = 4.dp)
                        .testTag("nav_main_menu_button")
                ) {
                    Icon(
                        imageVector = Icons.Filled.Home,
                        contentDescription = "Главное меню",
                        tint = EsportsTeal,
                        modifier = Modifier.size(24.dp)
                    )
                }
            }
        ) {
            Column(
                modifier = Modifier
                    .weight(1f)
                    .verticalScroll(rememberScrollState()),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                MainTab.entries.forEach { tab ->
                    val icon = tabIcon(tab)
                    val selected = selectedTab == tab
                    NavigationRailItem(
                        selected = selected,
                        onClick = { onSelectTab(tab) },
                        icon = {
                            if (tab == MainTab.TEAM && offersCount > 0) {
                                BadgedBox(badge = { Badge(containerColor = MajorGold) { Text("$offersCount", color = ObsidianBg) } }) {
                                    Icon(icon, contentDescription = tab.title, modifier = Modifier.size(22.dp))
                                }
                            } else {
                                Icon(icon, contentDescription = tab.title, modifier = Modifier.size(22.dp))
                            }
                        },
                        label = {
                            Text(
                                text = tab.title,
                                style = MaterialTheme.typography.labelSmall,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        },
                        colors = NavigationRailItemDefaults.colors(
                            selectedIconColor = EsportsTeal,
                            selectedTextColor = EsportsTeal,
                            indicatorColor = EsportsTeal.copy(alpha = 0.16f),
                            unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                            unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant
                        ),
                        modifier = Modifier.testTag("nav_tab_${tab.name.lowercase()}")
                    )
                }
            }
        }

        // MAIN CONTENT COLUMN (Compact Top Status Strip + Active Landscape Tab Screen)
        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxHeight()
        ) {
            // Compact Top Telemetry Bar
            Surface(
                color = ObsidianSurface,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.55f)),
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
                            primaryHex = myTeamMeta?.primaryColorHex ?: "#14B8A6",
                            secondaryHex = myTeamMeta?.secondaryColorHex ?: "#0F172A",
                            size = 30.dp
                        )
                        Text(
                            text = "${career.nickname} • ${career.teamName}",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        PillTag(career.formattedDate, EsportsTeal)
                        PillTag("AP ${career.actionPointsLeft}/3", FlowEmerald)
                    }

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        StatusMiniChip("БАЛАНС", "$${career.money}", MajorGold)
                        StatusMiniChip("ЭНЕРГИЯ", "${career.energy}%", energyColor(career.energy))
                        StatusMiniChip("ТИЛЬТ", "${career.tilt}%", tiltColor(career.tilt))
                        IconButton(
                            onClick = onQuickSave,
                            modifier = Modifier
                                .size(40.dp)
                                .testTag("topbar_quick_save_button")
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Save,
                                contentDescription = "Быстрое сохранение",
                                tint = EsportsTeal,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                }
            }

            // Active Tab Content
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
private fun StatusMiniChip(label: String, value: String, color: Color) {
    Surface(
        color = ObsidianBg,
        shape = RoundedCornerShape(6.dp),
        border = BorderStroke(1.dp, color.copy(alpha = 0.4f))
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
            horizontalArrangement = Arrangement.spacedBy(4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text(
                text = value,
                fontFamily = MonoFontFamily,
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.Bold,
                color = color
            )
        }
    }
}

private fun tabIcon(tab: MainTab): ImageVector = when (tab) {
    MainTab.HUB -> Icons.Filled.Dashboard
    MainTab.TRAIN -> Icons.Filled.FitnessCenter
    MainTab.TEAM -> Icons.Filled.Groups
    MainTab.TOURNEY -> Icons.Filled.EmojiEvents
    MainTab.ECONOMY -> Icons.Filled.AccountBalanceWallet
    MainTab.NEWS -> Icons.Filled.Newspaper
}
