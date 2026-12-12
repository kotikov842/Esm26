package com.example.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.local.AppDatabase
import com.example.data.local.CareerEntity
import com.example.data.local.LeagueTeamEntity
import com.example.data.local.MatchHistoryEntity
import com.example.data.local.SocialPostEntity
import com.example.data.local.TeammateEntity
import com.example.data.local.TransferOfferEntity
import com.example.data.model.CompetitiveTier
import com.example.data.model.EquipmentItem
import com.example.data.model.GameCatalog
import com.example.data.model.PlayerArchetype
import com.example.data.model.PlayerRole
import com.example.data.model.SponsorBlueprint
import com.example.data.repository.CareerRepository
import com.example.domain.BuyOption
import com.example.domain.GearBonusCalculator
import com.example.domain.MatchPhase
import com.example.domain.MatchState
import com.example.domain.MicroChoice
import com.example.domain.TacticalAction
import com.example.domain.TacticalMatchEngine
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlin.math.roundToInt
import kotlin.random.Random

enum class MainTab(val title: String) {
    HUB("Хаб"),
    TRAIN("Развитие"),
    TEAM("Команда"),
    MEDIA("Медиа"),
    TOURNEY("Турниры")
}

enum class TrainingAction(
    val title: String,
    val subtitle: String,
    val energyCost: Int,
    val moneyCost: Int = 0
) {
    AIM_LAB("Aim Lab + Deathmatch", "+2 Аим, +1 Реакция, +Форма", 22),
    DEMO_REVIEW("Разбор демок соперника", "+2 Геймсенс, +1 Гранаты, +6 бонус к матчу", 18),
    TEAM_SCRIM("Командный прак (Scrim)", "+2 Командная игра, +3 Карта, +4 Химия", 26),
    CLUTCH_UTILITY("Клатч-сервер и раскидки", "+2 Клатч, +2 Гранаты", 20),
    REST_SLEEP("Сон и восстановление", "+30 Энергия, -15 Тильт, +3 Форма", 0),
    PSYCHOLOGIST("Спортивный психолог", "-28 Тильт, +8 Форма, шанс Потока", 0, moneyCost = 250)
}

enum class StreamOption(
    val title: String,
    val subtitle: String,
    val energyCost: Int,
    val baseIncome: Int,
    val baseFans: Int,
    val tiltDelta: Int
) {
    FPL_GRIND("FPL / FACEIT Гринд", "Потные матчи на высокий ELO, солидный прирост фанатов", 22, 180, 140, +5),
    AIM_CHALLENGE("Аим-челлендж со зрителями", "Шоу-матчи 1v1, высокий донат и позитив", 18, 260, 110, -2),
    CHILL_QA("Чилл-стрим и ответы чату", "Укрепляет репутацию и снимает напряжение", 12, 110, 85, -8)
}

enum class LockerRoomAction(val title: String, val subtitle: String, val energyCost: Int) {
    DUO_QUEUE("Дуо-катка на FACEIT", "+8 Доверие, +6 Синергия, +3 Химия", 14),
    TALK_CONFLICT("Поговорить по душам", "+10 Доверие, -8 Тильт", 8),
    REVIEW_TOGETHER("Совместный разбор ошибок", "+6 Синергия, +5 Химия, +1 Геймсенс", 12)
}

enum class InterviewTone(val title: String, val subtitle: String) {
    HUMBLE("Скромный профи", "+5 Доверие тренера, +4 Химия, +2 Репутация"),
    SHOWMAN("Дерзкий шоумен", "+Фанаты (x2), +5 Репутация, шанс конфликта в соцсетях"),
    COLD_GRINDER("Холодный гриндер", "+6 Форма, -8 Тильт, фокус на следующем матче")
}

data class PendingInterview(
    val opponentName: String,
    val isWin: Boolean,
    val scoreLine: String,
    val rating: Float,
    val question: String
)

@OptIn(ExperimentalCoroutinesApi::class)
class CareerViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = CareerRepository(AppDatabase.getInstance(application).careerDao())

    val allCareers: StateFlow<List<CareerEntity>> = repository.observeAllCareers()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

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

    private val _selectedTab = MutableStateFlow(MainTab.HUB)
    val selectedTab: StateFlow<MainTab> = _selectedTab.asStateFlow()

    private val _activeMatch = MutableStateFlow<MatchState?>(null)
    val activeMatch: StateFlow<MatchState?> = _activeMatch.asStateFlow()

    private val _pendingInterview = MutableStateFlow<PendingInterview?>(null)
    val pendingInterview: StateFlow<PendingInterview?> = _pendingInterview.asStateFlow()

    private val _statusBanner = MutableStateFlow<String?>(null)
    val statusBanner: StateFlow<String?> = _statusBanner.asStateFlow()

    fun selectTab(tab: MainTab) {
        _selectedTab.value = tab
    }

    fun clearBanner() {
        _statusBanner.value = null
    }

    private fun postBanner(msg: String) {
        _statusBanner.value = msg
    }

    fun openCareer(careerId: Long) {
        _activeCareerId.value = careerId
        _selectedTab.value = MainTab.HUB
    }

    fun closeCareerToMenu() {
        _activeMatch.value = null
        _pendingInterview.value = null
        _activeCareerId.value = null
    }

    fun createCareer(nickname: String, role: PlayerRole, archetype: PlayerArchetype, region: String) {
        viewModelScope.launch {
            val id = repository.createNewCareer(nickname, role, archetype, region)
            _activeCareerId.value = id
            _selectedTab.value = MainTab.HUB
            postBanner("Контракт подписан! Добро пожаловать в ProCircuit 26.")
        }
    }

    fun deleteCareer(careerId: Long) {
        viewModelScope.launch {
            if (_activeCareerId.value == careerId) _activeCareerId.value = null
            repository.deleteCareer(careerId)
        }
    }

    // =========================================================================
    // WEEKLY TRAINING, PSYCHOLOGY & RECOVERY
    // =========================================================================

    fun performTraining(action: TrainingAction) {
        val career = activeCareer.value ?: return
        if (career.actionPointsLeft <= 0) {
            postBanner("Слоты действий на неделю закончились — пора на матч или в следующую неделю!")
            return
        }
        if (action.moneyCost > career.money) {
            postBanner("Недостаточно средств (нужно $${action.moneyCost}).")
            return
        }
        if (action.energyCost > 0 && career.energy < action.energyCost) {
            postBanner("Слишком мало энергии (${career.energy}%). Отдохни, чтобы избежать выгорания!")
            return
        }

        viewModelScope.launch {
            val bonuses = GearBonusCalculator.calculate(career)
            val tiltResist = bonuses.tiltResistBonus
            var updated = career.copy(
                actionPointsLeft = career.actionPointsLeft - 1,
                money = career.money - action.moneyCost,
                energy = (career.energy - action.energyCost).coerceIn(0, 100)
            )

            val feedback = when (action) {
                TrainingAction.AIM_LAB -> {
                    val fatigueTilt = if (updated.energy < 30) (8 - tiltResist / 2).coerceAtLeast(2) else 2
                    updated = updated.copy(
                        aim = (updated.aim + 2).coerceAtMost(99),
                        reflex = (updated.reflex + 1).coerceAtMost(99),
                        form = (updated.form + 4).coerceAtMost(100),
                        tilt = (updated.tilt + fatigueTilt).coerceIn(0, 100)
                    )
                    "Отличная сессия на ДМ! Аим +2, Реакция +1, Форма +4."
                }
                TrainingAction.DEMO_REVIEW -> {
                    updated = updated.copy(
                        gameSense = (updated.gameSense + 2).coerceAtMost(99),
                        utility = (updated.utility + 1).coerceAtMost(99),
                        demoPrepBonus = (updated.demoPrepBonus + 6).coerceAtMost(15)
                    )
                    "Разобрали демки соперника! Геймсенс +2, подготовка к матчу +6."
                }
                TrainingAction.TEAM_SCRIM -> {
                    val mapMap = updated.mapMasteryMap().toMutableMap()
                    val curMastery = mapMap[updated.nextMapId] ?: 55
                    mapMap[updated.nextMapId] = (curMastery + 4).coerceAtMost(99)
                    val csv = mapMap.entries.joinToString(",") { "${it.key}:${it.value}" }
                    updated = updated.copy(
                        teamplay = (updated.teamplay + 2).coerceAtMost(99),
                        teamChemistry = (updated.teamChemistry + 4).coerceAtMost(100),
                        coachTrust = (updated.coachTrust + 2).coerceAtMost(100),
                        mapMasteryCsv = csv
                    )
                    "Продуктивный прак на ${GameCatalog.mapById(updated.nextMapId).name}! Химия +4, мастерство карты +4."
                }
                TrainingAction.CLUTCH_UTILITY -> {
                    updated = updated.copy(
                        clutch = (updated.clutch + 2).coerceAtMost(99),
                        utility = (updated.utility + 2).coerceAtMost(99),
                        form = (updated.form + 2).coerceAtMost(100)
                    )
                    "Отработал тайминги клатчей и поп-флешки! Клатч +2, Гранаты +2."
                }
                TrainingAction.REST_SLEEP -> {
                    val recover = 30 + bonuses.energyRecoveryBonus
                    updated = updated.copy(
                        energy = (updated.energy + recover).coerceAtMost(100),
                        tilt = (updated.tilt - (15 + tiltResist / 2)).coerceAtLeast(0),
                        form = (updated.form + 3).coerceAtMost(100)
                    )
                    "Качественный сон восстановил +$recover энергии и снял напряжение."
                }
                TrainingAction.PSYCHOLOGIST -> {
                    updated = updated.copy(
                        tilt = (updated.tilt - 28).coerceAtLeast(0),
                        form = (updated.form + 8).coerceAtMost(100),
                        energy = (updated.energy + 10).coerceAtMost(100)
                    )
                    "Сессия с психологом перезагрузила менталку! Тильт -28, Форма +8."
                }
            }
            repository.updateCareer(updated)
            postBanner(feedback)
        }
    }

    // =========================================================================
    // STREAMS, SPONSORS & EQUIPMENT
    // =========================================================================

    fun runStream(option: StreamOption) {
        val career = activeCareer.value ?: return
        if (career.actionPointsLeft <= 0) {
            postBanner("Нет свободных слотов на этой неделе.")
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
                    content = "Запустил «${option.title}» — спасибо всем за онлайн! Собрали +$$earnedMoney и +$gainedFans новых зрителей.",
                    likes = (gainedFans * 1.4f).roundToInt().coerceAtLeast(35),
                    weekLabel = "С${career.season} • Нед ${career.week}"
                )
            )
            postBanner("Стрим прошёл отлично: +$$earnedMoney и +$gainedFans фанатов!")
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
            postBanner("Нужно $${item.price}, у тебя $${career.money}.")
            return
        }
        viewModelScope.launch {
            val newOwned = (owned + item.id).joinToString(",")
            val updated = career.copy(
                money = career.money - item.price,
                ownedEquipmentCsv = newOwned,
                form = (career.form + 3).coerceAtMost(100)
            )
            repository.updateCareer(updated)
            postBanner("Куплено: ${item.name}! Бонусы активны автоматически.")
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
                    content = "Рады объявить о партнёрстве с ${career.nickname} (${career.teamTag}) на ${sponsor.durationWeeks} недель! ${sponsor.tagline}.",
                    likes = Random.nextInt(180, 950),
                    weekLabel = "С${career.season} • Нед ${career.week}"
                )
            )
            postBanner("Контракт с ${sponsor.brandName} подписан: +$${sponsor.weeklyPayout}/нед!")
        }
    }

    // =========================================================================
    // LOCKER ROOM & TRANSFER NEGOTIATIONS
    // =========================================================================

    fun interactWithTeammate(teammate: TeammateEntity, action: LockerRoomAction) {
        val career = activeCareer.value ?: return
        if (teammate.interactedThisWeek) {
            postBanner("Ты уже общался с ${teammate.nickname} на этой неделе.")
            return
        }
        if (career.actionPointsLeft <= 0) {
            postBanner("Свободные слоты действий на неделю закончились.")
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
            val updatedMate = teammate.copy(
                trust = (teammate.trust + trustGain).coerceAtMost(100),
                synergy = (teammate.synergy + synGain).coerceAtMost(100),
                interactedThisWeek = true
            )
            repository.updateTeammate(updatedMate)

            val updatedCareer = career.copy(
                actionPointsLeft = career.actionPointsLeft - 1,
                energy = (career.energy - action.energyCost).coerceAtLeast(0),
                teamChemistry = (career.teamChemistry + if (action == LockerRoomAction.REVIEW_TOGETHER) 5 else 3).coerceAtMost(100),
                coachTrust = if (teammate.isCoach) (career.coachTrust + 7).coerceAtMost(100) else career.coachTrust,
                tilt = if (action == LockerRoomAction.TALK_CONFLICT) (career.tilt - 8).coerceAtLeast(0) else career.tilt,
                gameSense = if (action == LockerRoomAction.REVIEW_TOGETHER) (career.gameSense + 1).coerceAtMost(99) else career.gameSense
            )
            repository.updateCareer(updatedCareer)
            postBanner("${teammate.nickname}: доверие +$trustGain, синергия +$synGain!")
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
                postBanner("Скауты изучили твои демки — поступило новое трансферное предложение!")
            } else {
                postBanner("Скауты отметили твой профиль, но ждут более высокий Rating 2.1 в официальных матчах.")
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
            val leverage = (career.averageRating - 1.0f) * 60f + (career.reputation * 0.45f)
            val chance = (42 + leverage).toInt().coerceIn(20, 88)
            if (Random.nextInt(100) < chance) {
                val bumped = offer.copy(
                    weeklySalary = (offer.weeklySalary * 1.2f).roundToInt(),
                    signingBonus = (offer.signingBonus * 1.15f).roundToInt(),
                    negotiatedOnce = true
                )
                repository.updateOffer(bumped)
                postBanner("${offer.teamName} согласились повысить зарплату до $${bumped.weeklySalary}/нед!")
            } else {
                repository.updateOffer(offer.copy(negotiatedOnce = true))
                postBanner("${offer.teamName} отказали в повышении, но оставили базовый оффер в силе.")
            }
        }
    }

    fun acceptTransferOffer(offer: TransferOfferEntity) {
        val career = activeCareer.value ?: return
        viewModelScope.launch {
            val newTier = CompetitiveTier.fromLevel(offer.teamTierLevel)
            val role = PlayerRole.entries.find { it.name == offer.promisedRoleName }
                ?: PlayerRole.entries.find { it.name == career.roleName }
                ?: PlayerRole.ENTRY
            val allTeams = repository.getLeagueTeams(career.id)
            val nextOpp = pickOpponentForTier(allTeams, offer.teamId, newTier.level)

            val updated = career.copy(
                teamId = offer.teamId,
                teamName = offer.teamName,
                teamTag = offer.teamTag,
                teamTierLevel = offer.teamTierLevel,
                weeklySalary = offer.weeklySalary,
                contractWeeksLeft = offer.contractWeeks,
                money = career.money + offer.signingBonus,
                teamChemistry = 52,
                coachTrust = 62,
                reputation = (career.reputation + offer.teamTierLevel * 4).coerceAtMost(100),
                fanbase = career.fanbase + (offer.teamTierLevel * 350),
                currentTournamentName = tournamentNameForTier(newTier, career.season),
                currentTournamentStage = "Групповой этап",
                tournamentWinsInRun = 0,
                currentOpponentTeamId = nextOpp?.teamId ?: career.currentOpponentTeamId
            )
            repository.updateCareer(updated)
            repository.replaceRosterForTeam(career.id, newTier, role)
            repository.deleteOffer(offer.id)

            repository.insertSocialPost(
                SocialPostEntity(
                    careerId = career.id,
                    authorName = "HLTV Transfer News",
                    authorHandle = "@hltv_transfers",
                    badge = "ТРАНСФЕР",
                    content = "ОФИЦИАЛЬНО: ${career.nickname} переходит в ${offer.teamName} (${newTier.shortLabel})! Зарплата $${offer.weeklySalary}/нед.",
                    likes = Random.nextInt(450, 2800),
                    weekLabel = "С${career.season} • Нед ${career.week}"
                )
            )
            postBanner("Добро пожаловать в ${offer.teamName}! Бонус +$${offer.signingBonus}.")
        }
    }

    fun declineTransferOffer(offer: TransferOfferEntity) {
        viewModelScope.launch {
            repository.deleteOffer(offer.id)
            postBanner("Оффер от ${offer.teamName} отклонён.")
        }
    }

    // =========================================================================
    // TACTICAL MATCH TABLET FLOW
    // =========================================================================

    fun startUpcomingMatch() {
        val career = activeCareer.value ?: return
        if (career.weekMatchPlayed) {
            postBanner("Матч этой недели уже сыгран — переходи к следующей неделе!")
            return
        }
        val currentTeams = leagueTeams.value
        val opponent = currentTeams.find { it.teamId == career.currentOpponentTeamId }
            ?: currentTeams.firstOrNull { it.teamId != career.teamId }
            ?: return
        val match = TacticalMatchEngine.createMatch(career, teammates.value, opponent)
        _activeMatch.value = match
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
            val isMvp = isWin && rating >= 1.18f
            val tier = CompetitiveTier.fromLevel(career.teamTierLevel)

            // Tournament progression: Group (0) -> Semifinal (1) -> Grand Final (2) -> Champion!
            var winsInRun = if (isWin) career.tournamentWinsInRun + 1 else 0
            var trophies = career.trophiesCount
            var majors = career.majorTrophies
            var prizeMoney = if (isWin) (tier.prizePoolPerWin / 4) else 0
            var nextStage = when (winsInRun) {
                0 -> "Групповой этап"
                1 -> "Полуфинал"
                2 -> "ГРАНД-ФИНАЛ"
                else -> "Групповой этап"
            }
            var wonTrophyNow = false
            if (winsInRun >= 3) {
                wonTrophyNow = true
                trophies += 1
                if (tier == CompetitiveTier.MAJOR) majors += 1
                prizeMoney += tier.prizePoolPerWin
                winsInRun = 0
                nextStage = "Групповой этап"
            }

            val fanDelta = if (isWin) {
                ((rating * 110f) + (if (isMvp) 160 else 0) + (if (wonTrophyNow) 550 else 0)).roundToInt()
            } else {
                (rating * 25f).roundToInt()
            }

            // Update Map Mastery slightly from official match
            val mapMap = career.mapMasteryMap().toMutableMap()
            val curM = mapMap[match.mapSpec.id] ?: 55
            mapMap[match.mapSpec.id] = (curM + if (isWin) 2 else 1).coerceAtMost(99)

            val newFlowStreak = if (isWin && rating >= 1.10f) career.flowStreak + 1 else 0
            val formDelta = if (isWin) ((rating - 0.9f) * 14f).roundToInt().coerceIn(2, 12) else -5

            val updatedCareer = career.copy(
                money = career.money + prizeMoney,
                energy = (career.energy - 22).coerceAtLeast(5),
                tilt = match.liveTilt,
                form = (career.form + formDelta).coerceIn(25, 100),
                flowStreak = newFlowStreak,
                demoPrepBonus = 0, // consumed for this match
                coachTrust = (career.coachTrust + match.coachTrustDelta + if (isWin) 3 else -2).coerceIn(10, 100),
                teamChemistry = (career.teamChemistry + if (isWin) 3 else -2).coerceIn(15, 100),
                reputation = (career.reputation + if (isMvp) 4 else if (isWin) 2 else 0 + if (wonTrophyNow) 8 else 0).coerceAtMost(100),
                fanbase = career.fanbase + fanDelta,
                mapMasteryCsv = mapMap.entries.joinToString(",") { "${it.key}:${it.value}" },
                matchesPlayed = career.matchesPlayed + 1,
                matchesWon = career.matchesWon + if (isWin) 1 else 0,
                totalKills = career.totalKills + match.kills,
                totalDeaths = career.totalDeaths + match.deaths,
                totalAdrSum = career.totalAdrSum + match.adr,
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
                    hsPercent = match.hsPercent,
                    rating = rating,
                    isMvp = isMvp,
                    isWin = isWin
                )
            )

            // Update league rankings
            val teams = repository.getLeagueTeams(career.id).map { t ->
                when (t.teamId) {
                    career.teamId -> t.copy(
                        points = (t.points + if (isWin) (35 + if (wonTrophyNow) 80 else 0) else -12).coerceAtLeast(10),
                        wins = t.wins + if (isWin) 1 else 0,
                        losses = t.losses + if (isWin) 0 else 1
                    )
                    match.opponentTeamId -> t.copy(
                        points = (t.points + if (isWin) -10 else 30).coerceAtLeast(10),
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

            // Post-match news
            val postText = when {
                wonTrophyNow -> "ЧЕМПИОНЫ! ${career.teamName} забирают ${match.tournamentName}! ${career.nickname} закончил финал с рейтингом ${"%.2f".format(rating)}!"
                isMvp -> "MVP матча! ${career.nickname} разнёс ${match.opponentTeamName} на ${match.mapSpec.name} (${match.kills}-${match.deaths}, Rating ${"%.2f".format(rating)})."
                isWin -> "${career.teamTag} обыгрывают ${match.opponentTeamTag} (${match.playerScore}:${match.opponentScore}) на ${match.mapSpec.name}."
                else -> "${career.teamTag} уступают ${match.opponentTeamTag} (${match.playerScore}:${match.opponentScore}). Фанаты ждут реванша."
            }
            repository.insertSocialPost(
                SocialPostEntity(
                    careerId = career.id,
                    authorName = "CS2 Live Desk",
                    authorHandle = "@cs2_livedesk",
                    badge = if (wonTrophyNow) "ТРОФЕЙ" else "МАТЧ",
                    content = postText,
                    likes = (fanDelta * 2 + Random.nextInt(80, 350)),
                    weekLabel = "С${career.season} • Нед ${career.week}"
                )
            )

            _activeMatch.value = null
            _pendingInterview.value = PendingInterview(
                opponentName = match.opponentTeamName,
                isWin = isWin,
                scoreLine = "${match.playerScore}:${match.opponentScore}",
                rating = rating,
                question = if (isWin) {
                    "Вы обыграли ${match.opponentTeamName} со счётом ${match.playerScore}:${match.opponentScore}, твой рейтинг ${"%.2f".format(rating)}. Что скажешь фанатам и соперникам?"
                } else {
                    "Тяжёлое поражение от ${match.opponentTeamName} (${match.playerScore}:${match.opponentScore}). Чего не хватило команде сегодня?"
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
                    fanbase = career.fanbase + Random.nextInt(180, 480),
                    reputation = (career.reputation + 5).coerceAtMost(100),
                    coachTrust = (career.coachTrust - 1).coerceAtLeast(10)
                )
                InterviewTone.COLD_GRINDER -> career.copy(
                    form = (career.form + 6).coerceAtMost(100),
                    tilt = (career.tilt - 8).coerceAtLeast(0)
                )
            }
            val quote = when (tone) {
                InterviewTone.HUMBLE -> "«Команда сегодня отработала на максимум, уважение ${interview.opponentName} за борьбу.»"
                InterviewTone.SHOWMAN -> "«Мы на другом уровне. Пусть ${interview.opponentName} ещё потренируются перед реваншем!»"
                InterviewTone.COLD_GRINDER -> "«Цифры не важны, пока кубок не в руках. Иду разбирать демки.»"
            }
            repository.updateCareer(updated)
            repository.insertSocialPost(
                SocialPostEntity(
                    careerId = career.id,
                    authorName = "Студия аналитики",
                    authorHandle = "@procircuit_desk",
                    badge = "ИНТЕРВЬЮ",
                    content = "${career.nickname} после матча (${interview.scoreLine}): $quote",
                    likes = Random.nextInt(140, 1200),
                    weekLabel = "С${career.season} • Нед ${career.week}"
                )
            )
            _pendingInterview.value = null
            postBanner("Интервью вышло в эфир!")
        }
    }

    // =========================================================================
    // ADVANCE TO NEXT WEEK
    // =========================================================================

    fun advanceToNextWeek() {
        val career = activeCareer.value ?: return
        viewModelScope.launch {
            val bonuses = GearBonusCalculator.calculate(career)
            val sponsor = GameCatalog.sponsors.find { it.id == career.activeSponsorId }
            val sponsorPayout = if (sponsor != null && career.sponsorWeeksLeft > 0) sponsor.weeklyPayout else 0
            val nextSponsorWeeks = (career.sponsorWeeksLeft - 1).coerceAtLeast(0)

            var nextWeek = career.week + 1
            var nextSeason = career.season
            var nextAge = career.age
            if (nextWeek > 12) {
                nextWeek = 1
                nextSeason += 1
                if (nextSeason % 2 == 1) nextAge += 1
            }

            val allTeams = repository.getLeagueTeams(career.id)
            val tier = CompetitiveTier.fromLevel(career.teamTierLevel)
            val nextOpponent = pickOpponentForTier(allTeams, career.teamId, career.teamTierLevel)
            val nextMap = GameCatalog.maps.random()

            // Refresh teammates weekly interaction flag
            repository.getTeammates(career.id).forEach { tm ->
                if (tm.interactedThisWeek) repository.updateTeammate(tm.copy(interactedThisWeek = false))
            }

            // Expire old transfer offers
            repository.getOffers(career.id).forEach { offer ->
                if (offer.expiresInWeeks <= 1) {
                    repository.deleteOffer(offer.id)
                } else {
                    repository.updateOffer(offer.copy(expiresInWeeks = offer.expiresInWeeks - 1))
                }
            }

            val weeklyIncome = career.weeklySalary + sponsorPayout
            val energyGain = 24 + bonuses.energyRecoveryBonus
            val updated = career.copy(
                season = nextSeason,
                week = nextWeek,
                age = nextAge,
                actionPointsLeft = 3,
                money = career.money + weeklyIncome,
                contractWeeksLeft = (career.contractWeeksLeft - 1).coerceAtLeast(1),
                energy = (career.energy + energyGain).coerceAtMost(100),
                tilt = (career.tilt - (6 + bonuses.tiltResistBonus / 2)).coerceAtLeast(0),
                activeSponsorId = if (nextSponsorWeeks == 0) null else career.activeSponsorId,
                sponsorWeeksLeft = nextSponsorWeeks,
                weekMatchPlayed = false,
                currentTournamentName = tournamentNameForTier(tier, nextSeason),
                currentOpponentTeamId = nextOpponent?.teamId ?: career.currentOpponentTeamId,
                nextMapId = nextMap.id
            )
            repository.updateCareer(updated)

            // Chance to receive a scouting transfer offer from same or higher tier
            val gotOffer = tryGenerateTransferOffer(updated, forceShowcase = false)
            val offerHint = if (gotOffer) " + Новый оффер в разделе «Команда»!" else ""
            postBanner("Сезон $nextSeason • Неделя $nextWeek. Зарплата +$$weeklyIncome$offerHint")
        }
    }

    private suspend fun tryGenerateTransferOffer(career: CareerEntity, forceShowcase: Boolean): Boolean {
        val existingOffers = repository.getOffers(career.id)
        if (existingOffers.size >= 3) return false
        if (!forceShowcase && career.matchesPlayed < 1) return false

        val readiness = career.overallSkill + ((career.averageRating - 1.0f) * 28f).toInt() + (career.reputation / 6)
        val chance = if (forceShowcase) 82 else 36
        if (Random.nextInt(100) >= chance) return false

        val targetTierLevel = when {
            readiness >= 84 -> 4
            readiness >= 74 -> 3
            readiness >= 63 -> 2
            else -> 1
        }.coerceAtMost((career.teamTierLevel + 1).coerceAtMost(4))

        val candidates = GameCatalog.teams.filter {
            it.tier.level == targetTierLevel &&
                it.teamId != career.teamId &&
                existingOffers.none { off -> off.teamId == it.teamId }
        }
        val picked = candidates.randomOrNull() ?: return false
        val offer = TransferOfferEntity(
            careerId = career.id,
            teamId = picked.teamId,
            teamName = picked.name,
            teamTag = picked.tag,
            teamTierLevel = picked.tier.level,
            weeklySalary = (picked.baseSalary * Random.nextDouble(0.95, 1.2)).roundToInt(),
            signingBonus = picked.baseSalary * 2,
            contractWeeks = listOf(8, 12, 16).random(),
            promisedRoleName = career.roleName,
            expiresInWeeks = 3
        )
        repository.insertOffer(offer)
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

    private fun tournamentNameForTier(tier: CompetitiveTier, season: Int): String = when (tier) {
        CompetitiveTier.TIER_3 -> "Региональный Кубок С$season"
        CompetitiveTier.TIER_2 -> "Challengers Series С$season"
        CompetitiveTier.TIER_1 -> "ProCircuit Masters С$season"
        CompetitiveTier.MAJOR -> "WORLD MAJOR CHAMPIONSHIP С$season"
    }
}
