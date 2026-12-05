package com.stefan.floridaclassic.game.state

import com.stefan.floridaclassic.game.model.FieldVector
import com.stefan.floridaclassic.game.model.FieldSize
import com.stefan.floridaclassic.game.model.RunStatus
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertTrue

/**
 * Checks arena initialization, resize behavior, and runner/defender update ownership.
 *
 * @author Stefan Bayne
 * @since 2026-11-27
 */
class ArenaStateTest {
    @Test
    fun emptyMeasurementWaitsUntilTheFieldHasSpace() {
        val state = ArenaState(18f, fieldScreens = 1f)
        state.resize(FieldSize.Zero)
        state.update(FieldVector(1f, 0f), 240f, 140f, 0.05f)
        assertFalse(state.isReady)
        state.resize(FieldSize(1000f, 1000f))
        assertTrue(state.isReady)
        assertEquals(FieldVector(500f, 940f), state.player?.position)
        assertEquals(FieldVector(500f, 150f), state.defenders.firstOrNull()?.position)
    }

    @Test
    fun tappingMovesOnlyTheRunnerAndConstrainsItsPosition() {
        val state = ArenaState(18f, fieldScreens = 1f)
        state.resize(FieldSize(1000f, 1000f))
        val defender = state.defenders.firstOrNull()
        state.movePlayerTo(FieldVector(-20f, 1100f))
        assertEquals(FieldVector(18f, 982f), state.player?.position)
        assertEquals(defender, state.defenders.firstOrNull())
    }

    @Test
    fun defenseStartsPastTheOneYardLineAndKeepsChasingAfterARetreat() {
        val state = ArenaState(18f, fieldScreens = 1f, defenderStartYards = 1f)
        state.resize(FieldSize(1000f, 1000f))
        val kickoff = state.defenders.single().position
        val line = state.camera.worldYAtYardsToGoal(99f)
        state.movePlayerTo(FieldVector(500f, line + 18f))
        state.update(FieldVector.Zero, 0f, 140f, 10f)
        assertEquals(kickoff, state.defenders.single().position)

        state.movePlayerTo(FieldVector(500f, line + 28f))
        state.update(FieldVector(0f, -1f), 20f, 140f, 1f)
        assertEquals(kickoff.y + 70f, state.defenders.single().position.y, absoluteTolerance = 0.001f)
        state.movePlayerTo(FieldVector(500f, line + 28f))
        state.update(FieldVector.Zero, 0f, 140f, 0.1f)
        assertEquals(kickoff.y + 84f, state.defenders.single().position.y, absoluteTolerance = 0.001f)

        state.restart()
        state.update(FieldVector.Zero, 0f, 140f, 10f)
        assertEquals(kickoff, state.defenders.single().position)
    }

    @Test
    fun defenderChasesTheRunnersUpdatedPosition() {
        val state = ArenaState(18f, fieldScreens = 1f)
        state.resize(FieldSize(1000f, 1000f))
        state.update(FieldVector(1f, 0f), 240f, 140f, 0.05f)
        assertEquals(FieldVector(512f, 940f), state.player?.position)
        val defender = assertNotNull(state.defenders.firstOrNull())
        assertTrue(defender.position.x > 500f)
        assertTrue(defender.position.y > 150f)
    }

    @Test
    fun defenderMovesEvenWhenRunnerInputIsIdle() {
        val state = ArenaState(18f, fieldScreens = 1f)
        state.resize(FieldSize(1000f, 1000f))
        state.update(FieldVector.Zero, 240f, 140f, 0.05f)
        assertEquals(FieldVector(500f, 940f), state.player?.position)
        assertEquals(FieldVector(500f, 157f), state.defenders.firstOrNull()?.position)
    }

    @Test
    fun resizingConstrainsBothPlayersRatherThanRespawningThem() {
        val state = ArenaState(18f, fieldScreens = 1f)
        state.resize(FieldSize(1000f, 1000f))
        state.resize(FieldSize(200f, 100f))
        assertEquals(FieldVector(182f, 82f), state.player?.position)
        assertEquals(FieldVector(182f, 82f), state.defenders.firstOrNull()?.position)
        state.resize(FieldSize(1000f, 1000f))
        assertEquals(FieldVector(182f, 82f), state.player?.position)
        assertEquals(FieldVector(182f, 82f), state.defenders.firstOrNull()?.position)
    }

    @Test
    fun tappingIntoTheDefenderTacklesImmediately() {
        val state = ArenaState(18f, fieldScreens = 1f)
        state.resize(FieldSize(1000f, 1000f))
        state.movePlayerTo(assertNotNull(state.defenders.firstOrNull()).position)
        assertEquals(RunStatus.Tackled, state.status)
        assertFalse(state.isRunning)
    }

    @Test
    fun defenderContactEndsTheRunDuringAFrameUpdate() {
        val state = ArenaState(18f, fieldScreens = 1f)
        state.resize(FieldSize(1000f, 1000f))
        state.movePlayerTo(FieldVector(500f, 190f))
        assertEquals(RunStatus.Running, state.status)
        state.update(FieldVector.Zero, 240f, 140f, 0.05f)
        assertEquals(RunStatus.Tackled, state.status)
    }

    @Test
    fun runnerContactIsCheckedBeforeDefenderMovement() {
        val state = ArenaState(18f, fieldScreens = 1f)
        state.resize(FieldSize(1000f, 1000f))
        state.movePlayerTo(FieldVector(500f, 190f))
        state.update(FieldVector(0f, -1f), 240f, 140f, 0.05f)
        assertEquals(RunStatus.Tackled, state.status)
        assertEquals(FieldVector(500f, 150f), state.defenders.firstOrNull()?.position)
    }

    @Test
    fun tackledRunIgnoresUpdatesAndTapMovement() {
        val state = ArenaState(18f, fieldScreens = 1f)
        state.resize(FieldSize(1000f, 1000f))
        state.movePlayerTo(assertNotNull(state.defenders.firstOrNull()).position)
        val runner = state.player
        val defender = state.defenders.firstOrNull()
        state.movePlayerTo(FieldVector(900f, 900f))
        state.update(FieldVector(1f, 0f), 240f, 140f, 0.05f)
        assertEquals(runner, state.player)
        assertEquals(defender, state.defenders.firstOrNull())
    }

    @Test
    fun restartResetsPositionsAndAllowsMovementAgain() {
        val state = ArenaState(18f, fieldScreens = 1f)
        state.resize(FieldSize(1000f, 1000f))
        state.movePlayerTo(assertNotNull(state.defenders.firstOrNull()).position)
        state.restart()
        assertEquals(RunStatus.Running, state.status)
        assertTrue(state.isRunning)
        assertEquals(FieldVector(500f, 940f), state.player?.position)
        assertEquals(FieldVector(500f, 150f), state.defenders.firstOrNull()?.position)
        state.update(FieldVector(1f, 0f), 240f, 140f, 0.05f)
        assertEquals(FieldVector(512f, 940f), state.player?.position)
    }

    @Test
    fun resizingPlayersIntoContactAlsoEndsTheRun() {
        val state = ArenaState(18f, fieldScreens = 1f)
        state.resize(FieldSize(1000f, 1000f))
        state.resize(FieldSize(40f, 40f))
        assertEquals(RunStatus.Tackled, state.status)
    }
}
