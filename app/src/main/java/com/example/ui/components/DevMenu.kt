package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Backspace
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.Checkroom
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Collections
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.LockOpen
import androidx.compose.material.icons.filled.Pets
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.Stars
import androidx.compose.material.icons.filled.TrendingUp
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.game.CampaignCatalog
import com.example.game.GearCatalog
import com.example.game.PetCatalog
import com.example.game.WizardProfile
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
import java.security.MessageDigest

// SHA-256 digest of the developer console passcode (never stored in plaintext)
private const val DEV_PASSCODE_SHA256 =
    "21048a554e0a36c60f2f0b5ee9f393682ea10756af8fd9165e53671b9eedb31b"

private const val DEV_PIN_LENGTH = 6

private fun verifyDevPasscode(candidate: String): Boolean {
    val digest = MessageDigest.getInstance("SHA-256")
        .digest(candidate.toByteArray(Charsets.UTF_8))
    val hex = digest.joinToString("") { "%02x".format(it) }
    return hex == DEV_PASSCODE_SHA256
}

/**
 * Runtime hub & atmosphere configuration controlled exclusively inside the
 * passcode-gated Developer Menu.
 */
@Immutable
data class DevHubConfig(
    val autoEngageEnabled: Boolean = true,
    val autoTimeCycle: Boolean = true,
    val overrideTimePhase: TimeOfDayPhase? = null,
    val autoWeatherCycle: Boolean = true,
    val overrideWeather: HubWeather? = null,
)

private enum class DevTab(val label: String) {
    WORLD("World"),
    PROFILE("Profile"),
    ASSETS("Assets"),
}

/**
 * Passcode lock dialog protecting access to all developer commands, overrides,
 * and asset reference tools.
 */
@Composable
fun DevPasscodeDialog(
    onUnlocked: () -> Unit,
    onDismiss: () -> Unit,
) {
    var input by remember { mutableStateOf("") }
    var errorText by remember { mutableStateOf<String?>(null) }

    fun submit(pin: String) {
        if (verifyDevPasscode(pin)) {
            errorText = null
            onUnlocked()
        } else {
            errorText = "Incorrect passcode"
            input = ""
        }
    }

    fun appendDigit(d: String) {
        if (input.length >= DEV_PIN_LENGTH) return
        errorText = null
        val next = input + d
        input = next
        if (next.length == DEV_PIN_LENGTH) {
            submit(next)
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(ObsidianNight.copy(alpha = 0.84f))
            .clickable(onClick = onDismiss),
        contentAlignment = Alignment.Center,
    ) {
        Surface(
            shape = RoundedCornerShape(24.dp),
            color = ElevatedPlum,
            border = BorderStroke(1.5.dp, BurnishedGold.copy(alpha = 0.7f)),
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 28.dp)
                .widthIn(max = 340.dp)
                .clickable(enabled = false) {},
        ) {
            Column(
                modifier = Modifier.padding(18.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp),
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
                        Icon(Icons.Filled.Lock, contentDescription = null, tint = BurnishedGold, modifier = Modifier.size(18.dp))
                        Text(
                            text = "Restricted Access",
                            style = MaterialTheme.typography.titleMedium,
                            color = StarlightWhite,
                            fontWeight = FontWeight.Bold,
                        )
                    }
                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Filled.Close, contentDescription = "Cancel", tint = MistLavender)
                    }
                }

                // Masked PIN dots
                Row(
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    repeat(DEV_PIN_LENGTH) { idx ->
                        val filled = idx < input.length
                        Box(
                            modifier = Modifier
                                .size(14.dp)
                                .clip(CircleShape)
                                .background(
                                    if (filled) BurnishedGold else VelvetSurfaceVariant
                                ),
                        )
                    }
                }

                Text(
                    text = errorText ?: "Enter 6-digit passcode",
                    style = MaterialTheme.typography.labelSmall,
                    color = if (errorText != null) DamageRed else MistLavender,
                    textAlign = TextAlign.Center,
                )

                // Numeric keypad
                val rows = listOf(
                    listOf("1", "2", "3"),
                    listOf("4", "5", "6"),
                    listOf("7", "8", "9"),
                )
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    rows.forEach { row ->
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            row.forEach { digit ->
                                KeypadButton(
                                    label = digit,
                                    onClick = { appendDigit(digit) },
                                    modifier = Modifier.weight(1f),
                                )
                            }
                        }
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        TextButton(
                            onClick = {
                                input = ""
                                errorText = null
                            },
                            modifier = Modifier.weight(1f).height(50.dp),
                        ) {
                            Text("Clear", color = MistLavender)
                        }
                        KeypadButton(
                            label = "0",
                            onClick = { appendDigit("0") },
                            modifier = Modifier.weight(1f),
                        )
                        IconButton(
                            onClick = {
                                if (input.isNotEmpty()) input = input.dropLast(1)
                                errorText = null
                            },
                            modifier = Modifier.weight(1f).height(50.dp),
                        ) {
                            Icon(Icons.AutoMirrored.Filled.Backspace, contentDescription = "Backspace", tint = StarlightWhite)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun KeypadButton(
    label: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = TwilightSurface,
        border = BorderStroke(1.dp, ArcaneOutline.copy(alpha = 0.6f)),
        modifier = modifier
            .height(50.dp)
            .clickable(onClick = onClick)
            .testTag("dev_key_$label"),
    ) {
        Box(contentAlignment = Alignment.Center) {
            Text(
                text = label,
                style = MaterialTheme.typography.titleMedium,
                color = StarlightWhite,
                fontWeight = FontWeight.Bold,
            )
        }
    }
}

/**
 * Full hidden Developer Console aggregating all dev overrides, world controls,
 * profile edits, and sprite/model reference viewers behind passcode auth.
 */
@Composable
fun DevMenuOverlay(
    profile: WizardProfile?,
    devConfig: DevHubConfig,
    isBusy: Boolean,
    onUpdateDevConfig: (DevHubConfig) -> Unit,
    onOpenExploreHub: () -> Unit,
    onResetHubPosition: () -> Unit,
    onGrantShards: (Long) -> Unit,
    onGrantPetShards: (Long) -> Unit,
    onGrantXp: (Long) -> Unit,
    onUnlockPetGuild: () -> Unit,
    onUnlockAllPets: () -> Unit,
    onUnlockAllGear: () -> Unit,
    onAdvanceStage: () -> Unit,
    onUnlockAllStages: () -> Unit,
    onLockAndClose: () -> Unit,
    onDismiss: () -> Unit,
) {
    var activeTab by remember { mutableStateOf(DevTab.WORLD) }
    var showAssetsShowcase by remember { mutableStateOf(false) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(ObsidianNight.copy(alpha = 0.8f))
            .clickable(onClick = onDismiss),
        contentAlignment = Alignment.Center,
    ) {
        Surface(
            shape = RoundedCornerShape(24.dp),
            color = ElevatedPlum,
            border = BorderStroke(1.5.dp, BurnishedGold),
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 24.dp)
                .widthIn(max = 480.dp)
                .heightIn(max = 620.dp)
                .clickable(enabled = false) {},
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
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Icon(Icons.Filled.Build, contentDescription = null, tint = BurnishedGold, modifier = Modifier.size(20.dp))
                        Column {
                            Text("Developer Console", style = MaterialTheme.typography.titleMedium, color = BurnishedGold, fontWeight = FontWeight.Bold)
                            Text("Unlocked for this session", style = MaterialTheme.typography.labelSmall, color = HealGreen)
                        }
                    }
                    IconButton(onClick = onDismiss, modifier = Modifier.testTag("dev_menu_close")) {
                        Icon(Icons.Filled.Close, contentDescription = "Close dev menu", tint = StarlightWhite)
                    }
                }

                SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                    DevTab.entries.forEachIndexed { idx, tab ->
                        SegmentedButton(
                            selected = activeTab == tab,
                            onClick = { activeTab = tab },
                            shape = SegmentedButtonDefaults.itemShape(idx, DevTab.entries.size),
                            colors = SegmentedButtonDefaults.colors(
                                activeContainerColor = BurnishedGold,
                                activeContentColor = ObsidianNight,
                                inactiveContainerColor = TwilightSurface,
                                inactiveContentColor = MistLavender,
                            ),
                        ) {
                            Text(tab.label, maxLines = 1)
                        }
                    }
                }

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f, fill = false)
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    when (activeTab) {
                        DevTab.WORLD -> {
                            // Monster trigger zones override
                            DevToggleRow(
                                title = "Monster Trigger Zones",
                                subtitle = "Auto-duel when stepping inside red aggro rings",
                                checked = devConfig.autoEngageEnabled,
                                icon = if (devConfig.autoEngageEnabled) Icons.Filled.Warning else Icons.Filled.Shield,
                                tint = if (devConfig.autoEngageEnabled) DamageRed else HealGreen,
                                onCheckedChange = { onUpdateDevConfig(devConfig.copy(autoEngageEnabled = it)) },
                            )

                            // Day/Night override
                            DevToggleRow(
                                title = "Auto Day/Night Cycle",
                                subtitle = "Cycles Dawn -> Day -> Dusk -> Night",
                                checked = devConfig.autoTimeCycle,
                                icon = Icons.Filled.AutoAwesome,
                                tint = BurnishedGold,
                                onCheckedChange = {
                                    onUpdateDevConfig(
                                        devConfig.copy(
                                            autoTimeCycle = it,
                                            overrideTimePhase = if (it) null else (devConfig.overrideTimePhase ?: TimeOfDayPhase.NIGHT),
                                        )
                                    )
                                },
                            )
                            Row(
                                modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                            ) {
                                TimeOfDayPhase.entries.forEach { phase ->
                                    val selected = !devConfig.autoTimeCycle && devConfig.overrideTimePhase == phase
                                    FilterChip(
                                        selected = selected,
                                        onClick = {
                                            onUpdateDevConfig(devConfig.copy(autoTimeCycle = false, overrideTimePhase = phase))
                                        },
                                        label = { Text(phase.label) },
                                        leadingIcon = { Icon(phase.icon, contentDescription = null, modifier = Modifier.size(16.dp)) },
                                        colors = FilterChipDefaults.filterChipColors(
                                            selectedContainerColor = phase.accentColor.copy(alpha = 0.25f),
                                            selectedLabelColor = phase.accentColor,
                                            selectedLeadingIconColor = phase.accentColor,
                                            containerColor = TwilightSurface,
                                            labelColor = MistLavender,
                                        ),
                                    )
                                }
                            }

                            // Weather override
                            DevToggleRow(
                                title = "Auto Weather Cycle",
                                subtitle = "Rotates Fog, Rain, Starfall, and Clear",
                                checked = devConfig.autoWeatherCycle,
                                icon = Icons.Filled.Explore,
                                tint = AstralCyan,
                                onCheckedChange = {
                                    onUpdateDevConfig(
                                        devConfig.copy(
                                            autoWeatherCycle = it,
                                            overrideWeather = if (it) null else (devConfig.overrideWeather ?: HubWeather.RAIN),
                                        )
                                    )
                                },
                            )
                            Row(
                                modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                            ) {
                                HubWeather.entries.forEach { weather ->
                                    val selected = !devConfig.autoWeatherCycle && devConfig.overrideWeather == weather
                                    FilterChip(
                                        selected = selected,
                                        onClick = {
                                            onUpdateDevConfig(devConfig.copy(autoWeatherCycle = false, overrideWeather = weather))
                                        },
                                        label = { Text(weather.label) },
                                        leadingIcon = { Icon(weather.icon, contentDescription = null, modifier = Modifier.size(16.dp)) },
                                        colors = FilterChipDefaults.filterChipColors(
                                            selectedContainerColor = weather.accentColor.copy(alpha = 0.25f),
                                            selectedLabelColor = weather.accentColor,
                                            selectedLeadingIconColor = weather.accentColor,
                                            containerColor = TwilightSurface,
                                            labelColor = MistLavender,
                                        ),
                                    )
                                }
                            }

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                OutlinedButton(
                                    onClick = {
                                        onDismiss()
                                        onOpenExploreHub()
                                    },
                                    modifier = Modifier.weight(1f).height(48.dp),
                                ) {
                                    Icon(Icons.Filled.Explore, contentDescription = null, modifier = Modifier.size(16.dp), tint = AstralCyan)
                                    Spacer(Modifier.width(4.dp))
                                    Text("Open Hub", color = AstralCyan)
                                }
                                OutlinedButton(
                                    onClick = onResetHubPosition,
                                    modifier = Modifier.weight(1f).height(48.dp),
                                ) {
                                    Icon(Icons.Filled.Refresh, contentDescription = null, modifier = Modifier.size(16.dp), tint = BurnishedGold)
                                    Spacer(Modifier.width(4.dp))
                                    Text("Reset Pos", color = BurnishedGold)
                                }
                            }
                        }

                        DevTab.PROFILE -> {
                            if (profile == null) {
                                Text("Sign in and load a wizard profile first.", style = MaterialTheme.typography.bodySmall, color = MistLavender)
                            } else {
                                Text(
                                    text = "${profile.wizardName} • Lvl ${profile.level} • ${profile.shards} Shards • ${profile.petShards} Pet Shards • ${profile.ownedPetIds.size}/${PetCatalog.allPets.size} Pets • ${profile.soloCleared}/${CampaignCatalog.stages.size} Stages",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MistLavender,
                                )
                                DevCommandButton("+500 Astral Shards", Icons.Filled.AutoAwesome, BurnishedGold, !isBusy) { onGrantShards(500L) }
                                DevCommandButton("+500 Pet Shards", Icons.Filled.Stars, AstralCyan, !isBusy) { onGrantPetShards(500L) }
                                DevCommandButton("+1000 Wizard XP", Icons.Filled.TrendingUp, HealGreen, !isBusy) { onGrantXp(1000L) }
                                DevCommandButton("Unlock Pet Guild", Icons.Filled.LockOpen, AstralCyan, !isBusy) { onUnlockPetGuild() }
                                DevCommandButton("Unlock All Pets (${PetCatalog.allPets.size})", Icons.Filled.Pets, Color(0xFFD08BFF), !isBusy) { onUnlockAllPets() }
                                DevCommandButton("Unlock All Gear (${GearCatalog.allItems.size})", Icons.Filled.Checkroom, BurnishedGold, !isBusy) { onUnlockAllGear() }
                                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Button(
                                        onClick = onAdvanceStage,
                                        enabled = !isBusy,
                                        colors = ButtonDefaults.buttonColors(containerColor = TwilightSurface, contentColor = StarlightWhite),
                                        modifier = Modifier.weight(1f).height(48.dp),
                                    ) { Text("Next Stage", maxLines = 1) }
                                    Button(
                                        onClick = onUnlockAllStages,
                                        enabled = !isBusy,
                                        colors = ButtonDefaults.buttonColors(containerColor = BurnishedGold, contentColor = ObsidianNight),
                                        modifier = Modifier.weight(1f).height(48.dp),
                                    ) { Text("All Stages", maxLines = 1, fontWeight = FontWeight.Bold) }
                                }
                            }
                        }

                        DevTab.ASSETS -> {
                            Surface(
                                shape = RoundedCornerShape(16.dp),
                                color = TwilightSurface,
                                border = BorderStroke(1.dp, BurnishedGold.copy(alpha = 0.55f)),
                                modifier = Modifier.fillMaxWidth(),
                            ) {
                                Column(
                                    modifier = Modifier.padding(14.dp),
                                    verticalArrangement = Arrangement.spacedBy(10.dp),
                                ) {
                                    Text("Model & Sprite Reference", style = MaterialTheme.typography.titleSmall, color = BurnishedGold, fontWeight = FontWeight.Bold)
                                    Text(
                                        text = "Inspect the custom asset blueprint sheet and live animated GIF sprites (hidden from player screens).",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MistLavender,
                                    )
                                    Button(
                                        onClick = { showAssetsShowcase = true },
                                        colors = ButtonDefaults.buttonColors(containerColor = BurnishedGold, contentColor = ObsidianNight),
                                        modifier = Modifier.fillMaxWidth().height(48.dp),
                                    ) {
                                        Icon(Icons.Filled.Collections, contentDescription = null, modifier = Modifier.size(18.dp))
                                        Spacer(Modifier.width(8.dp))
                                        Text("Open Custom Assets Viewer", fontWeight = FontWeight.Bold)
                                    }
                                }
                            }
                        }
                    }
                }

                // Bottom lock bar
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    OutlinedButton(
                        onClick = onLockAndClose,
                        border = BorderStroke(1.dp, DamageRed.copy(alpha = 0.7f)),
                        modifier = Modifier.weight(1f).height(48.dp).testTag("dev_menu_lock"),
                    ) {
                        Icon(Icons.Filled.Lock, contentDescription = null, tint = DamageRed, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Lock Dev Mode", color = DamageRed)
                    }
                    Button(
                        onClick = onDismiss,
                        colors = ButtonDefaults.buttonColors(containerColor = BurnishedGold, contentColor = ObsidianNight),
                        modifier = Modifier.weight(1f).height(48.dp),
                    ) {
                        Text("Done", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }

    if (showAssetsShowcase) {
        CustomAssetsShowcaseDialog(onDismiss = { showAssetsShowcase = false })
    }
}

@Composable
private fun DevToggleRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    icon: ImageVector,
    tint: Color,
    onCheckedChange: (Boolean) -> Unit,
) {
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = TwilightSurface,
        border = BorderStroke(1.dp, ArcaneOutline.copy(alpha = 0.5f)),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Icon(icon, contentDescription = null, tint = tint, modifier = Modifier.size(20.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(title, style = MaterialTheme.typography.titleSmall, color = StarlightWhite)
                Text(subtitle, style = MaterialTheme.typography.labelSmall, color = MistLavender)
            }
            Switch(
                checked = checked,
                onCheckedChange = onCheckedChange,
                colors = SwitchDefaults.colors(
                    checkedThumbColor = ObsidianNight,
                    checkedTrackColor = tint,
                ),
            )
        }
    }
}

@Composable
private fun DevCommandButton(
    label: String,
    icon: ImageVector,
    accent: Color,
    enabled: Boolean,
    onClick: () -> Unit,
) {
    Button(
        onClick = onClick,
        enabled = enabled,
        colors = ButtonDefaults.buttonColors(
            containerColor = accent.copy(alpha = 0.2f),
            contentColor = accent,
        ),
        border = BorderStroke(1.dp, accent.copy(alpha = 0.6f)),
        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 10.dp),
        modifier = Modifier.fillMaxWidth().height(48.dp),
    ) {
        Icon(icon, contentDescription = null, modifier = Modifier.size(18.dp))
        Spacer(Modifier.width(8.dp))
        Text(label, fontWeight = FontWeight.Bold)
    }
}
