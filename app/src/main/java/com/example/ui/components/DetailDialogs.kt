package com.example.ui.components

import android.widget.ImageView
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.Pets
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.TrendingUp
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.R
import com.example.game.CardPerk
import com.example.game.CardUpgrade
import com.example.game.CombatTriangle
import com.example.game.CombatantState
import com.example.game.CustomArtRegistry
import com.example.game.EffectKind
import com.example.game.HangingEffect
import com.example.game.MatchupKind
import com.example.game.PetDef
import com.example.game.School
import com.example.game.SchoolMasteryState
import com.example.game.SpellCard
import com.example.game.SpellCatalog
import com.example.game.SpellSchool
import com.example.game.SpellTarget
import com.example.ui.theme.ArcaneOutline
import com.example.ui.theme.AstralCyan
import com.example.ui.theme.BurnishedGold
import com.example.ui.theme.DamageRed
import com.example.ui.theme.DimRuneGray
import com.example.ui.theme.FizzleAmber
import com.example.ui.theme.HealGreen
import com.example.ui.theme.HealthTrack
import com.example.ui.theme.MistLavender
import com.example.ui.theme.ObsidianNight
import com.example.ui.theme.ShieldBlue
import com.example.ui.theme.StarlightWhite
import com.example.ui.theme.TwilightSurface
import com.example.ui.theme.VelvetSurfaceVariant

@Composable
private fun InspectorDialogFrame(
    title: String,
    subtitle: String? = null,
    accentColor: Color = BurnishedGold,
    onDismiss: () -> Unit,
    content: @Composable () -> Unit,
) {
    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false),
    ) {
        Surface(
            shape = RoundedCornerShape(22.dp),
            color = TwilightSurface,
            border = BorderStroke(1.5.dp, accentColor.copy(alpha = 0.72f)),
            tonalElevation = 10.dp,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 18.dp, vertical = 24.dp)
                .heightIn(max = 640.dp),
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        Brush.verticalGradient(
                            listOf(accentColor.copy(alpha = 0.14f), ObsidianNight.copy(alpha = 0.92f))
                        )
                    )
                    .padding(16.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = title,
                            style = MaterialTheme.typography.titleLarge,
                            color = StarlightWhite,
                            fontWeight = FontWeight.Bold,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis,
                        )
                        if (!subtitle.isNullOrBlank()) {
                            Text(
                                text = subtitle,
                                style = MaterialTheme.typography.labelMedium,
                                color = accentColor,
                            )
                        }
                    }
                    IconButton(
                        onClick = onDismiss,
                        modifier = Modifier.testTag("detail_dialog_close"),
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Close,
                            contentDescription = "Close details",
                            tint = MistLavender,
                            modifier = Modifier.size(22.dp),
                        )
                    }
                }
                Spacer(Modifier.height(10.dp))
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f, fill = false)
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    content()
                }
            }
        }
    }
}

@Composable
private fun StatChip(label: String, value: String, color: Color = StarlightWhite) {
    Surface(
        shape = RoundedCornerShape(10.dp),
        color = color.copy(alpha = 0.13f),
        border = BorderStroke(1.dp, color.copy(alpha = 0.45f)),
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text(
                text = label.uppercase(),
                style = MaterialTheme.typography.labelSmall,
                color = MistLavender,
            )
            Text(
                text = value,
                style = MaterialTheme.typography.labelLarge,
                color = color,
                fontWeight = FontWeight.Bold,
            )
        }
    }
}

private fun reactionHintFor(school: SpellSchool): String = when (school) {
    SpellSchool.PYROMANCY -> "Applies Burning. Hits CHILLED foes for MELT (+45% DMG) or CURSED for SOUL REND."
    SpellSchool.CRYOMANCY -> "Applies Chilled. Hits BURNING foes for SHATTER (strips shield + bonus DMG)."
    SpellSchool.ELECTROMANCY -> "Applies Charged. Hits CHILLED foes for SUPERCONDUCT (+1 pip) or BURNING for OVERLOAD (splash)."
    SpellSchool.CHRONOMANCY -> "Applies Echoed. Casts against BURNING/CHILLED/CHARGED can trigger TIME ECHO (+1 pip)."
    SpellSchool.MYTHOMANCY -> "Pierces 50% of wards. Hits CHILLED/MARKED for STUN QUAKE / SHATTERED WILL."
    SpellSchool.NECROMANCY -> "Drains 50% as HP. Hits BURNING/MARKED/CURSED for BLIGHT / SOUL REND."
    SpellSchool.ARCANE -> "Zero resists or weaknesses! Triggers EQUILIBRIUM on primed foes (+1 pip & heal)."
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SpellDetailDialog(
    spell: SpellCard,
    playerSchool: School? = null,
    opponentSchool: School? = null,
    masteryState: SchoolMasteryState? = null,
    upgrade: CardUpgrade? = null,
    onDismiss: () -> Unit,
) {
    val customArt = CustomArtRegistry.spriteForSpell(spell)
    val matchup = opponentSchool?.let { CombatTriangle.matchup(spell.school, it) } ?: MatchupKind.NEUTRAL
    val targetLabel = when (spell.target) {
        SpellTarget.SELF -> "Self"
        SpellTarget.SINGLE_ENEMY -> "Single Foe"
        SpellTarget.ALL_ENEMIES -> "All Foes (AOE)"
    }
    val powerPipBonus = playerSchool != null &&
        spell.school.toSchool() == playerSchool &&
        playerSchool != School.ARCANE

    InspectorDialogFrame(
        title = spell.name,
        subtitle = buildString {
            append(spell.school.displayName)
            append(" • ")
            append(spell.category.name.replace('_', ' '))
            if (spell.traitTag.isNotBlank()) {
                append(" • ")
                append(spell.traitTag)
            }
        },
        accentColor = spell.school.primaryColor,
        onDismiss = onDismiss,
    ) {
        if (customArt != null) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(168.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(ObsidianNight)
                    .border(1.dp, spell.school.primaryColor.copy(alpha = 0.6f), RoundedCornerShape(14.dp)),
            ) {
                AnimatedSpriteView(
                    assetGifPath = customArt.first,
                    fallbackRes = customArt.second,
                    contentDescription = "${spell.name} animated summon",
                    scaleType = ImageView.ScaleType.FIT_CENTER,
                    modifier = Modifier.fillMaxWidth().fillMaxHeight(),
                )
            }
        } else {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Box(
                    modifier = Modifier
                        .size(56.dp)
                        .clip(CircleShape)
                        .background(spell.school.containerColor)
                        .border(1.5.dp, spell.school.primaryColor, CircleShape),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = spellSchoolIcon(spell.school),
                        contentDescription = spell.school.displayName,
                        tint = spell.school.glowColor,
                        modifier = Modifier.size(30.dp),
                    )
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = spell.description.ifBlank { spell.statSummary() },
                        style = MaterialTheme.typography.bodyMedium,
                        color = StarlightWhite,
                    )
                }
            }
        }

        if (customArt != null && spell.description.isNotBlank()) {
            Text(
                text = spell.description,
                style = MaterialTheme.typography.bodyMedium,
                color = StarlightWhite,
            )
        }

        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            StatChip("Pip Cost", "${spell.pipCost}", BurnishedGold)
            StatChip("Accuracy", "${spell.accuracy}%", if (spell.accuracy >= 85) HealGreen else FizzleAmber)
            StatChip("Effect", spell.statSummary(), spell.school.glowColor)
            StatChip("Target", targetLabel, AstralCyan)
            if (spell.dotPerTurn > 0 && spell.durationTurns > 0) {
                StatChip("Over Time", "${spell.dotPerTurn}/t × ${spell.durationTurns}t", DamageRed)
            }
            if (spell.bonusHeal > 0) {
                StatChip("Bonus Heal", "+${spell.bonusHeal} HP", HealGreen)
            }
            if (matchup != MatchupKind.NEUTRAL) {
                StatChip(
                    label = "Matchup",
                    value = when (matchup) {
                        MatchupKind.BOOST -> "+25% Boost"
                        MatchupKind.WEAK -> "-15% Weak"
                        MatchupKind.RESIST -> "-15% Resist"
                        MatchupKind.NEUTRAL -> "Neutral"
                    },
                    color = if (matchup == MatchupKind.BOOST) HealGreen else FizzleAmber,
                )
            }
        }

        if (powerPipBonus) {
            Surface(
                shape = RoundedCornerShape(10.dp),
                color = BurnishedGold.copy(alpha = 0.12f),
                border = BorderStroke(1.dp, BurnishedGold.copy(alpha = 0.45f)),
            ) {
                Text(
                    text = "Power Pip Synergy: Your golden ★ Power Pips count as 2 pips for ${spell.school.displayName} spells.",
                    style = MaterialTheme.typography.bodySmall,
                    color = BurnishedGold,
                    modifier = Modifier.padding(10.dp),
                )
            }
        }

        Surface(
            shape = RoundedCornerShape(12.dp),
            color = VelvetSurfaceVariant,
            border = BorderStroke(1.dp, ArcaneOutline),
            modifier = Modifier.fillMaxWidth(),
        ) {
            Column(modifier = Modifier.padding(11.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = "School Reaction & Synergy",
                    style = MaterialTheme.typography.labelLarge,
                    color = spell.school.glowColor,
                )
                Text(
                    text = reactionHintFor(spell.school),
                    style = MaterialTheme.typography.bodySmall,
                    color = MistLavender,
                )
            }
        }

        if ((upgrade != null && (upgrade.rank > 0 || upgrade.perk != CardPerk.NONE)) || spell.upgradeRank > 0 || spell.perk != CardPerk.NONE) {
            val rank = upgrade?.rank ?: spell.upgradeRank
            val perk = upgrade?.perk ?: spell.perk
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = HealGreen.copy(alpha = 0.12f),
                border = BorderStroke(1.dp, HealGreen.copy(alpha = 0.45f)),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(modifier = Modifier.padding(11.dp), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                    Text(
                        text = "Enhancement: Rank $rank ${if (rank > 0) spell.rankStars else ""}",
                        style = MaterialTheme.typography.labelLarge,
                        color = BurnishedGold,
                    )
                    if (perk != CardPerk.NONE) {
                        Text(
                            text = "Perk — ${perk.displayName}: ${perk.description}",
                            style = MaterialTheme.typography.bodySmall,
                            color = HealGreen,
                        )
                    }
                }
            }
        }

        if (masteryState != null) {
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = spell.school.containerColor,
                border = BorderStroke(1.dp, spell.school.primaryColor.copy(alpha = 0.5f)),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(modifier = Modifier.padding(11.dp), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                    Text(
                        text = "${masteryState.school.displayName} Mastery Rank ${masteryState.rank} (${masteryState.title})",
                        style = MaterialTheme.typography.labelLarge,
                        color = spell.school.glowColor,
                    )
                    Text(
                        text = masteryState.unlockedPerks.joinToString(" • ")
                            .ifBlank { masteryState.nextPerk ?: "Keep casting to earn mastery ranks." },
                        style = MaterialTheme.typography.bodySmall,
                        color = MistLavender,
                    )
                }
            }
        }

        Button(
            onClick = onDismiss,
            colors = ButtonDefaults.buttonColors(containerColor = BurnishedGold, contentColor = ObsidianNight),
            modifier = Modifier.fillMaxWidth(),
        ) {
            Text("Done")
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun EnemyDetailDialog(
    enemy: CombatantState,
    playerSchool: School,
    onDismiss: () -> Unit,
) {
    val matchup = CombatTriangle.matchup(playerSchool.toSpellSchool(), enemy.school)
    val gifAsset = CustomArtRegistry.animatedGifForPortrait(enemy.portraitRes)
    val deckSpells = enemy.deckIds.distinct().mapNotNull(SpellCatalog::findById)

    InspectorDialogFrame(
        title = enemy.name,
        subtitle = buildString {
            if (enemy.title.isNotBlank()) append("${enemy.title} • ")
            append(enemy.school.displayName)
        },
        accentColor = enemy.school.primaryColor,
        onDismiss = onDismiss,
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                modifier = Modifier
                    .size(92.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(enemy.school.containerColor)
                    .border(1.5.dp, enemy.school.primaryColor, RoundedCornerShape(14.dp)),
                contentAlignment = Alignment.Center,
            ) {
                if (enemy.portraitRes != null) {
                    AnimatedSpriteView(
                        assetGifPath = gifAsset,
                        fallbackRes = enemy.portraitRes,
                        contentDescription = enemy.name,
                        scaleType = ImageView.ScaleType.CENTER_CROP,
                        modifier = Modifier.fillMaxWidth().fillMaxHeight(),
                    )
                } else {
                    SchoolEmblemCircle(school = enemy.school, size = 60.dp)
                }
            }
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                HpBarMeter(hp = enemy.hp, maxHp = enemy.maxHp, accentColor = enemy.school.primaryColor)
                PipRow(regularPips = enemy.regularPips, powerPips = enemy.powerPips)
                Surface(
                    shape = RoundedCornerShape(50),
                    color = when (matchup) {
                        MatchupKind.BOOST -> HealGreen.copy(alpha = 0.2f)
                        MatchupKind.WEAK, MatchupKind.RESIST -> FizzleAmber.copy(alpha = 0.2f)
                        MatchupKind.NEUTRAL -> ArcaneOutline.copy(alpha = 0.35f)
                    },
                ) {
                    Text(
                        text = when (matchup) {
                            MatchupKind.BOOST -> "Your ${playerSchool.displayName} BOOSTS +25%"
                            MatchupKind.WEAK -> "Your school is WEAK (-15%)"
                            MatchupKind.RESIST -> "Resists your school (-15%)"
                            MatchupKind.NEUTRAL -> "Neutral matchup vs your school"
                        },
                        style = MaterialTheme.typography.labelSmall,
                        color = when (matchup) {
                            MatchupKind.BOOST -> HealGreen
                            MatchupKind.WEAK, MatchupKind.RESIST -> FizzleAmber
                            MatchupKind.NEUTRAL -> StarlightWhite
                        },
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                    )
                }
            }
        }

        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            StatChip("Health", "${enemy.hp}/${enemy.maxHp}", HealGreen)
            StatChip("Damage Scale", "${(enemy.damageScale * 100).toInt()}%", enemy.school.glowColor)
            StatChip("Pips", "${enemy.regularPips}+${enemy.powerPips}★", BurnishedGold)
            StatChip("Weak To", School.entries.firstOrNull { CombatTriangle.matchup(it.toSpellSchool(), enemy.school) == MatchupKind.BOOST }?.displayName ?: "None", AstralCyan)
        }

        if (enemy.effects.isNotEmpty()) {
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = VelvetSurfaceVariant,
                border = BorderStroke(1.dp, ArcaneOutline),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(modifier = Modifier.padding(11.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text("Active Status Effects", style = MaterialTheme.typography.labelLarge, color = BurnishedGold)
                    enemy.effects.forEach { effect ->
                        Text(
                            text = "• ${describeEffect(effect)}",
                            style = MaterialTheme.typography.bodySmall,
                            color = StarlightWhite,
                        )
                    }
                }
            }
        }

        if (deckSpells.isNotEmpty()) {
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = VelvetSurfaceVariant,
                border = BorderStroke(1.dp, ArcaneOutline),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(modifier = Modifier.padding(11.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text("Known Spell Arsenal", style = MaterialTheme.typography.labelLarge, color = enemy.school.glowColor)
                    deckSpells.forEach { spell ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(
                                text = "${spell.name} (${spell.pipCost} pip)",
                                style = MaterialTheme.typography.bodySmall,
                                color = StarlightWhite,
                                modifier = Modifier.weight(1f),
                            )
                            Text(
                                text = "${spell.statSummary()} • ${spell.accuracy}%",
                                style = MaterialTheme.typography.labelSmall,
                                color = MistLavender,
                            )
                        }
                    }
                }
            }
        }

        Button(
            onClick = onDismiss,
            colors = ButtonDefaults.buttonColors(containerColor = BurnishedGold, contentColor = ObsidianNight),
            modifier = Modifier.fillMaxWidth(),
        ) {
            Text("Close")
        }
    }
}

private fun describeEffect(effect: HangingEffect): String = when (effect.kind) {
    EffectKind.BLADE -> "Blade (${effect.shortLabel()}): Boosts next outgoing ${effect.school.displayName} attack by +${effect.value}%."
    EffectKind.TRAP -> "Trap (${effect.shortLabel()}): Next incoming ${effect.school.displayName} attack deals +${effect.value}% damage."
    EffectKind.SHIELD -> "Ward (${effect.shortLabel()}): Reduces next incoming ${effect.school.displayName} attack by ${effect.value}%."
    EffectKind.DOT -> "Damage Over Time (${effect.shortLabel()}): Deals ${effect.value} ${effect.school.displayName} damage each turn for ${effect.turnsRemaining} more turn(s)."
    EffectKind.HOT -> "Heal Over Time (${effect.shortLabel()}): Restores ${effect.value} HP each turn for ${effect.turnsRemaining} more turn(s)."
    EffectKind.PRIME -> when (effect.school) {
        SpellSchool.PYROMANCY -> "BURNING (${effect.turnsRemaining}t): Weak to Cryo (SHATTER) & Electro (OVERLOAD)."
        SpellSchool.CRYOMANCY -> "CHILLED (${effect.turnsRemaining}t): Weak to Pyro (MELT) & Electro (SUPERCONDUCT)."
        SpellSchool.ELECTROMANCY -> "CHARGED (${effect.turnsRemaining}t): Combos with Chrono (TIME ECHO) & Arcane (EQUILIBRIUM)."
        SpellSchool.CHRONOMANCY -> "ECHOED (${effect.turnsRemaining}t): Ready to loop temporal energy & bonus pips."
        SpellSchool.MYTHOMANCY -> "MARKED (${effect.turnsRemaining}t): Weak to Necro (BLIGHT) & Myth follow-ups."
        SpellSchool.NECROMANCY -> "CURSED (${effect.turnsRemaining}t): Amplifies Pyro (SOUL REND) & Life (PURIFY)."
        SpellSchool.ARCANE -> "SEALED (${effect.turnsRemaining}t): Vulnerable to EQUILIBRIUM balance strikes."
    }
}

@Composable
fun StatusEffectsDetailDialog(
    ownerName: String,
    effects: List<HangingEffect>,
    onDismiss: () -> Unit,
) {
    InspectorDialogFrame(
        title = "$ownerName — Status Effects",
        subtitle = if (effects.isEmpty()) "No active charms, wards, or primes" else "${effects.size} active effect(s)",
        accentColor = AstralCyan,
        onDismiss = onDismiss,
    ) {
        if (effects.isEmpty()) {
            Text(
                text = "Cast Blades, Shields, Traps, DoTs, HoTs, or elemental attacks to apply hanging effects that chain reactions.",
                style = MaterialTheme.typography.bodyMedium,
                color = MistLavender,
            )
        } else {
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
                    EffectKind.PRIME -> Icons.Filled.AutoAwesome
                }
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = color.copy(alpha = 0.12f),
                    border = BorderStroke(1.dp, color.copy(alpha = 0.5f)),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Row(
                        modifier = Modifier.padding(10.dp),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Icon(imageVector = icon, contentDescription = effect.kind.name, tint = color, modifier = Modifier.size(20.dp))
                        Text(
                            text = describeEffect(effect),
                            style = MaterialTheme.typography.bodySmall,
                            color = StarlightWhite,
                            modifier = Modifier.weight(1f),
                        )
                    }
                }
            }
        }
        Button(
            onClick = onDismiss,
            colors = ButtonDefaults.buttonColors(containerColor = BurnishedGold, contentColor = ObsidianNight),
            modifier = Modifier.fillMaxWidth(),
        ) {
            Text("Close")
        }
    }
}

@Composable
private fun PetStatBar(label: String, value: Int, maxValue: Int = 15, color: Color) {
    val fraction = (value.toFloat() / maxValue.toFloat()).coerceIn(0f, 1f)
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = MistLavender,
            modifier = Modifier.width(74.dp),
        )
        Box(
            modifier = Modifier
                .weight(1f)
                .height(8.dp)
                .clip(RoundedCornerShape(50))
                .background(HealthTrack),
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth(fraction)
                    .fillMaxHeight()
                    .clip(RoundedCornerShape(50))
                    .background(color),
            )
        }
        Text(
            text = value.toString(),
            style = MaterialTheme.typography.labelSmall,
            color = StarlightWhite,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.width(22.dp),
            textAlign = TextAlign.End,
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun PetDetailDialog(
    pet: PetDef,
    isOwned: Boolean,
    isEquipped: Boolean,
    canAfford: Boolean,
    onBuy: (() -> Unit)? = null,
    onEquip: (() -> Unit)? = null,
    onUnequip: (() -> Unit)? = null,
    onDismiss: () -> Unit,
) {
    InspectorDialogFrame(
        title = pet.name,
        subtitle = "${pet.rarity} • ${pet.typeLabel} • ${pet.school.displayName}",
        accentColor = pet.school.primaryColor,
        onDismiss = onDismiss,
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                modifier = Modifier
                    .size(104.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(pet.school.containerColor)
                    .border(1.5.dp, pet.school.primaryColor, RoundedCornerShape(16.dp)),
                contentAlignment = Alignment.Center,
            ) {
                AnimatedSpriteView(
                    assetGifPath = pet.animatedGifAsset,
                    fallbackRes = pet.portraitRes,
                    contentDescription = pet.name,
                    scaleType = ImageView.ScaleType.FIT_CENTER,
                    modifier = Modifier.fillMaxWidth().fillMaxHeight().padding(4.dp),
                )
            }
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                    text = pet.lore,
                    style = MaterialTheme.typography.bodySmall,
                    color = MistLavender,
                )
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(5.dp),
                    verticalArrangement = Arrangement.spacedBy(5.dp),
                ) {
                    pet.magicStats.toStatChips().forEach { chip ->
                        Surface(
                            shape = RoundedCornerShape(6.dp),
                            color = pet.school.primaryColor.copy(alpha = 0.2f),
                        ) {
                            Text(
                                text = chip,
                                style = MaterialTheme.typography.labelSmall,
                                color = StarlightWhite,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                            )
                        }
                    }
                }
            }
        }

        Surface(
            shape = RoundedCornerShape(12.dp),
            color = VelvetSurfaceVariant,
            border = BorderStroke(1.dp, ArcaneOutline),
            modifier = Modifier.fillMaxWidth(),
        ) {
            Column(modifier = Modifier.padding(11.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text("Core Pet Magic Stats", style = MaterialTheme.typography.labelLarge, color = BurnishedGold)
                PetStatBar("Power", pet.magicStats.power, color = DamageRed)
                PetStatBar("Guard", pet.magicStats.guard, color = ShieldBlue)
                PetStatBar("Focus", pet.magicStats.focus, color = HealGreen)
                PetStatBar("Pip Synergy", pet.magicStats.pipSynergy, color = BurnishedGold)
            }
        }

        Surface(
            shape = RoundedCornerShape(12.dp),
            color = BurnishedGold.copy(alpha = 0.12f),
            border = BorderStroke(1.dp, BurnishedGold.copy(alpha = 0.55f)),
            modifier = Modifier.fillMaxWidth(),
        ) {
            Column(modifier = Modifier.padding(11.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Icon(Icons.Filled.Bolt, contentDescription = null, tint = BurnishedGold, modifier = Modifier.size(16.dp))
                    Text(
                        text = "${pet.activeAbility.name} • Uses ${pet.activeAbility.pipCost} Player Pip(s)",
                        style = MaterialTheme.typography.labelLarge,
                        color = BurnishedGold,
                    )
                }
                Text(
                    text = pet.activeAbility.effectSummary,
                    style = MaterialTheme.typography.bodySmall,
                    color = StarlightWhite,
                )
                Text(
                    text = "100% Accuracy (Never fizzles) • ${pet.activeAbility.cooldownRounds} round cooldown after use.",
                    style = MaterialTheme.typography.labelSmall,
                    color = HealGreen,
                )
            }
        }

        val bonusSpells = pet.grantedSpells()
        if (bonusSpells.isNotEmpty()) {
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = VelvetSurfaceVariant,
                border = BorderStroke(1.dp, ArcaneOutline),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(modifier = Modifier.padding(11.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        Icon(Icons.Filled.Pets, contentDescription = null, tint = AstralCyan, modifier = Modifier.size(15.dp))
                        Text("Bonus Deck Spell Card(s)", style = MaterialTheme.typography.labelLarge, color = AstralCyan)
                    }
                    bonusSpells.forEach { spell ->
                        Text(
                            text = "${spell.name} (${spell.pipCost} pip • ${spell.accuracy}% acc): ${spell.statSummary()}",
                            style = MaterialTheme.typography.bodySmall,
                            color = StarlightWhite,
                        )
                        Text(
                            text = spell.description,
                            style = MaterialTheme.typography.labelSmall,
                            color = MistLavender,
                        )
                    }
                }
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            when {
                isEquipped && onUnequip != null -> {
                    OutlinedButton(
                        onClick = {
                            onUnequip()
                            onDismiss()
                        },
                        modifier = Modifier.weight(1f),
                    ) {
                        Text("Rest Pet", color = MistLavender)
                    }
                }
                isOwned && onEquip != null -> {
                    Button(
                        onClick = {
                            onEquip()
                            onDismiss()
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = HealGreen, contentColor = ObsidianNight),
                        modifier = Modifier.weight(1f),
                    ) {
                        Text("Equip Pet")
                    }
                }
                !isOwned && onBuy != null -> {
                    Button(
                        onClick = {
                            onBuy()
                            onDismiss()
                        },
                        enabled = canAfford,
                        colors = ButtonDefaults.buttonColors(containerColor = BurnishedGold, contentColor = ObsidianNight),
                        modifier = Modifier.weight(1f),
                    ) {
                        Text(if (canAfford) "Adopt (${pet.pricePetShards} Shards)" else "Need ${pet.pricePetShards} Shards")
                    }
                }
            }
            OutlinedButton(
                onClick = onDismiss,
                modifier = if (onBuy == null && onEquip == null && onUnequip == null) Modifier.fillMaxWidth() else Modifier.weight(0.6f),
            ) {
                Text("Close", color = StarlightWhite)
            }
        }
    }
}

private data class ShowcaseEntry(
    val title: String,
    val role: String,
    val gifAsset: String,
    val fallbackRes: Int,
)

@Composable
fun CustomAssetsShowcaseDialog(
    onDismiss: () -> Unit,
) {
    val entries = listOf(
        ShowcaseEntry("Hollow Queen", "Stage VI & Crypt Boss", "sprites/anim_boss_hollow_queen.gif", R.drawable.img_boss_hollow_queen),
        ShowcaseEntry("Spore Guardian", "Stage IV & Life Enemy", "sprites/anim_enemy_spore_guardian.gif", R.drawable.img_enemy_spore_guardian),
        ShowcaseEntry("Goggled Octo-Pet", "Electromancy Pet", "sprites/anim_pet_octo.gif", R.drawable.img_pet_octo),
        ShowcaseEntry("Stitched Winged Doll", "Mythomancy Pet", "sprites/anim_pet_winged_doll.gif", R.drawable.img_pet_winged_doll),
        ShowcaseEntry("Cheshire Web-Cat", "Necromancy Pet", "sprites/anim_pet_cheshire_cat.gif", R.drawable.img_pet_cheshire_cat),
        ShowcaseEntry("Rising Phoenix", "Mythic Pet & Spell", "sprites/anim_spell_phoenix.gif", R.drawable.img_spell_phoenix),
        ShowcaseEntry("All-Seeing Eye", "Arcane Pet & Summon", "sprites/anim_spell_all_seeing_eye.gif", R.drawable.img_spell_all_seeing_eye),
    )

    InspectorDialogFrame(
        title = "Custom Models & Animated Sprites",
        subtitle = "Integrated from your uploaded artwork & GIF",
        accentColor = BurnishedGold,
        onDismiss = onDismiss,
    ) {
        Text(
            text = "Animated Reference Showcase",
            style = MaterialTheme.typography.labelLarge,
            color = BurnishedGold,
        )
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(16f / 9f)
                .clip(RoundedCornerShape(12.dp))
                .background(ObsidianNight)
                .border(1.dp, BurnishedGold.copy(alpha = 0.55f), RoundedCornerShape(12.dp)),
        ) {
            AnimatedSpriteView(
                assetGifPath = "sprites/showcase_sheet.gif",
                fallbackRes = R.drawable.img_custom_assets_sheet,
                contentDescription = "Animated custom game assets showcase",
                scaleType = ImageView.ScaleType.FIT_CENTER,
                modifier = Modifier.fillMaxWidth().fillMaxHeight(),
            )
        }

        Text(
            text = "Still Reference Blueprint",
            style = MaterialTheme.typography.labelLarge,
            color = AstralCyan,
        )
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(16f / 9f)
                .clip(RoundedCornerShape(12.dp))
                .background(ObsidianNight)
                .border(1.dp, ArcaneOutline, RoundedCornerShape(12.dp)),
        ) {
            AsyncDrawableImage(
                resId = R.drawable.img_custom_assets_sheet,
                contentDescription = "Custom assets reference sheet",
                contentScale = ContentScale.Fit,
                modifier = Modifier.fillMaxWidth().fillMaxHeight(),
            )
        }

        Text(
            text = "In-Game Live Animated Sprites",
            style = MaterialTheme.typography.labelLarge,
            color = HealGreen,
        )
        entries.chunked(2).forEach { pair ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                pair.forEach { entry ->
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = VelvetSurfaceVariant,
                        border = BorderStroke(1.dp, ArcaneOutline),
                        modifier = Modifier.weight(1f),
                    ) {
                        Column(
                            modifier = Modifier.padding(8.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(4.dp),
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(84.dp)
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(ObsidianNight),
                                contentAlignment = Alignment.Center,
                            ) {
                                AnimatedSpriteView(
                                    assetGifPath = entry.gifAsset,
                                    fallbackRes = entry.fallbackRes,
                                    contentDescription = entry.title,
                                    scaleType = ImageView.ScaleType.FIT_CENTER,
                                    modifier = Modifier.fillMaxWidth().fillMaxHeight().padding(2.dp),
                                )
                            }
                            Text(
                                text = entry.title,
                                style = MaterialTheme.typography.labelMedium,
                                color = StarlightWhite,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                            Text(
                                text = entry.role,
                                style = MaterialTheme.typography.labelSmall,
                                color = DimRuneGray,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                    }
                }
                if (pair.size == 1) {
                    Spacer(Modifier.weight(1f))
                }
            }
        }

        Button(
            onClick = onDismiss,
            colors = ButtonDefaults.buttonColors(containerColor = BurnishedGold, contentColor = ObsidianNight),
            modifier = Modifier.fillMaxWidth(),
        ) {
            Text("Close Gallery")
        }
    }
}
