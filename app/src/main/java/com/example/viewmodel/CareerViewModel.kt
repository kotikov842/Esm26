package com.example.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.local.AppDatabase
import com.example.data.local.CareerBackupEntity
import com.example.data.local.CareerEntity
import com.example.data.local.LeagueTeamEntity
import com.example.data.local.MatchHistoryEntity
import com.example.data.local.SocialPostEntity
import com.example.data.local.TeammateEntity
import com.example.data.local.TournamentMatchEntity
import com.example.data.local.TrainingLogEntity
import com.example.data.local.TransferOfferEntity
import com.example.data.model.AdCampaignBlueprint
import com.example.data.model.AgentBlueprint
import com.example.data.model.CareerDifficulty
import com.example.data.model.CareerStartPath
import com.example.data.model.CompetitiveTier
import com.example.data.model.EquipmentItem
import com.example.data.model.FacilityActivity
import com.example.data.model.GameCatalog
import com.example.data.model.GraphicsQuality
import com.example.data.model.MatchFormat
import com.example.data.model.PlayStyle
import com.example.data.model.PlayerRole
import com.example.data.model.PreferredPosition
import com.example.data.model.SponsorBlueprint
import com.example.data.model.TacticalGameplan
import com.example.data.model.TeamStatus
import com.example.data.model.TrainingIntensity
import com.example.data.model.TrainingType
import com.example.data.repository.CareerRepository
import com.example.data.repository.NegotiatedContractTerms
import com.example.data.repository.StartingAttributeAllocation
import com.example.data.roster.RosterDatabaseSnapshot
import com.example.domain.BuyOption
import com.example.domain.GearBonusCalculator
import com.example.domain.MatchPhase
import com.example.domain.MatchState
import com.example.domain.MatchViewMode
import com.example.domain.MicroChoice
import com.example.domain.TacticalAction
import com.example.domain.TacticalMatchEngine
import com.example.engine3d.Arena3DMatchEngine
import com.example.engine3d.Arena3DMatchState
import com.example.engine3d.CameraFocusMode
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlin.math.roundToInt
import kotlin.random.Random

enum class AppScreen {
    MAIN_MENU,
    NEW_CAREER,
    LOAD_CAREER,
    DATABASE,
    SETTINGS,
    CREDITS,
    IN_CAREER
}

enum class MainTab(val title: String) {
    HUB("Карьера"),
    TEAM("Команда"),
    TRAIN("Тренировки"),
    MATCHES("Матчи"),
    TOURNEY("Турниры"),
    TRANSFERS("Трансферы"),
    MEDIA("Медиа"),
    STATS("Статистика")
}

enum class StreamOption(
    val title: String,
    val subtitle: String,
    val energyCost: Int,
    val baseIncome: Int,
    val baseFans: Int,
    val tiltDelta: Int
) {
    FPL_GRIND("FPL / FACEIT Гринд", "Потные матчи на высокий ELO, солидный прирост фанатов", 20, 210, 150, +4),
    AIM_CHALLENGE("Аим-челлендж со зрителями", "Шоу-дуэли 1v1, высокий донат и позитив", 16, 290, 120, -2),
    CHILL_QA("Чилл-стрим и ответы чату", "Укрепляет репутацию и снимает усталость", 11, 130, 90, -7)
}

enum class LockerRoomAction(val title: String, val subtitle: String, val energyCost: Int) {
    DUO_QUEUE("Дуо FACEIT", "+8 Доверие, +6 Синергия", 12),
    TALK_CONFLICT("Поговорить", "+10 Доверие, +Мораль", 6),
    REVIEW_TOGETHER("Разбор демки", "+6 Синергия, +Химия", 10)
}

enum class InterviewTone(val title: String, val subtitle: String) {
    HUMBLE("Скромный профи", "+5 Доверие тренера, +4 Химия, +2 Репутация"),
    SHOWMAN("Дерзкий шоумен", "+Фанаты (x2), +5 Репутация, хайп в медиа"),
    COLD_GRINDER("Холодный гриндер", "+6 Форма, +5 Мораль, -8 Тильт")
}

data class PendingInterview(
    val opponentName: String,
    val isWin: Boolean,
    val scoreLine: String,
    val rating: Float,
    val question: String
)

data class AppSettings(
    val defaultMatchMode: MatchViewMode = MatchViewMode.TACTICAL_TABLET,
    val graphicsQuality: GraphicsQuality = GraphicsQuality.MEDIUM,
    val autoSaveEnabled: Boolean = true,
    val showDetailedTelemetry: Boolean = true,
    val rosterEndpointUrl: String = ""
)

@OptIn(ExperimentalCoroutinesApi::class)
class CareerViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = CareerRepository(
        application.applicationContext,
        AppDatabase.getInstance(application).careerDao()
    )

    val allCareers: StateFlow<List<CareerEntity>> = repository.observeAllCareers()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private val _currentScreen = MutableStateFlow(AppScreen.MAIN_MENU)
    val currentScreen: StateFlow<AppScreen> = _currentScreen.asStateFlow()

    private val _activeCareerId = MutableStateFlow<Long?>(null)
    val activeCareerId: StateFlow<Long?> = _activeCareerId.asStateFlow()

    val activeCareer: StateFlow<CareerEntity?> = _activeCareerId
        .flatMapLatest { id -> if (id == null) flowOf(null) else repository.observeCareer(id) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    val teammates: StateFlow<List<TeammateEntity>> = _activeCareerId
        .flatMapLatest { id -> if (id == null) flowOf(emptyList()) else repository.observeTeammates(id) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val transferOffers: StateFlow<List<TransferOfferEntity>> = _activeCareerId
        .flatMapLatest { id -> if (id == null) flowOf(emptyList()) else repository.observeOffers(id) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val matchHistory: StateFlow<List<MatchHistoryEntity>> = _activeCareerId
        .flatMapLatest { id -> if (id == null) flowOf(emptyList()) else repository.observeMatchHistory(id) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val socialPosts: StateFlow<List<SocialPostEntity>> = _activeCareerId
        .flatMapLatest { id -> if (id == null) flowOf(emptyList()) else repository.observeSocialPosts(id) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val leagueTeams: StateFlow<List<LeagueTeamEntity>> = _activeCareerId
        .flatMapLatest { id -> if (id == null) flowOf(emptyList()) else repository.observeLeagueTeams(id) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val trainingLogs: StateFlow<List<TrainingLogEntity>> = _activeCareerId
        .flatMapLatest { id -> if (id == null) flowOf(emptyList()) else repository.observeTrainingLogs(id) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val tournamentBracket: StateFlow<List<TournamentMatchEntity>> = _activeCareerId
        .flatMapLatest { id -> if (id == null) flowOf(emptyList()) else repository.observeTournamentBracket(id) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val careerBackups: StateFlow<List<CareerBackupEntity>> = _activeCareerId
        .flatMapLatest { id -> if (id == null) flowOf(emptyList()) else repository.observeBackups(id) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private val _rosterDatabase = MutableStateFlow(repository.loadRosterDatabase())
    val rosterDatabase: StateFlow<RosterDatabaseSnapshot> = _rosterDatabase.asStateFlow()

    private val _settings = MutableStateFlow(AppSettings())
    val settings: StateFlow<AppSettings> = _settings.asStateFlow()

    private val _selectedTab = MutableStateFlow(MainTab.HUB)
    val selectedTab: StateFlow<MainTab> = _selectedTab.asStateFlow()

    private val _activeMatch = MutableStateFlow<MatchState?>(null)
    val activeMatch: StateFlow<MatchState?> = _activeMatch.asStateFlow()

    private val _preMatchPrepOpen = MutableStateFlow(false)
    val preMatchPrepOpen: StateFlow<Boolean> = _preMatchPrepOpen.asStateFlow()

    private val _active3DMatch = MutableStateFlow<Arena3DMatchState?>(null)
    val active3DMatch: StateFlow<Arena3DMatchState?> = _active3DMatch.asStateFlow()

    private var matchLoopJob: Job? = null

    private val _pendingInterview = MutableStateFlow<PendingInterview?>(null)
    val pendingInterview: StateFlow<PendingInterview?> = _pendingInterview.asStateFlow()

    private val _statusBanner = MutableStateFlow<String?>(null)
    val statusBanner: StateFlow<String?> = _statusBanner.asStateFlow()

    fun navigateTo(screen: AppScreen) {
        _currentScreen.value = screen
    }

    fun selectTab(tab: MainTab) {
        _selectedTab.value = tab
    }

    fun clearBanner() {
        _statusBanner.value = null
    }

    private fun postBanner(msg: String) {
        _statusBanner.value = msg
    }

    fun updateSettings(transform: (AppSettings) -> AppSettings) {
        _settings.value = transform(_settings.value)
    }

    fun refreshRosterDatabase(customUrl: String? = null) {
        viewModelScope.launch {
            val url = customUrl ?: _settings.value.rosterEndpointUrl
            val (snapshot, message) = repository.refreshRosterDatabase(url)
            _rosterDatabase.value = snapshot
            postBanner(message)
        }
    }

    fun continueLatestCareer() {
        val latest = allCareers.value.firstOrNull()
        if (latest != null) {
            openCareer(latest.id)
        } else {
            _currentScreen.value = AppScreen.NEW_CAREER
        }
    }

    fun openCareer(careerId: Long) {
        viewModelScope.launch {
            val loaded = runCatching { repository.getCareer(careerId) }.getOrNull()
            if (loaded == null) {
                postBanner("Ошибка загрузки сохранения #$careerId — слот не найден или повреждён.")
                return@launch
            }
            _activeCareerId.value = careerId
            _selectedTab.value = MainTab.HUB
            _currentScreen.value = AppScreen.IN_CAREER
        }
    }

    fun returnToMainMenu() {
        matchLoopJob?.cancel()
        matchLoopJob = null
        _activeMatch.value = null
        _active3DMatch.value = null
        _preMatchPrepOpen.value = false
        _pendingInterview.value = null
        _currentScreen.value = AppScreen.MAIN_MENU
    }

    fun createCareer(
        nickname: String,
        fullName: String,
        country: String,
        age: Int,
        avatarIndex: Int,
        role: PlayerRole,
        playStyle: PlayStyle,
        startLevel: Int,
        difficulty: CareerDifficulty,
        preferredPosition: PreferredPosition = PreferredPosition.MID_ROTATOR,
        startPath: CareerStartPath = CareerStartPath.ACADEMY_PLAYER,
        allocation: StartingAttributeAllocation = StartingAttributeAllocation(),
        negotiatedContract: NegotiatedContractTerms? = null
    ) {
        viewModelScope.launch {
            val id = repository.createNewCareer(
                nickname = nickname,
                fullName = fullName,
                country = country,
                age = age,
                avatarIndex = avatarIndex,
                role = role,
                playStyle = playStyle,
                startLevel = startLevel,
                difficulty = difficulty,
                preferredPosition = preferredPosition,
                startPath = startPath,
                allocation = allocation,
                negotiatedContract = negotiatedContract
            )
            _activeCareerId.value = id
            _selectedTab.value = MainTab.HUB
            _preMatchPrepOpen.value = false
            _active3DMatch.value = null
            _currentScreen.value = AppScreen.IN_CAREER
            val clubName = negotiatedContract?.let { nc ->
                _rosterDatabase.value.teams.find { it.teamId == nc.teamId }?.name
            }
            val clubMsg = clubName ?: if (startPath == CareerStartPath.FREE_AGENT) "Рынок свободных агентов" else "новая команда"
            postBanner("Карьера $nickname создана ($clubMsg)! Первые дни в клубе: изучи состав и план тренировок.")
        }
    }

    fun deleteCareer(careerId: Long) {
        viewModelScope.launch {
            if (_activeCareerId.value == careerId) _activeCareerId.value = null
            repository.deleteCareer(careerId)
            postBanner("Слот карьеры удалён.")
        }
    }

    fun createManualBackup(label: String = "Ручное сохранение") {
        val career = activeCareer.value ?: return
        viewModelScope.launch {
            repository.createBackupSnapshot(career, label)
            postBanner("Резервная копия «$label» сохранена (${career.formattedDate}).")
        }
    }

    fun restoreBackup(backup: CareerBackupEntity) {
        val career = activeCareer.value ?: return
        viewModelScope.launch {
            val result = repository.restoreFromBackup(career, backup)
            if (result.isSuccess) {
                postBanner("Карьера восстановлена из копии от ${backup.dateLabel}!")
            } else {
                postBanner("Ошибка восстановления копии: файл снимка повреждён.")
            }
        }
    }

    fun deleteBackup(backupId: Long) {
        viewModelScope.launch {
            repository.deleteBackup(backupId)
            postBanner("Резервная копия удалена.")
        }
    }

    // =========================================================================
    // GRADUAL 11-ATTRIBUTE TRAINING & PROGRESSION SYSTEM
    // =========================================================================

    fun performTraining(type: TrainingType, intensity: TrainingIntensity) {
        val career = activeCareer.value ?: return
        if (career.actionPointsLeft <= 0) {
            postBanner("Слоты недели исчерпаны — сыграй матч или перейди к следующей неделе.")
            return
        }
        if (type.cost > career.money) {
            postBanner("Недостаточно средств (нужно $${type.cost}).")
            return
        }
        val fatigueCost = (type.baseFatigue * intensity.fatigueMult).roundToInt()
        if (fatigueCost > 0 && career.energy < fatigueCost) {
            postBanner("Слишком высокая усталость (энергия ${career.energy}%). Выбери отдых или лёгкую интенсивность.")
            return
        }

        viewModelScope.launch {
            val bonuses = GearBonusCalculator.calculate(career)
            val difficulty = CareerDifficulty.entries.find { it.name == career.difficultyName } ?: CareerDifficulty.PRO

            // Recovery actions
            if (type == TrainingType.REST_RECOVERY || type == TrainingType.SPORTS_PSYCHOLOGIST) {
                val energyGain = if (type == TrainingType.REST_RECOVERY) 32 + bonuses.energyRecoveryBonus else 12
                val tiltDrop = if (type == TrainingType.REST_RECOVERY) 14 + bonuses.moraleResistBonus / 2 else 28 + bonuses.moraleResistBonus
                val moraleGain = if (type == TrainingType.REST_RECOVERY) 7 else 14
                val formGain = if (type == TrainingType.REST_RECOVERY) 3 else 7

                val updated = career.copy(
                    actionPointsLeft = career.actionPointsLeft - 1,
                    money = career.money - type.cost,
                    totalExpenses = career.totalExpenses + type.cost,
                    energy = (career.energy + energyGain).coerceAtMost(100),
                    tilt = (career.tilt - tiltDrop).coerceAtLeast(0),
                    morale = (career.morale + moraleGain).coerceAtMost(100),
                    form = (career.form + formGain).coerceAtMost(100)
                )
                repository.updateCareer(updated)
                repository.insertTrainingLog(
                    TrainingLogEntity(
                        careerId = career.id,
                        trainingTitle = type.title,
                        intensityTitle = "Восстановление",
                        dateLabel = career.formattedDate,
                        summary = "+$energyGain Энергия, -$tiltDrop Тильт, +$moraleGain Мораль"
                    )
                )
                postBanner("${type.title}: энергия +$energyGain, тильт -$tiltDrop, мораль +$moraleGain.")
                return@launch
            }

            // Realistic gradual skill XP: age curve + potential ceiling + intensity + gear program bonus
            val ageFactor = when {
                career.age <= 20 -> 1.15f
                career.age <= 24 -> 1.0f
                career.age <= 27 -> 0.82f
                else -> 0.65f
            }
            val gearXpMult = 1f + (bonuses.xpBonusPct / 100f)
            val xpPerSkill = (58f * intensity.xpMult * difficulty.xpMultiplier * ageFactor * gearXpMult).roundToInt()

            val xpMap = career.skillXpMap()
            val gainsText = mutableListOf<String>()
            var updated = career.copy(
                actionPointsLeft = career.actionPointsLeft - 1,
                money = career.money - type.cost,
                totalExpenses = career.totalExpenses + type.cost,
                energy = (career.energy - fatigueCost).coerceIn(0, 100)
            )

            fun applyXp(key: String, currentVal: Int, label: String, setter: (CareerEntity, Int) -> CareerEntity) {
                val cap = career.potential.coerceAtMost(99)
                val effectiveXp = if (currentVal >= cap) xpPerSkill / 4 else xpPerSkill
                val totalXp = (xpMap[key] ?: 0) + effectiveXp
                val pointsGained = totalXp / 100
                xpMap[key] = totalXp % 100
                if (pointsGained > 0 && currentVal < 99) {
                    val newVal = (currentVal + pointsGained).coerceAtMost(99)
                    updated = setter(updated, newVal)
                    gainsText.add("$label +$pointsGained")
                } else {
                    gainsText.add("$label +${effectiveXp}% XP")
                }
            }

            type.primarySkills.forEach { sk ->
                when (sk) {
                    "aim" -> applyXp("aim", updated.aim, "Aim") { c, v -> c.copy(aim = v) }
                    "reflex" -> applyXp("reflex", updated.reflex, "Reflex") { c, v -> c.copy(reflex = v) }
                    "crosshairPlacement" -> applyXp("crosshairPlacement", updated.crosshairPlacement, "Crosshair") { c, v -> c.copy(crosshairPlacement = v) }
                    "sprayControl" -> applyXp("sprayControl", updated.sprayControl, "Spray") { c, v -> c.copy(sprayControl = v) }
                    "movement" -> applyXp("movement", updated.movement, "Movement") { c, v -> c.copy(movement = v) }
                    "gameSense" -> applyXp("gameSense", updated.gameSense, "Game Sense") { c, v -> c.copy(gameSense = v) }
                    "positioning" -> applyXp("positioning", updated.positioning, "Positioning") { c, v -> c.copy(positioning = v) }
                    "clutch" -> applyXp("clutch", updated.clutch, "Clutch") { c, v -> c.copy(clutch = v) }
                    "utilityUsage" -> applyXp("utilityUsage", updated.utility, "Utility") { c, v -> c.copy(utility = v) }
                    "communication" -> applyXp("communication", updated.communication, "Comm") { c, v -> c.copy(communication = v) }
                    "consistency" -> applyXp("consistency", updated.consistency, "Consistency") { c, v -> c.copy(consistency = v) }
                }
            }

            val demoBoost = if (type == TrainingType.DEMO_REVIEW) (updated.demoPrepBonus + 6).coerceAtMost(15) else updated.demoPrepBonus
            val chemBoost = if (type == TrainingType.TACTICAL_TRAINING) (updated.teamChemistry + 3).coerceAtMost(100) else updated.teamChemistry
            val tiltPenalty = if (intensity == TrainingIntensity.INTENSE && updated.energy < 35) 7 else 2
            val mapMap = updated.mapMasteryMap().toMutableMap()
            if (type == TrainingType.TACTICAL_TRAINING || type == TrainingType.UTILITY_PRACTICE) {
                mapMap[updated.nextMapId] = ((mapMap[updated.nextMapId] ?: 55) + 3).coerceAtMost(99)
            }

            // If benched and training hard, coach notices!
            val coachNotice = if (updated.teamStatusName == TeamStatus.BENCHED.name) 4 else 1

            updated = updated.copy(
                skillXpCsv = xpMap.entries.joinToString(",") { "${it.key}:${it.value}" },
                demoPrepBonus = demoBoost,
                teamChemistry = chemBoost,
                coachTrust = (updated.coachTrust + coachNotice).coerceAtMost(100),
                form = (updated.form + if (intensity == TrainingIntensity.LIGHT) 2 else 3).coerceAtMost(100),
                tilt = (updated.tilt + tiltPenalty).coerceIn(0, 100),
                mapMasteryCsv = mapMap.entries.joinToString(",") { "${it.key}:${it.value}" }
            )

            // Return from bench if coachTrust recovered to 65+
            var extraMsg = ""
            if (updated.teamStatusName == TeamStatus.BENCHED.name && updated.coachTrust >= 65) {
                updated = updated.copy(teamStatusName = TeamStatus.STARTER.name)
                extraMsg = " Тренер вернул тебя в основной состав!"
                repository.insertSocialPost(
                    SocialPostEntity(
                        careerId = career.id,
                        authorName = "Клуб ${career.teamTag}",
                        authorHandle = "@${career.teamTag.lowercase()}_cs",
                        badge = "СОСТАВ",
                        content = "${career.nickname} отлично проявил себя на тренировках и возвращается в основу ${career.teamName}!",
                        likes = Random.nextInt(140, 480),
                        weekLabel = career.formattedDate
                    )
                )
            }

            val summary = gainsText.joinToString(", ")
            repository.updateCareer(updated)
            repository.insertTrainingLog(
                TrainingLogEntity(
                    careerId = career.id,
                    trainingTitle = type.title,
                    intensityTitle = intensity.title,
                    dateLabel = career.formattedDate,
                    summary = summary
                )
            )
            postBanner("${type.title} (${intensity.title}): $summary.$extraMsg")
        }
    }

    // =========================================================================
    // ECONOMY, EQUIPMENT, STREAMS & SPONSORS
    // =========================================================================

    fun runStream(option: StreamOption) {
        val career = activeCareer.value ?: return
        if (career.actionPointsLeft <= 0) {
            postBanner("Нет свободных слотов действий на этой неделе.")
            return
        }
        if (career.energy < option.energyCost) {
            postBanner("Слишком устал для стрима (${career.energy}% энергии).")
            return
        }
        viewModelScope.launch {
            val bonuses = GearBonusCalculator.calculate(career)
            val fanMultiplier = 1f + (career.fanbase / 6000f).coerceAtMost(4.5f)
            val earnedMoney = ((option.baseIncome + bonuses.streamIncomeBonus) * fanMultiplier).roundToInt()
            val gainedFans = (option.baseFans * (1f + career.reputation / 90f) * Random.nextDouble(0.85, 1.3)).roundToInt()

            val updated = career.copy(
                actionPointsLeft = career.actionPointsLeft - 1,
                energy = (career.energy - option.energyCost).coerceAtLeast(0),
                money = career.money + earnedMoney,
                fanbase = career.fanbase + gainedFans,
                reputation = (career.reputation + 2).coerceAtMost(100),
                tilt = (career.tilt + option.tiltDelta).coerceIn(0, 100)
            )
            repository.updateCareer(updated)
            repository.insertSocialPost(
                SocialPostEntity(
                    careerId = career.id,
                    authorName = career.nickname,
                    authorHandle = "@${career.nickname.lowercase()}_cs",
                    badge = "СТРИМ",
                    content = "Запустил «${option.title}» — спасибо за поддержку! +$$earnedMoney и +$gainedFans новых подписчиков.",
                    likes = (gainedFans * 1.4f).roundToInt().coerceAtLeast(35),
                    weekLabel = career.formattedDate
                )
            )
            postBanner("Стрим завершён: +$$earnedMoney и +$gainedFans фанатов!")
        }
    }

    fun buyEquipment(item: EquipmentItem) {
        val career = activeCareer.value ?: return
        val owned = career.ownedEquipmentSet()
        if (item.id in owned) {
            postBanner("У тебя уже есть ${item.name}.")
            return
        }
        if (career.money < item.price) {
            postBanner("Недостаточно средств (нужно $${item.price}).")
            return
        }
        viewModelScope.launch {
            val newOwned = (owned + item.id).joinToString(",")
            val updated = career.copy(
                money = career.money - item.price,
                totalExpenses = career.totalExpenses + item.price,
                ownedEquipmentCsv = newOwned,
                morale = (career.morale + 4).coerceAtMost(100)
            )
            repository.updateCareer(updated)
            postBanner("Приобретено: ${item.name}! Бонусы уже работают.")
        }
    }

    fun signSponsor(sponsor: SponsorBlueprint) {
        val career = activeCareer.value ?: return
        if (career.fanbase < sponsor.minFans) {
            postBanner("Нужно минимум ${sponsor.minFans} фанатов для контракта с ${sponsor.brandName}.")
            return
        }
        if (career.averageRating < sponsor.minRating) {
            postBanner("Нужен средний Rating 2.1 не ниже ${"%.2f".format(sponsor.minRating)}.")
            return
        }
        viewModelScope.launch {
            val updated = career.copy(
                activeSponsorId = sponsor.id,
                sponsorWeeksLeft = sponsor.durationWeeks,
                reputation = (career.reputation + 4).coerceAtMost(100)
            )
            repository.updateCareer(updated)
            repository.insertSocialPost(
                SocialPostEntity(
                    careerId = career.id,
                    authorName = sponsor.brandName,
                    authorHandle = "@${sponsor.id}",
                    badge = "СПОНСОР",
                    content = "Новое партнёрство: ${career.nickname} (${career.teamTag}) стал амбассадором ${sponsor.brandName} на ${sponsor.durationWeeks} недель!",
                    likes = Random.nextInt(180, 950),
                    weekLabel = career.formattedDate
                )
            )
            postBanner("Спонсорский контракт с ${sponsor.brandName} подписан (+$${sponsor.weeklyPayout}/нед)!")
        }
    }

    fun runAdCampaign(ad: AdCampaignBlueprint) {
        val career = activeCareer.value ?: return
        if (career.actionPointsLeft <= 0) {
            postBanner("Слоты действий на неделю исчерпаны.")
            return
        }
        if (career.fanbase < ad.minFans) {
            postBanner("Нужно минимум ${ad.minFans} подписчиков для кампании «${ad.title}».")
            return
        }
        if (career.energy < ad.energyCost) {
            postBanner("Недостаточно энергии (${career.energy}%) для съёмки кампании.")
            return
        }
        viewModelScope.launch {
            val updated = career.copy(
                actionPointsLeft = career.actionPointsLeft - 1,
                money = career.money + ad.payout,
                energy = (career.energy - ad.energyCost).coerceAtLeast(5),
                fanbase = career.fanbase + ad.fanGain,
                popularity = (career.popularity + ad.popularityGain).coerceAtMost(100),
                reputation = (career.reputation + 2).coerceAtMost(100),
                dailyLogCsv = appendDailyLog(career.dailyLogCsv, "${career.dayOfWeekShort}: Кампания ${ad.title}")
            )
            repository.updateCareer(updated)
            repository.insertSocialPost(
                SocialPostEntity(
                    careerId = career.id,
                    authorName = "${career.nickname} PR",
                    authorHandle = "@${career.nickname.lowercase()}_official",
                    badge = "МЕДИА",
                    content = "Вышла рекламная кампания «${ad.title}»! Гонорар +$${ad.payout}, +${ad.fanGain} подписчиков и рост популярности (+${ad.popularityGain}).",
                    likes = ad.fanGain + Random.nextInt(120, 460),
                    weekLabel = career.formattedDate
                )
            )
            postBanner("Кампания «${ad.title}»: +$${ad.payout}, +${ad.fanGain} подписчиков!")
        }
    }

    fun giveMediaInterview() {
        val career = activeCareer.value ?: return
        if (career.actionPointsLeft <= 0) {
            postBanner("Слоты действий на неделю исчерпаны.")
            return
        }
        viewModelScope.launch {
            val fanGain = (180 + career.popularity * 8 + Random.nextInt(40, 140))
            val updated = career.copy(
                actionPointsLeft = career.actionPointsLeft - 1,
                energy = (career.energy - 8).coerceAtLeast(5),
                popularity = (career.popularity + 5).coerceAtMost(100),
                reputation = (career.reputation + 3).coerceAtMost(100),
                fanbase = career.fanbase + fanGain,
                motivation = (career.motivation + 4).coerceAtMost(100),
                dailyLogCsv = appendDailyLog(career.dailyLogCsv, "${career.dayOfWeekShort}: Интервью прессе")
            )
            repository.updateCareer(updated)
            repository.insertSocialPost(
                SocialPostEntity(
                    careerId = career.id,
                    authorName = "HLTV / Esports Press",
                    authorHandle = "@esports_press",
                    badge = "ИНТЕРВЬЮ",
                    content = "Большое интервью с ${career.nickname} (${career.teamTag}): о подготовке к ${career.currentTournamentName}, целях на сезон и жизни на буткемпе.",
                    likes = fanGain * 2 + Random.nextInt(150, 620),
                    weekLabel = career.formattedDate
                )
            )
            postBanner("Интервью прессе опубликовано: +$fanGain подписчиков, +5 популярности!")
        }
    }

    // =========================================================================
    // TRAINING BASE FACILITY, PERSONAL AGENT & DAILY SCHEDULE
    // =========================================================================

    fun performFacilityActivity(activity: FacilityActivity) {
        val career = activeCareer.value ?: return
        if (career.actionPointsLeft <= 0) {
            postBanner("Слоты действий на неделю исчерпаны — перейди к следующему дню или неделе.")
            return
        }
        if (activity.energyCost > 0 && career.energy < activity.energyCost) {
            postBanner("Недостаточно энергии (${career.energy}%). Зайди в «Зону восстановления» на базе команды.")
            return
        }
        viewModelScope.launch {
            val isRecovery = activity == FacilityActivity.RECOVERY_ZONE
            val energyAfter = if (isRecovery) {
                (career.energy + 26).coerceAtMost(100)
            } else {
                (career.energy - activity.energyCost).coerceAtLeast(5)
            }
            val tiltAfter = if (isRecovery || activity == FacilityActivity.TEAM_BUILDING) {
                (career.tilt - 10).coerceAtLeast(0)
            } else {
                career.tilt
            }
            val updated = career.copy(
                actionPointsLeft = career.actionPointsLeft - 1,
                energy = energyAfter,
                teamChemistry = (career.teamChemistry + activity.chemistryDelta).coerceIn(10, 100),
                morale = (career.morale + activity.moraleDelta).coerceIn(10, 100),
                motivation = (career.motivation + activity.motivationDelta).coerceIn(10, 100),
                form = (career.form + activity.formDelta).coerceIn(20, 100),
                tilt = tiltAfter,
                coachTrust = (career.coachTrust + if (activity == FacilityActivity.TACTICAL_MEETING) 4 else 1).coerceAtMost(100),
                recoveryRate = (career.recoveryRate + activity.recoveryDelta).coerceIn(30, 100),
                dailyLogCsv = appendDailyLog(career.dailyLogCsv, "${career.dayOfWeekShort}: ${activity.title}")
            )
            repository.updateCareer(updated)
            postBanner("${activity.title}: химия +${activity.chemistryDelta}, мораль +${activity.moraleDelta}, форма +${activity.formDelta}.")
        }
    }

    fun upgradeAgent(agent: AgentBlueprint) {
        val career = activeCareer.value ?: return
        if (agent.tier <= career.agentTier) {
            postBanner("У тебя уже подключён агент этого или более высокого уровня.")
            return
        }
        if (career.reputation < agent.minReputation) {
            postBanner("Нужна репутация ${agent.minReputation}+ для контракта с ${agent.name}.")
            return
        }
        if (career.money < agent.upgradeFee) {
            postBanner("Недостаточно средств (гонорар $${agent.upgradeFee}).")
            return
        }
        viewModelScope.launch {
            val updated = career.copy(
                money = career.money - agent.upgradeFee,
                totalExpenses = career.totalExpenses + agent.upgradeFee,
                agentName = agent.name,
                agentTier = agent.tier,
                reputation = (career.reputation + 3).coerceAtMost(100),
                dailyLogCsv = appendDailyLog(career.dailyLogCsv, "${career.dayOfWeekShort}: Агент ${agent.name}")
            )
            repository.updateCareer(updated)
            postBanner("Новый личный агент: ${agent.name} (+${agent.negotiationBonusPct}% к переговорам)!")
        }
    }

    fun quickRest() {
        val career = activeCareer.value ?: return
        viewModelScope.launch {
            val gain = (20 + career.recoveryRate / 8).coerceIn(18, 34)
            val updated = career.copy(
                energy = (career.energy + gain).coerceAtMost(100),
                tilt = (career.tilt - 10).coerceAtLeast(0),
                morale = (career.morale + 5).coerceAtMost(100),
                motivation = (career.motivation + 4).coerceAtMost(100),
                dailyLogCsv = appendDailyLog(career.dailyLogCsv, "${career.dayOfWeekShort}: Отдых +$gain% энергии")
            )
            repository.updateCareer(updated)
            postBanner("Восстановление: +$gain% энергии, -10 тильта, +5 морали.")
        }
    }

    fun advanceDay() {
        val career = activeCareer.value ?: return
        if (career.dayOfWeek >= 7) {
            advanceToNextWeek()
            return
        }
        viewModelScope.launch {
            val nextDow = career.dayOfWeek + 1
            var nextDay = career.inGameDay + 1
            var nextMonth = career.inGameMonth
            var nextYear = career.inGameYear
            if (nextDay > 28) {
                nextDay = 1
                nextMonth += 1
                if (nextMonth > 12) {
                    nextMonth = 1
                    nextYear += 1
                }
            }
            val sleepRecovery = (10 + career.recoveryRate / 12).coerceIn(10, 20)
            val updated = career.copy(
                dayOfWeek = nextDow,
                inGameDay = nextDay,
                inGameMonth = nextMonth,
                inGameYear = nextYear,
                actionPointsLeft = (career.actionPointsLeft + 1).coerceAtMost(3),
                energy = (career.energy + sleepRecovery).coerceAtMost(100),
                tilt = (career.tilt - 3).coerceAtLeast(0),
                dailyLogCsv = appendDailyLog(career.dailyLogCsv, "День $nextDow • восстановление")
            )
            repository.updateCareer(updated)
            postBanner("${updated.dayOfWeekFull} (${updated.formattedDate}): +$sleepRecovery% энергии, доступно ${updated.actionPointsLeft}/3 AP.")
        }
    }

    private fun appendDailyLog(existingCsv: String, entry: String): String {
        val parts = existingCsv.split("|").filter { it.isNotBlank() }.toMutableList()
        parts.add(0, entry)
        return parts.take(6).joinToString("|")
    }

    // =========================================================================
    // TEAM, CONTRACTS, TRIALS, BENCH & TRANSFERS
    // =========================================================================

    fun interactWithTeammate(teammate: TeammateEntity, action: LockerRoomAction) {
        val career = activeCareer.value ?: return
        if (teammate.interactedThisWeek) {
            postBanner("Ты уже взаимодействовал с ${teammate.nickname} на этой неделе.")
            return
        }
        if (career.actionPointsLeft <= 0) {
            postBanner("Слоты действий на неделю исчерпаны.")
            return
        }
        if (career.energy < action.energyCost) {
            postBanner("Недостаточно энергии (${career.energy}%).")
            return
        }
        viewModelScope.launch {
            val trustGain = when (action) {
                LockerRoomAction.DUO_QUEUE -> 8
                LockerRoomAction.TALK_CONFLICT -> 10
                LockerRoomAction.REVIEW_TOGETHER -> 5
            }
            val synGain = when (action) {
                LockerRoomAction.DUO_QUEUE -> 6
                LockerRoomAction.TALK_CONFLICT -> 2
                LockerRoomAction.REVIEW_TOGETHER -> 6
            }
            repository.updateTeammate(
                teammate.copy(
                    trust = (teammate.trust + trustGain).coerceAtMost(100),
                    synergy = (teammate.synergy + synGain).coerceAtMost(100),
                    interactedThisWeek = true
                )
            )
            val updatedCareer = career.copy(
                actionPointsLeft = career.actionPointsLeft - 1,
                energy = (career.energy - action.energyCost).coerceAtLeast(0),
                teamChemistry = (career.teamChemistry + if (action == LockerRoomAction.REVIEW_TOGETHER) 5 else 3).coerceAtMost(100),
                coachTrust = if (teammate.isCoach) (career.coachTrust + 7).coerceAtMost(100) else career.coachTrust,
                morale = (career.morale + 4).coerceAtMost(100),
                tilt = if (action == LockerRoomAction.TALK_CONFLICT) (career.tilt - 8).coerceAtLeast(0) else career.tilt
            )
            repository.updateCareer(updatedCareer)
            postBanner("${teammate.nickname}: доверие +$trustGain, синергия +$synGain!")
        }
    }

    fun renewCurrentContract() {
        val career = activeCareer.value ?: return
        if (career.teamStatusName == TeamStatus.FREE_AGENT.name) {
            postBanner("Ты свободный агент — выбери оффер от клуба.")
            return
        }
        if (career.averageRating < career.renewalTargetRating && career.coachTrust < 72) {
            postBanner("Клуб требует Rating ${"%.2f".format(career.renewalTargetRating)}+ или доверие тренера 72%+ для продления.")
            return
        }
        viewModelScope.launch {
            val newSalary = (career.weeklySalary * 1.15f).roundToInt()
            val updated = career.copy(
                weeklySalary = newSalary,
                contractWeeksLeft = career.contractWeeksLeft + 12,
                morale = (career.morale + 8).coerceAtMost(100),
                teamStatusName = TeamStatus.STARTER.name,
                trialMatchesLeft = 0
            )
            repository.updateCareer(updated)
            repository.insertSocialPost(
                SocialPostEntity(
                    careerId = career.id,
                    authorName = "HLTV.org News",
                    authorHandle = "@hltvorg",
                    badge = "КОНТРАКТ",
                    content = "${career.nickname} продлил контракт с ${career.teamName} ещё на 12 недель с повышением зарплаты до $$newSalary/нед!",
                    likes = Random.nextInt(220, 1200),
                    weekLabel = career.formattedDate
                )
            )
            postBanner("Контракт продлён на 12 недель! Новая зарплата: $$newSalary/нед.")
        }
    }

    fun terminateContractToFreeAgent() {
        val career = activeCareer.value ?: return
        if (career.teamStatusName == TeamStatus.FREE_AGENT.name) return
        viewModelScope.launch {
            val updated = career.copy(
                teamStatusName = TeamStatus.FREE_AGENT.name,
                teamName = "Свободный агент",
                teamTag = "FA",
                weeklySalary = 0,
                contractWeeksLeft = 0,
                trialMatchesLeft = 0,
                morale = (career.morale - 6).coerceAtLeast(20)
            )
            repository.updateCareer(updated)
            repository.insertSocialPost(
                SocialPostEntity(
                    careerId = career.id,
                    authorName = "CS2 Transfers",
                    authorHandle = "@cs2_transfers",
                    badge = "АГЕНТ",
                    content = "${career.nickname} расторг контракт с ${career.teamName} и вышел на рынок свободных агентов.",
                    likes = Random.nextInt(180, 850),
                    weekLabel = career.formattedDate
                )
            )
            tryGenerateTransferOffer(updated, forceShowcase = true)
            postBanner("Контракт расторгнут. Ты свободный агент — проверь входящие офферы!")
        }
    }

    fun requestScoutShowcase() {
        val career = activeCareer.value ?: return
        if (career.actionPointsLeft <= 0) {
            postBanner("Нет свободных слотов действий на этой неделе.")
            return
        }
        viewModelScope.launch {
            repository.updateCareer(career.copy(actionPointsLeft = career.actionPointsLeft - 1))
            val generated = tryGenerateTransferOffer(career, forceShowcase = true)
            if (generated) {
                postBanner("Скауты оценили твой профиль — поступило новое предложение (оффер или просмотр)!")
            } else {
                postBanner("Клубы пока присматриваются — подними Rating 2.1 в матчах и повтори запрос.")
            }
        }
    }

    fun negotiateOffer(offer: TransferOfferEntity) {
        val career = activeCareer.value ?: return
        if (offer.negotiatedOnce) {
            postBanner("Клуб уже озвучил финальные условия.")
            return
        }
        viewModelScope.launch {
            val agentBonus = GameCatalog.agentRoster.find { it.tier == career.agentTier }?.negotiationBonusPct ?: 8
            val leverage = (career.averageRating - 1.0f) * 55f + (career.reputation * 0.4f) + agentBonus
            val chance = (40 + leverage).toInt().coerceIn(25, 94)
            if (Random.nextInt(100) < chance) {
                val salaryMult = 1.15f + (career.agentTier * 0.05f)
                val bumped = offer.copy(
                    weeklySalary = (offer.weeklySalary * salaryMult).roundToInt(),
                    signingBonus = (offer.signingBonus * 1.18f).roundToInt(),
                    negotiatedOnce = true
                )
                repository.updateOffer(bumped)
                postBanner("Агент ${career.agentName} выбил повышение от ${offer.teamName}: $${bumped.weeklySalary}/нед!")
            } else {
                repository.updateOffer(offer.copy(negotiatedOnce = true))
                postBanner("${offer.teamName} отказали в повышении, базовый оффер остаётся в силе.")
            }
        }
    }

    fun acceptTransferOffer(offer: TransferOfferEntity) {
        val career = activeCareer.value ?: return
        viewModelScope.launch {
            val dbSnapshot = _rosterDatabase.value
            val proTeam = dbSnapshot.teams.find { it.teamId == offer.teamId }
            val newTier = CompetitiveTier.fromLevel(offer.teamTierLevel)
            val role = PlayerRole.entries.find { it.name == offer.promisedRoleName }
                ?: PlayerRole.entries.find { it.name == career.roleName }
                ?: PlayerRole.RIFLER
            val allTeams = repository.getLeagueTeams(career.id)
            val nextOpp = pickOpponentForTier(allTeams, offer.teamId, newTier.level)
            val newTourney = GameCatalog.tournamentCircuitName(newTier, career.season, career.week)

            val newStatus = if (offer.isTrialOffer) TeamStatus.TRIAL else TeamStatus.STARTER
            val updated = career.copy(
                teamId = offer.teamId,
                teamName = offer.teamName,
                teamTag = offer.teamTag,
                teamTierLevel = offer.teamTierLevel,
                teamStatusName = newStatus.name,
                trialMatchesLeft = if (offer.isTrialOffer) 3 else 0,
                weeklySalary = offer.weeklySalary,
                winBonus = offer.winBonus,
                contractWeeksLeft = offer.contractWeeks,
                renewalTargetRating = (0.98f + offer.teamTierLevel * 0.04f),
                money = career.money + offer.signingBonus,
                teamChemistry = 54,
                coachTrust = 62,
                morale = (career.morale + 10).coerceAtMost(100),
                reputation = (career.reputation + offer.teamTierLevel * 4).coerceAtMost(100),
                fanbase = career.fanbase + (offer.teamTierLevel * 420),
                currentTournamentName = newTourney,
                currentTournamentStage = "Четвертьфинал",
                tournamentWinsInRun = 0,
                currentOpponentTeamId = nextOpp?.teamId ?: career.currentOpponentTeamId
            )
            repository.updateCareer(updated)
            if (proTeam != null) {
                repository.replaceRosterFromProTeam(career.id, proTeam, role)
            }
            if (nextOpp != null) {
                val bracket = repository.generateTournamentBracket(
                    careerId = career.id,
                    tournamentName = newTourney,
                    myTeamTag = offer.teamTag,
                    myTeamName = offer.teamName,
                    firstOpponentTag = nextOpp.tag,
                    firstOpponentName = nextOpp.name,
                    allTeams = allTeams
                )
                repository.replaceTournamentBracket(career.id, bracket)
            }
            repository.deleteOffer(offer.id)

            val badgeText = if (offer.isTrialOffer) "ПРОСМОТР" else "ТРАНСФЕР"
            val newsText = if (offer.isTrialOffer) {
                "${offer.teamName} пригласили ${career.nickname} на испытательный срок (3 матча)! Удачи в новом составе!"
            } else {
                "ОФИЦИАЛЬНО: ${career.nickname} подписал контракт с ${offer.teamName} (${newTier.shortLabel})! Зарплата $${offer.weeklySalary}/нед."
            }
            repository.insertSocialPost(
                SocialPostEntity(
                    careerId = career.id,
                    authorName = "HLTV.org Transfers",
                    authorHandle = "@hltvorg",
                    badge = badgeText,
                    content = newsText,
                    likes = Random.nextInt(550, 3400),
                    weekLabel = career.formattedDate
                )
            )
            postBanner("Переход в ${offer.teamName} оформлен! Бонус +$${offer.signingBonus}.")
        }
    }

    fun declineTransferOffer(offer: TransferOfferEntity) {
        viewModelScope.launch {
            repository.deleteOffer(offer.id)
            postBanner("Оффер от ${offer.teamName} отклонён.")
        }
    }

    // =========================================================================
    // 3D MATCH ENGINE (PRE-MATCH PREP -> OPENGL ES 3.0 ARENA -> POST-MATCH)
    // =========================================================================

    fun openPreMatchPrep() {
        val career = activeCareer.value ?: return
        if (career.teamStatusName == TeamStatus.FREE_AGENT.name) {
            postBanner("Сначала подпиши контракт в разделе «Контракт», чтобы выступать на турнирах!")
            return
        }
        if (career.teamStatusName == TeamStatus.BENCHED.name) {
            postBanner("Ты на скамейке запасных! Потренируйся, чтобы вернуть доверие тренера (65%+).")
            return
        }
        if (career.weekMatchPlayed) {
            postBanner("Матч этой недели уже сыгран — переходи к следующей неделе.")
            return
        }
        _preMatchPrepOpen.value = true
    }

    fun closePreMatchPrep() {
        _preMatchPrepOpen.value = false
    }

    fun completeMapVeto(mapId: String) {
        val career = activeCareer.value ?: return
        val mapName = GameCatalog.mapById(mapId).name
        viewModelScope.launch {
            repository.updateCareer(
                career.copy(
                    selectedMapVetoId = mapId,
                    vetoCompletedWeek = career.week,
                    nextMapId = mapId,
                    dailyLogCsv = appendDailyLog(career.dailyLogCsv, "Вето: $mapName")
                )
            )
            postBanner("Карта матча утверждена по вето: $mapName!")
        }
    }

    fun completePrepStep(bit: Int, title: String) {
        val career = activeCareer.value ?: return
        if ((career.prepCompletedMask and bit) != 0) return
        viewModelScope.launch {
            val mapMap = career.mapMasteryMap().toMutableMap()
            val targetMap = career.activeMatchMapId
            if (bit == 4) {
                mapMap[targetMap] = ((mapMap[targetMap] ?: 55) + 2).coerceAtMost(99)
            }
            val updated = career.copy(
                prepCompletedMask = career.prepCompletedMask or bit,
                demoPrepBonus = (career.demoPrepBonus + 3).coerceAtMost(18),
                teamChemistry = (career.teamChemistry + if (bit == 2) 2 else 1).coerceAtMost(100),
                form = (career.form + if (bit == 8) 3 else 1).coerceAtMost(100),
                tilt = (career.tilt - if (bit == 8) 4 else 0).coerceAtLeast(0),
                energy = (career.energy - 3).coerceAtLeast(10),
                mapMasteryCsv = mapMap.entries.joinToString(",") { "${it.key}:${it.value}" }
            )
            repository.updateCareer(updated)
            postBanner("Подготовка выполнена: «$title» (+тактический бонус к матчу).")
        }
    }

    fun launch3DMatch(
        format: MatchFormat,
        gameplan: TacticalGameplan,
        mapId: String = activeCareer.value?.activeMatchMapId ?: "mirage"
    ) {
        val career = activeCareer.value ?: return
        val currentTeams = leagueTeams.value
        val opponent = currentTeams.find { it.teamId == career.currentOpponentTeamId }
            ?: currentTeams.firstOrNull { it.teamId != career.teamId }
            ?: return
        val db = _rosterDatabase.value
        val oppRecord = db.teams.find { it.teamId == opponent.teamId }
        val myRecord = db.teams.find { it.teamId == career.teamId }
        val eventType = GameCatalog.eventTypeFor(
            CompetitiveTier.fromLevel(career.teamTierLevel),
            career.tournamentWinsInRun
        )

        val match = Arena3DMatchEngine.createMatch(
            career = career,
            teammates = teammates.value,
            opponentTeam = opponent,
            opponentRecord = oppRecord,
            myTeamRecord = myRecord,
            format = format,
            gameplan = gameplan,
            selectedMapId = mapId,
            prepMask = career.prepCompletedMask,
            eventType = eventType
        )
        _preMatchPrepOpen.value = false
        _active3DMatch.value = match
        start3DMatchLoop()
    }

    private fun start3DMatchLoop() {
        matchLoopJob?.cancel()
        matchLoopJob = viewModelScope.launch {
            while (isActive) {
                delay(50L)
                val current = _active3DMatch.value ?: break
                if (current.isMatchComplete) break
                if (!current.isPaused && !current.isTacticalTimeoutOpen) {
                    _active3DMatch.value = Arena3DMatchEngine.step(current, 0.05f)
                }
            }
        }
    }

    fun toggle3DPause() {
        val current = _active3DMatch.value ?: return
        _active3DMatch.value = current.copy(isPaused = !current.isPaused)
    }

    fun set3DSpeed(speed: Float) {
        val current = _active3DMatch.value ?: return
        _active3DMatch.value = current.copy(speedMultiplier = speed.coerceIn(1f, 4f))
    }

    fun set3DCameraFocus(mode: CameraFocusMode) {
        val current = _active3DMatch.value ?: return
        _active3DMatch.value = current.copy(cameraFocus = mode)
    }

    fun openTacticalTimeout() {
        val current = _active3DMatch.value ?: return
        if (current.timeoutsLeft <= 0 || current.isMatchComplete) return
        _active3DMatch.value = current.copy(isTacticalTimeoutOpen = true, isPaused = true)
    }

    fun applyTacticalTimeout(plan: TacticalGameplan) {
        val current = _active3DMatch.value ?: return
        _active3DMatch.value = Arena3DMatchEngine.applyTacticalTimeoutCall(current, plan)
    }

    fun dismissTacticalTimeout() {
        val current = _active3DMatch.value ?: return
        _active3DMatch.value = current.copy(isTacticalTimeoutOpen = false, isPaused = false)
    }

    fun fastSim3DMatch() {
        val current = _active3DMatch.value ?: return
        matchLoopJob?.cancel()
        matchLoopJob = null
        _active3DMatch.value = Arena3DMatchEngine.fastSimulateToEnd(current)
    }

    fun complete3DMatchAndSave() {
        val match = _active3DMatch.value ?: return
        val career = activeCareer.value ?: return
        if (!match.isMatchComplete) return

        matchLoopJob?.cancel()
        matchLoopJob = null

        viewModelScope.launch {
            val user = match.userPlayer
            val rounds = match.roundsCompleted.coerceAtLeast(1)
            val isWin = match.playerScore > match.opponentScore
            val rating = user.rating21(rounds)
            val adr = user.adr(rounds)
            val kast = user.kastPct(rounds)
            val hs = user.hsPct()
            val isMvp = match.mvpPlayer.isUser || (isWin && rating >= 1.18f)
            val tier = CompetitiveTier.fromLevel(career.teamTierLevel)

            val prevStageIdx = career.tournamentWinsInRun.coerceIn(0, 2)
            var winsInRun = if (isWin) career.tournamentWinsInRun + 1 else 0
            var trophies = career.trophiesCount
            var majors = career.majorTrophies
            var prizeMoney = if (isWin) (tier.prizePoolPerWin / 4 + career.winBonus) else 0
            var wonTrophyNow = false
            var nextStage = when (winsInRun) {
                0 -> "Четвертьфинал"
                1 -> "Полуфинал"
                2 -> "ГРАНД-ФИНАЛ"
                else -> "Четвертьфинал"
            }
            if (winsInRun >= 3) {
                wonTrophyNow = true
                trophies += 1
                if (tier == CompetitiveTier.MAJOR) majors += 1
                prizeMoney += tier.prizePoolPerWin
                winsInRun = 0
                nextStage = "Четвертьфинал"
            }

            val currentBracket = repository.getTournamentBracket(career.id)
            if (currentBracket.isNotEmpty()) {
                val updatedBracket = currentBracket.map { bm ->
                    if (bm.roundStage == prevStageIdx && bm.isPlayerMatch) {
                        bm.copy(scoreA = match.playerScore, scoreB = match.opponentScore)
                    } else if (isWin && bm.roundStage == prevStageIdx + 1 && bm.slotIndex == 0) {
                        bm.copy(teamATag = career.teamTag, teamAName = career.teamName, isPlayerMatch = true)
                    } else bm
                }
                repository.replaceTournamentBracket(career.id, updatedBracket)
            }

            var newStatus = career.teamStatusName
            var newTrialLeft = career.trialMatchesLeft
            val coachTrustDelta = when {
                isMvp -> 6
                isWin && rating >= 1.0f -> 4
                isWin -> 2
                rating >= 1.08f -> 0
                else -> -4
            }
            val newCoachTrust = (career.coachTrust + coachTrustDelta).coerceIn(10, 100)
            var statusNews: String? = null

            if (newStatus == TeamStatus.TRIAL.name) {
                newTrialLeft = (newTrialLeft - 1).coerceAtLeast(0)
                if (newTrialLeft == 0) {
                    if (career.averageRating >= 0.96f || rating >= 1.04f) {
                        newStatus = TeamStatus.STARTER.name
                        statusNews = "${career.nickname} успешно прошёл испытательный срок и закреплён в основе ${career.teamName}!"
                    } else {
                        newStatus = TeamStatus.BENCHED.name
                        statusNews = "${career.teamName} перевели ${career.nickname} на скамейку после неудачного просмотра."
                    }
                }
            } else if (newStatus == TeamStatus.STARTER.name && newCoachTrust <= 28 && !isWin && rating < 0.85f) {
                newStatus = TeamStatus.BENCHED.name
                statusNews = "Тренер ${career.teamName} временно перевёл ${career.nickname} на скамейку из-за спада формы."
            }

            val fanDelta = if (isWin) {
                ((rating * 125f) + (if (isMvp) 190 else 0) + (if (wonTrophyNow) 680 else 0)).roundToInt()
            } else {
                (rating * 28f).roundToInt()
            }

            val mapMap = career.mapMasteryMap().toMutableMap()
            mapMap[match.mapId] = ((mapMap[match.mapId] ?: 55) + if (isWin) 2 else 1).coerceAtMost(99)

            val formDelta = if (isWin) ((rating - 0.9f) * 14f).roundToInt().coerceIn(2, 12) else -5
            val moraleDelta = if (isWin) 6 else -6
            val chemDelta = if (isWin) 3 else -2

            val popDelta = if (isMvp) 5 else if (isWin) 3 else if (rating >= 1.1f) 1 else -1
            val motDelta = if (isWin) 6 else -4
            val nextEventType = GameCatalog.eventTypeFor(tier, winsInRun)

            val updatedCareer = career.copy(
                money = career.money + prizeMoney,
                totalPrizeMoney = career.totalPrizeMoney + prizeMoney,
                energy = (career.energy - 22).coerceAtLeast(5),
                tilt = match.liveTilt,
                morale = (career.morale + moraleDelta).coerceIn(15, 100),
                motivation = (career.motivation + motDelta).coerceIn(15, 100),
                popularity = (career.popularity + popDelta).coerceIn(5, 100),
                form = (career.form + formDelta).coerceIn(25, 100),
                flowStreak = if (isWin && rating >= 1.10f) career.flowStreak + 1 else 0,
                demoPrepBonus = 0,
                prepCompletedMask = 0,
                teamStatusName = newStatus,
                trialMatchesLeft = newTrialLeft,
                coachTrust = newCoachTrust,
                teamChemistry = (career.teamChemistry + chemDelta).coerceIn(15, 100),
                reputation = (career.reputation + if (isMvp) 4 else if (isWin) 2 else 0 + if (wonTrophyNow) 8 else 0).coerceAtMost(100),
                fanbase = career.fanbase + fanDelta,
                mapMasteryCsv = mapMap.entries.joinToString(",") { "${it.key}:${it.value}" },
                matchesPlayed = career.matchesPlayed + 1,
                matchesWon = career.matchesWon + if (isWin) 1 else 0,
                totalKills = career.totalKills + user.kills,
                totalDeaths = career.totalDeaths + user.deaths,
                totalAdrSum = career.totalAdrSum + adr,
                totalKastSum = career.totalKastSum + kast,
                totalRatingSum = career.totalRatingSum + rating,
                mvpCount = career.mvpCount + if (isMvp) 1 else 0,
                trophiesCount = trophies,
                majorTrophies = majors,
                weekMatchPlayed = true,
                currentTournamentStage = nextStage,
                tournamentWinsInRun = winsInRun,
                currentEventType = nextEventType.name,
                dailyLogCsv = appendDailyLog(career.dailyLogCsv, "Матч ${match.playerScore}:${match.opponentScore} (${match.mapName})")
            )

            repository.updateCareer(updatedCareer)
            repository.insertMatch(
                MatchHistoryEntity(
                    careerId = career.id,
                    season = career.season,
                    week = career.week,
                    tournamentName = match.tournamentName,
                    opponentName = match.opponentTeamName,
                    opponentTag = match.opponentTeamTag,
                    mapName = match.mapName,
                    playerScore = match.playerScore,
                    opponentScore = match.opponentScore,
                    kills = user.kills,
                    deaths = user.deaths,
                    assists = user.assists,
                    adr = adr,
                    kast = kast,
                    hsPercent = hs,
                    rating = rating,
                    isMvp = isMvp,
                    isWin = isWin
                )
            )

            // Update teammate trust/synergy slightly based on match outcome
            repository.getTeammates(career.id).forEach { tm ->
                val trustShift = if (isWin) 2 else if (rating < 0.85f) -4 else -2
                val synShift = if (isWin) 2 else 0
                repository.updateTeammate(
                    tm.copy(
                        trust = (tm.trust + trustShift).coerceIn(15, 100),
                        synergy = (tm.synergy + synShift).coerceIn(15, 100)
                    )
                )
            }

            // Update global HLTV-style ranking
            val teams = repository.getLeagueTeams(career.id).map { t ->
                when (t.teamId) {
                    career.teamId -> t.copy(
                        points = (t.points + if (isWin) (38 + if (wonTrophyNow) 95 else 0) else -14).coerceAtLeast(10),
                        wins = t.wins + if (isWin) 1 else 0,
                        losses = t.losses + if (isWin) 0 else 1
                    )
                    match.opponentTeamId -> t.copy(
                        points = (t.points + if (isWin) -12 else 32).coerceAtLeast(10),
                        wins = t.wins + if (isWin) 0 else 1,
                        losses = t.losses + if (isWin) 1 else 0
                    )
                    else -> {
                        val simWin = Random.nextBoolean()
                        t.copy(
                            points = (t.points + if (simWin) Random.nextInt(4, 18) else -Random.nextInt(2, 12)).coerceAtLeast(10),
                            wins = t.wins + if (simWin) 1 else 0,
                            losses = t.losses + if (simWin) 0 else 1
                        )
                    }
                }
            }
            repository.updateLeagueTeams(teams)

            val postText = when {
                wonTrophyNow -> "ЧЕМПИОНЫ ${match.tournamentName}! ${career.teamName} берут трофей на ${match.mapName}! ${career.nickname}: Rating ${"%.2f".format(rating)} (KAST ${kast.roundToInt()}%)."
                isMvp -> "MVP 3D-матча! ${career.nickname} привёл ${career.teamName} к победе над ${match.opponentTeamName} (${user.kills}-${user.deaths}, Rating ${"%.2f".format(rating)})."
                isWin -> "${career.teamTag} обыгрывают ${match.opponentTeamTag} (${match.playerScore}:${match.opponentScore}) на ${match.mapName} (${match.format.title})."
                else -> "${career.teamTag} уступают ${match.opponentTeamTag} (${match.playerScore}:${match.opponentScore}). Тренер назначил разбор демок."
            }
            repository.insertSocialPost(
                SocialPostEntity(
                    careerId = career.id,
                    authorName = "HLTV.org Live",
                    authorHandle = "@hltvorg",
                    badge = if (wonTrophyNow) "ТРОФЕЙ" else if (isMvp) "MVP" else "МАТЧ",
                    content = postText,
                    likes = fanDelta * 2 + Random.nextInt(110, 480),
                    weekLabel = career.formattedDate
                )
            )
            statusNews?.let { sn ->
                repository.insertSocialPost(
                    SocialPostEntity(
                        careerId = career.id,
                        authorName = "CS2 Insider",
                        authorHandle = "@cs2_insider",
                        badge = "СОСТАВ",
                        content = sn,
                        likes = Random.nextInt(200, 900),
                        weekLabel = career.formattedDate
                    )
                )
            }

            if (wonTrophyNow && _settings.value.autoSaveEnabled) {
                repository.createBackupSnapshot(updatedCareer, "Авто-бэкап (Кубок ${match.tournamentName})")
            }

            _active3DMatch.value = null
            _pendingInterview.value = PendingInterview(
                opponentName = match.opponentTeamName,
                isWin = isWin,
                scoreLine = "${match.playerScore}:${match.opponentScore}",
                rating = rating,
                question = if (isWin) {
                    "Победа над ${match.opponentTeamName} (${match.playerScore}:${match.opponentScore}), твой Rating ${"%.2f".format(rating)} и KAST ${kast.roundToInt()}%. Как оценишь игру состава?"
                } else {
                    "Тяжёлое поражение от ${match.opponentTeamName} (${match.playerScore}:${match.opponentScore}). Что нужно исправить к следующей неделе?"
                }
            )
            if (wonTrophyNow) {
                postBanner("КУБОК ТВОЙ! Призовые +$$prizeMoney и +$fanDelta фанатов!")
            }
        }
    }

    // Legacy 2D tactical tablet simulation (preserved for compatibility & unit tests)
    fun startUpcomingMatch(mode: MatchViewMode = _settings.value.defaultMatchMode) {
        val career = activeCareer.value ?: return
        if (career.teamStatusName == TeamStatus.FREE_AGENT.name) {
            postBanner("Сначала подпиши контракт в разделе «Контракт», чтобы выступать на турнирах!")
            return
        }
        if (career.teamStatusName == TeamStatus.BENCHED.name) {
            postBanner("Ты на скамейке запасных! Потренируйся, чтобы вернуть доверие тренера (65%+).")
            return
        }
        if (career.weekMatchPlayed) {
            postBanner("Матч этой недели уже сыгран — переходи к следующей неделе.")
            return
        }
        val currentTeams = leagueTeams.value
        val opponent = currentTeams.find { it.teamId == career.currentOpponentTeamId }
            ?: currentTeams.firstOrNull { it.teamId != career.teamId }
            ?: return
        _activeMatch.value = TacticalMatchEngine.createMatch(career, teammates.value, opponent, mode)
    }

    fun switchActiveMatchMode(newMode: MatchViewMode) {
        val current = _activeMatch.value ?: return
        if (newMode == MatchViewMode.FAST_SIM) {
            _activeMatch.value = TacticalMatchEngine.fastSimulateToEnd(current.copy(viewMode = newMode))
        } else {
            _activeMatch.value = current.copy(viewMode = newMode)
        }
    }

    fun onSelectBuyOption(option: BuyOption) {
        val match = _activeMatch.value ?: return
        if (match.phase != MatchPhase.BUY_PHASE) return
        val cost = TacticalMatchEngine.effectiveBuyCost(match, option)
        if (cost > match.playerBank) {
            postBanner("Не хватает денег на закуп ($${cost}, доступно $${match.playerBank}).")
            return
        }
        _activeMatch.value = TacticalMatchEngine.applyBuySelection(match, option)
    }

    fun onSelectTacticalAction(action: TacticalAction) {
        val match = _activeMatch.value ?: return
        if (match.phase != MatchPhase.TACTIC_PHASE) return
        _activeMatch.value = TacticalMatchEngine.applyTacticalAction(match, action)
    }

    fun onSelectMicroChoice(choice: MicroChoice) {
        val match = _activeMatch.value ?: return
        if (match.phase != MatchPhase.MICRO_DECISION) return
        _activeMatch.value = TacticalMatchEngine.applyMicroChoice(match, choice)
    }

    fun onNextRound() {
        val match = _activeMatch.value ?: return
        _activeMatch.value = TacticalMatchEngine.prepareNextRound(match)
    }

    fun onBroadcastNextRound() {
        val match = _activeMatch.value ?: return
        _activeMatch.value = TacticalMatchEngine.simulateSingleBroadcastRound(match)
    }

    fun onFastSimMatch() {
        val match = _activeMatch.value ?: return
        _activeMatch.value = TacticalMatchEngine.fastSimulateToEnd(match)
    }

    fun completeMatchAndSave() {
        val match = _activeMatch.value ?: return
        val career = activeCareer.value ?: return
        if (match.phase != MatchPhase.MATCH_COMPLETE) return

        viewModelScope.launch {
            val isWin = match.playerScore > match.opponentScore
            val rating = match.rating21
            val isMvp = isWin && rating >= 1.16f
            val tier = CompetitiveTier.fromLevel(career.teamTierLevel)

            // Update Tournament Bracket & progression
            val prevStageIdx = career.tournamentWinsInRun.coerceIn(0, 2)
            var winsInRun = if (isWin) career.tournamentWinsInRun + 1 else 0
            var trophies = career.trophiesCount
            var majors = career.majorTrophies
            var prizeMoney = if (isWin) (tier.prizePoolPerWin / 4 + career.winBonus) else 0
            var wonTrophyNow = false
            var nextStage = when (winsInRun) {
                0 -> "Четвертьфинал"
                1 -> "Полуфинал"
                2 -> "ГРАНД-ФИНАЛ"
                else -> "Четвертьфинал"
            }
            if (winsInRun >= 3) {
                wonTrophyNow = true
                trophies += 1
                if (tier == CompetitiveTier.MAJOR) majors += 1
                prizeMoney += tier.prizePoolPerWin
                winsInRun = 0
                nextStage = "Четвертьфинал"
            }

            // Update bracket table visually
            val currentBracket = repository.getTournamentBracket(career.id)
            if (currentBracket.isNotEmpty()) {
                val updatedBracket = currentBracket.map { bm ->
                    if (bm.roundStage == prevStageIdx && bm.isPlayerMatch) {
                        bm.copy(scoreA = match.playerScore, scoreB = match.opponentScore)
                    } else if (isWin && bm.roundStage == prevStageIdx + 1 && bm.slotIndex == 0) {
                        bm.copy(teamATag = career.teamTag, teamAName = career.teamName, isPlayerMatch = true)
                    } else bm
                }
                repository.replaceTournamentBracket(career.id, updatedBracket)
            }

            // Trial evaluation or Bench warning
            var newStatus = career.teamStatusName
            var newTrialLeft = career.trialMatchesLeft
            val newCoachTrust = (career.coachTrust + match.coachTrustDelta + if (isWin) 3 else -3).coerceIn(10, 100)
            var statusNews: String? = null

            if (newStatus == TeamStatus.TRIAL.name) {
                newTrialLeft = (newTrialLeft - 1).coerceAtLeast(0)
                if (newTrialLeft == 0) {
                    if (career.averageRating >= 0.96f || rating >= 1.04f) {
                        newStatus = TeamStatus.STARTER.name
                        statusNews = "${career.nickname} успешно прошёл испытательный срок и закреплён в основе ${career.teamName}!"
                    } else {
                        newStatus = TeamStatus.BENCHED.name
                        statusNews = "${career.teamName} перевели ${career.nickname} на скамейку после неудачного просмотра."
                    }
                }
            } else if (newStatus == TeamStatus.STARTER.name && newCoachTrust <= 28 && !isWin && rating < 0.85f) {
                newStatus = TeamStatus.BENCHED.name
                statusNews = "Тренер ${career.teamName} временно перевёл ${career.nickname} на скамейку из-за спада формы."
            }

            val fanDelta = if (isWin) {
                ((rating * 120f) + (if (isMvp) 180 else 0) + (if (wonTrophyNow) 650 else 0)).roundToInt()
            } else {
                (rating * 25f).roundToInt()
            }

            val mapMap = career.mapMasteryMap().toMutableMap()
            mapMap[match.mapSpec.id] = ((mapMap[match.mapSpec.id] ?: 55) + if (isWin) 2 else 1).coerceAtMost(99)

            val formDelta = if (isWin) ((rating - 0.9f) * 14f).roundToInt().coerceIn(2, 12) else -6
            val moraleDelta = if (isWin) 6 else -7

            val updatedCareer = career.copy(
                money = career.money + prizeMoney,
                totalPrizeMoney = career.totalPrizeMoney + prizeMoney,
                energy = (career.energy - 22).coerceAtLeast(5),
                tilt = match.liveTilt,
                morale = (career.morale + moraleDelta).coerceIn(15, 100),
                form = (career.form + formDelta).coerceIn(25, 100),
                flowStreak = if (isWin && rating >= 1.10f) career.flowStreak + 1 else 0,
                demoPrepBonus = 0,
                teamStatusName = newStatus,
                trialMatchesLeft = newTrialLeft,
                coachTrust = newCoachTrust,
                teamChemistry = (career.teamChemistry + if (isWin) 3 else -2).coerceIn(15, 100),
                reputation = (career.reputation + if (isMvp) 4 else if (isWin) 2 else 0 + if (wonTrophyNow) 8 else 0).coerceAtMost(100),
                fanbase = career.fanbase + fanDelta,
                mapMasteryCsv = mapMap.entries.joinToString(",") { "${it.key}:${it.value}" },
                matchesPlayed = career.matchesPlayed + 1,
                matchesWon = career.matchesWon + if (isWin) 1 else 0,
                totalKills = career.totalKills + match.kills,
                totalDeaths = career.totalDeaths + match.deaths,
                totalAdrSum = career.totalAdrSum + match.adr,
                totalKastSum = career.totalKastSum + match.kastPercent,
                totalRatingSum = career.totalRatingSum + rating,
                mvpCount = career.mvpCount + if (isMvp) 1 else 0,
                trophiesCount = trophies,
                majorTrophies = majors,
                weekMatchPlayed = true,
                currentTournamentStage = nextStage,
                tournamentWinsInRun = winsInRun
            )

            repository.updateCareer(updatedCareer)
            repository.insertMatch(
                MatchHistoryEntity(
                    careerId = career.id,
                    season = career.season,
                    week = career.week,
                    tournamentName = match.tournamentName,
                    opponentName = match.opponentTeamName,
                    opponentTag = match.opponentTeamTag,
                    mapName = match.mapSpec.name,
                    playerScore = match.playerScore,
                    opponentScore = match.opponentScore,
                    kills = match.kills,
                    deaths = match.deaths,
                    assists = match.assists,
                    adr = match.adr,
                    kast = match.kastPercent,
                    hsPercent = match.hsPercent,
                    rating = rating,
                    isMvp = isMvp,
                    isWin = isWin
                )
            )

            // Update global HLTV-style ranking
            val teams = repository.getLeagueTeams(career.id).map { t ->
                when (t.teamId) {
                    career.teamId -> t.copy(
                        points = (t.points + if (isWin) (38 + if (wonTrophyNow) 95 else 0) else -14).coerceAtLeast(10),
                        wins = t.wins + if (isWin) 1 else 0,
                        losses = t.losses + if (isWin) 0 else 1
                    )
                    match.opponentTeamId -> t.copy(
                        points = (t.points + if (isWin) -12 else 32).coerceAtLeast(10),
                        wins = t.wins + if (isWin) 0 else 1,
                        losses = t.losses + if (isWin) 1 else 0
                    )
                    else -> {
                        val simWin = Random.nextBoolean()
                        t.copy(
                            points = (t.points + if (simWin) Random.nextInt(4, 18) else -Random.nextInt(2, 12)).coerceAtLeast(10),
                            wins = t.wins + if (simWin) 1 else 0,
                            losses = t.losses + if (simWin) 0 else 1
                        )
                    }
                }
            }
            repository.updateLeagueTeams(teams)

            // Generate event-driven news
            val postText = when {
                wonTrophyNow -> "ЧЕМПИОНЫ ${match.tournamentName}! ${career.teamName} поднимают кубок! ${career.nickname} оформил Rating ${"%.2f".format(rating)} (KAST ${match.kastPercent.roundToInt()}%)."
                isMvp -> "MVP матча! ${career.nickname} привёл ${career.teamName} к победе над ${match.opponentTeamName} (${match.kills}-${match.deaths}, Rating ${"%.2f".format(rating)})."
                isWin -> "${career.teamTag} обыгрывают ${match.opponentTeamTag} (${match.playerScore}:${match.opponentScore}) на ${match.mapSpec.name}."
                else -> "${career.teamTag} уступают ${match.opponentTeamTag} (${match.playerScore}:${match.opponentScore}). Требуется разбор ошибок."
            }
            repository.insertSocialPost(
                SocialPostEntity(
                    careerId = career.id,
                    authorName = "HLTV.org Live",
                    authorHandle = "@hltvorg",
                    badge = if (wonTrophyNow) "ТРОФЕЙ" else if (isMvp) "MVP" else "МАТЧ",
                    content = postText,
                    likes = fanDelta * 2 + Random.nextInt(90, 420),
                    weekLabel = career.formattedDate
                )
            )
            statusNews?.let { sn ->
                repository.insertSocialPost(
                    SocialPostEntity(
                        careerId = career.id,
                        authorName = "CS2 Insider",
                        authorHandle = "@cs2_insider",
                        badge = "СОСТАВ",
                        content = sn,
                        likes = Random.nextInt(200, 900),
                        weekLabel = career.formattedDate
                    )
                )
            }

            if (wonTrophyNow && _settings.value.autoSaveEnabled) {
                repository.createBackupSnapshot(updatedCareer, "Авто-бэкап (Кубок ${match.tournamentName})")
            }

            _activeMatch.value = null
            _pendingInterview.value = PendingInterview(
                opponentName = match.opponentTeamName,
                isWin = isWin,
                scoreLine = "${match.playerScore}:${match.opponentScore}",
                rating = rating,
                question = if (isWin) {
                    "Победа над ${match.opponentTeamName} (${match.playerScore}:${match.opponentScore}), твой Rating ${"%.2f".format(rating)} и KAST ${match.kastPercent.roundToInt()}%. Что скажешь фанатам?"
                } else {
                    "Обидное поражение от ${match.opponentTeamName} (${match.playerScore}:${match.opponentScore}). Как команда планирует вернуться?"
                }
            )
            if (wonTrophyNow) {
                postBanner("КУБОК ТВОЙ! Призовые +$$prizeMoney и +$fanDelta фанатов!")
            }
        }
    }

    fun answerInterview(tone: InterviewTone) {
        val career = activeCareer.value ?: return
        val interview = _pendingInterview.value ?: return
        viewModelScope.launch {
            val updated = when (tone) {
                InterviewTone.HUMBLE -> career.copy(
                    coachTrust = (career.coachTrust + 5).coerceAtMost(100),
                    teamChemistry = (career.teamChemistry + 4).coerceAtMost(100),
                    reputation = (career.reputation + 2).coerceAtMost(100)
                )
                InterviewTone.SHOWMAN -> career.copy(
                    fanbase = career.fanbase + Random.nextInt(200, 520),
                    reputation = (career.reputation + 5).coerceAtMost(100),
                    coachTrust = (career.coachTrust - 1).coerceAtLeast(10)
                )
                InterviewTone.COLD_GRINDER -> career.copy(
                    form = (career.form + 6).coerceAtMost(100),
                    morale = (career.morale + 5).coerceAtMost(100),
                    tilt = (career.tilt - 8).coerceAtLeast(0)
                )
            }
            val quote = when (tone) {
                InterviewTone.HUMBLE -> "«Команда сегодня отработала идеально, уважение ${interview.opponentName} за игру.»"
                InterviewTone.SHOWMAN -> "«Мы просто на другом уровне. Пусть ${interview.opponentName} лучше готовятся к реваншу!»"
                InterviewTone.COLD_GRINDER -> "«Личный рейтинг не важен без кубка. Уже иду разбирать демки.»"
            }
            repository.updateCareer(updated)
            repository.insertSocialPost(
                SocialPostEntity(
                    careerId = career.id,
                    authorName = "Студия аналитики",
                    authorHandle = "@procircuit_desk",
                    badge = "ИНТЕРВЬЮ",
                    content = "${career.nickname} (${interview.scoreLine}): $quote",
                    likes = Random.nextInt(160, 1400),
                    weekLabel = career.formattedDate
                )
            )
            _pendingInterview.value = null
            postBanner("Послематчевое интервью опубликовано!")
        }
    }

    // =========================================================================
    // ADVANCE CALENDAR WEEK
    // =========================================================================

    fun advanceToNextWeek() {
        val career = activeCareer.value ?: return
        viewModelScope.launch {
            val bonuses = GearBonusCalculator.calculate(career)
            val sponsor = GameCatalog.sponsors.find { it.id == career.activeSponsorId }
            val sponsorPayout = if (sponsor != null && career.sponsorWeeksLeft > 0) sponsor.weeklyPayout else 0
            val nextSponsorWeeks = (career.sponsorWeeksLeft - 1).coerceAtLeast(0)

            // Advance realistic calendar date by +7 days
            var nextDay = career.inGameDay + 7
            var nextMonth = career.inGameMonth
            var nextYear = career.inGameYear
            var nextAge = career.age
            if (nextDay > 28) {
                nextDay -= 28
                nextMonth += 1
                if (nextMonth > 12) {
                    nextMonth = 1
                    nextYear += 1
                    nextAge += 1
                }
            }

            var nextWeek = career.week + 1
            var nextSeason = career.season
            var offseasonTriggered = false
            if (nextWeek > 12) {
                nextWeek = 1
                nextSeason += 1
                offseasonTriggered = true
            }

            // Form slump check if over-fatigued
            val slumpPenalty = if (career.energy < 25) -5 else 0

            var allTeams = repository.getLeagueTeams(career.id)
            // Offseason rival roster shakeups & power recalibration
            if (offseasonTriggered && allTeams.isNotEmpty()) {
                allTeams = allTeams.map { t ->
                    if (t.teamId == career.teamId) t
                    else {
                        val delta = Random.nextInt(-3, 4)
                        t.copy(power = (t.power + delta).coerceIn(55, 95))
                    }
                }
                repository.updateLeagueTeams(allTeams)
                val spotlight = allTeams.filter { it.teamId != career.teamId }.randomOrNull()
                repository.insertSocialPost(
                    SocialPostEntity(
                        careerId = career.id,
                        authorName = "HLTV.org Offseason",
                        authorHandle = "@hltvorg",
                        badge = "МЕЖСЕЗОНЬЕ",
                        content = "Старт Сезона $nextSeason! Крупные перестановки на сцене: ${spotlight?.name ?: "топ-клубы"} обновили игровой стиль и усилили состав перед новыми турнирами.",
                        likes = Random.nextInt(450, 2100),
                        weekLabel = "С$nextSeason Н$nextWeek"
                    )
                )
            }

            val tier = CompetitiveTier.fromLevel(career.teamTierLevel)
            val nextOpponent = pickOpponentForTier(allTeams, career.teamId, career.teamTierLevel)
            val nextMap = GameCatalog.maps.random()

            // Refresh weekly teammate flags & check locker room conflicts
            val currentTeammates = repository.getTeammates(career.id)
            var conflictPenalty = 0
            currentTeammates.forEach { tm ->
                if (tm.interactedThisWeek) repository.updateTeammate(tm.copy(interactedThisWeek = false))
            }
            val tenseMate = currentTeammates.firstOrNull { !it.isCoach && it.trust < 38 }
            if (tenseMate != null) {
                conflictPenalty = -3
                repository.insertSocialPost(
                    SocialPostEntity(
                        careerId = career.id,
                        authorName = "Инсайд из буткемпа",
                        authorHandle = "@cs2_lockerroom",
                        badge = "КОНФЛИКТ",
                        content = "Напряжение в раздевалке ${career.teamTag}: у ${career.nickname} и ${tenseMate.nickname} возникли разногласия по ролям. Поговори в разделе «Контракт»!",
                        likes = Random.nextInt(90, 420),
                        weekLabel = "С$nextSeason Н$nextWeek"
                    )
                )
            }

            // Expire old offers
            repository.getOffers(career.id).forEach { offer ->
                if (offer.expiresInWeeks <= 1) repository.deleteOffer(offer.id)
                else repository.updateOffer(offer.copy(expiresInWeeks = offer.expiresInWeeks - 1))
            }

            val weeklyLivingCost = 120
            val weeklyIncome = career.weeklySalary + sponsorPayout
            val netDelta = weeklyIncome - weeklyLivingCost
            val energyGain = 24 + bonuses.energyRecoveryBonus

            // Refresh tournament bracket when starting fresh tournament run
            val tourneyName = if (career.tournamentWinsInRun == 0) {
                GameCatalog.tournamentCircuitName(tier, nextSeason, nextWeek / 3)
            } else {
                career.currentTournamentName
            }
            if (career.tournamentWinsInRun == 0 && nextOpponent != null) {
                val newBracket = repository.generateTournamentBracket(
                    careerId = career.id,
                    tournamentName = tourneyName,
                    myTeamTag = career.teamTag,
                    myTeamName = career.teamName,
                    firstOpponentTag = nextOpponent.tag,
                    firstOpponentName = nextOpponent.name,
                    allTeams = allTeams
                )
                repository.replaceTournamentBracket(career.id, newBracket)
            }

            val refreshedGoal = if (offseasonTriggered) {
                "Сезон $nextSeason: закрепиться в топ-рейтинге (${tier.shortLabel}) и выйти в финал турнира"
            } else {
                career.shortTermGoal
            }

            val nextEventType = GameCatalog.eventTypeFor(tier, career.tournamentWinsInRun)
            val updated = career.copy(
                season = nextSeason,
                week = nextWeek,
                dayOfWeek = 1,
                inGameDay = nextDay,
                inGameMonth = nextMonth,
                inGameYear = nextYear,
                age = nextAge,
                actionPointsLeft = 3,
                money = (career.money + netDelta).coerceAtLeast(0),
                totalExpenses = career.totalExpenses + weeklyLivingCost,
                contractWeeksLeft = if (career.teamStatusName == TeamStatus.FREE_AGENT.name) 0 else (career.contractWeeksLeft - 1).coerceAtLeast(1),
                energy = (career.energy + energyGain).coerceAtMost(100),
                tilt = (career.tilt - (6 + bonuses.moraleResistBonus / 2)).coerceAtLeast(0),
                form = (career.form + slumpPenalty).coerceIn(25, 100),
                motivation = (career.motivation + if (career.energy < 25) -4 else 3).coerceIn(20, 100),
                teamChemistry = (career.teamChemistry + conflictPenalty).coerceIn(15, 100),
                shortTermGoal = refreshedGoal,
                activeSponsorId = if (nextSponsorWeeks == 0) null else career.activeSponsorId,
                sponsorWeeksLeft = nextSponsorWeeks,
                weekMatchPlayed = false,
                selectedMapVetoId = "",
                vetoCompletedWeek = 0,
                prepCompletedMask = 0,
                currentEventType = nextEventType.name,
                currentTournamentName = tourneyName,
                currentOpponentTeamId = nextOpponent?.teamId ?: career.currentOpponentTeamId,
                nextMapId = nextMap.id
            )
            repository.updateCareer(updated)

            if (nextWeek % 4 == 0 && _settings.value.autoSaveEnabled) {
                repository.createBackupSnapshot(updated, "Авто-бэкап (${updated.formattedDate})")
            }

            val gotOffer = tryGenerateTransferOffer(updated, forceShowcase = offseasonTriggered)
            val offerNote = if (gotOffer) " • Новый оффер в разделе «Контракт»!" else ""
            val seasonNote = if (offseasonTriggered) " • МЕЖСЕЗОНЬЕ: Сезон $nextSeason!" else ""
            postBanner("${updated.formattedDate}: доход +$$weeklyIncome, расходы -$$weeklyLivingCost$seasonNote$offerNote")
        }
    }

    private suspend fun tryGenerateTransferOffer(career: CareerEntity, forceShowcase: Boolean): Boolean {
        val existingOffers = repository.getOffers(career.id)
        if (existingOffers.size >= 3) return false
        if (!forceShowcase && career.matchesPlayed < 1 && career.teamStatusName != TeamStatus.FREE_AGENT.name) return false

        val readiness = career.overallSkill + ((career.averageRating - 1.0f) * 30f).toInt() + (career.reputation / 6)
        val chance = if (forceShowcase || career.teamStatusName == TeamStatus.FREE_AGENT.name) 88 else 38
        if (Random.nextInt(100) >= chance) return false

        val targetTierLevel = when {
            readiness >= 82 -> 4
            readiness >= 72 -> 3
            readiness >= 62 -> 2
            else -> 1
        }.coerceAtMost((career.teamTierLevel + 1).coerceAtMost(4))

        val candidates = _rosterDatabase.value.teams.filter {
            it.tier.level == targetTierLevel &&
                it.teamId != career.teamId &&
                existingOffers.none { off -> off.teamId == it.teamId }
        }
        val picked = candidates.randomOrNull() ?: return false
        val isTrial = targetTierLevel > career.teamTierLevel && Random.nextBoolean()

        val offer = TransferOfferEntity(
            careerId = career.id,
            teamId = picked.teamId,
            teamName = picked.name,
            teamTag = picked.tag,
            teamTierLevel = picked.tier.level,
            weeklySalary = (picked.baseSalary * Random.nextDouble(0.92, 1.18)).roundToInt(),
            signingBonus = if (isTrial) picked.baseSalary / 2 else picked.baseSalary * 2,
            winBonus = (picked.baseSalary / 5).coerceAtLeast(200),
            contractWeeks = if (isTrial) 6 else listOf(10, 12, 16).random(),
            promisedRoleName = career.roleName,
            isTrialOffer = isTrial,
            expiresInWeeks = 3
        )
        repository.insertOffer(offer)
        repository.insertSocialPost(
            SocialPostEntity(
                careerId = career.id,
                authorName = "CS2 Rumors",
                authorHandle = "@cs2_rumors",
                badge = "ИНТЕРЕС",
                content = "По слухам, ${picked.name} проявили интерес к ${career.nickname} (${if (isTrial) "приглашение на просмотр" else "прямой оффер"}).",
                likes = Random.nextInt(190, 980),
                weekLabel = career.formattedDate
            )
        )
        return true
    }

    private fun pickOpponentForTier(
        teams: List<LeagueTeamEntity>,
        myTeamId: String,
        tierLevel: Int
    ): LeagueTeamEntity? {
        val sameTier = teams.filter { it.tierLevel == tierLevel && it.teamId != myTeamId }
        if (sameTier.isNotEmpty()) return sameTier.random()
        return teams.filter { it.teamId != myTeamId }.randomOrNull()
    }
}
