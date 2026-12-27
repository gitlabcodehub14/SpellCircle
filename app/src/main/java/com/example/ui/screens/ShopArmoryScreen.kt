package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.AutoFixHigh
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Checkroom
import androidx.compose.material.icons.filled.Diamond
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.game.GearCatalog
import com.example.game.GearItem
import com.example.game.GearSlot
import com.example.game.GearTier
import com.example.game.WeaponKind
import com.example.game.WizardProfile
import com.example.ui.components.ShardBalancePill
import com.example.ui.theme.ArcaneOutline
import com.example.ui.theme.BurnishedGold
import com.example.ui.theme.DamageRed
import com.example.ui.theme.HealGreen
import com.example.ui.theme.IcePrimary
import com.example.ui.theme.MistLavender
import com.example.ui.theme.MythPrimary
import com.example.ui.theme.ObsidianNight
import com.example.ui.theme.StarlightWhite
import com.example.ui.theme.TwilightSurface
import com.example.ui.theme.VelvetSurfaceVariant

private enum class ShopCategoryFilter(val label: String) {
    ALL("All"),
    GEAR("Gear"),
    STAFF("Staffs"),
    WAND("Wands"),
    TOME("Tomes"),
}

private enum class ReqFilter(val label: String) {
    ALL("All Schools"),
    MY_SCHOOL("My School"),
    ANY_SCHOOL("Any School"),
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ShopArmoryScreen(
    profile: WizardProfile,
    isBusy: Boolean,
    onBuyGear: (GearItem) -> Unit,
    onEquipGear: (GearItem) -> Unit,
    onUnequipSlot: (GearSlot) -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    BackHandler { onBack() }

    var showEquippedTab by rememberSaveable { mutableStateOf(false) }
    var categoryFilter by rememberSaveable { mutableStateOf(ShopCategoryFilter.ALL) }
    var reqFilter by rememberSaveable { mutableStateOf(ReqFilter.ALL) }

    val ownedSet = remember(profile.ownedGearIds) { profile.ownedGearIds.toSet() }
    val mySchool = profile.parsedSchool
    val totalBonuses = remember(profile) { profile.totalGearBonuses() }
    val grantedSpells = remember(profile) { profile.gearGrantedSpells() }

    val filteredItems = remember(categoryFilter, reqFilter, mySchool) {
        GearCatalog.allItems
            .filter { item ->
                val matchesCat = when (categoryFilter) {
                    ShopCategoryFilter.ALL -> true
                    ShopCategoryFilter.GEAR -> item.slot == GearSlot.HAT || item.slot == GearSlot.ROBE || item.slot == GearSlot.BOOTS
                    ShopCategoryFilter.STAFF -> item.weaponKind == WeaponKind.STAFF
                    ShopCategoryFilter.WAND -> item.weaponKind == WeaponKind.WAND
                    ShopCategoryFilter.TOME -> item.slot == GearSlot.TOME
                }
                val matchesReq = when (reqFilter) {
                    ReqFilter.ALL -> true
                    ReqFilter.MY_SCHOOL -> item.requiredSchool == null || item.requiredSchool == mySchool
                    ReqFilter.ANY_SCHOOL -> item.requiredSchool == null
                }
                matchesCat && matchesReq
            }
            .sortedWith(compareBy<GearItem> { it.tier.rankOrder }.thenBy { it.priceShards })
    }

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
            // Header
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                IconButton(
                    onClick = onBack,
                    modifier = Modifier.testTag("armory_back_button"),
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "Back",
                        tint = StarlightWhite,
                    )
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Arcane Shop & Armory",
                        style = MaterialTheme.typography.titleLarge,
                        color = BurnishedGold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Text(
                        text = "Gear, Staffs, Wands & Mage Books • ${mySchool.displayName}",
                        style = MaterialTheme.typography.labelSmall,
                        color = MistLavender,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
                ShardBalancePill(shards = profile.shards)
                Spacer(Modifier.width(8.dp))
            }

            // Segmented Tabs
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = TwilightSurface,
                border = BorderStroke(1.dp, ArcaneOutline),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(4.dp),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = if (!showEquippedTab) BurnishedGold else TwilightSurface,
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .clickable { showEquippedTab = false }
                            .testTag("tab_armory_shop"),
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Text(
                                text = "Shop (${GearCatalog.allItems.size})",
                                style = MaterialTheme.typography.labelLarge,
                                color = if (!showEquippedTab) ObsidianNight else MistLavender,
                            )
                        }
                    }
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = if (showEquippedTab) BurnishedGold else TwilightSurface,
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .clickable { showEquippedTab = true }
                            .testTag("tab_armory_equipped"),
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Text(
                                text = "Equipped (${profile.equippedGearItems().size}/5)",
                                style = MaterialTheme.typography.labelLarge,
                                color = if (showEquippedTab) ObsidianNight else MistLavender,
                            )
                        }
                    }
                }
            }

            Spacer(Modifier.height(10.dp))

            if (!showEquippedTab) {
                // Category & School Req Filters
                Column(
                    modifier = Modifier.padding(horizontal = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        ShopCategoryFilter.entries.forEach { cat ->
                            ArmoryFilterChip(
                                label = cat.label,
                                selected = categoryFilter == cat,
                                accent = BurnishedGold,
                                onClick = { categoryFilter = cat },
                            )
                        }
                    }
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        ReqFilter.entries.forEach { rf ->
                            ArmoryFilterChip(
                                label = rf.label,
                                selected = reqFilter == rf,
                                accent = mySchool.primaryColor,
                                onClick = { reqFilter = rf },
                            )
                        }
                    }
                }

                Spacer(Modifier.height(8.dp))

                LazyColumn(
                    modifier = Modifier.weight(1f),
                    contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 24.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    items(filteredItems, key = { it.id }) { item ->
                        val owned = item.id in ownedSet
                        val equipped = profile.equippedIdForSlot(item.slot) == item.id
                        val compatible = item.canBeEquippedBy(mySchool)
                        GearShopCard(
                            item = item,
                            owned = owned,
                            equipped = equipped,
                            compatible = compatible,
                            canAfford = profile.shards >= item.priceShards,
                            isBusy = isBusy,
                            onBuy = { onBuyGear(item) },
                            onEquip = { onEquipGear(item) },
                            onUnequip = { onUnequipSlot(item.slot) },
                        )
                    }
                }
            } else {
                LazyColumn(
                    modifier = Modifier.weight(1f),
                    contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 24.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    // Active Stat Summary
                    item {
                        Surface(
                            shape = RoundedCornerShape(20.dp),
                            color = TwilightSurface,
                            border = BorderStroke(1.dp, BurnishedGold.copy(alpha = 0.55f)),
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Column(
                                modifier = Modifier.padding(14.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                Text(
                                    text = "Total Equipped Bonuses",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = BurnishedGold,
                                )
                                val chips = totalBonuses.toStatChips()
                                if (chips.isEmpty()) {
                                    Text(
                                        text = "No gear bonuses active yet. Purchase items from the Shop tab or earn drops in Dungeons & Towers!",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MistLavender,
                                    )
                                } else {
                                    FlowRow(
                                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                                        verticalArrangement = Arrangement.spacedBy(6.dp),
                                    ) {
                                        chips.forEach { stat ->
                                            Surface(
                                                shape = RoundedCornerShape(8.dp),
                                                color = HealGreen.copy(alpha = 0.16f),
                                                border = BorderStroke(1.dp, HealGreen.copy(alpha = 0.45f)),
                                            ) {
                                                Text(
                                                    text = stat,
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = HealGreen,
                                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                                )
                                            }
                                        }
                                    }
                                }
                                if (grantedSpells.isNotEmpty()) {
                                    Text(
                                        text = "Bonus Battle Cards Added Automatically (${grantedSpells.size}):",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = StarlightWhite,
                                    )
                                    grantedSpells.forEach { card ->
                                        Text(
                                            text = "• ${card.name} (${card.pipCost} Pip • ${card.statSummary()} • ${card.accuracy}%)",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = card.school.glowColor,
                                        )
                                    }
                                }
                            }
                        }
                    }

                    // 5 Equipment Slots
                    items(GearSlot.entries, key = { it.name }) { slot ->
                        val equippedId = profile.equippedIdForSlot(slot)
                        val equippedItem = equippedId.takeIf { it.isNotBlank() && it in ownedSet }?.let(GearCatalog::findById)
                        val compatible = equippedItem?.canBeEquippedBy(mySchool) ?: true
                        Surface(
                            shape = RoundedCornerShape(18.dp),
                            color = TwilightSurface,
                            border = BorderStroke(
                                1.dp,
                                when {
                                    equippedItem != null && !compatible -> DamageRed.copy(alpha = 0.7f)
                                    equippedItem != null -> tierColor(equippedItem.tier).copy(alpha = 0.75f)
                                    else -> ArcaneOutline
                                },
                            ),
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Row(
                                modifier = Modifier.padding(14.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp),
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(46.dp)
                                        .clip(CircleShape)
                                        .background(VelvetSurfaceVariant),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    Icon(
                                        imageVector = slotIcon(slot, equippedItem?.weaponKind),
                                        contentDescription = slot.label,
                                        tint = equippedItem?.let { tierColor(it.tier) } ?: MistLavender,
                                        modifier = Modifier.size(22.dp),
                                    )
                                }
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = slot.label.uppercase(),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MistLavender,
                                    )
                                    Text(
                                        text = equippedItem?.name ?: "Empty Slot",
                                        style = MaterialTheme.typography.titleMedium,
                                        color = if (equippedItem != null) StarlightWhite else MistLavender,
                                    )
                                    if (equippedItem != null && !compatible) {
                                        Text(
                                            text = "Inactive — requires ${equippedItem.requiredSchool?.displayName}",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = DamageRed,
                                        )
                                    } else if (equippedItem != null) {
                                        Text(
                                            text = equippedItem.bonuses.toStatChips().joinToString(" • "),
                                            style = MaterialTheme.typography.bodySmall,
                                            color = HealGreen,
                                        )
                                    }
                                }
                                if (equippedItem != null) {
                                    OutlinedButton(
                                        onClick = { onUnequipSlot(slot) },
                                        enabled = !isBusy,
                                        modifier = Modifier.height(48.dp),
                                    ) {
                                        Text("Remove", color = MistLavender)
                                    }
                                }
                            }
                        }
                    }

                    // Owned Inventory for Quick Equip
                    val ownedItems = GearCatalog.allItems.filter { it.id in ownedSet }
                    if (ownedItems.isNotEmpty()) {
                        item {
                            Text(
                                text = "Owned Satchel (${ownedItems.size})",
                                style = MaterialTheme.typography.titleMedium,
                                color = StarlightWhite,
                                modifier = Modifier.padding(top = 4.dp),
                            )
                        }
                        items(ownedItems, key = { "owned_${it.id}" }) { item ->
                            val equipped = profile.equippedIdForSlot(item.slot) == item.id
                            GearShopCard(
                                item = item,
                                owned = true,
                                equipped = equipped,
                                compatible = item.canBeEquippedBy(mySchool),
                                canAfford = true,
                                isBusy = isBusy,
                                onBuy = {},
                                onEquip = { onEquipGear(item) },
                                onUnequip = { onUnequipSlot(item.slot) },
                            )
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun GearShopCard(
    item: GearItem,
    owned: Boolean,
    equipped: Boolean,
    compatible: Boolean,
    canAfford: Boolean,
    isBusy: Boolean,
    onBuy: () -> Unit,
    onEquip: () -> Unit,
    onUnequip: () -> Unit,
) {
    val tColor = tierColor(item.tier)
    val granted = remember(item.id) { item.grantedSpells() }

    Surface(
        shape = RoundedCornerShape(20.dp),
        color = TwilightSurface,
        border = BorderStroke(
            width = if (equipped) 2.dp else 1.dp,
            color = when {
                equipped -> HealGreen
                owned -> tColor.copy(alpha = 0.7f)
                else -> tColor.copy(alpha = 0.45f)
            },
        ),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("gear_card_${item.id}"),
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Box(
                    modifier = Modifier
                        .size(46.dp)
                        .clip(CircleShape)
                        .background(tColor.copy(alpha = 0.16f)),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = slotIcon(item.slot, item.weaponKind),
                        contentDescription = item.slotLabel,
                        tint = tColor,
                        modifier = Modifier.size(22.dp),
                    )
                }
                Column(modifier = Modifier.weight(1f)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        Surface(
                            shape = RoundedCornerShape(6.dp),
                            color = tColor.copy(alpha = 0.2f),
                        ) {
                            Text(
                                text = "${item.tier.label.uppercase()} ${item.slotLabel.uppercase()}",
                                style = MaterialTheme.typography.labelSmall,
                                color = tColor,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                            )
                        }
                        val reqSchool = item.requiredSchool
                        Surface(
                            shape = RoundedCornerShape(6.dp),
                            color = reqSchool?.containerColor ?: VelvetSurfaceVariant,
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(3.dp),
                            ) {
                                if (reqSchool != null && !compatible) {
                                    Icon(Icons.Filled.Lock, contentDescription = null, tint = DamageRed, modifier = Modifier.size(10.dp))
                                }
                                Text(
                                    text = if (reqSchool != null) "${reqSchool.shortName} Only" else "Any School",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (reqSchool != null) {
                                        if (compatible) reqSchool.glowColor else DamageRed
                                    } else HealGreen,
                                    fontWeight = FontWeight.Bold,
                                )
                            }
                        }
                    }
                    Spacer(Modifier.height(3.dp))
                    Text(
                        text = item.name,
                        style = MaterialTheme.typography.titleMedium,
                        color = StarlightWhite,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }

            Text(
                text = item.description,
                style = MaterialTheme.typography.bodySmall,
                color = MistLavender,
            )

            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                item.bonuses.toStatChips().forEach { stat ->
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = ObsidianNight,
                    ) {
                        Text(
                            text = stat,
                            style = MaterialTheme.typography.labelSmall,
                            color = StarlightWhite,
                            modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp),
                        )
                    }
                }
            }

            if (granted.isNotEmpty()) {
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = VelvetSurfaceVariant,
                    border = BorderStroke(1.dp, BurnishedGold.copy(alpha = 0.4f)),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
                        verticalArrangement = Arrangement.spacedBy(2.dp),
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                        ) {
                            Icon(Icons.Filled.AutoAwesome, contentDescription = null, tint = BurnishedGold, modifier = Modifier.size(13.dp))
                            Text(
                                text = "Grants Battle Spell(s):",
                                style = MaterialTheme.typography.labelSmall,
                                color = BurnishedGold,
                                fontWeight = FontWeight.Bold,
                            )
                        }
                        granted.forEach { card ->
                            Text(
                                text = "• ${card.name} (${card.pipCost} Pip • ${card.statSummary()} • ${card.accuracy}%)",
                                style = MaterialTheme.typography.labelSmall,
                                color = card.school.glowColor,
                            )
                        }
                    }
                }
            }

            if (item.milestoneNote != null && !owned) {
                Text(
                    text = "Also drops from: ${item.milestoneNote}",
                    style = MaterialTheme.typography.labelSmall,
                    color = MistLavender,
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                when {
                    equipped -> {
                        OutlinedButton(
                            onClick = onUnequip,
                            enabled = !isBusy,
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(1.dp, HealGreen),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .testTag("unequip_${item.id}"),
                        ) {
                            Icon(Icons.Filled.CheckCircle, contentDescription = null, tint = HealGreen, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Equipped (Tap to Remove)", color = HealGreen)
                        }
                    }
                    owned && !compatible -> {
                        OutlinedButton(
                            onClick = {},
                            enabled = false,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp),
                        ) {
                            Icon(Icons.Filled.Lock, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Requires ${item.requiredSchool?.displayName}")
                        }
                    }
                    owned -> {
                        Button(
                            onClick = onEquip,
                            enabled = !isBusy,
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = HealGreen,
                                contentColor = ObsidianNight,
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .testTag("equip_${item.id}"),
                        ) {
                            Text("Equip ${item.slotLabel}")
                        }
                    }
                    else -> {
                        Button(
                            onClick = onBuy,
                            enabled = !isBusy && canAfford,
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = BurnishedGold,
                                contentColor = ObsidianNight,
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .testTag("buy_${item.id}"),
                        ) {
                            Icon(Icons.Filled.Diamond, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(6.dp))
                            Text(
                                text = if (compatible) {
                                    "Buy • ${item.priceShards} Shards"
                                } else {
                                    "Buy • ${item.priceShards} (${item.requiredSchool?.shortName} Only)"
                                },
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ArmoryFilterChip(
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
            modifier = Modifier.padding(horizontal = 14.dp),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge,
                color = if (selected) accent else MistLavender,
                maxLines = 1,
            )
        }
    }
}

private fun slotIcon(slot: GearSlot, weaponKind: WeaponKind?): ImageVector = when {
    weaponKind == WeaponKind.STAFF -> Icons.Filled.AutoFixHigh
    weaponKind == WeaponKind.WAND -> Icons.Filled.AutoAwesome
    slot == GearSlot.TOME -> Icons.Filled.MenuBook
    slot == GearSlot.HAT || slot == GearSlot.ROBE -> Icons.Filled.Checkroom
    else -> Icons.Filled.Shield
}

private fun tierColor(tier: GearTier): Color = when (tier) {
    GearTier.APPRENTICE -> MistLavender
    GearTier.ADEPT -> HealGreen
    GearTier.MASTER -> IcePrimary
    GearTier.ARCHON -> MythPrimary
    GearTier.MYTHIC -> BurnishedGold
}
