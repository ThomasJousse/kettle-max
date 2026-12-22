package com.kettlemax.app

import com.kettlemax.app.data.backup.BackupSerializer
import com.kettlemax.app.data.backup.KettleMaxBackup
import com.kettlemax.app.data.catalog.BenchmarkCatalog
import com.kettlemax.app.data.catalog.ExerciseCatalog
import com.kettlemax.app.data.catalog.ProgramCatalog
import com.kettlemax.app.data.catalog.TechniqueDrillCatalog
import com.kettlemax.app.data.local.PersonalRecordEntity
import com.kettlemax.app.data.local.ProgramCompletionEntity
import com.kettlemax.app.data.local.SavedWorkoutEntity
import com.kettlemax.app.data.local.WorkoutSessionEntity
import com.kettlemax.app.data.update.VersionComparator
import com.kettlemax.app.domain.engine.AdjustableKettlebellEngine
import com.kettlemax.app.domain.engine.ExerciseAlternativeEngine
import com.kettlemax.app.domain.engine.MuscleFreshnessEngine
import com.kettlemax.app.domain.engine.ProgressionEngine
import com.kettlemax.app.domain.engine.ReadinessAdaptationEngine
import com.kettlemax.app.domain.engine.RelativeLoad
import com.kettlemax.app.domain.engine.WeightAdaptationEngine
import com.kettlemax.app.domain.engine.WorkoutGeneratorEngine
import com.kettlemax.app.domain.model.BodyZone
import com.kettlemax.app.domain.model.DailyReadiness
import com.kettlemax.app.domain.model.FitnessLevel
import com.kettlemax.app.domain.model.MovementDifficulty
import com.kettlemax.app.domain.model.MuscleRecoveryState
import com.kettlemax.app.domain.model.PlateInventory
import com.kettlemax.app.domain.model.RpeFeedback
import com.kettlemax.app.domain.model.TempoMode
import com.kettlemax.app.domain.model.UserProfile
import com.kettlemax.app.domain.model.WorkoutDuration
import com.kettlemax.app.domain.model.WorkoutFormat
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class KettleMaxEngineTest {

    @Test
    fun catalogIntegrity_allReferencesAndScientificCitationsValid() {
        assertTrue("Expected at least 22 core exercises", ExerciseCatalog.mainExercises.size >= 22)
        ExerciseCatalog.allExercises.forEach { ex ->
            assertTrue("Missing scientific citation for ${ex.id}", ex.scientificRef.citation.isNotBlank())
            assertTrue("Missing scientific finding for ${ex.id}", ex.scientificRef.finding.isNotBlank())
            assertTrue("Missing execution steps for ${ex.id}", ex.executionSteps.isNotEmpty())
            ex.alternativeIds.forEach { altId ->
                assertNotNull("Unknown alternative $altId in ${ex.id}", ExerciseCatalog.byId[altId])
            }
            ex.heavyFallbackId?.let { fb ->
                assertNotNull("Unknown heavyFallbackId $fb in ${ex.id}", ExerciseCatalog.byId[fb])
            }
            ex.lightProgressionId?.let { lp ->
                assertNotNull("Unknown lightProgressionId $lp in ${ex.id}", ExerciseCatalog.byId[lp])
            }
        }

        assertEquals(5, ProgramCatalog.programs.size)
        ProgramCatalog.programs.forEach { prog ->
            assertTrue(prog.sessions.isNotEmpty())
            assertTrue(prog.keyStudies.isNotEmpty())
            prog.sessions.forEach { session ->
                session.exerciseIds.forEach { exId ->
                    assertNotNull("Unknown exercise $exId in program ${prog.id}", ExerciseCatalog.byId[exId])
                }
            }
        }
    }

    @Test
    fun weightAdaptation_heavyWeightIncreasesRestReducesRepsAndSwapsWhenUnsafe() {
        val press = ExerciseCatalog.findById("kb_overhead_press")

        val lightStep = WeightAdaptationEngine.adaptStep(
            exercise = press,
            weightKg = 6.0,
            level = FitnessLevel.INTERMEDIATE,
            format = WorkoutFormat.SETS_REPS,
            baseSets = 3
        )
        val heavyStep = WeightAdaptationEngine.adaptStep(
            exercise = press,
            weightKg = 24.0,
            level = FitnessLevel.BEGINNER,
            format = WorkoutFormat.SETS_REPS,
            baseSets = 3
        )

        assertEquals(RelativeLoad.LIGHT, WeightAdaptationEngine.classifyLoad(6.0, FitnessLevel.INTERMEDIATE, press))
        assertEquals(RelativeLoad.HEAVY, WeightAdaptationEngine.classifyLoad(24.0, FitnessLevel.BEGINNER, press))
        // For intermediate with light 6kg bell, strict press progresses to bottoms-up press
        assertEquals("kb_bottoms_up_press", lightStep.exerciseId)
        // For beginner with heavy 24kg bell, strict press swaps safely to push press
        assertEquals("kb_push_press", heavyStep.exerciseId)
        assertTrue("Heavy rest should be >= 90s per Schoenfeld (2016)", heavyStep.restSeconds >= 90)
        assertTrue("Light rest should be shorter than heavy rest", lightStep.restSeconds < heavyStep.restSeconds)
    }

    @Test
    fun workoutGenerator_respectsDurationZonesFormatAndProducesScienceRationale() {
        val plan = WorkoutGeneratorEngine.generateCustomWorkout(
            weightKg = 16.0,
            level = FitnessLevel.INTERMEDIATE,
            zones = setOf(BodyZone.FULL_BODY),
            duration = WorkoutDuration.MIN_30,
            format = WorkoutFormat.EMOM,
            includeWarmup = true,
            includeCooldown = true,
            seed = 0
        )

        assertEquals(5, plan.mainSteps.size)
        assertEquals(16.0, plan.weightKg, 0.01)
        assertEquals(WorkoutFormat.EMOM, plan.format)
        assertNotNull(plan.emomMinutes)
        assertTrue(plan.warmupSteps.isNotEmpty())
        assertTrue(plan.cooldownSteps.isNotEmpty())
        assertTrue(plan.scientificRationale.isNotBlank())
        assertTrue(plan.scientificCitations.isNotEmpty())
    }

    @Test
    fun exerciseAlternativeSwap_replacesExerciseAndPreservesWeightAndFormat() {
        val plan = WorkoutGeneratorEngine.generateCustomWorkout(
            weightKg = 12.0,
            level = FitnessLevel.BEGINNER,
            zones = setOf(BodyZone.FULL_BODY),
            duration = WorkoutDuration.MIN_20,
            format = WorkoutFormat.SETS_REPS
        )
        val originalId = plan.mainSteps.first().exerciseId
        val alternatives = ExerciseAlternativeEngine.getAlternatives(
            exerciseId = originalId,
            level = plan.level,
            currentWorkoutExerciseIds = plan.mainSteps.map { it.exerciseId }.toSet()
        )
        assertTrue("Expected at least one alternative for $originalId", alternatives.isNotEmpty())

        val swapped = ExerciseAlternativeEngine.swapExerciseInPlan(plan, 0, alternatives.first().id)
        assertNotEquals(originalId, swapped.mainSteps.first().exerciseId)
        assertEquals(alternatives.first().id, swapped.mainSteps.first().exerciseId)
        assertEquals(12.0, swapped.mainSteps.first().weightKg, 0.01)
    }

    @Test
    fun progressionEngine_doubleProgressionFromEasyToNextWeightTier() {
        val firstEasy = ProgressionEngine.evaluateNextStep(12.0, RpeFeedback.EASY, consecutiveEasyAtSameWeight = 0)
        assertEquals(12.0, firstEasy.suggestedNextWeightKg, 0.01)
        assertEquals(2, firstEasy.suggestedRepsDelta)

        val secondEasy = ProgressionEngine.evaluateNextStep(12.0, RpeFeedback.EASY, consecutiveEasyAtSameWeight = 1)
        assertEquals(16.0, secondEasy.suggestedNextWeightKg, 0.01)

        val hard = ProgressionEngine.evaluateNextStep(16.0, RpeFeedback.HARD, consecutiveEasyAtSameWeight = 0)
        assertEquals(16.0, hard.suggestedNextWeightKg, 0.01)
        assertEquals(0, hard.suggestedRepsDelta)
    }

    @Test
    fun backupSerializer_roundTripPreservesAllData() {
        val backup = KettleMaxBackup(
            exportedAtMillis = 1766300000000L,
            profile = UserProfile(
                onboardingCompleted = true,
                defaultWeightKg = 16.0,
                level = FitnessLevel.INTERMEDIATE,
                preferredDurationMin = 30,
                remindersEnabled = true,
                reminderHour = 19,
                reminderMinute = 0,
                reminderDays = listOf(1, 3, 5)
            ),
            sessions = listOf(
                WorkoutSessionEntity(
                    id = 1L,
                    timestampMillis = 1766200000000L,
                    title = "Séance Full Body",
                    formatName = WorkoutFormat.SETS_REPS.name,
                    levelName = FitnessLevel.INTERMEDIATE.name,
                    zonesCsv = BodyZone.FULL_BODY.name,
                    weightKg = 16,
                    durationSeconds = 1200,
                    totalReps = 120,
                    totalTonnageKg = 1920,
                    rpeFeedback = RpeFeedback.PERFECT.name,
                    adviceHeadline = "Zone optimale atteinte"
                )
            ),
            personalRecords = listOf(
                PersonalRecordEntity(
                    exerciseId = "kb_swing_two_hand",
                    maxWeightKg = 16,
                    exactMaxWeightKg = 16.5,
                    maxRepsAtMaxWeight = 20,
                    maxSessionVolumeKg = 1280,
                    achievedAtMillis = 1766200000000L
                )
            ),
            savedWorkouts = listOf(
                SavedWorkoutEntity("fav_1", "Express 15 min", 1766200000000L, "{}")
            ),
            programCompletions = listOf(
                ProgramCompletionEntity("prog_beginner_foundations_w1_d1", "prog_beginner_foundations", 1, 1, 1766200000000L, 12)
            )
        )

        val json = BackupSerializer.encode(backup)
        val restored = BackupSerializer.decode(json)

        assertEquals(backup, restored)
    }

    @Test
    fun versionComparator_handlesSemverAndVPrefixCorrectly() {
        assertTrue(VersionComparator.isNewer("v1.0.1", "1.0.0"))
        assertTrue(VersionComparator.isNewer("v1.10.0", "1.2.0"))
        assertTrue(VersionComparator.isNewer("2.0.0", "1.9.9"))
        assertTrue(!VersionComparator.isNewer("v1.0.0", "1.0.0"))
        assertTrue(!VersionComparator.isNewer("v0.9.5", "1.0.0"))
    }

    @Test
    fun readinessAdaptation_reducesVolumeWhenTiredAndSwapsOverheadWhenShouldersStiff() {
        val base = WorkoutGeneratorEngine.generateCustomWorkout(
            weightKg = 12.0,
            level = FitnessLevel.INTERMEDIATE,
            zones = setOf(BodyZone.FULL_BODY),
            duration = WorkoutDuration.MIN_20,
            format = WorkoutFormat.SETS_REPS
        )
        val tired = ReadinessAdaptationEngine.applyReadiness(base, DailyReadiness.TIRED)
        assertNotNull(tired.summaryNote)
        assertTrue(tired.plan.mainSteps.first().sets < base.mainSteps.first().sets)

        val stiffShoulders = ReadinessAdaptationEngine.applyReadiness(base, DailyReadiness.SHOULDERS_STIFF)
        assertTrue(stiffShoulders.plan.mainSteps.none { it.exerciseId == "kb_overhead_press" })
        assertTrue(stiffShoulders.plan.includeWarmup)
    }

    @Test
    fun muscleFreshness_flagsRecentZonesFatiguedAndRecommendsFreshOnes() {
        val now = 1_800_000_000_000L
        val recentLower = WorkoutSessionEntity(
            id = 1L,
            timestampMillis = now - 6L * 3600_000L, // 6 hours ago
            title = "Bas du corps",
            formatName = WorkoutFormat.SETS_REPS.name,
            levelName = FitnessLevel.BEGINNER.name,
            zonesCsv = BodyZone.LOWER_BODY.name,
            weightKg = 12,
            durationSeconds = 1200,
            totalReps = 80,
            totalTonnageKg = 960,
            rpeFeedback = RpeFeedback.PERFECT.name,
            adviceHeadline = "Top"
        )
        val map = MuscleFreshnessEngine.computeZoneFreshness(listOf(recentLower), nowMillis = now)
        assertEquals(MuscleRecoveryState.FATIGUED, map[BodyZone.LOWER_BODY])
        assertEquals(MuscleRecoveryState.FRESH, map[BodyZone.UPPER_BODY])

        val recommended = MuscleFreshnessEngine.recommendedFreshZones(map)
        assertTrue(BodyZone.UPPER_BODY in recommended)
        assertTrue(BodyZone.LOWER_BODY !in recommended)

        assertEquals(5, BenchmarkCatalog.benchmarks.size)
        BenchmarkCatalog.benchmarks.forEach { b ->
            assertNotNull("Unknown exercise ${b.exerciseId}", ExerciseCatalog.byId[b.exerciseId])
        }
    }

    @Test
    fun decathlonAdjustableEngine_computesExactRecipesTwoBlocksAndMicroLoading() {
        val fullKit = PlateInventory.FULL_KIT_24KG
        val weights = AdjustableKettlebellEngine.achievableWeights(fullKit)
        assertEquals(12.0, weights.first(), 0.01)
        assertEquals(24.0, weights.last(), 0.01)
        assertTrue(15.5 in weights)

        val recipe155 = AdjustableKettlebellEngine.computeRecipe(15.5, fullKit)
        assertTrue(recipe155.achievable)
        assertEquals(15.5, recipe155.actualKg, 0.01)
        assertEquals(1, recipe155.plates2kg)
        assertEquals(1, recipe155.plates1kg)
        assertEquals(1, recipe155.plates05kg)

        val twoBlockPlan = WorkoutGeneratorEngine.generateCustomWorkout(
            weightKg = 18.0,
            level = FitnessLevel.INTERMEDIATE,
            zones = setOf(BodyZone.FULL_BODY),
            duration = WorkoutDuration.MIN_20,
            format = WorkoutFormat.SETS_REPS,
            adjustableMode = true,
            plateInventory = fullKit,
            twoBlockMode = true
        )
        assertNotNull("Expected secondary light weight in 2-block mode", twoBlockPlan.secondaryWeightKg)
        assertTrue("Expected exactly 1 plate change step", twoBlockPlan.mainSteps.count { it.isPlateChangeStep } == 1)

        // Micro-loading progression: +1 kg instead of +4 kg
        val micro = ProgressionEngine.evaluateNextStep(
            currentWeightKg = 12.0,
            feedback = RpeFeedback.EASY,
            consecutiveEasyAtSameWeight = 1,
            adjustableMode = true,
            plateInventory = fullKit,
            preferMicroJump = true
        )
        assertEquals(13.0, micro.suggestedNextWeightKg, 0.01)
    }

    @Test
    fun techniqueDrillsAndTempoModes_areScientificallyPopulatedAndValid() {
        assertEquals(4, TechniqueDrillCatalog.drills.size)
        TechniqueDrillCatalog.drills.forEach { drill ->
            assertNotNull("Unknown drill exercise ${drill.exerciseId}", ExerciseCatalog.byId[drill.exerciseId])
            assertTrue("Drill ${drill.id} must have phases", drill.phases.size >= 4)
            assertTrue(drill.scientificNote.isNotBlank())
        }
        assertEquals(12, TechniqueDrillCatalog.findById("drill_tgu").phases.size)

        assertEquals(3, TempoMode.entries.size)
        TempoMode.entries.forEach { mode ->
            assertTrue(mode.scientificExplanation.isNotBlank())
            assertTrue(mode.eccentricSec >= 2)
        }
    }

    @Test
    fun workoutGenerator_variesExercisesAcrossConsecutiveGenerationsForBeginners() {
        assertTrue("Expected at least 36 main exercises", ExerciseCatalog.mainExercises.size >= 36)
        val first = WorkoutGeneratorEngine.generateCustomWorkout(
            weightKg = 12.0,
            level = FitnessLevel.BEGINNER,
            zones = setOf(BodyZone.FULL_BODY),
            duration = WorkoutDuration.MIN_20,
            format = WorkoutFormat.SETS_REPS,
            seed = 1
        )
        val firstIds = first.mainSteps.map { it.exerciseId }.toSet()

        val second = WorkoutGeneratorEngine.generateCustomWorkout(
            weightKg = 12.0,
            level = FitnessLevel.BEGINNER,
            zones = setOf(BodyZone.FULL_BODY),
            duration = WorkoutDuration.MIN_20,
            format = WorkoutFormat.SETS_REPS,
            seed = 2,
            recentExerciseIds = firstIds
        )
        val secondIds = second.mainSteps.map { it.exerciseId }.toSet()

        val overlap = firstIds.intersect(secondIds)
        assertTrue(
            "Expected minimal overlap between consecutive Beginner Full Body workouts, got overlap=$overlap",
            overlap.size <= 1
        )
    }

    @Test
    fun movementDifficultyClassification_ranksAllExercisesAndStrictlyFiltersGeneratedWorkouts() {
        val sorted = ExerciseCatalog.mainExercisesSortedByDifficulty
        assertEquals(ExerciseCatalog.mainExercises.size, sorted.size)
        for (i in 1 until sorted.size) {
            assertTrue(
                "Expected non-decreasing difficulty tier at index $i",
                sorted[i].difficulty.tier >= sorted[i - 1].difficulty.tier
            )
        }
        // Every tier should contain exercises
        MovementDifficulty.entries.forEach { tier ->
            val count = ExerciseCatalog.mainExercises.count { it.difficulty == tier }
            assertTrue("Expected exercises in tier $tier", count >= 3)
        }

        // Strict ceiling check across all 5 body zones for Niv. 1 (VERY_EASY) and Niv. 2 (ACCESSIBLE)
        for (cap in listOf(MovementDifficulty.VERY_EASY, MovementDifficulty.ACCESSIBLE, MovementDifficulty.TECHNICAL)) {
            for (zone in BodyZone.entries) {
                val plan = WorkoutGeneratorEngine.generateCustomWorkout(
                    weightKg = 12.0,
                    level = FitnessLevel.BEGINNER,
                    zones = setOf(zone),
                    duration = WorkoutDuration.MIN_20,
                    format = WorkoutFormat.SETS_REPS,
                    seed = 7,
                    adjustableMode = true,
                    maxDifficulty = cap
                )
                assertEquals(cap, plan.maxMovementDifficulty)
                assertTrue("Expected non-empty workout for $cap / $zone", plan.mainSteps.isNotEmpty())
                plan.mainSteps.filterNot { it.isPlateChangeStep }.forEach { step ->
                    val ex = ExerciseCatalog.findById(step.exerciseId)
                    assertTrue(
                        "Exercise ${ex.id} (tier ${ex.difficulty.tier}) exceeded selected cap ${cap.tier} for zone $zone",
                        ex.difficulty.tier <= cap.tier
                    )
                }
            }
        }
    }
}
