package com.example.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.game.SpellSchool
import com.example.ui.theme.BurnishedGold
import com.example.ui.theme.ObsidianNight
import com.example.ui.theme.StarlightWhite
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.min
import kotlin.math.sin
import kotlin.random.Random

/**
 * Trigger payload for high-impact elemental cast burst animations inside the duel arena.
 * [tier] 1 = subtle low-pip cast, 2 = high-tier / 3+ pip / AOE / crit / reaction burst.
 */
data class SpellCastBurst(
    val id: Long,
    val school: SpellSchool,
    val spellName: String,
    val tier: Int = 2,
    val reactionName: String? = null,
    val isAoe: Boolean = false,
)

private data class BurstParticle(
    val angleRad: Float,
    val speedFactor: Float,
    val sizeDp: Float,
    val spinFactor: Float,
    val delay: Float,
    val accentMix: Float,
)

@Composable
fun SpellBurstOverlay(
    burst: SpellCastBurst?,
    onFinished: (Long) -> Unit,
    modifier: Modifier = Modifier,
) {
    if (burst == null) return

    val progress = remember(burst.id) { Animatable(0f) }
    val isHighTier = burst.tier >= 2
    val particleCount = if (isHighTier) 46 else 18

    val particles = remember(burst.id) {
        val rng = Random(burst.id * 31L + burst.school.ordinal * 997L)
        List(particleCount) { idx ->
            val baseAngle = (2f * PI.toFloat() * idx) / particleCount
            BurstParticle(
                angleRad = baseAngle + (rng.nextFloat() - 0.5f) * 0.45f,
                speedFactor = 0.55f + rng.nextFloat() * 0.85f,
                sizeDp = if (isHighTier) 4f + rng.nextFloat() * 8f else 3f + rng.nextFloat() * 4f,
                spinFactor = (rng.nextFloat() - 0.5f) * 320f,
                delay = rng.nextFloat() * 0.14f,
                accentMix = rng.nextFloat(),
            )
        }
    }

    val boltSeeds = remember(burst.id) {
        val rng = Random(burst.id + 77L)
        List(if (isHighTier) 7 else 3) {
            (rng.nextFloat() * 2f * PI.toFloat()) to rng.nextInt()
        }
    }

    LaunchedEffect(burst.id) {
        progress.snapTo(0f)
        progress.animateTo(
            targetValue = 1f,
            animationSpec = tween(
                durationMillis = if (isHighTier) 1050 else 580,
                easing = FastOutSlowInEasing,
            ),
        )
        onFinished(burst.id)
    }

    val p = progress.value
    val fadeOut = (1f - ((p - 0.55f) / 0.45f).coerceIn(0f, 1f))
    val flashAlpha = (1f - (p / 0.28f).coerceIn(0f, 1f)) * if (isHighTier) 0.24f else 0.08f

    Box(modifier = modifier.fillMaxSize()) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val center = Offset(size.width * 0.5f, if (burst.isAoe) size.height * 0.34f else size.height * 0.38f)
            val maxRadius = min(size.width, size.height) * if (burst.isAoe) 0.58f else 0.46f

            // Ambient radial energy flash
            if (flashAlpha > 0.01f) {
                drawRect(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            burst.school.glowColor.copy(alpha = flashAlpha * 1.4f),
                            burst.school.primaryColor.copy(alpha = flashAlpha * 0.6f),
                            Color.Transparent,
                        ),
                        center = center,
                        radius = maxRadius * 1.45f,
                    )
                )
            }

            when (burst.school) {
                SpellSchool.PYROMANCY -> drawPyromancyBurst(center, maxRadius, p, fadeOut, isHighTier, particles)
                SpellSchool.CRYOMANCY -> drawCryomancyBurst(center, maxRadius, p, fadeOut, isHighTier, particles)
                SpellSchool.ELECTROMANCY -> drawElectromancyBurst(center, maxRadius, p, fadeOut, isHighTier, particles, boltSeeds)
                SpellSchool.CHRONOMANCY -> drawChronomancyBurst(center, maxRadius, p, fadeOut, isHighTier, particles)
                SpellSchool.MYTHOMANCY -> drawMythomancyBurst(center, maxRadius, p, fadeOut, isHighTier, particles)
                SpellSchool.NECROMANCY -> drawNecromancyBurst(center, maxRadius, p, fadeOut, isHighTier, particles)
                SpellSchool.ARCANE -> drawArcaneBalanceBurst(center, maxRadius, p, fadeOut, isHighTier, particles)
            }
        }

        if (isHighTier) {
            val badgeAlpha = when {
                p < 0.14f -> p / 0.14f
                p > 0.68f -> (1f - (p - 0.68f) / 0.32f).coerceIn(0f, 1f)
                else -> 1f
            }
            val badgeScale = 0.8f + 0.25f * (1f - (1f - (p / 0.22f).coerceIn(0f, 1f)).let { it * it })
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .padding(top = 148.dp)
                    .graphicsLayer {
                        alpha = badgeAlpha
                        scaleX = badgeScale
                        scaleY = badgeScale
                        translationY = -p * 28f
                    },
            ) {
                Surface(
                    shape = RoundedCornerShape(50),
                    color = ObsidianNight.copy(alpha = 0.78f),
                ) {
                    Text(
                        text = (burst.reactionName ?: burst.spellName).uppercase(),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.ExtraBold,
                        color = if (burst.reactionName != null) BurnishedGold else burst.school.glowColor,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp),
                    )
                }
            }
        }
    }
}

private fun DrawScope.drawPyromancyBurst(
    center: Offset,
    maxRadius: Float,
    progress: Float,
    fade: Float,
    isHighTier: Boolean,
    particles: List<BurstParticle>,
) {
    val emberGold = Color(0xFFFFE57F)
    val flameOrange = Color(0xFFFF6B35)
    val deepCrimson = Color(0xFFD62828)

    // Molten shockwave rings
    val r1 = maxRadius * progress * 1.15f
    drawCircle(
        color = flameOrange.copy(alpha = fade * 0.85f),
        radius = r1,
        center = center,
        style = Stroke(width = (14f * (1f - progress) + 2f).dp.toPx()),
    )
    if (isHighTier) {
        val r2 = maxRadius * ((progress - 0.12f).coerceAtLeast(0f)) * 1.05f
        if (r2 > 2f) {
            drawCircle(
                color = emberGold.copy(alpha = fade * 0.65f),
                radius = r2,
                center = center,
                style = Stroke(width = 3.dp.toPx()),
            )
        }
    }

    // Core solar flare
    val coreR = maxRadius * 0.34f * (1f - progress * 0.45f)
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(emberGold.copy(alpha = fade), flameOrange.copy(alpha = fade * 0.7f), Color.Transparent),
            center = center,
            radius = coreR.coerceAtLeast(4f),
        ),
        radius = coreR.coerceAtLeast(4f),
        center = center,
    )

    // Rising embers & flame petals
    for (pt in particles) {
        val localP = ((progress - pt.delay) / (1f - pt.delay)).coerceIn(0f, 1f)
        if (localP <= 0f) continue
        val dist = maxRadius * pt.speedFactor * localP
        val lift = -maxRadius * 0.32f * localP * localP // embers rise upward!
        val pos = Offset(
            x = center.x + cos(pt.angleRad) * dist,
            y = center.y + sin(pt.angleRad) * dist + lift,
        )
        val col = when {
            pt.accentMix < 0.35f -> emberGold
            pt.accentMix < 0.75f -> flameOrange
            else -> deepCrimson
        }
        val sz = (pt.sizeDp * (1f - localP * 0.55f)).dp.toPx()
        drawCircle(
            color = col.copy(alpha = fade * (1f - localP * 0.35f)),
            radius = sz,
            center = pos,
        )
    }
}

private fun DrawScope.drawCryomancyBurst(
    center: Offset,
    maxRadius: Float,
    progress: Float,
    fade: Float,
    isHighTier: Boolean,
    particles: List<BurstParticle>,
) {
    val iceWhite = StarlightWhite
    val frostLight = Color(0xFFBAE6FD)
    val cryoBlue = Color(0xFF38BDF8)

    // Expanding frost ring + crisp hexagonal crystal ring
    val r = maxRadius * progress * 1.1f
    drawCircle(
        color = cryoBlue.copy(alpha = fade * 0.75f),
        radius = r,
        center = center,
        style = Stroke(width = (8f * (1f - progress) + 1.5f).dp.toPx()),
    )

    val hexPath = Path()
    val hexR = r * 0.82f
    rotate(degrees = progress * 55f, pivot = center) {
        for (i in 0..5) {
            val a = (i * 60f) * (PI / 180.0).toFloat()
            val px = center.x + cos(a) * hexR
            val py = center.y + sin(a) * hexR
            if (i == 0) hexPath.moveTo(px, py) else hexPath.lineTo(px, py)
        }
        hexPath.close()
        drawPath(
            path = hexPath,
            color = frostLight.copy(alpha = fade * if (isHighTier) 0.85f else 0.55f),
            style = Stroke(width = 2.5.dp.toPx()),
        )
    }

    // Ice diamond shards radiating outward
    for (pt in particles) {
        val localP = ((progress - pt.delay) / (1f - pt.delay)).coerceIn(0f, 1f)
        if (localP <= 0f) continue
        val dist = maxRadius * pt.speedFactor * localP
        val pos = Offset(
            x = center.x + cos(pt.angleRad) * dist,
            y = center.y + sin(pt.angleRad) * dist,
        )
        val shardLen = (pt.sizeDp * 1.65f * (1f - localP * 0.35f)).dp.toPx()
        val shardW = (pt.sizeDp * 0.55f * (1f - localP * 0.35f)).dp.toPx()
        val col = if (pt.accentMix < 0.4f) iceWhite else if (pt.accentMix < 0.8f) frostLight else cryoBlue

        rotate(degrees = Math.toDegrees(pt.angleRad.toDouble()).toFloat() + 90f, pivot = pos) {
            val diamond = Path().apply {
                moveTo(pos.x, pos.y - shardLen)
                lineTo(pos.x + shardW, pos.y)
                lineTo(pos.x, pos.y + shardLen * 0.7f)
                lineTo(pos.x - shardW, pos.y)
                close()
            }
            drawPath(diamond, color = col.copy(alpha = fade * 0.92f))
        }
    }
}

private fun DrawScope.drawElectromancyBurst(
    center: Offset,
    maxRadius: Float,
    progress: Float,
    fade: Float,
    isHighTier: Boolean,
    particles: List<BurstParticle>,
    boltSeeds: List<Pair<Float, Int>>,
) {
    val arcCyan = Color(0xFF67E8F9)
    val voltViolet = Color(0xFFB366FF)

    // Quick strobing shock ring
    val strobe = if ((progress * 18f).toInt() % 2 == 0) 1f else 0.45f
    drawCircle(
        color = arcCyan.copy(alpha = fade * strobe * 0.8f),
        radius = maxRadius * progress * 1.08f,
        center = center,
        style = Stroke(width = (6f * (1f - progress) + 1.5f).dp.toPx()),
    )

    // Jagged branching lightning bolts radiating from center
    val boltAlpha = (1f - (progress / 0.85f).coerceIn(0f, 1f)) * strobe
    if (boltAlpha > 0.05f) {
        val segments = if (isHighTier) 6 else 4
        for ((angle, seed) in boltSeeds) {
            val rng = Random(seed + (progress * 8f).toInt())
            val boltPath = Path()
            boltPath.moveTo(center.x, center.y)
            val reach = maxRadius * (0.65f + progress * 0.5f)
            for (s in 1..segments) {
                val frac = s.toFloat() / segments
                val perp = angle + (PI / 2f).toFloat()
                val jitter = (rng.nextFloat() - 0.5f) * 38.dp.toPx() * (if (s == segments) 0.4f else 1f)
                val bx = center.x + cos(angle) * reach * frac + cos(perp) * jitter
                val by = center.y + sin(angle) * reach * frac + sin(perp) * jitter
                boltPath.lineTo(bx, by)
            }
            drawPath(
                path = boltPath,
                color = voltViolet.copy(alpha = boltAlpha * 0.85f),
                style = Stroke(width = (if (isHighTier) 6f else 3.5f).dp.toPx(), cap = StrokeCap.Round),
            )
            drawPath(
                path = boltPath,
                color = StarlightWhite.copy(alpha = boltAlpha * 0.95f),
                style = Stroke(width = (if (isHighTier) 2.2f else 1.4f).dp.toPx(), cap = StrokeCap.Round),
            )
        }
    }

    // Crackling plasma sparks
    for (pt in particles) {
        val localP = ((progress - pt.delay) / (1f - pt.delay)).coerceIn(0f, 1f)
        if (localP <= 0f) continue
        val dist = maxRadius * pt.speedFactor * localP * 1.12f
        val start = Offset(
            x = center.x + cos(pt.angleRad) * (dist * 0.82f),
            y = center.y + sin(pt.angleRad) * (dist * 0.82f),
        )
        val end = Offset(
            x = center.x + cos(pt.angleRad) * dist,
            y = center.y + sin(pt.angleRad) * dist,
        )
        drawLine(
            color = (if (pt.accentMix < 0.5f) arcCyan else voltViolet).copy(alpha = fade),
            start = start,
            end = end,
            strokeWidth = (pt.sizeDp * 0.45f).dp.toPx(),
            cap = StrokeCap.Round,
        )
    }
}

private fun DrawScope.drawChronomancyBurst(
    center: Offset,
    maxRadius: Float,
    progress: Float,
    fade: Float,
    isHighTier: Boolean,
    particles: List<BurstParticle>,
) {
    val chronoEmerald = Color(0xFF34D399)
    val chronoMint = Color(0xFFA7F3D0)

    // Concentric arcane clockwork dial
    val outerR = maxRadius * (0.45f + progress * 0.55f)
    val innerR = outerR * 0.68f
    drawCircle(
        color = BurnishedGold.copy(alpha = fade * 0.85f),
        radius = outerR,
        center = center,
        style = Stroke(width = 3.dp.toPx()),
    )
    drawCircle(
        color = chronoEmerald.copy(alpha = fade * 0.78f),
        radius = innerR,
        center = center,
        style = Stroke(width = 2.dp.toPx()),
    )

    // 12 clock tick marks
    for (t in 0 until 12) {
        val a = ((t * 30f) + progress * 90f) * (PI / 180.0).toFloat()
        val p1 = Offset(center.x + cos(a) * (outerR * 0.88f), center.y + sin(a) * (outerR * 0.88f))
        val p2 = Offset(center.x + cos(a) * outerR, center.y + sin(a) * outerR)
        drawLine(
            color = BurnishedGold.copy(alpha = fade * 0.9f),
            start = p1,
            end = p2,
            strokeWidth = (if (t % 3 == 0) 3.5f else 1.8f).dp.toPx(),
            cap = StrokeCap.Round,
        )
    }

    // Sweeping clock hands (fast forward, then echo rewind)
    val sweepDeg = if (progress < 0.6f) progress * 720f else 432f - (progress - 0.6f) * 320f
    val handRad = sweepDeg * (PI / 180.0).toFloat()
    drawLine(
        color = StarlightWhite.copy(alpha = fade),
        start = center,
        end = Offset(center.x + cos(handRad) * outerR * 0.82f, center.y + sin(handRad) * outerR * 0.82f),
        strokeWidth = 3.dp.toPx(),
        cap = StrokeCap.Round,
    )
    if (isHighTier) {
        val slowRad = (-sweepDeg * 0.4f) * (PI / 180.0).toFloat()
        drawLine(
            color = chronoMint.copy(alpha = fade),
            start = center,
            end = Offset(center.x + cos(slowRad) * innerR * 0.9f, center.y + sin(slowRad) * innerR * 0.9f),
            strokeWidth = 2.dp.toPx(),
            cap = StrokeCap.Round,
        )
    }

    // Spiraling temporal motes
    for (pt in particles) {
        val localP = ((progress - pt.delay) / (1f - pt.delay)).coerceIn(0f, 1f)
        if (localP <= 0f) continue
        val swirlAngle = pt.angleRad + localP * 2.1f
        val dist = maxRadius * pt.speedFactor * localP * 0.95f
        val pos = Offset(
            x = center.x + cos(swirlAngle) * dist,
            y = center.y + sin(swirlAngle) * dist,
        )
        val col = if (pt.accentMix < 0.45f) BurnishedGold else if (pt.accentMix < 0.8f) chronoEmerald else chronoMint
        drawCircle(
            color = col.copy(alpha = fade * 0.92f),
            radius = (pt.sizeDp * 0.7f * (1f - localP * 0.3f)).dp.toPx(),
            center = pos,
        )
    }
}

private fun DrawScope.drawMythomancyBurst(
    center: Offset,
    maxRadius: Float,
    progress: Float,
    fade: Float,
    isHighTier: Boolean,
    particles: List<BurstParticle>,
) {
    val mythAmber = Color(0xFFF59E0B)
    val mythGold = Color(0xFFFDE68A)

    // Seismic twin shockwave rings
    drawCircle(
        color = mythAmber.copy(alpha = fade * 0.85f),
        radius = maxRadius * progress * 1.12f,
        center = center,
        style = Stroke(width = (10f * (1f - progress) + 2f).dp.toPx()),
    )
    // Rotating 6-point mythic rune star
    val starR = maxRadius * (0.28f + progress * 0.65f)
    rotate(degrees = progress * 75f, pivot = center) {
        val tri1 = Path().apply {
            for (i in 0..2) {
                val a = (i * 120f - 90f) * (PI / 180.0).toFloat()
                val px = center.x + cos(a) * starR
                val py = center.y + sin(a) * starR
                if (i == 0) moveTo(px, py) else lineTo(px, py)
            }
            close()
        }
        val tri2 = Path().apply {
            for (i in 0..2) {
                val a = (i * 120f + 90f) * (PI / 180.0).toFloat()
                val px = center.x + cos(a) * starR
                val py = center.y + sin(a) * starR
                if (i == 0) moveTo(px, py) else lineTo(px, py)
            }
            close()
        }
        drawPath(tri1, color = mythGold.copy(alpha = fade * 0.85f), style = Stroke(width = 2.5.dp.toPx()))
        drawPath(tri2, color = mythAmber.copy(alpha = fade * 0.85f), style = Stroke(width = 2.5.dp.toPx()))
    }
    // Flying monolith fragments
    for (pt in particles) {
        val localP = ((progress - pt.delay) / (1f - pt.delay)).coerceIn(0f, 1f)
        if (localP <= 0f) continue
        val dist = maxRadius * pt.speedFactor * localP
        val pos = Offset(center.x + cos(pt.angleRad) * dist, center.y + sin(pt.angleRad) * dist)
        val sz = (pt.sizeDp * 0.9f * (1f - localP * 0.35f)).dp.toPx()
        val col = if (pt.accentMix < 0.5f) mythGold else mythAmber
        rotate(degrees = pt.spinFactor * localP, pivot = pos) {
            drawRect(
                color = col.copy(alpha = fade * 0.9f),
                topLeft = Offset(pos.x - sz * 0.6f, pos.y - sz * 0.6f),
                size = androidx.compose.ui.geometry.Size(sz * 1.2f, sz * 1.2f),
            )
        }
    }
}

private fun DrawScope.drawNecromancyBurst(
    center: Offset,
    maxRadius: Float,
    progress: Float,
    fade: Float,
    isHighTier: Boolean,
    particles: List<BurstParticle>,
) {
    val soulViolet = Color(0xFFC084FC)
    val spectralMist = Color(0xFFE9D5FF)
    val graveSlate = Color(0xFF52525B)

    // Inward-then-outward spectral void pulse
    val coreR = maxRadius * 0.42f * (0.4f + progress * 0.7f)
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(Color(0xFF090512).copy(alpha = fade * 0.8f), soulViolet.copy(alpha = fade * 0.45f), Color.Transparent),
            center = center,
            radius = coreR.coerceAtLeast(8f),
        ),
        radius = coreR.coerceAtLeast(8f),
        center = center,
    )
    drawCircle(
        color = spectralMist.copy(alpha = fade * 0.7f),
        radius = maxRadius * progress * 1.04f,
        center = center,
        style = Stroke(width = (if (isHighTier) 6f else 3f * (1f - progress) + 1f).dp.toPx()),
    )
    // Spiraling soul wisps drawn with trailing glow
    for (pt in particles) {
        val localP = ((progress - pt.delay) / (1f - pt.delay)).coerceIn(0f, 1f)
        if (localP <= 0f) continue
        val spiral = pt.angleRad - localP * 2.4f
        val dist = maxRadius * pt.speedFactor * (0.18f + localP * 0.88f)
        val lift = -maxRadius * 0.2f * localP
        val pos = Offset(center.x + cos(spiral) * dist, center.y + sin(spiral) * dist + lift)
        val col = when {
            pt.accentMix < 0.35f -> spectralMist
            pt.accentMix < 0.75f -> soulViolet
            else -> graveSlate
        }
        drawCircle(
            color = col.copy(alpha = fade * 0.9f),
            radius = (pt.sizeDp * 0.72f * (1f - localP * 0.3f)).dp.toPx(),
            center = pos,
        )
    }
}

private fun DrawScope.drawArcaneBalanceBurst(
    center: Offset,
    maxRadius: Float,
    progress: Float,
    fade: Float,
    isHighTier: Boolean,
    particles: List<BurstParticle>,
) {
    val sandGold = Color(0xFFD4A373)
    val warmIvory = Color(0xFFFAEDCD)

    // Balanced dual concentric mandala rings
    val rOuter = maxRadius * progress * 1.06f
    val rInner = rOuter * 0.62f
    drawCircle(
        color = sandGold.copy(alpha = fade * 0.9f),
        radius = rOuter,
        center = center,
        style = Stroke(width = (8f * (1f - progress) + 2f).dp.toPx()),
    )
    drawCircle(
        color = warmIvory.copy(alpha = fade * 0.75f),
        radius = rInner,
        center = center,
        style = Stroke(width = 2.dp.toPx()),
    )
    // Symmetrical 8-ray compass burst
    val rayCount = if (isHighTier) 8 else 4
    rotate(degrees = progress * 30f, pivot = center) {
        for (i in 0 until rayCount) {
            val a = (i * (360f / rayCount)) * (PI / 180.0).toFloat()
            drawLine(
                color = warmIvory.copy(alpha = fade * 0.7f),
                start = Offset(center.x + cos(a) * rInner * 0.55f, center.y + sin(a) * rInner * 0.55f),
                end = Offset(center.x + cos(a) * rOuter * 0.98f, center.y + sin(a) * rOuter * 0.98f),
                strokeWidth = 2.dp.toPx(),
                cap = StrokeCap.Round,
            )
        }
    }
    for (pt in particles) {
        val localP = ((progress - pt.delay) / (1f - pt.delay)).coerceIn(0f, 1f)
        if (localP <= 0f) continue
        val dist = maxRadius * pt.speedFactor * localP
        val pos = Offset(center.x + cos(pt.angleRad) * dist, center.y + sin(pt.angleRad) * dist)
        drawCircle(
            color = (if (pt.accentMix < 0.5f) warmIvory else sandGold).copy(alpha = fade * 0.92f),
            radius = (pt.sizeDp * 0.72f * (1f - localP * 0.35f)).dp.toPx(),
            center = pos,
        )
    }
}
