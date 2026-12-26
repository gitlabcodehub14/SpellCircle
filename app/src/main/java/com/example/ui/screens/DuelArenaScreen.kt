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
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.HourglassTop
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.game.SpellEngine
import com.example.ui.components.AsyncDrawableImage
import com.example.ui.components.HangingEffectsRow
import com.example.ui.components.HpBarMeter
import com.example.ui.components.PipRow
import com.example.ui.components.SchoolBadge
import com.example.ui.components.SchoolEmblemCircle
import com.example.ui.components.SpellCardTile
import com.example.ui.theme.ArcaneOutline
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
    onCastSelected: () -> Unit,
    onDiscardSelected: () -> Unit,
    onPassTurn: () -> Unit,
    onRematchSolo: (String) -> Unit,
    onLeaveDuel: () -> Unit,
    onShowMessage: (String) -> Unit,
) {
    val context = LocalContext.current
    val clipboard = LocalClipboardManager.current
    var showLeaveConfirm by remember { mutableStateOf(false) }
    var showLog by remember { mutableStateOf(false) }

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
            // Top Arena HUD Bar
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
                            if (state.mode is ActiveDuelMode.Online) {
                                append(" • ${state.mode.roomCode}")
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
                // Waiting for friend to join room code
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
                // Active Duel Layout
                // 1. Opponent Card
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = TwilightSurface.copy(alpha = 0.88f),
                    border = BorderStroke(1.5.dp, state.opponent.school.primaryColor.copy(alpha = 0.65f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp),
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            if (state.opponentPortraitRes != null) {
                                AsyncDrawableImage(
                                    resId = state.opponentPortraitRes,
                                    contentDescription = state.opponent.name,
                                    modifier = Modifier
                                        .size(56.dp)
                                        .clip(CircleShape)
                                        .border(2.dp, state.opponent.school.primaryColor, CircleShape),
                                )
                            } else {
                                SchoolEmblemCircle(school = state.opponent.school, size = 56.dp)
                            }
                            Spacer(Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                ) {
                                    Text(
                                        text = state.opponent.name,
                                        style = MaterialTheme.typography.titleLarge,
                                        color = StarlightWhite,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                    SchoolBadge(school = state.opponent.school, compact = true)
                                }
                                Spacer(Modifier.height(4.dp))
                                HpBarMeter(
                                    hp = state.opponent.hp,
                                    maxHp = state.opponent.maxHp,
                                    accentColor = state.opponent.school.primaryColor,
                                )
                            }
                        }
                        PipRow(regularPips = state.opponent.regularPips, powerPips = state.opponent.powerPips)
                        HangingEffectsRow(effects = state.opponent.effects)
                    }
                }

                Spacer(Modifier.weight(1f))

                // 2. Center Animated Spell Callout Banner
                AnimatedContent(
                    targetState = state.lastBannerText,
                    label = "combat_banner",
                    modifier = Modifier.padding(horizontal = 18.dp),
                ) { text ->
                    val bannerColor = when (state.lastBannerType) {
                        "DAMAGE" -> DamageRed
                        "HEAL" -> HealGreen
                        "FIZZLE" -> FizzleAmber
                        "BUFF" -> BurnishedGold
                        else -> state.lastBannerSchool.primaryColor
                    }
                    Surface(
                        shape = RoundedCornerShape(18.dp),
                        color = ObsidianNight.copy(alpha = 0.88f),
                        border = BorderStroke(1.5.dp, bannerColor.copy(alpha = 0.75f)),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Text(
                            text = text,
                            style = MaterialTheme.typography.titleSmall,
                            color = StarlightWhite,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
                        )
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
                            state.turnLog.take(5).forEach { entry ->
                                Text(
                                    text = "R${entry.round}: ${entry.text}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MistLavender,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            }
                        }
                    }
                }

                Spacer(Modifier.weight(1f))

                // 3. Player Status Strip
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
                                            else -> "Opponent Turn"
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
                        HangingEffectsRow(effects = state.player.effects)
                    }
                }

                Spacer(Modifier.height(10.dp))

                // 4. Interactive Hand Fan
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 14.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    itemsIndexed(state.hand, key = { idx, card -> "${idx}_${card.id}" }) { index, card ->
                        val affordable = SpellEngine.canAfford(
                            wizardSchool = state.player.school,
                            regularPips = state.player.regularPips,
                            powerPips = state.player.powerPips,
                            spell = card,
                        )
                        SpellCardTile(
                            spell = card,
                            affordable = affordable,
                            selected = state.selectedCardIndex == index,
                            onClick = { onSelectCard(index) },
                            modifier = Modifier.testTag("hand_card_$index"),
                        )
                    }
                }

                Spacer(Modifier.height(10.dp))

                // 5. Action Bar: Cast / Discard / Pass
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

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    OutlinedButton(
                        onClick = onPassTurn,
                        enabled = state.isPlayerTurn && !state.isResolving,
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(1.dp, ArcaneOutline),
                        modifier = Modifier
                            .height(50.dp)
                            .testTag("pass_turn_button"),
                    ) {
                        Icon(Icons.Filled.SkipNext, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(4.dp))
                        Text(stringResource(R.string.pass_turn))
                    }

                    OutlinedButton(
                        onClick = onDiscardSelected,
                        enabled = selectedCard != null && state.isPlayerTurn && !state.isResolving,
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(1.dp, ArcaneOutline),
                        modifier = Modifier
                            .height(50.dp)
                            .testTag("discard_card_button"),
                    ) {
                        Icon(Icons.Filled.DeleteOutline, contentDescription = null, modifier = Modifier.size(18.dp))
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
                            .height(50.dp)
                            .testTag("cast_spell_button"),
                    ) {
                        Icon(Icons.Filled.AutoAwesome, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text(
                            text = selectedCard?.let { "Cast ${it.name}" } ?: stringResource(R.string.cast_spell),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }
            }
        }

        // Victory / Defeat Overlay
        if (state.status == "victory" || state.status == "defeat") {
            val won = state.status == "victory"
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
                        verticalArrangement = Arrangement.spacedBy(12.dp),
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
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = ObsidianNight,
                        ) {
                            Text(
                                text = "+${state.xpReward} XP • ${state.round} Rounds",
                                style = MaterialTheme.typography.labelLarge,
                                color = HealGreen,
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                            )
                        }
                        Spacer(Modifier.height(4.dp))
                        if (state.mode is ActiveDuelMode.Solo) {
                            Button(
                                onClick = { onRematchSolo(state.mode.boss.id) },
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = BurnishedGold,
                                    contentColor = ObsidianNight,
                                ),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(50.dp)
                                    .testTag("rematch_button"),
                            ) {
                                Text(stringResource(R.string.rematch))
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
            text = {
                Text(
                    text = "Leaving an active duel forfeits the match.",
                    color = MistLavender,
                )
            },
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
}
