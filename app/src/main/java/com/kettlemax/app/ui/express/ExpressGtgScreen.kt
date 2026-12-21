package com.kettlemax.app.ui.express

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableDoubleStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.kettlemax.app.data.catalog.ExerciseCatalog
import com.kettlemax.app.domain.engine.AdjustableKettlebellEngine
import com.kettlemax.app.domain.model.ExercisePhase
import com.kettlemax.app.domain.model.UserProfile
import com.kettlemax.app.domain.model.WorkoutExerciseStep
import com.kettlemax.app.domain.model.WorkoutFormat
import com.kettlemax.app.domain.model.WorkoutPlan
import com.kettlemax.app.ui.components.KettlebellExerciseCanvas
import com.kettlemax.app.ui.components.ScienceInfoIcon
import com.kettlemax.app.ui.components.SmartWeightSelector
import java.util.UUID

private val gtgExerciseIds = listOf(
    "kb_swing_two_hand",
    "kb_goblet_squat",
    "kb_overhead_press",
    "kb_single_arm_row",
    "kb_half_tgu",
    "kb_suitcase_carry"
)

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun ExpressGtgScreen(
    profile: UserProfile,
    onBack: () -> Unit,
    onLaunchGuidedExpress: (WorkoutPlan) -> Unit,
    onQuickLogSingleSet: (exerciseId: String, weightKg: Double, reps: Int) -> Unit
) {
    var selectedExId by remember { mutableStateOf(gtgExerciseIds.first()) }
    var selectedWeight by remember(profile.defaultWeightKg) { mutableDoubleStateOf(profile.defaultWeightKg) }

    val exercise = remember(selectedExId) { ExerciseCatalog.findById(selectedExId) }
    val isCarry = exercise.id == "kb_suitcase_carry"
    // Sub-maximal fresh RPE 6 target (~55% of normal volume, never to failure)
    val freshReps = remember(exercise) {
        when (exercise.id) {
            "kb_swing_two_hand" -> 10
            "kb_goblet_squat" -> 6
            "kb_overhead_press" -> 3
            "kb_single_arm_row" -> 6
            "kb_half_tgu" -> 2
            else -> 1
        }
    }
    val freshSeconds = if (isCarry) 25 else null

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text("Express 3 min · GTG")
                        ScienceInfoIcon(
                            title = "Méthode Grease the Groove (GTG)",
                            methodSummary = "Réalise 1 à 2 séries très fraîches et explosives (50–60 % de ton max, RPE 6 — jamais jusqu'à la fatigue) à un moment libre de ta journée.",
                            scientificBenefit = "Principe de facilitation synaptique (spécificité neuromusculaire) : pratiquer un geste parfait sans fatigue myélise les voies motrices et augmente la force pure rapidement sans gêner ta récupération."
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
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item {
                Text(
                    text = "Choisis 1 mouvement pilier pour une micro-séance fraîche et technique (sans casser ton programme) :",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            item {
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    gtgExerciseIds.forEach { id ->
                        val ex = ExerciseCatalog.findById(id)
                        val selected = selectedExId == id
                        FilterChip(
                            selected = selected,
                            onClick = { selectedExId = id },
                            label = { Text(ex.name.substringBefore(" (")) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = MaterialTheme.colorScheme.primary,
                                selectedLabelColor = MaterialTheme.colorScheme.onPrimary
                            )
                        )
                    }
                }
            }

            item {
                KettlebellExerciseCanvas(
                    animationKind = exercise.animationKind,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(175.dp),
                    isPlaying = true,
                    showPhaseBadge = true
                )
            }

            item {
                SmartWeightSelector(
                    selectedWeightKg = selectedWeight,
                    adjustableMode = profile.adjustableKbMode,
                    plateInventory = profile.plateInventory,
                    onSelectWeight = { selectedWeight = it }
                )
            }

            item {
                Card(
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.5f)),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(Icons.Default.Bolt, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                            Text(
                                text = "Prescription fraîche (RPE 6)",
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                        val prescription = if (isCarry) {
                            "2 séries × ${freshSeconds}s / côté · ${AdjustableKettlebellEngine.formatKg(selectedWeight)}"
                        } else {
                            "2 séries × $freshReps reps${if (exercise.isUnilateral) " / côté" else ""} · ${AdjustableKettlebellEngine.formatKg(selectedWeight)}"
                        }
                        Text(prescription, style = MaterialTheme.typography.titleLarge)
                        Text(
                            text = "Exécution 100 % propre, zéro échec musculaire, repos 60s. Compte dans ton tonnage et ta série active !",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            item {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Button(
                        onClick = {
                            val step = WorkoutExerciseStep(
                                exerciseId = exercise.id,
                                phase = ExercisePhase.MAIN,
                                sets = 2,
                                reps = freshReps,
                                workSeconds = freshSeconds,
                                restSeconds = 60,
                                isTimed = isCarry,
                                weightKg = selectedWeight,
                                adaptationNote = "Micro-séance Grease the Groove (RPE 6 — fraîcheur maximale)"
                            )
                            val expressPlan = WorkoutPlan(
                                id = "gtg_${UUID.randomUUID().toString().take(8)}",
                                title = "Express 3 min · ${exercise.name}",
                                subtitle = "Grease the Groove · ${AdjustableKettlebellEngine.formatKg(selectedWeight)}",
                                level = profile.level,
                                weightKg = selectedWeight,
                                zones = exercise.zones,
                                durationMinutes = 3,
                                format = WorkoutFormat.SETS_REPS,
                                includeWarmup = false,
                                includeCooldown = false,
                                scientificRationale = "Facilitation synaptique par répétitions fraîches sous-maximales (RPE 6).",
                                scientificCitations = listOf(exercise.scientificRef.citation),
                                warmupSteps = emptyList(),
                                mainSteps = listOf(step),
                                cooldownSteps = emptyList()
                            )
                            onLaunchGuidedExpress(expressPlan)
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(54.dp),
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.primary,
                            contentColor = MaterialTheme.colorScheme.onPrimary
                        )
                    ) {
                        Icon(Icons.Default.PlayArrow, contentDescription = null)
                        Spacer(Modifier.size(8.dp))
                        Text("LANCER 2 SÉRIES GUIDÉES (3 MIN)", fontWeight = FontWeight.ExtraBold)
                    }

                    OutlinedButton(
                        onClick = {
                            val totalReps = if (isCarry) 8 else freshReps * (if (exercise.isUnilateral) 2 else 1)
                            onQuickLogSingleSet(exercise.id, selectedWeight, totalReps)
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Icon(Icons.Default.Check, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.size(6.dp))
                        Text("Enregistrer 1 série fraîche faite à l'instant")
                    }
                }
            }
            item { Spacer(Modifier.height(16.dp)) }
        }
    }
}
