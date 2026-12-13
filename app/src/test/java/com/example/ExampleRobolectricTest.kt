package com.example

import android.content.ComponentName
import android.content.Context
import android.content.pm.ActivityInfo
import android.database.sqlite.SQLiteDatabase
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.example.data.local.AppDatabase
import com.example.data.model.CareerDifficulty
import com.example.data.model.CareerStartPath
import com.example.data.model.PlayStyle
import com.example.data.model.PlayerRole
import com.example.data.model.PreferredPosition
import com.example.data.model.TeamStatus
import com.example.data.repository.CareerRepository
import com.example.data.repository.NegotiatedContractTerms
import com.example.data.repository.StartingAttributeAllocation
import com.example.data.roster.RosterDatabaseLoader
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class ExampleRobolectricTest {

    @Test
    fun `app name and landscape manifest lock are properly configured`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        assertEquals("ProCircuit 26", context.getString(R.string.app_name))

        val activityInfo = context.packageManager.getActivityInfo(
            ComponentName(context, MainActivity::class.java),
            0
        )
        assertEquals(
            "MainActivity must be locked to sensorLandscape",
            ActivityInfo.SCREEN_ORIENTATION_SENSOR_LANDSCAPE,
            activityInfo.screenOrientation
        )
    }

    @Test
    fun `externalized cs2_rosters json loads all 12 real cs2 organizations and flags fictional clubs explicitly`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val snapshot = RosterDatabaseLoader.loadSync(context)

        assertTrue("Expected at least 16 teams (12 real + 4 starter)", snapshot.teams.size >= 16)
        assertEquals("2026-12-12", snapshot.databaseUpdatedAt)

        val expectedOrgs = listOf(
            "Team Spirit", "NAVI", "Team Vitality", "FURIA",
            "MOUZ", "Team Falcons", "G2 Esports", "FaZe Clan",
            "The MongolZ", "Aurora", "BetBoom Team", "Virtus.pro"
        )
        val loadedByName = snapshot.teams.associateBy { it.name }
        expectedOrgs.forEach { orgName ->
            val team = loadedByName[orgName]
            assertNotNull("Missing expected CS2 organization: $orgName", team)
            assertFalse("Real CS2 org $orgName must not be flagged as fictional", team!!.isFictional)
        }

        val fictionalClubs = snapshot.teams.filter { it.isFictional }
        assertTrue("Starter clubs must be explicitly labeled as fictional", fictionalClubs.size >= 4)

        snapshot.teams.forEach { team ->
            assertEquals("Team ${team.name} should have 5 players", 5, team.players.size)
            assertTrue("Team ${team.name} should have a coach", team.coachName.isNotBlank())
        }
    }

    @Test
    fun `room repository creates career with negotiated contract, generates 8-team bracket, and restores backups cleanly`() = runBlocking {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val db = Room.inMemoryDatabaseBuilder(context, AppDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        try {
            val repo = CareerRepository(context, db.careerDao())
            val contract = NegotiatedContractTerms(
                teamId = "t3_cobalt_youth",
                weeklySalary = 680,
                winBonus = 260,
                signingBonus = 900,
                contractWeeks = 10,
                promisedRole = PlayerRole.AWPER,
                isTrial = false,
                targetRating = 1.05f,
                expectationText = "Выйти в полуфинал регионального кубка и держать Rating 1.05+"
            )
            val allocation = StartingAttributeAllocation(aimBonus = 4, reflexBonus = 4, clutchBonus = 4)
            val careerId = repo.createNewCareer(
                nickname = "vortex",
                fullName = "Алексей Громов",
                country = "Россия",
                age = 17,
                avatarIndex = 1,
                role = PlayerRole.AWPER,
                playStyle = PlayStyle.AGGRESSIVE,
                startLevel = 1,
                difficulty = CareerDifficulty.PRO,
                preferredPosition = PreferredPosition.A_ANCHOR,
                startPath = CareerStartPath.ACADEMY_PLAYER,
                allocation = allocation,
                negotiatedContract = contract
            )

            val created = repo.getCareer(careerId)
            assertNotNull("Career should be saved in Room", created)
            assertEquals("vortex", created!!.nickname)
            assertEquals("Cobalt Youth", created.teamName)
            assertEquals(680, created.weeklySalary)
            assertEquals(260, created.winBonus)
            assertEquals(10, created.contractWeeksLeft)
            assertEquals(PreferredPosition.A_ANCHOR.name, created.preferredPositionName)
            assertEquals(CareerStartPath.ACADEMY_PLAYER.name, created.startPathName)

            val bracket = repo.getTournamentBracket(careerId)
            assertEquals("8-team single-elimination bracket has 7 matches (4 QF + 2 SF + 1 GF)", 7, bracket.size)

            // Create backup snapshot, mutate balance, then restore and verify exact rollback
            repo.createBackupSnapshot(created, "Тестовый снимок")
            val mutated = created.copy(money = 99999, aim = 99)
            repo.updateCareer(mutated)
            assertEquals(99999, repo.getCareer(careerId)!!.money)

            val backups = repo.observeBackups(careerId).first()
            assertTrue("Backup should be persisted", backups.isNotEmpty())

            val restoreResult = repo.restoreFromBackup(mutated, backups.first())
            assertTrue("Restore should succeed", restoreResult.isSuccess)
            val restored = repo.getCareer(careerId)!!
            assertEquals(created.money, restored.money)
            assertEquals(created.aim, restored.aim)
        } finally {
            db.close()
        }
    }

    @Test
    fun `free agent start path creates career with starter transfer offers`() = runBlocking {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val db = Room.inMemoryDatabaseBuilder(context, AppDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        try {
            val repo = CareerRepository(context, db.careerDao())
            val careerId = repo.createNewCareer(
                nickname = "nomad",
                fullName = "Дмитрий Соколов",
                country = "Россия",
                age = 19,
                avatarIndex = 2,
                role = PlayerRole.ENTRY,
                playStyle = PlayStyle.AGGRESSIVE,
                startLevel = 1,
                difficulty = CareerDifficulty.PRO,
                preferredPosition = PreferredPosition.MID_ROTATOR,
                startPath = CareerStartPath.FREE_AGENT,
                allocation = StartingAttributeAllocation(aimBonus = 4, movementBonus = 4, reflexBonus = 4),
                negotiatedContract = null
            )

            val created = repo.getCareer(careerId)!!
            assertEquals(TeamStatus.FREE_AGENT.name, created.teamStatusName)
            assertEquals(0, created.weeklySalary)
            val offers = repo.getOffers(careerId)
            assertTrue("Free agent must receive initial club offers on day 1", offers.isNotEmpty())
        } finally {
            db.close()
        }
    }

    @Test
    fun `room migration 2 to 3 preserves existing v2 career save without data loss`() = runBlocking {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val dbName = "migration_v2_to_v3_test.db"
        context.deleteDatabase(dbName)

        // 1. Seed a genuine v2 database on disk using raw SQLite (exact v2 careers schema)
        val dbFile = context.getDatabasePath(dbName)
        dbFile.parentFile?.mkdirs()
        val sqlite = SQLiteDatabase.openOrCreateDatabase(dbFile, null)
        try {
            sqlite.version = 2
            sqlite.execSQL(
                """
                CREATE TABLE careers (
                    id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                    nickname TEXT NOT NULL,
                    fullName TEXT NOT NULL,
                    country TEXT NOT NULL,
                    avatarIndex INTEGER NOT NULL,
                    age INTEGER NOT NULL,
                    region TEXT NOT NULL,
                    roleName TEXT NOT NULL,
                    archetypeName TEXT NOT NULL,
                    difficultyName TEXT NOT NULL,
                    potential INTEGER NOT NULL,
                    season INTEGER NOT NULL,
                    week INTEGER NOT NULL,
                    inGameDay INTEGER NOT NULL,
                    inGameMonth INTEGER NOT NULL,
                    inGameYear INTEGER NOT NULL,
                    actionPointsLeft INTEGER NOT NULL,
                    money INTEGER NOT NULL,
                    weeklySalary INTEGER NOT NULL,
                    winBonus INTEGER NOT NULL,
                    contractWeeksLeft INTEGER NOT NULL,
                    renewalTargetRating REAL NOT NULL,
                    totalPrizeMoney INTEGER NOT NULL,
                    totalExpenses INTEGER NOT NULL,
                    teamId TEXT NOT NULL,
                    teamName TEXT NOT NULL,
                    teamTag TEXT NOT NULL,
                    teamTierLevel INTEGER NOT NULL,
                    teamStatusName TEXT NOT NULL,
                    trialMatchesLeft INTEGER NOT NULL,
                    teamChemistry INTEGER NOT NULL,
                    coachTrust INTEGER NOT NULL,
                    reputation INTEGER NOT NULL,
                    fanbase INTEGER NOT NULL,
                    aim INTEGER NOT NULL,
                    reflex INTEGER NOT NULL,
                    crosshairPlacement INTEGER NOT NULL,
                    sprayControl INTEGER NOT NULL,
                    movement INTEGER NOT NULL,
                    gameSense INTEGER NOT NULL,
                    positioning INTEGER NOT NULL,
                    clutch INTEGER NOT NULL,
                    utility INTEGER NOT NULL,
                    communication INTEGER NOT NULL,
                    consistency INTEGER NOT NULL,
                    skillXpCsv TEXT NOT NULL,
                    energy INTEGER NOT NULL,
                    tilt INTEGER NOT NULL,
                    morale INTEGER NOT NULL,
                    form INTEGER NOT NULL,
                    flowStreak INTEGER NOT NULL,
                    demoPrepBonus INTEGER NOT NULL,
                    mapMasteryCsv TEXT NOT NULL,
                    ownedEquipmentCsv TEXT NOT NULL,
                    activeSponsorId TEXT,
                    sponsorWeeksLeft INTEGER NOT NULL,
                    matchesPlayed INTEGER NOT NULL,
                    matchesWon INTEGER NOT NULL,
                    totalKills INTEGER NOT NULL,
                    totalDeaths INTEGER NOT NULL,
                    totalAdrSum REAL NOT NULL,
                    totalKastSum REAL NOT NULL,
                    totalRatingSum REAL NOT NULL,
                    mvpCount INTEGER NOT NULL,
                    trophiesCount INTEGER NOT NULL,
                    majorTrophies INTEGER NOT NULL,
                    weekMatchPlayed INTEGER NOT NULL,
                    currentTournamentName TEXT NOT NULL,
                    currentTournamentStage TEXT NOT NULL,
                    tournamentWinsInRun INTEGER NOT NULL,
                    currentOpponentTeamId TEXT NOT NULL,
                    nextMapId TEXT NOT NULL,
                    lastUpdatedMs INTEGER NOT NULL
                )
                """.trimIndent()
            )
            // Also create the companion v2 tables expected by Room schema verification
            sqlite.execSQL("CREATE TABLE teammates (id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, careerId INTEGER NOT NULL, nickname TEXT NOT NULL, fullName TEXT NOT NULL, country TEXT NOT NULL, roleName TEXT NOT NULL, rating INTEGER NOT NULL, personalityName TEXT NOT NULL, trust INTEGER NOT NULL, synergy INTEGER NOT NULL, isCoach INTEGER NOT NULL, interactedThisWeek INTEGER NOT NULL)")
            sqlite.execSQL("CREATE TABLE transfer_offers (id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, careerId INTEGER NOT NULL, teamId TEXT NOT NULL, teamName TEXT NOT NULL, teamTag TEXT NOT NULL, teamTierLevel INTEGER NOT NULL, weeklySalary INTEGER NOT NULL, signingBonus INTEGER NOT NULL, winBonus INTEGER NOT NULL, contractWeeks INTEGER NOT NULL, promisedRoleName TEXT NOT NULL, isTrialOffer INTEGER NOT NULL, negotiatedOnce INTEGER NOT NULL, expiresInWeeks INTEGER NOT NULL)")
            sqlite.execSQL("CREATE TABLE match_history (id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, careerId INTEGER NOT NULL, season INTEGER NOT NULL, week INTEGER NOT NULL, tournamentName TEXT NOT NULL, opponentName TEXT NOT NULL, opponentTag TEXT NOT NULL, mapName TEXT NOT NULL, playerScore INTEGER NOT NULL, opponentScore INTEGER NOT NULL, kills INTEGER NOT NULL, deaths INTEGER NOT NULL, assists INTEGER NOT NULL, adr REAL NOT NULL, kast REAL NOT NULL, hsPercent INTEGER NOT NULL, rating REAL NOT NULL, isMvp INTEGER NOT NULL, isWin INTEGER NOT NULL, timestampMs INTEGER NOT NULL)")
            sqlite.execSQL("CREATE TABLE social_posts (id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, careerId INTEGER NOT NULL, authorName TEXT NOT NULL, authorHandle TEXT NOT NULL, badge TEXT NOT NULL, content TEXT NOT NULL, likes INTEGER NOT NULL, weekLabel TEXT NOT NULL, timestampMs INTEGER NOT NULL)")
            sqlite.execSQL("CREATE TABLE league_teams (id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, careerId INTEGER NOT NULL, teamId TEXT NOT NULL, name TEXT NOT NULL, tag TEXT NOT NULL, tierLevel INTEGER NOT NULL, power INTEGER NOT NULL, points INTEGER NOT NULL, wins INTEGER NOT NULL, losses INTEGER NOT NULL)")
            sqlite.execSQL("CREATE TABLE training_logs (id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, careerId INTEGER NOT NULL, trainingTitle TEXT NOT NULL, intensityTitle TEXT NOT NULL, dateLabel TEXT NOT NULL, summary TEXT NOT NULL, timestampMs INTEGER NOT NULL)")
            sqlite.execSQL("CREATE TABLE tournament_brackets (id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, careerId INTEGER NOT NULL, tournamentName TEXT NOT NULL, roundStage INTEGER NOT NULL, slotIndex INTEGER NOT NULL, teamATag TEXT NOT NULL, teamAName TEXT NOT NULL, teamBTag TEXT NOT NULL, teamBName TEXT NOT NULL, scoreA INTEGER, scoreB INTEGER, isPlayerMatch INTEGER NOT NULL)")
            sqlite.execSQL("CREATE TABLE career_backups (id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, careerId INTEGER NOT NULL, label TEXT NOT NULL, nickname TEXT NOT NULL, teamName TEXT NOT NULL, dateLabel TEXT NOT NULL, payloadJson TEXT NOT NULL, createdAtMs INTEGER NOT NULL)")

            sqlite.execSQL(
                """
                INSERT INTO careers (
                    id, nickname, fullName, country, avatarIndex, age, region, roleName, archetypeName,
                    difficultyName, potential, season, week, inGameDay, inGameMonth, inGameYear,
                    actionPointsLeft, money, weeklySalary, winBonus, contractWeeksLeft, renewalTargetRating,
                    totalPrizeMoney, totalExpenses, teamId, teamName, teamTag, teamTierLevel, teamStatusName,
                    trialMatchesLeft, teamChemistry, coachTrust, reputation, fanbase, aim, reflex,
                    crosshairPlacement, sprayControl, movement, gameSense, positioning, clutch, utility,
                    communication, consistency, skillXpCsv, energy, tilt, morale, form, flowStreak,
                    demoPrepBonus, mapMasteryCsv, ownedEquipmentCsv, activeSponsorId, sponsorWeeksLeft,
                    matchesPlayed, matchesWon, totalKills, totalDeaths, totalAdrSum, totalKastSum,
                    totalRatingSum, mvpCount, trophiesCount, majorTrophies, weekMatchPlayed,
                    currentTournamentName, currentTournamentStage, tournamentWinsInRun,
                    currentOpponentTeamId, nextMapId, lastUpdatedMs
                ) VALUES (
                    7, 'legacy_pro', 'Иван Петров', 'Россия', 0, 20, 'СНГ', 'RIFLER', 'BALANCED',
                    'PRO', 92, 2, 5, 19, 4, 2026, 2, 8400, 1200, 400, 9, 1.04, 15000, 3200,
                    'team_spirit', 'Team Spirit', 'SPIRIT', 4, 'STARTER', 0, 81, 79, 68, 4500,
                    82, 80, 79, 77, 75, 81, 78, 76, 74, 77, 79, 'aim:45', 85, 10, 82, 79, 2, 0,
                    'mirage:76', 'mouse_2,mon_2', NULL, 0, 12, 9, 240, 175, 1020.0, 912.0, 14.4,
                    4, 1, 0, 0, 'Major Cup', 'Полуфинал', 1, 'navi', 'mirage', 1700000000000
                )
                """.trimIndent()
            )
        } finally {
            sqlite.close()
        }

        // 2. Open Room v4 with full migration chain (1->2->3->4) and verify legacy v2 save survived intact
        val migratedDb = Room.databaseBuilder(context, AppDatabase::class.java, dbName)
            .addMigrations(AppDatabase.MIGRATION_1_2, AppDatabase.MIGRATION_2_3, AppDatabase.MIGRATION_3_4)
            .allowMainThreadQueries()
            .build()
        try {
            val loaded = migratedDb.careerDao().getCareerById(7L)
            assertNotNull("Migrated v2 career must exist in v4 database", loaded)
            assertEquals("legacy_pro", loaded!!.nickname)
            assertEquals(8400, loaded.money)
            assertEquals("Team Spirit", loaded.teamName)
            assertEquals(12, loaded.matchesPlayed)
            assertEquals("MID_ROTATOR", loaded.preferredPositionName)
            assertEquals("ACADEMY_PLAYER", loaded.startPathName)
            assertTrue(loaded.contractExpectation.isNotBlank())
            assertTrue(loaded.shortTermGoal.isNotBlank())
            // Verify v4 Pro Career Experience defaults were applied cleanly
            assertEquals("Даниэль Тёрнер", loaded.agentName)
            assertEquals(1, loaded.agentTier)
            assertEquals(1, loaded.dayOfWeek)
            assertEquals(78, loaded.motivation)
            assertEquals(24, loaded.popularity)
            assertEquals(76, loaded.recoveryRate)
        } finally {
            migratedDb.close()
            context.deleteDatabase(dbName)
        }
    }

    @Test
    fun `room migration 3 to 4 preserves v3 career progress and map veto fields`() = runBlocking {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val dbName = "migration_v3_to_v4_test.db"
        context.deleteDatabase(dbName)

        val dbFile = context.getDatabasePath(dbName)
        dbFile.parentFile?.mkdirs()
        val sqlite = SQLiteDatabase.openOrCreateDatabase(dbFile, null)
        try {
            sqlite.version = 3
            sqlite.execSQL(
                """
                CREATE TABLE careers (
                    id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                    nickname TEXT NOT NULL, fullName TEXT NOT NULL, country TEXT NOT NULL,
                    avatarIndex INTEGER NOT NULL, age INTEGER NOT NULL, region TEXT NOT NULL,
                    roleName TEXT NOT NULL, preferredPositionName TEXT NOT NULL, archetypeName TEXT NOT NULL,
                    startPathName TEXT NOT NULL, difficultyName TEXT NOT NULL, potential INTEGER NOT NULL,
                    season INTEGER NOT NULL, week INTEGER NOT NULL, inGameDay INTEGER NOT NULL,
                    inGameMonth INTEGER NOT NULL, inGameYear INTEGER NOT NULL, actionPointsLeft INTEGER NOT NULL,
                    money INTEGER NOT NULL, weeklySalary INTEGER NOT NULL, winBonus INTEGER NOT NULL,
                    contractWeeksLeft INTEGER NOT NULL, renewalTargetRating REAL NOT NULL,
                    contractExpectation TEXT NOT NULL, shortTermGoal TEXT NOT NULL,
                    totalPrizeMoney INTEGER NOT NULL, totalExpenses INTEGER NOT NULL,
                    teamId TEXT NOT NULL, teamName TEXT NOT NULL, teamTag TEXT NOT NULL,
                    teamTierLevel INTEGER NOT NULL, teamStatusName TEXT NOT NULL, trialMatchesLeft INTEGER NOT NULL,
                    teamChemistry INTEGER NOT NULL, coachTrust INTEGER NOT NULL, reputation INTEGER NOT NULL,
                    fanbase INTEGER NOT NULL, aim INTEGER NOT NULL, reflex INTEGER NOT NULL,
                    crosshairPlacement INTEGER NOT NULL, sprayControl INTEGER NOT NULL, movement INTEGER NOT NULL,
                    gameSense INTEGER NOT NULL, positioning INTEGER NOT NULL, clutch INTEGER NOT NULL,
                    utility INTEGER NOT NULL, communication INTEGER NOT NULL, consistency INTEGER NOT NULL,
                    skillXpCsv TEXT NOT NULL, energy INTEGER NOT NULL, tilt INTEGER NOT NULL,
                    morale INTEGER NOT NULL, form INTEGER NOT NULL, flowStreak INTEGER NOT NULL,
                    demoPrepBonus INTEGER NOT NULL, mapMasteryCsv TEXT NOT NULL, ownedEquipmentCsv TEXT NOT NULL,
                    activeSponsorId TEXT, sponsorWeeksLeft INTEGER NOT NULL, matchesPlayed INTEGER NOT NULL,
                    matchesWon INTEGER NOT NULL, totalKills INTEGER NOT NULL, totalDeaths INTEGER NOT NULL,
                    totalAdrSum REAL NOT NULL, totalKastSum REAL NOT NULL, totalRatingSum REAL NOT NULL,
                    mvpCount INTEGER NOT NULL, trophiesCount INTEGER NOT NULL, majorTrophies INTEGER NOT NULL,
                    weekMatchPlayed INTEGER NOT NULL, currentTournamentName TEXT NOT NULL,
                    currentTournamentStage TEXT NOT NULL, tournamentWinsInRun INTEGER NOT NULL,
                    currentOpponentTeamId TEXT NOT NULL, nextMapId TEXT NOT NULL, lastUpdatedMs INTEGER NOT NULL
                )
                """.trimIndent()
            )
            sqlite.execSQL("CREATE TABLE teammates (id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, careerId INTEGER NOT NULL, nickname TEXT NOT NULL, fullName TEXT NOT NULL, country TEXT NOT NULL, roleName TEXT NOT NULL, rating INTEGER NOT NULL, personalityName TEXT NOT NULL, trust INTEGER NOT NULL, synergy INTEGER NOT NULL, isCoach INTEGER NOT NULL, interactedThisWeek INTEGER NOT NULL)")
            sqlite.execSQL("CREATE TABLE transfer_offers (id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, careerId INTEGER NOT NULL, teamId TEXT NOT NULL, teamName TEXT NOT NULL, teamTag TEXT NOT NULL, teamTierLevel INTEGER NOT NULL, weeklySalary INTEGER NOT NULL, signingBonus INTEGER NOT NULL, winBonus INTEGER NOT NULL, contractWeeks INTEGER NOT NULL, promisedRoleName TEXT NOT NULL, isTrialOffer INTEGER NOT NULL, negotiatedOnce INTEGER NOT NULL, expiresInWeeks INTEGER NOT NULL)")
            sqlite.execSQL("CREATE TABLE match_history (id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, careerId INTEGER NOT NULL, season INTEGER NOT NULL, week INTEGER NOT NULL, tournamentName TEXT NOT NULL, opponentName TEXT NOT NULL, opponentTag TEXT NOT NULL, mapName TEXT NOT NULL, playerScore INTEGER NOT NULL, opponentScore INTEGER NOT NULL, kills INTEGER NOT NULL, deaths INTEGER NOT NULL, assists INTEGER NOT NULL, adr REAL NOT NULL, kast REAL NOT NULL, hsPercent INTEGER NOT NULL, rating REAL NOT NULL, isMvp INTEGER NOT NULL, isWin INTEGER NOT NULL, timestampMs INTEGER NOT NULL)")
            sqlite.execSQL("CREATE TABLE social_posts (id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, careerId INTEGER NOT NULL, authorName TEXT NOT NULL, authorHandle TEXT NOT NULL, badge TEXT NOT NULL, content TEXT NOT NULL, likes INTEGER NOT NULL, weekLabel TEXT NOT NULL, timestampMs INTEGER NOT NULL)")
            sqlite.execSQL("CREATE TABLE league_teams (id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, careerId INTEGER NOT NULL, teamId TEXT NOT NULL, name TEXT NOT NULL, tag TEXT NOT NULL, tierLevel INTEGER NOT NULL, power INTEGER NOT NULL, points INTEGER NOT NULL, wins INTEGER NOT NULL, losses INTEGER NOT NULL)")
            sqlite.execSQL("CREATE TABLE training_logs (id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, careerId INTEGER NOT NULL, trainingTitle TEXT NOT NULL, intensityTitle TEXT NOT NULL, dateLabel TEXT NOT NULL, summary TEXT NOT NULL, timestampMs INTEGER NOT NULL)")
            sqlite.execSQL("CREATE TABLE tournament_brackets (id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, careerId INTEGER NOT NULL, tournamentName TEXT NOT NULL, roundStage INTEGER NOT NULL, slotIndex INTEGER NOT NULL, teamATag TEXT NOT NULL, teamAName TEXT NOT NULL, teamBTag TEXT NOT NULL, teamBName TEXT NOT NULL, scoreA INTEGER, scoreB INTEGER, isPlayerMatch INTEGER NOT NULL)")
            sqlite.execSQL("CREATE TABLE career_backups (id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, careerId INTEGER NOT NULL, label TEXT NOT NULL, nickname TEXT NOT NULL, teamName TEXT NOT NULL, dateLabel TEXT NOT NULL, payloadJson TEXT NOT NULL, createdAtMs INTEGER NOT NULL)")

            sqlite.execSQL(
                """
                INSERT INTO careers VALUES (
                    9, 'ShadowF1re', 'Артём Волков', 'Украина', 1, 19, 'Европа', 'RIFLER',
                    'A_ANCHOR', 'BALANCED', 'ACADEMY_PLAYER', 'PRO', 94, 1, 4, 15, 7, 2026,
                    3, 12500, 1800, 500, 12, 1.08, 'Плей-офф турнира', 'Поднять Rating до 1.15',
                    24000, 4100, 'navi', 'NAVI', 'NAVI', 4, 'STARTER', 0, 88, 84, 72, 12340,
                    85, 83, 84, 80, 79, 82, 81, 79, 77, 80, 81, 'aim:60', 88, 8, 86, 84, 3, 0,
                    'mirage:82,inferno:76', 'mouse_3,mon_3', NULL, 0, 18, 14, 380, 260, 1520.0, 1380.0,
                    21.6, 6, 2, 1, 0, 'IEM Cologne 2026', 'Полуфинал', 1, 'g2', 'mirage', 1710000000000
                )
                """.trimIndent()
            )
        } finally {
            sqlite.close()
        }

        val migratedDb = Room.databaseBuilder(context, AppDatabase::class.java, dbName)
            .addMigrations(AppDatabase.MIGRATION_1_2, AppDatabase.MIGRATION_2_3, AppDatabase.MIGRATION_3_4)
            .allowMainThreadQueries()
            .build()
        try {
            val loaded = migratedDb.careerDao().getCareerById(9L)
            assertNotNull("v3 career must migrate to v4 without loss", loaded)
            assertEquals("ShadowF1re", loaded!!.nickname)
            assertEquals("NAVI", loaded.teamName)
            assertEquals(12500, loaded.money)
            assertEquals(12340, loaded.fanbase)
            assertEquals("Даниэль Тёрнер", loaded.agentName)
            assertEquals("mirage", loaded.activeMatchMapId)
        } finally {
            migratedDb.close()
            context.deleteDatabase(dbName)
        }
    }
}
