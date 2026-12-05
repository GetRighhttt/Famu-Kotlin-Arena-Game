package com.stefan.floridaclassic.ui.kickoff

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.Saver
import androidx.compose.runtime.saveable.listSaver
import androidx.compose.runtime.setValue
import com.stefan.floridaclassic.game.model.DriveDifficulty
import com.stefan.floridaclassic.resources.Res
import com.stefan.floridaclassic.resources.home
import com.stefan.floridaclassic.resources.title_screen
import org.jetbrains.compose.resources.StringResource
import com.stefan.floridaclassic.ui.difficultyLabelResource

internal enum class GameScreen { Kickoff, Playbook, Home, Drive }

internal data class DriveDifficultyUi(
    val id: DriveDifficulty,
    val label: StringResource,
    val yardsBetweenWaves: Int,
    val pressure: Int,
    val defendersPerWave: Int,
    val startingDefenders: Int,
    val rushDurationMillis: Int,
)

internal data class DriveHomeUiState(
    val options: List<DriveDifficultyUi>,
    val selected: DriveDifficultyUi,
)

internal class KickoffViewModel(
    screen: GameScreen = GameScreen.Kickoff,
    difficulty: DriveDifficulty = DriveDifficulty.Easy,
    private var playbookReturn: GameScreen = GameScreen.Kickoff,
) {
    var screen by mutableStateOf(screen)
        private set
    var difficulty by mutableStateOf(difficulty)
        private set

    val homeState: DriveHomeUiState
        get() = DriveHomeUiState(options, options.first { it.id == difficulty })

    val playbookBackLabel: StringResource
        get() = if (playbookReturn == GameScreen.Home) Res.string.home else Res.string.title_screen

    fun showHome() {
        screen = GameScreen.Home
    }

    fun showPlaybook() {
        playbookReturn = screen
        screen = GameScreen.Playbook
    }

    fun leavePlaybook() {
        screen = playbookReturn
    }

    fun selectDifficulty(option: DriveDifficulty) {
        difficulty = option
    }

    fun startDrive() {
        screen = GameScreen.Drive
    }

    fun advanceDifficulty() {
        difficulty.next?.let(::selectDifficulty)
    }

    companion object {
        private const val previewRushDistanceDp = 250f

        private val options = DriveDifficulty.entries.map { difficulty ->
            DriveDifficultyUi(
                id = difficulty,
                label = difficulty.difficultyLabelResource,
                yardsBetweenWaves = difficulty.yardsBetweenWaves,
                pressure = difficulty.ordinal + 1,
                defendersPerWave = difficulty.defendersPerWave,
                startingDefenders = DriveDifficulty.STARTING_DEFENDERS,
                rushDurationMillis = (previewRushDistanceDp / difficulty.defenderSpeedDp * 1000).toInt(),
            )
        }

        val saver: Saver<KickoffViewModel, Any> = listSaver(
            save = { listOf(it.screen.name, it.difficulty.name, it.playbookReturn.name) },
            restore = { (screen, difficulty, playbookReturn) ->
                KickoffViewModel(
                    GameScreen.valueOf(screen),
                    DriveDifficulty.valueOf(difficulty),
                    GameScreen.valueOf(playbookReturn),
                )
            },
        )
    }
}
