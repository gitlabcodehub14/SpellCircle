package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Cloud
import androidx.compose.material.icons.filled.NightsStay
import androidx.compose.material.icons.filled.WaterDrop
import androidx.compose.material.icons.filled.WbSunny
import androidx.compose.material.icons.filled.WbTwilight
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.ui.theme.ArcaneOutline
import com.example.ui.theme.AstralCyan
import com.example.ui.theme.BurnishedGold
import com.example.ui.theme.ElevatedPlum
import com.example.ui.theme.MistLavender
import com.example.ui.theme.ObsidianNight
import com.example.ui.theme.StarlightWhite
import com.example.ui.theme.TwilightSurface
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

enum class TimeOfDayPhase(
    val label: String,
    val centerProgress: Float,
    val icon: ImageVector,
    val accentColor: Color,
) {
    DAWN("Dawn", 0.08f, Icons.Filled.WbTwilight, Color(0xFFFFB074)),
    DAY("Day", 0.36f, Icons.Filled.WbSunny, Color(0xFFFFE082)),
    DUSK("Dusk", 0.66f, Icons.Filled.WbTwilight, Color(0xFFDF8BFF)),
    NIGHT("Night", 0.90f, Icons.Filled.NightsStay, AstralCyan),
}

enum class HubWeather(
    val label: String,
    val icon: ImageVector,
    val accentColor: Color,
) {
    CLEAR("Clear", Icons.Filled.WbSunny, BurnishedGold),
    RAIN("Rain", Icons.Filled.WaterDrop, Color(0xFF64B5F6)),
    MAGICAL_FOG("Fog", Icons.Filled.Cloud, Color(0xFFB388FF)),
    STARFALL("Starfall", Icons.Filled.AutoAwesome, AstralCyan),
}

@Immutable
data class HubAtmosphereSnapshot(
    val phase: TimeOfDayPhase,
    val skyTop: Color,
    val skyBottom: Color,
    val ambientOverlay: Color,
    val starAlpha: Float,
    val nightGlowBoost: Float,
    val celestialProgress: Float, // 0..1 across sky arc
    val isDaytimeBody: Boolean,
)

/**
 * Computes smoothly blended sky/ambient lighting across the full 0..1 day/night cycle:
 * 0.00..0.20 Dawn, 0.20..0.52 Day, 0.52..0.76 Dusk, 0.76..1.00 Night.
 */
fun computeAtmosphere(rawProgress: Float): HubAtmosphereSnapshot {
    val p = ((rawProgress % 1f) + 1f) % 1f

    val dawnTop = Color(0xFF42275A)
    val dawnBot = Color(0xFFE08B63)
    val dawnOverlay = Color(0xFFFFB380).copy(alpha = 0.14f)

    val dayTop = Color(0xFF28558A)
    val dayBot = Color(0xFF6FA8D6)
    val dayOverlay = Color(0xFFFFF4DC).copy(alpha = 0.08f)

    val duskTop = Color(0xFF2E1A4D)
    val duskBot = Color(0xFFB45B7A)
    val duskOverlay = Color(0xFFA052D6).copy(alpha = 0.17f)

    val nightTop = Color(0xFF0A0918)
    val nightBot = Color(0xFF1D1838)
    val nightOverlay = Color(0xFF0B0A1F).copy(alpha = 0.42f)

    val (phase, skyTop, skyBot, overlay, starAlpha, glowBoost) = when {
        p < 0.20f -> {
            val t = p / 0.20f
            AtmosphereTuple(
                TimeOfDayPhase.DAWN,
                lerp(nightTop, dawnTop, t),
                lerp(nightBot, dawnBot, t),
                lerp(nightOverlay, dawnOverlay, t),
                (1f - t) * 0.55f,
                1f - t * 0.45f,
            )
        }
        p < 0.34f -> {
            val t = (p - 0.20f) / 0.14f
            AtmosphereTuple(
                TimeOfDayPhase.DAY,
                lerp(dawnTop, dayTop, t),
                lerp(dawnBot, dayBot, t),
                lerp(dawnOverlay, dayOverlay, t),
                0f,
                (1f - t) * 0.35f,
            )
        }
        p < 0.52f -> {
            AtmosphereTuple(
                TimeOfDayPhase.DAY,
                dayTop,
                dayBot,
                dayOverlay,
                0f,
                0f,
            )
        }
        p < 0.72f -> {
            val t = (p - 0.52f) / 0.20f
            AtmosphereTuple(
                TimeOfDayPhase.DUSK,
                lerp(dayTop, duskTop, t),
                lerp(dayBot, duskBot, t),
                lerp(dayOverlay, duskOverlay, t),
                t * 0.55f,
                t * 0.65f,
            )
        }
        p < 0.86f -> {
            val t = (p - 0.72f) / 0.14f
            AtmosphereTuple(
                TimeOfDayPhase.NIGHT,
                lerp(duskTop, nightTop, t),
                lerp(duskBot, nightBot, t),
                lerp(duskOverlay, nightOverlay, t),
                0.55f + t * 0.45f,
                0.65f + t * 0.35f,
            )
        }
        else -> {
            AtmosphereTuple(
                TimeOfDayPhase.NIGHT,
                nightTop,
                nightBot,
                nightOverlay,
                1f,
                1f,
            )
        }
    }

    val isDaytimeBody = p in 0.14f..0.64f
    val bodyProgress = if (isDaytimeBody) {
        ((p - 0.14f) / 0.50f).coerceIn(0f, 1f)
    } else {
        val shifted = if (p < 0.14f) p + 0.36f else p - 0.64f
        (shifted / 0.50f).coerceIn(0f, 1f)
    }

    return HubAtmosphereSnapshot(
        phase = phase,
        skyTop = skyTop,
        skyBottom = skyBot,
        ambientOverlay = overlay,
        starAlpha = starAlpha.coerceIn(0f, 1f),
        nightGlowBoost = glowBoost.coerceIn(0f, 1f),
        celestialProgress = bodyProgress,
        isDaytimeBody = isDaytimeBody,
    )
}

private data class AtmosphereTuple(
    val phase: TimeOfDayPhase,
    val skyTop: Color,
    val skyBottom: Color,
    val ambientOverlay: Color,
    val starAlpha: Float,
    val glowBoost: Float,
)

private data class SkyStar(
    val nx: Float,
    val ny: Float,
    val radius: Float,
    val phase: Float,
)

private data class RainDropSeed(
    val nx: Float,
    val speed: Float,
    val offset: Float,
    val length: Float,
)

private data class RippleSeed(
    val nx: Float,
    val ny: Float,
    val period: Float,
    val offset: Float,
)

private data class FogBankSeed(
    val baseNx: Float,
    val ny: Float,
    val rx: Float,
    val ry: Float,
    val speed: Float,
    val isCyan: Boolean,
)

private data class WispSeed(
    val baseNx: Float,
    val baseNy: Float,
    val drift: Float,
    val speed: Float,
    val phase: Float,
    val isGold: Boolean,
)

private data class MeteorSeed(
    val startNx: Float,
    val startNy: Float,
    val period: Float,
    val offset: Float,
)

/**
 * Sky layer rendered behind the floating citadel: dynamic day/night sky gradient,
 * orbital sun/moon body with soft halo, and twinkling starfield.
 */
@Composable
fun HubSkyBackdrop(
    atmosphere: HubAtmosphereSnapshot,
    simTime: Float,
    modifier: Modifier = Modifier,
) {
    val stars = remember {
        List(58) { i ->
            SkyStar(
                nx = ((i * 73 + 19) % 100) / 100f,
                ny = ((i * 41 + 7) % 62) / 100f,
                radius = 1.2f + (i % 3) * 0.9f,
                phase = i * 1.13f,
            )
        }
    }

    Canvas(modifier = modifier.fillMaxSize()) {
        drawRect(
            brush = Brush.verticalGradient(
                colors = listOf(atmosphere.skyTop, atmosphere.skyBottom),
            ),
        )

        // Subtle glowing sun or moon gliding along an upper arc
        val arcAngle = PI.toFloat() * (1f - atmosphere.celestialProgress)
        val cx = size.width * 0.5f + cos(arcAngle) * size.width * 0.36f
        val cy = size.height * 0.28f - sin(arcAngle) * size.height * 0.16f
        val bodyColor = if (atmosphere.isDaytimeBody) Color(0xFFFFF0B8) else Color(0xFFD6E6FF)
        val haloColor = if (atmosphere.isDaytimeBody) Color(0xFFFFB74D) else AstralCyan
        val bodyRadius = if (atmosphere.isDaytimeBody) 26f else 21f

        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(haloColor.copy(alpha = 0.42f), haloColor.copy(alpha = 0.12f), Color.Transparent),
                center = Offset(cx, cy),
                radius = bodyRadius * 4.2f,
            ),
            radius = bodyRadius * 4.2f,
            center = Offset(cx, cy),
        )
        drawCircle(
            color = bodyColor.copy(alpha = 0.92f),
            radius = bodyRadius,
            center = Offset(cx, cy),
        )
        if (!atmosphere.isDaytimeBody) {
            // Crescent moon shadow cut
            drawCircle(
                color = lerp(atmosphere.skyTop, atmosphere.skyBottom, 0.35f),
                radius = bodyRadius * 0.86f,
                center = Offset(cx + bodyRadius * 0.42f, cy - bodyRadius * 0.24f),
            )
        }

        // Twinkling starfield fading in at dusk & night
        if (atmosphere.starAlpha > 0.02f) {
            stars.forEach { s ->
                val twinkle = 0.45f + 0.55f * ((sin(simTime * 2.2f + s.phase) + 1f) * 0.5f)
                drawCircle(
                    color = StarlightWhite.copy(alpha = atmosphere.starAlpha * twinkle),
                    radius = s.radius,
                    center = Offset(s.nx * size.width, s.ny * size.height),
                )
            }
        }
    }
}

/**
 * Foreground ambient lighting & weather layer drawn over the 2.5D plaza (below HUD):
 * - Smooth day/night ambient tint
 * - Rain streaks, ground splash ripples & occasional soft distant lightning
 * - Drifting magical fog banks & glowing arcane spore wisps
 * - Diagonal Starfall meteors
 */
@Composable
fun HubWeatherOverlay(
    atmosphere: HubAtmosphereSnapshot,
    weather: HubWeather,
    simTime: Float,
    modifier: Modifier = Modifier,
) {
    val rainDrops = remember {
        List(72) { i ->
            RainDropSeed(
                nx = ((i * 37 + 11) % 100) / 100f,
                speed = 0.85f + (i % 5) * 0.16f,
                offset = (i * 0.17f) % 1f,
                length = 22f + (i % 4) * 9f,
            )
        }
    }
    val ripples = remember {
        List(14) { i ->
            RippleSeed(
                nx = 0.12f + ((i * 53 + 7) % 76) / 100f,
                ny = 0.22f + ((i * 31 + 13) % 62) / 100f,
                period = 1.4f + (i % 4) * 0.35f,
                offset = i * 0.41f,
            )
        }
    }
    val fogBanks = remember {
        List(7) { i ->
            FogBankSeed(
                baseNx = (i * 0.19f) % 1.2f - 0.1f,
                ny = 0.18f + (i % 4) * 0.20f,
                rx = 0.26f + (i % 3) * 0.08f,
                ry = 0.13f + (i % 2) * 0.05f,
                speed = 0.025f + (i % 3) * 0.012f,
                isCyan = i % 2 == 0,
            )
        }
    }
    val wisps = remember {
        List(22) { i ->
            WispSeed(
                baseNx = ((i * 43 + 17) % 94 + 3) / 100f,
                baseNy = ((i * 29 + 19) % 80 + 10) / 100f,
                drift = 28f + (i % 4) * 14f,
                speed = 0.45f + (i % 5) * 0.15f,
                phase = i * 0.9f,
                isGold = i % 3 == 0,
            )
        }
    }
    val meteors = remember {
        List(5) { i ->
            MeteorSeed(
                startNx = 0.15f + i * 0.20f,
                startNy = 0.04f + (i % 3) * 0.10f,
                period = 4.6f + i * 0.9f,
                offset = i * 1.3f,
            )
        }
    }

    Canvas(modifier = modifier.fillMaxSize()) {
        // Day/night color grading veil
        drawRect(color = atmosphere.ambientOverlay)

        when (weather) {
            HubWeather.CLEAR -> Unit

            HubWeather.RAIN -> {
                // Cool storm mist veil
                drawRect(color = Color(0xFF1A2842).copy(alpha = 0.22f))

                // Occasional gentle distant lightning shimmer (~every 11s)
                val boltPhase = simTime % 11.5f
                if (boltPhase < 0.16f || (boltPhase in 0.24f..0.32f)) {
                    val flashAlpha = if (boltPhase < 0.16f) 0.18f else 0.11f
                    drawRect(color = Color(0xFFE3F2FD).copy(alpha = flashAlpha))
                }

                // Expanding raindrop splash ripples
                ripples.forEach { rp ->
                    val t = ((simTime + rp.offset) % rp.period) / rp.period
                    val rx = rp.nx * size.width
                    val ry = rp.ny * size.height
                    val radius = 5f + t * 20f
                    drawOval(
                        color = Color(0xFF90CAF9).copy(alpha = (1f - t) * 0.34f),
                        topLeft = Offset(rx - radius, ry - radius * 0.6f),
                        size = Size(radius * 2f, radius * 1.2f),
                        style = Stroke(width = 1.4f),
                    )
                }

                // Angled streaking raindrops
                rainDrops.forEach { drop ->
                    val yProg = ((simTime * drop.speed + drop.offset) % 1.15f) - 0.10f
                    val x = ((drop.nx - yProg * 0.16f) + 1.2f) % 1.05f * size.width
                    val y = yProg * size.height
                    drawLine(
                        color = Color(0xFFBBDEFB).copy(alpha = 0.40f),
                        start = Offset(x, y),
                        end = Offset(x - drop.length * 0.26f, y + drop.length),
                        strokeWidth = 1.7f,
                        cap = StrokeCap.Round,
                    )
                }
            }

            HubWeather.MAGICAL_FOG -> {
                // Soft mystic atmospheric haze
                drawRect(color = Color(0xFF281C44).copy(alpha = 0.16f))

                // Drifting luminous lavender & astral fog clouds
                fogBanks.forEach { bank ->
                    val prog = ((bank.baseNx + simTime * bank.speed) % 1.35f) - 0.20f
                    val cx = prog * size.width
                    val cy = bank.ny * size.height
                    val rx = bank.rx * size.width
                    val ry = bank.ry * size.height
                    val tint = if (bank.isCyan) AstralCyan else Color(0xFFC084FC)
                    drawOval(
                        brush = Brush.radialGradient(
                            colors = listOf(tint.copy(alpha = 0.20f), tint.copy(alpha = 0.08f), Color.Transparent),
                            center = Offset(cx, cy),
                            radius = rx,
                        ),
                        topLeft = Offset(cx - rx, cy - ry),
                        size = Size(rx * 2f, ry * 2f),
                    )
                }

                // Floating magical firefly wisps
                wisps.forEach { w ->
                    val x = w.baseNx * size.width + sin(simTime * w.speed + w.phase) * w.drift
                    val y = w.baseNy * size.height + cos(simTime * w.speed * 0.85f + w.phase) * (w.drift * 0.65f)
                    val pulse = 0.35f + 0.65f * ((sin(simTime * 2.4f + w.phase) + 1f) * 0.5f)
                    val c = if (w.isGold) BurnishedGold else AstralCyan
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(c.copy(alpha = 0.48f * pulse), Color.Transparent),
                            center = Offset(x, y),
                            radius = 16f,
                        ),
                        radius = 16f,
                        center = Offset(x, y),
                    )
                    drawCircle(color = StarlightWhite.copy(alpha = 0.85f * pulse), radius = 2.6f, center = Offset(x, y))
                }
            }

            HubWeather.STARFALL -> {
                // Cool cosmic tint so meteors shine vividly
                drawRect(color = Color(0xFF0E1230).copy(alpha = 0.14f))

                // Soft shimmering stardust specks
                wisps.forEach { w ->
                    val x = w.baseNx * size.width
                    val y = ((w.baseNy + simTime * w.speed * 0.08f) % 1f) * size.height
                    val twinkle = 0.3f + 0.7f * ((sin(simTime * 3.1f + w.phase) + 1f) * 0.5f)
                    drawCircle(
                        color = (if (w.isGold) BurnishedGold else AstralCyan).copy(alpha = twinkle * 0.7f),
                        radius = 2.2f,
                        center = Offset(x, y),
                    )
                }

                // Diagonal shooting stars with glowing tails
                meteors.forEach { m ->
                    val local = ((simTime + m.offset) % m.period)
                    if (local < 1.15f) {
                        val t = local / 1.15f
                        val hx = (m.startNx + t * 0.46f) * size.width
                        val hy = (m.startNy + t * 0.38f) * size.height
                        val fade = if (t < 0.15f) t / 0.15f else (1f - t).coerceAtLeast(0f)
                        drawLine(
                            brush = Brush.linearGradient(
                                colors = listOf(Color.Transparent, AstralCyan.copy(alpha = 0.65f * fade), StarlightWhite.copy(alpha = fade)),
                                start = Offset(hx - 110f, hy - 86f),
                                end = Offset(hx, hy),
                            ),
                            start = Offset(hx - 110f, hy - 86f),
                            end = Offset(hx, hy),
                            strokeWidth = 3f,
                            cap = StrokeCap.Round,
                        )
                        drawCircle(
                            color = StarlightWhite.copy(alpha = fade),
                            radius = 3.8f,
                            center = Offset(hx, hy),
                        )
                    }
                }
            }
        }
    }
}

/**
 * Compact HUD chip showing the active time of day & weather.
 * Tapping opens [HubAtmosphereDialog] for instant manual control.
 */
@Composable
fun HubAtmospherePill(
    phase: TimeOfDayPhase,
    weather: HubWeather,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        shape = RoundedCornerShape(50),
        color = ObsidianNight.copy(alpha = 0.84f),
        border = BorderStroke(1.dp, phase.accentColor.copy(alpha = 0.65f)),
        modifier = modifier
            .height(48.dp)
            .clickable(onClick = onClick)
            .testTag("hub_atmosphere_pill"),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(5.dp),
        ) {
            Icon(
                imageVector = phase.icon,
                contentDescription = "Time of day: ${phase.label}",
                tint = phase.accentColor,
                modifier = Modifier.size(14.dp),
            )
            Text(
                text = phase.label,
                style = MaterialTheme.typography.labelSmall,
                color = StarlightWhite,
                fontWeight = FontWeight.SemiBold,
                maxLines = 1,
            )
            Text(
                text = "•",
                style = MaterialTheme.typography.labelSmall,
                color = MistLavender,
            )
            Icon(
                imageVector = weather.icon,
                contentDescription = "Weather: ${weather.label}",
                tint = weather.accentColor,
                modifier = Modifier.size(13.dp),
            )
            Text(
                text = weather.label,
                style = MaterialTheme.typography.labelSmall,
                color = weather.accentColor,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
            )
        }
    }
}

/**
 * Compact translucent overlay dialog letting players toggle automatic cycles
 * or manually switch between Dawn/Day/Dusk/Night and Clear/Rain/Magical Fog/Starfall.
 */
@Composable
fun HubAtmosphereDialog(
    autoTimeCycle: Boolean,
    onAutoTimeCycleChange: (Boolean) -> Unit,
    selectedPhase: TimeOfDayPhase,
    onSelectPhase: (TimeOfDayPhase) -> Unit,
    autoWeatherCycle: Boolean,
    onAutoWeatherCycleChange: (Boolean) -> Unit,
    selectedWeather: HubWeather,
    onSelectWeather: (HubWeather) -> Unit,
    onDismiss: () -> Unit,
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(ObsidianNight.copy(alpha = 0.65f))
            .clickable(onClick = onDismiss),
        contentAlignment = Alignment.Center,
    ) {
        Surface(
            shape = RoundedCornerShape(22.dp),
            color = ElevatedPlum,
            border = BorderStroke(1.5.dp, BurnishedGold.copy(alpha = 0.7f)),
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .widthIn(max = 420.dp)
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
                    Column {
                        Text(
                            text = "Sky & Weather",
                            style = MaterialTheme.typography.headlineSmall,
                            color = BurnishedGold,
                        )
                        Text(
                            text = "Customize the Citadel atmosphere",
                            style = MaterialTheme.typography.bodySmall,
                            color = MistLavender,
                        )
                    }
                    IconButton(
                        onClick = onDismiss,
                        modifier = Modifier.testTag("atmosphere_close_button"),
                    ) {
                        Icon(Icons.Filled.Close, contentDescription = "Close atmosphere menu", tint = StarlightWhite)
                    }
                }

                // Time of Day section
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text("Day/Night Cycle", style = MaterialTheme.typography.titleSmall, color = StarlightWhite)
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        Text("Auto", style = MaterialTheme.typography.labelSmall, color = MistLavender)
                        Switch(
                            checked = autoTimeCycle,
                            onCheckedChange = onAutoTimeCycleChange,
                            colors = SwitchDefaults.colors(
                                checkedThumbColor = ObsidianNight,
                                checkedTrackColor = BurnishedGold,
                            ),
                        )
                    }
                }
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    TimeOfDayPhase.entries.forEach { phase ->
                        val active = selectedPhase == phase
                        FilterChip(
                            selected = active,
                            onClick = { onSelectPhase(phase) },
                            label = { Text(phase.label, maxLines = 1) },
                            leadingIcon = {
                                Icon(phase.icon, contentDescription = null, modifier = Modifier.size(16.dp))
                            },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = phase.accentColor.copy(alpha = 0.25f),
                                selectedLabelColor = phase.accentColor,
                                selectedLeadingIconColor = phase.accentColor,
                                containerColor = TwilightSurface,
                                labelColor = MistLavender,
                                iconColor = MistLavender,
                            ),
                            border = BorderStroke(
                                1.dp,
                                if (active) phase.accentColor else ArcaneOutline.copy(alpha = 0.5f),
                            ),
                        )
                    }
                }

                Spacer(Modifier.height(2.dp))

                // Weather section
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text("Weather", style = MaterialTheme.typography.titleSmall, color = StarlightWhite)
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        Text("Auto", style = MaterialTheme.typography.labelSmall, color = MistLavender)
                        Switch(
                            checked = autoWeatherCycle,
                            onCheckedChange = onAutoWeatherCycleChange,
                            colors = SwitchDefaults.colors(
                                checkedThumbColor = ObsidianNight,
                                checkedTrackColor = AstralCyan,
                            ),
                        )
                    }
                }
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    HubWeather.entries.forEach { weather ->
                        val active = selectedWeather == weather
                        FilterChip(
                            selected = active,
                            onClick = { onSelectWeather(weather) },
                            label = { Text(weather.label, maxLines = 1) },
                            leadingIcon = {
                                Icon(weather.icon, contentDescription = null, modifier = Modifier.size(16.dp))
                            },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = weather.accentColor.copy(alpha = 0.25f),
                                selectedLabelColor = weather.accentColor,
                                selectedLeadingIconColor = weather.accentColor,
                                containerColor = TwilightSurface,
                                labelColor = MistLavender,
                                iconColor = MistLavender,
                            ),
                            border = BorderStroke(
                                1.dp,
                                if (active) weather.accentColor else ArcaneOutline.copy(alpha = 0.5f),
                            ),
                        )
                    }
                }
            }
        }
    }
}
