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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.TipsAndUpdates
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.game.CampaignCatalog
import com.example.game.CampaignStage
import com.example.game.WizardProfile
import com.example.ui.components.AsyncDrawableImage
import com.example.ui.components.SchoolBadge
import com.example.ui.components.SchoolEmblemCircle
import com.example.ui.components.ShardBalancePill
import com.example.ui.theme.ArcaneOutline
import com.example.ui.theme.BurnishedGold
import com.example.ui.theme.HealGreen
import com.example.ui.theme.MistLavender
import com.example.ui.theme.ObsidianNight
import com.example.ui.theme.StarlightWhite
import com.example.ui.theme.TwilightSurface
import com.example.ui.theme.VelvetSurfaceVariant

@Composable
fun CampaignScreen(
    profile: WizardProfile,
    onStartStage: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val stages = CampaignCatalog.stages
    val clearedCount = profile.soloCleared.toInt().coerceIn(0, stages.size)
    val nextStageNumber = (clearedCount + 1).coerceAtMost(stages.size)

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
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Arcane Campaign",
                            style = MaterialTheme.typography.displayMedium,
                            color = BurnishedGold,
                        )
                        Text(
                            text = "Defeat AI wizard bosses to unlock stages and earn Astral Shards.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MistLavender,
                        )
                    }
                    ShardBalancePill(shards = profile.shards)
                }
            }

            item {
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = TwilightSurface,
                    border = BorderStroke(1.dp, BurnishedGold.copy(alpha = 0.45f)),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(
                                text = "Campaign Progress",
                                style = MaterialTheme.typography.titleMedium,
                                color = StarlightWhite,
                            )
                            Text(
                                text = "$clearedCount / ${stages.size} Cleared",
                                style = MaterialTheme.typography.labelLarge,
                                color = if (clearedCount == stages.size) HealGreen else BurnishedGold,
                            )
                        }
                        LinearProgressIndicator(
                            progress = { clearedCount.toFloat() / stages.size.toFloat() },
                            color = if (clearedCount == stages.size) HealGreen else BurnishedGold,
                            trackColor = ObsidianNight,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(8.dp)
                                .clip(RoundedCornerShape(50)),
                        )
                    }
                }
            }

            item {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = VelvetSurfaceVariant.copy(alpha = 0.85f),
                    border = BorderStroke(1.dp, ArcaneOutline),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(5.dp),
                    ) {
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
                                text = "Elemental Reactions",
                                style = MaterialTheme.typography.labelLarge,
                                color = BurnishedGold,
                            )
                        }
                        Text(
                            text = "Pyro + Cryo = MELT (×1.45)  •  Cryo + Pyro = SHATTER (breaks shield)",
                            style = MaterialTheme.typography.bodySmall,
                            color = StarlightWhite,
                        )
                        Text(
                            text = "Electro + Cryo = SUPERCONDUCT (×1.5 pierce)  •  Pyro + Electro = OVERLOAD (splash)  •  Chrono + Any = TIME ECHO (+1 Pip)",
                            style = MaterialTheme.typography.bodySmall,
                            color = MistLavender,
                        )
                    }
                }
            }

            items(stages, key = { it.id }) { stage ->
                val isCleared = stage.stageNumber <= clearedCount
                val isUnlocked = stage.stageNumber <= (clearedCount + 1)
                val isCurrentNext = isUnlocked && !isCleared && stage.stageNumber == nextStageNumber
                CampaignStageCard(
                    stage = stage,
                    isCleared = isCleared,
                    isUnlocked = isUnlocked,
                    isNext = isCurrentNext,
                    onClick = { if (isUnlocked) onStartStage(stage.id) },
                )
            }

            item { Spacer(Modifier.height(16.dp)) }
        }
    }
}

@Composable
private fun CampaignStageCard(
    stage: CampaignStage,
    isCleared: Boolean,
    isUnlocked: Boolean,
    isNext: Boolean,
    onClick: () -> Unit,
) {
    val borderColor = when {
        isNext -> BurnishedGold
        isCleared -> HealGreen.copy(alpha = 0.65f)
        isUnlocked -> stage.primarySchool.primaryColor.copy(alpha = 0.6f)
        else -> ArcaneOutline.copy(alpha = 0.45f)
    }

    Surface(
        shape = RoundedCornerShape(22.dp),
        color = TwilightSurface,
        border = BorderStroke(if (isNext) 2.dp else 1.dp, borderColor),
        modifier = Modifier
            .fillMaxWidth()
            .alpha(if (isUnlocked) 1f else 0.58f)
            .clickable(enabled = isUnlocked, onClick = onClick)
            .testTag("campaign_stage_${stage.id}"),
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Box(modifier = Modifier.size(64.dp)) {
                    if (stage.portraitRes != null) {
                        AsyncDrawableImage(
                            resId = stage.portraitRes,
                            contentDescription = stage.bossName,
                            modifier = Modifier
                                .fillMaxSize()
                                .clip(RoundedCornerShape(16.dp)),
                        )
                    } else {
                        SchoolEmblemCircle(school = stage.primarySchool, size = 64.dp)
                    }
                    Surface(
                        shape = CircleShape,
                        color = ObsidianNight,
                        border = BorderStroke(1.dp, borderColor),
                        modifier = Modifier
                            .size(24.dp)
                            .align(Alignment.BottomEnd),
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Text(
                                text = stage.romanNumeral,
                                style = MaterialTheme.typography.labelSmall,
                                color = if (isCleared) HealGreen else BurnishedGold,
                                fontWeight = FontWeight.Bold,
                            )
                        }
                    }
                }

                Spacer(Modifier.width(12.dp))

                Column(modifier = Modifier.weight(1f)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        Text(
                            text = stage.chapterTitle,
                            style = MaterialTheme.typography.titleLarge,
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
                                modifier = Modifier.size(18.dp),
                            )
                        } else if (!isUnlocked) {
                            Icon(
                                imageVector = Icons.Filled.Lock,
                                contentDescription = "Locked",
                                tint = MistLavender,
                                modifier = Modifier.size(18.dp),
                            )
                        }
                    }
                    Text(
                        text = stage.bossName,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MistLavender,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Spacer(Modifier.height(4.dp))
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Surface(
                            shape = RoundedCornerShape(6.dp),
                            color = stage.primarySchool.containerColor,
                        ) {
                            Text(
                                text = stage.difficulty.uppercase(),
                                style = MaterialTheme.typography.labelSmall,
                                color = stage.primarySchool.glowColor,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                            )
                        }
                        Surface(
                            shape = RoundedCornerShape(6.dp),
                            color = ObsidianNight,
                        ) {
                            Text(
                                text = stage.archetype.label,
                                style = MaterialTheme.typography.labelSmall,
                                color = BurnishedGold,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                            )
                        }
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                stage.enemies.forEach { enemy ->
                    SchoolBadge(school = enemy.school, compact = true)
                }
                Spacer(Modifier.weight(1f))
                Text(
                    text = "+${stage.shardReward} Shards • +${stage.xpReward} XP",
                    style = MaterialTheme.typography.labelSmall,
                    color = BurnishedGold,
                )
            }

            Text(
                text = stage.tip,
                style = MaterialTheme.typography.bodySmall,
                color = MistLavender,
            )

            if (isUnlocked) {
                Button(
                    onClick = onClick,
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (isNext) BurnishedGold else stage.primarySchool.containerColor,
                        contentColor = if (isNext) ObsidianNight else StarlightWhite,
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("play_stage_${stage.id}"),
                ) {
                    Icon(
                        imageVector = Icons.Filled.PlayArrow,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp),
                    )
                    Spacer(Modifier.width(6.dp))
                    Text(
                        text = when {
                            isCleared -> "Replay Stage ${stage.romanNumeral}"
                            isNext -> "Challenge Stage ${stage.romanNumeral}"
                            else -> "Enter Stage ${stage.romanNumeral}"
                        },
                        style = MaterialTheme.typography.labelLarge,
                    )
                }
            }
        }
    }
}
