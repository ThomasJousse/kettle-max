package com.kettlemax.app.domain.engine

import com.kettlemax.app.data.catalog.ExerciseCatalog
import com.kettlemax.app.domain.model.Exercise
import com.kettlemax.app.domain.model.ExercisePhase
import com.kettlemax.app.domain.model.FitnessLevel
import com.kettlemax.app.domain.model.MovementDifficulty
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
    fun classifyLoad(weightKg: Double, level: FitnessLevel, exercise: Exercise): RelativeLoad {
        if (exercise.phase != ExercisePhase.MAIN) return RelativeLoad.MODERATE

        val isUpperStrict = isUpperStrictExercise(exercise)

        val baseModerate = when (level) {
            FitnessLevel.BEGINNER -> if (isUpperStrict) 8.5 else 12.0
            FitnessLevel.INTERMEDIATE -> if (isUpperStrict) 13.0 else 16.5
            FitnessLevel.ADVANCED -> if (isUpperStrict) 18.0 else 22.0
        }

        return when {
            weightKg <= baseModerate * 0.75 -> RelativeLoad.LIGHT
            weightKg >= baseModerate * 1.32 -> RelativeLoad.HEAVY
            else -> RelativeLoad.MODERATE
        }
    }

    fun isUpperStrictExercise(exercise: Exercise): Boolean =
        exercise.pattern == MovementPattern.PUSH ||
            exercise.id == "kb_half_tgu" ||
            exercise.id == "kb_turkish_get_up" ||
            exercise.id == "kb_halo"

    /**
     * Adapts an exercise step (possibly swapping to a safer heavy variant or harder light variant)
     * according to selected [weightKg], [level], [format], and optional Decathlon 12 kg floor protection.
     */
    fun adaptStep(
        exercise: Exercise,
        weightKg: Double,
        level: FitnessLevel,
        format: WorkoutFormat,
        baseSets: Int,
        allowVariantSwap: Boolean = true,
        adjustableBase12Floor: Boolean = false,
        maxDifficulty: MovementDifficulty = MovementDifficulty.EXPERT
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
                weightKg = 0.0,
                adaptationNote = null
            )
        }

        val relativeLoad = classifyLoad(weightKg, level, exercise)
        var selected = exercise
        var note: String? = null
        val weightLabel = AdjustableKettlebellEngine.formatKg(weightKg)

        // Base 12 kg Beginner Floor Protection (Decathlon 12-24 kg cannot go below 12 kg)
        if (allowVariantSwap && adjustableBase12Floor && level == FitnessLevel.BEGINNER && weightKg >= 12.0) {
            when (exercise.id) {
                "kb_overhead_press" -> {
                    val pushPress = ExerciseCatalog.byId["kb_push_press"]
                    if (pushPress != null) {
                        selected = pushPress
                        note = "Plancher 12 kg : Push Press (descente lente 3s) pour bâtir la force du Strict Press"
                    }
                }
                "kb_turkish_get_up" -> {
                    val halfTgu = ExerciseCatalog.byId["kb_half_tgu"]
                    if (halfTgu != null) {
                        selected = halfTgu
                        note = "Plancher 12 kg : commence par 1 rep à vide puis Demi-TGU à $weightLabel"
                    }
                }
                "kb_bottoms_up_press" -> {
                    val floorPress = ExerciseCatalog.byId["kb_floor_press"]
                    if (floorPress != null) {
                        selected = floorPress
                        note = "Plancher 12 kg : Floor Press sécuritaire (plus stable qu'une cloche ajustable en Bottoms-Up)"
                    }
                }
            }
        }

        if (note == null && allowVariantSwap) {
            if (relativeLoad == RelativeLoad.HEAVY && exercise.heavyFallbackId != null && weightKg > exercise.recommendedWeightMaxKg - 4) {
                val fallback = ExerciseCatalog.byId[exercise.heavyFallbackId]
                if (fallback != null && fallback.difficulty.tier <= maxDifficulty.tier) {
                    selected = fallback
                    note = "Variante adaptée à $weightLabel (sécurité articulaire vs ${exercise.name})"
                }
            } else if (relativeLoad == RelativeLoad.LIGHT && exercise.lightProgressionId != null && level != FitnessLevel.BEGINNER) {
                val progression = ExerciseCatalog.byId[exercise.lightProgressionId]
                if (progression != null && progression.minLevel.ordinal <= level.ordinal && progression.difficulty.tier <= maxDifficulty.tier) {
                    selected = progression
                    note = "Variante plus exigeante choisie pour maximiser le stimulus à $weightLabel"
                }
            }
        }

        // Safety reminder for Bottoms-Up with adjustable shell
        if (selected.id == "kb_bottoms_up_press" && adjustableBase12Floor) {
            note = "Vérifie bien le verrouillage de la cloche ajustable avant le Bottoms-Up ($weightLabel)"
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
                selected.id == "kb_snatch" || selected.id == "kb_high_pull" -> 20
                relativeLoad == RelativeLoad.HEAVY -> 30
                relativeLoad == RelativeLoad.LIGHT -> 40
                else -> 35
            }
            format == WorkoutFormat.EMOM -> 60
            else -> null
        }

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
            WorkoutFormat.EMOM -> 0
            WorkoutFormat.COMPLEX -> when (relativeLoad) {
                RelativeLoad.HEAVY -> 120
                RelativeLoad.MODERATE -> 90
                RelativeLoad.LIGHT -> 75
            }
        }

        if (note == null) {
            note = when (relativeLoad) {
                RelativeLoad.LIGHT -> "Charge légère ($weightLabel) : volume augmenté & tempo contrôlé"
                RelativeLoad.MODERATE -> "Charge optimale ($weightLabel) : équilibre force & technique"
                RelativeLoad.HEAVY -> "Charge lourde ($weightLabel) : reps réduites, repos longs (Schoenfeld 2016)"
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
