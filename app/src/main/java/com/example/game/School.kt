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
    val shortName: String,
    val archetype: String,
    val traitLabel: String,
    val baseHp: Int,
    val baseAccuracy: Int,
    val powerPipChance: Int,
    val bonusCritChance: Int,
    val primaryColor: Color,
    val glowColor: Color,
    val containerColor: Color,
) {
    PYROMANCY(
        displayName = "Pyromancy",
        shortName = "Pyro",
        archetype = "Ignite & Burn",
        traitLabel = "Burns & triggers Melt / Overload",
        baseHp = 580,
        baseAccuracy = 85,
        powerPipChance = 45,
        bonusCritChance = 5,
        primaryColor = FirePrimary,
        glowColor = FireGlow,
        containerColor = FireContainer,
    ),
    CRYOMANCY(
        displayName = "Cryomancy",
        shortName = "Cryo",
        archetype = "Chill & Frost Ward",
        traitLabel = "Chills, shields & triggers Shatter",
        baseHp = 680,
        baseAccuracy = 90,
        powerPipChance = 40,
        bonusCritChance = 0,
        primaryColor = IcePrimary,
        glowColor = IceGlow,
        containerColor = IceContainer,
    ),
    ELECTROMANCY(
        displayName = "Electromancy",
        shortName = "Electro",
        archetype = "Shock & High Burst",
        traitLabel = "Crits hard & triggers Superconduct",
        baseHp = 540,
        baseAccuracy = 82,
        powerPipChance = 50,
        bonusCritChance = 15,
        primaryColor = StormPrimary,
        glowColor = StormGlow,
        containerColor = StormContainer,
    ),
    CHRONOMANCY(
        displayName = "Chronomancy",
        shortName = "Chrono",
        archetype = "Haste & Rewind",
        traitLabel = "Heals, banks pips & triggers Time Echo",
        baseHp = 620,
        baseAccuracy = 94,
        powerPipChance = 45,
        bonusCritChance = 5,
        primaryColor = LifePrimary,
        glowColor = LifeGlow,
        containerColor = LifeContainer,
    );

    fun toSpellSchool(): SpellSchool = when (this) {
        PYROMANCY -> SpellSchool.PYROMANCY
        CRYOMANCY -> SpellSchool.CRYOMANCY
        ELECTROMANCY -> SpellSchool.ELECTROMANCY
        CHRONOMANCY -> SpellSchool.CHRONOMANCY
    }

    companion object {
        fun fromName(raw: String?): School = when (raw?.uppercase()) {
            "PYROMANCY", "FIRE" -> PYROMANCY
            "CRYOMANCY", "ICE" -> CRYOMANCY
            "ELECTROMANCY", "STORM" -> ELECTROMANCY
            "CHRONOMANCY", "LIFE" -> CHRONOMANCY
            else -> PYROMANCY
        }
    }
}

enum class SpellSchool(
    val displayName: String,
    val shortName: String,
    val primaryColor: Color,
    val glowColor: Color,
    val containerColor: Color,
) {
    PYROMANCY("Pyromancy", "Pyro", FirePrimary, FireGlow, FireContainer),
    CRYOMANCY("Cryomancy", "Cryo", IcePrimary, IceGlow, IceContainer),
    ELECTROMANCY("Electromancy", "Electro", StormPrimary, StormGlow, StormContainer),
    CHRONOMANCY("Chronomancy", "Chrono", LifePrimary, LifeGlow, LifeContainer),
    UNIVERSAL("Arcane", "Arcane", UniversalAccent, UniversalAccent, UniversalContainer);

    fun matches(wizardSchool: School): Boolean =
        this == UNIVERSAL || name == wizardSchool.name

    companion object {
        fun fromName(raw: String?): SpellSchool = when (raw?.uppercase()) {
            "PYROMANCY", "FIRE" -> PYROMANCY
            "CRYOMANCY", "ICE" -> CRYOMANCY
            "ELECTROMANCY", "STORM" -> ELECTROMANCY
            "CHRONOMANCY", "LIFE" -> CHRONOMANCY
            "UNIVERSAL", "ARCANE" -> UNIVERSAL
            else -> UNIVERSAL
        }
    }
}
