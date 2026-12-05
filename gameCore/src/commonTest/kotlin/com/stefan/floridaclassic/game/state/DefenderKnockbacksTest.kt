package com.stefan.floridaclassic.game.state

import com.stefan.floridaclassic.game.model.FieldSize
import com.stefan.floridaclassic.game.model.FieldVector
import com.stefan.floridaclassic.game.model.Player
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertNull

/**
 * Uses controlled defender layouts to check how a hit can travel through a crowd.
 *
 * @author Stefan Bayne
 * @since 2026-12-05
 */
class DefenderKnockbacksTest {
    private val field = FieldSize(1000f, 1000f)

    @Test
    fun extraSpeedAddsTheSameGlideDistanceAtDifferentFrameRates() {
        for (framesPerSecond in listOf(30, 60, 120)) {
            val pushes = DefenderKnockbacks()
            var defender = player(100f)
            pushes.start(0, FieldVector(1f, 0f), distance = 80f, chainLimit = 1, extraInitialSpeed = 600f)
            val step = 1f / framesPerSecond
            repeat(framesPerSecond) {
                defender = pushes.move(0, defender, step, field) ?: defender
                pushes.advance(step)
            }
            assertEquals(276f, defender.position.x, absoluteTolerance = 0.001f)
        }
    }

    @Test
    fun straightChainTransfersTwiceAndUnaffectedDefendersStayPut() {
        val pushes = DefenderKnockbacks()
        val start = listOf(player(100f), player(150f), player(198f), player(240f), player(145f, 400f))
        var players = start
        pushes.start(0, FieldVector(1f, 0f), distance = 80f, chainLimit = 3)

        repeat(120) {
            val step = 1f / 240f
            val after = positionsAfter(pushes, players, step)
            val impact = pushes.firstTransfer(players, after, field)
            players = after
            pushes.advance(step)
            if (impact != null) pushes.transfer(impact)
        }

        assertEquals(180f, players[0].position.x, absoluteTolerance = 0.01f)
        assertEquals(190f, players[1].position.x, absoluteTolerance = 0.01f)
        assertEquals(218f, players[2].position.x, absoluteTolerance = 0.01f)
        assertEquals(start[3], players[3])
        assertEquals(start[4], players[4])
    }

    @Test
    fun sweepStopsAtWallAndDoesNotTransferWhileCirclesSeparate() {
        val pushes = DefenderKnockbacks()
        val nearWall = listOf(player(982f), player(946f))
        pushes.start(0, FieldVector(1f, 0f), distance = 80f, chainLimit = 3)
        assertNull(pushes.firstTransfer(nearWall, positionsAfter(pushes, nearWall, 0.2f), field))

        val touching = listOf(player(146f), player(110f))
        assertNull(pushes.firstTransfer(touching, positionsAfter(pushes, touching, 0.1f), field))
    }

    @Test
    fun earliestContactWinsEvenWhenSpawnedLater() {
        val pushes = DefenderKnockbacks()
        val before = listOf(player(100f), player(190f), player(156f))
        pushes.start(0, FieldVector(1f, 0f), distance = 100f, chainLimit = 3)
        val impact = assertNotNull(pushes.firstTransfer(before, positionsAfter(pushes, before, 0.25f), field))
        assertEquals(2, impact.target)
    }

    private fun player(x: Float, y: Float = 300f) = Player(FieldVector(x, y), radius = 18f)

    private fun positionsAfter(pushes: DefenderKnockbacks, players: List<Player>, seconds: Float) =
        players.mapIndexed { index, defender -> pushes.move(index, defender, seconds, field) ?: defender }
}
