package com.example

import com.example.data.local.CareerEntity
import com.example.data.local.LeagueTeamEntity
import com.example.data.local.TeammateEntity
import com.example.data.model.PlayerRole
import com.example.data.model.MatchFormat
import com.example.data.model.TacticalGameplan
import com.example.domain.BuyOption
import com.example.domain.GearBonusCalculator
import com.example.domain.MatchPhase
import com.example.domain.MatchViewMode
import com.example.domain.TacticalMatchEngine
import com.example.engine3d.Arena3DMatchEngine
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ExampleUnitTest {

    private fun sampleCareer(ownedGear: String = "mouse_1,mon_1,pc_1,head_1,kb_1,life_1"): CareerEntity =
        CareerEntity(
            id = 1L,
            nickname = "kestrel",
            fullName = "Максим Орлов",
            country = "Россия",
            age = 18,
            roleName = PlayerRole.AWPER.name,
            archetypeName = "BALANCED",
            teamId = "team_spirit",
            teamName = "Team Spirit",
            teamTag = "SPIRIT",
            teamTierLevel = 4,
            aim = 78,
            reflex = 82,
            crosshairPlacement = 76,
            sprayControl = 72,
            movement = 74,
            gameSense = 80,
            positioning = 79,
            clutch = 77,
            utility = 71,
            communication = 74,
            consistency = 75,
            energy = 90,
            tilt = 10,
            morale = 80,
            form = 82,
            mapMasteryCsv = "mirage:72,inferno:68,nuke:65",
            ownedEquipmentCsv = ownedGear
        )

    private fun sampleTeammates(): List<TeammateEntity> = listOf(
        TeammateEntity(careerId = 1L, nickname = "donk", roleName = "ENTRY", rating = 94, personalityName = "MENTOR"),
        TeammateEntity(careerId = 1L, nickname = "sh1ro", roleName = "AWPER", rating = 89, personalityName = "MENTOR"),
        TeammateEntity(careerId = 1L, nickname = "zont1x", roleName = "SUPPORT", rating = 83, personalityName = "GRINDER"),
        TeammateEntity(careerId = 1L, nickname = "magixx", roleName = "RIFLER", rating = 81, personalityName = "GRINDER")
    )

    private fun sampleOpponent(): LeagueTeamEntity = LeagueTeamEntity(
        careerId = 1L,
        teamId = "navi",
        name = "NAVI",
        tag = "NAVI",
        tierLevel = 4,
        power = 86,
        points = 900,
        wins = 10,
        losses = 3
    )

    @Test
    fun `gear upgrades increase effective aim, reflex, and combat power`() {
        val baseCareer = sampleCareer("mouse_1,mon_1,pc_1,head_1,kb_1,life_1")
        val upgradedCareer = sampleCareer("mouse_3,mon_3,pc_3,head_3,kb_3,life_3")

        val baseBonus = GearBonusCalculator.calculate(baseCareer)
        val upgradedBonus = GearBonusCalculator.calculate(upgradedCareer)

        assertTrue("Upgraded aim bonus should exceed starter", upgradedBonus.aimBonus > baseBonus.aimBonus)
        assertTrue("Upgraded reflex bonus should exceed starter", upgradedBonus.reflexBonus > baseBonus.reflexBonus)
        assertTrue(
            "Effective combat power should rise with pro gear",
            GearBonusCalculator.effectiveCombatPower(upgradedCareer, "mirage") >
                GearBonusCalculator.effectiveCombatPower(baseCareer, "mirage")
        )
    }

    @Test
    fun `fast sim mode completes MR12 match with valid CS2 telemetry`() {
        val match = TacticalMatchEngine.createMatch(
            career = sampleCareer(),
            teammates = sampleTeammates(),
            opponent = sampleOpponent(),
            viewMode = MatchViewMode.FAST_SIM
        )

        assertEquals(MatchPhase.MATCH_COMPLETE, match.phase)
        assertTrue("Winner must reach at least 13 rounds", maxOf(match.playerScore, match.opponentScore) >= 13)
        assertTrue("KAST% must be within 0..100", match.kastPercent in 0f..100f)
        assertTrue("Rating 2.1 must be in valid CS2 range", match.rating21 in 0.35f..2.35f)
        assertTrue("Commentary log must contain simulated rounds", match.commentaryLog.isNotEmpty())
    }

    @Test
    fun `tactical tablet and text broadcast modes progress cleanly to completion`() {
        var tabletMatch = TacticalMatchEngine.createMatch(
            career = sampleCareer(),
            teammates = sampleTeammates(),
            opponent = sampleOpponent(),
            viewMode = MatchViewMode.TACTICAL_TABLET
        )
        assertEquals(MatchPhase.BUY_PHASE, tabletMatch.phase)
        tabletMatch = TacticalMatchEngine.applyBuySelection(tabletMatch, BuyOption.PISTOL_KEVLAR)
        assertEquals(MatchPhase.TACTIC_PHASE, tabletMatch.phase)
        assertTrue("Tactical actions should be populated", tabletMatch.availableTactics.isNotEmpty())

        tabletMatch = TacticalMatchEngine.applyTacticalAction(tabletMatch, tabletMatch.availableTactics.first())
        if (tabletMatch.phase == MatchPhase.MICRO_DECISION) {
            val microChoice = tabletMatch.microSituation!!.choices.first()
            tabletMatch = TacticalMatchEngine.applyMicroChoice(tabletMatch, microChoice)
        }
        assertEquals(1, tabletMatch.roundsCompleted)

        // Switch seamlessly to broadcast stepping and then fast sim
        var broadcastMatch = TacticalMatchEngine.simulateSingleBroadcastRound(
            tabletMatch.copy(viewMode = MatchViewMode.TEXT_BROADCAST)
        )
        assertEquals(2, broadcastMatch.roundsCompleted)
        broadcastMatch = TacticalMatchEngine.fastSimulateToEnd(broadcastMatch)
        assertEquals(MatchPhase.MATCH_COMPLETE, broadcastMatch.phase)
    }

    @Test
    fun `arena 3d match engine spawns 10 players, steps in real time, and completes MR12 with valid stats`() {
        var match3D = Arena3DMatchEngine.createMatch(
            career = sampleCareer(),
            teammates = sampleTeammates(),
            opponentTeam = sampleOpponent(),
            opponentRecord = null,
            myTeamRecord = null,
            format = MatchFormat.BO1,
            gameplan = TacticalGameplan.FAST_EXECUTE
        )

        assertEquals("3D match must spawn exactly 10 players (5v5)", 10, match3D.players.size)
        assertEquals(5, match3D.players.count { it.isAlly })
        assertEquals(5, match3D.players.count { !it.isAlly })
        assertTrue("Arena must contain 3D cover & bombsite geometry", Arena3DMatchEngine.arenaBoxes.size >= 15)

        val initialTimer = match3D.roundTimerSeconds
        repeat(40) {
            match3D = Arena3DMatchEngine.step(match3D, 0.05f)
        }
        assertTrue("Real-time 3D step must advance match clock", match3D.roundTimerSeconds < initialTimer || match3D.bombPlanted || match3D.roundsCompleted > 0)

        val completed = Arena3DMatchEngine.fastSimulateToEnd(match3D)
        assertTrue("Fast sim must finish the 3D match", completed.isMatchComplete)
        assertTrue("Winner must reach at least 13 rounds", maxOf(completed.playerScore, completed.opponentScore) >= 13)
        val user = completed.userPlayer
        val rounds = completed.roundsCompleted.coerceAtLeast(1)
        assertTrue("User Rating 2.1 must be in valid CS2 range", user.rating21(rounds) in 0.35f..2.35f)
        assertTrue("User KAST% must be within 0..100", user.kastPct(rounds) in 0f..100f)
        assertTrue("MVP player must belong to match roster", completed.mvpPlayer in completed.players)
        assertEquals("Round history must match total completed rounds", rounds, completed.roundHistory.size)
    }

    @Test
    fun `3d tactical pause consumes timeout, drops tilt, switches gameplan, and records highlight`() {
        val initial = Arena3DMatchEngine.createMatch(
            career = sampleCareer().copy(tilt = 32, selectedMapVetoId = "inferno", vetoCompletedWeek = 1),
            teammates = sampleTeammates(),
            opponentTeam = sampleOpponent(),
            opponentRecord = null,
            myTeamRecord = null,
            format = MatchFormat.BO3,
            gameplan = TacticalGameplan.DEFAULT_CONTROL,
            selectedMapId = "inferno",
            prepMask = 15
        )
        assertEquals("Inferno", initial.mapName)
        assertEquals(3, initial.timeoutsLeft)
        assertEquals(8, initial.prepBonus)

        val afterTimeout = Arena3DMatchEngine.applyTacticalTimeoutCall(initial, TacticalGameplan.LATE_TACTICAL)
        assertEquals(2, afterTimeout.timeoutsLeft)
        assertEquals(TacticalGameplan.LATE_TACTICAL, afterTimeout.gameplan)
        assertEquals(22, afterTimeout.liveTilt)
        assertEquals(3, afterTimeout.activeTimeoutBoostRounds)
        assertTrue("Timeout must append a key highlight entry", afterTimeout.keyHighlights.isNotEmpty())
    }
}
