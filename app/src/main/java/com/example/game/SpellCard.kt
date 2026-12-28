package com.example.game

enum class SpellCategory {
    ATTACK,
    ATTACK_DOT,
    HEAL,
    HEAL_OVER_TIME,
    BLADE,
    TRAP,
    SHIELD,
    TEMPORAL_SURGE, // Chronomancy signature: damage + self heal + optional bonus pip
    PIERCE_ATTACK,  // Mythomancy signature: ignores 50% of enemy shields on impact
    DRAIN,          // Necromancy signature: heals caster for 50% of damage dealt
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
        SpellCategory.ATTACK,
        SpellCategory.ATTACK_DOT,
        SpellCategory.TRAP,
        SpellCategory.TEMPORAL_SURGE,
        SpellCategory.PIERCE_ATTACK,
        SpellCategory.DRAIN,
        -> SpellTarget.SINGLE_ENEMY
        SpellCategory.HEAL,
        SpellCategory.HEAL_OVER_TIME,
        SpellCategory.BLADE,
        SpellCategory.SHIELD,
        -> SpellTarget.SELF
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

    val isOffensive: Boolean
        get() = category == SpellCategory.ATTACK ||
            category == SpellCategory.ATTACK_DOT ||
            category == SpellCategory.TEMPORAL_SURGE ||
            category == SpellCategory.PIERCE_ATTACK ||
            category == SpellCategory.DRAIN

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
            SpellCategory.PIERCE_ATTACK -> "$power PRC$aoeSuffix"
            SpellCategory.DRAIN -> "$power DRN$aoeSuffix"
        }
    }
}

/**
 * Balanced 7-school spell catalog mirroring Wizard101's schools.
 * Every school has EXACTLY 8 spell cards (7 × 8 = 56 total):
 *  - Elemental Triad:  Pyromancy (Fire), Cryomancy (Ice), Electromancy (Storm)
 *  - Spiritual Triad:  Chronomancy (Life), Mythomancy (Myth), Necromancy (Death)
 *  - Neutral Hub:      Arcane (Balance)
 */
object SpellCatalog {
    val allSpells: List<SpellCard> = listOf(
        // ============================================================
        // PYROMANCY (Fire) — 8 cards: DoT burn pressure, strong vs Cryo
        // ============================================================
        SpellCard(
            id = "ember_spark", name = "Ember Spark", school = SpellSchool.PYROMANCY,
            category = SpellCategory.ATTACK, pipCost = 1, accuracy = 77, power = 95,
            traitTag = "IGNITE",
            description = "Swift ember strike. Primes Burning on target.",
        ),
        SpellCard(
            id = "flame_wisp", name = "Flame Wisp", school = SpellSchool.PYROMANCY,
            category = SpellCategory.ATTACK_DOT, pipCost = 2, accuracy = 76, power = 105,
            dotPerTurn = 40, durationTurns = 2, traitTag = "IGNITE",
            description = "Searing flame burning for 2 turns. Primes Burning.",
        ),
        SpellCard(
            id = "cinder_wave", name = "Cinder Wave", school = SpellSchool.PYROMANCY,
            category = SpellCategory.ATTACK_DOT, target = SpellTarget.ALL_ENEMIES,
            pipCost = 3, accuracy = 76, power = 125, dotPerTurn = 30, durationTurns = 2,
            traitTag = "AOE • IGNITE",
            description = "3-Pip AOE: Scorches all foes and ignites them for 2 turns.",
        ),
        SpellCard(
            id = "sunbird_flare", name = "Sunbird Flare", school = SpellSchool.PYROMANCY,
            category = SpellCategory.ATTACK, pipCost = 4, accuracy = 75, power = 285,
            traitTag = "IGNITE",
            description = "Solar falcon strike dealing heavy Pyromancy damage.",
        ),
        SpellCard(
            id = "solar_nova", name = "Solar Nova", school = SpellSchool.PYROMANCY,
            category = SpellCategory.ATTACK_DOT, target = SpellTarget.ALL_ENEMIES,
            pipCost = 4, accuracy = 74, power = 200, dotPerTurn = 40, durationTurns = 2,
            traitTag = "AOE • IGNITE",
            description = "4-Pip AOE: Erupts across the entire duel circle with afterburn.",
        ),
        SpellCard(
            id = "phoenix_pyre", name = "Phoenix Pyre", school = SpellSchool.PYROMANCY,
            category = SpellCategory.ATTACK_DOT, pipCost = 5, accuracy = 74, power = 280,
            dotPerTurn = 60, durationTurns = 2, traitTag = "FINISHER",
            description = "5-Pip Finisher: Blazing rebirth deals massive impact & burn.",
        ),
        SpellCard(
            id = "pyro_blade", name = "Pyro Blade", school = SpellSchool.PYROMANCY,
            category = SpellCategory.BLADE, pipCost = 0, accuracy = 100, power = 35,
            traitTag = "CHARM",
            description = "Next Pyromancy spell deals +35% damage.",
        ),
        SpellCard(
            id = "kindling_trap", name = "Kindling Trap", school = SpellSchool.PYROMANCY,
            category = SpellCategory.TRAP, pipCost = 1, accuracy = 100, power = 35,
            traitTag = "WARD",
            description = "Target takes +35% from the next Pyromancy hit.",
        ),

        // ============================================================
        // CRYOMANCY (Ice) — 8 cards: High HP & Wards, strong vs Electro
        // ============================================================
        SpellCard(
            id = "frost_shard", name = "Frost Shard", school = SpellSchool.CRYOMANCY,
            category = SpellCategory.ATTACK, pipCost = 1, accuracy = 84, power = 80,
            traitTag = "CHILL",
            description = "Crisp ice lance that primes Chilled on the target.",
        ),
        SpellCard(
            id = "rime_serpent", name = "Rime Serpent", school = SpellSchool.CRYOMANCY,
            category = SpellCategory.ATTACK, pipCost = 2, accuracy = 82, power = 140,
            traitTag = "CHILL",
            description = "Freezing coil strike. Triggers Shatter on Burning foes.",
        ),
        SpellCard(
            id = "frost_nova", name = "Frost Nova", school = SpellSchool.CRYOMANCY,
            category = SpellCategory.ATTACK, target = SpellTarget.ALL_ENEMIES,
            pipCost = 3, accuracy = 82, power = 115,
            traitTag = "AOE • CHILL",
            description = "3-Pip AOE: Chills all foes for Melt & Superconduct setups.",
        ),
        SpellCard(
            id = "glacial_lance", name = "Glacial Lance", school = SpellSchool.CRYOMANCY,
            category = SpellCategory.ATTACK, pipCost = 4, accuracy = 82, power = 250,
            traitTag = "CHILL",
            description = "Crushing permafrost spear that primes Chilled.",
        ),
        SpellCard(
            id = "glacier_tempest", name = "Glacier Tempest", school = SpellSchool.CRYOMANCY,
            category = SpellCategory.ATTACK, target = SpellTarget.ALL_ENEMIES,
            pipCost = 4, accuracy = 80, power = 180,
            traitTag = "AOE • CHILL",
            description = "4-Pip AOE: Sweeping blizzard that chills every enemy.",
        ),
        SpellCard(
            id = "blizzard_colossus", name = "Frost Colossus", school = SpellSchool.CRYOMANCY,
            category = SpellCategory.ATTACK, pipCost = 5, accuracy = 82, power = 310,
            traitTag = "FINISHER",
            description = "5-Pip Finisher: Towering ice titan crushes a target foe.",
        ),
        SpellCard(
            id = "cryo_blade", name = "Cryo Blade", school = SpellSchool.CRYOMANCY,
            category = SpellCategory.BLADE, pipCost = 0, accuracy = 100, power = 35,
            traitTag = "CHARM",
            description = "Next Cryomancy spell deals +35% damage.",
        ),
        SpellCard(
            id = "glacier_ward", name = "Glacier Ward", school = SpellSchool.CRYOMANCY,
            category = SpellCategory.SHIELD, pipCost = 1, accuracy = 100, power = 55,
            traitTag = "WARD",
            description = "Blocks 55% of the next incoming attack.",
        ),

        // ============================================================
        // ELECTROMANCY (Storm) — 8 cards: Glass cannon burst, strong vs Pyro
        // ============================================================
        SpellCard(
            id = "spark_bolt", name = "Spark Bolt", school = SpellSchool.ELECTROMANCY,
            category = SpellCategory.ATTACK, pipCost = 1, accuracy = 73, power = 115,
            traitTag = "SHOCK",
            description = "High-voltage snap bolt. Primes Charged.",
        ),
        SpellCard(
            id = "volt_bats", name = "Volt Swarm", school = SpellSchool.ELECTROMANCY,
            category = SpellCategory.ATTACK, pipCost = 2, accuracy = 72, power = 180,
            traitTag = "SHOCK",
            description = "Crackling storm swarm with bonus crit potential.",
        ),
        SpellCard(
            id = "arc_surge", name = "Arc Surge", school = SpellSchool.ELECTROMANCY,
            category = SpellCategory.ATTACK, target = SpellTarget.ALL_ENEMIES,
            pipCost = 3, accuracy = 72, power = 145,
            traitTag = "AOE • SHOCK",
            description = "3-Pip AOE: Chains electricity through every enemy.",
        ),
        SpellCard(
            id = "rail_tempest", name = "Storm Lance", school = SpellSchool.ELECTROMANCY,
            category = SpellCategory.ATTACK, pipCost = 4, accuracy = 70, power = 330,
            traitTag = "SHOCK",
            description = "Devastating lightning javelin. Superconducts Chilled foes.",
        ),
        SpellCard(
            id = "tempest_fury", name = "Tempest Fury", school = SpellSchool.ELECTROMANCY,
            category = SpellCategory.ATTACK, target = SpellTarget.ALL_ENEMIES,
            pipCost = 4, accuracy = 70, power = 230,
            traitTag = "AOE • SHOCK",
            description = "4-Pip AOE: Massive thunderstorm shattering all enemies.",
        ),
        SpellCard(
            id = "leviathan_volt", name = "Storm Leviathan", school = SpellSchool.ELECTROMANCY,
            category = SpellCategory.ATTACK, pipCost = 5, accuracy = 69, power = 405,
            traitTag = "FINISHER",
            description = "5-Pip Finisher: Abyssal sea serpent unleashes peak storm burst.",
        ),
        SpellCard(
            id = "electro_blade", name = "Electro Blade", school = SpellSchool.ELECTROMANCY,
            category = SpellCategory.BLADE, pipCost = 0, accuracy = 100, power = 35,
            traitTag = "CHARM",
            description = "Next Electromancy spell deals +35% damage.",
        ),
        SpellCard(
            id = "static_trap", name = "Static Trap", school = SpellSchool.ELECTROMANCY,
            category = SpellCategory.TRAP, pipCost = 1, accuracy = 100, power = 35,
            traitTag = "WARD",
            description = "Target takes +35% from the next Electromancy hit.",
        ),

        // ============================================================
        // CHRONOMANCY (Life) — 8 cards: Heals & Haste, strong vs Necro
        // ============================================================
        SpellCard(
            id = "chrono_dart", name = "Chrono Dart", school = SpellSchool.CHRONOMANCY,
            category = SpellCategory.TEMPORAL_SURGE, pipCost = 1, accuracy = 88, power = 80,
            bonusHeal = 35, traitTag = "HASTE",
            description = "Strikes target and rewinds 35 HP. Primes Echoed.",
        ),
        SpellCard(
            id = "rewind_mend", name = "Rewind Mend", school = SpellSchool.CHRONOMANCY,
            category = SpellCategory.HEAL, pipCost = 2, accuracy = 92, power = 165,
            traitTag = "RESTORE",
            description = "Reverses wounds to restore 165 Health instantly.",
        ),
        SpellCard(
            id = "vital_loop", name = "Vital Loop", school = SpellSchool.CHRONOMANCY,
            category = SpellCategory.HEAL_OVER_TIME, pipCost = 3, accuracy = 95, power = 90,
            dotPerTurn = 50, durationTurns = 3, traitTag = "REGEN",
            description = "Restores 90 HP now plus 50 HP/turn for 3 turns.",
        ),
        SpellCard(
            id = "rift_pulse", name = "Rift Pulse", school = SpellSchool.CHRONOMANCY,
            category = SpellCategory.TEMPORAL_SURGE, target = SpellTarget.ALL_ENEMIES,
            pipCost = 3, accuracy = 86, power = 110, bonusHeal = 65,
            traitTag = "AOE • ECHO",
            description = "3-Pip AOE: Hits all foes, heals +65 HP & echoes primes.",
        ),
        SpellCard(
            id = "time_collapse", name = "Time Collapse", school = SpellSchool.CHRONOMANCY,
            category = SpellCategory.TEMPORAL_SURGE, target = SpellTarget.ALL_ENEMIES,
            pipCost = 4, accuracy = 85, power = 170, bonusHeal = 95, bonusPip = 1,
            traitTag = "AOE • +1 PIP",
            description = "4-Pip AOE: Blasts all foes, heals +95 HP & refunds 1 Pip.",
        ),
        SpellCard(
            id = "epoch_heal", name = "Epoch Grace", school = SpellSchool.CHRONOMANCY,
            category = SpellCategory.HEAL, pipCost = 5, accuracy = 95, power = 320,
            traitTag = "FINISHER",
            description = "5-Pip Restoration healing 320 HP.",
        ),
        SpellCard(
            id = "chrono_blade", name = "Chrono Blade", school = SpellSchool.CHRONOMANCY,
            category = SpellCategory.BLADE, pipCost = 0, accuracy = 100, power = 35,
            traitTag = "CHARM",
            description = "Next Chronomancy spell deals +35% damage.",
        ),
        SpellCard(
            id = "timeless_ward", name = "Timeless Ward", school = SpellSchool.CHRONOMANCY,
            category = SpellCategory.SHIELD, pipCost = 1, accuracy = 100, power = 50,
            traitTag = "WARD",
            description = "Suspends time to block 50% of the next attack.",
        ),

        // ============================================================
        // MYTHOMANCY (Myth) — 8 cards: Shield Pierce & Stun, strong vs Chrono
        // ============================================================
        SpellCard(
            id = "goblin_sigil", name = "Sigil Imp", school = SpellSchool.MYTHOMANCY,
            category = SpellCategory.ATTACK, pipCost = 1, accuracy = 82, power = 95,
            traitTag = "MARK",
            description = "Summoned rune strike. Primes Marked on the target.",
        ),
        SpellCard(
            id = "stone_troll", name = "Stone Golem", school = SpellSchool.MYTHOMANCY,
            category = SpellCategory.PIERCE_ATTACK, pipCost = 2, accuracy = 80, power = 155,
            traitTag = "PIERCE",
            description = "Ignores 50% of enemy shields and primes Marked.",
        ),
        SpellCard(
            id = "seismic_wave", name = "Seismic Wave", school = SpellSchool.MYTHOMANCY,
            category = SpellCategory.PIERCE_ATTACK, target = SpellTarget.ALL_ENEMIES,
            pipCost = 3, accuracy = 80, power = 125,
            traitTag = "AOE • PIERCE",
            description = "3-Pip AOE: Tremor hits all foes, ignoring 50% of shields.",
        ),
        SpellCard(
            id = "minotaur_cleave", name = "Titan Cleave", school = SpellSchool.MYTHOMANCY,
            category = SpellCategory.PIERCE_ATTACK, pipCost = 4, accuracy = 79, power = 275,
            traitTag = "PIERCE",
            description = "Heavy twin-strike ignoring half of any defending ward.",
        ),
        SpellCard(
            id = "earthquake_rite", name = "Titan Quake", school = SpellSchool.MYTHOMANCY,
            category = SpellCategory.PIERCE_ATTACK, target = SpellTarget.ALL_ENEMIES,
            pipCost = 4, accuracy = 78, power = 195,
            traitTag = "AOE • PIERCE",
            description = "4-Pip AOE: Shatters the circle, bypassing 50% shield power.",
        ),
        SpellCard(
            id = "orthrus_fang", name = "Chimera Fang", school = SpellSchool.MYTHOMANCY,
            category = SpellCategory.PIERCE_ATTACK, pipCost = 5, accuracy = 78, power = 350,
            traitTag = "FINISHER",
            description = "5-Pip Finisher: Mythic beast strike cleaves straight through wards.",
        ),
        SpellCard(
            id = "myth_blade", name = "Myth Blade", school = SpellSchool.MYTHOMANCY,
            category = SpellCategory.BLADE, pipCost = 0, accuracy = 100, power = 35,
            traitTag = "CHARM",
            description = "Next Mythomancy spell deals +35% damage.",
        ),
        SpellCard(
            id = "myth_trap", name = "Rune Snare", school = SpellSchool.MYTHOMANCY,
            category = SpellCategory.TRAP, pipCost = 1, accuracy = 100, power = 35,
            traitTag = "WARD",
            description = "Target takes +35% from the next Mythomancy hit.",
        ),

        // ============================================================
        // NECROMANCY (Death) — 8 cards: 50% Lifesteal Drain, strong vs Myth
        // ============================================================
        SpellCard(
            id = "shade_bolt", name = "Shade Bolt", school = SpellSchool.NECROMANCY,
            category = SpellCategory.DRAIN, pipCost = 1, accuracy = 84, power = 85,
            traitTag = "DRAIN",
            description = "Drains 50% of damage dealt as HP. Primes Cursed.",
        ),
        SpellCard(
            id = "wraith_bite", name = "Wraith Bite", school = SpellSchool.NECROMANCY,
            category = SpellCategory.DRAIN, pipCost = 2, accuracy = 83, power = 135,
            traitTag = "DRAIN",
            description = "Spectral fang siphons half of its damage back to you.",
        ),
        SpellCard(
            id = "dread_mist", name = "Dread Mist", school = SpellSchool.NECROMANCY,
            category = SpellCategory.DRAIN, target = SpellTarget.ALL_ENEMIES,
            pipCost = 3, accuracy = 82, power = 105,
            traitTag = "AOE • DRAIN",
            description = "3-Pip AOE: Siphons HP from every foe in the circle.",
        ),
        SpellCard(
            id = "grim_reaper", name = "Soul Scythe", school = SpellSchool.NECROMANCY,
            category = SpellCategory.DRAIN, pipCost = 4, accuracy = 82, power = 235,
            traitTag = "DRAIN",
            description = "Heavy reaping strike restoring 50% of damage dealt.",
        ),
        SpellCard(
            id = "grave_harvest", name = "Grave Harvest", school = SpellSchool.NECROMANCY,
            category = SpellCategory.DRAIN, target = SpellTarget.ALL_ENEMIES,
            pipCost = 4, accuracy = 80, power = 165,
            traitTag = "AOE • DRAIN",
            description = "4-Pip AOE: Reaps all foes & restores half total damage.",
        ),
        SpellCard(
            id = "bone_dragon", name = "Lich Sovereign", school = SpellSchool.NECROMANCY,
            category = SpellCategory.DRAIN, pipCost = 5, accuracy = 81, power = 300,
            traitTag = "FINISHER",
            description = "5-Pip Finisher: Spectral drake deals huge damage & drains 50%.",
        ),
        SpellCard(
            id = "necro_blade", name = "Death Blade", school = SpellSchool.NECROMANCY,
            category = SpellCategory.BLADE, pipCost = 0, accuracy = 100, power = 35,
            traitTag = "CHARM",
            description = "Next Necromancy spell deals +35% damage.",
        ),
        SpellCard(
            id = "necro_trap", name = "Hex of Decay", school = SpellSchool.NECROMANCY,
            category = SpellCategory.TRAP, pipCost = 1, accuracy = 100, power = 35,
            traitTag = "WARD",
            description = "Target takes +35% from the next Necromancy hit.",
        ),

        // ============================================================
        // ARCANE (Balance) — 8 cards: Neutral hub, universal buffs & hits
        // ============================================================
        SpellCard(
            id = "scarab_glyph", name = "Scarab Glyph", school = SpellSchool.ARCANE,
            category = SpellCategory.ATTACK, pipCost = 1, accuracy = 86, power = 90,
            traitTag = "BALANCE",
            description = "Neutral astral strike. Never resisted by any school.",
        ),
        SpellCard(
            id = "quick_mend", name = "Wand Mend", school = SpellSchool.ARCANE,
            category = SpellCategory.HEAL, pipCost = 2, accuracy = 95, power = 120,
            traitTag = "RESTORE",
            description = "Balanced restoration healing 120 Health.",
        ),
        SpellCard(
            id = "sand_squall", name = "Sand Squall", school = SpellSchool.ARCANE,
            category = SpellCategory.ATTACK, target = SpellTarget.ALL_ENEMIES,
            pipCost = 3, accuracy = 84, power = 120,
            traitTag = "AOE • NEUTRAL",
            description = "3-Pip AOE: Sweeps all foes with unresisted Arcane force.",
        ),
        SpellCard(
            id = "judgment_orb", name = "Judgment Orb", school = SpellSchool.ARCANE,
            category = SpellCategory.ATTACK, pipCost = 4, accuracy = 84, power = 265,
            traitTag = "EQUILIBRIUM",
            description = "Weighs fate on a foe with reliable, neutral power.",
        ),
        SpellCard(
            id = "astral_decree", name = "Astral Decree", school = SpellSchool.ARCANE,
            category = SpellCategory.ATTACK, target = SpellTarget.ALL_ENEMIES,
            pipCost = 4, accuracy = 82, power = 185,
            traitTag = "AOE • NEUTRAL",
            description = "4-Pip AOE: Scales judge the entire circle at once.",
        ),
        SpellCard(
            id = "tower_shield", name = "Aegis Shield", school = SpellSchool.ARCANE,
            category = SpellCategory.SHIELD, pipCost = 0, accuracy = 100, power = 45,
            traitTag = "WARD",
            description = "Blocks 45% of the next incoming attack of any school.",
        ),
        SpellCard(
            id = "spirit_blade", name = "Arcane Blade", school = SpellSchool.ARCANE,
            category = SpellCategory.BLADE, pipCost = 1, accuracy = 100, power = 30,
            traitTag = "CHARM",
            description = "Next attack of any school deals +30% damage.",
        ),
        SpellCard(
            id = "hex_trap", name = "Arcane Hex", school = SpellSchool.ARCANE,
            category = SpellCategory.TRAP, pipCost = 1, accuracy = 100, power = 30,
            traitTag = "WARD",
            description = "Target takes +30% from the next hit of any school.",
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
        spellById[id]
            ?: ItemSpellCatalog.findById(id)
            ?: PetSpellCatalog.findById(id)
            ?: legacyCardMap[id]?.let { spellById[it] }

    fun defaultDeckFor(school: School): List<String> = when (school) {
        School.PYROMANCY -> listOf(
            "ember_spark", "ember_spark", "flame_wisp", "flame_wisp",
            "cinder_wave", "sunbird_flare", "solar_nova", "phoenix_pyre",
            "pyro_blade", "pyro_blade", "kindling_trap",
            "frost_shard", "tower_shield", "quick_mend",
        )
        School.CRYOMANCY -> listOf(
            "frost_shard", "frost_shard", "rime_serpent", "rime_serpent",
            "frost_nova", "glacial_lance", "glacier_tempest", "blizzard_colossus",
            "cryo_blade", "cryo_blade", "glacier_ward",
            "ember_spark", "tower_shield", "quick_mend",
        )
        School.ELECTROMANCY -> listOf(
            "spark_bolt", "spark_bolt", "volt_bats", "volt_bats",
            "arc_surge", "rail_tempest", "tempest_fury", "leviathan_volt",
            "electro_blade", "electro_blade", "static_trap",
            "frost_shard", "tower_shield", "quick_mend",
        )
        School.CHRONOMANCY -> listOf(
            "chrono_dart", "chrono_dart", "rewind_mend", "vital_loop",
            "rift_pulse", "time_collapse", "epoch_heal", "timeless_ward",
            "chrono_blade", "chrono_blade", "spirit_blade",
            "shade_bolt", "tower_shield", "hex_trap",
        )
        School.MYTHOMANCY -> listOf(
            "goblin_sigil", "goblin_sigil", "stone_troll", "stone_troll",
            "seismic_wave", "minotaur_cleave", "earthquake_rite", "orthrus_fang",
            "myth_blade", "myth_blade", "myth_trap",
            "chrono_dart", "tower_shield", "quick_mend",
        )
        School.NECROMANCY -> listOf(
            "shade_bolt", "shade_bolt", "wraith_bite", "wraith_bite",
            "dread_mist", "grim_reaper", "grave_harvest", "bone_dragon",
            "necro_blade", "necro_blade", "necro_trap",
            "goblin_sigil", "tower_shield", "hex_trap",
        )
        School.ARCANE -> listOf(
            "scarab_glyph", "scarab_glyph", "sand_squall", "sand_squall",
            "judgment_orb", "astral_decree", "quick_mend", "quick_mend",
            "spirit_blade", "spirit_blade", "hex_trap", "hex_trap",
            "tower_shield", "tower_shield",
        )
    }

    const val MIN_DECK_SIZE = 8
    const val MAX_DECK_SIZE = 20
    const val MAX_COPIES_PER_CARD = 3
}
