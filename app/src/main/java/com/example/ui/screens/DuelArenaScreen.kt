package com.example.ui.screens

import android.content.Intent
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Diamond
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.HourglassTop
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Pets
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.SkipNext
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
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
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.game.CombatTriangle
import com.example.game.CombatantState
import com.example.game.CustomArtRegistry
import com.example.game.MatchupKind
import com.example.game.SpellCard
import com.example.game.SpellEngine
import com.example.ui.components.AnimatedSpriteView
import com.example.ui.components.AsyncDrawableImage
import com.example.ui.components.EnemyDetailDialog
import com.example.ui.components.HangingEffectsRow
import com.example.ui.components.HpBarMeter
import com.example.ui.components.PetDetailDialog
import com.example.ui.components.PipRow
import com.example.ui.components.SchoolBadge
import com.example.ui.components.SchoolEmblemCircle
import com.example.ui.components.SpellBurstOverlay
import com.example.ui.components.SpellCardTile
import com.example.ui.components.SpellDetailDialog
import com.example.ui.components.StatusEffectsDetailDialog
import com.example.ui.theme.ArcaneOutline
import com.example.ui.theme.AstralCyan
import com.example.ui.theme.BurnishedGold
import com.example.ui.theme.DamageRed
import com.example.ui.theme.FizzleAmber
import com.example.ui.theme.HealGreen
import com.example.ui.theme.MistLavender
import com.example.ui.theme.ObsidianNight
import com.example.ui.theme.StarlightWhite
import com.example.ui.theme.TwilightSurface
import com.example.viewmodel.ActiveDuelMode
import com.example.viewmodel.DuelUiState

@Composable
fun DuelArenaScreen(
    state: DuelUiState,
    onSelectCard: (Int) -> Unit,
    onSelectTarget: (Int) -> Unit,
    onCastSelected: () -> Unit,
    onDiscardSelected: () -> Unit,
    onPassTurn: () -> Unit,
    onStartCampaignStage: (String) -> Unit,
    onStartTowerFloor: (String, Int) -> Unit,
    onLeaveDuel: () -> Unit,
    onShowMessage: (String) -> Unit,
    onBurstFinished: (Long) -> Unit = {},
    onInvokePetAbility: () -> Unit = {},
) {
    val context = LocalContext.current
    val clipboard = LocalClipboardManager.current
    var showLeaveConfirm by remember { mutableStateOf(false) }
    var showLog by remember { mutableStateOf(false) }
    var inspectedEnemy by remember { mutableStateOf<CombatantState?>(null) }
    var inspectedSpell by remember { mutableStateOf<SpellCard?>(null) }
    var inspectedStatusOwner by remember { mutableStateOf<CombatantState?>(null) }
    var showPetDialog by remember { mutableStateOf(false) }

    BackHandler {
        if (state.status == "victory" || state.status == "defeat") {
            onLeaveDuel()
        } else {
            showLeaveConfirm = true
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(ObsidianNight),
    ) {
        AsyncDrawableImage(
            resId = R.drawable.img_arena_bg,
            contentDescription = "Mystical circular stone duel arena",
            modifier = Modifier.fillMaxSize(),
        )
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        0.0f to ObsidianNight.copy(alpha = 0.72f),
                        0.45f to ObsidianNight.copy(alpha = 0.38f),
                        0.72f to ObsidianNight.copy(alpha = 0.85f),
                        1.0f to ObsidianNight.copy(alpha = 0.96f),
                    )
                ),
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .widthIn(max = 760.dp)
                .align(Alignment.TopCenter),
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                IconButton(
                    onClick = {
                        if (state.status == "victory" || state.status == "defeat") onLeaveDuel()
                        else showLeaveConfirm = true
                    },
                    modifier = Modifier.testTag("arena_back_button"),
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = stringResource(R.string.forfeit_duel),
                        tint = StarlightWhite,
                    )
                }

                Surface(
                    shape = RoundedCornerShape(50),
                    color = TwilightSurface.copy(alpha = 0.9f),
                    border = BorderStroke(1.dp, BurnishedGold.copy(alpha = 0.6f)),
                ) {
                    Text(
                        text = buildString {
                            append("ROUND ${state.round}")
                            when (state.mode) {
                                is ActiveDuelMode.Campaign -> append(" • STAGE ${state.mode.stage.romanNumeral}")
                                is ActiveDuelMode.Tower -> append(" • FLOOR ${state.mode.floor}/${state.mode.run.maxFloors}")
                                is ActiveDuelMode.Online -> append(" • ${state.mode.roomCode}")
                                ActiveDuelMode.None -> Unit
                            }
                        },
                        style = MaterialTheme.typography.labelLarge,
                        color = BurnishedGold,
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp),
                    )
                }

                IconButton(
                    onClick = { showLog = !showLog },
                    modifier = Modifier.testTag("toggle_combat_log_button"),
                ) {
                    Icon(
                        imageVector = Icons.Filled.History,
                        contentDescription = "Combat log",
                        tint = StarlightWhite,
                    )
                }
            }

            if (state.status == "waiting" && state.mode is ActiveDuelMode.Online) {
                Spacer(Modifier.weight(1f))
                Surface(
                    shape = RoundedCornerShape(26.dp),
                    color = TwilightSurface.copy(alpha = 0.94f),
                    border = BorderStroke(1.5.dp, BurnishedGold.copy(alpha = 0.7f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 24.dp),
                ) {
                    Column(
                        modifier = Modifier.padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        CircularProgressIndicator(color = BurnishedGold, modifier = Modifier.size(34.dp))
                        Text(
                            text = "Waiting for Friend",
                            style = MaterialTheme.typography.headlineMedium,
                            color = StarlightWhite,
                        )
                        Text(
                            text = "Share this code so they can join your duel circle:",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MistLavender,
                            textAlign = TextAlign.Center,
                        )
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = ObsidianNight,
                            border = BorderStroke(2.dp, BurnishedGold),
                        ) {
                            Text(
                                text = state.mode.roomCode,
                                style = MaterialTheme.typography.displayLarge,
                                color = BurnishedGold,
                                modifier = Modifier.padding(horizontal = 26.dp, vertical = 10.dp),
                            )
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            OutlinedButton(
                                onClick = {
                                    clipboard.setText(AnnotatedString(state.mode.roomCode))
                                    onShowMessage("Room code ${state.mode.roomCode} copied!")
                                },
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                                    .testTag("copy_room_code_button"),
                            ) {
                                Icon(Icons.Filled.ContentCopy, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(6.dp))
                                Text("Copy")
                            }
                            Button(
                                onClick = {
                                    val send = Intent(Intent.ACTION_SEND).apply {
                                        type = "text/plain"
                                        putExtra(
                                            Intent.EXTRA_TEXT,
                                            "Join my SpellCircle duel! Room code: ${state.mode.roomCode}",
                                        )
                                    }
                                    context.startActivity(Intent.createChooser(send, "Share Duel Code"))
                                },
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = BurnishedGold,
                                    contentColor = ObsidianNight,
                                ),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                                    .testTag("share_room_code_button"),
                            ) {
                                Icon(Icons.Filled.Share, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(6.dp))
                                Text("Share")
                            }
                        }
                    }
                }
                Spacer(Modifier.weight(1f))
            } else {
                val isAoeSelected = state.isAoeSelected
                if (state.enemies.size == 1) {
                    val onlyEnemy = state.enemies.first()
                    SingleOpponentCard(
                        enemy = onlyEnemy,
                        isAoeTarget = isAoeSelected && onlyEnemy.isAlive,
                        onInspectEnemy = { inspectedEnemy = onlyEnemy },
                        onInspectEffects = { inspectedStatusOwner = onlyEnemy },
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp),
                    )
                } else {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        state.enemies.forEachIndexed { idx, enemy ->
                            val isSelected = idx == state.selectedTargetIndex && enemy.isAlive
                            CompactEnemyTargetCard(
                                enemy = enemy,
                                isSelected = isSelected,
                                isAoeTarget = isAoeSelected && enemy.isAlive,
                                onClick = { onSelectTarget(idx) },
                                onInspect = { inspectedEnemy = enemy },
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("enemy_target_$idx"),
                            )
                        }
                    }
                    val activeTarget = state.enemies.getOrNull(state.selectedTargetIndex)
                    if (activeTarget != null && activeTarget.effects.isNotEmpty() && activeTarget.isAlive) {
                        Box(
                            modifier = Modifier
                                .padding(horizontal = 12.dp, vertical = 3.dp)
                                .clickable { inspectedStatusOwner = activeTarget },
                        ) {
                            HangingEffectsRow(effects = activeTarget.effects)
                        }
                    }
                }

                Spacer(Modifier.weight(1f))

                AnimatedContent(
                    targetState = state.lastBannerText,
                    label = "combat_banner",
                    modifier = Modifier.padding(horizontal = 18.dp),
                ) { text ->
                    val isReaction = state.lastBannerType == "REACTION"
                    val bannerColor = when (state.lastBannerType) {
                        "REACTION" -> BurnishedGold
                        "DAMAGE" -> DamageRed
                        "HEAL" -> HealGreen
                        "FIZZLE" -> FizzleAmber
                        "BUFF" -> BurnishedGold
                        else -> state.lastBannerSchool.primaryColor
                    }
                    Surface(
                        shape = RoundedCornerShape(18.dp),
                        color = if (isReaction) BurnishedGold.copy(alpha = 0.22f) else ObsidianNight.copy(alpha = 0.88f),
                        border = BorderStroke(if (isReaction) 2.dp else 1.5.dp, bannerColor.copy(alpha = 0.85f)),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Column(
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                        ) {
                            if (isReaction) {
                                Text(
                                    text = "ELEMENTAL REACTION!",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = BurnishedGold,
                                    fontWeight = FontWeight.Bold,
                                )
                            }
                            Text(
                                text = text,
                                style = MaterialTheme.typography.titleSmall,
                                color = StarlightWhite,
                                textAlign = TextAlign.Center,
                            )
                        }
                    }
                }

                AnimatedVisibility(visible = showLog) {
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = TwilightSurface.copy(alpha = 0.94f),
                        border = BorderStroke(1.dp, ArcaneOutline),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 18.dp, vertical = 6.dp),
                    ) {
                        Column(
                            modifier = Modifier.padding(10.dp),
                            verticalArrangement = Arrangement.spacedBy(3.dp),
                        ) {
                            state.turnLog.take(6).forEach { entry ->
                                Text(
                                    text = "R${entry.round}: ${entry.text}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = if (entry.actionType == "REACTION") BurnishedGold else MistLavender,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            }
                        }
                    }
                }

                Spacer(Modifier.weight(1f))

                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = TwilightSurface.copy(alpha = 0.92f),
                    border = BorderStroke(
                        width = if (state.isPlayerTurn) 1.5.dp else 1.dp,
                        color = if (state.isPlayerTurn) BurnishedGold else ArcaneOutline,
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp),
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                Text(
                                    text = state.player.name,
                                    style = MaterialTheme.typography.titleMedium,
                                    color = StarlightWhite,
                                )
                                SchoolBadge(school = state.player.school, compact = true)
                            }
                            Surface(
                                shape = RoundedCornerShape(50),
                                color = if (state.isPlayerTurn) BurnishedGold.copy(alpha = 0.22f) else ArcaneOutline.copy(alpha = 0.35f),
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                                ) {
                                    if (!state.isPlayerTurn) {
                                        Icon(
                                            imageVector = Icons.Filled.HourglassTop,
                                            contentDescription = null,
                                            tint = MistLavender,
                                            modifier = Modifier.size(12.dp),
                                        )
                                    }
                                    Text(
                                        text = when {
                                            state.isResolving -> "Resolving..."
                                            state.isPlayerTurn -> "YOUR TURN"
                                            else -> "Enemy Turn"
                                        },
                                        style = MaterialTheme.typography.labelSmall,
                                        color = if (state.isPlayerTurn) BurnishedGold else MistLavender,
                                    )
                                }
                            }
                        }

                        HpBarMeter(
                            hp = state.player.hp,
                            maxHp = state.player.maxHp,
                            accentColor = state.player.school.primaryColor,
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            PipRow(regularPips = state.player.regularPips, powerPips = state.player.powerPips)
                            Text(
                                text = "Deck: ${state.drawPileCount}",
                                style = MaterialTheme.typography.labelSmall,
                                color = MistLavender,
                            )
                        }
                        HangingEffectsRow(
                            effects = state.player.effects,
                            modifier = Modifier.clickable { inspectedStatusOwner = state.player },
                        )
                    }
                }

                Spacer(Modifier.height(10.dp))

                val targetForPreview = state.opponent
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 14.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    itemsIndexed(state.hand, key = { idx, card -> "${idx}_${card.id}_${card.upgradeRank}" }) { index, card ->
                        val affordable = SpellEngine.canAfford(
                            wizardSchool = state.player.school,
                            regularPips = state.player.regularPips,
                            powerPips = state.player.powerPips,
                            spell = card,
                        )
                        val cardMatchup = if (card.isOffensive && targetForPreview.isAlive) {
                            CombatTriangle.matchup(card.school, targetForPreview.school)
                        } else {
                            MatchupKind.NEUTRAL
                        }
                        SpellCardTile(
                            spell = card,
                            affordable = affordable,
                            selected = state.selectedCardIndex == index,
                            matchup = cardMatchup,
                            onClick = { onSelectCard(index) },
                            modifier = Modifier.testTag("hand_card_$index"),
                        )
                    }
                }

                Spacer(Modifier.height(10.dp))

                val selectedCard = state.selectedCardIndex?.let { state.hand.getOrNull(it) }
                val canCastSelected = selectedCard != null &&
                    state.isPlayerTurn &&
                    !state.isResolving &&
                    SpellEngine.canAfford(
                        state.player.school,
                        state.player.regularPips,
                        state.player.powerPips,
                        selectedCard,
                    )

                // Active Pet Assist + Selected Spell Details Row
                val equippedPet = state.activePet
                if (equippedPet != null || selectedCard != null) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp)
                            .padding(bottom = 4.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        if (equippedPet != null) {
                            val canAffordPet = SpellEngine.canAffordPetAbility(state.player, equippedPet)
                            val ready = state.isPlayerTurn && !state.isResolving && state.petCooldown == 0 && canAffordPet
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = if (ready) AstralCyan.copy(alpha = 0.2f) else TwilightSurface.copy(alpha = 0.9f),
                                border = BorderStroke(
                                    1.2.dp,
                                    if (ready) AstralCyan else ArcaneOutline,
                                ),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                                    .clickable(enabled = ready, onClick = onInvokePetAbility)
                                    .testTag("arena_pet_assist_button"),
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 8.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(30.dp)
                                            .clip(CircleShape)
                                            .background(ObsidianNight),
                                    ) {
                                        AnimatedSpriteView(
                                            assetGifPath = equippedPet.animatedGifAsset,
                                            fallbackRes = equippedPet.portraitRes,
                                            contentDescription = equippedPet.name,
                                            modifier = Modifier.fillMaxSize(),
                                        )
                                    }
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = if (state.petCooldown > 0) {
                                                "${equippedPet.name} (CD ${state.petCooldown})"
                                            } else {
                                                "PET: ${equippedPet.activeAbility.name}"
                                            },
                                            style = MaterialTheme.typography.labelSmall,
                                            color = if (ready) AstralCyan else MistLavender,
                                            fontWeight = FontWeight.Bold,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                        )
                                        Text(
                                            text = "Uses ${equippedPet.activeAbility.pipCost} of your pip(s) • 100% acc",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = if (canAffordPet) BurnishedGold else DamageRed,
                                            maxLines = 1,
                                        )
                                    }
                                    IconButton(
                                        onClick = { showPetDialog = true },
                                        modifier = Modifier.testTag("arena_pet_info_button"),
                                    ) {
                                        Icon(
                                            imageVector = Icons.Filled.Info,
                                            contentDescription = "Pet details",
                                            tint = AstralCyan,
                                            modifier = Modifier.size(18.dp),
                                        )
                                    }
                                }
                            }
                        }
                        if (selectedCard != null) {
                            OutlinedButton(
                                onClick = { inspectedSpell = selectedCard },
                                shape = RoundedCornerShape(12.dp),
                                border = BorderStroke(1.dp, selectedCard.school.primaryColor.copy(alpha = 0.7f)),
                                contentPadding = PaddingValues(horizontal = 10.dp),
                                modifier = Modifier
                                    .height(48.dp)
                                    .testTag("arena_spell_info_button"),
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Info,
                                    contentDescription = "Spell details",
                                    tint = selectedCard.school.glowColor,
                                    modifier = Modifier.size(16.dp),
                                )
                                Spacer(Modifier.width(4.dp))
                                Text("Info", color = selectedCard.school.glowColor, maxLines = 1)
                            }
                        }
                    }
                }

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 6.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    OutlinedButton(
                        onClick = onPassTurn,
                        enabled = state.isPlayerTurn && !state.isResolving,
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(1.dp, ArcaneOutline),
                        modifier = Modifier
                            .height(48.dp)
                            .testTag("pass_turn_button"),
                    ) {
                        Icon(Icons.Filled.SkipNext, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("+1 Pip")
                    }

                    OutlinedButton(
                        onClick = onDiscardSelected,
                        enabled = selectedCard != null && state.isPlayerTurn && !state.isResolving,
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(1.dp, ArcaneOutline),
                        modifier = Modifier
                            .height(48.dp)
                            .testTag("discard_card_button"),
                    ) {
                        Icon(Icons.Filled.DeleteOutline, contentDescription = "Discard selected card", modifier = Modifier.size(18.dp))
                    }

                    Button(
                        onClick = onCastSelected,
                        enabled = canCastSelected,
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = BurnishedGold,
                            contentColor = ObsidianNight,
                        ),
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("cast_spell_button"),
                    ) {
                        Icon(Icons.Filled.AutoAwesome, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text(
                            text = when {
                                selectedCard == null -> stringResource(R.string.cast_spell)
                                selectedCard.isAoe -> "Cast ${selectedCard.name} (ALL)"
                                else -> "Cast ${selectedCard.name}"
                            },
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }
            }
        }

        // High-impact elemental particle burst animations for cast spells
        SpellBurstOverlay(
            burst = state.activeBurst,
            onFinished = onBurstFinished,
            modifier = Modifier.fillMaxSize(),
        )

        // Optional animated summon/pet sprite preview during high-impact casts
        val summonAsset = state.lastSummonSpriteAsset
        if (state.activeBurst != null && !summonAsset.isNullOrBlank()) {
            Box(
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .padding(top = 128.dp)
                    .size(132.dp)
                    .clip(RoundedCornerShape(18.dp))
                    .background(ObsidianNight.copy(alpha = 0.65f))
                    .border(1.5.dp, BurnishedGold.copy(alpha = 0.7f), RoundedCornerShape(18.dp)),
                contentAlignment = Alignment.Center,
            ) {
                AnimatedSpriteView(
                    assetGifPath = summonAsset,
                    fallbackRes = R.drawable.img_spell_phoenix,
                    contentDescription = "Animated spell summon",
                    scaleType = android.widget.ImageView.ScaleType.FIT_CENTER,
                    modifier = Modifier.fillMaxSize().padding(4.dp),
                )
            }
        }

        if (state.status == "victory" || state.status == "defeat") {
            val won = state.status == "victory"
            val nextId = state.nextStageId
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(ObsidianNight.copy(alpha = 0.78f))
                    .clickable(enabled = false) {},
                contentAlignment = Alignment.Center,
            ) {
                Surface(
                    shape = RoundedCornerShape(28.dp),
                    color = TwilightSurface,
                    border = BorderStroke(2.dp, if (won) BurnishedGold else DamageRed),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(24.dp)
                        .widthIn(max = 420.dp),
                ) {
                    Column(
                        modifier = Modifier.padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Filled.EmojiEvents,
                            contentDescription = null,
                            tint = if (won) BurnishedGold else DamageRed,
                            modifier = Modifier.size(56.dp),
                        )
                        Text(
                            text = stringResource(if (won) R.string.victory_title else R.string.defeat_title),
                            style = MaterialTheme.typography.displayMedium,
                            color = if (won) BurnishedGold else DamageRed,
                        )
                        Text(
                            text = state.winnerLabel,
                            style = MaterialTheme.typography.bodyLarge,
                            color = StarlightWhite,
                            textAlign = TextAlign.Center,
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Surface(shape = RoundedCornerShape(12.dp), color = ObsidianNight) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                                ) {
                                    Icon(Icons.Filled.Diamond, contentDescription = null, tint = BurnishedGold, modifier = Modifier.size(15.dp))
                                    Text(
                                        text = "+${state.shardReward} Shards",
                                        style = MaterialTheme.typography.labelLarge,
                                        color = BurnishedGold,
                                    )
                                }
                            }
                            Surface(shape = RoundedCornerShape(12.dp), color = ObsidianNight) {
                                Text(
                                    text = "+${state.xpReward} XP",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = HealGreen,
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                                )
                            }
                        }
                        if (!state.droppedGearName.isNullOrBlank()) {
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = HealGreen.copy(alpha = 0.18f),
                                border = BorderStroke(1.dp, HealGreen),
                            ) {
                                Text(
                                    text = "GEAR DROP: ${state.droppedGearName}!",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = HealGreen,
                                    textAlign = TextAlign.Center,
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                                )
                            }
                        }
                        if (state.comboSummary.isNotBlank()) {
                            Text(
                                text = state.comboSummary,
                                style = MaterialTheme.typography.labelSmall,
                                color = MistLavender,
                                textAlign = TextAlign.Center,
                            )
                        }
                        Spacer(Modifier.height(4.dp))
                        if (won && nextId != null) {
                            Button(
                                onClick = { onStartCampaignStage(nextId) },
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = BurnishedGold,
                                    contentColor = ObsidianNight,
                                ),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(50.dp)
                                    .testTag("next_stage_button"),
                            ) {
                                Icon(Icons.Filled.PlayArrow, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(6.dp))
                                Text("Next Stage")
                            }
                        }
                        val nextTowerFloor = state.nextTowerFloor
                        if (won && state.mode is ActiveDuelMode.Tower && nextTowerFloor != null) {
                            Button(
                                onClick = { onStartTowerFloor(state.mode.run.id, nextTowerFloor) },
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = BurnishedGold,
                                    contentColor = ObsidianNight,
                                ),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(50.dp)
                                    .testTag("next_tower_floor_button"),
                            ) {
                                Icon(Icons.Filled.PlayArrow, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(6.dp))
                                Text("Next Floor ($nextTowerFloor/${state.mode.run.maxFloors})")
                            }
                        }
                        if (state.mode is ActiveDuelMode.Campaign) {
                            OutlinedButton(
                                onClick = { onStartCampaignStage(state.mode.stage.id) },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(50.dp)
                                    .testTag("rematch_button"),
                            ) {
                                Text(stringResource(R.string.rematch), color = BurnishedGold)
                            }
                        } else if (state.mode is ActiveDuelMode.Tower) {
                            OutlinedButton(
                                onClick = { onStartTowerFloor(state.mode.run.id, state.mode.floor) },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(50.dp)
                                    .testTag("retry_floor_button"),
                            ) {
                                Text("Replay Floor ${state.mode.floor}", color = BurnishedGold)
                            }
                        }
                        OutlinedButton(
                            onClick = onLeaveDuel,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(50.dp)
                                .testTag("return_citadel_button"),
                        ) {
                            Text(stringResource(R.string.return_citadel), color = StarlightWhite)
                        }
                    }
                }
            }
        }
    }

    if (showLeaveConfirm) {
        AlertDialog(
            onDismissRequest = { showLeaveConfirm = false },
            containerColor = TwilightSurface,
            title = { Text("Leave Duel?", color = StarlightWhite) },
            text = { Text("Leaving an active duel forfeits the match.", color = MistLavender) },
            confirmButton = {
                Button(
                    onClick = {
                        showLeaveConfirm = false
                        onLeaveDuel()
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = DamageRed,
                        contentColor = StarlightWhite,
                    ),
                ) {
                    Text(stringResource(R.string.forfeit_duel))
                }
            },
            dismissButton = {
                TextButton(onClick = { showLeaveConfirm = false }) {
                    Text("Stay", color = MistLavender)
                }
            },
        )
    }

    inspectedEnemy?.let { enemy ->
        EnemyDetailDialog(
            enemy = enemy,
            playerSchool = state.player.school,
            onDismiss = { inspectedEnemy = null },
        )
    }

    inspectedSpell?.let { spell ->
        SpellDetailDialog(
            spell = spell,
            playerSchool = state.player.school,
            opponentSchool = state.opponent.school,
            onDismiss = { inspectedSpell = null },
        )
    }

    inspectedStatusOwner?.let { owner ->
        StatusEffectsDetailDialog(
            ownerName = owner.name,
            effects = owner.effects,
            onDismiss = { inspectedStatusOwner = null },
        )
    }

    if (showPetDialog && state.activePet != null) {
        PetDetailDialog(
            pet = state.activePet,
            isOwned = true,
            isEquipped = true,
            canAfford = true,
            onDismiss = { showPetDialog = false },
        )
    }
}

@Composable
private fun SingleOpponentCard(
    enemy: CombatantState,
    isAoeTarget: Boolean,
    onInspectEnemy: () -> Unit,
    onInspectEffects: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        shape = RoundedCornerShape(20.dp),
        color = TwilightSurface.copy(alpha = 0.88f),
        border = BorderStroke(
            width = if (isAoeTarget) 2.5.dp else 1.5.dp,
            color = if (isAoeTarget) BurnishedGold else enemy.school.primaryColor.copy(alpha = 0.65f),
        ),
        modifier = modifier.clickable(onClick = onInspectEnemy),
    ) {
        Column(
            modifier = Modifier.padding(10.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                if (enemy.portraitRes != null) {
                    AnimatedSpriteView(
                        assetGifPath = CustomArtRegistry.animatedGifForPortrait(enemy.portraitRes),
                        fallbackRes = enemy.portraitRes,
                        contentDescription = enemy.name,
                        modifier = Modifier
                            .size(58.dp)
                            .clip(CircleShape)
                            .border(2.dp, enemy.school.primaryColor, CircleShape),
                    )
                } else {
                    SchoolEmblemCircle(school = enemy.school, size = 54.dp)
                }
                Spacer(Modifier.width(10.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        Text(
                            text = enemy.name,
                            style = MaterialTheme.typography.titleMedium,
                            color = StarlightWhite,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f, fill = false),
                        )
                        SchoolBadge(school = enemy.school, compact = true)
                        if (isAoeTarget) {
                            Surface(shape = RoundedCornerShape(6.dp), color = BurnishedGold) {
                                Text(
                                    text = "ALL",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = ObsidianNight,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(horizontal = 5.dp, vertical = 2.dp),
                                )
                            }
                        }
                    }
                    Spacer(Modifier.height(4.dp))
                    HpBarMeter(hp = enemy.hp, maxHp = enemy.maxHp, accentColor = enemy.school.primaryColor)
                }
                IconButton(onClick = onInspectEnemy, modifier = Modifier.testTag("enemy_info_button")) {
                    Icon(Icons.Filled.Info, contentDescription = "Enemy info", tint = AstralCyan, modifier = Modifier.size(18.dp))
                }
            }
            PipRow(regularPips = enemy.regularPips, powerPips = enemy.powerPips)
            HangingEffectsRow(
                effects = enemy.effects,
                modifier = Modifier.clickable(onClick = onInspectEffects),
            )
        }
    }
}

@Composable
private fun CompactEnemyTargetCard(
    enemy: CombatantState,
    isSelected: Boolean,
    isAoeTarget: Boolean,
    onClick: () -> Unit,
    onInspect: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val borderColor = when {
        !enemy.isAlive -> ArcaneOutline.copy(alpha = 0.35f)
        isAoeTarget || isSelected -> BurnishedGold
        else -> enemy.school.primaryColor.copy(alpha = 0.55f)
    }

    Surface(
        shape = RoundedCornerShape(16.dp),
        color = TwilightSurface.copy(alpha = if (enemy.isAlive) 0.9f else 0.45f),
        border = BorderStroke(if (isSelected || isAoeTarget) 2.5.dp else 1.dp, borderColor),
        modifier = modifier
            .alpha(if (enemy.isAlive) 1f else 0.5f)
            .clickable(enabled = enemy.isAlive, onClick = onClick),
    ) {
        Column(
            modifier = Modifier.padding(8.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(5.dp),
        ) {
            Box(modifier = Modifier.size(46.dp)) {
                if (enemy.portraitRes != null) {
                    AnimatedSpriteView(
                        assetGifPath = CustomArtRegistry.animatedGifForPortrait(enemy.portraitRes),
                        fallbackRes = enemy.portraitRes,
                        contentDescription = enemy.name,
                        modifier = Modifier
                            .fillMaxSize()
                            .clip(CircleShape)
                            .border(1.5.dp, enemy.school.primaryColor, CircleShape),
                    )
                } else {
                    SchoolEmblemCircle(school = enemy.school, size = 44.dp)
                }
                if (!enemy.isAlive) {
                    Surface(
                        shape = RoundedCornerShape(6.dp),
                        color = DamageRed,
                        modifier = Modifier.align(Alignment.Center),
                    ) {
                        Text(
                            text = "KO",
                            style = MaterialTheme.typography.labelSmall,
                            color = StarlightWhite,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 5.dp, vertical = 1.dp),
                        )
                    }
                } else if (isAoeTarget || isSelected) {
                    Surface(
                        shape = RoundedCornerShape(6.dp),
                        color = BurnishedGold,
                        modifier = Modifier.align(Alignment.TopEnd),
                    ) {
                        Text(
                            text = if (isAoeTarget) "ALL" else "AIM",
                            style = MaterialTheme.typography.labelSmall,
                            color = ObsidianNight,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 4.dp, vertical = 1.dp),
                        )
                    }
                }
            }

            Text(
                text = enemy.name,
                style = MaterialTheme.typography.labelMedium,
                color = StarlightWhite,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )

            HpBarMeter(
                hp = enemy.hp,
                maxHp = enemy.maxHp,
                accentColor = enemy.school.primaryColor,
                barHeight = 8.dp,
            )

            Text(
                text = if (enemy.isAlive) "${enemy.regularPips}+${enemy.powerPips}★ • ${enemy.school.shortName}" else "Defeated",
                style = MaterialTheme.typography.labelSmall,
                color = if (enemy.isAlive) MistLavender else DamageRed,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            if (enemy.isAlive) {
                Text(
                    text = "Details",
                    style = MaterialTheme.typography.labelSmall,
                    color = AstralCyan,
                    modifier = Modifier.clickable(onClick = onInspect).padding(horizontal = 4.dp, vertical = 2.dp),
                )
            }
        }
    }
}
