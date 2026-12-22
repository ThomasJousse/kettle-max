package com.kettlemax.app.audio

import android.content.Context
import android.content.Intent
import android.media.AudioAttributes
import android.media.AudioDeviceInfo
import android.media.AudioFocusRequest
import android.media.AudioManager
import android.media.MediaPlayer
import android.media.ToneGenerator
import android.os.Build
import android.os.Handler
import android.os.Looper
import android.provider.Settings
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import android.speech.tts.Voice
import java.util.ArrayDeque
import java.util.Locale
import java.util.UUID
import kotlin.math.abs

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

    private var mediaPlayer: MediaPlayer? = null
    private val clipQueue = ArrayDeque<String>()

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

    private fun studioFolder(): String? = when (preferredVoiceName) {
        null, STUDIO_MALE_ID -> "male"
        STUDIO_FEMALE_ID -> "female"
        else -> null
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
        val studioOptions = listOf(
            FrenchVoiceOption(
                id = STUDIO_MALE_ID,
                label = "Coach Homme · Studio Neurale (Recommandé)",
                quality = 1000,
                isNetwork = false
            ),
            FrenchVoiceOption(
                id = STUDIO_FEMALE_ID,
                label = "Coach Femme · Studio Neurale (Hors-ligne)",
                quality = 999,
                isNetwork = false
            )
        )

        val voices = runCatching { tts?.voices?.toList().orEmpty() }.getOrDefault(emptyList())
        val systemFrench = voices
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
            .take(4)
            .mapIndexed { idx, voice ->
                val qualityBadge = when {
                    voice.quality >= Voice.QUALITY_VERY_HIGH -> "Système HD+"
                    voice.quality >= Voice.QUALITY_HIGH -> "Système HD"
                    else -> "Système"
                }
                FrenchVoiceOption(
                    id = voice.name,
                    label = "Android ${idx + 1} · $qualityBadge",
                    quality = voice.quality,
                    isNetwork = voice.isNetworkConnectionRequired
                )
            }

        return studioOptions + systemFrench
    }

    fun selectBestOrPreferredVoice(): String? {
        val engine = tts ?: return preferredVoiceName ?: STUDIO_MALE_ID
        val voices = runCatching { engine.voices?.toList().orEmpty() }.getOrDefault(emptyList())
        val installedFrench = voices.filter { v ->
            v.locale?.language.equals("fr", ignoreCase = true) &&
                !v.features.contains(TextToSpeech.Engine.KEY_FEATURE_NOT_INSTALLED)
        }
        val targetSystemVoice = if (preferredVoiceName != null && preferredVoiceName != STUDIO_MALE_ID && preferredVoiceName != STUDIO_FEMALE_ID) {
            installedFrench.firstOrNull { it.name == preferredVoiceName }
        } else null

        val chosen = targetSystemVoice ?: installedFrench
            .sortedWith(
                compareByDescending<Voice> { it.locale.country.equals("FR", ignoreCase = true) }
                    .thenByDescending { it.quality }
                    .thenBy { it.isNetworkConnectionRequired }
            )
            .firstOrNull()

        if (chosen != null) {
            runCatching { engine.voice = chosen }
        }
        return preferredVoiceName ?: STUDIO_MALE_ID
    }

    fun updateVoiceSelection(voiceName: String?, rate: Float) {
        preferredVoiceName = voiceName
        speechRate = rate.coerceIn(0.85f, 1.2f)
        selectBestOrPreferredVoice()
        applyVoiceProfile()
    }

    fun applyVoiceProfile() {
        tts?.setPitch(1.0f)
        tts?.setSpeechRate(speechRate.coerceIn(0.85f, 1.2f))
    }

    fun isBluetoothHeadsetConnected(): Boolean {
        val outputs = audioManager.getDevices(AudioManager.GET_DEVICES_OUTPUTS)
        return outputs.any { dev ->
            dev.type == AudioDeviceInfo.TYPE_BLUETOOTH_A2DP ||
                dev.type == AudioDeviceInfo.TYPE_BLUETOOTH_SCO ||
                (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S && dev.type == AudioDeviceInfo.TYPE_BLE_HEADSET)
        }
    }

    /**
     * Plays a sequence of Studio Neural MP3 clips bundled in assets/voice_pack/{male|female}/.
     * Falls back seamlessly to Android HD TTS if a system voice is selected or an asset is missing.
     */
    private fun playStudioClipsOrFallback(clipKeys: List<String>, fallbackText: String) {
        if (!voiceEnabled) return
        val folder = studioFolder()
        if (folder == null) {
            speak(fallbackText)
            return
        }

        val paths = clipKeys.map { "voice_pack/$folder/$it.mp3" }
        val allExist = paths.all { assetExists(it) }
        if (!allExist) {
            speak(fallbackText)
            return
        }

        mainHandler.post {
            stopMediaPlayback()
            tts?.stop()
            clipQueue.clear()
            paths.forEach { clipQueue.addLast(it) }
            requestDuckFocus()
            val delayMs = if (shokzModeEnabled) 160L else 0L
            mainHandler.postDelayed({ playNextClipInQueue() }, delayMs)
        }
    }

    private fun assetExists(path: String): Boolean = runCatching {
        appContext.assets.openFd(path).close()
        true
    }.getOrDefault(false)

    private fun playNextClipInQueue() {
        val nextPath = clipQueue.pollFirst()
        if (nextPath == null) {
            abandonDuckFocus()
            return
        }
        runCatching {
            val afd = appContext.assets.openFd(nextPath)
            val mp = MediaPlayer().apply {
                setAudioAttributes(audioAttributes)
                setDataSource(afd.fileDescriptor, afd.startOffset, afd.length)
                afd.close()
                setOnPreparedListener { player ->
                    runCatching {
                        player.playbackParams = player.playbackParams.setSpeed(speechRate.coerceIn(0.85f, 1.2f))
                    }
                    player.start()
                }
                setOnCompletionListener { player ->
                    runCatching { player.release() }
                    if (mediaPlayer === player) mediaPlayer = null
                    playNextClipInQueue()
                }
                setOnErrorListener { player, _, _ ->
                    runCatching { player.release() }
                    if (mediaPlayer === player) mediaPlayer = null
                    playNextClipInQueue()
                    true
                }
                prepareAsync()
            }
            mediaPlayer = mp
        }.onFailure {
            playNextClipInQueue()
        }
    }

    private fun stopMediaPlayback() {
        clipQueue.clear()
        runCatching {
            mediaPlayer?.stop()
            mediaPlayer?.release()
        }
        mediaPlayer = null
    }

    fun speak(text: String, flush: Boolean = true) {
        if (!voiceEnabled || !ttsReady || text.isBlank()) return
        if (flush) mainHandler.post { stopMediaPlayback() }
        applyVoiceProfile()
        requestDuckFocus()

        if (shokzModeEnabled && flush) {
            tts?.playSilentUtterance(220L, TextToSpeech.QUEUE_FLUSH, "shokz_lead_in")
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

    fun announceSample() {
        playStartBell()
        playStudioClipsOrFallback(
            listOf("cue_sample"),
            "Salut ! Je suis ton coach Kettle Max. Bras gauche, dix répétitions, c'est parti !"
        )
    }

    fun announceExerciseStart(
        name: String,
        sideLabel: String? = null,
        repsOrSecondsHint: String? = null,
        exerciseId: String? = null
    ) {
        playStartBell()
        val fallback = buildString {
            append(name)
            if (sideLabel != null) append(", $sideLabel")
            append(". ")
            if (repsOrSecondsHint != null) append("$repsOrSecondsHint, ")
            append("c'est parti !")
        }
        if (exerciseId != null) {
            val clips = mutableListOf("ex_$exerciseId")
            sideCueKey(sideLabel)?.let { clips.add(it) }
            clips.add("cue_go")
            playStudioClipsOrFallback(clips, fallback)
        } else {
            speak(fallback)
        }
    }

    fun announceSideSwitch(nextSide: String) {
        playStartBell()
        val switchKey = when {
            nextSide.contains("Bras Gauche", ignoreCase = true) -> "cue_switch_left_arm"
            nextSide.contains("Bras Droit", ignoreCase = true) -> "cue_switch_right_arm"
            nextSide.contains("Gauche", ignoreCase = true) -> "cue_switch_left_side"
            else -> "cue_switch_right_side"
        }
        playStudioClipsOrFallback(listOf(switchKey), "Très bien, on change de côté : $nextSide.")
    }

    fun announceRest(seconds: Int, nextExerciseName: String?, nextExerciseId: String? = null) {
        playRestBell()
        val nearestRest = REST_CLIPS.minByOrNull { abs(it - seconds) } ?: 60
        val clips = mutableListOf("rest_$nearestRest")
        if (nextExerciseId != null) {
            clips.add("cue_next")
            clips.add("ex_$nextExerciseId")
        }
        val fallback = if (nextExerciseName != null) {
            "Repos, $seconds secondes. Respire bien. Prochain mouvement : $nextExerciseName."
        } else {
            "Repos, $seconds secondes. Respire bien."
        }
        playStudioClipsOrFallback(clips, fallback)
    }

    fun announceHalfway() {
        playStudioClipsOrFallback(listOf("cue_halfway"), "Mi-temps, tiens bon !")
    }

    fun announcePause() {
        playStudioClipsOrFallback(listOf("cue_pause"), "Pause.")
    }

    fun announceResume() {
        playStudioClipsOrFallback(listOf("cue_resume"), "Reprise, c'est parti !")
    }

    fun announceTempoPhase(phase: String) {
        when (phase) {
            "down" -> playStudioClipsOrFallback(listOf("tempo_down"), "Descends.")
            "hold" -> playStudioClipsOrFallback(listOf("tempo_hold"), "Pause.")
            "push" -> {
                playStartBell()
                playStudioClipsOrFallback(listOf("tempo_push"), "Pousse !")
            }
        }
    }

    fun announceCountdownNumber(n: Int) {
        playCountdownTick()
        if (n in 1..3) {
            playStudioClipsOrFallback(listOf("count_$n"), "$n")
        }
    }

    fun announceRecStart() {
        playStartBell()
        playStudioClipsOrFallback(listOf("cue_rec_start"), "Enregistrement, c'est parti !")
    }

    fun announceRecDone() {
        playRestBell()
        playStudioClipsOrFallback(listOf("cue_rec_done"), "Parfait, analyse au ralenti prête.")
    }

    fun announceWorkoutComplete() {
        playStartBell()
        playStudioClipsOrFallback(
            listOf("cue_complete"),
            "Super séance, c'est terminé ! Prends le temps de bien souffler."
        )
    }

    private fun sideCueKey(sideLabel: String?): String? = when {
        sideLabel == null -> null
        sideLabel.contains("Bras Gauche", ignoreCase = true) -> "cue_left_arm"
        sideLabel.contains("Bras Droit", ignoreCase = true) -> "cue_right_arm"
        sideLabel.contains("Gauche", ignoreCase = true) -> "cue_left_side"
        sideLabel.contains("Droit", ignoreCase = true) -> "cue_right_side"
        else -> null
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
        mainHandler.post { stopMediaPlayback() }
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
        const val STUDIO_MALE_ID = "studio_male"
        const val STUDIO_FEMALE_ID = "studio_female"
        private val REST_CLIPS = listOf(10, 20, 25, 30, 45, 60, 75, 90, 105, 120, 135, 150)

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
