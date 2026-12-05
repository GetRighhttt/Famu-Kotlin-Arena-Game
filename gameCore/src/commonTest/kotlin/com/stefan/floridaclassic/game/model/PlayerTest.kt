package com.stefan.floridaclassic.game.model

import kotlin.test.Test
import kotlin.test.assertEquals

/**
 * Checks player bounds for normal, resized, and undersized arenas.
 *
 * @author Stefan Bayne
 * @since 2026-11-27
 */
class PlayerTest {
    private val arena = FieldSize(200f, 100f)

    @Test
    fun interiorPositionStaysTheSame() {
        val player = Player(FieldVector(50f, 60f), radius = 18f)
        assertEquals(player, player.constrainedTo(arena))
    }

    @Test
    fun eachCornerLeavesRoomForTheRadius() {
        val cases = listOf(
            FieldVector(-10f, -10f) to FieldVector(18f, 18f),
            FieldVector(210f, -10f) to FieldVector(182f, 18f),
            FieldVector(-10f, 110f) to FieldVector(18f, 82f),
            FieldVector(210f, 110f) to FieldVector(182f, 82f),
        )
        cases.forEach { (requested, expected) ->
            assertEquals(expected, Player(requested, 18f).constrainedTo(arena).position)
        }
    }

    @Test
    fun shrinkingTheArenaMovesThePlayerInside() {
        val player = Player(FieldVector(182f, 82f), radius = 18f)
        assertEquals(FieldVector(62f, 42f), player.constrainedTo(FieldSize(80f, 60f)).position)
    }

    @Test
    fun narrowArenaReducesVisibleRadiusWithoutChangingPlayerRadius() {
        val bounds = FieldSize(20f, 10f)
        val player = Player(FieldVector(200f, 100f), radius = 18f).constrainedTo(bounds)
        assertEquals(FieldVector(15f, 5f), player.position)
        assertEquals(5f, player.radiusIn(bounds))
        assertEquals(18f, player.radius)
        assertEquals(18f, player.radiusIn(arena))
    }

    @Test
    fun emptyArenaHasZeroVisibleRadiusAndPosition() {
        val player = Player(FieldVector(50f, 60f), radius = 18f).constrainedTo(FieldSize.Zero)
        assertEquals(FieldVector.Zero, player.position)
        assertEquals(0f, player.radiusIn(FieldSize.Zero))
    }
}
