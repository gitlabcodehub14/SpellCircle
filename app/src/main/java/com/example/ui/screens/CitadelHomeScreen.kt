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
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Style
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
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
import com.example.game.CampaignCatalog
import com.example.game.CampaignStage
import com.example.game.School
import com.example.game.WizardProfile
import com.example.ui.components.AsyncDrawableImage
import com.example.ui.components.SchoolBadge
import com.example.ui.components.SchoolEmblemCircle
import com.example.ui.components.ShardBalancePill
import com.example.ui.theme.ArcaneOutline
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
    onUpdateIdentity: (String, School) -> Unit,
    onSignOut: () -> Unit,
    modifier: Modifier = Modifier,
) {
    var showEditDialog by remember { mutableStateOf(false) }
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
                            SchoolEmblemCircle(school = profile.parsedSchool, size = 50.dp)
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
                                Text("Play Stage ${nextStage.romanNumeral} (+${nextStage.shardReward} Shards)")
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
                    StatPillCard("HP", "${profile.parsedSchool.baseHp}", Modifier.weight(1f))
                }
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
                AsyncDrawableImage(
                    resId = stage.portraitRes,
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
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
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
                    text = "Arcane School",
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
                                        Spacer(Modifier.height(4.dp))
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
                    text = selectedSchool.traitLabel,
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
