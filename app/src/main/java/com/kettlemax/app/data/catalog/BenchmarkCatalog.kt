package com.kettlemax.app.data.catalog

import com.kettlemax.app.domain.model.KettlebellBenchmark

object BenchmarkCatalog {

    val benchmarks: List<KettlebellBenchmark> = listOf(
        KettlebellBenchmark(
            id = "bench_100_swings",
            title = "100 Swings Hardstyle (≤ 5 min)",
            exerciseId = "kb_swing_two_hand",
            targetDescription = "10 × 10 Swings explosifs en 5 min max (EMOM 20 reps ou 10 reps / 30s) sans dégrader la charnière de hanche.",
            timeLimitSeconds = 300,
            targetReps = 100,
            scientificBasis = "Inspiré de Lake & Lauder (2012) & Farrar et al. (2010) : mesure la puissance répétée de la chaîne postérieure et l'endurance métabolique."
        ),
        KettlebellBenchmark(
            id = "bench_10_tgu",
            title = "10 Turkish Get-Ups (≤ 10 min)",
            exerciseId = "kb_turkish_get_up",
            targetDescription = "5 à gauche + 5 à droite en alternance, chaque phase contrôlée (montée ET descente) en moins de 10 minutes.",
            timeLimitSeconds = 600,
            targetReps = 10,
            scientificBasis = "St-Onge, Howarth et al. (2019) : valide la stabilité dynamique de la coiffe des rotateurs, des obliques et des hanches sur tous les plans."
        ),
        KettlebellBenchmark(
            id = "bench_5_strict_press",
            title = "5 Développés Militaires Stricts / bras",
            exerciseId = "kb_overhead_press",
            targetDescription = "5 répétitions strictes par bras, coude verrouillé en haut, zéro élan des jambes et zéro cambrure lombaire.",
            timeLimitSeconds = null,
            targetReps = 10,
            scientificBasis = "Standard de force verticale stricte du haut du corps et de gainage anti-extension (Schoenfeld et al., 2016)."
        ),
        KettlebellBenchmark(
            id = "bench_goblet_tempo",
            title = "10 Goblet Squats Tempo 3-1-1",
            exerciseId = "kb_goblet_squat",
            targetDescription = "10 squats profonds d'affilée : 3 secondes descente, 1 seconde pause en bas, 1 seconde montée explosive.",
            timeLimitSeconds = null,
            targetReps = 10,
            scientificBasis = "Contreras et al. (2015) : valide la mobilité hanche/cheville et la force excentrique des quadriceps et fessiers."
        ),
        KettlebellBenchmark(
            id = "bench_vo2_intervals",
            title = "Test VO2max 15s:15s (10 min)",
            exerciseId = "kb_high_pull",
            targetDescription = "20 intervalles de 15s effort / 15s repos au Kettlebell High Pull ou Snatch en gardant une vitesse constante.",
            timeLimitSeconds = 600,
            targetReps = 120,
            scientificBasis = "Protocole directement issu de Falatic et al. (2015) démontrant +6 % de VO2max en 4 semaines."
        )
    )

    fun findById(id: String): KettlebellBenchmark = benchmarks.firstOrNull { it.id == id } ?: benchmarks.first()
}
