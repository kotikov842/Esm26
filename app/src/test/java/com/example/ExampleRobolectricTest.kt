package com.example

import android.content.ComponentName
import android.content.Context
import android.content.pm.ActivityInfo
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.example.data.local.AppDatabase
import com.example.data.model.CareerDifficulty
import com.example.data.model.PlayStyle
import com.example.data.model.PlayerRole
import com.example.data.repository.CareerRepository
import com.example.data.roster.RosterDatabaseLoader
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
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
    fun `externalized cs2_rosters json loads all 12 real cs2 organizations with players and coaches`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val snapshot = RosterDatabaseLoader.loadSync(context)

        assertTrue("Expected at least 16 teams (12 real + 4 starter)", snapshot.teams.size >= 16)
        assertEquals("2026-12-12", snapshot.databaseUpdatedAt)

        val expectedOrgs = listOf(
            "Team Spirit", "NAVI", "Team Vitality", "FURIA",
            "MOUZ", "Team Falcons", "G2 Esports", "FaZe Clan",
            "The MongolZ", "Aurora", "BetBoom Team", "Virtus.pro"
        )
        val loadedNames = snapshot.teams.map { it.name }.toSet()
        expectedOrgs.forEach { orgName ->
            assertTrue("Missing expected CS2 organization: $orgName", orgName in loadedNames)
        }

        snapshot.teams.forEach { team ->
            assertEquals("Team ${team.name} should have 5 players", 5, team.players.size)
            assertTrue("Team ${team.name} should have a coach", team.coachName.isNotBlank())
        }
    }

    @Test
    fun `room repository creates career, generates 8-team bracket, and restores backups cleanly`() = runBlocking {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val db = Room.inMemoryDatabaseBuilder(context, AppDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        try {
            val repo = CareerRepository(context, db.careerDao())
            val careerId = repo.createNewCareer(
                nickname = "vortex",
                fullName = "Алексей Громов",
                country = "Россия",
                age = 17,
                avatarIndex = 1,
                role = PlayerRole.RIFLER,
                playStyle = PlayStyle.AGGRESSIVE,
                startLevel = 2,
                difficulty = CareerDifficulty.PRO
            )

            val created = repo.getCareer(careerId)
            assertNotNull("Career should be saved in Room", created)
            assertEquals("vortex", created!!.nickname)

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
}
