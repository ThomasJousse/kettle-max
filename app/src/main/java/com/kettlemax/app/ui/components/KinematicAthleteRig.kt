package com.kettlemax.app.ui.components

import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.sin
import kotlin.math.sqrt

/**
 * Pure 2D vector in normalized [0f..1f] square coordinate space (y increases downward, ground at GROUND_Y).
 * Decoupled from Compose UI so biomechanical bone-length invariants can be exhaustively unit-tested.
 */
data class Vec2(val x: Float, val y: Float) {
    operator fun plus(other: Vec2) = Vec2(x + other.x, y + other.y)
    operator fun minus(other: Vec2) = Vec2(x - other.x, y - other.y)
    operator fun times(scalar: Float) = Vec2(x * scalar, y * scalar)

    fun distanceTo(other: Vec2): Float = hypot(other.x - x, other.y - y)
}

/**
 * Textbook 8-head athletic human proportions (Winter's Anthropometric Table).
 * Every single frame of every single exercise uses these EXACT fixed bone lengths — zero gabarit deformation.
 */
object AthleteProportions {
    const val GROUND_Y = 0.890f
    const val ANKLE_GROUND_Y = 0.868f

    const val TORSO_LEN = 0.212f      // Hip joint -> Shoulder joint
    const val NECK_HEAD_LEN = 0.082f  // Shoulder joint -> Cranium center
    const val HEAD_RADIUS = 0.043f

    const val THIGH_LEN = 0.168f      // Hip -> Knee
    const val SHIN_LEN = 0.160f       // Knee -> Ankle

    const val UPPER_ARM_LEN = 0.118f  // Shoulder -> Elbow
    const val FOREARM_LEN = 0.110f    // Elbow -> Wrist/Hand
}

enum class ActiveMuscleZone {
    POSTERIOR, QUADS, SHOULDERS, BACK, CORE, FULL
}

enum class KbGripMode {
    /** Gravity pulls the bell straight downward from the gripping hand (Deadlift, RDL, Row, Carry). */
    HANG_DOWN,
    /** Bell extends cleanly in line with the forearm axis (Swing, High Pull, Pullover). */
    ALIGN_FOREARM,
    /** Bell rests snugly in the front-rack pocket against forearm/wrist (Clean, Rack Squat, Press bottom, Goblet). */
    RACK_FRONT,
    /** Bell rests securely behind the wrist in overhead or floor press lockout. */
    OVERHEAD_BACK,
    /** Bell is balanced upside-down above the fist (Bottoms-Up Press, Halo). */
    BOTTOMS_UP,
    /** Bell rests squarely on top of the hips/pelvis (Glute Bridge). */
    HIP_REST,
    /** Bell sits on the floor and slides laterally (Plank Pull-Through, Gorilla Row resting bell). */
    FLOOR_SLIDE
}

enum class SegmentEasing {
    /** Smooth natural cosine S-curve for controlled strength & mobility movements. */
    SMOOTH,
    /** Snappy acceleration (ease-out) for ballistic hip drive & explosive push/pull. */
    SNAP_OUT,
    /** Crisp deceleration into catch/lockout. */
    EASE_IN_OUT_CUBIC
}

/**
 * How a leg is controlled at a keyframe. Both modes solve to exact (THIGH_LEN, SHIN_LEN).
 */
sealed class LegControl {
    /** World-space ankle target solved by 2-bone analytical IK. Keeps planted feet glued to the floor! */
    data class FootTarget(
        val ankle: Vec2,
        val kneeBendSign: Float = -1f, // -1f bends forward for right-facing athlete, +1f for left-facing
        val grounded: Boolean = ankle.y >= AthleteProportions.ANKLE_GROUND_Y - 0.03f
    ) : LegControl()

    /** Pure angular Forward Kinematics (ideal for airborne leg swings like Dead Bug / Single-Leg RDL). */
    data class Angles(
        val thighDeg: Float,       // 0 = right, +90 = straight down, 180 = straight back-left
        val kneeFlexDeg: Float,    // Relative bend of shin from straight thigh line (+ bends shin clockwise)
        val grounded: Boolean = false
    ) : LegControl()
}

/**
 * How an arm is controlled at a keyframe. All 3 modes solve to exact (UPPER_ARM_LEN, FOREARM_LEN).
 */
sealed class ArmControl {
    /** Pure angular FK — guarantees true circular pendulum arcs (Swing, Pullover, Row, Carry swing). */
    data class Angles(
        val upperDeg: Float,       // 0 = right, +90 = down, -90 = straight up
        val elbowFlexDeg: Float    // Relative bend of forearm from upper arm (0 = straight)
    ) : ArmControl()

    /** 2-bone IK to a world-space hand position (Plank floor hand, TGU support hand, Row thigh brace). */
    data class WorldHand(
        val hand: Vec2,
        val elbowBendSign: Float = 1f
    ) : ArmControl()

    /** 2-bone IK to a hand offset relative to the shoulder (Press, Rack, Goblet, Halo, Chop, Floor Press). */
    data class ShoulderRelHand(
        val relHand: Vec2,
        val elbowBendSign: Float = 1f
    ) : ArmControl()
}

sealed class KbSpec {
    data object None : KbSpec()

    /** Kettlebell gripped by the front hand (or both hands) with physical grip orientation. */
    data class Held(
        val mode: KbGripMode,
        val behindBody: Boolean = false,
        /** Optional extra angle override in degrees (null = auto from grip mode & forearm). */
        val angleOverrideDeg: Float? = null
    ) : KbSpec()

    /** Kettlebell resting squarely on hips (Glute Bridge). */
    data object OnHips : KbSpec()

    /** Kettlebell resting/sliding on the floor at normalized [x] (Plank Pull-Through, Gorilla Row). */
    data class OnFloor(val x: Float, val y: Float = AthleteProportions.GROUND_Y - 0.050f) : KbSpec()
}

/**
 * A single biomechanical keyframe on a cyclic [0f..1f] animation timeline.
 */
data class RigKeyframe(
    val time: Float,
    val phaseLabel: String,
    val hip: Vec2,
    val torsoDeg: Float,                 // Hip -> Shoulder angle (-90 = upright, 0 = horizontal right, -180 = supine head left)
    val headOffsetDeg: Float = 0f,       // Head angle offset relative to torsoDeg
    val spineCurve: Float = 0f,          // Subtle lumbar/thoracic arch for Cat-Cow (+ = rounded cat, - = arched cow)
    val frontLeg: LegControl,
    val backLeg: LegControl,
    val frontArm: ArmControl,
    val backArm: ArmControl,
    val kb: KbSpec = KbSpec.Held(KbGripMode.HANG_DOWN),
    val facingLeft: Boolean = false,
    val easingToNext: SegmentEasing = SegmentEasing.SMOOTH
)

data class ExerciseAnimationSpec(
    val durationMs: Int,
    val activeZone: ActiveMuscleZone,
    val keyframes: List<RigKeyframe>,
    val showRearBench: Boolean = false,
    val showTrajectory: Boolean = true,
    /** If true, athlete faces slightly 3/4 front (e.g. Sumo Squat, Cossack, Halo, Slingshot). */
    val frontThreeQuarter: Boolean = false
)

/**
 * Exact solved 2D skeleton for a single rendered frame — every bone length is mathematically guaranteed.
 */
data class SolvedAthleteFrame(
    val phaseLabel: String,
    val activeZone: ActiveMuscleZone,
    val facingLeft: Boolean,
    val frontThreeQuarter: Boolean,
    val showRearBench: Boolean,
    val spineCurve: Float,

    val hip: Vec2,
    val shoulder: Vec2,
    val backShoulder: Vec2,
    val backHip: Vec2,
    val head: Vec2,

    val kneeFront: Vec2,
    val ankleFront: Vec2,
    val frontFootGrounded: Boolean,

    val kneeBack: Vec2,
    val ankleBack: Vec2,
    val backFootGrounded: Boolean,

    val elbowFront: Vec2,
    val handFront: Vec2,

    val elbowBack: Vec2,
    val handBack: Vec2,

    val kbCenter: Vec2?,
    val kbHandlePivot: Vec2?,
    val kbAngleDeg: Float,
    val kbBottomsUp: Boolean,
    val kbBehindBody: Boolean
)

/**
 * Pure kinematic solver for [ExerciseAnimationSpec].
 */
object KinematicSolver {

    fun polar(origin: Vec2, length: Float, angleDeg: Float): Vec2 {
        val rad = angleDeg * (PI / 180.0)
        return Vec2(
            origin.x + length * cos(rad).toFloat(),
            origin.y + length * sin(rad).toFloat()
        )
    }

    /**
     * Exact analytical 2-bone Inverse Kinematics using the Law of Cosines.
     * Guarantees `dist(root, joint) == l1` and `dist(joint, end) == l2` to floating-point precision.
     */
    fun solveTwoBoneIK(
        root: Vec2,
        target: Vec2,
        l1: Float,
        l2: Float,
        bendSign: Float
    ): Pair<Vec2, Vec2> {
        val dx = target.x - root.x
        val dy = target.y - root.y
        val rawDist = hypot(dx, dy)
        val ux: Float
        val uy: Float
        if (rawDist < 1e-4f) {
            ux = 0f
            uy = 1f
        } else {
            ux = dx / rawDist
            uy = dy / rawDist
        }

        val minReach = abs(l1 - l2) + 0.008f
        val maxReach = l1 + l2 - 0.0005f
        val d = rawDist.coerceIn(minReach, maxReach)

        val a = (l1 * l1 - l2 * l2 + d * d) / (2f * d)
        val h = sqrt((l1 * l1 - a * a).coerceAtLeast(0f))

        // Perpendicular unit vector (-uy, ux)
        val px = -uy
        val py = ux

        val joint = Vec2(
            root.x + ux * a + px * (bendSign * h),
            root.y + uy * a + py * (bendSign * h)
        )
        val end = Vec2(
            root.x + ux * d,
            root.y + uy * d
        )
        return joint to end
    }

    private fun applyEasing(t: Float, easing: SegmentEasing): Float {
        val c = t.coerceIn(0f, 1f)
        return when (easing) {
            SegmentEasing.SMOOTH -> ((1f - cos(c * PI.toFloat())) * 0.5f)
            SegmentEasing.SNAP_OUT -> 1f - (1f - c) * (1f - c) * (1f - c)
            SegmentEasing.EASE_IN_OUT_CUBIC -> if (c < 0.5f) {
                4f * c * c * c
            } else {
                1f - (-2f * c + 2f).let { it * it * it } / 2f
            }
        }
    }

    private fun lerp(a: Float, b: Float, t: Float): Float = a + (b - a) * t
    private fun lerpVec(a: Vec2, b: Vec2, t: Float): Vec2 = Vec2(lerp(a.x, b.x, t), lerp(a.y, b.y, t))

    private fun solveLeg(root: Vec2, a: LegControl, b: LegControl, t: Float): Triple<Vec2, Vec2, Boolean> {
        return when {
            a is LegControl.FootTarget && b is LegControl.FootTarget -> {
                val ankleTarget = lerpVec(a.ankle, b.ankle, t)
                val bendSign = if (t < 0.5f) a.kneeBendSign else b.kneeBendSign
                val (knee, ankle) = solveTwoBoneIK(
                    root, ankleTarget, AthleteProportions.THIGH_LEN, AthleteProportions.SHIN_LEN, bendSign
                )
                Triple(knee, ankle, a.grounded && b.grounded || ankle.y >= AthleteProportions.ANKLE_GROUND_Y - 0.025f)
            }
            a is LegControl.Angles && b is LegControl.Angles -> {
                val thighDeg = lerp(a.thighDeg, b.thighDeg, t)
                val kneeFlex = lerp(a.kneeFlexDeg, b.kneeFlexDeg, t)
                val knee = polar(root, AthleteProportions.THIGH_LEN, thighDeg)
                val ankle = polar(knee, AthleteProportions.SHIN_LEN, thighDeg + kneeFlex)
                val grounded = (a.grounded && b.grounded) || ankle.y >= AthleteProportions.ANKLE_GROUND_Y - 0.02f
                Triple(knee, ankle, grounded)
            }
            else -> {
                // Cross-mode fallback: solve each endpoint and IK-blend smoothly with exact bone lengths
                val endA = endpointOfLeg(root, a)
                val endB = endpointOfLeg(root, b)
                val bendSign = when {
                    a is LegControl.FootTarget -> a.kneeBendSign
                    b is LegControl.FootTarget -> b.kneeBendSign
                    else -> -1f
                }
                val target = lerpVec(endA, endB, t)
                val (knee, ankle) = solveTwoBoneIK(
                    root, target, AthleteProportions.THIGH_LEN, AthleteProportions.SHIN_LEN, bendSign
                )
                Triple(knee, ankle, ankle.y >= AthleteProportions.ANKLE_GROUND_Y - 0.025f)
            }
        }
    }

    private fun endpointOfLeg(root: Vec2, leg: LegControl): Vec2 = when (leg) {
        is LegControl.FootTarget -> leg.ankle
        is LegControl.Angles -> {
            val k = polar(root, AthleteProportions.THIGH_LEN, leg.thighDeg)
            polar(k, AthleteProportions.SHIN_LEN, leg.thighDeg + leg.kneeFlexDeg)
        }
    }

    private fun solveArm(shoulder: Vec2, a: ArmControl, b: ArmControl, t: Float): Pair<Vec2, Vec2> {
        return when {
            a is ArmControl.Angles && b is ArmControl.Angles -> {
                val upperDeg = lerp(a.upperDeg, b.upperDeg, t)
                val elbowFlex = lerp(a.elbowFlexDeg, b.elbowFlexDeg, t)
                val elbow = polar(shoulder, AthleteProportions.UPPER_ARM_LEN, upperDeg)
                val hand = polar(elbow, AthleteProportions.FOREARM_LEN, upperDeg + elbowFlex)
                elbow to hand
            }
            a is ArmControl.WorldHand && b is ArmControl.WorldHand -> {
                val target = lerpVec(a.hand, b.hand, t)
                val bendSign = if (t < 0.5f) a.elbowBendSign else b.elbowBendSign
                solveTwoBoneIK(
                    shoulder, target, AthleteProportions.UPPER_ARM_LEN, AthleteProportions.FOREARM_LEN, bendSign
                )
            }
            a is ArmControl.ShoulderRelHand && b is ArmControl.ShoulderRelHand -> {
                val rel = lerpVec(a.relHand, b.relHand, t)
                val bendSign = if (t < 0.5f) a.elbowBendSign else b.elbowBendSign
                solveTwoBoneIK(
                    shoulder, shoulder + rel, AthleteProportions.UPPER_ARM_LEN, AthleteProportions.FOREARM_LEN, bendSign
                )
            }
            else -> {
                val endA = endpointOfArm(shoulder, a)
                val endB = endpointOfArm(shoulder, b)
                val bendSign = when {
                    a is ArmControl.WorldHand -> a.elbowBendSign
                    a is ArmControl.ShoulderRelHand -> a.elbowBendSign
                    b is ArmControl.WorldHand -> b.elbowBendSign
                    b is ArmControl.ShoulderRelHand -> b.elbowBendSign
                    else -> 1f
                }
                solveTwoBoneIK(
                    shoulder, lerpVec(endA, endB, t),
                    AthleteProportions.UPPER_ARM_LEN, AthleteProportions.FOREARM_LEN, bendSign
                )
            }
        }
    }

    private fun endpointOfArm(shoulder: Vec2, arm: ArmControl): Vec2 = when (arm) {
        is ArmControl.Angles -> {
            val e = polar(shoulder, AthleteProportions.UPPER_ARM_LEN, arm.upperDeg)
            polar(e, AthleteProportions.FOREARM_LEN, arm.upperDeg + arm.elbowFlexDeg)
        }
        is ArmControl.WorldHand -> arm.hand
        is ArmControl.ShoulderRelHand -> shoulder + arm.relHand
    }

    /**
     * Evaluates the exact kinematic pose at normalized cyclic [progress] in [0f..1f].
     */
    fun evaluate(spec: ExerciseAnimationSpec, progress: Float): SolvedAthleteFrame {
        val frames = spec.keyframes
        require(frames.size >= 2) { "Animation requires at least 2 keyframes" }

        val p = ((progress % 1f) + 1f) % 1f
        // Locate segment [kfA, kfB] wrapping cleanly from last keyframe back to first
        var idxA = frames.lastIndex
        for (i in 0 until frames.lastIndex) {
            if (p >= frames[i].time && p < frames[i + 1].time) {
                idxA = i
                break
            }
        }
        val idxB = (idxA + 1) % frames.size
        val kfA = frames[idxA]
        val kfB = frames[idxB]

        val segStart = kfA.time
        val segEnd = if (idxB == 0) 1f else kfB.time
        val segLen = (segEnd - segStart).coerceAtLeast(1e-4f)
        val rawT = ((p - segStart) / segLen).coerceIn(0f, 1f)
        val t = applyEasing(rawT, kfA.easingToNext)

        val hip = lerpVec(kfA.hip, kfB.hip, t)
        val torsoDeg = lerp(kfA.torsoDeg, kfB.torsoDeg, t)
        val headOffsetDeg = lerp(kfA.headOffsetDeg, kfB.headOffsetDeg, t)
        val spineCurve = lerp(kfA.spineCurve, kfB.spineCurve, t)
        val facingLeft = if (t < 0.5f) kfA.facingLeft else kfB.facingLeft
        val phaseLabel = if (rawT < 0.72f) kfA.phaseLabel else kfB.phaseLabel

        val shoulder = polar(hip, AthleteProportions.TORSO_LEN, torsoDeg)
        val head = polar(shoulder, AthleteProportions.NECK_HEAD_LEN, torsoDeg + headOffsetDeg)

        // Subtle 3D depth offset for far-side shoulder & hip
        val depthSign = if (facingLeft) 1f else -1f
        val backShoulderOffset = if (spec.frontThreeQuarter) {
            Vec2(depthSign * 0.038f, 0.004f)
        } else {
            Vec2(depthSign * 0.016f, -0.008f)
        }
        val backHipOffset = if (spec.frontThreeQuarter) {
            Vec2(depthSign * 0.032f, 0.002f)
        } else {
            Vec2(depthSign * 0.012f, -0.004f)
        }
        val backShoulder = shoulder + backShoulderOffset
        val backHip = hip + backHipOffset

        // Solve legs & arms with exact fixed bone lengths
        val (kneeFront, ankleFront, frontGrounded) = solveLeg(hip, kfA.frontLeg, kfB.frontLeg, t)
        val (kneeBack, ankleBack, backGrounded) = solveLeg(backHip, kfA.backLeg, kfB.backLeg, t)
        val (elbowFront, handFront) = solveArm(shoulder, kfA.frontArm, kfB.frontArm, t)
        val (elbowBack, handBack) = solveArm(backShoulder, kfA.backArm, kfB.backArm, t)

        // Compute realistic kettlebell center, grip pivot & physical rotation angle
        val kbSpec = if (t < 0.5f) kfA.kb else kfB.kb
        val forearmAngleDeg = (atan2(
            (handFront.y - elbowFront.y).toDouble(),
            (handFront.x - elbowFront.x).toDouble()
        ) * 180.0 / PI).toFloat()

        var kbCenter: Vec2? = null
        var kbHandlePivot: Vec2? = null
        var kbAngleDeg = 0f
        var kbBottomsUp = false
        var kbBehindBody = false

        when (kbSpec) {
            KbSpec.None -> Unit
            KbSpec.OnHips -> {
                kbHandlePivot = Vec2(hip.x - 0.01f, hip.y - 0.055f)
                kbCenter = Vec2(hip.x - 0.01f, hip.y - 0.042f)
                kbAngleDeg = 0f
            }
            is KbSpec.OnFloor -> {
                val xA = (kfA.kb as? KbSpec.OnFloor)?.x ?: kbSpec.x
                val xB = (kfB.kb as? KbSpec.OnFloor)?.x ?: kbSpec.x
                val curX = lerp(xA, xB, t)
                kbHandlePivot = Vec2(curX, kbSpec.y - 0.035f)
                kbCenter = Vec2(curX, kbSpec.y)
                kbAngleDeg = 0f
            }
            is KbSpec.Held -> {
                kbHandlePivot = handFront
                kbBehindBody = kbSpec.behindBody
                val dirSign = if (facingLeft) -1f else 1f
                // Compute bell orientation relative to hand (0 deg = bell hangs straight down below handle)
                val targetAngle = kbSpec.angleOverrideDeg ?: when (kbSpec.mode) {
                    KbGripMode.HANG_DOWN -> 0f
                    KbGripMode.ALIGN_FOREARM -> forearmAngleDeg - 90f
                    KbGripMode.RACK_FRONT -> -dirSign * 22f
                    KbGripMode.OVERHEAD_BACK -> dirSign * 18f
                    KbGripMode.BOTTOMS_UP -> 0f
                    KbGripMode.HIP_REST -> 0f
                    KbGripMode.FLOOR_SLIDE -> 0f
                }
                // Smoothly blend bell angle between keyframes if both are Held
                val angleA = angleForKbSpec(kfA.kb, forearmAngleDeg, dirSign)
                val angleB = angleForKbSpec(kfB.kb, forearmAngleDeg, dirSign)
                kbAngleDeg = if (angleA != null && angleB != null) lerp(angleA, angleB, t) else targetAngle
                kbBottomsUp = kbSpec.mode == KbGripMode.BOTTOMS_UP

                val bellOffsetDist = if (kbBottomsUp) 0.044f else 0.048f
                val bellDirDeg = if (kbBottomsUp) kbAngleDeg - 90f else kbAngleDeg + 90f
                kbCenter = polar(handFront, bellOffsetDist, bellDirDeg)
            }
        }

        return SolvedAthleteFrame(
            phaseLabel = phaseLabel,
            activeZone = spec.activeZone,
            facingLeft = facingLeft,
            frontThreeQuarter = spec.frontThreeQuarter,
            showRearBench = spec.showRearBench,
            spineCurve = spineCurve,
            hip = hip,
            shoulder = shoulder,
            backShoulder = backShoulder,
            backHip = backHip,
            head = head,
            kneeFront = kneeFront,
            ankleFront = ankleFront,
            frontFootGrounded = frontGrounded,
            kneeBack = kneeBack,
            ankleBack = ankleBack,
            backFootGrounded = backGrounded,
            elbowFront = elbowFront,
            handFront = handFront,
            elbowBack = elbowBack,
            handBack = handBack,
            kbCenter = kbCenter,
            kbHandlePivot = kbHandlePivot,
            kbAngleDeg = kbAngleDeg,
            kbBottomsUp = kbBottomsUp,
            kbBehindBody = kbBehindBody
        )
    }

    private fun angleForKbSpec(spec: KbSpec, forearmDeg: Float, dirSign: Float): Float? {
        if (spec !is KbSpec.Held) return null
        return spec.angleOverrideDeg ?: when (spec.mode) {
            KbGripMode.HANG_DOWN -> 0f
            KbGripMode.ALIGN_FOREARM -> forearmDeg - 90f
            KbGripMode.RACK_FRONT -> -dirSign * 22f
            KbGripMode.OVERHEAD_BACK -> dirSign * 18f
            KbGripMode.BOTTOMS_UP -> 0f
            KbGripMode.HIP_REST -> 0f
            KbGripMode.FLOOR_SLIDE -> 0f
        }
    }

    /**
     * Samples the true kettlebell motion trajectory across the entire animation cycle.
     */
    fun sampleKbTrajectory(spec: ExerciseAnimationSpec, samples: Int = 28): List<Vec2> {
        if (!spec.showTrajectory) return emptyList()
        val pts = ArrayList<Vec2>(samples)
        for (i in 0 until samples) {
            val frame = evaluate(spec, i.toFloat() / samples.toFloat())
            val c = frame.kbCenter ?: continue
            pts.add(c)
        }
        return pts
    }
}
