package com.example.game

import androidx.compose.ui.graphics.Color
import com.example.ui.theme.FireContainer
import com.example.ui.theme.FireGlow
import com.example.ui.theme.FirePrimary
import com.example.ui.theme.IceContainer
import com.example.ui.theme.IceGlow
import com.example.ui.theme.IcePrimary
import com.example.ui.theme.LifeContainer
import com.example.ui.theme.LifeGlow
import com.example.ui.theme.LifePrimary
import com.example.ui.theme.StormContainer
import com.example.ui.theme.StormGlow
import com.example.ui.theme.StormPrimary
import com.example.ui.theme.UniversalAccent
import com.example.ui.theme.UniversalContainer

enum class School(
    val displayName: String,
    val archetype: String,
    val baseHp: Int,
    val baseAccuracy: Int,
    val powerPipChance: Int,
    val primaryColor: Color,
    val glowColor: Color,
    val containerColor: Color,
) {
    FIRE(
        displayName = "Fire",
        archetype = "Damage & Burn",
        baseHp = 480,
        baseAccuracy = 75,
        powerPipChance = 40,
        primaryColor = FirePrimary,
        glowColor = FireGlow,
        containerColor = FireContainer,
    ),
    STORM(
        displayName = "Storm",
        archetype = "High Burst",
        baseHp = 420,
        baseAccuracy = 70,
        powerPipChance = 45,
        primaryColor = StormPrimary,
        glowColor = StormGlow,
        containerColor = StormContainer,
    ),
    ICE(
        displayName = "Ice",
        archetype = "Shields & Tank",
        baseHp = 580,
        baseAccuracy = 80,
        powerPipChance = 35,
        primaryColor = IcePrimary,
        glowColor = IceGlow,
        containerColor = IceContainer,
    ),
    LIFE(
        displayName = "Life",
        archetype = "Heals & Sustain",
        baseHp = 520,
        baseAccuracy = 90,
        powerPipChance = 35,
        primaryColor = LifePrimary,
        glowColor = LifeGlow,
        containerColor = LifeContainer,
    );

    companion object {
        fun fromName(raw: String?): School =
            entries.firstOrNull { it.name.equals(raw, ignoreCase = true) } ?: FIRE
    }
}

enum class SpellSchool(
    val displayName: String,
    val primaryColor: Color,
    val glowColor: Color,
    val containerColor: Color,
) {
    FIRE("Fire", FirePrimary, FireGlow, FireContainer),
    STORM("Storm", StormPrimary, StormGlow, StormContainer),
    ICE("Ice", IcePrimary, IceGlow, IceContainer),
    LIFE("Life", LifePrimary, LifeGlow, LifeContainer),
    UNIVERSAL("Arcane", UniversalAccent, UniversalAccent, UniversalContainer);

    fun matches(wizardSchool: School): Boolean =
        this == UNIVERSAL || name == wizardSchool.name

    companion object {
        fun fromName(raw: String?): SpellSchool =
            entries.firstOrNull { it.name.equals(raw, ignoreCase = true) } ?: UNIVERSAL
    }
}
