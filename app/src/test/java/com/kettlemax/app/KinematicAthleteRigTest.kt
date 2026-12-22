package com.kettlemax.app

import com.kettlemax.app.data.catalog.ExerciseCatalog
import com.kettlemax.app.domain.model.AnimationKind
import com.kettlemax.app.ui.components.AthleteProportions
import com.kettlemax.app.ui.components.ExerciseMotionCatalog
import com.kettlemax.app.ui.components.KinematicSolver
import com.kettlemax.app.ui.components.Vec2
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.math.abs
import kotlin.math.max

/**
 * Exhaustive biomechanical unit tests proving ZERO bone deformation, ZERO NaN/out-of-bounds joints,
 * and genuine dynamic motion across all 44 AnimationKinds and 880 sampled frames.
 */
class KinematicAthleteRigTest {

    private val boneTolerance = 0.0025f

    private fun assertInBounds(label: String, p: Vec2) {
        assertTrue("$label x=${p.x} is NaN", !p.x.isNaN() && !p.x.isInfinite())
        assertTrue("$label y=${p.y} is NaN", !p.y.isNaN() && !p.y.isInfinite())
        assertTrue("$label x=${p.x} out of visible bounds [-0.04..1.04]", p.x in -0.04f..1.04f)
        assertTrue("$label y=${p.y} out of visible bounds [0.00..1.00]", p.y in 0.00f..1.00f)
    }

    @Test
    fun all44ExercisesMapToDistinctValidAnimationSpecs() {
        val allExercises = ExerciseCatalog.allExercises
        assertTrue("Expected at least 44 exercises", allExercises.size >= 44)
        val distinctKinds = allExercises.map { it.animationKind }.toSet()
        assertEquals(
            "Every exercise should have its own dedicated AnimationKind",
            allExercises.size,
            distinctKinds.size
        )
    }

    @Test
    fun allAnimationsPreserveExactFixedBoneLengthsAcrossEntireCycle() {
        for (kind in AnimationKind.entries) {
            val spec = ExerciseMotionCatalog.specFor(kind)
            assertTrue("$kind must have >= 2 keyframes", spec.keyframes.size >= 2)
            assertTrue("$kind duration must be realistic", spec.durationMs in 1200..6500)

            var maxMotion = 0f
            val firstFrame = KinematicSolver.evaluate(spec, 0f)

            for (step in 0 until 20) {
                val p = step / 20f
                val f = KinematicSolver.evaluate(spec, p)
                val ctx = "$kind @ t=$p (${f.phaseLabel})"

                // 1. Exact fixed bone lengths — ZERO gabarit deformation!
                assertEquals("$ctx torso length", AthleteProportions.TORSO_LEN, f.hip.distanceTo(f.shoulder), boneTolerance)
                assertEquals("$ctx neck/head length", AthleteProportions.NECK_HEAD_LEN, f.shoulder.distanceTo(f.head), boneTolerance)
                assertEquals("$ctx front thigh length", AthleteProportions.THIGH_LEN, f.hip.distanceTo(f.kneeFront), boneTolerance)
                assertEquals("$ctx front shin length", AthleteProportions.SHIN_LEN, f.kneeFront.distanceTo(f.ankleFront), boneTolerance)
                assertEquals("$ctx back thigh length", AthleteProportions.THIGH_LEN, f.backHip.distanceTo(f.kneeBack), boneTolerance)
                assertEquals("$ctx back shin length", AthleteProportions.SHIN_LEN, f.kneeBack.distanceTo(f.ankleBack), boneTolerance)
                assertEquals("$ctx front upper arm", AthleteProportions.UPPER_ARM_LEN, f.shoulder.distanceTo(f.elbowFront), boneTolerance)
                assertEquals("$ctx front forearm", AthleteProportions.FOREARM_LEN, f.elbowFront.distanceTo(f.handFront), boneTolerance)
                assertEquals("$ctx back upper arm", AthleteProportions.UPPER_ARM_LEN, f.backShoulder.distanceTo(f.elbowBack), boneTolerance)
                assertEquals("$ctx back forearm", AthleteProportions.FOREARM_LEN, f.elbowBack.distanceTo(f.handBack), boneTolerance)

                // 2. Every joint & kettlebell stays cleanly inside the visible frame
                assertInBounds("$ctx head", f.head)
                assertInBounds("$ctx shoulder", f.shoulder)
                assertInBounds("$ctx hip", f.hip)
                assertInBounds("$ctx kneeFront", f.kneeFront)
                assertInBounds("$ctx ankleFront", f.ankleFront)
                assertInBounds("$ctx kneeBack", f.kneeBack)
                assertInBounds("$ctx ankleBack", f.ankleBack)
                assertInBounds("$ctx elbowFront", f.elbowFront)
                assertInBounds("$ctx handFront", f.handFront)
                assertInBounds("$ctx elbowBack", f.elbowBack)
                assertInBounds("$ctx handBack", f.handBack)
                f.kbCenter?.let { assertInBounds("$ctx kbCenter", it) }

                // 3. Track total joint displacement to ensure every exercise truly animates
                val disp = max(
                    max(f.handFront.distanceTo(firstFrame.handFront), f.hip.distanceTo(firstFrame.hip)),
                    max(f.ankleFront.distanceTo(firstFrame.ankleFront), abs(f.spineCurve - firstFrame.spineCurve) * 2f)
                )
                if (disp > maxMotion) maxMotion = disp
            }

            assertTrue("$kind barely moved (maxMotion=$maxMotion)", maxMotion > 0.02f)
        }
    }

    @Test
    fun unilateralMovementsHaveDynamicFreeArmNotStuckStraight() {
        // Verify that key dynamic 1-arm exercises genuinely flex/move their free arm
        val dynamicOneArmKinds = listOf(
            AnimationKind.SWING_ONE_ARM,
            AnimationKind.CLEAN,
            AnimationKind.SNATCH,
            AnimationKind.OVERHEAD_PRESS,
            AnimationKind.PUSH_PRESS,
            AnimationKind.TURKISH_GET_UP,
            AnimationKind.HALF_TGU,
            AnimationKind.SUITCASE_CARRY,
            AnimationKind.RACK_CARRY
        )
        for (kind in dynamicOneArmKinds) {
            val spec = ExerciseMotionCatalog.specFor(kind)
            val f0 = KinematicSolver.evaluate(spec, 0f)
            var maxBackHandShift = 0f
            for (step in 1 until 20) {
                val f = KinematicSolver.evaluate(spec, step / 20f)
                val rel0 = f0.handBack - f0.backShoulder
                val rel = f.handBack - f.backShoulder
                val shift = rel.distanceTo(rel0)
                if (shift > maxBackHandShift) maxBackHandShift = shift
            }
            assertTrue(
                "$kind back arm appears frozen (maxBackHandShift=$maxBackHandShift)",
                maxBackHandShift > 0.03f
            )
        }
    }
}
