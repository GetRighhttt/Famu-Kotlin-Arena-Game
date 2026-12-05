package com.stefan.floridaclassic.game.model

import kotlin.math.abs

/**
 * Defines the runner's moves and the windows in which they can change a tackle.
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
    JukeLeft(0.04, 0.18, 0.16, 100f, 2f, 1),
    JukeRight(0.04, 0.18, 0.16, 100f, 2f, 1),
    Spin(0.07, 0.21, 0.22, 84f, 3f, 2),
    ;

    internal val strikeEnd get() = windupSeconds + strikeSeconds
    internal val duration get() = strikeEnd + recoverySeconds

    internal fun heading(facing: FieldVector): FieldVector = when (this) {
        JukeLeft -> FieldVector(-1f, 0f)
        JukeRight -> FieldVector(1f, 0f)
        Spin -> facing
    }

    /** Contact is measured from the runner's center to the defender at impact. */
    internal fun pushDirection(contact: FieldVector): FieldVector? {
        if (this == Spin) {
            val distance = contact.getDistance()
            return if (distance > 0f) contact / distance else null
        }
        if (contact.x == 0f || abs(contact.x) < abs(contact.y) * 0.7f) return null
        return FieldVector(if (contact.x < 0f) -1f else 1f, 0f)
    }
}
