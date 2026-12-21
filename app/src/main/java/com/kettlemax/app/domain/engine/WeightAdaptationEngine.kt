package com.kettlemax.app.domain.engine

import com.kettlemax.app.data.catalog.ExerciseCatalog
import com.kettlemax.app.domain.model.Exercise
import com.kettlemax.app.domain.model.ExercisePhase
import com.kettlemax.app.domain.model.FitnessLevel
import com.kettlemax.app.domain.model.MovementPattern
import com.kettlemax.app.domain.model.WorkoutExerciseStep
import com.kettlemax.app.domain.model.WorkoutFormat
import kotlin.math.roundToInt

enum class RelativeLoad(val label: String) {
    LIGHT("Charge légère — focus volume, tempo & stabilité"),
    MODERATE("Charge idéale — équilibre force & technique"),
    HEAVY("Charge lourde — focus force pure & repos étendus")
}

object WeightAdaptationEngine {

    /**
     * Evaluates whether [weightKg] is light, moderate, or heavy for the given [level] and [exercise].
     */
    fun classifyLoad(weightKg: Int, level: FitnessLevel, exercise: Exercise): RelativeLoad {
        if (exercise.phase != ExercisePhase.MAIN) return RelativeLoad.MODERATE

        val isUpperStrict = exercise.pattern == MovementPattern.PUSH ||
            exercise.id == "kb_half_tgu" ||
            exercise.id == "kb_turkish_get_up" ||
            exercise.id == "kb_halo"

        val baseModerate = when (level) {
            FitnessLevel.BEGINNER -> if (isUpperStrict) 8 else 12
            FitnessLevel.INTERMEDIATE -> if (isUpperStrict) 12 else 16
            FitnessLevel.ADVANCED -> if (isUpperStrict) 16 else 24
        }

        return when {
            weightKg <= (baseModerate * 0.72f).roundToInt() -> RelativeLoad.LIGHT
            weightKg >= (baseModerate * 1.35f).roundToInt() -> RelativeLoad.HEAVY
            else -> RelativeLoad.MODERATE
        }
    }

    /**
     * Adapts an exercise step (possibly swapping to a safer heavy variant or harder light variant)
     * according to selected weight, level, and workout format.
     */
    fun adaptStep(
        exercise: Exercise,
        weightKg: Int,
        level: FitnessLevel,
        format: WorkoutFormat,
        baseSets: Int,
        allowVariantSwap: Boolean = true
    ): WorkoutExerciseStep {
        if (exercise.phase != ExercisePhase.MAIN) {
            return WorkoutExerciseStep(
                exerciseId = exercise.id,
                phase = exercise.phase,
                sets = 1,
                reps = exercise.defaultReps,
                workSeconds = exercise.defaultWorkSeconds,
                restSeconds = exercise.defaultRestSeconds,
                isTimed = true,
                weightKg = 0,
                adaptationNote = null
            )
        }

        val relativeLoad = classifyLoad(weightKg, level, exercise)
        var selected = exercise
        var note: String? = null

        if (allowVariantSwap) {
            if (relativeLoad == RelativeLoad.HEAVY && exercise.heavyFallbackId != null && weightKg > exercise.recommendedWeightMaxKg - 4) {
                val fallback = ExerciseCatalog.byId[exercise.heavyFallbackId]
                if (fallback != null) {
                    selected = fallback
                    note = "Variante adaptée à $weightKg kg (sécurité articulaire vs ${exercise.name})"
                }
            } else if (relativeLoad == RelativeLoad.LIGHT && exercise.lightProgressionId != null && level != FitnessLevel.BEGINNER) {
                val progression = ExerciseCatalog.byId[exercise.lightProgressionId]
                if (progression != null && progression.minLevel.ordinal <= level.ordinal) {
                    selected = progression
                    note = "Variante plus exigeante choisie pour maximiser le stimulus à $weightKg kg"
                }
            }
        }

        val isCarry = selected.id == "kb_suitcase_carry" || selected.id == "kb_rack_carry"
        val isTimedFormat = format == WorkoutFormat.CIRCUIT_HIIT || isCarry

        val repsMultiplier = when (relativeLoad) {
            RelativeLoad.LIGHT -> 1.25f
            RelativeLoad.MODERATE -> 1.0f
            RelativeLoad.HEAVY -> 0.75f
        }
        val levelMultiplier = when (level) {
            FitnessLevel.BEGINNER -> 0.85f
            FitnessLevel.INTERMEDIATE -> 1.0f
            FitnessLevel.ADVANCED -> 1.15f
        }

        val rawReps = (selected.defaultReps * repsMultiplier * levelMultiplier).roundToInt()
        val adaptedReps = when {
            isCarry -> 1
            selected.id == "kb_turkish_get_up" || selected.id == "kb_half_tgu" ->
                rawReps.coerceIn(2, 5)
            format == WorkoutFormat.EMOM ->
                (rawReps * 0.8f).roundToInt().coerceIn(5, 14)
            format == WorkoutFormat.COMPLEX ->
                (rawReps * 0.7f).roundToInt().coerceIn(4, 10)
            else -> rawReps.coerceIn(4, 22)
        }

        val adaptedWorkSeconds = when {
            isCarry -> when (relativeLoad) {
                RelativeLoad.LIGHT -> 45
                RelativeLoad.MODERATE -> 35
                RelativeLoad.HEAVY -> 25
            }
            format == WorkoutFormat.CIRCUIT_HIIT -> when {
                selected.id == "kb_snatch" || selected.id == "kb_high_pull" -> 20 // Protocole inspiré Falatic 2015
                relativeLoad == RelativeLoad.HEAVY -> 30
                relativeLoad == RelativeLoad.LIGHT -> 40
                else -> 35
            }
            format == WorkoutFormat.EMOM -> 60
            else -> null
        }

        // Rest intervals informed by Schoenfeld et al. (2016) for strength vs Falatic/Farrar for conditioning
        val adaptedRestSeconds = when (format) {
            WorkoutFormat.SETS_REPS -> when (relativeLoad) {
                RelativeLoad.HEAVY -> (selected.defaultRestSeconds + 30).coerceIn(90, 150)
                RelativeLoad.MODERATE -> selected.defaultRestSeconds.coerceIn(60, 120)
                RelativeLoad.LIGHT -> (selected.defaultRestSeconds - 15).coerceIn(45, 75)
            }
            WorkoutFormat.CIRCUIT_HIIT -> when (relativeLoad) {
                RelativeLoad.HEAVY -> 30
                RelativeLoad.MODERATE -> 25
                RelativeLoad.LIGHT -> 20
            }
            WorkoutFormat.EMOM -> 0 // Repos = reste de la minute
            WorkoutFormat.COMPLEX -> when (relativeLoad) {
                RelativeLoad.HEAVY -> 120
                RelativeLoad.MODERATE -> 90
                RelativeLoad.LIGHT -> 75
            }
        }

        if (note == null) {
            note = when (relativeLoad) {
                RelativeLoad.LIGHT -> "Charge légère ($weightKg kg) : volume augmenté & tempo contrôlé"
                RelativeLoad.MODERATE -> "Charge optimale ($weightKg kg) : équilibre force & technique"
                RelativeLoad.HEAVY -> "Charge lourde ($weightKg kg) : reps réduites, repos longs (Schoenfeld 2016)"
            }
        }

        return WorkoutExerciseStep(
            exerciseId = selected.id,
            phase = ExercisePhase.MAIN,
            sets = baseSets.coerceIn(2, 6),
            reps = adaptedReps,
            workSeconds = adaptedWorkSeconds,
            restSeconds = adaptedRestSeconds,
            isTimed = isTimedFormat,
            weightKg = weightKg,
            adaptationNote = note
        )
    }
}
