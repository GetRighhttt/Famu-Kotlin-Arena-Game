package com.stefan.floridaclassic.game.physics

import com.stefan.floridaclassic.game.model.FieldVector
import com.stefan.floridaclassic.game.model.FieldSize
import com.stefan.floridaclassic.game.model.Player
import kotlin.math.abs
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

/**
 * Checks pursuit direction, frame-rate consistency, and arrival without overshoot.
 *
 * @author Stefan Bayne
 * @since 2026-11-27
 */
class DefenderMovementTest {
    private val arena = FieldSize(1000f, 1000f)
    private val defender = Player(FieldVector(100f, 100f), radius = 18f)

    @Test
    fun diagonalPursuitUsesUnitDirectionAndConstantSpeed() {
        val moved = defender.chasing(FieldVector(400f, 500f), 100f, 0.5f, arena)
        assertEquals(FieldVector(130f, 140f), moved.position)
    }

    @Test
    fun arrivalStopsAtTheTargetInsteadOfOvershooting() {
        val target = FieldVector(103f, 104f)
        val moved = defender.chasing(target, 140f, 0.05f, arena)
        assertEquals(target, moved.position)
        assertEquals(moved, moved.chasing(target, 140f, 0.05f, arena))
    }

    @Test
    fun identicalCentersStayFiniteAndStationary() {
        assertEquals(defender, defender.chasing(defender.position, 140f, 0.05f, arena))
    }

    @Test
    fun changingTheTargetChangesThePursuitDirection() {
        val right = defender.chasing(FieldVector(500f, 100f), 100f, 0.1f, arena)
        val down = right.chasing(FieldVector(110f, 500f), 100f, 0.1f, arena)
        assertEquals(FieldVector(110f, 110f), down.position)
    }

    @Test
    fun thirtyAndOneHundredTwentyUpdatesTravelTheSameDistance() {
        fun simulate(frames: Int): Player {
            var result = defender
            repeat(frames) { result = result.chasing(FieldVector(900f, 100f), 140f, 1f / frames, arena) }
            return result
        }
        assertTrue(abs(simulate(30).position.x - 240f) < 0.01f)
        assertTrue(abs(simulate(120).position.x - 240f) < 0.01f)
    }

    @Test
    fun pursuitStillRespectsTheArenaBoundary() {
        assertEquals(FieldVector(18f, 100f), defender.chasing(FieldVector(-100f, 100f), 200f, 1f, arena).position)
    }
}
