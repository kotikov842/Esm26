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
import com.example.data.model.CareerStartPath
import com.example.data.model.CompetitiveTier
import com.example.data.model.GameCatalog
import com.example.data.model.PersonalityTrait
import com.example.data.model.PlayStyle
import com.example.data.model.PlayerRole
import com.example.data.model.PreferredPosition
import com.example.data.model.TeamStatus
import com.example.data.roster.ProTeamRecord
import com.example.data.roster.RosterDatabaseLoader
import com.example.data.roster.RosterDatabaseSnapshot
import kotlinx.coroutines.flow.Flow
import org.json.JSONObject
import kotlin.random.Random

data class StartingAttributeAllocation(
    val aimBonus: Int = 0,
    val reflexBonus: Int = 0,
    val gameSenseBonus: Int = 0,
    val clutchBonus: Int = 0,
    val utilityBonus: Int = 0,
    val movementBonus: Int = 0
)

data class NegotiatedContractTerms(
    val teamId: String,
    val weeklySalary: Int,
    val winBonus: Int,
    val signingBonus: Int,
    val contractWeeks: Int,
    val promisedRole: PlayerRole,
    val isTrial: Boolean,
    val targetRating: Float,
    val expectationText: String
)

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
        difficulty: CareerDifficulty,
        preferredPosition: PreferredPosition = PreferredPosition.MID_ROTATOR,
        startPath: CareerStartPath = CareerStartPath.ACADEMY_PLAYER,
        allocation: StartingAttributeAllocation = StartingAttributeAllocation(),
        negotiatedContract: NegotiatedContractTerms? = null
    ): Long {
        val dbSnapshot = loadRosterDatabase()
        val chosenTeam = negotiatedContract?.let { nc ->
            dbSnapshot.teams.find { it.teamId == nc.teamId }
        } ?: if (startPath == CareerStartPath.FREE_AGENT && negotiatedContract == null) {
            null
        } else {
            dbSnapshot.teams.firstOrNull { it.tier == CompetitiveTier.TIER_3 } ?: dbSnapshot.teams.last()
        }

        val effectiveTeamId = chosenTeam?.teamId ?: "free_agent"
        val effectiveTier = chosenTeam?.tier ?: CompetitiveTier.TIER_3
        val firstOpponent = dbSnapshot.teams.firstOrNull {
            it.tier == effectiveTier && it.teamId != effectiveTeamId
        } ?: dbSnapshot.teams.first { it.teamId != effectiveTeamId }

        val base = (47 + startLevel * 3 + difficulty.startSkillOffset).coerceIn(40, 64)
        fun stat(delta: Int): Int = (base + delta + Random.nextInt(-1, 2)).coerceIn(35, 76)

        val styleBoost = when (playStyle) {
            PlayStyle.AGGRESSIVE -> listOf(6, 7, 5, 5, 5, -2, -1, 1, -2, 0, 1)
            PlayStyle.TACTICAL -> listOf(1, 0, 4, 2, 2, 7, 6, 3, 7, 6, 4)
            PlayStyle.CLUTCH_SPECIALIST -> listOf(3, 3, 4, 3, 2, 5, 5, 8, 2, 3, 6)
            PlayStyle.BALANCED -> listOf(3, 3, 3, 3, 3, 3, 3, 3, 3, 3, 3)
        }
        val roleBoost = when (role) {
            PlayerRole.AWPER -> listOf(4, 5, 2, -2, 0, 2, 4, 3, 0, 0, 2)
            PlayerRole.RIFLER -> listOf(4, 2, 4, 5, 2, 2, 2, 1, 1, 1, 3)
            PlayerRole.ENTRY -> listOf(5, 4, 3, 4, 5, 0, 0, 0, 0, 1, 0)
            PlayerRole.SUPPORT -> listOf(0, 1, 2, 2, 2, 5, 4, 2, 6, 5, 4)
            PlayerRole.LURKER -> listOf(2, 2, 3, 2, 3, 5, 5, 6, 2, 1, 3)
            PlayerRole.IGL -> listOf(-1, 0, 1, 1, 1, 7, 5, 3, 5, 8, 4)
        }

        val mapMastery = GameCatalog.maps.joinToString(",") { map ->
            "${map.id}:${Random.nextInt(46, 65)}"
        }
        val starterGear = "mouse_1,mon_1,pc_1,head_1,kb_1,life_1"
        val tourneyName = GameCatalog.tournamentCircuitName(effectiveTier, 1, 0)

        val isFreeAgentStart = chosenTeam == null
        val teamStatus = when {
            isFreeAgentStart -> TeamStatus.FREE_AGENT
            negotiatedContract?.isTrial == true -> TeamStatus.TRIAL
            else -> TeamStatus.STARTER
        }
        val startingMoney = (difficulty.startMoney + startPath.startingMoneyBonus + (negotiatedContract?.signingBonus ?: 0))
            .coerceAtLeast(300)
        val initialGoal = if (isFreeAgentStart) {
            "Изучи рынок организаций в разделе «Контракт» и подпиши первый контракт"
        } else {
            "Познакомься с составом и тренером ${chosenTeam!!.coachName}, проведи тренировку перед матчем с ${firstOpponent.name}"
        }
        val expectation = negotiatedContract?.expectationText ?: if (isFreeAgentStart) {
            "Найти организацию и дебютировать в региональном турнире"
        } else {
            "Закрепиться в основе ${chosenTeam!!.name} и держать Rating 1.02+"
        }

        val career = CareerEntity(
            nickname = nickname.trim(),
            fullName = fullName.trim().ifEmpty { nickname.trim() },
            country = country,
            avatarIndex = avatarIndex,
            age = age.coerceIn(16, 28),
            region = chosenTeam?.region ?: "СНГ",
            roleName = (negotiatedContract?.promisedRole ?: role).name,
            preferredPositionName = preferredPosition.name,
            startPathName = startPath.name,
            archetypeName = playStyle.name,
            difficultyName = difficulty.name,
            potential = (85 + Random.nextInt(0, 14)).coerceIn(83, 99),
            money = startingMoney,
            weeklySalary = if (isFreeAgentStart) 0 else (negotiatedContract?.weeklySalary ?: chosenTeam!!.baseSalary),
            winBonus = if (isFreeAgentStart) 0 else (negotiatedContract?.winBonus ?: 200),
            contractWeeksLeft = if (isFreeAgentStart) 0 else (negotiatedContract?.contractWeeks ?: 12),
            renewalTargetRating = negotiatedContract?.targetRating ?: 1.02f,
            contractExpectation = expectation,
            shortTermGoal = initialGoal,
            teamId = effectiveTeamId,
            teamName = chosenTeam?.name ?: "Свободный агент",
            teamTag = chosenTeam?.tag ?: "FA",
            teamTierLevel = effectiveTier.level,
            teamStatusName = teamStatus.name,
            trialMatchesLeft = if (teamStatus == TeamStatus.TRIAL) 3 else 0,
            reputation = (20 + startPath.startingRepBonus).coerceIn(10, 60),
            aim = stat(styleBoost[0] + roleBoost[0] + allocation.aimBonus),
            reflex = stat(styleBoost[1] + roleBoost[1] + allocation.reflexBonus),
            crosshairPlacement = stat(styleBoost[2] + roleBoost[2] + allocation.aimBonus / 2),
            sprayControl = stat(styleBoost[3] + roleBoost[3] + allocation.aimBonus / 2),
            movement = stat(styleBoost[4] + roleBoost[4] + allocation.movementBonus),
            gameSense = stat(styleBoost[5] + roleBoost[5] + allocation.gameSenseBonus),
            positioning = stat(styleBoost[6] + roleBoost[6] + allocation.gameSenseBonus / 2),
            clutch = stat(styleBoost[7] + roleBoost[7] + allocation.clutchBonus),
            utility = stat(styleBoost[8] + roleBoost[8] + allocation.utilityBonus),
            communication = stat(styleBoost[9] + roleBoost[9] + allocation.utilityBonus / 2),
            consistency = stat(styleBoost[10] + roleBoost[10] + allocation.clutchBonus / 2),
            mapMasteryCsv = mapMastery,
            ownedEquipmentCsv = starterGear,
            currentTournamentName = tourneyName,
            currentTournamentStage = "Четвертьфинал",
            currentOpponentTeamId = firstOpponent.teamId,
            nextMapId = GameCatalog.maps.first().id
        )

        val careerId = dao.insertCareer(career)
        if (chosenTeam != null) {
            dao.insertTeammates(buildTeammatesFromProTeam(careerId, chosenTeam, negotiatedContract?.promisedRole ?: role))
        }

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

        // Generate starter market offers when starting as Free Agent or Prospect
        if (isFreeAgentStart || startPath == CareerStartPath.PROSPECT_TALENT) {
            val offerCandidates = dbSnapshot.teams
                .filter { it.tier.level in startPath.eligibleTierRange && it.teamId != effectiveTeamId }
                .take(3)
            offerCandidates.forEach { org ->
                dao.insertOffer(
                    TransferOfferEntity(
                        careerId = careerId,
                        teamId = org.teamId,
                        teamName = org.name,
                        teamTag = org.tag,
                        teamTierLevel = org.tier.level,
                        weeklySalary = org.baseSalary,
                        signingBonus = org.baseSalary,
                        winBonus = (org.baseSalary / 4).coerceAtLeast(150),
                        contractWeeks = 10,
                        promisedRoleName = role.name,
                        isTrialOffer = org.tier.level > 1,
                        expiresInWeeks = 4
                    )
                )
            }
        }

        // Generate real 8-team tournament bracket
        val bracket = generateTournamentBracket(
            careerId = careerId,
            tournamentName = tourneyName,
            myTeamTag = chosenTeam?.tag ?: "FA",
            myTeamName = chosenTeam?.name ?: "Свободный агент",
            firstOpponentTag = firstOpponent.tag,
            firstOpponentName = firstOpponent.name,
            allTeams = leagueTeams
        )
        dao.insertTournamentMatches(bracket)

        if (isFreeAgentStart) {
            dao.insertSocialPost(
                SocialPostEntity(
                    careerId = careerId,
                    authorName = "CS2 Transfers",
                    authorHandle = "@cs2_transfers",
                    badge = "АГЕНТ",
                    content = "${nickname.trim()} (${country}, ${age} л., ${role.displayName}) вышел на рынок свободных агентов! Три организации уже проявили интерес.",
                    likes = Random.nextInt(140, 420),
                    weekLabel = career.formattedDate
                )
            )
        } else {
            val orgTagText = if (chosenTeam!!.isFictional) "${chosenTeam.name} [Игровая]" else chosenTeam.name
            dao.insertSocialPost(
                SocialPostEntity(
                    careerId = careerId,
                    authorName = "HLTV.org News",
                    authorHandle = "@hltvorg",
                    badge = "ДЕБЮТ",
                    content = "$orgTagText подписали ${nickname.trim()} (${role.displayName}) на ${career.contractWeeksLeft} нед. ($${career.weeklySalary}/нед). Ожидание клуба: ${career.contractExpectation}.",
                    likes = Random.nextInt(180, 560),
                    weekLabel = career.formattedDate
                )
            )
            dao.insertSocialPost(
                SocialPostEntity(
                    careerId = careerId,
                    authorName = "Тренер ${chosenTeam.coachName}",
                    authorHandle = "@coach_${chosenTeam.tag.lowercase()}",
                    badge = "КЛУБ",
                    content = "Добро пожаловать в ${chosenTeam.name}, ${nickname.trim()}! Познакомься с тиммейтами, проведи тренировку и готовься к матчу против ${firstOpponent.name}.",
                    likes = Random.nextInt(55, 190),
                    weekLabel = career.formattedDate
                )
            )
        }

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
            put("preferredPositionName", career.preferredPositionName)
            put("startPathName", career.startPathName)
            put("contractExpectation", career.contractExpectation)
            put("shortTermGoal", career.shortTermGoal)
            put("dayOfWeek", career.dayOfWeek)
            put("motivation", career.motivation)
            put("recoveryRate", career.recoveryRate)
            put("popularity", career.popularity)
            put("agentName", career.agentName)
            put("agentTier", career.agentTier)
            put("contractBuyoutClause", career.contractBuyoutClause)
            put("contractObligation", career.contractObligation)
            put("selectedMapVetoId", career.selectedMapVetoId)
            put("vetoCompletedWeek", career.vetoCompletedWeek)
            put("prepCompletedMask", career.prepCompletedMask)
            put("currentEventType", career.currentEventType)
            put("dailyLogCsv", career.dailyLogCsv)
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
                mapMasteryCsv = obj.optString("mapMasteryCsv", career.mapMasteryCsv),
                preferredPositionName = obj.optString("preferredPositionName", career.preferredPositionName),
                startPathName = obj.optString("startPathName", career.startPathName),
                contractExpectation = obj.optString("contractExpectation", career.contractExpectation),
                shortTermGoal = obj.optString("shortTermGoal", career.shortTermGoal),
                dayOfWeek = obj.optInt("dayOfWeek", career.dayOfWeek),
                motivation = obj.optInt("motivation", career.motivation),
                recoveryRate = obj.optInt("recoveryRate", career.recoveryRate),
                popularity = obj.optInt("popularity", career.popularity),
                agentName = obj.optString("agentName", career.agentName),
                agentTier = obj.optInt("agentTier", career.agentTier),
                contractBuyoutClause = obj.optInt("contractBuyoutClause", career.contractBuyoutClause),
                contractObligation = obj.optString("contractObligation", career.contractObligation),
                selectedMapVetoId = obj.optString("selectedMapVetoId", career.selectedMapVetoId),
                vetoCompletedWeek = obj.optInt("vetoCompletedWeek", career.vetoCompletedWeek),
                prepCompletedMask = obj.optInt("prepCompletedMask", career.prepCompletedMask),
                currentEventType = obj.optString("currentEventType", career.currentEventType),
                dailyLogCsv = obj.optString("dailyLogCsv", career.dailyLogCsv)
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
