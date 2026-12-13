package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

@Database(
    entities = [
        CareerEntity::class,
        TeammateEntity::class,
        TransferOfferEntity::class,
        MatchHistoryEntity::class,
        SocialPostEntity::class,
        LeagueTeamEntity::class,
        TrainingLogEntity::class,
        TournamentMatchEntity::class,
        CareerBackupEntity::class
    ],
    version = 4,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun careerDao(): CareerDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE careers ADD COLUMN fullName TEXT NOT NULL DEFAULT ''")
                db.execSQL("ALTER TABLE careers ADD COLUMN country TEXT NOT NULL DEFAULT 'Россия'")
                db.execSQL("ALTER TABLE careers ADD COLUMN avatarIndex INTEGER NOT NULL DEFAULT 0")
                db.execSQL("ALTER TABLE careers ADD COLUMN difficultyName TEXT NOT NULL DEFAULT 'PRO'")
                db.execSQL("ALTER TABLE careers ADD COLUMN potential INTEGER NOT NULL DEFAULT 88")
                db.execSQL("ALTER TABLE careers ADD COLUMN inGameDay INTEGER NOT NULL DEFAULT 12")
                db.execSQL("ALTER TABLE careers ADD COLUMN inGameMonth INTEGER NOT NULL DEFAULT 1")
                db.execSQL("ALTER TABLE careers ADD COLUMN inGameYear INTEGER NOT NULL DEFAULT 2026")
                db.execSQL("ALTER TABLE careers ADD COLUMN winBonus INTEGER NOT NULL DEFAULT 200")
                db.execSQL("ALTER TABLE careers ADD COLUMN renewalTargetRating REAL NOT NULL DEFAULT 1.02")
                db.execSQL("ALTER TABLE careers ADD COLUMN totalPrizeMoney INTEGER NOT NULL DEFAULT 0")
                db.execSQL("ALTER TABLE careers ADD COLUMN totalExpenses INTEGER NOT NULL DEFAULT 0")
                db.execSQL("ALTER TABLE careers ADD COLUMN teamStatusName TEXT NOT NULL DEFAULT 'STARTER'")
                db.execSQL("ALTER TABLE careers ADD COLUMN trialMatchesLeft INTEGER NOT NULL DEFAULT 0")
                db.execSQL("ALTER TABLE careers ADD COLUMN crosshairPlacement INTEGER NOT NULL DEFAULT 55")
                db.execSQL("ALTER TABLE careers ADD COLUMN sprayControl INTEGER NOT NULL DEFAULT 54")
                db.execSQL("ALTER TABLE careers ADD COLUMN movement INTEGER NOT NULL DEFAULT 54")
                db.execSQL("ALTER TABLE careers ADD COLUMN positioning INTEGER NOT NULL DEFAULT 54")
                db.execSQL("ALTER TABLE careers ADD COLUMN communication INTEGER NOT NULL DEFAULT 55")
                db.execSQL("ALTER TABLE careers ADD COLUMN consistency INTEGER NOT NULL DEFAULT 55")
                db.execSQL("ALTER TABLE careers ADD COLUMN skillXpCsv TEXT NOT NULL DEFAULT ''")
                db.execSQL("ALTER TABLE careers ADD COLUMN morale INTEGER NOT NULL DEFAULT 72")
                db.execSQL("ALTER TABLE careers ADD COLUMN totalKastSum REAL NOT NULL DEFAULT 0")

                db.execSQL("ALTER TABLE teammates ADD COLUMN fullName TEXT NOT NULL DEFAULT ''")
                db.execSQL("ALTER TABLE teammates ADD COLUMN country TEXT NOT NULL DEFAULT 'Европа'")

                db.execSQL("ALTER TABLE transfer_offers ADD COLUMN winBonus INTEGER NOT NULL DEFAULT 300")
                db.execSQL("ALTER TABLE transfer_offers ADD COLUMN isTrialOffer INTEGER NOT NULL DEFAULT 0")

                db.execSQL("ALTER TABLE match_history ADD COLUMN kast REAL NOT NULL DEFAULT 72")

                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS training_logs (
                        id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        careerId INTEGER NOT NULL,
                        trainingTitle TEXT NOT NULL,
                        intensityTitle TEXT NOT NULL,
                        dateLabel TEXT NOT NULL,
                        summary TEXT NOT NULL,
                        timestampMs INTEGER NOT NULL
                    )
                    """.trimIndent()
                )
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS tournament_brackets (
                        id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        careerId INTEGER NOT NULL,
                        tournamentName TEXT NOT NULL,
                        roundStage INTEGER NOT NULL,
                        slotIndex INTEGER NOT NULL,
                        teamATag TEXT NOT NULL,
                        teamAName TEXT NOT NULL,
                        teamBTag TEXT NOT NULL,
                        teamBName TEXT NOT NULL,
                        scoreA INTEGER,
                        scoreB INTEGER,
                        isPlayerMatch INTEGER NOT NULL
                    )
                    """.trimIndent()
                )
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS career_backups (
                        id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        careerId INTEGER NOT NULL,
                        label TEXT NOT NULL,
                        nickname TEXT NOT NULL,
                        teamName TEXT NOT NULL,
                        dateLabel TEXT NOT NULL,
                        payloadJson TEXT NOT NULL,
                        createdAtMs INTEGER NOT NULL
                    )
                    """.trimIndent()
                )
            }
        }

        val MIGRATION_2_3 = object : Migration(2, 3) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE careers ADD COLUMN preferredPositionName TEXT NOT NULL DEFAULT 'MID_ROTATOR'")
                db.execSQL("ALTER TABLE careers ADD COLUMN startPathName TEXT NOT NULL DEFAULT 'ACADEMY_PLAYER'")
                db.execSQL("ALTER TABLE careers ADD COLUMN contractExpectation TEXT NOT NULL DEFAULT 'Закрепиться в основе и держать Rating 1.02+'")
                db.execSQL("ALTER TABLE careers ADD COLUMN shortTermGoal TEXT NOT NULL DEFAULT 'Провести тренировку с составом и подготовиться к первому официальному матчу'")
            }
        }

        val MIGRATION_3_4 = object : Migration(3, 4) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE careers ADD COLUMN dayOfWeek INTEGER NOT NULL DEFAULT 1")
                db.execSQL("ALTER TABLE careers ADD COLUMN motivation INTEGER NOT NULL DEFAULT 78")
                db.execSQL("ALTER TABLE careers ADD COLUMN recoveryRate INTEGER NOT NULL DEFAULT 76")
                db.execSQL("ALTER TABLE careers ADD COLUMN popularity INTEGER NOT NULL DEFAULT 24")
                db.execSQL("ALTER TABLE careers ADD COLUMN agentName TEXT NOT NULL DEFAULT 'Даниэль Тёрнер'")
                db.execSQL("ALTER TABLE careers ADD COLUMN agentTier INTEGER NOT NULL DEFAULT 1")
                db.execSQL("ALTER TABLE careers ADD COLUMN contractBuyoutClause INTEGER NOT NULL DEFAULT 1500")
                db.execSQL("ALTER TABLE careers ADD COLUMN contractObligation TEXT NOT NULL DEFAULT 'Минимум 2 тренировки и 1 медиа-активность в неделю'")
                db.execSQL("ALTER TABLE careers ADD COLUMN selectedMapVetoId TEXT NOT NULL DEFAULT ''")
                db.execSQL("ALTER TABLE careers ADD COLUMN vetoCompletedWeek INTEGER NOT NULL DEFAULT 0")
                db.execSQL("ALTER TABLE careers ADD COLUMN prepCompletedMask INTEGER NOT NULL DEFAULT 0")
                db.execSQL("ALTER TABLE careers ADD COLUMN currentEventType TEXT NOT NULL DEFAULT 'REGIONAL'")
                db.execSQL("ALTER TABLE careers ADD COLUMN dailyLogCsv TEXT NOT NULL DEFAULT ''")
            }
        }

        fun getInstance(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "procircuit26_career.db"
                )
                    .addMigrations(MIGRATION_1_2, MIGRATION_2_3, MIGRATION_3_4)
                    .build()
                INSTANCE = instance
                instance
            }
        }
    }
}
