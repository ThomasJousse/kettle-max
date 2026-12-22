package com.kettlemax.app.ui.exercises

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.PlayCircle
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.Science
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Videocam
import androidx.compose.material.icons.filled.Warning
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
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.kettlemax.app.data.catalog.ExerciseCatalog
import com.kettlemax.app.data.catalog.TechniqueDrillCatalog
import com.kettlemax.app.domain.model.BodyZone
import com.kettlemax.app.domain.model.Exercise
import com.kettlemax.app.domain.model.MovementDifficulty
import com.kettlemax.app.domain.model.MovementPattern
import com.kettlemax.app.ui.components.KettlebellExerciseCanvas
import com.kettlemax.app.ui.components.MovementDifficultyBadge
import com.kettlemax.app.ui.components.ScienceInfoIcon
import com.kettlemax.app.ui.components.accentColor

@Composable
fun ExercisesLibraryScreen(
    onOpenExercise: (String) -> Unit,
    onStartDifficultyWorkout: (MovementDifficulty) -> Unit = {}
) {
    var query by remember { mutableStateOf("") }
    var selectedZone by remember { mutableStateOf<BodyZone?>(null) }
    var selectedDifficulty by remember { mutableStateOf<MovementDifficulty?>(null) }
    var includeMobility by remember { mutableStateOf(false) }

    val filtered = remember(query, selectedZone, selectedDifficulty, includeMobility) {
        val base = if (includeMobility) {
            ExerciseCatalog.allExercises
        } else {
            ExerciseCatalog.mainExercisesSortedByDifficulty
        }
        base.filter { ex ->
            val matchesQuery = query.isBlank() ||
                ex.name.contains(query, ignoreCase = true) ||
                ex.englishName.contains(query, ignoreCase = true) ||
                ex.primaryMuscles.any { it.contains(query, ignoreCase = true) } ||
                ex.scientificRef.citation.contains(query, ignoreCase = true)
            val matchesZone = selectedZone == null || selectedZone in ex.zones
            val matchesDiff = selectedDifficulty == null || ex.difficulty == selectedDifficulty
            matchesQuery && matchesZone && matchesDiff
        }.sortedWith(
            compareBy<Exercise> { it.difficulty.tier }
                .thenBy { it.pattern.ordinal }
                .thenBy { it.name }
        )
    }

    val groupedByDifficulty = remember(filtered) {
        MovementDifficulty.entries.mapNotNull { diff ->
            val list = filtered.filter { it.difficulty == diff }
            if (list.isEmpty()) null else diff to list
        }
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = "Bibliothèque d'exercices",
                        style = MaterialTheme.typography.headlineMedium
                    )
                    ScienceInfoIcon(
                        title = "Classement par difficulté technique (Niv. 1 à 4)",
                        methodSummary = "Les 38 mouvements principaux sont classés du plus stable et accessible (Niv. 1 · Fondamental) au plus technique et balistique (Niv. 4 · Expert) pour progresser sans risque.",
                        scientificBenefit = "Installer d'abord les patrons moteurs simples et stables (charnière, squat, gainage) avant les mouvements balistiques unilatéraux réduit le risque lombaire et accélère les gains de force (McGill & Marshall, 2012 ; Jay et al., 2011).",
                        iconSize = 18.dp
                    )
                }
                Text(
                    text = "${ExerciseCatalog.mainExercises.size} mouvements classés par difficulté technique + mobilité",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        item {
            OutlinedTextField(
                value = query,
                onValueChange = { query = it },
                placeholder = { Text("Rechercher (swing, dos, McGill, fessiers...)") },
                leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth()
            )
        }

        // Difficulty Tier Filter Chips (Ranked 1 -> 4)
        item {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                item {
                    FilterChip(
                        selected = selectedDifficulty == null,
                        onClick = { selectedDifficulty = null },
                        label = { Text("Toutes difficultés") },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = MaterialTheme.colorScheme.primary,
                            selectedLabelColor = MaterialTheme.colorScheme.onPrimary
                        )
                    )
                }
                items(MovementDifficulty.entries) { diff ->
                    val count = ExerciseCatalog.mainExercises.count { it.difficulty == diff }
                    val accent = diff.accentColor()
                    FilterChip(
                        selected = selectedDifficulty == diff,
                        onClick = { selectedDifficulty = if (selectedDifficulty == diff) null else diff },
                        label = {
                            Text("${diff.stars} Niv. ${diff.tier} ($count)")
                        },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = accent,
                            selectedLabelColor = MaterialTheme.colorScheme.surface
                        )
                    )
                }
            }
        }

        // Body Zone Filter Chips
        item {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                item {
                    FilterChip(
                        selected = selectedZone == null && !includeMobility,
                        onClick = {
                            selectedZone = null
                            includeMobility = false
                        },
                        label = { Text("Toutes zones") },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = MaterialTheme.colorScheme.secondaryContainer,
                            selectedLabelColor = MaterialTheme.colorScheme.onSecondaryContainer
                        )
                    )
                }
                items(BodyZone.entries) { zone ->
                    FilterChip(
                        selected = selectedZone == zone,
                        onClick = { selectedZone = if (selectedZone == zone) null else zone },
                        label = { Text(zone.shortLabel) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = MaterialTheme.colorScheme.primary,
                            selectedLabelColor = MaterialTheme.colorScheme.onPrimary
                        )
                    )
                }
                item {
                    FilterChip(
                        selected = includeMobility,
                        onClick = { includeMobility = !includeMobility },
                        label = { Text("+ Mobilité") },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = MaterialTheme.colorScheme.tertiary,
                            selectedLabelColor = MaterialTheme.colorScheme.onTertiary
                        )
                    )
                }
            }
        }

        // Ranked sections by Difficulty Tier (Niv. 1 -> Niv. 4) with 1-tap workout launch
        groupedByDifficulty.forEach { (diff, tierExercises) ->
            item(key = "header_${diff.name}") {
                DifficultyTierHeader(
                    difficulty = diff,
                    count = tierExercises.size,
                    onStartWorkout = { onStartDifficultyWorkout(diff) }
                )
            }
            items(tierExercises, key = { it.id }) { ex ->
                ExerciseLibraryCard(exercise = ex, onClick = { onOpenExercise(ex.id) })
            }
        }

        item { Spacer(Modifier.height(16.dp)) }
    }
}

@Composable
private fun DifficultyTierHeader(
    difficulty: MovementDifficulty,
    count: Int,
    onStartWorkout: () -> Unit
) {
    val accent = difficulty.accentColor()
    Surface(
        color = accent.copy(alpha = 0.10f),
        border = BorderStroke(1.dp, accent.copy(alpha = 0.35f)),
        shape = RoundedCornerShape(14.dp),
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 4.dp)
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Text(
                        text = difficulty.stars,
                        style = MaterialTheme.typography.titleSmall,
                        color = accent,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "${difficulty.label} ($count)",
                        style = MaterialTheme.typography.titleMedium,
                        color = accent,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
            Text(
                text = difficulty.description,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            OutlinedButton(
                onClick = onStartWorkout,
                shape = RoundedCornerShape(10.dp),
                border = BorderStroke(1.dp, accent.copy(alpha = 0.6f)),
                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                modifier = Modifier.height(34.dp)
            ) {
                Icon(
                    Icons.Default.AutoAwesome,
                    contentDescription = null,
                    tint = accent,
                    modifier = Modifier.size(15.dp)
                )
                Spacer(Modifier.size(6.dp))
                Text(
                    text = "Séance ${difficulty.cumulativeLabel}",
                    style = MaterialTheme.typography.labelMedium,
                    color = accent,
                    fontWeight = FontWeight.SemiBold
                )
            }
        }
    }
}

@Composable
private fun ExerciseLibraryCard(
    exercise: Exercise,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        shape = RoundedCornerShape(16.dp)
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            KettlebellExerciseCanvas(
                animationKind = exercise.animationKind,
                modifier = Modifier.size(68.dp),
                isPlaying = true,
                showPhaseBadge = false
            )
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(3.dp)
            ) {
                Text(
                    text = exercise.name,
                    style = MaterialTheme.typography.titleMedium,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    MovementDifficultyBadge(difficulty = exercise.difficulty, compact = true)
                    Text(
                        text = "${exercise.pattern.label}${if (exercise.isUnilateral) " · Unilat." else ""}",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Text(
                    text = exercise.primaryMuscles.joinToString(", "),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Icon(
                        Icons.Default.Science,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.tertiary,
                        modifier = Modifier.size(14.dp)
                    )
                    Text(
                        text = "${exercise.scientificRef.evidenceTag} · ${exercise.scientificRef.citation}",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.tertiary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun ExerciseDetailScreen(
    exerciseId: String,
    onBack: () -> Unit,
    onOpenMirror: (String) -> Unit = {},
    onOpenDrill: (String) -> Unit = {}
) {
    val exercise = remember(exerciseId) { ExerciseCatalog.findById(exerciseId) }
    val matchingDrill = remember(exerciseId) { TechniqueDrillCatalog.findForExercise(exerciseId) }
    val context = LocalContext.current
    var isPlaying by remember { mutableStateOf(true) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(exercise.name, maxLines = 1, overflow = TextOverflow.Ellipsis) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Retour")
                    }
                },
                actions = {
                    IconButton(onClick = { isPlaying = !isPlaying }) {
                        Icon(
                            imageVector = if (isPlaying) Icons.Default.Pause else Icons.Default.PlayArrow,
                            contentDescription = if (isPlaying) "Pause animation" else "Lire animation",
                            tint = MaterialTheme.colorScheme.primary
                        )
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
            // Animated 2D Biomechanical Canvas + Camera Posture Mirror & Guided Drill Actions
            item {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    KettlebellExerciseCanvas(
                        animationKind = exercise.animationKind,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(230.dp),
                        isPlaying = isPlaying,
                        showPhaseBadge = true
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Button(
                            onClick = { onOpenMirror(exercise.id) },
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = MaterialTheme.colorScheme.primary,
                                contentColor = MaterialTheme.colorScheme.onPrimary
                            )
                        ) {
                            Icon(Icons.Default.Videocam, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.size(6.dp))
                            Text("Miroir Caméra 10s", fontWeight = FontWeight.Bold)
                        }
                        if (matchingDrill != null) {
                            OutlinedButton(
                                onClick = { onOpenDrill(matchingDrill.id) },
                                modifier = Modifier.weight(1f),
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Icon(Icons.Default.School, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.size(6.dp))
                                Text("Atelier pas-à-pas")
                            }
                        }
                    }
                }
            }

            // Tags, Technical Difficulty & Weight Range
            item {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        MovementDifficultyBadge(difficulty = exercise.difficulty)
                        Text(
                            text = exercise.pattern.label.uppercase() +
                                if (exercise.isUnilateral) " · UNILATÉRAL" else " · BILATÉRAL",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                    Text(
                        text = exercise.difficulty.criteriaSummary,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    if (exercise.recommendedWeightMaxKg > 0) {
                        Text(
                            text = "Fourchette recommandée : ${exercise.recommendedWeightMinKg} à ${exercise.recommendedWeightMaxKg} kg",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        exercise.primaryMuscles.forEach { muscle ->
                            Surface(
                                color = MaterialTheme.colorScheme.primaryContainer,
                                shape = RoundedCornerShape(8.dp)
                            ) {
                                Text(
                                    text = muscle,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                                )
                            }
                        }
                        exercise.secondaryMuscles.forEach { muscle ->
                            Surface(
                                color = MaterialTheme.colorScheme.surfaceContainerHigh,
                                shape = RoundedCornerShape(8.dp)
                            ) {
                                Text(
                                    text = muscle,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                                )
                            }
                        }
                    }
                }
            }

            // Scientific Evidence Block
            item {
                Card(
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.6f)),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(Icons.Default.Science, contentDescription = null, tint = MaterialTheme.colorScheme.tertiary)
                            Text(
                                text = "Base scientifique · ${exercise.scientificRef.evidenceTag}",
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.tertiary
                            )
                        }
                        Text(
                            text = "${exercise.scientificRef.citation} — ${exercise.scientificRef.journal}",
                            style = MaterialTheme.typography.labelLarge
                        )
                        Text(
                            text = exercise.scientificRef.finding,
                            style = MaterialTheme.typography.bodyMedium
                        )
                    }
                }
            }

            // Setup Cues
            item {
                DetailSectionCard(title = "1. Mise en place") {
                    exercise.setupCues.forEach { cue ->
                        Text("• $cue", style = MaterialTheme.typography.bodyMedium)
                    }
                }
            }

            // Execution Steps
            item {
                DetailSectionCard(title = "2. Exécution technique") {
                    exercise.executionSteps.forEachIndexed { idx, step ->
                        Text("${idx + 1}. $step", style = MaterialTheme.typography.bodyMedium)
                    }
                }
            }

            // Breathing
            item {
                DetailSectionCard(title = "3. Respiration") {
                    Text(exercise.breathingCue, style = MaterialTheme.typography.bodyMedium)
                }
            }

            // Common Mistakes
            item {
                Card(
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.error.copy(alpha = 0.12f)),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.error.copy(alpha = 0.35f)),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(Icons.Default.Warning, contentDescription = null, tint = MaterialTheme.colorScheme.error)
                            Text(
                                text = "Erreurs fréquentes à éviter",
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.error
                            )
                        }
                        exercise.commonMistakes.forEach { mistake ->
                            Text("• $mistake", style = MaterialTheme.typography.bodyMedium)
                        }
                    }
                }
            }

            // Optional YouTube Video Demo Button
            item {
                OutlinedButton(
                    onClick = {
                        val query = Uri.encode("${exercise.englishName} proper form tutorial")
                        val intent = Intent(
                            Intent.ACTION_VIEW,
                            Uri.parse("https://www.youtube.com/results?search_query=$query")
                        )
                        runCatching { context.startActivity(intent) }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Icon(Icons.Default.PlayCircle, contentDescription = null)
                    Spacer(Modifier.size(8.dp))
                    Text("Voir une démo vidéo sur YouTube", fontWeight = FontWeight.SemiBold)
                }
            }

            item { Spacer(Modifier.height(16.dp)) }
        }
    }
}

@Composable
private fun DetailSectionCard(
    title: String,
    content: @Composable () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surfaceContainer,
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.primary
            )
            content()
        }
    }
}
