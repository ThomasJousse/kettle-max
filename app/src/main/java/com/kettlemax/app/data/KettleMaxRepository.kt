package com.kettlemax.app.data

import com.kettlemax.app.data.backup.BackupSerializer
import com.kettlemax.app.data.backup.KettleMaxBackup
import com.kettlemax.app.data.local.BenchmarkResultEntity
import com.kettlemax.app.data.local.KettleMaxDao
import com.kettlemax.app.data.local.PersonalRecordEntity
import com.kettlemax.app.data.local.ProgramCompletionEntity
import com.kettlemax.app.data.local.SavedWorkoutEntity
import com.kettlemax.app.data.local.WorkoutSessionEntity
import com.kettlemax.app.data.preferences.UserPreferencesRepository
import com.kettlemax.app.domain.engine.ProgressionEngine
import com.kettlemax.app.domain.model.BodyZone
import com.kettlemax.app.domain.model.ProgressionAdvice
import com.kettlemax.app.domain.model.RpeFeedback
import com.kettlemax.app.domain.model.UserProfile
import com.kettlemax.app.domain.model.WorkoutPlan
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import kotlin.math.abs
import kotlin.math.roundToInt

data class ExercisePerformanceLog(
    val exerciseId: String,
    val weightKg: Double,
    val bestSetReps: Int,
    val totalVolumeKg: Int
)

data class SessionSaveResult(
    val sessionId: Long,
    val advice: ProgressionAdvice,
    val brokenPrExerciseIds: List<String>
)

class KettleMaxRepository(
    private val dao: KettleMaxDao,
    private val prefs: UserPreferencesRepository
) {
    private val planJson = Json { ignoreUnknownKeys = true; encodeDefaults = true }

    val userProfileFlow: Flow<UserProfile> = prefs.userProfileFlow
    val sessionsFlow: Flow<List<WorkoutSessionEntity>> = dao.observeSessions()
    val personalRecordsFlow: Flow<List<PersonalRecordEntity>> = dao.observePersonalRecords()
    val programCompletionsFlow: Flow<List<ProgramCompletionEntity>> = dao.observeProgramCompletions()
    val benchmarkResultsFlow: Flow<List<BenchmarkResultEntity>> = dao.observeBenchmarkResults()

    val savedWorkoutsFlow: Flow<List<WorkoutPlan>> = dao.observeSavedWorkouts().map { list ->
        list.mapNotNull { entity ->
            runCatching { planJson.decodeFromString<WorkoutPlan>(entity.planJson) }.getOrNull()
        }
    }

    suspend fun saveUserProfile(profile: UserProfile) = prefs.saveProfile(profile)

    suspend fun updateUserProfile(transform: (UserProfile) -> UserProfile) = prefs.updateProfile(transform)

    suspend fun saveFavoriteWorkout(plan: WorkoutPlan) {
        val marked = plan.copy(isFavorite = true)
        dao.upsertSavedWorkout(
            SavedWorkoutEntity(
                id = marked.id,
                title = marked.title,
                createdAtMillis = System.currentTimeMillis(),
                planJson = planJson.encodeToString(marked)
            )
        )
    }

    suspend fun removeFavoriteWorkout(id: String) {
        dao.deleteSavedWorkout(id)
    }

    suspend fun saveBenchmarkResult(benchmarkId: String, weightKg: Double, timeSeconds: Int? = null) {
        dao.upsertBenchmarkResult(
            BenchmarkResultEntity(
                benchmarkId = benchmarkId,
                validatedWeightKg = weightKg.roundToInt(),
                exactWeightKg = weightKg,
                bestTimeSeconds = timeSeconds,
                achievedAtMillis = System.currentTimeMillis()
            )
        )
    }

    suspend fun logCompletedSession(
        plan: WorkoutPlan,
        durationSeconds: Int,
        totalReps: Int,
        totalTonnageKg: Int,
        feedback: RpeFeedback,
        exerciseLogs: List<ExercisePerformanceLog>
    ): SessionSaveResult {
        val now = System.currentTimeMillis()
        val profile = prefs.getProfile()
        val recentSessions = dao.getAllSessions()
        val consecutiveEasy = recentSessions
            .takeWhile { abs(it.displayWeightKg - plan.weightKg) < 0.25 && it.rpeFeedback == RpeFeedback.EASY.name }
            .count()

        val preferMicro = BodyZone.UPPER_BODY in plan.zones || BodyZone.CORE in plan.zones
        val advice = ProgressionEngine.evaluateNextStep(
            currentWeightKg = plan.weightKg,
            feedback = feedback,
            consecutiveEasyAtSameWeight = consecutiveEasy,
            adjustableMode = profile.adjustableKbMode,
            plateInventory = profile.plateInventory,
            preferMicroJump = preferMicro
        )

        val sessionId = dao.insertSession(
            WorkoutSessionEntity(
                timestampMillis = now,
                title = plan.title,
                programId = plan.programId,
                programWeek = plan.programWeek,
                programDay = plan.programDay,
                formatName = plan.format.name,
                levelName = plan.level.name,
                zonesCsv = plan.zones.joinToString(",") { it.name },
                weightKg = plan.weightKg.roundToInt(),
                exactWeightKg = plan.weightKg,
                durationSeconds = durationSeconds,
                totalReps = totalReps,
                totalTonnageKg = totalTonnageKg,
                rpeFeedback = feedback.name,
                adviceHeadline = advice.headline
            )
        )

        if (plan.programId != null && plan.programWeek != null && plan.programDay != null) {
            val key = "${plan.programId}_w${plan.programWeek}_d${plan.programDay}"
            dao.upsertProgramCompletion(
                ProgramCompletionEntity(
                    completionKey = key,
                    programId = plan.programId,
                    week = plan.programWeek,
                    dayNumber = plan.programDay,
                    completedAtMillis = now,
                    weightKg = plan.weightKg.roundToInt(),
                    exactWeightKg = plan.weightKg
                )
            )
        }

        val brokenPrs = mutableListOf<String>()
        for (log in exerciseLogs) {
            if (log.weightKg <= 0.0 || log.totalVolumeKg <= 0) continue
            val existing = dao.getPersonalRecord(log.exerciseId)
            val existingWeight = existing?.displayMaxWeightKg ?: 0.0
            val isNewPr = existing == null ||
                log.weightKg > existingWeight + 0.01 ||
                (abs(log.weightKg - existingWeight) < 0.01 && log.bestSetReps > existing.maxRepsAtMaxWeight) ||
                log.totalVolumeKg > existing.maxSessionVolumeKg

            if (isNewPr) {
                brokenPrs.add(log.exerciseId)
                val bestWeight = maxOf(existingWeight, log.weightKg)
                val updated = PersonalRecordEntity(
                    exerciseId = log.exerciseId,
                    maxWeightKg = bestWeight.roundToInt(),
                    exactMaxWeightKg = bestWeight,
                    maxRepsAtMaxWeight = if (log.weightKg > existingWeight + 0.01) {
                        log.bestSetReps
                    } else {
                        maxOf(existing?.maxRepsAtMaxWeight ?: 0, log.bestSetReps)
                    },
                    maxSessionVolumeKg = maxOf(existing?.maxSessionVolumeKg ?: 0, log.totalVolumeKg),
                    achievedAtMillis = now
                )
                dao.upsertPersonalRecord(updated)
            }
        }

        return SessionSaveResult(
            sessionId = sessionId,
            advice = advice,
            brokenPrExerciseIds = brokenPrs.distinct()
        )
    }

    suspend fun exportBackupJson(): String {
        val backup = KettleMaxBackup(
            exportedAtMillis = System.currentTimeMillis(),
            profile = prefs.getProfile(),
            sessions = dao.getAllSessions(),
            personalRecords = dao.getAllPersonalRecords(),
            savedWorkouts = dao.getAllSavedWorkouts(),
            programCompletions = dao.getAllProgramCompletions(),
            benchmarks = dao.getAllBenchmarkResults()
        )
        return BackupSerializer.encode(backup)
    }

    suspend fun importBackupJson(rawJson: String): KettleMaxBackup {
        val backup = BackupSerializer.decode(rawJson)
        prefs.saveProfile(backup.profile)
        dao.clearSessions()
        dao.clearPersonalRecords()
        dao.clearSavedWorkouts()
        dao.clearProgramCompletions()
        dao.clearBenchmarkResults()
        dao.insertSessions(backup.sessions)
        dao.upsertPersonalRecords(backup.personalRecords)
        dao.upsertSavedWorkouts(backup.savedWorkouts)
        dao.upsertProgramCompletions(backup.programCompletions)
        dao.upsertBenchmarkResults(backup.benchmarks)
        return backup
    }

    companion object {
        fun computeActiveStreakDays(sessions: List<WorkoutSessionEntity>): Int {
            if (sessions.isEmpty()) return 0
            val zone = ZoneId.systemDefault()
            val uniqueDates = sessions
                .map { Instant.ofEpochMilli(it.timestampMillis).atZone(zone).toLocalDate() }
                .distinct()
                .sortedDescending()

            val today = LocalDate.now(zone)
            val latest = uniqueDates.first()
            if (latest.isBefore(today.minusDays(2))) return 0

            var streak = 1
            for (i in 1 until uniqueDates.size) {
                val prev = uniqueDates[i - 1]
                val curr = uniqueDates[i]
                if (!curr.isBefore(prev.minusDays(2))) {
                    streak++
                } else {
                    break
                }
            }
            return streak
        }
    }
}
