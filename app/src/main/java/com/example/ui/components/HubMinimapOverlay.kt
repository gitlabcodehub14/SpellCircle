package com.example.ui.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.MyLocation
import androidx.compose.material.icons.filled.OpenInFull
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Pets
import androidx.compose.material.icons.filled.Storefront
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.game.HubPlayerPresence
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
import kotlin.math.PI
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.roundToInt
import kotlin.math.sin

val OtherPlayerBeaconColor = Color(0xFF64B5F6)
val MonsterBeaconColor = DamageRed

enum class MinimapFilter(val label: String) {
    ALL("All"),
    LANDMARKS("Landmarks"),
    MONSTERS("Monsters"),
    PLAYERS("Players"),
}

data class MinimapLandmarkPin(
    val id: String,
    val title: String,
    val shortCode: String,
    val subtitle: String,
    val x: Float,
    val y: Float,
    val color: Color,
    val icon: ImageVector,
    val actionLabel: String,
)

data class MinimapMonsterPin(
    val id: String,
    val name: String,
    val subtitle: String,
    val stageId: String,
    val x: Float,
    val y: Float,
    val color: Color,
    val triggerRadius: Float = 100f,
)

private data class NearbyEntry(
    val key: String,
    val title: String,
    val subtitle: String,
    val distanceMeters: Int,
    val cardinal: String,
    val color: Color,
    val badge: String,
    val primaryAction: String?,
    val onWalkTo: () -> Unit,
    val onPrimary: (() -> Unit)?,
)

/**
 * Always-visible corner radar minimap overlay for the Citadel Exploration Hub.
 * Displays dungeons, shops, Pet Guild, Campaign, Friends Circle, roaming monsters,
 * live other players, and a directional player chevron with a soft radar sweep.
 */
@Composable
fun HubRadarMinimap(
    worldWidth: Float,
    worldHeight: Float,
    playerX: Float,
    playerY: Float,
    facingX: Float,
    facingY: Float,
    landmarks: List<MinimapLandmarkPin>,
    monsters: List<MinimapMonsterPin>,
    otherPlayers: List<HubPlayerPresence>,
    onExpand: () -> Unit,
    modifier: Modifier = Modifier,
    activeTriggerMonsterId: String? = null,
    triggerProgress: Float = 0f,
) {
    val infinite = rememberInfiniteTransition(label = "minimap_radar")
    val sweepAngle by infinite.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(tween(4200, easing = LinearEasing), RepeatMode.Restart),
        label = "radar_sweep",
    )
    val pulse by infinite.animateFloat(
        initialValue = 0.55f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(900, easing = LinearEasing), RepeatMode.Reverse),
        label = "radar_pulse",
    )
    val isAlert = activeTriggerMonsterId != null

    Surface(
        shape = RoundedCornerShape(16.dp),
        color = ObsidianNight.copy(alpha = 0.88f),
        border = BorderStroke(
            width = if (isAlert) 2.dp else 1.5.dp,
            color = if (isAlert) DamageRed else BurnishedGold.copy(alpha = 0.7f),
        ),
        tonalElevation = 6.dp,
        modifier = modifier
            .width(136.dp)
            .clickable(onClick = onExpand)
            .testTag("hub_minimap"),
    ) {
        Column(modifier = Modifier.padding(6.dp), verticalArrangement = Arrangement.spacedBy(3.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(3.dp),
                ) {
                    Icon(
                        imageVector = if (isAlert) Icons.Filled.Warning else Icons.Filled.Explore,
                        contentDescription = if (isAlert) "Monster aggro alert" else "Radar",
                        tint = if (isAlert) DamageRed else BurnishedGold,
                        modifier = Modifier.size(12.dp),
                    )
                    Text(
                        text = if (isAlert) "BATTLE!" else "RADAR",
                        style = MaterialTheme.typography.labelSmall,
                        color = if (isAlert) DamageRed else BurnishedGold,
                        fontWeight = FontWeight.Bold,
                    )
                }
                Icon(
                    imageVector = Icons.Filled.OpenInFull,
                    contentDescription = "Expand minimap",
                    tint = AstralCyan,
                    modifier = Modifier.size(12.dp),
                )
            }

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(82.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(Color(0xFF100D1E)),
            ) {
                Canvas(modifier = Modifier.fillMaxSize().padding(5.dp)) {
                    drawHubMinimapCanvas(
                        worldWidth = worldWidth,
                        worldHeight = worldHeight,
                        playerX = playerX,
                        playerY = playerY,
                        facingX = facingX,
                        facingY = facingY,
                        landmarks = landmarks,
                        monsters = monsters,
                        otherPlayers = otherPlayers,
                        showLandmarks = true,
                        showMonsters = true,
                        showPlayers = true,
                        sweepAngle = sweepAngle,
                        pulse = pulse,
                        detailed = false,
                        activeTriggerMonsterId = activeTriggerMonsterId,
                        triggerProgress = triggerProgress,
                    )
                }
                // Cardinal N marker
                Text(
                    text = "N",
                    style = MaterialTheme.typography.labelSmall,
                    color = BurnishedGold.copy(alpha = 0.85f),
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier
                        .align(Alignment.TopCenter)
                        .padding(top = 1.dp),
                )
            }

            // Compact live entity count bar
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                MiniCountTag(Icons.Filled.Storefront, landmarks.size.toString(), BurnishedGold)
                MiniCountTag(Icons.Filled.Warning, monsters.size.toString(), MonsterBeaconColor)
                MiniCountTag(Icons.Filled.Person, (otherPlayers.size + 1).toString(), OtherPlayerBeaconColor)
            }
        }
    }
}

@Composable
private fun MiniCountTag(icon: ImageVector, count: String, tint: Color) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(2.dp),
    ) {
        Icon(icon, contentDescription = null, tint = tint, modifier = Modifier.size(11.dp))
        Text(
            text = count,
            style = MaterialTheme.typography.labelSmall,
            color = StarlightWhite,
            fontWeight = FontWeight.SemiBold,
        )
    }
}

/**
 * Full interactive minimap overlay showing color-coded Dungeons, Shops, Pet Guild,
 * roaming Monsters, and online Players with distance/direction tracking and filters.
 */
@Composable
fun ExpandedMinimapOverlay(
    worldWidth: Float,
    worldHeight: Float,
    playerX: Float,
    playerY: Float,
    facingX: Float,
    facingY: Float,
    landmarks: List<MinimapLandmarkPin>,
    monsters: List<MinimapMonsterPin>,
    otherPlayers: List<HubPlayerPresence>,
    onWalkTo: (Float, Float) -> Unit,
    onEnterLandmark: (String) -> Unit,
    onChallengeMonster: (String) -> Unit,
    onDismiss: () -> Unit,
) {
    var filter by remember { mutableStateOf(MinimapFilter.ALL) }
    val showLandmarks = filter == MinimapFilter.ALL || filter == MinimapFilter.LANDMARKS
    val showMonsters = filter == MinimapFilter.ALL || filter == MinimapFilter.MONSTERS
    val showPlayers = filter == MinimapFilter.ALL || filter == MinimapFilter.PLAYERS

    val infinite = rememberInfiniteTransition(label = "expanded_radar")
    val pulse by infinite.animateFloat(
        initialValue = 0.55f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(900, easing = LinearEasing), RepeatMode.Reverse),
        label = "expanded_pulse",
    )

    val nearbyEntries = remember(filter, playerX, playerY, landmarks, monsters, otherPlayers) {
        buildList {
            if (showLandmarks) {
                landmarks.forEach { lm ->
                    add(
                        NearbyEntry(
                            key = "lm_${lm.id}",
                            title = lm.title,
                            subtitle = lm.subtitle,
                            distanceMeters = worldDistMeters(playerX, playerY, lm.x, lm.y),
                            cardinal = cardinalDirection(playerX, playerY, lm.x, lm.y),
                            color = lm.color,
                            badge = lm.shortCode,
                            primaryAction = "Enter",
                            onWalkTo = { onWalkTo(lm.x, (lm.y + 42f).coerceAtMost(worldHeight - 120f)) },
                            onPrimary = { onEnterLandmark(lm.id) },
                        )
                    )
                }
            }
            if (showMonsters) {
                monsters.forEach { m ->
                    add(
                        NearbyEntry(
                            key = "mob_${m.id}",
                            title = m.name,
                            subtitle = m.subtitle,
                            distanceMeters = worldDistMeters(playerX, playerY, m.x, m.y),
                            cardinal = cardinalDirection(playerX, playerY, m.x, m.y),
                            color = MonsterBeaconColor,
                            badge = "!",
                            primaryAction = "Duel",
                            onWalkTo = { onWalkTo(m.x, (m.y + 40f).coerceAtMost(worldHeight - 120f)) },
                            onPrimary = { onChallengeMonster(m.stageId) },
                        )
                    )
                }
            }
            if (showPlayers) {
                otherPlayers.forEach { p ->
                    add(
                        NearbyEntry(
                            key = "pl_${p.userId}",
                            title = p.wizardName,
                            subtitle = "Online • ${p.parsedSchool.displayName}",
                            distanceMeters = worldDistMeters(playerX, playerY, p.x, p.y),
                            cardinal = cardinalDirection(playerX, playerY, p.x, p.y),
                            color = OtherPlayerBeaconColor,
                            badge = "P",
                            primaryAction = null,
                            onWalkTo = { onWalkTo(p.x, (p.y + 42f).coerceAtMost(worldHeight - 120f)) },
                            onPrimary = null,
                        )
                    )
                }
            }
        }.sortedBy { it.distanceMeters }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(ObsidianNight.copy(alpha = 0.72f))
            .clickable(onClick = onDismiss),
        contentAlignment = Alignment.Center,
    ) {
        Surface(
            shape = RoundedCornerShape(24.dp),
            color = ElevatedPlum,
            border = BorderStroke(1.5.dp, BurnishedGold.copy(alpha = 0.75f)),
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 20.dp)
                .widthIn(max = 520.dp)
                .heightIn(max = 640.dp)
                .clickable(enabled = false) {},
        ) {
            Column(
                modifier = Modifier.padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                // Header
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column {
                        Text(
                            text = "Citadel Minimap",
                            style = MaterialTheme.typography.headlineSmall,
                            color = BurnishedGold,
                        )
                        Text(
                            text = "${landmarks.size} Landmarks • ${monsters.size} Monsters • ${otherPlayers.size} Other Player(s)",
                            style = MaterialTheme.typography.labelSmall,
                            color = MistLavender,
                        )
                    }
                    IconButton(
                        onClick = onDismiss,
                        modifier = Modifier.testTag("minimap_close_button"),
                    ) {
                        Icon(Icons.Filled.Close, contentDescription = "Close minimap", tint = StarlightWhite)
                    }
                }

                // Filter Chips
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    MinimapFilter.entries.forEach { option ->
                        val selected = filter == option
                        FilterChip(
                            selected = selected,
                            onClick = { filter = option },
                            label = {
                                Text(
                                    text = if (option == MinimapFilter.PLAYERS) {
                                        "Players (${otherPlayers.size})"
                                    } else {
                                        option.label
                                    },
                                    maxLines = 1,
                                )
                            },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = BurnishedGold,
                                selectedLabelColor = ObsidianNight,
                                containerColor = TwilightSurface,
                                labelColor = MistLavender,
                            ),
                            modifier = Modifier.testTag("minimap_filter_${option.name.lowercase()}"),
                        )
                    }
                }

                // Live Interactive 2D World Radar Canvas
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .aspectRatio(1.42f)
                        .clip(RoundedCornerShape(16.dp))
                        .background(Color(0xFF0E0B1A))
                        .border(BorderStroke(1.dp, ArcaneOutline), RoundedCornerShape(16.dp)),
                ) {
                    Canvas(modifier = Modifier.fillMaxSize().padding(14.dp)) {
                        drawHubMinimapCanvas(
                            worldWidth = worldWidth,
                            worldHeight = worldHeight,
                            playerX = playerX,
                            playerY = playerY,
                            facingX = facingX,
                            facingY = facingY,
                            landmarks = landmarks,
                            monsters = monsters,
                            otherPlayers = otherPlayers,
                            showLandmarks = showLandmarks,
                            showMonsters = showMonsters,
                            showPlayers = showPlayers,
                            sweepAngle = null,
                            pulse = pulse,
                            detailed = true,
                            activeTriggerMonsterId = null,
                            triggerProgress = 0f,
                        )
                    }

                    // Cardinal compass markers
                    Text("N", style = MaterialTheme.typography.labelSmall, color = BurnishedGold, fontWeight = FontWeight.Bold, modifier = Modifier.align(Alignment.TopCenter).padding(top = 3.dp))
                    Text("S", style = MaterialTheme.typography.labelSmall, color = MistLavender, modifier = Modifier.align(Alignment.BottomCenter).padding(bottom = 3.dp))
                    Text("W", style = MaterialTheme.typography.labelSmall, color = MistLavender, modifier = Modifier.align(Alignment.CenterStart).padding(start = 5.dp))
                    Text("E", style = MaterialTheme.typography.labelSmall, color = MistLavender, modifier = Modifier.align(Alignment.CenterEnd).padding(end = 5.dp))

                    // Crisp floating labels for landmarks when visible
                    if (showLandmarks) {
                        landmarks.forEach { lm ->
                            // Positioned proportionally using simple alignment anchors
                            val biasX = ((lm.x / worldWidth) - 0.5f) * 2f
                            val biasY = ((lm.y / worldHeight) - 0.5f) * 2f
                            if (lm.id != "deck_forge") {
                                Surface(
                                    shape = RoundedCornerShape(6.dp),
                                    color = ObsidianNight.copy(alpha = 0.78f),
                                    border = BorderStroke(0.8.dp, lm.color.copy(alpha = 0.7f)),
                                    modifier = Modifier
                                        .align(
                                            androidx.compose.ui.BiasAlignment(
                                                horizontalBias = biasX.coerceIn(-0.88f, 0.88f),
                                                verticalBias = (biasY + 0.14f).coerceIn(-0.88f, 0.90f),
                                            )
                                        )
                                        .clickable {
                                            onEnterLandmark(lm.id)
                                        },
                                ) {
                                    Text(
                                        text = when (lm.id) {
                                            "towers" -> "Dungeons"
                                            "shop" -> "Shop"
                                            "pet_guild" -> "Pet Guild"
                                            "campaign" -> "Campaign"
                                            "friends" -> "Friends"
                                            else -> lm.title
                                        },
                                        style = MaterialTheme.typography.labelSmall,
                                        color = lm.color,
                                        fontWeight = FontWeight.Bold,
                                        maxLines = 1,
                                        modifier = Modifier.padding(horizontal = 5.dp, vertical = 1.dp),
                                    )
                                }
                            }
                        }
                    }
                }

                // Compact Color Legend
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    LegendDot("Dungeons", AstralCyan)
                    LegendDot("Shop", Color(0xFFFFB74D))
                    LegendDot("Pet Guild", HealGreen)
                    LegendDot("Monsters", MonsterBeaconColor)
                    LegendDot("Battle Zone", DamageRed.copy(alpha = 0.75f))
                    LegendDot("Players", OtherPlayerBeaconColor)
                    LegendDot("You", StarlightWhite)
                }

                // Distance-sorted Nearby Locator List
                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f, fill = false),
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    if (nearbyEntries.isEmpty() && filter == MinimapFilter.PLAYERS) {
                        item {
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = TwilightSurface,
                                modifier = Modifier.fillMaxWidth(),
                            ) {
                                Row(
                                    modifier = Modifier.padding(12.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                ) {
                                    Icon(Icons.Filled.Person, contentDescription = null, tint = OtherPlayerBeaconColor)
                                    Text(
                                        text = "No other wizards are roaming the hub right now. Friends who sign in and open Explore Hub appear live on your radar!",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MistLavender,
                                    )
                                }
                            }
                        }
                    } else {
                        items(nearbyEntries, key = { it.key }) { entry ->
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = TwilightSurface,
                                border = BorderStroke(1.dp, entry.color.copy(alpha = 0.45f)),
                                modifier = Modifier.fillMaxWidth(),
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 10.dp, vertical = 6.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(28.dp)
                                            .clip(CircleShape)
                                            .background(entry.color.copy(alpha = 0.2f)),
                                        contentAlignment = Alignment.Center,
                                    ) {
                                        Text(
                                            text = entry.badge,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = entry.color,
                                            fontWeight = FontWeight.Bold,
                                        )
                                    }
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = entry.title,
                                            style = MaterialTheme.typography.labelLarge,
                                            color = StarlightWhite,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                        )
                                        Text(
                                            text = "${entry.distanceMeters}m ${entry.cardinal} • ${entry.subtitle}",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MistLavender,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                        )
                                    }
                                    IconButton(
                                        onClick = entry.onWalkTo,
                                    ) {
                                        Icon(
                                            imageVector = Icons.Filled.MyLocation,
                                            contentDescription = "Teleport near ${entry.title}",
                                            tint = AstralCyan,
                                            modifier = Modifier.size(18.dp),
                                        )
                                    }
                                    if (entry.primaryAction != null && entry.onPrimary != null) {
                                        TextButton(onClick = entry.onPrimary) {
                                            Text(entry.primaryAction, color = entry.color, fontWeight = FontWeight.Bold)
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun LegendDot(label: String, color: Color) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        Box(
            modifier = Modifier
                .size(8.dp)
                .clip(CircleShape)
                .background(color),
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = MistLavender,
            maxLines = 1,
        )
    }
}

private fun DrawScope.drawHubMinimapCanvas(
    worldWidth: Float,
    worldHeight: Float,
    playerX: Float,
    playerY: Float,
    facingX: Float,
    facingY: Float,
    landmarks: List<MinimapLandmarkPin>,
    monsters: List<MinimapMonsterPin>,
    otherPlayers: List<HubPlayerPresence>,
    showLandmarks: Boolean,
    showMonsters: Boolean,
    showPlayers: Boolean,
    sweepAngle: Float?,
    pulse: Float,
    detailed: Boolean,
    activeTriggerMonsterId: String?,
    triggerProgress: Float,
) {
    val sx: (Float) -> Float = { wx -> (wx / worldWidth) * size.width }
    val sy: (Float) -> Float = { wy -> (wy / worldHeight) * size.height }
    val center = Offset(sx(800f), sy(620f))

    // Island plateau shape
    drawOval(
        color = Color(0xFF231C3D),
        topLeft = Offset(sx(80f), sy(110f)),
        size = Size(sx(1440f), sy(1020f)),
    )
    drawOval(
        color = BurnishedGold.copy(alpha = 0.42f),
        topLeft = Offset(sx(80f), sy(110f)),
        size = Size(sx(1440f), sy(1020f)),
        style = Stroke(width = if (detailed) 2.2f else 1.4f),
    )

    // Causeway spokes
    landmarks.forEach { lm ->
        drawLine(
            color = Color(0xFF3E3563).copy(alpha = 0.85f),
            start = center,
            end = Offset(sx(lm.x), sy(lm.y)),
            strokeWidth = if (detailed) 5f else 2.5f,
            cap = StrokeCap.Round,
        )
    }

    // Central plaza ring
    drawCircle(
        color = BurnishedGold.copy(alpha = 0.25f),
        radius = if (detailed) 18f else 8f,
        center = center,
        style = Stroke(width = 1.5f),
    )

    // Subtle radar sweep cone on corner minimap
    if (sweepAngle != null) {
        val pPos = Offset(sx(playerX), sy(playerY))
        drawArc(
            brush = Brush.radialGradient(
                listOf(AstralCyan.copy(alpha = 0.26f), Color.Transparent),
                center = pPos,
                radius = size.minDimension * 0.65f,
            ),
            startAngle = sweepAngle,
            sweepAngle = 52f,
            useCenter = true,
            topLeft = Offset(pPos.x - size.minDimension * 0.65f, pPos.y - size.minDimension * 0.65f),
            size = Size(size.minDimension * 1.3f, size.minDimension * 1.3f),
        )
    }

    // Landmarks (Dungeons, Shop, Pet Guild, Campaign, Friends, Deck)
    if (showLandmarks) {
        landmarks.forEach { lm ->
            val pos = Offset(sx(lm.x), sy(lm.y))
            val r = if (detailed) 9f else 4.2f
            drawCircle(color = lm.color.copy(alpha = 0.28f), radius = r * 1.7f, center = pos)
            drawCircle(color = lm.color, radius = r, center = pos)
            drawCircle(color = ObsidianNight, radius = r, center = pos, style = Stroke(width = 1f))
        }
    }

    // Roaming Monsters + Battle Trigger Zone perimeters
    if (showMonsters) {
        monsters.forEach { m ->
            val pos = Offset(sx(m.x), sy(m.y))
            val zoneRx = sx(m.triggerRadius)
            val zoneRy = sy(m.triggerRadius)
            val isTriggered = activeTriggerMonsterId == m.id
            val zoneFillAlpha = if (isTriggered) 0.28f + triggerProgress * 0.25f else 0.14f * pulse
            drawOval(
                color = MonsterBeaconColor.copy(alpha = zoneFillAlpha),
                topLeft = Offset(pos.x - zoneRx, pos.y - zoneRy),
                size = Size(zoneRx * 2f, zoneRy * 2f),
            )
            drawOval(
                color = MonsterBeaconColor.copy(alpha = if (isTriggered) 0.95f else 0.55f),
                topLeft = Offset(pos.x - zoneRx, pos.y - zoneRy),
                size = Size(zoneRx * 2f, zoneRy * 2f),
                style = Stroke(width = if (isTriggered) 2.2f else if (detailed) 1.5f else 1.1f),
            )
            if (isTriggered && triggerProgress > 0f) {
                drawArc(
                    color = BurnishedGold,
                    startAngle = -90f,
                    sweepAngle = 360f * triggerProgress.coerceIn(0f, 1f),
                    useCenter = false,
                    topLeft = Offset(pos.x - zoneRx, pos.y - zoneRy),
                    size = Size(zoneRx * 2f, zoneRy * 2f),
                    style = Stroke(width = 2.6f, cap = StrokeCap.Round),
                )
            }
            val r = if (detailed) 7f else 3.4f
            drawCircle(
                color = MonsterBeaconColor.copy(alpha = 0.35f * pulse),
                radius = r * (1.8f + (1f - pulse) * 0.8f),
                center = pos,
            )
            drawCircle(color = MonsterBeaconColor, radius = r, center = pos)
        }
    }

    // Other Online Players (diamond markers!)
    if (showPlayers) {
        otherPlayers.forEach { other ->
            val pos = Offset(sx(other.x), sy(other.y))
            val r = if (detailed) 8.5f else 4.2f
            drawCircle(
                color = OtherPlayerBeaconColor.copy(alpha = 0.35f * pulse),
                radius = r * 1.8f,
                center = pos,
            )
            val diamond = Path().apply {
                moveTo(pos.x, pos.y - r)
                lineTo(pos.x + r, pos.y)
                lineTo(pos.x, pos.y + r)
                lineTo(pos.x - r, pos.y)
                close()
            }
            drawPath(diamond, color = OtherPlayerBeaconColor)
            drawPath(diamond, color = StarlightWhite, style = Stroke(width = 1.2f))
        }
    }

    // Local Player Directional Chevron
    val pPos = Offset(sx(playerX), sy(playerY))
    val angleDeg = (atan2(facingY.toDouble(), facingX.toDouble()) * 180.0 / PI).toFloat() + 90f
    val chevR = if (detailed) 11f else 5.8f
    drawCircle(color = StarlightWhite.copy(alpha = 0.24f), radius = chevR * 1.9f, center = pPos)
    rotate(degrees = angleDeg, pivot = pPos) {
        val chevron = Path().apply {
            moveTo(pPos.x, pPos.y - chevR)
            lineTo(pPos.x + chevR * 0.72f, pPos.y + chevR * 0.78f)
            lineTo(pPos.x, pPos.y + chevR * 0.36f)
            lineTo(pPos.x - chevR * 0.72f, pPos.y + chevR * 0.78f)
            close()
        }
        drawPath(chevron, color = StarlightWhite)
        drawPath(chevron, color = AstralCyan, style = Stroke(width = 1.5f))
    }
}

private fun worldDistMeters(x1: Float, y1: Float, x2: Float, y2: Float): Int =
    (hypot(x2 - x1, y2 - y1) / 14f).roundToInt()

private fun cardinalDirection(x1: Float, y1: Float, x2: Float, y2: Float): String {
    val dx = x2 - x1
    val dy = y2 - y1
    val dist = hypot(dx, dy)
    if (dist < 24f) return "HERE"
    val deg = ((atan2(dy.toDouble(), dx.toDouble()) * 180.0 / PI) + 360.0) % 360.0
    return when {
        deg < 22.5 || deg >= 337.5 -> "E"
        deg < 67.5 -> "SE"
        deg < 112.5 -> "S"
        deg < 157.5 -> "SW"
        deg < 202.5 -> "W"
        deg < 247.5 -> "NW"
        deg < 292.5 -> "N"
        else -> "NE"
    }
}
