package com.kettlemax.app.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.kettlemax.app.BuildConfig
import com.kettlemax.app.KettleMaxApplication
import com.kettlemax.app.data.ExercisePerformanceLog
import com.kettlemax.app.data.catalog.ExerciseCatalog
import com.kettlemax.app.data.catalog.ProgramCatalog
import com.kettlemax.app.data.local.BenchmarkResultEntity
import com.kettlemax.app.data.local.PersonalRecordEntity
import com.kettlemax.app.data.local.ProgramCompletionEntity
import com.kettlemax.app.data.local.WorkoutSessionEntity
import com.kettlemax.app.data.update.AppUpdateManager
import com.kettlemax.app.data.update.InstallLaunchResult
import com.kettlemax.app.data.update.ReleaseInfo
import com.kettlemax.app.data.update.UpdateUiState
import com.kettlemax.app.data.update.VersionComparator
import com.kettlemax.app.domain.engine.AdjustableKettlebellEngine
import com.kettlemax.app.domain.engine.ExerciseAlternativeEngine
import com.kettlemax.app.domain.engine.MuscleFreshnessEngine
import com.kettlemax.app.domain.engine.ReadinessAdaptationEngine
import com.kettlemax.app.domain.engine.WeightAdaptationEngine
import com.kettlemax.app.domain.engine.WorkoutGeneratorEngine
import com.kettlemax.app.domain.model.BodyZone
import com.kettlemax.app.domain.model.DailyReadiness
import com.kettlemax.app.domain.model.FitnessLevel
import com.kettlemax.app.domain.model.MovementDifficulty
import com.kettlemax.app.domain.model.PlateInventory
import com.kettlemax.app.domain.model.ProgramSessionTemplate
import com.kettlemax.app.domain.model.ProgressionAdvice
import com.kettlemax.app.domain.model.RpeFeedback
import com.kettlemax.app.domain.model.TrainingProgram
import com.kettlemax.app.domain.model.UserProfile
import com.kettlemax.app.domain.model.WorkoutDuration
import com.kettlemax.app.domain.model.WorkoutFormat
import com.kettlemax.app.domain.model.WorkoutPlan
import com.kettlemax.app.notifications.ReminderScheduler
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class PendingWorkoutSummary(
    val plan: WorkoutPlan,
    val durationSeconds: Int,
    val totalReps: Int,
    val totalTonnageKg: Int,
    val exerciseLogs: List<ExercisePerformanceLog>,
    val savedFeedback: RpeFeedback? = null,
    val advice: ProgressionAdvice? = null,
    val brokenPrExerciseIds: List<String> = emptyList()
)

class KettleMaxViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = (application as KettleMaxApplication).repository

    val userProfile: StateFlow<UserProfile?> = repository.userProfileFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    val sessions: StateFlow<List<WorkoutSessionEntity>> = repository.sessionsFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val personalRecords: StateFlow<List<PersonalRecordEntity>> = repository.personalRecordsFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val savedWorkouts: StateFlow<List<WorkoutPlan>> = repository.savedWorkoutsFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val programCompletions: StateFlow<List<ProgramCompletionEntity>> = repository.programCompletionsFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val benchmarkResults: StateFlow<List<BenchmarkResultEntity>> = repository.benchmarkResultsFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private var previewBasePlan: WorkoutPlan? = null
    private val _previewPlan = MutableStateFlow<WorkoutPlan?>(null)
    val previewPlan: StateFlow<WorkoutPlan?> = _previewPlan.asStateFlow()

    private val _selectedReadiness = MutableStateFlow(DailyReadiness.FRESH)
    val selectedReadiness: StateFlow<DailyReadiness> = _selectedReadiness.asStateFlow()

    private val _readinessNote = MutableStateFlow<String?>(null)
    val readinessNote: StateFlow<String?> = _readinessNote.asStateFlow()

    private val _pendingSummary = MutableStateFlow<PendingWorkoutSummary?>(null)
    val pendingSummary: StateFlow<PendingWorkoutSummary?> = _pendingSummary.asStateFlow()

    private val _statusMessage = MutableStateFlow<String?>(null)
    val statusMessage: StateFlow<String?> = _statusMessage.asStateFlow()

    private val _updateState = MutableStateFlow<UpdateUiState>(UpdateUiState.Idle)
    val updateState: StateFlow<UpdateUiState> = _updateState.asStateFlow()

    init {
        checkForUpdates(silent = true)
    }

    fun checkForUpdates(silent: Boolean = false) {
        if (_updateState.value is UpdateUiState.Downloading) return
        viewModelScope.launch {
            if (!silent) {
                _updateState.value = UpdateUiState.Checking
            }
            runCatching {
                AppUpdateManager.fetchLatestRelease(BuildConfig.GITHUB_REPO)
            }.onSuccess { latest ->
                if (latest != null && VersionComparator.isNewer(latest.versionName, BuildConfig.VERSION_NAME)) {
                    _updateState.value = UpdateUiState.Available(latest)
                } else if (!silent) {
                    _updateState.value = UpdateUiState.UpToDate
                }
            }.onFailure { err ->
                if (!silent) {
                    _updateState.value = UpdateUiState.Error(
                        err.message ?: "Impossible de contacter GitHub (vérifie ta connexion)"
                    )
                }
            }
        }
    }

    fun downloadAndInstallUpdate(release: ReleaseInfo) {
        if (_updateState.value is UpdateUiState.Downloading) return
        viewModelScope.launch {
            _updateState.value = UpdateUiState.Downloading(release, 0)
            runCatching {
                AppUpdateManager.downloadApk(
                    context = getApplication(),
                    release = release,
                    onProgress = { pct ->
                        _updateState.value = UpdateUiState.Downloading(release, pct)
                    }
                )
            }.onSuccess { apkFile ->
                _updateState.value = UpdateUiState.ReadyToInstall(release, apkFile)
                installReadyUpdate()
            }.onFailure { err ->
                _updateState.value = UpdateUiState.Error(
                    err.message ?: "Erreur lors du téléchargement de l'APK"
                )
            }
        }
    }

    fun installReadyUpdate() {
        val state = _updateState.value as? UpdateUiState.ReadyToInstall ?: return
        val result = AppUpdateManager.launchInstall(getApplication(), state.apkFile)
        if (result == InstallLaunchResult.PERMISSION_REQUIRED) {
            _statusMessage.value = "Autorise l'installation d'apps par Kettle Max, puis appuie sur Installer"
        }
    }

    fun clearStatusMessage() {
        _statusMessage.value = null
    }

    fun postStatusMessage(message: String) {
        _statusMessage.value = message
    }

    fun completeOnboarding(
        weightKg: Double,
        level: FitnessLevel,
        preferredDurationMin: Int,
        reminderDays: List<Int>,
        adjustableMode: Boolean = true,
        plateInventory: PlateInventory = PlateInventory.BASE_ONLY
    ) {
        val recommendedProgramId = when (level) {
            FitnessLevel.BEGINNER -> "prog_beginner_foundations"
            FitnessLevel.INTERMEDIATE -> "prog_strength_power"
            FitnessLevel.ADVANCED -> "prog_advanced_complexes"
        }
        viewModelScope.launch {
            repository.updateUserProfile { current ->
                current.copy(
                    onboardingCompleted = true,
                    defaultWeightKg = weightKg,
                    adjustableKbMode = adjustableMode,
                    plateInventory = plateInventory,
                    level = level,
                    preferredDurationMin = preferredDurationMin,
                    activeProgramId = recommendedProgramId,
                    reminderDays = reminderDays.ifEmpty { listOf(1, 3, 5) }
                )
            }
        }
    }

    fun updateDefaultWeight(weightKg: Double) {
        viewModelScope.launch {
            repository.updateUserProfile { it.copy(defaultWeightKg = weightKg) }
        }
    }

    fun updateAdjustableSettings(
        adjustableMode: Boolean,
        plateInventory: PlateInventory,
        twoBlockMode: Boolean
    ) {
        viewModelScope.launch {
            repository.updateUserProfile { current ->
                val snappedWeight = if (adjustableMode) {
                    AdjustableKettlebellEngine.snapToAchievable(current.defaultWeightKg, plateInventory)
                } else {
                    current.defaultWeightKg
                }
                current.copy(
                    adjustableKbMode = adjustableMode,
                    plateInventory = plateInventory,
                    twoBlockModeEnabled = twoBlockMode,
                    defaultWeightKg = snappedWeight
                )
            }
        }
    }

    fun updateLevel(level: FitnessLevel) {
        viewModelScope.launch {
            repository.updateUserProfile { it.copy(level = level) }
        }
    }

    fun setActiveProgram(programId: String) {
        viewModelScope.launch {
            repository.updateUserProfile { it.copy(activeProgramId = programId) }
            _statusMessage.value = "Programme actif mis à jour"
        }
    }

    private fun setPreviewBasePlan(plan: WorkoutPlan) {
        previewBasePlan = plan
        _selectedReadiness.value = DailyReadiness.FRESH
        _readinessNote.value = null
        _previewPlan.value = plan
    }

    fun setPreviewReadiness(readiness: DailyReadiness) {
        val base = previewBasePlan ?: _previewPlan.value ?: return
        _selectedReadiness.value = readiness
        val result = ReadinessAdaptationEngine.applyReadiness(base, readiness)
        _previewPlan.value = result.plan
        _readinessNote.value = result.summaryNote
    }

    fun openProgramSession(
        program: TrainingProgram,
        session: ProgramSessionTemplate,
        weightKg: Double
    ) {
        val prof = userProfile.value ?: UserProfile()
        setPreviewBasePlan(
            WorkoutGeneratorEngine.buildFromProgramSession(
                program = program,
                session = session,
                weightKg = weightKg,
                level = prof.level,
                adjustableMode = prof.adjustableKbMode,
                plateInventory = prof.plateInventory,
                twoBlockMode = prof.twoBlockModeEnabled
            )
        )
    }

    private var lastGeneratedExerciseIds: Set<String> = emptySet()
    private var generationCounter: Int = 1

    fun openGeneratedWorkout(
        weightKg: Double,
        level: FitnessLevel,
        zones: Set<BodyZone>,
        duration: WorkoutDuration,
        format: WorkoutFormat,
        includeWarmup: Boolean,
        includeCooldown: Boolean,
        seed: Int,
        twoBlockOverride: Boolean? = null,
        maxDifficulty: MovementDifficulty = MovementDifficulty.recommendedForLevel(level)
    ) {
        val prof = userProfile.value ?: UserProfile()
        val effectiveSeed = (seed * 31) + generationCounter++ + (System.currentTimeMillis() and 0xFFFF).toInt()
        val generated = WorkoutGeneratorEngine.generateCustomWorkout(
            weightKg = weightKg,
            level = level,
            zones = zones,
            duration = duration,
            format = format,
            includeWarmup = includeWarmup,
            includeCooldown = includeCooldown,
            seed = effectiveSeed,
            adjustableMode = prof.adjustableKbMode,
            plateInventory = prof.plateInventory,
            twoBlockMode = twoBlockOverride ?: prof.twoBlockModeEnabled,
            recentExerciseIds = lastGeneratedExerciseIds,
            maxDifficulty = maxDifficulty
        )
        lastGeneratedExerciseIds = generated.mainSteps.filterNot { it.isPlateChangeStep }.map { it.exerciseId }.toSet()
        setPreviewBasePlan(generated)
    }

    fun openWorkoutForDifficulty(maxDifficulty: MovementDifficulty) {
        val prof = userProfile.value ?: UserProfile()
        openGeneratedWorkout(
            weightKg = prof.defaultWeightKg,
            level = prof.level,
            zones = setOf(BodyZone.FULL_BODY),
            duration = WorkoutDuration.fromMinutes(prof.preferredDurationMin),
            format = WorkoutFormat.SETS_REPS,
            includeWarmup = true,
            includeCooldown = true,
            seed = generationCounter++,
            twoBlockOverride = prof.twoBlockModeEnabled,
            maxDifficulty = maxDifficulty
        )
    }

    fun rerollPreviewWorkout() {
        val current = previewBasePlan ?: _previewPlan.value ?: return
        val prof = userProfile.value ?: UserProfile()
        val effectiveSeed = generationCounter++ * 97 + (System.currentTimeMillis() and 0xFFFF).toInt()
        val regenerated = WorkoutGeneratorEngine.generateCustomWorkout(
            weightKg = current.weightKg,
            level = current.level,
            zones = current.zones.toSet(),
            duration = WorkoutDuration.fromMinutes(current.durationMinutes),
            format = current.format,
            includeWarmup = current.includeWarmup,
            includeCooldown = current.includeCooldown,
            seed = effectiveSeed,
            adjustableMode = prof.adjustableKbMode,
            plateInventory = prof.plateInventory,
            twoBlockMode = prof.twoBlockModeEnabled,
            recentExerciseIds = current.mainSteps.filterNot { it.isPlateChangeStep }.map { it.exerciseId }.toSet(),
            maxDifficulty = current.maxMovementDifficulty
        )
        lastGeneratedExerciseIds = regenerated.mainSteps.filterNot { it.isPlateChangeStep }.map { it.exerciseId }.toSet()
        setPreviewBasePlan(regenerated)
    }

    fun openFreshZonesWorkout() {
        val prof = userProfile.value ?: UserProfile()
        val freshness = MuscleFreshnessEngine.computeZoneFreshness(sessions.value)
        val freshZones = MuscleFreshnessEngine.recommendedFreshZones(freshness)
        setPreviewBasePlan(
            WorkoutGeneratorEngine.generateCustomWorkout(
                weightKg = prof.defaultWeightKg,
                level = prof.level,
                zones = freshZones,
                duration = WorkoutDuration.fromMinutes(prof.preferredDurationMin),
                format = WorkoutFormat.SETS_REPS,
                includeWarmup = true,
                includeCooldown = true,
                seed = (System.currentTimeMillis() / 1000L).toInt(),
                adjustableMode = prof.adjustableKbMode,
                plateInventory = prof.plateInventory,
                twoBlockMode = prof.twoBlockModeEnabled
            )
        )
    }

    fun openSavedWorkout(plan: WorkoutPlan) {
        setPreviewBasePlan(plan)
    }

    fun openExpressPlan(plan: WorkoutPlan) {
        setPreviewBasePlan(plan)
    }

    fun logQuickGtgSet(exerciseId: String, weightKg: Double, reps: Int) {
        val ex = ExerciseCatalog.findById(exerciseId)
        val prof = userProfile.value ?: UserProfile()
        val tonnage = (reps * weightKg).toInt()
        val plan = WorkoutPlan(
            id = "gtg_quick_${System.currentTimeMillis()}",
            title = "Express GTG · ${ex.name}",
            subtitle = "Micro-série fraîche · ${AdjustableKettlebellEngine.formatKg(weightKg)}",
            level = prof.level,
            weightKg = weightKg,
            zones = ex.zones,
            durationMinutes = 2,
            format = WorkoutFormat.SETS_REPS,
            includeWarmup = false,
            includeCooldown = false,
            scientificRationale = "Grease the Groove (RPE 6)",
            scientificCitations = listOf(ex.scientificRef.citation),
            warmupSteps = emptyList(),
            mainSteps = emptyList(),
            cooldownSteps = emptyList()
        )
        viewModelScope.launch {
            repository.logCompletedSession(
                plan = plan,
                durationSeconds = 90,
                totalReps = reps,
                totalTonnageKg = tonnage,
                feedback = RpeFeedback.EASY,
                exerciseLogs = listOf(
                    ExercisePerformanceLog(
                        exerciseId = ex.id,
                        weightKg = weightKg,
                        bestSetReps = reps,
                        totalVolumeKg = tonnage
                    )
                )
            )
            _statusMessage.value = "Série fraîche enregistrée (+$tonnage kg au tonnage) !"
        }
    }

    fun updatePreviewWeight(newWeightKg: Double) {
        val base = previewBasePlan ?: _previewPlan.value ?: return
        val prof = userProfile.value ?: UserProfile()
        val adaptedSteps = base.mainSteps.filterNot { it.isPlateChangeStep }.map { step ->
            val ex = ExerciseCatalog.findById(step.exerciseId)
            WeightAdaptationEngine.adaptStep(
                exercise = ex,
                weightKg = newWeightKg,
                level = base.level,
                format = base.format,
                baseSets = step.sets,
                allowVariantSwap = true,
                adjustableBase12Floor = prof.adjustableKbMode,
                maxDifficulty = base.maxMovementDifficulty
            )
        }
        val updatedBase = base.copy(
            weightKg = newWeightKg,
            secondaryWeightKg = null,
            mainSteps = adaptedSteps
        )
        previewBasePlan = updatedBase
        val readinessResult = ReadinessAdaptationEngine.applyReadiness(updatedBase, _selectedReadiness.value)
        _previewPlan.value = readinessResult.plan
        _readinessNote.value = readinessResult.summaryNote
    }

    fun togglePreviewWarmup() {
        val current = _previewPlan.value ?: return
        previewBasePlan = previewBasePlan?.copy(includeWarmup = !current.includeWarmup)
        _previewPlan.value = current.copy(includeWarmup = !current.includeWarmup)
    }

    fun togglePreviewCooldown() {
        val current = _previewPlan.value ?: return
        previewBasePlan = previewBasePlan?.copy(includeCooldown = !current.includeCooldown)
        _previewPlan.value = current.copy(includeCooldown = !current.includeCooldown)
    }

    fun swapExerciseInPreview(mainStepIndex: Int, newExerciseId: String) {
        val current = _previewPlan.value ?: return
        val swapped = ExerciseAlternativeEngine.swapExerciseInPlan(
            plan = current,
            mainStepIndex = mainStepIndex,
            newExerciseId = newExerciseId
        )
        _previewPlan.value = swapped
        if (_selectedReadiness.value == DailyReadiness.FRESH) {
            previewBasePlan = swapped
        }
    }

    fun toggleFavoritePreview() {
        val current = _previewPlan.value ?: return
        viewModelScope.launch {
            if (current.isFavorite) {
                repository.removeFavoriteWorkout(current.id)
                _previewPlan.value = current.copy(isFavorite = false)
                _statusMessage.value = "Retiré des favoris"
            } else {
                repository.saveFavoriteWorkout(current)
                _previewPlan.value = current.copy(isFavorite = true)
                _statusMessage.value = "Séance sauvegardée en favori"
            }
        }
    }

    fun removeFavorite(id: String) {
        viewModelScope.launch {
            repository.removeFavoriteWorkout(id)
        }
    }

    fun prepareSummary(
        plan: WorkoutPlan,
        durationSeconds: Int,
        totalReps: Int,
        totalTonnageKg: Int,
        exerciseLogs: List<ExercisePerformanceLog>
    ) {
        _pendingSummary.value = PendingWorkoutSummary(
            plan = plan,
            durationSeconds = durationSeconds,
            totalReps = totalReps,
            totalTonnageKg = totalTonnageKg,
            exerciseLogs = exerciseLogs
        )
    }

    fun submitSessionFeedback(feedback: RpeFeedback) {
        val current = _pendingSummary.value ?: return
        if (current.savedFeedback != null) return
        viewModelScope.launch {
            val result = repository.logCompletedSession(
                plan = current.plan,
                durationSeconds = current.durationSeconds,
                totalReps = current.totalReps,
                totalTonnageKg = current.totalTonnageKg,
                feedback = feedback,
                exerciseLogs = current.exerciseLogs
            )
            _pendingSummary.value = current.copy(
                savedFeedback = feedback,
                advice = result.advice,
                brokenPrExerciseIds = result.brokenPrExerciseIds
            )
        }
    }

    fun updateDarkTheme(dark: Boolean) {
        viewModelScope.launch {
            repository.updateUserProfile { it.copy(darkTheme = dark) }
        }
    }

    fun updateAudioSettings(voiceEnabled: Boolean, beepsEnabled: Boolean) {
        viewModelScope.launch {
            repository.updateUserProfile {
                it.copy(voiceCoachEnabled = voiceEnabled, beepsEnabled = beepsEnabled)
            }
        }
    }

    fun updateVoiceProfile(preferredVoiceName: String?, speechRate: Float) {
        viewModelScope.launch {
            repository.updateUserProfile {
                it.copy(
                    preferredVoiceName = preferredVoiceName,
                    speechRate = speechRate.coerceIn(0.8f, 1.2f)
                )
            }
        }
    }

    fun updateShokzSettings(shokzAudioMode: Boolean, shokzVolumeControl: Boolean) {
        viewModelScope.launch {
            repository.updateUserProfile {
                it.copy(
                    shokzAudioMode = shokzAudioMode,
                    shokzVolumeButtonControl = shokzVolumeControl
                )
            }
        }
    }

    fun saveBenchmarkResult(benchmarkId: String, weightKg: Double, timeSeconds: Int? = null) {
        viewModelScope.launch {
            repository.saveBenchmarkResult(benchmarkId, weightKg, timeSeconds)
            _statusMessage.value = "Standard validé à ${AdjustableKettlebellEngine.formatKg(weightKg)} !"
        }
    }

    fun updateReminders(enabled: Boolean, hour: Int, minute: Int, days: List<Int>) {
        viewModelScope.launch {
            repository.updateUserProfile {
                it.copy(
                    remindersEnabled = enabled,
                    reminderHour = hour.coerceIn(0, 23),
                    reminderMinute = minute.coerceIn(0, 59),
                    reminderDays = days.ifEmpty { listOf(1, 3, 5) }
                )
            }
            ReminderScheduler.scheduleNext(
                context = getApplication(),
                enabled = enabled,
                hour = hour,
                minute = minute
            )
        }
    }

    suspend fun exportBackupJson(): String = repository.exportBackupJson()

    fun importBackupJson(rawJson: String) {
        viewModelScope.launch {
            runCatching { repository.importBackupJson(rawJson) }
                .onSuccess { backup ->
                    _statusMessage.value = "Sauvegarde restaurée (${backup.sessions.size} séances, ${backup.personalRecords.size} PRs)"
                }
                .onFailure {
                    _statusMessage.value = "Erreur d'import JSON : fichier invalide"
                }
        }
    }

    fun nextSessionForProgram(
        program: TrainingProgram,
        completions: List<ProgramCompletionEntity>
    ): ProgramSessionTemplate {
        val completedKeys = completions.map { it.completionKey }.toSet()
        return program.sessions.firstOrNull { s ->
            "${program.id}_w${s.week}_d${s.dayNumber}" !in completedKeys
        } ?: program.sessions.first()
    }
}
