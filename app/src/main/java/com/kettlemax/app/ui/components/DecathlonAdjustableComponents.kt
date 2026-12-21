package com.kettlemax.app.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.kettlemax.app.domain.engine.AdjustableKettlebellEngine
import com.kettlemax.app.domain.model.PlateInventory
import com.kettlemax.app.domain.model.WeightTier
import kotlin.math.abs

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SmartWeightSelector(
    selectedWeightKg: Double,
    adjustableMode: Boolean,
    plateInventory: PlateInventory,
    onSelectWeight: (Double) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(8.dp)) {
        if (adjustableMode) {
            val achievable = remember(plateInventory) {
                AdjustableKettlebellEngine.achievableWeights(plateInventory)
            }
            val currentIdx = remember(achievable, selectedWeightKg) {
                achievable.indexOfFirst { abs(it - selectedWeightKg) < 0.05 }
                    .takeIf { it >= 0 }
                    ?: achievable.indices.minByOrNull { abs(achievable[it] - selectedWeightKg) }
                    ?: 0
            }
            val recipe = remember(selectedWeightKg, plateInventory) {
                AdjustableKettlebellEngine.computeRecipe(selectedWeightKg, plateInventory)
            }

            // Precision stepper + live recipe
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = MaterialTheme.colorScheme.surfaceContainer,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.5f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    IconButton(
                        onClick = {
                            if (currentIdx > 0) onSelectWeight(achievable[currentIdx - 1])
                        },
                        enabled = currentIdx > 0
                    ) {
                        Icon(Icons.Default.Remove, contentDescription = "Diminuer poids")
                    }
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = AdjustableKettlebellEngine.formatKg(selectedWeightKg),
                            style = MaterialTheme.typography.headlineSmall,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Text(
                            text = recipe.shortSummary(),
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    IconButton(
                        onClick = {
                            if (currentIdx + 1 < achievable.size) onSelectWeight(achievable[currentIdx + 1])
                        },
                        enabled = currentIdx + 1 < achievable.size
                    ) {
                        Icon(Icons.Default.Add, contentDescription = "Augmenter poids")
                    }
                }
            }

            // Quick achievable weight chips (compact selection if many weights)
            val quickChoices = remember(achievable) {
                if (achievable.size <= 10) achievable
                else achievable.filter { abs(it - it.toInt()) < 0.01 }
            }
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                quickChoices.forEach { w ->
                    val selected = abs(w - selectedWeightKg) < 0.05
                    FilterChip(
                        selected = selected,
                        onClick = { onSelectWeight(w) },
                        label = {
                            Text(
                                text = AdjustableKettlebellEngine.formatKg(w),
                                fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal
                            )
                        },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = MaterialTheme.colorScheme.primary,
                            selectedLabelColor = MaterialTheme.colorScheme.onPrimary
                        )
                    )
                }
            }
        } else {
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                WeightTier.entries.forEach { tier ->
                    val selected = abs(tier.kg.toDouble() - selectedWeightKg) < 0.05
                    FilterChip(
                        selected = selected,
                        onClick = { onSelectWeight(tier.kg.toDouble()) },
                        label = { Text(tier.label, fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = MaterialTheme.colorScheme.primary,
                            selectedLabelColor = MaterialTheme.colorScheme.onPrimary
                        )
                    )
                }
            }
        }
    }
}

@Composable
fun DecathlonPlateRecipeCard(
    primaryWeightKg: Double,
    secondaryWeightKg: Double?,
    plateInventory: PlateInventory,
    modifier: Modifier = Modifier
) {
    val primaryRecipe = remember(primaryWeightKg, plateInventory) {
        AdjustableKettlebellEngine.computeRecipe(primaryWeightKg, plateInventory)
    }
    val secondaryRecipe = remember(secondaryWeightKg, plateInventory) {
        secondaryWeightKg?.let { AdjustableKettlebellEngine.computeRecipe(it, plateInventory) }
    }

    Card(
        modifier = modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.45f)),
        shape = RoundedCornerShape(16.dp)
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    Icons.Default.Build,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(18.dp)
                )
                Text(
                    text = if (secondaryRecipe != null) {
                        "Recette Decathlon 12–24 kg (2 Blocs · 1 changement)"
                    } else {
                        "Recette Decathlon 12–24 kg"
                    },
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.primary
                )
            }

            if (secondaryRecipe != null) {
                Text(
                    text = "Bloc 1 (${AdjustableKettlebellEngine.formatKg(primaryRecipe.actualKg)}) : ${primaryRecipe.shortSummary()}",
                    style = MaterialTheme.typography.bodyMedium
                )
                Text(
                    text = "Transition 60s : ${AdjustableKettlebellEngine.transitionInstruction(primaryRecipe, secondaryRecipe)}",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.tertiary
                )
                Text(
                    text = "Bloc 2 (${AdjustableKettlebellEngine.formatKg(secondaryRecipe.actualKg)}) : ${secondaryRecipe.shortSummary()}",
                    style = MaterialTheme.typography.bodyMedium
                )
            } else {
                Text(
                    text = "${AdjustableKettlebellEngine.formatKg(primaryRecipe.actualKg)} → ${primaryRecipe.shortSummary()}",
                    style = MaterialTheme.typography.bodyMedium
                )
            }

            if (!plateInventory.hasAdditionalPlates) {
                Text(
                    text = "Mode Base 12 kg seule. Ajoute tes disques 28 mm dans Réglages dès que tu les achètes pour débloquer jusqu'à 24 kg !",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}
