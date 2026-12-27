package com.example.ui.components

import androidx.annotation.DrawableRes
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AcUnit
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Balance
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.Diamond
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.GpsFixed
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.TrendingUp
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material.icons.filled.WaterDrop
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.game.CardPerk
import com.example.game.EffectKind
import com.example.game.HangingEffect
import com.example.game.MatchupKind
import com.example.game.School
import com.example.game.SpellCard
import com.example.game.SpellCategory
import com.example.game.SpellEngine
import com.example.game.SpellSchool
import com.example.ui.theme.ArcaneOutline
import com.example.ui.theme.BurnishedGold
import com.example.ui.theme.DamageRed
import com.example.ui.theme.DimRuneGray
import com.example.ui.theme.FizzleAmber
import com.example.ui.theme.HealGreen
import com.example.ui.theme.HealthTrack
import com.example.ui.theme.MistLavender
import com.example.ui.theme.ObsidianNight
import com.example.ui.theme.PipEmpty
import com.example.ui.theme.PipPower
import com.example.ui.theme.PipRegular
import com.example.ui.theme.ShieldBlue
import com.example.ui.theme.StarlightWhite
import com.example.ui.theme.TwilightSurface

fun schoolIcon(school: School): ImageVector = when (school) {
    School.PYROMANCY -> Icons.Filled.LocalFireDepartment
    School.ELECTROMANCY -> Icons.Filled.Bolt
    School.CRYOMANCY -> Icons.Filled.AcUnit
    School.CHRONOMANCY -> Icons.Filled.Schedule
    School.MYTHOMANCY -> Icons.Filled.Visibility
    School.NECROMANCY -> Icons.Filled.DarkMode
    School.ARCANE -> Icons.Filled.Balance
}

fun spellSchoolIcon(school: SpellSchool): ImageVector = when (school) {
    SpellSchool.PYROMANCY -> Icons.Filled.LocalFireDepartment
    SpellSchool.ELECTROMANCY -> Icons.Filled.Bolt
    SpellSchool.CRYOMANCY -> Icons.Filled.AcUnit
    SpellSchool.CHRONOMANCY -> Icons.Filled.Schedule
    SpellSchool.MYTHOMANCY -> Icons.Filled.Visibility
    SpellSchool.NECROMANCY -> Icons.Filled.DarkMode
    SpellSchool.ARCANE -> Icons.Filled.Balance
}

fun spellCategoryIcon(category: SpellCategory): ImageVector = when (category) {
    SpellCategory.ATTACK, SpellCategory.ATTACK_DOT -> Icons.Filled.Bolt
    SpellCategory.HEAL, SpellCategory.HEAL_OVER_TIME -> Icons.Filled.Favorite
    SpellCategory.BLADE -> Icons.Filled.TrendingUp
    SpellCategory.TRAP -> Icons.Filled.Warning
    SpellCategory.SHIELD -> Icons.Filled.Shield
    SpellCategory.TEMPORAL_SURGE -> Icons.Filled.Schedule
    SpellCategory.PIERCE_ATTACK -> Icons.Filled.GpsFixed
    SpellCategory.DRAIN -> Icons.Filled.WaterDrop
}

@Composable
fun ShardBalancePill(
    shards: Long,
    modifier: Modifier = Modifier,
) {
    Surface(
        shape = RoundedCornerShape(50),
        color = BurnishedGold.copy(alpha = 0.16f),
        border = BorderStroke(1.dp, BurnishedGold.copy(alpha = 0.65f)),
        modifier = modifier,
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(5.dp),
        ) {
            Icon(
                imageVector = Icons.Filled.Diamond,
                contentDescription = "Astral Shards",
                tint = BurnishedGold,
                modifier = Modifier.size(14.dp),
            )
            Text(
                text = shards.toString(),
                style = MaterialTheme.typography.labelMedium,
                color = BurnishedGold,
                fontWeight = FontWeight.Bold,
            )
        }
    }
}

@Composable
fun AsyncDrawableImage(
    @DrawableRes resId: Int,
    contentDescription: String,
    modifier: Modifier = Modifier,
    contentScale: ContentScale = ContentScale.Crop,
) {
    val previewPainter = if (LocalInspectionMode.current) painterResource(resId) else null
    AsyncImage(
        model = resId,
        contentDescription = contentDescription,
        placeholder = previewPainter,
        error = previewPainter,
        contentScale = contentScale,
        modifier = modifier,
    )
}

@Composable
fun SchoolBadge(
    school: School,
    modifier: Modifier = Modifier,
    compact: Boolean = false,
) {
    Surface(
        shape = RoundedCornerShape(50),
        color = school.containerColor,
        border = BorderStroke(1.dp, school.primaryColor.copy(alpha = 0.65f)),
        modifier = modifier,
    ) {
        Row(
            modifier = Modifier.padding(
                horizontal = if (compact) 8.dp else 10.dp,
                vertical = if (compact) 3.dp else 5.dp,
            ),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            Icon(
                imageVector = schoolIcon(school),
                contentDescription = school.displayName,
                tint = school.primaryColor,
                modifier = Modifier.size(if (compact) 12.dp else 14.dp),
            )
            Text(
                text = school.displayName,
                style = if (compact) MaterialTheme.typography.labelSmall else MaterialTheme.typography.labelMedium,
                color = school.glowColor,
            )
        }
    }
}

@Composable
fun SchoolEmblemCircle(
    school: School,
    size: Dp = 48.dp,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier
            .size(size)
            .clip(CircleShape)
            .background(
                Brush.radialGradient(
                    listOf(school.primaryColor.copy(alpha = 0.35f), school.containerColor)
                )
            )
            .border(1.5.dp, school.primaryColor.copy(alpha = 0.8f), CircleShape),
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            imageVector = schoolIcon(school),
            contentDescription = "${school.displayName} emblem",
            tint = school.glowColor,
            modifier = Modifier.size(size * 0.52f),
        )
    }
}

@Composable
fun HpBarMeter(
    hp: Int,
    maxHp: Int,
    accentColor: Color,
    modifier: Modifier = Modifier,
    barHeight: Dp = 12.dp,
) {
    val fraction by animateFloatAsState(
        targetValue = if (maxHp <= 0) 0f else (hp.toFloat() / maxHp.toFloat()).coerceIn(0f, 1f),
        animationSpec = spring(stiffness = 220f),
        label = "hp_fraction",
    )
    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(3.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                Icon(
                    imageVector = Icons.Filled.Favorite,
                    contentDescription = "Health",
                    tint = if (fraction < 0.3f) DamageRed else HealGreen,
                    modifier = Modifier.size(13.dp),
                )
                Text(
                    text = "$hp / $maxHp",
                    style = MaterialTheme.typography.labelMedium,
                    color = StarlightWhite,
                )
            }
            Text(
                text = "${(fraction * 100).toInt()}%",
                style = MaterialTheme.typography.labelSmall,
                color = MistLavender,
            )
        }
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(barHeight)
                .clip(RoundedCornerShape(50))
                .background(HealthTrack)
                .border(1.dp, ArcaneOutline.copy(alpha = 0.5f), RoundedCornerShape(50)),
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth(fraction)
                    .fillMaxHeight()
                    .clip(RoundedCornerShape(50))
                    .background(
                        Brush.horizontalGradient(
                            if (fraction < 0.3f) {
                                listOf(DamageRed, Color(0xFFFF8E53))
                            } else {
                                listOf(accentColor, HealGreen)
                            }
                        )
                    ),
            )
        }
    }
}

@Composable
fun PipRow(
    regularPips: Int,
    powerPips: Int,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(5.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        val total = (regularPips + powerPips).coerceAtMost(SpellEngine.MAX_PIPS)
        repeat(SpellEngine.MAX_PIPS) { index ->
            val isPower = index < powerPips
            val isRegular = index in powerPips until total
            val fill by animateColorAsState(
                targetValue = when {
                    isPower -> PipPower
                    isRegular -> PipRegular
                    else -> PipEmpty
                },
                label = "pip_fill",
            )
            val dotSize = if (isPower) 13.dp else 10.dp
            Box(
                modifier = Modifier
                    .size(dotSize)
                    .clip(CircleShape)
                    .background(fill)
                    .border(
                        width = if (isPower) 1.5.dp else 1.dp,
                        color = when {
                            isPower -> StarlightWhite
                            isRegular -> MistLavender
                            else -> ArcaneOutline.copy(alpha = 0.6f)
                        },
                        shape = CircleShape,
                    ),
            )
        }
        Spacer(Modifier.width(4.dp))
        Text(
            text = if (powerPips > 0) "${regularPips}+${powerPips}★" else "$regularPips",
            style = MaterialTheme.typography.labelSmall,
            color = if (powerPips > 0) PipPower else MistLavender,
        )
    }
}

@Composable
fun HangingEffectsRow(
    effects: List<HangingEffect>,
    modifier: Modifier = Modifier,
) {
    if (effects.isEmpty()) return
    Row(
        modifier = modifier.horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        effects.forEach { effect ->
            val color = when (effect.kind) {
                EffectKind.BLADE -> BurnishedGold
                EffectKind.TRAP -> FizzleAmber
                EffectKind.SHIELD -> ShieldBlue
                EffectKind.DOT -> DamageRed
                EffectKind.HOT -> HealGreen
                EffectKind.PRIME -> effect.school.primaryColor
            }
            val icon = when (effect.kind) {
                EffectKind.BLADE -> Icons.Filled.TrendingUp
                EffectKind.TRAP -> Icons.Filled.Warning
                EffectKind.SHIELD -> Icons.Filled.Shield
                EffectKind.DOT -> Icons.Filled.LocalFireDepartment
                EffectKind.HOT -> Icons.Filled.Favorite
                EffectKind.PRIME -> spellSchoolIcon(effect.school)
            }
            Surface(
                shape = RoundedCornerShape(8.dp),
                color = color.copy(alpha = 0.18f),
                border = BorderStroke(1.dp, color.copy(alpha = 0.6f)),
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(3.dp),
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = effect.kind.name,
                        tint = color,
                        modifier = Modifier.size(11.dp),
                    )
                    Text(
                        text = effect.shortLabel(),
                        style = MaterialTheme.typography.labelSmall,
                        color = StarlightWhite,
                        maxLines = 1,
                    )
                }
            }
        }
    }
}

@Composable
fun SpellCardTile(
    spell: SpellCard,
    affordable: Boolean,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    matchup: MatchupKind = MatchupKind.NEUTRAL,
) {
    val borderColor = when {
        selected -> BurnishedGold
        spell.upgradeRank >= 2 -> BurnishedGold.copy(alpha = 0.85f)
        affordable -> spell.school.primaryColor.copy(alpha = 0.85f)
        else -> ArcaneOutline.copy(alpha = 0.45f)
    }
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = TwilightSurface,
        border = BorderStroke(if (selected) 2.5.dp else 1.5.dp, borderColor),
        tonalElevation = if (selected) 8.dp else 2.dp,
        modifier = modifier
            .width(134.dp)
            .height(198.dp)
            .alpha(if (affordable || selected) 1f else 0.56f)
            .clickable(onClick = onClick),
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.verticalGradient(
                        listOf(spell.school.containerColor, ObsidianNight.copy(alpha = 0.94f))
                    )
                )
                .padding(10.dp),
        ) {
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Box(
                        modifier = Modifier
                            .size(26.dp)
                            .clip(CircleShape)
                            .background(if (affordable) BurnishedGold else PipEmpty)
                            .border(1.dp, StarlightWhite.copy(alpha = 0.6f), CircleShape),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            text = spell.pipCost.toString(),
                            style = MaterialTheme.typography.labelMedium,
                            color = if (affordable) ObsidianNight else MistLavender,
                            fontWeight = FontWeight.Bold,
                        )
                    }
                    if (spell.isAoe) {
                        Surface(
                            shape = RoundedCornerShape(6.dp),
                            color = BurnishedGold.copy(alpha = 0.24f),
                            border = BorderStroke(1.dp, BurnishedGold.copy(alpha = 0.8f)),
                        ) {
                            Text(
                                text = "AOE",
                                style = MaterialTheme.typography.labelSmall,
                                color = BurnishedGold,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 5.dp, vertical = 2.dp),
                            )
                        }
                    } else {
                        Surface(
                            shape = RoundedCornerShape(6.dp),
                            color = ObsidianNight.copy(alpha = 0.65f),
                        ) {
                            Text(
                                text = "${spell.accuracy}%",
                                style = MaterialTheme.typography.labelSmall,
                                color = if (spell.accuracy >= 85) HealGreen else MistLavender,
                                modifier = Modifier.padding(horizontal = 5.dp, vertical = 2.dp),
                            )
                        }
                    }
                }

                Spacer(Modifier.height(6.dp))

                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .clip(CircleShape)
                        .background(spell.school.primaryColor.copy(alpha = 0.2f))
                        .border(1.5.dp, spell.school.primaryColor.copy(alpha = 0.7f), CircleShape),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = spellSchoolIcon(spell.school),
                        contentDescription = spell.school.displayName,
                        tint = spell.school.glowColor,
                        modifier = Modifier.size(24.dp),
                    )
                }

                if (spell.upgradeRank > 0 || spell.perk != CardPerk.NONE) {
                    Spacer(Modifier.height(3.dp))
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        if (spell.upgradeRank > 0) {
                            Text(
                                text = spell.rankStars,
                                style = MaterialTheme.typography.labelSmall,
                                color = BurnishedGold,
                            )
                        }
                        if (spell.perk != CardPerk.NONE) {
                            Surface(
                                shape = RoundedCornerShape(4.dp),
                                color = HealGreen.copy(alpha = 0.22f),
                            ) {
                                Text(
                                    text = spell.perk.shortBadge,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = HealGreen,
                                    modifier = Modifier.padding(horizontal = 4.dp, vertical = 1.dp),
                                )
                            }
                        }
                    }
                } else {
                    Spacer(Modifier.height(6.dp))
                }

                Text(
                    text = spell.name,
                    style = MaterialTheme.typography.labelMedium,
                    color = StarlightWhite,
                    textAlign = TextAlign.Center,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )

                if (spell.traitTag.isNotBlank()) {
                    Spacer(Modifier.height(2.dp))
                    Text(
                        text = spell.traitTag,
                        style = MaterialTheme.typography.labelSmall,
                        color = if (spell.isAoe) BurnishedGold else spell.school.glowColor,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }

                Spacer(Modifier.weight(1f))

                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = spell.school.primaryColor.copy(alpha = 0.22f),
                    border = BorderStroke(1.dp, spell.school.primaryColor.copy(alpha = 0.5f)),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 5.dp, vertical = 4.dp),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Icon(
                            imageVector = spellCategoryIcon(spell.category),
                            contentDescription = null,
                            tint = spell.school.glowColor,
                            modifier = Modifier.size(11.dp),
                        )
                        Spacer(Modifier.width(3.dp))
                        Text(
                            text = spell.statSummary(),
                            style = MaterialTheme.typography.labelSmall,
                            color = StarlightWhite,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }

                Spacer(Modifier.height(2.dp))
                val footerText = when {
                    matchup == MatchupKind.BOOST -> "↑ BOOST +25%"
                    matchup == MatchupKind.WEAK -> "↓ WEAK -15%"
                    matchup == MatchupKind.RESIST -> "↓ RESIST -15%"
                    spell.isAoe -> "${spell.accuracy}% • ${spell.school.shortName.uppercase()}"
                    else -> spell.school.shortName.uppercase()
                }
                val footerColor = when (matchup) {
                    MatchupKind.BOOST -> HealGreen
                    MatchupKind.WEAK, MatchupKind.RESIST -> FizzleAmber
                    MatchupKind.NEUTRAL -> DimRuneGray
                }
                Text(
                    text = footerText,
                    style = MaterialTheme.typography.labelSmall,
                    color = footerColor,
                    fontWeight = if (matchup != MatchupKind.NEUTRAL) FontWeight.Bold else FontWeight.Normal,
                    maxLines = 1,
                )
            }
        }
    }
}
