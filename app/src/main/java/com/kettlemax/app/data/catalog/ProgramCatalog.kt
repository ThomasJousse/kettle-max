package com.kettlemax.app.data.catalog

import com.kettlemax.app.domain.model.BodyZone
import com.kettlemax.app.domain.model.FitnessLevel
import com.kettlemax.app.domain.model.ProgramSessionTemplate
import com.kettlemax.app.domain.model.TrainingProgram
import com.kettlemax.app.domain.model.WorkoutFormat

object ProgramCatalog {

    val programs: List<TrainingProgram> = listOf(
        // 1. BEGINNER FULL BODY FOUNDATIONS (4 WEEKS, 3x/WEEK = 12 SESSIONS)
        TrainingProgram(
            id = "prog_beginner_foundations",
            title = "Initiation Full Body — Fondations Scientifiques",
            subtitle = "Maîtrise les 6 patrons moteurs fondamentaux à la kettlebell en toute sécurité.",
            level = FitnessLevel.BEGINNER,
            weeks = 4,
            sessionsPerWeek = 3,
            recommendedDurationMin = 20,
            focusZones = listOf(BodyZone.FULL_BODY),
            primaryFormat = WorkoutFormat.SETS_REPS,
            scientificSummary = "Basé sur les protocoles cliniques de Jay et al. (2011) et la biomécanique rachidienne de McGill & Marshall (2012) : on installe d'abord la charnière de hanche (Deadlift → Swing), le gainage latéral (Suitcase Carry) et la stabilité scapulaire (Halo, Demi-TGU) avant d'augmenter la densité.",
            keyStudies = listOf(
                "McGill & Marshall (2012) — Sécurité lombaire & EMG Swing/Carry",
                "Jay et al. (2011) — Renforcement postural & réduction douleurs dos/épaules",
                "Schoenfeld et al. (2016) — Repos optimisés pour la qualité technique"
            ),
            sessions = buildBeginnerFoundationsSessions()
        ),

        // 2. INTERMEDIATE STRENGTH & POWER (6 WEEKS, 3x/WEEK = 18 SESSIONS)
        TrainingProgram(
            id = "prog_strength_power",
            title = "Force & Puissance Full Body",
            subtitle = "Hypertrophie fonctionnelle, force stricte et explosivité des hanches.",
            level = FitnessLevel.INTERMEDIATE,
            weeks = 6,
            sessionsPerWeek = 3,
            recommendedDurationMin = 30,
            focusZones = listOf(BodyZone.FULL_BODY, BodyZone.UPPER_BODY, BodyZone.LOWER_BODY),
            primaryFormat = WorkoutFormat.SETS_REPS,
            scientificSummary = "Combine la surcharge en force stricte avec temps de repos longs (90–150s, Schoenfeld et al. 2016) aux blocs balistiques explosifs (Swings & Cleans, Lake & Lauder 2012) et au travail unilatéral jambes (McCurdy et al. 2010).",
            keyStudies = listOf(
                "Lake & Lauder (2012) — +9,8 % force maximale & +19,8 % explosivité",
                "Schoenfeld et al. (2016) — Repos longs supérieurs en force & hypertrophie",
                "McCurdy et al. (2010) — EMG supérieur du moyen fessier en Split Squat"
            ),
            sessions = buildStrengthPowerSessions()
        ),

        // 3. CONDITIONING & VO2MAX EXPRESS (4 WEEKS, 3x/WEEK = 12 SESSIONS)
        TrainingProgram(
            id = "prog_conditioning_vo2",
            title = "Conditioning & VO2max Express",
            subtitle = "Séances denses de 15 à 20 min en EMOM et intervalles haute intensité.",
            level = FitnessLevel.INTERMEDIATE,
            weeks = 4,
            sessionsPerWeek = 3,
            recommendedDurationMin = 20,
            focusZones = listOf(BodyZone.FULL_BODY, BodyZone.CORE),
            primaryFormat = WorkoutFormat.EMOM,
            scientificSummary = "S'appuie sur les protocoles métaboliques de Farrar et al. (2010) (>80 % FCmax sur Swings) et Falatic et al. (2015) (+6 % VO2max en 4 semaines sur intervalles balistiques).",
            keyStudies = listOf(
                "Falatic et al. (2015) — +6 % VO2max via intervalles kettlebell 15s:15s",
                "Farrar et al. (2010) — Coût en oxygène élevé des swings continus"
            ),
            sessions = buildConditioningSessions()
        ),

        // 4. POSTERIOR CHAIN & BULLETPROOF BACK (4 WEEKS, 3x/WEEK = 12 SESSIONS)
        TrainingProgram(
            id = "prog_posterior_back",
            title = "Dos Blindé & Chaîne Postérieure",
            subtitle = "Fessiers puissants, ischio-jambiers solides et gainage anti-rotationnel.",
            level = FitnessLevel.BEGINNER,
            weeks = 4,
            sessionsPerWeek = 3,
            recommendedDurationMin = 20,
            focusZones = listOf(BodyZone.BACK_POSTERIOR, BodyZone.CORE, BodyZone.LOWER_BODY),
            primaryFormat = WorkoutFormat.SETS_REPS,
            scientificSummary = "Cible sélectivement le semitendinosus (Zebis et al. 2013), les fessiers et érecteurs spinaux (McGill & Marshall 2012) et le carré des lombes via les portés asymétriques.",
            keyStudies = listOf(
                "Zebis et al. (2013) — 73–115 % MVC du semitendinosus sur Swing & RDL",
                "Andersen et al. (2016) — Recrutement asymétrique des érecteurs sur Swing 1 bras",
                "McGill & Marshall (2012) — Cisaillement postérieur protecteur & Suitcase Carry"
            ),
            sessions = buildPosteriorBackSessions()
        ),

        // 5. ADVANCED ATHLETIC COMPLEXES (5 WEEKS, 4x/WEEK = 20 SESSIONS)
        TrainingProgram(
            id = "prog_advanced_complexes",
            title = "Complexes Athlétiques Avancés",
            subtitle = "Enchaînements Clean, Press, Rack Squat et Snatch sans poser la kettlebell.",
            level = FitnessLevel.ADVANCED,
            weeks = 5,
            sessionsPerWeek = 4,
            recommendedDurationMin = 30,
            focusZones = listOf(BodyZone.FULL_BODY),
            primaryFormat = WorkoutFormat.COMPLEX,
            scientificSummary = "Maximise le temps sous tension mécanique, la capacité de travail anaérobie et le transfert athlétique global (Manocchia et al. 2013, St-Onge et al. 2019).",
            keyStudies = listOf(
                "Manocchia et al. (2013) — Transfert vers force, puissance et endurance",
                "St-Onge, Howarth et al. (2019) — Stabilité multi-planaire TGU",
                "Falatic et al. (2015) — Puissance aérobie sur Snatch"
            ),
            sessions = buildAdvancedComplexSessions()
        )
    )

    fun findById(id: String): TrainingProgram = programs.firstOrNull { it.id == id } ?: programs.first()

    private fun buildBeginnerFoundationsSessions(): List<ProgramSessionTemplate> = buildList {
        for (week in 1..4) {
            val sets = if (week <= 2) 3 else 4
            add(
                ProgramSessionTemplate(
                    week = week,
                    dayNumber = 1,
                    title = "S$week · J1 — Fondations Hinge & Push",
                    focusLabel = if (week == 1) "Apprentissage technique" else "Consolidation Full Body",
                    format = WorkoutFormat.SETS_REPS,
                    durationMinutes = 20,
                    zones = listOf(BodyZone.FULL_BODY),
                    exerciseIds = listOf(
                        if (week == 1) "kb_deadlift" else "kb_swing_two_hand",
                        "kb_goblet_squat",
                        "kb_floor_press",
                        "kb_suitcase_carry"
                    ),
                    scientificRationale = "Équilibre complet : charnière de hanche (McGill 2012), squat antérieur (Contreras 2015), poussée horizontale sécuritaire et anti-flexion latérale (Suitcase Carry).",
                    baseSets = sets
                )
            )
            add(
                ProgramSessionTemplate(
                    week = week,
                    dayNumber = 2,
                    title = "S$week · J2 — Dos, Stabilité & Core",
                    focusLabel = "Posture & Chaîne postérieure",
                    format = WorkoutFormat.SETS_REPS,
                    durationMinutes = 20,
                    zones = listOf(BodyZone.BACK_POSTERIOR, BodyZone.CORE, BodyZone.UPPER_BODY),
                    exerciseIds = listOf(
                        "kb_rdl",
                        "kb_single_arm_row",
                        "kb_halo",
                        "kb_half_tgu",
                        "kb_dead_bug"
                    ),
                    scientificRationale = "Cible les ischios (Zebis 2013), les rétracteurs scapulaires (Row), la mobilité 360° d'épaule (Halo) et la stabilité multi-planaire (Demi-TGU, St-Onge 2019).",
                    baseSets = sets
                )
            )
            add(
                ProgramSessionTemplate(
                    week = week,
                    dayNumber = 3,
                    title = "S$week · J3 — Full Body Dynamique",
                    focusLabel = if (week >= 3) "Densité & Endurance" else "Enchaînement fluide",
                    format = if (week >= 3) WorkoutFormat.CIRCUIT_HIIT else WorkoutFormat.SETS_REPS,
                    durationMinutes = 20,
                    zones = listOf(BodyZone.FULL_BODY),
                    exerciseIds = listOf(
                        "kb_swing_two_hand",
                        "kb_reverse_lunge",
                        "kb_overhead_press",
                        "kb_single_arm_row",
                        "kb_plank_pull_through"
                    ),
                    scientificRationale = "Combine balistique (Lake & Lauder 2012), unilatéral jambes (McCurdy 2010), poussée verticale et anti-rotation pour un stimulus complet en 20 minutes.",
                    baseSets = sets,
                    circuitRounds = if (week >= 3) 4 else null
                )
            )
        }
    }

    private fun buildStrengthPowerSessions(): List<ProgramSessionTemplate> = buildList {
        for (week in 1..6) {
            val sets = when {
                week <= 2 -> 3
                week <= 4 -> 4
                else -> 5
            }
            add(
                ProgramSessionTemplate(
                    week = week,
                    dayNumber = 1,
                    title = "S$week · J1 — Force Stricte & Puissance",
                    focusLabel = "Grinds lourds + Swings",
                    format = WorkoutFormat.SETS_REPS,
                    durationMinutes = 30,
                    zones = listOf(BodyZone.FULL_BODY),
                    exerciseIds = listOf(
                        "kb_overhead_press",
                        "kb_rack_squat",
                        "kb_single_arm_row",
                        "kb_swing_one_arm",
                        "kb_suitcase_carry"
                    ),
                    scientificRationale = "Repos étendus (90–120s, Schoenfeld 2016) sur Press et Rack Squat pour maximiser la force, suivis de Swings 1 bras explosifs (Lake & Lauder 2012, Andersen 2016).",
                    baseSets = sets
                )
            )
            add(
                ProgramSessionTemplate(
                    week = week,
                    dayNumber = 2,
                    title = "S$week · J2 — Unilatéral Jambes & TGU",
                    focusLabel = "Stabilité & Hypertrophie bas",
                    format = WorkoutFormat.SETS_REPS,
                    durationMinutes = 30,
                    zones = listOf(BodyZone.LOWER_BODY, BodyZone.CORE),
                    exerciseIds = listOf(
                        "kb_turkish_get_up",
                        "kb_bulgarian_split_squat",
                        "kb_single_leg_rdl",
                        "kb_floor_press",
                        "kb_plank_pull_through"
                    ),
                    scientificRationale = "Surcharge maximale des jambes avec une seule kettlebell grâce au Split Squat (McCurdy 2010) et au RDL unilatéral (Zebis 2013), encadrés par le TGU (St-Onge 2019).",
                    baseSets = sets.coerceAtMost(4)
                )
            )
            add(
                ProgramSessionTemplate(
                    week = week,
                    dayNumber = 3,
                    title = "S$week · J3 — Explosivité Clean & Push",
                    focusLabel = "Puissance athlétique",
                    format = if (week % 2 == 0) WorkoutFormat.EMOM else WorkoutFormat.SETS_REPS,
                    durationMinutes = 30,
                    zones = listOf(BodyZone.FULL_BODY, BodyZone.BACK_POSTERIOR),
                    exerciseIds = listOf(
                        "kb_clean",
                        "kb_push_press",
                        "kb_gorilla_row",
                        "kb_goblet_squat",
                        "kb_rack_carry"
                    ),
                    scientificRationale = "Développe le taux de développement de force (RFD) via le Clean et le Push Press (Manocchia 2013) et l'endurance posturale via le Gorilla Row.",
                    baseSets = sets.coerceAtMost(4),
                    emomMinutes = if (week % 2 == 0) 16 else null
                )
            )
        }
    }

    private fun buildConditioningSessions(): List<ProgramSessionTemplate> = buildList {
        for (week in 1..4) {
            val emomLen = 12 + (week * 2)
            add(
                ProgramSessionTemplate(
                    week = week,
                    dayNumber = 1,
                    title = "S$week · J1 — EMOM Swings & Goblet",
                    focusLabel = "Cardio-force continu",
                    format = WorkoutFormat.EMOM,
                    durationMinutes = 20,
                    zones = listOf(BodyZone.FULL_BODY),
                    exerciseIds = listOf("kb_swing_two_hand", "kb_goblet_squat", "kb_single_arm_row", "kb_plank_pull_through"),
                    scientificRationale = "L'EMOM maintient une qualité explosive élevée tout en soutenant >80 % FCmax (Farrar et al. 2010).",
                    baseSets = 4,
                    emomMinutes = emomLen
                )
            )
            add(
                ProgramSessionTemplate(
                    week = week,
                    dayNumber = 2,
                    title = "S$week · J2 — Intervalles HIIT VO2max",
                    focusLabel = "Protocole métabolique",
                    format = WorkoutFormat.CIRCUIT_HIIT,
                    durationMinutes = 15,
                    zones = listOf(BodyZone.FULL_BODY, BodyZone.BACK_POSTERIOR),
                    exerciseIds = listOf("kb_swing_one_arm", "kb_high_pull", "kb_reverse_lunge", "kb_dead_bug"),
                    scientificRationale = "Inspiré du protocole d'intervalles courts de Falatic et al. (2015) pour stimuler simultanément la puissance aérobie (VO2max) et la résistance musculaire.",
                    baseSets = 4,
                    circuitRounds = 3 + (week / 2)
                )
            )
            add(
                ProgramSessionTemplate(
                    week = week,
                    dayNumber = 3,
                    title = "S$week · J3 — Complexe Métabolique",
                    focusLabel = "Densité sans pause",
                    format = WorkoutFormat.COMPLEX,
                    durationMinutes = 20,
                    zones = listOf(BodyZone.FULL_BODY, BodyZone.CORE),
                    exerciseIds = listOf("kb_clean", "kb_push_press", "kb_rack_squat", "kb_swing_one_arm"),
                    scientificRationale = "Enchaîner 4 mouvements sans poser la kettlebell génère un fort stress métabolique et un transfert cardio-musculaire élevé (Manocchia et al. 2013).",
                    baseSets = 3 + (week / 2)
                )
            )
        }
    }

    private fun buildPosteriorBackSessions(): List<ProgramSessionTemplate> = buildList {
        for (week in 1..4) {
            val sets = if (week <= 2) 3 else 4
            add(
                ProgramSessionTemplate(
                    week = week,
                    dayNumber = 1,
                    title = "S$week · J1 — Chaîne Postérieure Force",
                    focusLabel = "Ischios & Fessiers",
                    format = WorkoutFormat.SETS_REPS,
                    durationMinutes = 20,
                    zones = listOf(BodyZone.BACK_POSTERIOR, BodyZone.LOWER_BODY),
                    exerciseIds = listOf("kb_rdl", "kb_swing_two_hand", "kb_single_arm_row", "kb_suitcase_carry"),
                    scientificRationale = "Associe les deux meilleurs activateurs du semitendinosus (RDL + Swing, Zebis 2013) au Suitcase Carry protecteur du rachis (McGill 2012).",
                    baseSets = sets
                )
            )
            add(
                ProgramSessionTemplate(
                    week = week,
                    dayNumber = 2,
                    title = "S$week · J2 — Dos Haut & Anti-Rotation",
                    focusLabel = "Posture & Scapulas",
                    format = WorkoutFormat.SETS_REPS,
                    durationMinutes = 20,
                    zones = listOf(BodyZone.BACK_POSTERIOR, BodyZone.CORE),
                    exerciseIds = listOf("kb_gorilla_row", "kb_halo", "kb_half_tgu", "kb_plank_pull_through"),
                    scientificRationale = "Renforce les trapèzes moyen/inférieur et le gainage anti-rotationnel pour une posture solide et des épaules saines (Jay et al. 2011).",
                    baseSets = sets
                )
            )
            add(
                ProgramSessionTemplate(
                    week = week,
                    dayNumber = 3,
                    title = "S$week · J3 — Unilatéral Postérieur",
                    focusLabel = "Équilibre gauche/droite",
                    format = WorkoutFormat.SETS_REPS,
                    durationMinutes = 20,
                    zones = listOf(BodyZone.BACK_POSTERIOR, BodyZone.LOWER_BODY, BodyZone.CORE),
                    exerciseIds = listOf("kb_single_leg_rdl", "kb_swing_one_arm", "kb_bulgarian_split_squat", "kb_rack_carry"),
                    scientificRationale = "Corrige les asymétries pelviennes et rachidiennes via le travail unilatéral (Andersen 2016, McCurdy 2010).",
                    baseSets = sets
                )
            )
        }
    }

    private fun buildAdvancedComplexSessions(): List<ProgramSessionTemplate> = buildList {
        for (week in 1..5) {
            val sets = if (week <= 2) 4 else 5
            add(
                ProgramSessionTemplate(
                    week = week,
                    dayNumber = 1,
                    title = "S$week · J1 — Complexe Clean & Press",
                    focusLabel = "Densité Force",
                    format = WorkoutFormat.COMPLEX,
                    durationMinutes = 30,
                    zones = listOf(BodyZone.FULL_BODY),
                    exerciseIds = listOf("kb_clean", "kb_overhead_press", "kb_rack_squat", "kb_single_arm_row"),
                    scientificRationale = "Enchaînement unilatéral complet combinant tension mécanique prolongée et stabilité du tronc.",
                    baseSets = sets
                )
            )
            add(
                ProgramSessionTemplate(
                    week = week,
                    dayNumber = 2,
                    title = "S$week · J2 — Snatch & VO2max",
                    focusLabel = "Puissance aérobie",
                    format = WorkoutFormat.EMOM,
                    durationMinutes = 20,
                    zones = listOf(BodyZone.FULL_BODY, BodyZone.BACK_POSTERIOR),
                    exerciseIds = listOf("kb_snatch", "kb_bulgarian_split_squat", "kb_plank_pull_through"),
                    scientificRationale = "Protocole Snatch haute puissance inspiré de Falatic et al. (2015) couplé à l'unilatéral jambes.",
                    baseSets = 4,
                    emomMinutes = 16 + week
                )
            )
            add(
                ProgramSessionTemplate(
                    week = week,
                    dayNumber = 3,
                    title = "S$week · J3 — TGU & Force Lourde",
                    focusLabel = "Contrôle & Stabilité",
                    format = WorkoutFormat.SETS_REPS,
                    durationMinutes = 30,
                    zones = listOf(BodyZone.FULL_BODY, BodyZone.CORE),
                    exerciseIds = listOf("kb_turkish_get_up", "kb_bottoms_up_press", "kb_cossack_squat", "kb_gorilla_row", "kb_rack_carry"),
                    scientificRationale = "Défi maximal de stabilité articulaire (coiffe des rotateurs, hanche en plan frontal, gainage 360°).",
                    baseSets = 4
                )
            )
            add(
                ProgramSessionTemplate(
                    week = week,
                    dayNumber = 4,
                    title = "S$week · J4 — Complexe Balistique Total",
                    focusLabel = "Endurance de puissance",
                    format = WorkoutFormat.COMPLEX,
                    durationMinutes = 30,
                    zones = listOf(BodyZone.FULL_BODY),
                    exerciseIds = listOf("kb_swing_one_arm", "kb_high_pull", "kb_snatch", "kb_push_press", "kb_suitcase_carry"),
                    scientificRationale = "Chaîne balistique complète développant puissance répétée et capacité anaérobie (Lake & Lauder 2012, Manocchia 2013).",
                    baseSets = sets
                )
            )
        }
    }
}
