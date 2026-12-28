package com.example.ui.screens

import androidx.activity.compose.BackHandler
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
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Diamond
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Pets
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Style
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.game.CardBackCatalog
import com.example.game.CardBackDef
import com.example.game.TournamentCatalog
import com.example.game.TournamentContestant
import com.example.game.TournamentRewardDef
import com.example.game.TournamentTier
import com.example.game.WeeklyTournamentDef
import com.example.game.WizardProfile
import com.example.ui.components.CardBackTile
import com.example.ui.components.SchoolBadge
import com.example.ui.components.SchoolEmblemCircle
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

private enum class TournamentTab(val label: String) {
    BRACKET("Bracket"),
    REWARDS("Rewards"),
    CARD_BACKS("Card Backs"),
}

@Composable
fun TournamentScreen(
    profile: WizardProfile,
    isBusy: Boolean,
    onStartMatch: (WeeklyTournamentDef, Int) -> Unit,
    onClaimReward: (WeeklyTournamentDef, TournamentRewardDef) -> Unit,
    onEquipCardBack: (String) -> Unit,
    onResetBracket: (WeeklyTournamentDef) -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val cup = remember { TournamentCatalog.currentWeeklyTournament() }
    val currentRound = TournamentCatalog.effectiveRound(profile, cup.weekId)
    val eliminated = TournamentCatalog.isEliminated(profile, cup.weekId)
    val claimed = TournamentCatalog.claimedRewardsForWeek(profile, cup.weekId)
    val unclaimedCount = remember(profile, cup) { TournamentCatalog.unclaimedRewardCount(profile, cup) }
    val tier = profile.tournamentTier
    val nextTier = TournamentTier.nextTier(profile.tournamentRating)
    var selectedTab by remember { mutableStateOf(TournamentTab.BRACKET) }

    BackHandler { onBack() }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(ObsidianNight),
        contentAlignment = Alignment.TopCenter,
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .widthIn(max = 760.dp),
        ) {
            // Top bar
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                IconButton(
                    onClick = onBack,
                    modifier = Modifier.testTag("tournament_back_button"),
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "Back",
                        tint = StarlightWhite,
                    )
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = cup.cupName,
                        style = MaterialTheme.typography.titleLarge,
                        color = BurnishedGold,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Schedule,
                            contentDescription = null,
                            tint = AstralCyan,
                            modifier = Modifier.size(13.dp),
                        )
                        Text(
                            text = "Resets in ${cup.daysLeft}d ${cup.hoursLeft}h • ${cup.weekId}",
                            style = MaterialTheme.typography.labelSmall,
                            color = MistLavender,
                        )
                    }
                }
                Surface(
                    shape = RoundedCornerShape(50),
                    color = BurnishedGold.copy(alpha = 0.16f),
                    border = BorderStroke(1.dp, BurnishedGold.copy(alpha = 0.7f)),
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Filled.EmojiEvents,
                            contentDescription = "Crowns",
                            tint = BurnishedGold,
                            modifier = Modifier.size(14.dp),
                        )
                        Text(
                            text = "${profile.tournamentCrowns}",
                            style = MaterialTheme.typography.labelMedium,
                            color = BurnishedGold,
                            fontWeight = FontWeight.Bold,
                        )
                    }
                }
            }

            // Tier & Rating Hero Banner
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = TwilightSurface,
                border = BorderStroke(1.2.dp, tier.badgeColor.copy(alpha = 0.65f)),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            Brush.horizontalGradient(
                                listOf(
                                    tier.badgeColor.copy(alpha = 0.18f),
                                    ElevatedPlum.copy(alpha = 0.55f),
                                    cup.featuredSchool.primaryColor.copy(alpha = 0.16f),
                                )
                            )
                        )
                        .padding(14.dp),
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        CardBackTile(
                            cardBack = CardBackCatalog.findById(cup.championCardBackId),
                            modifier = Modifier.width(52.dp),
                            cornerRadius = 8.dp,
                        )
                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(4.dp),
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                            ) {
                                Surface(
                                    shape = RoundedCornerShape(50),
                                    color = tier.badgeColor.copy(alpha = 0.2f),
                                    border = BorderStroke(1.dp, tier.badgeColor),
                                ) {
                                    Text(
                                        text = tier.displayName,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = tier.badgeColor,
                                        fontWeight = FontWeight.Bold,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
                                    )
                                }
                                Text(
                                    text = "${profile.tournamentRating} Rating",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = StarlightWhite,
                                    fontWeight = FontWeight.Bold,
                                )
                            }
                            val progress = if (nextTier == null) {
                                1f
                            } else {
                                val span = (nextTier.minRating - tier.minRating).coerceAtLeast(1L)
                                ((profile.tournamentRating - tier.minRating).toFloat() / span.toFloat()).coerceIn(0f, 1f)
                            }
                            LinearProgressIndicator(
                                progress = { progress },
                                color = tier.badgeColor,
                                trackColor = ObsidianNight,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(6.dp)
                                    .clip(RoundedCornerShape(50)),
                            )
                            Text(
                                text = if (nextTier != null) {
                                    "${nextTier.minRating - profile.tournamentRating} pts to ${nextTier.displayName} • ${cup.modifierBadge}"
                                } else {
                                    "Peak Rank Achieved! • ${cup.modifierBadge}"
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

            Spacer(Modifier.height(10.dp))

            // 3-Tab Switcher
            SingleChoiceSegmentedButtonRow(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
            ) {
                TournamentTab.entries.forEachIndexed { index, tab ->
                    val label = if (tab == TournamentTab.REWARDS && unclaimedCount > 0) {
                        "${tab.label} ($unclaimedCount)"
                    } else {
                        tab.label
                    }
                    SegmentedButton(
                        selected = selectedTab == tab,
                        onClick = { selectedTab = tab },
                        shape = SegmentedButtonDefaults.itemShape(
                            index = index,
                            count = TournamentTab.entries.size,
                        ),
                        colors = SegmentedButtonDefaults.colors(
                            activeContainerColor = BurnishedGold,
                            activeContentColor = ObsidianNight,
                            inactiveContainerColor = TwilightSurface,
                            inactiveContentColor = MistLavender,
                        ),
                        modifier = Modifier
                            .height(48.dp)
                            .testTag("tournament_tab_${tab.name.lowercase()}"),
                    ) {
                        Text(label, maxLines = 1, fontWeight = FontWeight.SemiBold)
                    }
                }
            }

            Spacer(Modifier.height(8.dp))

            when (selectedTab) {
                TournamentTab.BRACKET -> BracketTabContent(
                    profile = profile,
                    cup = cup,
                    currentRound = currentRound,
                    eliminated = eliminated,
                    isBusy = isBusy,
                    onStartMatch = onStartMatch,
                    onResetBracket = onResetBracket,
                )
                TournamentTab.REWARDS -> RewardsTabContent(
                    profile = profile,
                    cup = cup,
                    currentRound = currentRound,
                    claimed = claimed,
                    isBusy = isBusy,
                    onClaimReward = onClaimReward,
                )
                TournamentTab.CARD_BACKS -> CardBacksTabContent(
                    profile = profile,
                    isBusy = isBusy,
                    onEquipCardBack = onEquipCardBack,
                )
            }
        }
    }
}

@Composable
private fun BracketTabContent(
    profile: WizardProfile,
    cup: WeeklyTournamentDef,
    currentRound: Int,
    eliminated: Boolean,
    isBusy: Boolean,
    onStartMatch: (WeeklyTournamentDef, Int) -> Unit,
    onResetBracket: (WeeklyTournamentDef) -> Unit,
) {
    val isChampion = currentRound >= 3 && !eliminated
    val nextOpponent = if (!eliminated && currentRound < 3) cup.opponentForRound(currentRound) else null
    val tier = profile.tournamentTier

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        // Active Match Action Card
        item {
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = when {
                    isChampion -> BurnishedGold.copy(alpha = 0.14f)
                    eliminated -> DamageRed.copy(alpha = 0.12f)
                    else -> VelvetSurfaceVariant
                },
                border = BorderStroke(
                    1.5.dp,
                    when {
                        isChampion -> BurnishedGold
                        eliminated -> DamageRed.copy(alpha = 0.7f)
                        else -> AstralCyan.copy(alpha = 0.75f)
                    },
                ),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    when {
                        isChampion -> {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                            ) {
                                Icon(Icons.Filled.EmojiEvents, contentDescription = null, tint = BurnishedGold, modifier = Modifier.size(34.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text("Weekly Champion!", style = MaterialTheme.typography.titleLarge, color = BurnishedGold, fontWeight = FontWeight.Bold)
                                    Text(
                                        "Claim your mystical chests in Rewards or run a fresh bracket for more rating & shards.",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = StarlightWhite,
                                    )
                                }
                            }
                            Button(
                                onClick = { onResetBracket(cup) },
                                enabled = !isBusy,
                                colors = ButtonDefaults.buttonColors(containerColor = BurnishedGold, contentColor = ObsidianNight),
                                modifier = Modifier.fillMaxWidth().height(48.dp).testTag("tournament_new_run_button"),
                            ) {
                                Icon(Icons.Filled.Refresh, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(6.dp))
                                Text("Enter New Bracket Run", fontWeight = FontWeight.Bold)
                            }
                        }
                        eliminated -> {
                            Text("Eliminated in ${cup.roundLabel(currentRound)}", style = MaterialTheme.typography.titleMedium, color = DamageRed, fontWeight = FontWeight.Bold)
                            Text(
                                "Adjust your deck, equip a stronger pet, and re-enter the weekly bracket to keep climbing the ladder!",
                                style = MaterialTheme.typography.bodySmall,
                                color = MistLavender,
                            )
                            Button(
                                onClick = { onResetBracket(cup) },
                                enabled = !isBusy,
                                colors = ButtonDefaults.buttonColors(containerColor = AstralCyan, contentColor = ObsidianNight),
                                modifier = Modifier.fillMaxWidth().height(48.dp).testTag("tournament_reenter_button"),
                            ) {
                                Icon(Icons.Filled.Refresh, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(6.dp))
                                Text("Re-Enter Bracket", fontWeight = FontWeight.Bold)
                            }
                        }
                        nextOpponent != null -> {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp),
                            ) {
                                SchoolEmblemCircle(school = nextOpponent.school, size = 48.dp)
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "UP NEXT • ${cup.roundLabel(currentRound).uppercase()}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = AstralCyan,
                                        fontWeight = FontWeight.Bold,
                                    )
                                    Text(
                                        text = "${nextOpponent.name} (#${nextOpponent.seed})",
                                        style = MaterialTheme.typography.titleMedium,
                                        color = StarlightWhite,
                                        fontWeight = FontWeight.Bold,
                                    )
                                    Text(
                                        text = "${nextOpponent.title} • ${nextOpponent.maxHp} HP • ${nextOpponent.rating} Rtg",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MistLavender,
                                    )
                                }
                            }
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                RewardChip("+${cup.matchShardReward(currentRound, tier)} Shards", BurnishedGold)
                                RewardChip("+${cup.ratingGainFor(currentRound)} Rtg", HealGreen)
                                RewardChip("+${cup.matchXpReward(currentRound)} XP", AstralCyan)
                            }
                            Button(
                                onClick = { onStartMatch(cup, currentRound) },
                                enabled = !isBusy,
                                colors = ButtonDefaults.buttonColors(containerColor = BurnishedGold, contentColor = ObsidianNight),
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(48.dp)
                                    .testTag("tournament_play_match_button"),
                            ) {
                                Icon(Icons.Filled.PlayArrow, contentDescription = null, modifier = Modifier.size(20.dp))
                                Spacer(Modifier.width(6.dp))
                                Text("Duel for ${cup.roundLabel(currentRound)}", fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }
        }

        // Quarterfinals Section
        item {
            SectionTitle("Quarterfinals • 8 Wizards")
        }
        item {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                BracketMatchCard(
                    matchLabel = "QF-1 (Your Path)",
                    topName = profile.wizardName,
                    topSeed = 1,
                    topSchool = profile.parsedSchool.displayName,
                    bottomContestant = cup.contestants[0],
                    status = when {
                        currentRound >= 1 -> MatchStatus.WON
                        eliminated && currentRound == 0 -> MatchStatus.LOST
                        else -> MatchStatus.NEXT
                    },
                    onPlay = if (!eliminated && currentRound == 0) ({ onStartMatch(cup, 0) }) else null,
                )
                BracketMatchCard(
                    matchLabel = "QF-2",
                    topName = cup.contestants[1].name,
                    topSeed = cup.contestants[1].seed,
                    topSchool = cup.contestants[1].school.displayName,
                    bottomContestant = cup.contestants[2],
                    status = MatchStatus.SIMULATED_BOTTOM,
                )
                BracketMatchCard(
                    matchLabel = "QF-3",
                    topName = cup.contestants[3].name,
                    topSeed = cup.contestants[3].seed,
                    topSchool = cup.contestants[3].school.displayName,
                    bottomContestant = cup.contestants[4],
                    status = MatchStatus.SIMULATED_TOP,
                )
                BracketMatchCard(
                    matchLabel = "QF-4",
                    topName = cup.contestants[5].name,
                    topSeed = cup.contestants[5].seed,
                    topSchool = cup.contestants[5].school.displayName,
                    bottomContestant = cup.contestants[6],
                    status = MatchStatus.SIMULATED_TOP,
                )
            }
        }

        // Semifinals Section
        item {
            SectionTitle("Semifinals • Final Four")
        }
        item {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                BracketMatchCard(
                    matchLabel = "SF-1 (Your Path)",
                    topName = if (currentRound >= 1) profile.wizardName else "TBD (QF-1)",
                    topSeed = if (currentRound >= 1) 1 else null,
                    topSchool = if (currentRound >= 1) profile.parsedSchool.displayName else "—",
                    bottomContestant = cup.contestants[2],
                    status = when {
                        currentRound >= 2 -> MatchStatus.WON
                        eliminated && currentRound == 1 -> MatchStatus.LOST
                        currentRound == 1 -> MatchStatus.NEXT
                        else -> MatchStatus.LOCKED
                    },
                    onPlay = if (!eliminated && currentRound == 1) ({ onStartMatch(cup, 1) }) else null,
                )
                BracketMatchCard(
                    matchLabel = "SF-2",
                    topName = cup.contestants[3].name,
                    topSeed = cup.contestants[3].seed,
                    topSchool = cup.contestants[3].school.displayName,
                    bottomContestant = cup.contestants[5],
                    status = MatchStatus.SIMULATED_BOTTOM,
                )
            }
        }

        // Grand Final
        item {
            SectionTitle("Grand Final • Crown Match")
        }
        item {
            BracketMatchCard(
                matchLabel = "CHAMPIONSHIP",
                topName = if (currentRound >= 2) profile.wizardName else "TBD (SF-1)",
                topSeed = if (currentRound >= 2) 1 else null,
                topSchool = if (currentRound >= 2) profile.parsedSchool.displayName else "—",
                bottomContestant = cup.contestants[5],
                status = when {
                    currentRound >= 3 -> MatchStatus.WON
                    eliminated && currentRound == 2 -> MatchStatus.LOST
                    currentRound == 2 -> MatchStatus.NEXT
                    else -> MatchStatus.LOCKED
                },
                highlightGold = true,
                onPlay = if (!eliminated && currentRound == 2) ({ onStartMatch(cup, 2) }) else null,
            )
        }

        item { Spacer(Modifier.height(16.dp)) }
    }
}

private enum class MatchStatus { NEXT, WON, LOST, LOCKED, SIMULATED_TOP, SIMULATED_BOTTOM }

@Composable
private fun BracketMatchCard(
    matchLabel: String,
    topName: String,
    topSeed: Int?,
    topSchool: String,
    bottomContestant: TournamentContestant,
    status: MatchStatus,
    highlightGold: Boolean = false,
    onPlay: (() -> Unit)? = null,
) {
    val borderColor = when {
        status == MatchStatus.NEXT -> BurnishedGold
        status == MatchStatus.WON -> HealGreen.copy(alpha = 0.7f)
        status == MatchStatus.LOST -> DamageRed.copy(alpha = 0.7f)
        highlightGold -> BurnishedGold.copy(alpha = 0.45f)
        else -> ArcaneOutline.copy(alpha = 0.65f)
    }
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = if (status == MatchStatus.NEXT) ElevatedPlum else TwilightSurface,
        border = BorderStroke(if (status == MatchStatus.NEXT) 1.5.dp else 1.dp, borderColor),
        modifier = Modifier
            .fillMaxWidth()
            .then(if (onPlay != null) Modifier.clickable(onClick = onPlay) else Modifier),
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = matchLabel,
                    style = MaterialTheme.typography.labelSmall,
                    color = if (highlightGold || status == MatchStatus.NEXT) BurnishedGold else MistLavender,
                    fontWeight = FontWeight.Bold,
                )
                val badgeText = when (status) {
                    MatchStatus.NEXT -> "PLAYABLE"
                    MatchStatus.WON -> "CLEARED"
                    MatchStatus.LOST -> "ELIMINATED"
                    MatchStatus.LOCKED -> "LOCKED"
                    MatchStatus.SIMULATED_TOP -> "ADV: #$topSeed"
                    MatchStatus.SIMULATED_BOTTOM -> "ADV: #${bottomContestant.seed}"
                }
                val badgeColor = when (status) {
                    MatchStatus.NEXT -> BurnishedGold
                    MatchStatus.WON -> HealGreen
                    MatchStatus.LOST -> DamageRed
                    MatchStatus.LOCKED -> MistLavender
                    else -> AstralCyan
                }
                Text(
                    text = badgeText,
                    style = MaterialTheme.typography.labelSmall,
                    color = badgeColor,
                    fontWeight = FontWeight.Bold,
                )
            }
            MatchRow(
                label = if (topSeed != null) "#$topSeed $topName" else topName,
                sublabel = topSchool,
                isWinner = status == MatchStatus.WON || status == MatchStatus.SIMULATED_TOP,
            )
            MatchRow(
                label = "#${bottomContestant.seed} ${bottomContestant.name}",
                sublabel = "${bottomContestant.school.displayName} • ${bottomContestant.rating} Rtg",
                isWinner = status == MatchStatus.LOST || status == MatchStatus.SIMULATED_BOTTOM,
            )
        }
    }
}

@Composable
private fun MatchRow(label: String, sublabel: String, isWinner: Boolean) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(10.dp))
            .background(if (isWinner) HealGreen.copy(alpha = 0.14f) else ObsidianNight.copy(alpha = 0.55f))
            .padding(horizontal = 10.dp, vertical = 7.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium,
            color = if (isWinner) HealGreen else StarlightWhite,
            fontWeight = if (isWinner) FontWeight.Bold else FontWeight.Medium,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f),
        )
        Text(
            text = sublabel,
            style = MaterialTheme.typography.labelSmall,
            color = MistLavender,
            maxLines = 1,
        )
    }
}

@Composable
private fun RewardsTabContent(
    profile: WizardProfile,
    cup: WeeklyTournamentDef,
    currentRound: Int,
    claimed: Set<String>,
    isBusy: Boolean,
    onClaimReward: (WeeklyTournamentDef, TournamentRewardDef) -> Unit,
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item {
            SectionTitle("Weekly Mystical Chests")
        }
        items(cup.rewards, key = { it.id }) { reward ->
            val cardBack = CardBackCatalog.findById(reward.cardBackId)
            val unlocked = currentRound >= reward.requiredWins
            val isClaimed = reward.id in claimed
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = if (unlocked && !isClaimed) BurnishedGold.copy(alpha = 0.13f) else TwilightSurface,
                border = BorderStroke(
                    1.2.dp,
                    when {
                        isClaimed -> HealGreen.copy(alpha = 0.6f)
                        unlocked -> BurnishedGold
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
                    CardBackTile(
                        cardBack = cardBack,
                        locked = !unlocked && !isClaimed,
                        modifier = Modifier.width(56.dp),
                        cornerRadius = 9.dp,
                    )
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        Text(
                            text = reward.title,
                            style = MaterialTheme.typography.titleMedium,
                            color = StarlightWhite,
                            fontWeight = FontWeight.Bold,
                        )
                        Text(
                            text = reward.subtitle,
                            style = MaterialTheme.typography.bodySmall,
                            color = MistLavender,
                        )
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            RewardChip("${reward.astralShards}", BurnishedGold, icon = Icons.Filled.Diamond)
                            RewardChip("${reward.petShards}", AstralCyan, icon = Icons.Filled.Pets)
                            RewardChip("+${reward.ratingBonus}", HealGreen, icon = Icons.Filled.Star)
                        }
                        Spacer(Modifier.height(2.dp))
                        when {
                            isClaimed -> {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                                ) {
                                    Icon(Icons.Filled.CheckCircle, contentDescription = null, tint = HealGreen, modifier = Modifier.size(16.dp))
                                    Text("Claimed this week", style = MaterialTheme.typography.labelMedium, color = HealGreen)
                                }
                            }
                            unlocked -> {
                                Button(
                                    onClick = { onClaimReward(cup, reward) },
                                    enabled = !isBusy,
                                    colors = ButtonDefaults.buttonColors(containerColor = BurnishedGold, contentColor = ObsidianNight),
                                    shape = RoundedCornerShape(10.dp),
                                    modifier = Modifier
                                        .height(48.dp)
                                        .testTag("claim_tournament_reward_${reward.id}"),
                                ) {
                                    Icon(Icons.Filled.AutoAwesome, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(Modifier.width(4.dp))
                                    Text("Claim Chest", fontWeight = FontWeight.Bold)
                                }
                            }
                            else -> {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                                ) {
                                    Icon(Icons.Filled.Lock, contentDescription = null, tint = MistLavender, modifier = Modifier.size(14.dp))
                                    Text(
                                        text = "Win ${cup.roundLabel(reward.requiredWins - 1)}",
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

        item {
            SectionTitle("Ranked Tier Bonus Ladder")
        }
        items(TournamentTier.entries, key = { it.name }) { t ->
            val reached = profile.tournamentRating >= t.minRating
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = if (profile.tournamentTier == t) t.badgeColor.copy(alpha = 0.16f) else TwilightSurface,
                border = BorderStroke(1.dp, if (reached) t.badgeColor.copy(alpha = 0.65f) else ArcaneOutline.copy(alpha = 0.5f)),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Column {
                        Text(t.displayName, style = MaterialTheme.typography.titleSmall, color = t.badgeColor, fontWeight = FontWeight.Bold)
                        Text("${t.minRating}+ Rating", style = MaterialTheme.typography.labelSmall, color = MistLavender)
                    }
                    Text(
                        text = "+${t.bonusShardsPerWin} Shards / win",
                        style = MaterialTheme.typography.labelMedium,
                        color = if (reached) HealGreen else MistLavender,
                        fontWeight = FontWeight.SemiBold,
                    )
                }
            }
        }

        item { Spacer(Modifier.height(16.dp)) }
    }
}

@Composable
private fun CardBacksTabContent(
    profile: WizardProfile,
    isBusy: Boolean,
    onEquipCardBack: (String) -> Unit,
) {
    val equippedId = profile.equippedCardBack().id
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item {
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = VelvetSurfaceVariant,
                border = BorderStroke(1.dp, ArcaneOutline),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Row(
                    modifier = Modifier.padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Icon(Icons.Filled.Style, contentDescription = null, tint = BurnishedGold, modifier = Modifier.size(26.dp))
                    Text(
                        text = "Equipped card backs appear on your draw deck during every battle in Campaign, Towers, PvP, and Tournaments.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MistLavender,
                    )
                }
            }
        }

        items(CardBackCatalog.all.chunked(2), key = { row -> row.joinToString { it.id } }) { pair ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                pair.forEach { back ->
                    val owned = CardBackCatalog.isOwned(profile, back.id)
                    val equipped = back.id == equippedId
                    CardBackGalleryCard(
                        cardBack = back,
                        owned = owned,
                        equipped = equipped,
                        isBusy = isBusy,
                        onEquip = { onEquipCardBack(back.id) },
                        modifier = Modifier.weight(1f),
                    )
                }
                if (pair.size == 1) Spacer(Modifier.weight(1f))
            }
        }

        item { Spacer(Modifier.height(16.dp)) }
    }
}

@Composable
private fun CardBackGalleryCard(
    cardBack: CardBackDef,
    owned: Boolean,
    equipped: Boolean,
    isBusy: Boolean,
    onEquip: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        shape = RoundedCornerShape(18.dp),
        color = TwilightSurface,
        border = BorderStroke(
            width = if (equipped) 2.dp else 1.dp,
            color = when {
                equipped -> BurnishedGold
                owned -> cardBack.foilColor.copy(alpha = 0.6f)
                else -> ArcaneOutline
            },
        ),
        modifier = modifier,
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            CardBackTile(
                cardBack = cardBack,
                locked = !owned,
                selected = equipped,
                modifier = Modifier.width(86.dp),
                cornerRadius = 11.dp,
            )
            Surface(
                shape = RoundedCornerShape(50),
                color = cardBack.rarity.accentColor.copy(alpha = 0.16f),
            ) {
                Text(
                    text = cardBack.rarity.label.uppercase(),
                    style = MaterialTheme.typography.labelSmall,
                    color = cardBack.rarity.accentColor,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
                )
            }
            Text(
                text = cardBack.name,
                style = MaterialTheme.typography.titleSmall,
                color = StarlightWhite,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                text = if (owned) cardBack.subtitle else cardBack.unlockHint,
                style = MaterialTheme.typography.labelSmall,
                color = MistLavender,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
            if (equipped) {
                OutlinedButton(
                    onClick = {},
                    enabled = false,
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.fillMaxWidth().height(48.dp),
                ) {
                    Text("Equipped", color = BurnishedGold, fontWeight = FontWeight.Bold)
                }
            } else if (owned) {
                Button(
                    onClick = onEquip,
                    enabled = !isBusy,
                    colors = ButtonDefaults.buttonColors(containerColor = BurnishedGold, contentColor = ObsidianNight),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("equip_cardback_${cardBack.id}"),
                ) {
                    Text("Equip", fontWeight = FontWeight.Bold)
                }
            } else {
                OutlinedButton(
                    onClick = {},
                    enabled = false,
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.fillMaxWidth().height(48.dp),
                ) {
                    Icon(Icons.Filled.Lock, contentDescription = null, modifier = Modifier.size(14.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("Locked", maxLines = 1)
                }
            }
        }
    }
}

@Composable
private fun SectionTitle(text: String) {
    Text(
        text = text,
        style = MaterialTheme.typography.titleMedium,
        color = BurnishedGold,
        fontWeight = FontWeight.Bold,
        modifier = Modifier.padding(top = 4.dp),
    )
}

@Composable
private fun RewardChip(
    text: String,
    color: Color,
    icon: androidx.compose.ui.graphics.vector.ImageVector? = null,
) {
    Surface(
        shape = RoundedCornerShape(50),
        color = color.copy(alpha = 0.14f),
        border = BorderStroke(1.dp, color.copy(alpha = 0.45f)),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(3.dp),
        ) {
            if (icon != null) {
                Icon(icon, contentDescription = null, tint = color, modifier = Modifier.size(12.dp))
            }
            Text(text, style = MaterialTheme.typography.labelSmall, color = color, fontWeight = FontWeight.Bold)
        }
    }
}
