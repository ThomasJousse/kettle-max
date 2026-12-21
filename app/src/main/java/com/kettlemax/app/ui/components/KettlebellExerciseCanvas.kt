package com.kettlemax.app.ui.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.kettlemax.app.domain.model.AnimationKind
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/**
 * Normalized 2D skeleton pose in [0f..1f] coordinate space.
 * (0,0) is top-left, (1,1) is bottom-right. Ground line sits around y = 0.86.
 */
private data class Pose(
    val head: Offset,
    val shoulder: Offset,
    val elbow: Offset,
    val hand: Offset,
    val hip: Offset,
    val kneeFront: Offset,
    val footFront: Offset,
    val kneeBack: Offset,
    val footBack: Offset,
    val kb: Offset,
    val showKb: Boolean = true,
    val kbBottomsUp: Boolean = false,
    val activeZone: ActiveZone = ActiveZone.POSTERIOR
)

private enum class ActiveZone {
    POSTERIOR, QUADS, SHOULDERS, BACK, CORE, FULL
}

private fun lerpOffset(a: Offset, b: Offset, t: Float): Offset =
    Offset(a.x + (b.x - a.x) * t, a.y + (b.y - a.y) * t)

private fun lerpPose(a: Pose, b: Pose, t: Float): Pose = Pose(
    head = lerpOffset(a.head, b.head, t),
    shoulder = lerpOffset(a.shoulder, b.shoulder, t),
    elbow = lerpOffset(a.elbow, b.elbow, t),
    hand = lerpOffset(a.hand, b.hand, t),
    hip = lerpOffset(a.hip, b.hip, t),
    kneeFront = lerpOffset(a.kneeFront, b.kneeFront, t),
    footFront = lerpOffset(a.footFront, b.footFront, t),
    kneeBack = lerpOffset(a.kneeBack, b.kneeBack, t),
    footBack = lerpOffset(a.footBack, b.footBack, t),
    kb = lerpOffset(a.kb, b.kb, t),
    showKb = a.showKb,
    kbBottomsUp = a.kbBottomsUp,
    activeZone = a.activeZone
)

@Composable
fun KettlebellExerciseCanvas(
    animationKind: AnimationKind,
    modifier: Modifier = Modifier,
    isPlaying: Boolean = true,
    showPhaseBadge: Boolean = true
) {
    val transition = rememberInfiniteTransition(label = "kb_anim")
    val rawProgress by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = cycleDurationMs(animationKind), easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "kb_cycle"
    )

    val phase = if (isPlaying) rawProgress else 0.5f
    // Smooth back-and-forth oscillation (0 -> 1 -> 0) using cosine ease
    val t = ((1f - cos(phase * 2f * PI.toFloat())) * 0.5f).coerceIn(0f, 1f)

    val (startPose, peakPose) = keyframesFor(animationKind)
    val currentPose = lerpPose(startPose, peakPose, t)

    val bgColor = MaterialTheme.colorScheme.surfaceContainerHigh
    val accentColor = MaterialTheme.colorScheme.primary
    val bodyColor = MaterialTheme.colorScheme.onSurface
    val subtleColor = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.35f)
    val glowColor = Color(0xFFF59E0B)

    Box(
        modifier = modifier
            .clip(RoundedCornerShape(18.dp))
            .background(bgColor)
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height
            fun pt(o: Offset) = Offset(o.x * w, o.y * h)

            // Subtle floor line & reference grid
            val floorY = 0.87f * h
            drawLine(
                color = subtleColor,
                start = Offset(w * 0.08f, floorY),
                end = Offset(w * 0.92f, floorY),
                strokeWidth = 2.5f,
                cap = StrokeCap.Round
            )

            // Kettlebell trajectory path (dotted arc/line between start & peak)
            if (currentPose.showKb) {
                val kbStart = pt(startPose.kb)
                val kbPeak = pt(peakPose.kb)
                drawLine(
                    color = accentColor.copy(alpha = 0.38f),
                    start = kbStart,
                    end = kbPeak,
                    strokeWidth = 4f,
                    pathEffect = PathEffect.dashPathEffect(floatArrayOf(10f, 10f), 0f),
                    cap = StrokeCap.Round
                )
                drawCircle(
                    color = accentColor.copy(alpha = 0.35f),
                    radius = 5f,
                    center = kbStart
                )
                drawCircle(
                    color = accentColor.copy(alpha = 0.35f),
                    radius = 5f,
                    center = kbPeak
                )
            }

            // Active muscle highlight glow
            drawActiveMuscleGlow(currentPose, ::pt, glowColor)

            // Back leg (slightly dimmer for depth)
            val limbWidth = (minOf(w, h) * 0.042f).coerceIn(6f, 15f)
            val backColor = bodyColor.copy(alpha = 0.55f)
            drawLine(backColor, pt(currentPose.hip), pt(currentPose.kneeBack), limbWidth, StrokeCap.Round)
            drawLine(backColor, pt(currentPose.kneeBack), pt(currentPose.footBack), limbWidth, StrokeCap.Round)

            // Front leg
            drawLine(bodyColor, pt(currentPose.hip), pt(currentPose.kneeFront), limbWidth, StrokeCap.Round)
            drawLine(bodyColor, pt(currentPose.kneeFront), pt(currentPose.footFront), limbWidth, StrokeCap.Round)

            // Torso (spine)
            drawLine(bodyColor, pt(currentPose.hip), pt(currentPose.shoulder), limbWidth * 1.18f, StrokeCap.Round)

            // Head
            val headRadius = (minOf(w, h) * 0.062f).coerceIn(9f, 22f)
            drawCircle(
                color = bodyColor,
                radius = headRadius,
                center = pt(currentPose.head)
            )

            // Arm (shoulder -> elbow -> hand)
            val armWidth = limbWidth * 0.85f
            drawLine(bodyColor, pt(currentPose.shoulder), pt(currentPose.elbow), armWidth, StrokeCap.Round)
            drawLine(bodyColor, pt(currentPose.elbow), pt(currentPose.hand), armWidth, StrokeCap.Round)

            // Joint dots for crisp athletic schematic aesthetic
            val jointR = armWidth * 0.42f
            listOf(currentPose.shoulder, currentPose.hip, currentPose.kneeFront, currentPose.elbow).forEach { j ->
                drawCircle(color = bgColor, radius = jointR, center = pt(j))
            }

            // Kettlebell (handle + spherical iron body)
            if (currentPose.showKb) {
                drawKettlebell(
                    center = pt(currentPose.kb),
                    radius = (minOf(w, h) * 0.056f).coerceIn(9f, 21f),
                    accentColor = accentColor,
                    bottomsUp = currentPose.kbBottomsUp
                )
            }
        }

        if (showPhaseBadge) {
            val phaseLabel = when {
                t < 0.25f -> "Position départ"
                t > 0.75f -> "Extension / Pic"
                phase < 0.5f -> "Phase active →"
                else -> "← Contrôle retour"
            }
            Text(
                text = phaseLabel,
                style = MaterialTheme.typography.labelSmall.copy(
                    fontWeight = FontWeight.SemiBold,
                    letterSpacing = 0.3.sp
                ),
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(10.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(MaterialTheme.colorScheme.surface.copy(alpha = 0.78f))
                    .padding(horizontal = 8.dp, vertical = 4.dp)
            )
        }
    }
}

private fun DrawScope.drawActiveMuscleGlow(
    pose: Pose,
    pt: (Offset) -> Offset,
    glow: Color
) {
    val r = (minOf(size.width, size.height) * 0.11f).coerceIn(16f, 36f)
    val alphaColor = glow.copy(alpha = 0.22f)
    when (pose.activeZone) {
        ActiveZone.POSTERIOR -> {
            drawCircle(alphaColor, r, pt(pose.hip))
            drawCircle(alphaColor, r * 0.8f, pt(lerpOffset(pose.hip, pose.kneeFront, 0.5f)))
        }
        ActiveZone.QUADS -> {
            drawCircle(alphaColor, r, pt(lerpOffset(pose.hip, pose.kneeFront, 0.55f)))
            drawCircle(alphaColor, r * 0.75f, pt(pose.hip))
        }
        ActiveZone.SHOULDERS -> {
            drawCircle(alphaColor, r, pt(pose.shoulder))
            drawCircle(alphaColor, r * 0.7f, pt(pose.elbow))
        }
        ActiveZone.BACK -> {
            drawCircle(alphaColor, r, pt(lerpOffset(pose.shoulder, pose.hip, 0.35f)))
            drawCircle(alphaColor, r * 0.75f, pt(pose.shoulder))
        }
        ActiveZone.CORE -> {
            drawCircle(alphaColor, r * 1.1f, pt(lerpOffset(pose.shoulder, pose.hip, 0.6f)))
        }
        ActiveZone.FULL -> {
            drawCircle(alphaColor, r * 0.85f, pt(pose.hip))
            drawCircle(alphaColor, r * 0.85f, pt(pose.shoulder))
            drawCircle(alphaColor, r * 0.8f, pt(lerpOffset(pose.shoulder, pose.hip, 0.5f)))
        }
    }
}

private fun DrawScope.drawKettlebell(
    center: Offset,
    radius: Float,
    accentColor: Color,
    bottomsUp: Boolean
) {
    val handleOffsetY = if (bottomsUp) radius * 0.85f else -radius * 0.85f
    val bellCenter = if (bottomsUp) Offset(center.x, center.y - radius * 0.45f) else Offset(center.x, center.y + radius * 0.35f)
    val handleCenter = Offset(center.x, bellCenter.y + handleOffsetY)

    // Handle loop
    drawCircle(
        color = accentColor,
        radius = radius * 0.58f,
        center = handleCenter,
        style = Stroke(width = (radius * 0.28f).coerceAtLeast(3f))
    )
    // Main iron ball
    drawCircle(
        color = accentColor,
        radius = radius,
        center = bellCenter
    )
    // Specular highlight
    drawCircle(
        color = Color.White.copy(alpha = 0.28f),
        radius = radius * 0.28f,
        center = Offset(bellCenter.x - radius * 0.28f, bellCenter.y - radius * 0.25f)
    )
}

private fun cycleDurationMs(kind: AnimationKind): Int = when (kind) {
    AnimationKind.SWING_TWO_HAND, AnimationKind.SWING_ONE_ARM, AnimationKind.HIGH_PULL -> 1600
    AnimationKind.SNATCH, AnimationKind.CLEAN, AnimationKind.PUSH_PRESS -> 2000
    AnimationKind.TURKISH_GET_UP, AnimationKind.HALF_TGU -> 3400
    AnimationKind.MOBILITY_CHILD_POSE, AnimationKind.MOBILITY_HAMSTRING_STRETCH -> 3200
    else -> 2400
}

private fun keyframesFor(kind: AnimationKind): Pair<Pose, Pose> = when (kind) {
    AnimationKind.DEADLIFT, AnimationKind.RDL -> Pair(
        // Bottom hip hinge
        Pose(
            head = Offset(0.64f, 0.36f),
            shoulder = Offset(0.56f, 0.44f),
            elbow = Offset(0.54f, 0.60f),
            hand = Offset(0.53f, 0.74f),
            hip = Offset(0.35f, 0.55f),
            kneeFront = Offset(0.46f, 0.70f),
            footFront = Offset(0.46f, 0.86f),
            kneeBack = Offset(0.42f, 0.70f),
            footBack = Offset(0.42f, 0.86f),
            kb = Offset(0.53f, 0.78f),
            activeZone = ActiveZone.POSTERIOR
        ),
        // Standing lockout
        Pose(
            head = Offset(0.48f, 0.16f),
            shoulder = Offset(0.48f, 0.27f),
            elbow = Offset(0.50f, 0.43f),
            hand = Offset(0.51f, 0.56f),
            hip = Offset(0.47f, 0.52f),
            kneeFront = Offset(0.48f, 0.69f),
            footFront = Offset(0.46f, 0.86f),
            kneeBack = Offset(0.45f, 0.69f),
            footBack = Offset(0.42f, 0.86f),
            kb = Offset(0.51f, 0.60f),
            activeZone = ActiveZone.POSTERIOR
        )
    )

    AnimationKind.SINGLE_LEG_RDL -> Pair(
        // Standing
        Pose(
            head = Offset(0.46f, 0.16f),
            shoulder = Offset(0.46f, 0.27f),
            elbow = Offset(0.48f, 0.43f),
            hand = Offset(0.50f, 0.56f),
            hip = Offset(0.46f, 0.52f),
            kneeFront = Offset(0.47f, 0.69f),
            footFront = Offset(0.47f, 0.86f),
            kneeBack = Offset(0.43f, 0.70f),
            footBack = Offset(0.41f, 0.84f),
            kb = Offset(0.50f, 0.60f),
            activeZone = ActiveZone.POSTERIOR
        ),
        // Hinged on 1 leg
        Pose(
            head = Offset(0.73f, 0.43f),
            shoulder = Offset(0.63f, 0.47f),
            elbow = Offset(0.61f, 0.62f),
            hand = Offset(0.60f, 0.74f),
            hip = Offset(0.44f, 0.52f),
            kneeFront = Offset(0.48f, 0.69f),
            footFront = Offset(0.47f, 0.86f),
            kneeBack = Offset(0.28f, 0.48f),
            footBack = Offset(0.14f, 0.44f),
            kb = Offset(0.60f, 0.78f),
            activeZone = ActiveZone.POSTERIOR
        )
    )

    AnimationKind.SWING_TWO_HAND, AnimationKind.SWING_ONE_ARM -> Pair(
        // Hike / Backswing
        Pose(
            head = Offset(0.63f, 0.36f),
            shoulder = Offset(0.55f, 0.44f),
            elbow = Offset(0.45f, 0.56f),
            hand = Offset(0.36f, 0.63f),
            hip = Offset(0.34f, 0.55f),
            kneeFront = Offset(0.47f, 0.70f),
            footFront = Offset(0.47f, 0.86f),
            kneeBack = Offset(0.43f, 0.70f),
            footBack = Offset(0.43f, 0.86f),
            kb = Offset(0.32f, 0.66f),
            activeZone = ActiveZone.POSTERIOR
        ),
        // Explosive Hip Lockout + Chest Float
        Pose(
            head = Offset(0.45f, 0.16f),
            shoulder = Offset(0.45f, 0.27f),
            elbow = Offset(0.60f, 0.31f),
            hand = Offset(0.74f, 0.33f),
            hip = Offset(0.48f, 0.52f),
            kneeFront = Offset(0.48f, 0.69f),
            footFront = Offset(0.47f, 0.86f),
            kneeBack = Offset(0.44f, 0.69f),
            footBack = Offset(0.43f, 0.86f),
            kb = Offset(0.78f, 0.34f),
            activeZone = ActiveZone.POSTERIOR
        )
    )

    AnimationKind.CLEAN -> Pair(
        // Backswing
        Pose(
            head = Offset(0.62f, 0.36f),
            shoulder = Offset(0.54f, 0.44f),
            elbow = Offset(0.47f, 0.57f),
            hand = Offset(0.41f, 0.66f),
            hip = Offset(0.35f, 0.55f),
            kneeFront = Offset(0.47f, 0.70f),
            footFront = Offset(0.47f, 0.86f),
            kneeBack = Offset(0.43f, 0.70f),
            footBack = Offset(0.43f, 0.86f),
            kb = Offset(0.38f, 0.69f),
            activeZone = ActiveZone.FULL
        ),
        // Rack Position
        Pose(
            head = Offset(0.47f, 0.16f),
            shoulder = Offset(0.47f, 0.27f),
            elbow = Offset(0.50f, 0.43f),
            hand = Offset(0.54f, 0.31f),
            hip = Offset(0.47f, 0.52f),
            kneeFront = Offset(0.48f, 0.69f),
            footFront = Offset(0.47f, 0.86f),
            kneeBack = Offset(0.44f, 0.69f),
            footBack = Offset(0.43f, 0.86f),
            kb = Offset(0.56f, 0.33f),
            activeZone = ActiveZone.FULL
        )
    )

    AnimationKind.SNATCH -> Pair(
        // Backswing
        Pose(
            head = Offset(0.61f, 0.38f),
            shoulder = Offset(0.54f, 0.46f),
            elbow = Offset(0.46f, 0.59f),
            hand = Offset(0.39f, 0.67f),
            hip = Offset(0.36f, 0.57f),
            kneeFront = Offset(0.48f, 0.71f),
            footFront = Offset(0.48f, 0.86f),
            kneeBack = Offset(0.44f, 0.71f),
            footBack = Offset(0.44f, 0.86f),
            kb = Offset(0.36f, 0.70f),
            activeZone = ActiveZone.FULL
        ),
        // Overhead Lockout
        Pose(
            head = Offset(0.48f, 0.24f),
            shoulder = Offset(0.48f, 0.34f),
            elbow = Offset(0.49f, 0.21f),
            hand = Offset(0.50f, 0.11f),
            hip = Offset(0.48f, 0.56f),
            kneeFront = Offset(0.49f, 0.71f),
            footFront = Offset(0.48f, 0.86f),
            kneeBack = Offset(0.45f, 0.71f),
            footBack = Offset(0.44f, 0.86f),
            kb = Offset(0.50f, 0.08f),
            activeZone = ActiveZone.FULL
        )
    )

    AnimationKind.GOBLET_SQUAT, AnimationKind.RACK_SQUAT -> Pair(
        // Standing with KB at chest
        Pose(
            head = Offset(0.48f, 0.16f),
            shoulder = Offset(0.48f, 0.27f),
            elbow = Offset(0.53f, 0.41f),
            hand = Offset(0.58f, 0.33f),
            hip = Offset(0.47f, 0.52f),
            kneeFront = Offset(0.49f, 0.69f),
            footFront = Offset(0.48f, 0.86f),
            kneeBack = Offset(0.45f, 0.69f),
            footBack = Offset(0.44f, 0.86f),
            kb = Offset(0.60f, 0.35f),
            activeZone = ActiveZone.QUADS
        ),
        // Deep Squat
        Pose(
            head = Offset(0.52f, 0.36f),
            shoulder = Offset(0.49f, 0.47f),
            elbow = Offset(0.56f, 0.60f),
            hand = Offset(0.60f, 0.51f),
            hip = Offset(0.37f, 0.68f),
            kneeFront = Offset(0.58f, 0.68f),
            footFront = Offset(0.48f, 0.86f),
            kneeBack = Offset(0.54f, 0.69f),
            footBack = Offset(0.44f, 0.86f),
            kb = Offset(0.63f, 0.53f),
            activeZone = ActiveZone.QUADS
        )
    )

    AnimationKind.REVERSE_LUNGE, AnimationKind.BULGARIAN_SPLIT_SQUAT -> Pair(
        // Upright split stance
        Pose(
            head = Offset(0.50f, 0.17f),
            shoulder = Offset(0.50f, 0.28f),
            elbow = Offset(0.54f, 0.42f),
            hand = Offset(0.58f, 0.34f),
            hip = Offset(0.49f, 0.52f),
            kneeFront = Offset(0.56f, 0.69f),
            footFront = Offset(0.58f, 0.86f),
            kneeBack = Offset(0.42f, 0.69f),
            footBack = Offset(0.36f, 0.86f),
            kb = Offset(0.60f, 0.36f),
            activeZone = ActiveZone.QUADS
        ),
        // Deep Lunge
        Pose(
            head = Offset(0.51f, 0.31f),
            shoulder = Offset(0.50f, 0.42f),
            elbow = Offset(0.54f, 0.55f),
            hand = Offset(0.58f, 0.47f),
            hip = Offset(0.48f, 0.64f),
            kneeFront = Offset(0.64f, 0.65f),
            footFront = Offset(0.62f, 0.86f),
            kneeBack = Offset(0.42f, 0.82f),
            footBack = Offset(0.28f, 0.85f),
            kb = Offset(0.60f, 0.49f),
            activeZone = ActiveZone.QUADS
        )
    )

    AnimationKind.COSSACK_SQUAT -> Pair(
        // Wide stance center
        Pose(
            head = Offset(0.50f, 0.20f),
            shoulder = Offset(0.50f, 0.31f),
            elbow = Offset(0.50f, 0.44f),
            hand = Offset(0.50f, 0.39f),
            hip = Offset(0.50f, 0.54f),
            kneeFront = Offset(0.64f, 0.70f),
            footFront = Offset(0.74f, 0.86f),
            kneeBack = Offset(0.36f, 0.70f),
            footBack = Offset(0.26f, 0.86f),
            kb = Offset(0.50f, 0.41f),
            activeZone = ActiveZone.QUADS
        ),
        // Shifted deep lateral squat
        Pose(
            head = Offset(0.64f, 0.38f),
            shoulder = Offset(0.64f, 0.49f),
            elbow = Offset(0.64f, 0.60f),
            hand = Offset(0.64f, 0.55f),
            hip = Offset(0.64f, 0.71f),
            kneeFront = Offset(0.77f, 0.69f),
            footFront = Offset(0.74f, 0.86f),
            kneeBack = Offset(0.45f, 0.78f),
            footBack = Offset(0.26f, 0.86f),
            kb = Offset(0.64f, 0.57f),
            activeZone = ActiveZone.QUADS
        )
    )

    AnimationKind.OVERHEAD_PRESS, AnimationKind.PUSH_PRESS, AnimationKind.BOTTOMS_UP_PRESS -> Pair(
        // Rack Position (or slight dip for Push Press)
        Pose(
            head = Offset(0.48f, 0.24f),
            shoulder = Offset(0.48f, 0.35f),
            elbow = Offset(0.53f, 0.48f),
            hand = Offset(0.56f, 0.36f),
            hip = Offset(0.48f, 0.57f),
            kneeFront = Offset(if (kind == AnimationKind.PUSH_PRESS) 0.54f else 0.49f, 0.72f),
            footFront = Offset(0.48f, 0.86f),
            kneeBack = Offset(if (kind == AnimationKind.PUSH_PRESS) 0.50f else 0.45f, 0.72f),
            footBack = Offset(0.44f, 0.86f),
            kb = Offset(0.57f, 0.36f),
            kbBottomsUp = kind == AnimationKind.BOTTOMS_UP_PRESS,
            activeZone = ActiveZone.SHOULDERS
        ),
        // Locked Overhead
        Pose(
            head = Offset(0.48f, 0.23f),
            shoulder = Offset(0.48f, 0.34f),
            elbow = Offset(0.50f, 0.21f),
            hand = Offset(0.50f, 0.11f),
            hip = Offset(0.48f, 0.56f),
            kneeFront = Offset(0.49f, 0.71f),
            footFront = Offset(0.48f, 0.86f),
            kneeBack = Offset(0.45f, 0.71f),
            footBack = Offset(0.44f, 0.86f),
            kb = Offset(0.50f, 0.09f),
            kbBottomsUp = kind == AnimationKind.BOTTOMS_UP_PRESS,
            activeZone = ActiveZone.SHOULDERS
        )
    )

    AnimationKind.FLOOR_PRESS -> Pair(
        // Lying on floor, elbow resting on mat
        Pose(
            head = Offset(0.20f, 0.77f),
            shoulder = Offset(0.32f, 0.81f),
            elbow = Offset(0.36f, 0.83f),
            hand = Offset(0.36f, 0.67f),
            hip = Offset(0.58f, 0.82f),
            kneeFront = Offset(0.71f, 0.65f),
            footFront = Offset(0.81f, 0.85f),
            kneeBack = Offset(0.68f, 0.66f),
            footBack = Offset(0.78f, 0.85f),
            kb = Offset(0.36f, 0.63f),
            activeZone = ActiveZone.SHOULDERS
        ),
        // Pressed straight up
        Pose(
            head = Offset(0.20f, 0.77f),
            shoulder = Offset(0.32f, 0.81f),
            elbow = Offset(0.34f, 0.63f),
            hand = Offset(0.35f, 0.45f),
            hip = Offset(0.58f, 0.82f),
            kneeFront = Offset(0.71f, 0.65f),
            footFront = Offset(0.81f, 0.85f),
            kneeBack = Offset(0.68f, 0.66f),
            footBack = Offset(0.78f, 0.85f),
            kb = Offset(0.35f, 0.41f),
            activeZone = ActiveZone.SHOULDERS
        )
    )

    AnimationKind.HALO -> Pair(
        // KB in front of face
        Pose(
            head = Offset(0.50f, 0.24f),
            shoulder = Offset(0.50f, 0.35f),
            elbow = Offset(0.58f, 0.37f),
            hand = Offset(0.63f, 0.26f),
            hip = Offset(0.50f, 0.58f),
            kneeFront = Offset(0.50f, 0.73f),
            footFront = Offset(0.50f, 0.86f),
            kneeBack = Offset(0.46f, 0.73f),
            footBack = Offset(0.46f, 0.86f),
            kb = Offset(0.65f, 0.25f),
            kbBottomsUp = true,
            activeZone = ActiveZone.SHOULDERS
        ),
        // KB circling behind neck
        Pose(
            head = Offset(0.50f, 0.24f),
            shoulder = Offset(0.50f, 0.35f),
            elbow = Offset(0.44f, 0.24f),
            hand = Offset(0.37f, 0.24f),
            hip = Offset(0.50f, 0.58f),
            kneeFront = Offset(0.50f, 0.73f),
            footFront = Offset(0.50f, 0.86f),
            kneeBack = Offset(0.46f, 0.73f),
            footBack = Offset(0.46f, 0.86f),
            kb = Offset(0.35f, 0.24f),
            kbBottomsUp = true,
            activeZone = ActiveZone.SHOULDERS
        )
    )

    AnimationKind.SINGLE_ARM_ROW, AnimationKind.GORILLA_ROW -> Pair(
        // Hinged arm extended down
        Pose(
            head = Offset(0.67f, 0.38f),
            shoulder = Offset(0.57f, 0.45f),
            elbow = Offset(0.57f, 0.61f),
            hand = Offset(0.57f, 0.75f),
            hip = Offset(0.34f, 0.51f),
            kneeFront = Offset(0.52f, 0.68f),
            footFront = Offset(0.54f, 0.86f),
            kneeBack = Offset(0.34f, 0.69f),
            footBack = Offset(0.30f, 0.86f),
            kb = Offset(0.57f, 0.78f),
            activeZone = ActiveZone.BACK
        ),
        // Pulled to hip
        Pose(
            head = Offset(0.67f, 0.38f),
            shoulder = Offset(0.57f, 0.45f),
            elbow = Offset(0.43f, 0.39f),
            hand = Offset(0.46f, 0.55f),
            hip = Offset(0.34f, 0.51f),
            kneeFront = Offset(0.52f, 0.68f),
            footFront = Offset(0.54f, 0.86f),
            kneeBack = Offset(0.34f, 0.69f),
            footBack = Offset(0.30f, 0.86f),
            kb = Offset(0.46f, 0.59f),
            activeZone = ActiveZone.BACK
        )
    )

    AnimationKind.HIGH_PULL -> Pair(
        // Backswing
        Pose(
            head = Offset(0.62f, 0.36f),
            shoulder = Offset(0.54f, 0.44f),
            elbow = Offset(0.46f, 0.58f),
            hand = Offset(0.38f, 0.65f),
            hip = Offset(0.35f, 0.55f),
            kneeFront = Offset(0.47f, 0.70f),
            footFront = Offset(0.47f, 0.86f),
            kneeBack = Offset(0.43f, 0.70f),
            footBack = Offset(0.43f, 0.86f),
            kb = Offset(0.35f, 0.68f),
            activeZone = ActiveZone.BACK
        ),
        // Explosive elbow-back pull
        Pose(
            head = Offset(0.47f, 0.16f),
            shoulder = Offset(0.47f, 0.27f),
            elbow = Offset(0.34f, 0.26f),
            hand = Offset(0.54f, 0.27f),
            hip = Offset(0.48f, 0.52f),
            kneeFront = Offset(0.48f, 0.69f),
            footFront = Offset(0.47f, 0.86f),
            kneeBack = Offset(0.44f, 0.69f),
            footBack = Offset(0.43f, 0.86f),
            kb = Offset(0.59f, 0.28f),
            activeZone = ActiveZone.BACK
        )
    )

    AnimationKind.HALF_TGU -> Pair(
        // Supine with arm vertical
        Pose(
            head = Offset(0.22f, 0.77f),
            shoulder = Offset(0.33f, 0.80f),
            elbow = Offset(0.34f, 0.62f),
            hand = Offset(0.35f, 0.46f),
            hip = Offset(0.57f, 0.81f),
            kneeFront = Offset(0.70f, 0.65f),
            footFront = Offset(0.79f, 0.85f),
            kneeBack = Offset(0.72f, 0.83f),
            footBack = Offset(0.87f, 0.85f),
            kb = Offset(0.35f, 0.41f),
            activeZone = ActiveZone.FULL
        ),
        // High bridge / elbow-hand transition
        Pose(
            head = Offset(0.37f, 0.48f),
            shoulder = Offset(0.42f, 0.55f),
            elbow = Offset(0.42f, 0.37f),
            hand = Offset(0.43f, 0.21f),
            hip = Offset(0.57f, 0.61f),
            kneeFront = Offset(0.72f, 0.64f),
            footFront = Offset(0.78f, 0.85f),
            kneeBack = Offset(0.68f, 0.74f),
            footBack = Offset(0.84f, 0.85f),
            kb = Offset(0.43f, 0.17f),
            activeZone = ActiveZone.FULL
        )
    )

    AnimationKind.TURKISH_GET_UP -> Pair(
        // Low lunge transition
        Pose(
            head = Offset(0.45f, 0.42f),
            shoulder = Offset(0.45f, 0.52f),
            elbow = Offset(0.46f, 0.36f),
            hand = Offset(0.46f, 0.22f),
            hip = Offset(0.48f, 0.69f),
            kneeFront = Offset(0.64f, 0.68f),
            footFront = Offset(0.64f, 0.86f),
            kneeBack = Offset(0.42f, 0.84f),
            footBack = Offset(0.28f, 0.85f),
            kb = Offset(0.46f, 0.18f),
            activeZone = ActiveZone.FULL
        ),
        // Standing tall overhead
        Pose(
            head = Offset(0.48f, 0.24f),
            shoulder = Offset(0.48f, 0.35f),
            elbow = Offset(0.49f, 0.22f),
            hand = Offset(0.50f, 0.11f),
            hip = Offset(0.48f, 0.57f),
            kneeFront = Offset(0.50f, 0.72f),
            footFront = Offset(0.50f, 0.86f),
            kneeBack = Offset(0.46f, 0.72f),
            footBack = Offset(0.46f, 0.86f),
            kb = Offset(0.50f, 0.08f),
            activeZone = ActiveZone.FULL
        )
    )

    AnimationKind.SUITCASE_CARRY -> Pair(
        // Stride A
        Pose(
            head = Offset(0.49f, 0.16f),
            shoulder = Offset(0.49f, 0.27f),
            elbow = Offset(0.50f, 0.43f),
            hand = Offset(0.50f, 0.57f),
            hip = Offset(0.49f, 0.52f),
            kneeFront = Offset(0.56f, 0.68f),
            footFront = Offset(0.61f, 0.86f),
            kneeBack = Offset(0.42f, 0.69f),
            footBack = Offset(0.36f, 0.85f),
            kb = Offset(0.50f, 0.62f),
            activeZone = ActiveZone.CORE
        ),
        // Stride B
        Pose(
            head = Offset(0.49f, 0.17f),
            shoulder = Offset(0.49f, 0.28f),
            elbow = Offset(0.50f, 0.44f),
            hand = Offset(0.50f, 0.58f),
            hip = Offset(0.49f, 0.52f),
            kneeFront = Offset(0.43f, 0.69f),
            footFront = Offset(0.37f, 0.86f),
            kneeBack = Offset(0.56f, 0.68f),
            footBack = Offset(0.62f, 0.85f),
            kb = Offset(0.50f, 0.63f),
            activeZone = ActiveZone.CORE
        )
    )

    AnimationKind.RACK_CARRY -> Pair(
        // Stride A with Rack KB
        Pose(
            head = Offset(0.49f, 0.16f),
            shoulder = Offset(0.49f, 0.27f),
            elbow = Offset(0.52f, 0.41f),
            hand = Offset(0.55f, 0.31f),
            hip = Offset(0.49f, 0.52f),
            kneeFront = Offset(0.56f, 0.68f),
            footFront = Offset(0.61f, 0.86f),
            kneeBack = Offset(0.42f, 0.69f),
            footBack = Offset(0.36f, 0.85f),
            kb = Offset(0.57f, 0.33f),
            activeZone = ActiveZone.CORE
        ),
        // Stride B
        Pose(
            head = Offset(0.49f, 0.17f),
            shoulder = Offset(0.49f, 0.28f),
            elbow = Offset(0.52f, 0.42f),
            hand = Offset(0.55f, 0.32f),
            hip = Offset(0.49f, 0.52f),
            kneeFront = Offset(0.43f, 0.69f),
            footFront = Offset(0.37f, 0.86f),
            kneeBack = Offset(0.56f, 0.68f),
            footBack = Offset(0.62f, 0.85f),
            kb = Offset(0.57f, 0.34f),
            activeZone = ActiveZone.CORE
        )
    )

    AnimationKind.PLANK_PULL_THROUGH -> Pair(
        // High plank pulling KB right -> left
        Pose(
            head = Offset(0.23f, 0.50f),
            shoulder = Offset(0.32f, 0.56f),
            elbow = Offset(0.32f, 0.71f),
            hand = Offset(0.32f, 0.85f),
            hip = Offset(0.56f, 0.64f),
            kneeFront = Offset(0.70f, 0.74f),
            footFront = Offset(0.84f, 0.85f),
            kneeBack = Offset(0.68f, 0.75f),
            footBack = Offset(0.81f, 0.85f),
            kb = Offset(0.42f, 0.82f),
            activeZone = ActiveZone.CORE
        ),
        // High plank pulling KB across
        Pose(
            head = Offset(0.23f, 0.50f),
            shoulder = Offset(0.32f, 0.56f),
            elbow = Offset(0.30f, 0.71f),
            hand = Offset(0.27f, 0.84f),
            hip = Offset(0.56f, 0.64f),
            kneeFront = Offset(0.70f, 0.74f),
            footFront = Offset(0.84f, 0.85f),
            kneeBack = Offset(0.68f, 0.75f),
            footBack = Offset(0.81f, 0.85f),
            kb = Offset(0.23f, 0.82f),
            activeZone = ActiveZone.CORE
        )
    )

    AnimationKind.DEAD_BUG -> Pair(
        // Knees at 90 degrees, KB vertical
        Pose(
            head = Offset(0.20f, 0.77f),
            shoulder = Offset(0.32f, 0.81f),
            elbow = Offset(0.33f, 0.64f),
            hand = Offset(0.34f, 0.49f),
            hip = Offset(0.58f, 0.82f),
            kneeFront = Offset(0.58f, 0.60f),
            footFront = Offset(0.75f, 0.60f),
            kneeBack = Offset(0.55f, 0.62f),
            footBack = Offset(0.72f, 0.62f),
            kb = Offset(0.34f, 0.45f),
            activeZone = ActiveZone.CORE
        ),
        // One leg extended low, back flat
        Pose(
            head = Offset(0.20f, 0.77f),
            shoulder = Offset(0.32f, 0.81f),
            elbow = Offset(0.33f, 0.64f),
            hand = Offset(0.34f, 0.49f),
            hip = Offset(0.58f, 0.82f),
            kneeFront = Offset(0.73f, 0.78f),
            footFront = Offset(0.88f, 0.75f),
            kneeBack = Offset(0.57f, 0.60f),
            footBack = Offset(0.74f, 0.60f),
            kb = Offset(0.34f, 0.45f),
            activeZone = ActiveZone.CORE
        )
    )

    // ==================== WARM-UP & COOLDOWN MOBILITY ====================
    AnimationKind.MOBILITY_CAT_COW -> Pair(
        Pose(
            head = Offset(0.25f, 0.56f),
            shoulder = Offset(0.35f, 0.58f),
            elbow = Offset(0.35f, 0.72f),
            hand = Offset(0.35f, 0.85f),
            hip = Offset(0.65f, 0.58f),
            kneeFront = Offset(0.65f, 0.84f),
            footFront = Offset(0.80f, 0.85f),
            kneeBack = Offset(0.62f, 0.84f),
            footBack = Offset(0.77f, 0.85f),
            kb = Offset.Zero,
            showKb = false,
            activeZone = ActiveZone.BACK
        ),
        Pose(
            head = Offset(0.25f, 0.63f),
            shoulder = Offset(0.35f, 0.50f),
            elbow = Offset(0.35f, 0.68f),
            hand = Offset(0.35f, 0.85f),
            hip = Offset(0.65f, 0.52f),
            kneeFront = Offset(0.65f, 0.84f),
            footFront = Offset(0.80f, 0.85f),
            kneeBack = Offset(0.62f, 0.84f),
            footBack = Offset(0.77f, 0.85f),
            kb = Offset.Zero,
            showKb = false,
            activeZone = ActiveZone.BACK
        )
    )

    AnimationKind.MOBILITY_HIP_CIRCLE -> Pair(
        Pose(
            head = Offset(0.48f, 0.18f),
            shoulder = Offset(0.48f, 0.29f),
            elbow = Offset(0.55f, 0.42f),
            hand = Offset(0.49f, 0.51f),
            hip = Offset(0.48f, 0.52f),
            kneeFront = Offset(0.49f, 0.69f),
            footFront = Offset(0.48f, 0.86f),
            kneeBack = Offset(0.45f, 0.69f),
            footBack = Offset(0.44f, 0.86f),
            kb = Offset.Zero,
            showKb = false,
            activeZone = ActiveZone.POSTERIOR
        ),
        Pose(
            head = Offset(0.64f, 0.36f),
            shoulder = Offset(0.56f, 0.44f),
            elbow = Offset(0.47f, 0.52f),
            hand = Offset(0.42f, 0.55f),
            hip = Offset(0.35f, 0.54f),
            kneeFront = Offset(0.48f, 0.70f),
            footFront = Offset(0.48f, 0.86f),
            kneeBack = Offset(0.44f, 0.70f),
            footBack = Offset(0.44f, 0.86f),
            kb = Offset.Zero,
            showKb = false,
            activeZone = ActiveZone.POSTERIOR
        )
    )

    AnimationKind.MOBILITY_WORLD_GREATEST -> Pair(
        Pose(
            head = Offset(0.32f, 0.55f),
            shoulder = Offset(0.40f, 0.60f),
            elbow = Offset(0.40f, 0.73f),
            hand = Offset(0.40f, 0.85f),
            hip = Offset(0.57f, 0.66f),
            kneeFront = Offset(0.40f, 0.68f),
            footFront = Offset(0.36f, 0.85f),
            kneeBack = Offset(0.69f, 0.76f),
            footBack = Offset(0.83f, 0.85f),
            kb = Offset.Zero,
            showKb = false,
            activeZone = ActiveZone.FULL
        ),
        Pose(
            head = Offset(0.36f, 0.48f),
            shoulder = Offset(0.42f, 0.54f),
            elbow = Offset(0.41f, 0.36f),
            hand = Offset(0.40f, 0.20f),
            hip = Offset(0.57f, 0.64f),
            kneeFront = Offset(0.40f, 0.68f),
            footFront = Offset(0.36f, 0.85f),
            kneeBack = Offset(0.69f, 0.76f),
            footBack = Offset(0.83f, 0.85f),
            kb = Offset.Zero,
            showKb = false,
            activeZone = ActiveZone.FULL
        )
    )

    AnimationKind.MOBILITY_SHOULDER_PASS -> Pair(
        Pose(
            head = Offset(0.49f, 0.18f),
            shoulder = Offset(0.49f, 0.29f),
            elbow = Offset(0.59f, 0.36f),
            hand = Offset(0.68f, 0.41f),
            hip = Offset(0.49f, 0.53f),
            kneeFront = Offset(0.50f, 0.70f),
            footFront = Offset(0.49f, 0.86f),
            kneeBack = Offset(0.46f, 0.70f),
            footBack = Offset(0.45f, 0.86f),
            kb = Offset.Zero,
            showKb = false,
            activeZone = ActiveZone.SHOULDERS
        ),
        Pose(
            head = Offset(0.51f, 0.37f),
            shoulder = Offset(0.49f, 0.48f),
            elbow = Offset(0.55f, 0.35f),
            hand = Offset(0.58f, 0.22f),
            hip = Offset(0.39f, 0.69f),
            kneeFront = Offset(0.57f, 0.68f),
            footFront = Offset(0.49f, 0.86f),
            kneeBack = Offset(0.53f, 0.69f),
            footBack = Offset(0.45f, 0.86f),
            kb = Offset.Zero,
            showKb = false,
            activeZone = ActiveZone.FULL
        )
    )

    AnimationKind.MOBILITY_HAMSTRING_STRETCH -> Pair(
        Pose(
            head = Offset(0.48f, 0.32f),
            shoulder = Offset(0.48f, 0.43f),
            elbow = Offset(0.52f, 0.56f),
            hand = Offset(0.55f, 0.68f),
            hip = Offset(0.48f, 0.65f),
            kneeFront = Offset(0.64f, 0.66f),
            footFront = Offset(0.64f, 0.85f),
            kneeBack = Offset(0.45f, 0.84f),
            footBack = Offset(0.30f, 0.85f),
            kb = Offset.Zero,
            showKb = false,
            activeZone = ActiveZone.POSTERIOR
        ),
        Pose(
            head = Offset(0.58f, 0.46f),
            shoulder = Offset(0.51f, 0.54f),
            elbow = Offset(0.59f, 0.66f),
            hand = Offset(0.67f, 0.76f),
            hip = Offset(0.38f, 0.65f),
            kneeFront = Offset(0.58f, 0.75f),
            footFront = Offset(0.76f, 0.85f),
            kneeBack = Offset(0.42f, 0.84f),
            footBack = Offset(0.28f, 0.85f),
            kb = Offset.Zero,
            showKb = false,
            activeZone = ActiveZone.POSTERIOR
        )
    )

    AnimationKind.MOBILITY_CHILD_POSE -> Pair(
        Pose(
            head = Offset(0.36f, 0.76f),
            shoulder = Offset(0.46f, 0.74f),
            elbow = Offset(0.28f, 0.82f),
            hand = Offset(0.14f, 0.85f),
            hip = Offset(0.72f, 0.72f),
            kneeFront = Offset(0.57f, 0.84f),
            footFront = Offset(0.80f, 0.85f),
            kneeBack = Offset(0.55f, 0.84f),
            footBack = Offset(0.78f, 0.85f),
            kb = Offset.Zero,
            showKb = false,
            activeZone = ActiveZone.BACK
        ),
        Pose(
            head = Offset(0.34f, 0.79f),
            shoulder = Offset(0.44f, 0.76f),
            elbow = Offset(0.26f, 0.83f),
            hand = Offset(0.12f, 0.85f),
            hip = Offset(0.74f, 0.74f),
            kneeFront = Offset(0.57f, 0.84f),
            footFront = Offset(0.80f, 0.85f),
            kneeBack = Offset(0.55f, 0.84f),
            footBack = Offset(0.78f, 0.85f),
            kb = Offset.Zero,
            showKb = false,
            activeZone = ActiveZone.BACK
        )
    )
}
