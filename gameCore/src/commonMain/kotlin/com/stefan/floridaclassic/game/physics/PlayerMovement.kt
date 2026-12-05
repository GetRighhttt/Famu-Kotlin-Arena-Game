package com.stefan.floridaclassic.game.physics

import com.stefan.floridaclassic.game.model.FieldVector
import com.stefan.floridaclassic.game.model.FieldSize
import com.stefan.floridaclassic.game.model.Player

/**
 * Advances a player using velocity in pixels per second and elapsed seconds.
 * The returned player stays inside the arena using the existing radius rules.
 *
 * @author Stefan Bayne
 * @since 2026-11-27
 */
fun Player.movedBy(velocity: FieldVector, elapsedSeconds: Float, arenaSize: FieldSize): Player =
    copy(position = position + velocity * elapsedSeconds).constrainedTo(arenaSize)
