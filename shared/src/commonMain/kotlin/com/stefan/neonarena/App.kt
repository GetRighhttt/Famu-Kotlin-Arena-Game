package com.stefan.neonarena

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
import com.stefan.neonarena.game.input.KeyboardState
import com.stefan.neonarena.game.input.TouchState
import com.stefan.neonarena.game.input.keyboardControls
import com.stefan.neonarena.game.loop.GameLoop
import com.stefan.neonarena.game.state.ArenaState
import com.stefan.neonarena.ui.arena.Arena
import com.stefan.neonarena.ui.kickoff.KickoffScreen
import com.stefan.neonarena.ui.kickoff.PlaybookScreen

private enum class GameScreen { Kickoff, Playbook, Drive }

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
    val startDrive = { screen = GameScreen.Drive }
    // The arena and its frame clock enter composition together when a drive starts.
    when (screen) {
        GameScreen.Kickoff -> KickoffScreen(
            onPlay = startDrive,
            onPlaybook = { screen = GameScreen.Playbook },
        )
        GameScreen.Playbook -> PlaybookScreen(
            useKeyboardHints = useKeyboardHints,
            onTitle = { screen = GameScreen.Kickoff },
            onStart = startDrive,
        )
        GameScreen.Drive -> Drive()
    }
}

@Composable
private fun Drive() {
    val playerRadius = with(LocalDensity.current) { 18.dp.toPx() }
    val runningSpeed = with(LocalDensity.current) { 240.dp.toPx() }
    val scrollSpeed = with(LocalDensity.current) { 32.dp.toPx() }
    val defenderSpeed = with(LocalDensity.current) { 140.dp.toPx() }
    val arenaState = remember(playerRadius) { ArenaState(playerRadius) }
    val keyboardState = remember { KeyboardState() }
    val touchDeadZone = with(LocalDensity.current) { 8.dp.toPx() }
    val touchState = remember(touchDeadZone) { TouchState(touchDeadZone) }

    val playing = arenaState.isRunning
    GameLoop(running = playing) { elapsedSeconds ->
        val direction = if (touchState.isDragging) touchState.direction() else keyboardState.direction()
        arenaState.update(direction, runningSpeed, defenderSpeed, elapsedSeconds, scrollSpeed)
    }

    // Recreate measurement callbacks if display density creates a new arena state.
    key(arenaState) {
        Arena(
            player = arenaState.player,
            defenders = arenaState.defenders,
            yardsRemaining = arenaState.yardsRemaining,
            touchState = touchState,
            isRunning = playing,
            status = arenaState.status,
            camera = arenaState.camera,
            modifier = if (playing) Modifier.keyboardControls(keyboardState) else Modifier,
            onRestart = {
                keyboardState.clear()
                touchState.clear()
                arenaState.restart()
            },
            onArenaSizeChanged = arenaState::resize,
            onTap = { position, _ -> arenaState.movePlayerTo(arenaState.camera.screenToWorld(position)) },
        )
    }
}
