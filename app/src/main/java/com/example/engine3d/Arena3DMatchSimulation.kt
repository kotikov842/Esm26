package com.example.engine3d

import com.example.data.local.CareerEntity
import com.example.data.local.LeagueTeamEntity
import com.example.data.local.TeammateEntity
import com.example.data.model.CompetitiveTier
import com.example.data.model.GameCatalog
import com.example.data.model.MatchFormat
import com.example.data.model.PlayerRole
import com.example.data.model.TacticalGameplan
import com.example.data.model.TournamentEventType
import com.example.data.roster.ProTeamRecord
import com.example.domain.GearBonusCalculator
import com.example.domain.KillFeedEntry
import kotlin.math.abs
import kotlin.math.atan2
import kotlin.math.hypot
import kotlin.math.roundToInt
import kotlin.random.Random

enum class CameraFocusMode(val title: String) {
    OVERVIEW("Обзор"),
    SITE_A("Плэнт A"),
    SITE_B("Плэнт B"),
    MID("Мид"),
    FOLLOW_PLAYER("Игрок")
}

enum class ArenaWeaponType(val label: String) {
    PISTOL("USP / Glock"),
    RIFLE("AK / M4"),
    AWP("AWP")
}

enum class RoundEconomyTier(val label: String, val combatBonus: Float) {
    PISTOL("PISTOL", 0f),
    ECO("ECO", -0.075f),
    FORCE("FORCE BUY", -0.025f),
    FULL_BUY("FULL BUY", +0.045f)
}

data class RoundOutcomeRecord(
    val roundNumber: Int,
    val allyWon: Boolean,
    val reasonLabel: String,
    val allyScoreAfter: Int,
    val enemyScoreAfter: Int,
    val allyBuyTier: RoundEconomyTier
)

data class KeyHighlightEntry(
    val roundNumber: Int,
    val title: String,
    val detail: String,
    val isAllyHighlight: Boolean
)

data class ArenaBox3D(
    val id: String,
    val cx: Float,
    val cy: Float,
    val cz: Float,
    val sx: Float,
    val sy: Float,
    val sz: Float,
    val r: Float,
    val g: Float,
    val b: Float,
    val isSiteMarker: Boolean = false
)

data class Player3DState(
    val id: String,
    val nickname: String,
    val role: PlayerRole,
    val isAlly: Boolean,
    val isUser: Boolean,
    val skillPower: Int,
    val x: Float,
    val z: Float,
    val targetX: Float,
    val targetZ: Float,
    val yawRad: Float = 0f,
    val walkPhase: Float = 0f,
    val hp: Int = 100,
    val isAlive: Boolean = true,
    val weapon: ArenaWeaponType = ArenaWeaponType.RIFLE,
    val kills: Int = 0,
    val deaths: Int = 0,
    val assists: Int = 0,
    val headshots: Int = 0,
    val totalDamage: Int = 0,
    val kastRounds: Int = 0,
    val mvps: Int = 0,
    val roundKills: Int = 0,
    val roundKastEarned: Boolean = false,
    val fireCooldown: Float = 0f
) {
    fun rating21(roundsCompleted: Int): Float {
        val r = roundsCompleted.coerceAtLeast(1)
        val kpr = kills.toFloat() / r
        val dpr = deaths.toFloat() / r
        val apr = assists.toFloat() / r
        val adr = totalDamage.toFloat() / r
        val kast = (kastRounds.toFloat() / r)
        val raw = 0.42f + (kpr * 0.58f) - (dpr * 0.29f) + (apr * 0.14f) + (kast * 0.25f) + ((adr / 78f) * 0.22f)
        return raw.coerceIn(0.35f, 2.35f)
    }

    fun adr(roundsCompleted: Int): Float =
        if (roundsCompleted <= 0) 0f else totalDamage.toFloat() / roundsCompleted

    fun kastPct(roundsCompleted: Int): Float =
        if (roundsCompleted <= 0) 0f else (kastRounds.toFloat() / roundsCompleted) * 100f

    fun hsPct(): Int = if (kills <= 0) 0 else ((headshots.toFloat() / kills) * 100f).roundToInt()
}

data class Tracer3D(
    val x1: Float,
    val z1: Float,
    val x2: Float,
    val z2: Float,
    val isAlly: Boolean,
    val ttl: Float = 0.22f
)

data class Smoke3D(
    val x: Float,
    val z: Float,
    val radius: Float = 2.4f,
    val ttl: Float = 14f
)

data class Arena3DMatchState(
    val arenaName: String = "Bastion 3D Arena",
    val mapId: String,
    val mapName: String,
    val format: MatchFormat = MatchFormat.BO1,
    val gameplan: TacticalGameplan = TacticalGameplan.DEFAULT_CONTROL,
    val eventType: TournamentEventType = TournamentEventType.REGIONAL,
    val tournamentName: String,
    val tournamentStage: String,
    val playerNickname: String,
    val playerTeamId: String,
    val playerTeamName: String,
    val playerTeamTag: String,
    val playerPrimaryHex: String,
    val opponentTeamId: String,
    val opponentTeamName: String,
    val opponentTeamTag: String,
    val opponentPrimaryHex: String,
    val teamChemistry: Int,
    val playerBaseTilt: Int,
    val demoPrepBonus: Int,
    val mapFamiliarityBonus: Int = 0,
    val prepBonus: Int = 0,

    // Match progress
    val roundNumber: Int = 1,
    val playerScore: Int = 0,
    val opponentScore: Int = 0,
    val isPlayerCT: Boolean = true,
    val isOvertime: Boolean = false,
    val roundTimerSeconds: Float = 115f,
    val bombPlanted: Boolean = false,
    val bombX: Float = 0f,
    val bombZ: Float = 0f,
    val bombTimerSeconds: Float = 40f,
    val roundResetDelay: Float = 0f,
    val isMatchComplete: Boolean = false,

    // In-match CS2 Team Economy
    val allyBank: Int = 800,
    val enemyBank: Int = 800,
    val allyLossStreak: Int = 0,
    val enemyLossStreak: Int = 0,
    val allyBuyTier: RoundEconomyTier = RoundEconomyTier.PISTOL,
    val enemyBuyTier: RoundEconomyTier = RoundEconomyTier.PISTOL,

    // Tactical Pause & Live Coaching
    val timeoutsLeft: Int = 3,
    val isTacticalTimeoutOpen: Boolean = false,
    val activeTimeoutBoostRounds: Int = 0,
    val lastTimeoutCallLabel: String = "",

    // Controls
    val isPaused: Boolean = false,
    val speedMultiplier: Float = 1f,
    val cameraFocus: CameraFocusMode = CameraFocusMode.OVERVIEW,

    // Live 3D World Entities & Broadcast History
    val players: List<Player3DState>,
    val tracers: List<Tracer3D> = emptyList(),
    val smokes: List<Smoke3D> = emptyList(),
    val killFeed: List<KillFeedEntry> = emptyList(),
    val roundHistory: List<RoundOutcomeRecord> = emptyList(),
    val keyHighlights: List<KeyHighlightEntry> = emptyList(),
    val eventHeadline: String = "Раунд 1 • Пистолетный раунд • Выход на позиции",
    val liveTilt: Int = 12
) {
    val roundsCompleted: Int get() = playerScore + opponentScore
    val userPlayer: Player3DState get() = players.firstOrNull { it.isUser } ?: players.first()
    val mvpPlayer: Player3DState
        get() = players.maxByOrNull {
            it.rating21(roundsCompleted) + if (it.isAlly == (playerScore >= opponentScore)) 0.12f else 0f
        } ?: userPlayer
}

/**
 * Original 3D Tactical CS2 Arena ("Bastion 3D Arena") geometry & real-time 5v5 simulation engine.
 * Features CS2 round economy, buy tiers, tactical pauses with live coaching adjustments,
 * key episode tracking, and round-by-round broadcast timeline.
 */
object Arena3DMatchEngine {

    // Warm sunlit sandstone & tactical concrete arena geometry (Esports Broadcast style)
    val arenaBoxes: List<ArenaBox3D> = listOf(
        // Perimeter outer sandstone walls
        ArenaBox3D("wall_north", 0f, 1.5f, -14.2f, 40.8f, 3.0f, 0.8f, 0.52f, 0.45f, 0.36f),
        ArenaBox3D("wall_south", 0f, 1.5f, 14.2f, 40.8f, 3.0f, 0.8f, 0.52f, 0.45f, 0.36f),
        ArenaBox3D("wall_west", -20.2f, 1.5f, 0f, 0.8f, 3.0f, 28.8f, 0.49f, 0.42f, 0.34f),
        ArenaBox3D("wall_east", 20.2f, 1.5f, 0f, 0.8f, 3.0f, 28.8f, 0.49f, 0.42f, 0.34f),

        // Bombsite A raised platform & tactical crates (West — warm amber highlight)
        ArenaBox3D("site_a_deck", -12.5f, 0.12f, -5.5f, 7.6f, 0.24f, 6.2f, 0.62f, 0.47f, 0.26f, isSiteMarker = true),
        ArenaBox3D("site_a_crate1", -13.8f, 1.0f, -6.2f, 1.8f, 2.0f, 1.8f, 0.72f, 0.56f, 0.34f),
        ArenaBox3D("site_a_crate2", -10.8f, 0.85f, -4.4f, 1.6f, 1.7f, 1.6f, 0.66f, 0.52f, 0.33f),
        ArenaBox3D("site_a_wall_div", -7.4f, 1.35f, -5.2f, 1.1f, 2.7f, 6.4f, 0.56f, 0.49f, 0.40f),

        // Bombsite B raised platform & stone pillar (East — cool tactical slate highlight)
        ArenaBox3D("site_b_deck", 12.5f, 0.12f, -5.5f, 7.6f, 0.24f, 6.2f, 0.38f, 0.47f, 0.54f, isSiteMarker = true),
        ArenaBox3D("site_b_pillar", 12.2f, 1.3f, -5.5f, 2.0f, 2.6f, 2.0f, 0.58f, 0.52f, 0.44f),
        ArenaBox3D("site_b_crate", 14.8f, 0.85f, -3.5f, 1.8f, 1.7f, 1.4f, 0.68f, 0.53f, 0.33f),
        ArenaBox3D("site_b_wall_div", 7.4f, 1.35f, -5.2f, 1.1f, 2.7f, 6.4f, 0.56f, 0.49f, 0.40f),

        // Mid tactical structures & lane dividers
        ArenaBox3D("mid_center_box", 0f, 0.95f, 0.4f, 2.8f, 1.9f, 2.2f, 0.64f, 0.55f, 0.42f),
        ArenaBox3D("mid_west_bunker", -9.5f, 1.25f, 4.2f, 5.2f, 2.5f, 2.2f, 0.54f, 0.46f, 0.38f),
        ArenaBox3D("mid_east_bunker", 9.5f, 1.25f, 4.2f, 5.2f, 2.5f, 2.2f, 0.54f, 0.46f, 0.38f),
        ArenaBox3D("ct_spawn_cover", 0f, 0.9f, -9.8f, 4.6f, 1.8f, 1.0f, 0.36f, 0.46f, 0.56f),
        ArenaBox3D("t_spawn_cover", 0f, 0.9f, 9.6f, 4.6f, 1.8f, 1.0f, 0.68f, 0.50f, 0.28f)
    )

    fun createMatch(
        career: CareerEntity,
        teammates: List<TeammateEntity>,
        opponentTeam: LeagueTeamEntity,
        opponentRecord: ProTeamRecord?,
        myTeamRecord: ProTeamRecord?,
        format: MatchFormat = MatchFormat.BO1,
        gameplan: TacticalGameplan = TacticalGameplan.DEFAULT_CONTROL,
        selectedMapId: String = career.activeMatchMapId,
        prepMask: Int = career.prepCompletedMask,
        eventType: TournamentEventType = GameCatalog.eventTypeFor(
            CompetitiveTier.fromLevel(career.teamTierLevel),
            career.tournamentWinsInRun
        )
    ): Arena3DMatchState {
        val mapSpec = GameCatalog.mapById(selectedMapId)
        val userRole = PlayerRole.entries.find { it.name == career.roleName } ?: PlayerRole.RIFLER
        val userEffPower = GearBonusCalculator.effectiveCombatPower(career, mapSpec.id)
        val mapMastery = career.mapMasteryMap()[mapSpec.id] ?: 55
        val mapFamiliarityBonus = ((mapMastery - 55) / 8).coerceIn(-2, 6)
        val prepStepsDone = Integer.bitCount(prepMask)
        val prepBonus = prepStepsDone * 2
        val startCT = Random.nextBoolean()

        val allyRoster = mutableListOf(
            Player3DState(
                id = "ally_0",
                nickname = career.nickname,
                role = userRole,
                isAlly = true,
                isUser = true,
                skillPower = (userEffPower + prepBonus / 2).coerceIn(45, 99),
                x = 0f,
                z = 0f,
                targetX = 0f,
                targetZ = 0f,
                weapon = ArenaWeaponType.PISTOL
            )
        )

        val realMates = teammates.filter { !it.isCoach }.take(4)
        for (i in 0 until 4) {
            val tm = realMates.getOrNull(i)
            val r = PlayerRole.entries.find { it.name == tm?.roleName }
                ?: PlayerRole.entries[(i + 1) % PlayerRole.entries.size]
            allyRoster.add(
                Player3DState(
                    id = "ally_${i + 1}",
                    nickname = tm?.nickname ?: "Teammate${i + 1}",
                    role = r,
                    isAlly = true,
                    isUser = false,
                    skillPower = tm?.rating ?: (career.overallSkill - 2).coerceIn(50, 92),
                    x = 0f,
                    z = 0f,
                    targetX = 0f,
                    targetZ = 0f,
                    weapon = ArenaWeaponType.PISTOL
                )
            )
        }

        val enemyRoster = (0 until 5).map { idx ->
            val p = opponentRecord?.players?.getOrNull(idx)
            val r = p?.role ?: PlayerRole.entries[idx % PlayerRole.entries.size]
            Player3DState(
                id = "enemy_$idx",
                nickname = p?.nickname ?: "${opponentTeam.tag}_${idx + 1}",
                role = r,
                isAlly = false,
                isUser = false,
                skillPower = p?.overall ?: opponentTeam.power,
                x = 0f,
                z = 0f,
                targetX = 0f,
                targetZ = 0f,
                weapon = ArenaWeaponType.PISTOL
            )
        }

        val initial = Arena3DMatchState(
            arenaName = "${mapSpec.name} • 3D Arena",
            mapId = mapSpec.id,
            mapName = mapSpec.name,
            format = format,
            gameplan = gameplan,
            eventType = eventType,
            tournamentName = career.currentTournamentName,
            tournamentStage = career.currentTournamentStage,
            playerNickname = career.nickname,
            playerTeamId = career.teamId,
            playerTeamName = career.teamName,
            playerTeamTag = career.teamTag,
            playerPrimaryHex = myTeamRecord?.primaryColorHex ?: "#F5B700",
            opponentTeamId = opponentTeam.teamId,
            opponentTeamName = opponentTeam.name,
            opponentTeamTag = opponentTeam.tag,
            opponentPrimaryHex = opponentRecord?.primaryColorHex ?: "#EF4444",
            teamChemistry = career.teamChemistry,
            playerBaseTilt = career.tilt,
            demoPrepBonus = career.demoPrepBonus,
            mapFamiliarityBonus = mapFamiliarityBonus,
            prepBonus = prepBonus,
            isPlayerCT = startCT,
            allyBank = 800,
            enemyBank = 800,
            allyBuyTier = RoundEconomyTier.PISTOL,
            enemyBuyTier = RoundEconomyTier.PISTOL,
            players = allyRoster + enemyRoster,
            liveTilt = career.tilt
        )
        return setupRoundPositions(initial)
    }

    /**
     * Live Tactical Pause: consumes 1 of 3 timeouts, switches team gameplan, reduces tilt,
     * and grants a 3-round tactical coaching boost.
     */
    fun applyTacticalTimeoutCall(
        state: Arena3DMatchState,
        newGameplan: TacticalGameplan
    ): Arena3DMatchState {
        if (state.timeoutsLeft <= 0 || state.isMatchComplete) {
            return state.copy(isTacticalTimeoutOpen = false, isPaused = false)
        }
        val highlight = KeyHighlightEntry(
            roundNumber = state.roundNumber,
            title = "Тактическая пауза (${state.playerTeamTag})",
            detail = "Тренер перестроил план на «${newGameplan.title}» • -10 тильта, буст на 3 раунда",
            isAllyHighlight = true
        )
        return state.copy(
            gameplan = newGameplan,
            timeoutsLeft = (state.timeoutsLeft - 1).coerceAtLeast(0),
            isTacticalTimeoutOpen = false,
            isPaused = false,
            activeTimeoutBoostRounds = 3,
            lastTimeoutCallLabel = newGameplan.title,
            liveTilt = (state.liveTilt - 10).coerceAtLeast(0),
            keyHighlights = (listOf(highlight) + state.keyHighlights).take(12),
            eventHeadline = "ТАКТИЧЕСКАЯ ПАУЗА: план «${newGameplan.title}» активен на 3 раунда!"
        )
    }

    fun step(state: Arena3DMatchState, rawDtSeconds: Float): Arena3DMatchState {
        if (state.isMatchComplete || state.isPaused || state.isTacticalTimeoutOpen) return state
        val dt = (rawDtSeconds * state.speedMultiplier).coerceIn(0.01f, 0.25f)

        // Post-round brief pause before spawning next round
        if (state.roundResetDelay > 0f) {
            val left = state.roundResetDelay - dt
            return if (left <= 0f) {
                prepareNextRound(state)
            } else {
                state.copy(
                    roundResetDelay = left,
                    tracers = state.tracers.mapNotNull { t -> if (t.ttl - dt > 0f) t.copy(ttl = t.ttl - dt) else null }
                )
            }
        }

        val mutablePlayers = state.players.toMutableList()
        val tracers = state.tracers.mapNotNull { t -> if (t.ttl - dt > 0f) t.copy(ttl = t.ttl - dt) else null }.toMutableList()
        val smokes = state.smokes.mapNotNull { s -> if (s.ttl - dt > 0f) s.copy(ttl = s.ttl - dt) else null }.toMutableList()
        val feed = state.killFeed.toMutableList()
        val highlights = state.keyHighlights.toMutableList()
        var headline = state.eventHeadline
        var bombPlanted = state.bombPlanted
        var bombX = state.bombX
        var bombZ = state.bombZ
        var bombTimer = state.bombTimerSeconds
        val nextRoundTimer = (state.roundTimerSeconds - dt).coerceAtLeast(0f)

        // 1. Move alive players toward their tactical waypoints
        val moveSpeed = 3.9f + state.gameplan.aggressionMod * 1.4f
        for (i in mutablePlayers.indices) {
            val p = mutablePlayers[i]
            if (!p.isAlive) continue

            var tx = p.targetX
            var tz = p.targetZ
            val pIsCT = if (p.isAlly) state.isPlayerCT else !state.isPlayerCT
            if (bombPlanted) {
                if (pIsCT) {
                    tx = bombX + ((i % 3) - 1) * 1.6f
                    tz = bombZ + ((i % 2) * 1.5f - 0.7f)
                } else {
                    tx = bombX + ((i % 3) - 1) * 3.1f
                    tz = bombZ + 1.8f
                }
            }

            val dx = tx - p.x
            val dz = tz - p.z
            val dist = hypot(dx, dz)
            val cooldown = (p.fireCooldown - dt).coerceAtLeast(0f)
            if (dist > 0.35f) {
                val stepLen = (moveSpeed * dt).coerceAtMost(dist)
                val nx = (p.x + (dx / dist) * stepLen).coerceIn(-18.8f, 18.8f)
                val nz = (p.z + (dz / dist) * stepLen).coerceIn(-12.8f, 12.8f)
                val yaw = atan2(dx, dz)
                mutablePlayers[i] = p.copy(
                    x = nx,
                    z = nz,
                    targetX = tx,
                    targetZ = tz,
                    yawRad = yaw,
                    walkPhase = p.walkPhase + stepLen * 2.8f,
                    fireCooldown = cooldown
                )
            } else {
                if (!pIsCT && !bombPlanted && Random.nextFloat() < 0.08f) {
                    val pushA = p.x < 0f
                    val siteX = if (pushA) -12.2f else 12.2f
                    val siteZ = -5.5f
                    mutablePlayers[i] = p.copy(
                        targetX = siteX + Random.nextFloat() * 3f - 1.5f,
                        targetZ = siteZ + Random.nextFloat() * 2.5f - 1.25f,
                        fireCooldown = cooldown
                    )
                } else {
                    mutablePlayers[i] = p.copy(fireCooldown = cooldown)
                }
            }
        }

        // 2. Check bomb plant by alive T-side player inside Site A or Site B
        if (!bombPlanted) {
            val planter = mutablePlayers.firstOrNull { p ->
                val isT = if (p.isAlly) !state.isPlayerCT else state.isPlayerCT
                p.isAlive && isT && (hypot(p.x - (-12.5f), p.z - (-5.5f)) < 3.6f || hypot(p.x - 12.5f, p.z - (-5.5f)) < 3.6f)
            }
            if (planter != null && Random.nextFloat() < dt * 0.65f) {
                bombPlanted = true
                bombX = planter.x
                bombZ = planter.z
                bombTimer = 40f
                val siteName = if (bombX < 0f) "A" else "B"
                headline = "C4 УСТАНОВЛЕНА на плэнте $siteName (${planter.nickname})!"
                smokes.add(Smoke3D(bombX + 1.4f, bombZ + 1.2f, radius = 2.6f, ttl = 14f))
            }
        } else {
            bombTimer = (bombTimer - dt).coerceAtLeast(0f)
        }

        // 3. Tactical Engagements & Duels driven by Attributes + Economy + Chemistry + Prep + Timeout Boost
        val alliesAlive = mutablePlayers.indices.filter { mutablePlayers[it].isAlly && mutablePlayers[it].isAlive }
        val enemiesAlive = mutablePlayers.indices.filter { !mutablePlayers[it].isAlly && mutablePlayers[it].isAlive }

        val economyEdge = state.allyBuyTier.combatBonus - state.enemyBuyTier.combatBonus
        val timeoutEdge = if (state.activeTimeoutBoostRounds > 0) 0.055f else 0f

        for (aIdx in alliesAlive) {
            val a = mutablePlayers[aIdx]
            if (!a.isAlive || a.fireCooldown > 0f) continue
            val nearestEnemyIdx = enemiesAlive
                .filter { mutablePlayers[it].isAlive }
                .minByOrNull { eIdx -> hypot(a.x - mutablePlayers[eIdx].x, a.z - mutablePlayers[eIdx].z) }
                ?: continue
            val e = mutablePlayers[nearestEnemyIdx]
            val dist = hypot(a.x - e.x, a.z - e.z)
            val engageRange = if (a.weapon == ArenaWeaponType.AWP || e.weapon == ArenaWeaponType.AWP) 16.5f else 12.5f
            if (dist <= engageRange) {
                val allyAdvantage = (a.skillPower - e.skillPower) * 0.011f +
                    ((state.teamChemistry - 55) * 0.002f) +
                    ((state.demoPrepBonus + state.prepBonus) * 0.0035f) +
                    (state.mapFamiliarityBonus * 0.006f) +
                    (state.gameplan.utilityMod * 0.25f) +
                    economyEdge +
                    timeoutEdge -
                    (state.liveTilt * 0.0015f)
                val allyHitProb = (0.48f + allyAdvantage).coerceIn(0.20f, 0.80f)
                val allyWinsExchange = Random.nextFloat() < allyHitProb

                val shooterIdx = if (allyWinsExchange) aIdx else nearestEnemyIdx
                val targetIdx = if (allyWinsExchange) nearestEnemyIdx else aIdx
                val shooter = mutablePlayers[shooterIdx]
                val target = mutablePlayers[targetIdx]

                val isHs = Random.nextFloat() < (0.35f + shooter.skillPower / 280f)
                val baseDmg = when (shooter.weapon) {
                    ArenaWeaponType.AWP -> 110
                    ArenaWeaponType.RIFLE -> if (isHs) 105 else Random.nextInt(38, 68)
                    ArenaWeaponType.PISTOL -> if (isHs) 92 else Random.nextInt(26, 48)
                }
                val newHp = (target.hp - baseDmg).coerceAtLeast(0)
                val dealtDmg = (target.hp - newHp).coerceAtLeast(0)
                val killed = newHp <= 0

                tracers.add(Tracer3D(shooter.x, shooter.z, target.x, target.z, shooter.isAlly))
                val aimYaw = atan2(target.x - shooter.x, target.z - shooter.z)
                val newRoundKills = shooter.roundKills + if (killed) 1 else 0

                mutablePlayers[shooterIdx] = shooter.copy(
                    yawRad = aimYaw,
                    fireCooldown = if (shooter.weapon == ArenaWeaponType.AWP) 1.15f else 0.55f,
                    totalDamage = shooter.totalDamage + dealtDmg,
                    kills = shooter.kills + if (killed) 1 else 0,
                    roundKills = newRoundKills,
                    headshots = shooter.headshots + if (killed && isHs) 1 else 0,
                    roundKastEarned = shooter.roundKastEarned || killed
                )
                mutablePlayers[targetIdx] = target.copy(
                    hp = newHp,
                    isAlive = !killed,
                    deaths = target.deaths + if (killed) 1 else 0,
                    fireCooldown = 0.55f
                )

                if (killed) {
                    val weaponName = when (shooter.weapon) {
                        ArenaWeaponType.AWP -> "AWP"
                        ArenaWeaponType.RIFLE -> if ((shooter.isAlly && state.isPlayerCT) || (!shooter.isAlly && !state.isPlayerCT)) "M4A1-S" else "AK-47"
                        ArenaWeaponType.PISTOL -> if ((shooter.isAlly && state.isPlayerCT) || (!shooter.isAlly && !state.isPlayerCT)) "USP-S" else "Glock-18"
                    }
                    feed.add(0, KillFeedEntry(shooter.nickname, target.nickname, shooter.isAlly, isHs, weaponName))
                    headline = "${shooter.nickname} [$weaponName${if (isHs) " HS" else ""}] ${target.nickname}"

                    if (newRoundKills == 3 || newRoundKills == 4 || newRoundKills == 5) {
                        val badge = when (newRoundKills) {
                            3 -> "Тройное убийство (3K)"
                            4 -> "Квадро-килл (4K!)"
                            else -> "ACE (5K!!)"
                        }
                        highlights.add(
                            0,
                            KeyHighlightEntry(
                                roundNumber = state.roundNumber,
                                title = "$badge — ${shooter.nickname}",
                                detail = "Оружие: $weaponName • ${if (shooter.isAlly) state.playerTeamTag else state.opponentTeamTag}",
                                isAllyHighlight = shooter.isAlly
                            )
                        )
                    }

                    val assisterIdx = mutablePlayers.indices.firstOrNull {
                        it != shooterIdx && mutablePlayers[it].isAlly == shooter.isAlly && mutablePlayers[it].isAlive &&
                            hypot(mutablePlayers[it].x - target.x, mutablePlayers[it].z - target.z) < 14f
                    }
                    if (assisterIdx != null && Random.nextFloat() < 0.45f) {
                        val ast = mutablePlayers[assisterIdx]
                        mutablePlayers[assisterIdx] = ast.copy(assists = ast.assists + 1, roundKastEarned = true)
                    }
                }
            }
        }

        // 4. Check Round End Conditions
        val aliveAlliesAfter = mutablePlayers.count { it.isAlly && it.isAlive }
        val aliveEnemiesAfter = mutablePlayers.count { !it.isAlly && it.isAlive }

        val ctAliveCount = if (state.isPlayerCT) aliveAlliesAfter else aliveEnemiesAfter
        val tAliveCount = if (state.isPlayerCT) aliveEnemiesAfter else aliveAlliesAfter

        var roundWinnerCT: Boolean? = null
        var endReason = ""
        when {
            tAliveCount == 0 && !bombPlanted -> {
                roundWinnerCT = true
                endReason = "Атака ликвидирована"
            }
            ctAliveCount == 0 -> {
                roundWinnerCT = false
                endReason = "Защита выбита"
            }
            bombPlanted && bombTimer <= 0f -> {
                roundWinnerCT = false
                endReason = "Взрыв C4!"
            }
            bombPlanted && tAliveCount == 0 -> {
                roundWinnerCT = true
                endReason = "Обезвреживание C4!"
            }
            !bombPlanted && nextRoundTimer <= 0f -> {
                roundWinnerCT = true
                endReason = "Время истекло"
            }
        }

        if (roundWinnerCT != null) {
            val playerWonRound = (roundWinnerCT == state.isPlayerCT)
            val newPScore = state.playerScore + if (playerWonRound) 1 else 0
            val newOScore = state.opponentScore + if (playerWonRound) 0 else 1

            // Detect 1vX Clutch highlight
            val winnersAlive = if (playerWonRound) aliveAlliesAfter else aliveEnemiesAfter
            if (winnersAlive == 1) {
                val clutcher = mutablePlayers.firstOrNull { it.isAlly == playerWonRound && it.isAlive }
                if (clutcher != null && clutcher.roundKills >= 2) {
                    highlights.add(
                        0,
                        KeyHighlightEntry(
                            roundNumber = state.roundNumber,
                            title = "КЛАТЧ ${clutcher.nickname}!",
                            detail = "Вытащил раунд ${state.roundNumber} (${clutcher.roundKills} фрага • $endReason)",
                            isAllyHighlight = clutcher.isAlly
                        )
                    )
                }
            }

            // Finalize KAST & reset per-round kill counter
            for (i in mutablePlayers.indices) {
                val p = mutablePlayers[i]
                val earned = p.roundKastEarned || p.isAlive
                mutablePlayers[i] = p.copy(
                    kastRounds = p.kastRounds + if (earned) 1 else 0,
                    roundKastEarned = false,
                    roundKills = 0
                )
            }

            // Award round MVP to top impact player on winning side
            val roundMvpIdx = mutablePlayers.indices
                .filter { mutablePlayers[it].isAlly == playerWonRound }
                .maxByOrNull { mutablePlayers[it].kills * 100 + mutablePlayers[it].totalDamage }
            if (roundMvpIdx != null) {
                val m = mutablePlayers[roundMvpIdx]
                mutablePlayers[roundMvpIdx] = m.copy(mvps = m.mvps + 1)
            }

            // CS2 Round Economy Payouts (Loss Bonus 1400 -> 1900 -> 2400 -> 2900 -> 3400, Win 3250/3500)
            val nextAllyLossStreak = if (playerWonRound) 0 else (state.allyLossStreak + 1).coerceAtMost(4)
            val nextEnemyLossStreak = if (!playerWonRound) 0 else (state.enemyLossStreak + 1).coerceAtMost(4)
            val allyRoundIncome = if (playerWonRound) 3350 else (1400 + nextAllyLossStreak * 500)
            val enemyRoundIncome = if (!playerWonRound) 3350 else (1400 + nextEnemyLossStreak * 500)
            val plantBonusAlly = if (bombPlanted && !state.isPlayerCT && !playerWonRound) 800 else 0
            val plantBonusEnemy = if (bombPlanted && state.isPlayerCT && playerWonRound) 800 else 0

            val allyPostBank = (state.allyBank + allyRoundIncome + plantBonusAlly).coerceIn(800, 16000)
            val enemyPostBank = (state.enemyBank + enemyRoundIncome + plantBonusEnemy).coerceIn(800, 16000)

            val record = RoundOutcomeRecord(
                roundNumber = state.roundNumber,
                allyWon = playerWonRound,
                reasonLabel = endReason,
                allyScoreAfter = newPScore,
                enemyScoreAfter = newOScore,
                allyBuyTier = state.allyBuyTier
            )

            val matchOver = checkMatchOver(newPScore, newOScore)
            val tiltShift = if (playerWonRound) -2 else +3
            val endHeadline = if (matchOver) {
                if (newPScore > newOScore) "МАТЧ ЗАВЕРШЁН — ПОБЕДА ${newPScore}:${newOScore}!"
                else "МАТЧ ЗАВЕРШЁН — ПОРАЖЕНИЕ ${newPScore}:${newOScore}"
            } else {
                "Раунд ${state.roundNumber}: ${if (playerWonRound) state.playerTeamTag else state.opponentTeamTag} ($endReason)"
            }

            return state.copy(
                playerScore = newPScore,
                opponentScore = newOScore,
                allyBank = allyPostBank,
                enemyBank = enemyPostBank,
                allyLossStreak = nextAllyLossStreak,
                enemyLossStreak = nextEnemyLossStreak,
                activeTimeoutBoostRounds = (state.activeTimeoutBoostRounds - 1).coerceAtLeast(0),
                roundTimerSeconds = nextRoundTimer,
                bombPlanted = bombPlanted,
                bombX = bombX,
                bombZ = bombZ,
                bombTimerSeconds = bombTimer,
                roundResetDelay = if (matchOver) 0f else 1.7f,
                isMatchComplete = matchOver,
                players = mutablePlayers,
                tracers = tracers,
                smokes = smokes,
                killFeed = feed.take(5),
                roundHistory = state.roundHistory + record,
                keyHighlights = highlights.take(12),
                eventHeadline = endHeadline,
                liveTilt = (state.liveTilt + tiltShift).coerceIn(0, 100)
            )
        }

        return state.copy(
            roundTimerSeconds = nextRoundTimer,
            bombPlanted = bombPlanted,
            bombX = bombX,
            bombZ = bombZ,
            bombTimerSeconds = bombTimer,
            players = mutablePlayers,
            tracers = tracers,
            smokes = smokes,
            killFeed = feed.take(5),
            keyHighlights = highlights.take(12),
            eventHeadline = headline
        )
    }

    fun fastSimulateToEnd(initialState: Arena3DMatchState): Arena3DMatchState {
        var s = initialState.copy(isPaused = false, isTacticalTimeoutOpen = false, speedMultiplier = 4f)
        var guard = 0
        while (!s.isMatchComplete && guard < 18000) {
            guard++
            s = step(s, 0.22f)
        }
        return s.copy(speedMultiplier = 1f)
    }

    private fun determineBuyAndSpend(bank: Int, isPistol: Boolean, isOvertime: Boolean): Pair<RoundEconomyTier, Int> {
        if (isPistol) return RoundEconomyTier.PISTOL to 150
        if (isOvertime) return RoundEconomyTier.FULL_BUY to 5500
        return when {
            bank >= 4100 -> RoundEconomyTier.FULL_BUY to (bank - 3900).coerceAtLeast(250)
            bank >= 2700 -> RoundEconomyTier.FORCE to (bank - 2200).coerceAtLeast(200)
            else -> RoundEconomyTier.ECO to (bank - 450).coerceAtLeast(300)
        }
    }

    private fun prepareNextRound(state: Arena3DMatchState): Arena3DMatchState {
        val nextRound = state.roundNumber + 1
        val swapSides = nextRound == 13 || (state.isOvertime && (nextRound - 25) % 3 == 0)
        val enteringOT = state.playerScore == 12 && state.opponentScore == 12
        val isOT = state.isOvertime || enteringOT
        val nextCT = if (swapSides) !state.isPlayerCT else state.isPlayerCT
        val isPistol = !isOT && (nextRound == 1 || nextRound == 13)

        val baseAllyBank = when {
            isPistol -> 800
            enteringOT -> 10000
            else -> state.allyBank
        }
        val baseEnemyBank = when {
            isPistol -> 800
            enteringOT -> 10000
            else -> state.enemyBank
        }

        val (allyTier, allyRemaining) = determineBuyAndSpend(baseAllyBank, isPistol, isOT)
        val (enemyTier, enemyRemaining) = determineBuyAndSpend(baseEnemyBank, isPistol, isOT)

        val nextState = state.copy(
            roundNumber = nextRound,
            isPlayerCT = nextCT,
            isOvertime = isOT,
            allyBank = allyRemaining,
            enemyBank = enemyRemaining,
            allyLossStreak = if (isPistol) 0 else state.allyLossStreak,
            enemyLossStreak = if (isPistol) 0 else state.enemyLossStreak,
            allyBuyTier = allyTier,
            enemyBuyTier = enemyTier,
            roundTimerSeconds = 115f,
            bombPlanted = false,
            bombTimerSeconds = 40f,
            roundResetDelay = 0f,
            tracers = emptyList(),
            smokes = emptyList(),
            eventHeadline = if (swapSides) {
                "Смена сторон! Раунд $nextRound (${if (nextCT) "CT" else "T"} • ${allyTier.label})"
            } else {
                "Раунд $nextRound • ${state.playerTeamTag} ${allyTier.label} vs ${state.opponentTeamTag} ${enemyTier.label}"
            }
        )
        return setupRoundPositions(nextState)
    }

    private fun setupRoundPositions(state: Arena3DMatchState): Arena3DMatchState {
        val attackSiteA = Random.nextBoolean()

        val ctWaypoints = listOf(
            -12.6f to -5.4f,
            -9.5f to -3.2f,
            0.0f to -3.6f,
            9.5f to -3.2f,
            12.6f to -5.4f
        )
        val tWaypoints = if (attackSiteA) {
            listOf(
                -13.2f to 2.2f,
                -11.2f to 3.4f,
                -4.5f to 2.5f,
                -1.0f to 2.2f,
                11.8f to 3.8f
            )
        } else {
            listOf(
                13.2f to 2.2f,
                11.2f to 3.4f,
                4.5f to 2.5f,
                1.0f to 2.2f,
                -11.8f to 3.8f
            )
        }

        var allyIdx = 0
        var enemyIdx = 0
        val positioned = state.players.map { p ->
            val isCT = if (p.isAlly) state.isPlayerCT else !state.isPlayerCT
            val slot = if (p.isAlly) allyIdx++ else enemyIdx++
            val spawnX = -4.5f + slot * 2.25f
            val spawnZ = if (isCT) -11.8f else 11.8f
            val wp = if (isCT) ctWaypoints[slot % ctWaypoints.size] else tWaypoints[slot % tWaypoints.size]
            val buyTier = if (p.isAlly) state.allyBuyTier else state.enemyBuyTier
            val weapon = when (buyTier) {
                RoundEconomyTier.PISTOL, RoundEconomyTier.ECO -> ArenaWeaponType.PISTOL
                RoundEconomyTier.FORCE -> ArenaWeaponType.RIFLE
                RoundEconomyTier.FULL_BUY -> if (p.role == PlayerRole.AWPER) ArenaWeaponType.AWP else ArenaWeaponType.RIFLE
            }
            p.copy(
                x = spawnX,
                z = spawnZ,
                targetX = wp.first + Random.nextFloat() * 1.4f - 0.7f,
                targetZ = wp.second + Random.nextFloat() * 1.4f - 0.7f,
                yawRad = if (isCT) 0f else Math.PI.toFloat(),
                hp = 100,
                isAlive = true,
                weapon = weapon,
                roundKills = 0,
                roundKastEarned = false,
                fireCooldown = 0.2f
            )
        }

        val initialSmokes = listOf(
            Smoke3D(0f, -1.8f, radius = 2.3f, ttl = 11f),
            Smoke3D(if (attackSiteA) -9.5f else 9.5f, -3.5f, radius = 2.2f, ttl = 10f)
        )
        return state.copy(players = positioned, smokes = initialSmokes)
    }

    private fun checkMatchOver(pScore: Int, oScore: Int): Boolean {
        if (pScore < 13 && oScore < 13) return false
        if (pScore == 12 && oScore == 12) return false
        if (pScore >= 13 && oScore < 12) return true
        if (oScore >= 13 && pScore < 12) return true
        return (pScore >= 16 || oScore >= 16) && abs(pScore - oScore) >= 2
    }
}
