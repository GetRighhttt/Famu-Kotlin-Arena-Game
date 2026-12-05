package com.stefan.neonarena.game.rendering

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import com.stefan.neonarena.ui.arena.ArenaUiState.PlayerUi
import com.stefan.neonarena.ui.theme.GameColors
import kotlin.math.PI
import kotlin.math.atan2

/**
 * Turns the maroon-and-gold defender toward the runner. The uniform faces up
 * at zero degrees, so a target directly below it needs a half turn.
 * atan2 normally measures from the positive x axis. Passing (dx, -dy) measures
 * clockwise from up, which matches the uniform. Multiplying radians by 180 / PI
 * gives the degrees that DrawScope.rotate expects.
 * A hit flashes at the defender and the brace pose relaxes as their glide slows.
 *
 * @author Stefan Bayne
 * @since 2026-11-27
 */
fun DrawScope.drawDefender(
    defender: PlayerUi,
    target: Offset? = null,
    knockbackProgress: Float? = null,
    stride: Float = 0f,
) {
    val direction = target?.minus(defender.position)
    val heading = if (direction == null || direction == Offset.Zero) 180f else
        (atan2(direction.x, -direction.y) * 180f / PI).toFloat()
    val remaining = 1f - (knockbackProgress ?: 1f).coerceIn(0f, 1f)
    val brace = remaining * remaining
    if (remaining > 0.68f) {
        val flash = (remaining - 0.68f) / 0.32f
        val radius = minOf(defender.radius, size.minDimension / 2f)
        drawCircle(
            GameColors.bcuGold.copy(alpha = 0.53f * flash),
            radius = radius * (1.16f + 0.45f * (1f - flash)),
            center = defender.position,
            style = Stroke(width = radius * 0.09f),
        )
    }
    drawFootballPlayer(
        defender, jersey = GameColors.bcuMaroon, helmet = GameColors.bcuGold, heading = heading,
        carriesBall = false, widthScale = 1f + 0.16f * brace,
        lengthScale = 1f - 0.20f * brace, stride = stride,
    )
}
