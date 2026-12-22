package com.kettlemax.app.ui.workshop

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Science
import androidx.compose.material.icons.filled.Videocam
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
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
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.kettlemax.app.audio.WorkoutAudioCoach
import com.kettlemax.app.data.catalog.ExerciseCatalog
import com.kettlemax.app.data.catalog.TechniqueDrillCatalog
import com.kettlemax.app.domain.model.TechniqueDrill
import com.kettlemax.app.ui.components.KettlebellExerciseCanvas
import com.kettlemax.app.ui.components.ScienceInfoIcon
import kotlinx.coroutines.delay

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TechniqueWorkshopScreen(
    initialDrillId: String?,
    shokzAudioMode: Boolean,
    preferredVoiceName: String? = null,
    speechRate: Float = 0.98f,
    onBack: () -> Unit,
    onOpenMirror: (String) -> Unit
) {
    var activeDrill by remember(initialDrillId) {
        mutableStateOf(initialDrillId?.let { TechniqueDrillCatalog.findById(it) })
    }

    if (activeDrill == null) {
        Scaffold(
            topBar = {
                TopAppBar(
                    title = {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text("Atelier Technique")
                            ScienceInfoIcon(
                                title = "Apprentissage moteur segmenté",
                                methodSummary = "Décompose les mouvements techniques (Turkish Get-Up, Swing, Clean, Squat) phase par phase, guidés à la voix dans ton Shokz, d'abord à vide puis avec ta kettlebell.",
                                scientificBenefit = "La pratique segmentée avec feedback auditif réduit les erreurs biomécaniques précoces (charnière de hanche, réception Rack, stabilité scapulaire — St-Onge 2019, McGill 2012)."
                            )
                        }
                    },
                    navigationIcon = {
                        IconButton(onClick = onBack) {
                            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Retour")
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.background)
                )
            }
        ) { padding ->
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                item {
                    Text(
                        text = "Choisis un mouvement technique à travailler étape par étape (guidage vocal Shokz inclus) :",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                items(TechniqueDrillCatalog.drills, key = { it.id }) { drill ->
                    val ex = ExerciseCatalog.findById(drill.exerciseId)
                    Card(
                        onClick = { activeDrill = drill },
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                        shape = RoundedCornerShape(16.dp)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(14.dp),
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            KettlebellExerciseCanvas(
                                animationKind = ex.animationKind,
                                modifier = Modifier.size(68.dp),
                                isPlaying = true,
                                showPhaseBadge = false
                            )
                            Column(
                                modifier = Modifier.weight(1f),
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Text(drill.title, style = MaterialTheme.typography.titleMedium)
                                Text(
                                    text = drill.subtitle,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Text(
                                    text = "${drill.phases.size} étapes guidées" +
                                        if (drill.recommendedEmptyHandFirst) " · Recommandé à vide d'abord" else "",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }
                        }
                    }
                }
            }
        }
    } else {
        GuidedDrillPlayer(
            drill = activeDrill!!,
            shokzAudioMode = shokzAudioMode,
            preferredVoiceName = preferredVoiceName,
            speechRate = speechRate,
            onBack = {
                if (initialDrillId != null) onBack() else activeDrill = null
            },
            onOpenMirror = { onOpenMirror(activeDrill!!.exerciseId) }
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun GuidedDrillPlayer(
    drill: TechniqueDrill,
    shokzAudioMode: Boolean,
    preferredVoiceName: String?,
    speechRate: Float,
    onBack: () -> Unit,
    onOpenMirror: () -> Unit
) {
    val context = LocalContext.current
    val exercise = remember(drill) { ExerciseCatalog.findById(drill.exerciseId) }

    var phaseIndex by remember(drill) { mutableIntStateOf(0) }
    var isPlaying by remember(drill) { mutableStateOf(false) }
    var emptyHandMode by remember(drill) { mutableStateOf(drill.recommendedEmptyHandFirst) }
    var secondsLeft by remember(drill, phaseIndex) {
        mutableIntStateOf(drill.phases[phaseIndex].holdSeconds)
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
    DisposableEffect(Unit) {
        onDispose { coach.release() }
    }

    val currentPhase = drill.phases[phaseIndex]

    LaunchedEffect(isPlaying, phaseIndex) {
        if (!isPlaying) return@LaunchedEffect
        val phase = drill.phases[phaseIndex]
        coach.playStartBell()
        coach.speak("Étape ${phase.stepNumber}. ${phase.title}. ${phase.voiceCue}")
        secondsLeft = phase.holdSeconds
        while (isPlaying && secondsLeft > 0) {
            delay(1000L)
            secondsLeft -= 1
            if (secondsLeft == 1) coach.playCountdownTick()
        }
        if (isPlaying) {
            if (phaseIndex + 1 < drill.phases.size) {
                phaseIndex += 1
            } else {
                isPlaying = false
                coach.announceWorkoutComplete()
            }
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(drill.title, maxLines = 1) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Retour")
                    }
                },
                actions = {
                    IconButton(onClick = onOpenMirror) {
                        Icon(
                            Icons.Default.Videocam,
                            contentDescription = "Miroir Caméra",
                            tint = MaterialTheme.colorScheme.primary
                        )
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
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Mode selector: Empty hand vs Kettlebell
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                FilterChip(
                    selected = emptyHandMode,
                    onClick = { emptyHandMode = true },
                    label = { Text("À vide (sans charge)") },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = MaterialTheme.colorScheme.tertiary,
                        selectedLabelColor = MaterialTheme.colorScheme.onTertiary
                    )
                )
                FilterChip(
                    selected = !emptyHandMode,
                    onClick = { emptyHandMode = false },
                    label = { Text("Avec kettlebell") },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = MaterialTheme.colorScheme.primary,
                        selectedLabelColor = MaterialTheme.colorScheme.onPrimary
                    )
                )
                Spacer(Modifier.weight(1f))
                Text(
                    text = "${phaseIndex + 1}/${drill.phases.size}",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.primary
                )
            }

            LinearProgressIndicator(
                progress = { (phaseIndex + 1).toFloat() / drill.phases.size.toFloat() },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(6.dp)
                    .clip(RoundedCornerShape(4.dp)),
                color = MaterialTheme.colorScheme.primary,
                trackColor = MaterialTheme.colorScheme.surfaceContainerHighest
            )

            // Reference Animation
            KettlebellExerciseCanvas(
                animationKind = exercise.animationKind,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(185.dp),
                isPlaying = true,
                showPhaseBadge = true
            )

            // Active Phase Instruction Card
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
                border = BorderStroke(1.5.dp, MaterialTheme.colorScheme.primary),
                shape = RoundedCornerShape(18.dp),
                modifier = Modifier.weight(1f)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(16.dp),
                    verticalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "ÉTAPE ${currentPhase.stepNumber}",
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.primary
                            )
                            Text(
                                text = "${secondsLeft}s",
                                style = MaterialTheme.typography.titleLarge,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                        Text(
                            text = currentPhase.title,
                            style = MaterialTheme.typography.headlineSmall
                        )
                        Text(
                            text = currentPhase.voiceCue,
                            style = MaterialTheme.typography.bodyLarge
                        )
                        Surface(
                            color = MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.55f),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = "🌬 ${currentPhase.breathingCue}",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.tertiary,
                                modifier = Modifier.padding(10.dp)
                            )
                        }
                        Text(
                            text = "✓ Contrôle : ${currentPhase.checkpoint}",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(Icons.Default.Science, contentDescription = null, tint = MaterialTheme.colorScheme.tertiary, modifier = Modifier.size(15.dp))
                        Text(
                            text = drill.scientificNote,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 2
                        )
                    }
                }
            }

            // Controls: Prev / Auto-Play Shokz / Next
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedButton(
                    onClick = {
                        isPlaying = false
                        if (phaseIndex > 0) phaseIndex -= 1
                    },
                    enabled = phaseIndex > 0,
                    modifier = Modifier.height(54.dp),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Précédent")
                }

                Button(
                    onClick = { isPlaying = !isPlaying },
                    modifier = Modifier
                        .weight(1f)
                        .height(54.dp),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.primary,
                        contentColor = MaterialTheme.colorScheme.onPrimary
                    )
                ) {
                    Icon(if (isPlaying) Icons.Default.Pause else Icons.Default.PlayArrow, contentDescription = null)
                    Spacer(Modifier.size(6.dp))
                    Text(
                        text = if (isPlaying) "PAUSE" else "GUIDAGE VOCAL",
                        fontWeight = FontWeight.ExtraBold
                    )
                }

                OutlinedButton(
                    onClick = {
                        isPlaying = false
                        if (phaseIndex + 1 < drill.phases.size) phaseIndex += 1
                    },
                    enabled = phaseIndex + 1 < drill.phases.size,
                    modifier = Modifier.height(54.dp),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = "Suivant")
                }
            }
        }
    }
}
