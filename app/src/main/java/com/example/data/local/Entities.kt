package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "careers")
data class CareerEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val nickname: String,
    val fullName: String = "",
    val country: String = "Россия",
    val avatarIndex: Int = 0,
    val age: Int = 17,
    val region: String = "СНГ",
    val roleName: String,
    val preferredPositionName: String = "MID_ROTATOR",
    val startPathName: String = "ACADEMY_PLAYER",
    val archetypeName: String,
    val difficultyName: String = "PRO",
    val potential: Int = 88,

    // In-game date & schedule
    val season: Int = 1,
    val week: Int = 1,
    val inGameDay: Int = 12,
    val inGameMonth: Int = 1,
    val inGameYear: Int = 2026,
    val actionPointsLeft: Int = 3,

    // Economy & Contract
    val money: Int = 1200,
    val weeklySalary: Int = 450,
    val winBonus: Int = 200,
    val contractWeeksLeft: Int = 12,
    val renewalTargetRating: Float = 1.02f,
    val contractExpectation: String = "Закрепиться в основе и держать Rating 1.02+",
    val shortTermGoal: String = "Провести тренировку с составом и подготовиться к первому официальному матчу",
    val totalPrizeMoney: Int = 0,
    val totalExpenses: Int = 0,

    // Club & Team status
    val teamId: String,
    val teamName: String,
    val teamTag: String,
    val teamTierLevel: Int = 1,
    val teamStatusName: String = "STARTER",
    val trialMatchesLeft: Int = 0,
    val teamChemistry: Int = 58,
    val coachTrust: Int = 60,
    val reputation: Int = 22,
    val fanbase: Int = 250,

    // 11 Core CS2 Attributes (0..100)
    val aim: Int,
    val reflex: Int,
    val crosshairPlacement: Int = 55,
    val sprayControl: Int = 54,
    val movement: Int = 54,
    val gameSense: Int,
    val positioning: Int = 54,
    val clutch: Int,
    val utility: Int,
    val communication: Int = 55,
    val consistency: Int = 55,

    // Gradual skill XP progress ("aim:40,reflex:15,...") — 100 XP = +1 attribute
    val skillXpCsv: String = "",

    // Psychology & Form (0..100)
    val energy: Int = 88,
    val tilt: Int = 12,
    val morale: Int = 72,
    val form: Int = 64,
    val flowStreak: Int = 0,
    val demoPrepBonus: Int = 0,

    // Serialized map mastery & owned equipment
    val mapMasteryCsv: String,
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
    val totalKastSum: Float = 0f,
    val totalRatingSum: Float = 0f,
    val mvpCount: Int = 0,
    val trophiesCount: Int = 0,
    val majorTrophies: Int = 0,

    // Weekly schedule, daily routine, tactical prep, Map Veto & LAN events (v4)
    val dayOfWeek: Int = 1,
    val motivation: Int = 78,
    val recoveryRate: Int = 76,
    val popularity: Int = 24,
    val agentName: String = "Даниэль Тёрнер",
    val agentTier: Int = 1,
    val contractBuyoutClause: Int = 1500,
    val contractObligation: String = "Минимум 2 тренировки и 1 медиа-активность в неделю",
    val selectedMapVetoId: String = "",
    val vetoCompletedWeek: Int = 0,
    val prepCompletedMask: Int = 0,
    val currentEventType: String = "REGIONAL",
    val dailyLogCsv: String = "",

    // Weekly schedule & tournament state
    val weekMatchPlayed: Boolean = false,
    val currentTournamentName: String = "Regional Open Qualifier S1",
    val currentTournamentStage: String = "Квалификация",
    val tournamentWinsInRun: Int = 0,
    val currentOpponentTeamId: String = "t3_cobalt_youth",
    val nextMapId: String = "mirage",
    val lastUpdatedMs: Long = System.currentTimeMillis()
) {
    val averageRating: Float
        get() = if (matchesPlayed == 0) 1.00f else totalRatingSum / matchesPlayed

    /** Sports broadcast 10-point player score (e.g. 7.8) derived from OVR & HLTV Rating 2.1 */
    val broadcastRating10: Float
        get() = (((overallSkill / 12.2f) + (averageRating * 1.45f)) / 1.15f).coerceIn(5.2f, 9.9f)

    val careerProgressPct: Int
        get() = (((teamTierLevel - 1) * 20) + (overallSkill - 50).coerceAtLeast(0) / 2 + (trophiesCount * 5) + (majorTrophies * 12)).coerceIn(5, 100)

    val averageAdr: Float
        get() = if (matchesPlayed == 0) 72.0f else totalAdrSum / matchesPlayed

    val averageKast: Float
        get() = if (matchesPlayed == 0) 70.0f else totalKastSum / matchesPlayed

    val fatigue: Int
        get() = (100 - energy).coerceIn(0, 100)

    val dayOfWeekShort: String
        get() = listOf("ПН", "ВТ", "СР", "ЧТ", "ПТ", "СБ", "ВС")[(dayOfWeek - 1).coerceIn(0, 6)]

    val dayOfWeekFull: String
        get() = listOf("Понедельник", "Вторник", "Среда", "Четверг", "Пятница", "Суббота", "Воскресенье")[(dayOfWeek - 1).coerceIn(0, 6)]

    val activeMatchMapId: String
        get() = if (selectedMapVetoId.isNotBlank() && vetoCompletedWeek == week) selectedMapVetoId else nextMapId

    val overallSkill: Int
        get() = ((aim + reflex + crosshairPlacement + sprayControl + movement +
            gameSense + positioning + clutch + utility + communication + consistency) / 11f).toInt()

    val playerLevel: Int
        get() = (1 + (overallSkill - 45).coerceAtLeast(0) / 3 + trophiesCount * 2).coerceIn(1, 50)

    val isInFlowState: Boolean
        get() = form >= 78 && tilt <= 25 && energy >= 45 && morale >= 65

    val formattedDate: String
        get() {
            val months = listOf(
                "янв", "фев", "мар", "апр", "май", "июн",
                "июл", "авг", "сен", "окт", "ноя", "дек"
            )
            val m = months[(inGameMonth - 1).coerceIn(0, 11)]
            return "$inGameDay $m $inGameYear"
        }

    fun mapMasteryMap(): Map<String, Int> {
        if (mapMasteryCsv.isBlank()) return emptyMap()
        return mapMasteryCsv.split(",").mapNotNull { entry ->
            val parts = entry.split(":")
            if (parts.size == 2) parts[0] to (parts[1].toIntOrNull() ?: 50) else null
        }.toMap()
    }

    fun skillXpMap(): MutableMap<String, Int> {
        val out = mutableMapOf<String, Int>()
        if (skillXpCsv.isNotBlank()) {
            skillXpCsv.split(",").forEach { entry ->
                val parts = entry.split(":")
                if (parts.size == 2) out[parts[0]] = parts[1].toIntOrNull() ?: 0
            }
        }
        return out
    }

    fun ownedEquipmentSet(): Set<String> =
        ownedEquipmentCsv.split(",").filter { it.isNotBlank() }.toSet()

    fun dailyLogList(): List<String> =
        dailyLogCsv.split("|").filter { it.isNotBlank() }
}

@Entity(tableName = "teammates")
data class TeammateEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val careerId: Long,
    val nickname: String,
    val fullName: String = "",
    val country: String = "Европа",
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
    val winBonus: Int = 300,
    val contractWeeks: Int,
    val promisedRoleName: String,
    val isTrialOffer: Boolean = false,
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
    val kast: Float = 72f,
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

@Entity(tableName = "training_logs")
data class TrainingLogEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val careerId: Long,
    val trainingTitle: String,
    val intensityTitle: String,
    val dateLabel: String,
    val summary: String,
    val timestampMs: Long = System.currentTimeMillis()
)

@Entity(tableName = "tournament_brackets")
data class TournamentMatchEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val careerId: Long,
    val tournamentName: String,
    val roundStage: Int, // 0 = Quarterfinal, 1 = Semifinal, 2 = Grand Final
    val slotIndex: Int,
    val teamATag: String,
    val teamAName: String,
    val teamBTag: String,
    val teamBName: String,
    val scoreA: Int? = null,
    val scoreB: Int? = null,
    val isPlayerMatch: Boolean = false
)

@Entity(tableName = "career_backups")
data class CareerBackupEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val careerId: Long,
    val label: String,
    val nickname: String,
    val teamName: String,
    val dateLabel: String,
    val payloadJson: String,
    val createdAtMs: Long = System.currentTimeMillis()
)
