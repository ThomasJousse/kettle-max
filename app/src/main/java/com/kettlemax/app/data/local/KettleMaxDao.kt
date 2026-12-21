package com.kettlemax.app.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface KettleMaxDao {

    // Sessions
    @Query("SELECT * FROM workout_sessions ORDER BY timestampMillis DESC")
    fun observeSessions(): Flow<List<WorkoutSessionEntity>>

    @Query("SELECT * FROM workout_sessions ORDER BY timestampMillis DESC")
    suspend fun getAllSessions(): List<WorkoutSessionEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSession(session: WorkoutSessionEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSessions(sessions: List<WorkoutSessionEntity>)

    @Query("DELETE FROM workout_sessions")
    suspend fun clearSessions()

    // Personal Records
    @Query("SELECT * FROM personal_records ORDER BY maxWeightKg DESC, maxSessionVolumeKg DESC")
    fun observePersonalRecords(): Flow<List<PersonalRecordEntity>>

    @Query("SELECT * FROM personal_records")
    suspend fun getAllPersonalRecords(): List<PersonalRecordEntity>

    @Query("SELECT * FROM personal_records WHERE exerciseId = :exerciseId LIMIT 1")
    suspend fun getPersonalRecord(exerciseId: String): PersonalRecordEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertPersonalRecord(record: PersonalRecordEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertPersonalRecords(records: List<PersonalRecordEntity>)

    @Query("DELETE FROM personal_records")
    suspend fun clearPersonalRecords()

    // Saved Favorite Workouts
    @Query("SELECT * FROM saved_workouts ORDER BY createdAtMillis DESC")
    fun observeSavedWorkouts(): Flow<List<SavedWorkoutEntity>>

    @Query("SELECT * FROM saved_workouts ORDER BY createdAtMillis DESC")
    suspend fun getAllSavedWorkouts(): List<SavedWorkoutEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertSavedWorkout(workout: SavedWorkoutEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertSavedWorkouts(workouts: List<SavedWorkoutEntity>)

    @Query("DELETE FROM saved_workouts WHERE id = :id")
    suspend fun deleteSavedWorkout(id: String)

    @Query("DELETE FROM saved_workouts")
    suspend fun clearSavedWorkouts()

    // Program Completions
    @Query("SELECT * FROM program_completions ORDER BY completedAtMillis DESC")
    fun observeProgramCompletions(): Flow<List<ProgramCompletionEntity>>

    @Query("SELECT * FROM program_completions")
    suspend fun getAllProgramCompletions(): List<ProgramCompletionEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertProgramCompletion(completion: ProgramCompletionEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertProgramCompletions(completions: List<ProgramCompletionEntity>)

    @Query("DELETE FROM program_completions")
    suspend fun clearProgramCompletions()

    // Kettlebell Benchmarks
    @Query("SELECT * FROM benchmark_results ORDER BY validatedWeightKg DESC")
    fun observeBenchmarkResults(): Flow<List<BenchmarkResultEntity>>

    @Query("SELECT * FROM benchmark_results")
    suspend fun getAllBenchmarkResults(): List<BenchmarkResultEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertBenchmarkResult(result: BenchmarkResultEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertBenchmarkResults(results: List<BenchmarkResultEntity>)

    @Query("DELETE FROM benchmark_results")
    suspend fun clearBenchmarkResults()
}
