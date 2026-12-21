package com.kettlemax.app

import com.kettlemax.app.data.backup.BackupSerializer
import com.kettlemax.app.data.backup.KettleMaxBackup
import com.kettlemax.app.data.catalog.BenchmarkCatalog
import com.kettlemax.app.data.catalog.ExerciseCatalog
import com.kettlemax.app.data.catalog.ProgramCatalog
import com.kettlemax.app.data.local.PersonalRecordEntity
import com.kettlemax.app.data.local.ProgramCompletionEntity
import com.kettlemax.app.data.local.SavedWorkoutEntity
import com.kettlemax.app.data.local.WorkoutSessionEntity
import com.kettlemax.app.data.update.VersionComparator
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
import com.kettlemax.app.domain.model.MuscleRecoveryState
import com.kettlemax.app.domain.model.RpeFeedback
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
            weightKg = 6,
            level = FitnessLevel.INTERMEDIATE,
            format = WorkoutFormat.SETS_REPS,
            baseSets = 3
        )
        val heavyStep = WeightAdaptationEngine.adaptStep(
            exercise = press,
            weightKg = 24,
            level = FitnessLevel.BEGINNER,
            format = WorkoutFormat.SETS_REPS,
            baseSets = 3
        )

        assertEquals(RelativeLoad.LIGHT, WeightAdaptationEngine.classifyLoad(6, FitnessLevel.INTERMEDIATE, press))
        assertEquals(RelativeLoad.HEAVY, WeightAdaptationEngine.classifyLoad(24, FitnessLevel.BEGINNER, press))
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
            weightKg = 16,
            level = FitnessLevel.INTERMEDIATE,
            zones = setOf(BodyZone.FULL_BODY),
            duration = WorkoutDuration.MIN_30,
            format = WorkoutFormat.EMOM,
            includeWarmup = true,
            includeCooldown = true,
            seed = 0
        )

        assertEquals(5, plan.mainSteps.size)
        assertEquals(16, plan.weightKg)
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
            weightKg = 12,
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
        assertEquals(12, swapped.mainSteps.first().weightKg)
    }

    @Test
    fun progressionEngine_doubleProgressionFromEasyToNextWeightTier() {
        val firstEasy = ProgressionEngine.evaluateNextStep(12, RpeFeedback.EASY, consecutiveEasyAtSameWeight = 0)
        assertEquals(12, firstEasy.suggestedNextWeightKg)
        assertEquals(2, firstEasy.suggestedRepsDelta)

        val secondEasy = ProgressionEngine.evaluateNextStep(12, RpeFeedback.EASY, consecutiveEasyAtSameWeight = 1)
        assertEquals(16, secondEasy.suggestedNextWeightKg)

        val hard = ProgressionEngine.evaluateNextStep(16, RpeFeedback.HARD, consecutiveEasyAtSameWeight = 0)
        assertEquals(16, hard.suggestedNextWeightKg)
        assertEquals(0, hard.suggestedRepsDelta)
    }

    @Test
    fun backupSerializer_roundTripPreservesAllData() {
        val backup = KettleMaxBackup(
            exportedAtMillis = 1766300000000L,
            profile = UserProfile(
                onboardingCompleted = true,
                defaultWeightKg = 16,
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
                PersonalRecordEntity("kb_swing_two_hand", 16, 20, 1280, 1766200000000L)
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
            weightKg = 12,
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
}
