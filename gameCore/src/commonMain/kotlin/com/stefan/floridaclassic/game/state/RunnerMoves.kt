package com.stefan.floridaclassic.game.state

import com.stefan.floridaclassic.game.model.ActiveRunnerMove
import com.stefan.floridaclassic.game.model.FieldVector
import com.stefan.floridaclassic.game.model.RunnerMove

/**
 * Runs one move at a time. Recovering returns control to the next move input
 * as soon as the current animation and its contact window have finished.
 *
 * @author Stefan Bayne
 * @since 2026-12-05
 */
internal class RunnerMoves {
    private var now = 0.0
    private var move: RunnerMove? = null
    private var startedAt = 0.0
    private var hitUsed = false
    private var heading = FieldVector.Zero

    val isActive: Boolean get() = move != null

    val active: ActiveRunnerMove?
        get() = move?.let { ActiveRunnerMove(it, ((now - startedAt) / it.duration).toFloat().coerceIn(0f, 1f)) }

    val strike: RunnerMove?
        get() = move?.takeIf { now + epsilon >= startedAt + it.windupSeconds && now + epsilon < startedAt + it.strikeEnd }

    fun canPush(): Boolean = !hitUsed

    fun spendHit() {
        hitUsed = true
    }

    fun tryStart(request: RunnerMove, facing: FieldVector): Boolean {
        if (move != null) return false
        move = request
        startedAt = now
        heading = request.heading(facing)
        hitUsed = false
        return true
    }

    /**
     * Subtract the distance already traveled from the distance at the end of
     * this step. Summing these differences gives the same burst at any frame rate.
     */
    fun displacement(steering: FieldVector, speed: Float, seconds: Double, pixelsPerDp: Float): FieldVector {
        val current = strike ?: return steering * (speed * seconds.toFloat())
        val elapsed = now - startedAt - current.windupSeconds
        val from = (elapsed / current.strikeSeconds).coerceIn(0.0, 1.0)
        val to = ((elapsed + seconds) / current.strikeSeconds).coerceIn(0.0, 1.0)
        val fraction = ((1.0 - from) * (1.0 - from) - (1.0 - to) * (1.0 - to)).toFloat()
        val along = steering.x * heading.x + steering.y * heading.y
        val across = steering - heading * along
        val acrossLength = across.getDistance()
        val correction = if (acrossLength > 1f) across / acrossLength else across
        return heading * (fraction * current.travelDp * pixelsPerDp) +
            correction * (0.2f * speed * seconds.toFloat())
    }

    /** A long frame still checks the start and end of the contact window. */
    fun untilBoundary(): Double {
        val current = move ?: return Double.POSITIVE_INFINITY
        val elapsed = now - startedAt
        val boundary = when {
            elapsed + epsilon < current.windupSeconds -> current.windupSeconds
            elapsed + epsilon < current.strikeEnd -> current.strikeEnd
            else -> current.duration
        }
        return (boundary - elapsed).coerceAtLeast(epsilon)
    }

    fun advance(seconds: Double) {
        now += seconds
        val current = move ?: return
        if (now + epsilon >= startedAt + current.duration) move = null
    }

    fun reset() {
        now = 0.0
        move = null
        heading = FieldVector.Zero
        hitUsed = false
    }

    private companion object {
        const val epsilon = 0.000001
    }
}
