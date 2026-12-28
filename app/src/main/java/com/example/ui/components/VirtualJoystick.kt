package com.example.ui.components

import androidx.compose.animation.core.animateOffsetAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.ui.theme.ArcaneOutline
import com.example.ui.theme.BurnishedGold
import com.example.ui.theme.ObsidianNight
import com.example.ui.theme.StarlightWhite
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.sin

/**
 * Tactile floating virtual thumbstick that outputs a normalized movement vector (x, y) in [-1f, 1f].
 * Springs cleanly back to center on release.
 */
@Composable
fun VirtualJoystick(
    onDirectionChanged: (Offset) -> Unit,
    modifier: Modifier = Modifier,
    size: Dp = 128.dp,
    accentColor: Color = BurnishedGold,
    deadZoneFraction: Float = 0.12f,
) {
    val density = LocalDensity.current
    val maxRadiusPx = remember(size, density) { with(density) { (size * 0.34f).toPx() } }

    var rawDrag by remember { mutableStateOf(Offset.Zero) }
    var isDragging by remember { mutableStateOf(false) }

    val knobOffset by animateOffsetAsState(
        targetValue = if (isDragging) rawDrag else Offset.Zero,
        animationSpec = spring(dampingRatio = 0.65f, stiffness = 480f),
        label = "joystick_knob",
    )

    Box(
        modifier = modifier
            .size(size)
            .testTag("virtual_joystick")
            .pointerInput(maxRadiusPx, deadZoneFraction) {
                detectDragGestures(
                    onDragStart = { startOffset ->
                        isDragging = true
                        val center = Offset(this.size.width / 2f, this.size.height / 2f)
                        val delta = clampVector(startOffset - center, maxRadiusPx)
                        rawDrag = delta
                        onDirectionChanged(normalizeWithDeadZone(delta, maxRadiusPx, deadZoneFraction))
                    },
                    onDragEnd = {
                        isDragging = false
                        rawDrag = Offset.Zero
                        onDirectionChanged(Offset.Zero)
                    },
                    onDragCancel = {
                        isDragging = false
                        rawDrag = Offset.Zero
                        onDirectionChanged(Offset.Zero)
                    },
                    onDrag = { change, dragAmount ->
                        change.consume()
                        val next = clampVector(rawDrag + dragAmount, maxRadiusPx)
                        rawDrag = next
                        onDirectionChanged(normalizeWithDeadZone(next, maxRadiusPx, deadZoneFraction))
                    },
                )
            },
    ) {
        Canvas(modifier = Modifier.size(size)) {
            val center = Offset(this.size.width / 2f, this.size.height / 2f)
            val outerRadius = this.size.minDimension / 2f - 4f
            val knobRadius = outerRadius * 0.38f

            // Outer translucent base disc
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        ObsidianNight.copy(alpha = 0.56f),
                        ObsidianNight.copy(alpha = 0.32f),
                    ),
                    center = center,
                    radius = outerRadius,
                ),
                radius = outerRadius,
                center = center,
            )

            // Outer ring border
            drawCircle(
                color = if (isDragging) accentColor.copy(alpha = 0.85f) else ArcaneOutline.copy(alpha = 0.65f),
                radius = outerRadius,
                center = center,
                style = Stroke(width = if (isDragging) 3f else 2f),
            )

            // Inner directional crosshair dots (N, E, S, W)
            val tickDist = outerRadius * 0.78f
            val dirs = listOf(
                Offset(0f, -tickDist),
                Offset(tickDist, 0f),
                Offset(0f, tickDist),
                Offset(-tickDist, 0f),
            )
            dirs.forEach { d ->
                drawCircle(
                    color = accentColor.copy(alpha = if (isDragging) 0.55f else 0.3f),
                    radius = 4f,
                    center = center + d,
                )
            }

            // Direction glow arc dot when pushing
            val dist = hypot(knobOffset.x, knobOffset.y)
            if (dist > maxRadiusPx * deadZoneFraction) {
                val nx = knobOffset.x / dist
                val ny = knobOffset.y / dist
                drawCircle(
                    color = accentColor.copy(alpha = 0.55f),
                    radius = 7f,
                    center = center + Offset(nx * outerRadius * 0.82f, ny * outerRadius * 0.82f),
                )
            }

            // Thumbstick knob
            val knobCenter = center + knobOffset
            drawCircle(
                color = ObsidianNight.copy(alpha = 0.48f),
                radius = knobRadius + 3f,
                center = knobCenter + Offset(0f, 3f),
            )
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        if (isDragging) accentColor else StarlightWhite.copy(alpha = 0.72f),
                        accentColor.copy(alpha = if (isDragging) 0.78f else 0.42f),
                    ),
                    center = knobCenter - Offset(knobRadius * 0.25f, knobRadius * 0.25f),
                    radius = knobRadius * 1.4f,
                ),
                radius = knobRadius,
                center = knobCenter,
            )
            drawCircle(
                color = StarlightWhite.copy(alpha = if (isDragging) 0.9f else 0.45f),
                radius = knobRadius,
                center = knobCenter,
                style = Stroke(width = 2f),
            )
        }
    }
}

private fun clampVector(vec: Offset, maxRadius: Float): Offset {
    val len = hypot(vec.x, vec.y)
    if (len <= maxRadius || len == 0f) return vec
    val angle = atan2(vec.y, vec.x)
    return Offset(cos(angle) * maxRadius, sin(angle) * maxRadius)
}

private fun normalizeWithDeadZone(vec: Offset, maxRadius: Float, deadZoneFraction: Float): Offset {
    if (maxRadius <= 0f) return Offset.Zero
    val len = hypot(vec.x, vec.y)
    val norm = (len / maxRadius).coerceIn(0f, 1f)
    if (norm < deadZoneFraction) return Offset.Zero
    val scaled = (norm - deadZoneFraction) / (1f - deadZoneFraction)
    return Offset((vec.x / len) * scaled, (vec.y / len) * scaled)
}
