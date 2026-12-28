package com.example.ui.screens

import android.widget.ImageView
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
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
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Pets
import androidx.compose.material.icons.filled.Stars
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.game.HatchOutcome
import com.example.game.PetBreedingRules
import com.example.game.PetCatalog
import com.example.game.PetDef
import com.example.game.WizardProfile
import com.example.ui.components.AnimatedSpriteView
import com.example.ui.components.SchoolBadge
import com.example.ui.theme.ArcaneOutline
import com.example.ui.theme.AstralCyan
import com.example.ui.theme.BurnishedGold
import com.example.ui.theme.DamageRed
import com.example.ui.theme.ElevatedPlum
import com.example.ui.theme.HealGreen
import com.example.ui.theme.MistLavender
import com.example.ui.theme.ObsidianNight
import com.example.ui.theme.StarlightWhite
import com.example.ui.theme.TwilightSurface
import com.example.ui.theme.VelvetSurfaceVariant
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

private val MysticalPurple = Color(0xFFD08BFF)

/**
 * Interactive Pet Breeding & Hatching Sanctuary:
 * - Choose any 2 owned pets for Parent A & B pedestals
 * - Animated arcane incubation egg with energy streams, wobble, and crack burst
 * - Reveals & unlocks exclusive Mystical & Celestial companion pets
 * - Instant Equip button for any hatched mystical companion
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun PetBreedingContent(
    profile: WizardProfile,
    isBusy: Boolean,
    onBreedHatch: (PetDef, PetDef, (Result<HatchOutcome>) -> Unit) -> Unit,
    onEquipPet: (PetDef) -> Unit,
    onInspectPet: (PetDef) -> Unit,
    onGoToPetsShop: () -> Unit,
    onGoToMinigames: () -> Unit,
) {
    val ownedPets = remember(profile.ownedPetIds) {
        profile.ownedPetIds.mapNotNull { PetCatalog.findById(it) }
    }
    val ownedSet = remember(profile.ownedPetIds) { profile.ownedPetIds.toSet() }

    var parentA by remember(ownedPets) {
        mutableStateOf(ownedPets.firstOrNull { it.id == parentAIdSafe(ownedPets) })
    }
    var parentB by remember(ownedPets) {
        mutableStateOf<PetDef?>(null)
    }

    // Keep selected parents valid if owned list updates
    LaunchedEffect(ownedPets) {
        if (parentA != null && parentA!!.id !in ownedSet) parentA = null
        if (parentB != null && parentB!!.id !in ownedSet) parentB = null
    }

    var isHatching by remember { mutableStateOf(false) }
    var hatchProgress by remember { mutableFloatStateOf(0f) }
    var revealedOutcome by remember { mutableStateOf<HatchOutcome?>(null) }

    val haptics = LocalHapticFeedback.current
    val scope = rememberCoroutineScope()

    val canBreed = parentA != null && parentB != null && parentA?.id != parentB?.id &&
        profile.petShards >= PetBreedingRules.BREED_COST_SHARDS && !isBusy && !isHatching

    val predictedOutcome = remember(parentA, parentB, ownedSet) {
        val a = parentA
        val b = parentB
        if (a != null && b != null && a.id != b.id) {
            PetBreedingRules.resolveHatchOutcome(a, b, ownedSet)
        } else null
    }
    val exactRecipe = remember(parentA, parentB) {
        val a = parentA
        val b = parentB
        if (a != null && b != null && a.id != b.id) PetBreedingRules.recipeForPair(a, b) else null
    }

    val infinite = rememberInfiniteTransition(label = "hatch_altar")
    val pulse by infinite.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(1500, easing = LinearEasing), RepeatMode.Reverse),
        label = "egg_pulse",
    )

    Box(modifier = Modifier.fillMaxSize()) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            // 1. Enchanted Hatching Altar
            item {
                Surface(
                    shape = RoundedCornerShape(22.dp),
                    color = TwilightSurface,
                    border = BorderStroke(
                        width = 1.5.dp,
                        color = if (parentA != null && parentB != null) MysticalPurple.copy(alpha = 0.85f) else BurnishedGold.copy(alpha = 0.55f),
                    ),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(
                        modifier = Modifier
                            .background(
                                Brush.verticalGradient(
                                    listOf(
                                        MysticalPurple.copy(alpha = 0.14f),
                                        ObsidianNight.copy(alpha = 0.92f),
                                    )
                                )
                            )
                            .padding(14.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Column {
                                Text(
                                    text = "Mystical Hatchery",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = BurnishedGold,
                                    fontWeight = FontWeight.Bold,
                                )
                                Text(
                                    text = "Fuse 2 pets to hatch mystical companions",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MistLavender,
                                )
                            }
                            Surface(
                                shape = RoundedCornerShape(50),
                                color = AstralCyan.copy(alpha = 0.16f),
                                border = BorderStroke(1.dp, AstralCyan.copy(alpha = 0.6f)),
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                                ) {
                                    Icon(Icons.Filled.Stars, contentDescription = null, tint = AstralCyan, modifier = Modifier.size(13.dp))
                                    Text(
                                        text = "${PetBreedingRules.BREED_COST_SHARDS} / Hatch",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = AstralCyan,
                                        fontWeight = FontWeight.Bold,
                                    )
                                }
                            }
                        }

                        // Parent A -- Energy Beams -- Incubating Egg -- Energy Beams -- Parent B
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            ParentPedestalSlot(
                                label = "Parent A",
                                pet = parentA,
                                badgeColor = BurnishedGold,
                                onClick = {
                                    if (!isHatching) parentA = null
                                },
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("breed_slot_a"),
                            )

                            // Central Arcane Egg with energy beams & crack animation
                            Box(
                                modifier = Modifier
                                    .width(126.dp)
                                    .height(116.dp),
                                contentAlignment = Alignment.Center,
                            ) {
                                ArcaneEggCanvas(
                                    colorA = parentA?.school?.primaryColor ?: ArcaneOutline,
                                    colorB = parentB?.school?.primaryColor ?: ArcaneOutline,
                                    bothSelected = parentA != null && parentB != null,
                                    isHatching = isHatching,
                                    hatchProgress = hatchProgress,
                                    pulse = pulse,
                                    modifier = Modifier.fillMaxSize(),
                                )
                            }

                            ParentPedestalSlot(
                                label = "Parent B",
                                pet = parentB,
                                badgeColor = AstralCyan,
                                onClick = {
                                    if (!isHatching) parentB = null
                                },
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("breed_slot_b"),
                            )
                        }

                        // Live Discovery Preview Strip
                        if (predictedOutcome != null && !isHatching) {
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = if (exactRecipe != null) MysticalPurple.copy(alpha = 0.16f) else VelvetSurfaceVariant,
                                border = BorderStroke(
                                    1.dp,
                                    if (exactRecipe != null) MysticalPurple else ArcaneOutline.copy(alpha = 0.6f),
                                ),
                                modifier = Modifier.fillMaxWidth(),
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.AutoAwesome,
                                        contentDescription = null,
                                        tint = if (exactRecipe != null) MysticalPurple else BurnishedGold,
                                        modifier = Modifier.size(18.dp),
                                    )
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = when {
                                                !predictedOutcome.isNewUnlock -> "All companions unlocked! Celestial duplicate egg"
                                                exactRecipe != null -> "Mystical Recipe Matched: ${predictedOutcome.pet.name}"
                                                else -> "Mystery Fusion: Unlocks ${predictedOutcome.pet.rarity} Companion!"
                                            },
                                            style = MaterialTheme.typography.labelMedium,
                                            color = StarlightWhite,
                                            fontWeight = FontWeight.Bold,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                        )
                                        Text(
                                            text = if (predictedOutcome.isNewUnlock) {
                                                "${predictedOutcome.pet.school.displayName} • ${predictedOutcome.pet.typeLabel} • Guaranteed New Unlock"
                                            } else {
                                                "Refunds +${predictedOutcome.shardRefund} Pet Shards on hatch"
                                            },
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MistLavender,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                        )
                                    }
                                }
                            }
                        }

                        // Primary Breed & Hatch Action CTA
                        Button(
                            onClick = {
                                val a = parentA ?: return@Button
                                val b = parentB ?: return@Button
                                isHatching = true
                                hatchProgress = 0f
                                haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                                onBreedHatch(a, b) { result ->
                                    result.onSuccess { outcome ->
                                        scope.launch {
                                            val steps = 36
                                            repeat(steps) { idx ->
                                                hatchProgress = (idx + 1) / steps.toFloat()
                                                if (idx == 14 || idx == 26) {
                                                    haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                                }
                                                delay(52L)
                                            }
                                            haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                                            isHatching = false
                                            hatchProgress = 0f
                                            revealedOutcome = outcome
                                        }
                                    }.onFailure {
                                        isHatching = false
                                        hatchProgress = 0f
                                    }
                                }
                            },
                            enabled = canBreed,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (exactRecipe != null) MysticalPurple else BurnishedGold,
                                contentColor = ObsidianNight,
                                disabledContainerColor = VelvetSurfaceVariant,
                                disabledContentColor = MistLavender.copy(alpha = 0.6f),
                            ),
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(50.dp)
                                .testTag("breed_hatch_button"),
                        ) {
                            Icon(Icons.Filled.AutoAwesome, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(8.dp))
                            Text(
                                text = when {
                                    isHatching -> "Incubating Egg ${(hatchProgress * 100).toInt()}%..."
                                    ownedPets.size < 2 -> "Need 2 Owned Pets to Breed"
                                    parentA == null || parentB == null -> "Select 2 Pets Below"
                                    profile.petShards < PetBreedingRules.BREED_COST_SHARDS -> "Need ${PetBreedingRules.BREED_COST_SHARDS} Pet Shards"
                                    else -> "Breed & Hatch Egg (${PetBreedingRules.BREED_COST_SHARDS} Shards)"
                                },
                                fontWeight = FontWeight.Bold,
                            )
                        }

                        if (ownedPets.size < 2 || profile.petShards < PetBreedingRules.BREED_COST_SHARDS) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                if (ownedPets.size < 2) {
                                    OutlinedButton(
                                        onClick = onGoToPetsShop,
                                        modifier = Modifier.weight(1f),
                                    ) {
                                        Text("Adopt Pets", color = BurnishedGold)
                                    }
                                }
                                if (profile.petShards < PetBreedingRules.BREED_COST_SHARDS) {
                                    OutlinedButton(
                                        onClick = onGoToMinigames,
                                        modifier = Modifier.weight(1f),
                                    ) {
                                        Text("Earn Pet Shards", color = AstralCyan)
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // 2. Choose 2 Owned Pets
            item {
                Text(
                    text = "Select 2 Parents (${ownedPets.size} Owned)",
                    style = MaterialTheme.typography.titleSmall,
                    color = StarlightWhite,
                    fontWeight = FontWeight.Bold,
                )
            }

            if (ownedPets.isEmpty()) {
                item {
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = TwilightSurface,
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            Icon(Icons.Filled.Pets, contentDescription = null, tint = MistLavender, modifier = Modifier.size(32.dp))
                            Text("Adopt 2 pets from the Pets tab to start breeding mystical companions!", style = MaterialTheme.typography.bodySmall, color = MistLavender, textAlign = TextAlign.Center)
                        }
                    }
                }
            } else {
                items(ownedPets.chunked(2)) { pair ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        pair.forEach { pet ->
                            val isA = parentA?.id == pet.id
                            val isB = parentB?.id == pet.id
                            val slotLabel = when {
                                isA -> "A"
                                isB -> "B"
                                else -> null
                            }
                            val slotColor = if (isA) BurnishedGold else AstralCyan
                            val isEquipped = profile.equippedPetId == pet.id

                            OwnedBreedPetCard(
                                pet = pet,
                                slotLabel = slotLabel,
                                slotColor = slotColor,
                                isEquipped = isEquipped,
                                enabled = !isHatching,
                                onClick = {
                                    when {
                                        isA -> parentA = null
                                        isB -> parentB = null
                                        parentA == null -> parentA = pet
                                        parentB == null -> parentB = pet
                                        else -> parentB = pet
                                    }
                                },
                                modifier = Modifier.weight(1f),
                            )
                        }
                        if (pair.size == 1) Spacer(Modifier.weight(1f))
                    }
                }
            }

            // 3. Mystical & Celestial Hatch Codex (with quick Equip!)
            item {
                Spacer(Modifier.height(4.dp))
                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(
                        text = "Mystical Companion Codex",
                        style = MaterialTheme.typography.titleSmall,
                        color = MysticalPurple,
                        fontWeight = FontWeight.Bold,
                    )
                    Text(
                        text = "${PetCatalog.mysticalPets.count { it.id in ownedSet }} / ${PetCatalog.mysticalPets.size} Mystical pets unlocked via breeding",
                        style = MaterialTheme.typography.labelSmall,
                        color = MistLavender,
                    )
                }
            }

            items(PetBreedingRules.recipes, key = { it.id }) { recipe ->
                val resultPet = recipe.resultPet ?: return@items
                val isOwned = resultPet.id in ownedSet
                val isEquipped = profile.equippedPetId == resultPet.id && isOwned
                val hasBothParents = recipe.parentAId in ownedSet && recipe.parentBId in ownedSet

                MysticalRecipeCard(
                    resultPet = resultPet,
                    parentA = recipe.parentA,
                    parentB = recipe.parentB,
                    hintLabel = recipe.hintLabel,
                    isOwned = isOwned,
                    isEquipped = isEquipped,
                    hasBothParents = hasBothParents,
                    isBusy = isBusy || isHatching,
                    onLoadRecipe = {
                        if (recipe.parentA != null && recipe.parentB != null && hasBothParents) {
                            parentA = recipe.parentA
                            parentB = recipe.parentB
                        }
                    },
                    onEquip = { onEquipPet(resultPet) },
                    onInspect = { onInspectPet(resultPet) },
                )
            }

            item { Spacer(Modifier.height(18.dp)) }
        }

        // Dramatic Hatched Companion Celebration Modal
        AnimatedVisibility(
            visible = revealedOutcome != null,
            enter = fadeIn() + scaleIn(spring(dampingRatio = 0.65f)),
            exit = fadeOut() + scaleOut(),
        ) {
            revealedOutcome?.let { outcome ->
                HatchedRevealOverlay(
                    outcome = outcome,
                    alreadyEquipped = profile.equippedPetId == outcome.pet.id,
                    onEquipNow = {
                        onEquipPet(outcome.pet)
                        revealedOutcome = null
                    },
                    onClose = { revealedOutcome = null },
                )
            }
        }
    }
}

private fun parentAIdSafe(owned: List<PetDef>): String? = owned.firstOrNull()?.id

@Composable
private fun ParentPedestalSlot(
    label: String,
    pet: PetDef?,
    badgeColor: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = if (pet != null) ObsidianNight.copy(alpha = 0.9f) else VelvetSurfaceVariant.copy(alpha = 0.6f),
        border = BorderStroke(
            width = if (pet != null) 1.8.dp else 1.dp,
            color = if (pet != null) badgeColor else ArcaneOutline.copy(alpha = 0.65f),
        ),
        modifier = modifier
            .height(114.dp)
            .clickable(enabled = pet != null, onClick = onClick),
    ) {
        Column(
            modifier = Modifier.padding(6.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
        ) {
            if (pet != null) {
                Box(
                    modifier = Modifier
                        .size(56.dp)
                        .clip(CircleShape)
                        .background(pet.school.containerColor)
                        .border(1.5.dp, pet.school.primaryColor, CircleShape),
                ) {
                    AnimatedSpriteView(
                        assetGifPath = pet.animatedGifAsset,
                        fallbackRes = pet.portraitRes,
                        contentDescription = pet.name,
                        scaleType = ImageView.ScaleType.FIT_CENTER,
                        modifier = Modifier.fillMaxSize().padding(2.dp),
                    )
                }
                Spacer(Modifier.height(4.dp))
                Text(
                    text = pet.name,
                    style = MaterialTheme.typography.labelSmall,
                    color = StarlightWhite,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    textAlign = TextAlign.Center,
                )
                Text(
                    text = "Tap to clear",
                    style = MaterialTheme.typography.labelSmall,
                    color = badgeColor,
                )
            } else {
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .clip(CircleShape)
                        .background(ObsidianNight.copy(alpha = 0.5f)),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(Icons.Filled.Add, contentDescription = label, tint = badgeColor.copy(alpha = 0.8f))
                }
                Spacer(Modifier.height(6.dp))
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelSmall,
                    color = MistLavender,
                    fontWeight = FontWeight.SemiBold,
                )
            }
        }
    }
}

@Composable
private fun ArcaneEggCanvas(
    colorA: Color,
    colorB: Color,
    bothSelected: Boolean,
    isHatching: Boolean,
    hatchProgress: Float,
    pulse: Float,
    modifier: Modifier = Modifier,
) {
    Canvas(modifier = modifier) {
        val cx = size.width * 0.5f
        val cy = size.height * 0.5f

        // Parent energy beams converging into the egg
        drawLine(
            color = colorA.copy(alpha = if (bothSelected) 0.72f + pulse * 0.25f else 0.28f),
            start = Offset(0f, cy),
            end = Offset(cx - 24f, cy),
            strokeWidth = if (isHatching) 5f else 3f,
            cap = StrokeCap.Round,
        )
        drawLine(
            color = colorB.copy(alpha = if (bothSelected) 0.72f + pulse * 0.25f else 0.28f),
            start = Offset(size.width, cy),
            end = Offset(cx + 24f, cy),
            strokeWidth = if (isHatching) 5f else 3f,
            cap = StrokeCap.Round,
        )

        // Mystical halo glow behind the egg
        val glowR = 38f + pulse * 10f + hatchProgress * 28f
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(
                    (if (isHatching) BurnishedGold else if (bothSelected) MysticalPurple else AstralCyan).copy(alpha = 0.45f + hatchProgress * 0.4f),
                    Color.Transparent,
                ),
                center = Offset(cx, cy),
                radius = glowR,
            ),
            radius = glowR,
            center = Offset(cx, cy),
        )

        val wobbleDeg = if (isHatching) {
            sin(hatchProgress * 34f * PI.toFloat()) * (6f + hatchProgress * 18f)
        } else if (bothSelected) {
            sin(pulse * PI.toFloat()) * 4f
        } else {
            0f
        }

        rotate(degrees = wobbleDeg, pivot = Offset(cx, cy + 18f)) {
            val eggW = 54f
            val eggH = 72f
            val eggPath = Path().apply {
                moveTo(cx, cy - eggH * 0.52f)
                cubicTo(
                    cx + eggW * 0.55f, cy - eggH * 0.46f,
                    cx + eggW * 0.65f, cy + eggH * 0.44f,
                    cx, cy + eggH * 0.48f,
                )
                cubicTo(
                    cx - eggW * 0.65f, cy + eggH * 0.44f,
                    cx - eggW * 0.55f, cy - eggH * 0.46f,
                    cx, cy - eggH * 0.52f,
                )
                close()
            }
            drawPath(
                path = eggPath,
                brush = Brush.linearGradient(
                    colors = if (bothSelected) listOf(colorA, Color(0xFF2B204A), colorB) else listOf(Color(0xFF473A6B), Color(0xFF1F1936)),
                    start = Offset(cx - 28f, cy - 34f),
                    end = Offset(cx + 28f, cy + 34f),
                ),
            )
            drawPath(
                path = eggPath,
                color = if (isHatching) BurnishedGold else StarlightWhite.copy(alpha = 0.72f),
                style = Stroke(width = if (isHatching) 3f else 2f),
            )

            // Rune speckles on the shell
            drawCircle(color = BurnishedGold.copy(alpha = 0.75f), radius = 4f, center = Offset(cx - 9f, cy - 8f))
            drawCircle(color = AstralCyan.copy(alpha = 0.8f), radius = 3.2f, center = Offset(cx + 11f, cy + 6f))
            drawCircle(color = MysticalPurple.copy(alpha = 0.85f), radius = 2.8f, center = Offset(cx - 4f, cy + 16f))

            // Glowing crack lines during incubation!
            if (isHatching && hatchProgress > 0.2f) {
                val crack = Path().apply {
                    moveTo(cx - 10f, cy - 10f)
                    lineTo(cx, cy - 2f)
                    lineTo(cx + 9f, cy - 9f)
                    if (hatchProgress > 0.48f) {
                        moveTo(cx, cy - 2f)
                        lineTo(cx - 4f, cy + 10f)
                        lineTo(cx + 10f, cy + 18f)
                    }
                    if (hatchProgress > 0.74f) {
                        moveTo(cx - 4f, cy + 10f)
                        lineTo(cx - 16f, cy + 14f)
                    }
                }
                drawPath(
                    path = crack,
                    color = StarlightWhite.copy(alpha = hatchProgress),
                    style = Stroke(width = 3.2f, cap = StrokeCap.Round),
                )
            }
        }

        // Orbiting sparkles when both parents are ready or hatching
        if (bothSelected || isHatching) {
            val count = if (isHatching) 8 else 4
            repeat(count) { i ->
                val ang = (pulse * 2f * PI + i * (2f * PI / count)).toFloat()
                val orbit = if (isHatching) 46f + hatchProgress * 18f else 44f
                val sx = cx + cos(ang) * orbit
                val sy = cy + sin(ang) * orbit * 0.72f
                drawCircle(
                    color = if (i % 2 == 0) BurnishedGold else StarlightWhite,
                    radius = if (isHatching) 3.8f else 2.5f,
                    center = Offset(sx, sy),
                )
            }
        }
    }
}

@Composable
private fun OwnedBreedPetCard(
    pet: PetDef,
    slotLabel: String?,
    slotColor: Color,
    isEquipped: Boolean,
    enabled: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = if (slotLabel != null) slotColor.copy(alpha = 0.14f) else VelvetSurfaceVariant,
        border = BorderStroke(
            width = if (slotLabel != null) 2.dp else 1.dp,
            color = slotLabel?.let { slotColor } ?: pet.school.primaryColor.copy(alpha = 0.45f),
        ),
        modifier = modifier
            .clickable(enabled = enabled, onClick = onClick)
            .testTag("breed_pick_${pet.id}"),
    ) {
        Column(
            modifier = Modifier.padding(10.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(68.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(ObsidianNight),
            ) {
                AnimatedSpriteView(
                    assetGifPath = pet.animatedGifAsset,
                    fallbackRes = pet.portraitRes,
                    contentDescription = pet.name,
                    scaleType = ImageView.ScaleType.FIT_CENTER,
                    modifier = Modifier.fillMaxSize().padding(2.dp),
                )
                if (slotLabel != null) {
                    Surface(
                        shape = CircleShape,
                        color = slotColor,
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .padding(4.dp)
                            .size(22.dp),
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Text(
                                text = slotLabel,
                                style = MaterialTheme.typography.labelSmall,
                                color = ObsidianNight,
                                fontWeight = FontWeight.Bold,
                            )
                        }
                    }
                } else if (pet.isHatchOnly) {
                    Surface(
                        shape = RoundedCornerShape(6.dp),
                        color = MysticalPurple.copy(alpha = 0.85f),
                        modifier = Modifier.align(Alignment.TopStart).padding(4.dp),
                    ) {
                        Text(
                            text = "MYSTIC",
                            style = MaterialTheme.typography.labelSmall,
                            color = ObsidianNight,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 4.dp, vertical = 1.dp),
                        )
                    }
                }
                if (isEquipped) {
                    Surface(
                        shape = RoundedCornerShape(6.dp),
                        color = HealGreen,
                        modifier = Modifier.align(Alignment.BottomEnd).padding(4.dp),
                    ) {
                        Text(
                            text = "ON",
                            style = MaterialTheme.typography.labelSmall,
                            color = ObsidianNight,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 5.dp, vertical = 1.dp),
                        )
                    }
                }
            }
            Text(
                text = pet.name,
                style = MaterialTheme.typography.labelMedium,
                color = StarlightWhite,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            SchoolBadge(school = pet.school, compact = true)
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun MysticalRecipeCard(
    resultPet: PetDef,
    parentA: PetDef?,
    parentB: PetDef?,
    hintLabel: String,
    isOwned: Boolean,
    isEquipped: Boolean,
    hasBothParents: Boolean,
    isBusy: Boolean,
    onLoadRecipe: () -> Unit,
    onEquip: () -> Unit,
    onInspect: () -> Unit,
) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = TwilightSurface,
        border = BorderStroke(
            width = if (isEquipped) 2.dp else 1.dp,
            color = when {
                isEquipped -> BurnishedGold
                isOwned -> HealGreen.copy(alpha = 0.7f)
                else -> MysticalPurple.copy(alpha = 0.5f)
            },
        ),
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onInspect)
            .testTag("mystical_codex_${resultPet.id}"),
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Box(
                modifier = Modifier
                    .size(64.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(ObsidianNight)
                    .border(1.dp, MysticalPurple.copy(alpha = 0.6f), RoundedCornerShape(12.dp)),
                contentAlignment = Alignment.Center,
            ) {
                AnimatedSpriteView(
                    assetGifPath = resultPet.animatedGifAsset,
                    fallbackRes = resultPet.portraitRes,
                    contentDescription = resultPet.name,
                    scaleType = ImageView.ScaleType.FIT_CENTER,
                    modifier = Modifier.fillMaxSize().padding(3.dp),
                )
                if (!isOwned) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(ObsidianNight.copy(alpha = 0.5f)),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(Icons.Filled.Lock, contentDescription = "Locked", tint = MysticalPurple, modifier = Modifier.size(20.dp))
                    }
                }
            }
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Text(
                        text = resultPet.name,
                        style = MaterialTheme.typography.titleSmall,
                        color = StarlightWhite,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f, fill = false),
                    )
                    Surface(
                        shape = RoundedCornerShape(6.dp),
                        color = MysticalPurple.copy(alpha = 0.2f),
                    ) {
                        Text(
                            text = resultPet.rarity,
                            style = MaterialTheme.typography.labelSmall,
                            color = MysticalPurple,
                            modifier = Modifier.padding(horizontal = 5.dp, vertical = 1.dp),
                        )
                    }
                }
                Text(
                    text = if (parentA != null && parentB != null) {
                        "${parentA.name.substringBefore(" ")} + ${parentB.name.substringBefore(" ")} ($hintLabel)"
                    } else hintLabel,
                    style = MaterialTheme.typography.labelSmall,
                    color = AstralCyan,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                FlowRow(horizontalArrangement = Arrangement.spacedBy(4.dp), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    resultPet.magicStats.toStatChips().take(3).forEach { chip ->
                        Text(text = chip, style = MaterialTheme.typography.labelSmall, color = MistLavender)
                    }
                }
            }
            when {
                isEquipped -> {
                    Icon(Icons.Filled.CheckCircle, contentDescription = "Equipped", tint = BurnishedGold, modifier = Modifier.size(26.dp))
                }
                isOwned -> {
                    Button(
                        onClick = onEquip,
                        enabled = !isBusy,
                        colors = ButtonDefaults.buttonColors(containerColor = HealGreen, contentColor = ObsidianNight),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                        modifier = Modifier.height(48.dp),
                    ) {
                        Text("Equip", fontWeight = FontWeight.Bold)
                    }
                }
                hasBothParents -> {
                    OutlinedButton(
                        onClick = onLoadRecipe,
                        enabled = !isBusy,
                        border = BorderStroke(1.dp, MysticalPurple),
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                        modifier = Modifier.height(48.dp),
                    ) {
                        Text("Load", color = MysticalPurple, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun HatchedRevealOverlay(
    outcome: HatchOutcome,
    alreadyEquipped: Boolean,
    onEquipNow: () -> Unit,
    onClose: () -> Unit,
) {
    val pet = outcome.pet
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(ObsidianNight.copy(alpha = 0.82f))
            .clickable(onClick = onClose),
        contentAlignment = Alignment.Center,
    ) {
        Surface(
            shape = RoundedCornerShape(26.dp),
            color = ElevatedPlum,
            border = BorderStroke(2.dp, BurnishedGold),
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp)
                .widthIn(max = 380.dp)
                .clickable(enabled = false) {},
        ) {
            Column(
                modifier = Modifier.padding(20.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = MysticalPurple.copy(alpha = 0.25f),
                    ) {
                        Text(
                            text = if (outcome.isNewUnlock) "NEW ${pet.rarity.uppercase()}!" else "CELESTIAL HATCH",
                            style = MaterialTheme.typography.labelSmall,
                            color = MysticalPurple,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                        )
                    }
                    IconButton(onClick = onClose) {
                        Icon(Icons.Filled.Close, contentDescription = "Close", tint = StarlightWhite)
                    }
                }

                Box(
                    modifier = Modifier
                        .size(124.dp)
                        .clip(CircleShape)
                        .background(
                            Brush.radialGradient(
                                listOf(pet.school.primaryColor.copy(alpha = 0.45f), ObsidianNight)
                            )
                        )
                        .border(2.5.dp, BurnishedGold, CircleShape),
                    contentAlignment = Alignment.Center,
                ) {
                    AnimatedSpriteView(
                        assetGifPath = pet.animatedGifAsset,
                        fallbackRes = pet.portraitRes,
                        contentDescription = pet.name,
                        scaleType = ImageView.ScaleType.FIT_CENTER,
                        modifier = Modifier.fillMaxSize().padding(8.dp),
                    )
                }

                Text(
                    text = pet.name,
                    style = MaterialTheme.typography.headlineSmall,
                    color = BurnishedGold,
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Center,
                )
                SchoolBadge(school = pet.school, compact = true)
                Text(
                    text = pet.lore,
                    style = MaterialTheme.typography.bodySmall,
                    color = MistLavender,
                    textAlign = TextAlign.Center,
                )

                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp, Alignment.CenterHorizontally),
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    pet.magicStats.toStatChips().forEach { chip ->
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = TwilightSurface,
                        ) {
                            Text(
                                text = chip,
                                style = MaterialTheme.typography.labelSmall,
                                color = AstralCyan,
                                fontWeight = FontWeight.SemiBold,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                            )
                        }
                    }
                }

                pet.grantedSpells().firstOrNull()?.let { spell ->
                    Text(
                        text = "Bonus Card: ${spell.name} (${spell.pipCost} pip)",
                        style = MaterialTheme.typography.labelMedium,
                        color = BurnishedGold,
                        fontWeight = FontWeight.Bold,
                    )
                }

                if (!outcome.isNewUnlock && outcome.shardRefund > 0) {
                    Text(
                        text = "Refunded +${outcome.shardRefund} Pet Shards!",
                        style = MaterialTheme.typography.labelMedium,
                        color = HealGreen,
                        fontWeight = FontWeight.Bold,
                    )
                }

                Spacer(Modifier.height(2.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    OutlinedButton(
                        onClick = onClose,
                        modifier = Modifier.weight(1f).height(48.dp),
                    ) {
                        Text("Close", color = MistLavender)
                    }
                    Button(
                        onClick = onEquipNow,
                        enabled = !alreadyEquipped,
                        colors = ButtonDefaults.buttonColors(containerColor = HealGreen, contentColor = ObsidianNight),
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("hatch_equip_now_button"),
                    ) {
                        Text(if (alreadyEquipped) "Equipped" else "Equip Now", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}
