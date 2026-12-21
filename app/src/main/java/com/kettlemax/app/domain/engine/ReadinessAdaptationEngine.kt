package com.kettlemax.app.domain.engine

import com.kettlemax.app.data.catalog.ExerciseCatalog
import com.kettlemax.app.domain.model.DailyReadiness
import com.kettlemax.app.domain.model.WorkoutPlan
import kotlin.math.roundToInt

data class ReadinessAdaptationResult(
    val plan: WorkoutPlan,
    val summaryNote: String?
)

object ReadinessAdaptationEngine {

    private val shoulderSafeSwaps = mapOf(
        "kb_overhead_press" to "kb_floor_press",
        "kb_push_press" to "kb_floor_press",
        "kb_bottoms_up_press" to "kb_floor_press",
        "kb_snatch" to "kb_swing_two_hand",
        "kb_turkish_get_up" to "kb_plank_pull_through",
        "kb_half_tgu" to "kb_dead_bug",
        "kb_high_pull" to "kb_single_arm_row"
    )

    private val backSafeSwaps = mapOf(
        "kb_swing_two_hand" to "kb_goblet_squat",
        "kb_swing_one_arm" to "kb_reverse_lunge",
        "kb_snatch" to "kb_suitcase_carry",
        "kb_clean" to "kb_rack_carry",
        "kb_gorilla_row" to "kb_single_arm_row",
        "kb_deadlift" to "kb_reverse_lunge",
        "kb_rdl" to "kb_dead_bug",
        "kb_single_leg_rdl" to "kb_suitcase_carry"
    )

    /**
     * Adapts [basePlan] according to today's [readiness] check-in (autoregulation).
     */
    fun applyReadiness(basePlan: WorkoutPlan, readiness: DailyReadiness): ReadinessAdaptationResult {
        if (readiness == DailyReadiness.FRESH) {
            return ReadinessAdaptationResult(basePlan, null)
        }

        val adaptedSteps = basePlan.mainSteps.map { step ->
            if (step.isPlateChangeStep) return@map step
            when (readiness) {
                DailyReadiness.TIRED -> {
                    val reducedSets = (step.sets - 1).coerceAtLeast(2)
                    val reducedReps = (step.reps * 0.85f).roundToInt().coerceAtLeast(4)
                    val reducedWork = step.workSeconds?.let { (it * 0.85f).roundToInt().coerceAtLeast(15) }
                    step.copy(
                        sets = reducedSets,
                        reps = reducedReps,
                        workSeconds = reducedWork,
                        restSeconds = if (step.restSeconds > 0) step.restSeconds + 15 else 0,
                        adaptationNote = "Mode Fatigué : volume réduit (~25 %) pour préserver technique & récupération"
                    )
                }

                DailyReadiness.SHOULDERS_STIFF -> {
                    val replacementId = shoulderSafeSwaps[step.exerciseId]
                    if (replacementId != null && ExerciseCatalog.byId[replacementId] != null) {
                        val replacement = ExerciseCatalog.findById(replacementId)
                        WeightAdaptationEngine.adaptStep(
                            exercise = replacement,
                            weightKg = step.weightKg,
                            level = basePlan.level,
                            format = basePlan.format,
                            baseSets = step.sets,
                            allowVariantSwap = false
                        ).copy(
                            adaptationNote = "Épaules raides : remplacé par ${replacement.name} (sans surcharge overhead)"
                        )
                    } else {
                        step
                    }
                }

                DailyReadiness.BACK_SENSITIVE -> {
                    val replacementId = backSafeSwaps[step.exerciseId]
                    if (replacementId != null && ExerciseCatalog.byId[replacementId] != null) {
                        val replacement = ExerciseCatalog.findById(replacementId)
                        WeightAdaptationEngine.adaptStep(
                            exercise = replacement,
                            weightKg = step.weightKg,
                            level = basePlan.level,
                            format = basePlan.format,
                            baseSets = step.sets.coerceAtMost(3),
                            allowVariantSwap = false
                        ).copy(
                            adaptationNote = "Dos sensible : variante rachis-safe McGill (${replacement.name})"
                        )
                    } else {
                        step.copy(sets = step.sets.coerceAtMost(3))
                    }
                }

                DailyReadiness.FRESH -> step
            }
        }

        val summary = when (readiness) {
            DailyReadiness.TIRED -> "Volume réduit de ~25 % et repos allongés (+15s) pour stimuler sans accumuler de fatigue nerveuse."
            DailyReadiness.SHOULDERS_STIFF -> "Mouvements au-dessus de la tête remplacés par des variantes articulaires sûres (Floor Press, Row, Core)."
            DailyReadiness.BACK_SENSITIVE -> "Protocole rachis protégé (McGill) : balistiques lourds et charnières intenses remplacés par gainage et jambes contrôlées."
            DailyReadiness.FRESH -> null
        }

        return ReadinessAdaptationResult(
            plan = basePlan.copy(
                mainSteps = adaptedSteps,
                includeWarmup = true // Always reinforce warmup on stiff/sensitive/tired days
            ),
            summaryNote = summary
        )
    }
}
