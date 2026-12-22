package com.kettlemax.app.ui.generator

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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Science
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.kettlemax.app.data.catalog.ExerciseCatalog
import com.kettlemax.app.domain.engine.AdjustableKettlebellEngine
import com.kettlemax.app.domain.model.BodyZone
import com.kettlemax.app.domain.model.FitnessLevel
import com.kettlemax.app.domain.model.MovementDifficulty
import com.kettlemax.app.domain.model.UserProfile
import com.kettlemax.app.domain.model.WorkoutDuration
import com.kettlemax.app.domain.model.WorkoutFormat
import com.kettlemax.app.ui.components.ScienceInfoIcon
import com.kettlemax.app.ui.components.SmartWeightSelector
import com.kettlemax.app.ui.components.accentColor

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun GeneratorScreen(
    profile: UserProfile,
    onGenerate: (
        weightKg: Double,
        level: FitnessLevel,
        maxDifficulty: MovementDifficulty,
        zones: Set<BodyZone>,
        duration: WorkoutDuration,
        format: WorkoutFormat,
        includeWarmup: Boolean,
        includeCooldown: Boolean,
        seed: Int,
        twoBlockMode: Boolean
    ) -> Unit
) {
    var selectedWeight by remember(profile.defaultWeightKg) { mutableStateOf(profile.defaultWeightKg) }
    var selectedLevel by remember(profile.level) { mutableStateOf(profile.level) }
    var selectedDifficulty by remember(profile.level) {
        mutableStateOf(MovementDifficulty.recommendedForLevel(profile.level))
    }
    var selectedZones by remember { mutableStateOf(setOf(BodyZone.FULL_BODY)) }
    var selectedDuration by remember(profile.preferredDurationMin) {
        mutableStateOf(WorkoutDuration.fromMinutes(profile.preferredDurationMin))
    }
    var selectedFormat by remember { mutableStateOf(WorkoutFormat.SETS_REPS) }
    var includeWarmup by remember { mutableStateOf(true) }
    var includeCooldown by remember { mutableStateOf(true) }
    var twoBlockMode by remember(profile.twoBlockModeEnabled) { mutableStateOf(profile.twoBlockModeEnabled) }
    var seed by remember { mutableIntStateOf(0) }

    val eligibleCount = remember(selectedDifficulty, selectedZones) {
        val byDiff = ExerciseCatalog.eligibleMainExercises(selectedDifficulty)
        if (BodyZone.FULL_BODY in selectedZones) {
            byDiff.size
        } else {
            val matching = byDiff.count { ex -> ex.zones.any { it in selectedZones } }
            if (matching > 0) matching else byDiff.size
        }
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp)
    ) {
        item {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = "Générateur à la carte",
                    style = MaterialTheme.typography.headlineMedium,
                    color = MaterialTheme.colorScheme.onBackground
                )
                Text(
                    text = "Compose une séance fondée sur la science, calibrée à ta kettlebell et ton temps disponible.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        // 1. Weight (Decathlon Adjustable 12-24 kg or Classic)
        item {
            SectionBlock(
                title = if (profile.adjustableKbMode) "Poids Decathlon 12–24 kg" else "Poids de ta kettlebell"
            ) {
                SmartWeightSelector(
                    selectedWeightKg = selectedWeight,
                    adjustableMode = profile.adjustableKbMode,
                    plateInventory = profile.plateInventory,
                    onSelectWeight = { selectedWeight = it }
                )
            }
        }

        // 2. Level (Volume & Intensity)
        item {
            SectionBlock(
                title = "Niveau (volume & intensité)",
                subtitle = "Calibre le nombre de répétitions, les repos et la tolérance de charge"
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    FitnessLevel.entries.forEach { lvl ->
                        val active = selectedLevel == lvl
                        Surface(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(12.dp))
                                .clickable {
                                    selectedLevel = lvl
                                    selectedDifficulty = MovementDifficulty.recommendedForLevel(lvl)
                                },
                            color = if (active) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceContainer,
                            border = BorderStroke(
                                if (active) 2.dp else 1.dp,
                                if (active) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant
                            ),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Text(
                                text = lvl.label,
                                style = MaterialTheme.typography.labelLarge,
                                color = if (active) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface,
                                textAlign = TextAlign.Center,
                                modifier = Modifier.padding(vertical = 12.dp, horizontal = 6.dp)
                            )
                        }
                    }
                }
            }
        }

        // 3. Movement Technical Difficulty Selector (Tier 1 -> Tier 4)
        item {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = "Complexité des mouvements",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    ScienceInfoIcon(
                        title = "Complexité technique (Niv. 1 à 4)",
                        methodSummary = "Déconnecte l'intensité de la difficulté technique : tu peux faire une séance intense avec uniquement des mouvements simples (Niv. 1), ou débloquer progressivement les balistiques (Niv. 2–4).",
                        scientificBenefit = "La progression technique par paliers (stabilité bilatérale → unilatéral contrôlé → balistique 2 mains → balistique 1 bras) protège la colonne et améliore l'apprentissage moteur (McGill, 2012 ; NSCA).",
                        iconSize = 17.dp
                    )
                }
                Text(
                    text = "Choisis le plafond de difficulté technique des exercices inclus :",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                val rows = MovementDifficulty.entries.chunked(2)
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    rows.forEach { pair ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            pair.forEach { diff ->
                                val active = selectedDifficulty == diff
                                val accent = diff.accentColor()
                                val cumCount = ExerciseCatalog.eligibleMainExercises(diff).size
                                Surface(
                                    modifier = Modifier
                                        .weight(1f)
                                        .clip(RoundedCornerShape(14.dp))
                                        .clickable { selectedDifficulty = diff },
                                    color = if (active) accent.copy(alpha = 0.16f) else MaterialTheme.colorScheme.surfaceContainer,
                                    border = BorderStroke(
                                        if (active) 2.dp else 1.dp,
                                        if (active) accent else MaterialTheme.colorScheme.outlineVariant
                                    ),
                                    shape = RoundedCornerShape(14.dp)
                                ) {
                                    Column(
                                        modifier = Modifier.padding(12.dp),
                                        verticalArrangement = Arrangement.spacedBy(3.dp)
                                    ) {
                                        Text(
                                            text = diff.stars,
                                            style = MaterialTheme.typography.labelMedium,
                                            color = accent,
                                            fontWeight = FontWeight.Bold
                                        )
                                        Text(
                                            text = diff.shortLabel,
                                            style = MaterialTheme.typography.titleSmall,
                                            color = if (active) accent else MaterialTheme.colorScheme.onSurface,
                                            fontWeight = FontWeight.Bold
                                        )
                                        Text(
                                            text = when (diff) {
                                                MovementDifficulty.VERY_EASY -> "$cumCount exos · 0 balistique"
                                                MovementDifficulty.ACCESSIBLE -> "$cumCount exos · + Swing 2M"
                                                MovementDifficulty.TECHNICAL -> "$cumCount exos · + Clean/Rack"
                                                MovementDifficulty.EXPERT -> "$cumCount exos · + Snatch/TGU"
                                            },
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
                Surface(
                    color = selectedDifficulty.accentColor().copy(alpha = 0.10f),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "${selectedDifficulty.cumulativeLabel} · $eligibleCount exercices éligibles — ${selectedDifficulty.description}",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                    )
                }
            }
        }

        // 3. Body Zones (Combinable)
        item {
            SectionBlock(
                title = "Parties du corps",
                subtitle = "Combinables (sélectionner Full Body cible tout le corps)"
            ) {
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    BodyZone.entries.forEach { zone ->
                        val active = zone in selectedZones
                        FilterChip(
                            selected = active,
                            onClick = {
                                selectedZones = if (zone == BodyZone.FULL_BODY) {
                                    setOf(BodyZone.FULL_BODY)
                                } else {
                                    val withoutFull = selectedZones - BodyZone.FULL_BODY
                                    val updated = if (zone in withoutFull) withoutFull - zone else withoutFull + zone
                                    updated.ifEmpty { setOf(BodyZone.FULL_BODY) }
                                }
                            },
                            label = { Text(zone.label) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = MaterialTheme.colorScheme.primary,
                                selectedLabelColor = MaterialTheme.colorScheme.onPrimary
                            )
                        )
                    }
                }
            }
        }

        // 4. Duration
        item {
            SectionBlock(title = "Durée disponible") {
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    WorkoutDuration.entries.forEach { dur ->
                        val active = selectedDuration == dur
                        FilterChip(
                            selected = active,
                            onClick = { selectedDuration = dur },
                            label = { Text(dur.label, fontWeight = if (active) FontWeight.Bold else FontWeight.Normal) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = MaterialTheme.colorScheme.primary,
                                selectedLabelColor = MaterialTheme.colorScheme.onPrimary
                            )
                        )
                    }
                }
            }
        }

        // 5. Format
        item {
            SectionBlock(title = "Format d'entraînement") {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    WorkoutFormat.entries.forEach { fmt ->
                        val active = selectedFormat == fmt
                        Surface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(14.dp))
                                .clickable { selectedFormat = fmt },
                            color = if (active) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.7f) else MaterialTheme.colorScheme.surfaceContainer,
                            border = BorderStroke(
                                if (active) 1.5.dp else 1.dp,
                                if (active) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant
                            ),
                            shape = RoundedCornerShape(14.dp)
                        ) {
                            Column(
                                modifier = Modifier.padding(14.dp),
                                verticalArrangement = Arrangement.spacedBy(2.dp)
                            ) {
                                Text(
                                    text = fmt.label,
                                    style = MaterialTheme.typography.titleMedium,
                                    color = if (active) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = fmt.subtitle,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
            }
        }

        // 6. Warmup & Cooldown toggles
        item {
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.surfaceContainer
            ) {
                Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Échauffement articulaire", style = MaterialTheme.typography.titleMedium)
                            Text(
                                "Mobilité rachis, hanches et épaules (recommandé)",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Switch(checked = includeWarmup, onCheckedChange = { includeWarmup = it })
                    }
                    if (profile.adjustableKbMode && profile.plateInventory.hasAdditionalPlates && selectedFormat == WorkoutFormat.SETS_REPS) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text("Mode 2 Blocs (1 changement de disques)", style = MaterialTheme.typography.titleMedium)
                                Text(
                                    "Bloc 1 Lourd (Jambes/Swings) → pause 60s → Bloc 2 Technique (Épaules/TGU)",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Switch(checked = twoBlockMode, onCheckedChange = { twoBlockMode = it })
                        }
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Retour au calme & étirements", style = MaterialTheme.typography.titleMedium)
                            Text(
                                "Récupération parasympathique post-séance",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Switch(checked = includeCooldown, onCheckedChange = { includeCooldown = it })
                    }
                }
            }
        }

        // Science badge info
        item {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.Science,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.tertiary,
                    modifier = Modifier.size(18.dp)
                )
                Text(
                    text = "Sélection d'exercices équilibrée par patrons moteurs et adaptée automatiquement à ${AdjustableKettlebellEngine.formatKg(selectedWeight)}.",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.tertiary
                )
            }
        }

        // Action buttons
        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Button(
                    onClick = {
                        onGenerate(
                            selectedWeight,
                            selectedLevel,
                            selectedDifficulty,
                            selectedZones,
                            selectedDuration,
                            selectedFormat,
                            includeWarmup,
                            includeCooldown,
                            seed,
                            twoBlockMode
                        )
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
                    Icon(Icons.Default.AutoAwesome, contentDescription = null)
                    Spacer(Modifier.size(8.dp))
                    Text("GÉNÉRER MA SÉANCE", fontWeight = FontWeight.ExtraBold)
                }

                OutlinedButton(
                    onClick = {
                        seed += 1
                        onGenerate(
                            selectedWeight,
                            selectedLevel,
                            selectedDifficulty,
                            selectedZones,
                            selectedDuration,
                            selectedFormat,
                            includeWarmup,
                            includeCooldown,
                            seed,
                            twoBlockMode
                        )
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(46.dp),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Icon(Icons.Default.Refresh, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.size(6.dp))
                    Text("Générer une autre variante")
                }
            }
        }

        item { Spacer(Modifier.height(16.dp)) }
    }
}

@Composable
private fun SectionBlock(
    title: String,
    subtitle: String? = null,
    content: @Composable () -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(
            text = title,
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onBackground
        )
        if (subtitle != null) {
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        content()
    }
}
