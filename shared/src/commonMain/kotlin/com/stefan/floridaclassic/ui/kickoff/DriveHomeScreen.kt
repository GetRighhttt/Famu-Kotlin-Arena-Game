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
import androidx.compose.foundation.clickable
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
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.withStyle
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
        contentAlignment = Alignment.TopCenter,
    ) {
        val wide = maxWidth >= 660.dp && maxWidth > maxHeight
        val artHeight = if (wide) (maxHeight * 0.58f).coerceIn(150.dp, 350.dp)
            else (maxHeight * 0.35f).coerceIn(160.dp, 300.dp)
        Column(
            Modifier.widthIn(max = if (wide) 920.dp else 490.dp).fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = if (wide) 20.dp else 0.dp, vertical = if (wide) 16.dp else 0.dp),
            verticalArrangement = Arrangement.spacedBy(if (wide) 16.dp else 0.dp),
        ) {
            Row(
                Modifier.fillMaxWidth()
                    .then(if (wide) Modifier else Modifier.padding(horizontal = 20.dp, vertical = 14.dp)),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                BasicText(
                    buildAnnotatedString {
                        append("Florida ")
                        withStyle(SpanStyle(color = GameColors.famuOrange)) { append("Klassic") }
                    },
                    Modifier.weight(1f).semantics { heading() },
                    style = TextStyle(
                        color = GameColors.cream, fontSize = 21.sp, fontWeight = FontWeight.Black,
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
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    RattlerBackdrop(
                        Modifier.fillMaxWidth().height(artHeight).padding(horizontal = 16.dp),
                    )
                    DifficultyPicker(
                        difficulty, onDifficultyChange, onStart,
                        Modifier.padding(horizontal = 16.dp),
                    )
                }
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
        ).border(1.dp, GameColors.rail.copy(alpha = 0.6f), shape),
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
            modifier = Modifier.fillMaxSize().graphicsLayer {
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
    val shape = RoundedCornerShape(24.dp)
    Column(
        modifier.fillMaxWidth().clip(shape)
            .background(GameColors.background)
            .border(1.dp, GameColors.rail, shape)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        BasicText(
            "Choose difficulty",
            Modifier.fillMaxWidth().padding(bottom = 6.dp).semantics { heading() },
            style = TextStyle(
                color = GameColors.cream, fontSize = 17.sp, fontWeight = FontWeight.SemiBold,
                textAlign = TextAlign.Center,
            ),
        )
        Row(Modifier.selectableGroup(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            for (option in DriveDifficulty.entries) {
                val selected = option == difficulty
                val choiceShape = RoundedCornerShape(14.dp)
                val accent = if (selected) GameColors.famuOrange else GameColors.rail
                Column(
                    Modifier.weight(1f).heightIn(min = 156.dp).clip(choiceShape)
                        .background(if (selected) GameColors.arenaSurface else GameColors.cream.copy(alpha = 0.04f))
                        .border(1.dp, accent, choiceShape)
                        .selectable(selected, role = Role.RadioButton, onClick = { onDifficultyChange(option) })
                        .padding(horizontal = 5.dp, vertical = 16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(16.dp, Alignment.CenterVertically),
                ) {
                    Canvas(Modifier.size(48.dp, 36.dp)) {
                        val ballWidth = size.width * 0.44f
                        val ballHeight = size.height * 0.36f
                        val centers = when (option) {
                            DriveDifficulty.Easy -> listOf(center)
                            DriveDifficulty.Medium -> listOf(
                                Offset(size.width * 0.26f, size.height * 0.5f),
                                Offset(size.width * 0.74f, size.height * 0.5f),
                            )
                            DriveDifficulty.Hard -> listOf(
                                Offset(size.width * 0.5f, size.height * 0.24f),
                                Offset(size.width * 0.26f, size.height * 0.74f),
                                Offset(size.width * 0.74f, size.height * 0.74f),
                            )
                        }
                        val football = Path().apply {
                            moveTo(-ballWidth / 2f, 0f)
                            cubicTo(-ballWidth * 0.18f, -ballHeight, ballWidth * 0.18f, -ballHeight, ballWidth / 2f, 0f)
                            cubicTo(ballWidth * 0.18f, ballHeight, -ballWidth * 0.18f, ballHeight, -ballWidth / 2f, 0f)
                            close()
                        }
                        for (position in centers) {
                            withTransform({
                                translate(position.x, position.y)
                                rotate(-28f, Offset.Zero)
                            }) {
                                drawPath(football, if (selected) GameColors.famuOrange else GameColors.footballLeather)
                                drawPath(football, GameColors.cream.copy(alpha = 0.7f), style = Stroke(0.8.dp.toPx()))
                                drawLine(GameColors.cream, Offset(-ballWidth * 0.2f, 0f), Offset(ballWidth * 0.2f, 0f), 1.dp.toPx())
                                for (lace in -1..1) {
                                    val x = ballWidth * 0.13f * lace
                                    drawLine(GameColors.cream, Offset(x, -ballHeight * 0.24f), Offset(x, ballHeight * 0.24f), 0.9.dp.toPx())
                                }
                            }
                        }
                    }
                    BasicText(
                        option.name,
                        style = TextStyle(
                            color = if (selected) GameColors.famuOrange else GameColors.cream,
                            fontSize = 16.sp, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center,
                        ),
                    )
                    Canvas(Modifier.size(20.dp)) {
                        drawCircle(accent, radius = size.minDimension * 0.43f, style = Stroke(width = 1.5.dp.toPx()))
                        if (selected) drawCircle(accent, radius = size.minDimension * 0.22f)
                    }
                }
            }
        }
        Spacer(Modifier.fillMaxWidth().height(1.dp).background(GameColors.rail))
        StartDriveAction(onStart)
    }
}

@Composable
private fun StartDriveAction(onStart: () -> Unit) {
    val accent = GameColors.famuOrange
    Row(
        Modifier.fillMaxWidth().heightIn(min = 64.dp).clip(RoundedCornerShape(12.dp))
            .clickable(role = Role.Button, onClick = onStart).padding(horizontal = 4.dp, vertical = 12.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        BasicText(
            "Start drive",
            Modifier.weight(1f),
            style = TextStyle(color = accent, fontSize = 18.sp, fontWeight = FontWeight.Bold),
        )
        Canvas(Modifier.size(20.dp)) {
            val tip = Offset(size.width * 0.83f, size.height / 2f)
            val width = 2.dp.toPx()
            val arm = size.width * 0.28f
            drawLine(accent, Offset(size.width * 0.13f, tip.y), tip, width, StrokeCap.Round)
            drawLine(accent, tip - Offset(arm, arm), tip, width, StrokeCap.Round)
            drawLine(accent, tip - Offset(arm, -arm), tip, width, StrokeCap.Round)
        }
    }
}
