package com.example.ui.theme

import android.app.Activity
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.unit.dp
import androidx.core.view.WindowCompat

private val ColorMixHighest = androidx.compose.ui.graphics.Color(0xFF372C5C)

private val ArcaneDarkColorScheme = darkColorScheme(
    primary = BurnishedGold,
    onPrimary = OnGold,
    primaryContainer = GoldContainer,
    onPrimaryContainer = OnGoldContainer,
    secondary = AstralCyan,
    onSecondary = OnCyan,
    secondaryContainer = CyanContainer,
    onSecondaryContainer = IceGlow,
    tertiary = StormPrimary,
    onTertiary = StarlightWhite,
    tertiaryContainer = StormContainer,
    onTertiaryContainer = StarlightWhite,
    background = ObsidianNight,
    onBackground = StarlightWhite,
    surface = TwilightSurface,
    onSurface = StarlightWhite,
    surfaceVariant = VelvetSurfaceVariant,
    onSurfaceVariant = MistLavender,
    surfaceContainerLowest = ObsidianNight,
    surfaceContainerLow = TwilightSurface,
    surfaceContainer = VelvetSurfaceVariant,
    surfaceContainerHigh = ElevatedPlum,
    surfaceContainerHighest = ColorMixHighest,
    outline = ArcaneOutline,
    outlineVariant = ArcaneOutlineSubtle,
    error = DamageRed,
    onError = StarlightWhite,
    errorContainer = FireContainer,
    onErrorContainer = FireGlow,
)

val SpellCircleShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp),
)

@Composable
fun SpellCircleTheme(
    content: @Composable () -> Unit,
) {
    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as? Activity)?.window ?: return@SideEffect
            WindowCompat.getInsetsController(window, view).apply {
                isAppearanceLightStatusBars = false
                isAppearanceLightNavigationBars = false
            }
        }
    }

    MaterialTheme(
        colorScheme = ArcaneDarkColorScheme,
        typography = Typography,
        shapes = SpellCircleShapes,
        content = content,
    )
}
