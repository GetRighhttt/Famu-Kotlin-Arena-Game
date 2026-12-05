package com.stefan.floridaclassic.game.model

/**
 * Holds the dimensions of the visible arena or the full scrolling field.
 *
 * @author Stefan Bayne
 * @since 2026-12-05
 */
data class FieldSize(val width: Float, val height: Float) {
    val minDimension: Float get() = minOf(width, height)

    companion object {
        val Zero = FieldSize(0f, 0f)
    }
}
