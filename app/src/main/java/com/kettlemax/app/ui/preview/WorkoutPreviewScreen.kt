package com.kettlemax.app.ui.preview

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.BookmarkBorder
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Science
import androidx.compose.material.icons.filled.SwapHoriz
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
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.kettlemax.app.data.catalog.ExerciseCatalog
import com.kettlemax.app.domain.engine.AdjustableKettlebellEngine
import com.kettlemax.app.domain.engine.ExerciseAlternativeEngine
import com.kettlemax.app.domain.model.DailyReadiness
import com.kettlemax.app.domain.model.Exercise
import com.kettlemax.app.domain.model.PlateInventory
import com.kettlemax.app.domain.model.WorkoutExerciseStep
import com.kettlemax.app.domain.model.WorkoutPlan
import com.kettlemax.app.ui.components.DecathlonPlateRecipeCard
import com.kettlemax.app.ui.components.KettlebellExerciseCanvas
import com.kettlemax.app.ui.components.MovementDifficultyBadge
import com.kettlemax.app.ui.components.ScienceInfoIcon
import com.kettlemax.app.ui.components.SmartWeightSelector

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun WorkoutPreviewScreen(
    plan: WorkoutPlan,
    adjustableMode: Boolean,
    plateInventory: PlateInventory,
    selectedReadiness: DailyReadiness,
    readinessNote: String?,
    onSelectReadiness: (DailyReadiness) -> Unit,
    onBack: () -> Unit,
    onChangeWeight: (Double) -> Unit,
    onToggleWarmup: () -> Unit,
    onToggleCooldown: () -> Unit,
    onToggleFavorite: () -> Unit,
    onRerollWorkout: () -> Unit = {},
    onSwapExercise: (Int, String) -> Unit,
    onOpenExerciseDetail: (String) -> Unit,
    onStartWorkout: () -> Unit
) {
    var swapIndex by remember { mutableStateOf<Int?>(null) }
    val estimatedTonnage = remember(plan) { plan.estimatedTonnageKg(ExerciseCatalog.byId) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Aperçu de séance", maxLines = 1, overflow = TextOverflow.Ellipsis) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Retour")
                    }
                },
                actions = {
                    if (plan.programId == null) {
                        IconButton(onClick = onRerollWorkout) {
                            Icon(
                                imageVector = Icons.Default.Refresh,
                                contentDescription = "Re-mélanger la séance",
                                tint = MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                    IconButton(onClick = onToggleFavorite) {
                        Icon(
                            imageVector = if (plan.isFavorite) Icons.Default.Bookmark else Icons.Default.BookmarkBorder,
                            contentDescription = "Favori",
                            tint = if (plan.isFavorite) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.background)
            )
        },
        bottomBar = {
            Surface(
                color = MaterialTheme.colorScheme.surface,
                tonalElevation = 6.dp
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 12.dp)
                ) {
                    Button(
                        onClick = onStartWorkout,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(56.dp),
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.primary,
                            contentColor = MaterialTheme.colorScheme.onPrimary
                        )
                    ) {
                        Icon(Icons.Default.PlayArrow, contentDescription = null)
                        Spacer(Modifier.size(8.dp))
                        Text(
                            text = "LANCER LA SÉANCE (${AdjustableKettlebellEngine.formatKg(plan.weightKg).uppercase()})",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.ExtraBold
                        )
                    }
                }
            }
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Title & Meta
            item {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = "${plan.format.label.uppercase()} · ${plan.durationMinutes} MIN · ${plan.level.label.uppercase()}",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.primary
                        )
                        if (plan.programId == null) {
                            MovementDifficultyBadge(difficulty = plan.maxMovementDifficulty, compact = true)
                        }
                    }
                    Text(
                        text = plan.title,
                        style = MaterialTheme.typography.headlineMedium
                    )
                    Text(
                        text = "${plan.mainSteps.count { !it.isPlateChangeStep }} exercices · Tonnage estimé : ~$estimatedTonnage kg",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            // Decathlon 12-24 kg Plate Recipe Card
            if (adjustableMode) {
                item {
                    DecathlonPlateRecipeCard(
                        primaryWeightKg = plan.weightKg,
                        secondaryWeightKg = plan.secondaryWeightKg,
                        plateInventory = plateInventory
                    )
                }
            }

            // Quick Weight Calibration Strip
            item {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        text = "Ajuster le poids de la kettlebell :",
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    SmartWeightSelector(
                        selectedWeightKg = plan.weightKg,
                        adjustableMode = adjustableMode,
                        plateInventory = plateInventory,
                        onSelectWeight = onChangeWeight
                    )
                }
            }

            // Daily Readiness Check-In (Autoregulation)
            item {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = "État du jour (autorégulation) :",
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        ScienceInfoIcon(
                            title = "Autorégulation (État du jour)",
                            methodSummary = "Ajuste automatiquement le volume (-25 % si fatigué) ou remplace les mouvements sollicitant des articulations sensibles avant le début de la séance.",
                            scientificBenefit = "L'autorégulation quotidienne (RPE / état articulaire) permet de maintenir la régularité sur le long terme sans accumuler de fatigue excessive ni blessure (Helms et al., 2018 ; McGill, 2012).",
                            iconSize = 16.dp
                        )
                    }
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        DailyReadiness.entries.forEach { state ->
                            FilterChip(
                                selected = selectedReadiness == state,
                                onClick = { onSelectReadiness(state) },
                                label = { Text(state.label) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = if (state == DailyReadiness.FRESH) {
                                        MaterialTheme.colorScheme.tertiary
                                    } else {
                                        MaterialTheme.colorScheme.primary
                                    },
                                    selectedLabelColor = if (state == DailyReadiness.FRESH) {
                                        MaterialTheme.colorScheme.onTertiary
                                    } else {
                                        MaterialTheme.colorScheme.onPrimary
                                    }
                                )
                            )
                        }
                    }
                    if (readinessNote != null) {
                        Surface(
                            color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.7f),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.5f)),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = "Adaptation active : $readinessNote",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onPrimaryContainer,
                                modifier = Modifier.padding(12.dp)
                            )
                        }
                    }
                }
            }

            // Scientific Rationale Card
            item {
                Card(
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.55f)),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(Icons.Default.Science, contentDescription = null, tint = MaterialTheme.colorScheme.tertiary)
                            Text(
                                text = "Pourquoi cette séance ? (Base scientifique)",
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.tertiary
                            )
                        }
                        Text(
                            text = plan.scientificRationale,
                            style = MaterialTheme.typography.bodyMedium
                        )
                        if (plan.scientificCitations.isNotEmpty()) {
                            Text(
                                text = "Références : ${plan.scientificCitations.joinToString(" · ")}",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }

            // Warmup Toggle + Steps
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Échauffement articulaire", style = MaterialTheme.typography.titleMedium)
                    Switch(checked = plan.includeWarmup, onCheckedChange = { onToggleWarmup() })
                }
            }
            if (plan.includeWarmup) {
                itemsIndexed(plan.warmupSteps) { _, step ->
                    val ex = ExerciseCatalog.findById(step.exerciseId)
                    CompactMobilityRow(ex = ex, seconds = step.workSeconds ?: 40) {
                        onOpenExerciseDetail(ex.id)
                    }
                }
            }

            // Main Workout Block Header
            item {
                val formatExtra = when {
                    plan.emomMinutes != null -> " · EMOM ${plan.emomMinutes} min"
                    plan.circuitRounds != null -> " · ${plan.circuitRounds} tours"
                    else -> ""
                }
                Text(
                    text = "Corps de séance$formatExtra",
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.primary
                )
            }

            itemsIndexed(plan.mainSteps) { index, step ->
                if (step.isPlateChangeStep) {
                    Surface(
                        color = MaterialTheme.colorScheme.primaryContainer,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(14.dp),
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Default.Build, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                            Column {
                                Text(
                                    text = "PAUSE CHANGEMENT DE DISQUES (60s)",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = MaterialTheme.colorScheme.primary
                                )
                                Text(
                                    text = step.plateChangeInstruction.orEmpty(),
                                    style = MaterialTheme.typography.bodyMedium
                                )
                                if (step.adaptationNote != null) {
                                    Text(
                                        text = step.adaptationNote,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }
                    }
                } else {
                    val ex = ExerciseCatalog.findById(step.exerciseId)
                    val displayNum = plan.mainSteps.take(index).count { !it.isPlateChangeStep } + 1
                    MainExercisePreviewCard(
                        index = displayNum,
                        exercise = ex,
                        step = step,
                        onClickDetail = { onOpenExerciseDetail(ex.id) },
                        onClickSwap = { swapIndex = index }
                    )
                }
            }

            // Cooldown Toggle + Steps
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Retour au calme & étirements", style = MaterialTheme.typography.titleMedium)
                    Switch(checked = plan.includeCooldown, onCheckedChange = { onToggleCooldown() })
                }
            }
            if (plan.includeCooldown) {
                itemsIndexed(plan.cooldownSteps) { _, step ->
                    val ex = ExerciseCatalog.findById(step.exerciseId)
                    CompactMobilityRow(ex = ex, seconds = step.workSeconds ?: 40) {
                        onOpenExerciseDetail(ex.id)
                    }
                }
            }

            item { Spacer(Modifier.height(16.dp)) }
        }
    }

    // 1-Tap Swap Bottom Sheet
    val currentSwapIdx = swapIndex
    if (currentSwapIdx != null && currentSwapIdx in plan.mainSteps.indices) {
        val currentStep = plan.mainSteps[currentSwapIdx]
        val currentEx = ExerciseCatalog.findById(currentStep.exerciseId)
        val alternatives = remember(currentStep.exerciseId, plan.level, plan.maxMovementDifficulty, plan.mainSteps) {
            ExerciseAlternativeEngine.getAlternatives(
                exerciseId = currentStep.exerciseId,
                level = plan.level,
                currentWorkoutExerciseIds = plan.mainSteps.map { it.exerciseId }.toSet(),
                maxDifficulty = plan.maxMovementDifficulty
            )
        }
        ModalBottomSheet(onDismissRequest = { swapIndex = null }) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 10.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = "Remplacer : ${currentEx.name}",
                    style = MaterialTheme.typography.titleLarge
                )
                Text(
                    text = "Alternatives biomécaniquement équivalentes (${currentEx.pattern.label}) :",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                if (alternatives.isEmpty()) {
                    Text("Aucune autre alternative pour ce niveau.", style = MaterialTheme.typography.bodyMedium)
                } else {
                    alternatives.forEach { alt ->
                        Surface(
                            onClick = {
                                onSwapExercise(currentSwapIdx, alt.id)
                                swapIndex = null
                            },
                            shape = RoundedCornerShape(14.dp),
                            color = MaterialTheme.colorScheme.surfaceContainerHigh
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(14.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Text(
                                            text = alt.name,
                                            style = MaterialTheme.typography.titleMedium,
                                            modifier = Modifier.weight(1f, fill = false),
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        MovementDifficultyBadge(difficulty = alt.difficulty, compact = true)
                                    }
                                    Text(
                                        text = "${alt.primaryMuscles.joinToString(", ")} · ${alt.scientificRef.evidenceTag}",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = MaterialTheme.colorScheme.tertiary
                                    )
                                }
                                Icon(Icons.Default.SwapHoriz, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                            }
                        }
                    }
                }
                Spacer(Modifier.height(24.dp))
            }
        }
    }
}

@Composable
private fun CompactMobilityRow(
    ex: Exercise,
    seconds: Int,
    onClick: () -> Unit
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(12.dp),
        color = MaterialTheme.colorScheme.surfaceContainer
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(ex.name, style = MaterialTheme.typography.titleMedium)
                Text(
                    text = "${seconds}s${if (ex.isUnilateral) " / côté" else ""} · ${ex.scientificRef.evidenceTag}",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Icon(Icons.Default.Info, contentDescription = "Détail", tint = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

@Composable
private fun MainExercisePreviewCard(
    index: Int,
    exercise: Exercise,
    step: WorkoutExerciseStep,
    onClickDetail: () -> Unit,
    onClickSwap: () -> Unit
) {
    val sideSuffix = if (exercise.isUnilateral) " / côté" else ""
    val prescription = if (step.isTimed) {
        "${step.sets} séries × ${step.workSeconds ?: 35}s$sideSuffix"
    } else {
        "${step.sets} séries × ${step.reps} reps$sideSuffix"
    }
    val restText = if (step.restSeconds > 0) "Repos ${step.restSeconds}s" else "EMOM (reste de la min)"

    Card(
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        shape = RoundedCornerShape(16.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clickable(onClick = onClickDetail)
                .padding(12.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            KettlebellExerciseCanvas(
                animationKind = exercise.animationKind,
                modifier = Modifier.size(72.dp),
                isPlaying = true,
                showPhaseBadge = false
            )
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(3.dp)
            ) {
                Text(
                    text = "$index. ${exercise.name}",
                    style = MaterialTheme.typography.titleMedium,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                MovementDifficultyBadge(difficulty = exercise.difficulty, compact = true)
                Text(
                    text = "$prescription · ${AdjustableKettlebellEngine.formatKg(step.weightKg)} · $restText",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.primary
                )
                Text(
                    text = "${exercise.scientificRef.evidenceTag} — ${exercise.scientificRef.citation}",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.tertiary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                if (step.adaptationNote != null) {
                    Text(
                        text = step.adaptationNote,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            IconButton(onClick = onClickSwap) {
                Icon(
                    imageVector = Icons.Default.SwapHoriz,
                    contentDescription = "Remplacer",
                    tint = MaterialTheme.colorScheme.primary
                )
            }
        }
    }
}
