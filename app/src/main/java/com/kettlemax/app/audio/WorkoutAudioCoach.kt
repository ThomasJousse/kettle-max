package com.kettlemax.app.audio

import android.content.Context
import android.content.Intent
import android.media.AudioAttributes
import android.media.AudioDeviceInfo
import android.media.AudioFocusRequest
import android.media.AudioManager
import android.media.ToneGenerator
import android.os.Build
import android.os.Handler
import android.os.Looper
import android.provider.Settings
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import android.speech.tts.Voice
import java.util.Locale
import java.util.UUID

data class FrenchVoiceOption(
    val id: String,
    val label: String,
    val quality: Int,
    val isNetwork: Boolean
)

class WorkoutAudioCoach(
    context: Context,
    var voiceEnabled: Boolean = true,
    var beepsEnabled: Boolean = true,
    var shokzModeEnabled: Boolean = true,
    var preferredVoiceName: String? = null,
    var speechRate: Float = 0.98f,
    private val onVoicesLoaded: ((List<FrenchVoiceOption>, String?) -> Unit)? = null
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
            toneGenerator = ToneGenerator(AudioManager.STREAM_MUSIC, if (shokzModeEnabled) 65 else 80)
        }
    }

    override fun onInit(status: Int) {
        if (status == TextToSpeech.SUCCESS) {
            val res = tts?.setLanguage(Locale.FRANCE)
            ttsReady = res != TextToSpeech.LANG_MISSING_DATA && res != TextToSpeech.LANG_NOT_SUPPORTED
            tts?.setAudioAttributes(audioAttributes)
            tts?.setOnUtteranceProgressListener(object : UtteranceProgressListener() {
                override fun onStart(utteranceId: String?) {}
                override fun onDone(utteranceId: String?) {
                    if (utteranceId != "shokz_lead_in") {
                        abandonDuckFocus()
                    }
                }
                @Deprecated("Deprecated in Java")
                override fun onError(utteranceId: String?) {
                    abandonDuckFocus()
                }
            })

            val available = listFrenchVoices()
            val selectedId = selectBestOrPreferredVoice()
            applyVoiceProfile()
            mainHandler.post {
                onVoicesLoaded?.invoke(available, selectedId)
            }
        }
    }

    fun listFrenchVoices(): List<FrenchVoiceOption> {
        val voices = runCatching { tts?.voices?.toList().orEmpty() }.getOrDefault(emptyList())
        val french = voices
            .filter { v ->
                v.locale?.language.equals("fr", ignoreCase = true) &&
                    !v.features.contains(TextToSpeech.Engine.KEY_FEATURE_NOT_INSTALLED)
            }
            .sortedWith(
                compareByDescending<Voice> { it.locale.country.equals("FR", ignoreCase = true) }
                    .thenByDescending { it.quality }
                    .thenBy { it.isNetworkConnectionRequired }
                    .thenBy { it.name }
            )

        return french.mapIndexed { idx, voice ->
            val qualityBadge = when {
                voice.quality >= Voice.QUALITY_VERY_HIGH -> "Neurale HD+"
                voice.quality >= Voice.QUALITY_HIGH -> "Neurale HD"
                voice.quality >= Voice.QUALITY_NORMAL -> "Standard"
                else -> "Légère"
            }
            val modeBadge = if (voice.isNetworkConnectionRequired) "Réseau" else "Hors-ligne"
            val region = voice.locale.country.takeIf { it.isNotBlank() && it != "FR" }?.let { " ($it)" }.orEmpty()
            FrenchVoiceOption(
                id = voice.name,
                label = "Voix ${idx + 1}$region · $qualityBadge ($modeBadge)",
                quality = voice.quality,
                isNetwork = voice.isNetworkConnectionRequired
            )
        }
    }

    fun selectBestOrPreferredVoice(): String? {
        val engine = tts ?: return null
        val voices = runCatching { engine.voices?.toList().orEmpty() }.getOrDefault(emptyList())
        val installedFrench = voices.filter { v ->
            v.locale?.language.equals("fr", ignoreCase = true) &&
                !v.features.contains(TextToSpeech.Engine.KEY_FEATURE_NOT_INSTALLED)
        }
        if (installedFrench.isEmpty()) return null

        val chosen = preferredVoiceName?.let { target ->
            installedFrench.firstOrNull { it.name == target }
        } ?: installedFrench
            .sortedWith(
                compareByDescending<Voice> { it.locale.country.equals("FR", ignoreCase = true) }
                    .thenByDescending { it.quality }
                    // Prefer local offline HD neural voices first so it works identically without internet
                    .thenBy { it.isNetworkConnectionRequired }
            )
            .firstOrNull()

        if (chosen != null) {
            runCatching { engine.voice = chosen }
        }
        return chosen?.name
    }

    fun updateVoiceSelection(voiceName: String?, rate: Float) {
        preferredVoiceName = voiceName
        speechRate = rate.coerceIn(0.8f, 1.2f)
        selectBestOrPreferredVoice()
        applyVoiceProfile()
    }

    fun applyVoiceProfile() {
        // Keep pitch strictly at 1.0f so Google neural voices sound completely natural (not metallic)
        tts?.setPitch(1.0f)
        tts?.setSpeechRate(speechRate.coerceIn(0.8f, 1.2f))
    }

    fun isBluetoothHeadsetConnected(): Boolean {
        val outputs = audioManager.getDevices(AudioManager.GET_DEVICES_OUTPUTS)
        return outputs.any { dev ->
            dev.type == AudioDeviceInfo.TYPE_BLUETOOTH_A2DP ||
                dev.type == AudioDeviceInfo.TYPE_BLUETOOTH_SCO ||
                (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S && dev.type == AudioDeviceInfo.TYPE_BLE_HEADSET)
        }
    }

    fun speak(text: String, flush: Boolean = true) {
        if (!voiceEnabled || !ttsReady || text.isBlank()) return
        applyVoiceProfile()
        requestDuckFocus()

        if (shokzModeEnabled && flush) {
            // 240ms silent lead-in wakes Bluetooth A2DP on Shokz so the first syllable is never clipped
            tts?.playSilentUtterance(240L, TextToSpeech.QUEUE_FLUSH, "shokz_lead_in")
            tts?.speak(text, TextToSpeech.QUEUE_ADD, null, UUID.randomUUID().toString())
        } else {
            val mode = if (flush) TextToSpeech.QUEUE_FLUSH else TextToSpeech.QUEUE_ADD
            tts?.speak(text, mode, null, UUID.randomUUID().toString())
        }
    }

    fun playCountdownTick() {
        if (!beepsEnabled) return
        requestDuckFocus()
        runCatching {
            toneGenerator?.startTone(ToneGenerator.TONE_PROP_BEEP, if (shokzModeEnabled) 85 else 105)
        }
        scheduleFocusRelease(180L)
    }

    fun playStartBell() {
        if (!beepsEnabled) return
        requestDuckFocus()
        runCatching {
            toneGenerator?.startTone(ToneGenerator.TONE_PROP_ACK, if (shokzModeEnabled) 190 else 250)
        }
        scheduleFocusRelease(320L)
    }

    fun playRestBell() {
        if (!beepsEnabled) return
        requestDuckFocus()
        runCatching {
            toneGenerator?.startTone(ToneGenerator.TONE_PROP_BEEP2, if (shokzModeEnabled) 180 else 230)
        }
        scheduleFocusRelease(300L)
    }

    fun announceExerciseStart(name: String, sideLabel: String? = null, repsOrSecondsHint: String? = null) {
        playStartBell()
        val message = buildString {
            append(name)
            if (sideLabel != null) append(", $sideLabel")
            append(". ")
            if (repsOrSecondsHint != null) append("$repsOrSecondsHint, ")
            append("c'est parti !")
        }
        speak(message)
    }

    fun announceSideSwitch(nextSide: String) {
        playStartBell()
        speak("Très bien, on change de côté : $nextSide.")
    }

    fun announceRest(seconds: Int, nextExerciseName: String?) {
        playRestBell()
        val msg = if (nextExerciseName != null) {
            "Repos, $seconds secondes. Respire bien. Prochain mouvement : $nextExerciseName."
        } else {
            "Repos, $seconds secondes. Respire bien."
        }
        speak(msg)
    }

    fun announceWorkoutComplete() {
        playStartBell()
        speak("Super séance, c'est terminé ! Prends le temps de souffler.")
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

    companion object {
        fun openSystemTtsSettings(context: Context) {
            val ttsIntent = Intent("com.android.settings.TTS_SETTINGS").apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            val started = runCatching { context.startActivity(ttsIntent) }.isSuccess
            if (!started) {
                runCatching {
                    context.startActivity(
                        Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS).apply {
                            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                        }
                    )
                }
            }
        }
    }
}
