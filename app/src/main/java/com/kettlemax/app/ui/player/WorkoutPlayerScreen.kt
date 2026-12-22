package com.kettlemax.app.ui.player

import android.app.Activity
import android.view.WindowManager
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Headphones
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.NotificationsOff
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.RecordVoiceOver
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.SkipNext
import androidx.compose.material.icons.filled.SkipPrevious
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material.icons.filled.VoiceOverOff
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableDoubleStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.kettlemax.app.audio.HardwareControlAction
import com.kettlemax.app.audio.HardwareControlBus
import com.kettlemax.app.audio.MediaMusicController
import com.kettlemax.app.audio.WorkoutAudioCoach
import com.kettlemax.app.data.ExercisePerformanceLog
import com.kettlemax.app.data.catalog.ExerciseCatalog
import com.kettlemax.app.domain.engine.AdjustableKettlebellEngine
import com.kettlemax.app.domain.model.ExercisePhase
import com.kettlemax.app.domain.model.PlateInventory
import com.kettlemax.app.domain.model.TempoMode
import com.kettlemax.app.domain.model.WeightTier
import com.kettlemax.app.domain.model.WorkoutExerciseStep
import com.kettlemax.app.domain.model.WorkoutFormat
import com.kettlemax.app.domain.model.WorkoutPlan
import com.kettlemax.app.ui.components.KettlebellExerciseCanvas
import com.kettlemax.app.ui.components.ScienceInfoIcon
import kotlinx.coroutines.delay

private data class FlattenedPlayerBlock(
    val step: WorkoutExerciseStep,
    val setNumber: Int,
    val totalSets: Int,
    val sideLabel: String? = null, // "Bras Gauche" / "Bras Droit" for unilateral
    val restAfterSeconds: Int
)

private enum class PlayerState {
    WORK, REST
}

@Composable
fun WorkoutPlayerScreen(
    plan: WorkoutPlan,
    adjustableMode: Boolean,
    plateInventory: PlateInventory,
    initialVoiceEnabled: Boolean,
    initialBeepsEnabled: Boolean,
    preferredVoiceName: String?,
    speechRate: Float,
    shokzAudioMode: Boolean,
    shokzVolumeControl: Boolean,
    onExit: () -> Unit,
    onWorkoutFinished: (
        durationSeconds: Int,
        totalReps: Int,
        totalTonnageKg: Int,
        exerciseLogs: List<ExercisePerformanceLog>
    ) -> Unit
) {
    val context = LocalContext.current

    // Keep screen awake during workout!
    DisposableEffect(context) {
        val window = (context as? Activity)?.window
        window?.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        onDispose {
            window?.clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        }
    }

    var voiceEnabled by remember { mutableStateOf(initialVoiceEnabled) }
    var beepsEnabled by remember { mutableStateOf(initialBeepsEnabled) }
    var selectedTempo by remember { mutableStateOf(TempoMode.NORMAL) }
    var liveTempoCue by remember { mutableStateOf<String?>(null) }

    val audioCoach = remember {
        WorkoutAudioCoach(
            context = context,
            voiceEnabled = initialVoiceEnabled,
            beepsEnabled = initialBeepsEnabled,
            shokzModeEnabled = shokzAudioMode,
            preferredVoiceName = preferredVoiceName,
            speechRate = speechRate
        )
    }
    val musicController = remember { MediaMusicController(context) }
    var isMusicActive by remember { mutableStateOf(musicController.isMusicPlaying()) }
    LaunchedEffect(Unit) {
        while (true) {
            isMusicActive = musicController.isMusicPlaying()
            delay(2000L)
        }
    }
    val bluetoothConnected = remember { audioCoach.isBluetoothHeadsetConnected() }
    DisposableEffect(Unit) {
        onDispose { audioCoach.release() }
    }
    DisposableEffect(shokzVolumeControl) {
        HardwareControlBus.captureVolumeButtons = shokzVolumeControl
        onDispose { HardwareControlBus.captureVolumeButtons = false }
    }
    LaunchedEffect(voiceEnabled, beepsEnabled, shokzAudioMode) {
        audioCoach.voiceEnabled = voiceEnabled
        audioCoach.beepsEnabled = beepsEnabled
        audioCoach.shokzModeEnabled = shokzAudioMode
        audioCoach.applyVoiceProfile()
    }

    // Flatten plan into executable blocks (handles Sets/Reps, Circuit/HIIT, EMOM, Complex & L/R sides)
    val blocks = remember(plan) { buildExecutionQueue(plan) }

    var currentIndex by remember { mutableIntStateOf(0) }
    var playerState by remember { mutableStateOf(PlayerState.WORK) }
    var isPaused by remember { mutableStateOf(false) }
    var totalElapsedSeconds by remember { mutableIntStateOf(0) }
    var showExitDialog by remember { mutableStateOf(false) }

    val currentBlock = blocks.getOrNull(currentIndex)
    val isPlateChangeBlock = currentBlock?.step?.isPlateChangeStep == true
    val currentExercise = remember(currentBlock) {
        if (currentBlock == null || currentBlock.step.isPlateChangeStep) null
        else ExerciseCatalog.findById(currentBlock.step.exerciseId)
    }

    // Live adjustable reps & weight for the current set (0.5 kg precision in adjustable mode!)
    var liveReps by remember(currentIndex) {
        mutableIntStateOf(currentBlock?.step?.reps ?: 10)
    }
    var liveWeightKg by remember(currentIndex) {
        mutableDoubleStateOf(currentBlock?.step?.weightKg ?: plan.weightKg)
    }

    // Countdown timer for timed work blocks, EMOM, plate change, or rest periods
    var remainingSeconds by remember(currentIndex, playerState) {
        val initial = when {
            currentBlock == null -> 0
            playerState == PlayerState.REST -> currentBlock.restAfterSeconds
            currentBlock.step.isTimed -> currentBlock.step.workSeconds ?: 35
            plan.format == WorkoutFormat.EMOM && currentBlock.step.phase == ExercisePhase.MAIN -> 60
            else -> 0
        }
        mutableIntStateOf(initial)
    }

    // Performance accumulator: (exerciseId, reps, exactWeightKg)
    val loggedSets = remember { mutableStateListOf<Triple<String, Int, Double>>() }

    fun finishWorkoutNow() {
        audioCoach.announceWorkoutComplete()
        val totalReps = loggedSets.sumOf { it.second }
        val totalTonnage = loggedSets.sumOf { (it.second * it.third).toInt() }
        val groupedLogs = loggedSets.groupBy { it.first }.map { (exId, entries) ->
            val maxW = entries.maxOfOrNull { it.third } ?: 0.0
            val bestReps = entries.filter { kotlin.math.abs(it.third - maxW) < 0.01 }.maxOfOrNull { it.second } ?: 0
            val vol = entries.sumOf { (it.second * it.third).toInt() }
            ExercisePerformanceLog(exId, maxW, bestReps, vol)
        }
        onWorkoutFinished(
            totalElapsedSeconds.coerceAtLeast(1),
            totalReps,
            totalTonnage,
            groupedLogs
        )
    }

    fun recordCurrentSet() {
        val blk = blocks.getOrNull(currentIndex) ?: return
        if (blk.step.phase == ExercisePhase.MAIN && !blk.step.isPlateChangeStep) {
            val effectiveReps = if (blk.step.isTimed) {
                ((blk.step.workSeconds ?: 30) / 3).coerceAtLeast(4)
            } else {
                liveReps
            }
            loggedSets.add(Triple(blk.step.exerciseId, effectiveReps, liveWeightKg))
        }
    }

    fun moveToNextBlock() {
        if (currentIndex + 1 >= blocks.size) {
            finishWorkoutNow()
        } else {
            val prevBlock = blocks[currentIndex]
            currentIndex += 1
            playerState = PlayerState.WORK
            val nextBlock = blocks[currentIndex]
            if (nextBlock.step.isPlateChangeStep) {
                audioCoach.playRestBell()
                audioCoach.speak("Changement de disques. ${nextBlock.step.plateChangeInstruction.orEmpty()} Tu as 60 secondes.")
            } else {
                val nextEx = ExerciseCatalog.findById(nextBlock.step.exerciseId)
                if (prevBlock.step.exerciseId == nextBlock.step.exerciseId && nextBlock.sideLabel != null && prevBlock.sideLabel != nextBlock.sideLabel) {
                    audioCoach.announceSideSwitch(nextBlock.sideLabel)
                } else {
                    val hint = if (nextBlock.step.isTimed) "${nextBlock.step.workSeconds ?: 35} secondes" else "${nextBlock.step.reps} répétitions"
                    audioCoach.announceExerciseStart(nextEx.name, nextBlock.sideLabel, hint, exerciseId = nextEx.id)
                }
            }
        }
    }

    fun completeWorkBlock() {
        val blk = blocks.getOrNull(currentIndex) ?: return
        recordCurrentSet()
        if (currentIndex + 1 >= blocks.size) {
            finishWorkoutNow()
        } else if (blk.restAfterSeconds > 0 && !blocks[currentIndex + 1].step.isPlateChangeStep) {
            playerState = PlayerState.REST
            val nextEx = ExerciseCatalog.findById(blocks[currentIndex + 1].step.exerciseId)
            audioCoach.announceRest(blk.restAfterSeconds, nextEx.name, nextExerciseId = nextEx.id)
        } else {
            moveToNextBlock()
        }
    }

    // Hands-free Shokz / Bluetooth hardware button listener (Vol+ = Complete/Skip, Vol- = Pause/Resume)
    LaunchedEffect(Unit) {
        HardwareControlBus.actions.collect { action ->
            when (action) {
                HardwareControlAction.COMPLETE_OR_SKIP -> {
                    if (isPlateChangeBlock) {
                        moveToNextBlock()
                    } else if (playerState == PlayerState.WORK && currentExercise != null) {
                        completeWorkBlock()
                    } else {
                        moveToNextBlock()
                    }
                }
                HardwareControlAction.TOGGLE_PAUSE -> {
                    isPaused = !isPaused
                    if (isPaused) audioCoach.announcePause() else audioCoach.announceResume()
                }
            }
        }
    }

    // Synchronized Scientific Tempo & Hardstyle Breathing Coach in Shokz (3-1-1 / 4-2-1)
    LaunchedEffect(currentIndex, playerState, isPaused, selectedTempo) {
        liveTempoCue = null
        if (selectedTempo == TempoMode.NORMAL || isPaused || playerState != PlayerState.WORK) return@LaunchedEffect
        val blk = blocks.getOrNull(currentIndex) ?: return@LaunchedEffect
        if (blk.step.isTimed || blk.step.isPlateChangeStep || blk.step.phase != ExercisePhase.MAIN) return@LaunchedEffect

        delay(1800L)
        for (rep in 1..liveReps) {
            if (isPaused || selectedTempo == TempoMode.NORMAL) break

            // Eccentric lowering phase (Inhale)
            liveTempoCue = "Rep $rep/$liveReps · INSPIRE — Descends (${selectedTempo.eccentricSec}s)"
            audioCoach.announceTempoPhase("down")
            for (sec in selectedTempo.eccentricSec downTo 1) {
                if (isPaused || selectedTempo == TempoMode.NORMAL) break
                liveTempoCue = "Rep $rep/$liveReps · INSPIRE — Descends ($sec)"
                if (sec < selectedTempo.eccentricSec) audioCoach.playCountdownTick()
                delay(1000L)
            }

            // Isometric pause phase (Bracing)
            if (selectedTempo.pauseSec > 0 && !isPaused && selectedTempo != TempoMode.NORMAL) {
                liveTempoCue = "Rep $rep/$liveReps · GAINE — Pause (${selectedTempo.pauseSec}s)"
                audioCoach.announceTempoPhase("hold")
                delay(selectedTempo.pauseSec * 1000L)
            }

            // Concentric explosive push phase (Exhale)
            if (!isPaused && selectedTempo != TempoMode.NORMAL) {
                liveTempoCue = "Rep $rep/$liveReps · EXPIRE — Pousse !"
                audioCoach.announceTempoPhase("push")
                delay(selectedTempo.concentricSec * 1000L + 600L)
            }
        }
        liveTempoCue = null
    }

    // Initial voice announcement
    LaunchedEffect(Unit) {
        delay(350)
        val first = blocks.firstOrNull()
        if (first != null && !first.step.isPlateChangeStep) {
            val ex = ExerciseCatalog.findById(first.step.exerciseId)
            audioCoach.announceExerciseStart(ex.name, first.sideLabel, exerciseId = ex.id)
        }
    }

    // Global elapsed timer
    LaunchedEffect(isPaused) {
        while (!isPaused) {
            delay(1000L)
            totalElapsedSeconds += 1
        }
    }

    // Active countdown ticker (timed work, EMOM, or Rest)
    val isCountdownActive = remember(currentBlock, playerState, plan.format) {
        if (currentBlock == null) false
        else playerState == PlayerState.REST ||
            currentBlock.step.isTimed ||
            (plan.format == WorkoutFormat.EMOM && currentBlock.step.phase == ExercisePhase.MAIN)
    }

    LaunchedEffect(currentIndex, playerState, isPaused, isCountdownActive) {
        if (!isCountdownActive || isPaused) return@LaunchedEffect
        while (!isPaused && remainingSeconds > 0) {
            delay(1000L)
            remainingSeconds -= 1
            if (remainingSeconds in 1..3) {
                audioCoach.playCountdownTick()
            } else if (playerState == PlayerState.WORK && remainingSeconds == (currentBlock?.step?.workSeconds ?: 0) / 2 && remainingSeconds >= 10) {
                audioCoach.announceHalfway()
            }
            if (remainingSeconds <= 0) {
                if (isPlateChangeBlock) {
                    moveToNextBlock()
                } else if (playerState == PlayerState.WORK && currentExercise != null) {
                    completeWorkBlock()
                } else {
                    moveToNextBlock()
                }
                break
            }
        }
    }

    if (currentBlock == null) {
        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Button(onClick = onExit) { Text("Retour") }
        }
        return
    }

    val nextExerciseName = blocks.getOrNull(currentIndex + 1)?.let { next ->
        if (next.step.isPlateChangeStep) "Changement de disques" else ExerciseCatalog.findById(next.step.exerciseId).name
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .safeDrawingPadding()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Top HUD: Close, Progress, Elapsed Time, Audio Toggles
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = { showExitDialog = true }) {
                Icon(Icons.Default.Close, contentDescription = "Quitter")
            }
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = "${currentBlock.step.phase.label.uppercase()} · ${currentIndex + 1}/${blocks.size}",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.primary
                )
                Text(
                    text = formatClock(totalElapsedSeconds),
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Row {
                IconButton(onClick = { voiceEnabled = !voiceEnabled }) {
                    Icon(
                        imageVector = if (voiceEnabled) Icons.Default.RecordVoiceOver else Icons.Default.VoiceOverOff,
                        contentDescription = "Voix",
                        tint = if (voiceEnabled) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                IconButton(onClick = { beepsEnabled = !beepsEnabled }) {
                    Icon(
                        imageVector = if (beepsEnabled) Icons.Default.NotificationsActive else Icons.Default.NotificationsOff,
                        contentDescription = "Bips",
                        tint = if (beepsEnabled) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }

        LinearProgressIndicator(
            progress = { (currentIndex + 1).toFloat() / blocks.size.coerceAtLeast(1).toFloat() },
            modifier = Modifier
                .fillMaxWidth()
                .height(6.dp)
                .clip(RoundedCornerShape(4.dp)),
            color = MaterialTheme.colorScheme.primary,
            trackColor = MaterialTheme.colorScheme.surfaceContainerHighest
        )

        // Shokz / Hands-Free status strip
        if (shokzAudioMode || shokzVolumeControl || bluetoothConnected) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    color = MaterialTheme.colorScheme.surfaceContainerHigh,
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Headphones,
                            contentDescription = null,
                            tint = if (bluetoothConnected) MaterialTheme.colorScheme.tertiary else MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(14.dp)
                        )
                        Text(
                            text = buildString {
                                append(if (bluetoothConnected) "Shokz BT" else "Mode Shokz")
                                if (shokzVolumeControl) append(" · Vol+ Valider · Vol- Pause")
                            },
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
                if (playerState == PlayerState.WORK && currentBlock.step.phase == ExercisePhase.MAIN && !currentBlock.step.isTimed && !isPlateChangeBlock) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Surface(
                            onClick = {
                                val modes = TempoMode.entries
                                val next = modes[(selectedTempo.ordinal + 1) % modes.size]
                                selectedTempo = next
                                audioCoach.speak("Tempo ${next.label}")
                            },
                            color = if (selectedTempo != TempoMode.NORMAL) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceContainerHigh,
                            shape = RoundedCornerShape(10.dp)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Speed,
                                    contentDescription = null,
                                    tint = if (selectedTempo != TempoMode.NORMAL) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.size(14.dp)
                                )
                                Text(
                                    text = "Tempo ${selectedTempo.shortLabel}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (selectedTempo != TempoMode.NORMAL) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                        ScienceInfoIcon(
                            title = "Tempo Scientifique (${selectedTempo.label})",
                            methodSummary = "Appuie sur « Tempo » pour basculer entre Normal, 3-1-1 (3s descente, 1s pause, 1s montée) et 4-2-1 (4s descente, 2s pause, 1s montée), dictés à la voix dans ton Shokz.",
                            scientificBenefit = selectedTempo.scientificExplanation,
                            iconSize = 16.dp
                        )
                    }
                }
            }
        }

        // Slim integrated Music Mini-Controller (Spotify / YouTube Music / Deezer)
        Surface(
            color = MaterialTheme.colorScheme.surfaceContainer,
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 2.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.MusicNote,
                        contentDescription = null,
                        tint = if (isMusicActive) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(16.dp)
                    )
                    Text(
                        text = if (isMusicActive) "Musique en cours" else "Contrôle musique",
                        style = MaterialTheme.typography.labelMedium,
                        color = if (isMusicActive) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(
                        onClick = { musicController.previousTrack() },
                        modifier = Modifier.size(36.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.SkipPrevious,
                            contentDescription = "Piste précédente",
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    IconButton(
                        onClick = {
                            musicController.playPause()
                            isMusicActive = !isMusicActive
                        },
                        modifier = Modifier.size(36.dp)
                    ) {
                        Icon(
                            imageVector = if (isMusicActive) Icons.Default.Pause else Icons.Default.PlayArrow,
                            contentDescription = "Lecture / Pause musique",
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                    IconButton(
                        onClick = { musicController.nextTrack() },
                        modifier = Modifier.size(36.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.SkipNext,
                            contentDescription = "Piste suivante",
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }
        }

        if (isPlateChangeBlock) {
            // DEDICATED DECATHLON 12-24 KG PLATE CHANGE TRANSITION SCREEN
            Column(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Icon(
                    imageVector = Icons.Default.Build,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(56.dp)
                )
                Spacer(Modifier.height(12.dp))
                Text(
                    text = "CHANGEMENT DE DISQUES",
                    style = MaterialTheme.typography.headlineMedium,
                    color = MaterialTheme.colorScheme.primary,
                    textAlign = TextAlign.Center
                )
                Spacer(Modifier.height(8.dp))
                Text(
                    text = formatClock(remainingSeconds),
                    style = MaterialTheme.typography.displayLarge,
                    color = MaterialTheme.colorScheme.onBackground
                )
                Spacer(Modifier.height(16.dp))
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = MaterialTheme.colorScheme.primaryContainer,
                    border = BorderStroke(1.5.dp, MaterialTheme.colorScheme.primary),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = currentBlock.step.plateChangeInstruction.orEmpty(),
                            style = MaterialTheme.typography.titleLarge,
                            color = MaterialTheme.colorScheme.primary,
                            textAlign = TextAlign.Center
                        )
                        if (currentBlock.step.adaptationNote != null) {
                            Text(
                                text = currentBlock.step.adaptationNote,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onPrimaryContainer,
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                }
                Spacer(Modifier.height(14.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    OutlinedButton(onClick = { remainingSeconds += 30 }) { Text("+30s") }
                }
            }
            Button(
                onClick = { moveToNextBlock() },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(60.dp),
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary
                )
            ) {
                Icon(Icons.Default.Check, contentDescription = null)
                Spacer(Modifier.size(8.dp))
                Text("DISQUES VERROUILLÉS · CONTINUER", fontWeight = FontWeight.ExtraBold)
            }
        } else if (playerState == PlayerState.WORK && currentExercise != null) {
            // WORK PHASE UI
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(10.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = currentExercise.name,
                    style = MaterialTheme.typography.headlineMedium,
                    textAlign = TextAlign.Center,
                    maxLines = 2
                )

                // Set & Side badges
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        color = MaterialTheme.colorScheme.surfaceContainerHigh,
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Text(
                            text = "Série ${currentBlock.setNumber} / ${currentBlock.totalSets}",
                            style = MaterialTheme.typography.labelLarge,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                        )
                    }
                    if (currentBlock.sideLabel != null) {
                        Surface(
                            color = MaterialTheme.colorScheme.primary,
                            shape = RoundedCornerShape(10.dp)
                        ) {
                            Text(
                                text = currentBlock.sideLabel.uppercase(),
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.onPrimary,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                            )
                        }
                    }
                    if (currentBlock.step.phase == ExercisePhase.MAIN) {
                        Surface(
                            color = MaterialTheme.colorScheme.tertiaryContainer,
                            shape = RoundedCornerShape(10.dp)
                        ) {
                            Text(
                                text = AdjustableKettlebellEngine.formatKg(liveWeightKg),
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.tertiary,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                            )
                        }
                    }
                }

                // Live animated biomechanical exercise diagram
                KettlebellExerciseCanvas(
                    animationKind = currentExercise.animationKind,
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    isPlaying = !isPaused,
                    showPhaseBadge = true
                )

                // Giant legible readout (Floor-distance readable!)
                if (isCountdownActive) {
                    Text(
                        text = formatClock(remainingSeconds),
                        style = MaterialTheme.typography.displayLarge,
                        color = if (remainingSeconds <= 3) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary
                    )
                    if (plan.format == WorkoutFormat.EMOM && currentBlock.step.phase == ExercisePhase.MAIN) {
                        Text(
                            text = "Objectif dans la minute : $liveReps reps · puis repos",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                } else {
                    Text(
                        text = "$liveReps REPS",
                        style = MaterialTheme.typography.displayLarge,
                        color = MaterialTheme.colorScheme.primary
                    )
                }

                // Live adjustments for reps & weight on Main phase
                if (currentBlock.step.phase == ExercisePhase.MAIN) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        if (!currentBlock.step.isTimed) {
                            LiveStepperChip(
                                label = "Reps",
                                value = "$liveReps",
                                onMinus = { liveReps = (liveReps - 1).coerceAtLeast(1) },
                                onPlus = { liveReps = (liveReps + 1).coerceAtMost(50) },
                                modifier = Modifier.weight(1f)
                            )
                        }
                        LiveStepperChip(
                            label = "Poids",
                            value = AdjustableKettlebellEngine.formatKg(liveWeightKg),
                            onMinus = {
                                liveWeightKg = if (adjustableMode) {
                                    (liveWeightKg - 0.5).coerceAtLeast(AdjustableKettlebellEngine.BASE_KG)
                                } else {
                                    WeightTier.fromKg(liveWeightKg.toInt()).previousTier().kg.toDouble()
                                }
                            },
                            onPlus = {
                                liveWeightKg = if (adjustableMode) {
                                    (liveWeightKg + 0.5).coerceAtMost(AdjustableKettlebellEngine.MAX_KG)
                                } else {
                                    WeightTier.fromKg(liveWeightKg.toInt()).nextTier().kg.toDouble()
                                }
                            },
                            modifier = Modifier.weight(1f)
                        )
                    }
                }

                // Live Tempo & Hardstyle Breathing Pill (when 3-1-1 or 4-2-1 active)
                if (liveTempoCue != null) {
                    Surface(
                        color = MaterialTheme.colorScheme.tertiaryContainer,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = liveTempoCue.orEmpty(),
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.tertiary,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                        )
                    }
                }

                // Key coaching & hardstyle breathing cue with long-press info
                Surface(
                    color = MaterialTheme.colorScheme.surfaceContainer,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = "💡 ${currentExercise.executionSteps.firstOrNull().orEmpty()} · ${currentExercise.breathingCue}",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.weight(1f),
                            maxLines = 2
                        )
                        ScienceInfoIcon(
                            title = "Respiration Hardstyle & Bracing",
                            methodSummary = currentExercise.breathingCue,
                            scientificBenefit = "La pression intra-abdominale (bracing + expiration puissante sur l'effort) rigidifie la colonne vertébrale à 360° et augmente la production de force des hanches et épaules (McGill, 2012).",
                            iconSize = 16.dp
                        )
                    }
                }
            }

            // Bottom Action Bar (Work)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedButton(
                    onClick = { isPaused = !isPaused },
                    modifier = Modifier.height(60.dp),
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Icon(
                        imageVector = if (isPaused) Icons.Default.PlayArrow else Icons.Default.Pause,
                        contentDescription = if (isPaused) "Reprendre" else "Pause"
                    )
                }
                Button(
                    onClick = { completeWorkBlock() },
                    modifier = Modifier
                        .weight(1f)
                        .height(60.dp),
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.primary,
                        contentColor = MaterialTheme.colorScheme.onPrimary
                    )
                ) {
                    Icon(Icons.Default.Check, contentDescription = null)
                    Spacer(Modifier.size(8.dp))
                    Text(
                        text = if (currentIndex + 1 >= blocks.size) "TERMINER LA SÉANCE" else "SÉRIE TERMINÉE",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.ExtraBold
                    )
                }
            }
        } else {
            // REST PHASE UI
            Column(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Text(
                    text = "RÉCUPÉRATION",
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.tertiary
                )
                Spacer(Modifier.height(12.dp))
                Text(
                    text = formatClock(remainingSeconds),
                    style = MaterialTheme.typography.displayLarge,
                    color = if (remainingSeconds <= 3) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onBackground
                )
                Spacer(Modifier.height(16.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    OutlinedButton(onClick = { remainingSeconds = (remainingSeconds - 15).coerceAtLeast(3) }) {
                        Text("-15s")
                    }
                    OutlinedButton(onClick = { remainingSeconds += 15 }) {
                        Text("+15s")
                    }
                }
                Spacer(Modifier.height(28.dp))
                if (nextExerciseName != null) {
                    val nextBlk = blocks[currentIndex + 1]
                    val nextEx = ExerciseCatalog.findById(nextBlk.step.exerciseId)
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = MaterialTheme.colorScheme.surfaceContainer,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(14.dp),
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            KettlebellExerciseCanvas(
                                animationKind = nextEx.animationKind,
                                modifier = Modifier.size(64.dp),
                                isPlaying = true,
                                showPhaseBadge = false
                            )
                            Column {
                                Text(
                                    text = "À SUIVRE",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.primary
                                )
                                Text(
                                    text = nextExerciseName,
                                    style = MaterialTheme.typography.titleMedium
                                )
                                Text(
                                    text = "Série ${nextBlk.setNumber}/${nextBlk.totalSets}" +
                                        (nextBlk.sideLabel?.let { " · $it" } ?: ""),
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedButton(
                    onClick = { isPaused = !isPaused },
                    modifier = Modifier.height(58.dp),
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Icon(if (isPaused) Icons.Default.PlayArrow else Icons.Default.Pause, contentDescription = null)
                }
                Button(
                    onClick = { moveToNextBlock() },
                    modifier = Modifier
                        .weight(1f)
                        .height(58.dp),
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Icon(Icons.Default.SkipNext, contentDescription = null)
                    Spacer(Modifier.size(6.dp))
                    Text("PASSER LE REPOS", fontWeight = FontWeight.ExtraBold)
                }
            }
        }
    }

    if (showExitDialog) {
        AlertDialog(
            onDismissRequest = { showExitDialog = false },
            title = { Text("Arrêter la séance ?") },
            text = {
                Text(
                    if (loggedSets.isNotEmpty()) {
                        "Tu as déjà complété ${loggedSets.size} séries. Veux-tu sauvegarder ce que tu as fait ou quitter sans enregistrer ?"
                    } else {
                        "Quitter le lecteur de séance ?"
                    }
                )
            },
            confirmButton = {
                if (loggedSets.isNotEmpty()) {
                    TextButton(onClick = {
                        showExitDialog = false
                        finishWorkoutNow()
                    }) {
                        Text("Terminer & enregistrer")
                    }
                } else {
                    TextButton(onClick = {
                        showExitDialog = false
                        onExit()
                    }) {
                        Text("Quitter")
                    }
                }
            },
            dismissButton = {
                Row {
                    if (loggedSets.isNotEmpty()) {
                        TextButton(onClick = {
                            showExitDialog = false
                            onExit()
                        }) {
                            Text("Abandonner", color = MaterialTheme.colorScheme.error)
                        }
                    }
                    TextButton(onClick = { showExitDialog = false }) {
                        Text("Continuer")
                    }
                }
            }
        )
    }
}

@Composable
private fun LiveStepperChip(
    label: String,
    value: String,
    onMinus: () -> Unit,
    onPlus: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(12.dp),
        color = MaterialTheme.colorScheme.surfaceContainer
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 6.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            IconButton(onClick = onMinus, modifier = Modifier.size(34.dp)) {
                Icon(Icons.Default.Remove, contentDescription = "Moins", modifier = Modifier.size(18.dp))
            }
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Text(value, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            }
            IconButton(onClick = onPlus, modifier = Modifier.size(34.dp)) {
                Icon(Icons.Default.Add, contentDescription = "Plus", modifier = Modifier.size(18.dp))
            }
        }
    }
}

private fun formatClock(seconds: Int): String {
    val safe = seconds.coerceAtLeast(0)
    val mins = safe / 60
    val secs = safe % 60
    return "%02d:%02d".format(mins, secs)
}

private fun buildExecutionQueue(plan: WorkoutPlan): List<FlattenedPlayerBlock> = buildList {
    // 1. Warmup
    if (plan.includeWarmup) {
        plan.warmupSteps.forEach { step ->
            val ex = ExerciseCatalog.findById(step.exerciseId)
            if (ex.isUnilateral) {
                add(FlattenedPlayerBlock(step, 1, 1, "Côté Gauche", 5))
                add(FlattenedPlayerBlock(step, 1, 1, "Côté Droit", step.restSeconds))
            } else {
                add(FlattenedPlayerBlock(step, 1, 1, null, step.restSeconds))
            }
        }
    }

    // 2. Main workout according to format
    when (plan.format) {
        WorkoutFormat.SETS_REPS -> {
            plan.mainSteps.forEach { step ->
                if (step.isPlateChangeStep) {
                    add(FlattenedPlayerBlock(step, 1, 1, null, 0))
                } else {
                    val ex = ExerciseCatalog.findById(step.exerciseId)
                    for (s in 1..step.sets) {
                        if (ex.isUnilateral) {
                            add(FlattenedPlayerBlock(step, s, step.sets, "Bras Gauche", 0))
                            add(FlattenedPlayerBlock(step, s, step.sets, "Bras Droit", step.restSeconds))
                        } else {
                            add(FlattenedPlayerBlock(step, s, step.sets, null, step.restSeconds))
                        }
                    }
                }
            }
        }

        WorkoutFormat.CIRCUIT_HIIT -> {
            val rounds = plan.circuitRounds ?: plan.mainSteps.firstOrNull()?.sets ?: 3
            for (r in 1..rounds) {
                plan.mainSteps.forEachIndexed { idx, step ->
                    val ex = ExerciseCatalog.findById(step.exerciseId)
                    val isLastInRound = idx == plan.mainSteps.lastIndex
                    val restAfter = if (isLastInRound) (step.restSeconds + 35) else step.restSeconds
                    if (ex.isUnilateral) {
                        val sideLabel = if (r % 2 == 1) "Bras Gauche" else "Bras Droit"
                        add(FlattenedPlayerBlock(step, r, rounds, sideLabel, restAfter))
                    } else {
                        add(FlattenedPlayerBlock(step, r, rounds, null, restAfter))
                    }
                }
            }
        }

        WorkoutFormat.EMOM -> {
            val totalMinutes = plan.emomMinutes ?: (plan.mainSteps.size * 3)
            if (plan.mainSteps.isNotEmpty()) {
                for (m in 0 until totalMinutes) {
                    val step = plan.mainSteps[m % plan.mainSteps.size]
                    val ex = ExerciseCatalog.findById(step.exerciseId)
                    val roundNum = (m / plan.mainSteps.size) + 1
                    val totalRounds = (totalMinutes + plan.mainSteps.size - 1) / plan.mainSteps.size
                    val side = if (ex.isUnilateral) {
                        if (roundNum % 2 == 1) "Bras Gauche" else "Bras Droit"
                    } else null
                    add(FlattenedPlayerBlock(step, roundNum, totalRounds, side, 0))
                }
            }
        }

        WorkoutFormat.COMPLEX -> {
            val rounds = plan.mainSteps.firstOrNull()?.sets ?: 4
            for (r in 1..rounds) {
                // Full flow on Left, then Right without putting KB down, then full rest
                plan.mainSteps.forEachIndexed { idx, step ->
                    val isLast = idx == plan.mainSteps.lastIndex
                    val side = if (r % 2 == 1) "Enchaînement Gauche" else "Enchaînement Droit"
                    val rest = if (isLast) step.restSeconds else 0
                    add(FlattenedPlayerBlock(step, r, rounds, side, rest))
                }
            }
        }
    }

    // 3. Cooldown
    if (plan.includeCooldown) {
        plan.cooldownSteps.forEach { step ->
            val ex = ExerciseCatalog.findById(step.exerciseId)
            if (ex.isUnilateral) {
                add(FlattenedPlayerBlock(step, 1, 1, "Côté Gauche", 5))
                add(FlattenedPlayerBlock(step, 1, 1, "Côté Droit", step.restSeconds))
            } else {
                add(FlattenedPlayerBlock(step, 1, 1, null, step.restSeconds))
            }
        }
    }
}
