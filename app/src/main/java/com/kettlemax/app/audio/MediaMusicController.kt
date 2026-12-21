package com.kettlemax.app.audio

import android.content.Context
import android.media.AudioManager
import android.os.SystemClock
import android.view.KeyEvent

/**
 * Lightweight background media controller (Spotify, YouTube Music, Deezer, etc.)
 * using Android's standard AudioManager media key dispatch — requires zero extra permissions.
 */
class MediaMusicController(context: Context) {

    private val audioManager = context.applicationContext.getSystemService(Context.AUDIO_SERVICE) as AudioManager

    fun isMusicPlaying(): Boolean = runCatching { audioManager.isMusicActive }.getOrDefault(false)

    fun playPause() = dispatchKey(KeyEvent.KEYCODE_MEDIA_PLAY_PAUSE)

    fun nextTrack() = dispatchKey(KeyEvent.KEYCODE_MEDIA_NEXT)

    fun previousTrack() = dispatchKey(KeyEvent.KEYCODE_MEDIA_PREVIOUS)

    private fun dispatchKey(keyCode: Int) {
        val now = SystemClock.uptimeMillis()
        runCatching {
            audioManager.dispatchMediaKeyEvent(KeyEvent(now, now, KeyEvent.ACTION_DOWN, keyCode, 0))
            audioManager.dispatchMediaKeyEvent(KeyEvent(now, now + 20L, KeyEvent.ACTION_UP, keyCode, 0))
        }
    }
}
