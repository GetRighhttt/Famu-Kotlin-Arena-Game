package com.stefan.floridaclassic.ui.music

import android.content.Context
import android.media.AudioAttributes
import android.media.AudioFocusRequest
import android.media.AudioManager
import android.media.MediaPlayer
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import com.stefan.floridaclassic.resources.Res
import java.io.IOException

/**
 * Plays the bundled music while Android grants audio focus to the game.
 * The activity can change screens without opening a second player.
 *
 * @author Stefan Bayne
 * @since 2026-12-05
 */
@Composable
internal actual fun rememberMusicOutput(): MusicOutput {
    val context = LocalContext.current.applicationContext
    return remember(context) { AndroidMusicOutput(context) }
}

private class AndroidMusicOutput(private val context: Context) : MusicOutput {
    private val preferences = context.getSharedPreferences("florida_klassic", Context.MODE_PRIVATE)
    private val audio = context.getSystemService(AudioManager::class.java)
    private val attributes = AudioAttributes.Builder()
        .setUsage(AudioAttributes.USAGE_GAME)
        .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
        .build()
    private val focusRequest = AudioFocusRequest.Builder(AudioManager.AUDIOFOCUS_GAIN)
        .setAudioAttributes(attributes)
        .setWillPauseWhenDucked(true)
        .setOnAudioFocusChangeListener { change ->
            hasFocus = change == AudioManager.AUDIOFOCUS_GAIN
            updatePlayer()
        }
        .build()
    private var playbackRequested = false
    private var hasFocus = false
    private var prepared = false
    private var player: MediaPlayer? = null

    override fun readEnabled(): Boolean = preferences.getBoolean(MUSIC_ENABLED_KEY, true)

    override fun saveEnabled(enabled: Boolean) {
        preferences.edit().putBoolean(MUSIC_ENABLED_KEY, enabled).apply()
    }

    override fun setPlaying(playing: Boolean) {
        if (playing == playbackRequested) return
        playbackRequested = playing
        hasFocus = if (playing) {
            audio.requestAudioFocus(focusRequest) == AudioManager.AUDIOFOCUS_REQUEST_GRANTED
        } else {
            audio.abandonAudioFocusRequest(focusRequest)
            false
        }
        updatePlayer()
    }

    private fun updatePlayer() {
        val shouldPlay = playbackRequested && hasFocus
        val current = player
        when {
            current == null && shouldPlay -> preparePlayer()
            current != null && prepared && shouldPlay && !current.isPlaying -> current.start()
            current != null && prepared && !shouldPlay && current.isPlaying -> current.pause()
        }
    }

    private fun preparePlayer() {
        val newPlayer = MediaPlayer()
        player = newPlayer
        try {
            val asset = Res.getUri(SOUNDTRACK_PATH).removePrefix("file:///android_asset/")
            context.assets.openFd(asset).use { descriptor ->
                newPlayer.setDataSource(descriptor.fileDescriptor, descriptor.startOffset, descriptor.length)
            }
            newPlayer.setAudioAttributes(attributes)
            newPlayer.isLooping = true
            newPlayer.setVolume(MUSIC_VOLUME, MUSIC_VOLUME)
            newPlayer.setOnPreparedListener {
                if (player === it) {
                    prepared = true
                    updatePlayer()
                }
            }
            newPlayer.setOnErrorListener { _, _, _ ->
                releasePlayer()
                audio.abandonAudioFocusRequest(focusRequest)
                hasFocus = false
                true
            }
            newPlayer.prepareAsync()
        } catch (_: IOException) {
            releasePlayer()
            audio.abandonAudioFocusRequest(focusRequest)
            hasFocus = false
        }
    }

    private fun releasePlayer() {
        prepared = false
        player?.release()
        player = null
    }

    override fun close() {
        setPlaying(false)
        releasePlayer()
    }
}
