package com.example.engine3d

import com.example.data.local.CareerEntity
import com.example.data.local.LeagueTeamEntity
import com.example.data.local.TeammateEntity
import com.example.data.model.GameCatalog
import com.example.data.model.MatchFormat
import com.example.data.model.PlayerRole
import com.example.data.model.TacticalGameplan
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

enum class ArenaWeaponType { PISTOL, RIFLE, AWP }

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

    // Controls
    val isPaused: Boolean = false,
    val speedMultiplier: Float = 1f,
    val cameraFocus: CameraFocusMode = CameraFocusMode.OVERVIEW,

    // Live 3D World Entities
    val players: List<Player3DState>,
    val tracers: List<Tracer3D> = emptyList(),
    val smokes: List<Smoke3D> = emptyList(),
    val killFeed: List<KillFeedEntry> = emptyList(),
    val eventHeadline: String = "Раунд 1 • Разминка завершена, команды выходят со спавнов",
    val liveTilt: Int = 12
) {
    val roundsCompleted: Int get() = playerScore + opponentScore
    val userPlayer: Player3DState get() = players.firstOrNull { it.isUser } ?: players.first()
    val mvpPlayer: Player3DState get() = players.maxByOrNull { it.rating21(roundsCompleted) + if (it.isAlly == (playerScore >= opponentScore)) 0.12f else 0f } ?: userPlayer
}

/**
 * Original 3D Tactical CS2 Arena ("Bastion 3D Arena") geometry & real-time 5v5 simulation engine.
 * World coordinates: X in [-20, +20], Z in [-14, +14], Y = height (0 = floor).
 * CT Spawn at Z = -11.5, T Spawn at Z = +11.5, Site A at (-12, -5.5), Site B at (+12, -5.5), Mid at (0, 0).
 */
object Arena3DMatchEngine {

    val arenaBoxes: List<ArenaBox3D> = listOf(
        // Perimeter outer walls
        ArenaBox3D("wall_north", 0f, 1.4f, -14.2f, 40.8f, 2.8f, 0.7f, 0.16f, 0.21f, 0.30f),
        ArenaBox3D("wall_south", 0f, 1.4f, 14.2f, 40.8f, 2.8f, 0.7f, 0.16f, 0.21f, 0.30f),
        ArenaBox3D("wall_west", -20.2f, 1.4f, 0f, 0.7f, 2.8f, 28.8f, 0.16f, 0.21f, 0.30f),
        ArenaBox3D("wall_east", 20.2f, 1.4f, 0f, 0.7f, 2.8f, 28.8f, 0.16f, 0.21f, 0.30f),

        // Bombsite A raised platform & tactical cover (West)
        ArenaBox3D("site_a_deck", -12.5f, 0.12f, -5.5f, 7.6f, 0.24f, 6.2f, 0.32f, 0.26f, 0.14f, isSiteMarker = true),
        ArenaBox3D("site_a_crate1", -13.8f, 1.0f, -6.2f, 1.8f, 2.0f, 1.8f, 0.54f, 0.41f, 0.22f),
        ArenaBox3D("site_a_crate2", -10.8f, 0.85f, -4.4f, 1.6f, 1.7f, 1.6f, 0.45f, 0.36f, 0.21f),
        ArenaBox3D("site_a_wall_div", -7.4f, 1.3f, -5.2f, 1.1f, 2.6f, 6.4f, 0.23f, 0.29f, 0.39f),

        // Bombsite B raised platform & bunker cover (East)
        ArenaBox3D("site_b_deck", 12.5f, 0.12f, -5.5f, 7.6f, 0.24f, 6.2f, 0.14f, 0.27f, 0.35f, isSiteMarker = true),
        ArenaBox3D("site_b_pillar", 12.2f, 1.25f, -5.5f, 2.0f, 2.5f, 2.0f, 0.25f, 0.33f, 0.44f),
        ArenaBox3D("site_b_crate", 14.8f, 0.85f, -3.5f, 1.8f, 1.7f, 1.4f, 0.48f, 0.38f, 0.22f),
        ArenaBox3D("site_b_wall_div", 7.4f, 1.3f, -5.2f, 1.1f, 2.6f, 6.4f, 0.23f, 0.29f, 0.39f),

        // Mid tactical structures & lane dividers
        ArenaBox3D("mid_center_box", 0f, 0.95f, 0.4f, 2.8f, 1.9f, 2.2f, 0.36f, 0.40f, 0.48f),
        ArenaBox3D("mid_west_bunker", -9.5f, 1.2f, 4.2f, 5.2f, 2.4f, 2.2f, 0.22f, 0.27f, 0.37f),
        ArenaBox3D("mid_east_bunker", 9.5f, 1.2f, 4.2f, 5.2f, 2.4f, 2.2f, 0.22f, 0.27f, 0.37f),
        ArenaBox3D("ct_spawn_cover", 0f, 0.9f, -9.8f, 4.6f, 1.8f, 1.0f, 0.20f, 0.30f, 0.42f),
        ArenaBox3D("t_spawn_cover", 0f, 0.9f, 9.6f, 4.6f, 1.8f, 1.0f, 0.38f, 0.28f, 0.18f)
    )

    fun createMatch(
        career: CareerEntity,
        teammates: List<TeammateEntity>,
        opponentTeam: LeagueTeamEntity,
        opponentRecord: ProTeamRecord?,
        myTeamRecord: ProTeamRecord?,
        format: MatchFormat = MatchFormat.BO1,
        gameplan: TacticalGameplan = TacticalGameplan.DEFAULT_CONTROL
    ): Arena3DMatchState {
        val mapSpec = GameCatalog.mapById(career.nextMapId)
        val userRole = PlayerRole.entries.find { it.name == career.roleName } ?: PlayerRole.RIFLER
        val userEffPower = GearBonusCalculator.effectiveCombatPower(career, mapSpec.id)
        val startCT = Random.nextBoolean()

        val allyRoster = mutableListOf(
            Player3DState(
                id = "ally_0",
                nickname = career.nickname,
                role = userRole,
                isAlly = true,
                isUser = true,
                skillPower = userEffPower,
                x = 0f,
                z = 0f,
                targetX = 0f,
                targetZ = 0f,
                weapon = if (userRole == PlayerRole.AWPER) ArenaWeaponType.AWP else ArenaWeaponType.RIFLE
            )
        )

        val realMates = teammates.filter { !it.isCoach }.take(4)
        for (i in 0 until 4) {
            val tm = realMates.getOrNull(i)
            val r = PlayerRole.entries.find { it.name == tm?.roleName } ?: PlayerRole.entries[(i + 1) % PlayerRole.entries.size]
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
                    weapon = if (r == PlayerRole.AWPER) ArenaWeaponType.AWP else ArenaWeaponType.RIFLE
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
                weapon = if (r == PlayerRole.AWPER) ArenaWeaponType.AWP else ArenaWeaponType.RIFLE
            )
        }

        val initial = Arena3DMatchState(
            mapId = mapSpec.id,
            mapName = mapSpec.name,
            format = format,
            gameplan = gameplan,
            tournamentName = career.currentTournamentName,
            tournamentStage = career.currentTournamentStage,
            playerNickname = career.nickname,
            playerTeamId = career.teamId,
            playerTeamName = career.teamName,
            playerTeamTag = career.teamTag,
            playerPrimaryHex = myTeamRecord?.primaryColorHex ?: "#14B8A6",
            opponentTeamId = opponentTeam.teamId,
            opponentTeamName = opponentTeam.name,
            opponentTeamTag = opponentTeam.tag,
            opponentPrimaryHex = opponentRecord?.primaryColorHex ?: "#EF4444",
            teamChemistry = career.teamChemistry,
            playerBaseTilt = career.tilt,
            demoPrepBonus = career.demoPrepBonus,
            isPlayerCT = startCT,
            players = allyRoster + enemyRoster,
            liveTilt = career.tilt
        )
        return setupRoundPositions(initial)
    }

    fun step(state: Arena3DMatchState, rawDtSeconds: Float): Arena3DMatchState {
        if (state.isMatchComplete || state.isPaused) return state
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

            // If bomb is planted, redirect CT players toward bomb for retake!
            var tx = p.targetX
            var tz = p.targetZ
            val pIsCT = if (p.isAlly) state.isPlayerCT else !state.isPlayerCT
            if (bombPlanted) {
                if (pIsCT) {
                    tx = bombX + ((i % 3) - 1) * 1.6f
                    tz = bombZ + ((i % 2) * 1.5f - 0.7f)
                } else {
                    // T holds post-plant perimeter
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
                // Reached waypoint: attackers push onto bombsite if not yet planted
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
                headline = "БОМБА УСТАНОВЛЕНА на плэнте $siteName (${planter.nickname})!"
                smokes.add(Smoke3D(bombX + 1.4f, bombZ + 1.2f, radius = 2.6f, ttl = 14f))
            }
        } else {
            bombTimer = (bombTimer - dt).coerceAtLeast(0f)
        }

        // 3. Tactical Engagements & Duels driven by Player Attributes + Role + Chemistry + Gameplan
        val alliesAlive = mutablePlayers.indices.filter { mutablePlayers[it].isAlly && mutablePlayers[it].isAlive }
        val enemiesAlive = mutablePlayers.indices.filter { !mutablePlayers[it].isAlly && mutablePlayers[it].isAlive }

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
                // Both shoot; hit quality depends on skillPower, chemistry, gameplan, tilt
                val allyAdvantage = (a.skillPower - e.skillPower) * 0.011f +
                    ((state.teamChemistry - 55) * 0.002f) +
                    (state.demoPrepBonus * 0.004f) +
                    (state.gameplan.utilityMod * 0.25f) -
                    (state.liveTilt * 0.0015f)
                val allyHitProb = (0.48f + allyAdvantage).coerceIn(0.22f, 0.78f)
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

                mutablePlayers[shooterIdx] = shooter.copy(
                    yawRad = aimYaw,
                    fireCooldown = if (shooter.weapon == ArenaWeaponType.AWP) 1.15f else 0.55f,
                    totalDamage = shooter.totalDamage + dealtDmg,
                    kills = shooter.kills + if (killed) 1 else 0,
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
                        ArenaWeaponType.PISTOL -> "USP-S"
                    }
                    feed.add(0, KillFeedEntry(shooter.nickname, target.nickname, shooter.isAlly, isHs, weaponName))
                    headline = "${shooter.nickname} [$weaponName${if (isHs) " HS" else ""}] ${target.nickname}"

                    // Credit assist to closest alive teammate of shooter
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
                endReason = "Атака полностью ликвидирована"
            }
            ctAliveCount == 0 -> {
                roundWinnerCT = false
                endReason = "Защита полностью выбита"
            }
            bombPlanted && bombTimer <= 0f -> {
                roundWinnerCT = false
                endReason = "Бомба взорвалась!"
            }
            bombPlanted && tAliveCount == 0 -> {
                roundWinnerCT = true
                endReason = "Бомба обезврежена (Defuse)!"
            }
            !bombPlanted && nextRoundTimer <= 0f -> {
                roundWinnerCT = true
                endReason = "Время раунда истекло"
            }
        }

        if (roundWinnerCT != null) {
            val playerWonRound = (roundWinnerCT == state.isPlayerCT)
            val newPScore = state.playerScore + if (playerWonRound) 1 else 0
            val newOScore = state.opponentScore + if (playerWonRound) 0 else 1

            // Finalize KAST for survivors
            for (i in mutablePlayers.indices) {
                val p = mutablePlayers[i]
                val earned = p.roundKastEarned || p.isAlive
                mutablePlayers[i] = p.copy(
                    kastRounds = p.kastRounds + if (earned) 1 else 0,
                    roundKastEarned = false
                )
            }

            // Award round MVP to top killer on winning side
            val roundMvpIdx = mutablePlayers.indices
                .filter { mutablePlayers[it].isAlly == playerWonRound }
                .maxByOrNull { mutablePlayers[it].kills * 100 + mutablePlayers[it].totalDamage }
            if (roundMvpIdx != null) {
                val m = mutablePlayers[roundMvpIdx]
                mutablePlayers[roundMvpIdx] = m.copy(mvps = m.mvps + 1)
            }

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
                roundTimerSeconds = nextRoundTimer,
                bombPlanted = bombPlanted,
                bombX = bombX,
                bombZ = bombZ,
                bombTimerSeconds = bombTimer,
                roundResetDelay = if (matchOver) 0f else 1.8f,
                isMatchComplete = matchOver,
                players = mutablePlayers,
                tracers = tracers,
                smokes = smokes,
                killFeed = feed.take(5),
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
            eventHeadline = headline
        )
    }

    fun fastSimulateToEnd(initialState: Arena3DMatchState): Arena3DMatchState {
        var s = initialState.copy(isPaused = false, speedMultiplier = 4f)
        var guard = 0
        while (!s.isMatchComplete && guard < 18000) {
            guard++
            s = step(s, 0.22f)
        }
        return s.copy(speedMultiplier = 1f)
    }

    private fun prepareNextRound(state: Arena3DMatchState): Arena3DMatchState {
        val nextRound = state.roundNumber + 1
        val swapSides = nextRound == 13 || (state.isOvertime && (nextRound - 25) % 3 == 0)
        val enteringOT = state.playerScore == 12 && state.opponentScore == 12
        val nextCT = if (swapSides) !state.isPlayerCT else state.isPlayerCT

        val nextState = state.copy(
            roundNumber = nextRound,
            isPlayerCT = nextCT,
            isOvertime = state.isOvertime || enteringOT,
            roundTimerSeconds = 115f,
            bombPlanted = false,
            bombTimerSeconds = 40f,
            roundResetDelay = 0f,
            tracers = emptyList(),
            smokes = emptyList(),
            eventHeadline = if (swapSides) "Смена сторон! Раунд $nextRound (${if (nextCT) "CT" else "T"})" else "Раунд $nextRound • Выход на позиции"
        )
        return setupRoundPositions(nextState)
    }

    private fun setupRoundPositions(state: Arena3DMatchState): Arena3DMatchState {
        val isPistol = !state.isOvertime && (state.roundNumber == 1 || state.roundNumber == 13)
        val attackSiteA = Random.nextBoolean()

        // Waypoints for CT defenders and T attackers
        val ctWaypoints = listOf(
            -12.6f to -5.4f, // A Anchor
            -9.5f to -3.2f,  // A Short
            0.0f to -3.6f,   // Mid Awper/Rotator
            9.5f to -3.2f,   // B Short
            12.6f to -5.4f   // B Anchor
        )
        val tWaypoints = if (attackSiteA) {
            listOf(
                -13.2f to 2.2f,
                -11.2f to 3.4f,
                -4.5f to 2.5f,
                -1.0f to 2.2f,
                11.8f to 3.8f // Lurk B
            )
        } else {
            listOf(
                13.2f to 2.2f,
                11.2f to 3.4f,
                4.5f to 2.5f,
                1.0f to 2.2f,
                -11.8f to 3.8f // Lurk A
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
            val weapon = when {
                isPistol -> ArenaWeaponType.PISTOL
                p.role == PlayerRole.AWPER -> ArenaWeaponType.AWP
                else -> ArenaWeaponType.RIFLE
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
