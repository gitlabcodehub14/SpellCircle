package com.example.ui.screens

import android.widget.ImageView
import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.AcUnit
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Collections
import androidx.compose.material.icons.filled.Games
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Pets
import androidx.compose.material.icons.filled.RadioButtonUnchecked
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Stars
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.game.HatchOutcome
import com.example.game.PetCatalog
import com.example.game.PetDef
import com.example.game.PetGuildRules
import com.example.game.WizardProfile
import com.example.ui.components.AnimatedSpriteView
import com.example.ui.components.PetDetailDialog
import com.example.ui.components.SchoolBadge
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
import com.example.ui.theme.StarlightWhite
import com.example.ui.theme.TwilightSurface
import com.example.ui.theme.VelvetSurfaceVariant
import kotlinx.coroutines.delay
import kotlin.math.abs

private enum class PetGuildTab(val label: String) {
    PETS("Pets"),
    HATCHERY("Hatch"),
    MINIGAMES("Games"),
}

@Composable
fun PetGuildScreen(
    profile: WizardProfile,
    isBusy: Boolean,
    onUnlockGuild: () -> Unit,
    onAwardMinigameShards: (Int) -> Unit,
    onBuyPet: (PetDef) -> Unit,
    onBreedHatch: (PetDef, PetDef, (Result<HatchOutcome>) -> Unit) -> Unit,
    onEquipPet: (PetDef) -> Unit,
    onUnequipPet: () -> Unit,
    onBack: () -> Unit,
) {
    BackHandler { onBack() }

    var activeTab by remember { mutableStateOf(PetGuildTab.PETS) }
    var inspectedPet by remember { mutableStateOf<PetDef?>(null) }

    val requirements = remember(profile) { PetGuildRules.requirementsFor(profile) }
    val canUnlock = remember(requirements) { requirements.all { it.met } }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(ObsidianNight),
    ) {
        // Header bar
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(TwilightSurface)
                .padding(horizontal = 8.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            IconButton(
                onClick = onBack,
                modifier = Modifier.testTag("pet_guild_back"),
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = "Back",
                    tint = StarlightWhite,
                )
            }
            Icon(
                imageVector = Icons.Filled.Pets,
                contentDescription = null,
                tint = BurnishedGold,
                modifier = Modifier.size(22.dp),
            )
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "Pet Guild",
                    style = MaterialTheme.typography.titleMedium,
                    color = StarlightWhite,
                    fontWeight = FontWeight.Bold,
                )
                Text(
                    text = if (profile.petGuildUnlocked) {
                        "${profile.ownedPetIds.size}/${PetCatalog.allPets.size} Pets • ${profile.petMinigamesWon} Games Won"
                    } else {
                        "Complete trials to enter"
                    },
                    style = MaterialTheme.typography.labelSmall,
                    color = MistLavender,
                )
            }
            Surface(
                shape = RoundedCornerShape(50),
                color = AstralCyan.copy(alpha = 0.16f),
                border = BorderStroke(1.dp, AstralCyan.copy(alpha = 0.65f)),
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    Icon(
                        imageVector = Icons.Filled.Stars,
                        contentDescription = "Pet Shards",
                        tint = AstralCyan,
                        modifier = Modifier.size(14.dp),
                    )
                    Text(
                        text = "${profile.petShards}",
                        style = MaterialTheme.typography.labelMedium,
                        color = AstralCyan,
                        fontWeight = FontWeight.Bold,
                    )
                }
            }
        }

        if (!profile.petGuildUnlocked) {
            // Locked Gate View
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                item {
                    Surface(
                        shape = RoundedCornerShape(20.dp),
                        color = TwilightSurface,
                        border = BorderStroke(1.5.dp, BurnishedGold.copy(alpha = 0.6f)),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Column(
                            modifier = Modifier
                                .background(
                                    Brush.verticalGradient(
                                        listOf(BurnishedGold.copy(alpha = 0.14f), ObsidianNight.copy(alpha = 0.9f))
                                    )
                                )
                                .padding(18.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp),
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(48.dp)
                                        .clip(CircleShape)
                                        .background(BurnishedGold.copy(alpha = 0.2f)),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    Icon(
                                        imageVector = if (canUnlock) Icons.Filled.Pets else Icons.Filled.Lock,
                                        contentDescription = null,
                                        tint = BurnishedGold,
                                        modifier = Modifier.size(26.dp),
                                    )
                                }
                                Column {
                                    Text(
                                        text = if (canUnlock) "Guild Gates Ready!" else "Pet Guild Locked",
                                        style = MaterialTheme.typography.titleLarge,
                                        color = BurnishedGold,
                                        fontWeight = FontWeight.Bold,
                                    )
                                    Text(
                                        text = "Unlock companions with magic stats, bonus spells & pip abilities.",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MistLavender,
                                    )
                                }
                            }

                            requirements.forEach { req ->
                                Surface(
                                    shape = RoundedCornerShape(12.dp),
                                    color = if (req.met) HealGreen.copy(alpha = 0.1f) else VelvetSurfaceVariant,
                                    border = BorderStroke(
                                        1.dp,
                                        if (req.met) HealGreen.copy(alpha = 0.55f) else ArcaneOutline,
                                    ),
                                    modifier = Modifier.fillMaxWidth(),
                                ) {
                                    Row(
                                        modifier = Modifier.padding(12.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                                    ) {
                                        Icon(
                                            imageVector = if (req.met) Icons.Filled.CheckCircle else Icons.Filled.RadioButtonUnchecked,
                                            contentDescription = null,
                                            tint = if (req.met) HealGreen else DimRuneGray,
                                            modifier = Modifier.size(22.dp),
                                        )
                                        Text(
                                            text = req.title,
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = StarlightWhite,
                                            modifier = Modifier.weight(1f),
                                        )
                                        Text(
                                            text = req.progressLabel,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = if (req.met) HealGreen else FizzleAmber,
                                            fontWeight = FontWeight.Bold,
                                        )
                                    }
                                }
                            }

                            Button(
                                onClick = onUnlockGuild,
                                enabled = canUnlock && !isBusy,
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = BurnishedGold,
                                    contentColor = ObsidianNight,
                                ),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("unlock_pet_guild_button"),
                            ) {
                                Text(
                                    if (canUnlock) "Unlock Pet Guild (+50 Pet Shards)"
                                    else "Complete All 3 Trials to Unlock"
                                )
                            }
                        }
                    }
                }

                item {
                    Text(
                        text = "Companions Waiting Inside",
                        style = MaterialTheme.typography.titleSmall,
                        color = MistLavender,
                    )
                }

                items(PetCatalog.allPets.chunked(2)) { pair ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        pair.forEach { pet ->
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = VelvetSurfaceVariant,
                                border = BorderStroke(1.dp, pet.school.primaryColor.copy(alpha = 0.45f)),
                                modifier = Modifier
                                    .weight(1f)
                                    .clickable { inspectedPet = pet },
                            ) {
                                Column(
                                    modifier = Modifier.padding(10.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.spacedBy(4.dp),
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(82.dp)
                                            .clip(RoundedCornerShape(10.dp))
                                            .background(ObsidianNight),
                                        contentAlignment = Alignment.Center,
                                    ) {
                                        AnimatedSpriteView(
                                            assetGifPath = pet.animatedGifAsset,
                                            fallbackRes = pet.portraitRes,
                                            contentDescription = pet.name,
                                            scaleType = ImageView.ScaleType.FIT_CENTER,
                                            modifier = Modifier.fillMaxSize().padding(2.dp),
                                        )
                                    }
                                    Text(
                                        text = pet.name,
                                        style = MaterialTheme.typography.labelMedium,
                                        color = StarlightWhite,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                    Text(
                                        text = if (pet.isHatchOnly) "Hatch Only" else "${pet.pricePetShards} Pet Shards",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = if (pet.isHatchOnly) Color(0xFFD08BFF) else AstralCyan,
                                    )
                                }
                            }
                        }
                        if (pair.size == 1) Spacer(Modifier.weight(1f))
                    }
                }
            }
        } else {
            // Unlocked Pet Guild with 3 Tabs
            SingleChoiceSegmentedButtonRow(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 10.dp),
            ) {
                PetGuildTab.entries.forEachIndexed { idx, tab ->
                    SegmentedButton(
                        selected = activeTab == tab,
                        onClick = { activeTab = tab },
                        shape = SegmentedButtonDefaults.itemShape(idx, PetGuildTab.entries.size),
                        colors = SegmentedButtonDefaults.colors(
                            activeContainerColor = BurnishedGold,
                            activeContentColor = ObsidianNight,
                            inactiveContainerColor = VelvetSurfaceVariant,
                            inactiveContentColor = MistLavender,
                        ),
                        modifier = Modifier.testTag("pet_tab_${tab.name.lowercase()}"),
                    ) {
                        Text(tab.label, maxLines = 1)
                    }
                }
            }

            when (activeTab) {
                PetGuildTab.PETS -> {
                    val equippedPet = profile.equippedPet()
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 6.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        if (equippedPet != null) {
                            item {
                                Surface(
                                    shape = RoundedCornerShape(16.dp),
                                    color = equippedPet.school.containerColor,
                                    border = BorderStroke(1.5.dp, BurnishedGold),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable { inspectedPet = equippedPet },
                                ) {
                                    Row(
                                        modifier = Modifier.padding(12.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .size(64.dp)
                                                .clip(RoundedCornerShape(12.dp))
                                                .background(ObsidianNight),
                                        ) {
                                            AnimatedSpriteView(
                                                assetGifPath = equippedPet.animatedGifAsset,
                                                fallbackRes = equippedPet.portraitRes,
                                                contentDescription = equippedPet.name,
                                                scaleType = ImageView.ScaleType.FIT_CENTER,
                                                modifier = Modifier.fillMaxSize().padding(2.dp),
                                            )
                                        }
                                        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                            Text("ACTIVE COMPANION", style = MaterialTheme.typography.labelSmall, color = BurnishedGold)
                                            Text(equippedPet.name, style = MaterialTheme.typography.titleMedium, color = StarlightWhite, fontWeight = FontWeight.Bold)
                                            Text(
                                                text = "Pip Assist: ${equippedPet.activeAbility.name} (${equippedPet.activeAbility.pipCost} pip)",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = AstralCyan,
                                            )
                                        }
                                        OutlinedButton(onClick = onUnequipPet, enabled = !isBusy) {
                                            Text("Rest", color = MistLavender)
                                        }
                                    }
                                }
                            }
                        }

                        item {
                            Surface(
                                shape = RoundedCornerShape(16.dp),
                                color = Color(0xFF281940),
                                border = BorderStroke(1.2.dp, Color(0xFFD08BFF).copy(alpha = 0.7f)),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { activeTab = PetGuildTab.HATCHERY }
                                    .testTag("open_hatchery_banner"),
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(40.dp)
                                            .clip(CircleShape)
                                            .background(Color(0xFFD08BFF).copy(alpha = 0.2f)),
                                        contentAlignment = Alignment.Center,
                                    ) {
                                        Icon(Icons.Filled.AutoAwesome, contentDescription = null, tint = Color(0xFFD08BFF), modifier = Modifier.size(22.dp))
                                    }
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = "Breed & Hatch Mystical Pets",
                                            style = MaterialTheme.typography.titleSmall,
                                            color = StarlightWhite,
                                            fontWeight = FontWeight.Bold,
                                        )
                                        Text(
                                            text = "${PetCatalog.mysticalPets.count { it.id in profile.ownedPetIds }}/${PetCatalog.mysticalPets.size} mystical hybrids unlocked",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MistLavender,
                                        )
                                    }
                                    Button(
                                        onClick = { activeTab = PetGuildTab.HATCHERY },
                                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFD08BFF), contentColor = ObsidianNight),
                                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                                        modifier = Modifier.height(48.dp),
                                    ) {
                                        Text("Hatch", fontWeight = FontWeight.Bold)
                                    }
                                }
                            }
                        }

                        items(PetCatalog.allPets, key = { it.id }) { pet ->
                            val isOwned = pet.id in profile.ownedPetIds
                            val isEquipped = profile.equippedPetId == pet.id && isOwned
                            val canAfford = profile.petShards >= pet.pricePetShards
                            PetShopCard(
                                pet = pet,
                                isOwned = isOwned,
                                isEquipped = isEquipped,
                                canAfford = canAfford,
                                isBusy = isBusy,
                                onInspect = { inspectedPet = pet },
                                onBuy = { onBuyPet(pet) },
                                onGoToHatchery = { activeTab = PetGuildTab.HATCHERY },
                                onEquip = { onEquipPet(pet) },
                            )
                        }
                        item { Spacer(Modifier.height(16.dp)) }
                    }
                }

                PetGuildTab.HATCHERY -> {
                    PetBreedingContent(
                        profile = profile,
                        isBusy = isBusy,
                        onBreedHatch = onBreedHatch,
                        onEquipPet = onEquipPet,
                        onInspectPet = { inspectedPet = it },
                        onGoToPetsShop = { activeTab = PetGuildTab.PETS },
                        onGoToMinigames = { activeTab = PetGuildTab.MINIGAMES },
                    )
                }

                PetGuildTab.MINIGAMES -> {
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(16.dp),
                        verticalArrangement = Arrangement.spacedBy(16.dp),
                    ) {
                        item {
                            RuneMemoryMinigameCard(onComplete = onAwardMinigameShards)
                        }
                        item {
                            PipTimingMinigameCard(onComplete = onAwardMinigameShards)
                        }
                        item { Spacer(Modifier.height(16.dp)) }
                    }
                }
            }
        }
    }

    inspectedPet?.let { pet ->
        val owned = pet.id in profile.ownedPetIds
        val equipped = profile.equippedPetId == pet.id && owned
        PetDetailDialog(
            pet = pet,
            isOwned = owned,
            isEquipped = equipped,
            canAfford = profile.petShards >= pet.pricePetShards,
            onBuy = if (profile.petGuildUnlocked && !owned && !pet.isHatchOnly) ({ onBuyPet(pet) }) else null,
            onEquip = if (profile.petGuildUnlocked && owned && !equipped) ({ onEquipPet(pet) }) else null,
            onUnequip = if (equipped) onUnequipPet else null,
            onDismiss = { inspectedPet = null },
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun PetShopCard(
    pet: PetDef,
    isOwned: Boolean,
    isEquipped: Boolean,
    canAfford: Boolean,
    isBusy: Boolean,
    onInspect: () -> Unit,
    onBuy: () -> Unit,
    onGoToHatchery: () -> Unit,
    onEquip: () -> Unit,
) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = TwilightSurface,
        border = BorderStroke(
            width = if (isEquipped) 2.dp else 1.dp,
            color = if (isEquipped) BurnishedGold else pet.school.primaryColor.copy(alpha = 0.55f),
        ),
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onInspect)
            .testTag("pet_card_${pet.id}"),
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Box(
                    modifier = Modifier
                        .size(84.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(ObsidianNight)
                        .border(1.dp, pet.school.primaryColor.copy(alpha = 0.6f), RoundedCornerShape(12.dp)),
                    contentAlignment = Alignment.Center,
                ) {
                    AnimatedSpriteView(
                        assetGifPath = pet.animatedGifAsset,
                        fallbackRes = pet.portraitRes,
                        contentDescription = pet.name,
                        scaleType = ImageView.ScaleType.FIT_CENTER,
                        modifier = Modifier.fillMaxSize().padding(3.dp),
                    )
                }
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = pet.name,
                            style = MaterialTheme.typography.titleSmall,
                            color = StarlightWhite,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.weight(1f),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                        IconButton(
                            onClick = onInspect,
                            modifier = Modifier.testTag("pet_info_${pet.id}"),
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Info,
                                contentDescription = "Inspect ${pet.name}",
                                tint = AstralCyan,
                                modifier = Modifier.size(18.dp),
                            )
                        }
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                        SchoolBadge(school = pet.school, compact = true)
                        Surface(
                            shape = RoundedCornerShape(6.dp),
                            color = BurnishedGold.copy(alpha = 0.16f),
                        ) {
                            Text(
                                text = pet.rarity,
                                style = MaterialTheme.typography.labelSmall,
                                color = BurnishedGold,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                            )
                        }
                    }
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        pet.magicStats.toStatChips().take(4).forEach { chip ->
                            Surface(
                                shape = RoundedCornerShape(6.dp),
                                color = VelvetSurfaceVariant,
                            ) {
                                Text(
                                    text = chip,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MistLavender,
                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                                )
                            }
                        }
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Pip Assist: ${pet.activeAbility.name} (${pet.activeAbility.pipCost} Player Pip)",
                        style = MaterialTheme.typography.labelSmall,
                        color = BurnishedGold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Text(
                        text = "Bonus Card: ${pet.grantedSpells().firstOrNull()?.name ?: "None"}",
                        style = MaterialTheme.typography.labelSmall,
                        color = AstralCyan,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
                Spacer(Modifier.width(8.dp))
                when {
                    isEquipped -> {
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = HealGreen.copy(alpha = 0.2f),
                            border = BorderStroke(1.dp, HealGreen),
                        ) {
                            Text(
                                text = "Equipped",
                                style = MaterialTheme.typography.labelMedium,
                                color = HealGreen,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                            )
                        }
                    }
                    isOwned -> {
                        Button(
                            onClick = onEquip,
                            enabled = !isBusy,
                            colors = ButtonDefaults.buttonColors(containerColor = HealGreen, contentColor = ObsidianNight),
                            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 6.dp),
                        ) {
                            Text("Equip")
                        }
                    }
                    pet.isHatchOnly -> {
                        Button(
                            onClick = onGoToHatchery,
                            enabled = !isBusy,
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFD08BFF), contentColor = ObsidianNight),
                            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp),
                            modifier = Modifier.height(48.dp).testTag("hatch_pet_${pet.id}"),
                        ) {
                            Icon(Icons.Filled.AutoAwesome, contentDescription = null, modifier = Modifier.size(14.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("Hatch", fontWeight = FontWeight.Bold)
                        }
                    }
                    else -> {
                        Button(
                            onClick = onBuy,
                            enabled = canAfford && !isBusy,
                            colors = ButtonDefaults.buttonColors(containerColor = BurnishedGold, contentColor = ObsidianNight),
                            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp),
                            modifier = Modifier.testTag("buy_pet_${pet.id}"),
                        ) {
                            Icon(Icons.Filled.Stars, contentDescription = null, modifier = Modifier.size(14.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("${pet.pricePetShards}")
                        }
                    }
                }
            }
        }
    }
}

private data class MemoryTile(
    val id: Int,
    val pairId: Int,
    val icon: ImageVector,
    val tint: Color,
    val revealed: Boolean = false,
    val matched: Boolean = false,
)

private fun newMemoryBoard(): List<MemoryTile> {
    val glyphs = listOf(
        Icons.Filled.LocalFireDepartment to DamageRed,
        Icons.Filled.AcUnit to AstralCyan,
        Icons.Filled.Bolt to BurnishedGold,
        Icons.Filled.Schedule to HealGreen,
    )
    return glyphs.flatMapIndexed { pairIdx, (icon, color) ->
        listOf(
            MemoryTile(id = pairIdx * 2, pairId = pairIdx, icon = icon, tint = color),
            MemoryTile(id = pairIdx * 2 + 1, pairId = pairIdx, icon = icon, tint = color),
        )
    }.shuffled()
}

@Composable
private fun RuneMemoryMinigameCard(
    onComplete: (Int) -> Unit,
) {
    var board by remember { mutableStateOf(newMemoryBoard()) }
    var firstIdx by remember { mutableStateOf<Int?>(null) }
    var secondIdx by remember { mutableStateOf<Int?>(null) }
    var moves by remember { mutableIntStateOf(0) }
    var locked by remember { mutableStateOf(false) }
    var lastReward by remember { mutableStateOf<Int?>(null) }

    LaunchedEffect(firstIdx, secondIdx) {
        val a = firstIdx
        val b = secondIdx
        if (a != null && b != null) {
            locked = true
            delay(550L)
            val tileA = board[a]
            val tileB = board[b]
            board = if (tileA.pairId == tileB.pairId) {
                board.mapIndexed { idx, t ->
                    if (idx == a || idx == b) t.copy(matched = true, revealed = true) else t
                }
            } else {
                board.mapIndexed { idx, t ->
                    if (idx == a || idx == b) t.copy(revealed = false) else t
                }
            }
            firstIdx = null
            secondIdx = null
            locked = false
            if (board.all { it.matched }) {
                val reward = (40 - ((moves - 4).coerceAtLeast(0) * 3)).coerceIn(20, 40)
                lastReward = reward
                onComplete(reward)
            }
        }
    }

    Surface(
        shape = RoundedCornerShape(18.dp),
        color = TwilightSurface,
        border = BorderStroke(1.5.dp, AstralCyan.copy(alpha = 0.6f)),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Icon(Icons.Filled.AutoAwesome, contentDescription = null, tint = AstralCyan, modifier = Modifier.size(20.dp))
                    Column {
                        Text("Rune Memory Match", style = MaterialTheme.typography.titleSmall, color = StarlightWhite, fontWeight = FontWeight.Bold)
                        Text("Match 4 pairs • Earn 20–40 Pet Shards", style = MaterialTheme.typography.labelSmall, color = MistLavender)
                    }
                }
                Text("Moves: $moves", style = MaterialTheme.typography.labelMedium, color = BurnishedGold)
            }

            board.chunked(4).forEachIndexed { rowIdx, rowTiles ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    rowTiles.forEachIndexed { colIdx, tile ->
                        val flatIdx = rowIdx * 4 + colIdx
                        val showFace = tile.revealed || tile.matched
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = if (showFace) tile.tint.copy(alpha = 0.2f) else VelvetSurfaceVariant,
                            border = BorderStroke(
                                1.5.dp,
                                when {
                                    tile.matched -> HealGreen
                                    tile.revealed -> tile.tint
                                    else -> ArcaneOutline
                                },
                            ),
                            modifier = Modifier
                                .weight(1f)
                                .height(64.dp)
                                .clickable(enabled = !locked && !tile.revealed && !tile.matched) {
                                    board = board.mapIndexed { idx, t ->
                                        if (idx == flatIdx) t.copy(revealed = true) else t
                                    }
                                    if (firstIdx == null) {
                                        firstIdx = flatIdx
                                    } else {
                                        secondIdx = flatIdx
                                        moves += 1
                                    }
                                },
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                if (showFace) {
                                    Icon(tile.icon, contentDescription = null, tint = tile.tint, modifier = Modifier.size(28.dp))
                                } else {
                                    Icon(Icons.Filled.Pets, contentDescription = "Hidden rune", tint = DimRuneGray, modifier = Modifier.size(22.dp))
                                }
                            }
                        }
                    }
                }
            }

            if (lastReward != null) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = "Matched all pairs! +$lastReward Pet Shards!",
                        style = MaterialTheme.typography.labelMedium,
                        color = HealGreen,
                        fontWeight = FontWeight.Bold,
                    )
                    Button(
                        onClick = {
                            board = newMemoryBoard()
                            firstIdx = null
                            secondIdx = null
                            moves = 0
                            lastReward = null
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = AstralCyan, contentColor = ObsidianNight),
                    ) {
                        Text("Play Again")
                    }
                }
            }
        }
    }
}

@Composable
private fun PipTimingMinigameCard(
    onComplete: (Int) -> Unit,
) {
    var running by remember { mutableStateOf(false) }
    var round by remember { mutableIntStateOf(0) }
    var score by remember { mutableIntStateOf(0) }
    var lastHitLabel by remember { mutableStateOf<String?>(null) }
    var earnedReward by remember { mutableStateOf<Int?>(null) }

    val transition = rememberInfiniteTransition(label = "pip_timing")
    val cursorPos by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1250, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "cursor",
    )

    Surface(
        shape = RoundedCornerShape(18.dp),
        color = TwilightSurface,
        border = BorderStroke(1.5.dp, BurnishedGold.copy(alpha = 0.65f)),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Icon(Icons.Filled.Games, contentDescription = null, tint = BurnishedGold, modifier = Modifier.size(20.dp))
                    Column {
                        Text("Arcane Pip Timing", style = MaterialTheme.typography.titleSmall, color = StarlightWhite, fontWeight = FontWeight.Bold)
                        Text("Tap in the gold zone (3 rounds) • 18–42 Shards", style = MaterialTheme.typography.labelSmall, color = MistLavender)
                    }
                }
                Text("Score: $score", style = MaterialTheme.typography.labelMedium, color = HealGreen)
            }

            // Timing track
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(34.dp)
                    .clip(RoundedCornerShape(17.dp))
                    .background(HealthTrack)
                    .border(1.dp, ArcaneOutline, RoundedCornerShape(17.dp)),
            ) {
                // Target zone (center 36%..64%)
                Box(
                    modifier = Modifier
                        .fillMaxWidth(0.28f)
                        .fillMaxHeight()
                        .align(Alignment.Center)
                        .background(BurnishedGold.copy(alpha = 0.35f)),
                )
                // Moving pip marker
                val alignX = -1f + cursorPos * 2f
                Box(
                    modifier = Modifier
                        .fillMaxWidth(0.06f)
                        .fillMaxHeight()
                        .align(androidx.compose.ui.BiasAlignment(alignX, 0f))
                        .clip(RoundedCornerShape(8.dp))
                        .background(if (running) StarlightWhite else DimRuneGray),
                )
            }

            lastHitLabel?.let { label ->
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelMedium,
                    color = if (label.contains("Perfect")) BurnishedGold else if (label.contains("Good")) HealGreen else MistLavender,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth(),
                )
            }

            if (!running) {
                Button(
                    onClick = {
                        running = true
                        round = 1
                        score = 0
                        earnedReward = null
                        lastHitLabel = "Round 1/3 — Tap LOCK PIP in the gold center!"
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = BurnishedGold, contentColor = ObsidianNight),
                    modifier = Modifier.fillMaxWidth().testTag("pip_timing_start"),
                ) {
                    Text(if (earnedReward != null) "Play Again (+$earnedReward Earned!)" else "Start Pip Timing")
                }
            } else {
                Button(
                    onClick = {
                        val dist = abs(cursorPos - 0.5f)
                        val pts = when {
                            dist <= 0.08f -> {
                                lastHitLabel = "Perfect! +14 Pet Shards!"
                                14
                            }
                            dist <= 0.16f -> {
                                lastHitLabel = "Good hit! +10 Pet Shards"
                                10
                            }
                            else -> {
                                lastHitLabel = "Glancing hit — +6 Pet Shards"
                                6
                            }
                        }
                        val nextScore = score + pts
                        score = nextScore
                        if (round >= 3) {
                            running = false
                            earnedReward = nextScore
                            onComplete(nextScore)
                        } else {
                            round += 1
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = HealGreen, contentColor = ObsidianNight),
                    modifier = Modifier.fillMaxWidth().testTag("pip_timing_tap"),
                ) {
                    Text("LOCK PIP ($round / 3)")
                }
            }
        }
    }
}
