package com.stefan.floridaclassic.game.model


/**
 * Holds player geometry in pixels and constrains its center to the arena.
 *
 * @author Stefan Bayne
 * @since 2026-11-27
 */
data class Player(
    val position: FieldVector,
    val radius: Float,
) {
    // A very small window can be narrower than the player's diameter.
    fun radiusIn(arenaSize: FieldSize): Float =
        minOf(radius, arenaSize.minDimension / 2f).coerceAtLeast(0f)

    /**
     * Keep the center at least one visible radius from every edge.
     * copy creates a new Player value while keeping the original position available.
     */
    fun constrainedTo(arenaSize: FieldSize): Player {
        val visibleRadius = radiusIn(arenaSize)
        return copy(
            position = FieldVector(
                x = position.x.coerceIn(visibleRadius, arenaSize.width - visibleRadius),
                y = position.y.coerceIn(visibleRadius, arenaSize.height - visibleRadius),
            ),
        )
    }
}
