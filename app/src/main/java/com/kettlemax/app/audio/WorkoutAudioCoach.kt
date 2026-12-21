package com.kettlemax.app.audio

import android.content.Context
import android.media.AudioAttributes
import android.media.AudioFocusRequest
import android.media.AudioManager
import android.media.ToneGenerator
import android.os.Handler
import android.os.Looper
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import java.util.Locale
import java.util.UUID

class WorkoutAudioCoach(
    context: Context,
    var voiceEnabled: Boolean = true,
    var beepsEnabled: Boolean = true
) : TextToSpeech.OnInitListener {

    private val appContext = context.applicationContext
    private val audioManager = appContext.getSystemService(Context.AUDIO_SERVICE) as AudioManager
    private val mainHandler = Handler(Looper.getMainLooper())
    private var tts: TextToSpeech? = null
    private var ttsReady = false
    private var toneGenerator: ToneGenerator? = null

    private val audioAttributes = AudioAttributes.Builder()
        .setUsage(AudioAttributes.USAGE_ASSISTANCE_NAVIGATION_GUIDANCE)
        .setContentType(AudioAttributes.CONTENT_TYPE_SPEECH)
        .build()

    private val duckFocusRequest: AudioFocusRequest = AudioFocusRequest.Builder(
        AudioManager.AUDIOFOCUS_GAIN_TRANSIENT_MAY_DUCK
    )
        .setAudioAttributes(audioAttributes)
        .setAcceptsDelayedFocusGain(false)
        .setOnAudioFocusChangeListener { }
        .build()

    init {
        runCatching {
            tts = TextToSpeech(appContext, this)
        }
        runCatching {
            toneGenerator = ToneGenerator(AudioManager.STREAM_MUSIC, 80)
        }
    }

    override fun onInit(status: Int) {
        if (status == TextToSpeech.SUCCESS) {
            val res = tts?.setLanguage(Locale.FRANCE)
            ttsReady = res != TextToSpeech.LANG_MISSING_DATA && res != TextToSpeech.LANG_NOT_SUPPORTED
            tts?.setSpeechRate(1.05f)
            tts?.setAudioAttributes(audioAttributes)
            tts?.setOnUtteranceProgressListener(object : UtteranceProgressListener() {
                override fun onStart(utteranceId: String?) {}
                override fun onDone(utteranceId: String?) {
                    abandonDuckFocus()
                }
                @Deprecated("Deprecated in Java")
                override fun onError(utteranceId: String?) {
                    abandonDuckFocus()
                }
            })
        }
    }

    fun speak(text: String, flush: Boolean = true) {
        if (!voiceEnabled || !ttsReady || text.isBlank()) return
        requestDuckFocus()
        val mode = if (flush) TextToSpeech.QUEUE_FLUSH else TextToSpeech.QUEUE_ADD
        tts?.speak(text, mode, null, UUID.randomUUID().toString())
    }

    fun playCountdownTick() {
        if (!beepsEnabled) return
        requestDuckFocus()
        runCatching {
            toneGenerator?.startTone(ToneGenerator.TONE_PROP_BEEP, 110)
        }
        scheduleFocusRelease(180L)
    }

    fun playStartBell() {
        if (!beepsEnabled) return
        requestDuckFocus()
        runCatching {
            toneGenerator?.startTone(ToneGenerator.TONE_PROP_ACK, 260)
        }
        scheduleFocusRelease(320L)
    }

    fun playRestBell() {
        if (!beepsEnabled) return
        requestDuckFocus()
        runCatching {
            toneGenerator?.startTone(ToneGenerator.TONE_PROP_BEEP2, 240)
        }
        scheduleFocusRelease(300L)
    }

    fun announceExerciseStart(name: String, sideLabel: String? = null) {
        playStartBell()
        val message = if (sideLabel != null) {
            "$name. $sideLabel. C'est parti !"
        } else {
            "$name. C'est parti !"
        }
        speak(message)
    }

    fun announceSideSwitch(nextSide: String) {
        playStartBell()
        speak("Change de côté ! $nextSide.")
    }

    fun announceRest(seconds: Int, nextExerciseName: String?) {
        playRestBell()
        val msg = if (nextExerciseName != null) {
            "Repos $seconds secondes. Prochain exercice : $nextExerciseName."
        } else {
            "Repos $seconds secondes."
        }
        speak(msg)
    }

    fun announceWorkoutComplete() {
        playStartBell()
        speak("Séance terminée ! Bravo, beau travail.")
    }

    private fun requestDuckFocus() {
        runCatching {
            audioManager.requestAudioFocus(duckFocusRequest)
        }
    }

    private fun abandonDuckFocus() {
        runCatching {
            audioManager.abandonAudioFocusRequest(duckFocusRequest)
        }
    }

    private fun scheduleFocusRelease(delayMs: Long) {
        mainHandler.postDelayed({ abandonDuckFocus() }, delayMs)
    }

    fun release() {
        abandonDuckFocus()
        runCatching {
            tts?.stop()
            tts?.shutdown()
        }
        runCatching {
            toneGenerator?.release()
        }
        tts = null
        toneGenerator = null
    }
}
