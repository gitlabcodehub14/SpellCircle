package com.example.ui.screens

import android.content.Intent
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Diamond
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.HourglassTop
import androidx.compose.material.icons.filled.Info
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
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.game.CardBackCatalog
import com.example.game.CombatTriangle
import com.example.game.CombatantState
import com.example.game.CustomArtRegistry
import com.example.game.MatchupKind
import com.example.game.SpellCard
import com.example.game.SpellEngine
import com.example.game.WeeklyTournamentDef
import com.example.ui.components.AnimatedSpriteView
import com.example.ui.components.AsyncDrawableImage
import com.example.ui.components.CardBackTile
import com.example.ui.components.EnemyDetailDialog
import com.example.ui.components.HangingEffectsRow
import com.example.ui.components.HpBarMeter
import com.example.ui.components.PetDetailDialog
import com.example.ui.components.PipRow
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
import com.example.ui.theme.PipPower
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
    onStartTournamentMatch: (WeeklyTournamentDef, Int) -> Unit = { _, _ -> },
    onLeaveDuel: () -> Unit,
    onShowMessage: (String) -> Unit,
    onBurstFinished: (Long) -> Unit = {},
    onInvokePetAbility: () -> Unit = {},
) {
    val context = LocalContext.current
    val clipboard = LocalClipboardManager.current
    var showLeaveConfirm by remember { mutableStateOf(false) }
    var showLog by remember { mutableStateOf(false) }
    var isHandExpanded by remember { mutableStateOf(true) }
    var inspectedEnemy by remember { mutableStateOf<CombatantState?>(null) }
    var inspectedSpell by remember { mutableStateOf<SpellCard?>(null) }
    var inspectedStatusOwner by remember { mutableStateOf<CombatantState?>(null) }
    var showPetDialog by remember { mutableStateOf(false) }

    BackHandler {
        when {
            showLog -> showLog = false
            state.status == "victory" || state.status == "defeat" -> onLeaveDuel()
            else -> showLeaveConfirm = true
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(ObsidianNight),
    ) {
        // Full-bleed mystical stone duel circle background
        AsyncDrawableImage(
            resId = R.drawable.img_arena_bg,
            contentDescription = "Mystical circular stone duel arena",
            modifier = Modifier.fillMaxSize(),
        )
        // Lighter central scrim so the battle circle stays wide open and vibrant
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        0.0f to ObsidianNight.copy(alpha = 0.62f),
                        0.22f to ObsidianNight.copy(alpha = 0.14f),
                        0.54f to ObsidianNight.copy(alpha = 0.18f),
                        0.76f to ObsidianNight.copy(alpha = 0.72f),
                        1.0f to ObsidianNight.copy(alpha = 0.94f),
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
            // ---- Compact Top Bar ----
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 4.dp, vertical = 2.dp),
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
                    color = ObsidianNight.copy(alpha = 0.78f),
                    border = BorderStroke(1.dp, BurnishedGold.copy(alpha = 0.55f)),
                ) {
                    Text(
                        text = buildString {
                            append("R${state.round}")
                            when (state.mode) {
                                is ActiveDuelMode.Campaign -> append(" • STAGE ${state.mode.stage.romanNumeral}")
                                is ActiveDuelMode.Tower -> append(" • FL ${state.mode.floor}/${state.mode.run.maxFloors}")
                                is ActiveDuelMode.Tournament -> append(" • CUP ${state.mode.cup.roundShortLabel(state.mode.roundIndex)}")
                                is ActiveDuelMode.Online -> append(" • ${state.mode.roomCode}")
                                ActiveDuelMode.None -> Unit
                            }
                        },
                        style = MaterialTheme.typography.labelMedium,
                        color = BurnishedGold,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp),
                    )
                }

                IconButton(
                    onClick = { showLog = !showLog },
                    modifier = Modifier.testTag("toggle_combat_log_button"),
                ) {
                    Icon(
                        imageVector = Icons.Filled.History,
                        contentDescription = "Combat log",
                        tint = if (showLog) BurnishedGold else StarlightWhite,
                    )
                }
            }

            if (state.status == "waiting" && state.mode is ActiveDuelMode.Online) {
                Spacer(Modifier.weight(1f))
                WaitingRoomOverlayCard(
                    roomCode = state.mode.roomCode,
                    onCopy = {
                        clipboard.setText(AnnotatedString(state.mode.roomCode))
                        onShowMessage("Room code ${state.mode.roomCode} copied!")
                    },
                    onShare = {
                        val send = Intent(Intent.ACTION_SEND).apply {
                            type = "text/plain"
                            putExtra(
                                Intent.EXTRA_TEXT,
                                "Join my SpellCircle duel! Room code: ${state.mode.roomCode}",
                            )
                        }
                        context.startActivity(Intent.createChooser(send, "Share Duel Code"))
                    },
                )
                Spacer(Modifier.weight(1f))
            } else {
                val isAoeSelected = state.isAoeSelected

                // ---- Compact Top Enemy Status Strip ----
                if (state.enemies.size == 1) {
                    val onlyEnemy = state.enemies.first()
                    CompactSingleEnemyBar(
                        enemy = onlyEnemy,
                        isAoeTarget = isAoeSelected && onlyEnemy.isAlive,
                        onInspectEnemy = { inspectedEnemy = onlyEnemy },
                        onInspectEffects = { inspectedStatusOwner = onlyEnemy },
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 10.dp),
                    )
                } else {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 10.dp),
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        state.enemies.forEachIndexed { idx, enemy ->
                            val isSelected = idx == state.selectedTargetIndex && enemy.isAlive
                            SlimEnemyChip(
                                enemy = enemy,
                                isSelected = isSelected,
                                isAoeTarget = isAoeSelected && enemy.isAlive,
                                onClick = {
                                    if (isSelected) inspectedEnemy = enemy else onSelectTarget(idx)
                                },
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
                                .padding(horizontal = 10.dp, vertical = 2.dp)
                                .clickable { inspectedStatusOwner = activeTarget },
                        ) {
                            HangingEffectsRow(effects = activeTarget.effects)
                        }
                    }
                }

                // ---- Open Center Battle Stage (Unobstructed Duel Circle!) ----
                BoxWithConstraints(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                        .padding(horizontal = 10.dp),
                ) {
                    val singleFigureSize = (maxHeight - 54.dp).coerceIn(64.dp, 136.dp)
                    val multiFigureSize = (maxHeight - 62.dp).coerceIn(52.dp, 92.dp)
                    val summonSize = (maxHeight - 44.dp).coerceIn(64.dp, 120.dp)

                    // Floating animated enemy sprites inside the stone duel circle
                    Row(
                        modifier = Modifier
                            .align(Alignment.Center)
                            .fillMaxWidth()
                            .padding(bottom = 26.dp),
                        horizontalArrangement = Arrangement.SpaceEvenly,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        state.enemies.forEachIndexed { idx, enemy ->
                            val isSelected = idx == state.selectedTargetIndex && enemy.isAlive
                            ArenaEnemyFigure(
                                enemy = enemy,
                                isSingle = state.enemies.size == 1,
                                figureSize = if (state.enemies.size == 1) singleFigureSize else multiFigureSize,
                                isSelected = isSelected,
                                isAoeTarget = isAoeSelected && enemy.isAlive,
                                onClick = {
                                    if (!enemy.isAlive) return@ArenaEnemyFigure
                                    if (state.enemies.size == 1 || isSelected) {
                                        inspectedEnemy = enemy
                                    } else {
                                        onSelectTarget(idx)
                                    }
                                },
                            )
                        }
                    }

                    // Summon/Pet animated cast preview centered inside the open arena
                    val summonAsset = state.lastSummonSpriteAsset
                    if (state.activeBurst != null && !summonAsset.isNullOrBlank()) {
                        Box(
                            modifier = Modifier
                                .align(Alignment.Center)
                                .size(summonSize)
                                .clip(RoundedCornerShape(18.dp))
                                .background(ObsidianNight.copy(alpha = 0.62f))
                                .border(1.5.dp, BurnishedGold.copy(alpha = 0.85f), RoundedCornerShape(18.dp)),
                            contentAlignment = Alignment.Center,
                        ) {
                            AnimatedSpriteView(
                                assetGifPath = summonAsset,
                                fallbackRes = R.drawable.img_spell_phoenix,
                                contentDescription = "Animated spell summon",
                                scaleType = android.widget.ImageView.ScaleType.FIT_CENTER,
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(4.dp),
                            )
                        }
                    }

                    // Compact floating battle banner pill near the bottom of the open arena
                    AnimatedContent(
                        targetState = state.lastBannerText,
                        label = "combat_banner",
                        modifier = Modifier
                            .align(Alignment.BottomCenter)
                            .padding(bottom = 4.dp),
                    ) { text ->
                        val isReaction = state.lastBannerType == "REACTION"
                        val isPetBanner = text.startsWith("[PET]")
                        val bannerColor = when {
                            isReaction -> BurnishedGold
                            isPetBanner -> AstralCyan
                            state.lastBannerType == "DAMAGE" -> DamageRed
                            state.lastBannerType == "HEAL" -> HealGreen
                            state.lastBannerType == "FIZZLE" -> FizzleAmber
                            state.lastBannerType == "BUFF" -> BurnishedGold
                            else -> state.lastBannerSchool.primaryColor
                        }
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = ObsidianNight.copy(alpha = if (isReaction) 0.86f else 0.72f),
                            border = BorderStroke(
                                width = if (isReaction || isPetBanner) 1.5.dp else 1.dp,
                                color = bannerColor.copy(alpha = 0.85f),
                            ),
                            modifier = Modifier.widthIn(max = 520.dp),
                        ) {
                            Text(
                                text = text,
                                style = MaterialTheme.typography.labelMedium,
                                color = if (isReaction) BurnishedGold else StarlightWhite,
                                fontWeight = if (isReaction || isPetBanner) FontWeight.SemiBold else FontWeight.Normal,
                                textAlign = TextAlign.Center,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp),
                            )
                        }
                    }
                }

                // ---- Compact Anchored Player Console ----
                Surface(
                    shape = RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp),
                    color = ObsidianNight.copy(alpha = 0.82f),
                    border = BorderStroke(
                        width = if (state.isPlayerTurn) 1.2.dp else 0.8.dp,
                        color = if (state.isPlayerTurn) BurnishedGold.copy(alpha = 0.75f) else ArcaneOutline.copy(alpha = 0.5f),
                    ),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 6.dp, bottom = 6.dp),
                        verticalArrangement = Arrangement.spacedBy(5.dp),
                    ) {
                        // Slim player HUD strip: Name, Turn badge, Deck count, Hand collapse toggle
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            SchoolEmblemCircle(school = state.player.school, size = 28.dp)
                            Column(
                                modifier = Modifier.weight(1f),
                                verticalArrangement = Arrangement.spacedBy(2.dp),
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                ) {
                                    Text(
                                        text = state.player.name,
                                        style = MaterialTheme.typography.labelLarge,
                                        color = StarlightWhite,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        modifier = Modifier.weight(1f, fill = false),
                                    )
                                    Surface(
                                        shape = RoundedCornerShape(50),
                                        color = if (state.isPlayerTurn) BurnishedGold.copy(alpha = 0.22f) else ArcaneOutline.copy(alpha = 0.35f),
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 1.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(3.dp),
                                        ) {
                                            if (!state.isPlayerTurn) {
                                                Icon(
                                                    imageVector = Icons.Filled.HourglassTop,
                                                    contentDescription = null,
                                                    tint = MistLavender,
                                                    modifier = Modifier.size(10.dp),
                                                )
                                            }
                                            Text(
                                                text = when {
                                                    state.isResolving -> "Casting..."
                                                    state.isPlayerTurn && state.petUsedThisTurn -> "CAST DECK"
                                                    state.isPlayerTurn -> "YOUR TURN"
                                                    else -> "Enemy"
                                                },
                                                style = MaterialTheme.typography.labelSmall,
                                                fontWeight = FontWeight.Bold,
                                                color = if (state.isPlayerTurn) BurnishedGold else MistLavender,
                                            )
                                        }
                                    }
                                }
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                ) {
                                    HpBarMeter(
                                        hp = state.player.hp,
                                        maxHp = state.player.maxHp,
                                        accentColor = state.player.school.primaryColor,
                                        compact = true,
                                        modifier = Modifier.weight(1f),
                                    )
                                    PipRow(
                                        regularPips = state.player.regularPips,
                                        powerPips = state.player.powerPips,
                                        compact = true,
                                    )
                                }
                            }
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp),
                            ) {
                                Box(contentAlignment = Alignment.BottomEnd) {
                                    CardBackTile(
                                        cardBack = CardBackCatalog.findById(state.equippedCardBackId),
                                        modifier = Modifier.width(24.dp),
                                        cornerRadius = 5.dp,
                                    )
                                    Surface(
                                        shape = CircleShape,
                                        color = ObsidianNight,
                                        border = BorderStroke(0.8.dp, BurnishedGold.copy(alpha = 0.7f)),
                                    ) {
                                        Text(
                                            text = "${state.drawPileCount}",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = BurnishedGold,
                                            fontWeight = FontWeight.Bold,
                                            modifier = Modifier.padding(horizontal = 3.dp),
                                        )
                                    }
                                }
                                IconButton(
                                    onClick = { isHandExpanded = !isHandExpanded },
                                    modifier = Modifier.testTag("toggle_hand_button"),
                                ) {
                                    Icon(
                                        imageVector = if (isHandExpanded) Icons.Filled.ExpandMore else Icons.Filled.ExpandLess,
                                        contentDescription = if (isHandExpanded) "Hide spell hand" else "Show spell hand",
                                        tint = BurnishedGold,
                                        modifier = Modifier.size(22.dp),
                                    )
                                }
                            }
                        }

                        // Player active status effects (only takes vertical space when non-empty)
                        if (state.player.effects.isNotEmpty()) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 10.dp)
                                    .clickable { inspectedStatusOwner = state.player },
                            ) {
                                HangingEffectsRow(effects = state.player.effects)
                            }
                        }

                        // Collapsible compact spell hand
                        val targetForPreview = state.opponent
                        AnimatedVisibility(
                            visible = isHandExpanded,
                            enter = expandVertically() + fadeIn(),
                            exit = shrinkVertically() + fadeOut(),
                        ) {
                            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                LazyRow(
                                    contentPadding = PaddingValues(horizontal = 10.dp),
                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                    modifier = Modifier.fillMaxWidth(),
                                ) {
                                    itemsIndexed(
                                        state.hand,
                                        key = { idx, card -> "${idx}_${card.id}_${card.upgradeRank}" },
                                    ) { index, card ->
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
                                            compact = true,
                                            onClick = { onSelectCard(index) },
                                            modifier = Modifier.testTag("hand_card_$index"),
                                        )
                                    }
                                }
                            }
                        }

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

                        // Active Pet Bonus Spell (keeps player turn active!) + Spell Info chip
                        val equippedPet = state.activePet
                        if (equippedPet != null || selectedCard != null) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 10.dp),
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                if (equippedPet != null) {
                                    val canAffordPet = SpellEngine.canAffordPetAbility(state.player, equippedPet)
                                    val ready = state.isPlayerTurn &&
                                        !state.isResolving &&
                                        !state.petUsedThisTurn &&
                                        state.petCooldown == 0 &&
                                        canAffordPet
                                    Surface(
                                        shape = RoundedCornerShape(12.dp),
                                        color = when {
                                            ready -> AstralCyan.copy(alpha = 0.22f)
                                            state.petUsedThisTurn -> HealGreen.copy(alpha = 0.16f)
                                            else -> TwilightSurface.copy(alpha = 0.88f)
                                        },
                                        border = BorderStroke(
                                            1.2.dp,
                                            when {
                                                ready -> AstralCyan
                                                state.petUsedThisTurn -> HealGreen.copy(alpha = 0.7f)
                                                else -> ArcaneOutline
                                            },
                                        ),
                                        modifier = Modifier
                                            .weight(1f)
                                            .height(48.dp)
                                            .clickable(enabled = ready, onClick = onInvokePetAbility)
                                            .testTag("arena_pet_assist_button"),
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(start = 6.dp, end = 2.dp),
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
                                                    text = when {
                                                        state.petUsedThisTurn -> "PET USED • Cast Deck!"
                                                        state.petCooldown > 0 -> "${equippedPet.name} (CD ${state.petCooldown})"
                                                        else -> "PET: ${equippedPet.activeAbility.name}"
                                                    },
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = when {
                                                        state.petUsedThisTurn -> HealGreen
                                                        ready -> AstralCyan
                                                        else -> MistLavender
                                                    },
                                                    fontWeight = FontWeight.Bold,
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis,
                                                )
                                                Text(
                                                    text = if (state.petUsedThisTurn) {
                                                        "Your turn continues"
                                                    } else {
                                                        "${equippedPet.activeAbility.pipCost} pip • Bonus (keeps turn)"
                                                    },
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = when {
                                                        state.petUsedThisTurn -> MistLavender
                                                        canAffordPet -> BurnishedGold
                                                        else -> DamageRed
                                                    },
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis,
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
                                        border = BorderStroke(1.dp, selectedCard.school.primaryColor.copy(alpha = 0.75f)),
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
                                        Text(
                                            text = "Info",
                                            style = MaterialTheme.typography.labelMedium,
                                            color = selectedCard.school.glowColor,
                                            maxLines = 1,
                                        )
                                    }
                                }
                            }
                        }

                        // Primary Action Row (always reachable, never clipped)
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 10.dp),
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            OutlinedButton(
                                onClick = onPassTurn,
                                enabled = state.isPlayerTurn && !state.isResolving,
                                shape = RoundedCornerShape(12.dp),
                                border = BorderStroke(1.dp, ArcaneOutline),
                                contentPadding = PaddingValues(horizontal = 10.dp),
                                modifier = Modifier
                                    .height(48.dp)
                                    .testTag("pass_turn_button"),
                            ) {
                                Icon(Icons.Filled.SkipNext, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(3.dp))
                                Text("+1 Pip", style = MaterialTheme.typography.labelMedium, maxLines = 1)
                            }

                            OutlinedButton(
                                onClick = onDiscardSelected,
                                enabled = selectedCard != null && state.isPlayerTurn && !state.isResolving,
                                shape = RoundedCornerShape(12.dp),
                                border = BorderStroke(1.dp, ArcaneOutline),
                                contentPadding = PaddingValues(horizontal = 10.dp),
                                modifier = Modifier
                                    .height(48.dp)
                                    .testTag("discard_card_button"),
                            ) {
                                Icon(
                                    Icons.Filled.DeleteOutline,
                                    contentDescription = "Discard selected card",
                                    modifier = Modifier.size(18.dp),
                                )
                            }

                            Button(
                                onClick = onCastSelected,
                                enabled = canCastSelected,
                                shape = RoundedCornerShape(12.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = BurnishedGold,
                                    contentColor = ObsidianNight,
                                ),
                                contentPadding = PaddingValues(horizontal = 12.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                                    .testTag("cast_spell_button"),
                            ) {
                                Icon(Icons.Filled.AutoAwesome, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(5.dp))
                                Text(
                                    text = when {
                                        selectedCard == null -> stringResource(R.string.cast_spell)
                                        selectedCard.isAoe -> "Cast ${selectedCard.name} (ALL)"
                                        else -> "Cast ${selectedCard.name}"
                                    },
                                    style = MaterialTheme.typography.labelLarge,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            }
                        }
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

        // Floating Combat Log Overlay (does NOT push battle HUD off-screen!)
        if (showLog) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(ObsidianNight.copy(alpha = 0.55f))
                    .clickable { showLog = false },
                contentAlignment = Alignment.Center,
            ) {
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = TwilightSurface.copy(alpha = 0.96f),
                    border = BorderStroke(1.5.dp, BurnishedGold.copy(alpha = 0.65f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp)
                        .widthIn(max = 460.dp)
                        .heightIn(max = 360.dp)
                        .clickable(enabled = false) {},
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                        ) {
                            Text(
                                text = "Combat Log • Deck: ${state.drawPileCount}",
                                style = MaterialTheme.typography.titleMedium,
                                color = BurnishedGold,
                            )
                            IconButton(onClick = { showLog = false }) {
                                Icon(Icons.Filled.Close, contentDescription = "Close log", tint = StarlightWhite)
                            }
                        }
                        Spacer(Modifier.height(6.dp))
                        if (state.turnLog.isEmpty()) {
                            Text(
                                text = "No actions yet.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MistLavender,
                            )
                        } else {
                            LazyColumn(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                items(state.turnLog.take(24)) { entry ->
                                    Text(
                                        text = "R${entry.round}: ${entry.text}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = if (entry.actionType == "REACTION") BurnishedGold else MistLavender,
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // Victory / Defeat overlay (scrollable so short viewports never clip buttons)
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
                    shape = RoundedCornerShape(26.dp),
                    color = TwilightSurface,
                    border = BorderStroke(2.dp, if (won) BurnishedGold else DamageRed),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(20.dp)
                        .widthIn(max = 420.dp),
                ) {
                    Column(
                        modifier = Modifier
                            .verticalScroll(rememberScrollState())
                            .padding(20.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Filled.EmojiEvents,
                            contentDescription = null,
                            tint = if (won) BurnishedGold else DamageRed,
                            modifier = Modifier.size(50.dp),
                        )
                        Text(
                            text = stringResource(if (won) R.string.victory_title else R.string.defeat_title),
                            style = MaterialTheme.typography.displayMedium,
                            color = if (won) BurnishedGold else DamageRed,
                        )
                        Text(
                            text = state.winnerLabel,
                            style = MaterialTheme.typography.bodyMedium,
                            color = StarlightWhite,
                            textAlign = TextAlign.Center,
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Surface(shape = RoundedCornerShape(12.dp), color = ObsidianNight) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                                ) {
                                    Icon(Icons.Filled.Diamond, contentDescription = null, tint = BurnishedGold, modifier = Modifier.size(14.dp))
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
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                                )
                            }
                            state.tournamentRatingDelta?.let { delta ->
                                Surface(shape = RoundedCornerShape(12.dp), color = ObsidianNight) {
                                    Text(
                                        text = "${if (delta >= 0) "+" else ""}$delta Rtg",
                                        style = MaterialTheme.typography.labelLarge,
                                        color = if (delta >= 0) AstralCyan else DamageRed,
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                                    )
                                }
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
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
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
                        if (won && nextId != null) {
                            Button(
                                onClick = { onStartCampaignStage(nextId) },
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = BurnishedGold,
                                    contentColor = ObsidianNight,
                                ),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(48.dp)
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
                                    .height(48.dp)
                                    .testTag("next_tower_floor_button"),
                            ) {
                                Icon(Icons.Filled.PlayArrow, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(6.dp))
                                Text("Next Floor ($nextTowerFloor/${state.mode.run.maxFloors})")
                            }
                        }
                        val nextTourneyRound = state.nextTournamentRound
                        if (won && state.mode is ActiveDuelMode.Tournament && nextTourneyRound != null) {
                            Button(
                                onClick = { onStartTournamentMatch(state.mode.cup, nextTourneyRound) },
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = BurnishedGold,
                                    contentColor = ObsidianNight,
                                ),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(48.dp)
                                    .testTag("next_tournament_match_button"),
                            ) {
                                Icon(Icons.Filled.PlayArrow, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(6.dp))
                                Text("Play ${state.mode.cup.roundLabel(nextTourneyRound)}")
                            }
                        }
                        if (state.mode is ActiveDuelMode.Campaign) {
                            OutlinedButton(
                                onClick = { onStartCampaignStage(state.mode.stage.id) },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(48.dp)
                                    .testTag("rematch_button"),
                            ) {
                                Text(stringResource(R.string.rematch), color = BurnishedGold)
                            }
                        } else if (state.mode is ActiveDuelMode.Tower) {
                            OutlinedButton(
                                onClick = { onStartTowerFloor(state.mode.run.id, state.mode.floor) },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(48.dp)
                                    .testTag("retry_floor_button"),
                            ) {
                                Text("Replay Floor ${state.mode.floor}", color = BurnishedGold)
                            }
                        }
                        OutlinedButton(
                            onClick = onLeaveDuel,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .testTag("return_citadel_button"),
                        ) {
                            Text(
                                text = if (state.mode is ActiveDuelMode.Tournament) "Back to Bracket" else stringResource(R.string.return_citadel),
                                color = StarlightWhite,
                            )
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
private fun WaitingRoomOverlayCard(
    roomCode: String,
    onCopy: () -> Unit,
    onShare: () -> Unit,
) {
    Surface(
        shape = RoundedCornerShape(24.dp),
        color = TwilightSurface.copy(alpha = 0.94f),
        border = BorderStroke(1.5.dp, BurnishedGold.copy(alpha = 0.7f)),
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 24.dp),
    ) {
        Column(
            modifier = Modifier.padding(22.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            CircularProgressIndicator(color = BurnishedGold, modifier = Modifier.size(32.dp))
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
                    text = roomCode,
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
                    onClick = onCopy,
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
                    onClick = onShare,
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
}

@Composable
private fun CompactSingleEnemyBar(
    enemy: CombatantState,
    isAoeTarget: Boolean,
    onInspectEnemy: () -> Unit,
    onInspectEffects: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = ObsidianNight.copy(alpha = 0.72f),
        border = BorderStroke(
            width = if (isAoeTarget) 2.dp else 1.dp,
            color = if (isAoeTarget) BurnishedGold else enemy.school.primaryColor.copy(alpha = 0.65f),
        ),
        modifier = modifier.clickable(onClick = onInspectEnemy),
    ) {
        Column(
            modifier = Modifier.padding(start = 8.dp, end = 2.dp, top = 5.dp, bottom = 5.dp),
            verticalArrangement = Arrangement.spacedBy(3.dp),
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                SchoolEmblemCircle(school = enemy.school, size = 28.dp)
                Spacer(Modifier.width(8.dp))
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        Text(
                            text = enemy.name,
                            style = MaterialTheme.typography.labelLarge,
                            color = StarlightWhite,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f, fill = false),
                        )
                        if (isAoeTarget) {
                            Surface(shape = RoundedCornerShape(5.dp), color = BurnishedGold) {
                                Text(
                                    text = "ALL",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = ObsidianNight,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(horizontal = 4.dp, vertical = 1.dp),
                                )
                            }
                        }
                        Text(
                            text = if (enemy.powerPips > 0) "${enemy.regularPips}+${enemy.powerPips}★" else "${enemy.regularPips}p",
                            style = MaterialTheme.typography.labelSmall,
                            color = if (enemy.powerPips > 0) PipPower else MistLavender,
                            maxLines = 1,
                        )
                    }
                    HpBarMeter(
                        hp = enemy.hp,
                        maxHp = enemy.maxHp,
                        accentColor = enemy.school.primaryColor,
                        compact = true,
                    )
                }
                IconButton(
                    onClick = onInspectEnemy,
                    modifier = Modifier.testTag("enemy_info_button"),
                ) {
                    Icon(
                        Icons.Filled.Info,
                        contentDescription = "Enemy info",
                        tint = AstralCyan,
                        modifier = Modifier.size(18.dp),
                    )
                }
            }
            if (enemy.effects.isNotEmpty()) {
                HangingEffectsRow(
                    effects = enemy.effects,
                    modifier = Modifier
                        .padding(end = 6.dp)
                        .clickable(onClick = onInspectEffects),
                )
            }
        }
    }
}

@Composable
private fun SlimEnemyChip(
    enemy: CombatantState,
    isSelected: Boolean,
    isAoeTarget: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val borderColor = when {
        !enemy.isAlive -> ArcaneOutline.copy(alpha = 0.35f)
        isAoeTarget || isSelected -> BurnishedGold
        else -> enemy.school.primaryColor.copy(alpha = 0.55f)
    }

    Surface(
        shape = RoundedCornerShape(12.dp),
        color = ObsidianNight.copy(alpha = if (enemy.isAlive) 0.74f else 0.42f),
        border = BorderStroke(if (isSelected || isAoeTarget) 2.dp else 1.dp, borderColor),
        modifier = modifier
            .alpha(if (enemy.isAlive) 1f else 0.5f)
            .clickable(enabled = enemy.isAlive, onClick = onClick),
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 6.dp, vertical = 5.dp),
            verticalArrangement = Arrangement.spacedBy(3.dp),
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                SchoolEmblemCircle(school = enemy.school, size = 18.dp)
                Text(
                    text = enemy.name,
                    style = MaterialTheme.typography.labelSmall,
                    color = StarlightWhite,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f),
                )
                if (!enemy.isAlive) {
                    Text(
                        text = "KO",
                        style = MaterialTheme.typography.labelSmall,
                        color = DamageRed,
                        fontWeight = FontWeight.Bold,
                    )
                } else if (isAoeTarget || isSelected) {
                    Surface(shape = RoundedCornerShape(4.dp), color = BurnishedGold) {
                        Text(
                            text = if (isAoeTarget) "ALL" else "AIM",
                            style = MaterialTheme.typography.labelSmall,
                            color = ObsidianNight,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 3.dp, vertical = 0.dp),
                        )
                    }
                }
            }
            HpBarMeter(
                hp = enemy.hp,
                maxHp = enemy.maxHp,
                accentColor = enemy.school.primaryColor,
                compact = true,
            )
        }
    }
}

@Composable
private fun ArenaEnemyFigure(
    enemy: CombatantState,
    isSingle: Boolean,
    figureSize: Dp,
    isSelected: Boolean,
    isAoeTarget: Boolean,
    onClick: () -> Unit,
) {
    val sizeDp = figureSize
    val ringColor = when {
        !enemy.isAlive -> ArcaneOutline.copy(alpha = 0.25f)
        isAoeTarget || isSelected -> BurnishedGold
        else -> enemy.school.primaryColor.copy(alpha = 0.6f)
    }

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .alpha(if (enemy.isAlive) 1f else 0.3f)
            .clickable(enabled = enemy.isAlive, onClick = onClick),
    ) {
        Box(
            modifier = Modifier
                .size(sizeDp)
                .clip(CircleShape)
                .background(
                    Brush.radialGradient(
                        listOf(
                            ringColor.copy(alpha = 0.28f),
                            ObsidianNight.copy(alpha = 0.16f),
                        )
                    )
                )
                .border(
                    width = if (isSelected || isAoeTarget) 2.5.dp else 1.5.dp,
                    color = ringColor,
                    shape = CircleShape,
                )
                .padding(4.dp),
            contentAlignment = Alignment.Center,
        ) {
            if (enemy.portraitRes != null) {
                AnimatedSpriteView(
                    assetGifPath = CustomArtRegistry.animatedGifForPortrait(enemy.portraitRes),
                    fallbackRes = enemy.portraitRes,
                    contentDescription = enemy.name,
                    modifier = Modifier
                        .fillMaxSize()
                        .clip(CircleShape),
                )
            } else {
                SchoolEmblemCircle(school = enemy.school, size = sizeDp * 0.72f)
            }
        }
        if (enemy.isAlive && (isSelected || isAoeTarget) && !isSingle) {
            Surface(
                shape = RoundedCornerShape(50),
                color = BurnishedGold,
                modifier = Modifier.padding(top = 3.dp),
            ) {
                Text(
                    text = if (isAoeTarget) "ALL" else "TARGET",
                    style = MaterialTheme.typography.labelSmall,
                    color = ObsidianNight,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 1.dp),
                )
            }
        }
    }
}
