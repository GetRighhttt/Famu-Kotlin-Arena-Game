package com.stefan.floridaclassic.ui.music

import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.platform.LocalWindowInfo

/**
 * Keeps the soundtrack preference and player alive while the game changes screens.
 * The platform owns playback and saves the player's choice across launches.
 *
 * @author Stefan Bayne
 * @since 2026-12-05
 */
internal class GameMusicState(enabled: Boolean, private val saveEnabled: (Boolean) -> Unit) {
    var enabled by mutableStateOf(enabled)
        private set

    fun setMusicEnabled(enabled: Boolean) {
        this.enabled = enabled
        saveEnabled(enabled)
    }
}

internal interface MusicOutput {
    fun readEnabled(): Boolean
    fun saveEnabled(enabled: Boolean)
    fun setPlaying(playing: Boolean)
    fun close()
}

internal const val SOUNDTRACK_PATH = "files/stadium_cadence.wav"
internal const val MUSIC_ENABLED_KEY = "music_enabled"
internal const val MUSIC_VOLUME = 0.32f

internal val LocalGameMusic = staticCompositionLocalOf<GameMusicState?> { null }

@Composable
internal expect fun rememberMusicOutput(): MusicOutput

@Composable
internal fun rememberGameMusic(): GameMusicState {
    val output = rememberMusicOutput()
    val state = remember(output) { GameMusicState(output.readEnabled(), output::saveEnabled) }
    val playing = state.enabled && LocalWindowInfo.current.isWindowFocused
    LaunchedEffect(output, playing) {
        output.setPlaying(playing)
    }
    DisposableEffect(output) {
        onDispose { output.close() }
    }
    return state
}
