package com.stefan.neonarena

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.semantics.SemanticsNode
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.ImageComposeScene
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.geometry.Offset
import com.stefan.neonarena.game.input.TouchState
import com.stefan.neonarena.game.state.ArenaState
import com.stefan.neonarena.ui.arena.Arena
import kotlin.test.assertEquals
import androidx.compose.ui.text.rememberTextMeasurer
import com.stefan.neonarena.game.rendering.drawFootballField
import java.io.File
import org.jetbrains.skia.Bitmap
import org.jetbrains.skia.Image
import kotlin.test.Test
import kotlin.test.assertTrue

/**
 * Renders desktop Compose frames to verify that the real app scrolls yard lines.
 * Saves desktop-sized field previews for inspecting numbering and end-zone art.
 *
 * @author Stefan Bayne
 * @since 2026-11-27
 */
class FieldRenderingTest {
    private val reports = File("build/reports/field-camera").apply { mkdirs() }

    private fun save(image: Image, name: String) {
        image.encodeToData()?.let { File(reports, name).writeBytes(it.bytes) }
    }

    private fun firstYardLine(image: Image): Int {
        val bitmap = Bitmap.makeFromImage(image)
        return try {
            (30 until 350).first { y -> bitmap.getColor(200, y) == 0xFFCEDFD2.toInt() }
        } finally { bitmap.close() }
    }

    @OptIn(ExperimentalComposeUiApi::class)
    private fun ImageComposeScene.pressButton(label: String) {
        fun SemanticsNode.descendants(): Sequence<SemanticsNode> = sequence {
            yield(this@descendants)
            for (child in children) yieldAll(child.descendants())
        }

        val button = semanticsOwners.flatMap { it.rootSemanticsNode.descendants().toList() }.singleOrNull {
            it.config.getOrNull(SemanticsProperties.Text)?.any { text -> text.text == label } == true &&
                it.config.getOrNull(SemanticsActions.OnClick) != null
        }
        assertTrue(button != null, "Expected the $label button on the current screen")
        assertTrue(button.config[SemanticsActions.OnClick].action?.invoke() == true)
    }

    @Test
    fun appFrameClockMovesYardLinesDownward() {
        val scene = ImageComposeScene(width = 960, height = 640) { App(useKeyboardHints = true) }
        try {
            var frame = 0
            fun renderFrame() = scene.render(frame++ * 16_666_667L)
            repeat(90) { renderFrame().close() }
            renderFrame().use { save(it, "landscape-kickoff.png") }
            scene.pressButton("Play")
            repeat(18) { renderFrame().close() }
            val before = renderFrame()
            val firstLine = firstYardLine(before)
            save(before, "scroll-before.png")
            before.close()
            repeat(59) { renderFrame().close() }
            val after = renderFrame()
            val movement = firstYardLine(after) - firstLine
            save(after, "scroll-after.png")
            after.close()
            assertTrue(movement in 28..36, "Expected about 32 pixels of scrolling; got $movement")
        } finally { scene.close() }
    }

    @Test
    fun portraitMatchupStaysInPlaceWhileTheFieldScrolls() {
        val scene = ImageComposeScene(width = 360, height = 720) { App() }
        try {
            var frame = 0
            fun renderFrame() = scene.render(frame++ * 16_666_667L)
            repeat(90) { renderFrame().close() }
            renderFrame().use { save(it, "portrait-kickoff.png") }
            for (button in listOf("How to play", "Title screen", "How to play")) {
                scene.pressButton(button)
                repeat(4) { renderFrame().close() }
            }
            renderFrame().use { intro ->
                save(intro, "portrait-playbook.png")
                repeat(90) { renderFrame().close() }
                renderFrame().use { waiting ->
                    assertTrue(intro.encodeToData()!!.bytes.contentEquals(waiting.encodeToData()!!.bytes))
                }
            }
            for (button in listOf("Next", "Back", "Next", "Next", "Start drive")) {
                scene.pressButton(button)
                repeat(4) { renderFrame().close() }
            }
            repeat(18) { renderFrame().close() }
            renderFrame().use { before ->
                save(before, "portrait-drive.png")
                repeat(60) { renderFrame().close() }
                renderFrame().use { after ->
                    Bitmap.makeFromImage(before).use { first ->
                        Bitmap.makeFromImage(after).use { second ->
                            val header = 0 until 40
                            assertTrue(header.any { y -> (10..50).any { x -> first.getColor(x, y) == 0xFFF4811F.toInt() } })
                            assertTrue(header.all { y -> (0 until 360).all { x -> first.getColor(x, y) == second.getColor(x, y) } })
                        }
                    }
                }
            }
        } finally { scene.close() }
    }

    @Test
    fun addedDefendersRenderWhenTheyEnterTheViewport() {
        val state = ArenaState(18f)
        val touchState = TouchState(8f)
        val scene = ImageComposeScene(width = 960, height = 640) {
            Arena(
                player = state.player,
                defenders = state.defenders,
                yardsRemaining = state.yardsRemaining,
                touchState = touchState,
                isRunning = state.isRunning,
                status = state.status,
                camera = state.camera,
                onRestart = state::restart,
                onArenaSizeChanged = state::resize,
                onTap = { position, _ -> state.movePlayerTo(state.camera.screenToWorld(position)) },
            )
        }
        try {
            scene.render(0).close()
            state.update(Offset.Zero, 0f, 0f, 1f, scrollSpeed = state.camera.maxOffset)
            val targetY = state.camera.endZoneHeight + state.camera.playingHeight * 0.2f + 18f
            state.movePlayerTo(Offset(100f, targetY))
            assertEquals(9, state.defenders.size)
            repeat(10) { state.update(Offset.Zero, 0f, 140f, 0.05f) }
            scene.render(16_666_667L).use { rendered ->
                save(rendered, "defender-pressure.png")
                Bitmap.makeFromImage(rendered).use { bitmap ->
                    state.defenders.drop(1).forEach { defender ->
                        val center = state.camera.worldToScreen(defender.position) + Offset(12f, 45f)
                        val left = (center.x.toInt() - 20).coerceAtLeast(0)
                        val top = (center.y.toInt() - 20).coerceAtLeast(0)
                        assertTrue((top..top + 40).any { y -> (left..left + 40).any { x ->
                            bitmap.getColor(x, y) == 0xFFFDB913.toInt()
                        } }, "Expected a gold helmet around $center")
                    }
                }
            }
        } finally { scene.close() }
    }

    @Test
    fun farEndZoneRendersGoalpostsAndLettering() {
        val scene = ImageComposeScene(width = 960, height = 640) {
            val textMeasurer = rememberTextMeasurer()
            Canvas(Modifier.fillMaxSize()) {
                drawFootballField(Size(size.width, size.height * 3f), size.height * 0.12f, textMeasurer)
            }
        }
        try {
            val image = scene.render(0)
            save(image, "rattlers-end-zone.png")
            val bitmap = Bitmap.makeFromImage(image)
            try {
                assertTrue((5..40).any { y -> bitmap.getColor(444, y) == 0xFFFDB913.toInt() })
                assertTrue((45..70).any { y -> (410..550).any { x -> bitmap.getColor(x, y) == 0xFFCEDFD2.toInt() } })
            } finally { bitmap.close(); image.close() }
        } finally { scene.close() }
    }
}
