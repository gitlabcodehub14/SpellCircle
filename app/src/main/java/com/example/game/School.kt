package com.example.game

import androidx.compose.ui.graphics.Color
import com.example.ui.theme.BalanceContainer
import com.example.ui.theme.BalanceGlow
import com.example.ui.theme.BalancePrimary
import com.example.ui.theme.DeathContainer
import com.example.ui.theme.DeathGlow
import com.example.ui.theme.DeathPrimary
import com.example.ui.theme.FireContainer
import com.example.ui.theme.FireGlow
import com.example.ui.theme.FirePrimary
import com.example.ui.theme.IceContainer
import com.example.ui.theme.IceGlow
import com.example.ui.theme.IcePrimary
import com.example.ui.theme.LifeContainer
import com.example.ui.theme.LifeGlow
import com.example.ui.theme.LifePrimary
import com.example.ui.theme.MythContainer
import com.example.ui.theme.MythGlow
import com.example.ui.theme.MythPrimary
import com.example.ui.theme.StormContainer
import com.example.ui.theme.StormGlow
import com.example.ui.theme.StormPrimary

enum class SchoolTriad(val label: String) {
    ELEMENTAL("Elemental Triad"),
    SPIRITUAL("Spiritual Triad"),
    BALANCE("Balance Hub"),
}

/**
 * The 7 Wizard101-style playable schools of SpellCircle:
 *  - Elemental Triad: Pyromancy (Fire) -> Cryomancy (Ice) -> Electromancy (Storm) -> Pyromancy
 *  - Spiritual Triad: Chronomancy (Life) -> Necromancy (Death) -> Mythomancy (Myth) -> Chronomancy
 *  - Neutral Hub:     Arcane (Balance) — neutral against all 7 schools (no boost, no weakness)
 */
enum class School(
    val displayName: String,
    val shortName: String,
    val w101Alias: String,
    val triad: SchoolTriad,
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
        w101Alias = "Fire",
        triad = SchoolTriad.ELEMENTAL,
        archetype = "Ignite & Burn",
        traitLabel = "Burns • Strong vs Cryo, Weak vs Electro",
        baseHp = 520,
        baseAccuracy = 76,
        powerPipChance = 35,
        bonusCritChance = 5,
        primaryColor = FirePrimary,
        glowColor = FireGlow,
        containerColor = FireContainer,
    ),
    CRYOMANCY(
        displayName = "Cryomancy",
        shortName = "Cryo",
        w101Alias = "Ice",
        triad = SchoolTriad.ELEMENTAL,
        archetype = "Chill & Frost Ward",
        traitLabel = "Shields • Strong vs Electro, Weak vs Pyro",
        baseHp = 630,
        baseAccuracy = 82,
        powerPipChance = 30,
        bonusCritChance = 0,
        primaryColor = IcePrimary,
        glowColor = IceGlow,
        containerColor = IceContainer,
    ),
    ELECTROMANCY(
        displayName = "Electromancy",
        shortName = "Electro",
        w101Alias = "Storm",
        triad = SchoolTriad.ELEMENTAL,
        archetype = "Shock & High Burst",
        traitLabel = "Crits • Strong vs Pyro, Weak vs Cryo",
        baseHp = 465,
        baseAccuracy = 71,
        powerPipChance = 40,
        bonusCritChance = 12,
        primaryColor = StormPrimary,
        glowColor = StormGlow,
        containerColor = StormContainer,
    ),
    CHRONOMANCY(
        displayName = "Chronomancy",
        shortName = "Chrono",
        w101Alias = "Life",
        triad = SchoolTriad.SPIRITUAL,
        archetype = "Haste & Restore",
        traitLabel = "Heals • Strong vs Necro, Weak vs Myth",
        baseHp = 565,
        baseAccuracy = 88,
        powerPipChance = 35,
        bonusCritChance = 4,
        primaryColor = LifePrimary,
        glowColor = LifeGlow,
        containerColor = LifeContainer,
    ),
    MYTHOMANCY(
        displayName = "Mythomancy",
        shortName = "Myth",
        w101Alias = "Myth",
        triad = SchoolTriad.SPIRITUAL,
        archetype = "Shatter & Pierce",
        traitLabel = "Pierces • Strong vs Chrono, Weak vs Necro",
        baseHp = 540,
        baseAccuracy = 80,
        powerPipChance = 35,
        bonusCritChance = 6,
        primaryColor = MythPrimary,
        glowColor = MythGlow,
        containerColor = MythContainer,
    ),
    NECROMANCY(
        displayName = "Necromancy",
        shortName = "Necro",
        w101Alias = "Death",
        triad = SchoolTriad.SPIRITUAL,
        archetype = "Drain & Curse",
        traitLabel = "Drains 50% • Strong vs Myth, Weak vs Chrono",
        baseHp = 530,
        baseAccuracy = 83,
        powerPipChance = 35,
        bonusCritChance = 5,
        primaryColor = DeathPrimary,
        glowColor = DeathGlow,
        containerColor = DeathContainer,
    ),
    ARCANE(
        displayName = "Arcane",
        shortName = "Arcane",
        w101Alias = "Balance",
        triad = SchoolTriad.BALANCE,
        archetype = "Equilibrium & Support",
        traitLabel = "Neutral vs all • Universal blades & wards",
        baseHp = 555,
        baseAccuracy = 85,
        powerPipChance = 38,
        bonusCritChance = 4,
        primaryColor = BalancePrimary,
        glowColor = BalanceGlow,
        containerColor = BalanceContainer,
    );

    fun toSpellSchool(): SpellSchool = when (this) {
        PYROMANCY -> SpellSchool.PYROMANCY
        CRYOMANCY -> SpellSchool.CRYOMANCY
        ELECTROMANCY -> SpellSchool.ELECTROMANCY
        CHRONOMANCY -> SpellSchool.CHRONOMANCY
        MYTHOMANCY -> SpellSchool.MYTHOMANCY
        NECROMANCY -> SpellSchool.NECROMANCY
        ARCANE -> SpellSchool.ARCANE
    }

    /** School this school deals BOOST (+25%) damage against, or null for Arcane (Balance). */
    fun strongAgainst(): School? = when (this) {
        PYROMANCY -> CRYOMANCY
        CRYOMANCY -> ELECTROMANCY
        ELECTROMANCY -> PYROMANCY
        CHRONOMANCY -> NECROMANCY
        NECROMANCY -> MYTHOMANCY
        MYTHOMANCY -> CHRONOMANCY
        ARCANE -> null
    }

    /** School this school deals WEAK (-15%) damage against, or null for Arcane (Balance). */
    fun weakAgainst(): School? = when (this) {
        PYROMANCY -> ELECTROMANCY
        CRYOMANCY -> PYROMANCY
        ELECTROMANCY -> CRYOMANCY
        CHRONOMANCY -> MYTHOMANCY
        NECROMANCY -> CHRONOMANCY
        MYTHOMANCY -> NECROMANCY
        ARCANE -> null
    }

    companion object {
        fun fromName(raw: String?): School = when (raw?.uppercase()) {
            "PYROMANCY", "FIRE" -> PYROMANCY
            "CRYOMANCY", "ICE" -> CRYOMANCY
            "ELECTROMANCY", "STORM" -> ELECTROMANCY
            "CHRONOMANCY", "LIFE" -> CHRONOMANCY
            "MYTHOMANCY", "MYTH" -> MYTHOMANCY
            "NECROMANCY", "DEATH" -> NECROMANCY
            "ARCANE", "BALANCE", "UNIVERSAL" -> ARCANE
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
    MYTHOMANCY("Mythomancy", "Myth", MythPrimary, MythGlow, MythContainer),
    NECROMANCY("Necromancy", "Necro", DeathPrimary, DeathGlow, DeathContainer),
    ARCANE("Arcane", "Arcane", BalancePrimary, BalanceGlow, BalanceContainer);

    fun matches(wizardSchool: School): Boolean =
        this == ARCANE || name == wizardSchool.name

    fun toSchool(): School = when (this) {
        PYROMANCY -> School.PYROMANCY
        CRYOMANCY -> School.CRYOMANCY
        ELECTROMANCY -> School.ELECTROMANCY
        CHRONOMANCY -> School.CHRONOMANCY
        MYTHOMANCY -> School.MYTHOMANCY
        NECROMANCY -> School.NECROMANCY
        ARCANE -> School.ARCANE
    }

    companion object {
        fun fromName(raw: String?): SpellSchool = when (raw?.uppercase()) {
            "PYROMANCY", "FIRE" -> PYROMANCY
            "CRYOMANCY", "ICE" -> CRYOMANCY
            "ELECTROMANCY", "STORM" -> ELECTROMANCY
            "CHRONOMANCY", "LIFE" -> CHRONOMANCY
            "MYTHOMANCY", "MYTH" -> MYTHOMANCY
            "NECROMANCY", "DEATH" -> NECROMANCY
            "ARCANE", "BALANCE", "UNIVERSAL" -> ARCANE
            else -> ARCANE
        }
    }
}

/**
 * Combat triangle/circle affinity between an attacking [SpellSchool] and a defending [School].
 * Mirrors Wizard101's dual triads + neutral Balance center, plus modest same-school resist (-15%).
 */
enum class MatchupKind(val multiplier: Float, val shortLabel: String) {
    BOOST(1.25f, "BOOST +25%"),
    WEAK(0.85f, "WEAK -15%"),
    RESIST(0.85f, "RESIST -15%"),
    NEUTRAL(1.00f, ""),
}

object CombatTriangle {
    const val BOOST_MULTIPLIER = 1.25f
    const val WEAK_MULTIPLIER = 0.85f
    const val SAME_SCHOOL_RESIST_MULTIPLIER = 0.85f

    fun matchup(attackSchool: SpellSchool, defenderSchool: School): MatchupKind {
        if (attackSchool == SpellSchool.ARCANE || defenderSchool == School.ARCANE) {
            return MatchupKind.NEUTRAL
        }
        val atk = attackSchool.toSchool()
        return when {
            atk == defenderSchool -> MatchupKind.RESIST
            atk.strongAgainst() == defenderSchool -> MatchupKind.BOOST
            atk.weakAgainst() == defenderSchool -> MatchupKind.WEAK
            else -> MatchupKind.NEUTRAL
        }
    }

    fun modifierLabel(attackSchool: SpellSchool, defenderSchool: School): String =
        matchup(attackSchool, defenderSchool).shortLabel
}
