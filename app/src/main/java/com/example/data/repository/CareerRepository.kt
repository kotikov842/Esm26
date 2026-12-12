package com.example.data.repository

import android.content.Context
import com.example.data.local.CareerBackupEntity
import com.example.data.local.CareerDao
import com.example.data.local.CareerEntity
import com.example.data.local.LeagueTeamEntity
import com.example.data.local.MatchHistoryEntity
import com.example.data.local.SocialPostEntity
import com.example.data.local.TeammateEntity
import com.example.data.local.TournamentMatchEntity
import com.example.data.local.TrainingLogEntity
import com.example.data.local.TransferOfferEntity
import com.example.data.model.CareerDifficulty
import com.example.data.model.CompetitiveTier
import com.example.data.model.GameCatalog
import com.example.data.model.PersonalityTrait
import com.example.data.model.PlayStyle
import com.example.data.model.PlayerRole
import com.example.data.model.TeamStatus
import com.example.data.roster.ProTeamRecord
import com.example.data.roster.RosterDatabaseLoader
import com.example.data.roster.RosterDatabaseSnapshot
import kotlinx.coroutines.flow.Flow
import org.json.JSONObject
import kotlin.random.Random

class CareerRepository(
    private val context: Context,
    private val dao: CareerDao
) {

    fun loadRosterDatabase(): RosterDatabaseSnapshot = RosterDatabaseLoader.loadSync(context)

    suspend fun refreshRosterDatabase(customUrl: String? = null): Pair<RosterDatabaseSnapshot, String> =
        RosterDatabaseLoader.refreshFromRemoteOrLocal(context, customUrl)

    fun observeAllCareers(): Flow<List<CareerEntity>> = dao.observeAllCareers()
    fun observeCareer(careerId: Long): Flow<CareerEntity?> = dao.observeCareer(careerId)
    fun observeTeammates(careerId: Long): Flow<List<TeammateEntity>> = dao.observeTeammates(careerId)
    fun observeOffers(careerId: Long): Flow<List<TransferOfferEntity>> = dao.observeOffers(careerId)
    fun observeMatchHistory(careerId: Long): Flow<List<MatchHistoryEntity>> = dao.observeMatchHistory(careerId)
    fun observeSocialPosts(careerId: Long): Flow<List<SocialPostEntity>> = dao.observeSocialPosts(careerId)
    fun observeLeagueTeams(careerId: Long): Flow<List<LeagueTeamEntity>> = dao.observeLeagueTeams(careerId)
    fun observeTrainingLogs(careerId: Long): Flow<List<TrainingLogEntity>> = dao.observeTrainingLogs(careerId)
    fun observeTournamentBracket(careerId: Long): Flow<List<TournamentMatchEntity>> = dao.observeTournamentBracket(careerId)
    fun observeBackups(careerId: Long): Flow<List<CareerBackupEntity>> = dao.observeBackups(careerId)

    suspend fun getCareer(careerId: Long): CareerEntity? = dao.getCareerById(careerId)
    suspend fun getTeammates(careerId: Long): List<TeammateEntity> = dao.getTeammates(careerId)
    suspend fun getOffers(careerId: Long): List<TransferOfferEntity> = dao.getOffers(careerId)
    suspend fun getLeagueTeams(careerId: Long): List<LeagueTeamEntity> = dao.getLeagueTeams(careerId)
    suspend fun getTournamentBracket(careerId: Long): List<TournamentMatchEntity> = dao.getTournamentBracket(careerId)

    suspend fun updateCareer(career: CareerEntity) {
        dao.updateCareer(career.copy(lastUpdatedMs = System.currentTimeMillis()))
    }

    suspend fun updateTeammate(teammate: TeammateEntity) = dao.updateTeammate(teammate)
    suspend fun insertOffer(offer: TransferOfferEntity) = dao.insertOffer(offer)
    suspend fun updateOffer(offer: TransferOfferEntity) = dao.updateOffer(offer)
    suspend fun deleteOffer(offerId: Long) = dao.deleteOffer(offerId)
    suspend fun insertMatch(match: MatchHistoryEntity) = dao.insertMatchHistory(match)
    suspend fun insertSocialPost(post: SocialPostEntity) = dao.insertSocialPost(post)
    suspend fun updateLeagueTeams(teams: List<LeagueTeamEntity>) = dao.updateLeagueTeams(teams)
    suspend fun insertTrainingLog(log: TrainingLogEntity) = dao.insertTrainingLog(log)

    suspend fun replaceTournamentBracket(careerId: Long, matches: List<TournamentMatchEntity>) {
        dao.deleteTournamentBracketForCareer(careerId)
        dao.insertTournamentMatches(matches)
    }

    suspend fun replaceRosterFromProTeam(careerId: Long, team: ProTeamRecord, playerRole: PlayerRole) {
        dao.deleteTeammatesForCareer(careerId)
        dao.insertTeammates(buildTeammatesFromProTeam(careerId, team, playerRole))
    }

    suspend fun createNewCareer(
        nickname: String,
        fullName: String,
        country: String,
        age: Int,
        avatarIndex: Int,
        role: PlayerRole,
        playStyle: PlayStyle,
        startLevel: Int,
        difficulty: CareerDifficulty
    ): Long {
        val dbSnapshot = loadRosterDatabase()
        val starterTeam = dbSnapshot.teams.firstOrNull { it.tier == CompetitiveTier.TIER_3 }
            ?: dbSnapshot.teams.last()
        val firstOpponent = dbSnapshot.teams.firstOrNull {
            it.tier == CompetitiveTier.TIER_3 && it.teamId != starterTeam.teamId
        } ?: dbSnapshot.teams.first { it.teamId != starterTeam.teamId }

        val base = (48 + startLevel * 3 + difficulty.startSkillOffset).coerceIn(40, 68)
        fun stat(delta: Int): Int = (base + delta + Random.nextInt(-2, 3)).coerceIn(35, 76)

        val styleBoost = when (playStyle) {
            PlayStyle.AGGRESSIVE -> listOf(7, 8, 5, 6, 6, -2, -1, 1, -2, 0, 1)
            PlayStyle.TACTICAL -> listOf(1, 0, 5, 2, 2, 8, 7, 3, 8, 7, 4)
            PlayStyle.CLUTCH_SPECIALIST -> listOf(4, 3, 4, 3, 2, 5, 6, 9, 2, 3, 7)
            PlayStyle.BALANCED -> listOf(4, 4, 4, 4, 4, 4, 4, 4, 4, 4, 4)
        }
        val roleBoost = when (role) {
            PlayerRole.AWPER -> listOf(4, 6, 2, -2, 0, 2, 4, 3, 0, 0, 2)
            PlayerRole.RIFLER -> listOf(4, 2, 5, 6, 2, 2, 2, 1, 1, 1, 3)
            PlayerRole.ENTRY -> listOf(5, 5, 3, 4, 6, 0, 0, 0, 0, 1, 0)
            PlayerRole.SUPPORT -> listOf(0, 1, 2, 2, 2, 5, 4, 2, 7, 6, 4)
            PlayerRole.LURKER -> listOf(2, 2, 3, 2, 3, 6, 6, 7, 2, 1, 3)
            PlayerRole.IGL -> listOf(-1, 0, 1, 1, 1, 8, 5, 3, 5, 9, 4)
        }

        val mapMastery = GameCatalog.maps.joinToString(",") { map ->
            "${map.id}:${Random.nextInt(45, 64)}"
        }
        val starterGear = "mouse_1,mon_1,pc_1,head_1,kb_1,life_1"
        val tourneyName = GameCatalog.tournamentCircuitName(starterTeam.tier, 1, 0)

        val career = CareerEntity(
            nickname = nickname.trim(),
            fullName = fullName.trim().ifEmpty { nickname.trim() },
            country = country,
            avatarIndex = avatarIndex,
            age = age.coerceIn(16, 28),
            region = starterTeam.region,
            roleName = role.name,
            archetypeName = playStyle.name,
            difficultyName = difficulty.name,
            potential = (84 + Random.nextInt(0, 15)).coerceIn(82, 99),
            money = difficulty.startMoney,
            weeklySalary = starterTeam.baseSalary,
            winBonus = 200,
            contractWeeksLeft = 12,
            teamId = starterTeam.teamId,
            teamName = starterTeam.name,
            teamTag = starterTeam.tag,
            teamTierLevel = starterTeam.tier.level,
            teamStatusName = TeamStatus.STARTER.name,
            aim = stat(styleBoost[0] + roleBoost[0]),
            reflex = stat(styleBoost[1] + roleBoost[1]),
            crosshairPlacement = stat(styleBoost[2] + roleBoost[2]),
            sprayControl = stat(styleBoost[3] + roleBoost[3]),
            movement = stat(styleBoost[4] + roleBoost[4]),
            gameSense = stat(styleBoost[5] + roleBoost[5]),
            positioning = stat(styleBoost[6] + roleBoost[6]),
            clutch = stat(styleBoost[7] + roleBoost[7]),
            utility = stat(styleBoost[8] + roleBoost[8]),
            communication = stat(styleBoost[9] + roleBoost[9]),
            consistency = stat(styleBoost[10] + roleBoost[10]),
            mapMasteryCsv = mapMastery,
            ownedEquipmentCsv = starterGear,
            currentTournamentName = tourneyName,
            currentTournamentStage = "Четвертьфинал",
            currentOpponentTeamId = firstOpponent.teamId,
            nextMapId = GameCatalog.maps.first().id
        )

        val careerId = dao.insertCareer(career)
        dao.insertTeammates(buildTeammatesFromProTeam(careerId, starterTeam, role))

        val leagueTeams = dbSnapshot.teams.mapIndexed { idx, team ->
            val basePoints = when (team.tier) {
                CompetitiveTier.MAJOR -> 860 - (idx * 25)
                CompetitiveTier.TIER_1 -> 620 - ((idx % 6) * 28)
                CompetitiveTier.TIER_2 -> 310 - ((idx % 4) * 25)
                CompetitiveTier.TIER_3 -> 110 - ((idx % 4) * 15)
            }.coerceAtLeast(30)
            LeagueTeamEntity(
                careerId = careerId,
                teamId = team.teamId,
                name = team.name,
                tag = team.tag,
                tierLevel = team.tier.level,
                power = team.basePower,
                points = basePoints,
                wins = Random.nextInt(3, 14),
                losses = Random.nextInt(1, 9)
            )
        }
        dao.insertLeagueTeams(leagueTeams)

        // Generate real 8-team tournament bracket
        val bracket = generateTournamentBracket(
            careerId = careerId,
            tournamentName = tourneyName,
            myTeamTag = starterTeam.tag,
            myTeamName = starterTeam.name,
            firstOpponentTag = firstOpponent.tag,
            firstOpponentName = firstOpponent.name,
            allTeams = leagueTeams
        )
        dao.insertTournamentMatches(bracket)

        dao.insertSocialPost(
            SocialPostEntity(
                careerId = careerId,
                authorName = "HLTV.org News",
                authorHandle = "@hltvorg",
                badge = "ДЕБЮТ",
                content = "${starterTeam.name} официально заявили ${nickname.trim()} (${country}, ${age} лет) на роль ${role.displayName}. Старт в ${tourneyName} уже на этой неделе!",
                likes = Random.nextInt(150, 520),
                weekLabel = career.formattedDate
            )
        )
        dao.insertSocialPost(
            SocialPostEntity(
                careerId = careerId,
                authorName = "Тренер ${starterTeam.coachName}",
                authorHandle = "@coach_${starterTeam.tag.lowercase()}",
                badge = "КЛУБ",
                content = "Добро пожаловать в ${starterTeam.name}, ${nickname.trim()}! Выбери план тренировок и готовься к четвертьфиналу против ${firstOpponent.name}.",
                likes = Random.nextInt(45, 160),
                weekLabel = career.formattedDate
            )
        )

        // Create initial automatic backup snapshot
        createBackupSnapshot(career.copy(id = careerId), "Авто-бэкап (Старт карьеры)")

        return careerId
    }

    suspend fun createBackupSnapshot(career: CareerEntity, label: String): CareerBackupEntity {
        val json = JSONObject().apply {
            put("nickname", career.nickname)
            put("season", career.season)
            put("week", career.week)
            put("inGameDay", career.inGameDay)
            put("inGameMonth", career.inGameMonth)
            put("inGameYear", career.inGameYear)
            put("money", career.money)
            put("weeklySalary", career.weeklySalary)
            put("contractWeeksLeft", career.contractWeeksLeft)
            put("teamId", career.teamId)
            put("teamName", career.teamName)
            put("teamTag", career.teamTag)
            put("teamTierLevel", career.teamTierLevel)
            put("teamStatusName", career.teamStatusName)
            put("aim", career.aim)
            put("reflex", career.reflex)
            put("crosshairPlacement", career.crosshairPlacement)
            put("sprayControl", career.sprayControl)
            put("movement", career.movement)
            put("gameSense", career.gameSense)
            put("positioning", career.positioning)
            put("clutch", career.clutch)
            put("utility", career.utility)
            put("communication", career.communication)
            put("consistency", career.consistency)
            put("energy", career.energy)
            put("tilt", career.tilt)
            put("morale", career.morale)
            put("form", career.form)
            put("fanbase", career.fanbase)
            put("reputation", career.reputation)
            put("trophiesCount", career.trophiesCount)
            put("majorTrophies", career.majorTrophies)
            put("ownedEquipmentCsv", career.ownedEquipmentCsv)
            put("mapMasteryCsv", career.mapMasteryCsv)
        }.toString()

        val backup = CareerBackupEntity(
            careerId = career.id,
            label = label,
            nickname = career.nickname,
            teamName = career.teamName,
            dateLabel = career.formattedDate,
            payloadJson = json
        )
        dao.insertBackup(backup)
        return backup
    }

    suspend fun restoreFromBackup(career: CareerEntity, backup: CareerBackupEntity): Result<CareerEntity> {
        return runCatching {
            val obj = JSONObject(backup.payloadJson)
            val restored = career.copy(
                season = obj.optInt("season", career.season),
                week = obj.optInt("week", career.week),
                inGameDay = obj.optInt("inGameDay", career.inGameDay),
                inGameMonth = obj.optInt("inGameMonth", career.inGameMonth),
                inGameYear = obj.optInt("inGameYear", career.inGameYear),
                money = obj.optInt("money", career.money),
                weeklySalary = obj.optInt("weeklySalary", career.weeklySalary),
                contractWeeksLeft = obj.optInt("contractWeeksLeft", career.contractWeeksLeft),
                teamId = obj.optString("teamId", career.teamId),
                teamName = obj.optString("teamName", career.teamName),
                teamTag = obj.optString("teamTag", career.teamTag),
                teamTierLevel = obj.optInt("teamTierLevel", career.teamTierLevel),
                teamStatusName = obj.optString("teamStatusName", career.teamStatusName),
                aim = obj.optInt("aim", career.aim),
                reflex = obj.optInt("reflex", career.reflex),
                crosshairPlacement = obj.optInt("crosshairPlacement", career.crosshairPlacement),
                sprayControl = obj.optInt("sprayControl", career.sprayControl),
                movement = obj.optInt("movement", career.movement),
                gameSense = obj.optInt("gameSense", career.gameSense),
                positioning = obj.optInt("positioning", career.positioning),
                clutch = obj.optInt("clutch", career.clutch),
                utility = obj.optInt("utility", career.utility),
                communication = obj.optInt("communication", career.communication),
                consistency = obj.optInt("consistency", career.consistency),
                energy = obj.optInt("energy", career.energy),
                tilt = obj.optInt("tilt", career.tilt),
                morale = obj.optInt("morale", career.morale),
                form = obj.optInt("form", career.form),
                fanbase = obj.optInt("fanbase", career.fanbase),
                reputation = obj.optInt("reputation", career.reputation),
                trophiesCount = obj.optInt("trophiesCount", career.trophiesCount),
                majorTrophies = obj.optInt("majorTrophies", career.majorTrophies),
                ownedEquipmentCsv = obj.optString("ownedEquipmentCsv", career.ownedEquipmentCsv),
                mapMasteryCsv = obj.optString("mapMasteryCsv", career.mapMasteryCsv)
            )
            updateCareer(restored)
            restored
        }
    }

    suspend fun deleteBackup(backupId: Long) = dao.deleteBackup(backupId)

    suspend fun deleteCareer(careerId: Long) {
        dao.deleteTeammatesForCareer(careerId)
        dao.deleteOffersForCareer(careerId)
        dao.deleteMatchHistoryForCareer(careerId)
        dao.deleteSocialPostsForCareer(careerId)
        dao.deleteLeagueTeamsForCareer(careerId)
        dao.deleteTrainingLogsForCareer(careerId)
        dao.deleteTournamentBracketForCareer(careerId)
        dao.deleteBackupsForCareer(careerId)
        dao.deleteCareerById(careerId)
    }

    fun generateTournamentBracket(
        careerId: Long,
        tournamentName: String,
        myTeamTag: String,
        myTeamName: String,
        firstOpponentTag: String,
        firstOpponentName: String,
        allTeams: List<LeagueTeamEntity>
    ): List<TournamentMatchEntity> {
        val others = allTeams.filter { it.tag != myTeamTag && it.tag != firstOpponentTag }.shuffled()
        fun pairAt(i: Int): Pair<String, String> =
            others.getOrNull(i)?.let { it.tag to it.name } ?: ("TBD" to "Qualifier Team")

        val t3 = pairAt(0)
        val t4 = pairAt(1)
        val t5 = pairAt(2)
        val t6 = pairAt(3)
        val t7 = pairAt(4)
        val t8 = pairAt(5)

        return listOf(
            // Quarterfinals (Stage 0)
            TournamentMatchEntity(0, careerId, tournamentName, 0, 0, myTeamTag, myTeamName, firstOpponentTag, firstOpponentName, null, null, true),
            TournamentMatchEntity(0, careerId, tournamentName, 0, 1, t3.first, t3.second, t4.first, t4.second, 13, Random.nextInt(5, 12), false),
            TournamentMatchEntity(0, careerId, tournamentName, 0, 2, t5.first, t5.second, t6.first, t6.second, 13, Random.nextInt(4, 11), false),
            TournamentMatchEntity(0, careerId, tournamentName, 0, 3, t7.first, t7.second, t8.first, t8.second, Random.nextInt(6, 11), 13, false),
            // Semifinals (Stage 1)
            TournamentMatchEntity(0, careerId, tournamentName, 1, 0, "TBD", "Победитель ЧФ #1", t3.first, t3.second, null, null, false),
            TournamentMatchEntity(0, careerId, tournamentName, 1, 1, t5.first, t5.second, t8.first, t8.second, null, null, false),
            // Grand Final (Stage 2)
            TournamentMatchEntity(0, careerId, tournamentName, 2, 0, "TBD", "Финалист #1", "TBD", "Финалист #2", null, null, false)
        )
    }

    private fun buildTeammatesFromProTeam(
        careerId: Long,
        team: ProTeamRecord,
        playerRole: PlayerRole
    ): List<TeammateEntity> {
        // Keep 4 real teammates from the actual org roster (replacing the player who shares the user's role, or lowest overall)
        val roster = team.players.toMutableList()
        val dropIdx = roster.indexOfFirst { it.role == playerRole }.takeIf { it >= 0 } ?: (roster.size - 1)
        if (roster.size >= 5) roster.removeAt(dropIdx)

        val traits = PersonalityTrait.entries.shuffled()
        val mates = roster.take(4).mapIndexed { idx, p ->
            TeammateEntity(
                careerId = careerId,
                nickname = p.nickname,
                fullName = p.fullName,
                country = p.country,
                roleName = p.role.name,
                rating = p.overall,
                personalityName = traits[idx % traits.size].name,
                trust = Random.nextInt(52, 68),
                synergy = Random.nextInt(50, 66),
                isCoach = false
            )
        }
        val coach = TeammateEntity(
            careerId = careerId,
            nickname = team.coachName,
            fullName = "Главный тренер ${team.name}",
            country = team.coachCountry,
            roleName = "Тренер",
            rating = (team.basePower + 3).coerceAtMost(98),
            personalityName = PersonalityTrait.CALM_LEADER.name,
            trust = 60,
            synergy = 62,
            isCoach = true
        )
        return mates + coach
    }
}
