package com.stefan.floridaclassic.ui.kickoff

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.BasicText
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.backhandler.BackHandler
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.PathMeasure
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.geometry.lerp
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.stefan.floridaclassic.ui.arena.ArenaUiState.PlayerUi
import com.stefan.floridaclassic.game.rendering.drawDefender
import com.stefan.floridaclassic.game.rendering.drawPlayer
import com.stefan.floridaclassic.ui.theme.GameColors
import kotlin.math.PI
import kotlin.math.atan2
import kotlin.math.sin

private enum class PlaybookPage(val title: String) {
    Runner("Carry the ball"),
    Defense("Dodge the Wildcats"),
    Goal("Cross the goal line"),
}

/**
 * Takes over the screen while the player reads the controls. Back returns to
 * the previous lesson or the screen that opened the playbook.
 */
@OptIn(ExperimentalComposeUiApi::class)
@Composable
internal fun PlaybookScreen(
    useKeyboardHints: Boolean,
    backLabel: String,
    onBack: () -> Unit,
    onFinish: () -> Unit,
) {
    var index by rememberSaveable { mutableIntStateOf(0) }
    val pages = PlaybookPage.entries
    val page = pages[index]
    val goBack: () -> Unit = { if (index > 0) index-- else onBack() }
    BackHandler(onBack = goBack)

    BoxWithConstraints(
        Modifier.fillMaxSize().background(GameColors.background).safeDrawingPadding(),
    ) {
        val landscape = maxWidth > maxHeight && maxWidth >= 520.dp
        val diagramHeight = maxHeight * 0.47f
        Column(Modifier.fillMaxSize()) {
            Row(
                Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                BasicText(
                    "PLAYBOOK   ${index + 1} / ${pages.size}",
                    style = TextStyle(color = GameColors.cream, fontSize = 13.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.sp),
                )
                KickoffButton("Skip intro", onFinish, primary = false)
            }
            Row(Modifier.fillMaxWidth().height(4.dp).background(GameColors.rail)) {
                repeat(pages.size) { step ->
                    Spacer(Modifier.weight(1f).fillMaxHeight().background(
                        if (step <= index) GameColors.famuOrange else GameColors.rail,
                    ))
                    if (step < pages.lastIndex) Spacer(Modifier.width(3.dp).fillMaxHeight().background(GameColors.background))
                }
            }
            if (landscape) {
                Row(Modifier.fillMaxWidth().weight(1f)) {
                    PlayDiagram(page, Modifier.weight(1.3f).fillMaxHeight())
                    PageInstructions(page, useKeyboardHints, Modifier.weight(1f).fillMaxHeight())
                }
            } else {
                PlayDiagram(page, Modifier.fillMaxWidth().height(diagramHeight))
                PageInstructions(page, useKeyboardHints, Modifier.fillMaxWidth().weight(1f))
            }
            Row(
                Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 12.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                KickoffButton(if (index == 0) backLabel else "Back", goBack, primary = false)
                KickoffButton(
                    if (page == PlaybookPage.Goal) "Choose difficulty" else "Next",
                    { if (page == PlaybookPage.Goal) onFinish() else index++ },
                    Modifier.weight(1f),
                )
            }
        }
    }
}

@Composable
private fun PageInstructions(page: PlaybookPage, useKeyboardHints: Boolean, modifier: Modifier) {
    val instruction = when (page) {
        PlaybookPage.Runner -> if (useKeyboardHints) {
            "You're FAMU in orange. Use WASD or the arrow keys to steer as the field scrolls."
        } else {
            "You're FAMU in orange. Drag and hold to steer as the field scrolls. Lift your finger to stop steering."
        }
        PlaybookPage.Defense -> "The Wildcats chase once you pass your own 1-yard line. Your difficulty sets how often more defenders join. One tackle ends the drive."
        PlaybookPage.Goal -> "When the Rattlers end zone comes into view, run across the goal line for a touchdown."
    }
    key(page) {
        Column(
            modifier.verticalScroll(rememberScrollState()).padding(horizontal = 24.dp, vertical = 20.dp)
                .semantics { liveRegion = LiveRegionMode.Polite },
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            BasicText(
                page.title, modifier = Modifier.semantics { heading() },
                style = TextStyle(color = GameColors.cream, fontSize = 32.sp, fontWeight = FontWeight.Black, fontStyle = FontStyle.Italic),
            )
            BasicText(instruction, style = TextStyle(color = GameColors.fieldLine, fontSize = 18.sp, lineHeight = 25.sp))
        }
    }
}

/**
 * Places the uniforms and route in fractions of the diagram's size. The same play
 * fits above the instructions in portrait and beside them in landscape.
 */
@Composable
private fun PlayDiagram(page: PlaybookPage, modifier: Modifier) {
    val progress = remember(page) { Animatable(0f) }
    LaunchedEffect(progress) {
        progress.animateTo(1f, tween(durationMillis = 2600, delayMillis = 180, easing = LinearEasing))
    }
    Canvas(modifier.background(GameColors.arenaSurface).clipToBounds()) {
        val band = size.height / 4f
        val chalk = GameColors.fieldLine.copy(alpha = 0.4f)
        for (row in 0 until 4) {
            val y = row * band
            if (row % 2 == 0) drawRect(GameColors.turfBand, Offset(0f, y), Size(size.width, band))
            drawLine(chalk, Offset(0f, y), Offset(size.width, y), 1.dp.toPx())
            for (lane in listOf(0.19f, 0.81f)) {
                val mark = Offset(size.width * lane, y + band * 0.5f)
                drawLine(chalk, mark, mark + Offset(8.dp.toPx(), 0f), 1.dp.toPx())
            }
        }

        val goal = page == PlaybookPage.Goal
        val start = Offset(size.width * 0.40f, size.height * 0.77f)
        val finish = Offset(size.width * (if (goal) 0.52f else 0.63f), size.height * (if (goal) 0.15f else 0.2f))
        if (goal) {
            drawRect(GameColors.famuGreen, size = Size(size.width, band))
            drawLine(GameColors.famuOrange, Offset(0f, band), Offset(size.width, band), 3.dp.toPx())
            val x = size.width * 0.72f
            val post = minOf(18.dp.toPx(), band * 0.32f)
            val y = band * 0.65f
            val gold = GameColors.bcuGold
            drawLine(gold, Offset(x - post, y), Offset(x + post, y), 3.dp.toPx())
            for (upright in listOf(x - post, x + post)) {
                drawLine(gold, Offset(upright, y), Offset(upright, y - post), 3.dp.toPx())
            }
            drawLine(gold, Offset(x, y), Offset(x, band), 3.dp.toPx())
        }

        val route = Path().apply {
            moveTo(start.x, start.y)
            cubicTo(start.x, size.height * 0.48f, finish.x, size.height * 0.52f, finish.x, finish.y)
        }
        drawPath(route, GameColors.cream, style = Stroke(
            width = 3.dp.toPx(), cap = StrokeCap.Round,
            pathEffect = PathEffect.dashPathEffect(floatArrayOf(6.dp.toPx(), 7.dp.toPx())),
        ))
        val tip = 7.dp.toPx()
        drawLine(GameColors.cream, finish, finish + Offset(-tip, tip), 3.dp.toPx(), StrokeCap.Round)
        drawLine(GameColors.cream, finish, finish + Offset(tip, tip), 3.dp.toPx(), StrokeCap.Round)
        val radius = minOf(48.dp.toPx(), size.minDimension * 0.16f)
        val measure = PathMeasure().apply { setPath(route, forceClosed = false) }
        val fraction = progress.value
        val distance = measure.length * fraction
        val runner = measure.getPosition(distance)
        val tangent = measure.getTangent(distance)
        val heading = (atan2(tangent.x, -tangent.y) * 180.0 / PI).toFloat()
        val stride = sin(fraction * 14f * PI.toFloat())
        drawCircle(GameColors.famuOrange, radius * 1.13f, runner, style = Stroke(width = 2.dp.toPx()))
        drawPlayer(PlayerUi(runner, radius), facingDegrees = heading, stride = stride)
        if (page == PlaybookPage.Defense) {
            for ((index, lane) in listOf(0.24f, 0.79f).withIndex()) {
                val approach = lerp(
                    Offset(size.width * lane, size.height * 0.32f),
                    Offset(size.width * (if (index == 0) 0.46f else 0.69f), size.height * (if (index == 0) 0.61f else 0.44f)),
                    fraction,
                )
                drawDefender(PlayerUi(approach, radius), runner, stride = if (index == 0) stride else -stride)
            }
        }
    }
}
