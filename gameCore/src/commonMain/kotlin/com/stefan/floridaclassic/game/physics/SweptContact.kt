package com.stefan.floridaclassic.game.physics

import com.stefan.floridaclassic.game.model.FieldVector
import kotlin.math.sqrt

/**
 * Finds first contact along a relative motion segment, as a fraction of the
 * step. Solve for where the distance between the two centers equals the sum
 * of their radii. A first contact check prevents a fast move skipping a tackle
 * when the two circles finish the step clear of each other.
 *
 * @author Stefan Bayne
 * @since 2026-12-05
 */
internal fun firstContactFraction(
    start: FieldVector,
    end: FieldVector,
    radius: Float,
): Float? {
    val fromCircle = start.getDistanceSquared() - radius * radius
    if (fromCircle <= 0f) return 0f
    val travel = end - start
    val travelSquared = travel.getDistanceSquared()
    if (travelSquared == 0f) return null
    val projection = start.x * travel.x + start.y * travel.y
    if (projection >= 0f) return null
    val discriminant = projection * projection - travelSquared * fromCircle
    if (discriminant < 0f) return null
    val first = (-projection - sqrt(discriminant)) / travelSquared
    return first.takeIf { it in 0f..1f }
}
