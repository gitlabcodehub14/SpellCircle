package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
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
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.AutoFixHigh
import androidx.compose.material.icons.filled.Diamond
import androidx.compose.material.icons.filled.FilterList
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Pets
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.Save
import androidx.compose.material.icons.filled.Storefront
import androidx.compose.material.icons.filled.TipsAndUpdates
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.foundation.border
import com.example.R
import com.example.game.CardBackCatalog
import com.example.game.CardPerk
import com.example.game.CardUpgrade
import com.example.game.SpellCard
import com.example.game.SpellCatalog
import com.example.game.SpellCategory
import com.example.game.SpellSchool
import com.example.game.WizardProfile
import com.example.ui.components.CardBackTile
import com.example.ui.components.ShardBalancePill
import com.example.ui.components.SpellDetailDialog
import com.example.ui.components.spellSchoolIcon
import com.example.ui.theme.ArcaneOutline
import com.example.ui.theme.AstralCyan
import com.example.ui.theme.BurnishedGold
import com.example.ui.theme.ElevatedPlum
import com.example.ui.theme.HealGreen
import com.example.ui.theme.MistLavender
import com.example.ui.theme.ObsidianNight
import com.example.ui.theme.StarlightWhite
import com.example.ui.theme.TwilightSurface

private enum class DeckSortMode(val label: String) {
    DEFAULT("Default"),
    PIP_ASC("Pip ↑"),
    POWER_DESC("Power ↓"),
    ACC_DESC("Acc ↓"),
    NAME("Name"),
}

private enum class DeckMetaFilter(val label: String) {
    ALL("All"),
    IN_DECK("In Deck"),
    UPGRADED("Upgraded"),
    MASTERY_R2("Mastery R2+"),
}

@Composable
fun DeckBuilderScreen(
    profile: WizardProfile,
    isBusy: Boolean,
    onSaveDeck: (List<String>) -> Unit,
    onUpgradeCard: (String) -> Unit,
    onCraftPerk: (String, CardPerk) -> Unit,
    onOpenArmory: () -> Unit,
    onOpenPetGuild: () -> Unit = {},
    onEquipCardBack: (String) -> Unit = {},
    modifier: Modifier = Modifier,
) {
    var draftIds by remember(profile.deckCardIds) { mutableStateOf(profile.deckCardIds) }
    var filterSchool by remember { mutableStateOf<SpellSchool?>(null) }
    var aoeOnly by remember { mutableStateOf(false) }
    var showAdvancedFilters by remember { mutableStateOf(false) }
    var pipFilter by remember { mutableStateOf<Int?>(null) } // null=All, 5 means 5+
    var minAccuracy by remember { mutableStateOf<Int?>(null) }
    var categoryFilter by remember { mutableStateOf<SpellCategory?>(null) }
    var metaFilter by remember { mutableStateOf(DeckMetaFilter.ALL) }
    var sortMode by remember { mutableStateOf(DeckSortMode.DEFAULT) }
    var showReactionGuide by remember { mutableStateOf(false) }
    var forgeSpellId by remember { mutableStateOf<String?>(null) }
    var inspectedSpell by remember { mutableStateOf<SpellCard?>(null) }
    var showCardBacksDialog by remember { mutableStateOf(false) }

    LaunchedEffect(profile.userId) {
        draftIds = profile.deckCardIds
    }

    val upgradesMap = profile.parsedUpgrades
    val masteryRanks = profile.schoolMasteryRanks
    val countById = remember(draftIds) { draftIds.groupingBy { it }.eachCount() }
    val activeFilterCount = listOfNotNull(
        filterSchool,
        if (aoeOnly) 1 else null,
        pipFilter,
        minAccuracy,
        categoryFilter,
        if (metaFilter != DeckMetaFilter.ALL) 1 else null,
        if (sortMode != DeckSortMode.DEFAULT) 1 else null,
    ).size

    val filteredSpells = remember(
        filterSchool,
        aoeOnly,
        pipFilter,
        minAccuracy,
        categoryFilter,
        metaFilter,
        sortMode,
        upgradesMap,
        masteryRanks,
        countById,
    ) {
        val base = SpellCatalog.allSpells
            .map { CardUpgrade.applyTo(it, upgradesMap[it.id]) }
            .filter { card ->
                val matchSchool = filterSchool == null || card.school == filterSchool
                val matchAoe = !aoeOnly || card.isAoe
                val matchPip = when (val p = pipFilter) {
                    null -> true
                    5 -> card.pipCost >= 5
                    else -> card.pipCost == p
                }
                val matchAcc = minAccuracy == null || card.accuracy >= minAccuracy!!
                val matchCat = categoryFilter == null || card.category == categoryFilter
                val matchMeta = when (metaFilter) {
                    DeckMetaFilter.ALL -> true
                    DeckMetaFilter.IN_DECK -> (countById[card.id] ?: 0) > 0
                    DeckMetaFilter.UPGRADED -> card.upgradeRank > 0 || card.perk != CardPerk.NONE
                    DeckMetaFilter.MASTERY_R2 -> {
                        val s = card.school.toSchool()
                        (masteryRanks[s] ?: 0) >= 2
                    }
                }
                matchSchool && matchAoe && matchPip && matchAcc && matchCat && matchMeta
            }
        when (sortMode) {
            DeckSortMode.DEFAULT -> base
            DeckSortMode.PIP_ASC -> base.sortedWith(compareBy({ it.pipCost }, { it.name }))
            DeckSortMode.POWER_DESC -> base.sortedWith(compareByDescending<SpellCard> { it.power }.thenBy { it.pipCost })
            DeckSortMode.ACC_DESC -> base.sortedWith(compareByDescending<SpellCard> { it.accuracy }.thenByDescending { it.power })
            DeckSortMode.NAME -> base.sortedBy { it.name }
        }
    }
    val isValidSize = draftIds.size in SpellCatalog.MIN_DECK_SIZE..SpellCatalog.MAX_DECK_SIZE
    val hasChanges = draftIds != profile.deckCardIds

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
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Deck & Forge",
                            style = MaterialTheme.typography.displayMedium,
                            color = BurnishedGold,
                        )
                        val activeMastery = profile.masteryStateFor(profile.parsedSchool)
                        Text(
                            text = "${profile.parsedSchool.displayName} R${activeMastery.rank} ${activeMastery.title} • ${profile.parsedSchool.powerPipChance}% Pip • +${profile.parsedSchool.bonusCritChance}% Crit",
                            style = MaterialTheme.typography.bodySmall,
                            color = MistLavender,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                    Column(horizontalAlignment = Alignment.End, verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        ShardBalancePill(shards = profile.shards)
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = if (isValidSize) TwilightSurface else MaterialTheme.colorScheme.errorContainer,
                            border = BorderStroke(1.dp, if (isValidSize) BurnishedGold else MaterialTheme.colorScheme.error),
                        ) {
                            Text(
                                text = "${draftIds.size} / ${SpellCatalog.MAX_DECK_SIZE}",
                                style = MaterialTheme.typography.labelMedium,
                                color = if (isValidSize) BurnishedGold else MaterialTheme.colorScheme.onErrorContainer,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 3.dp),
                            )
                        }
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

                val gearCards = remember(profile) { profile.gearGrantedSpells() }
                val petCardCount = remember(profile) { profile.petGrantedSpells().size }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = TwilightSurface,
                        border = BorderStroke(1.dp, BurnishedGold.copy(alpha = 0.5f)),
                        modifier = Modifier
                            .weight(1f)
                            .clickable(onClick = onOpenArmory)
                            .testTag("deck_open_armory_button"),
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Storefront,
                                contentDescription = "Open Shop & Armory",
                                tint = BurnishedGold,
                                modifier = Modifier.size(16.dp),
                            )
                            Text(
                                text = if (gearCards.isEmpty()) "Armory" else "Armory (+${gearCards.size})",
                                style = MaterialTheme.typography.labelMedium,
                                color = BurnishedGold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                    }
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = TwilightSurface,
                        border = BorderStroke(1.dp, AstralCyan.copy(alpha = 0.55f)),
                        modifier = Modifier
                            .weight(1f)
                            .clickable(onClick = onOpenPetGuild)
                            .testTag("deck_open_pet_guild_button"),
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Pets,
                                contentDescription = "Open Pet Guild",
                                tint = AstralCyan,
                                modifier = Modifier.size(16.dp),
                            )
                            Text(
                                text = if (petCardCount > 0) "Pets (+$petCardCount)" else "Pets",
                                style = MaterialTheme.typography.labelMedium,
                                color = AstralCyan,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                    }
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = TwilightSurface,
                        border = BorderStroke(1.dp, profile.equippedCardBack().foilColor.copy(alpha = 0.7f)),
                        modifier = Modifier
                            .weight(1f)
                            .clickable { showCardBacksDialog = true }
                            .testTag("deck_open_card_backs_button"),
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            CardBackTile(
                                cardBack = profile.equippedCardBack(),
                                modifier = Modifier.width(18.dp),
                                cornerRadius = 3.dp,
                            )
                            Text(
                                text = "Backs",
                                style = MaterialTheme.typography.labelMedium,
                                color = profile.equippedCardBack().foilColor,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                    }
                }

                // Compact Reactions Guide Toggle
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = TwilightSurface,
                    border = BorderStroke(1.dp, ArcaneOutline.copy(alpha = 0.7f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { showReactionGuide = !showReactionGuide }
                        .testTag("toggle_reactions_guide"),
                ) {
                    Column(modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            Icon(
                                imageVector = Icons.Filled.TipsAndUpdates,
                                contentDescription = null,
                                tint = BurnishedGold,
                                modifier = Modifier.size(16.dp),
                            )
                            Text(
                                text = if (showReactionGuide) "Hide Combat Wheel & Reactions" else "7-School Combat Wheel & Reactions",
                                style = MaterialTheme.typography.labelMedium,
                                color = BurnishedGold,
                            )
                        }
                        AnimatedVisibility(visible = showReactionGuide) {
                            Column(
                                modifier = Modifier.padding(top = 6.dp),
                                verticalArrangement = Arrangement.spacedBy(3.dp),
                            ) {
                                Text("Elemental Triad: Pyro → Cryo → Electro → Pyro (+25% / -15%)", style = MaterialTheme.typography.bodySmall, color = BurnishedGold)
                                Text("Spiritual Triad: Chrono → Necro → Myth → Chrono (+25% / -15%)", style = MaterialTheme.typography.bodySmall, color = BurnishedGold)
                                Text("Arcane (Balance): Neutral (1.0×) vs every school — universal buffs!", style = MaterialTheme.typography.bodySmall, color = HealGreen)
                                Text("Pyro+Cryo MELT • Cryo+Pyro SHATTER • Electro+Cryo SUPERCONDUCT • Pyro+Electro OVERLOAD", style = MaterialTheme.typography.bodySmall, color = StarlightWhite)
                                Text("Chrono+Necro PURIFY • Necro+Myth SOUL REND • Myth+Chrono SHATTERED WILL", style = MaterialTheme.typography.bodySmall, color = StarlightWhite)
                                Text("Necro+Prime BLIGHT • Myth+Prime STUN QUAKE • Chrono+Prime TIME ECHO • Arcane+Prime EQUILIBRIUM", style = MaterialTheme.typography.bodySmall, color = MistLavender)
                                Text("Tip: Tap the sparkle icon on any card to upgrade its rank or forge a perk.", style = MaterialTheme.typography.bodySmall, color = HealGreen)
                            }
                        }
                    }
                }

                // School & AOE Filter Row
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    SchoolFilterChip(
                        label = "All",
                        selected = filterSchool == null && !aoeOnly,
                        accent = BurnishedGold,
                        onClick = {
                            filterSchool = null
                            aoeOnly = false
                        },
                    )
                    SchoolFilterChip(
                        label = "AOE",
                        selected = aoeOnly,
                        accent = BurnishedGold,
                        onClick = { aoeOnly = !aoeOnly },
                    )
                    SpellSchool.entries.forEach { school ->
                        SchoolFilterChip(
                            label = school.shortName,
                            selected = filterSchool == school,
                            accent = school.primaryColor,
                            onClick = { filterSchool = if (filterSchool == school) null else school },
                        )
                    }
                }

                // Advanced Filters Bar (Pip Cost, Accuracy, Category, Mastery, Sort)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = if (showAdvancedFilters || activeFilterCount > 0) AstralCyan.copy(alpha = 0.18f) else TwilightSurface,
                        border = BorderStroke(1.dp, if (showAdvancedFilters || activeFilterCount > 0) AstralCyan else ArcaneOutline),
                        modifier = Modifier
                            .height(48.dp)
                            .clickable { showAdvancedFilters = !showAdvancedFilters }
                            .testTag("toggle_advanced_filters"),
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            Icon(
                                imageVector = Icons.Filled.FilterList,
                                contentDescription = "Advanced Filters",
                                tint = AstralCyan,
                                modifier = Modifier.size(16.dp),
                            )
                            Text(
                                text = if (activeFilterCount > 0) "Filters ($activeFilterCount)" else "More Filters",
                                style = MaterialTheme.typography.labelLarge,
                                color = AstralCyan,
                            )
                        }
                    }
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Text(
                            text = "${filteredSpells.size} / ${SpellCatalog.allSpells.size}",
                            style = MaterialTheme.typography.labelMedium,
                            color = MistLavender,
                        )
                        if (activeFilterCount > 0) {
                            TextButton(
                                onClick = {
                                    filterSchool = null
                                    aoeOnly = false
                                    pipFilter = null
                                    minAccuracy = null
                                    categoryFilter = null
                                    metaFilter = DeckMetaFilter.ALL
                                    sortMode = DeckSortMode.DEFAULT
                                },
                                modifier = Modifier.testTag("clear_deck_filters"),
                            ) {
                                Text("Clear", color = BurnishedGold)
                            }
                        }
                    }
                }

                AnimatedVisibility(visible = showAdvancedFilters) {
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = TwilightSurface,
                        border = BorderStroke(1.dp, ArcaneOutline),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Column(
                            modifier = Modifier.padding(10.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            Text("Pip Cost", style = MaterialTheme.typography.labelSmall, color = BurnishedGold)
                            Row(
                                modifier = Modifier.horizontalScroll(rememberScrollState()),
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                            ) {
                                listOf(null to "Any", 0 to "0", 1 to "1", 2 to "2", 3 to "3", 4 to "4", 5 to "5+").forEach { (p, label) ->
                                    CompactFilterChip(label, pipFilter == p, BurnishedGold) { pipFilter = p }
                                }
                            }
                            Text("Minimum Accuracy", style = MaterialTheme.typography.labelSmall, color = HealGreen)
                            Row(
                                modifier = Modifier.horizontalScroll(rememberScrollState()),
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                            ) {
                                listOf(null to "Any", 70 to "70%+", 80 to "80%+", 90 to "90%+", 100 to "100%").forEach { (a, label) ->
                                    CompactFilterChip(label, minAccuracy == a, HealGreen) { minAccuracy = a }
                                }
                            }
                            Text("Category", style = MaterialTheme.typography.labelSmall, color = AstralCyan)
                            Row(
                                modifier = Modifier.horizontalScroll(rememberScrollState()),
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                            ) {
                                CompactFilterChip("Any", categoryFilter == null, AstralCyan) { categoryFilter = null }
                                listOf(
                                    SpellCategory.ATTACK to "Attack",
                                    SpellCategory.ATTACK_DOT to "DoT",
                                    SpellCategory.PIERCE_ATTACK to "Pierce",
                                    SpellCategory.DRAIN to "Drain",
                                    SpellCategory.HEAL to "Heal",
                                    SpellCategory.BLADE to "Blade",
                                    SpellCategory.TRAP to "Trap",
                                    SpellCategory.SHIELD to "Shield",
                                ).forEach { (cat, label) ->
                                    CompactFilterChip(label, categoryFilter == cat, AstralCyan) {
                                        categoryFilter = if (categoryFilter == cat) null else cat
                                    }
                                }
                            }
                            Text("Mastery & Deck", style = MaterialTheme.typography.labelSmall, color = MistLavender)
                            Row(
                                modifier = Modifier.horizontalScroll(rememberScrollState()),
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                            ) {
                                DeckMetaFilter.entries.forEach { m ->
                                    CompactFilterChip(m.label, metaFilter == m, BurnishedGold) { metaFilter = m }
                                }
                            }
                            Text("Sort By", style = MaterialTheme.typography.labelSmall, color = MistLavender)
                            Row(
                                modifier = Modifier.horizontalScroll(rememberScrollState()),
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                            ) {
                                DeckSortMode.entries.forEach { s ->
                                    CompactFilterChip(s.label, sortMode == s, AstralCyan) { sortMode = s }
                                }
                            }
                        }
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
                    DeckSpellRow(
                        spell = spell,
                        copies = copies,
                        canAdd = copies < SpellCatalog.MAX_COPIES_PER_CARD && draftIds.size < SpellCatalog.MAX_DECK_SIZE,
                        canRemove = copies > 0,
                        onInspect = { inspectedSpell = spell },
                        onOpenForge = { forgeSpellId = spell.id },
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

    inspectedSpell?.let { spell ->
        SpellDetailDialog(
            spell = spell,
            playerSchool = profile.parsedSchool,
            masteryState = profile.masteryStateFor(spell.school.toSchool()),
            upgrade = upgradesMap[spell.id],
            onDismiss = { inspectedSpell = null },
        )
    }

    if (showCardBacksDialog) {
        val equippedId = profile.equippedCardBack().id
        AlertDialog(
            onDismissRequest = { showCardBacksDialog = false },
            containerColor = ElevatedPlum,
            title = {
                Text("Deck Card Backs", color = BurnishedGold, style = MaterialTheme.typography.headlineSmall)
            },
            text = {
                Column(
                    modifier = Modifier.verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Text(
                        "Win Weekly Ranked Tournaments to unlock exclusive card backs.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MistLavender,
                    )
                    CardBackCatalog.all.chunked(3).forEach { row ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            row.forEach { back ->
                                val owned = CardBackCatalog.isOwned(profile, back.id)
                                val selected = back.id == equippedId
                                Column(
                                    modifier = Modifier
                                        .weight(1f)
                                        .clickable(enabled = owned && !isBusy) {
                                            onEquipCardBack(back.id)
                                            showCardBacksDialog = false
                                        },
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.spacedBy(4.dp),
                                ) {
                                    CardBackTile(
                                        cardBack = back,
                                        locked = !owned,
                                        selected = selected,
                                        modifier = Modifier.fillMaxWidth(),
                                        cornerRadius = 8.dp,
                                    )
                                    Text(
                                        text = back.name,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = if (selected) BurnishedGold else StarlightWhite,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                }
                            }
                            repeat(3 - row.size) { Spacer(Modifier.weight(1f)) }
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showCardBacksDialog = false }) {
                    Text("Close", color = BurnishedGold)
                }
            },
        )
    }

    val activeForgeBase = forgeSpellId?.let { SpellCatalog.findById(it) }
    if (activeForgeBase != null) {
        CardForgeDialog(
            baseSpell = activeForgeBase,
            upgrade = upgradesMap[activeForgeBase.id] ?: CardUpgrade(activeForgeBase.id),
            shards = profile.shards,
            isBusy = isBusy,
            onUpgradeRank = { onUpgradeCard(activeForgeBase.id) },
            onCraftPerk = { perk -> onCraftPerk(activeForgeBase.id, perk) },
            onDismiss = { forgeSpellId = null },
        )
    }
}

@Composable
private fun SchoolFilterChip(
    label: String,
    selected: Boolean,
    accent: Color,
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
private fun CompactFilterChip(
    label: String,
    selected: Boolean,
    accent: Color,
    onClick: () -> Unit,
) {
    Surface(
        shape = RoundedCornerShape(50),
        color = if (selected) accent.copy(alpha = 0.24f) else ObsidianNight,
        border = BorderStroke(1.dp, if (selected) accent else ArcaneOutline.copy(alpha = 0.7f)),
        modifier = Modifier
            .height(48.dp)
            .clickable(onClick = onClick),
    ) {
        Box(
            modifier = Modifier.padding(horizontal = 12.dp),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = if (selected) accent else MistLavender,
                fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal,
                maxLines = 1,
            )
        }
    }
}

@Composable
private fun DeckSpellRow(
    spell: SpellCard,
    copies: Int,
    canAdd: Boolean,
    canRemove: Boolean,
    onInspect: () -> Unit,
    onOpenForge: () -> Unit,
    onAdd: () -> Unit,
    onRemove: () -> Unit,
) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = TwilightSurface,
        border = BorderStroke(
            width = if (spell.upgradeRank > 0 || copies > 0) 1.5.dp else 1.dp,
            color = when {
                spell.upgradeRank >= 2 -> BurnishedGold.copy(alpha = 0.85f)
                copies > 0 -> spell.school.primaryColor.copy(alpha = 0.65f)
                else -> ArcaneOutline.copy(alpha = 0.6f)
            },
        ),
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onInspect),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 10.dp, top = 8.dp, bottom = 8.dp, end = 2.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                modifier = Modifier
                    .size(42.dp)
                    .clip(CircleShape)
                    .background(spell.school.containerColor),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = spellSchoolIcon(spell.school),
                    contentDescription = spell.school.displayName,
                    tint = spell.school.glowColor,
                    modifier = Modifier.size(21.dp),
                )
            }
            Spacer(Modifier.width(10.dp))
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(2.dp),
            ) {
                // Dedicated top row ABOVE the spell name: pip icon + pip cost text,
                // plus AOE and upgrade stars — never clips or vanishes when upgraded!
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = BurnishedGold.copy(alpha = 0.2f),
                        border = BorderStroke(1.dp, BurnishedGold.copy(alpha = 0.65f)),
                        modifier = Modifier.testTag("deck_pip_${spell.id}"),
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(9.dp)
                                    .clip(CircleShape)
                                    .background(BurnishedGold)
                                    .border(1.dp, StarlightWhite.copy(alpha = 0.85f), CircleShape),
                            )
                            Text(
                                text = if (spell.pipCost == 1) "1 Pip" else "${spell.pipCost} Pips",
                                style = MaterialTheme.typography.labelSmall,
                                color = BurnishedGold,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                            )
                        }
                    }
                    if (spell.isAoe) {
                        Surface(
                            shape = RoundedCornerShape(5.dp),
                            color = BurnishedGold,
                        ) {
                            Text(
                                text = "AOE",
                                style = MaterialTheme.typography.labelSmall,
                                color = ObsidianNight,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                modifier = Modifier.padding(horizontal = 5.dp, vertical = 2.dp),
                            )
                        }
                    }
                    if (spell.upgradeRank > 0) {
                        Text(
                            text = spell.rankStars,
                            style = MaterialTheme.typography.labelSmall,
                            color = BurnishedGold,
                            maxLines = 1,
                        )
                    }
                }
                Text(
                    text = spell.name,
                    style = MaterialTheme.typography.titleSmall,
                    color = StarlightWhite,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp),
                ) {
                    Text(
                        text = "${spell.statSummary()} • ${spell.accuracy}%",
                        style = MaterialTheme.typography.labelSmall,
                        color = if (spell.accuracy >= 85) HealGreen else spell.school.glowColor,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f, fill = false),
                    )
                    if (spell.perk != CardPerk.NONE) {
                        Surface(
                            shape = RoundedCornerShape(4.dp),
                            color = HealGreen.copy(alpha = 0.2f),
                        ) {
                            Text(
                                text = spell.perk.shortBadge,
                                style = MaterialTheme.typography.labelSmall,
                                color = HealGreen,
                                maxLines = 1,
                                modifier = Modifier.padding(horizontal = 4.dp, vertical = 1.dp),
                            )
                        }
                    }
                }
            }
            IconButton(
                onClick = onOpenForge,
                modifier = Modifier.testTag("forge_${spell.id}"),
            ) {
                Icon(
                    imageVector = Icons.Filled.AutoAwesome,
                    contentDescription = "Upgrade or forge perk for ${spell.name}",
                    tint = BurnishedGold,
                )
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
                style = MaterialTheme.typography.titleSmall,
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

@Composable
private fun CardForgeDialog(
    baseSpell: SpellCard,
    upgrade: CardUpgrade,
    shards: Long,
    isBusy: Boolean,
    onUpgradeRank: () -> Unit,
    onCraftPerk: (CardPerk) -> Unit,
    onDismiss: () -> Unit,
) {
    val currentSpell = CardUpgrade.applyTo(baseSpell, upgrade)
    val nextRankCost = upgrade.nextUpgradeCost()
    val nextSpellPreview = if (upgrade.rank < CardUpgrade.MAX_RANK) {
        CardUpgrade.applyTo(baseSpell, upgrade.copy(rank = upgrade.rank + 1))
    } else null

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = ElevatedPlum,
        title = {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "${baseSpell.name} ${upgrade.rankStars()}",
                        style = MaterialTheme.typography.titleLarge,
                        color = StarlightWhite,
                    )
                    Text(
                        text = "Card Forge • Applies to all copies",
                        style = MaterialTheme.typography.labelSmall,
                        color = MistLavender,
                    )
                }
                ShardBalancePill(shards = shards)
            }
        },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                // Rank Upgrade Panel
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = TwilightSurface,
                    border = BorderStroke(1.dp, BurnishedGold.copy(alpha = 0.5f)),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        Text(
                            text = "Power Rank (${upgrade.rank} / ${CardUpgrade.MAX_RANK})",
                            style = MaterialTheme.typography.labelLarge,
                            color = BurnishedGold,
                        )
                        Text(
                            text = "Now: ${currentSpell.statSummary()} • ${currentSpell.accuracy}% acc",
                            style = MaterialTheme.typography.bodySmall,
                            color = StarlightWhite,
                        )
                        if (nextSpellPreview != null && nextRankCost != null) {
                            Text(
                                text = "Next: ${nextSpellPreview.statSummary()} • ${nextSpellPreview.accuracy}% acc",
                                style = MaterialTheme.typography.bodySmall,
                                color = HealGreen,
                            )
                            Button(
                                onClick = onUpgradeRank,
                                enabled = !isBusy && shards >= nextRankCost,
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = BurnishedGold,
                                    contentColor = ObsidianNight,
                                ),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(48.dp)
                                    .testTag("confirm_rank_upgrade_button"),
                            ) {
                                Icon(Icons.Filled.Diamond, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(6.dp))
                                Text("Upgrade to Rank ${upgrade.rank + 1} ($nextRankCost)")
                            }
                        } else {
                            Text(
                                text = "Maximum Rank Reached!",
                                style = MaterialTheme.typography.labelMedium,
                                color = HealGreen,
                            )
                        }
                    }
                }

                // Perk Crafting Grid
                Text(
                    text = "Forge Perk (60 Shards)",
                    style = MaterialTheme.typography.labelLarge,
                    color = StarlightWhite,
                )
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    CardPerk.craftable.forEach { perk ->
                        val equipped = upgrade.perk == perk
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = if (equipped) HealGreen.copy(alpha = 0.2f) else TwilightSurface,
                            border = BorderStroke(
                                1.dp,
                                if (equipped) HealGreen else ArcaneOutline,
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable(enabled = !equipped && !isBusy && shards >= perk.craftCost) {
                                    onCraftPerk(perk)
                                }
                                .testTag("craft_perk_${perk.name.lowercase()}"),
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 9.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween,
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "${perk.displayName} [${perk.shortBadge}]",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = if (equipped) HealGreen else StarlightWhite,
                                    )
                                    Text(
                                        text = perk.description,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MistLavender,
                                    )
                                }
                                Text(
                                    text = if (equipped) "Active" else "${perk.craftCost}",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = if (equipped) HealGreen else if (shards >= perk.craftCost) BurnishedGold else MistLavender,
                                )
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text("Done", color = BurnishedGold)
            }
        },
    )
}
