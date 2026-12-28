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
    val isHatchOnly: Boolean = false,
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
        SpellCard(
            id = "pet_tempest_ember",
            name = "Tempest Ember",
            school = SpellSchool.ELECTROMANCY,
            category = SpellCategory.ATTACK_DOT,
            pipCost = 3,
            accuracy = 88,
            power = 235,
            dotPerTurn = 50,
            durationTurns = 2,
            traitTag = "MYSTICAL • AOE",
            description = "Tempest Phoenix strikes with lightning-forged ash that crackles for 2 turns.",
        ),
        SpellCard(
            id = "pet_void_prophecy",
            name = "Void Prophecy",
            school = SpellSchool.NECROMANCY,
            category = SpellCategory.DRAIN,
            pipCost = 2,
            accuracy = 92,
            power = 205,
            traitTag = "MYSTICAL • DRAIN",
            description = "Astral Cheshire bends fate through shadow and drains 50% as HP.",
        ),
        SpellCard(
            id = "pet_sylvan_bloom",
            name = "Sylvan Stitch",
            school = SpellSchool.CHRONOMANCY,
            category = SpellCategory.HEAL_OVER_TIME,
            pipCost = 2,
            accuracy = 98,
            power = 165,
            dotPerTurn = 50,
            durationTurns = 2,
            traitTag = "MYSTICAL • REGEN",
            description = "Gossamer Dryad weaves living silk to heal 165 HP plus 50 HP/turn.",
        ),
        SpellCard(
            id = "pet_umbral_corona",
            name = "Umbral Corona",
            school = SpellSchool.PYROMANCY,
            category = SpellCategory.DRAIN,
            pipCost = 3,
            accuracy = 88,
            power = 225,
            traitTag = "MYSTICAL • ECLIPSE",
            description = "Eclipse Oracle rains black flame and siphons half the damage as HP.",
        ),
        SpellCard(
            id = "pet_glacier_ward",
            name = "Abyssal Frost Wall",
            school = SpellSchool.CRYOMANCY,
            category = SpellCategory.ATTACK,
            pipCost = 2,
            accuracy = 90,
            power = 195,
            traitTag = "MYSTICAL • FROST",
            description = "Glacier Kraken unleashes pressurized rime that chills enemy momentum.",
        ),
        SpellCard(
            id = "pet_starlight_ray",
            name = "Starlight Apotheosis",
            school = SpellSchool.ARCANE,
            category = SpellCategory.ATTACK,
            pipCost = 3,
            accuracy = 96,
            power = 250,
            bonusHeal = 75,
            traitTag = "CELESTIAL • AURA",
            description = "Celestial Archon rains golden starlight dealing 250 neutral damage & healing 75 HP.",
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
        // ---- Hatch-Only Mystical & Celestial Companions ----
        PetDef(
            id = "pet_storm_phoenix",
            name = "Tempest Phoenix",
            typeLabel = "Mystical Hybrid",
            school = School.ELECTROMANCY,
            rarity = "Mystical",
            pricePetShards = 0,
            portraitRes = R.drawable.img_spell_phoenix,
            animatedGifAsset = "sprites/anim_spell_phoenix.gif",
            magicStats = PetMagicStats(
                power = 16,
                guard = 7,
                focus = 10,
                pipSynergy = 11,
                hpBonus = 95,
                shieldBonus = 5,
                accuracyBonus = 6,
                critBonus = 12,
            ),
            grantedSpellIds = listOf("pet_tempest_ember"),
            activeAbility = PetAbility(
                id = "tempest_phoenix_nova",
                name = "Thunder-Ash Nova",
                pipCost = 2,
                cooldownRounds = 3,
                effectSummary = "Uses 2 of your pips: 215 Storm AOE + 45/turn burn across all foes.",
                spellSchool = SpellSchool.ELECTROMANCY,
                category = SpellCategory.ATTACK_DOT,
                power = 215,
                dotPerTurn = 45,
                durationTurns = 2,
                targetAllEnemies = true,
            ),
            lore = "Hatched from lightning and ember; its feathers crackle before bursting into solar storms.",
            isHatchOnly = true,
        ),
        PetDef(
            id = "pet_astral_cheshire",
            name = "Astral Cheshire",
            typeLabel = "Mystical Hybrid",
            school = School.NECROMANCY,
            rarity = "Mystical",
            pricePetShards = 0,
            portraitRes = R.drawable.img_pet_cheshire_cat,
            animatedGifAsset = "sprites/anim_pet_cheshire_cat.gif",
            magicStats = PetMagicStats(
                power = 13,
                guard = 8,
                focus = 11,
                pipSynergy = 13,
                hpBonus = 100,
                shieldBonus = 6,
                accuracyBonus = 9,
                critBonus = 10,
            ),
            grantedSpellIds = listOf("pet_void_prophecy"),
            activeAbility = PetAbility(
                id = "astral_cat_rift",
                name = "Star-Grin Rift",
                pipCost = 2,
                cooldownRounds = 2,
                effectSummary = "Uses 2 of your pips: guaranteed 205 Necromancy drain restoring 50% HP.",
                spellSchool = SpellSchool.NECROMANCY,
                category = SpellCategory.DRAIN,
                power = 205,
            ),
            lore = "Born under a watching rune wheel, this cosmic feline vanishes between heartbeats.",
            isHatchOnly = true,
        ),
        PetDef(
            id = "pet_fae_bloom",
            name = "Gossamer Dryad",
            typeLabel = "Mystical Hybrid",
            school = School.CHRONOMANCY,
            rarity = "Mystical",
            pricePetShards = 0,
            portraitRes = R.drawable.img_pet_winged_doll,
            animatedGifAsset = "sprites/anim_pet_winged_doll.gif",
            magicStats = PetMagicStats(
                power = 10,
                guard = 14,
                focus = 9,
                pipSynergy = 9,
                hpBonus = 145,
                shieldBonus = 10,
                accuracyBonus = 7,
                critBonus = 4,
            ),
            grantedSpellIds = listOf("pet_sylvan_bloom"),
            activeAbility = PetAbility(
                id = "dryad_sylvan_mending",
                name = "Dew-Silk Blessing",
                pipCost = 1,
                cooldownRounds = 2,
                effectSummary = "Uses 1 of your pip: restores 175 HP plus 40 HP/turn regen for 2 rounds.",
                spellSchool = SpellSchool.CHRONOMANCY,
                category = SpellCategory.HEAL_OVER_TIME,
                power = 175,
                dotPerTurn = 40,
                durationTurns = 2,
            ),
            lore = "Woven from gossamer parchment and lantern spores, it shields allies with living magic.",
            isHatchOnly = true,
        ),
        PetDef(
            id = "pet_eclipse_oracle",
            name = "Eclipse Oracle",
            typeLabel = "Mystical Hybrid",
            school = School.PYROMANCY,
            rarity = "Mystical",
            pricePetShards = 0,
            portraitRes = R.drawable.img_spell_all_seeing_eye,
            animatedGifAsset = "sprites/anim_spell_all_seeing_eye.gif",
            magicStats = PetMagicStats(
                power = 17,
                guard = 7,
                focus = 10,
                pipSynergy = 10,
                hpBonus = 90,
                shieldBonus = 5,
                accuracyBonus = 8,
                critBonus = 11,
            ),
            grantedSpellIds = listOf("pet_umbral_corona"),
            activeAbility = PetAbility(
                id = "eclipse_corona_gaze",
                name = "Umbral Corona",
                pipCost = 2,
                cooldownRounds = 3,
                effectSummary = "Uses 2 of your pips: 220 Fire drain restoring 50% damage as HP.",
                spellSchool = SpellSchool.PYROMANCY,
                category = SpellCategory.DRAIN,
                power = 220,
            ),
            lore = "A shadowed solar eye hatched where phoenix fire crosses the grin of midnight.",
            isHatchOnly = true,
        ),
        PetDef(
            id = "pet_cryo_octo",
            name = "Glacier Kraken",
            typeLabel = "Mystical Hybrid",
            school = School.CRYOMANCY,
            rarity = "Mystical",
            pricePetShards = 0,
            portraitRes = R.drawable.img_pet_octo,
            animatedGifAsset = "sprites/anim_pet_octo.gif",
            magicStats = PetMagicStats(
                power = 11,
                guard = 13,
                focus = 9,
                pipSynergy = 10,
                hpBonus = 130,
                shieldBonus = 10,
                accuracyBonus = 7,
                critBonus = 5,
            ),
            grantedSpellIds = listOf("pet_glacier_ward"),
            activeAbility = PetAbility(
                id = "glacier_kraken_tide",
                name = "Rime Tide Shield",
                pipCost = 2,
                cooldownRounds = 2,
                effectSummary = "Uses 2 of your pips: 190 Cryomancy AOE + 45 HP soothing frost ward.",
                spellSchool = SpellSchool.CRYOMANCY,
                category = SpellCategory.ATTACK,
                power = 190,
                bonusHeal = 45,
                targetAllEnemies = true,
            ),
            lore = "Chilled brass goggles frost over as this deep-sea mystic summons ancient glacial currents.",
            isHatchOnly = true,
        ),
        PetDef(
            id = "pet_celestial_seraph",
            name = "Celestial Archon",
            typeLabel = "Celestial Mystical",
            school = School.ARCANE,
            rarity = "Celestial",
            pricePetShards = 0,
            portraitRes = R.drawable.img_spell_phoenix,
            animatedGifAsset = "sprites/anim_spell_phoenix.gif",
            magicStats = PetMagicStats(
                power = 18,
                guard = 12,
                focus = 12,
                pipSynergy = 14,
                hpBonus = 140,
                shieldBonus = 9,
                accuracyBonus = 10,
                critBonus = 12,
            ),
            grantedSpellIds = listOf("pet_starlight_ray"),
            activeAbility = PetAbility(
                id = "celestial_apotheosis",
                name = "Starlight Apotheosis",
                pipCost = 2,
                cooldownRounds = 3,
                effectSummary = "Uses 2 of your pips: 240 neutral AOE across all foes & heals caster +80 HP.",
                spellSchool = SpellSchool.ARCANE,
                category = SpellCategory.ATTACK,
                power = 240,
                bonusHeal = 80,
                targetAllEnemies = true,
            ),
            lore = "The pinnacle of arcane hatching—a star-crowned phoenix born only from pure celestial fusion.",
            isHatchOnly = true,
        ),
    )

    val adoptablePets: List<PetDef> get() = allPets.filter { !it.isHatchOnly }
    val mysticalPets: List<PetDef> get() = allPets.filter { it.isHatchOnly }

    private val byId = allPets.associateBy { it.id }
    fun findById(id: String): PetDef? = byId[id]
}

data class BreedingRecipe(
    val id: String,
    val parentAId: String,
    val parentBId: String,
    val resultPetId: String,
    val hintLabel: String,
) {
    fun matches(aId: String, bId: String): Boolean =
        (parentAId == aId && parentBId == bId) || (parentAId == bId && parentBId == aId)

    val resultPet: PetDef? get() = PetCatalog.findById(resultPetId)
    val parentA: PetDef? get() = PetCatalog.findById(parentAId)
    val parentB: PetDef? get() = PetCatalog.findById(parentBId)
}

data class HatchOutcome(
    val pet: PetDef,
    val isNewUnlock: Boolean,
    val shardCost: Int,
    val shardRefund: Int,
    val isExactRecipe: Boolean,
)

object PetBreedingRules {
    const val BREED_COST_SHARDS = 40
    const val DUPLICATE_REFUND_SHARDS = 20

    val recipes: List<BreedingRecipe> = listOf(
        BreedingRecipe(
            id = "rec_storm_phoenix",
            parentAId = "pet_phoenix_chick",
            parentBId = "pet_goggled_octo",
            resultPetId = "pet_storm_phoenix",
            hintLabel = "Fire + Storm",
        ),
        BreedingRecipe(
            id = "rec_astral_cheshire",
            parentAId = "pet_cheshire_cat",
            parentBId = "pet_all_seeing_eye",
            resultPetId = "pet_astral_cheshire",
            hintLabel = "Death + Arcane",
        ),
        BreedingRecipe(
            id = "rec_fae_bloom",
            parentAId = "pet_sporeling_sprite",
            parentBId = "pet_winged_doll",
            resultPetId = "pet_fae_bloom",
            hintLabel = "Life + Myth",
        ),
        BreedingRecipe(
            id = "rec_eclipse_oracle",
            parentAId = "pet_phoenix_chick",
            parentBId = "pet_cheshire_cat",
            resultPetId = "pet_eclipse_oracle",
            hintLabel = "Fire + Death",
        ),
        BreedingRecipe(
            id = "rec_cryo_octo",
            parentAId = "pet_goggled_octo",
            parentBId = "pet_sporeling_sprite",
            resultPetId = "pet_cryo_octo",
            hintLabel = "Storm + Life",
        ),
        BreedingRecipe(
            id = "rec_celestial_seraph",
            parentAId = "pet_phoenix_chick",
            parentBId = "pet_all_seeing_eye",
            resultPetId = "pet_celestial_seraph",
            hintLabel = "Fire + Arcane (or 2 Mysticals)",
        ),
    )

    fun recipeForPair(parentA: PetDef, parentB: PetDef): BreedingRecipe? {
        recipes.firstOrNull { it.matches(parentA.id, parentB.id) }?.let { return it }
        if (parentA.isHatchOnly && parentB.isHatchOnly && parentA.id != parentB.id) {
            return recipes.firstOrNull { it.resultPetId == "pet_celestial_seraph" }
        }
        return null
    }

    /**
     * Resolves what hatches when breeding [parentA] and [parentB]:
     * 1. Exact recipe match (if unowned, unlocks immediately!).
     * 2. Discovery fusion: any unowned Mystical pet matching either parent's school.
     * 3. Any remaining unowned Mystical or Sanctuary pet so every hatch feels exciting.
     * 4. If all pets are already owned, grants a duplicate Celestial egg with a partial shard refund.
     */
    fun resolveHatchOutcome(
        parentA: PetDef,
        parentB: PetDef,
        ownedPetIds: Set<String>,
    ): HatchOutcome {
        val exact = recipeForPair(parentA, parentB)
        val exactPet = exact?.resultPet
        if (exactPet != null && exactPet.id !in ownedPetIds) {
            return HatchOutcome(
                pet = exactPet,
                isNewUnlock = true,
                shardCost = BREED_COST_SHARDS,
                shardRefund = 0,
                isExactRecipe = true,
            )
        }

        val unownedMystical = PetCatalog.mysticalPets.filter { it.id !in ownedPetIds }
        val affinityMatch = unownedMystical.firstOrNull {
            it.school == parentA.school || it.school == parentB.school
        }
        if (affinityMatch != null) {
            return HatchOutcome(
                pet = affinityMatch,
                isNewUnlock = true,
                shardCost = BREED_COST_SHARDS,
                shardRefund = 0,
                isExactRecipe = false,
            )
        }

        val anyUnowned = unownedMystical.firstOrNull()
            ?: PetCatalog.allPets.firstOrNull { it.id !in ownedPetIds }
        if (anyUnowned != null) {
            return HatchOutcome(
                pet = anyUnowned,
                isNewUnlock = true,
                shardCost = BREED_COST_SHARDS,
                shardRefund = 0,
                isExactRecipe = false,
            )
        }

        val fallback = exactPet ?: PetCatalog.findById("pet_celestial_seraph") ?: parentA
        return HatchOutcome(
            pet = fallback,
            isNewUnlock = false,
            shardCost = BREED_COST_SHARDS,
            shardRefund = DUPLICATE_REFUND_SHARDS,
            isExactRecipe = exactPet != null,
        )
    }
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
        "pet_spore_mending", "pet_sylvan_bloom" ->
            "sprites/anim_enemy_spore_guardian.gif" to R.drawable.img_enemy_spore_guardian
        "pet_tempest_ember", "pet_starlight_ray" ->
            "sprites/anim_spell_phoenix.gif" to R.drawable.img_spell_phoenix
        "pet_void_prophecy" ->
            "sprites/anim_pet_cheshire_cat.gif" to R.drawable.img_pet_cheshire_cat
        "pet_umbral_corona" ->
            "sprites/anim_spell_all_seeing_eye.gif" to R.drawable.img_spell_all_seeing_eye
        "pet_glacier_ward" ->
            "sprites/anim_pet_octo.gif" to R.drawable.img_pet_octo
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
