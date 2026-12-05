package com.stefan.neonarena.game.model

import kotlin.math.abs

/**
 * Defines the runner's moves and the windows in which they can change a tackle.
 * Both Juke directions use one cooldown.
 *
 * @author Stefan Bayne
 * @since 2026-12-05
 */
enum class RunnerMove(
    internal val windupSeconds: Double,
    internal val strikeSeconds: Double,
    internal val recoverySeconds: Double,
    internal val travelDp: Float,
    internal val pushYards: Float,
    internal val chainLimit: Int,
) {
    JukeLeft(0.04, 0.16, 0.16, 80f, 1.5f, 1),
    JukeRight(0.04, 0.16, 0.16, 80f, 1.5f, 1),
    Spin(0.07, 0.18, 0.22, 64f, 2.5f, 2),
    Truck(0.09, 0.20, 0.26, 96f, 4f, 3),
    ;

    internal val cooldownKey get() = if (this == JukeRight) JukeLeft else this
    internal val strikeEnd get() = windupSeconds + strikeSeconds
    internal val duration get() = strikeEnd + recoverySeconds

    internal fun heading(steering: FieldVector): FieldVector = when (this) {
        JukeLeft -> FieldVector(-1f, 0f)
        JukeRight -> FieldVector(1f, 0f)
        Spin -> {
            val distance = steering.getDistance()
            if (distance.isFinite() && distance > 0f) steering / distance else FieldVector(0f, -1f)
        }
        Truck -> FieldVector(0f, -1f)
    }

    /** Contact is measured from the runner's center to the defender at impact. */
    internal fun pushDirection(contact: FieldVector): FieldVector? = when (this) {
        Truck -> if (contact.y < 0f && abs(contact.x) <= -contact.y) FieldVector(0f, -1f) else null
        Spin, JukeLeft, JukeRight -> {
            if (contact.x == 0f || abs(contact.x) < abs(contact.y) * 0.7f) null
            else FieldVector(if (contact.x < 0f) -1f else 1f, 0f)
        }
    }
}
