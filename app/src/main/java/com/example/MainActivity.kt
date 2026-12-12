package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.FitnessCenter
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.LiveTv
import androidx.compose.material.icons.outlined.EmojiEvents
import androidx.compose.material.icons.outlined.FitnessCenter
import androidx.compose.material.icons.outlined.Groups
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.LiveTv
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Snackbar
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ui.components.PostMatchInterviewDialog
import com.example.ui.screens.HubScreen
import com.example.ui.screens.MediaAndSponsorsScreen
import com.example.ui.screens.OnboardingScreen
import com.example.ui.screens.TacticalMatchScreen
import com.example.ui.screens.TeamAndTransfersScreen
import com.example.ui.screens.TournamentsScreen
import com.example.ui.screens.TrainingAndGearScreen
import com.example.ui.theme.MajorGold
import com.example.ui.theme.ProCircuitTheme
import com.example.viewmodel.CareerViewModel
import com.example.viewmodel.MainTab

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            ProCircuitTheme {
                ProCircuitApp()
            }
        }
    }
}

@Composable
private fun ProCircuitApp(
    viewModel: CareerViewModel = viewModel()
) {
    val allCareers by viewModel.allCareers.collectAsStateWithLifecycle()
    val activeCareer by viewModel.activeCareer.collectAsStateWithLifecycle()
    val teammates by viewModel.teammates.collectAsStateWithLifecycle()
    val offers by viewModel.transferOffers.collectAsStateWithLifecycle()
    val matchHistory by viewModel.matchHistory.collectAsStateWithLifecycle()
    val socialPosts by viewModel.socialPosts.collectAsStateWithLifecycle()
    val leagueTeams by viewModel.leagueTeams.collectAsStateWithLifecycle()
    val selectedTab by viewModel.selectedTab.collectAsStateWithLifecycle()
    val activeMatch by viewModel.activeMatch.collectAsStateWithLifecycle()
    val pendingInterview by viewModel.pendingInterview.collectAsStateWithLifecycle()
    val statusBanner by viewModel.statusBanner.collectAsStateWithLifecycle()

    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(statusBanner) {
        statusBanner?.let { msg ->
            snackbarHostState.showSnackbar(msg)
            viewModel.clearBanner()
        }
    }

    val currentMatch = activeMatch
    val currentCareer = activeCareer

    // Full-screen Tactical Match Tablet takes priority during active match
    if (currentMatch != null) {
        TacticalMatchScreen(
            match = currentMatch,
            onSelectBuy = viewModel::onSelectBuyOption,
            onSelectTactic = viewModel::onSelectTacticalAction,
            onSelectMicro = viewModel::onSelectMicroChoice,
            onNextRound = viewModel::onNextRound,
            onFastSim = viewModel::onFastSimMatch,
            onCompleteMatch = viewModel::completeMatchAndSave
        )
        return
    }

    // Career Slot Picker / New Player Creation
    if (currentCareer == null) {
        OnboardingScreen(
            existingCareers = allCareers,
            onOpenCareer = viewModel::openCareer,
            onCreateCareer = viewModel::createCareer,
            onDeleteCareer = viewModel::deleteCareer
        )
        return
    }

    // Back gesture from secondary tabs returns to Hub tab
    BackHandler(enabled = selectedTab != MainTab.HUB) {
        viewModel.selectTab(MainTab.HUB)
    }

    // Post-match interview overlay
    pendingInterview?.let { interview ->
        PostMatchInterviewDialog(
            interview = interview,
            onSelectTone = viewModel::answerInterview
        )
    }

    val opponent = remember(leagueTeams, currentCareer.currentOpponentTeamId) {
        leagueTeams.find { it.teamId == currentCareer.currentOpponentTeamId }
    }

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        val useRail = maxWidth >= 600.dp

        if (useRail) {
            Row(modifier = Modifier.fillMaxSize()) {
                NavigationRail(
                    containerColor = MaterialTheme.colorScheme.surface,
                    modifier = Modifier
                        .fillMaxHeight()
                        .statusBarsPadding()
                ) {
                    MainTab.entries.forEach { tab ->
                        val selected = tab == selectedTab
                        NavigationRailItem(
                            selected = selected,
                            onClick = { viewModel.selectTab(tab) },
                            icon = { TabIconWithBadge(tab, selected, offers.size) },
                            label = { Text(tab.title, style = MaterialTheme.typography.labelSmall) },
                            colors = NavigationRailItemDefaults.colors(
                                selectedIconColor = MajorGold,
                                selectedTextColor = MajorGold,
                                indicatorColor = MaterialTheme.colorScheme.primaryContainer
                            ),
                            modifier = Modifier.testTag("nav_${tab.name.lowercase()}")
                        )
                    }
                }
                Scaffold(
                    containerColor = MaterialTheme.colorScheme.background,
                    snackbarHost = {
                        SnackbarHost(snackbarHostState) { data ->
                            Snackbar(
                                snackbarData = data,
                                containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                                contentColor = MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                ) { innerPadding ->
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(innerPadding),
                        contentAlignment = Alignment.TopCenter
                    ) {
                        Box(modifier = Modifier.widthIn(max = 760.dp)) {
                            ActiveTabContent(
                                tab = selectedTab,
                                career = currentCareer,
                                opponent = opponent,
                                teammates = teammates,
                                offers = offers,
                                socialPosts = socialPosts,
                                leagueTeams = leagueTeams,
                                matchHistory = matchHistory,
                                viewModel = viewModel
                            )
                        }
                    }
                }
            }
        } else {
            Scaffold(
                containerColor = MaterialTheme.colorScheme.background,
                contentWindowInsets = WindowInsets.navigationBars,
                snackbarHost = {
                    SnackbarHost(snackbarHostState) { data ->
                        Snackbar(
                            snackbarData = data,
                            containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                            contentColor = MaterialTheme.colorScheme.onSurface
                        )
                    }
                },
                bottomBar = {
                    NavigationBar(
                        containerColor = MaterialTheme.colorScheme.surface,
                        windowInsets = WindowInsets.navigationBars
                    ) {
                        MainTab.entries.forEach { tab ->
                            val selected = tab == selectedTab
                            NavigationBarItem(
                                selected = selected,
                                onClick = { viewModel.selectTab(tab) },
                                icon = { TabIconWithBadge(tab, selected, offers.size) },
                                label = {
                                    Text(
                                        text = tab.title,
                                        style = MaterialTheme.typography.labelSmall,
                                        maxLines = 1
                                    )
                                },
                                colors = NavigationBarItemDefaults.colors(
                                    selectedIconColor = MajorGold,
                                    selectedTextColor = MajorGold,
                                    indicatorColor = MaterialTheme.colorScheme.primaryContainer,
                                    unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                    unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant
                                ),
                                modifier = Modifier.testTag("nav_${tab.name.lowercase()}")
                            )
                        }
                    }
                }
            ) { innerPadding ->
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .statusBarsPadding()
                        .padding(innerPadding)
                ) {
                    ActiveTabContent(
                        tab = selectedTab,
                        career = currentCareer,
                        opponent = opponent,
                        teammates = teammates,
                        offers = offers,
                        socialPosts = socialPosts,
                        leagueTeams = leagueTeams,
                        matchHistory = matchHistory,
                        viewModel = viewModel
                    )
                }
            }
        }
    }
}

@Composable
private fun ActiveTabContent(
    tab: MainTab,
    career: com.example.data.local.CareerEntity,
    opponent: com.example.data.local.LeagueTeamEntity?,
    teammates: List<com.example.data.local.TeammateEntity>,
    offers: List<com.example.data.local.TransferOfferEntity>,
    socialPosts: List<com.example.data.local.SocialPostEntity>,
    leagueTeams: List<com.example.data.local.LeagueTeamEntity>,
    matchHistory: List<com.example.data.local.MatchHistoryEntity>,
    viewModel: CareerViewModel
) {
    when (tab) {
        MainTab.HUB -> HubScreen(
            career = career,
            opponent = opponent,
            offersCount = offers.size,
            onStartMatch = viewModel::startUpcomingMatch,
            onNextWeek = viewModel::advanceToNextWeek,
            onQuickAction = viewModel::performTraining,
            onSwitchCareer = viewModel::closeCareerToMenu
        )
        MainTab.TRAIN -> TrainingAndGearScreen(
            career = career,
            onPerformTraining = viewModel::performTraining,
            onBuyEquipment = viewModel::buyEquipment
        )
        MainTab.TEAM -> TeamAndTransfersScreen(
            career = career,
            teammates = teammates,
            offers = offers,
            onInteractTeammate = viewModel::interactWithTeammate,
            onRequestScoutShowcase = viewModel::requestScoutShowcase,
            onNegotiateOffer = viewModel::negotiateOffer,
            onAcceptOffer = viewModel::acceptTransferOffer,
            onDeclineOffer = viewModel::declineTransferOffer
        )
        MainTab.MEDIA -> MediaAndSponsorsScreen(
            career = career,
            socialPosts = socialPosts,
            onRunStream = viewModel::runStream,
            onSignSponsor = viewModel::signSponsor
        )
        MainTab.TOURNEY -> TournamentsScreen(
            career = career,
            leagueTeams = leagueTeams,
            matchHistory = matchHistory
        )
    }
}

@Composable
private fun TabIconWithBadge(tab: MainTab, selected: Boolean, offersCount: Int) {
    val icon: ImageVector = when (tab) {
        MainTab.HUB -> if (selected) Icons.Filled.Home else Icons.Outlined.Home
        MainTab.TRAIN -> if (selected) Icons.Filled.FitnessCenter else Icons.Outlined.FitnessCenter
        MainTab.TEAM -> if (selected) Icons.Filled.Groups else Icons.Outlined.Groups
        MainTab.MEDIA -> if (selected) Icons.Filled.LiveTv else Icons.Outlined.LiveTv
        MainTab.TOURNEY -> if (selected) Icons.Filled.EmojiEvents else Icons.Outlined.EmojiEvents
    }
    if (tab == MainTab.TEAM && offersCount > 0) {
        BadgedBox(badge = { Badge { Text("$offersCount") } }) {
            Icon(imageVector = icon, contentDescription = tab.title)
        }
    } else {
        Icon(imageVector = icon, contentDescription = tab.title)
    }
}
