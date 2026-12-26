package com.example.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.dp
import com.example.game.SpellCard
import com.example.game.SpellCategory
import com.example.game.SpellSchool
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

@Composable
internal fun SpellCardArtwork(
    spell: SpellCard,
    modifier: Modifier = Modifier,
    artSize: Dp = 58.dp,
) {
    Canvas(modifier = modifier.size(artSize)) {
        drawSpellGlyph(
            school = spell.school,
            category = spell.category,
            center = Offset(size.width / 2f, size.height / 2f),
            radius = size.minDimension * 0.39f,
            alpha = 1f,
        )
    }
}

@Composable
internal fun SpellCastEffect(
    spell: SpellCard?,
    actionType: String,
    animationKey: String,
    isPlayerCaster: Boolean,
) {
    if (spell == null || actionType !in setOf("DAMAGE", "HEAL", "BUFF", "FIZZLE")) return

    val progress = remember { Animatable(1f) }
    LaunchedEffect(animationKey) {
        progress.snapTo(0f)
        progress.animateTo(
            targetValue = 1f,
            animationSpec = tween(
                durationMillis = if (actionType == "FIZZLE") 720 else 1050,
                easing = FastOutSlowInEasing,
            ),
        )
    }

    Canvas(modifier = Modifier.fillMaxSize()) {
        val t = progress.value
        val sourceY = size.height * if (isPlayerCaster) 0.73f else 0.27f
        val targetY = size.height * if (isPlayerCaster) 0.27f else 0.73f
        val centerX = size.width / 2f
        val source = Offset(centerX, sourceY)
        val target = Offset(centerX, targetY)
        val isAttack = spell.category == SpellCategory.ATTACK ||
            spell.category == SpellCategory.ATTACK_DOT

        if (isAttack) {
            val fadePoint = if (actionType == "FIZZLE") 0.5f else 0.7f
            val travel = (t / fadePoint).coerceIn(0f, 1f)
            val flightEnd = if (actionType == "FIZZLE") {
                Offset((source.x + target.x) / 2f, (source.y + target.y) / 2f)
            } else {
                target
            }
            val projectile = Offset(
                x = source.x + (flightEnd.x - source.x) * travel,
                y = source.y + (flightEnd.y - source.y) * travel,
            )
            val projectileAlpha = if (travel < 1f) 1f else (1f - (t - fadePoint) / (1f - fadePoint)).coerceIn(0f, 1f)
            val trailColor = spell.school.glowColor
            repeat(5) { index ->
                val trailT = (travel - index * 0.055f).coerceAtLeast(0f)
                val trailPoint = Offset(
                    x = source.x + (flightEnd.x - source.x) * trailT,
                    y = source.y + (flightEnd.y - source.y) * trailT,
                )
                drawLine(
                    color = trailColor.copy(alpha = (0.42f - index * 0.07f) * projectileAlpha),
                    start = trailPoint,
                    end = Offset(trailPoint.x, trailPoint.y + if (isPlayerCaster) 14.dp.toPx() else -14.dp.toPx()),
                    strokeWidth = (8f - index).dp.toPx(),
                )
            }
            drawSpellGlyph(
                school = spell.school,
                category = spell.category,
                center = projectile,
                radius = 19.dp.toPx() * projectileAlpha.coerceAtLeast(0.15f),
                alpha = projectileAlpha,
            )

            if (travel >= 1f && actionType != "FIZZLE") {
                val impact = ((t - fadePoint) / (1f - fadePoint)).coerceIn(0f, 1f)
                val impactColor = spell.school.glowColor
                repeat(2) { ring ->
                    val ringProgress = (impact + ring * 0.16f).coerceIn(0f, 1f)
                    drawCircle(
                        color = impactColor.copy(alpha = (1f - ringProgress) * 0.75f),
                        radius = (12.dp.toPx() + ringProgress * 52.dp.toPx()),
                        center = target,
                        style = Stroke(width = 3.dp.toPx() * (1f - ringProgress).coerceAtLeast(0.12f)),
                    )
                }
                repeat(12) { index ->
                    val angle = index * (PI / 6.0)
                    val distance = impact * 52.dp.toPx()
                    val particle = Offset(
                        target.x + cos(angle).toFloat() * distance,
                        target.y + sin(angle).toFloat() * distance,
                    )
                    drawCircle(
                        color = impactColor.copy(alpha = (1f - impact) * 0.9f),
                        radius = 3.dp.toPx() * (1f - impact).coerceAtLeast(0.1f),
                        center = particle,
                    )
                }
            }
        } else {
            val affectTarget = spell.category == SpellCategory.TRAP
            val runeCenter = if (affectTarget) target else source
            val runeProgress = t.coerceIn(0f, 1f)
            repeat(3) { index ->
                val ringProgress = (runeProgress + index * 0.11f).coerceIn(0f, 1f)
                drawCircle(
                    color = spell.school.glowColor.copy(alpha = (1f - ringProgress) * 0.66f),
                    radius = 18.dp.toPx() + ringProgress * 44.dp.toPx(),
                    center = runeCenter,
                    style = Stroke(width = 2.dp.toPx()),
                )
            }
            drawSpellGlyph(
                school = spell.school,
                category = spell.category,
                center = runeCenter,
                radius = 22.dp.toPx() * (0.85f + (1f - runeProgress) * 0.4f),
                alpha = (1f - runeProgress).coerceIn(0f, 1f),
            )
            repeat(10) { index ->
                val angle = index * (PI / 5.0) + runeProgress * 1.8
                val distance = (28.dp.toPx() + runeProgress * 40.dp.toPx())
                drawCircle(
                    color = spell.school.glowColor.copy(alpha = (1f - runeProgress) * 0.8f),
                    radius = 2.5.dp.toPx(),
                    center = Offset(
                        runeCenter.x + cos(angle).toFloat() * distance,
                        runeCenter.y + sin(angle).toFloat() * distance,
                    ),
                )
            }
        }
    }
}

private fun DrawScope.drawSpellGlyph(
    school: SpellSchool,
    category: SpellCategory,
    center: Offset,
    radius: Float,
    alpha: Float,
) {
    if (alpha <= 0f || radius <= 0f) return
    val color = school.primaryColor
    val glow = school.glowColor
    drawCircle(color = glow.copy(alpha = 0.16f * alpha), radius = radius * 1.7f, center = center)
    drawCircle(
        color = glow.copy(alpha = 0.62f * alpha),
        radius = radius * 1.22f,
        center = center,
        style = Stroke(width = radius * 0.055f),
    )

    when (category) {
        SpellCategory.ATTACK -> drawCircle(color.copy(alpha = 0.13f * alpha), radius * 0.95f, center)
        SpellCategory.ATTACK_DOT -> {
            drawCircle(color.copy(alpha = 0.12f * alpha), radius * 0.95f, center)
            repeat(3) { index ->
                val angle = index * (PI * 2.0 / 3.0)
                drawCircle(
                    glow.copy(alpha = 0.9f * alpha),
                    radius * 0.1f,
                    Offset(center.x + cos(angle).toFloat() * radius * 1.35f, center.y + sin(angle).toFloat() * radius * 1.35f),
                )
            }
        }
        SpellCategory.HEAL, SpellCategory.HEAL_OVER_TIME -> {
            drawCircle(color.copy(alpha = 0.18f * alpha), radius * 0.92f, center)
            drawLine(glow.copy(alpha = alpha), Offset(center.x - radius * 0.42f, center.y), Offset(center.x + radius * 0.42f, center.y), radius * 0.16f)
            drawLine(glow.copy(alpha = alpha), Offset(center.x, center.y - radius * 0.42f), Offset(center.x, center.y + radius * 0.42f), radius * 0.16f)
        }
        SpellCategory.BLADE -> {
            drawLine(glow.copy(alpha = alpha), Offset(center.x - radius * 0.58f, center.y + radius * 0.42f), Offset(center.x + radius * 0.45f, center.y - radius * 0.55f), radius * 0.14f)
            drawLine(color.copy(alpha = alpha), Offset(center.x - radius * 0.24f, center.y + radius * 0.58f), Offset(center.x + radius * 0.58f, center.y - radius * 0.24f), radius * 0.07f)
        }
        SpellCategory.TRAP -> {
            drawCircle(color.copy(alpha = 0.12f * alpha), radius * 0.88f, center, style = Stroke(width = radius * 0.11f))
            drawCircle(glow.copy(alpha = 0.9f * alpha), radius * 0.15f, center)
        }
        SpellCategory.SHIELD -> {
            val shield = Path().apply {
                moveTo(center.x, center.y - radius * 0.65f)
                lineTo(center.x + radius * 0.52f, center.y - radius * 0.4f)
                lineTo(center.x + radius * 0.42f, center.y + radius * 0.2f)
                lineTo(center.x, center.y + radius * 0.62f)
                lineTo(center.x - radius * 0.42f, center.y + radius * 0.2f)
                lineTo(center.x - radius * 0.52f, center.y - radius * 0.4f)
                close()
            }
            drawPath(shield, color.copy(alpha = 0.45f * alpha))
            drawPath(shield, glow.copy(alpha = alpha), style = Stroke(width = radius * 0.09f))
        }
    }

    when (school) {
        SpellSchool.FIRE -> {
            val flame = Path().apply {
                moveTo(center.x, center.y - radius * 0.68f)
                cubicTo(center.x - radius * 0.05f, center.y - radius * 0.18f, center.x - radius * 0.63f, center.y - radius * 0.08f, center.x - radius * 0.43f, center.y + radius * 0.42f)
                cubicTo(center.x - radius * 0.18f, center.y + radius * 0.78f, center.x + radius * 0.52f, center.y + radius * 0.55f, center.x + radius * 0.42f, center.y + radius * 0.05f)
                cubicTo(center.x + radius * 0.36f, center.y - radius * 0.23f, center.x + radius * 0.08f, center.y - radius * 0.27f, center.x, center.y - radius * 0.68f)
                close()
            }
            drawPath(flame, color.copy(alpha = alpha))
            drawCircle(Color(0xFFFFD18A).copy(alpha = alpha * 0.9f), radius * 0.19f, Offset(center.x, center.y + radius * 0.28f))
        }
        SpellSchool.STORM -> {
            val bolt = Path().apply {
                moveTo(center.x + radius * 0.16f, center.y - radius * 0.7f)
                lineTo(center.x - radius * 0.38f, center.y - radius * 0.04f)
                lineTo(center.x - radius * 0.02f, center.y - radius * 0.04f)
                lineTo(center.x - radius * 0.2f, center.y + radius * 0.68f)
                lineTo(center.x + radius * 0.42f, center.y - radius * 0.18f)
                lineTo(center.x + radius * 0.08f, center.y - radius * 0.18f)
                close()
            }
            drawPath(bolt, glow.copy(alpha = alpha))
        }
        SpellSchool.ICE -> {
            val crystal = Path().apply {
                moveTo(center.x, center.y - radius * 0.7f)
                lineTo(center.x + radius * 0.44f, center.y - radius * 0.18f)
                lineTo(center.x + radius * 0.32f, center.y + radius * 0.45f)
                lineTo(center.x, center.y + radius * 0.68f)
                lineTo(center.x - radius * 0.32f, center.y + radius * 0.45f)
                lineTo(center.x - radius * 0.44f, center.y - radius * 0.18f)
                close()
            }
            drawPath(crystal, color.copy(alpha = 0.75f * alpha))
            drawLine(Color.White.copy(alpha = alpha), Offset(center.x, center.y - radius * 0.55f), Offset(center.x, center.y + radius * 0.53f), radius * 0.045f)
            drawLine(Color.White.copy(alpha = alpha * 0.75f), Offset(center.x - radius * 0.36f, center.y - radius * 0.12f), Offset(center.x + radius * 0.36f, center.y + radius * 0.36f), radius * 0.04f)
        }
        SpellSchool.LIFE -> {
            val vine = Path().apply {
                moveTo(center.x, center.y + radius * 0.62f)
                cubicTo(center.x - radius * 0.44f, center.y + radius * 0.1f, center.x + radius * 0.46f, center.y - radius * 0.06f, center.x, center.y - radius * 0.6f)
            }
            drawPath(vine, glow.copy(alpha = alpha), style = Stroke(width = radius * 0.11f))
            listOf(-1f, 1f).forEach { side ->
                drawOval(
                    color = color.copy(alpha = alpha),
                    topLeft = Offset(center.x + side * radius * 0.14f, center.y - radius * 0.14f),
                    size = Size(radius * 0.47f, radius * 0.24f),
                )
                drawOval(
                    color = color.copy(alpha = alpha),
                    topLeft = Offset(center.x - side * radius * 0.48f, center.y + radius * 0.17f),
                    size = Size(radius * 0.4f, radius * 0.22f),
                )
            }
        }
        SpellSchool.UNIVERSAL -> {
            val star = Path()
            repeat(10) { index ->
                val angle = -PI / 2.0 + index * PI / 5.0
                val pointRadius = if (index % 2 == 0) radius * 0.68f else radius * 0.31f
                val x = center.x + cos(angle).toFloat() * pointRadius
                val y = center.y + sin(angle).toFloat() * pointRadius
                if (index == 0) star.moveTo(x, y) else star.lineTo(x, y)
            }
            star.close()
            drawPath(star, glow.copy(alpha = alpha))
        }
    }
}
