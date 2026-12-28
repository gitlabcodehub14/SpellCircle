package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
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
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.AutoStories
import androidx.compose.material.icons.filled.Castle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.NearMe
import androidx.compose.material.icons.filled.Pets
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.Storefront
import androidx.compose.material.icons.filled.Style
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.game.CampaignCatalog
import com.example.game.CustomArtRegistry
import com.example.game.HubPlayerPresence
import com.example.game.School
import com.example.game.WizardProfile
import com.example.ui.components.AnimatedSpriteView
import com.example.ui.components.AsyncDrawableImage
import com.example.ui.components.DevHubConfig
import com.example.ui.components.ExpandedMinimapOverlay
import com.example.ui.components.HubRadarMinimap
import com.example.ui.components.HubSkyBackdrop
import com.example.ui.components.HubWeather
import com.example.ui.components.HubWeatherOverlay
import com.example.ui.components.MinimapLandmarkPin
import com.example.ui.components.MinimapMonsterPin
import com.example.ui.components.OtherPlayerBeaconColor
import com.example.ui.components.ShardBalancePill
import com.example.ui.components.VirtualJoystick
import com.example.ui.components.computeAtmosphere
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
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.roundToInt
import kotlin.math.sin

private const val WORLD_WIDTH = 1600f
private const val WORLD_HEIGHT = 1200f
private const val WORLD_MIN_X = 120f
private const val WORLD_MAX_X = WORLD_WIDTH - 120f
private const val WORLD_MIN_Y = 160f
private const val WORLD_MAX_Y = WORLD_HEIGHT - 120f
private const val PLAYER_SPEED = 290f // world units per second
private const val DEPTH_SQUASH = 0.80f // 2.5D isometric-ish floor perspective squash
private const val TRIGGER_LOCK_DURATION = 0.85f // seconds inside aggro zone before duel launches
private const val INITIAL_GRACE_SECONDS = 2.8f // spawn/return shield to avoid instant re-aggro loops
private const val DAY_NIGHT_CYCLE_SECONDS = 96f // full Dawn -> Day -> Dusk -> Night loop
private const val WEATHER_CYCLE_SECONDS = 28f // seconds between automatic weather transitions

enum class HubDestination {
    CAMPAIGN,
    TOWERS,
    SHOP,
    PET_GUILD,
    FRIENDS,
    DECK_FORGE,
    TOURNAMENT,
}

private data class HubLandmark(
    val id: String,
    val destination: HubDestination,
    val title: String,
    val subtitle: String,
    val actionLabel: String,
    val x: Float,
    val y: Float,
    val triggerRadius: Float,
    val color: Color,
    val icon: ImageVector,
)

private data class RoamingMonster(
    val id: String,
    val name: String,
    val subtitle: String,
    val stageId: String,
    val portraitRes: Int,
    val gifAsset: String?,
    val centerX: Float,
    val centerY: Float,
    val orbitX: Float,
    val orbitY: Float,
    val speed: Float,
    val phaseOffset: Float,
    val triggerRadius: Float,
    val accentColor: Color,
)

private fun monsterPositionAt(m: RoamingMonster, t: Float): Pair<Float, Float> =
    (m.centerX + cos(t * m.speed + m.phaseOffset) * m.orbitX) to
        (m.centerY + sin(t * m.speed * 1.15f + m.phaseOffset) * m.orbitY)

private val HUB_LANDMARKS = listOf(
    HubLandmark(
        id = "campaign",
        destination = HubDestination.CAMPAIGN,
        title = "Campaign Portal",
        subtitle = "Story bosses & stages",
        actionLabel = "Enter Campaign",
        x = 350f,
        y = 350f,
        triggerRadius = 115f,
        color = BurnishedGold,
        icon = Icons.Filled.AutoStories,
    ),
    HubLandmark(
        id = "towers",
        destination = HubDestination.TOWERS,
        title = "Towers & Dungeons",
        subtitle = "Scaling floor rewards",
        actionLabel = "Enter Towers",
        x = 1250f,
        y = 350f,
        triggerRadius = 115f,
        color = AstralCyan,
        icon = Icons.Filled.Castle,
    ),
    HubLandmark(
        id = "shop",
        destination = HubDestination.SHOP,
        title = "Arcane Shop",
        subtitle = "Gear, staffs & tomes",
        actionLabel = "Open Shop",
        x = 270f,
        y = 770f,
        triggerRadius = 112f,
        color = Color(0xFFFFB74D),
        icon = Icons.Filled.Storefront,
    ),
    HubLandmark(
        id = "pet_guild",
        destination = HubDestination.PET_GUILD,
        title = "Pet Guild",
        subtitle = "Minigames & companions",
        actionLabel = "Enter Pet Guild",
        x = 1330f,
        y = 770f,
        triggerRadius = 112f,
        color = HealGreen,
        icon = Icons.Filled.Pets,
    ),
    HubLandmark(
        id = "friends",
        destination = HubDestination.FRIENDS,
        title = "Friends Duel Circle",
        subtitle = "Play PvP with codes",
        actionLabel = "Duel Friends",
        x = 800f,
        y = 1000f,
        triggerRadius = 118f,
        color = MistLavender,
        icon = Icons.Filled.Groups,
    ),
    HubLandmark(
        id = "deck_forge",
        destination = HubDestination.DECK_FORGE,
        title = "Deck Forge",
        subtitle = "Filters, upgrades & perks",
        actionLabel = "Open Deck",
        x = 520f,
        y = 855f,
        triggerRadius = 86f,
        color = Color(0xFFBA68C8),
        icon = Icons.Filled.Style,
    ),
    HubLandmark(
        id = "tournament",
        destination = HubDestination.TOURNAMENT,
        title = "Tournament Arena",
        subtitle = "Weekly bracket & card backs",
        actionLabel = "Enter Arena",
        x = 1080f,
        y = 855f,
        triggerRadius = 92f,
        color = BurnishedGold,
        icon = Icons.Filled.EmojiEvents,
    ),
)

private val ROAMING_MONSTERS = listOf(
    RoamingMonster(
        id = "spore_patrol",
        name = "Spore Guardian",
        subtitle = "Stage IV • Life Patrol",
        stageId = "stage_4_chrono",
        portraitRes = R.drawable.img_enemy_spore_guardian,
        gifAsset = CustomArtRegistry.animatedGifForPortrait(R.drawable.img_enemy_spore_guardian),
        centerX = 580f,
        centerY = 390f,
        orbitX = 95f,
        orbitY = 42f,
        speed = 0.52f,
        phaseOffset = 0.4f,
        triggerRadius = 100f,
        accentColor = HealGreen,
    ),
    RoamingMonster(
        id = "hollow_patrol",
        name = "Hollow Queen",
        subtitle = "Stage VI • Death Shade",
        stageId = "stage_6_necro",
        portraitRes = R.drawable.img_boss_hollow_queen,
        gifAsset = CustomArtRegistry.animatedGifForPortrait(R.drawable.img_boss_hollow_queen),
        centerX = 1030f,
        centerY = 400f,
        orbitX = 90f,
        orbitY = 46f,
        speed = 0.44f,
        phaseOffset = 2.6f,
        triggerRadius = 105f,
        accentColor = Color(0xFFB388FF),
    ),
)

private data class AmbientMote(
    val baseX: Float,
    val baseY: Float,
    val radius: Float,
    val drift: Float,
    val speed: Float,
    val phase: Float,
    val isGold: Boolean,
)

@Composable
fun ExplorationHubScreen(
    profile: WizardProfile,
    initialX: Float = 800f,
    initialY: Float = 620f,
    otherPlayers: List<HubPlayerPresence> = emptyList(),
    devConfig: DevHubConfig = DevHubConfig(),
    onPositionChanged: (Float, Float) -> Unit,
    onSyncPresence: (Float, Float, Float, Float) -> Unit = { _, _, _, _ -> },
    onOpenDestination: (HubDestination) -> Unit,
    onStartStage: (String) -> Unit,
    onSecretDevTrigger: () -> Unit = {},
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    var playerX by remember { mutableFloatStateOf(initialX.coerceIn(WORLD_MIN_X, WORLD_MAX_X)) }
    var playerY by remember { mutableFloatStateOf(initialY.coerceIn(WORLD_MIN_Y, WORLD_MAX_Y)) }
    var petX by remember { mutableFloatStateOf((initialX - 58f).coerceIn(WORLD_MIN_X, WORLD_MAX_X)) }
    var petY by remember { mutableFloatStateOf((initialY + 26f).coerceIn(WORLD_MIN_Y, WORLD_MAX_Y)) }
    var facingX by remember { mutableFloatStateOf(0f) }
    var facingY by remember { mutableFloatStateOf(1f) }
    var moveDir by remember { mutableStateOf(Offset.Zero) }
    var simTime by remember { mutableFloatStateOf(0f) }
    var showMinimapOverlay by remember { mutableStateOf(false) }
    var triggerGraceRemaining by remember { mutableFloatStateOf(INITIAL_GRACE_SECONDS) }
    var engagingMonsterId by remember { mutableStateOf<String?>(null) }
    var engageProgress by remember { mutableFloatStateOf(0f) }
    var battleLaunched by remember { mutableStateOf(false) }
    var timeCycleProgress by remember { mutableFloatStateOf(0.58f) } // starts at scenic sunset->dusk
    var activeWeather by remember { mutableStateOf(HubWeather.MAGICAL_FOG) }
    var secretTapCount by remember { mutableStateOf(0) }
    var lastSecretTapMs by remember { mutableStateOf(0L) }

    val autoEngageEnabled = devConfig.autoEngageEnabled
    val autoTimeCycle = devConfig.autoTimeCycle
    val autoWeatherCycle = devConfig.autoWeatherCycle

    // Apply instant phase/weather overrides when toggled from the hidden dev menu
    LaunchedEffect(devConfig.autoTimeCycle, devConfig.overrideTimePhase) {
        if (!devConfig.autoTimeCycle && devConfig.overrideTimePhase != null) {
            timeCycleProgress = devConfig.overrideTimePhase.centerProgress
        }
    }
    LaunchedEffect(devConfig.autoWeatherCycle, devConfig.overrideWeather) {
        if (!devConfig.autoWeatherCycle && devConfig.overrideWeather != null) {
            activeWeather = devConfig.overrideWeather
        }
    }
    LaunchedEffect(devConfig.autoEngageEnabled) {
        if (!devConfig.autoEngageEnabled) {
            engagingMonsterId = null
            engageProgress = 0f
        }
    }

    val haptics = LocalHapticFeedback.current

    BackHandler {
        if (showMinimapOverlay) {
            showMinimapOverlay = false
        } else {
            onPositionChanged(playerX, playerY)
            onBack()
        }
    }

    val latestMoveDir by rememberUpdatedState(moveDir)
    val latestOnPosChanged by rememberUpdatedState(onPositionChanged)
    val latestOnSyncPresence by rememberUpdatedState(onSyncPresence)
    val latestOnStartStage by rememberUpdatedState(onStartStage)
    val latestAutoEngage by rememberUpdatedState(autoEngageEnabled)
    val latestMapOpen by rememberUpdatedState(showMinimapOverlay)
    val latestAutoTime by rememberUpdatedState(autoTimeCycle)
    val latestAutoWeather by rememberUpdatedState(autoWeatherCycle)
    val equippedPet = remember(profile) { profile.equippedPet() }
    val clearedCount = profile.soloCleared.toInt().coerceIn(0, CampaignCatalog.stages.size)
    val nextStage = CampaignCatalog.stages.firstOrNull { it.stageNumber > clearedCount }
        ?: CampaignCatalog.stages.first()

    val motes = remember {
        List(32) { i ->
            AmbientMote(
                baseX = 120f + ((i * 239) % 1360),
                baseY = 140f + ((i * 197) % 940),
                radius = 2.5f + (i % 3) * 1.3f,
                drift = 18f + (i % 4) * 10f,
                speed = 0.6f + (i % 5) * 0.22f,
                phase = i * 0.85f,
                isGold = i % 2 == 0,
            )
        }
    }

    // Gentle frame loop for smooth joystick walking, pet follow, and roaming monsters
    LaunchedEffect(Unit) {
        var lastNanos = 0L
        var saveAccum = 0f
        var syncAccum = 0f
        var dirtyPresence = false
        while (true) {
            withFrameNanos { frameNanos ->
                val dt = if (lastNanos == 0L) 0.016f else ((frameNanos - lastNanos) / 1_000_000_000f).coerceIn(0f, 0.05f)
                lastNanos = frameNanos
                simTime += dt

                val input = latestMoveDir
                val speedMag = hypot(input.x, input.y)
                if (speedMag > 0.01f) {
                    val nx = (playerX + input.x * PLAYER_SPEED * dt).coerceIn(WORLD_MIN_X, WORLD_MAX_X)
                    val ny = (playerY + input.y * PLAYER_SPEED * dt).coerceIn(WORLD_MIN_Y, WORLD_MAX_Y)
                    playerX = nx
                    playerY = ny
                    facingX = input.x / speedMag
                    facingY = input.y / speedMag
                    dirtyPresence = true

                    saveAccum += dt
                    if (saveAccum >= 0.4f) {
                        saveAccum = 0f
                        latestOnPosChanged(nx, ny)
                    }

                    syncAccum += dt
                    if (syncAccum >= 1.2f) {
                        syncAccum = 0f
                        dirtyPresence = false
                        latestOnSyncPresence(nx, ny, facingX, facingY)
                    }
                } else if (dirtyPresence) {
                    syncAccum += dt
                    if (syncAccum >= 0.35f) {
                        syncAccum = 0f
                        dirtyPresence = false
                        latestOnSyncPresence(playerX, playerY, facingX, facingY)
                    }
                }

                // Pet trails behind the player with smooth springy damping
                val desiredPetX = (playerX - facingX * 68f).coerceIn(WORLD_MIN_X, WORLD_MAX_X)
                val desiredPetY = (playerY - facingY * 50f + 16f).coerceIn(WORLD_MIN_Y, WORLD_MAX_Y)
                val petDist = hypot(desiredPetX - petX, desiredPetY - petY)
                if (petDist > 6f) {
                    val follow = (dt * 4.5f).coerceIn(0f, 1f)
                    petX += (desiredPetX - petX) * follow
                    petY += (desiredPetY - petY) * follow
                }

                // Grace cooldown + roaming monster proximity trigger zone lock-on
                if (triggerGraceRemaining > 0f) {
                    triggerGraceRemaining = (triggerGraceRemaining - dt).coerceAtLeast(0f)
                }

                val canTrigger = latestAutoEngage && !latestMapOpen && !battleLaunched && triggerGraceRemaining <= 0f
                val hitMonster = if (canTrigger) {
                    ROAMING_MONSTERS
                        .map { m ->
                            val (mx, my) = monsterPositionAt(m, simTime)
                            m to hypot(playerX - mx, playerY - my)
                        }
                        .filter { (m, dist) -> dist <= m.triggerRadius }
                        .minByOrNull { it.second }
                        ?.first
                } else {
                    null
                }

                if (hitMonster != null) {
                    if (engagingMonsterId != hitMonster.id) {
                        engagingMonsterId = hitMonster.id
                        engageProgress = 0.04f
                        haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                    } else {
                        engageProgress = (engageProgress + dt / TRIGGER_LOCK_DURATION).coerceIn(0f, 1f)
                    }
                    if (engageProgress >= 1f && !battleLaunched) {
                        battleLaunched = true
                        latestOnPosChanged(playerX, playerY)
                        latestOnSyncPresence(playerX, playerY, facingX, facingY)
                        latestOnStartStage(hitMonster.stageId)
                    }
                } else if (engageProgress > 0f) {
                    engageProgress = (engageProgress - dt * 2.2f).coerceAtLeast(0f)
                    if (engageProgress == 0f) {
                        engagingMonsterId = null
                    }
                }

                // Dynamic day/night cycle & automatic weather transitions
                if (latestAutoTime) {
                    timeCycleProgress = (timeCycleProgress + dt / DAY_NIGHT_CYCLE_SECONDS) % 1f
                }
                if (latestAutoWeather) {
                    val weatherRotation = listOf(
                        HubWeather.MAGICAL_FOG,
                        HubWeather.RAIN,
                        HubWeather.STARFALL,
                        HubWeather.CLEAR,
                    )
                    val idx = ((simTime / WEATHER_CYCLE_SECONDS).toInt()) % weatherRotation.size
                    activeWeather = weatherRotation[idx]
                }
            }
        }
    }

    val monsterPositions by remember {
        derivedStateOf {
            ROAMING_MONSTERS.map { m ->
                val (x, y) = monsterPositionAt(m, simTime)
                Triple(m, x, y)
            }
        }
    }

    val nearbyLandmark by remember {
        derivedStateOf {
            HUB_LANDMARKS
                .map { lm -> lm to hypot(playerX - lm.x, playerY - lm.y) }
                .filter { (lm, dist) -> dist <= lm.triggerRadius }
                .minByOrNull { it.second }
                ?.first
        }
    }

    val nearbyMonster by remember {
        derivedStateOf {
            monsterPositions
                .map { (m, mx, my) -> m to hypot(playerX - mx, playerY - my) }
                .filter { (m, dist) -> dist <= m.triggerRadius }
                .minByOrNull { it.second }
                ?.first
        }
    }

    val infinite = rememberInfiniteTransition(label = "hub_pulse")
    val pulse by infinite.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(2200, easing = LinearEasing), RepeatMode.Reverse),
        label = "pulse_value",
    )

    val isMoving = hypot(moveDir.x, moveDir.y) > 0.05f
    val bobOffset = if (isMoving) sin(simTime * 14f) * 5f else sin(simTime * 3f) * 2.5f
    val density = LocalDensity.current

    val minimapLandmarks = remember(profile.petGuildUnlocked, profile.petShards, nextStage.romanNumeral) {
        HUB_LANDMARKS.map { lm ->
            val shortCode = when (lm.destination) {
                HubDestination.CAMPAIGN -> "C"
                HubDestination.TOWERS -> "T"
                HubDestination.SHOP -> "S"
                HubDestination.PET_GUILD -> "P"
                HubDestination.FRIENDS -> "F"
                HubDestination.DECK_FORGE -> "D"
                HubDestination.TOURNAMENT -> "W"
            }
            val dynamicSub = when (lm.destination) {
                HubDestination.CAMPAIGN -> "Next: Stage ${nextStage.romanNumeral}"
                HubDestination.PET_GUILD -> if (!profile.petGuildUnlocked) "Complete 3 trials" else "${profile.petShards} Pet Shards"
                else -> lm.subtitle
            }
            MinimapLandmarkPin(
                id = lm.id,
                title = lm.title,
                shortCode = shortCode,
                subtitle = dynamicSub,
                x = lm.x,
                y = lm.y,
                color = lm.color,
                icon = lm.icon,
                actionLabel = lm.actionLabel,
            )
        }
    }

    val minimapMonsters = monsterPositions.map { (m, mx, my) ->
        MinimapMonsterPin(
            id = m.id,
            name = m.name,
            subtitle = m.subtitle,
            stageId = m.stageId,
            x = mx,
            y = my,
            color = m.accentColor,
            triggerRadius = m.triggerRadius,
        )
    }
    val engagingMonster = engagingMonsterId?.let { id ->
        ROAMING_MONSTERS.firstOrNull { it.id == id }
    }

    val atmosphere = remember(timeCycleProgress) { computeAtmosphere(timeCycleProgress) }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(ObsidianNight),
    ) {
        // Dynamic Day/Night sky gradient, sun/moon arc, and twinkling stars
        HubSkyBackdrop(
            atmosphere = atmosphere,
            simTime = simTime,
        )

        // Subtle floating citadel art silhouette blended gently into the sky
        AsyncDrawableImage(
            resId = R.drawable.img_hero_citadel,
            contentDescription = "Floating arcane citadel sky",
            modifier = Modifier
                .fillMaxSize()
                .alpha(0.16f + (1f - atmosphere.nightGlowBoost) * 0.14f),
        )

        // ---- 2.5D Interactive World Viewport ----
        BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
            val viewW = constraints.maxWidth.toFloat()
            val viewH = constraints.maxHeight.toFloat()

            // Smooth camera with subtle directional look-ahead
            val camWorldX = playerX + facingX * (if (isMoving) 48f else 0f)
            val camWorldY = playerY + facingY * (if (isMoving) 30f else 0f)
            val worldToScreenX: (Float) -> Float = { wx -> (wx - camWorldX) + viewW * 0.5f }
            val worldToScreenY: (Float) -> Float = { wy -> (wy - camWorldY) * DEPTH_SQUASH + viewH * 0.5f }

            // Procedural 2.5D stone courtyard, causeways, inlaid compass, portals, monster aggro zones & ambient motes
            Canvas(modifier = Modifier.fillMaxSize()) {
                drawFloatingCitadelWorld(
                    worldToScreenX = worldToScreenX,
                    worldToScreenY = worldToScreenY,
                    landmarks = HUB_LANDMARKS,
                    nearbyLandmarkId = nearbyLandmark?.id,
                    monsters = monsterPositions,
                    playerX = playerX,
                    playerY = playerY,
                    engagingMonsterId = engagingMonsterId,
                    engageProgress = engageProgress,
                    autoEngageEnabled = autoEngageEnabled,
                    inGracePeriod = triggerGraceRemaining > 0f,
                    motes = motes,
                    simTime = simTime,
                    pulse = pulse,
                    nightGlowBoost = atmosphere.nightGlowBoost,
                    school = profile.parsedSchool,
                )
            }

            // World-space Landmark Badges & Interactive Portal Rings
            HUB_LANDMARKS.forEach { landmark ->
                val sx = worldToScreenX(landmark.x)
                val sy = worldToScreenY(landmark.y)
                if (sx in -220f..(viewW + 220f) && sy in -220f..(viewH + 220f)) {
                    val isNear = nearbyLandmark?.id == landmark.id
                    val isPetLocked = landmark.destination == HubDestination.PET_GUILD && !profile.petGuildUnlocked
                    val dynamicSub = when (landmark.destination) {
                        HubDestination.CAMPAIGN -> "Next: Stage ${nextStage.romanNumeral}"
                        HubDestination.PET_GUILD -> if (isPetLocked) "Complete 3 trials" else "${profile.petShards} Pet Shards"
                        else -> landmark.subtitle
                    }
                    LandmarkMarkerOverlay(
                        landmark = landmark,
                        subtitle = dynamicSub,
                        isNear = isNear,
                        isLocked = isPetLocked,
                        onClick = {
                            onPositionChanged(playerX, playerY)
                            onOpenDestination(landmark.destination)
                        },
                        modifier = Modifier
                            .offset {
                                val xPx = (sx - with(density) { 64.dp.toPx() }).roundToInt()
                                val yPx = (sy - with(density) { 74.dp.toPx() }).roundToInt()
                                IntOffset(xPx, yPx)
                            },
                    )
                }
            }

            // Roaming Animated Monster Encounters
            monsterPositions.forEach { (monster, mx, my) ->
                val sx = worldToScreenX(mx)
                val sy = worldToScreenY(my)
                if (sx in -180f..(viewW + 180f) && sy in -180f..(viewH + 180f)) {
                    val isNear = nearbyMonster?.id == monster.id
                    val monsterEngageProgress = if (engagingMonsterId == monster.id) engageProgress else 0f
                    RoamingMonsterSprite(
                        monster = monster,
                        isNear = isNear,
                        engageProgress = monsterEngageProgress,
                        bobPx = sin(simTime * 5f + monster.phaseOffset) * 4f,
                        onClick = {
                            if (!battleLaunched) {
                                battleLaunched = true
                                onPositionChanged(playerX, playerY)
                                onStartStage(monster.stageId)
                            }
                        },
                        modifier = Modifier.offset {
                            val xPx = (sx - with(density) { 44.dp.toPx() }).roundToInt()
                            val yPx = (sy - with(density) { 68.dp.toPx() }).roundToInt()
                            IntOffset(xPx, yPx)
                        },
                    )
                }
            }

            // Other Live Online Players in the Hub
            otherPlayers.forEach { other ->
                val ox = worldToScreenX(other.x)
                val oy = worldToScreenY(other.y)
                if (ox in -160f..(viewW + 160f) && oy in -160f..(viewH + 160f)) {
                    OtherPlayerAvatar(
                        player = other,
                        bobPx = sin(simTime * 3.4f + other.userId.hashCode() * 0.1f) * 2.5f,
                        modifier = Modifier.offset {
                            val xPx = (ox - with(density) { 42.dp.toPx() }).roundToInt()
                            val yPx = (oy - with(density) { 64.dp.toPx() }).roundToInt()
                            IntOffset(xPx, yPx)
                        },
                    )
                }
            }

            // Following Pet Companion (actual animated GIF sprite!)
            val petSx = worldToScreenX(petX)
            val petSy = worldToScreenY(petY)
            Box(
                modifier = Modifier
                    .offset {
                        val xPx = (petSx - with(density) { 26.dp.toPx() }).roundToInt()
                        val yPx = (petSy - with(density) { 44.dp.toPx() } + sin(simTime * 6f) * 3f).roundToInt()
                        IntOffset(xPx, yPx)
                    }
                    .size(52.dp),
                contentAlignment = Alignment.Center,
            ) {
                if (equippedPet != null) {
                    Box(
                        modifier = Modifier
                            .size(46.dp)
                            .clip(CircleShape)
                            .background(ObsidianNight.copy(alpha = 0.6f))
                            .border(1.5.dp, AstralCyan.copy(alpha = 0.85f), CircleShape),
                    ) {
                        AnimatedSpriteView(
                            assetGifPath = equippedPet.animatedGifAsset,
                            fallbackRes = equippedPet.portraitRes,
                            contentDescription = equippedPet.name,
                            modifier = Modifier.fillMaxSize(),
                        )
                    }
                } else {
                    Box(
                        modifier = Modifier
                            .size(22.dp)
                            .clip(CircleShape)
                            .background(
                                Brush.radialGradient(
                                    listOf(StarlightWhite, AstralCyan.copy(alpha = 0.5f), Color.Transparent)
                                )
                            ),
                    )
                }
            }

            // Player Wizard Avatar anchored near viewport center
            val playerSx = worldToScreenX(playerX)
            val playerSy = worldToScreenY(playerY)
            PlayerWizardAvatar(
                name = profile.wizardName,
                school = profile.parsedSchool,
                bobPx = bobOffset,
                facingX = facingX,
                isMoving = isMoving,
                modifier = Modifier.offset {
                    val xPx = (playerSx - with(density) { 48.dp.toPx() }).roundToInt()
                    val yPx = (playerSy - with(density) { 78.dp.toPx() }).roundToInt()
                    IntOffset(xPx, yPx)
                },
            )
        }

        // Ambient day/night color grade & live weather effects (Rain, Magical Fog, Starfall)
        HubWeatherOverlay(
            atmosphere = atmosphere,
            weather = activeWeather,
            simTime = simTime,
        )

        // Crimson perimeter vignette while locking into a monster encounter
        if (engagingMonster != null && engageProgress > 0.02f) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                drawRect(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            Color.Transparent,
                            Color.Transparent,
                            DamageRed.copy(alpha = 0.16f + engageProgress * 0.34f),
                        ),
                        center = center,
                        radius = size.maxDimension * 0.68f,
                    ),
                )
            }
        }

        // ---- Top Compact HUD ----
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .statusBarsPadding()
                .padding(horizontal = 10.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.Top,
        ) {
            // Left: Back + Location/Stats pill
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Surface(
                        shape = CircleShape,
                        color = ObsidianNight.copy(alpha = 0.8f),
                        border = BorderStroke(1.dp, ArcaneOutline.copy(alpha = 0.7f)),
                    ) {
                        IconButton(
                            onClick = {
                                onPositionChanged(playerX, playerY)
                                onBack()
                            },
                            modifier = Modifier.testTag("hub_back_button"),
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                contentDescription = "Return to Citadel menu",
                                tint = StarlightWhite,
                            )
                        }
                    }
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = ObsidianNight.copy(alpha = 0.82f),
                        border = BorderStroke(1.dp, BurnishedGold.copy(alpha = 0.55f)),
                        modifier = Modifier.clickable(
                            interactionSource = remember { androidx.compose.foundation.interaction.MutableInteractionSource() },
                            indication = null,
                        ) {
                            val now = System.currentTimeMillis()
                            val next = if (now - lastSecretTapMs <= 2200L) secretTapCount + 1 else 1
                            lastSecretTapMs = now
                            if (next >= 7) {
                                secretTapCount = 0
                                onSecretDevTrigger()
                            } else {
                                secretTapCount = next
                            }
                        },
                    ) {
                        Column(modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)) {
                            Text(
                                text = nearbyMonster?.name
                                    ?: nearbyLandmark?.title
                                    ?: "Citadel Plaza",
                                style = MaterialTheme.typography.labelLarge,
                                color = if (nearbyMonster != null) DamageRed else BurnishedGold,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                            )
                            Text(
                                text = "${profile.wizardName} • Lvl ${profile.level}",
                                style = MaterialTheme.typography.labelSmall,
                                color = MistLavender,
                                maxLines = 1,
                            )
                        }
                    }
                }
                ShardBalancePill(shards = profile.shards)
            }

            // Right: Live Radar Minimap Overlay
            HubRadarMinimap(
                worldWidth = WORLD_WIDTH,
                worldHeight = WORLD_HEIGHT,
                playerX = playerX,
                playerY = playerY,
                facingX = facingX,
                facingY = facingY,
                landmarks = minimapLandmarks,
                monsters = minimapMonsters,
                otherPlayers = otherPlayers,
                onExpand = { showMinimapOverlay = true },
                activeTriggerMonsterId = engagingMonsterId,
                triggerProgress = engageProgress,
            )
        }

        // Dynamic encounter ambush banner when inside a monster trigger zone
        androidx.compose.animation.AnimatedVisibility(
            visible = engagingMonster != null && engageProgress > 0.04f,
            enter = fadeIn() + scaleIn(spring(dampingRatio = 0.7f)),
            exit = fadeOut() + scaleOut(),
            modifier = Modifier
                .align(Alignment.TopCenter)
                .statusBarsPadding()
                .padding(top = 128.dp),
        ) {
            engagingMonster?.let { mob ->
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = ObsidianNight.copy(alpha = 0.92f),
                    border = BorderStroke(1.5.dp, DamageRed),
                    modifier = Modifier
                        .widthIn(min = 210.dp, max = 270.dp)
                        .testTag("hub_aggro_banner"),
                ) {
                    Column(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            Icon(Icons.Filled.Warning, contentDescription = null, tint = DamageRed, modifier = Modifier.size(16.dp))
                            Text(
                                text = "ENTERING DUEL: ${mob.name.uppercase()}",
                                style = MaterialTheme.typography.labelMedium,
                                color = StarlightWhite,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                        LinearProgressIndicator(
                            progress = { engageProgress.coerceIn(0f, 1f) },
                            color = DamageRed,
                            trackColor = Color(0xFF3A1A26),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(6.dp)
                                .clip(RoundedCornerShape(50)),
                        )
                        Text(
                            text = "Step out of red ring to cancel",
                            style = MaterialTheme.typography.labelSmall,
                            color = MistLavender,
                        )
                    }
                }
            }
        }

        // ---- Bottom Controls: Virtual Joystick (Left) + Context Interact Button (Right) ----
        Row(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = 16.dp, vertical = 14.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.Bottom,
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                VirtualJoystick(
                    onDirectionChanged = { moveDir = it },
                    accentColor = profile.parsedSchool.primaryColor,
                    size = 132.dp,
                )
                Spacer(Modifier.height(4.dp))
                Surface(
                    shape = RoundedCornerShape(50),
                    color = ObsidianNight.copy(alpha = 0.6f),
                ) {
                    Text(
                        text = if (isMoving) "Exploring..." else "Drag to Walk",
                        style = MaterialTheme.typography.labelSmall,
                        color = MistLavender,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 2.dp),
                    )
                }
            }

            // Right-side dynamic Interact / Challenge CTA
            Box(contentAlignment = Alignment.BottomEnd) {
                val activeMonster = nearbyMonster
                val activeLandmark = nearbyLandmark
                androidx.compose.animation.AnimatedVisibility(
                    visible = activeMonster != null || activeLandmark != null,
                    enter = scaleIn(spring(dampingRatio = 0.65f)) + fadeIn(),
                    exit = scaleOut() + fadeOut(),
                ) {
                    if (activeMonster != null) {
                        Button(
                            onClick = {
                                onPositionChanged(playerX, playerY)
                                onStartStage(activeMonster.stageId)
                            },
                            shape = RoundedCornerShape(18.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = DamageRed,
                                contentColor = StarlightWhite,
                            ),
                            contentPadding = PaddingValues(horizontal = 18.dp, vertical = 12.dp),
                            modifier = Modifier
                                .height(56.dp)
                                .testTag("hub_interact_button"),
                        ) {
                            Icon(Icons.Filled.AutoAwesome, contentDescription = null, modifier = Modifier.size(20.dp))
                            Spacer(Modifier.width(8.dp))
                            Column {
                                Text(
                                    text = "Duel ${activeMonster.name}",
                                    style = MaterialTheme.typography.labelLarge,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1,
                                )
                                Text(
                                    text = activeMonster.subtitle,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = StarlightWhite.copy(alpha = 0.9f),
                                    maxLines = 1,
                                )
                            }
                        }
                    } else if (activeLandmark != null) {
                        Button(
                            onClick = {
                                onPositionChanged(playerX, playerY)
                                onOpenDestination(activeLandmark.destination)
                            },
                            shape = RoundedCornerShape(18.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = activeLandmark.color,
                                contentColor = ObsidianNight,
                            ),
                            contentPadding = PaddingValues(horizontal = 18.dp, vertical = 12.dp),
                            modifier = Modifier
                                .height(56.dp)
                                .testTag("hub_interact_button"),
                        ) {
                            Icon(activeLandmark.icon, contentDescription = null, modifier = Modifier.size(20.dp))
                            Spacer(Modifier.width(8.dp))
                            Column {
                                Text(
                                    text = activeLandmark.actionLabel,
                                    style = MaterialTheme.typography.labelLarge,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1,
                                )
                                Text(
                                    text = activeLandmark.title,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = ObsidianNight.copy(alpha = 0.85f),
                                    maxLines = 1,
                                )
                            }
                        }
                    }
                }

                // Subtle idle hint when standing in open plaza
                if (activeMonster == null && activeLandmark == null) {
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = ObsidianNight.copy(alpha = 0.68f),
                        border = BorderStroke(1.dp, ArcaneOutline.copy(alpha = 0.5f)),
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            Icon(Icons.Filled.NearMe, contentDescription = null, tint = BurnishedGold, modifier = Modifier.size(16.dp))
                            Text(
                                text = "Walk to any portal\nor tap a landmark",
                                style = MaterialTheme.typography.labelSmall,
                                color = MistLavender,
                            )
                        }
                    }
                }
            }
        }
    }

    if (showMinimapOverlay) {
        ExpandedMinimapOverlay(
            worldWidth = WORLD_WIDTH,
            worldHeight = WORLD_HEIGHT,
            playerX = playerX,
            playerY = playerY,
            facingX = facingX,
            facingY = facingY,
            landmarks = minimapLandmarks,
            monsters = minimapMonsters,
            otherPlayers = otherPlayers,
            onWalkTo = { tx, ty ->
                val cx = tx.coerceIn(WORLD_MIN_X, WORLD_MAX_X)
                val cy = ty.coerceIn(WORLD_MIN_Y, WORLD_MAX_Y)
                playerX = cx
                playerY = cy
                engagingMonsterId = null
                engageProgress = 0f
                val nearAnyMob = monsterPositions.any { (m, mx, my) -> hypot(cx - mx, cy - my) <= m.triggerRadius + 24f }
                triggerGraceRemaining = if (nearAnyMob) 0f else 0.9f
                onPositionChanged(cx, cy)
                onSyncPresence(cx, cy, facingX, facingY)
                showMinimapOverlay = false
            },
            onEnterLandmark = { landmarkId ->
                HUB_LANDMARKS.firstOrNull { it.id == landmarkId }?.let { lm ->
                    val ty = (lm.y + 42f).coerceIn(WORLD_MIN_Y, WORLD_MAX_Y)
                    onPositionChanged(lm.x, ty)
                    onSyncPresence(lm.x, ty, facingX, facingY)
                    showMinimapOverlay = false
                    onOpenDestination(lm.destination)
                }
            },
            onChallengeMonster = { stageId ->
                if (!battleLaunched) {
                    battleLaunched = true
                    onPositionChanged(playerX, playerY)
                    showMinimapOverlay = false
                    onStartStage(stageId)
                }
            },
            onDismiss = { showMinimapOverlay = false },
        )
    }
}

private fun DrawScope.drawFloatingCitadelWorld(
    worldToScreenX: (Float) -> Float,
    worldToScreenY: (Float) -> Float,
    landmarks: List<HubLandmark>,
    nearbyLandmarkId: String?,
    monsters: List<Triple<RoamingMonster, Float, Float>>,
    playerX: Float,
    playerY: Float,
    engagingMonsterId: String?,
    engageProgress: Float,
    autoEngageEnabled: Boolean,
    inGracePeriod: Boolean,
    motes: List<AmbientMote>,
    simTime: Float,
    pulse: Float,
    nightGlowBoost: Float,
    school: School,
) {
    val cx = worldToScreenX(800f)
    val cy = worldToScreenY(620f)

    // Outer floating island plateau shadow / underside depth rim
    drawOval(
        color = Color(0xFF0A0812).copy(alpha = 0.72f),
        topLeft = Offset(worldToScreenX(80f), worldToScreenY(110f) + 28f),
        size = Size(1440f, 1020f * DEPTH_SQUASH),
    )
    drawOval(
        brush = Brush.radialGradient(
            colors = listOf(Color(0xFF282144), Color(0xFF1A162D), Color(0xFF12101F)),
            center = Offset(cx, cy),
            radius = 740f,
        ),
        topLeft = Offset(worldToScreenX(80f), worldToScreenY(110f)),
        size = Size(1440f, 1020f * DEPTH_SQUASH),
    )
    drawOval(
        color = BurnishedGold.copy(alpha = 0.35f),
        topLeft = Offset(worldToScreenX(80f), worldToScreenY(110f)),
        size = Size(1440f, 1020f * DEPTH_SQUASH),
        style = Stroke(width = 4f),
    )

    // Paved stone causeways connecting Central Plaza to every Landmark
    landmarks.forEach { lm ->
        val lx = worldToScreenX(lm.x)
        val ly = worldToScreenY(lm.y)
        drawLine(
            color = Color(0xFF39325A).copy(alpha = 0.85f),
            start = Offset(cx, cy),
            end = Offset(lx, ly),
            strokeWidth = 64f,
            cap = StrokeCap.Round,
        )
        drawLine(
            color = lm.color.copy(alpha = 0.22f + pulse * 0.14f),
            start = Offset(cx, cy),
            end = Offset(lx, ly),
            strokeWidth = 6f,
            cap = StrokeCap.Round,
        )
    }

    // Subtle stone grid flagstones across the island
    for (gx in 220..1380 step 116) {
        for (gy in 220..1020 step 116) {
            val dx = (gx - 800f) / 680f
            val dy = (gy - 620f) / 470f
            if (dx * dx + dy * dy < 0.86f) {
                val sx = worldToScreenX(gx.toFloat())
                val sy = worldToScreenY(gy.toFloat())
                drawRoundRect(
                    color = Color(0xFF423A65).copy(alpha = 0.22f),
                    topLeft = Offset(sx - 24f, sy - 18f),
                    size = Size(48f, 36f),
                    cornerRadius = CornerRadius(8f, 8f),
                    style = Stroke(width = 1.5f),
                )
            }
        }
    }

    // Central 7-School Compass Rose Plaza
    val plazaRx = 185f
    val plazaRy = 185f * DEPTH_SQUASH
    drawOval(
        brush = Brush.radialGradient(
            colors = listOf(school.primaryColor.copy(alpha = 0.24f), Color(0xFF2B2448), Color(0xFF1D1833)),
            center = Offset(cx, cy),
            radius = plazaRx,
        ),
        topLeft = Offset(cx - plazaRx, cy - plazaRy),
        size = Size(plazaRx * 2f, plazaRy * 2f),
    )
    drawOval(
        color = BurnishedGold.copy(alpha = 0.65f),
        topLeft = Offset(cx - plazaRx, cy - plazaRy),
        size = Size(plazaRx * 2f, plazaRy * 2f),
        style = Stroke(width = 3f),
    )
    drawOval(
        color = BurnishedGold.copy(alpha = 0.35f),
        topLeft = Offset(cx - plazaRx * 0.72f, cy - plazaRy * 0.72f),
        size = Size(plazaRx * 1.44f, plazaRy * 1.44f),
        style = Stroke(width = 2f),
    )

    // 7 school runes inlaid evenly around the central ring
    School.entries.forEachIndexed { idx, s ->
        val angle = (idx * (2 * PI / School.entries.size) + simTime * 0.08).toFloat()
        val rx = cx + cos(angle) * plazaRx * 0.86f
        val ry = cy + sin(angle) * plazaRy * 0.86f
        drawCircle(
            color = s.primaryColor.copy(alpha = 0.72f),
            radius = 8f + pulse * 2f,
            center = Offset(rx, ry),
        )
    }

    // Portal / District ground rings (squashed for 2.5D perspective!)
    landmarks.forEach { lm ->
        val lx = worldToScreenX(lm.x)
        val ly = worldToScreenY(lm.y)
        val isNear = lm.id == nearbyLandmarkId
        val rad = lm.triggerRadius
        val ry = rad * DEPTH_SQUASH
        val ringAlpha = (if (isNear) 0.42f + pulse * 0.25f else 0.16f + pulse * 0.12f) + nightGlowBoost * 0.18f

        drawOval(
            brush = Brush.radialGradient(
                colors = listOf(lm.color.copy(alpha = ringAlpha.coerceAtMost(0.88f)), Color.Transparent),
                center = Offset(lx, ly),
                radius = rad * (1f + nightGlowBoost * 0.2f),
            ),
            topLeft = Offset(lx - rad * (1f + nightGlowBoost * 0.2f), ly - ry * (1f + nightGlowBoost * 0.2f)),
            size = Size(rad * 2f * (1f + nightGlowBoost * 0.2f), ry * 2f * (1f + nightGlowBoost * 0.2f)),
        )
        drawOval(
            color = lm.color.copy(alpha = if (isNear) 0.95f else (0.58f + nightGlowBoost * 0.24f).coerceAtMost(0.95f)),
            topLeft = Offset(lx - rad * 0.72f, ly - ry * 0.72f),
            size = Size(rad * 1.44f, ry * 1.44f),
            style = Stroke(width = if (isNear) 4.5f else 2.5f),
        )
        drawOval(
            color = StarlightWhite.copy(alpha = if (isNear) 0.7f else 0.28f + nightGlowBoost * 0.22f),
            topLeft = Offset(lx - rad * 0.5f, ly - ry * 0.5f),
            size = Size(rad, ry),
            style = Stroke(width = 1.5f),
        )
    }

    // Dynamic wizard lantern halo on the stone floor during Dusk & Night
    if (nightGlowBoost > 0.08f) {
        val px = worldToScreenX(playerX)
        val py = worldToScreenY(playerY)
        val lanternR = 130f + nightGlowBoost * 75f
        drawOval(
            brush = Brush.radialGradient(
                colors = listOf(
                    school.primaryColor.copy(alpha = 0.28f * nightGlowBoost),
                    BurnishedGold.copy(alpha = 0.14f * nightGlowBoost),
                    Color.Transparent,
                ),
                center = Offset(px, py),
                radius = lanternR,
            ),
            topLeft = Offset(px - lanternR, py - lanternR * DEPTH_SQUASH),
            size = Size(lanternR * 2f, lanternR * 2f * DEPTH_SQUASH),
        )
    }

    // Roaming Monster Battle Trigger Zones (2.5D threat perimeters & aggro lock-on arc)
    monsters.forEach { (m, mx, my) ->
        val sx = worldToScreenX(mx)
        val sy = worldToScreenY(my)
        val rad = m.triggerRadius
        val ry = rad * DEPTH_SQUASH
        val isEngaging = engagingMonsterId == m.id
        val baseColor = if (autoEngageEnabled && !inGracePeriod) DamageRed else MistLavender

        val fillAlpha = when {
            isEngaging -> 0.28f + engageProgress * 0.26f
            autoEngageEnabled && !inGracePeriod -> 0.14f + pulse * 0.08f
            else -> 0.06f
        }
        drawOval(
            brush = Brush.radialGradient(
                colors = listOf(baseColor.copy(alpha = fillAlpha), baseColor.copy(alpha = fillAlpha * 0.45f), Color.Transparent),
                center = Offset(sx, sy),
                radius = rad,
            ),
            topLeft = Offset(sx - rad, sy - ry),
            size = Size(rad * 2f, ry * 2f),
        )
        drawOval(
            color = baseColor.copy(alpha = if (isEngaging) 0.95f else if (autoEngageEnabled && !inGracePeriod) 0.65f else 0.30f),
            topLeft = Offset(sx - rad, sy - ry),
            size = Size(rad * 2f, ry * 2f),
            style = Stroke(
                width = if (isEngaging) 3.5f else 2.2f,
                pathEffect = PathEffect.dashPathEffect(floatArrayOf(18f, 12f), phase = -simTime * 34f),
            ),
        )
        if (isEngaging && engageProgress > 0f) {
            drawArc(
                color = BurnishedGold,
                startAngle = -90f,
                sweepAngle = 360f * engageProgress.coerceIn(0f, 1f),
                useCenter = false,
                topLeft = Offset(sx - rad, sy - ry),
                size = Size(rad * 2f, ry * 2f),
                style = Stroke(width = 5f, cap = StrokeCap.Round),
            )
            // Aggro tether beam linking monster to player
            drawLine(
                color = DamageRed.copy(alpha = 0.65f + engageProgress * 0.35f),
                start = Offset(sx, sy - 20f),
                end = Offset(worldToScreenX(playerX), worldToScreenY(playerY) - 18f),
                strokeWidth = 3f + engageProgress * 3f,
                cap = StrokeCap.Round,
                pathEffect = PathEffect.dashPathEffect(floatArrayOf(14f, 8f), phase = -simTime * 90f),
            )
        }
    }

    // Floating ambient arcane motes
    motes.forEach { mote ->
        val mx = mote.baseX + sin(simTime * mote.speed + mote.phase) * mote.drift
        val my = mote.baseY + cos(simTime * mote.speed * 0.8f + mote.phase) * mote.drift
        val sx = worldToScreenX(mx)
        val sy = worldToScreenY(my)
        val alpha = 0.25f + 0.45f * ((sin(simTime * 2f + mote.phase) + 1f) * 0.5f)
        drawCircle(
            color = (if (mote.isGold) BurnishedGold else AstralCyan).copy(alpha = alpha),
            radius = mote.radius,
            center = Offset(sx, sy),
        )
    }
}

@Composable
private fun LandmarkMarkerOverlay(
    landmark: HubLandmark,
    subtitle: String,
    isNear: Boolean,
    isLocked: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .width(128.dp)
            .clickable(onClick = onClick)
            .testTag("hub_landmark_${landmark.id}"),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Surface(
            shape = CircleShape,
            color = if (isNear) landmark.color else ObsidianNight.copy(alpha = 0.84f),
            border = BorderStroke(
                width = if (isNear) 2.5.dp else 1.5.dp,
                color = landmark.color,
            ),
            tonalElevation = if (isNear) 10.dp else 2.dp,
            modifier = Modifier.size(54.dp),
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    imageVector = if (isLocked) Icons.Filled.Lock else landmark.icon,
                    contentDescription = landmark.title,
                    tint = if (isNear) ObsidianNight else landmark.color,
                    modifier = Modifier.size(26.dp),
                )
            }
        }
        Spacer(Modifier.height(4.dp))
        Surface(
            shape = RoundedCornerShape(10.dp),
            color = ObsidianNight.copy(alpha = if (isNear) 0.92f else 0.78f),
            border = BorderStroke(1.dp, landmark.color.copy(alpha = if (isNear) 0.95f else 0.45f)),
        ) {
            Column(
                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Text(
                    text = landmark.title,
                    style = MaterialTheme.typography.labelSmall,
                    color = if (isNear) landmark.color else StarlightWhite,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    textAlign = TextAlign.Center,
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.labelSmall,
                    color = MistLavender,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    textAlign = TextAlign.Center,
                )
            }
        }
    }
}

@Composable
private fun RoamingMonsterSprite(
    monster: RoamingMonster,
    isNear: Boolean,
    engageProgress: Float,
    bobPx: Float,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val isEngaging = engageProgress > 0.02f
    Column(
        modifier = modifier
            .width(88.dp)
            .clickable(onClick = onClick)
            .testTag("hub_monster_${monster.id}"),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Surface(
            shape = RoundedCornerShape(50),
            color = if (isEngaging) DamageRed else ObsidianNight.copy(alpha = 0.85f),
            border = BorderStroke(1.dp, if (isNear || isEngaging) DamageRed else monster.accentColor.copy(alpha = 0.7f)),
        ) {
            Text(
                text = when {
                    isEngaging -> "BATTLE ${(engageProgress * 100).roundToInt()}%"
                    isNear -> "DUEL!"
                    else -> monster.name.substringBefore(" ")
                },
                style = MaterialTheme.typography.labelSmall,
                color = if (isEngaging) StarlightWhite else if (isNear) DamageRed else StarlightWhite,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
                modifier = Modifier.padding(horizontal = 6.dp, vertical = 1.dp),
            )
        }
        Spacer(Modifier.height(2.dp))
        Box(
            modifier = Modifier
                .offset { IntOffset(0, bobPx.roundToInt()) }
                .size(62.dp)
                .clip(CircleShape)
                .background(ObsidianNight.copy(alpha = 0.52f))
                .border(
                    width = if (isNear || isEngaging) 2.5.dp else 1.5.dp,
                    color = if (isEngaging) BurnishedGold else if (isNear) DamageRed else monster.accentColor,
                    shape = CircleShape,
                ),
            contentAlignment = Alignment.Center,
        ) {
            AnimatedSpriteView(
                assetGifPath = monster.gifAsset,
                fallbackRes = monster.portraitRes,
                contentDescription = monster.name,
                modifier = Modifier.fillMaxSize(),
            )
        }
        // Ground contact shadow
        Box(
            modifier = Modifier
                .size(width = 46.dp, height = 10.dp)
                .clip(CircleShape)
                .background(Color.Black.copy(alpha = 0.45f)),
        )
    }
}

@Composable
private fun PlayerWizardAvatar(
    name: String,
    school: School,
    bobPx: Float,
    facingX: Float,
    isMoving: Boolean,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier.width(96.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Surface(
            shape = RoundedCornerShape(50),
            color = ObsidianNight.copy(alpha = 0.8f),
            border = BorderStroke(1.dp, school.primaryColor.copy(alpha = 0.8f)),
        ) {
            Text(
                text = name,
                style = MaterialTheme.typography.labelSmall,
                color = StarlightWhite,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier
                    .widthIn(max = 88.dp)
                    .padding(horizontal = 7.dp, vertical = 1.dp),
            )
        }
        Spacer(Modifier.height(2.dp))
        Canvas(
            modifier = Modifier
                .size(58.dp)
                .offset { IntOffset(0, bobPx.roundToInt()) },
        ) {
            val w = size.width
            val h = size.height
            val cx = w / 2f
            val dirSign = if (facingX < -0.15f) -1f else 1f

            // Flowing school cloak / robe
            val robePath = Path().apply {
                moveTo(cx - 10f, h * 0.42f)
                lineTo(cx + 10f, h * 0.42f)
                lineTo(cx + 18f - if (isMoving) facingX * 6f else 0f, h * 0.90f)
                lineTo(cx - 18f - if (isMoving) facingX * 6f else 0f, h * 0.90f)
                close()
            }
            drawPath(robePath, color = school.containerColor)
            drawPath(robePath, color = school.primaryColor, style = Stroke(width = 2.5f))

            // Gold tunic trim
            drawLine(
                color = BurnishedGold,
                start = Offset(cx, h * 0.44f),
                end = Offset(cx, h * 0.88f),
                strokeWidth = 3f,
            )

            // Face / head
            drawCircle(
                color = Color(0xFFF3D7BE),
                radius = 10f,
                center = Offset(cx, h * 0.36f),
            )
            // Eyes looking in facing direction
            drawCircle(ObsidianNight, radius = 1.8f, center = Offset(cx + dirSign * 2f - 2.5f, h * 0.35f))
            drawCircle(ObsidianNight, radius = 1.8f, center = Offset(cx + dirSign * 2f + 2.5f, h * 0.35f))

            // Wizard Hat brim & pointed cone
            drawOval(
                color = school.containerColor,
                topLeft = Offset(cx - 18f, h * 0.23f),
                size = Size(36f, 10f),
            )
            drawOval(
                color = school.primaryColor,
                topLeft = Offset(cx - 18f, h * 0.23f),
                size = Size(36f, 10f),
                style = Stroke(width = 2f),
            )
            val hatCone = Path().apply {
                moveTo(cx - 12f, h * 0.27f)
                lineTo(cx + 12f, h * 0.27f)
                lineTo(cx - dirSign * 3f, h * 0.02f)
                close()
            }
            drawPath(hatCone, color = school.containerColor)
            drawPath(hatCone, color = BurnishedGold, style = Stroke(width = 2f))

            // Staff / Wand with glowing school orb
            val staffX = cx + dirSign * 17f
            drawLine(
                color = Color(0xFF8D6E63),
                start = Offset(staffX, h * 0.86f),
                end = Offset(staffX + dirSign * 4f, h * 0.26f),
                strokeWidth = 4f,
                cap = StrokeCap.Round,
            )
            drawCircle(
                color = school.glowColor.copy(alpha = 0.55f),
                radius = if (isMoving) 10f else 8f,
                center = Offset(staffX + dirSign * 4f, h * 0.24f),
            )
            drawCircle(
                color = StarlightWhite,
                radius = 4f,
                center = Offset(staffX + dirSign * 4f, h * 0.24f),
            )
        }
        // Ground contact shadow
        Box(
            modifier = Modifier
                .size(width = 38.dp, height = 10.dp)
                .clip(CircleShape)
                .background(Color.Black.copy(alpha = 0.5f)),
        )
    }
}

@Composable
private fun OtherPlayerAvatar(
    player: HubPlayerPresence,
    bobPx: Float,
    modifier: Modifier = Modifier,
) {
    val schoolColor = player.parsedSchool.primaryColor
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = modifier.width(84.dp),
    ) {
        Surface(
            shape = RoundedCornerShape(8.dp),
            color = ObsidianNight.copy(alpha = 0.82f),
            border = BorderStroke(1.dp, OtherPlayerBeaconColor.copy(alpha = 0.75f)),
        ) {
            Text(
                text = player.wizardName,
                style = MaterialTheme.typography.labelSmall,
                color = StarlightWhite,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
            )
        }
        Spacer(Modifier.height(3.dp))
        Canvas(
            modifier = Modifier
                .size(width = 40.dp, height = 46.dp)
                .offset { IntOffset(0, bobPx.roundToInt()) },
        ) {
            val w = size.width
            val h = size.height
            // Cloak body
            val robe = Path().apply {
                moveTo(w * 0.5f, h * 0.28f)
                lineTo(w * 0.84f, h * 0.90f)
                lineTo(w * 0.16f, h * 0.90f)
                close()
            }
            drawPath(robe, color = schoolColor.copy(alpha = 0.92f))
            drawPath(robe, color = OtherPlayerBeaconColor.copy(alpha = 0.8f), style = Stroke(width = 2.2f))
            // Hood / head
            drawCircle(
                color = Color(0xFFF5E6D3),
                radius = w * 0.16f,
                center = Offset(w * 0.5f, h * 0.26f),
            )
            // Wizard hat
            val hat = Path().apply {
                moveTo(w * 0.5f, h * 0.02f)
                lineTo(w * 0.76f, h * 0.22f)
                lineTo(w * 0.24f, h * 0.22f)
                close()
            }
            drawPath(hat, color = schoolColor)
            drawLine(
                color = OtherPlayerBeaconColor,
                start = Offset(w * 0.22f, h * 0.22f),
                end = Offset(w * 0.78f, h * 0.22f),
                strokeWidth = 3f,
                cap = StrokeCap.Round,
            )
        }
        Box(
            modifier = Modifier
                .size(width = 28.dp, height = 7.dp)
                .clip(CircleShape)
                .background(OtherPlayerBeaconColor.copy(alpha = 0.35f)),
        )
    }
}
