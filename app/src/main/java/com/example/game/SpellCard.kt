package com.example.game

enum class SpellCategory {
    ATTACK,
    ATTACK_DOT,
    HEAL,
    HEAL_OVER_TIME,
    BLADE,
    TRAP,
    SHIELD,
}

data class SpellCard(
    val id: String,
    val name: String,
    val school: SpellSchool,
    val category: SpellCategory,
    val pipCost: Int,
    val accuracy: Int,
    val power: Int,
    val dotPerTurn: Int = 0,
    val durationTurns: Int = 0,
    val description: String,
    val unlockLevel: Int = 1,
) {
    fun statSummary(): String = when (category) {
        SpellCategory.ATTACK -> "$power DMG"
        SpellCategory.ATTACK_DOT -> "$power + ${dotPerTurn}×${durationTurns}t"
        SpellCategory.HEAL -> "+$power HP"
        SpellCategory.HEAL_OVER_TIME -> "+$power + ${dotPerTurn}×${durationTurns}t"
        SpellCategory.BLADE -> "+$power% Next"
        SpellCategory.TRAP -> "+$power% Trap"
        SpellCategory.SHIELD -> "-$power% Shield"
    }
}

object SpellCatalog {
    val allSpells: List<SpellCard> = listOf(
        // FIRE (High damage + Burn DoTs)
        SpellCard("fire_cat", "Fire Cat", SpellSchool.FIRE, SpellCategory.ATTACK, 1, 75, 95, description = "Scratches target with ember claws."),
        SpellCard("fire_elf", "Fire Elf", SpellSchool.FIRE, SpellCategory.ATTACK_DOT, 2, 75, 70, dotPerTurn = 45, durationTurns = 3, description = "Scorches target and burns for 3 turns."),
        SpellCard("sunbird", "Sunbird", SpellSchool.FIRE, SpellCategory.ATTACK, 3, 75, 225, description = "Swooping solar flame strike."),
        SpellCard("meteor_strike", "Meteor Strike", SpellSchool.FIRE, SpellCategory.ATTACK_DOT, 4, 75, 210, dotPerTurn = 60, durationTurns = 2, description = "Blazing boulder with afterburn."),
        SpellCard("fire_blade", "Fireblade", SpellSchool.FIRE, SpellCategory.BLADE, 0, 100, 35, description = "Next Fire spell deals +35% damage."),
        SpellCard("fire_trap", "Fuel Trap", SpellSchool.FIRE, SpellCategory.TRAP, 0, 100, 30, description = "Target takes +30% from next Fire hit."),
        SpellCard("ember_wisp", "Ember Wisp", SpellSchool.FIRE, SpellCategory.ATTACK_DOT, 2, 75, 55, dotPerTurn = 30, durationTurns = 3, description = "A restless spark that leaves a lingering burn.", unlockLevel = 2),
        SpellCard("phoenix_flare", "Phoenix Flare", SpellSchool.FIRE, SpellCategory.ATTACK, 3, 75, 215, description = "A reborn phoenix dives in a blaze of glory.", unlockLevel = 3),
        SpellCard("ash_guard", "Ashen Guard", SpellSchool.FIRE, SpellCategory.SHIELD, 1, 100, 40, description = "Cinders soften the next incoming hit.", unlockLevel = 4),
        SpellCard("eruption", "Volcanic Eruption", SpellSchool.FIRE, SpellCategory.ATTACK_DOT, 5, 70, 260, dotPerTurn = 55, durationTurns = 2, description = "A volcanic blast that leaves molten ground.", unlockLevel = 5),
        SpellCard("hellhound", "Ashen Hellhound", SpellSchool.FIRE, SpellCategory.ATTACK_DOT, 6, 70, 310, dotPerTurn = 70, durationTurns = 3, description = "A hound of cinders mauls and scorches its target.", unlockLevel = 6),
        SpellCard("flare_shield", "Flare Shield", SpellSchool.FIRE, SpellCategory.SHIELD, 2, 100, 55, description = "A ring of living flame blunts the next attack.", unlockLevel = 7),
        SpellCard("wyrmfire", "Wyrmfire", SpellSchool.FIRE, SpellCategory.ATTACK, 6, 70, 480, description = "A great wyrm floods the circle with flame.", unlockLevel = 8),
        SpellCard("supernova", "Supernova", SpellSchool.FIRE, SpellCategory.ATTACK_DOT, 7, 65, 390, dotPerTurn = 100, durationTurns = 3, description = "A starburst detonates and leaves a burning core.", unlockLevel = 9),

        // STORM (Massive glass-cannon burst, lower accuracy)
        SpellCard("thunder_snake", "Thunder Snake", SpellSchool.STORM, SpellCategory.ATTACK, 1, 70, 115, description = "Quick crackling bolt of lightning."),
        SpellCard("lightning_bats", "Lightning Bats", SpellSchool.STORM, SpellCategory.ATTACK, 2, 70, 195, description = "Swarm of high-voltage storm bats."),
        SpellCard("storm_shark", "Storm Shark", SpellSchool.STORM, SpellCategory.ATTACK, 3, 70, 285, description = "Crushing tempest shark ambush."),
        SpellCard("kraken", "Kraken Surge", SpellSchool.STORM, SpellCategory.ATTACK, 4, 70, 375, description = "Colossal bolt from the deep."),
        SpellCard("storm_blade", "Stormblade", SpellSchool.STORM, SpellCategory.BLADE, 0, 100, 35, description = "Next Storm spell deals +35% damage."),
        SpellCard("storm_trap", "Static Trap", SpellSchool.STORM, SpellCategory.TRAP, 0, 100, 35, description = "Target takes +35% from next Storm hit."),
        SpellCard("chain_lightning", "Chain Lightning", SpellSchool.STORM, SpellCategory.ATTACK_DOT, 2, 65, 85, dotPerTurn = 25, durationTurns = 2, description = "A crackling chain jumps through the target.", unlockLevel = 2),
        SpellCard("thunderbird", "Thunderbird", SpellSchool.STORM, SpellCategory.ATTACK, 3, 70, 245, description = "A storm-winged bird dives from the clouds.", unlockLevel = 3),
        SpellCard("tempest_guard", "Tempest Guard", SpellSchool.STORM, SpellCategory.SHIELD, 2, 100, 45, description = "A charged wind barrier blunts the next hit.", unlockLevel = 4),
        SpellCard("maelstrom", "Maelstrom", SpellSchool.STORM, SpellCategory.ATTACK, 5, 65, 405, description = "A violent storm erupts from the deep.", unlockLevel = 5),
        SpellCard("tempest_drake", "Tempest Drake", SpellSchool.STORM, SpellCategory.ATTACK_DOT, 6, 65, 300, dotPerTurn = 75, durationTurns = 2, description = "A thunder drake strikes and leaves a live current.", unlockLevel = 6),
        SpellCard("overcharge_blade", "Overcharge Blade", SpellSchool.STORM, SpellCategory.BLADE, 0, 100, 45, description = "Charge the next Storm spell with +45% damage.", unlockLevel = 7),
        SpellCard("sky_surge", "Sky Surge", SpellSchool.STORM, SpellCategory.ATTACK, 6, 65, 470, description = "A column of lightning tears through the arena.", unlockLevel = 8),
        SpellCard("supercell", "Supercell", SpellSchool.STORM, SpellCategory.ATTACK_DOT, 7, 60, 400, dotPerTurn = 110, durationTurns = 2, description = "A violent storm keeps striking after impact.", unlockLevel = 9),

        // ICE (Reliable shields + sturdy control)
        SpellCard("frost_beetle", "Frost Beetle", SpellSchool.ICE, SpellCategory.ATTACK, 1, 80, 75, description = "Chilling scarab bite."),
        SpellCard("snow_serpent", "Snow Serpent", SpellSchool.ICE, SpellCategory.ATTACK, 2, 80, 135, description = "Glacial coil strike."),
        SpellCard("evil_snowman", "Blizzard Golem", SpellSchool.ICE, SpellCategory.ATTACK, 3, 80, 200, description = "Heavy frost slam."),
        SpellCard("frost_giant", "Frost Giant", SpellSchool.ICE, SpellCategory.ATTACK, 4, 80, 265, description = "Rending avalanche crush."),
        SpellCard("ice_blade", "Iceblade", SpellSchool.ICE, SpellCategory.BLADE, 0, 100, 40, description = "Next Ice spell deals +40% damage."),
        SpellCard("ice_armor", "Glacier Ward", SpellSchool.ICE, SpellCategory.SHIELD, 0, 100, 60, description = "Blocks 60% of next incoming attack."),
        SpellCard("ice_shard", "Rime Shard", SpellSchool.ICE, SpellCategory.ATTACK_DOT, 2, 80, 65, dotPerTurn = 25, durationTurns = 2, description = "A freezing shard leaves a lingering chill.", unlockLevel = 2),
        SpellCard("avalanche", "Avalanche", SpellSchool.ICE, SpellCategory.ATTACK, 3, 80, 215, description = "A wall of snow crashes into the rival.", unlockLevel = 3),
        SpellCard("glacial_barrier", "Glacial Barrier", SpellSchool.ICE, SpellCategory.SHIELD, 1, 100, 40, description = "A wall of ice absorbs part of the next hit.", unlockLevel = 4),
        SpellCard("whiteout", "Whiteout", SpellSchool.ICE, SpellCategory.ATTACK_DOT, 5, 80, 225, dotPerTurn = 50, durationTurns = 3, description = "A blinding blizzard batters and freezes.", unlockLevel = 5),
        SpellCard("polar_wolf", "Polar Wolf", SpellSchool.ICE, SpellCategory.ATTACK, 4, 80, 310, description = "A spectral wolf lunges from the snow.", unlockLevel = 6),
        SpellCard("frost_armor", "Permafrost Armor", SpellSchool.ICE, SpellCategory.SHIELD, 2, 100, 55, description = "Layers of ancient ice guard against the next hit.", unlockLevel = 7),
        SpellCard("crystal_spear", "Crystal Spear", SpellSchool.ICE, SpellCategory.ATTACK_DOT, 6, 80, 335, dotPerTurn = 65, durationTurns = 2, description = "A crystal lance pierces and freezes its target.", unlockLevel = 8),
        SpellCard("absolute_zero", "Absolute Zero", SpellSchool.ICE, SpellCategory.ATTACK_DOT, 7, 75, 340, dotPerTurn = 95, durationTurns = 3, description = "A deep freeze cracks through the rival.", unlockLevel = 9),

        // LIFE (High accuracy, healing & regeneration)
        SpellCard("imp", "Briar Imp", SpellSchool.LIFE, SpellCategory.ATTACK, 1, 90, 70, description = "Swift forest dart."),
        SpellCard("leprechaun", "Sylvan Sprite", SpellSchool.LIFE, SpellCategory.ATTACK, 2, 90, 125, description = "Lively emerald gale."),
        SpellCard("fairy_heal", "Minor Fairy", SpellSchool.LIFE, SpellCategory.HEAL, 2, 100, 185, description = "Restores 185 Health instantly."),
        SpellCard("satyr_heal", "Grove Satyr", SpellSchool.LIFE, SpellCategory.HEAL, 4, 100, 340, description = "Restores 340 Health instantly."),
        SpellCard("regenerate", "Vital Bloom", SpellSchool.LIFE, SpellCategory.HEAL_OVER_TIME, 2, 100, 90, dotPerTurn = 65, durationTurns = 3, description = "Heals now and over 3 turns."),
        SpellCard("life_blade", "Lifeblade", SpellSchool.LIFE, SpellCategory.BLADE, 0, 100, 40, description = "Next Life spell deals +40% damage."),
        SpellCard("thorn_vine", "Thornvine", SpellSchool.LIFE, SpellCategory.ATTACK_DOT, 2, 90, 55, dotPerTurn = 25, durationTurns = 3, description = "Entangling thorns strike and keep growing.", unlockLevel = 2),
        SpellCard("guardian_owl", "Grove Guardian", SpellSchool.LIFE, SpellCategory.ATTACK, 3, 90, 205, description = "An ancient owl sweeps down from the canopy.", unlockLevel = 3),
        SpellCard("bramble_trap", "Bramble Trap", SpellSchool.LIFE, SpellCategory.TRAP, 1, 100, 35, description = "Hidden brambles empower the next matching hit.", unlockLevel = 4),
        SpellCard("forest_blessing", "Forest Blessing", SpellSchool.LIFE, SpellCategory.HEAL_OVER_TIME, 3, 100, 115, dotPerTurn = 45, durationTurns = 3, description = "A restorative blessing that grows over time.", unlockLevel = 5),
        SpellCard("entangling_roots", "Entangling Roots", SpellSchool.LIFE, SpellCategory.TRAP, 2, 100, 45, description = "Living roots empower the next matching strike.", unlockLevel = 6),
        SpellCard("unicorn", "Unicorn's Grace", SpellSchool.LIFE, SpellCategory.HEAL, 5, 100, 390, description = "A radiant guardian restores a great deal of health.", unlockLevel = 7),
        SpellCard("ancestral_grove", "Ancestral Grove", SpellSchool.LIFE, SpellCategory.HEAL_OVER_TIME, 5, 100, 180, dotPerTurn = 75, durationTurns = 3, description = "Ancient trees mend wounds over several turns.", unlockLevel = 8),
        SpellCard("world_tree", "World Tree's Wrath", SpellSchool.LIFE, SpellCategory.ATTACK_DOT, 7, 90, 350, dotPerTurn = 90, durationTurns = 3, description = "The roots of the world strike and bind the rival.", unlockLevel = 9),

        // UNIVERSAL ARCANE (Any wizard can wield!)
        SpellCard("tower_shield", "Tower Shield", SpellSchool.UNIVERSAL, SpellCategory.SHIELD, 0, 100, 50, description = "Blocks 50% of next incoming hit."),
        SpellCard("hex_trap", "Arcane Hex", SpellSchool.UNIVERSAL, SpellCategory.TRAP, 1, 100, 35, description = "Target takes +35% from next hit."),
        SpellCard("spirit_blade", "Arcane Blade", SpellSchool.UNIVERSAL, SpellCategory.BLADE, 0, 100, 25, description = "Next attack deals +25% damage."),
        SpellCard("quick_mend", "Wand Mend", SpellSchool.UNIVERSAL, SpellCategory.HEAL, 1, 100, 95, description = "Quickly restores 95 Health."),
    )

    private val spellById = allSpells.associateBy { it.id }

    fun findById(id: String): SpellCard? = spellById[id]

    fun findMentionedSpell(actionText: String): SpellCard? {
        val castMarkers = listOf(" cast ", " raised ", " placed ")
        val spellTextStart = castMarkers.mapNotNull { marker ->
            actionText.indexOf(marker, ignoreCase = true)
                .takeIf { it >= 0 }
                ?.plus(marker.length)
        }.minOrNull() ?: run {
            val fizzledMarker = actionText.indexOf("'s ", ignoreCase = true)
            if (fizzledMarker < 0 || !actionText.contains("FIZZLED", ignoreCase = true)) return null
            fizzledMarker + 3
        }
        val spellText = actionText.substring(spellTextStart)
        return allSpells.asSequence()
            .sortedByDescending { it.name.length }
            .firstOrNull { spellText.contains(it.name, ignoreCase = true) }
    }

    fun isUnlocked(spell: SpellCard, level: Int): Boolean = level >= spell.unlockLevel

    fun nextUnlocks(level: Int): Pair<Int, List<SpellCard>>? {
        val nextLevel = allSpells.asSequence()
            .map { it.unlockLevel }
            .filter { it > level }
            .minOrNull() ?: return null
        return nextLevel to allSpells.filter { it.unlockLevel == nextLevel }
    }

    fun defaultDeckFor(school: School): List<String> = when (school) {
        School.FIRE -> listOf(
            "fire_cat", "fire_cat", "fire_elf", "fire_elf",
            "sunbird", "sunbird", "meteor_strike",
            "fire_blade", "fire_blade", "fire_trap",
            "tower_shield", "tower_shield", "hex_trap", "quick_mend",
        )
        School.STORM -> listOf(
            "thunder_snake", "thunder_snake", "lightning_bats", "lightning_bats",
            "storm_shark", "storm_shark", "kraken",
            "storm_blade", "storm_blade", "storm_trap",
            "tower_shield", "tower_shield", "quick_mend", "hex_trap",
        )
        School.ICE -> listOf(
            "frost_beetle", "frost_beetle", "snow_serpent", "snow_serpent",
            "evil_snowman", "evil_snowman", "frost_giant",
            "ice_blade", "ice_blade", "ice_armor", "ice_armor",
            "tower_shield", "hex_trap", "quick_mend",
        )
        School.LIFE -> listOf(
            "imp", "imp", "leprechaun", "leprechaun",
            "fairy_heal", "fairy_heal", "satyr_heal", "regenerate",
            "life_blade", "life_blade", "tower_shield", "tower_shield",
            "hex_trap", "spirit_blade",
        )
    }

    const val MIN_DECK_SIZE = 8
    const val MAX_DECK_SIZE = 20
    const val MAX_COPIES_PER_CARD = 3
}
