package com.stefan.neonarena.ui.arena

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalWindowInfo
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.stefan.neonarena.ui.theme.GameColors
import kotlin.math.ceil

/**
 * Shows move availability beside the field. The game engine owns the active
 * move and cooldowns, so touch and keyboard follow the same rules.
 *
 * @author Stefan Bayne
 * @since 2026-12-05
 */
@Composable
internal fun RunnerMoveControls(
    activeMove: RunnerMoveUi?,
    cooldownSeconds: (RunnerMoveUi) -> Float,
    enabled: Boolean,
    onMove: (RunnerMoveUi) -> Unit,
    modifier: Modifier = Modifier,
) {
    BoxWithConstraints(modifier, contentAlignment = Alignment.CenterEnd) {
        val windowHeight = with(LocalDensity.current) { LocalWindowInfo.current.containerSize.height.toDp() }
        val largeText = LocalDensity.current.fontScale >= 1.35f
        val shortWindow = maxHeight < 120.dp || windowHeight > 0.dp && windowHeight < 440.dp

        val button: @Composable (RunnerMoveUi, Modifier) -> Unit = { move, buttonModifier ->
            MoveButton(move, activeMove, cooldownSeconds(move), enabled, onMove, buttonModifier)
        }

        when {
            maxWidth < 232.dp || largeText && maxWidth < 400.dp -> {
                Column(Modifier.widthIn(max = 340.dp).fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    MoveRow(RunnerMoveUi.JukeLeft, RunnerMoveUi.JukeRight, button)
                    MoveRow(RunnerMoveUi.Spin, RunnerMoveUi.Truck, button)
                }
            }
            shortWindow || maxWidth < 270.dp || largeText -> {
                Row(Modifier.widthIn(max = 500.dp).fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    button(RunnerMoveUi.JukeLeft, Modifier.weight(1f))
                    button(RunnerMoveUi.Spin, Modifier.weight(1f))
                    button(RunnerMoveUi.Truck, Modifier.weight(1f))
                    button(RunnerMoveUi.JukeRight, Modifier.weight(1f))
                }
            }
            else -> {
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                    button(RunnerMoveUi.JukeLeft, Modifier.width(84.dp))
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        button(RunnerMoveUi.Spin, Modifier.width(84.dp))
                        button(RunnerMoveUi.Truck, Modifier.width(84.dp))
                    }
                    button(RunnerMoveUi.JukeRight, Modifier.width(84.dp))
                }
            }
        }
    }
}

@Composable
private fun MoveRow(
    first: RunnerMoveUi,
    second: RunnerMoveUi,
    button: @Composable (RunnerMoveUi, Modifier) -> Unit,
) {
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
        button(first, Modifier.weight(1f))
        button(second, Modifier.weight(1f))
    }
}

@Composable
private fun MoveButton(
    move: RunnerMoveUi,
    activeMove: RunnerMoveUi?,
    remaining: Float,
    enabled: Boolean,
    onMove: (RunnerMoveUi) -> Unit,
    modifier: Modifier,
) {
    val active = move == activeMove
    val ready = enabled && activeMove == null && remaining <= 0f
    val secondsLeft = ceil(remaining).toInt()
    val label = when (move) {
        RunnerMoveUi.JukeLeft -> "Juke ←"
        RunnerMoveUi.JukeRight -> "Juke →"
        RunnerMoveUi.Spin -> "Spin"
        RunnerMoveUi.Truck -> "Truck"
    }
    val spokenLabel = when (move) {
        RunnerMoveUi.JukeLeft -> "Juke left"
        RunnerMoveUi.JukeRight -> "Juke right"
        RunnerMoveUi.Spin -> "Spin"
        RunnerMoveUi.Truck -> "Truck"
    }
    val status = when {
        !enabled -> "Locked"
        active -> "Active"
        remaining > 0f -> "${secondsLeft}s"
        ready -> "Ready"
        else -> "Wait"
    }
    val spokenStatus = when {
        !enabled -> "Unavailable outside a drive"
        active -> "Active"
        remaining > 0f && secondsLeft == 1 -> "Ready in one second"
        remaining > 0f -> "Ready in $secondsLeft seconds"
        ready -> "Ready"
        else -> "Available after the current move"
    }
    val shape = RoundedCornerShape(12.dp)
    val labelColor = if (active) GameColors.background else GameColors.cream
    val statusColor = when {
        active -> GameColors.background
        ready -> GameColors.famuOrange
        else -> GameColors.fieldLine
    }

    Column(
        modifier = modifier
            .defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
            .clip(shape)
            .background(if (active) GameColors.famuOrange else GameColors.background)
            .border(1.dp, if (active || ready) GameColors.famuOrange else GameColors.rail, shape)
            .semantics {
                contentDescription = spokenLabel
                stateDescription = spokenStatus
            }
            .clickable(enabled = ready, role = Role.Button, onClick = { onMove(move) })
            .padding(horizontal = 4.dp, vertical = 4.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        BasicText(
            label, Modifier.clearAndSetSemantics { },
            style = TextStyle(color = labelColor, fontSize = 12.sp, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center),
        )
        BasicText(
            status, Modifier.clearAndSetSemantics { },
            style = TextStyle(color = statusColor, fontSize = 11.sp, fontWeight = FontWeight.Medium, textAlign = TextAlign.Center),
        )
    }
}
