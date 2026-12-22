package com.kettlemax.app.ui

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.FitnessCenter
import androidx.compose.material.icons.filled.Home
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.kettlemax.app.ui.benchmarks.BenchmarksScreen
import com.kettlemax.app.ui.exercises.ExerciseDetailScreen
import com.kettlemax.app.ui.exercises.ExercisesLibraryScreen
import com.kettlemax.app.ui.express.ExpressGtgScreen
import com.kettlemax.app.ui.generator.GeneratorScreen
import com.kettlemax.app.ui.home.HomeScreen
import com.kettlemax.app.ui.home.ProgramDetailScreen
import com.kettlemax.app.ui.mirror.PostureMirrorScreen
import com.kettlemax.app.ui.onboarding.OnboardingScreen
import com.kettlemax.app.ui.player.WorkoutPlayerScreen
import com.kettlemax.app.ui.preview.WorkoutPreviewScreen
import com.kettlemax.app.ui.progress.ProgressScreen
import com.kettlemax.app.ui.settings.SettingsScreen
import com.kettlemax.app.ui.summary.WorkoutSummaryScreen
import com.kettlemax.app.ui.theme.KettleMaxTheme
import com.kettlemax.app.ui.workshop.TechniqueWorkshopScreen

private object Routes {
    const val HOME = "home"
    const val GENERATOR = "generator"
    const val EXERCISES = "exercises"
    const val PROGRESS = "progress"
    const val SETTINGS = "settings"
    const val BENCHMARKS = "benchmarks"
    const val EXPRESS_GTG = "express_gtg"
    const val WORKSHOP_HUB = "workshop"
    const val WORKSHOP_DRILL = "workshop/{drillId}"
    const val POSTURE_MIRROR = "mirror/{exerciseId}"
    const val PROGRAM_DETAIL = "program/{programId}"
    const val EXERCISE_DETAIL = "exercise/{exerciseId}"
    const val WORKOUT_PREVIEW = "workout_preview"
    const val WORKOUT_PLAYER = "workout_player"
    const val WORKOUT_SUMMARY = "workout_summary"
}

private data class BottomTab(
    val route: String,
    val label: String,
    val icon: ImageVector
)

private val bottomTabs = listOf(
    BottomTab(Routes.HOME, "Accueil", Icons.Default.Home),
    BottomTab(Routes.GENERATOR, "Générateur", Icons.Default.AutoAwesome),
    BottomTab(Routes.EXERCISES, "Exercices", Icons.Default.FitnessCenter),
    BottomTab(Routes.PROGRESS, "Progrès", Icons.Default.BarChart)
)

@Composable
fun KettleMaxApp(vm: KettleMaxViewModel = viewModel()) {
    val profile by vm.userProfile.collectAsStateWithLifecycle()
    val sessions by vm.sessions.collectAsStateWithLifecycle()
    val personalRecords by vm.personalRecords.collectAsStateWithLifecycle()
    val savedWorkouts by vm.savedWorkouts.collectAsStateWithLifecycle()
    val programCompletions by vm.programCompletions.collectAsStateWithLifecycle()
    val benchmarkResults by vm.benchmarkResults.collectAsStateWithLifecycle()
    val previewPlan by vm.previewPlan.collectAsStateWithLifecycle()
    val selectedReadiness by vm.selectedReadiness.collectAsStateWithLifecycle()
    val readinessNote by vm.readinessNote.collectAsStateWithLifecycle()
    val pendingSummary by vm.pendingSummary.collectAsStateWithLifecycle()
    val statusMessage by vm.statusMessage.collectAsStateWithLifecycle()
    val updateState by vm.updateState.collectAsStateWithLifecycle()

    val isDark = profile?.darkTheme ?: true

    KettleMaxTheme(darkTheme = isDark) {
        val currentProfile = profile
        if (currentProfile == null) {
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator(color = MaterialTheme.colorScheme.primary)
            }
            return@KettleMaxTheme
        }

        if (!currentProfile.onboardingCompleted) {
            OnboardingScreen(
                onComplete = { weight, level, duration, days, adjustableMode, inv ->
                    vm.completeOnboarding(weight, level, duration, days, adjustableMode, inv)
                }
            )
            return@KettleMaxTheme
        }

        val navController = rememberNavController()
        val navBackStackEntry by navController.currentBackStackEntryAsState()
        val currentRoute = navBackStackEntry?.destination?.route
        val showBottomBar = currentRoute in bottomTabs.map { it.route }

        val snackbarHostState = remember { SnackbarHostState() }
        LaunchedEffect(statusMessage) {
            val msg = statusMessage
            if (msg != null) {
                snackbarHostState.showSnackbar(msg)
                vm.clearStatusMessage()
            }
        }

        Scaffold(
            snackbarHost = { SnackbarHost(snackbarHostState) },
            bottomBar = {
                if (showBottomBar) {
                    NavigationBar(containerColor = MaterialTheme.colorScheme.surface) {
                        bottomTabs.forEach { tab ->
                            val selected = currentRoute == tab.route
                            NavigationBarItem(
                                selected = selected,
                                onClick = {
                                    navController.navigate(tab.route) {
                                        popUpTo(navController.graph.findStartDestination().id) {
                                            saveState = true
                                        }
                                        launchSingleTop = true
                                        restoreState = true
                                    }
                                },
                                icon = { Icon(tab.icon, contentDescription = tab.label) },
                                label = { Text(tab.label) },
                                colors = NavigationBarItemDefaults.colors(
                                    selectedIconColor = MaterialTheme.colorScheme.primary,
                                    selectedTextColor = MaterialTheme.colorScheme.primary,
                                    indicatorColor = MaterialTheme.colorScheme.primaryContainer
                                )
                            )
                        }
                    }
                }
            }
        ) { innerPadding ->
            NavHost(
                navController = navController,
                startDestination = Routes.HOME,
                modifier = if (showBottomBar) Modifier.padding(innerPadding) else Modifier
            ) {
                composable(Routes.HOME) {
                    HomeScreen(
                        profile = currentProfile,
                        sessions = sessions,
                        savedWorkouts = savedWorkouts,
                        programCompletions = programCompletions,
                        updateState = updateState,
                        onDownloadUpdate = { vm.downloadAndInstallUpdate(it) },
                        onInstallReadyUpdate = { vm.installReadyUpdate() },
                        onQuickChangeWeight = { vm.updateDefaultWeight(it) },
                        onOpenSettings = { navController.navigate(Routes.SETTINGS) },
                        onOpenProgramDetail = { id -> navController.navigate("program/$id") },
                        onLaunchProgramSession = { prog, sess, w ->
                            vm.openProgramSession(prog, sess, w)
                            navController.navigate(Routes.WORKOUT_PREVIEW)
                        },
                        onOpenSavedWorkout = { fav ->
                            vm.openSavedWorkout(fav)
                            navController.navigate(Routes.WORKOUT_PREVIEW)
                        },
                        onRemoveSavedWorkout = { vm.removeFavorite(it) },
                        onGoToGenerator = {
                            navController.navigate(Routes.GENERATOR) {
                                popUpTo(navController.graph.findStartDestination().id) { saveState = true }
                                launchSingleTop = true
                                restoreState = true
                            }
                        },
                        onOpenBenchmarks = { navController.navigate(Routes.BENCHMARKS) },
                        onOpenWorkshop = { navController.navigate(Routes.WORKSHOP_HUB) },
                        onOpenExpressGtg = { navController.navigate(Routes.EXPRESS_GTG) }
                    )
                }

                composable(Routes.GENERATOR) {
                    GeneratorScreen(
                        profile = currentProfile,
                        onGenerate = { weight, level, maxDiff, zones, duration, format, warmup, cooldown, seed, twoBlock ->
                            vm.openGeneratedWorkout(weight, level, zones, duration, format, warmup, cooldown, seed, twoBlock, maxDiff)
                            navController.navigate(Routes.WORKOUT_PREVIEW)
                        }
                    )
                }

                composable(Routes.EXERCISES) {
                    ExercisesLibraryScreen(
                        onOpenExercise = { exId -> navController.navigate("exercise/$exId") },
                        onStartDifficultyWorkout = { diff ->
                            vm.openWorkoutForDifficulty(diff)
                            navController.navigate(Routes.WORKOUT_PREVIEW)
                        }
                    )
                }

                composable(Routes.PROGRESS) {
                    ProgressScreen(
                        currentWeightKg = currentProfile.defaultWeightKg,
                        adjustableMode = currentProfile.adjustableKbMode,
                        sessions = sessions,
                        personalRecords = personalRecords,
                        benchmarkResults = benchmarkResults,
                        onGenerateFreshZonesWorkout = {
                            vm.openFreshZonesWorkout()
                            navController.navigate(Routes.WORKOUT_PREVIEW)
                        },
                        onOpenBenchmarks = { navController.navigate(Routes.BENCHMARKS) }
                    )
                }

                composable(Routes.BENCHMARKS) {
                    BenchmarksScreen(
                        currentWeightKg = currentProfile.defaultWeightKg,
                        adjustableMode = currentProfile.adjustableKbMode,
                        plateInventory = currentProfile.plateInventory,
                        shokzAudioMode = currentProfile.shokzAudioMode,
                        results = benchmarkResults,
                        onBack = { navController.popBackStack() },
                        onSaveBenchmark = { id, w, sec -> vm.saveBenchmarkResult(id, w, sec) },
                        onUpgradeDefaultWeight = { newW ->
                            vm.updateDefaultWeight(newW)
                            vm.postStatusMessage("Kettlebell active passée à ${com.kettlemax.app.domain.engine.AdjustableKettlebellEngine.formatKg(newW)} !")
                        }
                    )
                }

                composable(Routes.SETTINGS) {
                    SettingsScreen(
                        profile = currentProfile,
                        updateState = updateState,
                        onCheckUpdates = { vm.checkForUpdates(silent = false) },
                        onDownloadUpdate = { vm.downloadAndInstallUpdate(it) },
                        onInstallReadyUpdate = { vm.installReadyUpdate() },
                        onBack = { navController.popBackStack() },
                        onUpdateWeight = { vm.updateDefaultWeight(it) },
                        onUpdateAdjustable = { adj, inv, twoBlk -> vm.updateAdjustableSettings(adj, inv, twoBlk) },
                        onUpdateLevel = { vm.updateLevel(it) },
                        onUpdateDarkTheme = { vm.updateDarkTheme(it) },
                        onUpdateAudio = { voice, beeps -> vm.updateAudioSettings(voice, beeps) },
                        onUpdateVoiceProfile = { voiceName, rate -> vm.updateVoiceProfile(voiceName, rate) },
                        onUpdateShokz = { shokzAudio, shokzVol -> vm.updateShokzSettings(shokzAudio, shokzVol) },
                        onUpdateReminders = { en, h, m, d -> vm.updateReminders(en, h, m, d) },
                        onExportJson = { vm.exportBackupJson() },
                        onImportJson = { vm.importBackupJson(it) },
                        onShowMessage = { msg -> vm.postStatusMessage(msg) }
                    )
                }

                composable(
                    route = Routes.PROGRAM_DETAIL,
                    arguments = listOf(navArgument("programId") { type = NavType.StringType })
                ) { entry ->
                    val programId = entry.arguments?.getString("programId") ?: currentProfile.activeProgramId
                    ProgramDetailScreen(
                        programId = programId,
                        defaultWeightKg = currentProfile.defaultWeightKg,
                        adjustableMode = currentProfile.adjustableKbMode,
                        plateInventory = currentProfile.plateInventory,
                        activeProgramId = currentProfile.activeProgramId,
                        completions = programCompletions,
                        onBack = { navController.popBackStack() },
                        onSetActiveProgram = { vm.setActiveProgram(it) },
                        onSelectSession = { prog, sess, w ->
                            vm.openProgramSession(prog, sess, w)
                            navController.navigate(Routes.WORKOUT_PREVIEW)
                        }
                    )
                }

                composable(Routes.EXPRESS_GTG) {
                    ExpressGtgScreen(
                        profile = currentProfile,
                        onBack = { navController.popBackStack() },
                        onLaunchGuidedExpress = { expressPlan ->
                            vm.openExpressPlan(expressPlan)
                            navController.navigate(Routes.WORKOUT_PLAYER)
                        },
                        onQuickLogSingleSet = { exId, weightKg, reps ->
                            vm.logQuickGtgSet(exId, weightKg, reps)
                            navController.popBackStack()
                        }
                    )
                }

                composable(Routes.WORKSHOP_HUB) {
                    TechniqueWorkshopScreen(
                        initialDrillId = null,
                        shokzAudioMode = currentProfile.shokzAudioMode,
                        preferredVoiceName = currentProfile.preferredVoiceName,
                        speechRate = currentProfile.speechRate,
                        onBack = { navController.popBackStack() },
                        onOpenMirror = { exId -> navController.navigate("mirror/$exId") }
                    )
                }

                composable(
                    route = Routes.WORKSHOP_DRILL,
                    arguments = listOf(navArgument("drillId") { type = NavType.StringType })
                ) { entry ->
                    val drillId = entry.arguments?.getString("drillId")
                    TechniqueWorkshopScreen(
                        initialDrillId = drillId,
                        shokzAudioMode = currentProfile.shokzAudioMode,
                        preferredVoiceName = currentProfile.preferredVoiceName,
                        speechRate = currentProfile.speechRate,
                        onBack = { navController.popBackStack() },
                        onOpenMirror = { exId -> navController.navigate("mirror/$exId") }
                    )
                }

                composable(
                    route = Routes.POSTURE_MIRROR,
                    arguments = listOf(navArgument("exerciseId") { type = NavType.StringType })
                ) { entry ->
                    val exerciseId = entry.arguments?.getString("exerciseId") ?: "kb_swing_two_hand"
                    PostureMirrorScreen(
                        exerciseId = exerciseId,
                        shokzAudioMode = currentProfile.shokzAudioMode,
                        preferredVoiceName = currentProfile.preferredVoiceName,
                        speechRate = currentProfile.speechRate,
                        onBack = { navController.popBackStack() }
                    )
                }

                composable(
                    route = Routes.EXERCISE_DETAIL,
                    arguments = listOf(navArgument("exerciseId") { type = NavType.StringType })
                ) { entry ->
                    val exerciseId = entry.arguments?.getString("exerciseId") ?: "kb_swing_two_hand"
                    ExerciseDetailScreen(
                        exerciseId = exerciseId,
                        onBack = { navController.popBackStack() },
                        onOpenMirror = { exId -> navController.navigate("mirror/$exId") },
                        onOpenDrill = { drillId -> navController.navigate("workshop/$drillId") }
                    )
                }

                composable(Routes.WORKOUT_PREVIEW) {
                    val plan = previewPlan
                    if (plan != null) {
                        WorkoutPreviewScreen(
                            plan = plan,
                            adjustableMode = currentProfile.adjustableKbMode,
                            plateInventory = currentProfile.plateInventory,
                            selectedReadiness = selectedReadiness,
                            readinessNote = readinessNote,
                            onSelectReadiness = { vm.setPreviewReadiness(it) },
                            onBack = { navController.popBackStack() },
                            onChangeWeight = { vm.updatePreviewWeight(it) },
                            onToggleWarmup = { vm.togglePreviewWarmup() },
                            onToggleCooldown = { vm.togglePreviewCooldown() },
                            onToggleFavorite = { vm.toggleFavoritePreview() },
                            onRerollWorkout = { vm.rerollPreviewWorkout() },
                            onSwapExercise = { idx, newId -> vm.swapExerciseInPreview(idx, newId) },
                            onOpenExerciseDetail = { exId -> navController.navigate("exercise/$exId") },
                            onStartWorkout = { navController.navigate(Routes.WORKOUT_PLAYER) }
                        )
                    }
                }

                composable(Routes.WORKOUT_PLAYER) {
                    val plan = previewPlan
                    if (plan != null) {
                        WorkoutPlayerScreen(
                            plan = plan,
                            adjustableMode = currentProfile.adjustableKbMode,
                            plateInventory = currentProfile.plateInventory,
                            initialVoiceEnabled = currentProfile.voiceCoachEnabled,
                            initialBeepsEnabled = currentProfile.beepsEnabled,
                            preferredVoiceName = currentProfile.preferredVoiceName,
                            speechRate = currentProfile.speechRate,
                            shokzAudioMode = currentProfile.shokzAudioMode,
                            shokzVolumeControl = currentProfile.shokzVolumeButtonControl,
                            onExit = { navController.popBackStack() },
                            onWorkoutFinished = { duration, reps, tonnage, logs ->
                                vm.prepareSummary(plan, duration, reps, tonnage, logs)
                                navController.navigate(Routes.WORKOUT_SUMMARY) {
                                    popUpTo(Routes.WORKOUT_PREVIEW) { inclusive = true }
                                }
                            }
                        )
                    }
                }

                composable(Routes.WORKOUT_SUMMARY) {
                    val summary = pendingSummary
                    if (summary != null) {
                        WorkoutSummaryScreen(
                            summary = summary,
                            onSelectFeedback = { vm.submitSessionFeedback(it) },
                            onApplySuggestedWeight = { vm.updateDefaultWeight(it) },
                            onDone = {
                                navController.navigate(Routes.HOME) {
                                    popUpTo(Routes.HOME) { inclusive = true }
                                }
                            }
                        )
                    }
                }
            }
        }
    }
}
