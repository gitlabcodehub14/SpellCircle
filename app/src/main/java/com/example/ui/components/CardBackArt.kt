package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.game.CardBackDef
import com.example.ui.theme.BurnishedGold
import com.example.ui.theme.ObsidianNight
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/**
 * Procedural high-craft card back renderer used in the Weekly Tournament
 * Card Backs gallery, Deck Forge switcher, and live Duel Arena deck badge.
 */
@Composable
fun CardBackTile(
    cardBack: CardBackDef,
    modifier: Modifier = Modifier,
    locked: Boolean = false,
    selected: Boolean = false,
    cornerRadius: Dp = 12.dp,
    onClick: (() -> Unit)? = null,
) {
    val borderColor = when {
        selected -> BurnishedGold
        locked -> cardBack.foilColor.copy(alpha = 0.25f)
        else -> cardBack.foilColor.copy(alpha = 0.85f)
    }
    Box(
        modifier = modifier
            .aspectRatio(0.69f)
            .clip(RoundedCornerShape(cornerRadius))
            .border(
                width = if (selected) 2.5.dp else 1.5.dp,
                color = borderColor,
                shape = RoundedCornerShape(cornerRadius),
            )
            .then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier),
        contentAlignment = Alignment.Center,
    ) {
        Canvas(
            modifier = Modifier
                .fillMaxSize()
                .alpha(if (locked) 0.42f else 1f),
        ) {
            drawCardBackArtwork(cardBack)
        }
        if (locked) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(6.dp),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = Icons.Filled.Lock,
                    contentDescription = "Locked card back",
                    tint = Color.White.copy(alpha = 0.85f),
                    modifier = Modifier.size(22.dp),
                )
            }
        }
    }
}

private fun DrawScope.drawCardBackArtwork(cardBack: CardBackDef) {
    val w = size.width
    val h = size.height
    val cx = w / 2f
    val cy = h / 2f

    // Base rich gradient
    drawRect(
        brush = Brush.verticalGradient(
            colors = listOf(
                cardBack.primaryColor,
                cardBack.secondaryColor,
                cardBack.primaryColor,
            ),
        ),
    )

    // Subtle radial aura
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(
                cardBack.foilColor.copy(alpha = 0.36f),
                Color.Transparent,
            ),
            center = Offset(cx, cy),
            radius = w * 0.65f,
        ),
        radius = w * 0.65f,
        center = Offset(cx, cy),
    )

    // Ornate inset frame
    val inset = (w * 0.085f).coerceAtLeast(2.5f)
    drawRoundRect(
        color = cardBack.foilColor.copy(alpha = 0.7f),
        topLeft = Offset(inset, inset),
        size = Size(w - inset * 2f, h - inset * 2f),
        cornerRadius = CornerRadius(w * 0.1f, w * 0.1f),
        style = Stroke(width = (w * 0.025f).coerceAtLeast(1f)),
    )

    val innerInset = inset * 1.65f
    drawRoundRect(
        color = cardBack.foilColor.copy(alpha = 0.28f),
        topLeft = Offset(innerInset, innerInset),
        size = Size(w - innerInset * 2f, h - innerInset * 2f),
        cornerRadius = CornerRadius(w * 0.06f, w * 0.06f),
        style = Stroke(width = (w * 0.012f).coerceAtLeast(0.8f)),
    )

    // Corner filigree diamonds
    val corners = listOf(
        Offset(inset * 1.35f, inset * 1.35f),
        Offset(w - inset * 1.35f, inset * 1.35f),
        Offset(inset * 1.35f, h - inset * 1.35f),
        Offset(w - inset * 1.35f, h - inset * 1.35f),
    )
    corners.forEach { pt ->
        drawCircle(
            color = cardBack.foilColor.copy(alpha = 0.9f),
            radius = (w * 0.032f).coerceAtLeast(1.2f),
            center = pt,
        )
    }

    // Centerpiece motif unique to each exclusive card back
    val r = w * 0.26f
    when (cardBack.motifKey) {
        "aurora" -> {
            // Sweeping northern ribbon waves + twin diamonds
            val wave1 = Path().apply {
                moveTo(0f, cy - r * 0.5f)
                cubicTo(w * 0.35f, cy - r * 1.4f, w * 0.65f, cy + r * 0.8f, w, cy - r * 0.2f)
            }
            val wave2 = Path().apply {
                moveTo(0f, cy + r * 0.5f)
                cubicTo(w * 0.4f, cy - r * 0.4f, w * 0.65f, cy + r * 1.5f, w, cy + r * 0.4f)
            }
            drawPath(wave1, cardBack.foilColor.copy(alpha = 0.65f), style = Stroke(width = (w * 0.055f).coerceAtLeast(1.5f)))
            drawPath(wave2, Color(0xFF8CFFCE).copy(alpha = 0.45f), style = Stroke(width = (w * 0.04f).coerceAtLeast(1.2f)))
            drawDiamond(Offset(cx, cy), r * 0.72f, cardBack.foilColor)
            drawDiamond(Offset(cx, cy), r * 0.38f, ObsidianNight)
        }
        "phoenix" -> {
            // Ascending gilded flame wings
            val wingL = Path().apply {
                moveTo(cx, cy + r * 0.5f)
                quadraticTo(cx - r * 1.45f, cy + r * 0.05f, cx - r * 1.15f, cy - r * 0.95f)
                quadraticTo(cx - r * 0.55f, cy - r * 0.4f, cx, cy - r * 0.1f)
                close()
            }
            val wingR = Path().apply {
                moveTo(cx, cy + r * 0.5f)
                quadraticTo(cx + r * 1.45f, cy + r * 0.05f, cx + r * 1.15f, cy - r * 0.95f)
                quadraticTo(cx + r * 0.55f, cy - r * 0.4f, cx, cy - r * 0.1f)
                close()
            }
            drawPath(wingL, cardBack.foilColor.copy(alpha = 0.85f))
            drawPath(wingR, cardBack.foilColor.copy(alpha = 0.85f))
            drawCircle(Color(0xFFFF8F3D), radius = r * 0.36f, center = Offset(cx, cy - r * 0.05f))
            drawDiamond(Offset(cx, cy - r * 0.7f), r * 0.36f, Color(0xFFFFE6A3))
        }
        "eclipse" -> {
            // Shadowed sun with glowing violet corona ring + star rays
            for (i in 0 until 8) {
                val angle = (i * 45.0) * PI / 180.0
                val p1 = Offset(cx + (cos(angle) * r * 0.72f).toFloat(), cy + (sin(angle) * r * 0.72f).toFloat())
                val p2 = Offset(cx + (cos(angle) * r * 1.25f).toFloat(), cy + (sin(angle) * r * 1.25f).toFloat())
                drawLine(cardBack.foilColor.copy(alpha = 0.75f), p1, p2, strokeWidth = (w * 0.025f).coerceAtLeast(1f))
            }
            drawCircle(cardBack.foilColor, radius = r * 0.88f, center = Offset(cx, cy), style = Stroke(width = (w * 0.06f).coerceAtLeast(1.8f)))
            drawCircle(Color(0xFF0A0514), radius = r * 0.74f, center = Offset(cx, cy))
            drawCircle(cardBack.foilColor.copy(alpha = 0.45f), radius = r * 0.74f, center = Offset(cx, cy), style = Stroke(width = (w * 0.025f).coerceAtLeast(1f)))
        }
        "prism" -> {
            // Hexagonal faceted crystal
            val hex = Path().apply {
                for (i in 0 until 6) {
                    val angle = ((i * 60) - 90) * PI / 180.0
                    val px = cx + (cos(angle) * r * 1.05f).toFloat()
                    val py = cy + (sin(angle) * r * 1.05f).toFloat()
                    if (i == 0) moveTo(px, py) else lineTo(px, py)
                }
                close()
            }
            drawPath(hex, cardBack.foilColor.copy(alpha = 0.25f))
            drawPath(hex, cardBack.foilColor, style = Stroke(width = (w * 0.035f).coerceAtLeast(1.2f)))
            val tri = Path().apply {
                moveTo(cx, cy - r * 0.95f)
                lineTo(cx + r * 0.86f, cy + r * 0.55f)
                lineTo(cx - r * 0.86f, cy + r * 0.55f)
                close()
            }
            drawPath(tri, Color(0xFFB388FF).copy(alpha = 0.85f), style = Stroke(width = (w * 0.03f).coerceAtLeast(1f)))
            drawCircle(Color.White.copy(alpha = 0.85f), radius = r * 0.2f, center = Offset(cx, cy))
        }
        "oracle" -> {
            // Constellation star ring & celestial eye
            drawCircle(cardBack.foilColor.copy(alpha = 0.55f), radius = r * 1.05f, center = Offset(cx, cy), style = Stroke(width = (w * 0.02f).coerceAtLeast(1f)))
            for (i in 0 until 6) {
                val angle = (i * 60.0) * PI / 180.0
                val pt = Offset(cx + (cos(angle) * r * 1.05f).toFloat(), cy + (sin(angle) * r * 1.05f).toFloat())
                drawCircle(Color(0xFFFFE5F1), radius = (w * 0.032f).coerceAtLeast(1.2f), center = pt)
            }
            val eye = Path().apply {
                moveTo(cx - r * 0.95f, cy)
                quadraticTo(cx, cy - r * 0.82f, cx + r * 0.95f, cy)
                quadraticTo(cx, cy + r * 0.82f, cx - r * 0.95f, cy)
                close()
            }
            drawPath(eye, cardBack.foilColor.copy(alpha = 0.26f))
            drawPath(eye, cardBack.foilColor, style = Stroke(width = (w * 0.032f).coerceAtLeast(1.2f)))
            drawCircle(Color(0xFF8BE9FD), radius = r * 0.34f, center = Offset(cx, cy))
            drawCircle(ObsidianNight, radius = r * 0.16f, center = Offset(cx, cy))
        }
        else -> {
            // Citadel Crest classic emblem
            drawCircle(cardBack.foilColor.copy(alpha = 0.65f), radius = r * 0.95f, center = Offset(cx, cy), style = Stroke(width = (w * 0.03f).coerceAtLeast(1.2f)))
            drawDiamond(Offset(cx, cy), r * 0.78f, cardBack.foilColor)
            drawDiamond(Offset(cx, cy), r * 0.42f, cardBack.primaryColor)
            drawCircle(cardBack.foilColor, radius = r * 0.14f, center = Offset(cx, cy))
        }
    }

    // Subtle diagonal foil sheen
    val sheen = Path().apply {
        moveTo(0f, h * 0.18f)
        lineTo(w * 0.55f, 0f)
        lineTo(w * 0.78f, 0f)
        lineTo(0f, h * 0.42f)
        close()
    }
    drawPath(sheen, Color.White.copy(alpha = 0.08f))
}

private fun DrawScope.drawDiamond(center: Offset, radius: Float, color: Color) {
    val path = Path().apply {
        moveTo(center.x, center.y - radius)
        lineTo(center.x + radius * 0.72f, center.y)
        lineTo(center.x, center.y + radius)
        lineTo(center.x - radius * 0.72f, center.y)
        close()
    }
    drawPath(path, color)
}
