package com.kettlemax.app.ui.benchmarks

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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Science
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material3.AlertDialog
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
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableDoubleStateOf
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
import com.kettlemax.app.data.catalog.BenchmarkCatalog
import com.kettlemax.app.data.local.BenchmarkResultEntity
import com.kettlemax.app.domain.engine.AdjustableKettlebellEngine
import com.kettlemax.app.domain.model.KettlebellBenchmark
import com.kettlemax.app.domain.model.PlateInventory
import com.kettlemax.app.domain.model.WeightTier
import com.kettlemax.app.ui.components.SmartWeightSelector
import kotlinx.coroutines.delay

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun BenchmarksScreen(
    currentWeightKg: Double,
    adjustableMode: Boolean,
    plateInventory: PlateInventory,
    shokzAudioMode: Boolean,
    results: List<BenchmarkResultEntity>,
    onBack: () -> Unit,
    onSaveBenchmark: (benchmarkId: String, weightKg: Double, timeSeconds: Int?) -> Unit,
    onUpgradeDefaultWeight: (Double) -> Unit
) {
    val resultsById = remember(results) { results.associateBy { it.benchmarkId } }
    val validatedAtCurrent = remember(results, currentWeightKg) {
        BenchmarkCatalog.benchmarks.count { b ->
            (resultsById[b.id]?.displayWeightKg ?: 0.0) >= currentWeightKg - 0.05
        }
    }
    val nextWeightKg = remember(currentWeightKg, adjustableMode, plateInventory) {
        if (adjustableMode) {
            AdjustableKettlebellEngine.nextStepWeight(currentWeightKg, plateInventory, 1.0) ?: currentWeightKg
        } else {
            WeightTier.fromKg(currentWeightKg.toInt()).nextTier().kg.toDouble()
        }
    }
    val nextLabel = AdjustableKettlebellEngine.formatKg(nextWeightKg)
    val currentLabel = AdjustableKettlebellEngine.formatKg(currentWeightKg)
    val readyForNextTier = validatedAtCurrent >= 3 && nextWeightKg > currentWeightKg + 0.05

    var loggingBenchmark by remember { mutableStateOf<KettlebellBenchmark?>(null) }
    var timedBenchmark by remember { mutableStateOf<KettlebellBenchmark?>(null) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Standards & Paliers") },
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
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Tier Readiness Card
            item {
                Card(
                    colors = CardDefaults.cardColors(
                        containerColor = if (readyForNextTier) {
                            MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.7f)
                        } else {
                            MaterialTheme.colorScheme.surfaceContainer
                        }
                    ),
                    border = BorderStroke(
                        1.5.dp,
                        if (readyForNextTier) MaterialTheme.colorScheme.tertiary else MaterialTheme.colorScheme.primary.copy(alpha = 0.55f)
                    ),
                    shape = RoundedCornerShape(18.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                Icons.Default.EmojiEvents,
                                contentDescription = null,
                                tint = if (readyForNextTier) MaterialTheme.colorScheme.tertiary else MaterialTheme.colorScheme.primary
                            )
                            Text(
                                text = if (readyForNextTier) {
                                    "Prêt pour le palier $nextLabel !"
                                } else {
                                    "Palier actif : $currentLabel ($validatedAtCurrent / 3 requis)"
                                },
                                style = MaterialTheme.typography.titleMedium,
                                color = if (readyForNextTier) MaterialTheme.colorScheme.tertiary else MaterialTheme.colorScheme.primary
                            )
                        }
                        Text(
                            text = if (readyForNextTier) {
                                "Tu as validé $validatedAtCurrent standards à $currentLabel. Ta technique et ta capacité de travail sont prêtes pour passer à $nextLabel."
                            } else {
                                "Valide au moins 3 des 5 standards scientifiques ci-dessous à $currentLabel avant de monter au palier supérieur."
                            },
                            style = MaterialTheme.typography.bodyMedium
                        )
                        LinearProgressIndicator(
                            progress = { (validatedAtCurrent / 3f).coerceIn(0f, 1f) },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(8.dp)
                                .clip(RoundedCornerShape(4.dp)),
                            color = if (readyForNextTier) MaterialTheme.colorScheme.tertiary else MaterialTheme.colorScheme.primary,
                            trackColor = MaterialTheme.colorScheme.surfaceContainerHighest
                        )
                        if (readyForNextTier) {
                            Button(
                                onClick = { onUpgradeDefaultWeight(nextWeightKg) },
                                shape = RoundedCornerShape(10.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = MaterialTheme.colorScheme.tertiary,
                                    contentColor = MaterialTheme.colorScheme.onTertiary
                                )
                            ) {
                                Text("Passer ma kettlebell active à $nextLabel", fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }

            items(BenchmarkCatalog.benchmarks, key = { it.id }) { bench ->
                val saved = resultsById[bench.id]
                val validatedCurrent = (saved?.displayWeightKg ?: 0.0) >= currentWeightKg - 0.05
                Card(
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
                    border = BorderStroke(
                        1.dp,
                        if (validatedCurrent) MaterialTheme.colorScheme.tertiary.copy(alpha = 0.6f)
                        else MaterialTheme.colorScheme.outlineVariant
                    ),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = bench.title,
                                style = MaterialTheme.typography.titleMedium,
                                modifier = Modifier.weight(1f)
                            )
                            if (saved != null) {
                                Surface(
                                    color = MaterialTheme.colorScheme.tertiaryContainer,
                                    shape = RoundedCornerShape(8.dp)
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        Icon(
                                            Icons.Default.CheckCircle,
                                            contentDescription = null,
                                            tint = MaterialTheme.colorScheme.tertiary,
                                            modifier = Modifier.size(14.dp)
                                        )
                                        Text(
                                            text = AdjustableKettlebellEngine.formatKg(saved.displayWeightKg),
                                            style = MaterialTheme.typography.labelMedium,
                                            color = MaterialTheme.colorScheme.tertiary
                                        )
                                    }
                                }
                            }
                        }
                        Text(
                            text = bench.targetDescription,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                Icons.Default.Science,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.tertiary,
                                modifier = Modifier.size(15.dp)
                            )
                            Text(
                                text = bench.scientificBasis,
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.tertiary
                            )
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            if (bench.timeLimitSeconds != null) {
                                Button(
                                    onClick = { timedBenchmark = bench },
                                    modifier = Modifier.weight(1f),
                                    shape = RoundedCornerShape(10.dp)
                                ) {
                                    Icon(Icons.Default.Timer, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(Modifier.size(6.dp))
                                    Text("Lancer chrono")
                                }
                            }
                            OutlinedButton(
                                onClick = { loggingBenchmark = bench },
                                modifier = Modifier.weight(1f),
                                shape = RoundedCornerShape(10.dp)
                            ) {
                                Text("Valider un palier")
                            }
                        }
                    }
                }
            }
            item { Spacer(Modifier.height(16.dp)) }
        }
    }

    // Manual Tier Validation Dialog
    val activeLogBench = loggingBenchmark
    if (activeLogBench != null) {
        var chosenWeight by remember(activeLogBench) { mutableDoubleStateOf(currentWeightKg) }
        AlertDialog(
            onDismissRequest = { loggingBenchmark = null },
            title = { Text("Valider : ${activeLogBench.title}") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("Avec quel poids as-tu validé ce standard proprement ?")
                    SmartWeightSelector(
                        selectedWeightKg = chosenWeight,
                        adjustableMode = adjustableMode,
                        plateInventory = plateInventory,
                        onSelectWeight = { chosenWeight = it }
                    )
                }
            },
            confirmButton = {
                Button(onClick = {
                    onSaveBenchmark(activeLogBench.id, chosenWeight, null)
                    loggingBenchmark = null
                }) {
                    Text("Enregistrer ${AdjustableKettlebellEngine.formatKg(chosenWeight)}")
                }
            },
            dismissButton = {
                TextButton(onClick = { loggingBenchmark = null }) { Text("Annuler") }
            }
        )
    }

    // Built-in Live Benchmark Timer Dialog (with Shokz Audio Coach!)
    val activeTimed = timedBenchmark
    if (activeTimed != null && activeTimed.timeLimitSeconds != null) {
        BenchmarkTimerDialog(
            benchmark = activeTimed,
            weightKg = currentWeightKg,
            shokzAudioMode = shokzAudioMode,
            onDismiss = { timedBenchmark = null },
            onValidate = { elapsedSec ->
                onSaveBenchmark(activeTimed.id, currentWeightKg, elapsedSec)
                timedBenchmark = null
            }
        )
    }
}

@Composable
private fun BenchmarkTimerDialog(
    benchmark: KettlebellBenchmark,
    weightKg: Double,
    shokzAudioMode: Boolean,
    onDismiss: () -> Unit,
    onValidate: (elapsedSeconds: Int) -> Unit
) {
    val limit = benchmark.timeLimitSeconds ?: 300
    var running by remember { mutableStateOf(false) }
    var elapsed by remember { mutableIntStateOf(0) }
    val context = LocalContext.current

    val coach = remember {
        WorkoutAudioCoach(context, voiceEnabled = true, beepsEnabled = true, shokzModeEnabled = shokzAudioMode)
    }
    DisposableEffect(Unit) {
        onDispose { coach.release() }
    }

    LaunchedEffect(running) {
        if (!running) return@LaunchedEffect
        coach.announceExerciseStart("Test ${benchmark.title}", null, "Limite ${limit / 60} minutes")
        while (running && elapsed < limit) {
            delay(1000L)
            elapsed += 1
            val remaining = limit - elapsed
            if (remaining in 1..3) {
                coach.playCountdownTick()
            } else if (elapsed == limit / 2) {
                coach.speak("Mi-temps du test !")
            } else if (remaining == 60) {
                coach.speak("Dernière minute !")
            }
        }
        if (elapsed >= limit) {
            running = false
            coach.playRestBell()
            coach.speak("Temps écoulé !")
        }
    }

    val rem = (limit - elapsed).coerceAtLeast(0)
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(benchmark.title) },
        text = {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = "Kettlebell : ${AdjustableKettlebellEngine.formatKg(weightKg)}",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.primary
                )
                Text(
                    text = "%02d:%02d".format(rem / 60, rem % 60),
                    style = MaterialTheme.typography.displayMedium,
                    color = MaterialTheme.colorScheme.primary
                )
                Text(
                    text = "Temps écoulé : %02d:%02d".format(elapsed / 60, elapsed % 60),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                if (!running && elapsed == 0) {
                    Button(
                        onClick = { running = true },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(Icons.Default.PlayArrow, contentDescription = null)
                        Spacer(Modifier.size(6.dp))
                        Text("Démarrer le test")
                    }
                } else {
                    OutlinedButton(
                        onClick = { running = !running },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(if (running) "Mettre en pause" else "Reprendre")
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = { onValidate(elapsed.coerceAtLeast(1)) },
                enabled = elapsed > 0
            ) {
                Text("Valider (${AdjustableKettlebellEngine.formatKg(weightKg)})")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Fermer") }
        }
    )
}
