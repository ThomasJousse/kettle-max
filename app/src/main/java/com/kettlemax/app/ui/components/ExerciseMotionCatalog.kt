package com.kettlemax.app.ui.components

import com.kettlemax.app.domain.model.AnimationKind

/**
 * Biomechanically accurate multi-phase motion catalog for all 44 Kettle Max exercises.
 * Every movement uses exact fixed-bone kinematics (AthleteProportions) and animates BOTH arms and legs.
 */
object ExerciseMotionCatalog {

    private const val GROUND_ANKLE = AthleteProportions.ANKLE_GROUND_Y

    private fun feet(frontX: Float, backX: Float = frontX - 0.036f, facingLeft: Boolean = false): Pair<LegControl, LegControl> {
        val bend = if (facingLeft) 1f else -1f
        return LegControl.FootTarget(Vec2(frontX, GROUND_ANKLE), kneeBendSign = bend, grounded = true) to
            LegControl.FootTarget(Vec2(backX, GROUND_ANKLE), kneeBendSign = bend, grounded = true)
    }

    fun specFor(kind: AnimationKind): ExerciseAnimationSpec = when (kind) {

        // ==================== HIP HINGE ====================
        AnimationKind.DEADLIFT -> {
            val (fLeg, bLeg) = feet(0.50f, 0.46f)
            val downArm = ArmControl.Angles(upperDeg = 92f, elbowFlexDeg = 2f)
            val upArm = ArmControl.Angles(upperDeg = 88f, elbowFlexDeg = 3f)
            ExerciseAnimationSpec(
                durationMs = 2600,
                activeZone = ActiveMuscleZone.POSTERIOR,
                keyframes = listOf(
                    RigKeyframe(
                        time = 0.00f, phaseLabel = "Prise au sol",
                        hip = Vec2(0.36f, 0.635f), torsoDeg = -34f, headOffsetDeg = 12f,
                        frontLeg = fLeg, backLeg = bLeg,
                        frontArm = downArm, backArm = downArm,
                        kb = KbSpec.Held(KbGripMode.HANG_DOWN)
                    ),
                    RigKeyframe(
                        time = 0.42f, phaseLabel = "Verrouillage debout",
                        hip = Vec2(0.49f, 0.545f), torsoDeg = -90f, headOffsetDeg = 0f,
                        frontLeg = fLeg, backLeg = bLeg,
                        frontArm = upArm, backArm = upArm,
                        kb = KbSpec.Held(KbGripMode.HANG_DOWN)
                    ),
                    RigKeyframe(
                        time = 0.58f, phaseLabel = "Fessiers serrés",
                        hip = Vec2(0.49f, 0.545f), torsoDeg = -90f, headOffsetDeg = 0f,
                        frontLeg = fLeg, backLeg = bLeg,
                        frontArm = upArm, backArm = upArm,
                        kb = KbSpec.Held(KbGripMode.HANG_DOWN)
                    ),
                    RigKeyframe(
                        time = 0.90f, phaseLabel = "Descente charnière",
                        hip = Vec2(0.36f, 0.635f), torsoDeg = -34f, headOffsetDeg = 12f,
                        frontLeg = fLeg, backLeg = bLeg,
                        frontArm = downArm, backArm = downArm,
                        kb = KbSpec.Held(KbGripMode.HANG_DOWN)
                    )
                )
            )
        }

        AnimationKind.SUITCASE_DEADLIFT -> {
            val (fLeg, bLeg) = feet(0.50f, 0.46f)
            ExerciseAnimationSpec(
                durationMs = 2600,
                activeZone = ActiveMuscleZone.POSTERIOR,
                keyframes = listOf(
                    RigKeyframe(
                        time = 0.00f, phaseLabel = "Saisie latérale",
                        hip = Vec2(0.36f, 0.635f), torsoDeg = -34f, headOffsetDeg = 10f,
                        frontLeg = fLeg, backLeg = bLeg,
                        frontArm = ArmControl.Angles(92f, 2f),
                        backArm = ArmControl.Angles(118f, -26f),
                        kb = KbSpec.Held(KbGripMode.HANG_DOWN)
                    ),
                    RigKeyframe(
                        time = 0.44f, phaseLabel = "Debout anti-inclinaison",
                        hip = Vec2(0.49f, 0.545f), torsoDeg = -90f, headOffsetDeg = 0f,
                        frontLeg = fLeg, backLeg = bLeg,
                        frontArm = ArmControl.Angles(90f, 2f),
                        backArm = ArmControl.Angles(68f, -18f),
                        kb = KbSpec.Held(KbGripMode.HANG_DOWN)
                    ),
                    RigKeyframe(
                        time = 0.58f, phaseLabel = "Épaules alignées",
                        hip = Vec2(0.49f, 0.545f), torsoDeg = -90f, headOffsetDeg = 0f,
                        frontLeg = fLeg, backLeg = bLeg,
                        frontArm = ArmControl.Angles(90f, 2f),
                        backArm = ArmControl.Angles(68f, -18f),
                        kb = KbSpec.Held(KbGripMode.HANG_DOWN)
                    ),
                    RigKeyframe(
                        time = 0.90f, phaseLabel = "Repose contrôlée",
                        hip = Vec2(0.36f, 0.635f), torsoDeg = -34f, headOffsetDeg = 10f,
                        frontLeg = fLeg, backLeg = bLeg,
                        frontArm = ArmControl.Angles(92f, 2f),
                        backArm = ArmControl.Angles(118f, -26f),
                        kb = KbSpec.Held(KbGripMode.HANG_DOWN)
                    )
                )
            )
        }

        AnimationKind.RDL -> {
            val (fLeg, bLeg) = feet(0.50f, 0.46f)
            ExerciseAnimationSpec(
                durationMs = 2800,
                activeZone = ActiveMuscleZone.POSTERIOR,
                keyframes = listOf(
                    RigKeyframe(
                        time = 0.00f, phaseLabel = "Départ debout",
                        hip = Vec2(0.49f, 0.546f), torsoDeg = -90f, headOffsetDeg = 0f,
                        frontLeg = fLeg, backLeg = bLeg,
                        frontArm = ArmControl.Angles(86f, 4f),
                        backArm = ArmControl.Angles(86f, 4f),
                        kb = KbSpec.Held(KbGripMode.HANG_DOWN)
                    ),
                    RigKeyframe(
                        time = 0.52f, phaseLabel = "Étirement ischios",
                        hip = Vec2(0.35f, 0.582f), torsoDeg = -18f, headOffsetDeg = 8f,
                        frontLeg = fLeg, backLeg = bLeg,
                        frontArm = ArmControl.Angles(95f, 3f),
                        backArm = ArmControl.Angles(95f, 3f),
                        kb = KbSpec.Held(KbGripMode.HANG_DOWN)
                    ),
                    RigKeyframe(
                        time = 0.64f, phaseLabel = "Dos plat contrôlé",
                        hip = Vec2(0.35f, 0.582f), torsoDeg = -18f, headOffsetDeg = 8f,
                        frontLeg = fLeg, backLeg = bLeg,
                        frontArm = ArmControl.Angles(95f, 3f),
                        backArm = ArmControl.Angles(95f, 3f),
                        kb = KbSpec.Held(KbGripMode.HANG_DOWN),
                        easingToNext = SegmentEasing.SNAP_OUT
                    )
                )
            )
        }

        AnimationKind.B_STANCE_RDL -> {
            // Front foot flat bearing 80% load, rear foot staggered behind on toes as kickstand
            val fLeg = LegControl.FootTarget(Vec2(0.54f, GROUND_ANKLE), -1f, grounded = true)
            val bLeg = LegControl.FootTarget(Vec2(0.36f, GROUND_ANKLE - 0.012f), -1f, grounded = true)
            ExerciseAnimationSpec(
                durationMs = 2800,
                activeZone = ActiveMuscleZone.POSTERIOR,
                keyframes = listOf(
                    RigKeyframe(
                        time = 0.00f, phaseLabel = "Appui décalé",
                        hip = Vec2(0.50f, 0.550f), torsoDeg = -90f, headOffsetDeg = 0f,
                        frontLeg = fLeg, backLeg = bLeg,
                        frontArm = ArmControl.Angles(86f, 4f),
                        backArm = ArmControl.Angles(102f, -18f),
                        kb = KbSpec.Held(KbGripMode.HANG_DOWN)
                    ),
                    RigKeyframe(
                        time = 0.52f, phaseLabel = "Charnière jambe avant",
                        hip = Vec2(0.39f, 0.588f), torsoDeg = -22f, headOffsetDeg = 10f,
                        frontLeg = fLeg, backLeg = bLeg,
                        frontArm = ArmControl.Angles(94f, 3f),
                        backArm = ArmControl.Angles(122f, -28f),
                        kb = KbSpec.Held(KbGripMode.HANG_DOWN)
                    ),
                    RigKeyframe(
                        time = 0.64f, phaseLabel = "Étirement fessier",
                        hip = Vec2(0.39f, 0.588f), torsoDeg = -22f, headOffsetDeg = 10f,
                        frontLeg = fLeg, backLeg = bLeg,
                        frontArm = ArmControl.Angles(94f, 3f),
                        backArm = ArmControl.Angles(122f, -28f),
                        kb = KbSpec.Held(KbGripMode.HANG_DOWN),
                        easingToNext = SegmentEasing.SNAP_OUT
                    )
                )
            )
        }

        AnimationKind.SINGLE_LEG_RDL -> {
            val stanceLeg = LegControl.FootTarget(Vec2(0.49f, GROUND_ANKLE), -1f, grounded = true)
            ExerciseAnimationSpec(
                durationMs = 3000,
                activeZone = ActiveMuscleZone.POSTERIOR,
                keyframes = listOf(
                    RigKeyframe(
                        time = 0.00f, phaseLabel = "Équilibre 1 jambe",
                        hip = Vec2(0.49f, 0.548f), torsoDeg = -90f, headOffsetDeg = 0f,
                        frontLeg = stanceLeg,
                        backLeg = LegControl.Angles(thighDeg = 98f, kneeFlexDeg = 14f, grounded = false),
                        frontArm = ArmControl.Angles(86f, 4f),
                        backArm = ArmControl.Angles(105f, -22f),
                        kb = KbSpec.Held(KbGripMode.HANG_DOWN)
                    ),
                    RigKeyframe(
                        time = 0.50f, phaseLabel = "Bascule en T",
                        hip = Vec2(0.46f, 0.562f), torsoDeg = -6f, headOffsetDeg = 6f,
                        frontLeg = stanceLeg,
                        backLeg = LegControl.Angles(thighDeg = 178f, kneeFlexDeg = 6f, grounded = false),
                        frontArm = ArmControl.Angles(92f, 2f),
                        backArm = ArmControl.Angles(132f, -28f),
                        kb = KbSpec.Held(KbGripMode.HANG_DOWN)
                    ),
                    RigKeyframe(
                        time = 0.62f, phaseLabel = "Bassin parallèle",
                        hip = Vec2(0.46f, 0.562f), torsoDeg = -6f, headOffsetDeg = 6f,
                        frontLeg = stanceLeg,
                        backLeg = LegControl.Angles(thighDeg = 178f, kneeFlexDeg = 6f, grounded = false),
                        frontArm = ArmControl.Angles(92f, 2f),
                        backArm = ArmControl.Angles(132f, -28f),
                        kb = KbSpec.Held(KbGripMode.HANG_DOWN)
                    )
                )
            )
        }

        // ==================== BALLISTICS ====================
        AnimationKind.SWING_TWO_HAND -> {
            val (fLeg, bLeg) = feet(0.48f, 0.44f)
            ExerciseAnimationSpec(
                durationMs = 1550,
                activeZone = ActiveMuscleZone.POSTERIOR,
                keyframes = listOf(
                    RigKeyframe(
                        time = 0.00f, phaseLabel = "Hike / Charnière",
                        hip = Vec2(0.34f, 0.596f), torsoDeg = -33f, headOffsetDeg = 12f,
                        frontLeg = fLeg, backLeg = bLeg,
                        frontArm = ArmControl.Angles(128f, 2f),
                        backArm = ArmControl.Angles(128f, 2f),
                        kb = KbSpec.Held(KbGripMode.ALIGN_FOREARM),
                        easingToNext = SegmentEasing.SNAP_OUT
                    ),
                    RigKeyframe(
                        time = 0.25f, phaseLabel = "Impulsion hanches",
                        hip = Vec2(0.48f, 0.548f), torsoDeg = -84f, headOffsetDeg = 0f,
                        frontLeg = fLeg, backLeg = bLeg,
                        frontArm = ArmControl.Angles(44f, 0f),
                        backArm = ArmControl.Angles(44f, 0f),
                        kb = KbSpec.Held(KbGripMode.ALIGN_FOREARM),
                        easingToNext = SegmentEasing.SMOOTH
                    ),
                    RigKeyframe(
                        time = 0.48f, phaseLabel = "Flottaison poitrine",
                        hip = Vec2(0.49f, 0.545f), torsoDeg = -90f, headOffsetDeg = 0f,
                        frontLeg = fLeg, backLeg = bLeg,
                        frontArm = ArmControl.Angles(4f, -2f),
                        backArm = ArmControl.Angles(4f, -2f),
                        kb = KbSpec.Held(KbGripMode.ALIGN_FOREARM),
                        easingToNext = SegmentEasing.SMOOTH
                    ),
                    RigKeyframe(
                        time = 0.72f, phaseLabel = "Attente hanches",
                        hip = Vec2(0.47f, 0.550f), torsoDeg = -84f, headOffsetDeg = 0f,
                        frontLeg = fLeg, backLeg = bLeg,
                        frontArm = ArmControl.Angles(66f, 2f),
                        backArm = ArmControl.Angles(66f, 2f),
                        kb = KbSpec.Held(KbGripMode.ALIGN_FOREARM),
                        easingToNext = SegmentEasing.EASE_IN_OUT_CUBIC
                    )
                )
            )
        }

        AnimationKind.SWING_ONE_ARM -> {
            val (fLeg, bLeg) = feet(0.48f, 0.44f)
            ExerciseAnimationSpec(
                durationMs = 1550,
                activeZone = ActiveMuscleZone.POSTERIOR,
                keyframes = listOf(
                    RigKeyframe(
                        time = 0.00f, phaseLabel = "Hike 1 bras",
                        hip = Vec2(0.34f, 0.596f), torsoDeg = -33f, headOffsetDeg = 12f,
                        frontLeg = fLeg, backLeg = bLeg,
                        frontArm = ArmControl.Angles(128f, 2f),
                        // Free arm swings naturally back-bent in counterbalance
                        backArm = ArmControl.Angles(118f, -28f),
                        kb = KbSpec.Held(KbGripMode.ALIGN_FOREARM),
                        easingToNext = SegmentEasing.SNAP_OUT
                    ),
                    RigKeyframe(
                        time = 0.25f, phaseLabel = "Impulsion hanches",
                        hip = Vec2(0.48f, 0.548f), torsoDeg = -84f, headOffsetDeg = 0f,
                        frontLeg = fLeg, backLeg = bLeg,
                        frontArm = ArmControl.Angles(44f, 0f),
                        backArm = ArmControl.Angles(72f, -34f),
                        kb = KbSpec.Held(KbGripMode.ALIGN_FOREARM)
                    ),
                    RigKeyframe(
                        time = 0.48f, phaseLabel = "Verrouillage anti-rotation",
                        hip = Vec2(0.49f, 0.545f), torsoDeg = -90f, headOffsetDeg = 0f,
                        frontLeg = fLeg, backLeg = bLeg,
                        frontArm = ArmControl.Angles(4f, -2f),
                        // Free arm mirrors forward rhythm with natural elbow bend
                        backArm = ArmControl.Angles(36f, -38f),
                        kb = KbSpec.Held(KbGripMode.ALIGN_FOREARM)
                    ),
                    RigKeyframe(
                        time = 0.72f, phaseLabel = "Descente contrôlée",
                        hip = Vec2(0.47f, 0.550f), torsoDeg = -84f, headOffsetDeg = 0f,
                        frontLeg = fLeg, backLeg = bLeg,
                        frontArm = ArmControl.Angles(66f, 2f),
                        backArm = ArmControl.Angles(84f, -32f),
                        kb = KbSpec.Held(KbGripMode.ALIGN_FOREARM)
                    )
                )
            )
        }

        AnimationKind.CLEAN -> {
            val (fLeg, bLeg) = feet(0.48f, 0.44f)
            ExerciseAnimationSpec(
                durationMs = 2200,
                activeZone = ActiveMuscleZone.FULL,
                keyframes = listOf(
                    RigKeyframe(
                        time = 0.00f, phaseLabel = "Hike court",
                        hip = Vec2(0.35f, 0.598f), torsoDeg = -35f, headOffsetDeg = 12f,
                        frontLeg = fLeg, backLeg = bLeg,
                        frontArm = ArmControl.Angles(124f, 6f),
                        backArm = ArmControl.Angles(116f, -26f),
                        kb = KbSpec.Held(KbGripMode.ALIGN_FOREARM),
                        easingToNext = SegmentEasing.SNAP_OUT
                    ),
                    RigKeyframe(
                        time = 0.28f, phaseLabel = "Tirage proche (Zip-up)",
                        hip = Vec2(0.48f, 0.548f), torsoDeg = -88f, headOffsetDeg = 0f,
                        frontLeg = fLeg, backLeg = bLeg,
                        // Elbow pulls tight to ribs, forearm zips straight up close to torso
                        frontArm = ArmControl.Angles(105f, -95f),
                        backArm = ArmControl.Angles(76f, -30f),
                        kb = KbSpec.Held(KbGripMode.RACK_FRONT),
                        easingToNext = SegmentEasing.SMOOTH
                    ),
                    RigKeyframe(
                        time = 0.46f, phaseLabel = "Réception Rack",
                        hip = Vec2(0.49f, 0.546f), torsoDeg = -90f, headOffsetDeg = 0f,
                        frontLeg = fLeg, backLeg = bLeg,
                        // Crisp tucked elbow against ribs, fist right at sternum/collarbone
                        frontArm = ArmControl.Angles(82f, -135f),
                        backArm = ArmControl.Angles(88f, -24f),
                        kb = KbSpec.Held(KbGripMode.RACK_FRONT)
                    ),
                    RigKeyframe(
                        time = 0.64f, phaseLabel = "Stabilisation Rack",
                        hip = Vec2(0.49f, 0.546f), torsoDeg = -90f, headOffsetDeg = 0f,
                        frontLeg = fLeg, backLeg = bLeg,
                        frontArm = ArmControl.Angles(82f, -135f),
                        backArm = ArmControl.Angles(88f, -24f),
                        kb = KbSpec.Held(KbGripMode.RACK_FRONT)
                    ),
                    RigKeyframe(
                        time = 0.80f, phaseLabel = "Relâchement contrôlé",
                        hip = Vec2(0.47f, 0.554f), torsoDeg = -82f, headOffsetDeg = 0f,
                        frontLeg = fLeg, backLeg = bLeg,
                        frontArm = ArmControl.Angles(66f, -20f),
                        backArm = ArmControl.Angles(88f, -24f),
                        kb = KbSpec.Held(KbGripMode.ALIGN_FOREARM)
                    )
                )
            )
        }

        AnimationKind.SNATCH -> {
            val (fLeg, bLeg) = feet(0.48f, 0.44f)
            ExerciseAnimationSpec(
                durationMs = 2200,
                activeZone = ActiveMuscleZone.FULL,
                keyframes = listOf(
                    RigKeyframe(
                        time = 0.00f, phaseLabel = "Hike explosif",
                        hip = Vec2(0.35f, 0.598f), torsoDeg = -34f, headOffsetDeg = 12f,
                        frontLeg = fLeg, backLeg = bLeg,
                        frontArm = ArmControl.Angles(124f, 4f),
                        backArm = ArmControl.Angles(118f, -26f),
                        kb = KbSpec.Held(KbGripMode.ALIGN_FOREARM),
                        easingToNext = SegmentEasing.SNAP_OUT
                    ),
                    RigKeyframe(
                        time = 0.22f, phaseLabel = "Tirage haut accéléré",
                        hip = Vec2(0.48f, 0.548f), torsoDeg = -88f, headOffsetDeg = 0f,
                        frontLeg = fLeg, backLeg = bLeg,
                        frontArm = ArmControl.Angles(32f, -86f),
                        backArm = ArmControl.Angles(78f, -32f),
                        kb = KbSpec.Held(KbGripMode.ALIGN_FOREARM),
                        easingToNext = SegmentEasing.SNAP_OUT
                    ),
                    RigKeyframe(
                        time = 0.42f, phaseLabel = "Verrouillage overhead",
                        hip = Vec2(0.49f, 0.545f), torsoDeg = -90f, headOffsetDeg = 0f,
                        frontLeg = fLeg, backLeg = bLeg,
                        frontArm = ArmControl.Angles(-88f, -2f),
                        backArm = ArmControl.Angles(86f, -26f),
                        kb = KbSpec.Held(KbGripMode.OVERHEAD_BACK)
                    ),
                    RigKeyframe(
                        time = 0.60f, phaseLabel = "Fixation bras tendu",
                        hip = Vec2(0.49f, 0.545f), torsoDeg = -90f, headOffsetDeg = 0f,
                        frontLeg = fLeg, backLeg = bLeg,
                        frontArm = ArmControl.Angles(-88f, -2f),
                        backArm = ArmControl.Angles(86f, -26f),
                        kb = KbSpec.Held(KbGripMode.OVERHEAD_BACK)
                    ),
                    RigKeyframe(
                        time = 0.78f, phaseLabel = "Descente fluide",
                        hip = Vec2(0.47f, 0.554f), torsoDeg = -82f, headOffsetDeg = 0f,
                        frontLeg = fLeg, backLeg = bLeg,
                        frontArm = ArmControl.Angles(42f, -32f),
                        backArm = ArmControl.Angles(86f, -28f),
                        kb = KbSpec.Held(KbGripMode.ALIGN_FOREARM)
                    )
                )
            )
        }

        // ==================== SQUATS & LOWER BODY ====================
        AnimationKind.GOBLET_SQUAT -> {
            val (fLeg, bLeg) = feet(0.50f, 0.46f)
            val gobletStand = ArmControl.ShoulderRelHand(Vec2(0.088f, 0.032f), elbowBendSign = 1f)
            val gobletDeep = ArmControl.ShoulderRelHand(Vec2(0.092f, 0.028f), elbowBendSign = 1f)
            ExerciseAnimationSpec(
                durationMs = 2600,
                activeZone = ActiveMuscleZone.QUADS,
                keyframes = listOf(
                    RigKeyframe(
                        time = 0.00f, phaseLabel = "Départ Goblet",
                        hip = Vec2(0.49f, 0.546f), torsoDeg = -89f, headOffsetDeg = 0f,
                        frontLeg = fLeg, backLeg = bLeg,
                        frontArm = gobletStand, backArm = gobletStand,
                        kb = KbSpec.Held(KbGripMode.RACK_FRONT)
                    ),
                    RigKeyframe(
                        time = 0.46f, phaseLabel = "Squat profond",
                        hip = Vec2(0.36f, 0.735f), torsoDeg = -66f, headOffsetDeg = 14f,
                        frontLeg = fLeg, backLeg = bLeg,
                        frontArm = gobletDeep, backArm = gobletDeep,
                        kb = KbSpec.Held(KbGripMode.RACK_FRONT)
                    ),
                    RigKeyframe(
                        time = 0.60f, phaseLabel = "Coudes entre genoux",
                        hip = Vec2(0.36f, 0.735f), torsoDeg = -66f, headOffsetDeg = 14f,
                        frontLeg = fLeg, backLeg = bLeg,
                        frontArm = gobletDeep, backArm = gobletDeep,
                        kb = KbSpec.Held(KbGripMode.RACK_FRONT),
                        easingToNext = SegmentEasing.SNAP_OUT
                    )
                )
            )
        }

        AnimationKind.RACK_SQUAT -> {
            val (fLeg, bLeg) = feet(0.50f, 0.46f)
            val rackArm = ArmControl.ShoulderRelHand(Vec2(0.074f, 0.014f), elbowBendSign = 1f)
            ExerciseAnimationSpec(
                durationMs = 2600,
                activeZone = ActiveMuscleZone.QUADS,
                keyframes = listOf(
                    RigKeyframe(
                        time = 0.00f, phaseLabel = "Position Rack",
                        hip = Vec2(0.49f, 0.546f), torsoDeg = -89f, headOffsetDeg = 0f,
                        frontLeg = fLeg, backLeg = bLeg,
                        frontArm = rackArm,
                        backArm = ArmControl.Angles(66f, -26f),
                        kb = KbSpec.Held(KbGripMode.RACK_FRONT)
                    ),
                    RigKeyframe(
                        time = 0.46f, phaseLabel = "Descente gainée",
                        hip = Vec2(0.36f, 0.735f), torsoDeg = -68f, headOffsetDeg = 12f,
                        frontLeg = fLeg, backLeg = bLeg,
                        frontArm = rackArm,
                        // Counterbalance free arm extends slightly forward-out as you squat!
                        backArm = ArmControl.Angles(36f, -20f),
                        kb = KbSpec.Held(KbGripMode.RACK_FRONT)
                    ),
                    RigKeyframe(
                        time = 0.60f, phaseLabel = "Buste vertical",
                        hip = Vec2(0.36f, 0.735f), torsoDeg = -68f, headOffsetDeg = 12f,
                        frontLeg = fLeg, backLeg = bLeg,
                        frontArm = rackArm,
                        backArm = ArmControl.Angles(36f, -20f),
                        kb = KbSpec.Held(KbGripMode.RACK_FRONT),
                        easingToNext = SegmentEasing.SNAP_OUT
                    )
                )
            )
        }

        AnimationKind.SUMO_SQUAT -> {
            // Wide 3/4 stance, feet planted wide with toes turned out, knees track outward as hips drop vertically
            val fLeg = LegControl.FootTarget(Vec2(0.64f, GROUND_ANKLE), kneeBendSign = -1f, grounded = true)
            val bLeg = LegControl.FootTarget(Vec2(0.36f, GROUND_ANKLE), kneeBendSign = 1f, grounded = true)
            val hangFront = ArmControl.ShoulderRelHand(Vec2(0.00f, 0.222f), elbowBendSign = 1f)
            val hangBack = ArmControl.ShoulderRelHand(Vec2(0.036f, 0.218f), elbowBendSign = 1f)
            ExerciseAnimationSpec(
                durationMs = 2600,
                activeZone = ActiveMuscleZone.QUADS,
                frontThreeQuarter = true,
                keyframes = listOf(
                    RigKeyframe(
                        time = 0.00f, phaseLabel = "Posture large",
                        hip = Vec2(0.50f, 0.576f), torsoDeg = -90f, headOffsetDeg = 0f,
                        frontLeg = fLeg, backLeg = bLeg,
                        frontArm = hangFront, backArm = hangBack,
                        kb = KbSpec.Held(KbGripMode.HANG_DOWN)
                    ),
                    RigKeyframe(
                        time = 0.48f, phaseLabel = "Descente Sumo",
                        hip = Vec2(0.50f, 0.735f), torsoDeg = -84f, headOffsetDeg = 0f,
                        frontLeg = fLeg, backLeg = bLeg,
                        frontArm = ArmControl.ShoulderRelHand(Vec2(0.01f, 0.215f), 1f),
                        backArm = ArmControl.ShoulderRelHand(Vec2(0.042f, 0.212f), 1f),
                        kb = KbSpec.Held(KbGripMode.HANG_DOWN)
                    ),
                    RigKeyframe(
                        time = 0.60f, phaseLabel = "Ouverture genoux",
                        hip = Vec2(0.50f, 0.735f), torsoDeg = -84f, headOffsetDeg = 0f,
                        frontLeg = fLeg, backLeg = bLeg,
                        frontArm = ArmControl.ShoulderRelHand(Vec2(0.01f, 0.215f), 1f),
                        backArm = ArmControl.ShoulderRelHand(Vec2(0.042f, 0.212f), 1f),
                        kb = KbSpec.Held(KbGripMode.HANG_DOWN),
                        easingToNext = SegmentEasing.SNAP_OUT
                    )
                )
            )
        }

        AnimationKind.REVERSE_LUNGE -> {
            val gobletArm = ArmControl.ShoulderRelHand(Vec2(0.086f, 0.028f), elbowBendSign = 1f)
            val frontPlanted = LegControl.FootTarget(Vec2(0.58f, GROUND_ANKLE), -1f, grounded = true)
            ExerciseAnimationSpec(
                durationMs = 2800,
                activeZone = ActiveMuscleZone.QUADS,
                keyframes = listOf(
                    RigKeyframe(
                        time = 0.00f, phaseLabel = "Départ debout",
                        hip = Vec2(0.56f, 0.546f), torsoDeg = -90f, headOffsetDeg = 0f,
                        frontLeg = frontPlanted,
                        backLeg = LegControl.FootTarget(Vec2(0.54f, GROUND_ANKLE), -1f, grounded = true),
                        frontArm = gobletArm, backArm = gobletArm,
                        kb = KbSpec.Held(KbGripMode.RACK_FRONT)
                    ),
                    RigKeyframe(
                        time = 0.24f, phaseLabel = "Pas en arrière",
                        hip = Vec2(0.50f, 0.605f), torsoDeg = -86f, headOffsetDeg = 0f,
                        frontLeg = frontPlanted,
                        // Rear foot lifts slightly while stepping back
                        backLeg = LegControl.FootTarget(Vec2(0.35f, GROUND_ANKLE - 0.032f), -1f, grounded = false),
                        frontArm = gobletArm, backArm = gobletArm,
                        kb = KbSpec.Held(KbGripMode.RACK_FRONT)
                    ),
                    RigKeyframe(
                        time = 0.50f, phaseLabel = "Fente basse 90°/90°",
                        hip = Vec2(0.45f, 0.706f), torsoDeg = -85f, headOffsetDeg = 0f,
                        frontLeg = frontPlanted,
                        backLeg = LegControl.FootTarget(Vec2(0.28f, GROUND_ANKLE - 0.008f), -1f, grounded = true),
                        frontArm = gobletArm, backArm = gobletArm,
                        kb = KbSpec.Held(KbGripMode.RACK_FRONT)
                    ),
                    RigKeyframe(
                        time = 0.64f, phaseLabel = "Poussée pied avant",
                        hip = Vec2(0.45f, 0.706f), torsoDeg = -85f, headOffsetDeg = 0f,
                        frontLeg = frontPlanted,
                        backLeg = LegControl.FootTarget(Vec2(0.28f, GROUND_ANKLE - 0.008f), -1f, grounded = true),
                        frontArm = gobletArm, backArm = gobletArm,
                        kb = KbSpec.Held(KbGripMode.RACK_FRONT),
                        easingToNext = SegmentEasing.SNAP_OUT
                    )
                )
            )
        }

        AnimationKind.SPLIT_SQUAT -> {
            // Feet stay planted stationary on two rails; pure vertical descent & ascent!
            val fLeg = LegControl.FootTarget(Vec2(0.61f, GROUND_ANKLE), -1f, grounded = true)
            val bLeg = LegControl.FootTarget(Vec2(0.29f, GROUND_ANKLE - 0.008f), -1f, grounded = true)
            val gobletArm = ArmControl.ShoulderRelHand(Vec2(0.086f, 0.028f), elbowBendSign = 1f)
            ExerciseAnimationSpec(
                durationMs = 2500,
                activeZone = ActiveMuscleZone.QUADS,
                keyframes = listOf(
                    RigKeyframe(
                        time = 0.00f, phaseLabel = "Fente haute fixe",
                        hip = Vec2(0.46f, 0.592f), torsoDeg = -88f, headOffsetDeg = 0f,
                        frontLeg = fLeg, backLeg = bLeg,
                        frontArm = gobletArm, backArm = gobletArm,
                        kb = KbSpec.Held(KbGripMode.RACK_FRONT)
                    ),
                    RigKeyframe(
                        time = 0.48f, phaseLabel = "Descente verticale",
                        hip = Vec2(0.46f, 0.712f), torsoDeg = -84f, headOffsetDeg = 0f,
                        frontLeg = fLeg, backLeg = bLeg,
                        frontArm = gobletArm, backArm = gobletArm,
                        kb = KbSpec.Held(KbGripMode.RACK_FRONT)
                    ),
                    RigKeyframe(
                        time = 0.60f, phaseLabel = "Genou frôle le sol",
                        hip = Vec2(0.46f, 0.712f), torsoDeg = -84f, headOffsetDeg = 0f,
                        frontLeg = fLeg, backLeg = bLeg,
                        frontArm = gobletArm, backArm = gobletArm,
                        kb = KbSpec.Held(KbGripMode.RACK_FRONT),
                        easingToNext = SegmentEasing.SNAP_OUT
                    )
                )
            )
        }

        AnimationKind.BULGARIAN_SPLIT_SQUAT -> {
            // Rear foot elevated cleanly on a bench behind the athlete!
            val fLeg = LegControl.FootTarget(Vec2(0.60f, GROUND_ANKLE), -1f, grounded = true)
            val bLeg = LegControl.FootTarget(Vec2(0.27f, 0.740f), -1f, grounded = false)
            ExerciseAnimationSpec(
                durationMs = 2600,
                activeZone = ActiveMuscleZone.QUADS,
                showRearBench = true,
                keyframes = listOf(
                    RigKeyframe(
                        time = 0.00f, phaseLabel = "Pied arrière surélevé",
                        hip = Vec2(0.48f, 0.580f), torsoDeg = -84f, headOffsetDeg = 4f,
                        frontLeg = fLeg, backLeg = bLeg,
                        frontArm = ArmControl.Angles(88f, 4f),
                        backArm = ArmControl.Angles(96f, -24f),
                        kb = KbSpec.Held(KbGripMode.HANG_DOWN)
                    ),
                    RigKeyframe(
                        time = 0.48f, phaseLabel = "Squat bulgare bas",
                        hip = Vec2(0.46f, 0.708f), torsoDeg = -76f, headOffsetDeg = 6f,
                        frontLeg = fLeg, backLeg = bLeg,
                        frontArm = ArmControl.Angles(90f, 4f),
                        backArm = ArmControl.Angles(82f, -34f),
                        kb = KbSpec.Held(KbGripMode.HANG_DOWN)
                    ),
                    RigKeyframe(
                        time = 0.60f, phaseLabel = "Poussée quad & fessier",
                        hip = Vec2(0.46f, 0.708f), torsoDeg = -76f, headOffsetDeg = 6f,
                        frontLeg = fLeg, backLeg = bLeg,
                        frontArm = ArmControl.Angles(90f, 4f),
                        backArm = ArmControl.Angles(82f, -34f),
                        kb = KbSpec.Held(KbGripMode.HANG_DOWN),
                        easingToNext = SegmentEasing.SNAP_OUT
                    )
                )
            )
        }

        AnimationKind.COSSACK_SQUAT -> {
            // Wide frontal stance: hips shift deep onto right bent leg while left leg stays locked straight!
            val rightFoot = LegControl.FootTarget(Vec2(0.72f, GROUND_ANKLE), kneeBendSign = -1f, grounded = true)
            val leftFoot = LegControl.FootTarget(Vec2(0.28f, GROUND_ANKLE), kneeBendSign = 1f, grounded = true)
            val gobletCenter = ArmControl.ShoulderRelHand(Vec2(0.04f, 0.048f), elbowBendSign = 1f)
            val gobletBack = ArmControl.ShoulderRelHand(Vec2(0.08f, 0.048f), elbowBendSign = -1f)
            ExerciseAnimationSpec(
                durationMs = 3000,
                activeZone = ActiveMuscleZone.QUADS,
                frontThreeQuarter = true,
                keyframes = listOf(
                    RigKeyframe(
                        time = 0.00f, phaseLabel = "Écartement large",
                        hip = Vec2(0.50f, 0.625f), torsoDeg = -90f, headOffsetDeg = 0f,
                        frontLeg = rightFoot, backLeg = leftFoot,
                        frontArm = gobletCenter, backArm = gobletBack,
                        kb = KbSpec.Held(KbGripMode.RACK_FRONT)
                    ),
                    RigKeyframe(
                        time = 0.46f, phaseLabel = "Cossack bas (jambe tendue)",
                        hip = Vec2(0.59f, 0.768f), torsoDeg = -78f, headOffsetDeg = 4f,
                        frontLeg = rightFoot, backLeg = leftFoot,
                        frontArm = ArmControl.ShoulderRelHand(Vec2(0.065f, 0.042f), 1f),
                        backArm = ArmControl.ShoulderRelHand(Vec2(0.105f, 0.042f), -1f),
                        kb = KbSpec.Held(KbGripMode.RACK_FRONT)
                    ),
                    RigKeyframe(
                        time = 0.60f, phaseLabel = "Adducteurs étirés",
                        hip = Vec2(0.59f, 0.768f), torsoDeg = -78f, headOffsetDeg = 4f,
                        frontLeg = rightFoot, backLeg = leftFoot,
                        frontArm = ArmControl.ShoulderRelHand(Vec2(0.065f, 0.042f), 1f),
                        backArm = ArmControl.ShoulderRelHand(Vec2(0.105f, 0.042f), -1f),
                        kb = KbSpec.Held(KbGripMode.RACK_FRONT)
                    )
                )
            )
        }

        AnimationKind.LATERAL_LUNGE -> {
            // Steps out dynamically to the right into a lateral hip hinge lunge, then drives back to center!
            val leftPlanted = LegControl.FootTarget(Vec2(0.32f, GROUND_ANKLE), kneeBendSign = 1f, grounded = true)
            val gobletFront = ArmControl.ShoulderRelHand(Vec2(0.045f, 0.045f), 1f)
            val gobletBack = ArmControl.ShoulderRelHand(Vec2(0.085f, 0.045f), -1f)
            ExerciseAnimationSpec(
                durationMs = 2800,
                activeZone = ActiveMuscleZone.QUADS,
                frontThreeQuarter = true,
                keyframes = listOf(
                    RigKeyframe(
                        time = 0.00f, phaseLabel = "Départ debout",
                        hip = Vec2(0.38f, 0.550f), torsoDeg = -90f, headOffsetDeg = 0f,
                        frontLeg = LegControl.FootTarget(Vec2(0.43f, GROUND_ANKLE), -1f, grounded = true),
                        backLeg = leftPlanted,
                        frontArm = gobletFront, backArm = gobletBack,
                        kb = KbSpec.Held(KbGripMode.RACK_FRONT)
                    ),
                    RigKeyframe(
                        time = 0.24f, phaseLabel = "Pas latéral",
                        hip = Vec2(0.49f, 0.615f), torsoDeg = -82f, headOffsetDeg = 0f,
                        frontLeg = LegControl.FootTarget(Vec2(0.66f, GROUND_ANKLE - 0.025f), -1f, grounded = false),
                        backLeg = leftPlanted,
                        frontArm = gobletFront, backArm = gobletBack,
                        kb = KbSpec.Held(KbGripMode.RACK_FRONT)
                    ),
                    RigKeyframe(
                        time = 0.50f, phaseLabel = "Fente latérale",
                        hip = Vec2(0.58f, 0.708f), torsoDeg = -74f, headOffsetDeg = 6f,
                        frontLeg = LegControl.FootTarget(Vec2(0.71f, GROUND_ANKLE), -1f, grounded = true),
                        backLeg = leftPlanted,
                        frontArm = gobletFront, backArm = gobletBack,
                        kb = KbSpec.Held(KbGripMode.RACK_FRONT)
                    ),
                    RigKeyframe(
                        time = 0.64f, phaseLabel = "Repoussée au centre",
                        hip = Vec2(0.58f, 0.708f), torsoDeg = -74f, headOffsetDeg = 6f,
                        frontLeg = LegControl.FootTarget(Vec2(0.71f, GROUND_ANKLE), -1f, grounded = true),
                        backLeg = leftPlanted,
                        frontArm = gobletFront, backArm = gobletBack,
                        kb = KbSpec.Held(KbGripMode.RACK_FRONT),
                        easingToNext = SegmentEasing.SNAP_OUT
                    )
                )
            )
        }

        // ==================== PUSH ====================
        AnimationKind.OVERHEAD_PRESS -> {
            val (fLeg, bLeg) = feet(0.50f, 0.46f)
            ExerciseAnimationSpec(
                durationMs = 2600,
                activeZone = ActiveMuscleZone.SHOULDERS,
                keyframes = listOf(
                    RigKeyframe(
                        time = 0.00f, phaseLabel = "Position Rack",
                        hip = Vec2(0.49f, 0.545f), torsoDeg = -90f, headOffsetDeg = 0f,
                        frontLeg = fLeg, backLeg = bLeg,
                        frontArm = ArmControl.ShoulderRelHand(Vec2(0.072f, 0.015f), 1f),
                        // Natural athletic tense brace down by hip (no stiff rod sticking out!)
                        backArm = ArmControl.Angles(92f, -22f),
                        kb = KbSpec.Held(KbGripMode.RACK_FRONT)
                    ),
                    RigKeyframe(
                        time = 0.24f, phaseLabel = "Poussée verticale",
                        hip = Vec2(0.49f, 0.545f), torsoDeg = -90f, headOffsetDeg = 0f,
                        frontLeg = fLeg, backLeg = bLeg,
                        frontArm = ArmControl.ShoulderRelHand(Vec2(0.052f, -0.105f), 1f),
                        backArm = ArmControl.Angles(84f, -30f),
                        kb = KbSpec.Held(KbGripMode.OVERHEAD_BACK)
                    ),
                    RigKeyframe(
                        time = 0.48f, phaseLabel = "Verrouillage overhead",
                        hip = Vec2(0.49f, 0.545f), torsoDeg = -90f, headOffsetDeg = 0f,
                        frontLeg = fLeg, backLeg = bLeg,
                        frontArm = ArmControl.ShoulderRelHand(Vec2(0.012f, -0.224f), 1f),
                        backArm = ArmControl.Angles(78f, -34f),
                        kb = KbSpec.Held(KbGripMode.OVERHEAD_BACK)
                    ),
                    RigKeyframe(
                        time = 0.62f, phaseLabel = "Biceps près oreille",
                        hip = Vec2(0.49f, 0.545f), torsoDeg = -90f, headOffsetDeg = 0f,
                        frontLeg = fLeg, backLeg = bLeg,
                        frontArm = ArmControl.ShoulderRelHand(Vec2(0.012f, -0.224f), 1f),
                        backArm = ArmControl.Angles(78f, -34f),
                        kb = KbSpec.Held(KbGripMode.OVERHEAD_BACK)
                    ),
                    RigKeyframe(
                        time = 0.82f, phaseLabel = "Descente active",
                        hip = Vec2(0.49f, 0.545f), torsoDeg = -90f, headOffsetDeg = 0f,
                        frontLeg = fLeg, backLeg = bLeg,
                        frontArm = ArmControl.ShoulderRelHand(Vec2(0.056f, -0.092f), 1f),
                        backArm = ArmControl.Angles(86f, -26f),
                        kb = KbSpec.Held(KbGripMode.RACK_FRONT)
                    )
                )
            )
        }

        AnimationKind.PUSH_PRESS -> {
            val (fLeg, bLeg) = feet(0.50f, 0.46f)
            ExerciseAnimationSpec(
                durationMs = 2400,
                activeZone = ActiveMuscleZone.SHOULDERS,
                keyframes = listOf(
                    RigKeyframe(
                        time = 0.00f, phaseLabel = "Position Rack",
                        hip = Vec2(0.49f, 0.545f), torsoDeg = -90f, headOffsetDeg = 0f,
                        frontLeg = fLeg, backLeg = bLeg,
                        frontArm = ArmControl.ShoulderRelHand(Vec2(0.072f, 0.015f), 1f),
                        backArm = ArmControl.Angles(92f, -22f),
                        kb = KbSpec.Held(KbGripMode.RACK_FRONT)
                    ),
                    RigKeyframe(
                        time = 0.18f, phaseLabel = "Dip genoux",
                        // Clear vertical quarter-squat dip while torso stays vertical!
                        hip = Vec2(0.46f, 0.618f), torsoDeg = -87f, headOffsetDeg = 0f,
                        frontLeg = fLeg, backLeg = bLeg,
                        frontArm = ArmControl.ShoulderRelHand(Vec2(0.074f, 0.018f), 1f),
                        backArm = ArmControl.Angles(98f, -32f),
                        kb = KbSpec.Held(KbGripMode.RACK_FRONT),
                        easingToNext = SegmentEasing.SNAP_OUT
                    ),
                    RigKeyframe(
                        time = 0.36f, phaseLabel = "Impulsion jambes → bras",
                        hip = Vec2(0.49f, 0.545f), torsoDeg = -90f, headOffsetDeg = 0f,
                        frontLeg = fLeg, backLeg = bLeg,
                        frontArm = ArmControl.ShoulderRelHand(Vec2(0.044f, -0.130f), 1f),
                        backArm = ArmControl.Angles(82f, -30f),
                        kb = KbSpec.Held(KbGripMode.OVERHEAD_BACK),
                        easingToNext = SegmentEasing.SNAP_OUT
                    ),
                    RigKeyframe(
                        time = 0.52f, phaseLabel = "Verrouillage haut",
                        hip = Vec2(0.49f, 0.545f), torsoDeg = -90f, headOffsetDeg = 0f,
                        frontLeg = fLeg, backLeg = bLeg,
                        frontArm = ArmControl.ShoulderRelHand(Vec2(0.012f, -0.224f), 1f),
                        backArm = ArmControl.Angles(78f, -34f),
                        kb = KbSpec.Held(KbGripMode.OVERHEAD_BACK)
                    ),
                    RigKeyframe(
                        time = 0.68f, phaseLabel = "Descente lente 3s",
                        hip = Vec2(0.49f, 0.545f), torsoDeg = -90f, headOffsetDeg = 0f,
                        frontLeg = fLeg, backLeg = bLeg,
                        frontArm = ArmControl.ShoulderRelHand(Vec2(0.056f, -0.095f), 1f),
                        backArm = ArmControl.Angles(86f, -26f),
                        kb = KbSpec.Held(KbGripMode.RACK_FRONT)
                    )
                )
            )
        }

        AnimationKind.BOTTOMS_UP_PRESS -> {
            val (fLeg, bLeg) = feet(0.50f, 0.46f)
            ExerciseAnimationSpec(
                durationMs = 2800,
                activeZone = ActiveMuscleZone.SHOULDERS,
                keyframes = listOf(
                    RigKeyframe(
                        time = 0.00f, phaseLabel = "Équilibre boule en haut",
                        hip = Vec2(0.49f, 0.545f), torsoDeg = -90f, headOffsetDeg = 0f,
                        frontLeg = fLeg, backLeg = bLeg,
                        frontArm = ArmControl.ShoulderRelHand(Vec2(0.092f, -0.005f), 1f),
                        backArm = ArmControl.Angles(92f, -24f),
                        kb = KbSpec.Held(KbGripMode.BOTTOMS_UP)
                    ),
                    RigKeyframe(
                        time = 0.25f, phaseLabel = "Poussée lente & grip",
                        hip = Vec2(0.49f, 0.545f), torsoDeg = -90f, headOffsetDeg = 0f,
                        frontLeg = fLeg, backLeg = bLeg,
                        frontArm = ArmControl.ShoulderRelHand(Vec2(0.068f, -0.105f), 1f),
                        backArm = ArmControl.Angles(84f, -30f),
                        kb = KbSpec.Held(KbGripMode.BOTTOMS_UP)
                    ),
                    RigKeyframe(
                        time = 0.50f, phaseLabel = "Stabilisation coiffe",
                        hip = Vec2(0.49f, 0.545f), torsoDeg = -90f, headOffsetDeg = 0f,
                        frontLeg = fLeg, backLeg = bLeg,
                        frontArm = ArmControl.ShoulderRelHand(Vec2(0.022f, -0.214f), 1f),
                        backArm = ArmControl.Angles(78f, -34f),
                        kb = KbSpec.Held(KbGripMode.BOTTOMS_UP)
                    ),
                    RigKeyframe(
                        time = 0.64f, phaseLabel = "Contrôle descente",
                        hip = Vec2(0.49f, 0.545f), torsoDeg = -90f, headOffsetDeg = 0f,
                        frontLeg = fLeg, backLeg = bLeg,
                        frontArm = ArmControl.ShoulderRelHand(Vec2(0.022f, -0.214f), 1f),
                        backArm = ArmControl.Angles(78f, -34f),
                        kb = KbSpec.Held(KbGripMode.BOTTOMS_UP)
                    )
                )
            )
        }

        AnimationKind.HALF_KNEELING_PRESS -> {
            // Knight stance: rear knee resting squarely on floor, front shin vertical 90°!
            val fLeg = LegControl.FootTarget(Vec2(0.62f, GROUND_ANKLE), -1f, grounded = true)
            val bLeg = LegControl.FootTarget(Vec2(0.30f, GROUND_ANKLE - 0.008f), -1f, grounded = true)
            ExerciseAnimationSpec(
                durationMs = 2600,
                activeZone = ActiveMuscleZone.SHOULDERS,
                keyframes = listOf(
                    RigKeyframe(
                        time = 0.00f, phaseLabel = "Chevalier Rack",
                        hip = Vec2(0.46f, 0.706f), torsoDeg = -90f, headOffsetDeg = 0f,
                        frontLeg = fLeg, backLeg = bLeg,
                        frontArm = ArmControl.ShoulderRelHand(Vec2(0.072f, 0.015f), 1f),
                        backArm = ArmControl.Angles(92f, -24f),
                        kb = KbSpec.Held(KbGripMode.RACK_FRONT)
                    ),
                    RigKeyframe(
                        time = 0.25f, phaseLabel = "Poussée sans cambrer",
                        hip = Vec2(0.46f, 0.706f), torsoDeg = -90f, headOffsetDeg = 0f,
                        frontLeg = fLeg, backLeg = bLeg,
                        frontArm = ArmControl.ShoulderRelHand(Vec2(0.052f, -0.105f), 1f),
                        backArm = ArmControl.Angles(84f, -30f),
                        kb = KbSpec.Held(KbGripMode.OVERHEAD_BACK)
                    ),
                    RigKeyframe(
                        time = 0.50f, phaseLabel = "Verrouillage gainé",
                        hip = Vec2(0.46f, 0.706f), torsoDeg = -90f, headOffsetDeg = 0f,
                        frontLeg = fLeg, backLeg = bLeg,
                        frontArm = ArmControl.ShoulderRelHand(Vec2(0.012f, -0.224f), 1f),
                        backArm = ArmControl.Angles(78f, -34f),
                        kb = KbSpec.Held(KbGripMode.OVERHEAD_BACK)
                    ),
                    RigKeyframe(
                        time = 0.64f, phaseLabel = "Retour contrôlé",
                        hip = Vec2(0.46f, 0.706f), torsoDeg = -90f, headOffsetDeg = 0f,
                        frontLeg = fLeg, backLeg = bLeg,
                        frontArm = ArmControl.ShoulderRelHand(Vec2(0.012f, -0.224f), 1f),
                        backArm = ArmControl.Angles(78f, -34f),
                        kb = KbSpec.Held(KbGripMode.OVERHEAD_BACK)
                    )
                )
            )
        }

        AnimationKind.FLOOR_PRESS -> {
            val fLeg = LegControl.FootTarget(Vec2(0.76f, GROUND_ANKLE), -1f, grounded = true)
            val bLeg = LegControl.FootTarget(Vec2(0.73f, GROUND_ANKLE), -1f, grounded = true)
            // Free arm rests anchored along floor for anti-rotation stability
            val anchorArm = ArmControl.WorldHand(Vec2(0.49f, 0.858f), elbowBendSign = 1f)
            ExerciseAnimationSpec(
                durationMs = 2500,
                activeZone = ActiveMuscleZone.SHOULDERS,
                keyframes = listOf(
                    RigKeyframe(
                        time = 0.00f, phaseLabel = "Coude posé au sol",
                        hip = Vec2(0.57f, 0.840f), torsoDeg = -176f, headOffsetDeg = 18f,
                        frontLeg = fLeg, backLeg = bLeg,
                        // Elbow rests on mat slightly toward hips, forearm strictly vertical!
                        frontArm = ArmControl.Angles(upperDeg = 12f, elbowFlexDeg = -102f),
                        backArm = anchorArm,
                        kb = KbSpec.Held(KbGripMode.OVERHEAD_BACK)
                    ),
                    RigKeyframe(
                        time = 0.45f, phaseLabel = "Poussée plafond",
                        hip = Vec2(0.57f, 0.840f), torsoDeg = -176f, headOffsetDeg = 18f,
                        frontLeg = fLeg, backLeg = bLeg,
                        frontArm = ArmControl.Angles(upperDeg = -84f, elbowFlexDeg = -4f),
                        backArm = anchorArm,
                        kb = KbSpec.Held(KbGripMode.OVERHEAD_BACK)
                    ),
                    RigKeyframe(
                        time = 0.58f, phaseLabel = "Verrouillage triceps",
                        hip = Vec2(0.57f, 0.840f), torsoDeg = -176f, headOffsetDeg = 18f,
                        frontLeg = fLeg, backLeg = bLeg,
                        frontArm = ArmControl.Angles(upperDeg = -84f, elbowFlexDeg = -4f),
                        backArm = anchorArm,
                        kb = KbSpec.Held(KbGripMode.OVERHEAD_BACK)
                    ),
                    RigKeyframe(
                        time = 0.90f, phaseLabel = "Descente contrôlée",
                        hip = Vec2(0.57f, 0.840f), torsoDeg = -176f, headOffsetDeg = 18f,
                        frontLeg = fLeg, backLeg = bLeg,
                        frontArm = ArmControl.Angles(upperDeg = 12f, elbowFlexDeg = -102f),
                        backArm = anchorArm,
                        kb = KbSpec.Held(KbGripMode.OVERHEAD_BACK)
                    )
                )
            )
        }

        AnimationKind.CRUSH_GRIP_PRESS -> {
            // Both hands crush the sphere symmetrically over sternum!
            val fLeg = LegControl.FootTarget(Vec2(0.76f, GROUND_ANKLE), -1f, grounded = true)
            val bLeg = LegControl.FootTarget(Vec2(0.73f, GROUND_ANKLE), -1f, grounded = true)
            val bottomArm = ArmControl.Angles(upperDeg = 14f, elbowFlexDeg = -104f)
            val topArm = ArmControl.Angles(upperDeg = -82f, elbowFlexDeg = -6f)
            ExerciseAnimationSpec(
                durationMs = 2600,
                activeZone = ActiveMuscleZone.SHOULDERS,
                keyframes = listOf(
                    RigKeyframe(
                        time = 0.00f, phaseLabel = "Écraser la boule (bas)",
                        hip = Vec2(0.57f, 0.840f), torsoDeg = -176f, headOffsetDeg = 18f,
                        frontLeg = fLeg, backLeg = bLeg,
                        frontArm = bottomArm, backArm = bottomArm,
                        kb = KbSpec.Held(KbGripMode.BOTTOMS_UP)
                    ),
                    RigKeyframe(
                        time = 0.46f, phaseLabel = "Poussée serrée 2 mains",
                        hip = Vec2(0.57f, 0.840f), torsoDeg = -176f, headOffsetDeg = 18f,
                        frontLeg = fLeg, backLeg = bLeg,
                        frontArm = topArm, backArm = topArm,
                        kb = KbSpec.Held(KbGripMode.BOTTOMS_UP)
                    ),
                    RigKeyframe(
                        time = 0.60f, phaseLabel = "Contraction pecs",
                        hip = Vec2(0.57f, 0.840f), torsoDeg = -176f, headOffsetDeg = 18f,
                        frontLeg = fLeg, backLeg = bLeg,
                        frontArm = topArm, backArm = topArm,
                        kb = KbSpec.Held(KbGripMode.BOTTOMS_UP)
                    ),
                    RigKeyframe(
                        time = 0.90f, phaseLabel = "Excentrique lent",
                        hip = Vec2(0.57f, 0.840f), torsoDeg = -176f, headOffsetDeg = 18f,
                        frontLeg = fLeg, backLeg = bLeg,
                        frontArm = bottomArm, backArm = bottomArm,
                        kb = KbSpec.Held(KbGripMode.BOTTOMS_UP)
                    )
                )
            )
        }

        AnimationKind.HALO -> {
            // 360° smooth orbit around the head — straight statue stance, bell passes BEHIND neck at t=0.50!
            val fLeg = LegControl.FootTarget(Vec2(0.55f, GROUND_ANKLE), -1f, grounded = true)
            val bLeg = LegControl.FootTarget(Vec2(0.45f, GROUND_ANKLE), 1f, grounded = true)
            ExerciseAnimationSpec(
                durationMs = 2800,
                activeZone = ActiveMuscleZone.SHOULDERS,
                frontThreeQuarter = true,
                keyframes = listOf(
                    RigKeyframe(
                        time = 0.00f, phaseLabel = "Devant visage",
                        hip = Vec2(0.50f, 0.542f), torsoDeg = -90f, headOffsetDeg = 0f,
                        frontLeg = fLeg, backLeg = bLeg,
                        frontArm = ArmControl.ShoulderRelHand(Vec2(0.082f, -0.042f), 1f),
                        backArm = ArmControl.ShoulderRelHand(Vec2(0.118f, -0.046f), 1f),
                        kb = KbSpec.Held(KbGripMode.BOTTOMS_UP, behindBody = false)
                    ),
                    RigKeyframe(
                        time = 0.25f, phaseLabel = "Passage oreille",
                        hip = Vec2(0.50f, 0.542f), torsoDeg = -90f, headOffsetDeg = 0f,
                        frontLeg = fLeg, backLeg = bLeg,
                        frontArm = ArmControl.ShoulderRelHand(Vec2(0.056f, -0.106f), 1f),
                        backArm = ArmControl.ShoulderRelHand(Vec2(0.094f, -0.104f), 1f),
                        kb = KbSpec.Held(KbGripMode.BOTTOMS_UP, behindBody = false)
                    ),
                    RigKeyframe(
                        time = 0.50f, phaseLabel = "Derrière la nuque",
                        hip = Vec2(0.50f, 0.542f), torsoDeg = -90f, headOffsetDeg = 0f,
                        frontLeg = fLeg, backLeg = bLeg,
                        // Elbows lift high as bell dips behind nape of neck!
                        frontArm = ArmControl.ShoulderRelHand(Vec2(-0.068f, -0.072f), -1f),
                        backArm = ArmControl.ShoulderRelHand(Vec2(-0.022f, -0.076f), -1f),
                        kb = KbSpec.Held(KbGripMode.BOTTOMS_UP, behindBody = true)
                    ),
                    RigKeyframe(
                        time = 0.75f, phaseLabel = "Retour autre côté",
                        hip = Vec2(0.50f, 0.542f), torsoDeg = -90f, headOffsetDeg = 0f,
                        frontLeg = fLeg, backLeg = bLeg,
                        frontArm = ArmControl.ShoulderRelHand(Vec2(-0.022f, -0.104f), 1f),
                        backArm = ArmControl.ShoulderRelHand(Vec2(0.022f, -0.106f), 1f),
                        kb = KbSpec.Held(KbGripMode.BOTTOMS_UP, behindBody = false)
                    )
                )
            )
        }

        // ==================== PULL ====================
        AnimationKind.SINGLE_ARM_ROW -> {
            // Classic 3-point staggered row: free hand braces solidly on front thigh/knee, working elbow pulls high to hip!
            val fLeg = LegControl.FootTarget(Vec2(0.56f, GROUND_ANKLE), -1f, grounded = true)
            val bLeg = LegControl.FootTarget(Vec2(0.30f, GROUND_ANKLE), -1f, grounded = true)
            val braceHand = ArmControl.WorldHand(Vec2(0.525f, 0.700f), elbowBendSign = 1f)
            ExerciseAnimationSpec(
                durationMs = 2400,
                activeZone = ActiveMuscleZone.BACK,
                keyframes = listOf(
                    RigKeyframe(
                        time = 0.00f, phaseLabel = "Bras tendu bas",
                        hip = Vec2(0.38f, 0.605f), torsoDeg = -25f, headOffsetDeg = 12f,
                        frontLeg = fLeg, backLeg = bLeg,
                        frontArm = ArmControl.Angles(92f, 2f),
                        backArm = braceHand,
                        kb = KbSpec.Held(KbGripMode.HANG_DOWN)
                    ),
                    RigKeyframe(
                        time = 0.44f, phaseLabel = "Tirage coude → hanche",
                        hip = Vec2(0.38f, 0.605f), torsoDeg = -25f, headOffsetDeg = 12f,
                        frontLeg = fLeg, backLeg = bLeg,
                        // Elbow pulls high & back past ribs, forearm stays vertical!
                        frontArm = ArmControl.Angles(162f, -76f),
                        backArm = braceHand,
                        kb = KbSpec.Held(KbGripMode.HANG_DOWN)
                    ),
                    RigKeyframe(
                        time = 0.58f, phaseLabel = "Pause omoplate serrée",
                        hip = Vec2(0.38f, 0.605f), torsoDeg = -25f, headOffsetDeg = 12f,
                        frontLeg = fLeg, backLeg = bLeg,
                        frontArm = ArmControl.Angles(162f, -76f),
                        backArm = braceHand,
                        kb = KbSpec.Held(KbGripMode.HANG_DOWN)
                    ),
                    RigKeyframe(
                        time = 0.90f, phaseLabel = "Descente contrôlée",
                        hip = Vec2(0.38f, 0.605f), torsoDeg = -25f, headOffsetDeg = 12f,
                        frontLeg = fLeg, backLeg = bLeg,
                        frontArm = ArmControl.Angles(92f, 2f),
                        backArm = braceHand,
                        kb = KbSpec.Held(KbGripMode.HANG_DOWN)
                    )
                )
            )
        }

        AnimationKind.TWO_HAND_ROW -> {
            // Symmetrical 2-hand bent-over row: BOTH elbows pull tightly up and back to navel/hips!
            val (fLeg, bLeg) = feet(0.50f, 0.46f)
            val lowArm = ArmControl.Angles(92f, 2f)
            val rowArm = ArmControl.Angles(156f, -70f)
            ExerciseAnimationSpec(
                durationMs = 2400,
                activeZone = ActiveMuscleZone.BACK,
                keyframes = listOf(
                    RigKeyframe(
                        time = 0.00f, phaseLabel = "Charnière 45°",
                        hip = Vec2(0.35f, 0.602f), torsoDeg = -34f, headOffsetDeg = 12f,
                        frontLeg = fLeg, backLeg = bLeg,
                        frontArm = lowArm, backArm = lowArm,
                        kb = KbSpec.Held(KbGripMode.HANG_DOWN)
                    ),
                    RigKeyframe(
                        time = 0.44f, phaseLabel = "Tirage 2 mains",
                        hip = Vec2(0.35f, 0.602f), torsoDeg = -34f, headOffsetDeg = 12f,
                        frontLeg = fLeg, backLeg = bLeg,
                        frontArm = rowArm, backArm = rowArm,
                        kb = KbSpec.Held(KbGripMode.HANG_DOWN)
                    ),
                    RigKeyframe(
                        time = 0.58f, phaseLabel = "Serrage omoplates",
                        hip = Vec2(0.35f, 0.602f), torsoDeg = -34f, headOffsetDeg = 12f,
                        frontLeg = fLeg, backLeg = bLeg,
                        frontArm = rowArm, backArm = rowArm,
                        kb = KbSpec.Held(KbGripMode.HANG_DOWN)
                    ),
                    RigKeyframe(
                        time = 0.90f, phaseLabel = "Extension contrôlée",
                        hip = Vec2(0.35f, 0.602f), torsoDeg = -34f, headOffsetDeg = 12f,
                        frontLeg = fLeg, backLeg = bLeg,
                        frontArm = lowArm, backArm = lowArm,
                        kb = KbSpec.Held(KbGripMode.HANG_DOWN)
                    )
                )
            )
        }

        AnimationKind.GORILLA_ROW -> {
            // Wide deep hip-hinge stance: pulling arm rows explosively from floor to hip while opposite arm braces low
            val fLeg = LegControl.FootTarget(Vec2(0.54f, GROUND_ANKLE), -1f, grounded = true)
            val bLeg = LegControl.FootTarget(Vec2(0.43f, GROUND_ANKLE), -1f, grounded = true)
            ExerciseAnimationSpec(
                durationMs = 2200,
                activeZone = ActiveMuscleZone.BACK,
                keyframes = listOf(
                    RigKeyframe(
                        time = 0.00f, phaseLabel = "Départ au sol",
                        hip = Vec2(0.34f, 0.635f), torsoDeg = -22f, headOffsetDeg = 14f,
                        frontLeg = fLeg, backLeg = bLeg,
                        frontArm = ArmControl.Angles(92f, 2f),
                        backArm = ArmControl.Angles(98f, -10f),
                        kb = KbSpec.Held(KbGripMode.HANG_DOWN),
                        easingToNext = SegmentEasing.SNAP_OUT
                    ),
                    RigKeyframe(
                        time = 0.40f, phaseLabel = "Tirage Gorilla explosif",
                        hip = Vec2(0.34f, 0.635f), torsoDeg = -22f, headOffsetDeg = 14f,
                        frontLeg = fLeg, backLeg = bLeg,
                        frontArm = ArmControl.Angles(165f, -78f),
                        backArm = ArmControl.Angles(88f, 4f),
                        kb = KbSpec.Held(KbGripMode.HANG_DOWN)
                    ),
                    RigKeyframe(
                        time = 0.56f, phaseLabel = "Gainage dos plat",
                        hip = Vec2(0.34f, 0.635f), torsoDeg = -22f, headOffsetDeg = 14f,
                        frontLeg = fLeg, backLeg = bLeg,
                        frontArm = ArmControl.Angles(165f, -78f),
                        backArm = ArmControl.Angles(88f, 4f),
                        kb = KbSpec.Held(KbGripMode.HANG_DOWN)
                    ),
                    RigKeyframe(
                        time = 0.88f, phaseLabel = "Repose au sol",
                        hip = Vec2(0.34f, 0.635f), torsoDeg = -22f, headOffsetDeg = 14f,
                        frontLeg = fLeg, backLeg = bLeg,
                        frontArm = ArmControl.Angles(92f, 2f),
                        backArm = ArmControl.Angles(98f, -10f),
                        kb = KbSpec.Held(KbGripMode.HANG_DOWN)
                    )
                )
            )
        }

        AnimationKind.HIGH_PULL -> {
            // Hinge hike -> explosive hip snap -> elbow drives straight BACK & UP (lawnmower pull) at chest height!
            val (fLeg, bLeg) = feet(0.48f, 0.44f)
            ExerciseAnimationSpec(
                durationMs = 1700,
                activeZone = ActiveMuscleZone.BACK,
                keyframes = listOf(
                    RigKeyframe(
                        time = 0.00f, phaseLabel = "Hike / Charnière",
                        hip = Vec2(0.34f, 0.596f), torsoDeg = -33f, headOffsetDeg = 12f,
                        frontLeg = fLeg, backLeg = bLeg,
                        frontArm = ArmControl.Angles(126f, 2f),
                        backArm = ArmControl.Angles(116f, -26f),
                        kb = KbSpec.Held(KbGripMode.ALIGN_FOREARM),
                        easingToNext = SegmentEasing.SNAP_OUT
                    ),
                    RigKeyframe(
                        time = 0.24f, phaseLabel = "Impulsion hanches",
                        hip = Vec2(0.48f, 0.548f), torsoDeg = -86f, headOffsetDeg = 0f,
                        frontLeg = fLeg, backLeg = bLeg,
                        frontArm = ArmControl.Angles(68f, -22f),
                        backArm = ArmControl.Angles(76f, -32f),
                        kb = KbSpec.Held(KbGripMode.ALIGN_FOREARM),
                        easingToNext = SegmentEasing.SNAP_OUT
                    ),
                    RigKeyframe(
                        time = 0.46f, phaseLabel = "Coude tiré en arrière",
                        hip = Vec2(0.49f, 0.545f), torsoDeg = -90f, headOffsetDeg = 0f,
                        frontLeg = fLeg, backLeg = bLeg,
                        // Elbow shoots cleanly back at rib/shoulder height, forearm horizontal forward!
                        frontArm = ArmControl.Angles(145f, -148f),
                        backArm = ArmControl.Angles(54f, -36f),
                        kb = KbSpec.Held(KbGripMode.ALIGN_FOREARM)
                    ),
                    RigKeyframe(
                        time = 0.68f, phaseLabel = "Repoussée avant",
                        hip = Vec2(0.48f, 0.548f), torsoDeg = -86f, headOffsetDeg = 0f,
                        frontLeg = fLeg, backLeg = bLeg,
                        frontArm = ArmControl.Angles(52f, -10f),
                        backArm = ArmControl.Angles(76f, -28f),
                        kb = KbSpec.Held(KbGripMode.ALIGN_FOREARM)
                    )
                )
            )
        }

        AnimationKind.PULLOVER -> {
            // Lying supine: arms pivot in a true circular arc from vertical chest -> behind head -> pull back!
            val fLeg = LegControl.FootTarget(Vec2(0.79f, GROUND_ANKLE), -1f, grounded = true)
            val bLeg = LegControl.FootTarget(Vec2(0.76f, GROUND_ANKLE), -1f, grounded = true)
            val topArm = ArmControl.Angles(upperDeg = -86f, elbowFlexDeg = -10f)
            val backStretch = ArmControl.Angles(upperDeg = -168f, elbowFlexDeg = -14f)
            ExerciseAnimationSpec(
                durationMs = 2800,
                activeZone = ActiveMuscleZone.BACK,
                keyframes = listOf(
                    RigKeyframe(
                        time = 0.00f, phaseLabel = "Bras au-dessus poitrine",
                        hip = Vec2(0.60f, 0.840f), torsoDeg = -176f, headOffsetDeg = 16f,
                        frontLeg = fLeg, backLeg = bLeg,
                        frontArm = topArm, backArm = topArm,
                        kb = KbSpec.Held(KbGripMode.ALIGN_FOREARM)
                    ),
                    RigKeyframe(
                        time = 0.48f, phaseLabel = "Descente derrière tête",
                        hip = Vec2(0.60f, 0.840f), torsoDeg = -176f, headOffsetDeg = 16f,
                        frontLeg = fLeg, backLeg = bLeg,
                        frontArm = backStretch, backArm = backStretch,
                        kb = KbSpec.Held(KbGripMode.ALIGN_FOREARM)
                    ),
                    RigKeyframe(
                        time = 0.60f, phaseLabel = "Lombaires plaquées",
                        hip = Vec2(0.60f, 0.840f), torsoDeg = -176f, headOffsetDeg = 16f,
                        frontLeg = fLeg, backLeg = bLeg,
                        frontArm = backStretch, backArm = backStretch,
                        kb = KbSpec.Held(KbGripMode.ALIGN_FOREARM),
                        easingToNext = SegmentEasing.SNAP_OUT
                    )
                )
            )
        }

        // ==================== GLUTE BRIDGE ====================
        AnimationKind.GLUTE_BRIDGE -> {
            // Supine hip extension: heels stay planted, elbows flex naturally as hips drive to straight shoulder-hip-knee line!
            val fLeg = LegControl.FootTarget(Vec2(0.77f, GROUND_ANKLE), -1f, grounded = true)
            val bLeg = LegControl.FootTarget(Vec2(0.74f, GROUND_ANKLE), -1f, grounded = true)
            ExerciseAnimationSpec(
                durationMs = 2600,
                activeZone = ActiveMuscleZone.POSTERIOR,
                keyframes = listOf(
                    RigKeyframe(
                        time = 0.00f, phaseLabel = "Départ au sol",
                        hip = Vec2(0.56f, 0.842f), torsoDeg = -176f, headOffsetDeg = 16f,
                        frontLeg = fLeg, backLeg = bLeg,
                        frontArm = ArmControl.WorldHand(Vec2(0.55f, 0.785f), 1f),
                        backArm = ArmControl.WorldHand(Vec2(0.53f, 0.785f), 1f),
                        kb = KbSpec.OnHips
                    ),
                    RigKeyframe(
                        time = 0.44f, phaseLabel = "Extension hanches",
                        // Continuous unwrapped angle -176 -> -208 keeps shoulder grounded on mat as hips drive up!
                        hip = Vec2(0.55f, 0.720f), torsoDeg = -208f, headOffsetDeg = 32f,
                        frontLeg = fLeg, backLeg = bLeg,
                        frontArm = ArmControl.WorldHand(Vec2(0.54f, 0.665f), 1f),
                        backArm = ArmControl.WorldHand(Vec2(0.52f, 0.665f), 1f),
                        kb = KbSpec.OnHips
                    ),
                    RigKeyframe(
                        time = 0.60f, phaseLabel = "Contraction fessiers 1s",
                        hip = Vec2(0.55f, 0.720f), torsoDeg = -208f, headOffsetDeg = 32f,
                        frontLeg = fLeg, backLeg = bLeg,
                        frontArm = ArmControl.WorldHand(Vec2(0.54f, 0.665f), 1f),
                        backArm = ArmControl.WorldHand(Vec2(0.52f, 0.665f), 1f),
                        kb = KbSpec.OnHips
                    ),
                    RigKeyframe(
                        time = 0.90f, phaseLabel = "Descente lente",
                        hip = Vec2(0.56f, 0.842f), torsoDeg = -176f, headOffsetDeg = 16f,
                        frontLeg = fLeg, backLeg = bLeg,
                        frontArm = ArmControl.WorldHand(Vec2(0.55f, 0.785f), 1f),
                        backArm = ArmControl.WorldHand(Vec2(0.53f, 0.785f), 1f),
                        kb = KbSpec.OnHips
                    )
                )
            )
        }

        // ==================== CORE, TGU & CARRIES ====================
        AnimationKind.HALF_TGU -> {
            // Supine -> Roll to elbow -> Tall sit on hand -> High Hip Bridge -> Return!
            // Kettlebell arm remains locked STRICTLY VERTICAL throughout every phase!
            val verticalKbArm = ArmControl.Angles(upperDeg = -90f, elbowFlexDeg = 0f)
            val bentLeg = LegControl.FootTarget(Vec2(0.73f, GROUND_ANKLE), -1f, grounded = true)
            val straightLeg = LegControl.FootTarget(Vec2(0.84f, GROUND_ANKLE - 0.004f), -1f, grounded = true)
            ExerciseAnimationSpec(
                durationMs = 4200,
                activeZone = ActiveMuscleZone.FULL,
                keyframes = listOf(
                    RigKeyframe(
                        time = 0.00f, phaseLabel = "1. Allongé bras verrouillé",
                        hip = Vec2(0.54f, 0.842f), torsoDeg = -176f, headOffsetDeg = 32f,
                        frontLeg = bentLeg, backLeg = straightLeg,
                        frontArm = verticalKbArm,
                        backArm = ArmControl.WorldHand(Vec2(0.24f, GROUND_ANKLE - 0.004f), 1f),
                        kb = KbSpec.Held(KbGripMode.OVERHEAD_BACK)
                    ),
                    RigKeyframe(
                        time = 0.22f, phaseLabel = "2. Appui coude",
                        hip = Vec2(0.54f, 0.836f), torsoDeg = -144f, headOffsetDeg = 20f,
                        frontLeg = bentLeg, backLeg = straightLeg,
                        frontArm = verticalKbArm,
                        backArm = ArmControl.WorldHand(Vec2(0.27f, GROUND_ANKLE - 0.004f), 1f),
                        kb = KbSpec.Held(KbGripMode.OVERHEAD_BACK)
                    ),
                    RigKeyframe(
                        time = 0.44f, phaseLabel = "3. Assis main tendue",
                        hip = Vec2(0.54f, 0.830f), torsoDeg = -118f, headOffsetDeg = 14f,
                        frontLeg = bentLeg, backLeg = straightLeg,
                        frontArm = verticalKbArm,
                        backArm = ArmControl.WorldHand(Vec2(0.35f, GROUND_ANKLE - 0.004f), 1f),
                        kb = KbSpec.Held(KbGripMode.OVERHEAD_BACK)
                    ),
                    RigKeyframe(
                        time = 0.66f, phaseLabel = "4. Pont de hanche haut",
                        hip = Vec2(0.55f, 0.720f), torsoDeg = -156f, headOffsetDeg = 26f,
                        frontLeg = bentLeg, backLeg = straightLeg,
                        frontArm = verticalKbArm,
                        backArm = ArmControl.WorldHand(Vec2(0.34f, GROUND_ANKLE - 0.004f), 1f),
                        kb = KbSpec.Held(KbGripMode.OVERHEAD_BACK)
                    ),
                    RigKeyframe(
                        time = 0.84f, phaseLabel = "Retour contrôlé",
                        hip = Vec2(0.54f, 0.836f), torsoDeg = -144f, headOffsetDeg = 20f,
                        frontLeg = bentLeg, backLeg = straightLeg,
                        frontArm = verticalKbArm,
                        backArm = ArmControl.WorldHand(Vec2(0.27f, GROUND_ANKLE - 0.004f), 1f),
                        kb = KbSpec.Held(KbGripMode.OVERHEAD_BACK)
                    )
                )
            )
        }

        AnimationKind.TURKISH_GET_UP -> {
            // Full 6-stage Turkish Get-Up: Supine -> Elbow -> Hand -> Bridge -> Half-Kneeling -> Full Standing -> Return!
            val verticalKbArm = ArmControl.Angles(upperDeg = -90f, elbowFlexDeg = 0f)
            ExerciseAnimationSpec(
                durationMs = 5600,
                activeZone = ActiveMuscleZone.FULL,
                keyframes = listOf(
                    RigKeyframe(
                        time = 0.00f, phaseLabel = "1. Départ au sol",
                        hip = Vec2(0.53f, 0.842f), torsoDeg = -176f, headOffsetDeg = 32f,
                        frontLeg = LegControl.FootTarget(Vec2(0.71f, GROUND_ANKLE), -1f, grounded = true),
                        backLeg = LegControl.FootTarget(Vec2(0.83f, GROUND_ANKLE - 0.004f), -1f, grounded = true),
                        frontArm = verticalKbArm,
                        backArm = ArmControl.WorldHand(Vec2(0.24f, GROUND_ANKLE - 0.004f), 1f),
                        kb = KbSpec.Held(KbGripMode.OVERHEAD_BACK)
                    ),
                    RigKeyframe(
                        time = 0.16f, phaseLabel = "2. Appui coude → main",
                        hip = Vec2(0.53f, 0.832f), torsoDeg = -124f, headOffsetDeg = 16f,
                        frontLeg = LegControl.FootTarget(Vec2(0.71f, GROUND_ANKLE), -1f, grounded = true),
                        backLeg = LegControl.FootTarget(Vec2(0.83f, GROUND_ANKLE - 0.004f), -1f, grounded = true),
                        frontArm = verticalKbArm,
                        backArm = ArmControl.WorldHand(Vec2(0.34f, GROUND_ANKLE - 0.004f), 1f),
                        kb = KbSpec.Held(KbGripMode.OVERHEAD_BACK)
                    ),
                    RigKeyframe(
                        time = 0.34f, phaseLabel = "3. Pont & passage jambe",
                        hip = Vec2(0.54f, 0.720f), torsoDeg = -156f, headOffsetDeg = 26f,
                        frontLeg = LegControl.FootTarget(Vec2(0.70f, GROUND_ANKLE), -1f, grounded = true),
                        backLeg = LegControl.FootTarget(Vec2(0.55f, GROUND_ANKLE - 0.015f), -1f, grounded = false),
                        frontArm = verticalKbArm,
                        backArm = ArmControl.WorldHand(Vec2(0.34f, GROUND_ANKLE - 0.004f), 1f),
                        kb = KbSpec.Held(KbGripMode.OVERHEAD_BACK)
                    ),
                    RigKeyframe(
                        time = 0.54f, phaseLabel = "4. Position chevalier",
                        hip = Vec2(0.47f, 0.704f), torsoDeg = -90f, headOffsetDeg = 0f,
                        frontLeg = LegControl.FootTarget(Vec2(0.63f, GROUND_ANKLE), -1f, grounded = true),
                        backLeg = LegControl.FootTarget(Vec2(0.31f, GROUND_ANKLE - 0.008f), -1f, grounded = true),
                        frontArm = verticalKbArm,
                        backArm = ArmControl.Angles(88f, -24f),
                        kb = KbSpec.Held(KbGripMode.OVERHEAD_BACK)
                    ),
                    RigKeyframe(
                        time = 0.74f, phaseLabel = "5. Debout verrouillé",
                        hip = Vec2(0.50f, 0.545f), torsoDeg = -90f, headOffsetDeg = 0f,
                        frontLeg = LegControl.FootTarget(Vec2(0.52f, GROUND_ANKLE), -1f, grounded = true),
                        backLeg = LegControl.FootTarget(Vec2(0.48f, GROUND_ANKLE), -1f, grounded = true),
                        frontArm = verticalKbArm,
                        backArm = ArmControl.Angles(84f, -22f),
                        kb = KbSpec.Held(KbGripMode.OVERHEAD_BACK)
                    ),
                    RigKeyframe(
                        time = 0.88f, phaseLabel = "6. Retour fente → sol",
                        hip = Vec2(0.47f, 0.704f), torsoDeg = -90f, headOffsetDeg = 0f,
                        frontLeg = LegControl.FootTarget(Vec2(0.63f, GROUND_ANKLE), -1f, grounded = true),
                        backLeg = LegControl.FootTarget(Vec2(0.31f, GROUND_ANKLE - 0.008f), -1f, grounded = true),
                        frontArm = verticalKbArm,
                        backArm = ArmControl.Angles(88f, -24f),
                        kb = KbSpec.Held(KbGripMode.OVERHEAD_BACK)
                    )
                )
            )
        }

        AnimationKind.SUITCASE_CARRY -> {
            // Smooth 4-keyframe walking gait with knee lift, opposite free-arm swing, rock-solid vertical trunk!
            val loadedArm = ArmControl.Angles(90f, 2f)
            ExerciseAnimationSpec(
                durationMs = 1700,
                activeZone = ActiveMuscleZone.CORE,
                showTrajectory = false,
                keyframes = listOf(
                    RigKeyframe(
                        time = 0.00f, phaseLabel = "Marche gainée",
                        hip = Vec2(0.50f, 0.556f), torsoDeg = -90f, headOffsetDeg = 0f,
                        frontLeg = LegControl.FootTarget(Vec2(0.60f, GROUND_ANKLE), -1f, grounded = true),
                        backLeg = LegControl.FootTarget(Vec2(0.39f, GROUND_ANKLE - 0.006f), -1f, grounded = true),
                        frontArm = loadedArm,
                        backArm = ArmControl.Angles(112f, -24f),
                        kb = KbSpec.Held(KbGripMode.HANG_DOWN)
                    ),
                    RigKeyframe(
                        time = 0.25f, phaseLabel = "Pas droit",
                        hip = Vec2(0.50f, 0.546f), torsoDeg = -90f, headOffsetDeg = 0f,
                        frontLeg = LegControl.FootTarget(Vec2(0.49f, GROUND_ANKLE), -1f, grounded = true),
                        // Passing swing leg bends knee naturally!
                        backLeg = LegControl.FootTarget(Vec2(0.52f, GROUND_ANKLE - 0.048f), -1f, grounded = false),
                        frontArm = loadedArm,
                        backArm = ArmControl.Angles(86f, -22f),
                        kb = KbSpec.Held(KbGripMode.HANG_DOWN)
                    ),
                    RigKeyframe(
                        time = 0.50f, phaseLabel = "Épaules horizontales",
                        hip = Vec2(0.50f, 0.556f), torsoDeg = -90f, headOffsetDeg = 0f,
                        frontLeg = LegControl.FootTarget(Vec2(0.39f, GROUND_ANKLE - 0.006f), -1f, grounded = true),
                        backLeg = LegControl.FootTarget(Vec2(0.60f, GROUND_ANKLE), -1f, grounded = true),
                        frontArm = loadedArm,
                        backArm = ArmControl.Angles(64f, -28f),
                        kb = KbSpec.Held(KbGripMode.HANG_DOWN)
                    ),
                    RigKeyframe(
                        time = 0.75f, phaseLabel = "Pas gauche",
                        hip = Vec2(0.50f, 0.546f), torsoDeg = -90f, headOffsetDeg = 0f,
                        frontLeg = LegControl.FootTarget(Vec2(0.52f, GROUND_ANKLE - 0.048f), -1f, grounded = false),
                        backLeg = LegControl.FootTarget(Vec2(0.49f, GROUND_ANKLE), -1f, grounded = true),
                        frontArm = loadedArm,
                        backArm = ArmControl.Angles(88f, -22f),
                        kb = KbSpec.Held(KbGripMode.HANG_DOWN)
                    )
                )
            )
        }

        AnimationKind.RACK_CARRY -> {
            val rackArm = ArmControl.ShoulderRelHand(Vec2(0.072f, 0.015f), 1f)
            ExerciseAnimationSpec(
                durationMs = 1700,
                activeZone = ActiveMuscleZone.CORE,
                showTrajectory = false,
                keyframes = listOf(
                    RigKeyframe(
                        time = 0.00f, phaseLabel = "Marche en Rack",
                        hip = Vec2(0.50f, 0.556f), torsoDeg = -90f, headOffsetDeg = 0f,
                        frontLeg = LegControl.FootTarget(Vec2(0.60f, GROUND_ANKLE), -1f, grounded = true),
                        backLeg = LegControl.FootTarget(Vec2(0.39f, GROUND_ANKLE - 0.006f), -1f, grounded = true),
                        frontArm = rackArm,
                        backArm = ArmControl.Angles(108f, -24f),
                        kb = KbSpec.Held(KbGripMode.RACK_FRONT)
                    ),
                    RigKeyframe(
                        time = 0.25f, phaseLabel = "Côtes abaissées",
                        hip = Vec2(0.50f, 0.546f), torsoDeg = -90f, headOffsetDeg = 0f,
                        frontLeg = LegControl.FootTarget(Vec2(0.49f, GROUND_ANKLE), -1f, grounded = true),
                        backLeg = LegControl.FootTarget(Vec2(0.52f, GROUND_ANKLE - 0.048f), -1f, grounded = false),
                        frontArm = rackArm,
                        backArm = ArmControl.Angles(84f, -22f),
                        kb = KbSpec.Held(KbGripMode.RACK_FRONT)
                    ),
                    RigKeyframe(
                        time = 0.50f, phaseLabel = "Gainage anti-latéral",
                        hip = Vec2(0.50f, 0.556f), torsoDeg = -90f, headOffsetDeg = 0f,
                        frontLeg = LegControl.FootTarget(Vec2(0.39f, GROUND_ANKLE - 0.006f), -1f, grounded = true),
                        backLeg = LegControl.FootTarget(Vec2(0.60f, GROUND_ANKLE), -1f, grounded = true),
                        frontArm = rackArm,
                        backArm = ArmControl.Angles(62f, -28f),
                        kb = KbSpec.Held(KbGripMode.RACK_FRONT)
                    ),
                    RigKeyframe(
                        time = 0.75f, phaseLabel = "Pas contrôlé",
                        hip = Vec2(0.50f, 0.546f), torsoDeg = -90f, headOffsetDeg = 0f,
                        frontLeg = LegControl.FootTarget(Vec2(0.52f, GROUND_ANKLE - 0.048f), -1f, grounded = false),
                        backLeg = LegControl.FootTarget(Vec2(0.49f, GROUND_ANKLE), -1f, grounded = true),
                        frontArm = rackArm,
                        backArm = ArmControl.Angles(86f, -22f),
                        kb = KbSpec.Held(KbGripMode.RACK_FRONT)
                    )
                )
            )
        }

        AnimationKind.PLANK_PULL_THROUGH -> {
            // Rigid high-plank (straight line head-shoulder-hip-ankle): back hand stays planted on floor, front hand drags KB!
            val fLeg = LegControl.FootTarget(Vec2(0.84f, GROUND_ANKLE - 0.004f), kneeBendSign = 1f, grounded = true)
            val bLeg = LegControl.FootTarget(Vec2(0.80f, GROUND_ANKLE - 0.004f), kneeBendSign = 1f, grounded = true)
            val plantedBackArm = ArmControl.WorldHand(Vec2(0.36f, GROUND_ANKLE - 0.004f), elbowBendSign = -1f)
            ExerciseAnimationSpec(
                durationMs = 2600,
                activeZone = ActiveMuscleZone.CORE,
                keyframes = listOf(
                    RigKeyframe(
                        time = 0.00f, phaseLabel = "Planche haute fixe",
                        hip = Vec2(0.55f, 0.715f), torsoDeg = -162f, headOffsetDeg = -6f,
                        frontLeg = fLeg, backLeg = bLeg,
                        frontArm = ArmControl.WorldHand(Vec2(0.43f, GROUND_ANKLE - 0.032f), -1f),
                        backArm = plantedBackArm,
                        kb = KbSpec.OnFloor(0.43f),
                        facingLeft = true
                    ),
                    RigKeyframe(
                        time = 0.44f, phaseLabel = "Tirage latéral sous buste",
                        hip = Vec2(0.55f, 0.715f), torsoDeg = -162f, headOffsetDeg = -6f,
                        frontLeg = fLeg, backLeg = bLeg,
                        frontArm = ArmControl.WorldHand(Vec2(0.24f, GROUND_ANKLE - 0.032f), -1f),
                        backArm = plantedBackArm,
                        kb = KbSpec.OnFloor(0.24f),
                        facingLeft = true
                    ),
                    RigKeyframe(
                        time = 0.58f, phaseLabel = "Bassin immobile",
                        hip = Vec2(0.55f, 0.715f), torsoDeg = -162f, headOffsetDeg = -6f,
                        frontLeg = fLeg, backLeg = bLeg,
                        frontArm = ArmControl.WorldHand(Vec2(0.24f, GROUND_ANKLE - 0.032f), -1f),
                        backArm = plantedBackArm,
                        kb = KbSpec.OnFloor(0.24f),
                        facingLeft = true
                    ),
                    RigKeyframe(
                        time = 0.90f, phaseLabel = "Retour côté opposé",
                        hip = Vec2(0.55f, 0.715f), torsoDeg = -162f, headOffsetDeg = -6f,
                        frontLeg = fLeg, backLeg = bLeg,
                        frontArm = ArmControl.WorldHand(Vec2(0.43f, GROUND_ANKLE - 0.032f), -1f),
                        backArm = plantedBackArm,
                        kb = KbSpec.OnFloor(0.43f),
                        facingLeft = true
                    )
                )
            )
        }

        AnimationKind.DEAD_BUG -> {
            // Lying supine: BOTH arms hold KB vertically above chest, legs alternate smoothly from 90° tabletop -> extended!
            val verticalArms = ArmControl.Angles(upperDeg = -88f, elbowFlexDeg = -2f)
            val tabletopLeg = LegControl.Angles(thighDeg = -90f, kneeFlexDeg = 90f, grounded = false)
            val extendedLeg = LegControl.Angles(thighDeg = -6f, kneeFlexDeg = 4f, grounded = false)
            ExerciseAnimationSpec(
                durationMs = 3000,
                activeZone = ActiveMuscleZone.CORE,
                showTrajectory = false,
                keyframes = listOf(
                    RigKeyframe(
                        time = 0.00f, phaseLabel = "Chaise renversée 90°",
                        hip = Vec2(0.54f, 0.840f), torsoDeg = -176f, headOffsetDeg = 16f,
                        frontLeg = tabletopLeg, backLeg = tabletopLeg,
                        frontArm = verticalArms, backArm = verticalArms,
                        kb = KbSpec.Held(KbGripMode.OVERHEAD_BACK)
                    ),
                    RigKeyframe(
                        time = 0.25f, phaseLabel = "Allongement jambe droite",
                        hip = Vec2(0.54f, 0.840f), torsoDeg = -176f, headOffsetDeg = 16f,
                        frontLeg = extendedLeg, backLeg = tabletopLeg,
                        frontArm = verticalArms, backArm = verticalArms,
                        kb = KbSpec.Held(KbGripMode.OVERHEAD_BACK)
                    ),
                    RigKeyframe(
                        time = 0.50f, phaseLabel = "Lombaires collées",
                        hip = Vec2(0.54f, 0.840f), torsoDeg = -176f, headOffsetDeg = 16f,
                        frontLeg = tabletopLeg, backLeg = tabletopLeg,
                        frontArm = verticalArms, backArm = verticalArms,
                        kb = KbSpec.Held(KbGripMode.OVERHEAD_BACK)
                    ),
                    RigKeyframe(
                        time = 0.75f, phaseLabel = "Allongement jambe gauche",
                        hip = Vec2(0.54f, 0.840f), torsoDeg = -176f, headOffsetDeg = 16f,
                        frontLeg = tabletopLeg, backLeg = extendedLeg,
                        frontArm = verticalArms, backArm = verticalArms,
                        kb = KbSpec.Held(KbGripMode.OVERHEAD_BACK)
                    )
                )
            )
        }

        AnimationKind.SLINGSHOT -> {
            // 360° orbit around the hips/waist with front/back pass-through, straight braced legs!
            val fLeg = LegControl.FootTarget(Vec2(0.55f, GROUND_ANKLE), -1f, grounded = true)
            val bLeg = LegControl.FootTarget(Vec2(0.45f, GROUND_ANKLE), 1f, grounded = true)
            ExerciseAnimationSpec(
                durationMs = 2400,
                activeZone = ActiveMuscleZone.CORE,
                frontThreeQuarter = true,
                keyframes = listOf(
                    RigKeyframe(
                        time = 0.00f, phaseLabel = "Passage devant",
                        hip = Vec2(0.50f, 0.542f), torsoDeg = -90f, headOffsetDeg = 0f,
                        frontLeg = fLeg, backLeg = bLeg,
                        frontArm = ArmControl.ShoulderRelHand(Vec2(0.036f, 0.212f), 1f),
                        backArm = ArmControl.ShoulderRelHand(Vec2(0.068f, 0.210f), 1f),
                        kb = KbSpec.Held(KbGripMode.HANG_DOWN, behindBody = false)
                    ),
                    RigKeyframe(
                        time = 0.25f, phaseLabel = "Contour hanche droite",
                        hip = Vec2(0.50f, 0.542f), torsoDeg = -90f, headOffsetDeg = 0f,
                        frontLeg = fLeg, backLeg = bLeg,
                        frontArm = ArmControl.ShoulderRelHand(Vec2(0.118f, 0.186f), 1f),
                        backArm = ArmControl.ShoulderRelHand(Vec2(0.020f, 0.198f), 1f),
                        kb = KbSpec.Held(KbGripMode.HANG_DOWN, behindBody = false)
                    ),
                    RigKeyframe(
                        time = 0.50f, phaseLabel = "Passage derrière le dos",
                        hip = Vec2(0.50f, 0.542f), torsoDeg = -90f, headOffsetDeg = 0f,
                        frontLeg = fLeg, backLeg = bLeg,
                        frontArm = ArmControl.ShoulderRelHand(Vec2(-0.044f, 0.208f), 1f),
                        backArm = ArmControl.ShoulderRelHand(Vec2(-0.008f, 0.206f), 1f),
                        kb = KbSpec.Held(KbGripMode.HANG_DOWN, behindBody = true)
                    ),
                    RigKeyframe(
                        time = 0.75f, phaseLabel = "Contour hanche gauche",
                        hip = Vec2(0.50f, 0.542f), torsoDeg = -90f, headOffsetDeg = 0f,
                        frontLeg = fLeg, backLeg = bLeg,
                        frontArm = ArmControl.ShoulderRelHand(Vec2(-0.105f, 0.190f), 1f),
                        backArm = ArmControl.ShoulderRelHand(Vec2(-0.045f, 0.196f), 1f),
                        kb = KbSpec.Held(KbGripMode.HANG_DOWN, behindBody = false)
                    )
                )
            )
        }

        AnimationKind.KNEELING_CHOP -> {
            // Half-kneeling knight stance: BOTH hands drive KB diagonally from low hip up across chest to high shoulder!
            val fLeg = LegControl.FootTarget(Vec2(0.62f, GROUND_ANKLE), -1f, grounded = true)
            val bLeg = LegControl.FootTarget(Vec2(0.30f, GROUND_ANKLE - 0.008f), -1f, grounded = true)
            val lowPos = ArmControl.ShoulderRelHand(Vec2(0.092f, 0.165f), 1f)
            val midPos = ArmControl.ShoulderRelHand(Vec2(0.115f, 0.025f), 1f)
            val highPos = ArmControl.ShoulderRelHand(Vec2(-0.032f, -0.145f), 1f)
            ExerciseAnimationSpec(
                durationMs = 2600,
                activeZone = ActiveMuscleZone.CORE,
                keyframes = listOf(
                    RigKeyframe(
                        time = 0.00f, phaseLabel = "Hanche basse",
                        hip = Vec2(0.46f, 0.706f), torsoDeg = -90f, headOffsetDeg = 0f,
                        frontLeg = fLeg, backLeg = bLeg,
                        frontArm = lowPos, backArm = lowPos,
                        kb = KbSpec.Held(KbGripMode.HANG_DOWN)
                    ),
                    RigKeyframe(
                        time = 0.24f, phaseLabel = "Diagonale poitrine",
                        hip = Vec2(0.46f, 0.706f), torsoDeg = -90f, headOffsetDeg = 0f,
                        frontLeg = fLeg, backLeg = bLeg,
                        frontArm = midPos, backArm = midPos,
                        kb = KbSpec.Held(KbGripMode.RACK_FRONT)
                    ),
                    RigKeyframe(
                        time = 0.48f, phaseLabel = "Épaule haute opposée",
                        hip = Vec2(0.46f, 0.706f), torsoDeg = -90f, headOffsetDeg = 0f,
                        frontLeg = fLeg, backLeg = bLeg,
                        frontArm = highPos, backArm = highPos,
                        kb = KbSpec.Held(KbGripMode.BOTTOMS_UP)
                    ),
                    RigKeyframe(
                        time = 0.62f, phaseLabel = "Bassin verrouillé",
                        hip = Vec2(0.46f, 0.706f), torsoDeg = -90f, headOffsetDeg = 0f,
                        frontLeg = fLeg, backLeg = bLeg,
                        frontArm = highPos, backArm = highPos,
                        kb = KbSpec.Held(KbGripMode.BOTTOMS_UP)
                    ),
                    RigKeyframe(
                        time = 0.82f, phaseLabel = "Retour contrôlé",
                        hip = Vec2(0.46f, 0.706f), torsoDeg = -90f, headOffsetDeg = 0f,
                        frontLeg = fLeg, backLeg = bLeg,
                        frontArm = midPos, backArm = midPos,
                        kb = KbSpec.Held(KbGripMode.RACK_FRONT)
                    )
                )
            )
        }

        // ==================== WARM-UP & COOLDOWN MOBILITY ====================
        AnimationKind.MOBILITY_CAT_COW -> {
            // Tabletop hands & knees: real curved spine rounding (Cat) & arching (Cow) with matching head tilt!
            val fLeg = LegControl.FootTarget(Vec2(0.75f, GROUND_ANKLE - 0.008f), kneeBendSign = 1f, grounded = true)
            val bLeg = LegControl.FootTarget(Vec2(0.72f, GROUND_ANKLE - 0.008f), kneeBendSign = 1f, grounded = true)
            val handPlant = ArmControl.WorldHand(Vec2(0.38f, GROUND_ANKLE - 0.004f), elbowBendSign = -1f)
            ExerciseAnimationSpec(
                durationMs = 3000,
                activeZone = ActiveMuscleZone.BACK,
                showTrajectory = false,
                keyframes = listOf(
                    RigKeyframe(
                        time = 0.00f, phaseLabel = "Position Vache (creux)",
                        hip = Vec2(0.60f, 0.700f), torsoDeg = -180f, headOffsetDeg = 34f, spineCurve = -0.042f,
                        frontLeg = fLeg, backLeg = bLeg,
                        frontArm = handPlant, backArm = handPlant,
                        kb = KbSpec.None, facingLeft = true
                    ),
                    RigKeyframe(
                        time = 0.50f, phaseLabel = "Position Chat (dos rond)",
                        hip = Vec2(0.60f, 0.692f), torsoDeg = -176f, headOffsetDeg = -34f, spineCurve = 0.048f,
                        frontLeg = fLeg, backLeg = bLeg,
                        frontArm = handPlant, backArm = handPlant,
                        kb = KbSpec.None, facingLeft = true
                    )
                )
            )
        }

        AnimationKind.MOBILITY_HIP_CIRCLE -> {
            val (fLeg, bLeg) = feet(0.50f, 0.46f)
            val handsOnHips = ArmControl.ShoulderRelHand(Vec2(-0.012f, 0.165f), elbowBendSign = 1f)
            ExerciseAnimationSpec(
                durationMs = 2600,
                activeZone = ActiveMuscleZone.POSTERIOR,
                showTrajectory = false,
                keyframes = listOf(
                    RigKeyframe(
                        time = 0.00f, phaseLabel = "Debout mains hanches",
                        hip = Vec2(0.49f, 0.546f), torsoDeg = -90f, headOffsetDeg = 0f,
                        frontLeg = fLeg, backLeg = bLeg,
                        frontArm = handsOnHips, backArm = handsOnHips,
                        kb = KbSpec.None
                    ),
                    RigKeyframe(
                        time = 0.50f, phaseLabel = "Charnière de hanche",
                        hip = Vec2(0.36f, 0.592f), torsoDeg = -32f, headOffsetDeg = 10f,
                        frontLeg = fLeg, backLeg = bLeg,
                        frontArm = ArmControl.ShoulderRelHand(Vec2(-0.115f, 0.088f), 1f),
                        backArm = ArmControl.ShoulderRelHand(Vec2(-0.115f, 0.088f), 1f),
                        kb = KbSpec.None
                    )
                )
            )
        }

        AnimationKind.MOBILITY_WORLD_GREATEST -> {
            // Deep runner's lunge: back hand planted firmly by front foot, front arm drops elbow toward ankle then opens to sky!
            val fLeg = LegControl.FootTarget(Vec2(0.37f, GROUND_ANKLE), kneeBendSign = 1f, grounded = true)
            val bLeg = LegControl.FootTarget(Vec2(0.79f, GROUND_ANKLE - 0.004f), kneeBendSign = 1f, grounded = true)
            val plantedInsideHand = ArmControl.WorldHand(Vec2(0.40f, GROUND_ANKLE - 0.004f), elbowBendSign = -1f)
            ExerciseAnimationSpec(
                durationMs = 3000,
                activeZone = ActiveMuscleZone.FULL,
                showTrajectory = false,
                keyframes = listOf(
                    RigKeyframe(
                        time = 0.00f, phaseLabel = "Coude vers cheville",
                        hip = Vec2(0.54f, 0.735f), torsoDeg = -164f, headOffsetDeg = -12f,
                        frontLeg = fLeg, backLeg = bLeg,
                        frontArm = ArmControl.WorldHand(Vec2(0.35f, GROUND_ANKLE - 0.025f), -1f),
                        backArm = plantedInsideHand,
                        kb = KbSpec.None, facingLeft = true
                    ),
                    RigKeyframe(
                        time = 0.48f, phaseLabel = "Ouverture thoracique",
                        hip = Vec2(0.54f, 0.735f), torsoDeg = -156f, headOffsetDeg = 22f,
                        frontLeg = fLeg, backLeg = bLeg,
                        frontArm = ArmControl.WorldHand(Vec2(0.36f, 0.425f), -1f),
                        backArm = plantedInsideHand,
                        kb = KbSpec.None, facingLeft = true
                    ),
                    RigKeyframe(
                        time = 0.62f, phaseLabel = "Regard vers la main",
                        hip = Vec2(0.54f, 0.735f), torsoDeg = -156f, headOffsetDeg = 22f,
                        frontLeg = fLeg, backLeg = bLeg,
                        frontArm = ArmControl.WorldHand(Vec2(0.36f, 0.425f), -1f),
                        backArm = plantedInsideHand,
                        kb = KbSpec.None, facingLeft = true
                    )
                )
            )
        }

        AnimationKind.MOBILITY_SHOULDER_PASS -> {
            val (fLeg, bLeg) = feet(0.50f, 0.46f)
            ExerciseAnimationSpec(
                durationMs = 2800,
                activeZone = ActiveMuscleZone.SHOULDERS,
                showTrajectory = false,
                keyframes = listOf(
                    RigKeyframe(
                        time = 0.00f, phaseLabel = "Ouverture épaules",
                        hip = Vec2(0.49f, 0.546f), torsoDeg = -90f, headOffsetDeg = 0f,
                        frontLeg = fLeg, backLeg = bLeg,
                        frontArm = ArmControl.Angles(42f, -14f),
                        backArm = ArmControl.Angles(42f, -14f),
                        kb = KbSpec.None
                    ),
                    RigKeyframe(
                        time = 0.50f, phaseLabel = "Squat & bras hauts",
                        hip = Vec2(0.37f, 0.730f), torsoDeg = -68f, headOffsetDeg = 10f,
                        frontLeg = fLeg, backLeg = bLeg,
                        frontArm = ArmControl.Angles(-78f, -4f),
                        backArm = ArmControl.Angles(-78f, -4f),
                        kb = KbSpec.None
                    )
                )
            )
        }

        AnimationKind.MOBILITY_HAMSTRING_STRETCH -> {
            // Half-kneeling hamstring stretch: hips glide backward while front leg straightens cleanly!
            val bLeg = LegControl.FootTarget(Vec2(0.28f, GROUND_ANKLE - 0.008f), -1f, grounded = true)
            ExerciseAnimationSpec(
                durationMs = 3200,
                activeZone = ActiveMuscleZone.POSTERIOR,
                showTrajectory = false,
                keyframes = listOf(
                    RigKeyframe(
                        time = 0.00f, phaseLabel = "Chevalier avant",
                        hip = Vec2(0.46f, 0.706f), torsoDeg = -88f, headOffsetDeg = 0f,
                        frontLeg = LegControl.FootTarget(Vec2(0.62f, GROUND_ANKLE), -1f, grounded = true),
                        backLeg = bLeg,
                        frontArm = ArmControl.Angles(78f, -14f),
                        backArm = ArmControl.Angles(78f, -14f),
                        kb = KbSpec.None
                    ),
                    RigKeyframe(
                        time = 0.50f, phaseLabel = "Étirement ischio avant",
                        hip = Vec2(0.39f, 0.715f), torsoDeg = -46f, headOffsetDeg = 8f,
                        frontLeg = LegControl.FootTarget(Vec2(0.68f, GROUND_ANKLE), -1f, grounded = true),
                        backLeg = bLeg,
                        frontArm = ArmControl.Angles(68f, -6f),
                        backArm = ArmControl.Angles(68f, -6f),
                        kb = KbSpec.None
                    ),
                    RigKeyframe(
                        time = 0.65f, phaseLabel = "Respiration profonde",
                        hip = Vec2(0.39f, 0.715f), torsoDeg = -46f, headOffsetDeg = 8f,
                        frontLeg = LegControl.FootTarget(Vec2(0.68f, GROUND_ANKLE), -1f, grounded = true),
                        backLeg = bLeg,
                        frontArm = ArmControl.Angles(68f, -6f),
                        backArm = ArmControl.Angles(68f, -6f),
                        kb = KbSpec.None
                    )
                )
            )
        }

        AnimationKind.MOBILITY_CHILD_POSE -> {
            // Kneeling folded over heels, long outstretched arms on mat, gentle rib breathing!
            val fLeg = LegControl.FootTarget(Vec2(0.79f, GROUND_ANKLE - 0.006f), kneeBendSign = 1f, grounded = true)
            val bLeg = LegControl.FootTarget(Vec2(0.76f, GROUND_ANKLE - 0.006f), kneeBendSign = 1f, grounded = true)
            ExerciseAnimationSpec(
                durationMs = 3400,
                activeZone = ActiveMuscleZone.BACK,
                showTrajectory = false,
                keyframes = listOf(
                    RigKeyframe(
                        time = 0.00f, phaseLabel = "Inspiration dorsale",
                        hip = Vec2(0.67f, 0.775f), torsoDeg = -178f, headOffsetDeg = -8f, spineCurve = 0.022f,
                        frontLeg = fLeg, backLeg = bLeg,
                        frontArm = ArmControl.WorldHand(Vec2(0.24f, GROUND_ANKLE - 0.012f), -1f),
                        backArm = ArmControl.WorldHand(Vec2(0.26f, GROUND_ANKLE - 0.012f), -1f),
                        kb = KbSpec.None, facingLeft = true
                    ),
                    RigKeyframe(
                        time = 0.50f, phaseLabel = "Relâchement au sol",
                        hip = Vec2(0.69f, 0.792f), torsoDeg = -185f, headOffsetDeg = -6f, spineCurve = 0.012f,
                        frontLeg = fLeg, backLeg = bLeg,
                        frontArm = ArmControl.WorldHand(Vec2(0.23f, GROUND_ANKLE - 0.008f), -1f),
                        backArm = ArmControl.WorldHand(Vec2(0.25f, GROUND_ANKLE - 0.008f), -1f),
                        kb = KbSpec.None, facingLeft = true
                    )
                )
            )
        }
    }
}
