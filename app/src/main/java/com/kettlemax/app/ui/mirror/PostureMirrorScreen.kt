package com.kettlemax.app.ui.mirror

import android.Manifest
import android.content.pm.PackageManager
import android.media.MediaPlayer
import android.net.Uri
import android.widget.VideoView
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.camera.core.CameraSelector
import androidx.camera.core.Preview
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.video.FileOutputOptions
import androidx.camera.video.Quality
import androidx.camera.video.QualitySelector
import androidx.camera.video.Recorder
import androidx.camera.video.Recording
import androidx.camera.video.VideoCapture
import androidx.camera.video.VideoRecordEvent
import androidx.camera.view.PreviewView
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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Cameraswitch
import androidx.compose.material.icons.filled.FiberManualRecord
import androidx.compose.material.icons.filled.Replay
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.kettlemax.app.audio.WorkoutAudioCoach
import com.kettlemax.app.data.catalog.ExerciseCatalog
import com.kettlemax.app.ui.components.KettlebellExerciseCanvas
import com.kettlemax.app.ui.components.ScienceInfoIcon
import kotlinx.coroutines.delay
import java.io.File

private enum class MirrorPhase {
    LIVE_PREVIEW,
    COUNTDOWN,
    RECORDING,
    REVIEW_PLAYBACK
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PostureMirrorScreen(
    exerciseId: String,
    shokzAudioMode: Boolean,
    preferredVoiceName: String? = null,
    speechRate: Float = 0.98f,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val exercise = remember(exerciseId) { ExerciseCatalog.findById(exerciseId) }

    var hasCameraPermission by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED
        )
    }
    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        hasCameraPermission = granted
    }

    LaunchedEffect(Unit) {
        if (!hasCameraPermission) {
            permissionLauncher.launch(Manifest.permission.CAMERA)
        }
    }

    val coach = remember {
        WorkoutAudioCoach(
            context = context,
            voiceEnabled = true,
            beepsEnabled = true,
            shokzModeEnabled = shokzAudioMode,
            preferredVoiceName = preferredVoiceName,
            speechRate = speechRate
        )
    }
    val tempDir = remember { File(context.cacheDir, "mirror_temp").apply { mkdirs() } }
    val videoFile = remember { File(tempDir, "posture_check.mp4") }

    var phase by remember { mutableStateOf(MirrorPhase.LIVE_PREVIEW) }
    var useFrontCamera by remember { mutableStateOf(true) }
    var countdownSec by remember { mutableIntStateOf(3) }
    var recordSecondsLeft by remember { mutableIntStateOf(10) }
    var playbackSpeed by remember { mutableFloatStateOf(0.5f) }
    var activeMediaPlayer by remember { mutableStateOf<MediaPlayer?>(null) }

    var videoCapture by remember { mutableStateOf<VideoCapture<Recorder>?>(null) }
    var activeRecording by remember { mutableStateOf<Recording?>(null) }

    // Automatically delete temporary video when leaving screen (100% private & zero storage bloat)
    DisposableEffect(Unit) {
        onDispose {
            runCatching { activeRecording?.stop() }
            coach.release()
            runCatching { tempDir.deleteRecursively() }
        }
    }

    fun startRecordingNow() {
        val vc = videoCapture ?: return
        if (videoFile.exists()) videoFile.delete()
        val outputOptions = FileOutputOptions.Builder(videoFile).build()
        val executor = ContextCompat.getMainExecutor(context)
        phase = MirrorPhase.RECORDING
        recordSecondsLeft = 10
        coach.playStartBell()
        coach.speak("Enregistrement, c'est parti !")

        activeRecording = vc.output
            .prepareRecording(context, outputOptions)
            .start(executor) { event ->
                if (event is VideoRecordEvent.Finalize) {
                    activeRecording = null
                    if (!event.hasError() && videoFile.exists() && videoFile.length() > 0L) {
                        phase = MirrorPhase.REVIEW_PLAYBACK
                        coach.playRestBell()
                        coach.speak("Analyse au ralenti prête.")
                    } else {
                        phase = MirrorPhase.LIVE_PREVIEW
                    }
                }
            }
    }

    // 3s Countdown before recording so user can step back with the kettlebell
    LaunchedEffect(phase) {
        if (phase == MirrorPhase.COUNTDOWN) {
            countdownSec = 3
            while (countdownSec > 0 && phase == MirrorPhase.COUNTDOWN) {
                coach.playCountdownTick()
                coach.speak("$countdownSec")
                delay(1000L)
                countdownSec -= 1
            }
            if (phase == MirrorPhase.COUNTDOWN) {
                startRecordingNow()
            }
        } else if (phase == MirrorPhase.RECORDING) {
            while (recordSecondsLeft > 0 && phase == MirrorPhase.RECORDING) {
                delay(1000L)
                recordSecondsLeft -= 1
                if (recordSecondsLeft in 1..2) coach.playCountdownTick()
            }
            if (phase == MirrorPhase.RECORDING) {
                runCatching { activeRecording?.stop() }
            }
        }
    }

    // Apply playback speed change dynamically on the active MediaPlayer
    LaunchedEffect(playbackSpeed, activeMediaPlayer) {
        val mp = activeMediaPlayer ?: return@LaunchedEffect
        runCatching {
            mp.playbackParams = mp.playbackParams.setSpeed(playbackSpeed)
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text("Miroir Posture", maxLines = 1)
                        ScienceInfoIcon(
                            title = "Auto-analyse vidéo locale (0,5×)",
                            methodSummary = "Filme 10 secondes de ton mouvement après un décompte de 3s, puis compare-toi en boucle au ralenti 0,5× juste sous le schéma biomécanique de référence.",
                            scientificBenefit = "Le feedback visuel différé au ralenti corrige instantanément les défauts invisibles à sensation (dos arrondi au Deadlift, charnière trop tôt au Swing, poignet cassé au Press). La vidéo est 100 % locale et supprimée dès que tu quittes."
                        )
                    }
                },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Retour")
                    }
                },
                actions = {
                    if (phase == MirrorPhase.LIVE_PREVIEW) {
                        IconButton(onClick = { useFrontCamera = !useFrontCamera }) {
                            Icon(Icons.Default.Cameraswitch, contentDescription = "Changer de caméra")
                        }
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.background)
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            // TOP HALF: Reference Biomechanical Animation + Key Checkpoints
            Column(
                modifier = Modifier.weight(0.44f),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Text(
                    text = "RÉFÉRENCE : ${exercise.name.uppercase()}",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.primary
                )
                KettlebellExerciseCanvas(
                    animationKind = exercise.animationKind,
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    isPlaying = true,
                    showPhaseBadge = true
                )
                Text(
                    text = "✓ À vérifier : ${exercise.commonMistakes.firstOrNull() ?: exercise.executionSteps.firstOrNull().orEmpty()}",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1
                )
            }

            // BOTTOM HALF: Live CameraX Preview OR 0.5x Slow-Mo Review Playback
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(0.56f)
                    .clip(RoundedCornerShape(18.dp))
                    .background(MaterialTheme.colorScheme.surfaceContainerHigh),
                contentAlignment = Alignment.Center
            ) {
                if (!hasCameraPermission) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.padding(20.dp)
                    ) {
                        Text(
                            text = "Accès caméra requis pour le miroir technique local.",
                            style = MaterialTheme.typography.bodyMedium
                        )
                        Button(onClick = { permissionLauncher.launch(Manifest.permission.CAMERA) }) {
                            Text("Autoriser la caméra")
                        }
                    }
                } else if (phase == MirrorPhase.REVIEW_PLAYBACK && videoFile.exists()) {
                    AndroidView(
                        factory = { ctx ->
                            VideoView(ctx).apply {
                                setVideoURI(Uri.fromFile(videoFile))
                                setOnPreparedListener { mp ->
                                    mp.isLooping = true
                                    activeMediaPlayer = mp
                                    runCatching {
                                        mp.playbackParams = mp.playbackParams.setSpeed(playbackSpeed)
                                    }
                                    start()
                                }
                            }
                        },
                        modifier = Modifier.fillMaxSize()
                    )
                    Surface(
                        color = MaterialTheme.colorScheme.surface.copy(alpha = 0.8f),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .padding(10.dp)
                    ) {
                        Text(
                            text = if (playbackSpeed < 0.8f) "RALENTI 0,5×" else "NORMAL 1×",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                        )
                    }
                } else {
                    CameraPreviewView(
                        useFrontCamera = useFrontCamera,
                        lifecycleOwner = lifecycleOwner,
                        onVideoCaptureReady = { videoCapture = it }
                    )

                    if (phase == MirrorPhase.COUNTDOWN) {
                        Surface(
                            color = Color.Black.copy(alpha = 0.65f),
                            shape = RoundedCornerShape(20.dp)
                        ) {
                            Text(
                                text = "$countdownSec",
                                style = MaterialTheme.typography.displayLarge,
                                color = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.padding(horizontal = 28.dp, vertical = 14.dp)
                            )
                        }
                    }

                    if (phase == MirrorPhase.RECORDING) {
                        Surface(
                            color = MaterialTheme.colorScheme.error,
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier
                                .align(Alignment.TopStart)
                                .padding(10.dp)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(5.dp)
                            ) {
                                Icon(Icons.Default.FiberManualRecord, contentDescription = null, tint = Color.White, modifier = Modifier.size(12.dp))
                                Text("REC · ${recordSecondsLeft}s", style = MaterialTheme.typography.labelMedium, color = Color.White)
                            }
                        }
                    }
                }
            }

            // Bottom Action Bar
            when (phase) {
                MirrorPhase.LIVE_PREVIEW -> {
                    Button(
                        onClick = { phase = MirrorPhase.COUNTDOWN },
                        enabled = hasCameraPermission && videoCapture != null,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(54.dp),
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.primary,
                            contentColor = MaterialTheme.colorScheme.onPrimary
                        )
                    ) {
                        Icon(Icons.Default.FiberManualRecord, contentDescription = null)
                        Spacer(Modifier.size(8.dp))
                        Text("FILMER 10s (DÉCOMPTE 3s)", fontWeight = FontWeight.ExtraBold)
                    }
                }

                MirrorPhase.COUNTDOWN -> {
                    OutlinedButton(
                        onClick = { phase = MirrorPhase.LIVE_PREVIEW },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(54.dp),
                        shape = RoundedCornerShape(14.dp)
                    ) {
                        Text("Annuler le décompte")
                    }
                }

                MirrorPhase.RECORDING -> {
                    Button(
                        onClick = { runCatching { activeRecording?.stop() } },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(54.dp),
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)
                    ) {
                        Icon(Icons.Default.Stop, contentDescription = null)
                        Spacer(Modifier.size(8.dp))
                        Text("ARRÊTER & ANALYSER", fontWeight = FontWeight.ExtraBold)
                    }
                }

                MirrorPhase.REVIEW_PLAYBACK -> {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        FilterChip(
                            selected = playbackSpeed < 0.8f,
                            onClick = { playbackSpeed = 0.5f },
                            label = { Text("0,5× Ralenti") },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = MaterialTheme.colorScheme.primary,
                                selectedLabelColor = MaterialTheme.colorScheme.onPrimary
                            )
                        )
                        FilterChip(
                            selected = playbackSpeed >= 0.8f,
                            onClick = { playbackSpeed = 1.0f },
                            label = { Text("1× Normal") },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = MaterialTheme.colorScheme.primary,
                                selectedLabelColor = MaterialTheme.colorScheme.onPrimary
                            )
                        )
                        Spacer(Modifier.weight(1f))
                        Button(
                            onClick = {
                                activeMediaPlayer = null
                                phase = MirrorPhase.LIVE_PREVIEW
                            },
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Icon(Icons.Default.Replay, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.size(6.dp))
                            Text("Refilmer")
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun CameraPreviewView(
    useFrontCamera: Boolean,
    lifecycleOwner: androidx.lifecycle.LifecycleOwner,
    onVideoCaptureReady: (VideoCapture<Recorder>) -> Unit
) {
    val context = LocalContext.current
    val previewView = remember {
        PreviewView(context).apply {
            scaleType = PreviewView.ScaleType.FILL_CENTER
        }
    }

    LaunchedEffect(useFrontCamera) {
        val cameraProviderFuture = ProcessCameraProvider.getInstance(context)
        cameraProviderFuture.addListener({
            runCatching {
                val cameraProvider = cameraProviderFuture.get()
                val preview = Preview.Builder().build().also {
                    it.surfaceProvider = previewView.surfaceProvider
                }
                val recorder = Recorder.Builder()
                    .setQualitySelector(QualitySelector.from(Quality.HD))
                    .build()
                val vc = VideoCapture.withOutput(recorder)
                val selector = if (useFrontCamera) {
                    CameraSelector.DEFAULT_FRONT_CAMERA
                } else {
                    CameraSelector.DEFAULT_BACK_CAMERA
                }
                cameraProvider.unbindAll()
                cameraProvider.bindToLifecycle(lifecycleOwner, selector, preview, vc)
                onVideoCaptureReady(vc)
            }
        }, ContextCompat.getMainExecutor(context))
    }

    AndroidView(
        factory = { previewView },
        modifier = Modifier.fillMaxSize()
    )
}
