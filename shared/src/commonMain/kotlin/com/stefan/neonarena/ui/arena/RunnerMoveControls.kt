package com.stefan.neonarena.ui.arena

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.GenericShape
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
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

/**
 * Shows move availability beside the field. The game engine owns the active
 * move, so touch and keyboard follow the same rules.
 *
 * @author Stefan Bayne
 * @since 2026-12-05
 */
@Composable
internal fun RunnerMoveControls(
    activeMove: RunnerMoveUi?,
    enabled: Boolean,
    onMove: (RunnerMoveUi) -> Unit,
    modifier: Modifier = Modifier,
) {
    BoxWithConstraints(modifier, contentAlignment = Alignment.Center) {
        val windowHeight = with(LocalDensity.current) { LocalWindowInfo.current.containerSize.height.toDp() }
        val largeText = LocalDensity.current.fontScale >= 1.35f
        val shortWindow = maxHeight < 120.dp || windowHeight > 0.dp && windowHeight < 440.dp

        val button: @Composable (RunnerMoveUi, Modifier) -> Unit = { move, buttonModifier ->
            MoveButton(move, activeMove, enabled, onMove, buttonModifier)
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
    enabled: Boolean,
    onMove: (RunnerMoveUi) -> Unit,
    modifier: Modifier,
) {
    val active = enabled && move == activeMove
    val ready = enabled && activeMove == null
    val label = when (move) {
        RunnerMoveUi.JukeLeft, RunnerMoveUi.JukeRight -> "Juke"
        RunnerMoveUi.Spin -> "Spin"
        RunnerMoveUi.Truck -> "Truck"
    }
    val spokenLabel = when (move) {
        RunnerMoveUi.JukeLeft -> "Juke left"
        RunnerMoveUi.JukeRight -> "Juke right"
        else -> label
    }
    val spokenStatus = when {
        !enabled -> "Unavailable outside a drive"
        active -> "Active"
        ready -> "Ready"
        else -> "Available after the current move"
    }
    val accent = if (move == RunnerMoveUi.Truck) GameColors.famuOrange else GameColors.fieldLine
    val edge = if (ready || active) accent else GameColors.rail
    val ink = when {
        active -> GameColors.background
        ready -> GameColors.cream
        else -> GameColors.fieldLine.copy(alpha = 0.67f)
    }
    val face = when {
        active -> Brush.verticalGradient(listOf(GameColors.bcuGold, GameColors.famuOrange))
        ready -> Brush.verticalGradient(listOf(GameColors.turfBand, GameColors.background))
        else -> Brush.verticalGradient(listOf(GameColors.arenaSurface, GameColors.background))
    }
    val interactions = remember { MutableInteractionSource() }
    val pressed by interactions.collectIsPressedAsState()
    val depressed = pressed || active

    Box(
        modifier = modifier.defaultMinSize(minWidth = 48.dp)
            .semantics {
                contentDescription = spokenLabel
                stateDescription = spokenStatus
            }
            .clickable(
                interactionSource = interactions,
                indication = null,
                enabled = ready,
                role = Role.Button,
                onClick = { onMove(move) },
            )
            .background(edge.copy(alpha = 0.46f), moveButtonShape)
            .padding(top = if (depressed) 3.dp else 0.dp, bottom = if (depressed) 1.dp else 4.dp),
    ) {
        Column(
            modifier = Modifier.fillMaxWidth()
                .defaultMinSize(minHeight = 48.dp)
                .clip(moveButtonShape)
                .background(face)
                .border(1.dp, edge, moveButtonShape)
                .padding(horizontal = 6.dp, vertical = 4.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(1.dp, Alignment.CenterVertically),
        ) {
            MoveGlyph(move, if (ready) accent else ink)
            BasicText(
                label.uppercase(), Modifier.clearAndSetSemantics { },
                style = TextStyle(
                    color = ink, fontSize = 11.sp, fontWeight = FontWeight.Black,
                    letterSpacing = 0.8.sp, textAlign = TextAlign.Center,
                ),
            )
        }
    }
}

private val moveButtonShape = GenericShape { size, _ ->
    val corner = size.minDimension * 0.19f
    moveTo(corner, 0f)
    lineTo(size.width - corner, 0f)
    lineTo(size.width, corner)
    lineTo(size.width, size.height - corner)
    lineTo(size.width - corner, size.height)
    lineTo(corner, size.height)
    lineTo(0f, size.height - corner)
    lineTo(0f, corner)
    close()
}

@Composable
private fun MoveGlyph(move: RunnerMoveUi, ink: Color) {
    Canvas(Modifier.size(17.dp).clearAndSetSemantics { }) {
        val stroke = 1.8.dp.toPx()
        fun mark(x1: Float, y1: Float, x2: Float, y2: Float) {
            drawLine(
                ink, Offset(size.width * x1, size.height * y1), Offset(size.width * x2, size.height * y2),
                stroke, cap = StrokeCap.Round,
            )
        }
        when (move) {
            RunnerMoveUi.JukeLeft, RunnerMoveUi.JukeRight -> {
                val toLeft = move == RunnerMoveUi.JukeLeft
                val tip = if (toLeft) 0.16f else 0.84f
                val stem = if (toLeft) 0.83f else 0.17f
                val bend = if (toLeft) 0.43f else 0.57f
                mark(stem, 0.78f, bend, 0.38f)
                mark(bend, 0.38f, tip, 0.38f)
                mark(tip, 0.38f, bend, 0.14f)
                mark(tip, 0.38f, bend, 0.62f)
            }
            RunnerMoveUi.Spin -> {
                drawArc(
                    ink, startAngle = 34f, sweepAngle = 288f, useCenter = false,
                    topLeft = Offset(size.width * 0.17f, size.height * 0.17f),
                    size = Size(size.width * 0.66f, size.height * 0.66f),
                    style = Stroke(width = stroke, cap = StrokeCap.Round),
                )
                mark(0.76f, 0.30f, 0.76f, 0.10f)
                mark(0.76f, 0.30f, 0.56f, 0.29f)
            }
            RunnerMoveUi.Truck -> {
                mark(0.16f, 0.45f, 0.50f, 0.14f)
                mark(0.50f, 0.14f, 0.84f, 0.45f)
                mark(0.16f, 0.83f, 0.50f, 0.52f)
                mark(0.50f, 0.52f, 0.84f, 0.83f)
            }
        }
    }
}
