package com.example.data.repository

import com.example.data.local.CareerDao
import com.example.data.local.CareerEntity
import com.example.data.local.LeagueTeamEntity
import com.example.data.local.MatchHistoryEntity
import com.example.data.local.SocialPostEntity
import com.example.data.local.TeammateEntity
import com.example.data.local.TransferOfferEntity
import com.example.data.model.CompetitiveTier
import com.example.data.model.GameCatalog
import com.example.data.model.PersonalityTrait
import com.example.data.model.PlayerArchetype
import com.example.data.model.PlayerRole
import kotlinx.coroutines.flow.Flow
import kotlin.random.Random

class CareerRepository(private val dao: CareerDao) {

    fun observeAllCareers(): Flow<List<CareerEntity>> = dao.observeAllCareers()
    fun observeCareer(careerId: Long): Flow<CareerEntity?> = dao.observeCareer(careerId)
    fun observeTeammates(careerId: Long): Flow<List<TeammateEntity>> = dao.observeTeammates(careerId)
    fun observeOffers(careerId: Long): Flow<List<TransferOfferEntity>> = dao.observeOffers(careerId)
    fun observeMatchHistory(careerId: Long): Flow<List<MatchHistoryEntity>> = dao.observeMatchHistory(careerId)
    fun observeSocialPosts(careerId: Long): Flow<List<SocialPostEntity>> = dao.observeSocialPosts(careerId)
    fun observeLeagueTeams(careerId: Long): Flow<List<LeagueTeamEntity>> = dao.observeLeagueTeams(careerId)

    suspend fun getCareer(careerId: Long): CareerEntity? = dao.getCareerById(careerId)
    suspend fun getTeammates(careerId: Long): List<TeammateEntity> = dao.getTeammates(careerId)
    suspend fun getOffers(careerId: Long): List<TransferOfferEntity> = dao.getOffers(careerId)
    suspend fun getLeagueTeams(careerId: Long): List<LeagueTeamEntity> = dao.getLeagueTeams(careerId)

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

    suspend fun replaceRosterForTeam(careerId: Long, teamTier: CompetitiveTier, playerRole: PlayerRole) {
        dao.deleteTeammatesForCareer(careerId)
        val roster = generateRoster(careerId, teamTier, playerRole)
        dao.insertTeammates(roster)
    }

    suspend fun createNewCareer(
        nickname: String,
        role: PlayerRole,
        archetype: PlayerArchetype,
        region: String
    ): Long {
        val starterTeam = GameCatalog.teams.first { it.tier == CompetitiveTier.TIER_3 }
        val firstOpponent = GameCatalog.teams.first { it.tier == CompetitiveTier.TIER_3 && it.teamId != starterTeam.teamId }

        val mapMastery = GameCatalog.maps.joinToString(",") { map ->
            val base = Random.nextInt(46, 63)
            "${map.id}:$base"
        }
        val starterGear = "mouse_1,mon_1,pc_1,head_1,kb_1,life_1"

        val career = CareerEntity(
            nickname = nickname.trim(),
            age = 17,
            region = region,
            roleName = role.name,
            archetypeName = archetype.name,
            teamId = starterTeam.teamId,
            teamName = starterTeam.name,
            teamTag = starterTeam.tag,
            teamTierLevel = starterTeam.tier.level,
            weeklySalary = starterTeam.baseSalary,
            aim = archetype.aim,
            reflex = archetype.reflex,
            gameSense = archetype.gameSense,
            utility = archetype.utility,
            clutch = archetype.clutch,
            teamplay = archetype.teamplay,
            mapMasteryCsv = mapMastery,
            ownedEquipmentCsv = starterGear,
            currentTournamentName = "Региональный Кубок #1",
            currentTournamentStage = "Групповой этап",
            currentOpponentTeamId = firstOpponent.teamId,
            nextMapId = GameCatalog.maps.first().id
        )

        val careerId = dao.insertCareer(career)

        // Generate 4 teammates + 1 head coach
        dao.insertTeammates(generateRoster(careerId, starterTeam.tier, role))

        // Seed 20 global league teams with initial points
        val leagueTeams = GameCatalog.teams.mapIndexed { index, bp ->
            val basePoints = when (bp.tier) {
                CompetitiveTier.MAJOR -> 760 + (index * 32)
                CompetitiveTier.TIER_1 -> 440 + ((index % 5) * 45)
                CompetitiveTier.TIER_2 -> 210 + ((index % 5) * 35)
                CompetitiveTier.TIER_3 -> 60 + ((index % 5) * 20)
            }
            LeagueTeamEntity(
                careerId = careerId,
                teamId = bp.teamId,
                name = bp.name,
                tag = bp.tag,
                tierLevel = bp.tier.level,
                power = bp.basePower,
                points = basePoints,
                wins = Random.nextInt(2, 12),
                losses = Random.nextInt(1, 9)
            )
        }
        dao.insertLeagueTeams(leagueTeams)

        // Welcome social posts
        dao.insertSocialPost(
            SocialPostEntity(
                careerId = careerId,
                authorName = "CS2 Insider RU",
                authorHandle = "@cs2insider",
                badge = "ИНСАЙД",
                content = "${starterTeam.name} подписали 17-летнего новичка ${nickname.trim()} на роль ${role.shortTag}. Посмотрим, потянет ли тир-3 сцену!",
                likes = Random.nextInt(120, 420),
                weekLabel = "С1 • Нед 1"
            )
        )
        dao.insertSocialPost(
            SocialPostEntity(
                careerId = careerId,
                authorName = "Тренер ${starterTeam.tag}",
                authorHandle = "@coach_${starterTeam.tag.lowercase()}",
                badge = "КЛУБ",
                content = "Добро пожаловать в состав, ${nickname.trim()}! На этой неделе ждём тебя на тренировках, а затем — первый официальный матч против ${firstOpponent.name}.",
                likes = Random.nextInt(45, 160),
                weekLabel = "С1 • Нед 1"
            )
        )

        return careerId
    }

    suspend fun deleteCareer(careerId: Long) {
        dao.deleteTeammatesForCareer(careerId)
        dao.deleteOffersForCareer(careerId)
        dao.deleteMatchHistoryForCareer(careerId)
        dao.deleteSocialPostsForCareer(careerId)
        dao.deleteLeagueTeamsForCareer(careerId)
        dao.deleteCareerById(careerId)
    }

    private fun generateRoster(
        careerId: Long,
        tier: CompetitiveTier,
        playerRole: PlayerRole
    ): List<TeammateEntity> {
        val otherRoles = PlayerRole.entries.filter { it != playerRole }.shuffled()
        val pickedNicks = GameCatalog.teammatePoolNicknames.shuffled().take(5)
        val traits = PersonalityTrait.entries.shuffled()

        val baseRating = when (tier) {
            CompetitiveTier.TIER_3 -> 54
            CompetitiveTier.TIER_2 -> 68
            CompetitiveTier.TIER_1 -> 80
            CompetitiveTier.MAJOR -> 89
        }

        val players = otherRoles.mapIndexed { idx, r ->
            TeammateEntity(
                careerId = careerId,
                nickname = pickedNicks[idx],
                roleName = r.name,
                rating = (baseRating + Random.nextInt(-3, 5)).coerceIn(45, 96),
                personalityName = traits[idx % traits.size].name,
                trust = Random.nextInt(50, 68),
                synergy = Random.nextInt(48, 65),
                isCoach = false
            )
        }

        val coach = TeammateEntity(
            careerId = careerId,
            nickname = "Coach ${pickedNicks[4].replaceFirstChar { it.uppercase() }}",
            roleName = "Тренер",
            rating = (baseRating + 4).coerceIn(55, 97),
            personalityName = PersonalityTrait.CALM_LEADER.name,
            trust = 60,
            synergy = 62,
            isCoach = true
        )

        return players + coach
    }
}
