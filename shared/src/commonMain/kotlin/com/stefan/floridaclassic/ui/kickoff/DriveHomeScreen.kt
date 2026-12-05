package com.stefan.floridaclassic.ui.kickoff

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.keyframes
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
import androidx.compose.runtime.key
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.stefan.floridaclassic.game.model.DriveDifficulty
import com.stefan.floridaclassic.resources.Res
import com.stefan.floridaclassic.resources.osprey_mascot
import com.stefan.floridaclassic.ui.music.GameMusicToggle
import com.stefan.floridaclassic.ui.music.LocalGameMusic
import com.stefan.floridaclassic.ui.theme.GameColorScheme
import com.stefan.floridaclassic.ui.theme.GameColors
import com.stefan.floridaclassic.ui.theme.GameTypography
import com.stefan.floridaclassic.ui.theme.LocalGameColors
import org.jetbrains.compose.resources.painterResource
import com.stefan.floridaclassic.resources.app_name
import com.stefan.floridaclassic.resources.choose_difficulty
import com.stefan.floridaclassic.resources.defender_waves
import com.stefan.floridaclassic.resources.defensive_rush
import com.stefan.floridaclassic.resources.drive_length
import com.stefan.floridaclassic.resources.drive_matchup
import com.stefan.floridaclassic.resources.how_to_play
import com.stefan.floridaclassic.resources.start_drive
import com.stefan.floridaclassic.resources.team_daytona
import com.stefan.floridaclassic.resources.team_miami
import com.stefan.floridaclassic.resources.versus
import org.jetbrains.compose.resources.pluralStringResource
import org.jetbrains.compose.resources.stringResource

/**
 * Shows the matchup and the defender waves before a drive starts.
 *
 * @author Stefan Bayne
 * @since 2026-12-05
 */
@Composable
internal fun DriveHomeScreen(
    state: DriveHomeUiState,
    onDifficultyChange: (DriveDifficulty) -> Unit,
    onPlaybook: () -> Unit,
    onStart: () -> Unit,
) {
    val colors = LocalGameColors.current
    BoxWithConstraints(
        Modifier.fillMaxSize().background(colors.background).safeDrawingPadding(),
        contentAlignment = Alignment.TopCenter,
    ) {
        val wide = maxWidth >= 680.dp && maxWidth > maxHeight
        val compact = maxHeight < 650.dp
        val wideBodyHeight = (maxHeight - 120.dp).coerceAtLeast(0.dp)
        Column(
            Modifier.widthIn(max = if (wide) 980.dp else 490.dp).fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = if (wide) 30.dp else 20.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(if (wide) 26.dp else 16.dp),
        ) {
            HomeHeader(colors, onPlaybook)
            if (wide) {
                Box(Modifier.heightIn(min = wideBodyHeight), contentAlignment = Alignment.Center) {
                    Row(horizontalArrangement = Arrangement.spacedBy(32.dp), verticalAlignment = Alignment.CenterVertically) {
                        MatchupPanel(state.selected, compact = false, modifier = Modifier.weight(1f), wide = true)
                        DifficultyPicker(state, colors, onDifficultyChange, onStart, Modifier.weight(1f))
                    }
                }
            } else {
                MatchupPanel(state.selected, compact)
                DifficultyPicker(state, colors, onDifficultyChange, onStart)
            }
        }
    }
}

@Composable
private fun HomeHeader(colors: GameColorScheme, onPlaybook: () -> Unit) {
    Row(
        Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        BasicText(
            stringResource(Res.string.app_name),
            Modifier.weight(1f),
            style = GameTypography.wordmark.copy(color = colors.text),
        )
        val shape = RoundedCornerShape(10.dp)
        Box(
            Modifier.clip(shape).border(1.dp, colors.outline, shape)
                .clickable(role = Role.Button, onClick = onPlaybook)
                .heightIn(min = 48.dp).padding(horizontal = 12.dp, vertical = 8.dp),
            contentAlignment = Alignment.Center,
        ) {
            BasicText(stringResource(Res.string.how_to_play), style = TextStyle(color = colors.text, fontSize = 13.sp, fontWeight = FontWeight.Bold))
        }
    }
}

@Composable
private fun MatchupPanel(
    selected: DriveDifficultyUi,
    compact: Boolean,
    modifier: Modifier = Modifier,
    wide: Boolean = false,
) {
    val versus = stringResource(Res.string.versus)
    val matchup = stringResource(
        Res.string.drive_matchup, stringResource(Res.string.team_miami), versus, stringResource(Res.string.team_daytona),
    )
    val versusStart = matchup.indexOf(versus).takeIf { versus.isNotBlank() }
    val mascotSize = when {
        wide -> 210.dp
        compact -> 134.dp
        else -> 162.dp
    }
    val shape = RoundedCornerShape(18.dp)
    Column(modifier.fillMaxWidth().clip(shape).background(GameColors.background).border(1.dp, GameColors.rail, shape)) {
        Box(
            Modifier.fillMaxWidth().background(
                Brush.horizontalGradient(listOf(GameColors.background, GameColors.endZoneDeepGreen)),
            ),
        ) {
            Canvas(Modifier.matchParentSize()) {
                val chalk = GameColors.fieldLine.copy(alpha = 0.16f)
                for (line in 1..5) {
                    val x = size.width * (0.42f + line * 0.1f)
                    drawLine(chalk, Offset(x, 0f), Offset(x, size.height), 1.dp.toPx())
                    for (track in 1..2) {
                        val y = size.height * track / 3f
                        drawLine(chalk, Offset(x - 7.dp.toPx(), y), Offset(x + 7.dp.toPx(), y), 1.dp.toPx())
                    }
                }
            }
            Row(
                Modifier.fillMaxWidth().padding(start = 18.dp, end = 8.dp, top = 12.dp, bottom = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(7.dp)) {
                    BasicText(
                        buildAnnotatedString {
                            append(matchup)
                            if (versusStart != null && versusStart >= 0) {
                                addStyle(SpanStyle(color = GameColors.miamiOrange), versusStart, versusStart + versus.length)
                            }
                        },
                        style = TextStyle(
                            color = GameColors.cream, fontSize = if (wide) 33.sp else 25.sp,
                            fontWeight = FontWeight.Black, fontStyle = FontStyle.Italic,
                            lineHeight = if (wide) 36.sp else 28.sp,
                        ),
                    )
                    BasicText(
                        stringResource(Res.string.drive_length),
                        style = TextStyle(
                            color = GameColors.fieldLine, fontSize = 13.sp,
                            fontFamily = FontFamily.Monospace, fontWeight = FontWeight.Medium,
                        ),
                    )
                }
                OspreyMascot(Modifier.weight(0.95f).height(mascotSize))
            }
        }
        Row(
            Modifier.fillMaxWidth().padding(horizontal = 18.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            BasicText(
                stringResource(Res.string.defensive_rush),
                Modifier.weight(1f),
                style = TextStyle(color = GameColors.cream, fontSize = 13.sp, fontWeight = FontWeight.SemiBold),
            )
            key(selected.id) {
                RushPreview(selected, Modifier.weight(1f).height(28.dp))
            }
        }
    }
}

@Composable
private fun OspreyMascot(modifier: Modifier) {
    val pulse = rememberInfiniteTransition(label = "Osprey")
    val scale by pulse.animateFloat(
        initialValue = 1f,
        targetValue = 1.065f,
        animationSpec = infiniteRepeatable(tween(2700, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "Osprey scale",
    )
    Image(
        painter = painterResource(Res.drawable.osprey_mascot),
        contentDescription = null,
        modifier = modifier.graphicsLayer {
            // The source image has transparent padding around the mascot.
            scaleX = scale * 1.24f
            scaleY = scale * 1.24f
        },
    )
}

@Composable
private fun RushPreview(selected: DriveDifficultyUi, modifier: Modifier) {
    val rush = rememberInfiniteTransition(label = "Defensive rush")
    val progress by rush.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(keyframes {
            durationMillis = selected.rushDurationMillis + 450
            0f at 0 using LinearEasing
            1f at selected.rushDurationMillis
        }),
        label = "Defender approach",
    )
    Canvas(modifier) {
        val lane = GameColors.fieldLine.copy(alpha = 0.32f)
        val runner = Offset(8.dp.toPx(), center.y)
        val startX = size.width - 8.dp.toPx()
        val finishX = size.width * 0.30f
        drawLine(lane, runner, Offset(startX, center.y), 1.dp.toPx())
        for (tick in 1..4) {
            val x = runner.x + (startX - runner.x) * tick / 5f
            drawLine(lane, Offset(x, center.y - 8.dp.toPx()), Offset(x, center.y + 8.dp.toPx()))
        }
        drawCircle(GameColors.miamiOrange, 4.dp.toPx(), runner)
        drawCircle(GameColors.miamiOrange.copy(alpha = 0.55f), 7.dp.toPx(), runner, style = Stroke(1.dp.toPx()))
        val defenderX = startX + (finishX - startX) * progress
        repeat(selected.startingDefenders) { index ->
            val laneOffset = (index - (selected.startingDefenders - 1) / 2f) * 14.dp.toPx()
            val point = Offset(defenderX, center.y + laneOffset)
            drawLine(GameColors.daytonaGold.copy(alpha = 0.55f), point, point + Offset(8.dp.toPx(), 0f), 1.dp.toPx())
            drawCircle(GameColors.daytonaGold, 3.dp.toPx(), point)
        }
    }
}

@Composable
private fun DifficultyPicker(
    state: DriveHomeUiState,
    colors: GameColorScheme,
    onDifficultyChange: (DriveDifficulty) -> Unit,
    onStart: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        BasicText(
            stringResource(Res.string.choose_difficulty),
            Modifier.semantics { heading() },
            style = TextStyle(color = colors.text, fontSize = 24.sp, fontWeight = FontWeight.Black),
        )
        Column(Modifier.selectableGroup(), verticalArrangement = Arrangement.spacedBy(7.dp)) {
            for (option in state.options) {
                DifficultyRow(option, option == state.selected, colors, onDifficultyChange)
            }
        }
        if (LocalGameMusic.current != null) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                StartDriveAction(onStart, Modifier.weight(1f))
                GameMusicToggle(darkSurface = false)
            }
        } else {
            StartDriveAction(onStart, Modifier.fillMaxWidth())
        }
    }
}

@Composable
private fun DifficultyRow(
    option: DriveDifficultyUi,
    selected: Boolean,
    colors: GameColorScheme,
    onSelect: (DriveDifficulty) -> Unit,
) {
    val shape = RoundedCornerShape(12.dp)
    val surface by animateColorAsState(if (selected) colors.selectedSurface else colors.surface, tween(180))
    val outline by animateColorAsState(if (selected) colors.selection else colors.outline, tween(180))
    Row(
        Modifier.fillMaxWidth().clip(shape).background(surface).border(1.dp, outline, shape)
            .selectable(selected, role = Role.RadioButton, onClick = { onSelect(option.id) })
            .heightIn(min = 64.dp).padding(horizontal = 12.dp, vertical = 8.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        PressureMeter(option.pressure, selected, colors)
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
            BasicText(
                stringResource(option.label),
                style = TextStyle(color = colors.text, fontSize = 17.sp, fontWeight = FontWeight.Bold),
            )
            BasicText(
                pluralStringResource(
                    Res.plurals.defender_waves, option.defendersPerWave,
                    option.defendersPerWave, option.yardsBetweenWaves,
                ),
                style = TextStyle(color = colors.secondaryText, fontSize = 13.sp),
            )
        }
        Canvas(Modifier.size(20.dp)) {
            if (selected) {
                drawCircle(colors.selection, radius = 9.dp.toPx())
                val check = Path().apply {
                    moveTo(size.width * 0.29f, size.height * 0.51f)
                    lineTo(size.width * 0.44f, size.height * 0.65f)
                    lineTo(size.width * 0.72f, size.height * 0.35f)
                }
                drawPath(check, colors.surface, style = Stroke(1.7.dp.toPx(), cap = StrokeCap.Round))
            } else {
                drawCircle(colors.secondaryText.copy(alpha = 0.7f), radius = 8.dp.toPx(), style = Stroke(1.dp.toPx()))
            }
        }
    }
}

@Composable
private fun PressureMeter(pressure: Int, selected: Boolean, colors: GameColorScheme) {
    Box(
        Modifier.size(38.dp).clip(RoundedCornerShape(8.dp))
            .background(if (selected) colors.selection else colors.outline.copy(alpha = 0.5f)),
        contentAlignment = Alignment.Center,
    ) {
        Canvas(Modifier.size(20.dp)) {
            val active = if (selected) colors.surface else colors.secondaryText
            for (bar in 0..2) {
                val height = (7 + bar * 5).dp.toPx()
                drawRoundRect(
                    color = if (bar < pressure) active else active.copy(alpha = 0.24f),
                    topLeft = Offset(bar * 7.5.dp.toPx(), size.height - height),
                    size = Size(4.dp.toPx(), height),
                    cornerRadius = CornerRadius(1.dp.toPx()),
                )
            }
        }
    }
}

@Composable
private fun StartDriveAction(onStart: () -> Unit, modifier: Modifier) {
    val ink = GameColors.background
    Row(
        modifier.clip(RoundedCornerShape(12.dp)).background(GameColors.miamiOrange)
            .clickable(role = Role.Button, onClick = onStart)
            .heightIn(min = 54.dp).padding(horizontal = 16.dp, vertical = 10.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        BasicText(
            stringResource(Res.string.start_drive),
            Modifier.weight(1f),
            style = GameTypography.action.copy(color = ink, fontSize = 17.sp, fontWeight = FontWeight.Black),
        )
        Canvas(Modifier.size(20.dp)) {
            val tip = Offset(size.width * 0.88f, center.y)
            val width = 2.dp.toPx()
            val arm = size.width * 0.28f
            drawLine(ink, Offset(size.width * 0.10f, center.y), tip, width, StrokeCap.Round)
            drawLine(ink, tip - Offset(arm, arm), tip, width, StrokeCap.Round)
            drawLine(ink, tip - Offset(arm, -arm), tip, width, StrokeCap.Round)
        }
    }
}
