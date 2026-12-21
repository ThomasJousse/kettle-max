package com.kettlemax.app.domain.engine

import com.kettlemax.app.data.catalog.ExerciseCatalog
import com.kettlemax.app.domain.model.BodyZone
import com.kettlemax.app.domain.model.Exercise
import com.kettlemax.app.domain.model.FitnessLevel
import com.kettlemax.app.domain.model.MovementPattern
import com.kettlemax.app.domain.model.ProgramSessionTemplate
import com.kettlemax.app.domain.model.TrainingProgram
import com.kettlemax.app.domain.model.WorkoutDuration
import com.kettlemax.app.domain.model.WorkoutExerciseStep
import com.kettlemax.app.domain.model.WorkoutFormat
import com.kettlemax.app.domain.model.WorkoutPlan
import java.util.UUID

object WorkoutGeneratorEngine {

    /**
     * Instantiates a concrete [WorkoutPlan] from a program session template,
     * dynamically adapting every step to the user's selected [weightKg] and [level].
     */
    fun buildFromProgramSession(
        program: TrainingProgram,
        session: ProgramSessionTemplate,
        weightKg: Int,
        level: FitnessLevel = program.level,
        includeWarmup: Boolean = true,
        includeCooldown: Boolean = true
    ): WorkoutPlan {
        val mainSteps = session.exerciseIds.mapNotNull { id ->
            ExerciseCatalog.byId[id]?.let { exercise ->
                WeightAdaptationEngine.adaptStep(
                    exercise = exercise,
                    weightKg = weightKg,
                    level = level,
                    format = session.format,
                    baseSets = session.baseSets,
                    allowVariantSwap = true
                )
            }
        }

        val citations = collectCitations(mainSteps)

        return WorkoutPlan(
            id = "${program.id}_w${session.week}_d${session.dayNumber}_${weightKg}kg",
            title = session.title,
            subtitle = "${program.title} · ${session.focusLabel}",
            programId = program.id,
            programWeek = session.week,
            programDay = session.dayNumber,
            level = level,
            weightKg = weightKg,
            zones = session.zones,
            durationMinutes = session.durationMinutes,
            format = session.format,
            includeWarmup = includeWarmup,
            includeCooldown = includeCooldown,
            scientificRationale = session.scientificRationale,
            scientificCitations = citations,
            warmupSteps = defaultWarmupSteps(session.durationMinutes),
            mainSteps = mainSteps,
            cooldownSteps = defaultCooldownSteps(),
            emomMinutes = session.emomMinutes,
            circuitRounds = session.circuitRounds
        )
    }

    /**
     * Generates a balanced, science-backed workout tailored to [weightKg], [level], [zones],
     * [duration], and [format].
     */
    fun generateCustomWorkout(
        weightKg: Int,
        level: FitnessLevel,
        zones: Set<BodyZone>,
        duration: WorkoutDuration,
        format: WorkoutFormat,
        includeWarmup: Boolean = true,
        includeCooldown: Boolean = true,
        seed: Int = 0
    ): WorkoutPlan {
        val effectiveZones = if (zones.isEmpty()) setOf(BodyZone.FULL_BODY) else zones
        val isFullBody = BodyZone.FULL_BODY in effectiveZones

        val (exerciseCount, baseSets) = when (duration) {
            WorkoutDuration.MIN_10 -> 3 to 3
            WorkoutDuration.MIN_15 -> 4 to 3
            WorkoutDuration.MIN_20 -> 4 to 4
            WorkoutDuration.MIN_30 -> 5 to 4
            WorkoutDuration.MIN_45 -> 6 to 4
        }

        val eligible = ExerciseCatalog.mainExercises.filter { ex ->
            ex.minLevel.ordinal <= level.ordinal
        }

        val selected = selectBalancedExercises(
            pool = eligible,
            zones = effectiveZones,
            isFullBody = isFullBody,
            targetCount = exerciseCount,
            format = format,
            seed = seed
        )

        val mainSteps = selected.map { ex ->
            WeightAdaptationEngine.adaptStep(
                exercise = ex,
                weightKg = weightKg,
                level = level,
                format = format,
                baseSets = baseSets,
                allowVariantSwap = true
            )
        }

        val zoneTitle = if (isFullBody) {
            "Full Body"
        } else {
            effectiveZones.joinToString(" + ") { it.shortLabel }
        }

        val emomMinutes = if (format == WorkoutFormat.EMOM) {
            (duration.minutes - if (includeWarmup) 3 else 0).coerceIn(8, 36)
        } else null

        val circuitRounds = if (format == WorkoutFormat.CIRCUIT_HIIT) {
            when (duration) {
                WorkoutDuration.MIN_10 -> 3
                WorkoutDuration.MIN_15 -> 4
                WorkoutDuration.MIN_20 -> 4
                WorkoutDuration.MIN_30 -> 5
                WorkoutDuration.MIN_45 -> 6
            }
        } else null

        val rationale = buildScientificRationale(
            format = format,
            weightKg = weightKg,
            level = level,
            selected = selected
        )

        return WorkoutPlan(
            id = "custom_${UUID.randomUUID().toString().take(8)}",
            title = "Séance $zoneTitle · ${duration.label}",
            subtitle = "${format.label} · ${level.label} · $weightKg kg",
            level = level,
            weightKg = weightKg,
            zones = effectiveZones.toList(),
            durationMinutes = duration.minutes,
            format = format,
            includeWarmup = includeWarmup,
            includeCooldown = includeCooldown,
            scientificRationale = rationale,
            scientificCitations = collectCitations(mainSteps),
            warmupSteps = defaultWarmupSteps(duration.minutes),
            mainSteps = mainSteps,
            cooldownSteps = defaultCooldownSteps(),
            emomMinutes = emomMinutes,
            circuitRounds = circuitRounds
        )
    }

    private fun selectBalancedExercises(
        pool: List<Exercise>,
        zones: Set<BodyZone>,
        isFullBody: Boolean,
        targetCount: Int,
        format: WorkoutFormat,
        seed: Int
    ): List<Exercise> {
        val chosen = mutableListOf<Exercise>()

        // Desired movement patterns order for optimal neuromuscular balance
        val desiredPatterns = when {
            isFullBody -> listOf(
                MovementPattern.BALLISTIC,
                MovementPattern.SQUAT,
                MovementPattern.PUSH,
                MovementPattern.PULL,
                MovementPattern.CARRY_CORE,
                MovementPattern.HIP_HINGE
            )
            BodyZone.UPPER_BODY in zones && zones.size == 1 -> listOf(
                MovementPattern.PUSH,
                MovementPattern.PULL,
                MovementPattern.PUSH,
                MovementPattern.PULL,
                MovementPattern.CARRY_CORE,
                MovementPattern.BALLISTIC
            )
            BodyZone.LOWER_BODY in zones && zones.size == 1 -> listOf(
                MovementPattern.SQUAT,
                MovementPattern.HIP_HINGE,
                MovementPattern.BALLISTIC,
                MovementPattern.SQUAT,
                MovementPattern.HIP_HINGE,
                MovementPattern.CARRY_CORE
            )
            BodyZone.BACK_POSTERIOR in zones && zones.size == 1 -> listOf(
                MovementPattern.BALLISTIC,
                MovementPattern.HIP_HINGE,
                MovementPattern.PULL,
                MovementPattern.CARRY_CORE,
                MovementPattern.PULL,
                MovementPattern.SQUAT
            )
            BodyZone.CORE in zones && zones.size == 1 -> listOf(
                MovementPattern.CARRY_CORE,
                MovementPattern.CARRY_CORE,
                MovementPattern.BALLISTIC,
                MovementPattern.CARRY_CORE,
                MovementPattern.PUSH,
                MovementPattern.SQUAT
            )
            else -> listOf(
                MovementPattern.BALLISTIC,
                MovementPattern.SQUAT,
                MovementPattern.PUSH,
                MovementPattern.PULL,
                MovementPattern.CARRY_CORE,
                MovementPattern.HIP_HINGE
            )
        }

        val zoneMatchedPool = if (isFullBody) {
            pool
        } else {
            val matching = pool.filter { ex -> ex.zones.any { it in zones } }
            if (matching.size >= targetCount) matching else pool
        }

        // For COMPLEX format, prefer flow-friendly kettlebell movements (Clean, Press, Squat, Swing, Row, Snatch)
        val prioritizedPool = if (format == WorkoutFormat.COMPLEX) {
            zoneMatchedPool.sortedByDescending { ex ->
                ex.id in setOf(
                    "kb_clean", "kb_overhead_press", "kb_push_press",
                    "kb_rack_squat", "kb_goblet_squat", "kb_swing_one_arm",
                    "kb_swing_two_hand", "kb_single_arm_row", "kb_snatch", "kb_high_pull"
                )
            }
        } else {
            zoneMatchedPool
        }

        for ((idx, pattern) in desiredPatterns.withIndex()) {
            if (chosen.size >= targetCount) break
            val candidates = prioritizedPool.filter { ex ->
                ex.pattern == pattern && ex.id !in chosen.map { it.id }
            }
            if (candidates.isNotEmpty()) {
                val pickIndex = (seed + idx) % candidates.size
                chosen.add(candidates[pickIndex])
            }
        }

        // Fill any remaining slots if a specific zone filter had fewer patterns
        if (chosen.size < targetCount) {
            val remaining = prioritizedPool.filter { ex -> ex.id !in chosen.map { it.id } }
            for ((idx, ex) in remaining.withIndex()) {
                if (chosen.size >= targetCount) break
                val rotated = remaining[(seed + idx) % remaining.size]
                if (rotated.id !in chosen.map { it.id }) {
                    chosen.add(rotated)
                }
            }
        }

        return chosen
    }

    private fun buildScientificRationale(
        format: WorkoutFormat,
        weightKg: Int,
        level: FitnessLevel,
        selected: List<Exercise>
    ): String {
        val patterns = selected.map { it.pattern.label }.distinct().joinToString(", ")
        val formatNote = when (format) {
            WorkoutFormat.SETS_REPS ->
                "Repos calibrés selon Schoenfeld et al. (2016) pour préserver la qualité mécanique et maximiser force & hypertrophie."
            WorkoutFormat.CIRCUIT_HIIT ->
                "Intervalles courts inspirés de Falatic et al. (2015) et Farrar et al. (2010) pour stimuler conjointement VO2max et endurance musculaire."
            WorkoutFormat.EMOM ->
                "Format EMOM assurant un ratio travail/récupération constant pour maintenir une vitesse d'exécution explosive (Lake & Lauder, 2012)."
            WorkoutFormat.COMPLEX ->
                "Enchaînement sans pause augmentant le temps sous tension et le transfert métabolique global (Manocchia et al., 2013)."
        }
        return "Séance équilibrée autour de : $patterns. Calibrée pour $weightKg kg (${level.label}). $formatNote"
    }

    private fun collectCitations(steps: List<WorkoutExerciseStep>): List<String> {
        return steps.mapNotNull { ExerciseCatalog.byId[it.exerciseId]?.scientificRef?.citation }
            .distinct()
            .take(4)
    }

    fun defaultWarmupSteps(durationMinutes: Int): List<WorkoutExerciseStep> {
        val count = if (durationMinutes <= 15) 2 else 3
        return ExerciseCatalog.warmupExercises.take(count).map { ex ->
            WeightAdaptationEngine.adaptStep(
                exercise = ex,
                weightKg = 0,
                level = FitnessLevel.BEGINNER,
                format = WorkoutFormat.CIRCUIT_HIIT,
                baseSets = 1,
                allowVariantSwap = false
            )
        }
    }

    fun defaultCooldownSteps(): List<WorkoutExerciseStep> {
        return ExerciseCatalog.cooldownExercises.map { ex ->
            WeightAdaptationEngine.adaptStep(
                exercise = ex,
                weightKg = 0,
                level = FitnessLevel.BEGINNER,
                format = WorkoutFormat.CIRCUIT_HIIT,
                baseSets = 1,
                allowVariantSwap = false
            )
        }
    }
}
