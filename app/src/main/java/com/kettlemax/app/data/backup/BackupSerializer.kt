package com.kettlemax.app.data.backup

import com.kettlemax.app.data.local.BenchmarkResultEntity
import com.kettlemax.app.data.local.PersonalRecordEntity
import com.kettlemax.app.data.local.ProgramCompletionEntity
import com.kettlemax.app.data.local.SavedWorkoutEntity
import com.kettlemax.app.data.local.WorkoutSessionEntity
import com.kettlemax.app.domain.model.UserProfile
import kotlinx.serialization.Serializable
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json

@Serializable
data class KettleMaxBackup(
    val schemaVersion: Int = 2,
    val exportedAtMillis: Long,
    val profile: UserProfile,
    val sessions: List<WorkoutSessionEntity>,
    val personalRecords: List<PersonalRecordEntity>,
    val savedWorkouts: List<SavedWorkoutEntity>,
    val programCompletions: List<ProgramCompletionEntity>,
    val benchmarks: List<BenchmarkResultEntity> = emptyList()
)

object BackupSerializer {
    private val json = Json {
        prettyPrint = true
        ignoreUnknownKeys = true
        encodeDefaults = true
    }

    fun encode(backup: KettleMaxBackup): String = json.encodeToString(backup)

    fun decode(rawJson: String): KettleMaxBackup = json.decodeFromString(rawJson)
}
