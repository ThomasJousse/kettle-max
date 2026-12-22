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
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.kettlemax.app.domain.model.AnimationKind
import kotlin.math.abs
import kotlin.math.hypot

@Composable
fun KettlebellExerciseCanvas(
    animationKind: AnimationKind,
    modifier: Modifier = Modifier,
    isPlaying: Boolean = true,
    showPhaseBadge: Boolean = true
) {
    val spec = remember(animationKind) { ExerciseMotionCatalog.specFor(animationKind) }
    val trajectoryPoints = remember(spec) { KinematicSolver.sampleKbTrajectory(spec, samples = 30) }

    val transition = rememberInfiniteTransition(label = "kb_kinematic_anim")
    val rawProgress by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = spec.durationMs, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "kb_cycle"
    )

    val progress = if (isPlaying) rawProgress else 0.46f
    val frame = KinematicSolver.evaluate(spec, progress)

    val bgColor = MaterialTheme.colorScheme.surfaceContainerHigh
    val accentColor = MaterialTheme.colorScheme.primary
    val isDarkBg = bgColor.red * 0.299f + bgColor.green * 0.587f + bgColor.blue * 0.114f < 0.5f

    // High-contrast modern athletic silhouette palette with 3D front/back depth separation
    val skinFront = if (isDarkBg) Color(0xFFE8EEF7) else Color(0xFF334155)
    val skinHighlight = if (isDarkBg) Color(0xFFFFFFFF) else Color(0xFF475569)
    val skinBack = if (isDarkBg) Color(0xFF8899AF) else Color(0xFF64748B)
    val apparelTopLight = if (isDarkBg) Color(0xFF5D728E) else Color(0xFF334155)
    val apparelTopDark = if (isDarkBg) Color(0xFF3B4C63) else Color(0xFF1E293B)
    val apparelBackSleeve = if (isDarkBg) Color(0xFF415268) else Color(0xFF475569)
    val apparelShorts = if (isDarkBg) Color(0xFF222E40) else Color(0xFF0F172A)
    val apparelShortsBack = if (isDarkBg) Color(0xFF1A2433) else Color(0xFF1E293B)
    val shortsAccent = accentColor.copy(alpha = 0.78f)
    val shoeFront = if (isDarkBg) Color(0xFFCBD5E1) else Color(0xFF334155)
    val shoeBack = if (isDarkBg) Color(0xFF7B8C9F) else Color(0xFF64748B)
    val shoeSole = if (isDarkBg) Color(0xFFF8FAFC) else Color(0xFF94A3B8)
    val floorColor = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.28f)
    val benchColor = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.22f)
    val glowColor = Color(0xFFF59E0B)

    Box(
        modifier = modifier
            .clip(RoundedCornerShape(18.dp))
            .background(bgColor)
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height
            // Uniform 1:1 centered square projection — guarantees zero horizontal/vertical gabarit distortion
            val unit = minOf(w * 0.96f, h * 0.98f)
            val originX = (w - unit) * 0.5f
            val originY = (h - unit) * 0.5f
            fun pt(v: Vec2) = Offset(originX + v.x * unit, originY + v.y * unit)

            val floorY = originY + AthleteProportions.GROUND_Y * unit

            // 1. Studio floor line & optional Bulgarian Split Squat rear support bench
            drawLine(
                color = floorColor,
                start = Offset(w * 0.08f, floorY),
                end = Offset(w * 0.92f, floorY),
                strokeWidth = (unit * 0.0055f).coerceAtLeast(1.6f),
                cap = StrokeCap.Round
            )
            if (frame.showRearBench) {
                val benchTop = originY + 0.752f * unit
                val benchLeft = originX + 0.14f * unit
                val benchWidth = 0.17f * unit
                val benchHeight = floorY - benchTop
                drawRoundRect(
                    color = benchColor,
                    topLeft = Offset(benchLeft, benchTop),
                    size = Size(benchWidth, benchHeight),
                    cornerRadius = CornerRadius(unit * 0.015f, unit * 0.015f)
                )
            }

            val pHead = pt(frame.head)
            val pShoulder = pt(frame.shoulder)
            val pBackShoulder = pt(frame.backShoulder)
            val pHip = pt(frame.hip)
            val pBackHip = pt(frame.backHip)
            val pKneeF = pt(frame.kneeFront)
            val pAnkleF = pt(frame.ankleFront)
            val pKneeB = pt(frame.kneeBack)
            val pAnkleB = pt(frame.ankleBack)
            val pElbowF = pt(frame.elbowFront)
            val pHandF = pt(frame.handFront)
            val pElbowB = pt(frame.elbowBack)
            val pHandB = pt(frame.handBack)

            // Grounded soft ellipse shadow
            val minFootX = minOf(pAnkleF.x, pAnkleB.x, pHip.x)
            val maxFootX = maxOf(pAnkleF.x, pAnkleB.x, pHip.x)
            val shadowCenterX = (minFootX + maxFootX) * 0.5f
            val shadowWidth = ((maxFootX - minFootX) + unit * 0.22f).coerceIn(unit * 0.20f, w * 0.74f)
            drawOval(
                color = Color.Black.copy(alpha = if (isDarkBg) 0.36f else 0.13f),
                topLeft = Offset(shadowCenterX - shadowWidth * 0.5f, floorY - unit * 0.016f),
                size = Size(shadowWidth, unit * 0.032f)
            )

            // 2. True curved kettlebell trajectory path sampled along the kinematic motion
            if (trajectoryPoints.size >= 3) {
                val trajPath = Path().apply {
                    val first = pt(trajectoryPoints.first())
                    moveTo(first.x, first.y)
                    for (i in 1 until trajectoryPoints.size) {
                        val p = pt(trajectoryPoints[i])
                        lineTo(p.x, p.y)
                    }
                    close()
                }
                drawPath(
                    path = trajPath,
                    color = accentColor.copy(alpha = 0.28f),
                    style = Stroke(
                        width = (unit * 0.0085f).coerceAtLeast(1.8f),
                        cap = StrokeCap.Round,
                        join = StrokeJoin.Round,
                        pathEffect = PathEffect.dashPathEffect(
                            floatArrayOf(unit * 0.024f, unit * 0.020f), 0f
                        )
                    )
                )
            }

            // 3. Soft radial muscle activation glow
            drawActiveMuscleGlow(frame, ::pt, glowColor, unit)

            // Anatomical limb radii scaled cleanly to AthleteProportions
            val thighTopR = unit * 0.039f
            val kneeR = unit * 0.024f
            val ankleR = unit * 0.015f
            val upperArmR = unit * 0.024f
            val elbowR = unit * 0.018f
            val wristR = unit * 0.013f

            // 4. BACK LEG (anatomical thigh + shorts leg + knee + calf + sneaker)
            drawAnatomicalLimb(pBackHip, pKneeB, thighTopR * 0.96f, kneeR * 0.94f, bulge = 0.20f, color = skinBack)
            val backShortsEnd = lerpOffset(pBackHip, pKneeB, 0.44f)
            drawAnatomicalLimb(pBackHip, backShortsEnd, thighTopR * 1.04f, thighTopR * 0.80f, bulge = 0.06f, color = apparelShortsBack)
            drawCircle(skinBack, kneeR * 0.92f, pKneeB)
            drawAnatomicalLimb(pKneeB, pAnkleB, kneeR * 0.90f, ankleR * 0.92f, bulge = 0.28f, color = skinBack)
            drawAthleticShoe(
                ankle = pAnkleB,
                knee = pKneeB,
                grounded = frame.backFootGrounded,
                unit = unit,
                upperColor = shoeBack,
                soleColor = shoeSole.copy(alpha = 0.45f),
                // In front 3/4 wide stances (Sumo, Cossack, Halo, Slingshot), left foot toes open naturally left!
                facingLeft = if (frame.frontThreeQuarter) !frame.facingLeft else frame.facingLeft
            )

            // 5. BACK ARM (fully animated — never frozen!)
            drawAnatomicalLimb(pBackShoulder, pElbowB, upperArmR * 0.94f, elbowR * 0.92f, bulge = 0.18f, color = skinBack)
            val backSleeveEnd = lerpOffset(pBackShoulder, pElbowB, 0.36f)
            drawAnatomicalLimb(pBackShoulder, backSleeveEnd, upperArmR * 1.12f, upperArmR * 0.96f, bulge = 0.06f, color = apparelBackSleeve)
            drawCircle(skinBack, elbowR * 0.90f, pElbowB)
            drawAnatomicalLimb(pElbowB, pHandB, elbowR * 0.88f, wristR * 0.90f, bulge = 0.14f, color = skinBack)
            drawCircle(skinBack, wristR * 1.18f, pHandB)

            // 6A. BEHIND-BODY KETTLEBELL (e.g., Halo passing behind neck / Slingshot behind lower back)
            val kbCenterPt = frame.kbCenter?.let(::pt)
            val kbPivotPt = frame.kbHandlePivot?.let(::pt)
            val kbRadius = (unit * 0.048f).coerceAtLeast(5.5f)
            if (kbCenterPt != null && frame.kbBehindBody) {
                drawOrientedKettlebell(
                    bellCenter = kbCenterPt,
                    handlePivot = kbPivotPt ?: kbCenterPt,
                    radius = kbRadius * 0.94f,
                    angleDeg = frame.kbAngleDeg,
                    bottomsUp = frame.kbBottomsUp,
                    accentColor = accentColor.copy(alpha = 0.82f)
                )
            }

            // 6B. SCULPTED ANATOMICAL TORSO + CONNECTED NECK & HEAD
            drawAnatomicalTorso(
                hip = pHip,
                shoulder = pShoulder,
                spineCurve = frame.spineCurve * unit,
                unit = unit,
                topLight = apparelTopLight,
                topDark = apparelTopDark,
                shortsColor = apparelShorts,
                waistbandAccent = shortsAccent,
                facingLeft = frame.facingLeft
            )
            drawConnectedHeadAndNeck(
                shoulder = pShoulder,
                head = pHead,
                unit = unit,
                color = skinFront,
                highlight = skinHighlight,
                facingLeft = frame.facingLeft,
                frontThreeQuarter = frame.frontThreeQuarter
            )

            // 7. FRONT LEG (quad/hamstring + shorts sleeve + knee + gastrocnemius calf + sneaker)
            drawAnatomicalLimb(pHip, pKneeF, thighTopR * 1.04f, kneeR, bulge = 0.24f, color = skinFront)
            val frontShortsEnd = lerpOffset(pHip, pKneeF, 0.45f)
            drawAnatomicalLimb(pHip, frontShortsEnd, thighTopR * 1.12f, thighTopR * 0.86f, bulge = 0.08f, color = apparelShorts)
            drawCircle(skinFront, kneeR * 0.96f, pKneeF)
            drawAnatomicalLimb(pKneeF, pAnkleF, kneeR * 0.94f, ankleR, bulge = 0.30f, color = skinFront)
            drawAthleticShoe(
                ankle = pAnkleF,
                knee = pKneeF,
                grounded = frame.frontFootGrounded,
                unit = unit,
                upperColor = shoeFront,
                soleColor = shoeSole,
                facingLeft = frame.facingLeft
            )

            // 8. FRONT-SIDE KETTLEBELL (physically aligned to grip & forearm!)
            if (kbCenterPt != null && !frame.kbBehindBody) {
                drawOrientedKettlebell(
                    bellCenter = kbCenterPt,
                    handlePivot = kbPivotPt ?: kbCenterPt,
                    radius = kbRadius,
                    angleDeg = frame.kbAngleDeg,
                    bottomsUp = frame.kbBottomsUp,
                    accentColor = accentColor
                )
            }

            // 9. FRONT ARM (athletic sleeve over deltoid + sculpted bicep/tricep + elbow + forearm + gripping fist)
            drawAnatomicalLimb(pShoulder, pElbowF, upperArmR, elbowR, bulge = 0.22f, color = skinFront)
            val frontSleeveEnd = lerpOffset(pShoulder, pElbowF, 0.36f)
            drawAnatomicalLimb(pShoulder, frontSleeveEnd, upperArmR * 1.16f, upperArmR * 1.00f, bulge = 0.08f, color = apparelTopLight)
            drawCircle(skinFront, elbowR * 0.94f, pElbowF)
            drawAnatomicalLimb(pElbowF, pHandF, elbowR * 0.92f, wristR, bulge = 0.18f, color = skinFront)
            drawCircle(skinHighlight, wristR * 1.26f, pHandF)
        }

        if (showPhaseBadge) {
            Text(
                text = frame.phaseLabel,
                style = MaterialTheme.typography.labelSmall.copy(
                    fontWeight = FontWeight.SemiBold,
                    letterSpacing = 0.25.sp
                ),
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(10.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(MaterialTheme.colorScheme.surface.copy(alpha = 0.82f))
                    .padding(horizontal = 8.dp, vertical = 4.dp)
            )
        }
    }
}

private fun lerpOffset(a: Offset, b: Offset, t: Float): Offset =
    Offset(a.x + (b.x - a.x) * t, a.y + (b.y - a.y) * t)

/**
 * Draws a tapered anatomical limb with proximal muscle belly curvature between [start] and [end].
 */
private fun DrawScope.drawAnatomicalLimb(
    start: Offset,
    end: Offset,
    startRadius: Float,
    endRadius: Float,
    bulge: Float,
    color: Color
) {
    val dx = end.x - start.x
    val dy = end.y - start.y
    val len = hypot(dx, dy).coerceAtLeast(1f)
    val nx = -dy / len
    val ny = dx / len

    val belly = lerpOffset(start, end, 0.40f)
    val midRadius = ((startRadius + endRadius) * 0.5f) * (1f + bulge)

    val sLeft = Offset(start.x + nx * startRadius, start.y + ny * startRadius)
    val sRight = Offset(start.x - nx * startRadius, start.y - ny * startRadius)
    val eLeft = Offset(end.x + nx * endRadius, end.y + ny * endRadius)
    val eRight = Offset(end.x - nx * endRadius, end.y - ny * endRadius)

    val cLeft = Offset(belly.x + nx * midRadius, belly.y + ny * midRadius)
    val cRight = Offset(belly.x - nx * midRadius, belly.y - ny * midRadius)

    val path = Path().apply {
        moveTo(sLeft.x, sLeft.y)
        quadraticTo(cLeft.x, cLeft.y, eLeft.x, eLeft.y)
        lineTo(eRight.x, eRight.y)
        quadraticTo(cRight.x, cRight.y, sRight.x, sRight.y)
        close()
    }
    drawPath(path, color = color)
    drawCircle(color, startRadius * 0.96f, start)
    drawCircle(color, endRadius * 0.96f, end)
}

/**
 * Draws a sculpted athletic torso with pectoral/lat silhouette, optional thoracic/lumbar curve
 * (for Cat-Cow / Child's Pose), athletic shirt gradient, and pelvis shorts with amber waistband.
 */
private fun DrawScope.drawAnatomicalTorso(
    hip: Offset,
    shoulder: Offset,
    spineCurve: Float,
    unit: Float,
    topLight: Color,
    topDark: Color,
    shortsColor: Color,
    waistbandAccent: Color,
    facingLeft: Boolean
) {
    val dx = shoulder.x - hip.x
    val dy = shoulder.y - hip.y
    val len = hypot(dx, dy).coerceAtLeast(1f)
    val ux = dx / len
    val uy = dy / len
    val nx = -uy
    val ny = ux

    val chestR = unit * 0.049f
    val waistR = unit * 0.036f
    val pelvisR = unit * 0.047f

    val frontSign = if (facingLeft) -1f else 1f
    // Apply optional dorsal/ventral spine curve (positive = arched toward back, e.g. Cat pose)
    val curveOffset = Offset(-nx * frontSign * spineCurve, -ny * frontSign * spineCurve)

    val shTop = shoulder - Offset(ux * chestR * 0.14f, uy * chestR * 0.14f)
    val waist = lerpOffset(hip, shoulder, 0.36f) + curveOffset * 0.85f
    val chestMid = lerpOffset(hip, shoulder, 0.72f) + curveOffset * 0.95f
    val hipBase = hip + Offset(ux * pelvisR * 0.10f, uy * pelvisR * 0.10f)

    val shFront = Offset(shTop.x + nx * frontSign * chestR * 0.95f, shTop.y + ny * frontSign * chestR * 0.95f)
    val shBack = Offset(shTop.x - nx * frontSign * chestR * 0.90f, shTop.y - ny * frontSign * chestR * 0.90f)
    val chestCtrl = Offset(chestMid.x + nx * frontSign * chestR * 1.15f, chestMid.y + ny * frontSign * chestR * 1.15f)
    val backCtrl = Offset(chestMid.x - nx * frontSign * chestR * 1.02f, chestMid.y - ny * frontSign * chestR * 1.02f)

    val wFront = Offset(waist.x + nx * frontSign * waistR * 0.92f, waist.y + ny * frontSign * waistR * 0.92f)
    val wBack = Offset(waist.x - nx * frontSign * waistR * 0.96f, waist.y - ny * frontSign * waistR * 0.96f)

    val hFront = Offset(hipBase.x + nx * frontSign * pelvisR * 0.88f, hipBase.y + ny * frontSign * pelvisR * 0.88f)
    val hBack = Offset(hipBase.x - nx * frontSign * pelvisR * 1.08f, hipBase.y - ny * frontSign * pelvisR * 1.08f)

    val torsoBrush = Brush.linearGradient(
        colors = listOf(topLight, topDark),
        start = shFront,
        end = hBack
    )

    val torsoPath = Path().apply {
        moveTo(shFront.x, shFront.y)
        cubicTo(chestCtrl.x, chestCtrl.y, wFront.x, wFront.y, hFront.x, hFront.y)
        lineTo(hBack.x, hBack.y)
        cubicTo(wBack.x, wBack.y, backCtrl.x, backCtrl.y, shBack.x, shBack.y)
        close()
    }
    drawPath(torsoPath, brush = torsoBrush)
    drawCircle(brush = torsoBrush, radius = chestR * 0.92f, center = shoulder)

    // Pelvis / glutes athletic shorts
    val shortsTop = lerpOffset(hip, shoulder, 0.27f) + curveOffset * 0.35f
    drawAnatomicalLimb(hip, shortsTop, pelvisR * 1.04f, waistR * 1.02f, bulge = 0.08f, color = shortsColor)
    drawCircle(shortsColor, pelvisR * 0.96f, hip)

    // Crisp amber waistband stripe
    val wbStart = Offset(shortsTop.x + nx * waistR * 0.96f, shortsTop.y + ny * waistR * 0.96f)
    val wbEnd = Offset(shortsTop.x - nx * waistR * 0.96f, shortsTop.y - ny * waistR * 0.96f)
    drawLine(
        color = waistbandAccent,
        start = wbStart,
        end = wbEnd,
        strokeWidth = (unit * 0.0085f).coerceAtLeast(1.6f),
        cap = StrokeCap.Round
    )
}

/**
 * Draws an anatomically proportioned neck & sculpted head profile.
 */
private fun DrawScope.drawConnectedHeadAndNeck(
    shoulder: Offset,
    head: Offset,
    unit: Float,
    color: Color,
    highlight: Color,
    facingLeft: Boolean,
    frontThreeQuarter: Boolean
) {
    val headR = (unit * AthleteProportions.HEAD_RADIUS).coerceAtLeast(5.0f)
    val neckR = unit * 0.020f
    val dx = head.x - shoulder.x
    val dy = head.y - shoulder.y
    val dist = hypot(dx, dy).coerceAtLeast(1f)
    val neckEnd = Offset(
        head.x - (dx / dist) * headR * 0.32f,
        head.y - (dy / dist) * headR * 0.32f
    )
    drawAnatomicalLimb(shoulder, neckEnd, neckR * 1.18f, neckR * 0.88f, bulge = 0.0f, color = color)

    // Cranium
    drawCircle(color = color, radius = headR, center = head)

    // Natural jaw/chin orientation (subtle on 3/4 front view, clear profile on side view)
    val dir = if (facingLeft) -1f else 1f
    val jawScale = if (frontThreeQuarter) 0.14f else 0.34f
    val jawOffset = Offset(head.x + dir * headR * jawScale, head.y + headR * 0.24f)
    drawCircle(color = color, radius = headR * 0.60f, center = jawOffset)

    // Soft crown highlight for 3D volume
    drawCircle(
        color = highlight.copy(alpha = 0.36f),
        radius = headR * 0.32f,
        center = Offset(head.x - dir * headR * 0.14f, head.y - headR * 0.28f)
    )
}

/**
 * Draws a grounded or airborne athletic sneaker aligned cleanly with the floor or shin axis.
 */
private fun DrawScope.drawAthleticShoe(
    ankle: Offset,
    knee: Offset,
    grounded: Boolean,
    unit: Float,
    upperColor: Color,
    soleColor: Color,
    facingLeft: Boolean
) {
    val dir = if (facingLeft) -1f else 1f
    val shoeLen = unit * 0.068f
    val shoeH = unit * 0.022f

    val forward: Offset
    val down: Offset
    if (grounded) {
        forward = Offset(dir, 0f)
        down = Offset(0f, 1f)
    } else {
        val sx = ankle.x - knee.x
        val sy = ankle.y - knee.y
        val sl = hypot(sx, sy).coerceAtLeast(1f)
        val shinX = sx / sl
        val shinY = sy / sl
        val rawFwd = Offset(shinX * 0.68f + dir * 0.32f, shinY * 0.68f + 0.32f)
        val fl = hypot(rawFwd.x, rawFwd.y).coerceAtLeast(1f)
        forward = Offset(rawFwd.x / fl, rawFwd.y / fl)
        down = Offset(-forward.y * dir, forward.x * dir)
    }

    val heel = Offset(
        ankle.x - forward.x * shoeLen * 0.24f + down.x * shoeH * 0.40f,
        ankle.y - forward.y * shoeLen * 0.24f + down.y * shoeH * 0.40f
    )
    val toe = Offset(
        ankle.x + forward.x * shoeLen * 0.76f + down.x * shoeH * 0.40f,
        ankle.y + forward.y * shoeLen * 0.76f + down.y * shoeH * 0.40f
    )

    drawLine(
        color = upperColor,
        start = heel,
        end = toe,
        strokeWidth = shoeH,
        cap = StrokeCap.Round
    )
    drawLine(
        color = soleColor.copy(alpha = 0.72f),
        start = Offset(heel.x + down.x * shoeH * 0.34f, heel.y + down.y * shoeH * 0.34f),
        end = Offset(toe.x + down.x * shoeH * 0.34f, toe.y + down.y * shoeH * 0.34f),
        strokeWidth = (shoeH * 0.24f).coerceAtLeast(1.3f),
        cap = StrokeCap.Round
    )
}

private fun DrawScope.drawActiveMuscleGlow(
    frame: SolvedAthleteFrame,
    pt: (Vec2) -> Offset,
    glow: Color,
    unit: Float
) {
    val r = (unit * 0.135f).coerceAtLeast(12f)
    fun radialGlow(center: Offset, radius: Float) {
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(glow.copy(alpha = 0.32f), Color.Transparent),
                center = center,
                radius = radius
            ),
            radius = radius,
            center = center
        )
    }

    val hip = pt(frame.hip)
    val shoulder = pt(frame.shoulder)
    val knee = pt(frame.kneeFront)
    val elbow = pt(frame.elbowFront)

    when (frame.activeZone) {
        ActiveMuscleZone.POSTERIOR -> {
            radialGlow(hip, r)
            radialGlow(lerpOffset(hip, knee, 0.5f), r * 0.85f)
        }
        ActiveMuscleZone.QUADS -> {
            radialGlow(lerpOffset(hip, knee, 0.55f), r)
            radialGlow(hip, r * 0.80f)
        }
        ActiveMuscleZone.SHOULDERS -> {
            radialGlow(shoulder, r)
            radialGlow(lerpOffset(shoulder, elbow, 0.5f), r * 0.75f)
        }
        ActiveMuscleZone.BACK -> {
            radialGlow(lerpOffset(shoulder, hip, 0.38f), r)
            radialGlow(shoulder, r * 0.80f)
        }
        ActiveMuscleZone.CORE -> {
            radialGlow(lerpOffset(shoulder, hip, 0.62f), r * 1.12f)
        }
        ActiveMuscleZone.FULL -> {
            radialGlow(hip, r * 0.90f)
            radialGlow(shoulder, r * 0.90f)
            radialGlow(lerpOffset(shoulder, hip, 0.5f), r * 0.85f)
        }
    }
}

/**
 * Draws a realistic cast-iron/amber metallic kettlebell rotated cleanly to match the physical grip angle.
 */
private fun DrawScope.drawOrientedKettlebell(
    bellCenter: Offset,
    handlePivot: Offset,
    radius: Float,
    angleDeg: Float,
    bottomsUp: Boolean,
    accentColor: Color
) {
    rotate(degrees = angleDeg, pivot = bellCenter) {
        val dir = if (bottomsUp) -1f else 1f
        val handleCenter = Offset(bellCenter.x, bellCenter.y - dir * radius * 0.88f)

        // Sculpted cast-iron handle arch
        drawArc(
            color = accentColor,
            startAngle = if (bottomsUp) 0f else 180f,
            sweepAngle = 180f,
            useCenter = false,
            topLeft = Offset(handleCenter.x - radius * 0.68f, handleCenter.y - radius * 0.62f),
            size = Size(radius * 1.36f, radius * 1.24f),
            style = Stroke(width = (radius * 0.28f).coerceAtLeast(2.2f), cap = StrokeCap.Round)
        )

        // Metallic shaded bell sphere
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(
                    Color(0xFFFDE68A),
                    accentColor,
                    Color(0xFFB45309)
                ),
                center = Offset(bellCenter.x - radius * 0.28f, bellCenter.y - radius * 0.28f),
                radius = radius * 1.45f
            ),
            radius = radius,
            center = bellCenter
        )

        // Flat base signature kettlebell contour
        val baseY = bellCenter.y + dir * radius * 0.86f
        drawLine(
            color = Color(0xFF78350F),
            start = Offset(bellCenter.x - radius * 0.54f, baseY),
            end = Offset(bellCenter.x + radius * 0.54f, baseY),
            strokeWidth = (radius * 0.20f).coerceAtLeast(1.8f),
            cap = StrokeCap.Round
        )

        // Specular highlight
        drawCircle(
            color = Color.White.copy(alpha = 0.34f),
            radius = radius * 0.25f,
            center = Offset(bellCenter.x - radius * 0.28f, bellCenter.y - radius * 0.26f)
        )
    }
    // Keep handlePivot parameter referenced cleanly (hand grip sits at pivot)
    if (abs(handlePivot.x - bellCenter.x) > radius * 4f) {
        drawLine(accentColor.copy(alpha = 0.3f), handlePivot, bellCenter, strokeWidth = 1f)
    }
}
