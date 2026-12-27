package com.example.game

enum class GearSlot(val label: String) {
    HAT("Hat"),
    ROBE("Robe"),
    BOOTS("Boots"),
    WEAPON("Weapon"),
    TOME("Mage Book"),
}

enum class WeaponKind(val label: String) {
    STAFF("Staff"),
    WAND("Wand"),
}

enum class GearTier(
    val label: String,
    val rankOrder: Int,
) {
    APPRENTICE("Apprentice", 1),
    ADEPT("Adept", 2),
    MASTER("Master", 3),
    ARCHON("Archon", 4),
    MYTHIC("Mythic", 5),
}

data class GearBonuses(
    val maxHp: Int = 0,
    val damagePercent: Int = 0,
    val accuracy: Int = 0,
    val critChance: Int = 0,
    val powerPipChance: Int = 0,
    val shieldPercent: Int = 0,
    val healPercent: Int = 0,
    val piercePercent: Int = 0,
    val drainPercent: Int = 0,
    val startingExtraPips: Int = 0,
) {
    operator fun plus(other: GearBonuses): GearBonuses = GearBonuses(
        maxHp = maxHp + other.maxHp,
        damagePercent = damagePercent + other.damagePercent,
        accuracy = accuracy + other.accuracy,
        critChance = critChance + other.critChance,
        powerPipChance = powerPipChance + other.powerPipChance,
        shieldPercent = shieldPercent + other.shieldPercent,
        healPercent = healPercent + other.healPercent,
        piercePercent = piercePercent + other.piercePercent,
        drainPercent = drainPercent + other.drainPercent,
        startingExtraPips = startingExtraPips + other.startingExtraPips,
    )

    fun isEmpty(): Boolean =
        maxHp == 0 && damagePercent == 0 && accuracy == 0 && critChance == 0 &&
            powerPipChance == 0 && shieldPercent == 0 && healPercent == 0 &&
            piercePercent == 0 && drainPercent == 0 && startingExtraPips == 0

    fun toStatChips(): List<String> = buildList {
        if (maxHp > 0) add("+$maxHp HP")
        if (damagePercent > 0) add("+$damagePercent% DMG")
        if (accuracy > 0) add("+$accuracy% ACC")
        if (critChance > 0) add("+$critChance% CRIT")
        if (powerPipChance > 0) add("+$powerPipChance% P.PIP")
        if (shieldPercent > 0) add("+$shieldPercent% WARD")
        if (healPercent > 0) add("+$healPercent% HEAL")
        if (piercePercent > 0) add("+$piercePercent% PRC")
        if (drainPercent > 0) add("+$drainPercent% DRN")
        if (startingExtraPips > 0) add("+$startingExtraPips PIP")
    }
}

data class GearItem(
    val id: String,
    val name: String,
    val slot: GearSlot,
    val weaponKind: WeaponKind? = null,
    val tier: GearTier,
    val requiredSchool: School? = null,
    val priceShards: Int,
    val milestoneNote: String? = null,
    val bonuses: GearBonuses,
    val grantedSpellIds: List<String> = emptyList(),
    val description: String,
) {
    val slotLabel: String
        get() = weaponKind?.label ?: slot.label

    val isSchoolRestricted: Boolean
        get() = requiredSchool != null

    fun canBeEquippedBy(school: School): Boolean =
        requiredSchool == null || requiredSchool == school

    fun grantedSpells(): List<SpellCard> =
        grantedSpellIds.mapNotNull { ItemSpellCatalog.findById(it) ?: SpellCatalog.findById(it) }
}

/**
 * Exclusive battle spell cards unlocked by equipping specific higher-tier
 * gear, staffs, wands, and mage books.
 */
object ItemSpellCatalog {
    val allItemSpells: List<SpellCard> = listOf(
        SpellCard(
            id = "item_wand_spark",
            name = "Wand Spark",
            school = SpellSchool.ARCANE,
            category = SpellCategory.ATTACK,
            pipCost = 0,
            accuracy = 95,
            power = 65,
            traitTag = "WAND • 0 PIP",
            description = "Quick zero-pip wand bolt. Never resisted by any school.",
        ),
        SpellCard(
            id = "item_tome_ward",
            name = "Runic Page",
            school = SpellSchool.ARCANE,
            category = SpellCategory.SHIELD,
            pipCost = 0,
            accuracy = 100,
            power = 55,
            traitTag = "TOME • WARD",
            description = "Conjures a tome page blocking 55% of the next hit.",
        ),
        SpellCard(
            id = "item_astral_comet",
            name = "Astral Comet",
            school = SpellSchool.ARCANE,
            category = SpellCategory.ATTACK,
            target = SpellTarget.ALL_ENEMIES,
            pipCost = 3,
            accuracy = 90,
            power = 175,
            traitTag = "GEAR • AOE",
            description = "Universal 3-pip comet striking every enemy reliably.",
        ),
        SpellCard(
            id = "item_cinderflare_bolt",
            name = "Cinderflare Bolt",
            school = SpellSchool.PYROMANCY,
            category = SpellCategory.ATTACK_DOT,
            pipCost = 2,
            accuracy = 85,
            power = 165,
            dotPerTurn = 55,
            durationTurns = 2,
            traitTag = "STAFF • IGNITE",
            description = "Forged flame bolt scorching foes for 2 turns.",
        ),
        SpellCard(
            id = "item_frostguard_beam",
            name = "Frostguard Beam",
            school = SpellSchool.CRYOMANCY,
            category = SpellCategory.ATTACK,
            pipCost = 2,
            accuracy = 90,
            power = 170,
            bonusHeal = 0,
            traitTag = "TOME • CHILL",
            description = "Sharp glacial beam that primes Chilled with high accuracy.",
        ),
        SpellCard(
            id = "item_stormcall_arc",
            name = "Stormcall Arc",
            school = SpellSchool.ELECTROMANCY,
            category = SpellCategory.ATTACK,
            pipCost = 2,
            accuracy = 82,
            power = 225,
            traitTag = "WAND • SHOCK",
            description = "Overcharged wand lightning bolt with piercing burst power.",
        ),
        SpellCard(
            id = "item_chrono_reset",
            name = "Chrono Reset",
            school = SpellSchool.CHRONOMANCY,
            category = SpellCategory.TEMPORAL_SURGE,
            pipCost = 2,
            accuracy = 94,
            power = 120,
            bonusHeal = 110,
            bonusPip = 1,
            traitTag = "TOME • +1 PIP",
            description = "Rewinds impact wounds for +110 HP and refunds 1 Pip.",
        ),
        SpellCard(
            id = "item_titan_shatter",
            name = "Titan Shatter",
            school = SpellSchool.MYTHOMANCY,
            category = SpellCategory.PIERCE_ATTACK,
            pipCost = 3,
            accuracy = 88,
            power = 250,
            traitTag = "STAFF • PIERCE",
            description = "Earth-splitting staff strike ignoring 50% of wards.",
        ),
        SpellCard(
            id = "item_soulharvest_orb",
            name = "Soulharvest Orb",
            school = SpellSchool.NECROMANCY,
            category = SpellCategory.DRAIN,
            pipCost = 3,
            accuracy = 88,
            power = 215,
            traitTag = "WAND • DRAIN",
            description = "Spectral orb siphoning 50% of dealt damage back as HP.",
        ),
        SpellCard(
            id = "item_scales_of_fate",
            name = "Scales of Fate",
            school = SpellSchool.ARCANE,
            category = SpellCategory.ATTACK,
            pipCost = 2,
            accuracy = 92,
            power = 195,
            traitTag = "TOME • BALANCE",
            description = "Judgment burst with reliable accuracy and zero weakness.",
        ),
        SpellCard(
            id = "item_starweave_blade",
            name = "Starweave Charm",
            school = SpellSchool.ARCANE,
            category = SpellCategory.BLADE,
            pipCost = 0,
            accuracy = 100,
            power = 45,
            traitTag = "GEAR • CHARM",
            description = "Next spell of any school deals +45% damage.",
        ),
        SpellCard(
            id = "item_mythic_cataclysm",
            name = "Spire Cataclysm",
            school = SpellSchool.ARCANE,
            category = SpellCategory.ATTACK,
            target = SpellTarget.ALL_ENEMIES,
            pipCost = 4,
            accuracy = 90,
            power = 255,
            traitTag = "MYTHIC • AOE",
            description = "Mythic-tier astral storm hitting every enemy unconditionally.",
        ),
    )

    private val byId = allItemSpells.associateBy { it.id }

    fun findById(id: String): SpellCard? = byId[id]
}

object GearCatalog {
    val allItems: List<GearItem> = listOf(
        // ============================================================
        // HATS — Universal & School-Specific (Ascending Tiers)
        // ============================================================
        GearItem(
            id = "hat_traveler_hood",
            name = "Traveler's Hood",
            slot = GearSlot.HAT,
            tier = GearTier.APPRENTICE,
            requiredSchool = null,
            priceShards = 65,
            bonuses = GearBonuses(maxHp = 60, accuracy = 3),
            description = "Sturdy universal hood for apprentice duelists of any school.",
        ),
        GearItem(
            id = "hat_runic_circlet",
            name = "Runic Circlet",
            slot = GearSlot.HAT,
            tier = GearTier.ADEPT,
            requiredSchool = null,
            priceShards = 140,
            bonuses = GearBonuses(maxHp = 110, damagePercent = 6, accuracy = 5),
            description = "Balanced silver band amplifying focus across all seven schools.",
        ),
        GearItem(
            id = "hat_celestial_crown",
            name = "Celestial Crown",
            slot = GearSlot.HAT,
            tier = GearTier.ARCHON,
            requiredSchool = null,
            priceShards = 340,
            bonuses = GearBonuses(maxHp = 210, damagePercent = 12, critChance = 8, powerPipChance = 8),
            grantedSpellIds = listOf("item_starweave_blade"),
            description = "Star-forged crown granting +45% universal Starweave Charm.",
        ),
        GearItem(
            id = "hat_pyro_cinderhelm",
            name = "Cindercrest Hat",
            slot = GearSlot.HAT,
            tier = GearTier.MASTER,
            requiredSchool = School.PYROMANCY,
            priceShards = 230,
            bonuses = GearBonuses(maxHp = 155, damagePercent = 14, accuracy = 6, critChance = 6),
            description = "Pyromancy-only helm tuned for blazing precision and crit spikes.",
        ),
        GearItem(
            id = "hat_cryo_frostcrown",
            name = "Frostguard Helm",
            slot = GearSlot.HAT,
            tier = GearTier.MASTER,
            requiredSchool = School.CRYOMANCY,
            priceShards = 230,
            bonuses = GearBonuses(maxHp = 225, shieldPercent = 10, damagePercent = 8, powerPipChance = 6),
            description = "Cryomancy-only visor reinforcing wards and vitality.",
        ),
        GearItem(
            id = "hat_electro_voltcap",
            name = "Voltspire Cap",
            slot = GearSlot.HAT,
            tier = GearTier.MASTER,
            requiredSchool = School.ELECTROMANCY,
            priceShards = 240,
            bonuses = GearBonuses(maxHp = 125, damagePercent = 16, accuracy = 8, critChance = 8),
            description = "Electromancy-only hood stabilizing volatile lightning spells.",
        ),
        GearItem(
            id = "hat_chrono_diadem",
            name = "Hourglass Diadem",
            slot = GearSlot.HAT,
            tier = GearTier.MASTER,
            requiredSchool = School.CHRONOMANCY,
            priceShards = 230,
            bonuses = GearBonuses(maxHp = 185, healPercent = 14, powerPipChance = 8, accuracy = 5),
            description = "Chronomancy-only diadem enhancing restoration and pip tempo.",
        ),
        GearItem(
            id = "hat_myth_laurel",
            name = "Titan's Laurel",
            slot = GearSlot.HAT,
            tier = GearTier.MASTER,
            requiredSchool = School.MYTHOMANCY,
            priceShards = 235,
            bonuses = GearBonuses(maxHp = 165, damagePercent = 12, piercePercent = 12, accuracy = 6),
            description = "Mythomancy-only crest crushing stubborn enemy wards.",
        ),
        GearItem(
            id = "hat_necro_shroud",
            name = "Reaper's Shroud",
            slot = GearSlot.HAT,
            tier = GearTier.MASTER,
            requiredSchool = School.NECROMANCY,
            priceShards = 240,
            bonuses = GearBonuses(maxHp = 170, damagePercent = 11, drainPercent = 10, critChance = 5),
            description = "Necromancy-only cowl deepening every soul drain.",
        ),
        GearItem(
            id = "hat_arcane_mitre",
            name = "Equinox Mitre",
            slot = GearSlot.HAT,
            tier = GearTier.MASTER,
            requiredSchool = School.ARCANE,
            priceShards = 235,
            bonuses = GearBonuses(maxHp = 180, damagePercent = 10, accuracy = 7, powerPipChance = 9),
            description = "Arcane-only mitre keeping pips and balance perfectly steady.",
        ),

        // ============================================================
        // ROBES — Universal & School-Specific (Ascending Tiers)
        // ============================================================
        GearItem(
            id = "robe_initiate_cloak",
            name = "Initiate's Cloak",
            slot = GearSlot.ROBE,
            tier = GearTier.APPRENTICE,
            requiredSchool = null,
            priceShards = 75,
            bonuses = GearBonuses(maxHp = 95, shieldPercent = 4),
            description = "Lightweight woven robe open to wizards of every school.",
        ),
        GearItem(
            id = "robe_wardweave_mantle",
            name = "Wardweave Mantle",
            slot = GearSlot.ROBE,
            tier = GearTier.ADEPT,
            requiredSchool = null,
            priceShards = 165,
            bonuses = GearBonuses(maxHp = 165, shieldPercent = 7, damagePercent = 6, powerPipChance = 5),
            description = "Universal battle mantle reinforcing both defense and output.",
        ),
        GearItem(
            id = "robe_obsidian_archon",
            name = "Obsidian Archon Robe",
            slot = GearSlot.ROBE,
            tier = GearTier.ARCHON,
            requiredSchool = null,
            priceShards = 390,
            milestoneNote = "Spire Floor 6 Drop",
            bonuses = GearBonuses(maxHp = 290, damagePercent = 14, shieldPercent = 8, powerPipChance = 10, startingExtraPips = 1),
            grantedSpellIds = listOf("item_astral_comet"),
            description = "Grand universal robe granting +1 Starting Pip and Astral Comet.",
        ),
        GearItem(
            id = "robe_pyro_inferno",
            name = "Inferno Vestment",
            slot = GearSlot.ROBE,
            tier = GearTier.MASTER,
            requiredSchool = School.PYROMANCY,
            priceShards = 260,
            bonuses = GearBonuses(maxHp = 220, damagePercent = 15, critChance = 7, powerPipChance = 7),
            description = "Pyromancy-only vestment stoking relentless ember bursts.",
        ),
        GearItem(
            id = "robe_cryo_glacier",
            name = "Permafrost Plate",
            slot = GearSlot.ROBE,
            tier = GearTier.MASTER,
            requiredSchool = School.CRYOMANCY,
            priceShards = 260,
            bonuses = GearBonuses(maxHp = 310, shieldPercent = 14, damagePercent = 8, accuracy = 5),
            description = "Cryomancy-only armor built to outlast multi-boss gauntlets.",
        ),
        GearItem(
            id = "robe_electro_tempest",
            name = "Tempest Coat",
            slot = GearSlot.ROBE,
            tier = GearTier.MASTER,
            requiredSchool = School.ELECTROMANCY,
            priceShards = 265,
            bonuses = GearBonuses(maxHp = 185, damagePercent = 18, accuracy = 7, critChance = 9),
            description = "Electromancy-only coat built for devastating lightning finishers.",
        ),
        GearItem(
            id = "robe_chrono_timeless",
            name = "Timeless Vestment",
            slot = GearSlot.ROBE,
            tier = GearTier.MASTER,
            requiredSchool = School.CHRONOMANCY,
            priceShards = 260,
            bonuses = GearBonuses(maxHp = 250, healPercent = 16, shieldPercent = 7, powerPipChance = 8),
            description = "Chronomancy-only robe amplifying every heal and ward.",
        ),
        GearItem(
            id = "robe_myth_colossus",
            name = "Colossus Brigandine",
            slot = GearSlot.ROBE,
            tier = GearTier.MASTER,
            requiredSchool = School.MYTHOMANCY,
            priceShards = 265,
            bonuses = GearBonuses(maxHp = 235, damagePercent = 13, piercePercent = 15, accuracy = 6),
            description = "Mythomancy-only armor that shreds enemy wards effortlessly.",
        ),
        GearItem(
            id = "robe_necro_graveweave",
            name = "Graveweave Raiment",
            slot = GearSlot.ROBE,
            tier = GearTier.MASTER,
            requiredSchool = School.NECROMANCY,
            priceShards = 265,
            bonuses = GearBonuses(maxHp = 240, damagePercent = 12, drainPercent = 12, powerPipChance = 7),
            description = "Necromancy-only robe fueling massive siphon recovery.",
        ),
        GearItem(
            id = "robe_arcane_sovereign",
            name = "Sandscape Mantle",
            slot = GearSlot.ROBE,
            tier = GearTier.MASTER,
            requiredSchool = School.ARCANE,
            priceShards = 260,
            bonuses = GearBonuses(maxHp = 245, damagePercent = 11, accuracy = 7, shieldPercent = 6, powerPipChance = 10),
            description = "Arcane-only robe granting balanced mastery across all duels.",
        ),

        // ============================================================
        // BOOTS — Universal & School-Specific (Ascending Tiers)
        // ============================================================
        GearItem(
            id = "boots_wayfarer",
            name = "Wayfarer Boots",
            slot = GearSlot.BOOTS,
            tier = GearTier.APPRENTICE,
            requiredSchool = null,
            priceShards = 60,
            bonuses = GearBonuses(maxHp = 50, powerPipChance = 5),
            description = "Comfortable universal boots keeping pip generation steady.",
        ),
        GearItem(
            id = "boots_runic_striders",
            name = "Runic Striders",
            slot = GearSlot.BOOTS,
            tier = GearTier.ADEPT,
            requiredSchool = null,
            priceShards = 135,
            bonuses = GearBonuses(maxHp = 95, powerPipChance = 9, accuracy = 4),
            description = "Enchanted striders worn by any school for brisk pip tempo.",
        ),
        GearItem(
            id = "boots_pyro_ashwalkers",
            name = "Ashwalker Greaves",
            slot = GearSlot.BOOTS,
            tier = GearTier.MASTER,
            requiredSchool = School.PYROMANCY,
            priceShards = 210,
            bonuses = GearBonuses(maxHp = 135, damagePercent = 10, powerPipChance = 10, critChance = 6),
            description = "Pyromancy-only boots stoked with volcanic acceleration.",
        ),
        GearItem(
            id = "boots_cryo_glaciertreads",
            name = "Glacier Treads",
            slot = GearSlot.BOOTS,
            tier = GearTier.MASTER,
            requiredSchool = School.CRYOMANCY,
            priceShards = 210,
            bonuses = GearBonuses(maxHp = 190, shieldPercent = 9, powerPipChance = 9),
            description = "Cryomancy-only treads anchored solidly against heavy hits.",
        ),
        GearItem(
            id = "boots_astral_steppers",
            name = "Archon Windstriders",
            slot = GearSlot.BOOTS,
            tier = GearTier.ARCHON,
            requiredSchool = null,
            priceShards = 310,
            milestoneNote = "Embervault Clear",
            bonuses = GearBonuses(maxHp = 185, damagePercent = 9, accuracy = 6, powerPipChance = 12, startingExtraPips = 1),
            description = "Universal Archon boots granting +1 Starting Pip every duel.",
        ),

        // ============================================================
        // STAFFS (Weapon Subtype) — Universal & School-Specific
        // ============================================================
        GearItem(
            id = "staff_oak_apprentice",
            name = "Oak Greatstaff",
            slot = GearSlot.WEAPON,
            weaponKind = WeaponKind.STAFF,
            tier = GearTier.APPRENTICE,
            requiredSchool = null,
            priceShards = 90,
            bonuses = GearBonuses(damagePercent = 6, maxHp = 40),
            grantedSpellIds = listOf("item_wand_spark"),
            description = "Universal starter staff unlocking 0-pip Wand Spark.",
        ),
        GearItem(
            id = "staff_starweaver",
            name = "Starweaver's Greatstaff",
            slot = GearSlot.WEAPON,
            weaponKind = WeaponKind.STAFF,
            tier = GearTier.ARCHON,
            requiredSchool = null,
            priceShards = 410,
            bonuses = GearBonuses(damagePercent = 16, accuracy = 7, critChance = 8, startingExtraPips = 1),
            grantedSpellIds = listOf("item_astral_comet", "item_starweave_blade"),
            description = "Universal Archon staff unlocking Astral Comet & Starweave Charm.",
        ),
        GearItem(
            id = "staff_pyro_cinder",
            name = "Cinder Phoenix Staff",
            slot = GearSlot.WEAPON,
            weaponKind = WeaponKind.STAFF,
            tier = GearTier.MASTER,
            requiredSchool = School.PYROMANCY,
            priceShards = 290,
            bonuses = GearBonuses(damagePercent = 16, critChance = 9, powerPipChance = 8),
            grantedSpellIds = listOf("item_cinderflare_bolt"),
            description = "Pyromancy-only staff granting the scorching Cinderflare Bolt.",
        ),
        GearItem(
            id = "staff_myth_titan",
            name = "Titan Rune Staff",
            slot = GearSlot.WEAPON,
            weaponKind = WeaponKind.STAFF,
            tier = GearTier.MASTER,
            requiredSchool = School.MYTHOMANCY,
            priceShards = 295,
            bonuses = GearBonuses(damagePercent = 15, piercePercent = 18, accuracy = 6),
            grantedSpellIds = listOf("item_titan_shatter"),
            description = "Mythomancy-only staff granting shield-shattering Titan Shatter.",
        ),
        GearItem(
            id = "staff_spire_sovereign",
            name = "Spire Sovereign Staff",
            slot = GearSlot.WEAPON,
            weaponKind = WeaponKind.STAFF,
            tier = GearTier.MYTHIC,
            requiredSchool = null,
            priceShards = 680,
            milestoneNote = "Astral Spire Floor 12",
            bonuses = GearBonuses(
                maxHp = 180, damagePercent = 24, accuracy = 10, critChance = 12,
                powerPipChance = 12, startingExtraPips = 1,
            ),
            grantedSpellIds = listOf("item_mythic_cataclysm", "item_starweave_blade"),
            description = "Mythic universal greatstaff unlocking the Spire Cataclysm AOE.",
        ),

        // ============================================================
        // WANDS (Weapon Subtype) — Universal & School-Specific
        // ============================================================
        GearItem(
            id = "wand_astral_twig",
            name = "Astral Spark Wand",
            slot = GearSlot.WEAPON,
            weaponKind = WeaponKind.WAND,
            tier = GearTier.APPRENTICE,
            requiredSchool = null,
            priceShards = 80,
            bonuses = GearBonuses(accuracy = 5, powerPipChance = 5),
            grantedSpellIds = listOf("item_wand_spark"),
            description = "Nimble universal wand adding accuracy and 0-pip Wand Spark.",
        ),
        GearItem(
            id = "wand_electro_voltspire",
            name = "Voltspire Wand",
            slot = GearSlot.WEAPON,
            weaponKind = WeaponKind.WAND,
            tier = GearTier.MASTER,
            requiredSchool = School.ELECTROMANCY,
            priceShards = 285,
            bonuses = GearBonuses(damagePercent = 19, accuracy = 9, critChance = 10),
            grantedSpellIds = listOf("item_stormcall_arc"),
            description = "Electromancy-only wand unlocking high-voltage Stormcall Arc.",
        ),
        GearItem(
            id = "wand_necro_lichbone",
            name = "Lichbone Wand",
            slot = GearSlot.WEAPON,
            weaponKind = WeaponKind.WAND,
            tier = GearTier.MASTER,
            requiredSchool = School.NECROMANCY,
            priceShards = 290,
            bonuses = GearBonuses(damagePercent = 14, drainPercent = 15, powerPipChance = 8),
            grantedSpellIds = listOf("item_soulharvest_orb"),
            description = "Necromancy-only wand granting life-siphoning Soulharvest Orb.",
        ),
        GearItem(
            id = "wand_prism_archon",
            name = "Prism Archon Wand",
            slot = GearSlot.WEAPON,
            weaponKind = WeaponKind.WAND,
            tier = GearTier.ARCHON,
            requiredSchool = null,
            priceShards = 370,
            bonuses = GearBonuses(damagePercent = 13, accuracy = 10, powerPipChance = 10, critChance = 9),
            grantedSpellIds = listOf("item_wand_spark", "item_scales_of_fate"),
            description = "Universal Archon wand granting Wand Spark & Scales of Fate.",
        ),

        // ============================================================
        // MAGE BOOKS / TOMES — Universal & School-Specific
        // ============================================================
        GearItem(
            id = "tome_traveler_grimoire",
            name = "Traveler's Spellbook",
            slot = GearSlot.TOME,
            tier = GearTier.APPRENTICE,
            requiredSchool = null,
            priceShards = 85,
            bonuses = GearBonuses(maxHp = 55, shieldPercent = 5, accuracy = 3),
            grantedSpellIds = listOf("item_tome_ward"),
            description = "Starter universal mage book adding 0-pip Runic Page ward.",
        ),
        GearItem(
            id = "tome_adept_codex",
            name = "Adept's Codex",
            slot = GearSlot.TOME,
            tier = GearTier.ADEPT,
            requiredSchool = null,
            priceShards = 175,
            bonuses = GearBonuses(maxHp = 100, damagePercent = 7, powerPipChance = 7, healPercent = 8),
            grantedSpellIds = listOf("item_tome_ward", "item_starweave_blade"),
            description = "Reliable universal tome adding Runic Page & Starweave Charm.",
        ),
        GearItem(
            id = "tome_cryo_glacier",
            name = "Glacier Runebook",
            slot = GearSlot.TOME,
            tier = GearTier.MASTER,
            requiredSchool = School.CRYOMANCY,
            priceShards = 275,
            bonuses = GearBonuses(maxHp = 180, shieldPercent = 12, accuracy = 7),
            grantedSpellIds = listOf("item_frostguard_beam"),
            description = "Cryomancy-only mage book unlocking Frostguard Beam.",
        ),
        GearItem(
            id = "tome_chrono_hourglass",
            name = "Chrono Hourglass Tome",
            slot = GearSlot.TOME,
            tier = GearTier.MASTER,
            requiredSchool = School.CHRONOMANCY,
            priceShards = 285,
            milestoneNote = "Crypt of Echoes Clear",
            bonuses = GearBonuses(maxHp = 150, healPercent = 18, powerPipChance = 10, startingExtraPips = 1),
            grantedSpellIds = listOf("item_chrono_reset"),
            description = "Chronomancy-only tome unlocking +1 Pip refund Chrono Reset.",
        ),
        GearItem(
            id = "tome_arcane_equinox",
            name = "Equinox Balance Tome",
            slot = GearSlot.TOME,
            tier = GearTier.MASTER,
            requiredSchool = School.ARCANE,
            priceShards = 285,
            milestoneNote = "Sands Tower Floor 8",
            bonuses = GearBonuses(maxHp = 140, damagePercent = 13, accuracy = 8, powerPipChance = 10, shieldPercent = 6),
            grantedSpellIds = listOf("item_scales_of_fate", "item_tome_ward"),
            description = "Arcane-only grimoire granting Scales of Fate & Runic Page.",
        ),
        GearItem(
            id = "tome_mythic_astral",
            name = "Codex of the Convergence",
            slot = GearSlot.TOME,
            tier = GearTier.MYTHIC,
            requiredSchool = null,
            priceShards = 640,
            bonuses = GearBonuses(
                maxHp = 220, damagePercent = 18, accuracy = 10, healPercent = 12,
                shieldPercent = 10, powerPipChance = 14, startingExtraPips = 1,
            ),
            grantedSpellIds = listOf("item_mythic_cataclysm", "item_chrono_reset"),
            description = "Mythic universal mage book unlocking Spire Cataclysm & Chrono Reset.",
        ),
    )

    private val byId = allItems.associateBy { it.id }

    fun findById(id: String): GearItem? = byId[id]
}
