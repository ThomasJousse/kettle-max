package com.kettlemax.app.ui.summary

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Science
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.kettlemax.app.data.catalog.ExerciseCatalog
import com.kettlemax.app.domain.engine.AdjustableKettlebellEngine
import com.kettlemax.app.domain.model.RpeFeedback
import com.kettlemax.app.ui.PendingWorkoutSummary

@Composable
fun WorkoutSummaryScreen(
    summary: PendingWorkoutSummary,
    onSelectFeedback: (RpeFeedback) -> Unit,
    onApplySuggestedWeight: (Double) -> Unit,
    onDone: () -> Unit
) {
    val mins = summary.durationSeconds / 60
    val secs = summary.durationSeconds % 60

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .safeDrawingPadding()
            .verticalScroll(rememberScrollState())
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp)
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(
                text = "SÉANCE TERMINÉE",
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.primary
            )
            Text(
                text = summary.plan.title,
                style = MaterialTheme.typography.headlineMedium
            )
            Text(
                text = "Kettlebell ${AdjustableKettlebellEngine.formatKg(summary.plan.weightKg)} · ${summary.plan.format.label}",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        // KPI Row
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            SummaryMetric("Durée", "%02d:%02d".format(mins, secs), Modifier.weight(1f))
            SummaryMetric("Répétitions", "${summary.totalReps}", Modifier.weight(1f))
            SummaryMetric("Tonnage", "${summary.totalTonnageKg} kg", Modifier.weight(1f), highlight = true)
        }

        // Broken PRs banner
        if (summary.brokenPrExerciseIds.isNotEmpty()) {
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
                shape = RoundedCornerShape(16.dp)
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        Icons.Default.EmojiEvents,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(28.dp)
                    )
                    Column {
                        Text(
                            text = "${summary.brokenPrExerciseIds.size} nouveau(x) record(s) personnel(s) !",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.primary
                        )
                        val names = summary.brokenPrExerciseIds.map { ExerciseCatalog.findById(it).name }
                        Text(
                            text = names.joinToString(" · "),
                            style = MaterialTheme.typography.bodyMedium
                        )
                    }
                }
            }
        }

        // RPE Feedback Selection
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text(
                text = "Comment as-tu ressenti cette séance ?",
                style = MaterialTheme.typography.titleMedium
            )
            Text(
                text = "Ton ressenti (autorégulation RPE) ajuste nos recommandations de progression.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            RpeFeedback.entries.forEach { rpe ->
                val selected = summary.savedFeedback == rpe
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .clickable(enabled = summary.savedFeedback == null) { onSelectFeedback(rpe) },
                    color = if (selected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceContainer,
                    border = BorderStroke(
                        if (selected) 2.dp else 1.dp,
                        if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant
                    ),
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Text(
                            text = rpe.label,
                            style = MaterialTheme.typography.titleMedium,
                            color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = rpe.subtitle,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }

        // Progression Advice Card (shown once RPE selected)
        if (summary.advice != null) {
            val advice = summary.advice
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.6f)),
                shape = RoundedCornerShape(16.dp)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(Icons.Default.Science, contentDescription = null, tint = MaterialTheme.colorScheme.tertiary)
                        Text(
                            text = "Recommandation progression",
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.tertiary
                        )
                    }
                    Text(
                        text = advice.headline,
                        style = MaterialTheme.typography.titleMedium
                    )
                    Text(
                        text = advice.detail,
                        style = MaterialTheme.typography.bodyMedium
                    )
                    if (kotlin.math.abs(advice.suggestedNextWeightKg - summary.plan.weightKg) > 0.05) {
                        Button(
                            onClick = { onApplySuggestedWeight(advice.suggestedNextWeightKg) },
                            shape = RoundedCornerShape(10.dp)
                        ) {
                            Text("Passer mon poids par défaut à ${AdjustableKettlebellEngine.formatKg(advice.suggestedNextWeightKg)}")
                        }
                    }
                }
            }
        }

        Spacer(Modifier.height(8.dp))

        Button(
            onClick = {
                if (summary.savedFeedback == null) {
                    onSelectFeedback(RpeFeedback.PERFECT)
                }
                onDone()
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
            Text(
                text = if (summary.savedFeedback == null) "ENREGISTRER (PARFAIT) & RETOUR" else "RETOUR À L'ACCUEIL",
                fontWeight = FontWeight.ExtraBold
            )
        }
    }
}

@Composable
private fun SummaryMetric(
    label: String,
    value: String,
    modifier: Modifier = Modifier,
    highlight: Boolean = false
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.surfaceContainer
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Text(
                text = value,
                style = MaterialTheme.typography.titleLarge,
                color = if (highlight) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}
