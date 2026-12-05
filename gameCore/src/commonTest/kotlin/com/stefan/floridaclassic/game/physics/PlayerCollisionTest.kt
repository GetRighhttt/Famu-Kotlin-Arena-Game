package com.stefan.floridaclassic.game.physics

import com.stefan.floridaclassic.game.model.FieldVector
import com.stefan.floridaclassic.game.model.FieldSize
import com.stefan.floridaclassic.game.model.Player
import kotlin.test.Test
import kotlin.test.assertFalse
import kotlin.test.assertTrue

/**
 * Checks circle contact at exact boundaries and with arena-adjusted visible radii.
 *
 * @author Stefan Bayne
 * @since 2026-11-27
 */
class PlayerCollisionTest {
    private val arena = FieldSize(1000f, 1000f)
    private val runner = Player(FieldVector(100f, 100f), 18f)

    @Test
    fun exactContactCountsAsATackleButAGapDoesNot() {
        assertTrue(runner.touches(Player(FieldVector(136f, 100f), 18f), arena))
        assertFalse(runner.touches(Player(FieldVector(136.1f, 100f), 18f), arena))
    }

    @Test
    fun diagonalDistanceUsesBothCoordinates() {
        val player = Player(FieldVector(100f, 100f), 20f)
        assertTrue(player.touches(Player(FieldVector(124f, 132f), 20f), arena))
        assertFalse(player.touches(Player(FieldVector(130f, 140f), 20f), arena))
    }

    @Test
    fun overlapAndIdenticalCentersCountAsContact() {
        assertTrue(runner.touches(Player(FieldVector(110f, 100f), 10f), arena))
        assertTrue(runner.touches(runner, arena))
    }

    @Test
    fun smallArenaUsesTheVisibleRadii() {
        val small = FieldSize(100f, 10f)
        assertFalse(Player(FieldVector(10f, 5f), 18f).touches(Player(FieldVector(25f, 5f), 18f), small))
    }
}
