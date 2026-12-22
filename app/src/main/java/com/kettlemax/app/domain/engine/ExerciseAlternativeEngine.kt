package com.kettlemax.app.domain.engine

import com.kettlemax.app.data.catalog.ExerciseCatalog
import com.kettlemax.app.domain.model.Exercise
import com.kettlemax.app.domain.model.FitnessLevel
import com.kettlemax.app.domain.model.MovementDifficulty
import com.kettlemax.app.domain.model.WorkoutPlan

object ExerciseAlternativeEngine {

    /**
     * Returns biomechanically equivalent alternative exercises for [exerciseId],
     * filtered to respect [level] and preferring exercises not already in the workout.
     */
    fun getAlternatives(
        exerciseId: String,
        level: FitnessLevel,
        currentWorkoutExerciseIds: Set<String> = emptySet(),
        maxDifficulty: MovementDifficulty = MovementDifficulty.EXPERT
    ): List<Exercise> {
        val current = ExerciseCatalog.byId[exerciseId] ?: return emptyList()

        val explicitAlts = current.alternativeIds.mapNotNull { ExerciseCatalog.byId[it] }
        val samePatternAlts = ExerciseCatalog.mainExercises.filter {
            it.id != current.id && it.pattern == current.pattern && it.id !in current.alternativeIds
        }

        val combined = (explicitAlts + samePatternAlts)
            .distinctBy { it.id }
            .filter { it.difficulty.tier <= maxDifficulty.tier || it.minLevel.ordinal <= level.ordinal }
            .sortedWith(
                compareBy<Exercise> { it.difficulty.tier > maxDifficulty.tier }
                    .thenBy { it.difficulty.tier }
            )

        val notInWorkout = combined.filter { it.id !in currentWorkoutExerciseIds }
        return if (notInWorkout.isNotEmpty()) notInWorkout else combined
    }

    /**
     * Replaces step at [mainStepIndex] with [newExerciseId] and re-applies weight/format adaptation.
     */
    fun swapExerciseInPlan(
        plan: WorkoutPlan,
        mainStepIndex: Int,
        newExerciseId: String
    ): WorkoutPlan {
        if (mainStepIndex !in plan.mainSteps.indices) return plan
        val currentStep = plan.mainSteps[mainStepIndex]
        if (currentStep.isPlateChangeStep) return plan
        val newExercise = ExerciseCatalog.byId[newExerciseId] ?: return plan

        val adapted = WeightAdaptationEngine.adaptStep(
            exercise = newExercise,
            weightKg = currentStep.weightKg,
            level = plan.level,
            format = plan.format,
            baseSets = currentStep.sets,
            allowVariantSwap = false
        )

        val updatedSteps = plan.mainSteps.toMutableList().apply {
            set(mainStepIndex, adapted)
        }
        val citations = updatedSteps
            .mapNotNull { ExerciseCatalog.byId[it.exerciseId]?.scientificRef?.citation }
            .distinct()
            .take(4)

        return plan.copy(
            mainSteps = updatedSteps,
            scientificCitations = citations
        )
    }
}
