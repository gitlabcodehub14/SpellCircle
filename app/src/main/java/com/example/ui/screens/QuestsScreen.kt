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
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Diamond
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Today
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.game.AchievementCatalog
import com.example.game.AchievementDef
import com.example.game.CounterKeys
import com.example.game.DailyQuestCatalog
import com.example.game.DailyQuestDef
import com.example.game.WizardProfile
import com.example.ui.components.ShardBalancePill
import com.example.ui.theme.ArcaneOutline
import com.example.ui.theme.BurnishedGold
import com.example.ui.theme.HealGreen
import com.example.ui.theme.MistLavender
import com.example.ui.theme.ObsidianNight
import com.example.ui.theme.StarlightWhite
import com.example.ui.theme.TwilightSurface

@Composable
fun QuestsScreen(
    profile: WizardProfile,
    isBusy: Boolean,
    onClaimDaily: (DailyQuestDef) -> Unit,
    onClaimAchievement: (AchievementDef) -> Unit,
    modifier: Modifier = Modifier,
) {
    var showAchievements by remember { mutableStateOf(false) }
    val today = remember(profile.dailyDate) { CounterKeys.todayUtc() }
    val dailyQuests = remember(today) { DailyQuestCatalog.questsForDate(today) }
    val dailyCounters = profile.parsedDailyCounters(today)
    val claimedDaily = profile.parsedClaimedDailyIds(today)
    val claimedAchievements = profile.claimedAchievementIds.toSet()

    val readyDailyCount = dailyQuests.count { it.id !in claimedDaily && (dailyCounters[it.counterKey] ?: 0) >= it.target }
    val readyAchCount = AchievementCatalog.all.count { it.id !in claimedAchievements && AchievementCatalog.progressFor(it, profile) >= it.target }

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
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Quests & Feats",
                            style = MaterialTheme.typography.displayMedium,
                            color = BurnishedGold,
                        )
                        Text(
                            text = "Complete spell combos to earn bonus Astral Shards for card crafting.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MistLavender,
                        )
                    }
                    ShardBalancePill(shards = profile.shards)
                }
            }

            // Segmented Toggle: Daily Quests vs Achievements
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    QuestTabChip(
                        label = if (readyDailyCount > 0) "Daily ($readyDailyCount)" else "Daily Quests",
                        icon = Icons.Filled.Today,
                        selected = !showAchievements,
                        onClick = { showAchievements = false },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("tab_daily_quests"),
                    )
                    QuestTabChip(
                        label = if (readyAchCount > 0) "Feats ($readyAchCount)" else "Achievements",
                        icon = Icons.Filled.EmojiEvents,
                        selected = showAchievements,
                        onClick = { showAchievements = true },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("tab_achievements"),
                    )
                }
            }

            if (!showAchievements) {
                item {
                    Text(
                        text = "Resets daily (UTC $today)",
                        style = MaterialTheme.typography.labelSmall,
                        color = MistLavender,
                    )
                }
                items(dailyQuests, key = { it.id }) { quest ->
                    val progress = dailyCounters[quest.counterKey] ?: 0
                    val claimed = quest.id in claimedDaily
                    val ready = !claimed && progress >= quest.target
                    RewardGoalCard(
                        title = quest.title,
                        description = quest.description,
                        progress = progress,
                        target = quest.target,
                        shardReward = quest.shardReward,
                        xpReward = quest.xpReward,
                        isClaimed = claimed,
                        isReady = ready,
                        isBusy = isBusy,
                        onClaim = { onClaimDaily(quest) },
                        testTag = "claim_daily_${quest.id}",
                    )
                }
            } else {
                items(AchievementCatalog.all, key = { it.id }) { ach ->
                    val progress = AchievementCatalog.progressFor(ach, profile)
                    val claimed = ach.id in claimedAchievements
                    val ready = !claimed && progress >= ach.target
                    RewardGoalCard(
                        title = ach.title,
                        description = ach.description,
                        progress = progress,
                        target = ach.target,
                        shardReward = ach.shardReward,
                        xpReward = ach.xpReward,
                        isClaimed = claimed,
                        isReady = ready,
                        isBusy = isBusy,
                        onClaim = { onClaimAchievement(ach) },
                        testTag = "claim_ach_${ach.id}",
                    )
                }
            }

            item { Spacer(Modifier.height(16.dp)) }
        }
    }
}

@Composable
private fun QuestTabChip(
    label: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = if (selected) BurnishedGold.copy(alpha = 0.2f) else TwilightSurface,
        border = BorderStroke(1.5.dp, if (selected) BurnishedGold else ArcaneOutline),
        modifier = modifier
            .height(48.dp)
            .clickable(onClick = onClick),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center,
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = if (selected) BurnishedGold else MistLavender,
                modifier = Modifier.size(18.dp),
            )
            Spacer(Modifier.width(6.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge,
                color = if (selected) BurnishedGold else MistLavender,
            )
        }
    }
}

@Composable
private fun RewardGoalCard(
    title: String,
    description: String,
    progress: Int,
    target: Int,
    shardReward: Int,
    xpReward: Int,
    isClaimed: Boolean,
    isReady: Boolean,
    isBusy: Boolean,
    onClaim: () -> Unit,
    testTag: String,
) {
    val clamped = progress.coerceAtMost(target)
    val fraction = if (target <= 0) 0f else (clamped.toFloat() / target.toFloat()).coerceIn(0f, 1f)
    val borderColor = when {
        isReady -> BurnishedGold
        isClaimed -> HealGreen.copy(alpha = 0.55f)
        else -> ArcaneOutline
    }

    Surface(
        shape = RoundedCornerShape(18.dp),
        color = TwilightSurface,
        border = BorderStroke(if (isReady) 2.dp else 1.dp, borderColor),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        Text(
                            text = title,
                            style = MaterialTheme.typography.titleMedium,
                            color = StarlightWhite,
                        )
                        if (isClaimed) {
                            Icon(
                                imageVector = Icons.Filled.CheckCircle,
                                contentDescription = "Claimed",
                                tint = HealGreen,
                                modifier = Modifier.size(16.dp),
                            )
                        }
                    }
                    Text(
                        text = description,
                        style = MaterialTheme.typography.bodySmall,
                        color = MistLavender,
                    )
                }
                Spacer(Modifier.width(8.dp))
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = ObsidianNight,
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Diamond,
                            contentDescription = null,
                            tint = BurnishedGold,
                            modifier = Modifier.size(13.dp),
                        )
                        Text(
                            text = "+$shardReward",
                            style = MaterialTheme.typography.labelMedium,
                            color = BurnishedGold,
                            fontWeight = FontWeight.Bold,
                        )
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                LinearProgressIndicator(
                    progress = { fraction },
                    color = if (isReady || isClaimed) HealGreen else BurnishedGold,
                    trackColor = ObsidianNight,
                    modifier = Modifier
                        .weight(1f)
                        .height(7.dp)
                        .clip(RoundedCornerShape(50)),
                )
                Text(
                    text = "$clamped / $target",
                    style = MaterialTheme.typography.labelSmall,
                    color = StarlightWhite,
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = "Bonus: +$xpReward XP",
                    style = MaterialTheme.typography.labelSmall,
                    color = MistLavender,
                )
                if (isReady) {
                    Button(
                        onClick = onClaim,
                        enabled = !isBusy,
                        shape = RoundedCornerShape(10.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = BurnishedGold,
                            contentColor = ObsidianNight,
                        ),
                        modifier = Modifier
                            .height(48.dp)
                            .testTag(testTag),
                    ) {
                        Text("Claim +$shardReward")
                    }
                } else if (isClaimed) {
                    Text(
                        text = "Claimed",
                        style = MaterialTheme.typography.labelMedium,
                        color = HealGreen,
                    )
                }
            }
        }
    }
}
