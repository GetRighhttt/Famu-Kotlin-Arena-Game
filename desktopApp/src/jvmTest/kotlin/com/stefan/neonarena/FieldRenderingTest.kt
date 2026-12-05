package com.stefan.neonarena

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.semantics.SemanticsNode
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.ImageComposeScene
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.input.pointer.PointerEventType
import androidx.compose.ui.input.pointer.PointerType
import com.stefan.neonarena.game.input.TouchState
import com.stefan.neonarena.game.state.ArenaState
import com.stefan.neonarena.game.model.FieldSize
import com.stefan.neonarena.game.model.FieldVector
import com.stefan.neonarena.ui.arena.toArenaUiState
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

    private fun firstYardLine(image: Image, startY: Int = 30): Int {
        val bitmap = Bitmap.makeFromImage(image)
        return try {
            (startY until 350).first { y -> bitmap.getColor(200, y) == 0xFFCEDFD2.toInt() }
        } finally { bitmap.close() }
    }

    @OptIn(ExperimentalComposeUiApi::class)
    private fun ImageComposeScene.findButton(label: String): SemanticsNode {
        fun SemanticsNode.descendants(): Sequence<SemanticsNode> = sequence {
            yield(this@descendants)
            for (child in children) yieldAll(child.descendants())
        }

        val button = semanticsOwners.asSequence().flatMap { it.rootSemanticsNode.descendants() }.singleOrNull {
            val textMatches = it.config.getOrNull(SemanticsProperties.Text)?.any { text -> text.text == label } == true
            val descriptionMatches = it.config.getOrNull(SemanticsProperties.ContentDescription)?.contains(label) == true
            (textMatches || descriptionMatches) && it.config.getOrNull(SemanticsActions.OnClick) != null
        }
        assertTrue(button != null, "Expected the $label button on the current screen")
        return button
    }

    private fun ImageComposeScene.pressButton(label: String) {
        assertTrue(findButton(label).config[SemanticsActions.OnClick].action?.invoke() == true)
    }

    @Test
    fun tappingTruckShowsTheMoveAndItCanBeUsedAgain() {
        val scene = ImageComposeScene(width = 360, height = 720) { App() }
        try {
            var frame = 0
            fun renderFrame() = scene.render(frame++ * 16_666_667L)
            repeat(10) { renderFrame().close() }
            scene.pressButton("Play")
            repeat(10) { renderFrame().close() }

            assertEquals("Ready", scene.findButton("Truck").config[SemanticsProperties.StateDescription])
            scene.pressButton("Truck")
            repeat(10) { renderFrame().close() }
            assertEquals("Active", scene.findButton("Truck").config[SemanticsProperties.StateDescription])
            assertEquals("Available after the current move", scene.findButton("Spin").config[SemanticsProperties.StateDescription])
            renderFrame().use { save(it, "portrait-truck.png") }

            repeat(35) { renderFrame().close() }
            assertEquals("Ready", scene.findButton("Truck").config[SemanticsProperties.StateDescription])
            assertEquals("Ready", scene.findButton("Spin").config[SemanticsProperties.StateDescription])
            scene.pressButton("Truck")
            repeat(4) { renderFrame().close() }
            assertEquals("Active", scene.findButton("Truck").config[SemanticsProperties.StateDescription])
        } finally {
            scene.close()
        }
    }

    @Test
    fun aQuickTouchReleaseKeepsTheRunnerMoving() {
        val scene = ImageComposeScene(width = 360, height = 720) { App() }
        var frame = 0
        fun renderFrame() = scene.render(frame++ * 16_666_667L)
        fun runnerX(image: Image) = Bitmap.makeFromImage(image).use { bitmap ->
            val orangePixels = (434..487).flatMap { y ->
                (20..339).filter { x -> bitmap.getColor(x, y) == 0xFFF4811F.toInt() }
            }
            assertTrue(orangePixels.isNotEmpty(), "Expected the orange runner near the start of the field")
            orangePixels.average()
        }
        try {
            repeat(10) { renderFrame().close() }
            scene.pressButton("Play")
            repeat(10) { renderFrame().close() }

            scene.sendPointerEvent(PointerEventType.Press, Offset(110f, 350f), timeMillis = 1000, type = PointerType.Touch)
            scene.sendPointerEvent(PointerEventType.Move, Offset(160f, 350f), timeMillis = 1035, type = PointerType.Touch)
            renderFrame().close()
            scene.sendPointerEvent(PointerEventType.Release, Offset(160f, 350f), timeMillis = 1040, type = PointerType.Touch)

            val atRelease = renderFrame().use { runnerX(it) }
            repeat(15) { renderFrame().close() }
            val afterGlide = renderFrame().use { runnerX(it) }
            assertTrue(afterGlide - atRelease in 25.0..45.0, "Expected a short rightward glide, got ${afterGlide - atRelease} pixels")
        } finally {
            scene.close()
        }
    }

    @Test
    fun appFrameClockMovesYardLinesDownward() {
        val scene = ImageComposeScene(width = 960, height = 640) { App(useKeyboardHints = true) }
        try {
            var frame = 0
            fun renderFrame() = scene.render(frame++ * 16_666_667L)
            repeat(190) { renderFrame().close() }
            renderFrame().use { save(it, "landscape-kickoff.png") }
            scene.pressButton("Play")
            repeat(18) { renderFrame().close() }
            val before = renderFrame()
            val firstLine = firstYardLine(before)
            save(before, "scroll-before.png")
            before.close()
            repeat(59) { renderFrame().close() }
            val after = renderFrame()
            // Scrolling can reveal another line above the tracked line.
            val movement = firstYardLine(after, startY = firstLine + 1) - firstLine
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
            repeat(190) { renderFrame().close() }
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
        var frame by mutableStateOf(state.toArenaUiState())
        val touchState = TouchState(8f)
        val scene = ImageComposeScene(width = 960, height = 640) {
            Arena(
                state = frame,
                touchState = touchState,
                onRestart = {
                    state.restart()
                    frame = state.toArenaUiState()
                },
                onArenaSizeChanged = { size ->
                    state.resize(FieldSize(size.width, size.height))
                    frame = state.toArenaUiState()
                },
                onTap = { position, _ ->
                    state.movePlayerTo(state.camera.screenToWorld(FieldVector(position.x, position.y)))
                    frame = state.toArenaUiState()
                },
            )
        }
        try {
            scene.render(0).close()
            state.update(FieldVector.Zero, 0f, 0f, 1f, scrollSpeed = state.camera.maxOffset)
            val targetY = state.camera.endZoneHeight + state.camera.playingHeight * 0.2f + 18f
            state.movePlayerTo(FieldVector(100f, targetY))
            assertEquals(9, state.defenders.size)
            repeat(10) { state.update(FieldVector.Zero, 0f, 140f, 0.05f) }
            frame = state.toArenaUiState()
            scene.render(16_666_667L).use { rendered ->
                save(rendered, "defender-pressure.png")
                Bitmap.makeFromImage(rendered).use { bitmap ->
                    state.defenders.drop(1).forEach { defender ->
                        val center = state.camera.worldToScreen(defender.position) + FieldVector(12f, 45f)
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
    fun skippingOffscreenHashesKeepsTheSamePixels() {
        fun renderField(cameraOffset: Float, visibleTop: Float?): ByteArray {
            val scene = ImageComposeScene(width = 420, height = 720) {
                val text = rememberTextMeasurer()
                Canvas(Modifier.fillMaxSize()) {
                    translate(top = -cameraOffset) {
                        drawFootballField(Size(size.width, size.height * 3f), size.height * 0.12f, text, visibleTop)
                    }
                }
            }
            return try {
                scene.render(0).use { image -> image.encodeToData()!!.use { it.bytes } }
            } finally {
                scene.close()
            }
        }

        for (cameraOffset in listOf(0f, 514.375f, 1440f)) {
            val fullField = renderField(cameraOffset, visibleTop = null)
            val visibleField = renderField(cameraOffset, visibleTop = cameraOffset)
            assertTrue(fullField.contentEquals(visibleField), "Expected identical turf at offset $cameraOffset")
        }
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
