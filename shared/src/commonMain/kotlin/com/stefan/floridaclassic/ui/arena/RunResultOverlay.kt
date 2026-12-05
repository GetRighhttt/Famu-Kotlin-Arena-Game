package com.stefan.floridaclassic.ui.arena

import androidx.compose.foundation.background
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.stefan.floridaclassic.ui.arena.ArenaUiState.Outcome
import com.stefan.floridaclassic.ui.theme.GameColors

/**
 * Shows the run result and a keyboard-accessible action to restart the run.
 * The parent arena places this card above the stopped field.
 *
 * @author Stefan Bayne
 * @since 2026-11-27
 */
@Composable
fun RunResultOverlay(
    status: Outcome,
    yardsToGoal: Int,
    onRestart: () -> Unit,
    onHome: (() -> Unit)? = null,
    onNextDifficulty: (() -> Unit)? = null,
) {
    val scored = status == Outcome.Touchdown
    val teamColor = if (scored) GameColors.arenaSurface else GameColors.bcuMaroon
    val unit = if (yardsToGoal == 1) "yard" else "yards"
    val advance = if (scored) onNextDifficulty else null
    Column(
        modifier = Modifier.widthIn(max = 320.dp).fillMaxWidth()
            .clip(RoundedCornerShape(22.dp))
            .background(GameColors.cream).verticalScroll(rememberScrollState()),
    ) {
        BasicText(
            if (scored) "FAMU  /  OFFENSE" else "BCU  /  DEFENSE",
            modifier = Modifier.fillMaxWidth().background(teamColor).padding(horizontal = 18.dp, vertical = 8.dp),
            style = TextStyle(color = GameColors.cream, fontSize = 12.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.sp),
        )
        Column(
            modifier = Modifier.fillMaxWidth().padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            BasicText(
                if (scored) "Touchdown!" else "Tackled", modifier = Modifier.semantics { heading() },
                style = TextStyle(color = GameColors.background, fontSize = 34.sp, fontWeight = FontWeight.Black, fontStyle = FontStyle.Italic),
            )
            BasicText(
                if (scored) "The Rattlers reached the end zone." else "$yardsToGoal $unit short of the end zone.",
                style = TextStyle(color = GameColors.background, fontSize = 16.sp),
            )
            Box(
                modifier = Modifier.fillMaxWidth().padding(top = 6.dp)
                    .clip(RoundedCornerShape(14.dp)).background(teamColor)
                    .clickable(role = Role.Button, onClick = advance ?: onRestart).heightIn(min = 48.dp).padding(8.dp),
                contentAlignment = Alignment.Center,
            ) {
                BasicText(if (advance != null) "Next difficulty" else if (scored) "Play again" else "Try again", style = TextStyle(
                    color = GameColors.cream, fontSize = 16.sp, fontWeight = FontWeight.Bold,
                ))
            }
            if (onHome != null) {
                Box(
                    Modifier.fillMaxWidth().clickable(role = Role.Button, onClick = onHome)
                        .heightIn(min = 48.dp).padding(8.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    BasicText("Choose difficulty", style = TextStyle(color = teamColor, fontWeight = FontWeight.Bold))
                }
            }
        }
    }
}
