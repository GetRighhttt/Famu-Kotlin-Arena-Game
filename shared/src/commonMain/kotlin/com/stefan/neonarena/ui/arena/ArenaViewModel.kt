package com.stefan.neonarena.ui.arena

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import com.stefan.neonarena.game.model.FieldSize
import com.stefan.neonarena.game.model.FieldVector
import com.stefan.neonarena.game.model.Player
import com.stefan.neonarena.game.model.RunStatus
import com.stefan.neonarena.game.model.RunnerMove
import com.stefan.neonarena.game.state.ArenaState
import kotlin.math.ceil

/**
 * Applies drive actions to the Kotlin engine and publishes a new render snapshot.
 * The renderer supplies clock ticks and converts screen dp values to pixels.
 *
 * @author Stefan Bayne
 * @since 2026-12-05
 */
internal class ArenaViewModel(
    playerRadius: Float,
    private val runningSpeed: Float,
    private val defenderSpeed: Float,
    private val scrollSpeed: Float,
) {
    private val arena = ArenaState(playerRadius)

    var uiState by mutableStateOf(arena.toArenaUiState())
        private set

    fun resize(bounds: Size) {
        arena.resize(FieldSize(bounds.width, bounds.height))
        uiState = arena.toArenaUiState()
    }

    fun tap(position: Offset) {
        arena.movePlayerTo(arena.camera.screenToWorld(FieldVector(position.x, position.y)))
        uiState = arena.toArenaUiState()
    }

    fun activateMove(move: RunnerMoveUi, steering: Offset) {
        if (arena.tryMove(move.toDomain(), FieldVector(steering.x, steering.y))) uiState = arena.toArenaUiState()
    }

    fun restart() {
        arena.restart()
        uiState = arena.toArenaUiState()
    }

    fun tick(direction: Offset, elapsedSeconds: Float) {
        arena.update(FieldVector(direction.x, direction.y), runningSpeed, defenderSpeed, elapsedSeconds, scrollSpeed)
        uiState = arena.toArenaUiState()
    }
}

/** Copies the mutable camera and game state into the values needed for one frame. */
fun ArenaState.toArenaUiState(): ArenaUiState = ArenaUiState(
    player = player?.toPlayerUi(),
    defenders = defenders.map { it.toPlayerUi() },
    // Round up so the scoreboard shows one yard until the runner crosses the line.
    yardsToGoal = ceil(yardsRemaining).toInt(),
    isRunning = isRunning,
    outcome = when (status) {
        RunStatus.Running -> null
        RunStatus.Tackled -> ArenaUiState.Outcome.Tackled
        RunStatus.Touchdown -> ArenaUiState.Outcome.Touchdown
    },
    fieldSize = Size(camera.fieldSize.width, camera.fieldSize.height),
    endZoneHeight = camera.endZoneHeight,
    cameraOffsetY = camera.offsetY,
    activeMove = activeMove?.move?.toUi(),
    moveProgress = activeMove?.progress ?: 0f,
    moveCooldowns = RunnerMoveUi.entries.associateWith { moveCooldownSeconds(it.toDomain()) },
    defenderKnockbackProgress = knockedBackDefenderIndices.associateWith { knockbackProgress(it) ?: 0f },
)

private fun Player.toPlayerUi() = ArenaUiState.PlayerUi(Offset(position.x, position.y), radius)

private fun RunnerMoveUi.toDomain(): RunnerMove = when (this) {
    RunnerMoveUi.JukeLeft -> RunnerMove.JukeLeft
    RunnerMoveUi.JukeRight -> RunnerMove.JukeRight
    RunnerMoveUi.Spin -> RunnerMove.Spin
    RunnerMoveUi.Truck -> RunnerMove.Truck
}

private fun RunnerMove.toUi(): RunnerMoveUi = when (this) {
    RunnerMove.JukeLeft -> RunnerMoveUi.JukeLeft
    RunnerMove.JukeRight -> RunnerMoveUi.JukeRight
    RunnerMove.Spin -> RunnerMoveUi.Spin
    RunnerMove.Truck -> RunnerMoveUi.Truck
}
