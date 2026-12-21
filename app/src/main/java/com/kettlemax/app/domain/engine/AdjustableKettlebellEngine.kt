package com.kettlemax.app.domain.engine

import com.kettlemax.app.domain.model.PlateInventory
import kotlin.math.abs
import kotlin.math.roundToInt

data class PlateRecipe(
    val targetKg: Double,
    val baseKg: Double = AdjustableKettlebellEngine.BASE_KG,
    val plates2kg: Int = 0,
    val plates1kg: Int = 0,
    val plates05kg: Int = 0,
    val achievable: Boolean = true
) {
    val actualKg: Double
        get() = baseKg + plates2kg * 2.0 + plates1kg * 1.0 + plates05kg * 0.5

    fun shortSummary(): String {
        val parts = mutableListOf<String>()
        if (plates2kg > 0) parts.add("${plates2kg}×2 kg")
        if (plates1kg > 0) parts.add("${plates1kg}×1 kg")
        if (plates05kg > 0) parts.add("${plates05kg}×0,5 kg")
        return if (parts.isEmpty()) {
            "Base 12 kg seule (sans disque)"
        } else {
            "Base 12 kg + ${parts.joinToString(" + ")}"
        }
    }
}

object AdjustableKettlebellEngine {

    const val BASE_KG = 12.0
    const val MAX_KG = 24.0

    fun formatKg(kg: Double): String {
        val roundedHalf = (kg * 2.0).roundToInt() / 2.0
        return if (abs(roundedHalf - roundedHalf.toInt()) < 0.01) {
            "${roundedHalf.toInt()} kg"
        } else {
            "${roundedHalf.toString().replace('.', ',')} kg"
        }
    }

    /**
     * Computes all exact achievable weights in [12.0..24.0] kg given [inventory] of 28mm plates.
     */
    fun achievableWeights(inventory: PlateInventory): List<Double> {
        val set = sortedSetOf<Double>()
        for (p2 in 0..inventory.plates2kg.coerceIn(0, 6)) {
            for (p1 in 0..inventory.plates1kg.coerceIn(0, 6)) {
                for (p05 in 0..inventory.plates05kg.coerceIn(0, 6)) {
                    val total = BASE_KG + p2 * 2.0 + p1 * 1.0 + p05 * 0.5
                    if (total <= MAX_KG + 0.001) {
                        set.add((total * 2.0).roundToInt() / 2.0)
                    }
                }
            }
        }
        if (set.isEmpty()) set.add(BASE_KG)
        return set.toList()
    }

    /**
     * Finds the optimal (fewest plates) recipe to build [targetKg] using [inventory],
     * snapping to the nearest achievable weight if exact [targetKg] isn't possible.
     */
    fun computeRecipe(targetKg: Double, inventory: PlateInventory): PlateRecipe {
        val clamped = targetKg.coerceIn(BASE_KG, MAX_KG)
        var bestExact: PlateRecipe? = null
        var closest: PlateRecipe = PlateRecipe(BASE_KG, achievable = abs(clamped - BASE_KG) < 0.01)
        var bestDiff = Double.MAX_VALUE

        for (p2 in 0..inventory.plates2kg.coerceIn(0, 6)) {
            for (p1 in 0..inventory.plates1kg.coerceIn(0, 6)) {
                for (p05 in 0..inventory.plates05kg.coerceIn(0, 6)) {
                    val total = BASE_KG + p2 * 2.0 + p1 * 1.0 + p05 * 0.5
                    if (total > MAX_KG + 0.001) continue
                    val diff = abs(total - clamped)
                    val plateCount = p2 + p1 + p05
                    if (diff < 0.01) {
                        if (bestExact == null || plateCount < (bestExact.plates2kg + bestExact.plates1kg + bestExact.plates05kg)) {
                            bestExact = PlateRecipe(total, BASE_KG, p2, p1, p05, achievable = true)
                        }
                    } else if (diff < bestDiff) {
                        bestDiff = diff
                        closest = PlateRecipe(total, BASE_KG, p2, p1, p05, achievable = false)
                    }
                }
            }
        }
        return bestExact ?: closest
    }

    /**
     * Returns the nearest achievable weight to [targetKg] in [inventory].
     */
    fun snapToAchievable(targetKg: Double, inventory: PlateInventory): Double {
        val weights = achievableWeights(inventory)
        return weights.minByOrNull { abs(it - targetKg) } ?: BASE_KG
    }

    /**
     * Returns the next step up from [currentKg] in [inventory] (e.g. +0.5 or +1 kg for upper, +2 kg for lower).
     */
    fun nextStepWeight(currentKg: Double, inventory: PlateInventory, desiredDeltaKg: Double): Double? {
        val weights = achievableWeights(inventory)
        val higher = weights.filter { it > currentKg + 0.05 }
        if (higher.isEmpty()) return null
        val target = (currentKg + desiredDeltaKg).coerceAtMost(MAX_KG)
        return higher.minByOrNull { abs(it - target) }
    }

    /**
     * Produces a clear French instruction (also spoken via Shokz!) to change plates between Block 1 and Block 2.
     */
    fun transitionInstruction(from: PlateRecipe, to: PlateRecipe): String {
        val d2 = to.plates2kg - from.plates2kg
        val d1 = to.plates1kg - from.plates1kg
        val d05 = to.plates05kg - from.plates05kg

        val toRemove = mutableListOf<String>()
        val toAdd = mutableListOf<String>()

        if (d2 < 0) toRemove.add("${-d2} disque${if (-d2 > 1) "s" else ""} de 2 kg")
        if (d1 < 0) toRemove.add("${-d1} disque${if (-d1 > 1) "s" else ""} de 1 kg")
        if (d05 < 0) toRemove.add("${-d05} disque${if (-d05 > 1) "s" else ""} de 0,5 kg")

        if (d2 > 0) toAdd.add("$d2 disque${if (d2 > 1) "s" else ""} de 2 kg")
        if (d1 > 0) toAdd.add("$d1 disque${if (d1 > 1) "s" else ""} de 1 kg")
        if (d05 > 0) toAdd.add("$d05 disque${if (d05 > 1) "s" else ""} de 0,5 kg")

        if (toRemove.isEmpty() && toAdd.isEmpty()) {
            return "Même charge conservée (${formatKg(to.actualKg)})."
        }

        val actions = mutableListOf<String>()
        if (toRemove.isNotEmpty()) actions.add("Retire ${toRemove.joinToString(" et ")}")
        if (toAdd.isNotEmpty()) actions.add("Ajoute ${toAdd.joinToString(" et ")}")

        return "${actions.joinToString(", puis ")} pour passer à ${formatKg(to.actualKg)}."
    }

    /**
     * Recommends a sensible heavy (lower/ballistic) and light (upper/technical) weight pair
     * for 2-block workouts using the user's [inventory].
     */
    fun computeTwoBlockWeights(primaryWeightKg: Double, inventory: PlateInventory): Pair<Double, Double> {
        val weights = achievableWeights(inventory)
        if (weights.size <= 1) return Pair(BASE_KG, BASE_KG)

        val heavy = snapToAchievable(primaryWeightKg, inventory)
        // Target ~75-80% of heavy weight for strict upper / TGU, floor at 12 kg
        val idealLight = (heavy * 0.78).coerceAtLeast(BASE_KG)
        val light = weights.filter { it <= heavy }.minByOrNull { abs(it - idealLight) } ?: BASE_KG
        return Pair(heavy, light)
    }
}
