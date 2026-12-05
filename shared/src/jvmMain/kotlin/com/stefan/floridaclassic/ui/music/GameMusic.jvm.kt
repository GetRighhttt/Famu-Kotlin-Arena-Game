package com.stefan.floridaclassic.ui.music

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import com.stefan.floridaclassic.resources.Res
import java.net.URI
import java.util.prefs.Preferences
import javax.sound.sampled.AudioSystem
import javax.sound.sampled.Clip
import javax.sound.sampled.FloatControl
import kotlin.math.log10

/**
 * Plays the bundled PCM loop with Java Sound and keeps the choice in desktop
 * preferences. A missing audio output leaves the game playable.
 *
 * @author Stefan Bayne
 * @since 2026-12-05
 */
@Composable
internal actual fun rememberMusicOutput(): MusicOutput = remember { DesktopMusicOutput() }

private class DesktopMusicOutput : MusicOutput {
    private val preferences = Preferences.userRoot().node("com/stefan/floridaclassic")
    private var clip: Clip? = null

    override fun readEnabled(): Boolean = preferences.getBoolean(MUSIC_ENABLED_KEY, true)

    override fun saveEnabled(enabled: Boolean) {
        preferences.putBoolean(MUSIC_ENABLED_KEY, enabled)
    }

    override fun setPlaying(playing: Boolean) {
        if (!playing) {
            clip?.stop()
            return
        }
        val current = clip ?: loadClip()?.also { clip = it } ?: return
        current.loop(Clip.LOOP_CONTINUOUSLY)
    }

    private fun loadClip(): Clip? = runCatching {
        val clip = AudioSystem.getClip()
        try {
            val file = URI(Res.getUri(SOUNDTRACK_PATH)).toURL()
            AudioSystem.getAudioInputStream(file).use { clip.open(it) }
            if (clip.isControlSupported(FloatControl.Type.MASTER_GAIN)) {
                val gain = clip.getControl(FloatControl.Type.MASTER_GAIN) as FloatControl
                gain.value = (20 * log10(MUSIC_VOLUME)).coerceIn(gain.minimum, gain.maximum)
            }
            clip
        } catch (error: Exception) {
            clip.close()
            throw error
        }
    }.getOrNull()

    override fun close() {
        clip?.close()
        clip = null
    }
}
