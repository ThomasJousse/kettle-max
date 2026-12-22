package com.kettlemax.app.domain.engine

import com.kettlemax.app.data.catalog.ExerciseCatalog
import com.kettlemax.app.domain.model.BodyZone
import com.kettlemax.app.domain.model.Exercise
import com.kettlemax.app.domain.model.ExercisePhase
import com.kettlemax.app.domain.model.FitnessLevel
import com.kettlemax.app.domain.model.MovementDifficulty
import com.kettlemax.app.domain.model.MovementPattern
import com.kettlemax.app.domain.model.PlateInventory
import com.kettlemax.app.domain.model.ProgramSessionTemplate
import com.kettlemax.app.domain.model.TrainingProgram
import com.kettlemax.app.domain.model.WorkoutDuration
import com.kettlemax.app.domain.model.WorkoutExerciseStep
import com.kettlemax.app.domain.model.WorkoutFormat
import com.kettlemax.app.domain.model.WorkoutPlan
import java.util.UUID
import kotlin.math.abs

object WorkoutGeneratorEngine {

    /**
     * Instantiates a concrete [WorkoutPlan] from a program session template,
     * dynamically adapting every step to the user's selected [weightKg], [level],
     * and optional Decathlon 12-24 kg 2-block plate-change optimization.
     */
    fun buildFromProgramSession(
        program: TrainingProgram,
        session: ProgramSessionTemplate,
        weightKg: Double,
        level: FitnessLevel = program.level,
        includeWarmup: Boolean = true,
        includeCooldown: Boolean = true,
        adjustableMode: Boolean = false,
        plateInventory: PlateInventory = PlateInventory.BASE_ONLY,
        twoBlockMode: Boolean = false
    ): WorkoutPlan {
        val exercises = session.exerciseIds.mapNotNull { ExerciseCatalog.byId[it] }
        val (mainSteps, secondaryWeight) = buildAdaptedMainSteps(
            exercises = exercises,
            primaryWeightKg = weightKg,
            level = level,
            format = session.format,
            baseSets = session.baseSets,
            adjustableMode = adjustableMode,
            plateInventory = plateInventory,
            twoBlockMode = twoBlockMode
        )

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
            secondaryWeightKg = secondaryWeight,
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
     * [duration], [format], and optional Decathlon adjustable 2-block plate grouping.
     */
    fun generateCustomWorkout(
        weightKg: Double,
        level: FitnessLevel,
        zones: Set<BodyZone>,
        duration: WorkoutDuration,
        format: WorkoutFormat,
        includeWarmup: Boolean = true,
        includeCooldown: Boolean = true,
        seed: Int = 0,
        adjustableMode: Boolean = false,
        plateInventory: PlateInventory = PlateInventory.BASE_ONLY,
        twoBlockMode: Boolean = false,
        recentExerciseIds: Set<String> = emptySet(),
        maxDifficulty: MovementDifficulty = MovementDifficulty.recommendedForLevel(level)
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
            ex.difficulty.tier <= maxDifficulty.tier
        }

        val selected = selectBalancedExercises(
            pool = eligible,
            zones = effectiveZones,
            isFullBody = isFullBody,
            targetCount = exerciseCount,
            format = format,
            seed = seed,
            recentExerciseIds = recentExerciseIds,
            maxDifficulty = maxDifficulty
        )

        val (mainSteps, secondaryWeight) = buildAdaptedMainSteps(
            exercises = selected,
            primaryWeightKg = weightKg,
            level = level,
            format = format,
            baseSets = baseSets,
            adjustableMode = adjustableMode,
            plateInventory = plateInventory,
            twoBlockMode = twoBlockMode,
            maxDifficulty = maxDifficulty
        )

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
            secondaryWeightKg = secondaryWeight,
            level = level,
            maxDifficulty = maxDifficulty,
            selected = selected
        )

        val weightSummary = if (secondaryWeight != null) {
            "${AdjustableKettlebellEngine.formatKg(weightKg)} / ${AdjustableKettlebellEngine.formatKg(secondaryWeight)}"
        } else {
            AdjustableKettlebellEngine.formatKg(weightKg)
        }

        return WorkoutPlan(
            id = "custom_${UUID.randomUUID().toString().take(8)}",
            title = "Séance $zoneTitle · ${duration.label}",
            subtitle = "${format.label} · ${maxDifficulty.shortLabel} · $weightSummary",
            level = level,
            maxMovementDifficulty = maxDifficulty,
            weightKg = weightKg,
            secondaryWeightKg = secondaryWeight,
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

    /**
     * When Decathlon adjustable 2-block mode is active on a SETS_REPS workout and the user has plates >12 kg,
     * groups Heavy (lower/ballistic/hinge) exercises into Block 1 and Lighter (upper strict/TGU/core) into Block 2
     * with ONE guided 60s plate-change transition step in between.
     */
    private fun buildAdaptedMainSteps(
        exercises: List<Exercise>,
        primaryWeightKg: Double,
        level: FitnessLevel,
        format: WorkoutFormat,
        baseSets: Int,
        adjustableMode: Boolean,
        plateInventory: PlateInventory,
        twoBlockMode: Boolean,
        maxDifficulty: MovementDifficulty = MovementDifficulty.EXPERT
    ): Pair<List<WorkoutExerciseStep>, Double?> {
        val canUseTwoBlocks = adjustableMode &&
            twoBlockMode &&
            format == WorkoutFormat.SETS_REPS &&
            plateInventory.hasAdditionalPlates &&
            primaryWeightKg > AdjustableKettlebellEngine.BASE_KG + 0.4

        if (canUseTwoBlocks) {
            val (heavyKg, lightKg) = AdjustableKettlebellEngine.computeTwoBlockWeights(primaryWeightKg, plateInventory)
            val heavyGroup = exercises.filterNot { WeightAdaptationEngine.isUpperStrictExercise(it) }
            val lightGroup = exercises.filter { WeightAdaptationEngine.isUpperStrictExercise(it) }

            if (heavyGroup.isNotEmpty() && lightGroup.isNotEmpty() && abs(heavyKg - lightKg) >= 0.5) {
                val fromRecipe = AdjustableKettlebellEngine.computeRecipe(heavyKg, plateInventory)
                val toRecipe = AdjustableKettlebellEngine.computeRecipe(lightKg, plateInventory)
                val instruction = AdjustableKettlebellEngine.transitionInstruction(fromRecipe, toRecipe)

                val block1 = heavyGroup.map { ex ->
                    WeightAdaptationEngine.adaptStep(
                        exercise = ex,
                        weightKg = heavyKg,
                        level = level,
                        format = format,
                        baseSets = baseSets,
                        allowVariantSwap = true,
                        adjustableBase12Floor = true,
                        maxDifficulty = maxDifficulty
                    )
                }
                val transitionStep = WorkoutExerciseStep(
                    exerciseId = "plate_change_transition",
                    phase = ExercisePhase.MAIN,
                    sets = 1,
                    reps = 1,
                    workSeconds = 60,
                    restSeconds = 0,
                    isTimed = true,
                    weightKg = lightKg,
                    adaptationNote = toRecipe.shortSummary(),
                    isPlateChangeStep = true,
                    plateChangeInstruction = instruction
                )
                val block2 = lightGroup.map { ex ->
                    WeightAdaptationEngine.adaptStep(
                        exercise = ex,
                        weightKg = lightKg,
                        level = level,
                        format = format,
                        baseSets = baseSets,
                        allowVariantSwap = true,
                        adjustableBase12Floor = true,
                        maxDifficulty = maxDifficulty
                    )
                }
                return Pair(block1 + transitionStep + block2, lightKg)
            }
        }

        val singleSteps = exercises.map { ex ->
            WeightAdaptationEngine.adaptStep(
                exercise = ex,
                weightKg = primaryWeightKg,
                level = level,
                format = format,
                baseSets = baseSets,
                allowVariantSwap = true,
                adjustableBase12Floor = adjustableMode,
                maxDifficulty = maxDifficulty
            )
        }
        return Pair(singleSteps, null)
    }

    private fun selectBalancedExercises(
        pool: List<Exercise>,
        zones: Set<BodyZone>,
        isFullBody: Boolean,
        targetCount: Int,
        format: WorkoutFormat,
        seed: Int,
        recentExerciseIds: Set<String> = emptySet(),
        maxDifficulty: MovementDifficulty = MovementDifficulty.EXPERT
    ): List<Exercise> {
        val chosen = mutableListOf<Exercise>()
        val rng = kotlin.random.Random(seed * 7919 + targetCount * 31 + format.ordinal * 17 + maxDifficulty.tier * 13)

        // When difficulty is Tier 1 (VERY_EASY, no ballistics yet), replace BALLISTIC slots with HIP_HINGE / CORE
        val fullBodyTemplates = if (maxDifficulty == MovementDifficulty.VERY_EASY) {
            listOf(
                listOf(MovementPattern.HIP_HINGE, MovementPattern.SQUAT, MovementPattern.PUSH, MovementPattern.PULL, MovementPattern.CARRY_CORE, MovementPattern.HIP_HINGE),
                listOf(MovementPattern.SQUAT, MovementPattern.PUSH, MovementPattern.HIP_HINGE, MovementPattern.PULL, MovementPattern.CARRY_CORE, MovementPattern.SQUAT),
                listOf(MovementPattern.HIP_HINGE, MovementPattern.PULL, MovementPattern.SQUAT, MovementPattern.PUSH, MovementPattern.CARRY_CORE, MovementPattern.PULL),
                listOf(MovementPattern.SQUAT, MovementPattern.PULL, MovementPattern.CARRY_CORE, MovementPattern.HIP_HINGE, MovementPattern.PUSH, MovementPattern.CARRY_CORE)
            )
        } else {
            listOf(
                listOf(MovementPattern.BALLISTIC, MovementPattern.SQUAT, MovementPattern.PUSH, MovementPattern.PULL, MovementPattern.CARRY_CORE, MovementPattern.HIP_HINGE),
                listOf(MovementPattern.HIP_HINGE, MovementPattern.PUSH, MovementPattern.SQUAT, MovementPattern.PULL, MovementPattern.CARRY_CORE, MovementPattern.BALLISTIC),
                listOf(MovementPattern.SQUAT, MovementPattern.PULL, MovementPattern.HIP_HINGE, MovementPattern.PUSH, MovementPattern.CARRY_CORE, MovementPattern.BALLISTIC),
                listOf(MovementPattern.BALLISTIC, MovementPattern.PUSH, MovementPattern.CARRY_CORE, MovementPattern.SQUAT, MovementPattern.PULL, MovementPattern.HIP_HINGE)
            )
        }

        val desiredPatterns = when {
            isFullBody -> fullBodyTemplates[Math.floorMod(seed, fullBodyTemplates.size)]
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
                MovementPattern.HIP_HINGE,
                MovementPattern.BALLISTIC,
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
            else -> fullBodyTemplates[Math.floorMod(seed, fullBodyTemplates.size)]
        }

        val zoneMatchedPool = if (isFullBody) {
            pool
        } else {
            val matching = pool.filter { ex -> ex.zones.any { it in zones } }
            if (matching.size >= targetCount) matching else pool
        }

        val complexPreferred = setOf(
            "kb_clean", "kb_overhead_press", "kb_push_press",
            "kb_rack_squat", "kb_goblet_squat", "kb_swing_one_arm",
            "kb_swing_two_hand", "kb_single_arm_row", "kb_snatch", "kb_high_pull"
        )

        fun pickCandidate(candidates: List<Exercise>): Exercise? {
            if (candidates.isEmpty()) return null
            // Strongly prefer exercises NOT used in recent workouts, then shuffle deterministically with seed
            val fresh = candidates.filter { it.id !in recentExerciseIds }
            val poolToPick = if (fresh.isNotEmpty()) fresh else candidates
            val ordered = if (format == WorkoutFormat.COMPLEX) {
                val flow = poolToPick.filter { it.id in complexPreferred }
                if (flow.isNotEmpty()) flow else poolToPick
            } else {
                poolToPick
            }
            return ordered.shuffled(rng).firstOrNull()
        }

        for (pattern in desiredPatterns) {
            if (chosen.size >= targetCount) break
            val candidates = zoneMatchedPool.filter { ex ->
                ex.pattern == pattern && ex.id !in chosen.map { it.id }
            }
            pickCandidate(candidates)?.let { chosen.add(it) }
        }

        if (chosen.size < targetCount) {
            val remaining = zoneMatchedPool.filter { ex -> ex.id !in chosen.map { it.id } }.shuffled(rng)
            val freshRem = remaining.filter { it.id !in recentExerciseIds } + remaining.filter { it.id in recentExerciseIds }
            for (ex in freshRem) {
                if (chosen.size >= targetCount) break
                if (ex.id !in chosen.map { it.id }) chosen.add(ex)
            }
        }

        return chosen
    }

    private fun buildScientificRationale(
        format: WorkoutFormat,
        weightKg: Double,
        secondaryWeightKg: Double?,
        level: FitnessLevel,
        maxDifficulty: MovementDifficulty,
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
        val blockNote = if (secondaryWeightKg != null) {
            " Optimisée en 2 blocs (${AdjustableKettlebellEngine.formatKg(weightKg)} puis ${AdjustableKettlebellEngine.formatKg(secondaryWeightKg)}) avec 1 seul changement de disques."
        } else {
            " Calibrée pour ${AdjustableKettlebellEngine.formatKg(weightKg)} (${level.label} · ${maxDifficulty.cumulativeLabel})."
        }
        return "Séance équilibrée autour de : $patterns.$blockNote $formatNote"
    }

    private fun collectCitations(steps: List<WorkoutExerciseStep>): List<String> {
        return steps.filterNot { it.isPlateChangeStep }
            .mapNotNull { ExerciseCatalog.byId[it.exerciseId]?.scientificRef?.citation }
            .distinct()
            .take(4)
    }

    fun defaultWarmupSteps(durationMinutes: Int): List<WorkoutExerciseStep> {
        val count = if (durationMinutes <= 15) 2 else 3
        return ExerciseCatalog.warmupExercises.take(count).map { ex ->
            WeightAdaptationEngine.adaptStep(
                exercise = ex,
                weightKg = 0.0,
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
                weightKg = 0.0,
                level = FitnessLevel.BEGINNER,
                format = WorkoutFormat.CIRCUIT_HIIT,
                baseSets = 1,
                allowVariantSwap = false
            )
        }
    }
}
