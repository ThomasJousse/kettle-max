package com.kettlemax.app.domain.engine

import com.kettlemax.app.domain.model.PlateInventory
import com.kettlemax.app.domain.model.ProgressionAdvice
import com.kettlemax.app.domain.model.RpeFeedback
import com.kettlemax.app.domain.model.WeightTier

object ProgressionEngine {

    /**
     * Computes evidence-based double-progression & micro-loading advice.
     * Supports both Decathlon Adjustable 12-24 kg micro-increments (+0.5 / +1 / +2 kg)
     * and classic fixed kettlebell tiers.
     */
    fun evaluateNextStep(
        currentWeightKg: Double,
        feedback: RpeFeedback,
        consecutiveEasyAtSameWeight: Int = 0,
        adjustableMode: Boolean = false,
        plateInventory: PlateInventory = PlateInventory.BASE_ONLY,
        preferMicroJump: Boolean = true
    ): ProgressionAdvice {
        val currentLabel = AdjustableKettlebellEngine.formatKg(currentWeightKg)

        if (adjustableMode) {
            val desiredDelta = if (preferMicroJump) 1.0 else 2.0
            val nextMicro = AdjustableKettlebellEngine.nextStepWeight(currentWeightKg, plateInventory, desiredDelta)
            return when (feedback) {
                RpeFeedback.EASY -> {
                    if (consecutiveEasyAtSameWeight >= 1) {
                        if (nextMicro != null) {
                            val nextLabel = AdjustableKettlebellEngine.formatKg(nextMicro)
                            val recipe = AdjustableKettlebellEngine.computeRecipe(nextMicro, plateInventory)
                            ProgressionAdvice(
                                headline = "Micro-chargement prêt : passe à $nextLabel !",
                                detail = "Surcharge progressive idéale sans palier brutal : configure ${recipe.shortSummary()} dès la prochaine séance.",
                                suggestedNextWeightKg = nextMicro,
                                suggestedRepsDelta = 0
                            )
                        } else if (!plateInventory.hasAdditionalPlates) {
                            ProgressionAdvice(
                                headline = "Base 12 kg maîtrisée — ajoute des disques 28 mm !",
                                detail = "Tu as de la marge sur la base 12 kg. Ajoute des disques fonte 28 mm (0,5 / 1 / 2 kg) dans ta Decathlon pour progresser vers 13–14 kg, ou ajoute +2 reps en attendant.",
                                suggestedNextWeightKg = currentWeightKg,
                                suggestedRepsDelta = 2
                            )
                        } else {
                            ProgressionAdvice(
                                headline = "Charge max de tes disques atteinte ($currentLabel) !",
                                detail = "Ajoute +2 reps ou ralentis le tempo excentrique (3s) — ou complète ton kit de disques 28 mm jusqu'à 24 kg.",
                                suggestedNextWeightKg = currentWeightKg,
                                suggestedRepsDelta = 2
                            )
                        }
                    } else {
                        val hintTarget = nextMicro?.let { AdjustableKettlebellEngine.formatKg(it) } ?: "un poids supérieur"
                        ProgressionAdvice(
                            headline = "Ajoute +2 répétitions à $currentLabel",
                            detail = "Encore une séance facile à $currentLabel et tu pourras micro-charger vers $hintTarget.",
                            suggestedNextWeightKg = currentWeightKg,
                            suggestedRepsDelta = 2
                        )
                    }
                }

                RpeFeedback.PERFECT -> ProgressionAdvice(
                    headline = "Zone optimale (RPE 7.5–8.5) à $currentLabel !",
                    detail = "Stimulus idéal force & hypertrophie. Garde $currentLabel et vise +1 rep ou une exécution encore plus explosive la prochaine fois.",
                    suggestedNextWeightKg = currentWeightKg,
                    suggestedRepsDelta = 1
                )

                RpeFeedback.HARD -> ProgressionAdvice(
                    headline = "Consolide $currentLabel avant d'ajouter des disques",
                    detail = "Conserve $currentLabel avec des temps de repos complets (90–120s, Schoenfeld 2016) jusqu'à ce que la séance passe en « Parfait ».",
                    suggestedNextWeightKg = currentWeightKg,
                    suggestedRepsDelta = 0
                )
            }
        }

        // Classic fixed-tier progression
        val currentTier = WeightTier.fromKg(currentWeightKg.toInt())
        val nextTier = currentTier.nextTier()
        val prevTier = currentTier.previousTier()

        return when (feedback) {
            RpeFeedback.EASY -> {
                if (consecutiveEasyAtSameWeight >= 1 && nextTier != currentTier) {
                    ProgressionAdvice(
                        headline = "Prêt à passer à ${nextTier.label} !",
                        detail = "Plusieurs séances ressenties comme faciles à ${currentTier.label}. Monte au palier ${nextTier.label} dès la prochaine séance.",
                        suggestedNextWeightKg = nextTier.kg.toDouble(),
                        suggestedRepsDelta = 0
                    )
                } else {
                    ProgressionAdvice(
                        headline = "Augmente de +2 répétitions la prochaine fois",
                        detail = "Tu maîtrises bien ${currentTier.label}. Ajoute 2 reps par série avant de passer à ${nextTier.label}.",
                        suggestedNextWeightKg = currentTier.kg.toDouble(),
                        suggestedRepsDelta = 2
                    )
                }
            }

            RpeFeedback.PERFECT -> ProgressionAdvice(
                headline = "Zone optimale (RPE 7.5–8.5) atteinte !",
                detail = "Garde ${currentTier.label} et vise +1 rep ou une exécution plus explosive la prochaine fois.",
                suggestedNextWeightKg = currentTier.kg.toDouble(),
                suggestedRepsDelta = 1
            )

            RpeFeedback.HARD -> {
                val hint = if (prevTier != currentTier) {
                    "Conserve ${currentTier.label} avec des temps de repos complets (90–120s, Schoenfeld 2016) ou redescends ponctuellement à ${prevTier.label}."
                } else {
                    "Conserve ${currentTier.label}, allonge les repos à 90–120s et privilégie la qualité de chaque répétition."
                }
                ProgressionAdvice(
                    headline = "Consolide ${currentTier.label} avant de monter",
                    detail = hint,
                    suggestedNextWeightKg = currentTier.kg.toDouble(),
                    suggestedRepsDelta = 0
                )
            }
        }
    }
}
