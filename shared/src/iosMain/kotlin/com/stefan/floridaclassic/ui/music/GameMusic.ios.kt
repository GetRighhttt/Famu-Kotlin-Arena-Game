package com.stefan.floridaclassic.ui.music

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import com.stefan.floridaclassic.resources.Res
import kotlinx.cinterop.ExperimentalForeignApi
import platform.AVFAudio.AVAudioPlayer
import platform.AVFAudio.AVAudioSession
import platform.AVFAudio.AVAudioSessionCategoryAmbient
import platform.Foundation.NSURL
import platform.Foundation.NSUserDefaults

/**
 * Loops the soundtrack within an ambient audio session, which follows the
 * user's Silent mode and mixes with other audio.
 *
 * @author Stefan Bayne
 * @since 2026-12-05
 */
@Composable
internal actual fun rememberMusicOutput(): MusicOutput = remember { IosMusicOutput() }

@OptIn(ExperimentalForeignApi::class)
private class IosMusicOutput : MusicOutput {
    private val preferences = NSUserDefaults.standardUserDefaults
    private var player: AVAudioPlayer? = null

    override fun readEnabled(): Boolean =
        preferences.objectForKey(MUSIC_ENABLED_KEY) == null || preferences.boolForKey(MUSIC_ENABLED_KEY)

    override fun saveEnabled(enabled: Boolean) {
        preferences.setBool(enabled, forKey = MUSIC_ENABLED_KEY)
    }

    override fun setPlaying(playing: Boolean) {
        if (!playing) {
            player?.pause()
            return
        }
        if (player == null) {
            val file = NSURL.URLWithString(Res.getUri(SOUNDTRACK_PATH)) ?: return
            AVAudioSession.sharedInstance().setCategory(AVAudioSessionCategoryAmbient, error = null)
            player = AVAudioPlayer(contentsOfURL = file, error = null)?.apply {
                numberOfLoops = -1
                volume = MUSIC_VOLUME
            }
        }
        player?.play()
    }

    override fun close() {
        player?.stop()
        player = null
    }
}
