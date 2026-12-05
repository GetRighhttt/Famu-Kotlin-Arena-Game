package com.stefan.floridaclassic

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.key
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.dp
import com.stefan.floridaclassic.game.model.DriveDifficulty
import com.stefan.floridaclassic.game.input.KeyboardState
import com.stefan.floridaclassic.game.input.TouchState
import com.stefan.floridaclassic.game.input.keyboardControls
import com.stefan.floridaclassic.game.loop.GameLoop
import com.stefan.floridaclassic.ui.arena.ArenaViewModel
import com.stefan.floridaclassic.ui.arena.RunnerMoveUi
import com.stefan.floridaclassic.ui.arena.Arena
import com.stefan.floridaclassic.ui.kickoff.KickoffScreen
import com.stefan.floridaclassic.ui.kickoff.DriveHomeScreen
import com.stefan.floridaclassic.ui.kickoff.PlaybookScreen

private enum class GameScreen { Kickoff, Playbook, Home, Drive }

/**
 * Connects input, frame timing, and arena state for the runner and chasing defenders.
 * Screen-specific dp values become pixels here before entering game calculations.
 *
 * @author Stefan Bayne
 * @since 2026-11-27
 */
@Composable
fun App(useKeyboardHints: Boolean = false) {
    var screen by rememberSaveable { mutableStateOf(GameScreen.Kickoff) }
    var difficulty by rememberSaveable { mutableStateOf(DriveDifficulty.Easy) }
    var playbookReturn by rememberSaveable { mutableStateOf(GameScreen.Kickoff) }
    val goHome = { screen = GameScreen.Home }
    // The arena and its frame clock enter composition together when a drive starts.
    when (screen) {
        GameScreen.Kickoff -> KickoffScreen(
            onPlay = goHome,
            onPlaybook = {
                playbookReturn = GameScreen.Kickoff
                screen = GameScreen.Playbook
            },
        )
        GameScreen.Playbook -> PlaybookScreen(
            useKeyboardHints = useKeyboardHints,
            backLabel = if (playbookReturn == GameScreen.Home) "Home" else "Title screen",
            onBack = { screen = playbookReturn },
            onFinish = goHome,
        )
        GameScreen.Home -> DriveHomeScreen(
            difficulty = difficulty,
            onDifficultyChange = { difficulty = it },
            onPlaybook = {
                playbookReturn = GameScreen.Home
                screen = GameScreen.Playbook
            },
            onStart = { screen = GameScreen.Drive },
        )
        GameScreen.Drive -> key(difficulty) {
            val next = difficulty.next
            Drive(
                difficulty = difficulty,
                onHome = goHome,
                onNext = next?.let { level -> { difficulty = level } },
            )
        }
    }
}

@Composable
private fun Drive(difficulty: DriveDifficulty, onHome: () -> Unit, onNext: (() -> Unit)?) {
    val playerRadius = with(LocalDensity.current) { 18.dp.toPx() }
    val pixelsPerDp = LocalDensity.current.density
    val runningSpeed = with(LocalDensity.current) { 260.dp.toPx() }
    val scrollSpeed = with(LocalDensity.current) { 32.dp.toPx() }
    val defenderSpeed = with(LocalDensity.current) { difficulty.defenderSpeedDp.dp.toPx() }
    val viewModel = remember(playerRadius, runningSpeed, defenderSpeed, scrollSpeed) {
        ArenaViewModel(playerRadius, runningSpeed, defenderSpeed, scrollSpeed, difficulty)
    }
    val keyboardState = remember { KeyboardState() }
    val touchDeadZone = with(LocalDensity.current) { 8.dp.toPx() }
    val touchState = remember(touchDeadZone, pixelsPerDp) { TouchState(touchDeadZone, pixelsPerDp) }
    val activateMove: (RunnerMoveUi) -> Unit = { move ->
        val heading = if (touchState.isDragging || !keyboardState.hasSteeringInput) {
            touchState.direction()
        } else keyboardState.direction()
        viewModel.activateMove(move, heading)
    }

    val state = viewModel.uiState
    val playing = state.isRunning
    GameLoop(running = playing) { elapsedSeconds ->
        val direction = when {
            touchState.isDragging -> touchState.direction()
            keyboardState.hasSteeringInput -> {
                touchState.cancelFling()
                keyboardState.direction()
            }
            else -> touchState.steeringForFrame(elapsedSeconds)
        }
        viewModel.tick(direction, elapsedSeconds)
    }

    // Recreate measurement callbacks if display density creates a new arena state.
    key(viewModel) {
        Arena(
            state = state,
            touchState = touchState,
            modifier = if (playing) Modifier.keyboardControls(keyboardState, activateMove) else Modifier,
            onRestart = {
                keyboardState.clear()
                touchState.clear()
                viewModel.restart()
            },
            onMove = activateMove,
            onHome = onHome,
            onNextDifficulty = onNext,
            onArenaSizeChanged = viewModel::resize,
            onTap = { position, _ -> viewModel.tap(position) },
        )
    }
}
