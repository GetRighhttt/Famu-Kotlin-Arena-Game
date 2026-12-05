package com.stefan.neonarena.game.state

import com.stefan.neonarena.game.model.ActiveRunnerMove
import com.stefan.neonarena.game.model.FieldVector
import com.stefan.neonarena.game.model.RunnerMove

/**
 * Keeps move phases and cooldowns on the simulation clock. The arena only
 * advances this clock during play, so a paused or stopped drive spends no time.
 *
 * @author Stefan Bayne
 * @since 2026-12-05
 */
internal class RunnerMoves {
    private var now = 0.0
    private val readyAt = DoubleArray(RunnerMove.entries.size)
    private var move: RunnerMove? = null
    private var startedAt = 0.0
    private var hitUsed = false
    private var heading = FieldVector.Zero

    val active: ActiveRunnerMove?
        get() = move?.let { ActiveRunnerMove(it, ((now - startedAt) / it.duration).toFloat().coerceIn(0f, 1f)) }

    val strike: RunnerMove?
        get() = move?.takeIf { now + epsilon >= startedAt + it.windupSeconds && now + epsilon < startedAt + it.strikeEnd }

    fun canPush(): Boolean = !hitUsed

    fun spendHit() {
        hitUsed = true
    }

    fun cooldownSeconds(move: RunnerMove): Float {
        val remaining = readyAt[move.cooldownKey.ordinal] - now
        return if (remaining <= epsilon) 0f else remaining.toFloat()
    }

    fun tryStart(request: RunnerMove, steering: FieldVector): Boolean {
        if (move != null || cooldownSeconds(request) > 0f) return false
        move = request
        startedAt = now
        heading = request.heading(steering)
        hitUsed = false
        readyAt[request.cooldownKey.ordinal] = now + 3.0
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
        readyAt.fill(0.0)
        move = null
        heading = FieldVector.Zero
        hitUsed = false
    }

    private companion object {
        const val epsilon = 0.000001
    }
}
