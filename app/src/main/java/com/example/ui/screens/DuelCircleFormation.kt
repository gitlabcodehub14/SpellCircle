package com.example.ui.screens

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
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
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.game.CombatantState
import com.example.game.School
import com.example.ui.components.SpellCardArtwork
import com.example.ui.theme.ArcaneOutline
import com.example.ui.theme.BurnishedGold
import com.example.ui.theme.MistLavender
import com.example.ui.theme.ObsidianNight
import com.example.ui.theme.StarlightWhite
import com.example.ui.theme.TwilightSurface

private data class FormationFighter(
    val name: String,
    val school: School,
    val portrait: Int? = null,
    val isMain: Boolean = false,
)

@Composable
internal fun DuelCircleFormation(
    player: CombatantState,
    opponents: List<CombatantState>,
    opponentPortraits: List<Int?>,
    selectedOpponentIndex: Int,
    modifier: Modifier = Modifier,
) {
    val rivals = opponents.mapIndexed { index, opponent ->
        FormationFighter(
            name = opponent.name,
            school = opponent.school,
            portrait = opponentPortraits.getOrNull(index),
            isMain = index == selectedOpponentIndex,
        )
    }
    val arenaMotion = rememberInfiniteTransition(label = "duel_circle_idle")
    val runeRotation by arenaMotion.animateFloat(
        initialValue = 0f,
        targetValue = (2.0 * Math.PI).toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(16000, easing = LinearEasing),
        ),
        label = "rune_rotation",
    )
    val runePulse by arenaMotion.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(1800, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "rune_pulse",
    )

    BoxWithConstraints(
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = 90.dp)
            .fillMaxSize(),
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val center = androidx.compose.ui.geometry.Offset(size.width / 2f, size.height / 2f)
            val radiusX = size.width * 0.47f
            val radiusY = size.height * 0.43f

            repeat(5) { ring ->
                val inset = ring * 0.095f
                drawOval(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            BurnishedGold.copy(alpha = if (ring == 0) 0.16f else 0.025f),
                            BurnishedGold.copy(alpha = 0.01f),
                        ),
                        center = center,
                        radius = radiusX,
                    ),
                    topLeft = androidx.compose.ui.geometry.Offset(
                        center.x - radiusX * (1f - inset),
                        center.y - radiusY * (1f - inset),
                    ),
                    size = androidx.compose.ui.geometry.Size(
                        radiusX * 2f * (1f - inset),
                        radiusY * 2f * (1f - inset),
                    ),
                    style = Stroke(width = if (ring == 0) 2.dp.toPx() else 1.dp.toPx()),
                )
            }

            repeat(16) { rune ->
                val angle = rune * (Math.PI / 8.0) + runeRotation
                val outerX = center.x + kotlin.math.cos(angle).toFloat() * radiusX * 0.9f
                val outerY = center.y + kotlin.math.sin(angle).toFloat() * radiusY * 0.9f
                val innerX = center.x + kotlin.math.cos(angle).toFloat() * radiusX * 0.81f
                val innerY = center.y + kotlin.math.sin(angle).toFloat() * radiusY * 0.81f
                drawLine(
                    color = BurnishedGold.copy(alpha = 0.18f + runePulse * 0.18f),
                    start = androidx.compose.ui.geometry.Offset(innerX, innerY),
                    end = androidx.compose.ui.geometry.Offset(outerX, outerY),
                    strokeWidth = 1.dp.toPx(),
                )
            }

            listOf(0.125f, 0.375f, 0.625f, 0.875f).forEachIndexed { index, x ->
                val enemySchool = opponents.getOrNull(index)?.school ?: School.UNIVERSAL
                listOf(
                    androidx.compose.ui.geometry.Offset(size.width * x, size.height * 0.22f) to enemySchool,
                    androidx.compose.ui.geometry.Offset(size.width * x, size.height * 0.78f) to player.school,
                ).forEach { (spot, school) ->
                    drawCircle(
                        color = school.primaryColor.copy(alpha = 0.1f + runePulse * 0.1f),
                        radius = 23.dp.toPx(),
                        center = spot,
                    )
                    drawCircle(
                        color = school.glowColor.copy(alpha = 0.35f + runePulse * 0.25f),
                        radius = 20.dp.toPx(),
                        center = spot,
                        style = Stroke(width = 1.5.dp.toPx()),
                    )
                    drawCircle(
                        color = school.primaryColor.copy(alpha = 0.26f),
                        radius = 13.dp.toPx(),
                        center = spot,
                    )
                }
            }
        }

        Text(
            text = "RIVAL CIRCLE",
            style = MaterialTheme.typography.labelSmall,
            color = DamageRedTint,
            modifier = Modifier
                .align(Alignment.TopCenter)
                .padding(top = 2.dp),
        )
        Text(
            text = "YOUR CIRCLE",
            style = MaterialTheme.typography.labelSmall,
            color = BurnishedGold,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = 1.dp),
        )

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .align(Alignment.TopCenter)
                .offset(y = maxHeight * 0.04f)
                .padding(horizontal = 2.dp),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            repeat(4) { index ->
                Box(
                    modifier = Modifier.weight(1f),
                    contentAlignment = Alignment.Center,
                ) {
                    rivals.getOrNull(index)?.let { fighter ->
                        FormationFighterToken(
                            fighter = fighter,
                            defeated = opponents[index].hp <= 0,
                        )
                    }
                }
            }
        }
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .align(Alignment.BottomCenter)
                .offset(y = -maxHeight * 0.04f)
                .padding(horizontal = 2.dp),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            repeat(4) { index ->
                Box(
                    modifier = Modifier.weight(1f),
                    contentAlignment = Alignment.Center,
                ) {
                    if (index == 1) {
                        FormationFighterToken(FormationFighter(player.name, player.school, isMain = true))
                    }
                }
            }
        }
    }
}

@Composable
private fun FormationFighterToken(fighter: FormationFighter, defeated: Boolean = false) {
    Column(
        modifier = Modifier.width(66.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(1.dp),
    ) {
        DuelCombatantPortrait(
            portraitRes = fighter.portrait,
            school = fighter.school,
            contentDescription = fighter.name,
            portraitSize = if (fighter.isMain) 28.dp else 24.dp,
        )
        Text(
            text = if (defeated) "FALLEN" else fighter.name,
            style = MaterialTheme.typography.labelSmall,
            color = if (fighter.isMain) StarlightWhite else MistLavender,
            textAlign = TextAlign.Center,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

private val DamageRedTint = Color(0xFFFF806F)

@Composable
internal fun CastingSpellSpotlight(
    spell: com.example.game.SpellCard,
    school: School,
    animationKey: String,
    onAnimationFinished: () -> Unit,
) {
    LaunchedEffect(animationKey) {
        kotlinx.coroutines.delay(1250L)
        onAnimationFinished()
    }
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(ObsidianNight.copy(alpha = 0.72f))
            .clickable(onClick = {}),
        contentAlignment = Alignment.Center,
    ) {
        Surface(
            shape = RoundedCornerShape(24.dp),
            color = TwilightSurface.copy(alpha = 0.96f),
            border = androidx.compose.foundation.BorderStroke(1.5.dp, school.glowColor),
        ) {
            Column(
                modifier = Modifier.padding(horizontal = 28.dp, vertical = 22.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                SpellCardArtwork(spell = spell, artSize = 108.dp)
                Text(
                    text = spell.name,
                    style = MaterialTheme.typography.headlineSmall,
                    color = StarlightWhite,
                    textAlign = TextAlign.Center,
                )
                Text(
                    text = "CASTING INTO THE DUEL CIRCLE",
                    style = MaterialTheme.typography.labelSmall,
                    color = school.glowColor,
                )
                androidx.compose.material3.LinearProgressIndicator(
                    color = school.primaryColor,
                    trackColor = ArcaneOutline,
                    modifier = Modifier
                        .width(190.dp)
                        .height(4.dp),
                )
            }
        }
        com.example.ui.components.SpellCastEffect(
            spell = spell,
            actionType = "DAMAGE",
            animationKey = animationKey,
            isPlayerCaster = true,
        )
    }
}

@Composable
internal fun FloatingCombatResult(
    actionText: String,
    actionType: String,
    animationKey: String,
    isPlayerCaster: Boolean,
) {
    val result = floatingCombatResultText(actionText, actionType) ?: return
    val progress = remember { Animatable(1f) }
    LaunchedEffect(animationKey) {
        progress.snapTo(0f)
        progress.animateTo(1f, animationSpec = tween(1150, easing = FastOutSlowInEasing))
    }
    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        Surface(
            shape = CircleShape,
            color = ObsidianNight.copy(alpha = 0.72f),
            border = androidx.compose.foundation.BorderStroke(
                1.5.dp,
                if (result.startsWith("-")) DamageRedTint else Color(0xFF6FE0A4),
            ),
            modifier = Modifier
                .align(Alignment.Center)
                .offset(y = if (isPlayerCaster) -maxHeight * 0.24f else maxHeight * 0.24f)
                .alpha((1f - progress.value).coerceIn(0f, 1f)),
        ) {
            Text(
                text = result,
                style = MaterialTheme.typography.headlineMedium,
                color = if (result.startsWith("-")) DamageRedTint else Color(0xFF6FE0A4),
                modifier = Modifier
                    .padding(horizontal = 18.dp, vertical = 8.dp)
                    .offset(y = -progress.value * 38.dp),
            )
        }
    }
}

internal fun floatingCombatResultText(actionText: String, actionType: String): String? =
    when (actionType) {
        "DAMAGE" -> Regex("""(\d+)\s+DMG""").find(actionText)?.groupValues?.get(1)?.let { "-$it" }
        "HEAL" -> Regex("""\(\+(\d+)\s+HP\)""").find(actionText)?.groupValues?.get(1)?.let { "+$it" }
        else -> null
    }
