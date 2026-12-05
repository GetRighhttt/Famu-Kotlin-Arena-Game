package com.stefan.neonarena.game.state

import com.stefan.neonarena.game.model.FieldSize
import com.stefan.neonarena.game.model.FieldVector
import com.stefan.neonarena.game.model.Player
import com.stefan.neonarena.game.physics.firstContactFraction
import com.stefan.neonarena.game.physics.movedBy

/**
 * Tracks pushes from one move through the defenders they reach. Each struck
 * defender briefly stumbles, and only moving defenders can pass on a push.
 *
 * @author Stefan Bayne
 * @since 2026-12-05
 */
internal class DefenderKnockbacks {
    private val pushes = mutableMapOf<Int, Push>()

    val indices: Set<Int> get() = pushes.keys.toSet()
    fun progress(index: Int): Float? = pushes[index]?.let { (it.elapsed / it.travel).coerceIn(0f, 1f) }
    val hasPushes: Boolean get() = pushes.isNotEmpty()

    operator fun contains(index: Int): Boolean = index in pushes

    fun start(index: Int, direction: FieldVector, distance: Float, chainLimit: Int) {
        val chain = Chain(chainLimit)
        add(index, direction, distance, travel = 0.32f, chain = chain)
    }

    fun move(index: Int, defender: Player, seconds: Float, field: FieldSize): Player? {
        val push = pushes[index] ?: return null
        val from = (push.elapsed / push.travel).coerceIn(0f, 1f)
        val to = ((push.elapsed + seconds) / push.travel).coerceIn(0f, 1f)
        val delta = (1f - from) * (1f - from) - (1f - to) * (1f - to)
        return defender.movedBy(push.direction * (push.distance * delta), 1f, field)
    }

    /** Stop a step at the end of a push or a stumble so contact uses the right state. */
    fun untilBoundary(): Float = pushes.values.minOfOrNull { push ->
        val next = if (push.elapsed < push.travel) push.travel else push.travel + stumbleSeconds
        next - push.elapsed
    } ?: Float.POSITIVE_INFINITY

    fun advance(seconds: Float) {
        for (push in pushes.values) push.elapsed += seconds
        pushes.entries.removeAll { (_, push) -> push.elapsed >= push.travel + stumbleSeconds }
    }

    /**
     * Sweep the relative paths of both circles. The inward part of the source's
     * movement determines how much of its push passes across the contact normal.
     */
    fun firstTransfer(before: List<Player>, after: List<Player>, arena: FieldSize): Transfer? {
        var first: Transfer? = null
        for (sourceIndex in before.indices) {
            val push = pushes[sourceIndex] ?: continue
            if (push.sent || push.chain.visited.size >= push.chain.limit) continue
            val source = before[sourceIndex]
            val movement = after[sourceIndex].position - source.position
            val travel = movement.getDistance()
            if (travel == 0f) continue
            for (targetIndex in before.indices) {
                if (targetIndex in push.chain.visited || targetIndex in pushes) continue
                val target = before[targetIndex]
                val relativeStart = target.position - source.position
                val relativeEnd = after[targetIndex].position - after[sourceIndex].position
                val radii = source.radiusIn(arena) + target.radiusIn(arena)
                val fraction = firstContactFraction(relativeStart, relativeEnd, radii) ?: continue
                if (first != null && fraction >= first.fraction) continue
                val separation = relativeStart + (relativeEnd - relativeStart) * fraction
                val length = separation.getDistance()
                if (length == 0f) continue
                val normal = separation / length
                val inward = (movement.x * normal.x + movement.y * normal.y) / travel
                if (inward <= 0f) continue
                // Circles already touching can transfer only while closing relative to each other.
                val approach = relativeStart - relativeEnd
                if (approach.x * normal.x + approach.y * normal.y <= 0f) continue
                first = Transfer(sourceIndex, targetIndex, fraction, normal, inward.coerceAtMost(1f))
            }
        }
        return first
    }

    fun transfer(impact: Transfer) {
        val source = pushes[impact.source] ?: return
        source.sent = true
        add(impact.target, impact.normal, source.distance * 0.5f * impact.inward, travel = 0.26f, chain = source.chain)
    }

    fun clear() {
        pushes.clear()
    }

    private fun add(index: Int, direction: FieldVector, distance: Float, travel: Float, chain: Chain) {
        chain.visited += index
        pushes[index] = Push(direction, distance, travel, chain)
    }

    data class Transfer(val source: Int, val target: Int, val fraction: Float, val normal: FieldVector, val inward: Float)

    private class Chain(val limit: Int, val visited: MutableSet<Int> = mutableSetOf())

    private class Push(
        val direction: FieldVector,
        val distance: Float,
        val travel: Float,
        val chain: Chain,
        var elapsed: Float = 0f,
        var sent: Boolean = false,
    )

    private companion object {
        const val stumbleSeconds = 0.055f
    }
}
