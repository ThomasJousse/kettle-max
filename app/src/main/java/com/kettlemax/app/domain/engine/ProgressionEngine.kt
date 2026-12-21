package com.kettlemax.app.domain.engine

import com.kettlemax.app.domain.model.ProgressionAdvice
import com.kettlemax.app.domain.model.RpeFeedback
import com.kettlemax.app.domain.model.WeightTier

object ProgressionEngine {

    /**
     * Computes evidence-based double-progression advice based on session RPE feedback
     * and recent sessions logged at the same weight.
     */
    fun evaluateNextStep(
        currentWeightKg: Int,
        feedback: RpeFeedback,
        consecutiveEasyAtSameWeight: Int = 0
    ): ProgressionAdvice {
        val currentTier = WeightTier.fromKg(currentWeightKg)
        val nextTier = currentTier.nextTier()
        val prevTier = currentTier.previousTier()

        return when (feedback) {
            RpeFeedback.EASY -> {
                if (consecutiveEasyAtSameWeight >= 1 && nextTier != currentTier) {
                    ProgressionAdvice(
                        headline = "Prêt à passer à ${nextTier.label} !",
                        detail = "Plusieurs séances ressenties comme faciles à ${currentTier.label}. Selon le principe de surcharge progressive, monte au palier ${nextTier.label} dès la prochaine séance.",
                        suggestedNextWeightKg = nextTier.kg,
                        suggestedRepsDelta = 0
                    )
                } else {
                    ProgressionAdvice(
                        headline = "Augmente de +2 répétitions la prochaine fois",
                        detail = "Tu maîtrises bien ${currentTier.label}. Ajoute 2 reps par série (ou réduis le repos de 15s) à la prochaine séance avant de passer à ${nextTier.label}.",
                        suggestedNextWeightKg = currentTier.kg,
                        suggestedRepsDelta = 2
                    )
                }
            }

            RpeFeedback.PERFECT -> {
                ProgressionAdvice(
                    headline = "Zone optimale (RPE 7.5–8.5) atteinte !",
                    detail = "C'est le stimulus idéal pour la force et l'hypertrophie sans dégrader la technique. Garde ${currentTier.label} et vise +1 rep ou une exécution encore plus explosive la prochaine fois.",
                    suggestedNextWeightKg = currentTier.kg,
                    suggestedRepsDelta = 1
                )
            }

            RpeFeedback.HARD -> {
                val hint = if (prevTier != currentTier) {
                    "Conserve ${currentTier.label} avec des temps de repos complets (90–120s, Schoenfeld 2016) ou redescends ponctuellement à ${prevTier.label} si la technique s'est dégradée."
                } else {
                    "Conserve ${currentTier.label}, allonge les repos à 90–120s et privilégie la qualité de chaque répétition."
                }
                ProgressionAdvice(
                    headline = "Consolide ${currentTier.label} avant de monter",
                    detail = hint,
                    suggestedNextWeightKg = currentTier.kg,
                    suggestedRepsDelta = 0
                )
            }
        }
    }
}
