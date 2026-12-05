package com.stefan.floridaclassic.game.model

import kotlin.math.sqrt

/**
 * Represents a position or displacement in the field's two-dimensional space.
 *
 * @author Stefan Bayne
 * @since 2026-12-05
 */
data class FieldVector(val x: Float, val y: Float) {
    operator fun plus(other: FieldVector) = FieldVector(x + other.x, y + other.y)
    operator fun minus(other: FieldVector) = FieldVector(x - other.x, y - other.y)
    operator fun times(factor: Float) = FieldVector(x * factor, y * factor)
    operator fun div(divisor: Float) = FieldVector(x / divisor, y / divisor)

    fun getDistanceSquared(): Float = x * x + y * y
    fun getDistance(): Float = sqrt(getDistanceSquared())

    companion object {
        val Zero = FieldVector(0f, 0f)
    }
}
