package com.kettlemax.app.domain.model

import kotlinx.serialization.Serializable

@Serializable
enum class WeightTier(val kg: Int) {
    KG_4(4),
    KG_6(6),
    KG_8(8),
    KG_12(12),
    KG_16(16),
    KG_20(20),
    KG_24(24),
    KG_28(28),
    KG_32(32);

    val label: String get() = "$kg kg"

    fun nextTier(): WeightTier = entries.getOrElse(ordinal + 1) { this }
    fun previousTier(): WeightTier = entries.getOrElse(ordinal - 1) { this }

    companion object {
        fun fromKg(kg: Int): WeightTier = entries.minByOrNull { kotlin.math.abs(it.kg - kg) } ?: KG_12
    }
}

@Serializable
enum class FitnessLevel(val label: String, val shortLabel: String) {
    BEGINNER("Débutant", "Débutant"),
    INTERMEDIATE("Intermédiaire", "Interm."),
    ADVANCED("Avancé", "Avancé")
}

@Serializable
enum class MovementDifficulty(
    val tier: Int,
    val label: String,
    val shortLabel: String,
    val stars: String,
    val description: String,
    val criteriaSummary: String
) {
    VERY_EASY(
        tier = 1,
        label = "Niveau 1 · Fondamental",
        shortLabel = "Niv. 1 · Facile",
        stars = "★☆☆☆",
        description = "Mouvements bilatéraux ou au sol très stables — idéal pour débuter en sécurité.",
        criteriaSummary = "Base d'appui large, trajectoire simple sans balistique complexe, charge symétrique ou guidée par le sol."
    ),
    ACCESSIBLE(
        tier = 2,
        label = "Niveau 2 · Progression",
        shortLabel = "Niv. 2 · Modéré",
        stars = "★★☆☆",
        description = "Charnières contrôlées, unilatéral stable et initiation balistique (Swing 2 mains, Demi-TGU).",
        criteriaSummary = "Introduction du travail unilatéral stable, de la charnière de hanche dynamique et du premier balistique à 2 mains."
    ),
    TECHNICAL(
        tier = 3,
        label = "Niveau 3 · Technique",
        shortLabel = "Niv. 3 · Technique",
        stars = "★★★☆",
        description = "Balistiques 1 bras, position Rack, équilibre unilatéral avancé et poussées strictes.",
        criteriaSummary = "Coordination rapide hanche-bras (Clean, High Pull), stabilisation anti-rotationnelle intense ou appui sur 1 jambe."
    ),
    EXPERT(
        tier = 4,
        label = "Niveau 4 · Expert",
        shortLabel = "Niv. 4 · Expert",
        stars = "★★★★",
        description = "Haute technicité balistique, instabilité maximale ou enchaînement complet (Snatch, TGU, Bottoms-Up).",
        criteriaSummary = "Synchronisation multi-planaire complète, contrôle articulaire fin sous charge instable ou vitesse maximale."
    );

    val cumulativeLabel: String
        get() = when (this) {
            VERY_EASY -> "Niv. 1 uniquement (Facile)"
            ACCESSIBLE -> "Niv. 1 à 2 (Modéré)"
            TECHNICAL -> "Niv. 1 à 3 (Technique)"
            EXPERT -> "Tous niveaux (Niv. 1 à 4)"
        }

    companion object {
        fun recommendedForLevel(level: FitnessLevel): MovementDifficulty = when (level) {
            FitnessLevel.BEGINNER -> VERY_EASY
            FitnessLevel.INTERMEDIATE -> TECHNICAL
            FitnessLevel.ADVANCED -> EXPERT
        }
    }
}

@Serializable
enum class BodyZone(val label: String, val shortLabel: String) {
    FULL_BODY("Full Body", "Full Body"),
    UPPER_BODY("Haut du corps", "Haut"),
    LOWER_BODY("Bas du corps", "Bas"),
    BACK_POSTERIOR("Dos & Chaîne postérieure", "Dos & Post."),
    CORE("Core & Abdos", "Core")
}

@Serializable
enum class WorkoutDuration(val minutes: Int) {
    MIN_10(10),
    MIN_15(15),
    MIN_20(20),
    MIN_30(30),
    MIN_45(45);

    val label: String get() = "$minutes min"

    companion object {
        fun fromMinutes(minutes: Int): WorkoutDuration =
            entries.minByOrNull { kotlin.math.abs(it.minutes - minutes) } ?: MIN_20
    }
}

@Serializable
enum class WorkoutFormat(val label: String, val subtitle: String) {
    SETS_REPS("Séries & Reps", "Force & hypertrophie — repos optimisés"),
    CIRCUIT_HIIT("Circuit / HIIT", "Intervalles chronométrés — cardio & endurance"),
    EMOM("EMOM", "Every Minute On the Minute — densité & rythme"),
    COMPLEX("Complexe", "Enchaînement continu sans poser la kettlebell")
}

@Serializable
enum class MovementPattern(val label: String) {
    HIP_HINGE("Charnière de hanche"),
    BALLISTIC("Balistique / Puissance"),
    SQUAT("Squat & Unilatéral"),
    PUSH("Poussée"),
    PULL("Tirage"),
    CARRY_CORE("Gainage & Porté"),
    MOBILITY("Mobilité & Récupération")
}

@Serializable
enum class ExercisePhase(val label: String) {
    WARMUP("Échauffement"),
    MAIN("Corps de séance"),
    COOLDOWN("Retour au calme")
}

@Serializable
enum class AnimationKind {
    DEADLIFT,
    RDL,
    SINGLE_LEG_RDL,
    SWING_TWO_HAND,
    SWING_ONE_ARM,
    CLEAN,
    SNATCH,
    GOBLET_SQUAT,
    RACK_SQUAT,
    REVERSE_LUNGE,
    BULGARIAN_SPLIT_SQUAT,
    COSSACK_SQUAT,
    OVERHEAD_PRESS,
    PUSH_PRESS,
    BOTTOMS_UP_PRESS,
    FLOOR_PRESS,
    HALO,
    SINGLE_ARM_ROW,
    GORILLA_ROW,
    HIGH_PULL,
    TURKISH_GET_UP,
    HALF_TGU,
    SUITCASE_CARRY,
    RACK_CARRY,
    PLANK_PULL_THROUGH,
    DEAD_BUG,
    GLUTE_BRIDGE,
    PULLOVER,
    HALF_KNEELING_PRESS,
    SUMO_SQUAT,
    B_STANCE_RDL,
    SUITCASE_DEADLIFT,
    SPLIT_SQUAT,
    LATERAL_LUNGE,
    CRUSH_GRIP_PRESS,
    TWO_HAND_ROW,
    SLINGSHOT,
    KNEELING_CHOP,
    MOBILITY_HIP_CIRCLE,
    MOBILITY_SHOULDER_PASS,
    MOBILITY_CAT_COW,
    MOBILITY_WORLD_GREATEST,
    MOBILITY_CHILD_POSE,
    MOBILITY_HAMSTRING_STRETCH
}

@Serializable
data class ScientificReference(
    val citation: String,
    val journal: String,
    val finding: String,
    val evidenceTag: String
)

@Serializable
data class Exercise(
    val id: String,
    val name: String,
    val englishName: String,
    val pattern: MovementPattern,
    val phase: ExercisePhase = ExercisePhase.MAIN,
    val zones: List<BodyZone>,
    val primaryMuscles: List<String>,
    val secondaryMuscles: List<String>,
    val minLevel: FitnessLevel,
    val difficulty: MovementDifficulty = MovementDifficulty.ACCESSIBLE,
    val isUnilateral: Boolean,
    val isBallistic: Boolean = false,
    val recommendedWeightMinKg: Int,
    val recommendedWeightMaxKg: Int,
    val defaultReps: Int,
    val defaultWorkSeconds: Int = 35,
    val defaultRestSeconds: Int = 75,
    val setupCues: List<String>,
    val executionSteps: List<String>,
    val breathingCue: String,
    val commonMistakes: List<String>,
    val scientificRef: ScientificReference,
    val alternativeIds: List<String> = emptyList(),
    val heavyFallbackId: String? = null,
    val lightProgressionId: String? = null,
    val animationKind: AnimationKind
)

@Serializable
data class PlateInventory(
    val plates2kg: Int = 0,
    val plates1kg: Int = 0,
    val plates05kg: Int = 0
) {
    val maxAchievableKg: Double
        get() = (12.0 + plates2kg * 2.0 + plates1kg * 1.0 + plates05kg * 0.5).coerceAtMost(24.0)

    val hasAdditionalPlates: Boolean
        get() = plates2kg > 0 || plates1kg > 0 || plates05kg > 0

    companion object {
        val BASE_ONLY = PlateInventory(0, 0, 0)
        val STARTER_KIT_20KG = PlateInventory(plates2kg = 3, plates1kg = 1, plates05kg = 2)
        val FULL_KIT_24KG = PlateInventory(plates2kg = 5, plates1kg = 1, plates05kg = 2)
    }
}

@Serializable
data class WorkoutExerciseStep(
    val exerciseId: String,
    val phase: ExercisePhase,
    val sets: Int,
    val reps: Int,
    val workSeconds: Int? = null,
    val restSeconds: Int,
    val isTimed: Boolean = false,
    val weightKg: Double,
    val adaptationNote: String? = null,
    val isPlateChangeStep: Boolean = false,
    val plateChangeInstruction: String? = null
)

@Serializable
data class WorkoutPlan(
    val id: String,
    val title: String,
    val subtitle: String,
    val programId: String? = null,
    val programWeek: Int? = null,
    val programDay: Int? = null,
    val level: FitnessLevel,
    val maxMovementDifficulty: MovementDifficulty = MovementDifficulty.EXPERT,
    val weightKg: Double,
    val secondaryWeightKg: Double? = null,
    val zones: List<BodyZone>,
    val durationMinutes: Int,
    val format: WorkoutFormat,
    val includeWarmup: Boolean = true,
    val includeCooldown: Boolean = true,
    val scientificRationale: String,
    val scientificCitations: List<String>,
    val warmupSteps: List<WorkoutExerciseStep>,
    val mainSteps: List<WorkoutExerciseStep>,
    val cooldownSteps: List<WorkoutExerciseStep>,
    val emomMinutes: Int? = null,
    val circuitRounds: Int? = null,
    val isFavorite: Boolean = false
) {
    fun activeSteps(): List<WorkoutExerciseStep> = buildList {
        if (includeWarmup) addAll(warmupSteps)
        addAll(mainSteps)
        if (includeCooldown) addAll(cooldownSteps)
    }

    fun estimatedTonnageKg(exercisesById: Map<String, Exercise>): Int {
        return mainSteps.filterNot { it.isPlateChangeStep }.sumOf { step ->
            val ex = exercisesById[step.exerciseId]
            val sideMultiplier = if (ex?.isUnilateral == true) 2 else 1
            val effectiveReps = if (step.isTimed) {
                ((step.workSeconds ?: 30) / 3).coerceAtLeast(4)
            } else {
                step.reps
            }
            (step.sets * effectiveReps * sideMultiplier * step.weightKg).toInt()
        }
    }
}

@Serializable
data class ProgramSessionTemplate(
    val week: Int,
    val dayNumber: Int,
    val title: String,
    val focusLabel: String,
    val format: WorkoutFormat,
    val durationMinutes: Int,
    val zones: List<BodyZone>,
    val exerciseIds: List<String>,
    val scientificRationale: String,
    val baseSets: Int = 3,
    val emomMinutes: Int? = null,
    val circuitRounds: Int? = null
)

@Serializable
data class TrainingProgram(
    val id: String,
    val title: String,
    val subtitle: String,
    val level: FitnessLevel,
    val weeks: Int,
    val sessionsPerWeek: Int,
    val recommendedDurationMin: Int,
    val focusZones: List<BodyZone>,
    val primaryFormat: WorkoutFormat,
    val scientificSummary: String,
    val keyStudies: List<String>,
    val sessions: List<ProgramSessionTemplate>
)

@Serializable
enum class RpeFeedback(val label: String, val subtitle: String, val score: Int) {
    EASY("Facile", "J'avais encore beaucoup de réserve", 6),
    PERFECT("Parfait", "Stimulus idéal, technique maîtrisée", 8),
    HARD("Difficile", "Très exigeant, proche de ma limite", 9)
}

@Serializable
data class ProgressionAdvice(
    val headline: String,
    val detail: String,
    val suggestedNextWeightKg: Double,
    val suggestedRepsDelta: Int
)

@Serializable
enum class DailyReadiness(val label: String, val subtitle: String) {
    FRESH("En forme", "100 % du programme standard"),
    TIRED("Fatigué", "Volume -25 %, qualité technique prioritaire"),
    SHOULDERS_STIFF("Épaules raides", "Variantes douces sans surcharge overhead"),
    BACK_SENSITIVE("Dos sensible", "Protocole McGill rachis protégé")
}

@Serializable
data class KettlebellBenchmark(
    val id: String,
    val title: String,
    val exerciseId: String,
    val targetDescription: String,
    val timeLimitSeconds: Int?,
    val targetReps: Int,
    val scientificBasis: String
)

@Serializable
enum class TempoMode(
    val label: String,
    val shortLabel: String,
    val eccentricSec: Int,
    val pauseSec: Int,
    val concentricSec: Int,
    val scientificExplanation: String
) {
    NORMAL(
        label = "Normal",
        shortLabel = "Normal",
        eccentricSec = 2,
        pauseSec = 0,
        concentricSec = 1,
        scientificExplanation = "Rythme naturel contrôlé : descente maîtrisée (~2s) et poussée dynamique (~1s). Idéal pour les mouvements balistiques et la force standard."
    ),
    HYPERTROPHY_311(
        label = "Hypertrophie 3-1-1",
        shortLabel = "3-1-1",
        eccentricSec = 3,
        pauseSec = 1,
        concentricSec = 1,
        scientificExplanation = "3s de descente lente + 1s de pause en bas + 1s de remontée explosive. Augmente le temps sous tension mécanique et supprime l'effet rebond — idéal pour rentabiliser la base 12 kg sans ajouter de disques (Wilk et al. 2021 ; Schoenfeld 2016)."
    ),
    CONTROL_421(
        label = "Contrôle 4-2-1",
        shortLabel = "4-2-1",
        eccentricSec = 4,
        pauseSec = 2,
        concentricSec = 1,
        scientificExplanation = "4s d'excentrique ultra-contrôlé + 2s de pause isométrique au point difficile + 1s de montée. Maximise le contrôle neuromusculaire, la stabilité articulaire et le recrutement des fibres à charge modérée."
    )
}

@Serializable
data class TechniqueDrillPhase(
    val stepNumber: Int,
    val title: String,
    val voiceCue: String,
    val breathingCue: String,
    val checkpoint: String,
    val holdSeconds: Int
)

@Serializable
data class TechniqueDrill(
    val id: String,
    val exerciseId: String,
    val title: String,
    val subtitle: String,
    val recommendedEmptyHandFirst: Boolean,
    val scientificNote: String,
    val phases: List<TechniqueDrillPhase>
)

@Serializable
enum class MuscleRecoveryState(val label: String) {
    FRESH("Frais"),
    RECOVERING("Récupération"),
    FATIGUED("Sollicité (<24h)")
}

@Serializable
data class UserProfile(
    val onboardingCompleted: Boolean = false,
    val defaultWeightKg: Double = 12.0,
    val adjustableKbMode: Boolean = true,
    val plateInventory: PlateInventory = PlateInventory.BASE_ONLY,
    val twoBlockModeEnabled: Boolean = true,
    val level: FitnessLevel = FitnessLevel.BEGINNER,
    val preferredDurationMin: Int = 20,
    val activeProgramId: String = "prog_beginner_foundations",
    val darkTheme: Boolean = true,
    val voiceCoachEnabled: Boolean = true,
    val beepsEnabled: Boolean = true,
    val preferredVoiceName: String? = null,
    val speechRate: Float = 0.98f,
    val shokzAudioMode: Boolean = true,
    val shokzVolumeButtonControl: Boolean = true,
    val remindersEnabled: Boolean = false,
    val reminderHour: Int = 18,
    val reminderMinute: Int = 30,
    val reminderDays: List<Int> = listOf(1, 3, 5) // 1 = Lundi .. 7 = Dimanche
)
