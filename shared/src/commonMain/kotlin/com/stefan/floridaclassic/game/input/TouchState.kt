package com.stefan.floridaclassic.game.input

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.geometry.Offset

/**
 * Converts a held drag or released fling into steering for the game loop.
 * Drag direction comes from displacement. Fling direction and strength come
 * from release velocity. A slow release outside the dead zone coasts briefly
 * in the drag direction. Both fade with simulation time.
 *
 * @author Stefan Bayne
 * @since 2026-11-27
 */
class TouchState(private val deadZone: Float, private val pixelsPerDp: Float = 1f) {
    var isDragging by mutableStateOf(false)
        private set
    private var anchor = Offset.Zero
    private var displacement by mutableStateOf(Offset.Zero)
    private var fling = Offset.Zero
    private var flingSeconds = 0f
    private var releaseDuration = flingDuration

    fun start(position: Offset) {
        cancelFling()
        anchor = position
        displacement = Offset.Zero
        isDragging = true
    }

    fun dragTo(position: Offset) {
        if (isDragging) displacement = position - anchor
    }

    fun release(velocity: Offset) {
        if (!isDragging) return
        val dragDirection = direction()
        clear()
        val speed = velocity.getDistance()
        if (speed.isFinite() && speed >= 420f * pixelsPerDp) {
            val speedDp = speed / pixelsPerDp
            val strength = 0.8f + 0.8f * ((speedDp - 420f) / (1200f - 420f)).coerceIn(0f, 1f)
            fling = velocity / speed * strength
            releaseDuration = flingDuration
        } else if (dragDirection != Offset.Zero) {
            fling = dragDirection * 0.3f
            releaseDuration = coastDuration
        } else {
            return
        }
        flingSeconds = releaseDuration
    }

    fun clear() {
        isDragging = false
        displacement = Offset.Zero
        cancelFling()
    }

    fun cancelFling() {
        fling = Offset.Zero
        flingSeconds = 0f
    }

    /** Reads the current heading without spending any fling time. */
    fun direction(): Offset {
        if (!isDragging) return fling * (flingSeconds / releaseDuration)
        val distance = displacement.getDistance()
        return if (distance <= deadZone || distance == 0f) Offset.Zero else displacement / distance
    }

    /**
     * Average both ends of the linear decay over the frame. If the fling runs
     * out mid-frame, the remaining time has zero steering.
     */
    fun steeringForFrame(elapsedSeconds: Float): Offset {
        if (isDragging || elapsedSeconds <= 0f || flingSeconds == 0f) return direction()
        val used = minOf(elapsedSeconds, flingSeconds)
        val after = flingSeconds - used
        val frameStrength = (flingSeconds + after) / (2f * releaseDuration) * (used / elapsedSeconds)
        val steering = fling * frameStrength
        flingSeconds = after
        if (after == 0f) cancelFling()
        return steering
    }

    private companion object {
        const val flingDuration = 0.44f
        const val coastDuration = 0.16f
    }
}
