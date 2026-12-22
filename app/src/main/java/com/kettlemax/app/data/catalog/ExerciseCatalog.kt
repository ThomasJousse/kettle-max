package com.kettlemax.app.data.catalog

import com.kettlemax.app.domain.model.AnimationKind
import com.kettlemax.app.domain.model.BodyZone
import com.kettlemax.app.domain.model.Exercise
import com.kettlemax.app.domain.model.ExercisePhase
import com.kettlemax.app.domain.model.FitnessLevel
import com.kettlemax.app.domain.model.MovementDifficulty
import com.kettlemax.app.domain.model.MovementPattern
import com.kettlemax.app.domain.model.ScientificReference

object ExerciseCatalog {

    val mainExercises: List<Exercise> = listOf(
        // ==================== HIP HINGE & BALLISTIC ====================
        Exercise(
            id = "kb_deadlift",
            name = "Soulevé de terre Kettlebell",
            englishName = "Kettlebell Deadlift",
            pattern = MovementPattern.HIP_HINGE,
            zones = listOf(BodyZone.FULL_BODY, BodyZone.LOWER_BODY, BodyZone.BACK_POSTERIOR),
            primaryMuscles = listOf("Fessiers", "Ischio-jambiers", "Érecteurs spinaux"),
            secondaryMuscles = listOf("Grand dorsal", "Trapèzes", "Avant-bras"),
            minLevel = FitnessLevel.BEGINNER,
            isUnilateral = false,
            recommendedWeightMinKg = 8,
            recommendedWeightMaxKg = 32,
            defaultReps = 10,
            defaultWorkSeconds = 40,
            defaultRestSeconds = 90,
            setupCues = listOf(
                "Place la kettlebell exactement entre tes chevilles, pieds largeur de hanches.",
                "Pousse les hanches vers l'arrière (charnière de hanche) en gardant les tibias presque verticaux.",
                "Saisis la poignée fermement et abaisse les épaules (comme pour écraser une orange sous les aisselles)."
            ),
            executionSteps = listOf(
                "Gaine le tronc, garde la colonne neutre et le regard 2 mètres devant toi.",
                "Pousse le sol avec les pieds en contractant fort les fessiers pour te redresser.",
                "Verrouille hanches et genoux en haut sans cambrer le bas du dos.",
                "Redescends la kettlebell au sol en repoussant les hanches en arrière sous contrôle."
            ),
            breathingCue = "Inspire avant de tirer, bloque légèrement (bracing) au décollage, expire au verrouillage.",
            commonMistakes = listOf(
                "Arrondir le bas du dos en cherchant la poignée.",
                "Transformer le mouvement en squat en avançant trop les genoux.",
                "Hyper-étendre les lombaires en haut du mouvement."
            ),
            scientificRef = ScientificReference(
                citation = "Contreras et al. (2015) & McGill (2012)",
                journal = "Journal of Applied Biomechanics / JSCR",
                finding = "Le pattern de charnière de hanche charge massivement la chaîne postérieure tout en enseignant la neutralité rachidienne indispensable avant les balistiques.",
                evidenceTag = "EMG Chaîne Post."
            ),
            alternativeIds = listOf("kb_rdl", "kb_swing_two_hand", "kb_single_leg_rdl"),
            lightProgressionId = "kb_single_leg_rdl",
            difficulty = MovementDifficulty.VERY_EASY,
            animationKind = AnimationKind.DEADLIFT
        ),
        Exercise(
            id = "kb_rdl",
            name = "Soulevé de terre roumain (RDL)",
            englishName = "Kettlebell Romanian Deadlift",
            pattern = MovementPattern.HIP_HINGE,
            zones = listOf(BodyZone.LOWER_BODY, BodyZone.BACK_POSTERIOR),
            primaryMuscles = listOf("Ischio-jambiers (Semitendinosus)", "Fessiers"),
            secondaryMuscles = listOf("Érecteurs spinaux", "Grand dorsal"),
            minLevel = FitnessLevel.BEGINNER,
            isUnilateral = false,
            recommendedWeightMinKg = 8,
            recommendedWeightMaxKg = 32,
            defaultReps = 10,
            defaultWorkSeconds = 40,
            defaultRestSeconds = 90,
            setupCues = listOf(
                "Tiens la kettlebell à deux mains devant les cuisses, genoux légèrement déverrouillés (15°).",
                "Poitrine fière, omoplates engagées vers l'arrière et le bas."
            ),
            executionSteps = listOf(
                "Recule lentement les hanches (tempo 3 secondes) en laissant glisser la kettlebell près des tibias.",
                "Stoppe la descente dès que tu sens un fort étirement des ischio-jambiers (dos parfaitement plat).",
                "Contracte les fessiers et les ischios pour revenir debout avec dynamisme."
            ),
            breathingCue = "Inspire durant la descente contrôlée, expire en remontant.",
            commonMistakes = listOf(
                "Laisser la kettlebell s'éloigner des jambes (augmente le bras de levier lombaire).",
                "Descendre trop bas en arrondissant le dos."
            ),
            scientificRef = ScientificReference(
                citation = "Zebis et al. (2013)",
                journal = "British Journal of Sports Medicine (47:1192–1198)",
                finding = "Démontre un recrutement très élevé du semitendinosus (ischio médial), clé pour la force postérieure et la stabilité dynamique du genou (prévention LCA).",
                evidenceTag = "EMG 73–115% MVC"
            ),
            alternativeIds = listOf("kb_deadlift", "kb_single_leg_rdl", "kb_swing_two_hand"),
            lightProgressionId = "kb_single_leg_rdl",
            difficulty = MovementDifficulty.ACCESSIBLE,
            animationKind = AnimationKind.RDL
        ),
        Exercise(
            id = "kb_single_leg_rdl",
            name = "RDL Unilatéral (1 jambe)",
            englishName = "Kettlebell Single Leg RDL",
            pattern = MovementPattern.HIP_HINGE,
            zones = listOf(BodyZone.LOWER_BODY, BodyZone.BACK_POSTERIOR, BodyZone.CORE),
            primaryMuscles = listOf("Ischio-jambiers", "Fessier moyen", "Grand fessier"),
            secondaryMuscles = listOf("Obliques", "Stabilisateurs de cheville et hanche"),
            minLevel = FitnessLevel.INTERMEDIATE,
            isUnilateral = true,
            recommendedWeightMinKg = 6,
            recommendedWeightMaxKg = 24,
            defaultReps = 8,
            defaultWorkSeconds = 35,
            defaultRestSeconds = 75,
            setupCues = listOf(
                "Tiens la kettlebell dans la main opposée à la jambe d'appui (charge controlatérale).",
                "Garde le bassin parfaitement parallèle au sol."
            ),
            executionSteps = listOf(
                "Bascule le buste vers l'avant en tendant la jambe libre dans le prolongement du dos.",
                "Maintiens une légère flexion du genou d'appui et évite toute rotation du bassin.",
                "Reviens en position debout en contractant le fessier de la jambe d'appui."
            ),
            breathingCue = "Inspire en basculant, expire en revenant à la verticale.",
            commonMistakes = listOf(
                "Ouvrir la hanche de la jambe arrière vers le côté.",
                "Aller trop vite et perdre l'équilibre."
            ),
            scientificRef = ScientificReference(
                citation = "Zebis et al. (2013) & McCurdy et al. (2010)",
                journal = "BJSM / JSCR",
                finding = "Combine le fort recrutement des ischios du RDL avec la stabilisation pelvienne du moyen fessier propre aux exercices unilatéraux.",
                evidenceTag = "Stabilité & EMG"
            ),
            alternativeIds = listOf("kb_rdl", "kb_deadlift", "kb_bulgarian_split_squat"),
            heavyFallbackId = "kb_rdl",
            difficulty = MovementDifficulty.TECHNICAL,
            animationKind = AnimationKind.SINGLE_LEG_RDL
        ),
        Exercise(
            id = "kb_swing_two_hand",
            name = "Kettlebell Swing Hardstyle (2 mains)",
            englishName = "Two Hand Kettlebell Swing",
            pattern = MovementPattern.BALLISTIC,
            zones = listOf(BodyZone.FULL_BODY, BodyZone.BACK_POSTERIOR, BodyZone.LOWER_BODY, BodyZone.CORE),
            primaryMuscles = listOf("Grand fessier", "Ischio-jambiers", "Érecteurs spinaux"),
            secondaryMuscles = listOf("Grand droit", "Grand dorsal", "Avant-bras"),
            minLevel = FitnessLevel.BEGINNER,
            isUnilateral = false,
            isBallistic = true,
            recommendedWeightMinKg = 8,
            recommendedWeightMaxKg = 32,
            defaultReps = 15,
            defaultWorkSeconds = 30,
            defaultRestSeconds = 60,
            setupCues = listOf(
                "Place la kettlebell à ~30 cm devant tes pieds (position de hike).",
                "Penche le buste dos plat, bras tendus, incline la poignée vers toi et engage les dorsaux."
            ),
            executionSteps = listOf(
                "Lance la kettlebell haut entre les cuisses (au-dessus des genoux) comme une passe de rugby.",
                "Projette violemment les hanches vers l'avant en contractant fessiers, quadriceps et abdos.",
                "Laisse la kettlebell flotter jusqu'à hauteur de poitrine, bras tendus et relâchés (ne tire pas avec les épaules).",
                "Attends que les avant-bras reviennent au contact des hanches avant de plier à nouveau."
            ),
            breathingCue = "Inspire par le nez dans le backswing, expiration courte et puissante (« tss ! ») au verrouillage des hanches.",
            commonMistakes = listOf(
                "Plier les genoux comme un squat au lieu de faire une charnière de hanche.",
                "Monter la kettlebell avec la force des bras/épaules.",
                "Plier le dos trop tôt avant que les bras n'atteignent les hanches."
            ),
            scientificRef = ScientificReference(
                citation = "McGill & Marshall (2012) ; Lake & Lauder (2012) ; Zebis et al. (2013)",
                journal = "JSCR (26:16–27) / BJSM",
                finding = "Active >75–80 % MVC des fessiers et >50 % MVC des érecteurs avec un cisaillement lombaire favorable ; 6 semaines augmentent le 1RM squat (+9,8 %) et le saut vertical (+19,8 %).",
                evidenceTag = "Gold Standard KB"
            ),
            alternativeIds = listOf("kb_swing_one_arm", "kb_deadlift", "kb_high_pull"),
            lightProgressionId = "kb_swing_one_arm",
            difficulty = MovementDifficulty.ACCESSIBLE,
            animationKind = AnimationKind.SWING_TWO_HAND
        ),
        Exercise(
            id = "kb_swing_one_arm",
            name = "Kettlebell Swing Unilatéral (1 bras)",
            englishName = "One Arm Kettlebell Swing",
            pattern = MovementPattern.BALLISTIC,
            zones = listOf(BodyZone.FULL_BODY, BodyZone.BACK_POSTERIOR, BodyZone.CORE),
            primaryMuscles = listOf("Grand fessier", "Ischio-jambiers", "Obliques & Érecteurs controlatéraux"),
            secondaryMuscles = listOf("Grip / Avant-bras", "Coiffe des rotateurs", "Grand dorsal"),
            minLevel = FitnessLevel.INTERMEDIATE,
            isUnilateral = true,
            isBallistic = true,
            recommendedWeightMinKg = 8,
            recommendedWeightMaxKg = 28,
            defaultReps = 10,
            defaultWorkSeconds = 30,
            defaultRestSeconds = 60,
            setupCues = listOf(
                "Même départ que le swing à 2 mains, mais une seule main saisit la poignée.",
                "Garde les deux épaules alignées à la même hauteur (anti-rotation)."
            ),
            executionSteps = listOf(
                "Effectue un hike puissant entre les cuisses, pouce orienté vers l'arrière.",
                "Extends explosivement les hanches en empêchant le buste de tourner vers le côté chargé.",
                "Le bras libre accompagne le rythme en miroir pour équilibrer le mouvement."
            ),
            breathingCue = "Expiration sèche à chaque verrouillage des hanches.",
            commonMistakes = listOf(
                "Laisser l'épaule du bras chargé partir vers l'avant en haut du swing.",
                "Tourner les hanches au lieu de rester carré."
            ),
            scientificRef = ScientificReference(
                citation = "Andersen et al. (2016)",
                journal = "Journal of Strength and Conditioning Research (30:1196–1204)",
                finding = "Le swing unilatéral génère une activation asymétrique nettement supérieure des érecteurs spinaux controlatéraux pour résister à la rotation du tronc.",
                evidenceTag = "EMG Anti-Rotation"
            ),
            alternativeIds = listOf("kb_swing_two_hand", "kb_clean", "kb_high_pull"),
            heavyFallbackId = "kb_swing_two_hand",
            difficulty = MovementDifficulty.TECHNICAL,
            animationKind = AnimationKind.SWING_ONE_ARM
        ),
        Exercise(
            id = "kb_clean",
            name = "Kettlebell Clean (Épaulé)",
            englishName = "Kettlebell Clean",
            pattern = MovementPattern.BALLISTIC,
            zones = listOf(BodyZone.FULL_BODY, BodyZone.BACK_POSTERIOR, BodyZone.UPPER_BODY),
            primaryMuscles = listOf("Fessiers", "Ischio-jambiers", "Trapèzes & Dorsaux"),
            secondaryMuscles = listOf("Biceps", "Avant-bras", "Core"),
            minLevel = FitnessLevel.INTERMEDIATE,
            isUnilateral = true,
            isBallistic = true,
            recommendedWeightMinKg = 8,
            recommendedWeightMaxKg = 28,
            defaultReps = 8,
            defaultWorkSeconds = 30,
            defaultRestSeconds = 75,
            setupCues = listOf(
                "Position de départ identique au swing 1 bras, coude proche des côtes."
            ),
            executionSteps = listOf(
                "Amorce un backswing court puis propulse les hanches.",
                "Tire le coude vers l'arrière et garde la kettlebell très proche du corps (« zip-up »).",
                "Glisse la main autour de la poignée pour réceptionner doucement la boule en position Rack contre l'avant-bras, poignet droit."
            ),
            breathingCue = "Expire nettement lors de la réception gainée en position Rack.",
            commonMistakes = listOf(
                "Laisser la kettlebell basculer et frapper violemment l'avant-bras.",
                "Envoyer la boule trop loin devant soi comme un swing avant de la ramener."
            ),
            scientificRef = ScientificReference(
                citation = "Manocchia et al. (2013) & Lake & Lauder (2012)",
                journal = "JSCR",
                finding = "Les mouvements balistiques kettlebell transfèrent directement vers la puissance explosive et l'endurance musculaire tout en préparant la position Rack pour les presses et squats.",
                evidenceTag = "Puissance & Transfert"
            ),
            alternativeIds = listOf("kb_high_pull", "kb_swing_one_arm", "kb_swing_two_hand"),
            heavyFallbackId = "kb_swing_two_hand",
            difficulty = MovementDifficulty.TECHNICAL,
            animationKind = AnimationKind.CLEAN
        ),
        Exercise(
            id = "kb_snatch",
            name = "Kettlebell Snatch (Arraché)",
            englishName = "Kettlebell Snatch",
            pattern = MovementPattern.BALLISTIC,
            zones = listOf(BodyZone.FULL_BODY, BodyZone.BACK_POSTERIOR, BodyZone.UPPER_BODY),
            primaryMuscles = listOf("Chaîne postérieure complète", "Épaules", "Trapèzes"),
            secondaryMuscles = listOf("Core", "Grip", "Système cardio-respiratoire"),
            minLevel = FitnessLevel.ADVANCED,
            isUnilateral = true,
            isBallistic = true,
            recommendedWeightMinKg = 8,
            recommendedWeightMaxKg = 24,
            defaultReps = 8,
            defaultWorkSeconds = 15,
            defaultRestSeconds = 60,
            setupCues = listOf(
                "Maîtrise préalable obligatoire du Swing 1 bras, du High Pull et de l'Overhead Press."
            ),
            executionSteps = listOf(
                "Lance un swing 1 bras explosif suivi d'un tirage haut proche du corps.",
                "À hauteur d'épaule, « perce le plafond » avec le poing pour que la boule tourne en douceur autour du poignet.",
                "Verrouille bras tendu à la verticale, biceps près de l'oreille, tronc gainé.",
                "Laisse tomber vers l'avant en amortissant directement dans le backswing."
            ),
            breathingCue = "Expiration explosive au verrouillage au-dessus de la tête.",
            commonMistakes = listOf(
                "Claquer la kettlebell sur l'avant-bras faute de « punch through » au sommet.",
                "Cambrer le bas du dos lors du verrouillage overhead."
            ),
            scientificRef = ScientificReference(
                citation = "Falatic et al. (2015) & McGill & Marshall (2012)",
                journal = "JSCR (29:1943–1947)",
                finding = "Un protocole d'intervalles 15s:15s au Kettlebell Snatch (20 min, 3×/sem.) augmente le VO2max de ~6 % en seulement 4 semaines.",
                evidenceTag = "+6 % VO2max"
            ),
            alternativeIds = listOf("kb_high_pull", "kb_swing_one_arm", "kb_clean"),
            heavyFallbackId = "kb_high_pull",
            difficulty = MovementDifficulty.EXPERT,
            animationKind = AnimationKind.SNATCH
        ),

        // ==================== SQUATS & LOWER BODY ====================
        Exercise(
            id = "kb_goblet_squat",
            name = "Goblet Squat",
            englishName = "Kettlebell Goblet Squat",
            pattern = MovementPattern.SQUAT,
            zones = listOf(BodyZone.FULL_BODY, BodyZone.LOWER_BODY, BodyZone.CORE),
            primaryMuscles = listOf("Quadriceps", "Grand fessier"),
            secondaryMuscles = listOf("Core antérieur", "Haut du dos", "Adducteurs"),
            minLevel = FitnessLevel.BEGINNER,
            isUnilateral = false,
            recommendedWeightMinKg = 6,
            recommendedWeightMaxKg = 32,
            defaultReps = 10,
            defaultWorkSeconds = 40,
            defaultRestSeconds = 90,
            setupCues = listOf(
                "Tiens la kettlebell par les cornes contre le sternum, coudes serrés vers le bas.",
                "Pieds légèrement plus larges que les épaules, pointes ouvertes à ~15–20°."
            ),
            executionSteps = listOf(
                "Descends entre tes hanches en gardant le buste droit grâce au contrepoids de la kettlebell.",
                "Frôle l'intérieur des genoux avec les coudes en bas du squat (cuisses parallèles ou plus bas).",
                "Pousse fort sur tout le pied pour remonter et contracter les fessiers en haut."
            ),
            breathingCue = "Inspire profondément en descendant, expire en remontant sur la fin de l'effort.",
            commonMistakes = listOf(
                "Décoller les talons du sol.",
                "Laisser les genoux rentrer vers l'intérieur (valgus).",
                "Tenir la kettlebell trop loin du torse."
            ),
            scientificRef = ScientificReference(
                citation = "Contreras et al. (2015) & Schoenfeld (2010)",
                journal = "Journal of Strength and Conditioning Research",
                finding = "La charge antérieure réduit le cisaillement rachidien, favorise un buste vertical et maximise la profondeur de flexion de hanche/genou pour les quadriceps et fessiers.",
                evidenceTag = "Hypertrophie & Mobilité"
            ),
            alternativeIds = listOf("kb_rack_squat", "kb_reverse_lunge", "kb_bulgarian_split_squat"),
            lightProgressionId = "kb_bulgarian_split_squat",
            difficulty = MovementDifficulty.VERY_EASY,
            animationKind = AnimationKind.GOBLET_SQUAT
        ),
        Exercise(
            id = "kb_rack_squat",
            name = "Squat en Rack Unilatéral",
            englishName = "Single Arm Kettlebell Front Rack Squat",
            pattern = MovementPattern.SQUAT,
            zones = listOf(BodyZone.FULL_BODY, BodyZone.LOWER_BODY, BodyZone.CORE),
            primaryMuscles = listOf("Quadriceps", "Fessiers", "Obliques (anti-flexion latérale)"),
            secondaryMuscles = listOf("Érecteurs spinaux", "Deltoïde antérieur"),
            minLevel = FitnessLevel.INTERMEDIATE,
            isUnilateral = true,
            recommendedWeightMinKg = 8,
            recommendedWeightMaxKg = 28,
            defaultReps = 8,
            defaultWorkSeconds = 35,
            defaultRestSeconds = 90,
            setupCues = listOf(
                "Amène la kettlebell en position Rack d'un seul côté : poignet droit, poing sous le menton, coude plaqué au torse.",
                "Bras libre tendu sur le côté pour créer de la tension."
            ),
            executionSteps = listOf(
                "Descends en squat profond en résistant à l'inclinaison latérale causée par la charge asymétrique.",
                "Garde les deux hanches au même niveau durant toute la montée et la descente.",
                "Remonte puissamment en poussant le sol."
            ),
            breathingCue = "Inspire et verrouille la sangle abdominale avant de descendre, expire à la remontée.",
            commonMistakes = listOf(
                "Pencher le buste vers le côté chargé.",
                "Casser le poignet vers l'arrière en position Rack."
            ),
            scientificRef = ScientificReference(
                citation = "McGill & Marshall (2012) & Andersen et al. (2016)",
                journal = "JSCR",
                finding = "Le chargement asymétrique en rack combine la sollicitation des membres inférieurs avec une co-contraction intense des obliques et du carré des lombes.",
                evidenceTag = "Squat + Core Asymétrique"
            ),
            alternativeIds = listOf("kb_goblet_squat", "kb_bulgarian_split_squat", "kb_reverse_lunge"),
            heavyFallbackId = "kb_goblet_squat",
            difficulty = MovementDifficulty.TECHNICAL,
            animationKind = AnimationKind.RACK_SQUAT
        ),
        Exercise(
            id = "kb_reverse_lunge",
            name = "Fente arrière Kettlebell",
            englishName = "Kettlebell Reverse Lunge",
            pattern = MovementPattern.SQUAT,
            zones = listOf(BodyZone.LOWER_BODY, BodyZone.FULL_BODY),
            primaryMuscles = listOf("Quadriceps", "Grand fessier", "Moyen fessier"),
            secondaryMuscles = listOf("Ischio-jambiers", "Core"),
            minLevel = FitnessLevel.BEGINNER,
            isUnilateral = true,
            recommendedWeightMinKg = 6,
            recommendedWeightMaxKg = 24,
            defaultReps = 8,
            defaultWorkSeconds = 35,
            defaultRestSeconds = 75,
            setupCues = listOf(
                "Tiens la kettlebell en Goblet contre la poitrine (ou en Rack côté opposé à la jambe avant)."
            ),
            executionSteps = listOf(
                "Fais un grand pas contrôlé vers l'arrière et descends le genou arrière près du sol.",
                "Garde le tibia avant presque vertical et le poids sur le milieu du pied avant.",
                "Pousse sur la jambe avant pour revenir debout."
            ),
            breathingCue = "Inspire en reculant, expire en repoussant le sol.",
            commonMistakes = listOf(
                "Pas trop court qui surcharge l'avant du genou.",
                "Basculer le buste excessivement vers l'avant."
            ),
            scientificRef = ScientificReference(
                citation = "McCurdy et al. (2010)",
                journal = "Journal of Strength and Conditioning Research",
                finding = "Les mouvements fendus unilatéraux génèrent une activation supérieure du moyen fessier et des ischios tout en réduisant le stress articulaire antérieur du genou par rapport aux fentes avant.",
                evidenceTag = "EMG Fessier & Genou"
            ),
            alternativeIds = listOf("kb_goblet_squat", "kb_bulgarian_split_squat", "kb_cossack_squat"),
            difficulty = MovementDifficulty.ACCESSIBLE,
            animationKind = AnimationKind.REVERSE_LUNGE
        ),
        Exercise(
            id = "kb_bulgarian_split_squat",
            name = "Squat Bulgare (Split Squat)",
            englishName = "Kettlebell Bulgarian Split Squat",
            pattern = MovementPattern.SQUAT,
            zones = listOf(BodyZone.LOWER_BODY, BodyZone.BACK_POSTERIOR),
            primaryMuscles = listOf("Quadriceps", "Grand fessier", "Moyen fessier"),
            secondaryMuscles = listOf("Ischio-jambiers", "Obliques"),
            minLevel = FitnessLevel.INTERMEDIATE,
            isUnilateral = true,
            recommendedWeightMinKg = 6,
            recommendedWeightMaxKg = 24,
            defaultReps = 8,
            defaultWorkSeconds = 35,
            defaultRestSeconds = 90,
            setupCues = listOf(
                "Pose le cou-de-pied arrière sur un banc/chaise stable (~40 cm).",
                "Tiens la kettlebell dans la main opposée à la jambe avant (ou en Goblet)."
            ),
            executionSteps = listOf(
                "Descends verticalement en contrôlant le genou avant aligné avec les orteils.",
                "Légère inclinaison du buste (~10°) pour maximiser l'étirement du fessier.",
                "Pousse vigoureusement sur le pied avant pour remonter."
            ),
            breathingCue = "Inspire à la descente, expire en remontant.",
            commonMistakes = listOf(
                "Pousser avec la jambe arrière au lieu de charger la jambe avant.",
                "Se placer trop près ou trop loin du support."
            ),
            scientificRef = ScientificReference(
                citation = "McCurdy et al. (2010)",
                journal = "Journal of Strength and Conditioning Research (24:2291–2298)",
                finding = "Recrute statistiquement plus le moyen fessier et les ischio-jambiers que le squat bilatéral à intensité relative égale — idéal pour surcharger les jambes avec une seule kettlebell.",
                evidenceTag = "Max ROI Unilatéral"
            ),
            alternativeIds = listOf("kb_reverse_lunge", "kb_rack_squat", "kb_goblet_squat"),
            heavyFallbackId = "kb_reverse_lunge",
            difficulty = MovementDifficulty.TECHNICAL,
            animationKind = AnimationKind.BULGARIAN_SPLIT_SQUAT
        ),
        Exercise(
            id = "kb_cossack_squat",
            name = "Cossack Squat (Squat latéral)",
            englishName = "Kettlebell Cossack Squat",
            pattern = MovementPattern.SQUAT,
            zones = listOf(BodyZone.LOWER_BODY, BodyZone.CORE),
            primaryMuscles = listOf("Quadriceps", "Adducteurs", "Fessiers"),
            secondaryMuscles = listOf("Mobilité de hanche et cheville", "Core"),
            minLevel = FitnessLevel.INTERMEDIATE,
            isUnilateral = true,
            recommendedWeightMinKg = 4,
            recommendedWeightMaxKg = 20,
            defaultReps = 6,
            defaultWorkSeconds = 35,
            defaultRestSeconds = 75,
            setupCues = listOf(
                "Écarte largement les pieds (environ 2× largeur d'épaules), kettlebell en Goblet devant le torse."
            ),
            executionSteps = listOf(
                "Transfère le poids vers une jambe en fléchissant le genou jusqu'à descendre bas.",
                "L'autre jambe reste tendue, talon au sol et pointe de pied relevée vers le plafond.",
                "Remonte puissamment pour basculer de l'autre côté."
            ),
            breathingCue = "Inspire en descendant latéralement, expire en remontant.",
            commonMistakes = listOf(
                "Décoller le talon de la jambe fléchie.",
                "Laisser le buste s'effondrer vers le sol."
            ),
            scientificRef = ScientificReference(
                citation = "Meigh et al. (2019) & NSCA Multi-Planar Guidelines",
                journal = "BMC Sports Science, Medicine and Rehabilitation",
                finding = "Renforce le plan frontal (adducteurs et moyen fessier) souvent négligé tout en développant l'amplitude articulaire sous charge.",
                evidenceTag = "Force Plan Frontal"
            ),
            alternativeIds = listOf("kb_reverse_lunge", "kb_goblet_squat", "kb_bulgarian_split_squat"),
            heavyFallbackId = "kb_goblet_squat",
            difficulty = MovementDifficulty.TECHNICAL,
            animationKind = AnimationKind.COSSACK_SQUAT
        ),

        // ==================== PUSH ====================
        Exercise(
            id = "kb_overhead_press",
            name = "Développé Militaire Strict (1 bras)",
            englishName = "Single Arm Kettlebell Overhead Press",
            pattern = MovementPattern.PUSH,
            zones = listOf(BodyZone.UPPER_BODY, BodyZone.FULL_BODY, BodyZone.CORE),
            primaryMuscles = listOf("Deltoïdes", "Triceps", "Trapèze supérieur & inférieur"),
            secondaryMuscles = listOf("Coiffe des rotateurs", "Obliques", "Grand dorsal"),
            minLevel = FitnessLevel.BEGINNER,
            isUnilateral = true,
            recommendedWeightMinKg = 6,
            recommendedWeightMaxKg = 24,
            defaultReps = 6,
            defaultWorkSeconds = 35,
            defaultRestSeconds = 120,
            setupCues = listOf(
                "Position Rack propre : boule reposant sur l'avant-bras, poignet droit, coude près des côtes.",
                "Contracte fessiers, quadriceps et abdos pour créer une base rigide."
            ),
            executionSteps = listOf(
                "Ouvre légèrement le coude (~45°) et pousse la kettlebell verticalement au-dessus de l'épaule.",
                "Verrouille complètement le coude en haut, biceps proche de l'oreille, épaule abaissée.",
                "Redescends activement (« tire » la charge vers la position Rack) sous contrôle."
            ),
            breathingCue = "Inspire en position Rack, expire fermement en poussant au-dessus de la tête.",
            commonMistakes = listOf(
                "Cambrer le bas du dos pour compenser un manque de force.",
                "Casser le poignet vers l'arrière.",
                "Donner un élan avec les jambes (ce qui en fait un Push Press)."
            ),
            scientificRef = ScientificReference(
                citation = "Schoenfeld et al. (2016) & EMG Shoulder Studies (2025)",
                journal = "JSCR / Frontiers in Sports",
                finding = "Le centre de masse déporté de la kettlebell recrute fortement la coiffe des rotateurs et les stabilisateurs scapulaires ; les repos longs (90–150s) maximisent les gains de force.",
                evidenceTag = "Force Épaules & Stabilité"
            ),
            alternativeIds = listOf("kb_push_press", "kb_floor_press", "kb_bottoms_up_press"),
            heavyFallbackId = "kb_push_press",
            lightProgressionId = "kb_bottoms_up_press",
            difficulty = MovementDifficulty.TECHNICAL,
            animationKind = AnimationKind.OVERHEAD_PRESS
        ),
        Exercise(
            id = "kb_push_press",
            name = "Push Press Kettlebell (1 bras)",
            englishName = "Kettlebell Push Press",
            pattern = MovementPattern.PUSH,
            zones = listOf(BodyZone.UPPER_BODY, BodyZone.FULL_BODY),
            primaryMuscles = listOf("Deltoïdes", "Triceps", "Quadriceps (impulsion)"),
            secondaryMuscles = listOf("Fessiers", "Core", "Trapèzes"),
            minLevel = FitnessLevel.BEGINNER,
            isUnilateral = true,
            isBallistic = true,
            recommendedWeightMinKg = 8,
            recommendedWeightMaxKg = 28,
            defaultReps = 8,
            defaultWorkSeconds = 35,
            defaultRestSeconds = 90,
            setupCues = listOf(
                "Position Rack ferme, pieds largeur d'épaules."
            ),
            executionSteps = listOf(
                "Effectue une courte flexion verticale des genoux (« dip » de 10–15 cm, buste droit).",
                "Étends explosivement les jambes et transmets l'élan dans le bras pour verrouiller la charge au-dessus de la tête.",
                "Redescends lentement (phase excentrique de 2–3s) pour développer la force stricte."
            ),
            breathingCue = "Inspire sur le dip, expire explosivement à la poussée.",
            commonMistakes = listOf(
                "Pencher le buste vers l'avant pendant la flexion des genoux.",
                "Laisser tomber la kettlebell trop vite à la descente."
            ),
            scientificRef = ScientificReference(
                citation = "Lake & Lauder (2012) & Manocchia et al. (2013)",
                journal = "JSCR",
                finding = "Permet de manipuler une charge supérieure au strict press en surchargeant la phase excentrique et la puissance de la chaîne cinétique jambes-tronc-épaules.",
                evidenceTag = "Surcharge Excentrique"
            ),
            alternativeIds = listOf("kb_overhead_press", "kb_floor_press", "kb_halo"),
            difficulty = MovementDifficulty.TECHNICAL,
            animationKind = AnimationKind.PUSH_PRESS
        ),
        Exercise(
            id = "kb_bottoms_up_press",
            name = "Bottoms-Up Press (Boule en haut)",
            englishName = "Kettlebell Bottoms Up Press",
            pattern = MovementPattern.PUSH,
            zones = listOf(BodyZone.UPPER_BODY, BodyZone.CORE),
            primaryMuscles = listOf("Coiffe des rotateurs (Infra-épineux)", "Deltoïdes", "Trapèzes"),
            secondaryMuscles = listOf("Avant-bras / Grip", "Biceps", "Core"),
            minLevel = FitnessLevel.INTERMEDIATE,
            isUnilateral = true,
            recommendedWeightMinKg = 4,
            recommendedWeightMaxKg = 16,
            defaultReps = 6,
            defaultWorkSeconds = 30,
            defaultRestSeconds = 90,
            setupCues = listOf(
                "Saisis fermement la poignée, boule orientée vers le plafond en équilibre au-dessus du poignet.",
                "Écrase la poignée pour activer l'irradiation musculaire."
            ),
            executionSteps = listOf(
                "Maintiens le poignet strictement droit et aligné sous le coude.",
                "Pousse lentement vers le haut en stabilisant la boule renversée.",
                "Redescends sous contrôle total jusqu'à hauteur d'épaule."
            ),
            breathingCue = "Respiration contrôlée et gainage constant tout au long du trajet.",
            commonMistakes = listOf(
                "Prendre une kettlebell trop lourde au début.",
                "Relâcher la force de préhension (la boule bascule immédiatement)."
            ),
            scientificRef = ScientificReference(
                citation = "EMG Shoulder Co-Activation Studies (2025) & McGill & Marshall (2012)",
                journal = "Frontiers in Sports / JSCR",
                finding = "Le format Bottoms-Up augmente significativement l'activité EMG de l'infra-épineux, des trapèzes supérieur/inférieur et du grip via l'irradiation neuromusculaire — parfait avec une kettlebell légère.",
                evidenceTag = "Max Coiffe & Grip"
            ),
            alternativeIds = listOf("kb_overhead_press", "kb_halo", "kb_floor_press"),
            heavyFallbackId = "kb_overhead_press",
            difficulty = MovementDifficulty.EXPERT,
            animationKind = AnimationKind.BOTTOMS_UP_PRESS
        ),
        Exercise(
            id = "kb_floor_press",
            name = "Développé au sol (Floor Press 1 bras)",
            englishName = "Single Arm Kettlebell Floor Press",
            pattern = MovementPattern.PUSH,
            zones = listOf(BodyZone.UPPER_BODY, BodyZone.CORE),
            primaryMuscles = listOf("Pectoraux", "Triceps", "Deltoïde antérieur"),
            secondaryMuscles = listOf("Obliques (anti-rotation)", "Stabilisateurs d'épaule"),
            minLevel = FitnessLevel.BEGINNER,
            isUnilateral = true,
            recommendedWeightMinKg = 8,
            recommendedWeightMaxKg = 32,
            defaultReps = 8,
            defaultWorkSeconds = 40,
            defaultRestSeconds = 90,
            setupCues = listOf(
                "Allonge-toi sur le dos, genoux fléchis pieds au sol (sécurité : roule sur le côté pour prendre/poser la kettlebell à 2 mains).",
                "Coude à 45° du buste, poignet neutre."
            ),
            executionSteps = listOf(
                "Pousse la kettlebell vers le plafond jusqu'au verrouillage complet du coude.",
                "Garde les deux omoplates collées au sol (empêche le buste de vriller).",
                "Redescends lentement jusqu'à poser doucement le triceps au sol 1 seconde avant la rep suivante."
            ),
            breathingCue = "Inspire en descendant, expire en poussant.",
            commonMistakes = listOf(
                "Écarter le coude à 90° (stress inutile sur l'épaule).",
                "Rebondir le coude sur le sol."
            ),
            scientificRef = ScientificReference(
                citation = "Schoenfeld et al. (2016) & NSCA Horizontal Press Biomechanics",
                journal = "JSCR",
                finding = "Complète la poussée verticale par une poussée horizontale sécuritaire pour l'épaule (amplitude protégée par le sol) tout en sollicitant le tronc en anti-rotation.",
                evidenceTag = "Pecs & Triceps Safe"
            ),
            alternativeIds = listOf("kb_overhead_press", "kb_push_press", "kb_halo"),
            difficulty = MovementDifficulty.ACCESSIBLE,
            animationKind = AnimationKind.FLOOR_PRESS
        ),
        Exercise(
            id = "kb_halo",
            name = "Kettlebell Halo (À genoux ou debout)",
            englishName = "Kettlebell Halo",
            pattern = MovementPattern.PUSH,
            zones = listOf(BodyZone.UPPER_BODY, BodyZone.CORE),
            primaryMuscles = listOf("Deltoïdes", "Coiffe des rotateurs", "Triceps"),
            secondaryMuscles = listOf("Core", "Mobilité thoracique et scapulaire"),
            minLevel = FitnessLevel.BEGINNER,
            isUnilateral = false,
            recommendedWeightMinKg = 4,
            recommendedWeightMaxKg = 16,
            defaultReps = 8,
            defaultWorkSeconds = 35,
            defaultRestSeconds = 60,
            setupCues = listOf(
                "Tiens la kettlebell à l'envers par les cornes devant le visage (boule vers le haut).",
                "Debout ou à genoux, fessiers et abdos serrés."
            ),
            executionSteps = listOf(
                "Trace lentement un cercle serré autour de ta tête (oreille → nuque → autre oreille → devant).",
                "Garde la tête et la cage thoracique totalement immobiles.",
                "Alterne sens horaire et antihoraire à chaque répétition."
            ),
            breathingCue = "Respiration fluide et régulière, sans bloquer.",
            commonMistakes = listOf(
                "Bouger la tête pour contourner la kettlebell.",
                "Cambrer le bas du dos lorsque la charge passe derrière la nuque."
            ),
            scientificRef = ScientificReference(
                citation = "Jay et al. (2011) & Meigh et al. (2019)",
                journal = "Scand J Work Environ Health / BMC Sports Sci.",
                finding = "Renforce l'ensemble de la ceinture scapulaire sur 360° et améliore la santé et la mobilité d'épaule, réduisant les douleurs cervicales et scapulaires.",
                evidenceTag = "Santé Épaules 360°"
            ),
            alternativeIds = listOf("kb_bottoms_up_press", "kb_overhead_press", "kb_floor_press"),
            heavyFallbackId = "kb_floor_press",
            difficulty = MovementDifficulty.VERY_EASY,
            animationKind = AnimationKind.HALO
        ),

        // ==================== PULL ====================
        Exercise(
            id = "kb_single_arm_row",
            name = "Rowing Bûcheron (1 bras)",
            englishName = "Single Arm Kettlebell Row",
            pattern = MovementPattern.PULL,
            zones = listOf(BodyZone.UPPER_BODY, BodyZone.BACK_POSTERIOR, BodyZone.FULL_BODY),
            primaryMuscles = listOf("Grand dorsal", "Trapèzes moyen & inférieur", "Rhomboïdes"),
            secondaryMuscles = listOf("Biceps", "Deltoïde postérieur", "Érecteurs spinaux"),
            minLevel = FitnessLevel.BEGINNER,
            isUnilateral = true,
            recommendedWeightMinKg = 8,
            recommendedWeightMaxKg = 32,
            defaultReps = 10,
            defaultWorkSeconds = 40,
            defaultRestSeconds = 75,
            setupCues = listOf(
                "Position fente décalée (staggered stance) : avant-bras libre posé sur la cuisse avant.",
                "Dos parfaitement plat et quasi parallèle au sol."
            ),
            executionSteps = listOf(
                "Tire la kettlebell vers ta hanche (et non vers la poitrine) en serrant l'omoplate.",
                "Marque une pause d'1 seconde en haut pour maximiser le recrutement dorsal.",
                "Redescends lentement jusqu'à l'extension complète du bras sans vriller les épaules."
            ),
            breathingCue = "Expire en tirant la charge vers la hanche, inspire en contrôlant la descente.",
            commonMistakes = listOf(
                "Hausser l'épaule vers l'oreille.",
                "Donner un à-coup du dos pour soulever la charge."
            ),
            scientificRef = ScientificReference(
                citation = "EMG Rowing Comparisons (2025) & McGill Spine Studies",
                journal = "Frontiers in Sports / JSCR",
                finding = "Le rowing libre à la kettlebell génère un recrutement supérieur des trapèzes moyen et inférieur comparé aux bandes élastiques, tout en renforçant le gainage anti-rotationnel.",
                evidenceTag = "EMG Dos & Scapula"
            ),
            alternativeIds = listOf("kb_gorilla_row", "kb_high_pull"),
            difficulty = MovementDifficulty.ACCESSIBLE,
            animationKind = AnimationKind.SINGLE_ARM_ROW
        ),
        Exercise(
            id = "kb_gorilla_row",
            name = "Rowing Alterné en Charnière (Gorilla Row)",
            englishName = "Single Kettlebell Gorilla Row",
            pattern = MovementPattern.PULL,
            zones = listOf(BodyZone.BACK_POSTERIOR, BodyZone.UPPER_BODY, BodyZone.CORE),
            primaryMuscles = listOf("Grand dorsal", "Rhomboïdes", "Érecteurs spinaux"),
            secondaryMuscles = listOf("Ischio-jambiers (isométrie)", "Biceps", "Obliques"),
            minLevel = FitnessLevel.INTERMEDIATE,
            isUnilateral = true,
            recommendedWeightMinKg = 12,
            recommendedWeightMaxKg = 32,
            defaultReps = 10,
            defaultWorkSeconds = 40,
            defaultRestSeconds = 90,
            setupCues = listOf(
                "Pieds plus larges que les épaules, kettlebell posée au sol au centre.",
                "Descends en charnière de hanche solide, dos droit et hanches reculées."
            ),
            executionSteps = listOf(
                "Tire puissamment la kettlebell vers la hanche avec un bras puis repose-la proprement au sol.",
                "Change de main au sol (ou enchaîne les reps par côté) sans jamais perdre la tension du bas du dos."
            ),
            breathingCue = "Expire sur chaque tirage, maintiens le gainage abdominal constant.",
            commonMistakes = listOf(
                "Arrondir le dos en fin de série par fatigue.",
                "Se relever à chaque répétition."
            ),
            scientificRef = ScientificReference(
                citation = "McGill (2012) & Jay et al. (2011)",
                journal = "JSCR / Scand J Work Environ Health",
                finding = "Associe le tirage horizontal de force à un maintien isométrique prolongé de la chaîne postérieure, développant endurance lombaire et posture.",
                evidenceTag = "Tirage + Endurance Dos"
            ),
            alternativeIds = listOf("kb_single_arm_row", "kb_high_pull"),
            heavyFallbackId = "kb_single_arm_row",
            difficulty = MovementDifficulty.TECHNICAL,
            animationKind = AnimationKind.GORILLA_ROW
        ),
        Exercise(
            id = "kb_high_pull",
            name = "Kettlebell High Pull (Tirage Haut)",
            englishName = "Kettlebell High Pull",
            pattern = MovementPattern.PULL,
            zones = listOf(BodyZone.FULL_BODY, BodyZone.BACK_POSTERIOR, BodyZone.UPPER_BODY),
            primaryMuscles = listOf("Fessiers", "Trapèzes", "Deltoïde postérieur & latéral"),
            secondaryMuscles = listOf("Ischio-jambiers", "Grand dorsal", "Avant-bras"),
            minLevel = FitnessLevel.INTERMEDIATE,
            isUnilateral = true,
            isBallistic = true,
            recommendedWeightMinKg = 8,
            recommendedWeightMaxKg = 24,
            defaultReps = 10,
            defaultWorkSeconds = 30,
            defaultRestSeconds = 60,
            setupCues = listOf(
                "Départ identique au Swing 1 bras."
            ),
            executionSteps = listOf(
                "Amorce une extension explosive des hanches comme pour un swing.",
                "À hauteur du nombril, tire le coude droit vers l'arrière (comme pour démarrer une tondeuse) afin d'amener la kettlebell à hauteur de clavicule.",
                "Repousse la kettlebell vers l'avant pour enchaîner fluidement dans le backswing."
            ),
            breathingCue = "Expiration dynamique au sommet du tirage.",
            commonMistakes = listOf(
                "Tirer le coude vers le plafond (stress d'épaule) au lieu de tirer vers l'arrière.",
                "Oublier de pousser avec les hanches en premier."
            ),
            scientificRef = ScientificReference(
                citation = "Lake & Lauder (2012) & Manocchia et al. (2013)",
                journal = "JSCR",
                finding = "Pont idéal entre le Swing et le Snatch : combine haute vitesse de production de force (RFD) des hanches et tirage explosif du haut du dos.",
                evidenceTag = "Puissance Tirage"
            ),
            alternativeIds = listOf("kb_clean", "kb_swing_one_arm", "kb_single_arm_row"),
            heavyFallbackId = "kb_single_arm_row",
            difficulty = MovementDifficulty.TECHNICAL,
            animationKind = AnimationKind.HIGH_PULL
        ),

        // ==================== CORE, STABILITY & CARRIES ====================
        Exercise(
            id = "kb_half_tgu",
            name = "Demi Turkish Get-Up (Initiation)",
            englishName = "Half Turkish Get Up",
            pattern = MovementPattern.CARRY_CORE,
            zones = listOf(BodyZone.FULL_BODY, BodyZone.CORE, BodyZone.UPPER_BODY),
            primaryMuscles = listOf("Coiffe des rotateurs", "Obliques", "Fessiers"),
            secondaryMuscles = listOf("Grand droit", "Grand dorsal", "Triceps"),
            minLevel = FitnessLevel.BEGINNER,
            isUnilateral = true,
            recommendedWeightMinKg = 4,
            recommendedWeightMaxKg = 16,
            defaultReps = 4,
            defaultWorkSeconds = 40,
            defaultRestSeconds = 75,
            setupCues = listOf(
                "Allongé sur le dos, jambe du côté chargé fléchie (pied au sol), autre jambe tendue à 45°.",
                "Presse la kettlebell bras tendu vers le plafond à deux mains puis garde le regard fixé dessus."
            ),
            executionSteps = listOf(
                "Roule sur l'avant-bras opposé en poussant dans le pied au sol (ne fais pas un crunch droit).",
                "Monte sur la main libre, poitrine ouverte.",
                "Lève les hanches en pont haut en contractant fort les fessiers, puis redescends étape par étape dans l'ordre inverse."
            ),
            breathingCue = "Respire calmement à chaque étape stabilisée, expire sur les transitions.",
            commonMistakes = listOf(
                "Quitter la kettlebell des yeux.",
                "Plier le coude du bras porteur ou décoller le pied de la jambe tendue."
            ),
            scientificRef = ScientificReference(
                citation = "St-Onge, Howarth et al. (2019)",
                journal = "Journal of Bodywork and Movement Therapies",
                finding = "Identifie les phases 2 (passage sur coude) et 5 (pont haut) comme les pics d'activation EMG de l'épaule et des obliques — exactement ce que cible le Demi-TGU en toute sécurité.",
                evidenceTag = "Pic EMG Stabilité"
            ),
            alternativeIds = listOf("kb_turkish_get_up", "kb_plank_pull_through", "kb_dead_bug"),
            lightProgressionId = "kb_turkish_get_up",
            difficulty = MovementDifficulty.ACCESSIBLE,
            animationKind = AnimationKind.HALF_TGU
        ),
        Exercise(
            id = "kb_turkish_get_up",
            name = "Turkish Get-Up Complet (TGU)",
            englishName = "Kettlebell Turkish Get Up",
            pattern = MovementPattern.CARRY_CORE,
            zones = listOf(BodyZone.FULL_BODY, BodyZone.CORE, BodyZone.UPPER_BODY),
            primaryMuscles = listOf("Épaules & Coiffe", "Core complet", "Fessiers & Jambes"),
            secondaryMuscles = listOf("Stabilisateurs rachidiens", "Hanches", "Grip"),
            minLevel = FitnessLevel.INTERMEDIATE,
            isUnilateral = true,
            recommendedWeightMinKg = 6,
            recommendedWeightMaxKg = 24,
            defaultReps = 3,
            defaultWorkSeconds = 45,
            defaultRestSeconds = 90,
            setupCues = listOf(
                "Départ au sol identique au Demi-TGU, bras tendu verrouillé vers le plafond, regard sur la kettlebell."
            ),
            executionSteps = listOf(
                "1. Roule sur le coude puis sur la main libre.",
                "2. Lève le bassin et passe la jambe tendue en arrière pour poser le genou sous la hanche (fente basse).",
                "3. Redresse le buste à la verticale puis lève-toi complètement en fente.",
                "4. Redescends lentement en inversant exactement chaque étape jusqu'au sol."
            ),
            breathingCue = "Respiration abdominale contrôlée sur chaque transition lente.",
            commonMistakes = listOf(
                "Se précipiter au lieu de marquer 1 seconde de contrôle à chaque étape.",
                "Laisser le bras porteur s'écarter de la verticale."
            ),
            scientificRef = ScientificReference(
                citation = "St-Onge, Howarth et al. (2019)",
                journal = "Journal of Bodywork and Movement Therapies",
                finding = "Démontre une activation multi-planaire exceptionnelle de la coiffe des rotateurs, des obliques et des fessiers aussi bien à la montée qu'à la descente contrôlée.",
                evidenceTag = "Full Body Multi-Planaire"
            ),
            alternativeIds = listOf("kb_half_tgu", "kb_suitcase_carry", "kb_rack_carry"),
            heavyFallbackId = "kb_half_tgu",
            difficulty = MovementDifficulty.EXPERT,
            animationKind = AnimationKind.TURKISH_GET_UP
        ),
        Exercise(
            id = "kb_suitcase_carry",
            name = "Marche du Fermier Unilatérale (Suitcase Carry)",
            englishName = "Kettlebell Suitcase Carry",
            pattern = MovementPattern.CARRY_CORE,
            zones = listOf(BodyZone.CORE, BodyZone.FULL_BODY, BodyZone.BACK_POSTERIOR),
            primaryMuscles = listOf("Carré des lombes (QL)", "Obliques", "Grip / Avant-bras"),
            secondaryMuscles = listOf("Trapèzes", "Moyen fessier", "Érecteurs spinaux"),
            minLevel = FitnessLevel.BEGINNER,
            isUnilateral = true,
            recommendedWeightMinKg = 12,
            recommendedWeightMaxKg = 32,
            defaultReps = 30, // en secondes de marche ou sur place
            defaultWorkSeconds = 35,
            defaultRestSeconds = 60,
            setupCues = listOf(
                "Souleve la kettlebell d'une seule main (comme un deadlift) et tiens-la le long de la cuisse.",
                "Épaules strictement horizontales, buste grand et fier."
            ),
            executionSteps = listOf(
                "Marche à petits pas contrôlés (ou marche sur place genoux dynamiques si espace réduit) pendant la durée indiquée.",
                "Résiste activement à l'inclinaison du buste vers le côté chargé (ni à droite, ni à gauche).",
                "Pose la kettlebell avec un dos plat avant de changer de main."
            ),
            breathingCue = "Respiration thoraco-abdominale régulière derrière un gainage actif.",
            commonMistakes = listOf(
                "Pencher le buste vers le côté opposé pour compenser.",
                "Laisser la kettlebell cogner contre la cuisse."
            ),
            scientificRef = ScientificReference(
                citation = "McGill & Marshall (2012) & McGill Spine Biomechanics",
                journal = "JSCR / Backfitpro Clinical Research",
                finding = "Le port asymétrique maximise l'activation du carré des lombes (QL) et des obliques en anti-flexion latérale, protégeant la colonne vertébrale avec une faible charge compressive.",
                evidenceTag = "Protection Lombaire"
            ),
            alternativeIds = listOf("kb_rack_carry", "kb_plank_pull_through", "kb_dead_bug"),
            difficulty = MovementDifficulty.VERY_EASY,
            animationKind = AnimationKind.SUITCASE_CARRY
        ),
        Exercise(
            id = "kb_rack_carry",
            name = "Marche en Rack / Bottoms-Up Carry",
            englishName = "Kettlebell Front Rack Carry",
            pattern = MovementPattern.CARRY_CORE,
            zones = listOf(BodyZone.CORE, BodyZone.UPPER_BODY, BodyZone.FULL_BODY),
            primaryMuscles = listOf("Obliques & Transverse", "Grand dorsal", "Stabilisateurs d'épaule"),
            secondaryMuscles = listOf("Biceps", "Fessiers", "Grip"),
            minLevel = FitnessLevel.INTERMEDIATE,
            isUnilateral = true,
            recommendedWeightMinKg = 8,
            recommendedWeightMaxKg = 28,
            defaultReps = 30,
            defaultWorkSeconds = 35,
            defaultRestSeconds = 60,
            setupCues = listOf(
                "Place la kettlebell en Rack (ou en Bottoms-Up boule en l'air si charge légère pour un défi maximal).",
                "Côtes abaissées vers le bassin, épaules de niveau."
            ),
            executionSteps = listOf(
                "Marche lentement (ou marche haute sur place) en maintenant une posture parfaitement droite.",
                "Garde le coude près du torse et le poignet verrouillé."
            ),
            breathingCue = "Respiration contrôlée sous tension abdominale continue.",
            commonMistakes = listOf(
                "Cambrer le bas du dos en laissant partir les côtes vers le haut.",
                "Incliner le buste sur le côté."
            ),
            scientificRef = ScientificReference(
                citation = "McGill & Marshall (2012)",
                journal = "JSCR (26:16–27)",
                finding = "Le port en rack / bottoms-up produit des « impulsions abdominales » rythmiques et une irradiation neuromusculaire renforçant simultanément tronc, grip et coiffe des rotateurs.",
                evidenceTag = "Irradiation & Core"
            ),
            alternativeIds = listOf("kb_suitcase_carry", "kb_plank_pull_through", "kb_half_tgu"),
            heavyFallbackId = "kb_suitcase_carry",
            difficulty = MovementDifficulty.TECHNICAL,
            animationKind = AnimationKind.RACK_CARRY
        ),
        Exercise(
            id = "kb_plank_pull_through",
            name = "Planche Pull-Through (Tirage latéral)",
            englishName = "Kettlebell Plank Pull Through",
            pattern = MovementPattern.CARRY_CORE,
            zones = listOf(BodyZone.CORE, BodyZone.UPPER_BODY),
            primaryMuscles = listOf("Grand droit", "Obliques", "Transverse"),
            secondaryMuscles = listOf("Dentelé antérieur", "Grand dorsal", "Fessiers"),
            minLevel = FitnessLevel.BEGINNER,
            isUnilateral = false,
            recommendedWeightMinKg = 6,
            recommendedWeightMaxKg = 20,
            defaultReps = 12,
            defaultWorkSeconds = 35,
            defaultRestSeconds = 60,
            setupCues = listOf(
                "Position planche haute sur les mains, pieds légèrement écartés pour la stabilité.",
                "Place la kettlebell au sol juste à l'extérieur de la main droite."
            ),
            executionSteps = listOf(
                "Passe la main gauche sous le buste, saisis la kettlebell et fais-la glisser vers la gauche.",
                "Repose la main gauche, puis répète avec la main droite vers la droite.",
                "Objectif absolu : ZERO mouvement du bassin."
            ),
            breathingCue = "Expire lentement pendant chaque traction de la kettlebell.",
            commonMistakes = listOf(
                "Laisser les hanches pivoter d'un côté à l'autre.",
                "Creuser le bas du dos."
            ),
            scientificRef = ScientificReference(
                citation = "McGill Core Anti-Rotation Paradigm & Andersen et al. (2016)",
                journal = "JSCR",
                finding = "L'anti-rotation dynamique en appui unilatéral maximise la co-contraction des obliques et du transverse sans flexion lombaire répétée.",
                evidenceTag = "Anti-Rotation Core"
            ),
            alternativeIds = listOf("kb_dead_bug", "kb_suitcase_carry", "kb_half_tgu"),
            difficulty = MovementDifficulty.VERY_EASY,
            animationKind = AnimationKind.PLANK_PULL_THROUGH
        ),
        Exercise(
            id = "kb_dead_bug",
            name = "Dead Bug Pressover Kettlebell",
            englishName = "Kettlebell Dead Bug",
            pattern = MovementPattern.CARRY_CORE,
            zones = listOf(BodyZone.CORE),
            primaryMuscles = listOf("Transverse abdominal", "Grand droit", "Obliques"),
            secondaryMuscles = listOf("Fléchisseurs de hanche", "Grand dorsal"),
            minLevel = FitnessLevel.BEGINNER,
            isUnilateral = false,
            recommendedWeightMinKg = 4,
            recommendedWeightMaxKg = 16,
            defaultReps = 12,
            defaultWorkSeconds = 40,
            defaultRestSeconds = 60,
            setupCues = listOf(
                "Allongé sur le dos, tiens la kettlebell à deux mains par les cornes bras tendus au-dessus de la poitrine.",
                "Jambes en chaise renversée (genoux et hanches à 90°), bas du dos plaqué au sol."
            ),
            executionSteps = listOf(
                "Allonge lentement une jambe près du sol tout en maintenant les lombaires collées au tapis.",
                "Ramène la jambe en chaise renversée puis alterne avec l'autre jambe.",
                "La charge verticale engage les dorsaux et amplifie le gainage antérieur."
            ),
            breathingCue = "Expire longuement en tendant la jambe pour plaquer les côtes et les lombaires.",
            commonMistakes = listOf(
                "Laisser le bas du dos se décoller du sol.",
                "Aller trop vite sans contrôle."
            ),
            scientificRef = ScientificReference(
                citation = "McGill Spine Stabilization Principles",
                journal = "Journal of Strength and Conditioning Research",
                finding = "Entraîne l'anti-extension lombaire sous charge en toute sécurité, idéal pour construire le bracing nécessaire aux swings et presses.",
                evidenceTag = "Anti-Extension Safe"
            ),
            alternativeIds = listOf("kb_plank_pull_through", "kb_suitcase_carry", "kb_half_tgu", "kb_slingshot"),
            difficulty = MovementDifficulty.VERY_EASY,
            animationKind = AnimationKind.DEAD_BUG
        ),

        // ==================== +12 NEW EVIDENCE-BASED VARIETY EXERCISES ====================
        Exercise(
            id = "kb_glute_bridge",
            name = "Pont Fessier Kettlebell (Glute Bridge)",
            englishName = "Kettlebell Glute Bridge",
            pattern = MovementPattern.HIP_HINGE,
            zones = listOf(BodyZone.LOWER_BODY, BodyZone.BACK_POSTERIOR, BodyZone.FULL_BODY),
            primaryMuscles = listOf("Grand fessier", "Ischio-jambiers"),
            secondaryMuscles = listOf("Core", "Érecteurs spinaux"),
            minLevel = FitnessLevel.BEGINNER,
            isUnilateral = false,
            recommendedWeightMinKg = 12,
            recommendedWeightMaxKg = 32,
            defaultReps = 12,
            defaultWorkSeconds = 40,
            defaultRestSeconds = 75,
            setupCues = listOf(
                "Allongé sur le dos, genoux fléchis pieds à plat largeur de hanches.",
                "Pose la kettlebell sur le pli des hanches en la maintenant fermement à deux mains."
            ),
            executionSteps = listOf(
                "Pousse dans les talons et contracte fort les fessiers pour lever le bassin jusqu'à l'alignement épaules-hanches-genoux.",
                "Marque une pause d'1 seconde en haut sans cambrer le bas du dos.",
                "Redescends lentement (2–3s) jusqu'à frôler le sol."
            ),
            breathingCue = "Expire en poussant les hanches vers le plafond, inspire à la descente.",
            commonMistakes = listOf(
                "Hyper-étendre les lombaires au lieu de contracter les fessiers.",
                "Placer les pieds trop loin des fesses (transfère tout sur les ischios)."
            ),
            scientificRef = ScientificReference(
                citation = "Contreras et al. (2015)",
                journal = "Journal of Applied Biomechanics",
                finding = "L'extension de hanche en pont/hip thrust génère la plus forte activation EMG du grand fessier en fin d'amplitude, en complément parfait du Squat et du RDL.",
                evidenceTag = "Pic EMG Fessiers"
            ),
            alternativeIds = listOf("kb_rdl", "kb_deadlift", "kb_b_stance_rdl"),
            difficulty = MovementDifficulty.VERY_EASY,
            animationKind = AnimationKind.GLUTE_BRIDGE
        ),
        Exercise(
            id = "kb_b_stance_rdl",
            name = "RDL Appui Décalé (B-Stance RDL)",
            englishName = "Kettlebell B Stance Romanian Deadlift",
            pattern = MovementPattern.HIP_HINGE,
            zones = listOf(BodyZone.LOWER_BODY, BodyZone.BACK_POSTERIOR, BodyZone.FULL_BODY),
            primaryMuscles = listOf("Ischio-jambiers", "Grand fessier", "Moyen fessier"),
            secondaryMuscles = listOf("Érecteurs spinaux", "Obliques"),
            minLevel = FitnessLevel.BEGINNER,
            isUnilateral = true,
            recommendedWeightMinKg = 12,
            recommendedWeightMaxKg = 28,
            defaultReps = 8,
            defaultWorkSeconds = 35,
            defaultRestSeconds = 75,
            setupCues = listOf(
                "Pied avant bien à plat (80 % du poids), pied arrière en appui léger sur la pointe juste derrière le talon (béquille).",
                "Kettlebell tenue dans la main opposée à la jambe avant (ou à deux mains)."
            ),
            executionSteps = listOf(
                "Recule les hanches dos plat en gardant le tibia avant vertical.",
                "Descends jusqu'à un fort étirement de l'ischio avant, puis remonte en contractant le fessier."
            ),
            breathingCue = "Inspire sur la descente contrôlée, expire à la remontée.",
            commonMistakes = listOf(
                "Mettre trop de poids sur le pied arrière.",
                "Arrondir le bas du dos."
            ),
            scientificRef = ScientificReference(
                citation = "Zebis et al. (2013) & McCurdy et al. (2010)",
                journal = "BJSM / JSCR",
                finding = "Permet de surcharger unilatéralement les ischios et le fessier dès 12 kg avec une stabilité supérieure au RDL sur 1 jambe.",
                evidenceTag = "Surcharge Unilatérale"
            ),
            alternativeIds = listOf("kb_rdl", "kb_single_leg_rdl", "kb_glute_bridge"),
            difficulty = MovementDifficulty.ACCESSIBLE,
            animationKind = AnimationKind.B_STANCE_RDL
        ),
        Exercise(
            id = "kb_suitcase_deadlift",
            name = "Soulevé de Terre Valise (1 bras)",
            englishName = "Kettlebell Suitcase Deadlift",
            pattern = MovementPattern.HIP_HINGE,
            zones = listOf(BodyZone.BACK_POSTERIOR, BodyZone.CORE, BodyZone.LOWER_BODY),
            primaryMuscles = listOf("Fessiers", "Ischio-jambiers", "Carré des lombes (QL)"),
            secondaryMuscles = listOf("Obliques", "Avant-bras / Grip"),
            minLevel = FitnessLevel.BEGINNER,
            isUnilateral = true,
            recommendedWeightMinKg = 12,
            recommendedWeightMaxKg = 32,
            defaultReps = 8,
            defaultWorkSeconds = 35,
            defaultRestSeconds = 75,
            setupCues = listOf(
                "Place la kettlebell à l'extérieur de ton pied (comme une valise).",
                "Recule les hanches dos parfaitement plat, épaules strictement horizontales."
            ),
            executionSteps = listOf(
                "Soulève la charge d'une seule main sans jamais pencher le buste vers le côté chargé.",
                "Verrouille les hanches debout, puis repose au sol sous contrôle."
            ),
            breathingCue = "Inspire et gaine fort avant de décoller, expire debout.",
            commonMistakes = listOf(
                "S'incliner latéralement vers la kettlebell.",
                "Arrondir le dos en posant la charge."
            ),
            scientificRef = ScientificReference(
                citation = "McGill & Marshall (2012)",
                journal = "JSCR",
                finding = "Combine charnière de hanche et anti-flexion latérale intense du carré des lombes et des obliques controlatéraux.",
                evidenceTag = "Hinge + Core Latéral"
            ),
            alternativeIds = listOf("kb_deadlift", "kb_suitcase_carry", "kb_b_stance_rdl"),
            difficulty = MovementDifficulty.ACCESSIBLE,
            animationKind = AnimationKind.SUITCASE_DEADLIFT
        ),
        Exercise(
            id = "kb_sumo_squat",
            name = "Sumo Squat Kettlebell",
            englishName = "Kettlebell Sumo Squat",
            pattern = MovementPattern.SQUAT,
            zones = listOf(BodyZone.LOWER_BODY, BodyZone.FULL_BODY),
            primaryMuscles = listOf("Adducteurs", "Grand fessier", "Quadriceps"),
            secondaryMuscles = listOf("Core", "Haut du dos"),
            minLevel = FitnessLevel.BEGINNER,
            isUnilateral = false,
            recommendedWeightMinKg = 12,
            recommendedWeightMaxKg = 32,
            defaultReps = 12,
            defaultWorkSeconds = 40,
            defaultRestSeconds = 75,
            setupCues = listOf(
                "Pieds très écartés (~1,5× largeur d'épaules), pointes ouvertes à 35–45°.",
                "Tiens la kettlebell à deux mains bras tendus entre les cuisses."
            ),
            executionSteps = listOf(
                "Descends verticalement en poussant les genoux dans l'axe des orteils jusqu'à ce que la kettlebell frôle le sol.",
                "Remonte puissamment en contractant les fessiers et l'intérieur des cuisses."
            ),
            breathingCue = "Inspire en descendant, expire en remontant.",
            commonMistakes = listOf(
                "Laisser les genoux s'effondrer vers l'intérieur.",
                "Arrondir le haut du dos."
            ),
            scientificRef = ScientificReference(
                citation = "Contreras et al. (2015) & EMG Stance Width Studies",
                journal = "JSCR",
                finding = "L'écartement large augmente nettement le recrutement des adducteurs et du grand fessier tout en soulageant les poignets.",
                evidenceTag = "Adducteurs & Fessiers"
            ),
            alternativeIds = listOf("kb_goblet_squat", "kb_split_squat", "kb_lateral_lunge"),
            difficulty = MovementDifficulty.VERY_EASY,
            animationKind = AnimationKind.SUMO_SQUAT
        ),
        Exercise(
            id = "kb_split_squat",
            name = "Squat Fendu Statique (Split Squat)",
            englishName = "Kettlebell Split Squat",
            pattern = MovementPattern.SQUAT,
            zones = listOf(BodyZone.LOWER_BODY, BodyZone.FULL_BODY),
            primaryMuscles = listOf("Quadriceps", "Grand fessier", "Moyen fessier"),
            secondaryMuscles = listOf("Ischio-jambiers", "Core"),
            minLevel = FitnessLevel.BEGINNER,
            isUnilateral = true,
            recommendedWeightMinKg = 12,
            recommendedWeightMaxKg = 28,
            defaultReps = 8,
            defaultWorkSeconds = 35,
            defaultRestSeconds = 75,
            setupCues = listOf(
                "Grand pas fixe en fente (pieds sur deux rails parallèles), kettlebell en Goblet ou côté opposé à la jambe avant."
            ),
            executionSteps = listOf(
                "Descends verticalement jusqu'à frôler le sol avec le genou arrière.",
                "Remonte en poussant fort sur le pied avant sans bouger les pieds d'emplacement."
            ),
            breathingCue = "Inspire à la descente, expire en remontant.",
            commonMistakes = listOf(
                "Aligner les deux pieds sur une même ligne (perte d'équilibre).",
                "Décoller le talon avant."
            ),
            scientificRef = ScientificReference(
                citation = "McCurdy et al. (2010)",
                journal = "JSCR (24:2291–2298)",
                finding = "Active fortement le moyen fessier et les quadriceps en appui asymétrique sans nécessiter de banc surélevé.",
                evidenceTag = "Unilatéral Accessible"
            ),
            alternativeIds = listOf("kb_reverse_lunge", "kb_bulgarian_split_squat", "kb_sumo_squat"),
            difficulty = MovementDifficulty.ACCESSIBLE,
            animationKind = AnimationKind.SPLIT_SQUAT
        ),
        Exercise(
            id = "kb_lateral_lunge",
            name = "Fente Latérale Kettlebell",
            englishName = "Kettlebell Lateral Lunge",
            pattern = MovementPattern.SQUAT,
            zones = listOf(BodyZone.LOWER_BODY, BodyZone.CORE, BodyZone.FULL_BODY),
            primaryMuscles = listOf("Quadriceps", "Adducteurs", "Moyen fessier"),
            secondaryMuscles = listOf("Grand fessier", "Mobilité de hanche"),
            minLevel = FitnessLevel.BEGINNER,
            isUnilateral = true,
            recommendedWeightMinKg = 12,
            recommendedWeightMaxKg = 24,
            defaultReps = 8,
            defaultWorkSeconds = 35,
            defaultRestSeconds = 75,
            setupCues = listOf(
                "Debout, kettlebell tenue en Goblet contre la poitrine (ou bras tendu devant la hanche)."
            ),
            executionSteps = listOf(
                "Fais un grand pas sur le côté en reculant les hanches et en fléchissant le genou de la jambe d'appui.",
                "Garde l'autre jambe tendue, pied à plat, puis repousse puissamment pour revenir debout."
            ),
            breathingCue = "Inspire sur le pas latéral, expire en revenant au centre.",
            commonMistakes = listOf(
                "Laisser le genou dépasser excessivement vers l'intérieur.",
                "Arrondir le dos."
            ),
            scientificRef = ScientificReference(
                citation = "Meigh et al. (2019) & NSCA Multi-Planar Strength",
                journal = "BMC Sports Science",
                finding = "Renforce le plan frontal et la stabilité dynamique hanche-genou, essentiel en prévention des blessures.",
                evidenceTag = "Plan Frontal & Hanches"
            ),
            alternativeIds = listOf("kb_cossack_squat", "kb_sumo_squat", "kb_split_squat"),
            difficulty = MovementDifficulty.ACCESSIBLE,
            animationKind = AnimationKind.LATERAL_LUNGE
        ),
        Exercise(
            id = "kb_half_kneeling_press",
            name = "Développé à Genou (Half-Kneeling Press)",
            englishName = "Half Kneeling Kettlebell Press",
            pattern = MovementPattern.PUSH,
            zones = listOf(BodyZone.UPPER_BODY, BodyZone.CORE, BodyZone.FULL_BODY),
            primaryMuscles = listOf("Deltoïdes", "Triceps", "Obliques & Core"),
            secondaryMuscles = listOf("Coiffe des rotateurs", "Grand fessier"),
            minLevel = FitnessLevel.BEGINNER,
            isUnilateral = true,
            recommendedWeightMinKg = 8,
            recommendedWeightMaxKg = 20,
            defaultReps = 6,
            defaultWorkSeconds = 35,
            defaultRestSeconds = 90,
            setupCues = listOf(
                "Position chevalier : genou du côté chargé au sol (fessier contracté), pied opposé devant à 90°.",
                "Kettlebell en position Rack propre, poignet droit."
            ),
            executionSteps = listOf(
                "Pousse la kettlebell verticalement au-dessus de l'épaule sans laisser les côtes se soulever.",
                "Redescends lentement (2–3s) vers la position Rack."
            ),
            breathingCue = "Expire en pressant, maintiens les abdos verrouillés.",
            commonMistakes = listOf(
                "Cambrer le bas du dos (serre fort le fessier de la jambe au sol).",
                "Incliner le buste vers le côté opposé."
            ),
            scientificRef = ScientificReference(
                citation = "McGill Spine Stabilization & Shoulder EMG Studies",
                journal = "JSCR",
                finding = "La posture à genou bloque automatiquement l'élan des jambes et l'hyper-extension lombaire tout en maximisant le gainage anti-latéral.",
                evidenceTag = "Press Anti-Cambrure"
            ),
            alternativeIds = listOf("kb_overhead_press", "kb_floor_press", "kb_push_press"),
            heavyFallbackId = "kb_push_press",
            difficulty = MovementDifficulty.ACCESSIBLE,
            animationKind = AnimationKind.HALF_KNEELING_PRESS
        ),
        Exercise(
            id = "kb_crush_grip_press",
            name = "Développé Serré au Sol (Crush-Grip Press)",
            englishName = "Kettlebell Crush Grip Floor Press",
            pattern = MovementPattern.PUSH,
            zones = listOf(BodyZone.UPPER_BODY, BodyZone.FULL_BODY),
            primaryMuscles = listOf("Pectoraux", "Triceps"),
            secondaryMuscles = listOf("Deltoïde antérieur", "Avant-bras"),
            minLevel = FitnessLevel.BEGINNER,
            isUnilateral = false,
            recommendedWeightMinKg = 12,
            recommendedWeightMaxKg = 28,
            defaultReps = 10,
            defaultWorkSeconds = 40,
            defaultRestSeconds = 75,
            setupCues = listOf(
                "Allongé sur le dos, genoux fléchis, tiens la boule de la kettlebell entre tes deux paumes (poignée vers le torse).",
                "Écrase activement la boule entre tes deux mains pendant toute la série."
            ),
            executionSteps = listOf(
                "Pousse la kettlebell vers le plafond tout en maintenant la pression interne des paumes.",
                "Redescends lentement (3s) jusqu'à ce que les coudes effleurent le sol."
            ),
            breathingCue = "Inspire en descendant, expire en pressant.",
            commonMistakes = listOf(
                "Relâcher la pression des mains sur la boule.",
                "Aller trop vite à la descente."
            ),
            scientificRef = ScientificReference(
                citation = "Schoenfeld et al. (2016) & Adduction Press EMG",
                journal = "JSCR",
                finding = "L'adduction isométrique (écraser la boule) augmente l'activation EMG des pectoraux et triceps même avec une charge unique de 12 kg.",
                evidenceTag = "Pecs & Triceps 12 kg"
            ),
            alternativeIds = listOf("kb_floor_press", "kb_halo", "kb_overhead_press"),
            difficulty = MovementDifficulty.VERY_EASY,
            animationKind = AnimationKind.CRUSH_GRIP_PRESS
        ),
        Exercise(
            id = "kb_two_hand_row",
            name = "Rowing Buste Penché (2 mains)",
            englishName = "Two Hand Kettlebell Bent Over Row",
            pattern = MovementPattern.PULL,
            zones = listOf(BodyZone.UPPER_BODY, BodyZone.BACK_POSTERIOR, BodyZone.FULL_BODY),
            primaryMuscles = listOf("Grand dorsal", "Trapèzes moyens", "Rhomboïdes"),
            secondaryMuscles = listOf("Biceps", "Érecteurs spinaux"),
            minLevel = FitnessLevel.BEGINNER,
            isUnilateral = false,
            recommendedWeightMinKg = 12,
            recommendedWeightMaxKg = 32,
            defaultReps = 12,
            defaultWorkSeconds = 40,
            defaultRestSeconds = 75,
            setupCues = listOf(
                "Pieds largeur de hanches, charnière de hanche à 45°, saisis la poignée (ou les cornes) à deux mains."
            ),
            executionSteps = listOf(
                "Tire la kettlebell vers le nombril en serrant fort les omoplates l'une contre l'autre (pause 1s en haut).",
                "Redescends bras tendus sous contrôle en gardant le dos plat."
            ),
            breathingCue = "Expire en tirant, inspire en relâchant sous contrôle.",
            commonMistakes = listOf(
                "Arrondir le bas du dos.",
                "Tirer vers le menton en haussant les épaules."
            ),
            scientificRef = ScientificReference(
                citation = "EMG Rowing Studies (2025) & Jay et al. (2011)",
                journal = "Frontiers in Sports",
                finding = "Renforce symétriquement les rétracteurs scapulaires et l'endurance isométrique du dos dès les premières semaines.",
                evidenceTag = "Dos & Posture"
            ),
            alternativeIds = listOf("kb_single_arm_row", "kb_pullover", "kb_gorilla_row"),
            difficulty = MovementDifficulty.VERY_EASY,
            animationKind = AnimationKind.TWO_HAND_ROW
        ),
        Exercise(
            id = "kb_pullover",
            name = "Pullover Kettlebell au Sol",
            englishName = "Kettlebell Floor Pullover",
            pattern = MovementPattern.PULL,
            zones = listOf(BodyZone.UPPER_BODY, BodyZone.BACK_POSTERIOR, BodyZone.CORE),
            primaryMuscles = listOf("Grand dorsal", "Dentelé antérieur", "Grand droit"),
            secondaryMuscles = listOf("Triceps (chef long)", "Pectoraux"),
            minLevel = FitnessLevel.BEGINNER,
            isUnilateral = false,
            recommendedWeightMinKg = 12,
            recommendedWeightMaxKg = 24,
            defaultReps = 10,
            defaultWorkSeconds = 40,
            defaultRestSeconds = 75,
            setupCues = listOf(
                "Allongé sur le dos, genoux fléchis, bas du dos plaqué au sol.",
                "Tiens la kettlebell par les cornes bras quasi tendus au-dessus de la poitrine."
            ),
            executionSteps = listOf(
                "Abaisse lentement la kettlebell derrière ta tête en gardant les côtes abaissées et les lombaires collées au sol.",
                "Ramène puissamment la charge au-dessus de la poitrine en contractant les dorsaux et les abdos."
            ),
            breathingCue = "Inspire en descendant derrière la tête, expire fort en ramenant devant.",
            commonMistakes = listOf(
                "Décoller le bas du dos du tapis quand les bras partent derrière.",
                "Plier excessivement les coudes."
            ),
            scientificRef = ScientificReference(
                citation = "NSCA Pullover Biomechanics & McGill Anti-Extension",
                journal = "JSCR",
                finding = "Cible simultanément l'extension d'épaule (grand dorsal) et le gainage anti-extension du tronc — un indispensable en 1 kettlebell.",
                evidenceTag = "Dorsaux + Anti-Extension"
            ),
            alternativeIds = listOf("kb_two_hand_row", "kb_single_arm_row", "kb_dead_bug"),
            difficulty = MovementDifficulty.VERY_EASY,
            animationKind = AnimationKind.PULLOVER
        ),
        Exercise(
            id = "kb_slingshot",
            name = "Slingshot (Tour de Taille Dynamique)",
            englishName = "Kettlebell Slingshot Around the World",
            pattern = MovementPattern.CARRY_CORE,
            zones = listOf(BodyZone.CORE, BodyZone.FULL_BODY, BodyZone.UPPER_BODY),
            primaryMuscles = listOf("Obliques", "Transverse", "Avant-bras / Grip"),
            secondaryMuscles = listOf("Fessiers", "Épaules"),
            minLevel = FitnessLevel.BEGINNER,
            isUnilateral = false,
            recommendedWeightMinKg = 12,
            recommendedWeightMaxKg = 24,
            defaultReps = 12,
            defaultWorkSeconds = 40,
            defaultRestSeconds = 60,
            setupCues = listOf(
                "Debout pieds largeur d'épaules, fessiers et abdos serrés comme une statue."
            ),
            executionSteps = listOf(
                "Fais passer la kettlebell autour de tes hanches en changeant de main devant puis derrière le dos.",
                "Résiste à toute oscillation du buste ; change de sens à mi-série."
            ),
            breathingCue = "Respiration régulière derrière un gainage continu.",
            commonMistakes = listOf(
                "Laisser les hanches tourner ou se déhancher avec la kettlebell."
            ),
            scientificRef = ScientificReference(
                citation = "McGill Core Anti-Rotation & Grip Irradiation",
                journal = "JSCR",
                finding = "Crée une perturbation rotative à 360° exigeant une stabilisation permanente du tronc et un renforcement profond du grip.",
                evidenceTag = "Anti-Rotation 360°"
            ),
            alternativeIds = listOf("kb_suitcase_carry", "kb_plank_pull_through", "kb_kneeling_chop"),
            difficulty = MovementDifficulty.VERY_EASY,
            animationKind = AnimationKind.SLINGSHOT
        ),
        Exercise(
            id = "kb_kneeling_chop",
            name = "Rotation Diagonale à Genou (Chop)",
            englishName = "Half Kneeling Kettlebell Chop",
            pattern = MovementPattern.CARRY_CORE,
            zones = listOf(BodyZone.CORE, BodyZone.UPPER_BODY),
            primaryMuscles = listOf("Obliques internes & externes", "Transverse"),
            secondaryMuscles = listOf("Deltoïdes", "Fessiers"),
            minLevel = FitnessLevel.BEGINNER,
            isUnilateral = true,
            recommendedWeightMinKg = 8,
            recommendedWeightMaxKg = 20,
            defaultReps = 8,
            defaultWorkSeconds = 35,
            defaultRestSeconds = 60,
            setupCues = listOf(
                "En position chevalier (1 genou au sol), tiens la kettlebell à deux mains par les cornes."
            ),
            executionSteps = listOf(
                "Amène la kettlebell en diagonale de la hanche basse vers l'épaule opposée haute en gardant le bassin totalement fixe.",
                "Redescends lentement en résistant à la rotation."
            ),
            breathingCue = "Expire sur la montée diagonale, inspire au retour contrôlé.",
            commonMistakes = listOf(
                "Tourner le genou avant ou basculer les hanches."
            ),
            scientificRef = ScientificReference(
                citation = "Andersen et al. (2016) & McGill Rotational Control",
                journal = "JSCR",
                finding = "Renforce les chaînes obliques croisées avec un bassin stabilisé, protégeant la colonne sur les mouvements asymétriques.",
                evidenceTag = "Obliques & Stabilité"
            ),
            alternativeIds = listOf("kb_slingshot", "kb_dead_bug", "kb_plank_pull_through"),
            difficulty = MovementDifficulty.ACCESSIBLE,
            animationKind = AnimationKind.KNEELING_CHOP
        )
    )

    val warmupExercises: List<Exercise> = listOf(
        Exercise(
            id = "wu_cat_cow",
            name = "Mobilité Thoracique & Chat-Vache",
            englishName = "Cat Cow Thoracic Mobility",
            pattern = MovementPattern.MOBILITY,
            phase = ExercisePhase.WARMUP,
            zones = listOf(BodyZone.FULL_BODY, BodyZone.BACK_POSTERIOR, BodyZone.CORE),
            primaryMuscles = listOf("Colonne thoracique", "Lombaires"),
            secondaryMuscles = listOf("Omoplates"),
            minLevel = FitnessLevel.BEGINNER,
            difficulty = MovementDifficulty.VERY_EASY,
            isUnilateral = false,
            recommendedWeightMinKg = 0,
            recommendedWeightMaxKg = 0,
            defaultReps = 8,
            defaultWorkSeconds = 40,
            defaultRestSeconds = 10,
            setupCues = listOf("À quatre pattes, mains sous les épaules, genoux sous les hanches."),
            executionSteps = listOf(
                "Alterne doucement dos rond (expiration) et dos creux contrôlé (inspiration).",
                "Mobilise chaque vertèbre sans forcer."
            ),
            breathingCue = "Inspire en ouvrant la poitrine, expire en arrondissant.",
            commonMistakes = listOf("Aller trop vite sans synchroniser la respiration."),
            scientificRef = ScientificReference(
                citation = "McGill Spine Hygiene",
                journal = "Clinical Biomechanics",
                finding = "Diminue la viscosité rachidienne avant le chargement en charnière de hanche.",
                evidenceTag = "Hygiène Rachis"
            ),
            animationKind = AnimationKind.MOBILITY_CAT_COW
        ),
        Exercise(
            id = "wu_hip_hinge_drill",
            name = "Activation Charnière de Hanche & Cercles",
            englishName = "Hip Hinge Warmup Drill",
            pattern = MovementPattern.MOBILITY,
            phase = ExercisePhase.WARMUP,
            zones = listOf(BodyZone.FULL_BODY, BodyZone.LOWER_BODY, BodyZone.BACK_POSTERIOR),
            primaryMuscles = listOf("Hanches", "Ischio-jambiers", "Fessiers"),
            secondaryMuscles = listOf("Core"),
            minLevel = FitnessLevel.BEGINNER,
            difficulty = MovementDifficulty.VERY_EASY,
            isUnilateral = false,
            recommendedWeightMinKg = 0,
            recommendedWeightMaxKg = 0,
            defaultReps = 10,
            defaultWorkSeconds = 40,
            defaultRestSeconds = 10,
            setupCues = listOf("Debout, mains dans le pli de l'aine."),
            executionSteps = listOf(
                "Pousse les hanches vers l'arrière dos plat jusqu'à sentir les ischios se tendre, puis serre les fessiers pour revenir debout."
            ),
            breathingCue = "Inspire en reculant les hanches, expire en te redressant.",
            commonMistakes = listOf("Plier excessivement les genoux."),
            scientificRef = ScientificReference(
                citation = "NSCA Dynamic Warm-Up Consensus",
                journal = "JSCR",
                finding = "Prépare les schémas neuromoteurs du swing et du deadlift tout en augmentant la température musculaire locale.",
                evidenceTag = "Activation Motrice"
            ),
            animationKind = AnimationKind.MOBILITY_HIP_CIRCLE
        ),
        Exercise(
            id = "wu_worlds_greatest",
            name = "World's Greatest Stretch (Mobilité Hanches & Dos)",
            englishName = "Worlds Greatest Stretch",
            pattern = MovementPattern.MOBILITY,
            phase = ExercisePhase.WARMUP,
            zones = listOf(BodyZone.FULL_BODY, BodyZone.LOWER_BODY, BodyZone.UPPER_BODY),
            primaryMuscles = listOf("Fléchisseurs de hanche", "Colonne thoracique", "Ischio-jambiers"),
            secondaryMuscles = listOf("Épaules"),
            minLevel = FitnessLevel.BEGINNER,
            difficulty = MovementDifficulty.VERY_EASY,
            isUnilateral = true,
            recommendedWeightMinKg = 0,
            recommendedWeightMaxKg = 0,
            defaultReps = 4,
            defaultWorkSeconds = 40,
            defaultRestSeconds = 10,
            setupCues = listOf("Grande fente avant, main opposée au sol près du pied avant."),
            executionSteps = listOf(
                "Ouvre le bras côté jambe avant vers le plafond en tournant le buste, puis ramène le coude près du pied."
            ),
            breathingCue = "Expire en ouvrant la poitrine vers le ciel.",
            commonMistakes = listOf("Laisser tomber la hanche arrière sans gainage."),
            scientificRef = ScientificReference(
                citation = "Behm et al. (2016) — Dynamic Stretching Review",
                journal = "Applied Physiology, Nutrition, and Metabolism",
                finding = "Les étirements dynamiques multi-articulaires améliorent la mobilité sans diminuer la production de force qui suit.",
                evidenceTag = "Échauffement Dynamique"
            ),
            animationKind = AnimationKind.MOBILITY_WORLD_GREATEST
        ),
        Exercise(
            id = "wu_shoulder_wrists",
            name = "Mobilité Épaules, Poignets & Squats profonds",
            englishName = "Shoulder Circles and Deep Squat Pry",
            pattern = MovementPattern.MOBILITY,
            phase = ExercisePhase.WARMUP,
            zones = listOf(BodyZone.FULL_BODY, BodyZone.UPPER_BODY, BodyZone.LOWER_BODY),
            primaryMuscles = listOf("Épaules", "Poignets", "Hanches & Chevilles"),
            secondaryMuscles = listOf("Haut du dos"),
            minLevel = FitnessLevel.BEGINNER,
            difficulty = MovementDifficulty.VERY_EASY,
            isUnilateral = false,
            recommendedWeightMinKg = 0,
            recommendedWeightMaxKg = 0,
            defaultReps = 8,
            defaultWorkSeconds = 45,
            defaultRestSeconds = 10,
            setupCues = listOf("Debout, pieds largeur de squat."),
            executionSteps = listOf(
                "Effectue 5 grands cercles d'épaules et rotations de poignets, puis descends en squat profond au poids du corps en ouvrant les genoux avec les coudes."
            ),
            breathingCue = "Respiration ample et fluide.",
            commonMistakes = listOf("Forcer une douleur articulaire à froid."),
            scientificRef = ScientificReference(
                citation = "Behm et al. (2016)",
                journal = "APNM",
                finding = "Lubrifie les articulations sollicitées en position Rack et Overhead avant la prise de charge.",
                evidenceTag = "Prévention Blessures"
            ),
            animationKind = AnimationKind.MOBILITY_SHOULDER_PASS
        )
    )

    val cooldownExercises: List<Exercise> = listOf(
        Exercise(
            id = "cd_hamstring_stretch",
            name = "Étirement Chaîne Postérieure & Hanches",
            englishName = "Hamstring and Hip Flexor Cooldown",
            pattern = MovementPattern.MOBILITY,
            phase = ExercisePhase.COOLDOWN,
            zones = listOf(BodyZone.LOWER_BODY, BodyZone.BACK_POSTERIOR, BodyZone.FULL_BODY),
            primaryMuscles = listOf("Ischio-jambiers", "Fessiers", "Psoas"),
            secondaryMuscles = listOf("Bas du dos"),
            minLevel = FitnessLevel.BEGINNER,
            difficulty = MovementDifficulty.VERY_EASY,
            isUnilateral = true,
            recommendedWeightMinKg = 0,
            recommendedWeightMaxKg = 0,
            defaultReps = 1,
            defaultWorkSeconds = 35,
            defaultRestSeconds = 10,
            setupCues = listOf("Un genou au sol (position chevalier) puis jambe avant tendue talon au sol."),
            executionSteps = listOf(
                "Maintiens un étirement doux sans à-coups pendant la durée du chrono, puis change de côté."
            ),
            breathingCue = "Respiration lente : 4s inspiration, 6s expiration pour abaisser la fréquence cardiaque.",
            commonMistakes = listOf("Tirer jusqu'à la douleur."),
            scientificRef = ScientificReference(
                citation = "ACSM Flexibility & Recovery Guidelines",
                journal = "Medicine & Science in Sports & Exercise",
                finding = "Les étirements statiques modérés en retour au calme favorisent la relaxation parasympathique et le maintien des amplitudes.",
                evidenceTag = "Récupération"
            ),
            animationKind = AnimationKind.MOBILITY_HAMSTRING_STRETCH
        ),
        Exercise(
            id = "cd_child_pose",
            name = "Posture de l'Enfant & Respiration Diaphragmatique",
            englishName = "Child Pose Lat Stretch and Breathing",
            pattern = MovementPattern.MOBILITY,
            phase = ExercisePhase.COOLDOWN,
            zones = listOf(BodyZone.FULL_BODY, BodyZone.BACK_POSTERIOR, BodyZone.UPPER_BODY),
            primaryMuscles = listOf("Grand dorsal", "Épaules", "Lombaires"),
            secondaryMuscles = listOf("Diaphragme"),
            minLevel = FitnessLevel.BEGINNER,
            difficulty = MovementDifficulty.VERY_EASY,
            isUnilateral = false,
            recommendedWeightMinKg = 0,
            recommendedWeightMaxKg = 0,
            defaultReps = 1,
            defaultWorkSeconds = 45,
            defaultRestSeconds = 5,
            setupCues = listOf("À genoux, fesses vers les talons, bras allongés loin devant au sol."),
            executionSteps = listOf(
                "Relâche la nuque et les épaules, gonfle le dos à chaque inspiration profonde."
            ),
            breathingCue = "4 secondes inspiration nasale, 6 secondes expiration lente.",
            commonMistakes = listOf("Crisper les trapèzes."),
            scientificRef = ScientificReference(
                citation = "Autonomic Recovery & Parasympathetic Down-Regulation",
                journal = "Sports Medicine",
                finding = "L'expiration prolongée accélère le retour au calme cardiaque et décomprime doucement le rachis après les swings et presses.",
                evidenceTag = "Retour au Calme"
            ),
            animationKind = AnimationKind.MOBILITY_CHILD_POSE
        )
    )

    val allExercises: List<Exercise> = mainExercises + warmupExercises + cooldownExercises

    val mainExercisesSortedByDifficulty: List<Exercise> =
        mainExercises.sortedWith(compareBy<Exercise> { it.difficulty.tier }.thenBy { it.pattern.ordinal }.thenBy { it.name })

    fun eligibleMainExercises(maxDifficulty: MovementDifficulty): List<Exercise> =
        mainExercises.filter { it.difficulty.tier <= maxDifficulty.tier }

    val byId: Map<String, Exercise> = allExercises.associateBy { it.id }

    fun findById(id: String): Exercise = byId[id] ?: mainExercises.first()
}
