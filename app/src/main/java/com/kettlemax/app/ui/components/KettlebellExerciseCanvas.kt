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
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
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
import kotlin.math.hypot

/**
 * Normalized 2D anatomical athlete pose in [0f..1f] coordinate space.
 * Ground plane sits at y = 0.87.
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
    val activeZone: ActiveZone = ActiveZone.POSTERIOR,
    val facingLeft: Boolean = false,
    val twoHanded: Boolean = true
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
    activeZone = a.activeZone,
    facingLeft = a.facingLeft,
    twoHanded = a.twoHanded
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
    // Smooth natural cosine easing (0 -> 1 -> 0)
    val t = ((1f - cos(phase * 2f * PI.toFloat())) * 0.5f).coerceIn(0f, 1f)

    val (startPose, peakPose) = keyframesFor(animationKind)
    val currentPose = lerpPose(startPose, peakPose, t)

    val bgColor = MaterialTheme.colorScheme.surfaceContainerHigh
    val accentColor = MaterialTheme.colorScheme.primary
    val isDarkBg = bgColor.red * 0.299f + bgColor.green * 0.587f + bgColor.blue * 0.114f < 0.5f

    // Modern athletic illustration palette (high contrast, realistic 3D depth layering)
    val skinFront = if (isDarkBg) Color(0xFFE6ECF5) else Color(0xFF334155)
    val skinHighlight = if (isDarkBg) Color(0xFFF8FAFC) else Color(0xFF475569)
    val skinBack = if (isDarkBg) Color(0xFF8C9BB0) else Color(0xFF64748B)
    val apparelTopLight = if (isDarkBg) Color(0xFF5B6E87) else Color(0xFF334155)
    val apparelTopDark = if (isDarkBg) Color(0xFF3B4B61) else Color(0xFF1E293B)
    val apparelShorts = if (isDarkBg) Color(0xFF232F42) else Color(0xFF0F172A)
    val shortsAccent = accentColor.copy(alpha = 0.72f)
    val shoeMain = if (isDarkBg) Color(0xFFCBD5E1) else Color(0xFF334155)
    val shoeBack = if (isDarkBg) Color(0xFF7B8B9E) else Color(0xFF64748B)
    val shoeSole = if (isDarkBg) Color(0xFFF8FAFC) else Color(0xFF94A3B8)
    val floorColor = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.28f)
    val glowColor = Color(0xFFF59E0B)

    Box(
        modifier = modifier
            .clip(RoundedCornerShape(18.dp))
            .background(bgColor)
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height
            // Uniform square aspect-preserving projection so bone lengths never stretch on wide cards
            val unit = minOf(w * 0.96f, h * 0.98f)
            val originX = (w - unit) * 0.5f
            val originY = (h - unit) * 0.5f
            fun pt(o: Offset) = Offset(originX + o.x * unit, originY + o.y * unit)

            // 1. Subtle studio floor & grounded athlete shadow
            val floorY = originY + 0.878f * unit
            drawLine(
                color = floorColor,
                start = Offset(w * 0.08f, floorY),
                end = Offset(w * 0.92f, floorY),
                strokeWidth = (unit * 0.006f).coerceAtLeast(1.8f),
                cap = StrokeCap.Round
            )

            val pHead = pt(currentPose.head)
            val pShoulder = pt(currentPose.shoulder)
            val pElbow = pt(currentPose.elbow)
            val pHand = pt(currentPose.hand)
            val pHip = pt(currentPose.hip)
            val pKneeF = pt(currentPose.kneeFront)
            val pFootF = pt(currentPose.footFront)
            val pKneeB = pt(currentPose.kneeBack)
            val pFootB = pt(currentPose.footBack)
            val pKb = pt(currentPose.kb)

            val shadowCenterX = (pHip.x + pFootF.x + pFootB.x) / 3f
            val shadowWidth = (absDiff(pFootF.x, pFootB.x) + unit * 0.28f).coerceIn(unit * 0.22f, w * 0.72f)
            drawOval(
                color = Color.Black.copy(alpha = if (isDarkBg) 0.36f else 0.13f),
                topLeft = Offset(shadowCenterX - shadowWidth / 2f, floorY - unit * 0.017f),
                size = Size(shadowWidth, unit * 0.034f)
            )

            // 2. Kettlebell motion trajectory path (dashed amber arc)
            if (currentPose.showKb) {
                val kbStart = pt(startPose.kb)
                val kbPeak = pt(peakPose.kb)
                drawLine(
                    color = accentColor.copy(alpha = 0.36f),
                    start = kbStart,
                    end = kbPeak,
                    strokeWidth = (unit * 0.010f).coerceAtLeast(2f),
                    pathEffect = PathEffect.dashPathEffect(floatArrayOf(unit * 0.028f, unit * 0.022f), 0f),
                    cap = StrokeCap.Round
                )
                drawCircle(accentColor.copy(alpha = 0.38f), (unit * 0.013f).coerceAtLeast(2.5f), kbStart)
                drawCircle(accentColor.copy(alpha = 0.38f), (unit * 0.013f).coerceAtLeast(2.5f), kbPeak)
            }

            // 3. Soft radial muscle activation glow (scaled proportionally to unit, no raw-px upper cap)
            drawActiveMuscleGlow(currentPose, ::pt, glowColor, unit)

            // 4. BACK LEG (anatomical thigh + shorts leg + knee + sculpted calf + sneaker)
            val thighTopR = unit * 0.044f
            val kneeR = unit * 0.027f
            val ankleR = unit * 0.017f
            val backHip = pHip + Offset(-unit * 0.012f, -unit * 0.004f)
            drawAnatomicalLimb(backHip, pKneeB, thighTopR * 0.96f, kneeR * 0.94f, bulge = 0.20f, color = skinBack)
            val backShortsEnd = lerpOffset(backHip, pKneeB, 0.44f)
            drawAnatomicalLimb(backHip, backShortsEnd, thighTopR * 1.04f, thighTopR * 0.80f, bulge = 0.06f, color = apparelShorts.copy(alpha = 0.85f))
            drawCircle(skinBack, kneeR * 0.92f, pKneeB)
            drawAnatomicalLimb(pKneeB, pFootB, kneeR * 0.90f, ankleR * 0.92f, bulge = 0.28f, color = skinBack)
            drawAthleticShoe(
                foot = pFootB,
                knee = pKneeB,
                grounded = currentPose.footBack.y > 0.79f,
                unit = unit,
                upperColor = shoeBack,
                soleColor = shoeSole.copy(alpha = 0.45f),
                facingLeft = currentPose.facingLeft
            )

            // 5. BACK ARM (2-handed depth layer, or natural counterbalance arm for 1-arm movements)
            val shoulderOffset = Offset(-unit * 0.018f, -unit * 0.010f)
            val upperArmR = unit * 0.028f
            val elbowR = unit * 0.021f
            val wristR = unit * 0.014f
            val backShoulder = pShoulder + shoulderOffset
            if (currentPose.twoHanded) {
                val backElbow = pElbow + shoulderOffset
                val backHand = pHand + Offset(-unit * 0.012f, -unit * 0.006f)
                drawAnatomicalLimb(backShoulder, backElbow, upperArmR * 0.94f, elbowR * 0.92f, 0.16f, skinBack)
                drawAnatomicalLimb(backElbow, backHand, elbowR * 0.88f, wristR * 0.88f, 0.14f, skinBack)
                drawCircle(skinBack, wristR * 1.15f, backHand)
            } else if (currentPose.shoulder.y < 0.72f) {
                // Natural athletic counterbalance back arm when upright/hinged
                val dir = if (currentPose.facingLeft) 1f else -1f
                val cbElbow = backShoulder + Offset(dir * unit * 0.065f, unit * 0.105f)
                val cbHand = cbElbow + Offset(dir * unit * 0.045f, unit * 0.095f)
                drawAnatomicalLimb(backShoulder, cbElbow, upperArmR * 0.88f, elbowR * 0.86f, 0.14f, skinBack)
                drawAnatomicalLimb(cbElbow, cbHand, elbowR * 0.82f, wristR * 0.82f, 0.12f, skinBack)
                drawCircle(skinBack, wristR * 1.1f, cbHand)
            }

            // 6. SCULPTED ANATOMICAL TORSO + CONNECTED NECK & HEAD
            drawAnatomicalTorso(
                hip = pHip,
                shoulder = pShoulder,
                unit = unit,
                topLight = apparelTopLight,
                topDark = apparelTopDark,
                shortsColor = apparelShorts,
                waistbandAccent = shortsAccent,
                facingLeft = currentPose.facingLeft
            )
            drawConnectedHeadAndNeck(
                shoulder = pShoulder,
                head = pHead,
                unit = unit,
                color = skinFront,
                highlight = skinHighlight,
                facingLeft = currentPose.facingLeft
            )

            // 7. FRONT LEG (sculpted quad/hamstring + shorts sleeve + knee + gastrocnemius calf + sneaker)
            drawAnatomicalLimb(pHip, pKneeF, thighTopR * 1.04f, kneeR, bulge = 0.24f, color = skinFront)
            val frontShortsEnd = lerpOffset(pHip, pKneeF, 0.45f)
            drawAnatomicalLimb(pHip, frontShortsEnd, thighTopR * 1.12f, thighTopR * 0.86f, bulge = 0.08f, color = apparelShorts)
            drawCircle(skinFront, kneeR * 0.96f, pKneeF)
            drawAnatomicalLimb(pKneeF, pFootF, kneeR * 0.94f, ankleR, bulge = 0.30f, color = skinFront)
            drawAthleticShoe(
                foot = pFootF,
                knee = pKneeF,
                grounded = currentPose.footFront.y > 0.79f,
                unit = unit,
                upperColor = shoeMain,
                soleColor = shoeSole,
                facingLeft = currentPose.facingLeft
            )

            // 8. REALISTIC KETTLEBELL (proportional to athlete, crisp cast-iron/amber metallic shading)
            if (currentPose.showKb) {
                drawRealisticKettlebell(
                    center = pKb,
                    radius = (unit * 0.056f).coerceAtLeast(6f),
                    accentColor = accentColor,
                    bottomsUp = currentPose.kbBottomsUp
                )
            }

            // 9. FRONT ARM (athletic shirt sleeve over deltoid + bicep/tricep + forearm + gripping fist)
            drawAnatomicalLimb(pShoulder, pElbow, upperArmR, elbowR, bulge = 0.22f, color = skinFront)
            val sleeveEnd = lerpOffset(pShoulder, pElbow, 0.36f)
            drawAnatomicalLimb(pShoulder, sleeveEnd, upperArmR * 1.16f, upperArmR * 1.02f, bulge = 0.08f, color = apparelTopLight)
            drawCircle(skinFront, elbowR * 0.94f, pElbow)
            drawAnatomicalLimb(pElbow, pHand, elbowR * 0.92f, wristR, bulge = 0.18f, color = skinFront)
            // Gripping fist
            drawCircle(skinHighlight, wristR * 1.28f, pHand)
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
                    .background(MaterialTheme.colorScheme.surface.copy(alpha = 0.80f))
                    .padding(horizontal = 8.dp, vertical = 4.dp)
            )
        }
    }
}

private fun absDiff(a: Float, b: Float): Float = kotlin.math.abs(a - b)

/**
 * Draws a realistic tapered anatomical limb with natural muscle curvature between [start] and [end].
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

    // Shift muscle belly slightly closer to proximal end (0.40) for natural thigh/calf/bicep anatomy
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
 * Draws a sculpted athletic torso with smooth pectoral/back contour, athletic shirt shading,
 * and integrated pelvis/glutes shorts with subtle amber athletic waistband.
 */
private fun DrawScope.drawAnatomicalTorso(
    hip: Offset,
    shoulder: Offset,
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
    // Axis along spine (hip -> shoulder) and perpendicular normal
    val ux = dx / len
    val uy = dy / len
    val nx = -uy
    val ny = ux

    val chestR = unit * 0.056f
    val waistR = unit * 0.041f
    val pelvisR = unit * 0.053f

    // Inset endpoints slightly so shoulder and hip caps round seamlessly with zero sharp corners
    val shTop = shoulder - Offset(ux * chestR * 0.15f, uy * chestR * 0.15f)
    val waist = lerpOffset(hip, shoulder, 0.34f)
    val hipBase = hip + Offset(ux * pelvisR * 0.10f, uy * pelvisR * 0.10f)

    // Asymmetric chest vs upper-back curve for realistic profile
    val frontSign = if (facingLeft) -1f else 1f
    val chestMid = lerpOffset(hip, shoulder, 0.72f)

    val shFront = Offset(shTop.x + nx * frontSign * chestR * 0.95f, shTop.y + ny * frontSign * chestR * 0.95f)
    val shBack = Offset(shTop.x - nx * frontSign * chestR * 0.90f, shTop.y - ny * frontSign * chestR * 0.90f)
    val chestCtrl = Offset(chestMid.x + nx * frontSign * chestR * 1.18f, chestMid.y + ny * frontSign * chestR * 1.18f)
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
    // Rounded upper-back/shoulder cap
    drawCircle(brush = torsoBrush, radius = chestR * 0.92f, center = shoulder)

    // Pelvis / glutes athletic shorts seamlessly wrapping the hip
    val shortsTop = lerpOffset(hip, shoulder, 0.27f)
    drawAnatomicalLimb(hip, shortsTop, pelvisR * 1.04f, waistR * 1.02f, bulge = 0.08f, color = shortsColor)
    drawCircle(shortsColor, pelvisR * 0.96f, hip)

    // Subtle amber waistband accent stripe for clean athletic separation
    val wbStart = Offset(shortsTop.x + nx * waistR * 0.96f, shortsTop.y + ny * waistR * 0.96f)
    val wbEnd = Offset(shortsTop.x - nx * waistR * 0.96f, shortsTop.y - ny * waistR * 0.96f)
    drawLine(
        color = waistbandAccent,
        start = wbStart,
        end = wbEnd,
        strokeWidth = (unit * 0.010f).coerceAtLeast(1.8f),
        cap = StrokeCap.Round
    )
}

/**
 * Draws an anatomically proportioned neck and sculpted head profile facing the athlete's direction.
 */
private fun DrawScope.drawConnectedHeadAndNeck(
    shoulder: Offset,
    head: Offset,
    unit: Float,
    color: Color,
    highlight: Color,
    facingLeft: Boolean
) {
    // Anatomically proportional cranium (no raw-pixel upper cap!)
    val headR = (unit * 0.052f).coerceAtLeast(5.5f)

    // Tapered muscular neck connecting trapezius/collarbone cleanly into base of skull
    val neckR = unit * 0.024f
    val dx = head.x - shoulder.x
    val dy = head.y - shoulder.y
    val dist = hypot(dx, dy).coerceAtLeast(1f)
    val neckEnd = Offset(
        head.x - (dx / dist) * headR * 0.35f,
        head.y - (dy / dist) * headR * 0.35f
    )
    drawAnatomicalLimb(shoulder, neckEnd, neckR * 1.18f, neckR * 0.88f, bulge = 0.0f, color = color)

    // Cranium
    drawCircle(color = color, radius = headR, center = head)

    // Natural jaw / chin profile oriented toward facing direction
    val dir = if (facingLeft) -1f else 1f
    val jawOffset = Offset(head.x + dir * headR * 0.36f, head.y + headR * 0.24f)
    drawCircle(color = color, radius = headR * 0.60f, center = jawOffset)

    // Subtle crown highlight for 3D volume
    drawCircle(
        color = highlight.copy(alpha = 0.38f),
        radius = headR * 0.34f,
        center = Offset(head.x - dir * headR * 0.16f, head.y - headR * 0.30f)
    )
}

/**
 * Draws an athletic sneaker at [foot]. Grounded shoes stay flat on the studio floor;
 * airborne shoes (e.g. Single-Leg RDL / Dead Bug) align naturally with the shin axis.
 */
private fun DrawScope.drawAthleticShoe(
    foot: Offset,
    knee: Offset,
    grounded: Boolean,
    unit: Float,
    upperColor: Color,
    soleColor: Color,
    facingLeft: Boolean
) {
    val dir = if (facingLeft) -1f else 1f
    val shoeLen = unit * 0.074f
    val shoeH = unit * 0.025f

    val forward: Offset
    val down: Offset
    if (grounded) {
        forward = Offset(dir, 0f)
        down = Offset(0f, 1f)
    } else {
        // Point toes naturally slightly downward along the shin extension
        val sx = foot.x - knee.x
        val sy = foot.y - knee.y
        val sl = hypot(sx, sy).coerceAtLeast(1f)
        val shinX = sx / sl
        val shinY = sy / sl
        // Perpendicular toe vector oriented toward the athlete's forward/down side
        forward = Offset(shinX * 0.72f + dir * 0.28f, shinY * 0.72f + 0.28f).let {
            val l = hypot(it.x, it.y).coerceAtLeast(1f)
            Offset(it.x / l, it.y / l)
        }
        down = Offset(-forward.y * dir, forward.x * dir)
    }

    val heel = Offset(foot.x - forward.x * shoeLen * 0.24f + down.x * shoeH * 0.20f, foot.y - forward.y * shoeLen * 0.24f + down.y * shoeH * 0.20f)
    val toe = Offset(foot.x + forward.x * shoeLen * 0.76f + down.x * shoeH * 0.20f, foot.y + forward.y * shoeLen * 0.76f + down.y * shoeH * 0.20f)

    // Sneaker upper
    drawLine(
        color = upperColor,
        start = heel,
        end = toe,
        strokeWidth = shoeH,
        cap = StrokeCap.Round
    )
    // Midsole accent strip
    drawLine(
        color = soleColor.copy(alpha = 0.70f),
        start = Offset(heel.x + down.x * shoeH * 0.34f, heel.y + down.y * shoeH * 0.34f),
        end = Offset(toe.x + down.x * shoeH * 0.34f, toe.y + down.y * shoeH * 0.34f),
        strokeWidth = (shoeH * 0.24f).coerceAtLeast(1.4f),
        cap = StrokeCap.Round
    )
}

private fun DrawScope.drawActiveMuscleGlow(
    pose: Pose,
    pt: (Offset) -> Offset,
    glow: Color,
    unit: Float
) {
    val r = (unit * 0.145f).coerceAtLeast(14f)
    fun radialGlow(center: Offset, radius: Float) {
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(glow.copy(alpha = 0.34f), Color.Transparent),
                center = center,
                radius = radius
            ),
            radius = radius,
            center = center
        )
    }

    when (pose.activeZone) {
        ActiveZone.POSTERIOR -> {
            radialGlow(pt(pose.hip), r)
            radialGlow(pt(lerpOffset(pose.hip, pose.kneeFront, 0.5f)), r * 0.85f)
        }
        ActiveZone.QUADS -> {
            radialGlow(pt(lerpOffset(pose.hip, pose.kneeFront, 0.55f)), r)
            radialGlow(pt(pose.hip), r * 0.8f)
        }
        ActiveZone.SHOULDERS -> {
            radialGlow(pt(pose.shoulder), r)
            radialGlow(pt(lerpOffset(pose.shoulder, pose.elbow, 0.5f)), r * 0.75f)
        }
        ActiveZone.BACK -> {
            radialGlow(pt(lerpOffset(pose.shoulder, pose.hip, 0.38f)), r)
            radialGlow(pt(pose.shoulder), r * 0.8f)
        }
        ActiveZone.CORE -> {
            radialGlow(pt(lerpOffset(pose.shoulder, pose.hip, 0.62f)), r * 1.15f)
        }
        ActiveZone.FULL -> {
            radialGlow(pt(pose.hip), r * 0.9f)
            radialGlow(pt(pose.shoulder), r * 0.9f)
            radialGlow(pt(lerpOffset(pose.shoulder, pose.hip, 0.5f)), r * 0.85f)
        }
    }
}

/**
 * Draws a realistic cast-iron/amber kettlebell with sculpted handle, flat base, metallic gradient & highlight.
 */
private fun DrawScope.drawRealisticKettlebell(
    center: Offset,
    radius: Float,
    accentColor: Color,
    bottomsUp: Boolean
) {
    val dir = if (bottomsUp) -1f else 1f
    val bellCenter = Offset(center.x, center.y + dir * radius * 0.42f)
    val handleCenter = Offset(center.x, bellCenter.y - dir * radius * 0.86f)

    // Cast-iron handle arch
    drawArc(
        color = accentColor,
        startAngle = if (bottomsUp) 0f else 180f,
        sweepAngle = 180f,
        useCenter = false,
        topLeft = Offset(handleCenter.x - radius * 0.68f, handleCenter.y - radius * 0.62f),
        size = Size(radius * 1.36f, radius * 1.24f),
        style = Stroke(width = (radius * 0.28f).coerceAtLeast(2.4f), cap = StrokeCap.Round)
    )

    // Main shaded bell sphere with metallic gradient
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(
                Color(0xFFFDE68A),
                accentColor,
                Color(0xFFB45309)
            ),
            center = Offset(bellCenter.x - radius * 0.30f, bellCenter.y - radius * 0.30f),
            radius = radius * 1.45f
        ),
        radius = radius,
        center = bellCenter
    )

    // Flat bottom base accent line (signature kettlebell silhouette)
    val baseY = bellCenter.y + dir * radius * 0.86f
    drawLine(
        color = Color(0xFF78350F),
        start = Offset(bellCenter.x - radius * 0.54f, baseY),
        end = Offset(bellCenter.x + radius * 0.54f, baseY),
        strokeWidth = (radius * 0.20f).coerceAtLeast(2.0f),
        cap = StrokeCap.Round
    )

    // Specular highlight
    drawCircle(
        color = Color.White.copy(alpha = 0.34f),
        radius = radius * 0.26f,
        center = Offset(bellCenter.x - radius * 0.30f, bellCenter.y - radius * 0.28f)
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
        Pose(
            head = Offset(0.65f, 0.35f),
            shoulder = Offset(0.56f, 0.43f),
            elbow = Offset(0.54f, 0.59f),
            hand = Offset(0.53f, 0.73f),
            hip = Offset(0.35f, 0.54f),
            kneeFront = Offset(0.46f, 0.70f),
            footFront = Offset(0.46f, 0.86f),
            kneeBack = Offset(0.42f, 0.70f),
            footBack = Offset(0.42f, 0.86f),
            kb = Offset(0.53f, 0.77f),
            activeZone = ActiveZone.POSTERIOR
        ),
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
            activeZone = ActiveZone.POSTERIOR,
            twoHanded = false
        ),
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
            activeZone = ActiveZone.POSTERIOR,
            twoHanded = false
        )
    )

    AnimationKind.SWING_TWO_HAND, AnimationKind.SWING_ONE_ARM -> Pair(
        Pose(
            head = Offset(0.64f, 0.35f),
            shoulder = Offset(0.55f, 0.43f),
            elbow = Offset(0.45f, 0.56f),
            hand = Offset(0.36f, 0.63f),
            hip = Offset(0.34f, 0.55f),
            kneeFront = Offset(0.47f, 0.70f),
            footFront = Offset(0.47f, 0.86f),
            kneeBack = Offset(0.43f, 0.70f),
            footBack = Offset(0.43f, 0.86f),
            kb = Offset(0.32f, 0.66f),
            activeZone = ActiveZone.POSTERIOR,
            twoHanded = kind == AnimationKind.SWING_TWO_HAND
        ),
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
            activeZone = ActiveZone.POSTERIOR,
            twoHanded = kind == AnimationKind.SWING_TWO_HAND
        )
    )

    AnimationKind.CLEAN -> Pair(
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
            activeZone = ActiveZone.FULL,
            twoHanded = false
        ),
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
            activeZone = ActiveZone.FULL,
            twoHanded = false
        )
    )

    AnimationKind.SNATCH -> Pair(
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
            activeZone = ActiveZone.FULL,
            twoHanded = false
        ),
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
            activeZone = ActiveZone.FULL,
            twoHanded = false
        )
    )

    AnimationKind.GOBLET_SQUAT, AnimationKind.RACK_SQUAT -> Pair(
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
            activeZone = ActiveZone.QUADS,
            twoHanded = kind == AnimationKind.GOBLET_SQUAT
        ),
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
            activeZone = ActiveZone.QUADS,
            twoHanded = kind == AnimationKind.GOBLET_SQUAT
        )
    )

    AnimationKind.SUMO_SQUAT -> Pair(
        Pose(
            head = Offset(0.50f, 0.17f),
            shoulder = Offset(0.50f, 0.28f),
            elbow = Offset(0.50f, 0.43f),
            hand = Offset(0.50f, 0.56f),
            hip = Offset(0.50f, 0.52f),
            kneeFront = Offset(0.60f, 0.69f),
            footFront = Offset(0.66f, 0.86f),
            kneeBack = Offset(0.40f, 0.69f),
            footBack = Offset(0.34f, 0.86f),
            kb = Offset(0.50f, 0.60f),
            activeZone = ActiveZone.QUADS
        ),
        Pose(
            head = Offset(0.50f, 0.35f),
            shoulder = Offset(0.50f, 0.46f),
            elbow = Offset(0.50f, 0.61f),
            hand = Offset(0.50f, 0.74f),
            hip = Offset(0.50f, 0.68f),
            kneeFront = Offset(0.68f, 0.68f),
            footFront = Offset(0.66f, 0.86f),
            kneeBack = Offset(0.32f, 0.68f),
            footBack = Offset(0.34f, 0.86f),
            kb = Offset(0.50f, 0.78f),
            activeZone = ActiveZone.QUADS
        )
    )

    AnimationKind.REVERSE_LUNGE, AnimationKind.BULGARIAN_SPLIT_SQUAT -> Pair(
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
            activeZone = ActiveZone.SHOULDERS,
            twoHanded = false
        ),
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
            activeZone = ActiveZone.SHOULDERS,
            twoHanded = false
        )
    )

    AnimationKind.HALF_KNEELING_PRESS -> Pair(
        Pose(
            head = Offset(0.48f, 0.36f),
            shoulder = Offset(0.48f, 0.47f),
            elbow = Offset(0.54f, 0.59f),
            hand = Offset(0.57f, 0.48f),
            hip = Offset(0.48f, 0.67f),
            kneeFront = Offset(0.64f, 0.67f),
            footFront = Offset(0.64f, 0.86f),
            kneeBack = Offset(0.46f, 0.84f),
            footBack = Offset(0.30f, 0.85f),
            kb = Offset(0.58f, 0.48f),
            activeZone = ActiveZone.SHOULDERS,
            twoHanded = false
        ),
        Pose(
            head = Offset(0.48f, 0.36f),
            shoulder = Offset(0.48f, 0.47f),
            elbow = Offset(0.50f, 0.32f),
            hand = Offset(0.50f, 0.18f),
            hip = Offset(0.48f, 0.67f),
            kneeFront = Offset(0.64f, 0.67f),
            footFront = Offset(0.64f, 0.86f),
            kneeBack = Offset(0.46f, 0.84f),
            footBack = Offset(0.30f, 0.85f),
            kb = Offset(0.50f, 0.14f),
            activeZone = ActiveZone.SHOULDERS,
            twoHanded = false
        )
    )

    AnimationKind.FLOOR_PRESS -> Pair(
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
            activeZone = ActiveZone.SHOULDERS,
            twoHanded = false
        ),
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
            activeZone = ActiveZone.SHOULDERS,
            twoHanded = false
        )
    )

    AnimationKind.GLUTE_BRIDGE -> Pair(
        // Lying flat with KB resting on hips
        Pose(
            head = Offset(0.20f, 0.77f),
            shoulder = Offset(0.32f, 0.81f),
            elbow = Offset(0.44f, 0.81f),
            hand = Offset(0.56f, 0.78f),
            hip = Offset(0.57f, 0.82f),
            kneeFront = Offset(0.72f, 0.64f),
            footFront = Offset(0.80f, 0.85f),
            kneeBack = Offset(0.69f, 0.65f),
            footBack = Offset(0.77f, 0.85f),
            kb = Offset(0.56f, 0.74f),
            activeZone = ActiveZone.POSTERIOR
        ),
        // High Hip Bridge Lockout
        Pose(
            head = Offset(0.20f, 0.78f),
            shoulder = Offset(0.32f, 0.80f),
            elbow = Offset(0.45f, 0.74f),
            hand = Offset(0.55f, 0.62f),
            hip = Offset(0.57f, 0.66f),
            kneeFront = Offset(0.74f, 0.62f),
            footFront = Offset(0.80f, 0.85f),
            kneeBack = Offset(0.71f, 0.63f),
            footBack = Offset(0.77f, 0.85f),
            kb = Offset(0.55f, 0.58f),
            activeZone = ActiveZone.POSTERIOR
        )
    )

    AnimationKind.PULLOVER -> Pair(
        // Lying on mat, KB vertical above chest
        Pose(
            head = Offset(0.26f, 0.77f),
            shoulder = Offset(0.37f, 0.81f),
            elbow = Offset(0.39f, 0.64f),
            hand = Offset(0.40f, 0.48f),
            hip = Offset(0.62f, 0.82f),
            kneeFront = Offset(0.74f, 0.65f),
            footFront = Offset(0.83f, 0.85f),
            kneeBack = Offset(0.71f, 0.66f),
            footBack = Offset(0.80f, 0.85f),
            kb = Offset(0.40f, 0.44f),
            activeZone = ActiveZone.BACK
        ),
        // KB lowered behind head with flat lower back
        Pose(
            head = Offset(0.26f, 0.77f),
            shoulder = Offset(0.37f, 0.81f),
            elbow = Offset(0.24f, 0.73f),
            hand = Offset(0.14f, 0.72f),
            hip = Offset(0.62f, 0.82f),
            kneeFront = Offset(0.74f, 0.65f),
            footFront = Offset(0.83f, 0.85f),
            kneeBack = Offset(0.71f, 0.66f),
            footBack = Offset(0.80f, 0.85f),
            kb = Offset(0.11f, 0.75f),
            activeZone = ActiveZone.BACK
        )
    )

    AnimationKind.HALO -> Pair(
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
            activeZone = ActiveZone.BACK,
            twoHanded = false
        ),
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
            activeZone = ActiveZone.BACK,
            twoHanded = false
        )
    )

    AnimationKind.HIGH_PULL -> Pair(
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
            activeZone = ActiveZone.BACK,
            twoHanded = false
        ),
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
            activeZone = ActiveZone.BACK,
            twoHanded = false
        )
    )

    AnimationKind.HALF_TGU -> Pair(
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
            activeZone = ActiveZone.FULL,
            twoHanded = false
        ),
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
            activeZone = ActiveZone.FULL,
            twoHanded = false
        )
    )

    AnimationKind.TURKISH_GET_UP -> Pair(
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
            activeZone = ActiveZone.FULL,
            twoHanded = false
        ),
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
            activeZone = ActiveZone.FULL,
            twoHanded = false
        )
    )

    AnimationKind.SUITCASE_CARRY -> Pair(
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
            activeZone = ActiveZone.CORE,
            twoHanded = false
        ),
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
            activeZone = ActiveZone.CORE,
            twoHanded = false
        )
    )

    AnimationKind.RACK_CARRY -> Pair(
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
            activeZone = ActiveZone.CORE,
            twoHanded = false
        ),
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
            activeZone = ActiveZone.CORE,
            twoHanded = false
        )
    )

    AnimationKind.PLANK_PULL_THROUGH -> Pair(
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
            activeZone = ActiveZone.CORE,
            facingLeft = true
        ),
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
            activeZone = ActiveZone.CORE,
            facingLeft = true
        )
    )

    AnimationKind.DEAD_BUG -> Pair(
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
            activeZone = ActiveZone.BACK,
            facingLeft = true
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
            activeZone = ActiveZone.BACK,
            facingLeft = true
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
            activeZone = ActiveZone.FULL,
            facingLeft = true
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
            activeZone = ActiveZone.FULL,
            facingLeft = true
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
            activeZone = ActiveZone.BACK,
            facingLeft = true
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
            activeZone = ActiveZone.BACK,
            facingLeft = true
        )
    )
}
