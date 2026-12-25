package com.example.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.game.School
import com.example.ui.components.AsyncDrawableImage
import com.example.ui.components.SchoolEmblemCircle
import com.example.ui.theme.BurnishedGold
import com.example.ui.theme.DamageRed
import com.example.ui.theme.FizzleAmber
import com.example.ui.theme.HealGreen
import com.example.ui.theme.ObsidianNight
import com.example.ui.theme.StarlightWhite

@Composable
internal fun DuelCombatantPortrait(
    portraitRes: Int?,
    school: School,
    contentDescription: String,
    portraitSize: Dp = 72.dp,
) {
    val motion = rememberInfiniteTransition(label = "fighter_idle")
    val bob by motion.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(2200, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "fighter_bob",
    )
    Box(
        modifier = Modifier
            .size(width = portraitSize, height = portraitSize * 1.12f)
            .graphicsLayer {
                rotationY = (bob - 0.5f) * 12f
                rotationZ = (bob - 0.5f) * 2f
                translationY = -bob * 5.dp.toPx()
                cameraDistance = 18f * density
            },
        contentAlignment = Alignment.Center,
    ) {
        Box(
            modifier = Modifier
                .size(portraitSize * 0.9f)
                .align(Alignment.Center)
                .shadow(portraitSize * 0.16f, CircleShape)
                .background(
                    Brush.radialGradient(
                        listOf(
                            school.glowColor.copy(alpha = 0.55f + bob * 0.2f),
                            school.primaryColor.copy(alpha = 0.32f),
                            ObsidianNight.copy(alpha = 0f),
                        )
                    ),
                    CircleShape,
                ),
        )
        Box(
            modifier = Modifier
                .size(portraitSize * 0.76f)
                .clip(CircleShape)
                .background(
                    Brush.verticalGradient(
                        listOf(school.glowColor.copy(alpha = 0.5f), school.containerColor, ObsidianNight)
                    )
                )
                .border(2.dp, school.glowColor.copy(alpha = 0.7f + bob * 0.25f), CircleShape),
            contentAlignment = Alignment.Center,
        ) {
            if (portraitRes != null) {
                AsyncDrawableImage(
                    resId = portraitRes,
                    contentDescription = contentDescription,
                    modifier = Modifier
                        .fillMaxSize()
                        .clip(CircleShape),
                )
            } else {
                SchoolEmblemCircle(school = school, size = portraitSize * 0.58f)
            }
        }
        Canvas(modifier = Modifier.fillMaxSize()) {
            val orbitRadius = size.minDimension * (0.42f + bob * 0.025f)
            val sparkleRadius = size.minDimension * 0.035f
            repeat(3) { index ->
                val horizontal = when (index) {
                    0 -> 0.18f
                    1 -> 0.67f
                    else -> 0.79f
                }
                val vertical = if (index == 2) 0.72f else if (index == 0) 0.23f else 0.18f
                val phase = bob * 0.18f + index * 0.34f
                val x = size.width * horizontal + kotlin.math.sin(phase * Math.PI).toFloat() * orbitRadius * 0.12f
                val y = size.height * vertical + kotlin.math.cos(phase * Math.PI).toFloat() * orbitRadius * 0.08f
                drawCircle(
                    color = school.glowColor.copy(alpha = 0.4f + bob * 0.45f),
                    radius = sparkleRadius,
                    center = androidx.compose.ui.geometry.Offset(x, y),
                )
            }
        }
    }
}

@Composable
internal fun SpellImpactBanner(
    text: String,
    actionType: String,
    schoolColor: Color,
    modifier: Modifier = Modifier,
) {
    val impact = remember { Animatable(1f) }
    LaunchedEffect(text) {
        impact.snapTo(0f)
        impact.animateTo(1f, animationSpec = tween(760, easing = FastOutSlowInEasing))
    }
    val bannerColor = when (actionType) {
        "DAMAGE" -> DamageRed
        "HEAL" -> HealGreen
        "FIZZLE" -> FizzleAmber
        "BUFF" -> BurnishedGold
        else -> schoolColor
    }
    val showImpact = when (actionType) {
        "DAMAGE", "HEAL", "FIZZLE", "BUFF" -> true
        else -> false
    }
    Box(
        modifier = modifier.fillMaxWidth(),
        contentAlignment = Alignment.Center,
    ) {
        if (showImpact) {
            Canvas(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(72.dp),
            ) {
                val progress = impact.value
                val maxRadius = size.minDimension * 0.47f
                drawCircle(
                    color = bannerColor.copy(alpha = (1f - progress) * 0.68f),
                    radius = maxRadius * (0.2f + progress * 0.8f),
                    style = Stroke(width = 2.dp.toPx() * (1f - progress).coerceAtLeast(0.15f)),
                )
                repeat(8) { index ->
                    val angle = index * (Math.PI / 4.0) + progress * 1.8
                    val distance = maxRadius * progress
                    val center = androidx.compose.ui.geometry.Offset(
                        x = size.width / 2f + kotlin.math.cos(angle).toFloat() * distance,
                        y = size.height / 2f + kotlin.math.sin(angle).toFloat() * distance,
                    )
                    drawCircle(
                        color = bannerColor.copy(alpha = (1f - progress) * 0.85f),
                        radius = 2.dp.toPx() * (1f - progress).coerceAtLeast(0.2f),
                        center = center,
                    )
                }
            }
        }
        AnimatedContent(
            targetState = text,
            label = "combat_banner",
        ) { bannerText ->
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = ObsidianNight.copy(alpha = 0.9f),
                border = BorderStroke(1.5.dp, bannerColor.copy(alpha = 0.82f)),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Text(
                    text = bannerText,
                    style = MaterialTheme.typography.titleSmall,
                    color = StarlightWhite,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
                )
            }
        }
    }
}
