package com.stefan.neonarena.ui.arena

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size

/**
 * Captures the field and scoreboard values for a single rendered frame.
 *
 * @author Stefan Bayne
 * @since 2026-12-05
 */
data class ArenaUiState(
    val player: PlayerUi?,
    val defenders: List<PlayerUi>,
    val yardsToGoal: Int,
    val isRunning: Boolean,
    val outcome: Outcome?,
    val fieldSize: Size,
    val endZoneHeight: Float,
    val cameraOffsetY: Float,
    val runnerHeading: Float = 0f,
    val activeMove: RunnerMoveUi? = null,
    val moveProgress: Float = 0f,
    val defenderKnockbackProgress: Map<Int, Float> = emptyMap(),
    val lastUsedMove: RunnerMoveUi? = null,
) {
    enum class Outcome { Tackled, Touchdown }

    data class PlayerUi(val position: Offset, val radius: Float)
}
