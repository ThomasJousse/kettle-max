package com.kettlemax.app.data.catalog

import com.kettlemax.app.domain.model.TechniqueDrill
import com.kettlemax.app.domain.model.TechniqueDrillPhase

object TechniqueDrillCatalog {

    val drills: List<TechniqueDrill> = listOf(
        // 1. TURKISH GET-UP (12 guided ascent + descent phases)
        TechniqueDrill(
            id = "drill_tgu",
            exerciseId = "kb_turkish_get_up",
            title = "Turkish Get-Up — Pas-à-Pas (Montée & Descente)",
            subtitle = "Maîtrise chaque transition de stabilité articulaire sans précipitation.",
            recommendedEmptyHandFirst = true,
            scientificNote = "St-Onge, Howarth et al. (2019) montrent que les pics d'activation EMG de la coiffe des rotateurs et des obliques se produisent sur le passage sur coude et le pont haut, à la montée comme à la descente.",
            phases = listOf(
                TechniqueDrillPhase(1, "Position fœtale → Verrouillage sol", "Presse le bras porteur tendu vers le plafond, regard fixé sur le poing.", "Inspire et verrouille l'épaule dans l'articulation.", "Jambe même côté fléchie, autre jambe tendue à 45°.", 4),
                TechniqueDrillPhase(2, "Roule sur le coude opposé", "Pousse dans le pied au sol et roule sur l'avant-bras opposé.", "Expire fermement sur la poussée.", "Ne fais pas un crunch droit : poitrine fière, coude porteur verrouillé.", 4),
                TechniqueDrillPhase(3, "Monte sur la main libre", "Tends le bras d'appui pour monter sur la paume de main.", "Respiration contrôlée.", "Épaule d'appui abaissée loin de l'oreille.", 4),
                TechniqueDrillPhase(4, "Pont haut (Hip Bridge)", "Lève les hanches haut en contractant fort les fessiers.", "Expire en levant le bassin.", "Crée de l'espace sous le bassin pour glisser la jambe.", 4),
                TechniqueDrillPhase(5, "Balayage de jambe → Genou au sol", "Glisse la jambe tendue derrière toi et pose le genou exactement sous la hanche.", "Respire calmement.", "Main au sol, genou et pied avant alignés.", 4),
                TechniqueDrillPhase(6, "Redressement du buste (Fente basse)", "Décolle la main du sol et redresse le buste à la verticale.", "Gaine les abdos.", "Regard passe droit devant toi, bras toujours collé près de l'oreille.", 4),
                TechniqueDrillPhase(7, "Montée debout (Verrouillage)", "Pousse sur le pied avant pour te lever complètement debout.", "Expire en poussant.", "Hanches verrouillées, fessiers et abdos serrés.", 4),
                TechniqueDrillPhase(8, "Descente : Fente arrière", "Recule la jambe libre et pose doucement le genou arrière au sol.", "Inspire en descendant.", "Bras toujours strictement vertical.", 4),
                TechniqueDrillPhase(9, "Descente : Main au sol (Essuie-glace)", "Pivote le tibia arrière, regarde ton poing et pose la main libre sur le côté.", "Expire lentement.", "Charnière de hanche contrôlée, dos long.", 4),
                TechniqueDrillPhase(10, "Descente : Balayage jambe devant", "Ramène la jambe arrière tendue devant toi pour repasser en pont haut.", "Respiration fluide.", "Épaule porteur toujours active.", 4),
                TechniqueDrillPhase(11, "Descente : Bassin → Coude", "Pose les fesses au sol puis redescends doucement sur l'avant-bras.", "Contrôle excentrique.", "Ne t'effondre pas sur l'épaule.", 4),
                TechniqueDrillPhase(12, "Retour au sol complet", "Déroule le dos vertèbre par vertèbre jusqu'au sol, puis redescends la charge à deux mains.", "Longue expiration.", "Fin propre et sécurisée.", 4)
            )
        ),

        // 2. HARDSTYLE SWING (5 key biomechanical phases)
        TechniqueDrill(
            id = "drill_swing",
            exerciseId = "kb_swing_two_hand",
            title = "Hardstyle Swing — Charnière & Puissance",
            subtitle = "Dissocie la charnière de hanche du squat et verrouille le dos.",
            recommendedEmptyHandFirst = false,
            scientificNote = "McGill & Marshall (2012) prouvent que la bonne charnière de hanche produit un cisaillement postérieur protecteur du rachis tout en recrutant >75 % MVC des fessiers.",
            phases = listOf(
                TechniqueDrillPhase(1, "Setup Triangle (Hike)", "Place la kettlebell à 30 cm devant tes pieds, incline la poignée vers toi, dorsaux engagés.", "Inspire profondément par le nez.", "Dos parfaitement plat, tibias presque verticaux.", 5),
                TechniqueDrillPhase(2, "Backswing haut entre les cuisses", "Lance la kettlebell haut au-dessus des genoux comme une passe de rugby.", "Maintiens la tension abdominale.", "Les avant-bras frôlent l'intérieur des cuisses (jamais sous les genoux).", 4),
                TechniqueDrillPhase(3, "Projection explosive des hanches", "Contracte violemment fessiers, quadriceps et abdos pour projeter les hanches vers l'avant.", "Expiration sèche et puissante : Tss !", "Planche debout parfaite : ne cambre jamais le bas du dos.", 4),
                TechniqueDrillPhase(4, "Flottaison sans effort des bras", "Laisse la kettlebell flotter à hauteur de poitrine, épaules basses et ancrées.", "Apnée brève au sommet.", "Les bras sont de simples cordes : zéro tirage des épaules.", 4),
                TechniqueDrillPhase(5, "Attente & Charnière tardive", "Attends que les avant-bras touchent les hanches avant de repousser les fesses en arrière.", "Inspire dans le backswing.", "Ne plie jamais le dos trop tôt quand la boule est encore haute.", 4)
            )
        ),

        // 3. KETTLEBELL CLEAN (5 phases to prevent forearm bang)
        TechniqueDrill(
            id = "drill_clean",
            exerciseId = "kb_clean",
            title = "Kettlebell Clean — Réception Rack sans choc",
            subtitle = "Apprends le trajet « Zip-Up » proche du corps sans frapper l'avant-bras.",
            recommendedEmptyHandFirst = false,
            scientificNote = "Manocchia et al. (2013) soulignent l'importance du Clean pour transférer la puissance des hanches vers tous les mouvements en position Rack (Press, Rack Squat).",
            phases = listOf(
                TechniqueDrillPhase(1, "Départ & Hike unilatéral", "Saisis la poignée d'une main, pouce vers l'arrière, épaule abaissée.", "Inspire dans le ventre.", "Épaules alignées : résiste à la rotation du buste.", 4),
                TechniqueDrillPhase(2, "Extension de hanches courte", "Pousse les hanches avec ~70 % de la puissance d'un swing.", "Expiration courte.", "Ne projette pas la kettlebell loin devant toi !", 4),
                TechniqueDrillPhase(3, "Tirage « Zip-Up » coude collé", "Tire le coude vers l'arrière et garde la main proche du nombril comme pour fermer un blouson.", "Gaine le tronc.", "La kettlebell monte quasi verticalement près du corps.", 4),
                TechniqueDrillPhase(4, "Insertion douce en Rack", "Glisse la main autour de la poignée en ouvrant légèrement les doigts : la boule glisse dans le creux du bras.", "Expire sec à la réception.", "Poignet droit, poing sous le menton, coude collé aux côtes.", 5),
                TechniqueDrillPhase(5, "Descente amortie", "Pousse légèrement le coude vers l'avant pour laisser la boule glisser dans le backswing.", "Inspire en amortissant.", "Contrôle la trajectoire jusqu'entre les cuisses.", 4)
            )
        ),

        // 4. GOBLET SQUAT TEMPO 3-1-1
        TechniqueDrill(
            id = "drill_goblet",
            exerciseId = "kb_goblet_squat",
            title = "Goblet Squat — Profondeur & Tempo 3-1-1",
            subtitle = "Utilise le contrepoids de la kettlebell pour un squat profond et sûr.",
            recommendedEmptyHandFirst = false,
            scientificNote = "Contreras et al. (2015) & Wilk et al. (2021) montrent que le tempo excentrique lent maximise le recrutement quadriceps/fessiers tout en protégeant le bas du dos.",
            phases = listOf(
                TechniqueDrillPhase(1, "Prise par les cornes & Bracing", "Colle la kettlebell au sternum, coudes pointés vers le bas, pieds ouverts à 15°.", "Inspire et verrouille les abdos.", "Poitrine fière, tout le pied ancré au sol.", 4),
                TechniqueDrillPhase(2, "Descente lente (3 secondes)", "Descends entre tes hanches en comptant 3… 2… 1… sans décoller les talons.", "Inspire tout au long de la descente.", "Genoux alignés dans l'axe des orteils.", 5),
                TechniqueDrillPhase(3, "Pause active en bas (1–2s)", "Coudes à l'intérieur des genoux, dos droit, zéro rebond passif.", "Maintiens le gainage.", "Sers-toi des coudes pour ouvrir légèrement les hanches.", 4),
                TechniqueDrillPhase(4, "Poussée verticale explosive", "Pousse fort sur tout le pied pour remonter et verrouille les fessiers en haut.", "Expire sur la remontée.", "Garde les épaules basses et le buste vertical.", 4)
            )
        )
    )

    fun findById(id: String): TechniqueDrill = drills.firstOrNull { it.id == id } ?: drills.first()
    fun findForExercise(exerciseId: String): TechniqueDrill? = drills.firstOrNull { it.exerciseId == exerciseId }
}
