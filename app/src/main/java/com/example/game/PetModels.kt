package com.example.game

import androidx.annotation.DrawableRes
import com.example.R

data class PetMagicStats(
    val power: Int,          // Bonus % spell damage
    val guard: Int,          // Bonus % shield & flat HP
    val focus: Int,          // Bonus % accuracy & crit chance
    val pipSynergy: Int,     // Bonus % power pip chance
    val hpBonus: Int = 0,
    val shieldBonus: Int = 0,
    val accuracyBonus: Int = 0,
    val critBonus: Int = 0,
) {
    fun toStatChips(): List<String> = buildList {
        if (hpBonus > 0) add("+$hpBonus HP")
        if (power > 0) add("+$power% DMG")
        if (shieldBonus > 0) add("+$shieldBonus% WARD")
        if (accuracyBonus > 0) add("+$accuracyBonus% ACC")
        if (critBonus > 0) add("+$critBonus% CRIT")
        if (pipSynergy > 0) add("+$pipSynergy% P.PIP")
    }
}

data class PetAbility(
    val id: String,
    val name: String,
    val pipCost: Int,         // Number of the PLAYER'S pips consumed to invoke this Pet in battle
    val cooldownRounds: Int,  // Rounds before pet can channel pips again
    val effectSummary: String,
    val spellSchool: SpellSchool,
    val category: SpellCategory,
    val power: Int,
    val bonusHeal: Int = 0,
    val dotPerTurn: Int = 0,
    val durationTurns: Int = 0,
    val targetAllEnemies: Boolean = false,
) {
    fun toBattleSpell(): SpellCard = SpellCard(
        id = "pet_act_$id",
        name = name,
        school = spellSchool,
        category = category,
        target = when {
            category == SpellCategory.HEAL ||
                category == SpellCategory.HEAL_OVER_TIME ||
                category == SpellCategory.BLADE ||
                category == SpellCategory.SHIELD -> SpellTarget.SELF
            targetAllEnemies -> SpellTarget.ALL_ENEMIES
            else -> SpellTarget.SINGLE_ENEMY
        },
        pipCost = pipCost,
        accuracy = 100, // Pet assists channeling player pips never fizzle
        power = power,
        dotPerTurn = dotPerTurn,
        durationTurns = durationTurns,
        bonusHeal = bonusHeal,
        traitTag = "PET • ${pipCost} PIP",
        description = effectSummary,
    )
}

data class PetDef(
    val id: String,
    val name: String,
    val typeLabel: String,
    val school: School,
    val rarity: String,
    val pricePetShards: Int,
    @DrawableRes val portraitRes: Int,
    val animatedGifAsset: String?,
    val magicStats: PetMagicStats,
    val grantedSpellIds: List<String>,
    val activeAbility: PetAbility,
    val lore: String,
) {
    fun grantedSpells(): List<SpellCard> =
        grantedSpellIds.mapNotNull { PetSpellCatalog.findById(it) ?: SpellCatalog.findById(it) }
}

object PetSpellCatalog {
    val allPetSpells: List<SpellCard> = listOf(
        SpellCard(
            id = "pet_octo_surge",
            name = "Octo Volt Bubble",
            school = SpellSchool.ELECTROMANCY,
            category = SpellCategory.ATTACK,
            pipCost = 2,
            accuracy = 88,
            power = 185,
            traitTag = "PET • SHOCK",
            description = "Goggled Octo-Pet launches crackling brine bubbles, priming Charged.",
        ),
        SpellCard(
            id = "pet_doll_stitch_hex",
            name = "Stitchbreak Hex",
            school = SpellSchool.MYTHOMANCY,
            category = SpellCategory.PIERCE_ATTACK,
            pipCost = 2,
            accuracy = 88,
            power = 175,
            traitTag = "PET • PIERCE",
            description = "Stitched Winged Doll tears right through 50% of enemy shields.",
        ),
        SpellCard(
            id = "pet_cat_grin_siphon",
            name = "Cheshire Siphon",
            school = SpellSchool.NECROMANCY,
            category = SpellCategory.DRAIN,
            pipCost = 2,
            accuracy = 88,
            power = 170,
            traitTag = "PET • DRAIN",
            description = "Cheshire Web-Cat strikes from the shadows and drains 50% as HP.",
        ),
        SpellCard(
            id = "pet_rising_phoenix",
            name = "Rising Phoenix",
            school = SpellSchool.PYROMANCY,
            category = SpellCategory.ATTACK_DOT,
            pipCost = 3,
            accuracy = 86,
            power = 215,
            dotPerTurn = 55,
            durationTurns = 2,
            traitTag = "SUMMON • BURN",
            description = "Summons the Rising Phoenix! Scorches foes with roaring afterburn.",
        ),
        SpellCard(
            id = "pet_all_seeing_gaze",
            name = "All-Seeing Gaze",
            school = SpellSchool.ARCANE,
            category = SpellCategory.ATTACK,
            pipCost = 2,
            accuracy = 94,
            power = 205,
            traitTag = "SUMMON • NEUTRAL",
            description = "The All-Seeing Eye pierces fate with high-accuracy unresisted damage.",
        ),
        SpellCard(
            id = "pet_spore_mending",
            name = "Spore Mending",
            school = SpellSchool.CHRONOMANCY,
            category = SpellCategory.HEAL_OVER_TIME,
            pipCost = 2,
            accuracy = 96,
            power = 130,
            dotPerTurn = 45,
            durationTurns = 2,
            traitTag = "PET • REGEN",
            description = "Warm forest spores restore 130 HP plus 45 HP/turn for 2 rounds.",
        ),
    )

    private val byId = allPetSpells.associateBy { it.id }
    fun findById(id: String): SpellCard? = byId[id]
}

object PetCatalog {
    val allPets: List<PetDef> = listOf(
        PetDef(
            id = "pet_goggled_octo",
            name = "Goggled Octo-Pet",
            typeLabel = "Hydro-Tech",
            school = School.ELECTROMANCY,
            rarity = "Rare",
            pricePetShards = 90,
            portraitRes = R.drawable.img_pet_octo,
            animatedGifAsset = "sprites/anim_pet_octo.gif",
            magicStats = PetMagicStats(
                power = 8,
                guard = 5,
                focus = 8,
                pipSynergy = 7,
                hpBonus = 60,
                shieldBonus = 4,
                accuracyBonus = 5,
                critBonus = 4,
            ),
            grantedSpellIds = listOf("pet_octo_surge"),
            activeAbility = PetAbility(
                id = "octo_arc_pulse",
                name = "Bubble Arc Pulse",
                pipCost = 2,
                cooldownRounds = 2,
                effectSummary = "Uses 2 of your pips: guaranteed 170 Electromancy hit that shocks all foes.",
                spellSchool = SpellSchool.ELECTROMANCY,
                category = SpellCategory.ATTACK,
                power = 170,
                targetAllEnemies = true,
            ),
            lore = "A curious brass-goggled cephalopod that stabilizes volatile storm magic.",
        ),
        PetDef(
            id = "pet_winged_doll",
            name = "Stitched Winged Doll",
            typeLabel = "Fae-Construct",
            school = School.MYTHOMANCY,
            rarity = "Rare",
            pricePetShards = 110,
            portraitRes = R.drawable.img_pet_winged_doll,
            animatedGifAsset = "sprites/anim_pet_winged_doll.gif",
            magicStats = PetMagicStats(
                power = 9,
                guard = 7,
                focus = 7,
                pipSynergy = 5,
                hpBonus = 75,
                shieldBonus = 6,
                accuracyBonus = 4,
                critBonus = 5,
            ),
            grantedSpellIds = listOf("pet_doll_stitch_hex"),
            activeAbility = PetAbility(
                id = "doll_unravel_ward",
                name = "Button-Stitch Pierce",
                pipCost = 1,
                cooldownRounds = 2,
                effectSummary = "Uses 1 of your pip: guaranteed 125 Myth strike ignoring 50% of shields.",
                spellSchool = SpellSchool.MYTHOMANCY,
                category = SpellCategory.PIERCE_ATTACK,
                power = 125,
            ),
            lore = "Sewn from enchanted parchment and gossamer wings, it snips enemy wards apart.",
        ),
        PetDef(
            id = "pet_cheshire_cat",
            name = "Cheshire Web-Cat",
            typeLabel = "Shadow-Fae",
            school = School.NECROMANCY,
            rarity = "Epic",
            pricePetShards = 130,
            portraitRes = R.drawable.img_pet_cheshire_cat,
            animatedGifAsset = "sprites/anim_pet_cheshire_cat.gif",
            magicStats = PetMagicStats(
                power = 10,
                guard = 6,
                focus = 9,
                pipSynergy = 8,
                hpBonus = 70,
                shieldBonus = 4,
                accuracyBonus = 5,
                critBonus = 7,
            ),
            grantedSpellIds = listOf("pet_cat_grin_siphon"),
            activeAbility = PetAbility(
                id = "cat_shadow_feast",
                name = "Grin Feast",
                pipCost = 2,
                cooldownRounds = 2,
                effectSummary = "Uses 2 of your pips: guaranteed 185 Necromancy hit draining 50% as HP.",
                spellSchool = SpellSchool.NECROMANCY,
                category = SpellCategory.DRAIN,
                power = 185,
            ),
            lore = "Grinning across webbed wings, this violet feline feasts on hexes and shadows.",
        ),
        PetDef(
            id = "pet_sporeling_sprite",
            name = "Sporeling Sprite",
            typeLabel = "Forest Spirit",
            school = School.CHRONOMANCY,
            rarity = "Rare",
            pricePetShards = 100,
            portraitRes = R.drawable.img_enemy_spore_guardian,
            animatedGifAsset = "sprites/anim_enemy_spore_guardian.gif",
            magicStats = PetMagicStats(
                power = 5,
                guard = 12,
                focus = 6,
                pipSynergy = 6,
                hpBonus = 115,
                shieldBonus = 8,
                accuracyBonus = 4,
                critBonus = 2,
            ),
            grantedSpellIds = listOf("pet_spore_mending"),
            activeAbility = PetAbility(
                id = "spore_dew_bloom",
                name = "Lantern Dew Bloom",
                pipCost = 1,
                cooldownRounds = 2,
                effectSummary = "Uses 1 of your pip: restores 155 HP immediately with zero fizzle risk.",
                spellSchool = SpellSchool.CHRONOMANCY,
                category = SpellCategory.HEAL,
                power = 155,
            ),
            lore = "A glowing mushroom companion carrying warm rain-lantern healing essence.",
        ),
        PetDef(
            id = "pet_all_seeing_eye",
            name = "All-Seeing Watcher",
            typeLabel = "Astral Eye",
            school = School.ARCANE,
            rarity = "Epic",
            pricePetShards = 150,
            portraitRes = R.drawable.img_spell_all_seeing_eye,
            animatedGifAsset = "sprites/anim_spell_all_seeing_eye.gif",
            magicStats = PetMagicStats(
                power = 9,
                guard = 9,
                focus = 12,
                pipSynergy = 9,
                hpBonus = 85,
                shieldBonus = 7,
                accuracyBonus = 8,
                critBonus = 5,
            ),
            grantedSpellIds = listOf("pet_all_seeing_gaze"),
            activeAbility = PetAbility(
                id = "eye_equilibrium_beam",
                name = "Oracle Equilibrium",
                pipCost = 2,
                cooldownRounds = 3,
                effectSummary = "Uses 2 of your pips: guaranteed 180 neutral hit & triggers Equilibrium.",
                spellSchool = SpellSchool.ARCANE,
                category = SpellCategory.ATTACK,
                power = 180,
            ),
            lore = "An ancient winged eye orbiting a rune wheel, guiding every spell to its mark.",
        ),
        PetDef(
            id = "pet_phoenix_chick",
            name = "Rising Phoenix",
            typeLabel = "Mythic Avian",
            school = School.PYROMANCY,
            rarity = "Mythic",
            pricePetShards = 160,
            portraitRes = R.drawable.img_spell_phoenix,
            animatedGifAsset = "sprites/anim_spell_phoenix.gif",
            magicStats = PetMagicStats(
                power = 14,
                guard = 6,
                focus = 8,
                pipSynergy = 10,
                hpBonus = 80,
                shieldBonus = 4,
                accuracyBonus = 5,
                critBonus = 8,
            ),
            grantedSpellIds = listOf("pet_rising_phoenix"),
            activeAbility = PetAbility(
                id = "phoenix_solar_flare",
                name = "Solar Rebirth",
                pipCost = 2,
                cooldownRounds = 3,
                effectSummary = "Uses 2 of your pips: 195 Fire AOE + 45/turn burn & +50 HP to caster.",
                spellSchool = SpellSchool.PYROMANCY,
                category = SpellCategory.ATTACK_DOT,
                power = 195,
                dotPerTurn = 45,
                durationTurns = 2,
                bonusHeal = 50,
                targetAllEnemies = true,
            ),
            lore = "Summoned directly from embers, it surges back whenever you feed it your pips.",
        ),
    )

    private val byId = allPets.associateBy { it.id }
    fun findById(id: String): PetDef? = byId[id]
}

data class PetGuildRequirement(
    val id: String,
    val title: String,
    val progressLabel: String,
    val met: Boolean,
)

object PetGuildRules {
    fun requirementsFor(profile: WizardProfile): List<PetGuildRequirement> {
        val wins = profile.wins.toInt()
        val stageCleared = profile.soloCleared.toInt()
        val upgrades = profile.parsedUpgrades.size
        val gearCount = profile.ownedGearIds.size
        val reactions = profile.parsedCareerCounters[CounterKeys.REACTIONS] ?: 0
        val craftedOrReacted = upgrades > 0 || gearCount > 0 || reactions >= 2

        return listOf(
            PetGuildRequirement(
                id = "req_win_duel",
                title = "Win at least 1 duel",
                progressLabel = "${wins.coerceAtMost(1)} / 1",
                met = wins >= 1,
            ),
            PetGuildRequirement(
                id = "req_stage_or_level",
                title = "Clear Stage I or reach Level 2",
                progressLabel = if (stageCleared >= 1 || profile.level >= 2) "Complete" else "Stage $stageCleared / Lvl ${profile.level}",
                met = stageCleared >= 1 || profile.level >= 2,
            ),
            PetGuildRequirement(
                id = "req_craft_gear_react",
                title = "Upgrade a card, buy gear, or trigger 2 reactions",
                progressLabel = when {
                    upgrades > 0 -> "$upgrades Upgrade(s)"
                    gearCount > 0 -> "$gearCount Gear Owned"
                    else -> "${reactions.coerceAtMost(2)} / 2 Reactions"
                },
                met = craftedOrReacted,
            ),
        )
    }

    fun canUnlock(profile: WizardProfile): Boolean =
        requirementsFor(profile).all { it.met }
}

/**
 * Helper mapping spell IDs to custom summon artwork/GIFs when inspecting spells
 * or triggering high-tier bursts.
 */
object CustomArtRegistry {
    fun spriteForSpell(spell: SpellCard): Pair<String?, Int>? = when (spell.id) {
        "phoenix_pyre", "pet_rising_phoenix", "sunbird_flare" ->
            "sprites/anim_spell_phoenix.gif" to R.drawable.img_spell_phoenix
        "judgment_orb", "astral_decree", "pet_all_seeing_gaze", "scarab_glyph" ->
            "sprites/anim_spell_all_seeing_eye.gif" to R.drawable.img_spell_all_seeing_eye
        "pet_octo_surge" ->
            "sprites/anim_pet_octo.gif" to R.drawable.img_pet_octo
        "pet_doll_stitch_hex" ->
            "sprites/anim_pet_winged_doll.gif" to R.drawable.img_pet_winged_doll
        "pet_cat_grin_siphon" ->
            "sprites/anim_pet_cheshire_cat.gif" to R.drawable.img_pet_cheshire_cat
        "pet_spore_mending" ->
            "sprites/anim_enemy_spore_guardian.gif" to R.drawable.img_enemy_spore_guardian
        else -> null
    }

    fun animatedGifForPortrait(@DrawableRes portraitRes: Int?): String? = when (portraitRes) {
        R.drawable.img_boss_hollow_queen -> "sprites/anim_boss_hollow_queen.gif"
        R.drawable.img_enemy_spore_guardian -> "sprites/anim_enemy_spore_guardian.gif"
        R.drawable.img_pet_octo -> "sprites/anim_pet_octo.gif"
        R.drawable.img_pet_winged_doll -> "sprites/anim_pet_winged_doll.gif"
        R.drawable.img_pet_cheshire_cat -> "sprites/anim_pet_cheshire_cat.gif"
        R.drawable.img_spell_phoenix -> "sprites/anim_spell_phoenix.gif"
        R.drawable.img_spell_all_seeing_eye -> "sprites/anim_spell_all_seeing_eye.gif"
        else -> null
    }
}
