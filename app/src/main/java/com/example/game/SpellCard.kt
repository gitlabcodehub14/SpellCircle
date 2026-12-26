package com.example.game

enum class SpellCategory {
    ATTACK,
    ATTACK_DOT,
    HEAL,
    HEAL_OVER_TIME,
    BLADE,
    TRAP,
    SHIELD,
    TEMPORAL_SURGE, // Chronomancy signature: damage + self heal + bonus pip
}

enum class SpellTarget {
    SINGLE_ENEMY,
    ALL_ENEMIES,
    SELF,
}

data class SpellCard(
    val id: String,
    val name: String,
    val school: SpellSchool,
    val category: SpellCategory,
    val target: SpellTarget = when (category) {
        SpellCategory.ATTACK, SpellCategory.ATTACK_DOT, SpellCategory.TRAP, SpellCategory.TEMPORAL_SURGE -> SpellTarget.SINGLE_ENEMY
        SpellCategory.HEAL, SpellCategory.HEAL_OVER_TIME, SpellCategory.BLADE, SpellCategory.SHIELD -> SpellTarget.SELF
    },
    val pipCost: Int,
    val accuracy: Int,
    val power: Int,
    val dotPerTurn: Int = 0,
    val durationTurns: Int = 0,
    val bonusHeal: Int = 0,
    val bonusPip: Int = 0,
    val traitTag: String = "",
    val description: String,
    val upgradeRank: Int = 0,
    val perk: CardPerk = CardPerk.NONE,
) {
    val isAoe: Boolean get() = target == SpellTarget.ALL_ENEMIES

    val rankStars: String
        get() = when (upgradeRank) {
            1 -> "★"
            2 -> "★★"
            3 -> "★★★"
            else -> ""
        }

    fun statSummary(): String {
        val aoeSuffix = if (isAoe) " ALL" else ""
        return when (category) {
            SpellCategory.ATTACK -> "$power DMG$aoeSuffix"
            SpellCategory.ATTACK_DOT -> "$power+${dotPerTurn}×${durationTurns}t$aoeSuffix"
            SpellCategory.HEAL -> "+$power HP"
            SpellCategory.HEAL_OVER_TIME -> "+$power+${dotPerTurn}×${durationTurns}t"
            SpellCategory.BLADE -> "+$power% Next"
            SpellCategory.TRAP -> "+$power% Trap"
            SpellCategory.SHIELD -> "-$power% Ward"
            SpellCategory.TEMPORAL_SURGE -> "$power DMG$aoeSuffix +${bonusHeal}HP"
        }
    }
}

object SpellCatalog {
    val allSpells: List<SpellCard> = listOf(
        // ============================================================
        // PYROMANCY — Ignite, Burning DoT, Melt & Overload combos
        // ============================================================
        SpellCard(
            id = "ember_spark", name = "Ember Spark", school = SpellSchool.PYROMANCY,
            category = SpellCategory.ATTACK, pipCost = 1, accuracy = 88, power = 130,
            traitTag = "IGNITE",
            description = "Ignites target with swift ember damage. Primes Burning.",
        ),
        SpellCard(
            id = "flame_wisp", name = "Flame Wisp", school = SpellSchool.PYROMANCY,
            category = SpellCategory.ATTACK_DOT, pipCost = 2, accuracy = 86, power = 140,
            dotPerTurn = 55, durationTurns = 2, traitTag = "IGNITE",
            description = "Searing flame that burns for 2 turns. Primes Burning.",
        ),
        SpellCard(
            id = "sunbird_flare", name = "Sunbird Flare", school = SpellSchool.PYROMANCY,
            category = SpellCategory.ATTACK, pipCost = 3, accuracy = 85, power = 325,
            traitTag = "IGNITE",
            description = "Solar falcon strike dealing massive Pyromancy damage.",
        ),
        SpellCard(
            id = "cinder_wave", name = "Cinder Wave", school = SpellSchool.PYROMANCY,
            category = SpellCategory.ATTACK_DOT, target = SpellTarget.ALL_ENEMIES,
            pipCost = 3, accuracy = 85, power = 190, dotPerTurn = 40, durationTurns = 2,
            traitTag = "AOE • IGNITE",
            description = "3-Pip AOE: Scorches every enemy and ignites them for 2 turns.",
        ),
        SpellCard(
            id = "solar_nova", name = "Solar Nova", school = SpellSchool.PYROMANCY,
            category = SpellCategory.ATTACK_DOT, target = SpellTarget.ALL_ENEMIES,
            pipCost = 4, accuracy = 85, power = 290, dotPerTurn = 55, durationTurns = 2,
            traitTag = "AOE • IGNITE",
            description = "4-Pip AOE: Erupts across the entire duel circle with afterburn.",
        ),
        SpellCard(
            id = "pyro_blade", name = "Pyro Blade", school = SpellSchool.PYROMANCY,
            category = SpellCategory.BLADE, pipCost = 0, accuracy = 100, power = 45,
            traitTag = "CHARM",
            description = "Next Pyromancy spell deals +45% damage.",
        ),
        SpellCard(
            id = "kindling_trap", name = "Kindling Trap", school = SpellSchool.PYROMANCY,
            category = SpellCategory.TRAP, pipCost = 0, accuracy = 100, power = 40,
            traitTag = "WARD",
            description = "Target takes +40% from the next Pyromancy hit.",
        ),

        // ============================================================
        // CRYOMANCY — Chill, Shields, Shatter combos, High Reliability
        // ============================================================
        SpellCard(
            id = "frost_shard", name = "Frost Shard", school = SpellSchool.CRYOMANCY,
            category = SpellCategory.ATTACK, pipCost = 1, accuracy = 92, power = 115,
            traitTag = "CHILL",
            description = "Crisp ice lance that primes Chilled on the target.",
        ),
        SpellCard(
            id = "rime_serpent", name = "Rime Serpent", school = SpellSchool.CRYOMANCY,
            category = SpellCategory.ATTACK, pipCost = 2, accuracy = 90, power = 190,
            traitTag = "CHILL",
            description = "Freezing coil strike. Triggers Shatter on Burning foes.",
        ),
        SpellCard(
            id = "glacial_lance", name = "Glacial Lance", school = SpellSchool.CRYOMANCY,
            category = SpellCategory.ATTACK, pipCost = 3, accuracy = 90, power = 290,
            traitTag = "CHILL",
            description = "Crushing permafrost spear that primes Chilled.",
        ),
        SpellCard(
            id = "frost_nova", name = "Frost Nova", school = SpellSchool.CRYOMANCY,
            category = SpellCategory.ATTACK, target = SpellTarget.ALL_ENEMIES,
            pipCost = 3, accuracy = 90, power = 175,
            traitTag = "AOE • CHILL",
            description = "3-Pip AOE: Chills all enemies for Melt & Superconduct setups.",
        ),
        SpellCard(
            id = "glacier_tempest", name = "Glacier Tempest", school = SpellSchool.CRYOMANCY,
            category = SpellCategory.ATTACK, target = SpellTarget.ALL_ENEMIES,
            pipCost = 4, accuracy = 90, power = 260,
            traitTag = "AOE • CHILL",
            description = "4-Pip AOE: Sweeping blizzard that chills every enemy.",
        ),
        SpellCard(
            id = "cryo_blade", name = "Cryo Blade", school = SpellSchool.CRYOMANCY,
            category = SpellCategory.BLADE, pipCost = 0, accuracy = 100, power = 45,
            traitTag = "CHARM",
            description = "Next Cryomancy spell deals +45% damage.",
        ),
        SpellCard(
            id = "glacier_ward", name = "Glacier Ward", school = SpellSchool.CRYOMANCY,
            category = SpellCategory.SHIELD, pipCost = 0, accuracy = 100, power = 65,
            traitTag = "WARD",
            description = "Blocks 65% of the next incoming attack.",
        ),

        // ============================================================
        // ELECTROMANCY — Shock, High Crit Burst, Superconduct combos
        // ============================================================
        SpellCard(
            id = "spark_bolt", name = "Spark Bolt", school = SpellSchool.ELECTROMANCY,
            category = SpellCategory.ATTACK, pipCost = 1, accuracy = 85, power = 150,
            traitTag = "SHOCK",
            description = "High-voltage snap bolt. Primes Charged.",
        ),
        SpellCard(
            id = "volt_bats", name = "Volt Swarm", school = SpellSchool.ELECTROMANCY,
            category = SpellCategory.ATTACK, pipCost = 2, accuracy = 84, power = 235,
            traitTag = "SHOCK",
            description = "Crackling storm swarm with bonus crit potential.",
        ),
        SpellCard(
            id = "rail_tempest", name = "Storm Lance", school = SpellSchool.ELECTROMANCY,
            category = SpellCategory.ATTACK, pipCost = 3, accuracy = 82, power = 365,
            traitTag = "SHOCK",
            description = "Devastating lightning javelin. Superconducts Chilled foes.",
        ),
        SpellCard(
            id = "arc_surge", name = "Arc Surge", school = SpellSchool.ELECTROMANCY,
            category = SpellCategory.ATTACK, target = SpellTarget.ALL_ENEMIES,
            pipCost = 3, accuracy = 82, power = 215,
            traitTag = "AOE • SHOCK",
            description = "3-Pip AOE: Chains electricity through every enemy.",
        ),
        SpellCard(
            id = "tempest_fury", name = "Tempest Fury", school = SpellSchool.ELECTROMANCY,
            category = SpellCategory.ATTACK, target = SpellTarget.ALL_ENEMIES,
            pipCost = 4, accuracy = 82, power = 330,
            traitTag = "AOE • SHOCK",
            description = "4-Pip AOE: Massive thunderstorm shattering all enemies.",
        ),
        SpellCard(
            id = "electro_blade", name = "Electro Blade", school = SpellSchool.ELECTROMANCY,
            category = SpellCategory.BLADE, pipCost = 0, accuracy = 100, power = 45,
            traitTag = "CHARM",
            description = "Next Electromancy spell deals +45% damage.",
        ),
        SpellCard(
            id = "static_trap", name = "Static Trap", school = SpellSchool.ELECTROMANCY,
            category = SpellCategory.TRAP, pipCost = 0, accuracy = 100, power = 45,
            traitTag = "WARD",
            description = "Target takes +45% from the next Electromancy hit.",
        ),

        // ============================================================
        // CHRONOMANCY — Haste, Pip Gain, Heals & Time Echo combos
        // ============================================================
        SpellCard(
            id = "chrono_dart", name = "Chrono Dart", school = SpellSchool.CHRONOMANCY,
            category = SpellCategory.TEMPORAL_SURGE, pipCost = 1, accuracy = 95, power = 115,
            bonusHeal = 55, traitTag = "HASTE",
            description = "Strikes target and rewinds 55 HP. Triggers Time Echo!",
        ),
        SpellCard(
            id = "rewind_mend", name = "Rewind Mend", school = SpellSchool.CHRONOMANCY,
            category = SpellCategory.HEAL, pipCost = 2, accuracy = 100, power = 240,
            traitTag = "RESTORE",
            description = "Reverses wounds to restore 240 Health instantly.",
        ),
        SpellCard(
            id = "vital_loop", name = "Vital Loop", school = SpellSchool.CHRONOMANCY,
            category = SpellCategory.HEAL_OVER_TIME, pipCost = 2, accuracy = 100, power = 120,
            dotPerTurn = 75, durationTurns = 3, traitTag = "REGEN",
            description = "Restores 120 HP now plus 75 HP/turn for 3 turns.",
        ),
        SpellCard(
            id = "rift_pulse", name = "Rift Pulse", school = SpellSchool.CHRONOMANCY,
            category = SpellCategory.TEMPORAL_SURGE, target = SpellTarget.ALL_ENEMIES,
            pipCost = 3, accuracy = 94, power = 165, bonusHeal = 110,
            traitTag = "AOE • ECHO",
            description = "3-Pip AOE: Damages all foes, heals +110 HP & echoes primes.",
        ),
        SpellCard(
            id = "time_collapse", name = "Time Collapse", school = SpellSchool.CHRONOMANCY,
            category = SpellCategory.TEMPORAL_SURGE, target = SpellTarget.ALL_ENEMIES,
            pipCost = 4, accuracy = 94, power = 245, bonusHeal = 145, bonusPip = 1,
            traitTag = "AOE • +1 PIP",
            description = "4-Pip AOE: Blasts all foes, heals +145 HP & refunds 1 Pip.",
        ),
        SpellCard(
            id = "chrono_blade", name = "Chrono Blade", school = SpellSchool.CHRONOMANCY,
            category = SpellCategory.BLADE, pipCost = 0, accuracy = 100, power = 45,
            traitTag = "CHARM",
            description = "Next Chronomancy spell deals +45% damage.",
        ),
        SpellCard(
            id = "epoch_heal", name = "Epoch Grace", school = SpellSchool.CHRONOMANCY,
            category = SpellCategory.HEAL, pipCost = 4, accuracy = 100, power = 400,
            traitTag = "RESTORE",
            description = "Major temporal restoration healing 400 HP.",
        ),

        // ============================================================
        // UNIVERSAL ARCANE — Flexible Combo Utilities
        // ============================================================
        SpellCard(
            id = "tower_shield", name = "Aegis Shield", school = SpellSchool.UNIVERSAL,
            category = SpellCategory.SHIELD, pipCost = 0, accuracy = 100, power = 55,
            traitTag = "WARD",
            description = "Blocks 55% of the next incoming attack.",
        ),
        SpellCard(
            id = "hex_trap", name = "Arcane Hex", school = SpellSchool.UNIVERSAL,
            category = SpellCategory.TRAP, pipCost = 1, accuracy = 100, power = 40,
            traitTag = "WARD",
            description = "Target takes +40% from the next hit of any school.",
        ),
        SpellCard(
            id = "spirit_blade", name = "Arcane Blade", school = SpellSchool.UNIVERSAL,
            category = SpellCategory.BLADE, pipCost = 0, accuracy = 100, power = 35,
            traitTag = "CHARM",
            description = "Next attack of any school deals +35% damage.",
        ),
        SpellCard(
            id = "quick_mend", name = "Wand Mend", school = SpellSchool.UNIVERSAL,
            category = SpellCategory.HEAL, pipCost = 1, accuracy = 100, power = 140,
            traitTag = "RESTORE",
            description = "Quickly restores 140 Health.",
        ),
    )

    private val legacyCardMap = mapOf(
        "fire_cat" to "ember_spark",
        "fire_elf" to "flame_wisp",
        "sunbird" to "sunbird_flare",
        "meteor_strike" to "solar_nova",
        "fire_blade" to "pyro_blade",
        "fire_trap" to "kindling_trap",
        "thunder_snake" to "spark_bolt",
        "lightning_bats" to "volt_bats",
        "storm_shark" to "rail_tempest",
        "kraken" to "tempest_fury",
        "storm_blade" to "electro_blade",
        "storm_trap" to "static_trap",
        "frost_beetle" to "frost_shard",
        "snow_serpent" to "rime_serpent",
        "evil_snowman" to "glacial_lance",
        "frost_giant" to "glacier_tempest",
        "ice_blade" to "cryo_blade",
        "ice_armor" to "glacier_ward",
        "imp" to "chrono_dart",
        "leprechaun" to "rift_pulse",
        "fairy_heal" to "rewind_mend",
        "satyr_heal" to "epoch_heal",
        "regenerate" to "vital_loop",
        "life_blade" to "chrono_blade",
        "elemental_trap" to "hex_trap",
    )

    private val spellById = allSpells.associateBy { it.id }

    fun findById(id: String): SpellCard? =
        spellById[id] ?: legacyCardMap[id]?.let { spellById[it] }

    fun defaultDeckFor(school: School): List<String> = when (school) {
        School.PYROMANCY -> listOf(
            "ember_spark", "ember_spark", "flame_wisp", "flame_wisp",
            "sunbird_flare", "cinder_wave", "cinder_wave", "solar_nova",
            "pyro_blade", "pyro_blade", "kindling_trap",
            "frost_shard", "tower_shield", "quick_mend",
        )
        School.CRYOMANCY -> listOf(
            "frost_shard", "frost_shard", "rime_serpent", "rime_serpent",
            "glacial_lance", "frost_nova", "frost_nova", "glacier_tempest",
            "cryo_blade", "cryo_blade", "glacier_ward",
            "ember_spark", "tower_shield", "quick_mend",
        )
        School.ELECTROMANCY -> listOf(
            "spark_bolt", "spark_bolt", "volt_bats", "volt_bats",
            "rail_tempest", "arc_surge", "arc_surge", "tempest_fury",
            "electro_blade", "electro_blade", "static_trap",
            "frost_shard", "tower_shield", "quick_mend",
        )
        School.CHRONOMANCY -> listOf(
            "chrono_dart", "chrono_dart", "rewind_mend", "vital_loop",
            "rift_pulse", "rift_pulse", "time_collapse", "epoch_heal",
            "chrono_blade", "chrono_blade", "spirit_blade",
            "ember_spark", "tower_shield", "hex_trap",
        )
    }

    const val MIN_DECK_SIZE = 8
    const val MAX_DECK_SIZE = 20
    const val MAX_COPIES_PER_CARD = 3
}
