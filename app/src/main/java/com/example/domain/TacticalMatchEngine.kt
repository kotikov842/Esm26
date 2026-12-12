package com.example.domain

import com.example.data.local.CareerEntity
import com.example.data.local.LeagueTeamEntity
import com.example.data.local.TeammateEntity
import com.example.data.model.GameCatalog
import com.example.data.model.MapPoint
import com.example.data.model.PlayerRole
import com.example.data.model.TacticalMapSpec
import kotlin.math.abs
import kotlin.math.roundToInt
import kotlin.random.Random

enum class MatchPhase {
    BUY_PHASE,
    TACTIC_PHASE,
    MICRO_DECISION,
    ROUND_RESULT,
    MATCH_COMPLETE
}

enum class BuyOption(
    val title: String,
    val weaponLabel: String,
    val cost: Int,
    val firepowerBonus: Int,
    val utilityBonus: Int,
    val description: String
) {
    PISTOL_KEVLAR("Пистолетный закуп", "USP / Glock + Броня", 650, 4, 2, "Стандартная броня на пистолетный раунд"),
    PISTOL_UTILITY("Гранаты + Пистолет", "P250 + Флешки и Дым", 750, 2, 7, "Тактическая поддержка команды гранатами"),
    FULL_BUY("Полный закуп", "AK-47 / M4 + Броня + Гранаты", 4300, 12, 8, "Максимальный баланс стрельбы и раскидки"),
    AWP_BUY("Снайперский закуп", "AWP + Броня + Флешка", 5600, 16, 4, "Смертоносный контроль линий (топ для AWP)"),
    FORCE_BUY("Форс-бай", "Deagle / MP9 + Лёгкая броня", 2200, 6, 3, "Рискованный закуп ради перелома экономики"),
    ECO_SAVE("Эко / Сейв", "Стандартный пистолет", 0, -4, 0, "Сохранить деньги на полноценный следующий раунд")
}

enum class TacticalZone { A_SITE, B_SITE, MID, FLANK }

data class TacticalAction(
    val id: String,
    val title: String,
    val subtitle: String,
    val zone: TacticalZone,
    val iglRecommended: Boolean,
    val riskLabel: String,
    val estimatedWinChance: Int,
    val isHeroPlay: Boolean = false
)

data class MicroChoice(
    val id: String,
    val title: String,
    val detail: String,
    val riskTag: String,
    val successMod: Int,
    val killBonusChance: Int,
    val saveWeaponMode: Boolean = false
)

data class MicroSituation(
    val title: String,
    val description: String,
    val alliesAlive: Int,
    val enemiesAlive: Int,
    val bombPlantedZone: TacticalZone?,
    val choices: List<MicroChoice>
)

data class RadarActor(
    val id: String,
    val label: String,
    val isAlly: Boolean,
    val isUser: Boolean,
    val position: MapPoint,
    val isAlive: Boolean
)

data class RadarSmoke(
    val position: MapPoint,
    val isFlash: Boolean = false
)

data class KillFeedEntry(
    val killer: String,
    val victim: String,
    val isKillerAlly: Boolean,
    val isHeadshot: Boolean,
    val weapon: String
)

data class MatchState(
    val mapSpec: TacticalMapSpec,
    val tournamentName: String,
    val tournamentStage: String,
    val playerNickname: String,
    val playerTeamName: String,
    val playerTeamTag: String,
    val opponentTeamId: String,
    val opponentTeamName: String,
    val opponentTeamTag: String,
    val opponentPower: Int,
    val playerRole: PlayerRole,
    val effectivePlayerPower: Int,
    val teamAvgPower: Int,
    val teamChemistry: Int,
    val baseTilt: Int,
    val isFlowActive: Boolean,

    // MR12 Round Progression
    val roundNumber: Int = 1,
    val playerScore: Int = 0,
    val opponentScore: Int = 0,
    val isPlayerCT: Boolean = true,
    val isOvertime: Boolean = false,
    val phase: MatchPhase = MatchPhase.BUY_PHASE,

    // Economy
    val playerBank: Int = 800,
    val lossStreak: Int = 0,
    val survivedWithRifle: Boolean = false,
    val selectedBuy: BuyOption? = null,
    val selectedTactic: TacticalAction? = null,
    val availableTactics: List<TacticalAction> = emptyList(),
    val microSituation: MicroSituation? = null,

    // Radar Visuals
    val actors: List<RadarActor> = emptyList(),
    val smokes: List<RadarSmoke> = emptyList(),
    val bombPoint: MapPoint? = null,
    val activeZoneHighlight: TacticalZone? = null,
    val killFeed: List<KillFeedEntry> = emptyList(),
    val roundHeadline: String = "Раунд 1 — Пистолетный. Выбери стартовый закуп.",
    val roundDetail: String = "Команда готова к выходу. Капитан ждёт твоего решения.",
    val lastRoundWon: Boolean? = null,

    // Live Player Telemetry
    val kills: Int = 0,
    val deaths: Int = 0,
    val assists: Int = 0,
    val headshots: Int = 0,
    val totalDamage: Int = 0,
    val clutchesWon: Int = 0,
    val openingKills: Int = 0,
    val liveTilt: Int = 12,
    val coachTrustDelta: Int = 0,
    val allyNames: List<String> = listOf("karr1x", "s1ren", "m0nesk", "b1tzy")
) {
    val roundsCompleted: Int get() = playerScore + opponentScore
    val adr: Float
        get() = if (roundsCompleted == 0) 0f else totalDamage.toFloat() / roundsCompleted
    val hsPercent: Int
        get() = if (kills == 0) 0 else ((headshots.toFloat() / kills) * 100f).roundToInt()
    val rating21: Float
        get() {
            val r = roundsCompleted.coerceAtLeast(1)
            val kpr = kills.toFloat() / r
            val dpr = deaths.toFloat() / r
            val apr = assists.toFloat() / r
            val adrFactor = adr / 76f
            val raw = 0.55f + (kpr * 0.62f) - (dpr * 0.34f) + (apr * 0.16f) + (adrFactor * 0.24f) +
                (clutchesWon * 0.05f) + (openingKills * 0.02f)
            return raw.coerceIn(0.35f, 2.35f)
        }
    val isPistolRound: Boolean
        get() = !isOvertime && (roundNumber == 1 || roundNumber == 13)
}

object TacticalMatchEngine {

    fun createMatch(
        career: CareerEntity,
        teammates: List<TeammateEntity>,
        opponent: LeagueTeamEntity
    ): MatchState {
        val mapSpec = GameCatalog.mapById(career.nextMapId)
        val role = PlayerRole.entries.find { it.name == career.roleName } ?: PlayerRole.ENTRY
        val effPower = GearBonusCalculator.effectiveCombatPower(career, mapSpec.id)
        val playersOnly = teammates.filter { !it.isCoach }
        val allyAvg = if (playersOnly.isEmpty()) effPower else {
            ((playersOnly.sumOf { it.rating } + effPower) / (playersOnly.size + 1))
        }
        val allyNames = playersOnly.map { it.nickname }.ifEmpty { listOf("karr1x", "s1ren", "m0nesk", "b1tzy") }
        val startCT = Random.nextBoolean()

        val initialActors = buildSpawnActors(mapSpec, startCT, career.nickname, allyNames)
        return MatchState(
            mapSpec = mapSpec,
            tournamentName = career.currentTournamentName,
            tournamentStage = career.currentTournamentStage,
            playerNickname = career.nickname,
            playerTeamName = career.teamName,
            playerTeamTag = career.teamTag,
            opponentTeamId = opponent.teamId,
            opponentTeamName = opponent.name,
            opponentTeamTag = opponent.tag,
            opponentPower = opponent.power,
            playerRole = role,
            effectivePlayerPower = effPower,
            teamAvgPower = allyAvg,
            teamChemistry = career.teamChemistry,
            baseTilt = career.tilt,
            liveTilt = career.tilt,
            isFlowActive = career.isInFlowState,
            isPlayerCT = startCT,
            actors = initialActors,
            allyNames = allyNames,
            roundHeadline = "Раунд 1 • Пистолетный (${if (startCT) "Защита CT" else "Атака T"})",
            roundDetail = "Карта ${mapSpec.name}. Сделай закуп на $800 и задай темп матчу."
        )
    }

    fun availableBuyOptions(state: MatchState): List<BuyOption> {
        if (state.isPistolRound) {
            return listOf(BuyOption.PISTOL_KEVLAR, BuyOption.PISTOL_UTILITY, BuyOption.ECO_SAVE)
        }
        if (state.survivedWithRifle) {
            // Player kept weapon from last round, cheaper re-buy options
            return listOf(BuyOption.FULL_BUY, BuyOption.AWP_BUY, BuyOption.ECO_SAVE)
        }
        return listOf(BuyOption.FULL_BUY, BuyOption.AWP_BUY, BuyOption.FORCE_BUY, BuyOption.ECO_SAVE)
    }

    fun effectiveBuyCost(state: MatchState, option: BuyOption): Int {
        if (state.survivedWithRifle && option == BuyOption.FULL_BUY) return 900
        return option.cost
    }

    fun applyBuySelection(state: MatchState, option: BuyOption): MatchState {
        val cost = effectiveBuyCost(state, option)
        val remainingBank = (state.playerBank - cost).coerceAtLeast(0)
        val tactics = generateTacticsForRound(state, option)
        return state.copy(
            playerBank = remainingBank,
            selectedBuy = option,
            availableTactics = tactics,
            phase = MatchPhase.TACTIC_PHASE,
            roundHeadline = "Фаза тактики • Раунд ${state.roundNumber}",
            roundDetail = "Выбери позицию и план действий на карте ${state.mapSpec.name}."
        )
    }

    private fun generateTacticsForRound(state: MatchState, buy: BuyOption): List<TacticalAction> {
        val powerDiff = (state.effectivePlayerPower + buy.firepowerBonus - state.opponentPower)
        val baseChance = (52 + powerDiff + ((state.teamChemistry - 55) / 4) - (state.liveTilt / 8)).coerceIn(22, 86)

        val roleBonusA = if (state.playerRole == PlayerRole.ENTRY || state.playerRole == PlayerRole.AWPER) 6 else 2
        val roleBonusMid = if (state.playerRole == PlayerRole.AWPER || state.playerRole == PlayerRole.IGL) 7 else 2
        val roleBonusSupp = if (state.playerRole == PlayerRole.SUPPORT || state.playerRole == PlayerRole.IGL) 8 else 3
        val roleBonusLurk = if (state.playerRole == PlayerRole.LURKER) 9 else 1

        return if (state.isPlayerCT) {
            listOf(
                TacticalAction(
                    id = "ct_anchor_a",
                    title = "Опорник плэнта A",
                    subtitle = "Держать ключевой угол на A и встречать выход соперника",
                    zone = TacticalZone.A_SITE,
                    iglRecommended = state.playerRole != PlayerRole.LURKER,
                    riskLabel = "Средний риск",
                    estimatedWinChance = (baseChance + roleBonusA).coerceIn(25, 90)
                ),
                TacticalAction(
                    id = "ct_mid_control",
                    title = "Агрессивный контроль Мида",
                    subtitle = "Занять центр карты под флешку и сломать тайминги атаки",
                    zone = TacticalZone.MID,
                    iglRecommended = state.playerRole == PlayerRole.AWPER || state.playerRole == PlayerRole.IGL,
                    riskLabel = "Высокий темп",
                    estimatedWinChance = (baseChance + roleBonusMid - 2).coerceIn(22, 88)
                ),
                TacticalAction(
                    id = "ct_support_b",
                    title = "Стяжка и гранаты на B",
                    subtitle = "Отбросить дымы на точку B и разменять тиммейта",
                    zone = TacticalZone.B_SITE,
                    iglRecommended = state.playerRole == PlayerRole.SUPPORT,
                    riskLabel = "Надёжно",
                    estimatedWinChance = (baseChance + roleBonusSupp + 2).coerceIn(30, 92)
                ),
                TacticalAction(
                    id = "ct_hero_push",
                    title = "Дерзкий поджим в спину (Hero Play)",
                    subtitle = "Проигнорировать колл IGL и поджать врага в одиночку ради 2+ фрагов",
                    zone = TacticalZone.FLANK,
                    iglRecommended = false,
                    riskLabel = "Высокий риск",
                    estimatedWinChance = (baseChance + roleBonusLurk - 9).coerceIn(18, 78),
                    isHeroPlay = true
                )
            )
        } else {
            listOf(
                TacticalAction(
                    id = "t_exec_a",
                    title = "Быстрый выход на плэнт A",
                    subtitle = "Раскидать смоки и ворваться на A первым номером",
                    zone = TacticalZone.A_SITE,
                    iglRecommended = state.playerRole == PlayerRole.ENTRY || state.playerRole == PlayerRole.SUPPORT,
                    riskLabel = "Агрессия",
                    estimatedWinChance = (baseChance + roleBonusA).coerceIn(25, 90)
                ),
                TacticalAction(
                    id = "t_split_mid",
                    title = "Сплит через Мид на B",
                    subtitle = "Выбить центр карты и зажать защитников с двух сторон",
                    zone = TacticalZone.MID,
                    iglRecommended = state.playerRole == PlayerRole.AWPER || state.playerRole == PlayerRole.IGL,
                    riskLabel = "Тактика",
                    estimatedWinChance = (baseChance + roleBonusMid + 1).coerceIn(25, 90)
                ),
                TacticalAction(
                    id = "t_lurk_b",
                    title = "Тихий люрк на фланге B",
                    subtitle = "Дождаться стяжки CT и отрезать врагов в спину",
                    zone = TacticalZone.B_SITE,
                    iglRecommended = state.playerRole == PlayerRole.LURKER,
                    riskLabel = "Тайминг",
                    estimatedWinChance = (baseChance + roleBonusLurk + 2).coerceIn(26, 90)
                ),
                TacticalAction(
                    id = "t_hero_dry",
                    title = "Соло-дуэль на миду (Hero Play)",
                    subtitle = "Сыграть от себя без раскидки и забрать ранний фраг",
                    zone = TacticalZone.FLANK,
                    iglRecommended = false,
                    riskLabel = "Риск / Хайлайт",
                    estimatedWinChance = (baseChance - 8).coerceIn(18, 78),
                    isHeroPlay = true
                )
            )
        }
    }

    fun applyTacticalAction(state: MatchState, action: TacticalAction): MatchState {
        val buy = state.selectedBuy ?: BuyOption.ECO_SAVE
        val targetZone = action.zone
        val tacticalActors = buildMidRoundActors(state, targetZone)
        val smokes = buildSmokesForZone(state.mapSpec, targetZone)
        val bombPt = when (targetZone) {
            TacticalZone.A_SITE -> state.mapSpec.aSite
            TacticalZone.B_SITE -> state.mapSpec.bSite
            else -> if (Random.nextBoolean()) state.mapSpec.aSite else state.mapSpec.bSite
        }

        // Trigger a clutch / retake / pivotal micro-decision on ~55% of rounds (or crucial match points)
        val isMatchPoint = state.playerScore >= 11 || state.opponentScore >= 11 || state.isOvertime
        val triggerMicro = isMatchPoint || state.isPistolRound || Random.nextFloat() < 0.52f

        if (triggerMicro) {
            val micro = buildMicroSituation(state, action, buy)
            val initialFeed = listOf(
                KillFeedEntry(
                    killer = state.allyNames.firstOrNull() ?: "s1ren",
                    victim = "${state.opponentTeamTag} Opener",
                    isKillerAlly = true,
                    isHeadshot = Random.nextBoolean(),
                    weapon = if (state.isPistolRound) "USP-S" else "AK-47"
                ),
                KillFeedEntry(
                    killer = "${state.opponentTeamTag} Star",
                    victim = state.allyNames.getOrNull(1) ?: "karr1x",
                    isKillerAlly = false,
                    isHeadshot = true,
                    weapon = if (state.isPistolRound) "Glock" else "M4A1-S"
                )
            )
            return state.copy(
                selectedTactic = action,
                microSituation = micro,
                phase = MatchPhase.MICRO_DECISION,
                actors = tacticalActors,
                smokes = smokes,
                bombPoint = if (micro.bombPlantedZone != null) bombPt else null,
                activeZoneHighlight = targetZone,
                killFeed = initialFeed,
                roundHeadline = "Ключевой эпизод: ${micro.title}",
                roundDetail = micro.description
            )
        }

        return resolveRound(state.copy(selectedTactic = action, actors = tacticalActors, smokes = smokes, activeZoneHighlight = targetZone), null)
    }

    private fun buildMicroSituation(
        state: MatchState,
        action: TacticalAction,
        buy: BuyOption
    ): MicroSituation {
        val zoneName = when (action.zone) {
            TacticalZone.A_SITE -> "плэнте A"
            TacticalZone.B_SITE -> "плэнте B"
            TacticalZone.MID -> "Миде"
            TacticalZone.FLANK -> "фланге"
        }
        val roll = Random.nextInt(3)
        return when {
            state.isPlayerCT && roll == 0 -> MicroSituation(
                title = "Клатч 1v2 на ретейке",
                description = "Бомба установлена на $zoneName. Осталось 22 секунды, оба врага в пост-плэнте.",
                alliesAlive = 1,
                enemiesAlive = 2,
                bombPlantedZone = action.zone,
                choices = listOf(
                    MicroChoice("fake_defuse", "Фейк-дефьюз и префаер", "Выманить первого игрока звуком дефьюза и забрать дуэль", "Интеллект", 8, 25),
                    MicroChoice("wide_swing", "Широкий выход на стрельбе", "Положиться на чистый аим и резко выбить позицию", "Механика", 4, 35),
                    MicroChoice("save_gun", "Сейв оружия в углу", "Отдать раунд, но сохранить винтовку ($buy) на следующий", "Экономика", -40, 0, saveWeaponMode = true)
                )
            )
            !state.isPlayerCT && roll == 1 -> MicroSituation(
                title = "Пост-плэнт 2v2",
                description = "Бомба тикает на $zoneName. Защита CT стягивается с двух направлений под флешки.",
                alliesAlive = 2,
                enemiesAlive = 2,
                bombPlantedZone = action.zone,
                choices = listOf(
                    MicroChoice("crossfire", "Перекрёстный огонь с тиммейтом", "Сыграть на размен по таймингу (бонус от химии команды)", "Команда", 10, 18),
                    MicroChoice("off_angle", "Нестандартный офф-англ", "Словить опорника на неожиданности и сделать двойной фраг", "Риск", 5, 32),
                    MicroChoice("play_time", "Играть от времени и дыма", "Не вступать в дуэль, тянуть секунды до взрыва", "Надёжно", 7, 10)
                )
            )
            else -> MicroSituation(
                title = "Решающая дуэль в $zoneName",
                description = "Размены идут 3 на 3. Лидер соперника выходит на тебя с префаером.",
                alliesAlive = 3,
                enemiesAlive = 3,
                bombPlantedZone = null,
                choices = listOf(
                    MicroChoice("counter_flash", "Ответная поп-флешка + выход", "Ослепить соперника и безопасно забрать фраг", "Утилити", 9, 24),
                    MicroChoice("headshot_duel", "Жёсткий пик в голову", "Взять дуэль чистым рефлексом ради прорыва раунда", "Аим", 4, 36),
                    MicroChoice("fall_back", "Отойти под размен", "Отдать позицию, сохранить HP и дождаться стяжки команды", "Сейвово", 6, 12)
                )
            )
        }
    }

    fun applyMicroChoice(state: MatchState, choice: MicroChoice): MatchState {
        return resolveRound(state, choice)
    }

    private fun resolveRound(state: MatchState, microChoice: MicroChoice?): MatchState {
        val buy = state.selectedBuy ?: BuyOption.ECO_SAVE
        val tactic = state.selectedTactic
        val isHero = tactic?.isHeroPlay == true

        val baseWinChance = tactic?.estimatedWinChance ?: 50
        val microMod = microChoice?.successMod ?: 0
        val chemMod = if (microChoice?.id == "crossfire") (state.teamChemistry - 50) / 5 else 0
        val flowMod = if (state.isFlowActive) 6 else 0

        val finalWinChance = if (microChoice?.saveWeaponMode == true) {
            8
        } else {
            (baseWinChance + microMod + chemMod + flowMod).coerceIn(10, 93)
        }

        val wonRound = Random.nextInt(100) < finalWinChance

        // Calculate player's individual kills, deaths, assists, damage
        val killSkill = (state.effectivePlayerPower + buy.firepowerBonus + (microChoice?.killBonusChance ?: 0) - state.opponentPower)
        var roundKills = when {
            microChoice?.saveWeaponMode == true -> if (Random.nextFloat() < 0.25f) 1 else 0
            wonRound && isHero -> Random.nextInt(1, 4) // 1..3 hero kills
            wonRound -> {
                val roll = Random.nextInt(100) + killSkill
                when {
                    roll > 112 -> 3
                    roll > 74 -> 2
                    roll > 32 -> 1
                    else -> 0
                }
            }
            else -> {
                val roll = Random.nextInt(100) + killSkill
                when {
                    roll > 95 -> 2
                    roll > 52 -> 1
                    else -> 0
                }
            }
        }
        roundKills = roundKills.coerceIn(0, 4)

        val playerDied = when {
            microChoice?.saveWeaponMode == true -> Random.nextFloat() < 0.15f
            wonRound -> Random.nextFloat() < (if (state.playerRole == PlayerRole.ENTRY || isHero) 0.48f else 0.28f)
            else -> Random.nextFloat() < 0.84f
        }
        val roundDeaths = if (playerDied) 1 else 0
        val roundAssists = if (Random.nextFloat() < (0.28f + (buy.utilityBonus * 0.03f))) 1 else 0
        val roundHeadshots = (0 until roundKills).count { Random.nextFloat() < (0.42f + (state.effectivePlayerPower / 350f)) }
        val roundDamage = (roundKills * Random.nextInt(82, 108) + roundAssists * Random.nextInt(32, 65) + Random.nextInt(0, 28)).coerceAtMost(420)
        val wonClutch = wonRound && (state.microSituation?.alliesAlive == 1) && roundKills >= 1
        val gotOpening = roundKills >= 1 && (state.playerRole == PlayerRole.ENTRY || state.playerRole == PlayerRole.AWPER || isHero) && Random.nextFloat() < 0.45f

        val newPlayerScore = state.playerScore + if (wonRound) 1 else 0
        val newOpponentScore = state.opponentScore + if (wonRound) 0 else 1

        // Tilt & Coach Trust adjustments
        val tiltDelta = when {
            wonClutch -> -7
            wonRound && roundKills >= 2 -> -4
            wonRound -> -2
            !wonRound && roundKills == 0 && playerDied -> +5
            !wonRound -> +2
            else -> 0
        }
        val trustDelta = when {
            isHero && wonRound && roundKills >= 2 -> +2
            isHero && !wonRound -> -4
            tactic?.iglRecommended == true && wonRound -> +1
            else -> 0
        }

        // Economy update
        val nextLossStreak = if (wonRound) 0 else (state.lossStreak + 1).coerceAtMost(4)
        val roundIncome = if (wonRound) 3250 else (1400 + nextLossStreak * 500)
        val killReward = roundKills * (if (buy == BuyOption.AWP_BUY) 100 else 300)
        val updatedBank = (state.playerBank + roundIncome + killReward).coerceAtMost(16000)

        // Build kill feed for visual immersion
        val weaponName = when (buy) {
            BuyOption.AWP_BUY -> "AWP"
            BuyOption.FULL_BUY -> if (state.isPlayerCT) "M4A1-S" else "AK-47"
            BuyOption.FORCE_BUY -> "Deagle"
            else -> if (state.isPlayerCT) "USP-S" else "Glock"
        }
        val feed = mutableListOf<KillFeedEntry>()
        repeat(roundKills) { idx ->
            feed.add(
                KillFeedEntry(
                    killer = state.playerNickname,
                    victim = "${state.opponentTeamTag} #${idx + 1}",
                    isKillerAlly = true,
                    isHeadshot = idx < roundHeadshots,
                    weapon = weaponName
                )
            )
        }
        if (playerDied) {
            feed.add(
                KillFeedEntry(
                    killer = "${state.opponentTeamTag} Ace",
                    victim = state.playerNickname,
                    isKillerAlly = false,
                    isHeadshot = Random.nextBoolean(),
                    weapon = if (state.isPistolRound) "USP-S" else "AK-47"
                )
            )
        }
        if (feed.isEmpty()) {
            feed.add(
                KillFeedEntry(
                    killer = if (wonRound) state.allyNames.first() else "${state.opponentTeamTag} Rifler",
                    victim = if (wonRound) "${state.opponentTeamTag} Support" else state.allyNames.last(),
                    isKillerAlly = wonRound,
                    isHeadshot = true,
                    weapon = if (state.isPistolRound) "Glock" else "M4A4"
                )
            )
        }

        // Check match end (MR12: first to 13, or OT win by 2 after 12-12)
        val isMatchOver = checkMatchOver(newPlayerScore, newOpponentScore)
        val nextPhase = if (isMatchOver) MatchPhase.MATCH_COMPLETE else MatchPhase.ROUND_RESULT

        val summaryHeadline = when {
            isMatchOver && newPlayerScore > newOpponentScore -> "ПОБЕДА ${newPlayerScore}:${newOpponentScore}!"
            isMatchOver -> "ПОРАЖЕНИЕ ${newPlayerScore}:${newOpponentScore}"
            wonClutch -> "КЛАТЧ ВЗЯТ! Раунд за ${state.playerTeamTag}"
            wonRound -> "Раунд ${state.roundNumber} выигран (${newPlayerScore}:${newOpponentScore})"
            microChoice?.saveWeaponMode == true -> "Оружие сохранено • Раунд за ${state.opponentTeamTag}"
            else -> "Раунд ${state.roundNumber} проигран (${newPlayerScore}:${newOpponentScore})"
        }
        val summaryDetail = buildString {
            append("Твой импакт: $roundKills фрагов, $roundDamage урона")
            if (roundAssists > 0) append(", $roundAssists ассист")
            if (wonClutch) append(" • +1 клатч!")
            if (isHero && !wonRound) append(" • Тренер недоволен нарушением колла.")
            if (isHero && wonRound && roundKills >= 2) append(" • Трибуны взрываются от твоего хайлайта!")
        }

        val resolvedActors = state.actors.map { actor ->
            when {
                actor.isUser -> actor.copy(isAlive = !playerDied)
                actor.isAlly -> actor.copy(isAlive = wonRound && Random.nextBoolean())
                else -> actor.copy(isAlive = !wonRound && Random.nextBoolean())
            }
        }

        return state.copy(
            playerScore = newPlayerScore,
            opponentScore = newOpponentScore,
            playerBank = updatedBank,
            lossStreak = nextLossStreak,
            survivedWithRifle = !playerDied && (buy == BuyOption.FULL_BUY || buy == BuyOption.AWP_BUY),
            phase = nextPhase,
            microSituation = null,
            actors = resolvedActors,
            killFeed = feed.take(5),
            roundHeadline = summaryHeadline,
            roundDetail = summaryDetail,
            lastRoundWon = wonRound,
            kills = state.kills + roundKills,
            deaths = state.deaths + roundDeaths,
            assists = state.assists + roundAssists,
            headshots = state.headshots + roundHeadshots,
            totalDamage = state.totalDamage + roundDamage,
            clutchesWon = state.clutchesWon + if (wonClutch) 1 else 0,
            openingKills = state.openingKills + if (gotOpening) 1 else 0,
            liveTilt = (state.liveTilt + tiltDelta).coerceIn(0, 100),
            coachTrustDelta = state.coachTrustDelta + trustDelta
        )
    }

    fun prepareNextRound(state: MatchState): MatchState {
        if (state.phase == MatchPhase.MATCH_COMPLETE) return state
        val nextRound = state.roundNumber + 1
        val enteringSecondHalf = nextRound == 13
        val enteringOvertime = state.playerScore == 12 && state.opponentScore == 12
        val otSwitch = state.isOvertime && ((nextRound - 25) % 3 == 0)

        val nextSideCT = if (enteringSecondHalf || otSwitch) !state.isPlayerCT else state.isPlayerCT
        val isNowOT = state.isOvertime || enteringOvertime
        val nextBank = when {
            enteringSecondHalf -> 800
            enteringOvertime || otSwitch -> 10000
            else -> state.playerBank
        }
        val keepRifle = if (enteringSecondHalf || enteringOvertime || otSwitch) false else state.survivedWithRifle

        val headline = when {
            enteringOvertime -> "ОВЕРТАЙМ! Раунд $nextRound • Бюджет $10,000"
            enteringSecondHalf -> "Смена сторон! Раунд 13 — Пистолетный (${if (nextSideCT) "CT" else "T"})"
            else -> "Раунд $nextRound • ${if (nextSideCT) "Защита CT" else "Атака T"}"
        }

        return state.copy(
            roundNumber = nextRound,
            isPlayerCT = nextSideCT,
            isOvertime = isNowOT,
            playerBank = nextBank,
            lossStreak = if (enteringSecondHalf || enteringOvertime) 0 else state.lossStreak,
            survivedWithRifle = keepRifle,
            selectedBuy = null,
            selectedTactic = null,
            microSituation = null,
            phase = MatchPhase.BUY_PHASE,
            actors = buildSpawnActors(state.mapSpec, nextSideCT, state.playerNickname, state.allyNames),
            smokes = emptyList(),
            bombPoint = null,
            activeZoneHighlight = null,
            killFeed = emptyList(),
            roundHeadline = headline,
            roundDetail = "Оцени свой бюджет ($${nextBank}) и выбери закуп на раунд."
        )
    }

    fun fastSimulateToEnd(currentState: MatchState): MatchState {
        var s = currentState
        var safetyGuard = 0
        while (s.phase != MatchPhase.MATCH_COMPLETE && safetyGuard < 45) {
            safetyGuard++
            if (s.phase == MatchPhase.ROUND_RESULT) {
                s = prepareNextRound(s)
            }
            if (s.phase == MatchPhase.BUY_PHASE) {
                val options = availableBuyOptions(s)
                val bestAffordable = options.firstOrNull { opt ->
                    val cost = effectiveBuyCost(s, opt)
                    cost <= s.playerBank && opt != BuyOption.ECO_SAVE
                } ?: BuyOption.ECO_SAVE
                s = applyBuySelection(s, bestAffordable)
            }
            if (s.phase == MatchPhase.TACTIC_PHASE) {
                val recommended = s.availableTactics.firstOrNull { it.iglRecommended }
                    ?: s.availableTactics.maxByOrNull { it.estimatedWinChance }
                    ?: s.availableTactics.first()
                s = resolveRound(s.copy(selectedTactic = recommended), null)
            }
            if (s.phase == MatchPhase.MICRO_DECISION) {
                val bestChoice = s.microSituation?.choices?.maxByOrNull { it.successMod }
                s = resolveRound(s, bestChoice)
            }
        }
        return s
    }

    private fun checkMatchOver(pScore: Int, oScore: Int): Boolean {
        if (pScore < 13 && oScore < 13) return false
        if (pScore == 12 && oScore == 12) return false
        if (pScore >= 13 && oScore < 12) return true
        if (oScore >= 13 && pScore < 12) return true
        // Overtime: win by 2 with at least 16, or every 3-round OT block
        return (pScore >= 16 || oScore >= 16) && abs(pScore - oScore) >= 2
    }

    private fun buildSpawnActors(
        map: TacticalMapSpec,
        isPlayerCT: Boolean,
        nickname: String,
        allyNames: List<String>
    ): List<RadarActor> {
        val allyBase = if (isPlayerCT) map.ctSpawn else map.tSpawn
        val enemyBase = if (isPlayerCT) map.tSpawn else map.ctSpawn
        val offsets = listOf(
            MapPoint(0f, 0f),
            MapPoint(-0.07f, 0.02f),
            MapPoint(0.07f, 0.02f),
            MapPoint(-0.04f, -0.04f),
            MapPoint(0.04f, -0.04f)
        )
        val allies = (0 until 5).map { idx ->
            val o = offsets[idx]
            RadarActor(
                id = "ally_$idx",
                label = if (idx == 0) nickname.take(3).uppercase() else (allyNames.getOrNull(idx - 1)?.take(2)?.uppercase() ?: "A$idx"),
                isAlly = true,
                isUser = idx == 0,
                position = MapPoint((allyBase.x + o.x).coerceIn(0.08f, 0.92f), (allyBase.y + o.y).coerceIn(0.08f, 0.92f)),
                isAlive = true
            )
        }
        val enemies = (0 until 5).map { idx ->
            val o = offsets[idx]
            RadarActor(
                id = "enemy_$idx",
                label = "E${idx + 1}",
                isAlly = false,
                isUser = false,
                position = MapPoint((enemyBase.x + o.x).coerceIn(0.08f, 0.92f), (enemyBase.y + o.y).coerceIn(0.08f, 0.92f)),
                isAlive = true
            )
        }
        return allies + enemies
    }

    private fun buildMidRoundActors(state: MatchState, targetZone: TacticalZone): List<RadarActor> {
        val map = state.mapSpec
        val focusPoint = when (targetZone) {
            TacticalZone.A_SITE -> map.aSite
            TacticalZone.B_SITE -> map.bSite
            TacticalZone.MID -> map.midPoint
            TacticalZone.FLANK -> MapPoint((map.midPoint.x + 0.22f).coerceIn(0.15f, 0.85f), 0.62f)
        }
        val spread = listOf(
            focusPoint,
            MapPoint((focusPoint.x - 0.09f).coerceIn(0.1f, 0.9f), (focusPoint.y + 0.07f).coerceIn(0.1f, 0.9f)),
            map.midPoint,
            if (targetZone == TacticalZone.A_SITE) map.bSite else map.aSite,
            MapPoint((map.midPoint.x + 0.11f).coerceIn(0.1f, 0.9f), (map.midPoint.y - 0.08f).coerceIn(0.1f, 0.9f))
        )
        return state.actors.mapIndexed { idx, actor ->
            val target = if (actor.isAlly) {
                spread[idx % spread.size]
            } else {
                val eBase = spread[(idx + 1) % spread.size]
                MapPoint((eBase.x + Random.nextFloat() * 0.08f - 0.04f).coerceIn(0.1f, 0.9f), (eBase.y + Random.nextFloat() * 0.08f - 0.04f).coerceIn(0.1f, 0.9f))
            }
            actor.copy(position = target, isAlive = true)
        }
    }

    private fun buildSmokesForZone(map: TacticalMapSpec, zone: TacticalZone): List<RadarSmoke> {
        val pt = when (zone) {
            TacticalZone.A_SITE -> map.aSite
            TacticalZone.B_SITE -> map.bSite
            TacticalZone.MID -> map.midPoint
            TacticalZone.FLANK -> map.midPoint
        }
        return listOf(
            RadarSmoke(MapPoint((pt.x + 0.05f).coerceIn(0.12f, 0.88f), (pt.y + 0.04f).coerceIn(0.12f, 0.88f)), isFlash = false),
            RadarSmoke(MapPoint((pt.x - 0.05f).coerceIn(0.12f, 0.88f), (pt.y - 0.03f).coerceIn(0.12f, 0.88f)), isFlash = true)
        )
    }
}
