package com.stefan.floridaclassic.game.input

import androidx.compose.ui.geometry.Offset
import kotlin.math.abs
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

/**
 * Checks drag direction, dead-zone behavior, and clearing touch input.
 *
 * @author Stefan Bayne
 * @since 2026-11-27
 */
class TouchStateTest {
    @Test
    fun directionUsesDisplacementFromTheStartingPoint() {
        val state = TouchState(deadZone = 8f)
        state.start(Offset(200f, 300f))
        state.dragTo(Offset(200f, 280f))
        assertEquals(Offset(0f, -1f), state.direction())
    }

    @Test
    fun movementInsideOrOnTheDeadZoneStaysStill() {
        val state = TouchState(deadZone = 8f)
        state.start(Offset(100f, 100f))
        assertTrue(state.isDragging)
        assertEquals(Offset.Zero, state.direction())
        state.dragTo(Offset(108f, 100f))
        assertEquals(Offset.Zero, state.direction())
        state.dragTo(Offset(109f, 100f))
        assertEquals(Offset(1f, 0f), state.direction())
        state.dragTo(Offset(102f, 100f))
        assertEquals(Offset.Zero, state.direction())
    }

    @Test
    fun fartherDragsKeepTheSameSpeedAndDiagonalLengthIsOne() {
        val state = TouchState(deadZone = 8f)
        state.start(Offset.Zero)
        state.dragTo(Offset(30f, -40f))
        val first = state.direction()
        assertTrue(abs(first.x - 0.6f) < 0.0001f)
        assertTrue(abs(first.y + 0.8f) < 0.0001f)
        assertTrue(abs(first.getDistance() - 1f) < 0.0001f)
        state.dragTo(Offset(300f, -400f))
        assertEquals(first, state.direction())
    }

    @Test
    fun holdingTheSameDisplacementKeepsTheDirectionActive() {
        val state = TouchState(deadZone = 8f)
        state.start(Offset(100f, 100f))
        state.dragTo(Offset(80f, 100f))
        repeat(60) { assertEquals(Offset(-1f, 0f), state.direction()) }
    }

    @Test
    fun clearingStopsMovementAndIgnoresLateDragUpdates() {
        val state = TouchState(deadZone = 8f)
        state.start(Offset.Zero)
        state.dragTo(Offset(20f, 0f))
        state.clear()
        state.dragTo(Offset(40f, 0f))
        assertFalse(state.isDragging)
        assertEquals(Offset.Zero, state.direction())
    }

    @Test
    fun eachNewDragUsesItsOwnStartingPoint() {
        val state = TouchState(deadZone = 8f)
        state.start(Offset.Zero)
        state.dragTo(Offset(100f, 0f))
        state.clear()
        state.start(Offset(500f, 400f))
        state.dragTo(Offset(500f, 430f))
        assertEquals(Offset(0f, 1f), state.direction())
    }

    @Test
    fun fastReleaseKeepsMovingAndFadesOut() {
        val state = TouchState(deadZone = 8f)
        state.start(Offset.Zero)
        state.release(Offset(1200f, 0f))

        assertFalse(state.isDragging)
        assertEquals(1.6f, state.direction().x, absoluteTolerance = 0.0001f)
        assertEquals(1.2f, state.steeringForFrame(0.22f).x, absoluteTolerance = 0.0001f)
        assertEquals(0.4f, state.steeringForFrame(0.22f).x, absoluteTolerance = 0.0001f)
        assertEquals(Offset.Zero, state.direction())
    }

    @Test
    fun releaseInTheDeadZoneStopsAndNewTouchCancelsMomentum() {
        val state = TouchState(deadZone = 8f, pixelsPerDp = 2f)
        state.start(Offset.Zero)
        state.release(Offset(830f, 0f))
        assertEquals(Offset.Zero, state.direction())

        state.start(Offset.Zero)
        state.release(Offset(0f, 2400f))
        assertTrue(state.direction().y > 0f)

        state.start(Offset(10f, 10f))
        assertEquals(Offset.Zero, state.direction())
    }

    @Test
    fun aSlowReleaseCoastsInTheDragDirectionBeforeStopping() {
        val state = TouchState(deadZone = 8f)
        state.start(Offset.Zero)
        state.dragTo(Offset(-20f, 0f))
        state.release(Offset.Zero)

        assertEquals(-0.3f, state.direction().x, absoluteTolerance = 0.0001f)
        assertEquals(-0.15f, state.steeringForFrame(0.16f).x, absoluteTolerance = 0.0001f)
        assertEquals(Offset.Zero, state.direction())
    }

    @Test
    fun flingCoversTheSameDistanceWithUnevenFrameSizes() {
        fun total(vararg frames: Float): Float {
            val state = TouchState(deadZone = 8f)
            state.start(Offset.Zero)
            state.release(Offset(-1500f, 0f))
            return frames.map { dt -> state.steeringForFrame(dt).x * dt }.sum()
        }

        assertEquals(-0.352f, total(0.46f), absoluteTolerance = 0.0001f)
        assertEquals(total(0.46f), total(0.04f, 0.07f, 0.06f, 0.29f), absoluteTolerance = 0.0001f)
    }

    @Test
    fun oneMoveEventCanFlingUnlessTheFingerWaitedBeforeRelease() {
        val tracker = FlingVelocityTracker()
        tracker.addSample(0L, Offset.Zero)
        tracker.addSample(40L, Offset(40f, 0f))

        assertEquals(Offset(1000f, 0f), tracker.velocityAtRelease(48L))
        assertEquals(Offset.Zero, tracker.velocityAtRelease(100L))
    }

    @Test
    fun aQuickFlickCanFollowAnOlderStationarySample() {
        val tracker = FlingVelocityTracker()
        tracker.addSample(0L, Offset.Zero)
        tracker.addSample(550L, Offset(40f, 0f))
        tracker.addSample(580L, Offset(70f, 0f))

        assertTrue(tracker.velocityAtRelease(585L).x >= 420f)
    }
}
