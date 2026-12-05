package com.stefan.floridaclassic.ui.kickoff

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicText
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.stefan.floridaclassic.game.model.DriveDifficulty
import com.stefan.floridaclassic.resources.Res
import com.stefan.floridaclassic.resources.end_zone_rattler
import com.stefan.floridaclassic.ui.theme.GameColors
import org.jetbrains.compose.resources.painterResource

/** Shows the chosen difficulty before a new drive starts. */
@Composable
internal fun DriveHomeScreen(
    difficulty: DriveDifficulty,
    onDifficultyChange: (DriveDifficulty) -> Unit,
    onPlaybook: () -> Unit,
    onStart: () -> Unit,
) {
    BoxWithConstraints(
        Modifier.fillMaxSize().background(GameColors.background).safeDrawingPadding(),
        contentAlignment = Alignment.Center,
    ) {
        val wide = maxWidth >= 660.dp && maxWidth > maxHeight
        val artHeight = (maxHeight * if (wide) 0.58f else 0.32f).coerceIn(150.dp, 350.dp)
        Column(
            Modifier.widthIn(max = if (wide) 920.dp else 490.dp).fillMaxWidth()
                .verticalScroll(rememberScrollState()).padding(horizontal = 20.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            Row(
                Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                BasicText(
                    "Florida Classic",
                    Modifier.weight(1f).semantics { heading() },
                    style = TextStyle(
                        color = GameColors.cream, fontSize = 23.sp, fontWeight = FontWeight.Black,
                        fontStyle = FontStyle.Italic,
                    ),
                )
                KickoffButton("How to play", onPlaybook, primary = false)
            }
            if (wide) {
                Row(horizontalArrangement = Arrangement.spacedBy(28.dp), verticalAlignment = Alignment.CenterVertically) {
                    RattlerBackdrop(Modifier.weight(1.12f).height(artHeight))
                    DifficultyPicker(difficulty, onDifficultyChange, onStart, Modifier.weight(1f))
                }
            } else {
                RattlerBackdrop(Modifier.fillMaxWidth().height(artHeight))
                DifficultyPicker(difficulty, onDifficultyChange, onStart)
            }
        }
    }
}

/** Only the mascot scales. The field markings and controls stay fixed. */
@Composable
private fun RattlerBackdrop(modifier: Modifier) {
    val pulse = rememberInfiniteTransition(label = "Rattler")
    val scale by pulse.animateFloat(
        initialValue = 1f,
        targetValue = 1.035f,
        animationSpec = infiniteRepeatable(tween(3400, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "Rattler scale",
    )
    val shape = RoundedCornerShape(24.dp)
    Box(
        modifier.clip(shape).background(
            Brush.radialGradient(listOf(GameColors.endZoneDeepGreen, GameColors.background)),
        ).border(1.dp, GameColors.rail, shape),
        contentAlignment = Alignment.Center,
    ) {
        Canvas(Modifier.matchParentSize()) {
            val chalk = GameColors.fieldLine.copy(alpha = 0.15f)
            val radius = size.minDimension * 0.36f
            drawCircle(chalk, radius, style = Stroke(width = 1.dp.toPx()))
            drawCircle(chalk, radius * 0.83f, style = Stroke(width = 1.dp.toPx()))
            for (row in 1..3) {
                val y = size.height * row / 4f
                val inset = size.width * 0.08f
                val hash = size.width * 0.07f
                drawLine(chalk, Offset(inset, y), Offset(inset + hash, y))
                drawLine(chalk, Offset(size.width - inset - hash, y), Offset(size.width - inset, y))
            }
        }
        Image(
            painter = painterResource(Res.drawable.end_zone_rattler),
            contentDescription = null,
            modifier = Modifier.fillMaxHeight().aspectRatio(1f).graphicsLayer {
                scaleX = scale
                scaleY = scale
            },
        )
    }
}

@Composable
private fun DifficultyPicker(
    difficulty: DriveDifficulty,
    onDifficultyChange: (DriveDifficulty) -> Unit,
    onStart: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        BasicText(
            "Choose difficulty",
            Modifier.semantics { heading() },
            style = TextStyle(color = GameColors.cream, fontSize = 23.sp, fontWeight = FontWeight.Bold),
        )
        Column(Modifier.selectableGroup(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            for (option in DriveDifficulty.entries) {
                val selected = option == difficulty
                val shape = RoundedCornerShape(14.dp)
                val hint = when (option) {
                    DriveDifficulty.Easy -> "One at a time from upfield"
                    DriveDifficulty.Medium -> "One at a time from upfield or a sideline"
                    DriveDifficulty.Hard -> "Two at a time from all sides"
                }
                val accent = if (selected) GameColors.famuOrange else GameColors.rail
                Row(
                    Modifier.fillMaxWidth().clip(shape)
                        .background(if (selected) GameColors.arenaSurface else GameColors.cream.copy(alpha = 0.05f))
                        .border(1.dp, accent, shape)
                        .selectable(selected, role = Role.RadioButton, onClick = { onDifficultyChange(option) })
                        .padding(horizontal = 14.dp, vertical = 9.dp),
                    horizontalArrangement = Arrangement.spacedBy(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        BasicText(
                            option.name,
                            style = TextStyle(color = GameColors.cream, fontSize = 17.sp, fontWeight = FontWeight.Bold),
                        )
                        BasicText(hint, style = TextStyle(color = GameColors.fieldLine, fontSize = 13.sp))
                    }
                    Canvas(Modifier.size(19.dp)) {
                        drawCircle(accent, radius = size.minDimension * 0.43f, style = Stroke(width = 1.5.dp.toPx()))
                        if (selected) drawCircle(accent, radius = size.minDimension * 0.22f)
                    }
                }
            }
        }
        KickoffButton("Start drive", onStart, Modifier.fillMaxWidth())
    }
}
