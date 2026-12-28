package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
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
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Storefront
import androidx.compose.material.icons.filled.Style
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material.icons.filled.Pets
import com.example.game.CampaignCatalog
import com.example.game.CampaignStage
import com.example.game.CustomArtRegistry
import com.example.game.School
import com.example.game.SchoolMasteryCatalog
import com.example.game.TournamentCatalog
import com.example.game.WizardProfile
import com.example.ui.components.AnimatedSpriteView
import com.example.ui.components.AsyncDrawableImage
import com.example.ui.components.SchoolBadge
import com.example.ui.components.SchoolEmblemCircle
import com.example.ui.components.ShardBalancePill
import com.example.ui.theme.ArcaneOutline
import com.example.ui.theme.AstralCyan
import com.example.ui.theme.BurnishedGold
import com.example.ui.theme.ElevatedPlum
import com.example.ui.theme.HealGreen
import com.example.ui.theme.MistLavender
import com.example.ui.theme.ObsidianNight
import com.example.ui.theme.StarlightWhite
import com.example.ui.theme.TwilightSurface
import com.example.ui.theme.VelvetSurfaceVariant

@Composable
fun CitadelHomeScreen(
    profile: WizardProfile,
    onStartCampaignStage: (String) -> Unit,
    onGoToCampaign: () -> Unit,
    onGoToQuests: () -> Unit,
    onGoToFriends: () -> Unit,
    onGoToDeck: () -> Unit,
    onGoToArmory: () -> Unit,
    onGoToPetGuild: () -> Unit = {},
    onGoToTournament: () -> Unit = {},
    onExploreHub: () -> Unit = {},
    onUpdateIdentity: (String, School) -> Unit,
    onSignOut: () -> Unit,
    onSecretDevTrigger: () -> Unit = {},
    modifier: Modifier = Modifier,
) {
    var showEditDialog by remember { mutableStateOf(false) }
    var showMasteryDialog by remember { mutableStateOf(false) }
    var secretTapCount by remember { mutableStateOf(0) }
    var lastSecretTapMs by remember { mutableStateOf(0L) }
    val clearedCount = profile.soloCleared.toInt().coerceIn(0, CampaignCatalog.stages.size)
    val nextStage = CampaignCatalog.stages.firstOrNull { it.stageNumber > clearedCount }
        ?: CampaignCatalog.stages.first()
    val unclaimedCount = remember(profile) { profile.unclaimedRewardCount() }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(ObsidianNight),
        contentAlignment = Alignment.TopCenter,
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 720.dp),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            // Wizard Header Crest
            item {
                Surface(
                    shape = RoundedCornerShape(22.dp),
                    color = TwilightSurface,
                    border = BorderStroke(1.dp, ArcaneOutline),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Box(
                                modifier = Modifier.clickable(
                                    interactionSource = remember { androidx.compose.foundation.interaction.MutableInteractionSource() },
                                    indication = null,
                                ) {
                                    val now = System.currentTimeMillis()
                                    val next = if (now - lastSecretTapMs <= 2200L) secretTapCount + 1 else 1
                                    lastSecretTapMs = now
                                    if (next >= 7) {
                                        secretTapCount = 0
                                        onSecretDevTrigger()
                                    } else {
                                        secretTapCount = next
                                    }
                                },
                            ) {
                                SchoolEmblemCircle(school = profile.parsedSchool, size = 50.dp)
                            }
                            Spacer(Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = profile.wizardName,
                                    style = MaterialTheme.typography.titleLarge,
                                    color = StarlightWhite,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                                Spacer(Modifier.height(3.dp))
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                ) {
                                    SchoolBadge(school = profile.parsedSchool, compact = true)
                                    Text(
                                        text = "Lvl ${profile.level}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MistLavender,
                                    )
                                }
                            }
                            IconButton(
                                onClick = { showEditDialog = true },
                                modifier = Modifier.testTag("edit_wizard_button"),
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Edit,
                                    contentDescription = "Edit wizard name and school",
                                    tint = MistLavender,
                                )
                            }
                            IconButton(
                                onClick = onSignOut,
                                modifier = Modifier.testTag("sign_out_button"),
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.Logout,
                                    contentDescription = stringResource(R.string.sign_out),
                                    tint = MistLavender,
                                )
                            }
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            ShardBalancePill(shards = profile.shards)
                            Text(
                                text = "${profile.xp} XP • ${profile.parsedSchool.traitLabel}",
                                style = MaterialTheme.typography.labelSmall,
                                color = MistLavender,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                    }
                }
            }

            // Hero Campaign Banner
            item {
                Surface(
                    shape = RoundedCornerShape(24.dp),
                    border = BorderStroke(1.dp, BurnishedGold.copy(alpha = 0.4f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .aspectRatio(16f / 9f),
                ) {
                    Box(modifier = Modifier.fillMaxSize()) {
                        AsyncDrawableImage(
                            resId = R.drawable.img_hero_citadel,
                            contentDescription = "Floating arcane citadel arena",
                            modifier = Modifier.fillMaxSize(),
                        )
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(
                                    Brush.verticalGradient(
                                        0.0f to ObsidianNight.copy(alpha = 0.1f),
                                        0.5f to ObsidianNight.copy(alpha = 0.45f),
                                        1.0f to ObsidianNight.copy(alpha = 0.94f),
                                    )
                                ),
                        )
                        Column(
                            modifier = Modifier
                                .align(Alignment.BottomStart)
                                .padding(18.dp),
                        ) {
                            Text(
                                text = "CAMPAIGN • STAGE ${nextStage.romanNumeral}",
                                style = MaterialTheme.typography.labelSmall,
                                color = BurnishedGold,
                            )
                            Text(
                                text = nextStage.chapterTitle,
                                style = MaterialTheme.typography.headlineMedium,
                                color = StarlightWhite,
                            )
                            Spacer(Modifier.height(10.dp))
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Button(
                                    onClick = { onStartCampaignStage(nextStage.id) },
                                    shape = RoundedCornerShape(14.dp),
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = BurnishedGold,
                                        contentColor = ObsidianNight,
                                    ),
                                    modifier = Modifier
                                        .height(48.dp)
                                        .testTag("quick_solo_button"),
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.PlayArrow,
                                        contentDescription = null,
                                        modifier = Modifier.size(18.dp),
                                    )
                                    Spacer(Modifier.width(4.dp))
                                    Text("Play ${nextStage.romanNumeral}", maxLines = 1)
                                }
                                OutlinedButton(
                                    onClick = onExploreHub,
                                    shape = RoundedCornerShape(14.dp),
                                    border = BorderStroke(1.5.dp, AstralCyan),
                                    modifier = Modifier
                                        .height(48.dp)
                                        .testTag("explore_hub_button"),
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.Explore,
                                        contentDescription = null,
                                        tint = AstralCyan,
                                        modifier = Modifier.size(18.dp),
                                    )
                                    Spacer(Modifier.width(5.dp))
                                    Text("Explore Hub", color = AstralCyan, maxLines = 1)
                                }
                            }
                        }
                    }
                }
            }

            // Stats Strip
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    StatPillCard("Wins", profile.wins.toString(), Modifier.weight(1f))
                    StatPillCard("Campaign", "$clearedCount/${CampaignCatalog.stages.size}", Modifier.weight(1f))
                    StatPillCard("Upgrades", profile.parsedUpgrades.size.toString(), Modifier.weight(1f))
                    StatPillCard("HP", "${profile.effectiveMaxHp()}", Modifier.weight(1f))
                }
            }

            // School Mastery Progression Card
            item {
                SchoolMasteryOverviewCard(
                    profile = profile,
                    onOpenCodex = { showMasteryDialog = true },
                )
            }

            // Quests Shortcut Banner
            item {
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = if (unclaimedCount > 0) BurnishedGold.copy(alpha = 0.16f) else VelvetSurfaceVariant,
                    border = BorderStroke(
                        1.dp,
                        if (unclaimedCount > 0) BurnishedGold else ArcaneOutline,
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable(onClick = onGoToQuests)
                        .testTag("card_quests_shortcut"),
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Filled.EmojiEvents,
                            contentDescription = "Quests and achievements",
                            tint = BurnishedGold,
                            modifier = Modifier.size(28.dp),
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Daily Quests & Achievements",
                                style = MaterialTheme.typography.titleMedium,
                                color = StarlightWhite,
                            )
                            Text(
                                text = if (unclaimedCount > 0) {
                                    "$unclaimedCount reward(s) ready to claim!"
                                } else {
                                    "Complete spell combos for extra Astral Shards"
                                },
                                style = MaterialTheme.typography.bodySmall,
                                color = if (unclaimedCount > 0) BurnishedGold else MistLavender,
                            )
                        }
                        if (unclaimedCount > 0) {
                            Surface(
                                shape = CircleShape,
                                color = BurnishedGold,
                            ) {
                                Text(
                                    text = unclaimedCount.toString(),
                                    style = MaterialTheme.typography.labelMedium,
                                    color = ObsidianNight,
                                    modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp),
                                )
                            }
                        }
                    }
                }
            }

            // Quick Actions: Friends Room & Deck Forge
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Surface(
                        shape = RoundedCornerShape(18.dp),
                        color = VelvetSurfaceVariant,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.secondary.copy(alpha = 0.45f)),
                        modifier = Modifier
                            .weight(1f)
                            .clickable(onClick = onGoToFriends)
                            .testTag("card_friends_duel"),
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Icon(
                                imageVector = Icons.Filled.Groups,
                                contentDescription = "Friends duels",
                                tint = MaterialTheme.colorScheme.secondary,
                                modifier = Modifier.size(26.dp),
                            )
                            Spacer(Modifier.height(8.dp))
                            Text(
                                text = "Duel Friends",
                                style = MaterialTheme.typography.titleMedium,
                                color = StarlightWhite,
                            )
                            Text(
                                text = "Share a 6-char room code",
                                style = MaterialTheme.typography.bodySmall,
                                color = MistLavender,
                            )
                        }
                    }

                    Surface(
                        shape = RoundedCornerShape(18.dp),
                        color = VelvetSurfaceVariant,
                        border = BorderStroke(1.dp, BurnishedGold.copy(alpha = 0.45f)),
                        modifier = Modifier
                            .weight(1f)
                            .clickable(onClick = onGoToDeck)
                            .testTag("card_edit_deck"),
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Icon(
                                imageVector = Icons.Filled.Style,
                                contentDescription = "Deck and card forge",
                                tint = BurnishedGold,
                                modifier = Modifier.size(26.dp),
                            )
                            Spacer(Modifier.height(8.dp))
                            Text(
                                text = "Deck & Forge",
                                style = MaterialTheme.typography.titleMedium,
                                color = StarlightWhite,
                            )
                            Text(
                                text = "Upgrade cards & perks",
                                style = MaterialTheme.typography.bodySmall,
                                color = MistLavender,
                            )
                        }
                    }
                }
            }

            // Arcane Shop & Armory Shortcut Card
            item {
                val equippedCount = profile.equippedGearItems().size
                val bonusCardCount = profile.gearGrantedSpells().size
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = VelvetSurfaceVariant,
                    border = BorderStroke(1.dp, BurnishedGold.copy(alpha = 0.55f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable(onClick = onGoToArmory)
                        .testTag("card_shop_armory"),
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Storefront,
                            contentDescription = "Arcane shop and armory",
                            tint = BurnishedGold,
                            modifier = Modifier.size(28.dp),
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Arcane Shop & Armory",
                                style = MaterialTheme.typography.titleMedium,
                                color = StarlightWhite,
                            )
                            Text(
                                text = "Gear, Staffs, Wands & Mage Books • $equippedCount/5 Equipped" +
                                    if (bonusCardCount > 0) " • +$bonusCardCount Spell(s)" else "",
                                style = MaterialTheme.typography.bodySmall,
                                color = MistLavender,
                            )
                        }
                        Text(
                            text = "Open",
                            style = MaterialTheme.typography.labelLarge,
                            color = BurnishedGold,
                        )
                    }
                }
            }

            // Weekly Ranked Tournament Banner Card
            item {
                val weeklyCup = remember { TournamentCatalog.currentWeeklyTournament() }
                val tourneyUnclaimed = remember(profile, weeklyCup) {
                    TournamentCatalog.unclaimedRewardCount(profile, weeklyCup)
                }
                val tier = profile.tournamentTier
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = if (tourneyUnclaimed > 0) BurnishedGold.copy(alpha = 0.16f) else VelvetSurfaceVariant,
                    border = BorderStroke(
                        1.2.dp,
                        if (tourneyUnclaimed > 0) BurnishedGold else tier.badgeColor.copy(alpha = 0.65f),
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable(onClick = onGoToTournament)
                        .testTag("card_weekly_tournament"),
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Filled.EmojiEvents,
                            contentDescription = "Weekly Ranked Tournament",
                            tint = BurnishedGold,
                            modifier = Modifier.size(30.dp),
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = weeklyCup.cupName,
                                style = MaterialTheme.typography.titleMedium,
                                color = StarlightWhite,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                            Text(
                                text = "${tier.displayName} • ${profile.tournamentRating} Rtg • ${weeklyCup.daysLeft}d ${weeklyCup.hoursLeft}h left",
                                style = MaterialTheme.typography.bodySmall,
                                color = if (tourneyUnclaimed > 0) BurnishedGold else tier.badgeColor,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                        if (tourneyUnclaimed > 0) {
                            Surface(
                                shape = CircleShape,
                                color = BurnishedGold,
                            ) {
                                Text(
                                    text = tourneyUnclaimed.toString(),
                                    style = MaterialTheme.typography.labelMedium,
                                    color = ObsidianNight,
                                    modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp),
                                )
                            }
                        } else {
                            Text(
                                text = "Compete",
                                style = MaterialTheme.typography.labelLarge,
                                color = BurnishedGold,
                            )
                        }
                    }
                }
            }

            // Pet Guild Sanctuary Card
            item {
                val equippedPet = profile.equippedPet()
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = VelvetSurfaceVariant,
                    border = BorderStroke(1.dp, AstralCyan.copy(alpha = 0.6f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable(onClick = onGoToPetGuild)
                        .testTag("card_pet_guild"),
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Pets,
                            contentDescription = "Pet Guild",
                            tint = AstralCyan,
                            modifier = Modifier.size(28.dp),
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Pet Guild & Hatchery",
                                style = MaterialTheme.typography.titleMedium,
                                color = StarlightWhite,
                            )
                            Text(
                                text = when {
                                    !profile.petGuildUnlocked -> "Complete 3 trials to unlock"
                                    equippedPet != null -> "${equippedPet.name} • ${profile.petShards} Pet Shards"
                                    else -> "Adopt, hatch mystical pets & earn Pet Shards"
                                },
                                style = MaterialTheme.typography.bodySmall,
                                color = AstralCyan,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                    }
                }
            }

            // Campaign Preview Header
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = "Campaign Stages",
                        style = MaterialTheme.typography.headlineMedium,
                        color = StarlightWhite,
                    )
                    TextButton(
                        onClick = onGoToCampaign,
                        modifier = Modifier.testTag("view_all_campaign_button"),
                    ) {
                        Text("View All", color = BurnishedGold)
                    }
                }
            }

            items(CampaignCatalog.stages.take(3), key = { it.id }) { stage ->
                val isCleared = stage.stageNumber <= clearedCount
                val isUnlocked = stage.stageNumber <= (clearedCount + 1)
                CompactStageCard(
                    stage = stage,
                    isCleared = isCleared,
                    isUnlocked = isUnlocked,
                    onClick = { if (isUnlocked) onStartCampaignStage(stage.id) },
                )
            }

            item { Spacer(Modifier.height(16.dp)) }
        }
    }

    if (showEditDialog) {
        EditWizardDialog(
            currentName = profile.wizardName,
            currentSchool = profile.parsedSchool,
            onDismiss = { showEditDialog = false },
            onConfirm = { newName, newSchool ->
                showEditDialog = false
                onUpdateIdentity(newName, newSchool)
            },
        )
    }

    if (showMasteryDialog) {
        SchoolMasteryCodexDialog(
            profile = profile,
            onDismiss = { showMasteryDialog = false },
        )
    }
}

@Composable
private fun SchoolMasteryOverviewCard(
    profile: WizardProfile,
    onOpenCodex: () -> Unit,
) {
    Surface(
        shape = RoundedCornerShape(20.dp),
        color = TwilightSurface,
        border = BorderStroke(1.dp, ArcaneOutline),
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onOpenCodex)
            .testTag("card_school_mastery"),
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
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Icon(
                        imageVector = Icons.Filled.AutoAwesome,
                        contentDescription = null,
                        tint = BurnishedGold,
                        modifier = Modifier.size(18.dp),
                    )
                    Text(
                        text = "School Mastery & Perks",
                        style = MaterialTheme.typography.titleMedium,
                        color = StarlightWhite,
                    )
                }
                Text(
                    text = "View Perks",
                    style = MaterialTheme.typography.labelSmall,
                    color = BurnishedGold,
                )
            }
            School.entries.chunked(2).forEach { pair ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    pair.forEach { school ->
                        val ms = profile.masteryStateFor(school)
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = school.containerColor.copy(alpha = 0.72f),
                            border = BorderStroke(1.dp, school.primaryColor.copy(alpha = 0.45f)),
                            modifier = Modifier.weight(1f),
                        ) {
                            Column(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                                verticalArrangement = Arrangement.spacedBy(4.dp),
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Text(
                                        text = school.shortName,
                                        style = MaterialTheme.typography.labelMedium,
                                        color = school.glowColor,
                                    )
                                    Text(
                                        text = "R${ms.rank} ${ms.title}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = BurnishedGold,
                                    )
                                }
                                LinearProgressIndicator(
                                    progress = { ms.progressFraction },
                                    color = school.primaryColor,
                                    trackColor = ObsidianNight,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(5.dp)
                                        .clip(RoundedCornerShape(50)),
                                )
                                Text(
                                    text = if (ms.isMaxRank) {
                                        "Max (${ms.points} pts)"
                                    } else {
                                        "${ms.points}/${ms.nextTierPoints} pts"
                                    },
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MistLavender,
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SchoolMasteryCodexDialog(
    profile: WizardProfile,
    onDismiss: () -> Unit,
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = ElevatedPlum,
        title = {
            Text(
                text = "School Mastery Codex",
                style = MaterialTheme.typography.headlineMedium,
                color = BurnishedGold,
            )
        },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Text(
                    text = "Cast spells of any school in duels to earn mastery points and unlock permanent passive perks.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MistLavender,
                )
                School.entries.forEach { school ->
                    val ms = profile.masteryStateFor(school)
                    val tiers = SchoolMasteryCatalog.tiersFor(school)
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = TwilightSurface,
                        border = BorderStroke(1.dp, school.primaryColor.copy(alpha = 0.55f)),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Column(
                            modifier = Modifier.padding(10.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp),
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                SchoolBadge(school = school, compact = true)
                                Text(
                                    text = "R${ms.rank} ${ms.title} (${ms.points} pts)",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = BurnishedGold,
                                )
                            }
                            LinearProgressIndicator(
                                progress = { ms.progressFraction },
                                color = school.primaryColor,
                                trackColor = ObsidianNight,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(5.dp)
                                    .clip(RoundedCornerShape(50)),
                            )
                            tiers.drop(1).forEach { tier ->
                                val unlocked = ms.rank >= tier.rank
                                Text(
                                    text = "${if (unlocked) "✓" else "○"} R${tier.rank} (${tier.pointsRequired}): ${tier.perkSummary}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = if (unlocked) HealGreen else MistLavender,
                                )
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text("Close", color = BurnishedGold)
            }
        },
    )
}

@Composable
private fun StatPillCard(label: String, value: String, modifier: Modifier = Modifier) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = TwilightSurface,
        border = BorderStroke(1.dp, ArcaneOutline.copy(alpha = 0.6f)),
        modifier = modifier,
    ) {
        Column(
            modifier = Modifier.padding(vertical = 12.dp, horizontal = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text(
                text = value,
                style = MaterialTheme.typography.titleLarge,
                color = BurnishedGold,
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = MistLavender,
            )
        }
    }
}

@Composable
private fun CompactStageCard(
    stage: CampaignStage,
    isCleared: Boolean,
    isUnlocked: Boolean,
    onClick: () -> Unit,
) {
    Surface(
        shape = RoundedCornerShape(20.dp),
        color = TwilightSurface,
        border = BorderStroke(
            1.dp,
            if (isCleared) HealGreen.copy(alpha = 0.55f) else stage.primarySchool.primaryColor.copy(alpha = 0.55f),
        ),
        modifier = Modifier
            .fillMaxWidth()
            .alpha(if (isUnlocked) 1f else 0.58f)
            .clickable(enabled = isUnlocked, onClick = onClick)
            .testTag("boss_card_${stage.id}"),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            if (stage.portraitRes != null) {
                AnimatedSpriteView(
                    assetGifPath = CustomArtRegistry.animatedGifForPortrait(stage.portraitRes),
                    fallbackRes = stage.portraitRes,
                    contentDescription = stage.bossName,
                    modifier = Modifier
                        .size(62.dp)
                        .clip(RoundedCornerShape(16.dp)),
                )
            } else {
                SchoolEmblemCircle(school = stage.primarySchool, size = 62.dp)
            }
            Spacer(Modifier.width(14.dp))
            Column(modifier = Modifier.weight(1f)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Text(
                        text = "${stage.romanNumeral}. ${stage.chapterTitle}",
                        style = MaterialTheme.typography.titleMedium,
                        color = StarlightWhite,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f, fill = false),
                    )
                    if (isCleared) {
                        Icon(
                            imageVector = Icons.Filled.CheckCircle,
                            contentDescription = "Cleared",
                            tint = HealGreen,
                            modifier = Modifier.size(16.dp),
                        )
                    } else if (!isUnlocked) {
                        Icon(
                            imageVector = Icons.Filled.Lock,
                            contentDescription = "Locked",
                            tint = MistLavender,
                            modifier = Modifier.size(16.dp),
                        )
                    }
                }
                Text(
                    text = "${stage.bossName} • ${stage.archetype.label}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MistLavender,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    text = "${stage.difficulty} • +${stage.shardReward} Shards • +${stage.xpReward} XP",
                    style = MaterialTheme.typography.labelSmall,
                    color = BurnishedGold,
                )
            }
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(CircleShape)
                    .background(stage.primarySchool.containerColor),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = if (isUnlocked) Icons.Filled.PlayArrow else Icons.Filled.Lock,
                    contentDescription = "Challenge ${stage.chapterTitle}",
                    tint = stage.primarySchool.glowColor,
                )
            }
        }
    }
}

@Composable
private fun EditWizardDialog(
    currentName: String,
    currentSchool: School,
    onDismiss: () -> Unit,
    onConfirm: (String, School) -> Unit,
) {
    var name by remember { mutableStateOf(currentName) }
    var selectedSchool by remember { mutableStateOf(currentSchool) }
    val valid = name.trim().length in 2..24

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = ElevatedPlum,
        title = {
            Text(
                text = "Wizard Identity",
                style = MaterialTheme.typography.headlineMedium,
                color = StarlightWhite,
            )
        },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { if (it.length <= 24) name = it },
                    label = { Text("Wizard Name") },
                    singleLine = true,
                    supportingText = { Text("2 to 24 characters") },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("wizard_name_input"),
                )
                Text(
                    text = "Choose Your School (7 Schools)",
                    style = MaterialTheme.typography.titleSmall,
                    color = MistLavender,
                )
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    School.entries.chunked(2).forEach { pair ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            pair.forEach { school ->
                                val isSelected = selectedSchool == school
                                Surface(
                                    shape = RoundedCornerShape(14.dp),
                                    color = if (isSelected) school.containerColor else TwilightSurface,
                                    border = BorderStroke(
                                        width = if (isSelected) 2.dp else 1.dp,
                                        color = if (isSelected) school.primaryColor else ArcaneOutline,
                                    ),
                                    modifier = Modifier
                                        .weight(1f)
                                        .clickable { selectedSchool = school },
                                ) {
                                    Column(
                                        modifier = Modifier.padding(8.dp),
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                    ) {
                                        SchoolBadge(school = school, compact = true)
                                        Spacer(Modifier.height(3.dp))
                                        Text(
                                            text = school.w101Alias,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = school.glowColor,
                                        )
                                        Text(
                                            text = "${school.baseHp} HP • ${school.baseAccuracy}%",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = StarlightWhite,
                                        )
                                        Text(
                                            text = "+${school.bonusCritChance}% Crit",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = BurnishedGold,
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
                Text(
                    text = "${selectedSchool.triad.label} • ${selectedSchool.traitLabel}",
                    style = MaterialTheme.typography.bodySmall,
                    color = selectedSchool.glowColor,
                )
            }
        },
        confirmButton = {
            Button(
                onClick = { onConfirm(name.trim(), selectedSchool) },
                enabled = valid,
                colors = ButtonDefaults.buttonColors(
                    containerColor = BurnishedGold,
                    contentColor = ObsidianNight,
                ),
            ) {
                Text("Save")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel", color = MistLavender)
            }
        },
    )
}
