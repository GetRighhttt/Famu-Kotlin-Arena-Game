package com.stefan.neonarena.ui.arena

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.BasicText
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.stefan.neonarena.game.model.Player
import com.stefan.neonarena.game.rendering.drawDefender
import com.stefan.neonarena.game.rendering.drawPlayer
import com.stefan.neonarena.ui.theme.GameColors

private enum class PlaybookPage(val title: String) {
    Runner("Carry the ball"),
    Defense("Dodge the Wildcats"),
    Goal("Cross the goal line"),
}

/**
 * Shows one playbook page at a time over the stationary field. Only Skip intro
 * and Start drive release the game clock. The page survives an activity recreation.
 */
@Composable
internal fun PregameDialog(useKeyboardHints: Boolean, onStart: () -> Unit) {
    var index by rememberSaveable { mutableIntStateOf(0) }
    val pages = PlaybookPage.entries
    val page = pages[index]
    Dialog(
        onDismissRequest = { if (index > 0) index-- },
        properties = DialogProperties(dismissOnClickOutside = false, usePlatformDefaultWidth = false),
    ) {
        BoxWithConstraints(
            Modifier.fillMaxSize().safeDrawingPadding().padding(12.dp),
            contentAlignment = Alignment.Center,
        ) {
            val landscape = maxWidth > maxHeight && maxWidth >= 520.dp
            val cardWidth = if (landscape) 740.dp else 460.dp
            val diagramHeight = minOf(210.dp, maxHeight * 0.27f)
            val cardHeight = if (landscape) 376.dp else 552.dp
            Column(
                Modifier.widthIn(max = cardWidth).fillMaxWidth().height(minOf(maxHeight, cardHeight))
                    .clip(RoundedCornerShape(24.dp)).background(GameColors.cream),
            ) {
                Row(
                    Modifier.fillMaxWidth().background(GameColors.background).padding(horizontal = 20.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    BasicText(
                        "PLAYBOOK   ${index + 1} / ${pages.size}",
                        modifier = Modifier.heightIn(min = 48.dp).wrapContentHeight(),
                        style = TextStyle(color = GameColors.cream, fontSize = 13.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.sp),
                    )
                    if (page != PlaybookPage.Goal) PlaybookButton("Skip intro", onStart)
                }
                Row(Modifier.fillMaxWidth().height(4.dp).background(GameColors.rail)) {
                    repeat(pages.size) { step ->
                        Spacer(Modifier.weight(1f).fillMaxHeight().background(
                            if (step <= index) GameColors.famuOrange else GameColors.rail,
                        ))
                        if (step < pages.lastIndex) Spacer(Modifier.width(2.dp))
                    }
                }
                if (landscape) {
                    Row(Modifier.fillMaxWidth().weight(1f)) {
                        PlayDiagram(page, Modifier.weight(0.9f).fillMaxHeight())
                        PageInstructions(page, useKeyboardHints, Modifier.weight(1f).fillMaxHeight())
                    }
                } else {
                    PlayDiagram(page, Modifier.fillMaxWidth().height(diagramHeight))
                    PageInstructions(page, useKeyboardHints, Modifier.fillMaxWidth().weight(1f))
                }
                Row(Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 12.dp), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    if (index > 0) {
                        PlaybookButton("Back", { index-- }, Modifier.background(GameColors.rail, RoundedCornerShape(14.dp)))
                    }
                    PlaybookButton(
                        if (page == PlaybookPage.Goal) "Start drive" else "Next",
                        { if (page == PlaybookPage.Goal) onStart() else index++ },
                        Modifier.weight(1f).background(GameColors.famuOrange, RoundedCornerShape(14.dp)),
                        ink = GameColors.background,
                    )
                }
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
        PlaybookPage.Defense -> "BCU starts with one defender. Another joins every 10 yards you reach. One tackle ends the drive."
        PlaybookPage.Goal -> "When the Rattlers end zone comes into view, run across the goal line for a touchdown."
    }
    key(page) {
        Column(
            modifier.verticalScroll(rememberScrollState()).padding(20.dp)
                .semantics { liveRegion = LiveRegionMode.Polite },
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            BasicText(
                page.title, modifier = Modifier.semantics { heading() },
                style = TextStyle(color = GameColors.background, fontSize = 32.sp, fontWeight = FontWeight.Black, fontStyle = FontStyle.Italic),
            )
            BasicText(instruction, style = TextStyle(color = GameColors.background, fontSize = 18.sp, lineHeight = 25.sp))
        }
    }
}

@Composable
private fun PlaybookButton(label: String, onClick: () -> Unit, modifier: Modifier = Modifier, ink: Color = GameColors.cream) {
    Box(
        modifier.clip(RoundedCornerShape(14.dp)).clickable(role = Role.Button, onClick = onClick)
            .heightIn(min = 48.dp).padding(horizontal = 16.dp, vertical = 6.dp),
        contentAlignment = Alignment.Center,
    ) {
        BasicText(label, style = TextStyle(color = ink, fontSize = 16.sp, fontWeight = FontWeight.Bold))
    }
}

/**
 * Places the uniforms and route in fractions of the diagram's size. The same play
 * fits above the instructions in portrait and beside them in landscape.
 */
@Composable
private fun PlayDiagram(page: PlaybookPage, modifier: Modifier) {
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
        val radius = minOf(28.dp.toPx(), size.minDimension * 0.18f)
        drawCircle(GameColors.famuOrange, radius * 1.13f, start, style = Stroke(width = 2.dp.toPx()))
        drawPlayer(Player(start, radius))
        if (page == PlaybookPage.Defense) {
            for (lane in listOf(0.32f, 0.78f)) {
                drawDefender(Player(Offset(size.width * lane, size.height * 0.36f), radius), start)
            }
        }
    }
}
