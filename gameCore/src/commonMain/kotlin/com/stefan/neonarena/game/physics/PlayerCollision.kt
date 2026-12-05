package com.stefan.neonarena.game.physics

import com.stefan.neonarena.game.model.FieldSize
import com.stefan.neonarena.game.model.Player

/**
 * Checks whether two visible player circles touch or overlap inside the arena.
 * Squared distance avoids a square root; equality counts as first contact.
 *
 * @author Stefan Bayne
 * @since 2026-11-27
 */
fun Player.touches(other: Player, arenaSize: FieldSize): Boolean {
    val combinedRadius = radiusIn(arenaSize) + other.radiusIn(arenaSize)
    return (position - other.position).getDistanceSquared() <= combinedRadius * combinedRadius
}
