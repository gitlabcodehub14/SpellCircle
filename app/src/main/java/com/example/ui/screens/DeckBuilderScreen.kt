package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AutoFixHigh
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.Save
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.game.SpellCard
import com.example.game.SpellCatalog
import com.example.game.SpellSchool
import com.example.game.WizardProfile
import com.example.ui.components.spellSchoolIcon
import com.example.ui.theme.ArcaneOutline
import com.example.ui.theme.BurnishedGold
import com.example.ui.theme.HealGreen
import com.example.ui.theme.MistLavender
import com.example.ui.theme.ObsidianNight
import com.example.ui.theme.StarlightWhite
import com.example.ui.theme.TwilightSurface

@Composable
fun DeckBuilderScreen(
    profile: WizardProfile,
    isBusy: Boolean,
    onSaveDeck: (List<String>) -> Unit,
    modifier: Modifier = Modifier,
) {
    var draftIds by remember(profile.deckCardIds) { mutableStateOf(profile.deckCardIds) }
    var filterSchool by remember { mutableStateOf<SpellSchool?>(null) }

    LaunchedEffect(profile.userId) {
        draftIds = profile.deckCardIds
    }

    val countById = remember(draftIds) { draftIds.groupingBy { it }.eachCount() }
    val filteredSpells = remember(filterSchool) {
        if (filterSchool == null) SpellCatalog.allSpells
        else SpellCatalog.allSpells.filter { it.school == filterSchool }
    }
    val isValidSize = draftIds.size in SpellCatalog.MIN_DECK_SIZE..SpellCatalog.MAX_DECK_SIZE
    val hasChanges = draftIds != profile.deckCardIds
    val unlockedCount = remember(profile.level) {
        SpellCatalog.allSpells.count { SpellCatalog.isUnlocked(it, profile.level) }
    }
    val nextUnlocks = remember(profile.level) { SpellCatalog.nextUnlocks(profile.level) }
    val levelProgress = (profile.xp % WizardProfile.XP_PER_LEVEL).toFloat() /
        WizardProfile.XP_PER_LEVEL.toFloat()

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(ObsidianNight),
        contentAlignment = Alignment.TopCenter,
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 720.dp),
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 14.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column {
                        Text(
                            text = "Spell Deck",
                            style = MaterialTheme.typography.displayMedium,
                            color = BurnishedGold,
                        )
                        Text(
                            text = "${profile.parsedSchool.displayName} • ${profile.parsedSchool.powerPipChance}% Power Pip",
                            style = MaterialTheme.typography.bodySmall,
                            color = MistLavender,
                        )
                    }
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = if (isValidSize) TwilightSurface else MaterialTheme.colorScheme.errorContainer,
                        border = BorderStroke(1.dp, if (isValidSize) BurnishedGold else MaterialTheme.colorScheme.error),
                    ) {
                        Text(
                            text = "${draftIds.size} / ${SpellCatalog.MAX_DECK_SIZE}",
                            style = MaterialTheme.typography.titleMedium,
                            color = if (isValidSize) BurnishedGold else MaterialTheme.colorScheme.onErrorContainer,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                        )
                    }
                }

                LinearProgressIndicator(
                    progress = { (draftIds.size.toFloat() / SpellCatalog.MAX_DECK_SIZE.toFloat()).coerceIn(0f, 1f) },
                    color = if (isValidSize) BurnishedGold else MaterialTheme.colorScheme.error,
                    trackColor = TwilightSurface,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(6.dp)
                        .clip(RoundedCornerShape(50)),
                )

                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = TwilightSurface,
                    border = BorderStroke(1.dp, BurnishedGold.copy(alpha = 0.55f)),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        Text(
                            text = "Level ${profile.level} • $unlockedCount / ${SpellCatalog.allSpells.size} cards unlocked",
                            style = MaterialTheme.typography.labelLarge,
                            color = BurnishedGold,
                        )
                        LinearProgressIndicator(
                            progress = { levelProgress },
                            color = BurnishedGold,
                            trackColor = ObsidianNight,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(4.dp)
                                .clip(RoundedCornerShape(50)),
                        )
                        Text(
                            text = "${profile.xp % WizardProfile.XP_PER_LEVEL} / ${WizardProfile.XP_PER_LEVEL} XP this level",
                            style = MaterialTheme.typography.labelSmall,
                            color = MistLavender,
                        )
                        if (nextUnlocks != null) {
                            val (unlockLevel, spells) = nextUnlocks
                            Text(
                                text = "Next at level $unlockLevel: ${spells.joinToString { it.name }}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MistLavender,
                                maxLines = 2,
                            )
                        } else {
                            Text(
                                text = "You have unlocked every card!",
                                style = MaterialTheme.typography.bodySmall,
                                color = HealGreen,
                            )
                        }
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    OutlinedButton(
                        onClick = { draftIds = SpellCatalog.defaultDeckFor(profile.parsedSchool) },
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, ArcaneOutline),
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("auto_fill_deck_button"),
                    ) {
                        Icon(Icons.Filled.AutoFixHigh, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text(stringResource(R.string.auto_fill_deck))
                    }
                    Button(
                        onClick = { onSaveDeck(draftIds) },
                        enabled = isValidSize && hasChanges && !isBusy,
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = BurnishedGold,
                            contentColor = ObsidianNight,
                        ),
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("save_deck_button"),
                    ) {
                        Icon(Icons.Filled.Save, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text(stringResource(R.string.save_deck))
                    }
                }

                // School Filter Row
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    SchoolFilterChip(
                        label = "All",
                        selected = filterSchool == null,
                        accent = BurnishedGold,
                        onClick = { filterSchool = null },
                    )
                    SpellSchool.entries.forEach { school ->
                        SchoolFilterChip(
                            label = school.displayName,
                            selected = filterSchool == school,
                            accent = school.primaryColor,
                            onClick = { filterSchool = if (filterSchool == school) null else school },
                        )
                    }
                }
            }

            LazyColumn(
                modifier = Modifier.weight(1f),
                contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 20.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                items(filteredSpells, key = { it.id }) { spell ->
                    val copies = countById[spell.id] ?: 0
                    val isUnlocked = SpellCatalog.isUnlocked(spell, profile.level)
                    DeckSpellRow(
                        spell = spell,
                        copies = copies,
                        isUnlocked = isUnlocked,
                        canAdd = isUnlocked &&
                            copies < SpellCatalog.MAX_COPIES_PER_CARD &&
                            draftIds.size < SpellCatalog.MAX_DECK_SIZE,
                        canRemove = copies > 0,
                        onAdd = { draftIds = draftIds + spell.id },
                        onRemove = {
                            val idx = draftIds.indexOfLast { it == spell.id }
                            if (idx >= 0) draftIds = draftIds.toMutableList().apply { removeAt(idx) }
                        },
                    )
                }
            }
        }
    }
}

@Composable
private fun SchoolFilterChip(
    label: String,
    selected: Boolean,
    accent: androidx.compose.ui.graphics.Color,
    onClick: () -> Unit,
) {
    Surface(
        shape = RoundedCornerShape(50),
        color = if (selected) accent.copy(alpha = 0.24f) else TwilightSurface,
        border = BorderStroke(1.dp, if (selected) accent else ArcaneOutline),
        modifier = Modifier
            .height(48.dp)
            .clickable(onClick = onClick),
    ) {
        Box(
            modifier = Modifier.padding(horizontal = 16.dp),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge,
                color = if (selected) accent else MistLavender,
            )
        }
    }
}

@Composable
private fun DeckSpellRow(
    spell: SpellCard,
    copies: Int,
    isUnlocked: Boolean,
    canAdd: Boolean,
    canRemove: Boolean,
    onAdd: () -> Unit,
    onRemove: () -> Unit,
) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = TwilightSurface,
        border = BorderStroke(
            width = if (copies > 0) 1.5.dp else 1.dp,
            color = if (copies > 0) spell.school.primaryColor.copy(alpha = 0.65f) else ArcaneOutline.copy(alpha = 0.6f),
        ),
        modifier = Modifier
            .fillMaxWidth()
            .alpha(if (isUnlocked) 1f else 0.68f),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 12.dp, top = 8.dp, bottom = 8.dp, end = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            // Pip & School Icon
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(CircleShape)
                    .background(spell.school.containerColor),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = spellSchoolIcon(spell.school),
                    contentDescription = spell.school.displayName,
                    tint = spell.school.glowColor,
                    modifier = Modifier.size(22.dp),
                )
            }
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Text(
                        text = spell.name,
                        style = MaterialTheme.typography.titleMedium,
                        color = StarlightWhite,
                    )
                    Surface(
                        shape = RoundedCornerShape(6.dp),
                        color = BurnishedGold.copy(alpha = 0.2f),
                    ) {
                        Text(
                            text = "${spell.pipCost} Pip",
                            style = MaterialTheme.typography.labelSmall,
                            color = BurnishedGold,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                        )
                    }
                }
                Text(
                    text = "${spell.statSummary()} • ${spell.accuracy}% acc",
                    style = MaterialTheme.typography.labelMedium,
                    color = if (spell.accuracy >= 85) HealGreen else spell.school.glowColor,
                )
                Text(
                    text = spell.description,
                    style = MaterialTheme.typography.bodySmall,
                    color = MistLavender,
                    maxLines = 1,
                )
                if (!isUnlocked) {
                    Text(
                        text = "Unlocks at level ${spell.unlockLevel}",
                        style = MaterialTheme.typography.labelSmall,
                        color = BurnishedGold,
                        maxLines = 1,
                    )
                }
            }
            IconButton(
                onClick = onRemove,
                enabled = canRemove,
                modifier = Modifier.testTag("deck_remove_${spell.id}"),
            ) {
                Icon(
                    imageVector = Icons.Filled.Remove,
                    contentDescription = "Remove ${spell.name}",
                    tint = if (canRemove) StarlightWhite else ArcaneOutline,
                )
            }
            Text(
                text = "$copies",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = if (copies > 0) BurnishedGold else MistLavender,
            )
            IconButton(
                onClick = onAdd,
                enabled = canAdd,
                modifier = Modifier.testTag("deck_add_${spell.id}"),
            ) {
                Icon(
                    imageVector = Icons.Filled.Add,
                    contentDescription = "Add ${spell.name}",
                    tint = if (canAdd) BurnishedGold else ArcaneOutline,
                )
            }
        }
    }
}
