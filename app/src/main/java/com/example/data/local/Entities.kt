package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "careers")
data class CareerEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val nickname: String,
    val age: Int = 17,
    val region: String = "СНГ",
    val roleName: String,
    val archetypeName: String,
    val season: Int = 1,
    val week: Int = 1,
    val actionPointsLeft: Int = 3,
    val money: Int = 1200,
    val weeklySalary: Int = 350,
    val contractWeeksLeft: Int = 12,
    val teamId: String,
    val teamName: String,
    val teamTag: String,
    val teamTierLevel: Int = 1,
    val teamChemistry: Int = 58,
    val coachTrust: Int = 60,
    val reputation: Int = 22,
    val fanbase: Int = 250,

    // Core skills (1..99)
    val aim: Int,
    val reflex: Int,
    val gameSense: Int,
    val utility: Int,
    val clutch: Int,
    val teamplay: Int,

    // Psychology & Form (0..100)
    val energy: Int = 88,
    val tilt: Int = 12,
    val form: Int = 64,
    val flowStreak: Int = 0,
    val demoPrepBonus: Int = 0,

    // Serialized map mastery: "sandstorm:58,ember:52,..."
    val mapMasteryCsv: String,
    // Serialized owned equipment IDs: "mouse_1,mon_1,pc_1,head_1,kb_1,life_1"
    val ownedEquipmentCsv: String,

    // Sponsor state
    val activeSponsorId: String? = null,
    val sponsorWeeksLeft: Int = 0,

    // Career totals
    val matchesPlayed: Int = 0,
    val matchesWon: Int = 0,
    val totalKills: Int = 0,
    val totalDeaths: Int = 0,
    val totalAdrSum: Float = 0f,
    val totalRatingSum: Float = 0f,
    val mvpCount: Int = 0,
    val trophiesCount: Int = 0,
    val majorTrophies: Int = 0,

    // Weekly schedule & tournament state
    val weekMatchPlayed: Boolean = false,
    val currentTournamentName: String = "Региональный Кубок #1",
    val currentTournamentStage: String = "Групповой этап",
    val tournamentWinsInRun: Int = 0,
    val currentOpponentTeamId: String = "t3_kestrel",
    val nextMapId: String = "sandstorm",
    val lastUpdatedMs: Long = System.currentTimeMillis()
) {
    val averageRating: Float
        get() = if (matchesPlayed == 0) 1.00f else totalRatingSum / matchesPlayed

    val averageAdr: Float
        get() = if (matchesPlayed == 0) 72.0f else totalAdrSum / matchesPlayed

    val overallSkill: Int
        get() = ((aim + reflex + gameSense + utility + clutch + teamplay) / 6f).toInt()

    val isInFlowState: Boolean
        get() = form >= 78 && tilt <= 25 && energy >= 45

    fun mapMasteryMap(): Map<String, Int> {
        if (mapMasteryCsv.isBlank()) return emptyMap()
        return mapMasteryCsv.split(",").mapNotNull { entry ->
            val parts = entry.split(":")
            if (parts.size == 2) parts[0] to (parts[1].toIntOrNull() ?: 50) else null
        }.toMap()
    }

    fun ownedEquipmentSet(): Set<String> =
        ownedEquipmentCsv.split(",").filter { it.isNotBlank() }.toSet()
}

@Entity(tableName = "teammates")
data class TeammateEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val careerId: Long,
    val nickname: String,
    val roleName: String,
    val rating: Int,
    val personalityName: String,
    val trust: Int = 55,
    val synergy: Int = 55,
    val isCoach: Boolean = false,
    val interactedThisWeek: Boolean = false
)

@Entity(tableName = "transfer_offers")
data class TransferOfferEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val careerId: Long,
    val teamId: String,
    val teamName: String,
    val teamTag: String,
    val teamTierLevel: Int,
    val weeklySalary: Int,
    val signingBonus: Int,
    val contractWeeks: Int,
    val promisedRoleName: String,
    val expiresInWeeks: Int = 3,
    val negotiatedOnce: Boolean = false
)

@Entity(tableName = "match_history")
data class MatchHistoryEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val careerId: Long,
    val season: Int,
    val week: Int,
    val tournamentName: String,
    val opponentName: String,
    val opponentTag: String,
    val mapName: String,
    val playerScore: Int,
    val opponentScore: Int,
    val kills: Int,
    val deaths: Int,
    val assists: Int,
    val adr: Float,
    val hsPercent: Int,
    val rating: Float,
    val isMvp: Boolean,
    val isWin: Boolean,
    val timestampMs: Long = System.currentTimeMillis()
)

@Entity(tableName = "social_posts")
data class SocialPostEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val careerId: Long,
    val authorName: String,
    val authorHandle: String,
    val badge: String,
    val content: String,
    val likes: Int,
    val weekLabel: String,
    val timestampMs: Long = System.currentTimeMillis()
)

@Entity(tableName = "league_teams")
data class LeagueTeamEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val careerId: Long,
    val teamId: String,
    val name: String,
    val tag: String,
    val tierLevel: Int,
    val power: Int,
    val points: Int,
    val wins: Int,
    val losses: Int
)
