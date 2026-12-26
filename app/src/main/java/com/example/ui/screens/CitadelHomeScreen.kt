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
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Style
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.game.School
import com.example.game.SoloEncounter
import com.example.game.SoloEncounterCatalog
import com.example.game.WizardProfile
import com.example.ui.components.AsyncDrawableImage
import com.example.ui.components.SchoolBadge
import com.example.ui.components.SchoolEmblemCircle
import com.example.ui.theme.ArcaneOutline
import com.example.ui.theme.BurnishedGold
import com.example.ui.theme.ElevatedPlum
import com.example.ui.theme.MistLavender
import com.example.ui.theme.ObsidianNight
import com.example.ui.theme.StarlightWhite
import com.example.ui.theme.TwilightSurface
import com.example.ui.theme.VelvetSurfaceVariant

@Composable
fun CitadelHomeScreen(
    profile: WizardProfile,
    onStartSoloDuel: (String) -> Unit,
    onGoToFriends: () -> Unit,
    onGoToDeck: () -> Unit,
    onUpdateIdentity: (String, School) -> Unit,
    onSignOut: () -> Unit,
    accountEmail: String?,
    isGoogleLinked: Boolean,
    isLinkingGoogle: Boolean,
    googleLinkMessage: String?,
    onConnectGoogle: () -> Unit,
    modifier: Modifier = Modifier,
) {
    var showEditDialog by remember { mutableStateOf(false) }
    var showSettingsDialog by remember { mutableStateOf(false) }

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
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            // Wizard Header Crest
            item {
                Surface(
                    shape = RoundedCornerShape(22.dp),
                    color = TwilightSurface,
                    border = BorderStroke(1.dp, ArcaneOutline),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        SchoolEmblemCircle(school = profile.parsedSchool, size = 54.dp)
                        Spacer(Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = profile.wizardName,
                                style = MaterialTheme.typography.titleLarge,
                                color = StarlightWhite,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                            Spacer(Modifier.height(4.dp))
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                SchoolBadge(school = profile.parsedSchool, compact = true)
                                Text(
                                    text = "Lvl ${profile.level} • ${profile.xp} XP",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = BurnishedGold,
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
                            onClick = { showSettingsDialog = true },
                            modifier = Modifier.testTag("settings_button"),
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Settings,
                                contentDescription = "Account settings",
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
                }
            }

            // Hero Citadel Banner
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
                                text = "DUEL CIRCLE",
                                style = MaterialTheme.typography.labelSmall,
                                color = BurnishedGold,
                            )
                            Text(
                                text = "Step into the Arena",
                                style = MaterialTheme.typography.headlineMedium,
                                color = StarlightWhite,
                            )
                            Spacer(Modifier.height(10.dp))
                            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                Button(
                                    onClick = { onStartSoloDuel(SoloEncounterCatalog.encounters.first().id) },
                                    shape = RoundedCornerShape(14.dp),
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = BurnishedGold,
                                        contentColor = ObsidianNight,
                                    ),
                                    modifier = Modifier.testTag("quick_solo_button"),
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.PlayArrow,
                                        contentDescription = null,
                                        modifier = Modifier.size(18.dp),
                                    )
                                    Spacer(Modifier.width(4.dp))
                                    Text(stringResource(R.string.quick_solo_duel))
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
                    StatPillCard("Losses", profile.losses.toString(), Modifier.weight(1f))
                    StatPillCard("Deck", "${profile.deckCardIds.size}", Modifier.weight(1f))
                    StatPillCard("HP", "${profile.parsedSchool.baseHp}", Modifier.weight(1f))
                }
            }

            // Quick Actions: Friends Room & Deck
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
                                contentDescription = "Edit spell deck",
                                tint = BurnishedGold,
                                modifier = Modifier.size(26.dp),
                            )
                            Spacer(Modifier.height(8.dp))
                            Text(
                                text = "Spell Deck",
                                style = MaterialTheme.typography.titleMedium,
                                color = StarlightWhite,
                            )
                            Text(
                                text = "${profile.deckCardIds.size} cards equipped",
                                style = MaterialTheme.typography.bodySmall,
                                color = MistLavender,
                            )
                        }
                    }
                }
            }

            // Solo Boss Gauntlet Header
            item {
                Text(
                    text = "Solo Boss Gauntlet",
                    style = MaterialTheme.typography.headlineMedium,
                    color = StarlightWhite,
                )
            }

            items(SoloEncounterCatalog.encounters, key = { it.id }) { encounter ->
                BossCard(
                    encounter = encounter,
                    unlocked = SoloEncounterCatalog.isUnlocked(encounter, profile.level),
                    onClick = { onStartSoloDuel(encounter.id) },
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

    if (showSettingsDialog) {
        AccountSettingsDialog(
            accountEmail = accountEmail,
            isGoogleLinked = isGoogleLinked,
            isLinkingGoogle = isLinkingGoogle,
            message = googleLinkMessage,
            onConnectGoogle = onConnectGoogle,
            onDismiss = { showSettingsDialog = false },
        )
    }
}

@Composable
private fun AccountSettingsDialog(
    accountEmail: String?,
    isGoogleLinked: Boolean,
    isLinkingGoogle: Boolean,
    message: String?,
    onConnectGoogle: () -> Unit,
    onDismiss: () -> Unit,
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = ElevatedPlum,
        title = {
            Text(
                text = "Account settings",
                style = MaterialTheme.typography.headlineSmall,
                color = StarlightWhite,
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text(
                    text = accountEmail ?: "Signed in",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MistLavender,
                )
                Text(
                    text = if (isGoogleLinked) {
                        "Google account connected"
                    } else {
                        "Connect Google to this account for easier sign-in."
                    },
                    style = MaterialTheme.typography.bodyMedium,
                    color = StarlightWhite,
                )
                if (message != null) {
                    Text(
                        text = message,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.error,
                    )
                }
            }
        },
        confirmButton = {
            if (!isGoogleLinked) {
                Button(
                    onClick = onConnectGoogle,
                    enabled = !isLinkingGoogle,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = BurnishedGold,
                        contentColor = ObsidianNight,
                    ),
                    modifier = Modifier.testTag("connect_google_button"),
                ) {
                    if (isLinkingGoogle) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(18.dp),
                            color = ObsidianNight,
                            strokeWidth = 2.dp,
                        )
                        Spacer(Modifier.width(8.dp))
                    }
                    Text(if (isLinkingGoogle) "Connecting..." else "Connect Google")
                }
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Close")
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
private fun BossCard(
    encounter: SoloEncounter,
    unlocked: Boolean,
    onClick: () -> Unit,
) {
    Surface(
        shape = RoundedCornerShape(20.dp),
        color = TwilightSurface,
        border = BorderStroke(1.dp, encounter.school.primaryColor.copy(alpha = if (unlocked) 0.55f else 0.25f)),
        modifier = Modifier
            .fillMaxWidth()
            .clickable(enabled = unlocked, onClick = onClick)
            .testTag("boss_card_${encounter.id}"),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            val portraitRes = encounter.portraitRes
            if (portraitRes != null) {
                AsyncDrawableImage(
                    resId = portraitRes,
                    contentDescription = "${encounter.name}, ${encounter.title}",
                    modifier = Modifier
                        .size(66.dp)
                        .clip(RoundedCornerShape(16.dp)),
                )
            } else {
                SchoolEmblemCircle(school = encounter.school, size = 66.dp)
            }
            Spacer(Modifier.width(14.dp))
            Column(modifier = Modifier.weight(1f)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Text(
                        text = encounter.name,
                        style = MaterialTheme.typography.titleLarge,
                        color = StarlightWhite,
                    )
                    SchoolBadge(school = encounter.school, compact = true)
                }
                Text(
                    text = encounter.title,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MistLavender,
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    text = if (unlocked) {
                        "${encounter.enemies.size} monsters • ${encounter.maxHp} HP • +${encounter.xpReward} XP"
                    } else {
                        "Unlocks at level ${encounter.requiredLevel} • ${encounter.enemies.size} monsters"
                    },
                    style = MaterialTheme.typography.labelSmall,
                    color = if (unlocked) BurnishedGold else MistLavender,
                )
            }
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(CircleShape)
                    .background(encounter.school.containerColor),
                contentAlignment = Alignment.Center,
            ) {
                if (unlocked) {
                    Icon(
                        imageVector = Icons.Filled.PlayArrow,
                        contentDescription = "Challenge ${encounter.name}",
                        tint = encounter.school.glowColor,
                    )
                } else {
                    Text(
                        text = "LV ${encounter.requiredLevel}",
                        style = MaterialTheme.typography.labelSmall,
                        color = encounter.school.glowColor,
                    )
                }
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
            Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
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
                    text = "Primary School",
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
                                        modifier = Modifier.padding(10.dp),
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                    ) {
                                        SchoolBadge(school = school, compact = true)
                                        Spacer(Modifier.height(4.dp))
                                        Text(
                                            text = "${school.baseHp} HP",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = StarlightWhite,
                                        )
                                        Text(
                                            text = "${school.baseAccuracy}% Acc",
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
