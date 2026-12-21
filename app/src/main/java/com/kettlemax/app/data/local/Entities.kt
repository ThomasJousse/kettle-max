package com.kettlemax.app.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey
import kotlinx.serialization.Serializable

@Serializable
@Entity(tableName = "workout_sessions")
data class WorkoutSessionEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val timestampMillis: Long,
    val title: String,
    val programId: String? = null,
    val programWeek: Int? = null,
    val programDay: Int? = null,
    val formatName: String,
    val levelName: String,
    val zonesCsv: String,
    val weightKg: Int,
    val exactWeightKg: Double = 0.0,
    val durationSeconds: Int,
    val totalReps: Int,
    val totalTonnageKg: Int,
    val rpeFeedback: String,
    val adviceHeadline: String
) {
    val displayWeightKg: Double get() = if (exactWeightKg > 0.0) exactWeightKg else weightKg.toDouble()
}

@Serializable
@Entity(tableName = "personal_records")
data class PersonalRecordEntity(
    @PrimaryKey val exerciseId: String,
    val maxWeightKg: Int,
    val exactMaxWeightKg: Double = 0.0,
    val maxRepsAtMaxWeight: Int,
    val maxSessionVolumeKg: Int,
    val achievedAtMillis: Long
) {
    val displayMaxWeightKg: Double get() = if (exactMaxWeightKg > 0.0) exactMaxWeightKg else maxWeightKg.toDouble()
}

@Serializable
@Entity(tableName = "saved_workouts")
data class SavedWorkoutEntity(
    @PrimaryKey val id: String,
    val title: String,
    val createdAtMillis: Long,
    val planJson: String
)

@Serializable
@Entity(tableName = "program_completions")
data class ProgramCompletionEntity(
    @PrimaryKey val completionKey: String,
    val programId: String,
    val week: Int,
    val dayNumber: Int,
    val completedAtMillis: Long,
    val weightKg: Int,
    val exactWeightKg: Double = 0.0
)

@Serializable
@Entity(tableName = "benchmark_results")
data class BenchmarkResultEntity(
    @PrimaryKey val benchmarkId: String,
    val validatedWeightKg: Int,
    val exactWeightKg: Double = 0.0,
    val bestTimeSeconds: Int? = null,
    val achievedAtMillis: Long
) {
    val displayWeightKg: Double get() = if (exactWeightKg > 0.0) exactWeightKg else validatedWeightKg.toDouble()
}
