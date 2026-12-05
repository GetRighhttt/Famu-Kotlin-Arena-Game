package com.stefan.floridaclassic.ui.arena

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.text.rememberTextMeasurer
import com.stefan.floridaclassic.ui.arena.ArenaUiState.Outcome
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.toSize
import com.stefan.floridaclassic.resources.Res
import com.stefan.floridaclassic.resources.end_zone_rattler
import org.jetbrains.compose.resources.imageResource
import com.stefan.floridaclassic.game.input.TouchState
import com.stefan.floridaclassic.game.input.touchControls
import com.stefan.floridaclassic.game.rendering.drawDefender
import com.stefan.floridaclassic.game.rendering.drawFootballField
import com.stefan.floridaclassic.game.rendering.drawPlayer
import com.stefan.floridaclassic.ui.theme.GameColors
import com.stefan.floridaclassic.resources.field_completed
import com.stefan.floridaclassic.resources.field_description
import com.stefan.floridaclassic.resources.field_steering
import com.stefan.floridaclassic.resources.field_stopped
import org.jetbrains.compose.resources.pluralStringResource
import org.jetbrains.compose.resources.stringResource
import com.stefan.floridaclassic.game.rendering.footballFieldLettering

/**
 * Translates world drawings through the camera and overlays a stopped-run result.
 * Field gestures are enabled only during a running round.
 *
 * @author Stefan Bayne
 * @since 2026-11-27
 */
@Composable
fun Arena(
    state: ArenaUiState,
    touchState: TouchState,
    onRestart: () -> Unit,
    onArenaSizeChanged: (Size) -> Unit,
    modifier: Modifier = Modifier,
    onMove: ((RunnerMoveUi) -> Unit)? = null,
    onHome: (() -> Unit)? = null,
    onNextDifficulty: (() -> Unit)? = null,
) {
    val textMeasurer = rememberTextMeasurer()
    val endZoneMark = imageResource(Res.drawable.end_zone_rattler)
    val fieldLettering = footballFieldLettering()
    val fieldStatus = stringResource(when (state.outcome) {
        Outcome.Tackled -> Res.string.field_stopped
        Outcome.Touchdown -> Res.string.field_completed
        null -> Res.string.field_steering
    })
    val fieldDescription = pluralStringResource(
        Res.plurals.field_description, state.defenders.size, state.defenders.size, fieldStatus,
    )
    val tackle = remember(state.outcome) { Animatable(0f) }
    LaunchedEffect(state.outcome) {
        if (state.outcome == Outcome.Tackled) tackle.animateTo(1f, tween(durationMillis = 220))
    }
    Column(
        modifier = modifier.fillMaxSize()
            .background(GameColors.background)
            .safeDrawingPadding()
            .padding(horizontal = 12.dp, vertical = 4.dp),
    ) {
        MatchupStrip()
        Box(Modifier.weight(1f)) {
            Canvas(
                modifier = Modifier.fillMaxSize()
                    .border(1.dp, GameColors.rail)
                    .clipToBounds()
                    .onSizeChanged { onArenaSizeChanged(it.toSize()) }
                    .then(if (state.isRunning) Modifier.touchControls(touchState) else Modifier)
                    .semantics {
                        contentDescription = fieldDescription
                    },
            ) {
                translate(top = -state.cameraOffsetY) {
                    drawFootballField(
                        state.fieldSize, state.endZoneHeight, textMeasurer, fieldLettering,
                        visibleTop = state.cameraOffsetY, endZoneMark = endZoneMark,
                    )
                    state.defenders.forEachIndexed { index, defender ->
                        drawDefender(
                            defender,
                            state.player?.position,
                            knockback = state.defenderKnockbacks[index],
                        )
                    }
                    state.player?.let { player ->
                        drawPlayer(
                            player,
                            move = state.activeMove,
                            facingDegrees = state.runnerHeading,
                            moveProgress = state.moveProgress,
                            tackleProgress = if (state.outcome == Outcome.Tackled) tackle.value else null,
                        )
                    }
                }
            }
            val outcome = state.outcome
            if (outcome != null && (outcome != Outcome.Tackled || tackle.value == 1f)) {
                Box(
                    modifier = Modifier.fillMaxSize().background(Color.Black.copy(alpha = 0.48f)).padding(16.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    RunResultOverlay(outcome, state.yardsToGoal, onRestart, onHome, onNextDifficulty)
                }
            }
        }
        if (onMove != null) {
            RunnerMoveControls(
                activeMove = state.activeMove,
                lastUsedMove = state.lastUsedMove,
                enabled = state.isRunning,
                onMove = onMove,
                modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
            )
        }
        DriveStrip(state.yardsToGoal, state.defenders.size, state.difficultyLabel)
    }
}
