package com.kettlemax.app.ui.progress

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.TrendingUp
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.FitnessCenter
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.kettlemax.app.data.KettleMaxRepository
import com.kettlemax.app.data.catalog.BenchmarkCatalog
import com.kettlemax.app.data.catalog.ExerciseCatalog
import com.kettlemax.app.data.local.BenchmarkResultEntity
import com.kettlemax.app.data.local.PersonalRecordEntity
import com.kettlemax.app.data.local.WorkoutSessionEntity
import com.kettlemax.app.domain.engine.AdjustableKettlebellEngine
import com.kettlemax.app.domain.engine.MuscleFreshnessEngine
import com.kettlemax.app.domain.model.BodyZone
import com.kettlemax.app.domain.model.MuscleRecoveryState
import com.kettlemax.app.domain.model.RpeFeedback
import com.kettlemax.app.ui.theme.AmberPrimary
import com.kettlemax.app.ui.theme.DangerRed
import com.kettlemax.app.ui.theme.ScienceEmerald
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale

@Composable
fun ProgressScreen(
    currentWeightKg: Double,
    adjustableMode: Boolean,
    sessions: List<WorkoutSessionEntity>,
    personalRecords: List<PersonalRecordEntity>,
    benchmarkResults: List<BenchmarkResultEntity>,
    onGenerateFreshZonesWorkout: () -> Unit,
    onOpenBenchmarks: () -> Unit
) {
    val streak = remember(sessions) { KettleMaxRepository.computeActiveStreakDays(sessions) }
    val totalTonnage = remember(sessions) { sessions.sumOf { it.totalTonnageKg } }
    val totalMinutes = remember(sessions) { sessions.sumOf { it.durationSeconds } / 60 }

    val zone = remember { ZoneId.systemDefault() }
    val today = remember { LocalDate.now(zone) }
    val activeDates = remember(sessions) {
        sessions.map { Instant.ofEpochMilli(it.timestampMillis).atZone(zone).toLocalDate() }.toSet()
    }
    val dateFormatter = remember { DateTimeFormatter.ofPattern("d MMM yyyy · HH:mm", Locale.FRANCE) }

    val freshness = remember(sessions) { MuscleFreshnessEngine.computeZoneFreshness(sessions) }
    val recommendedZones = remember(freshness) { MuscleFreshnessEngine.recommendedFreshZones(freshness) }

    val validatedBenchmarks = remember(benchmarkResults, currentWeightKg) {
        val byId = benchmarkResults.associateBy { it.benchmarkId }
        BenchmarkCatalog.benchmarks.count { (byId[it.id]?.displayWeightKg ?: 0.0) >= currentWeightKg - 0.05 }
    }

    val zoneDistribution = remember(sessions) {
        val counts = mutableMapOf<BodyZone, Int>()
        BodyZone.entries.forEach { counts[it] = 0 }
        sessions.forEach { s ->
            s.zonesCsv.split(",").forEach { zName ->
                runCatching { BodyZone.valueOf(zName.trim()) }.getOrNull()?.let { bz ->
                    counts[bz] = (counts[bz] ?: 0) + 1
                }
            }
        }
        counts
    }
    val maxZoneCount = (zoneDistribution.values.maxOrNull() ?: 1).coerceAtLeast(1)

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text("Suivi & Progrès", style = MaterialTheme.typography.headlineMedium)
                Text(
                    text = "Fraîcheur musculaire, courbes, paliers et historique",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        // KPI Grid
        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                    ProgressKpiCard("Séances totales", "${sessions.size}", Modifier.weight(1f))
                    ProgressKpiCard("Série active", "$streak", Modifier.weight(1f), accent = streak > 0)
                }
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                    val tonnageLabel = if (totalTonnage >= 1000) "${"%.1f".format(totalTonnage / 1000f)} t" else "$totalTonnage kg"
                    ProgressKpiCard("Tonnage cumulé", tonnageLabel, Modifier.weight(1f), accent = totalTonnage > 0)
                    ProgressKpiCard("Temps cumulé", "$totalMinutes min", Modifier.weight(1f))
                }
            }
        }

        // Muscle Freshness Body Map (48h recovery)
        item {
            MuscleFreshnessCard(
                freshness = freshness,
                recommendedZones = recommendedZones,
                onGenerateFreshWorkout = onGenerateFreshZonesWorkout
            )
        }

        // Kettlebell Benchmarks & Tier Readiness Card
        item {
            Surface(
                onClick = onOpenBenchmarks,
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.surfaceContainer,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.55f))
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(
                            Icons.Default.EmojiEvents,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(28.dp)
                        )
                        Column {
                            Text("Standards & Paliers Kettlebell", style = MaterialTheme.typography.titleMedium)
                            Text(
                                text = "$validatedBenchmarks / 3 standards validés à ${AdjustableKettlebellEngine.formatKg(currentWeightKg)} · Ouvrir les tests",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
        }

        // Route 12 -> 24 kg Decathlon Adjustable Tracker
        if (adjustableMode) {
            item {
                Route12To24Card(personalRecords = personalRecords)
            }
        }

        // Tonnage Evolution Curve (Canvas Chart)
        item {
            TonnageTrendCard(sessions = sessions)
        }

        // 28-day Activity Calendar Heatmap
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
                shape = RoundedCornerShape(16.dp)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text("Activité — 28 derniers jours", style = MaterialTheme.typography.titleMedium)
                    val days = (27 downTo 0).map { today.minusDays(it.toLong()) }
                    days.chunked(7).forEach { weekRow ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            weekRow.forEach { d ->
                                val isDone = d in activeDates
                                val isToday = d == today
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .aspectRatio(1.15f)
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(
                                            when {
                                                isDone -> MaterialTheme.colorScheme.primary
                                                isToday -> MaterialTheme.colorScheme.surfaceContainerHighest
                                                else -> MaterialTheme.colorScheme.surfaceContainerHigh
                                            }
                                        ),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = "${d.dayOfMonth}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = if (isDone) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant,
                                        fontWeight = if (isDone || isToday) FontWeight.Bold else FontWeight.Normal
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // Body Zone Distribution
        if (sessions.isNotEmpty()) {
            item {
                Card(
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text("Répartition par zones", style = MaterialTheme.typography.titleMedium)
                        BodyZone.entries.forEach { bz ->
                            val count = zoneDistribution[bz] ?: 0
                            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(bz.label, style = MaterialTheme.typography.labelMedium)
                                    Text("$count", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary)
                                }
                                LinearProgressIndicator(
                                    progress = { count.toFloat() / maxZoneCount.toFloat() },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(6.dp)
                                        .clip(RoundedCornerShape(4.dp)),
                                    color = MaterialTheme.colorScheme.primary,
                                    trackColor = MaterialTheme.colorScheme.surfaceContainerHighest
                                )
                            }
                        }
                    }
                }
            }
        }

        // Personal Records
        item {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(Icons.Default.EmojiEvents, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                Text("Records personnels (PR)", style = MaterialTheme.typography.titleLarge)
            }
        }
        if (personalRecords.isEmpty()) {
            item {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = MaterialTheme.colorScheme.surfaceContainer,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "Complète ta première séance pour enregistrer automatiquement tes records de charge et de volume par exercice.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(16.dp)
                    )
                }
            }
        } else {
            items(personalRecords, key = { it.exerciseId }) { pr ->
                val ex = ExerciseCatalog.findById(pr.exerciseId)
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = MaterialTheme.colorScheme.surfaceContainer,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(ex.name, style = MaterialTheme.typography.titleMedium)
                                Text(
                                    text = "Volume max séance : ${pr.maxSessionVolumeKg} kg",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Surface(
                                color = MaterialTheme.colorScheme.primaryContainer,
                                shape = RoundedCornerShape(10.dp)
                            ) {
                                Text(
                                    text = "${AdjustableKettlebellEngine.formatKg(pr.displayMaxWeightKg)} × ${pr.maxRepsAtMaxWeight}",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                                )
                            }
                        }
                        LinearProgressIndicator(
                            progress = { (pr.displayMaxWeightKg.toFloat() / 24f).coerceIn(0.08f, 1f) },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(5.dp)
                                .clip(RoundedCornerShape(4.dp)),
                            color = MaterialTheme.colorScheme.primary,
                            trackColor = MaterialTheme.colorScheme.surfaceContainerHighest
                        )
                    }
                }
            }
        }

        // Full Session History
        item {
            Text("Historique des séances", style = MaterialTheme.typography.titleLarge)
        }
        if (sessions.isEmpty()) {
            item {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = MaterialTheme.colorScheme.surfaceContainer,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "Aucune séance enregistrée pour le moment. Lance ta première séance depuis l'onglet Accueil ou Générateur !",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(16.dp)
                    )
                }
            }
        } else {
            items(sessions, key = { it.id }) { session ->
                val formattedDate = Instant.ofEpochMilli(session.timestampMillis)
                    .atZone(zone)
                    .format(dateFormatter)
                val rpeLabel = runCatching { RpeFeedback.valueOf(session.rpeFeedback).label }
                    .getOrDefault(session.rpeFeedback)

                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = MaterialTheme.colorScheme.surfaceContainer,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = formattedDate,
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Text(
                                text = "Ressenti : $rpeLabel",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.tertiary
                            )
                        }
                        Text(session.title, style = MaterialTheme.typography.titleMedium)
                        Text(
                            text = "${AdjustableKettlebellEngine.formatKg(session.displayWeightKg)} · ${session.durationSeconds / 60} min · ${session.totalReps} reps · ${session.totalTonnageKg} kg soulevés",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Text(
                            text = session.adviceHeadline,
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }

        item { Spacer(Modifier.height(16.dp)) }
    }
}

@Composable
private fun MuscleFreshnessCard(
    freshness: Map<BodyZone, MuscleRecoveryState>,
    recommendedZones: Set<BodyZone>,
    onGenerateFreshWorkout: () -> Unit
) {
    fun colorFor(state: MuscleRecoveryState?): Color = when (state ?: MuscleRecoveryState.FRESH) {
        MuscleRecoveryState.FRESH -> ScienceEmerald
        MuscleRecoveryState.RECOVERING -> AmberPrimary
        MuscleRecoveryState.FATIGUED -> DangerRed
    }

    val upperColor = colorFor(freshness[BodyZone.UPPER_BODY])
    val coreColor = colorFor(freshness[BodyZone.CORE])
    val lowerColor = colorFor(freshness[BodyZone.LOWER_BODY])
    val backColor = colorFor(freshness[BodyZone.BACK_POSTERIOR])
    val neutralBody = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.25f)

    Card(
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
        shape = RoundedCornerShape(18.dp)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Carte de fraîcheur musculaire (48 h)", style = MaterialTheme.typography.titleMedium)
            }

            // Legend
            Row(horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                LegendDot("Frais", ScienceEmerald)
                LegendDot("Récup. 24–48h", AmberPrimary)
                LegendDot("Sollicité <24h", DangerRed)
            }

            // Stylized Front (left) & Back (right) Body Silhouette Canvas
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Canvas(
                    modifier = Modifier
                        .weight(1f)
                        .height(155.dp)
                ) {
                    val w = size.width
                    val h = size.height

                    // Helper to draw stylized athletic body at horizontal center cx
                    fun drawBody(cx: Float, isBack: Boolean) {
                        val headR = h * 0.085f
                        drawCircle(neutralBody, headR, Offset(cx, h * 0.12f))

                        // Shoulders + Chest / Upper Back
                        val torsoTop = h * 0.23f
                        val upperW = w * 0.24f
                        val upperH = h * 0.19f
                        drawRoundRect(
                            color = if (isBack) backColor else upperColor,
                            topLeft = Offset(cx - upperW / 2f, torsoTop),
                            size = Size(upperW, upperH),
                            cornerRadius = CornerRadius(14f, 14f)
                        )
                        // Arms
                        val armW = w * 0.055f
                        val armH = h * 0.28f
                        drawRoundRect(
                            color = upperColor.copy(alpha = 0.85f),
                            topLeft = Offset(cx - upperW / 2f - armW - 4f, torsoTop + 4f),
                            size = Size(armW, armH),
                            cornerRadius = CornerRadius(10f, 10f)
                        )
                        drawRoundRect(
                            color = upperColor.copy(alpha = 0.85f),
                            topLeft = Offset(cx + upperW / 2f + 4f, torsoTop + 4f),
                            size = Size(armW, armH),
                            cornerRadius = CornerRadius(10f, 10f)
                        )

                        // Core / Lower Back + Glutes
                        val coreW = w * 0.18f
                        val coreH = h * 0.17f
                        drawRoundRect(
                            color = if (isBack) backColor else coreColor,
                            topLeft = Offset(cx - coreW / 2f, torsoTop + upperH + 5f),
                            size = Size(coreW, coreH),
                            cornerRadius = CornerRadius(10f, 10f)
                        )

                        // Legs (Quads front / Hamstrings+Glutes back)
                        val legTop = torsoTop + upperH + coreH + 10f
                        val legW = w * 0.075f
                        val legH = h * 0.34f
                        val legColor = if (isBack) backColor else lowerColor
                        drawRoundRect(
                            color = legColor,
                            topLeft = Offset(cx - legW - 4f, legTop),
                            size = Size(legW, legH),
                            cornerRadius = CornerRadius(12f, 12f)
                        )
                        drawRoundRect(
                            color = legColor,
                            topLeft = Offset(cx + 4f, legTop),
                            size = Size(legW, legH),
                            cornerRadius = CornerRadius(12f, 12f)
                        )
                    }

                    drawBody(cx = w * 0.27f, isBack = false)
                    drawBody(cx = w * 0.73f, isBack = true)
                }

                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    listOf(
                        BodyZone.UPPER_BODY to "Haut du corps",
                        BodyZone.BACK_POSTERIOR to "Dos & Chaîne post.",
                        BodyZone.CORE to "Core & Abdos",
                        BodyZone.LOWER_BODY to "Jambes & Fessiers"
                    ).forEach { (bz, label) ->
                        val st = freshness[bz] ?: MuscleRecoveryState.FRESH
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(9.dp)
                                    .clip(CircleShape)
                                    .background(colorFor(st))
                            )
                            Column {
                                Text(label, style = MaterialTheme.typography.labelMedium)
                                Text(
                                    text = st.label,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = colorFor(st)
                                )
                            }
                        }
                    }
                }
            }

            val recLabel = recommendedZones.joinToString(" + ") { it.shortLabel }
            Button(
                onClick = onGenerateFreshWorkout,
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary
                )
            ) {
                Icon(Icons.Default.AutoAwesome, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.size(8.dp))
                Text("Générer séance zones fraîches ($recLabel)", fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
private fun LegendDot(label: String, color: Color) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(5.dp)
    ) {
        Box(
            modifier = Modifier
                .size(8.dp)
                .clip(CircleShape)
                .background(color)
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
private fun Route12To24Card(personalRecords: List<PersonalRecordEntity>) {
    val prById = remember(personalRecords) { personalRecords.associateBy { it.exerciseId } }
    val pillars = listOf(
        "kb_swing_two_hand" to "Kettlebell Swing (2 mains)",
        "kb_goblet_squat" to "Goblet Squat",
        "kb_overhead_press" to "Développé Militaire Strict",
        "kb_single_arm_row" to "Rowing Bûcheron",
        "kb_turkish_get_up" to "Turkish Get-Up"
    )
    val avgProgress = pillars.map { (id, _) ->
        val w = prById[id]?.displayMaxWeightKg ?: 0.0
        if (w <= 0.0) 0f else ((w - 12.0) / 12.0).toFloat().coerceIn(0.05f, 1f)
    }.average().toFloat()

    Card(
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
        shape = RoundedCornerShape(16.dp)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(Icons.Default.FitnessCenter, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                    Text("Route 12 → 24 kg (Decathlon)", style = MaterialTheme.typography.titleMedium)
                }
                Text(
                    text = "${(avgProgress * 100).toInt()} %",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.primary
                )
            }
            Text(
                text = "Progression au demi-kilo sur les 5 mouvements piliers pour saturer ta kettlebell ajustable.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            pillars.forEach { (id, label) ->
                val pr = prById[id]
                val w = pr?.displayMaxWeightKg ?: 0.0
                val frac = if (w <= 0.0) 0f else ((w - 12.0) / 12.0).toFloat().coerceIn(0.08f, 1f)
                Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(label, style = MaterialTheme.typography.labelMedium)
                        Text(
                            text = if (w > 0.0) "${AdjustableKettlebellEngine.formatKg(w)} / 24 kg" else "Pas encore loggé",
                            style = MaterialTheme.typography.labelMedium,
                            color = if (w > 0.0) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    LinearProgressIndicator(
                        progress = { frac },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(6.dp)
                            .clip(RoundedCornerShape(4.dp)),
                        color = MaterialTheme.colorScheme.primary,
                        trackColor = MaterialTheme.colorScheme.surfaceContainerHighest
                    )
                }
            }
        }
    }
}

@Composable
private fun TonnageTrendCard(sessions: List<WorkoutSessionEntity>) {
    val chronological = remember(sessions) {
        sessions.take(12).reversed()
    }
    val maxTonnage = remember(chronological) {
        (chronological.maxOfOrNull { it.totalTonnageKg } ?: 1000).coerceAtLeast(100)
    }

    Card(
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
        shape = RoundedCornerShape(16.dp)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(Icons.AutoMirrored.Filled.TrendingUp, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                    Text("Courbe de tonnage par séance", style = MaterialTheme.typography.titleMedium)
                }
                if (chronological.isNotEmpty()) {
                    Text(
                        text = "Pic : $maxTonnage kg",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            }

            if (chronological.size < 2) {
                Text(
                    text = if (chronological.isEmpty()) {
                        "Termine 2 séances pour visualiser ta courbe d'évolution du tonnage soulevé."
                    } else {
                        "1ère séance enregistrée (${chronological.first().totalTonnageKg} kg). Encore 1 séance pour tracer la courbe !"
                    },
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            } else {
                val lineColor = MaterialTheme.colorScheme.primary
                val gridColor = MaterialTheme.colorScheme.outlineVariant
                Canvas(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(140.dp)
                ) {
                    val padX = 16f
                    val padY = 16f
                    val chartW = size.width - padX * 2
                    val chartH = size.height - padY * 2

                    // Horizontal guide lines
                    for (i in 0..2) {
                        val y = padY + (chartH * i / 2f)
                        drawLine(gridColor, Offset(padX, y), Offset(size.width - padX, y), strokeWidth = 1.5f)
                    }

                    val stepX = chartW / (chronological.size - 1).coerceAtLeast(1)
                    val points = chronological.mapIndexed { idx, s ->
                        val x = padX + idx * stepX
                        val normY = (s.totalTonnageKg.toFloat() / maxTonnage.toFloat()).coerceIn(0f, 1f)
                        val y = padY + chartH * (1f - normY)
                        Offset(x, y)
                    }

                    val fillPath = Path().apply {
                        moveTo(points.first().x, padY + chartH)
                        points.forEach { lineTo(it.x, it.y) }
                        lineTo(points.last().x, padY + chartH)
                        close()
                    }
                    drawPath(
                        path = fillPath,
                        brush = Brush.verticalGradient(
                            colors = listOf(lineColor.copy(alpha = 0.35f), Color.Transparent),
                            startY = padY,
                            endY = padY + chartH
                        )
                    )

                    val strokePath = Path().apply {
                        moveTo(points.first().x, points.first().y)
                        points.drop(1).forEach { lineTo(it.x, it.y) }
                    }
                    drawPath(
                        path = strokePath,
                        color = lineColor,
                        style = Stroke(width = 5f, cap = StrokeCap.Round)
                    )

                    points.forEach { pt ->
                        drawCircle(color = lineColor, radius = 7f, center = pt)
                    }
                }
            }
        }
    }
}

@Composable
private fun ProgressKpiCard(
    label: String,
    value: String,
    modifier: Modifier = Modifier,
    accent: Boolean = false
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surfaceContainer
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Text(
                text = value,
                style = MaterialTheme.typography.headlineSmall,
                color = if (accent) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}
