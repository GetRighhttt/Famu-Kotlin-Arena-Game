package com.stefan.floridaclassic.ui.arena

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.stefan.floridaclassic.ui.theme.GameColors

/**
 * Keeps the matchup and distance to the goal in screen coordinates while the field scrolls.
 *
 * @author Stefan Bayne
 * @since 2026-11-27
 */
@Composable
internal fun MatchupStrip() {
    Row(
        modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Canvas(Modifier.size(26.dp, 21.dp)) {
            for (stripe in 0..2) {
                val x = size.width * (0.07f + stripe * 0.26f)
                drawLine(
                    if (stripe == 0) GameColors.cream else GameColors.famuOrange,
                    Offset(x, size.height * 0.85f), Offset(x + size.width * 0.26f, size.height * 0.15f),
                    strokeWidth = size.width * 0.13f,
                )
            }
        }
        BasicText(
            "Florida Classic", modifier = Modifier.weight(1f),
            style = TextStyle(color = GameColors.cream, fontWeight = FontWeight.Black, fontStyle = FontStyle.Italic, fontSize = 21.sp),
        )
        TeamLabel("FAMU", GameColors.arenaSurface)
        TeamLabel("BCU", GameColors.bcuMaroon)
    }
}

@Composable
private fun TeamLabel(name: String, background: Color) {
    BasicText(
        name, modifier = Modifier.background(background).padding(horizontal = 7.dp, vertical = 3.dp),
        style = TextStyle(color = GameColors.cream, fontWeight = FontWeight.Black, fontSize = 12.sp),
    )
}

/** The strip sits below the Canvas so the drive stays readable as the field scrolls. */
@Composable
internal fun DriveStrip(yardsToGoal: Int, defenderCount: Int, difficultyLabel: String?) {
    Column(
        modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Row(horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                BasicText(
                    yardsToGoal.toString(), modifier = Modifier.alignByBaseline(),
                    style = TextStyle(color = GameColors.cream, fontSize = 26.sp, fontWeight = FontWeight.Black),
                )
                BasicText(
                    if (yardsToGoal == 1) "YD TO GOAL" else "YDS TO GOAL", modifier = Modifier.alignByBaseline(),
                    style = TextStyle(color = GameColors.fieldLine, fontSize = 11.sp, fontWeight = FontWeight.Bold),
                )
            }
            if (difficultyLabel != null) {
                BasicText(
                    difficultyLabel,
                    style = TextStyle(color = GameColors.fieldLine, fontSize = 12.sp, fontWeight = FontWeight.Bold),
                )
            }
            BasicText(
                if (defenderCount == 1) "1 DEFENDER" else "$defenderCount DEFENDERS",
                style = TextStyle(color = GameColors.bcuGold, fontSize = 12.sp, fontWeight = FontWeight.Bold),
            )
        }
        DriveMeter(yardsToGoal)
    }
}

/**
 * Each segment covers ten yards. Subtract its starting yard before clamping the
 * fill fraction, so a runner 24 yards upfield fills two segments and 40% of the third.
 */
@Composable
private fun DriveMeter(yardsToGoal: Int) {
    Canvas(Modifier.fillMaxWidth().height(5.dp)) {
        val gap = 2.dp.toPx().coerceAtMost(size.width / 20f)
        val width = (size.width - 9 * gap) / 10
        val yardsUpfield = 100 - yardsToGoal
        repeat(10) { segment ->
            val left = Offset(segment * (width + gap), 0f)
            val fill = ((yardsUpfield - segment * 10) / 10f).coerceIn(0f, 1f)
            drawRect(GameColors.rail, left, Size(width, size.height))
            drawRect(GameColors.famuOrange, left, Size(width * fill, size.height))
        }
    }
}
