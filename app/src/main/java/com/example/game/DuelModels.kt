package com.example.game

import androidx.annotation.DrawableRes
import androidx.annotation.Keep
import com.example.R
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp

@Keep
@IgnoreExtraProperties
data class WizardProfile(
    @DocumentId val id: String = "",
    val userId: String = "",
    val wizardName: String = "Apprentice",
    val school: String = School.PYROMANCY.name,
    val deckCardIds: List<String> = SpellCatalog.defaultDeckFor(School.PYROMANCY),
    val wins: Long = 0L,
    val losses: Long = 0L,
    val soloCleared: Long = 0L,
    val xp: Long = 0L,
    val shards: Long = 80L, // Victory currency (Astral Shards)
    val cardUpgrades: List<String> = emptyList(), // "cardId:rank:PERK"
    val dailyDate: String = "",
    val dailyCounters: List<String> = emptyList(), // "counterKey:count"
    val claimedDailyIds: List<String> = emptyList(),
    val careerCounters: List<String> = emptyList(), // "counterKey:count"
    val claimedAchievementIds: List<String> = emptyList(),
    val ownedGearIds: List<String> = emptyList(),
    val equippedHatId: String = "",
    val equippedRobeId: String = "",
    val equippedBootsId: String = "",
    val equippedWeaponId: String = "",
    val equippedTomeId: String = "",
    val towerRecords: List<String> = emptyList(), // "runId:bestFloor"
    val petGuildUnlocked: Boolean = false,
    val petShards: Long = 0L,
    val ownedPetIds: List<String> = emptyList(),
    val equippedPetId: String = "",
    val petMinigamesWon: Long = 0L,
    val tournamentWeekId: String = "",
    val tournamentRound: Long = 0L,
    val tournamentEliminated: Boolean = false,
    val tournamentRating: Long = 100L,
    val tournamentCrowns: Long = 0L,
    val ownedCardBackIds: List<String> = emptyList(),
    val equippedCardBackId: String = CardBackCatalog.DEFAULT_ID,
    val tournamentClaimedRewardIds: List<String> = emptyList(),
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null,
) {
    val parsedSchool: School
        get() = School.fromName(school)

    val level: Int
        get() = 1 + (xp / 250L).toInt()

    val parsedUpgrades: Map<String, CardUpgrade>
        get() = CardUpgrade.decodeMap(cardUpgrades)

    val parsedCareerCounters: Map<String, Int>
        get() = CounterKeys.decode(careerCounters)

    val schoolMasteryRanks: Map<School, Int>
        get() = SchoolMasteryCatalog.ranksMapFrom(parsedCareerCounters)

    fun masteryStateFor(targetSchool: School): SchoolMasteryState =
        SchoolMasteryCatalog.stateFor(
            school = targetSchool,
            points = parsedCareerCounters[SchoolMasteryCatalog.counterKeyFor(targetSchool)] ?: 0,
        )

    fun equippedIdForSlot(slot: GearSlot): String = when (slot) {
        GearSlot.HAT -> equippedHatId
        GearSlot.ROBE -> equippedRobeId
        GearSlot.BOOTS -> equippedBootsId
        GearSlot.WEAPON -> equippedWeaponId
        GearSlot.TOME -> equippedTomeId
    }

    /** Returns only equipped items that are owned AND valid for the wizard's current school. */
    fun equippedGearItems(): List<GearItem> {
        val owned = ownedGearIds.toSet()
        val mySchool = parsedSchool
        return GearSlot.entries.mapNotNull { slot ->
            val id = equippedIdForSlot(slot)
            if (id.isBlank() || id !in owned) return@mapNotNull null
            GearCatalog.findById(id)?.takeIf { it.canBeEquippedBy(mySchool) }
        }
    }

    fun totalGearBonuses(): GearBonuses =
        equippedGearItems().fold(GearBonuses()) { acc, item -> acc + item.bonuses }

    fun gearGrantedSpells(): List<SpellCard> =
        equippedGearItems().flatMap { it.grantedSpells() }

    val parsedTowerRecords: Map<String, Int>
        get() = DungeonTowerCatalog.parseRecordMap(towerRecords)

    fun bestFloorFor(runId: String): Int =
        parsedTowerRecords[runId] ?: 0

    fun equippedPet(): PetDef? =
        equippedPetId.takeIf { it.isNotBlank() && it in ownedPetIds }?.let(PetCatalog::findById)

    fun petGrantedSpells(): List<SpellCard> =
        equippedPet()?.grantedSpells().orEmpty()

    fun equippedCardBack(): CardBackDef =
        if (CardBackCatalog.isOwned(this, equippedCardBackId)) {
            CardBackCatalog.findById(equippedCardBackId)
        } else {
            CardBackCatalog.findById(CardBackCatalog.DEFAULT_ID)
        }

    val tournamentTier: TournamentTier
        get() = TournamentTier.forRating(tournamentRating)

    fun petAsGearBonuses(): GearBonuses {
        val m = equippedPet()?.magicStats ?: return GearBonuses()
        return GearBonuses(
            maxHp = m.hpBonus,
            damagePercent = m.power,
            accuracy = m.accuracyBonus,
            critChance = m.critBonus,
            powerPipChance = m.pipSynergy,
            shieldPercent = m.shieldBonus,
        )
    }

    fun effectiveMaxHp(): Int =
        parsedSchool.baseHp +
            SchoolMasteryCatalog.totalMaxHpBonus(schoolMasteryRanks) +
            totalGearBonuses().maxHp +
            (equippedPet()?.magicStats?.hpBonus ?: 0)

    fun parsedDailyCounters(today: String = CounterKeys.todayUtc()): Map<String, Int> =
        if (dailyDate == today) CounterKeys.decode(dailyCounters) else emptyMap()

    fun parsedClaimedDailyIds(today: String = CounterKeys.todayUtc()): Set<String> =
        if (dailyDate == today) claimedDailyIds.toSet() else emptySet()

    fun enhancedSpell(spell: SpellCard): SpellCard =
        CardUpgrade.applyTo(spell, parsedUpgrades[spell.id])

    fun unclaimedRewardCount(today: String = CounterKeys.todayUtc()): Int {
        val dailyMap = parsedDailyCounters(today)
        val claimedDaily = parsedClaimedDailyIds(today)
        val dailyReady = DailyQuestCatalog.questsForDate(today).count { q ->
            q.id !in claimedDaily && (dailyMap[q.counterKey] ?: 0) >= q.target
        }
        val claimedAch = claimedAchievementIds.toSet()
        val achReady = AchievementCatalog.all.count { a ->
            a.id !in claimedAch && AchievementCatalog.progressFor(a, this) >= a.target
        }
        return dailyReady + achReady
    }
}

@Keep
@IgnoreExtraProperties
data class DuelRoom(
    @DocumentId val id: String = "",
    val roomCode: String = "",
    val status: String = "waiting",
    val hostUid: String = "",
    val hostName: String = "",
    val hostSchool: String = School.PYROMANCY.name,
    val hostHp: Long = 0L,
    val hostMaxHp: Long = 0L,
    val hostPips: Long = 2L,
    val hostPowerPips: Long = 0L,
    val hostEffects: List<String> = emptyList(),
    val guestUid: String = "",
    val guestName: String = "",
    val guestSchool: String = "",
    val guestHp: Long = 0L,
    val guestMaxHp: Long = 0L,
    val guestPips: Long = 2L,
    val guestPowerPips: Long = 0L,
    val guestEffects: List<String> = emptyList(),
    val memberUids: List<String> = emptyList(),
    val turnUid: String = "",
    val round: Long = 1L,
    val winnerUid: String = "",
    val lastActionText: String = "",
    val lastActionSchool: String = School.PYROMANCY.name,
    val lastActionType: String = "SYSTEM",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null,
)

enum class BossArchetype(val label: String, val aiNote: String) {
    RUSH_BURN("Rush Burn", "Stacks quick ignites and ember strikes"),
    WARD_WALL("Ward Wall", "Shields up and chills attackers for Shatter"),
    VOLT_BURST("Volt Burst", "Charges high-voltage burst spikes & AOEs"),
    TIME_SUSTAIN("Time Sustain", "Heals, loops regeneration, and banks pips"),
    MYTH_BREAKER("Ward Breaker", "Pierces shields and breaks defensive setups"),
    NECRO_DRAIN("Soul Siphon", "Drains HP with curses and life-stealing AOEs"),
    BALANCE_TACTICIAN("Balance Tactician", "Neutral attacks with universal blades & hexes"),
    TRIAD_CONVERGENCE("Grand Convergence", "Mastery of both Elemental & Spiritual triads"),
}

data class CampaignEnemySpec(
    val name: String,
    val title: String,
    val school: School,
    val maxHp: Int,
    val damageScale: Float,
    @DrawableRes val portraitRes: Int? = null,
    val deckIds: List<String>,
)

data class CampaignStage(
    val id: String,
    val stageNumber: Int,
    val romanNumeral: String,
    val chapterTitle: String,
    val bossName: String,
    val difficulty: String,
    val archetype: BossArchetype,
    val tip: String,
    val xpReward: Int,
    val shardReward: Int,
    @DrawableRes val portraitRes: Int? = null,
    val enemies: List<CampaignEnemySpec>,
) {
    val primarySchool: School get() = enemies.first().school
    val totalEnemyHp: Int get() = enemies.sumOf { it.maxHp }
}

object CampaignCatalog {
    val stages: List<CampaignStage> = listOf(
        CampaignStage(
            id = "stage_1_ember",
            stageNumber = 1,
            romanNumeral = "I",
            chapterTitle = "Hearthspire Gate",
            bossName = "Ignis, Spark Initiate",
            difficulty = "Novice",
            archetype = BossArchetype.RUSH_BURN,
            tip = "Weak to Electromancy (+25%)! Cryomancy triggers SHATTER on Burning Ignis.",
            xpReward = 70,
            shardReward = 60,
            portraitRes = R.drawable.img_boss_ember,
            enemies = listOf(
                CampaignEnemySpec(
                    name = "Ignis",
                    title = "Spark Initiate",
                    school = School.PYROMANCY,
                    maxHp = 540,
                    damageScale = 0.80f,
                    portraitRes = R.drawable.img_boss_ember,
                    deckIds = listOf("ember_spark", "ember_spark", "flame_wisp", "pyro_blade", "quick_mend"),
                ),
            ),
        ),
        CampaignStage(
            id = "stage_2_frost",
            stageNumber = 2,
            romanNumeral = "II",
            chapterTitle = "Glacier Watchtower",
            bossName = "Glacia & Rime Guard",
            difficulty = "Adept",
            archetype = BossArchetype.WARD_WALL,
            tip = "Pyromancy deals +25% vs Cryo! Bring a 3-pip AOE or Mythomancy to pierce their wards.",
            xpReward = 100,
            shardReward = 85,
            portraitRes = null,
            enemies = listOf(
                CampaignEnemySpec(
                    name = "Glacia",
                    title = "Frost Warden",
                    school = School.CRYOMANCY,
                    maxHp = 490,
                    damageScale = 0.84f,
                    deckIds = listOf("frost_shard", "rime_serpent", "glacier_ward", "cryo_blade", "frost_nova"),
                ),
                CampaignEnemySpec(
                    name = "Rime",
                    title = "Ice Acolyte",
                    school = School.CRYOMANCY,
                    maxHp = 370,
                    damageScale = 0.72f,
                    deckIds = listOf("frost_shard", "frost_shard", "tower_shield", "quick_mend"),
                ),
            ),
        ),
        CampaignStage(
            id = "stage_3_storm",
            stageNumber = 3,
            romanNumeral = "III",
            chapterTitle = "Tempest Belfry",
            bossName = "Vespera & Coil Wisp",
            difficulty = "Veteran",
            archetype = BossArchetype.VOLT_BURST,
            tip = "Cryomancy deals +25% vs Electro! Shield early against Storm burst spikes.",
            xpReward = 135,
            shardReward = 115,
            portraitRes = R.drawable.img_boss_tempest,
            enemies = listOf(
                CampaignEnemySpec(
                    name = "Vespera",
                    title = "Storm Matron",
                    school = School.ELECTROMANCY,
                    maxHp = 630,
                    damageScale = 0.90f,
                    portraitRes = R.drawable.img_boss_tempest,
                    deckIds = listOf("spark_bolt", "volt_bats", "electro_blade", "arc_surge", "rail_tempest"),
                ),
                CampaignEnemySpec(
                    name = "Coil Wisp",
                    title = "Arc Familiar",
                    school = School.ELECTROMANCY,
                    maxHp = 400,
                    damageScale = 0.76f,
                    deckIds = listOf("spark_bolt", "spark_bolt", "static_trap", "quick_mend"),
                ),
            ),
        ),
        CampaignStage(
            id = "stage_4_chrono",
            stageNumber = 4,
            romanNumeral = "IV",
            chapterTitle = "Hourglass Sanctum",
            bossName = "Aethel & Echo Shade",
            difficulty = "Champion",
            archetype = BossArchetype.TIME_SUSTAIN,
            tip = "Mythomancy boosts +25% vs Chrono! Stack Blade + Trap before unloading your finisher.",
            xpReward = 175,
            shardReward = 150,
            portraitRes = R.drawable.img_enemy_spore_guardian,
            enemies = listOf(
                CampaignEnemySpec(
                    name = "Spore Guardian",
                    title = "Chrono Mushroom Golem",
                    school = School.CHRONOMANCY,
                    maxHp = 730,
                    damageScale = 0.92f,
                    portraitRes = R.drawable.img_enemy_spore_guardian,
                    deckIds = listOf("chrono_dart", "vital_loop", "rewind_mend", "rift_pulse", "timeless_ward"),
                ),
                CampaignEnemySpec(
                    name = "Echo",
                    title = "Temporal Shade",
                    school = School.ARCANE,
                    maxHp = 450,
                    damageScale = 0.80f,
                    deckIds = listOf("scarab_glyph", "sand_squall", "hex_trap", "spirit_blade"),
                ),
            ),
        ),
        CampaignStage(
            id = "stage_5_myth",
            stageNumber = 5,
            romanNumeral = "V",
            chapterTitle = "Colossus Foundry",
            bossName = "Talos & Stone Warden",
            difficulty = "Master",
            archetype = BossArchetype.MYTH_BREAKER,
            tip = "Myth pierces 50% of shields! Counter with Necromancy (+25% vs Myth) and sustain drains.",
            xpReward = 210,
            shardReward = 180,
            portraitRes = null,
            enemies = listOf(
                CampaignEnemySpec(
                    name = "Talos",
                    title = "Myth Sculptor",
                    school = School.MYTHOMANCY,
                    maxHp = 790,
                    damageScale = 0.94f,
                    deckIds = listOf("goblin_sigil", "stone_troll", "seismic_wave", "myth_blade", "minotaur_cleave"),
                ),
                CampaignEnemySpec(
                    name = "Golem",
                    title = "Rune Sentinel",
                    school = School.MYTHOMANCY,
                    maxHp = 510,
                    damageScale = 0.82f,
                    deckIds = listOf("goblin_sigil", "stone_troll", "myth_trap", "tower_shield"),
                ),
            ),
        ),
        CampaignStage(
            id = "stage_6_necro",
            stageNumber = 6,
            romanNumeral = "VI",
            chapterTitle = "Obsidian Crypt",
            bossName = "The Hollow Queen & Thrall",
            difficulty = "Dreadlord",
            archetype = BossArchetype.NECRO_DRAIN,
            tip = "Necromancy heals 50% of damage dealt! Counter with Chronomancy (+25%) and burst her down.",
            xpReward = 240,
            shardReward = 210,
            portraitRes = R.drawable.img_boss_hollow_queen,
            enemies = listOf(
                CampaignEnemySpec(
                    name = "Hollow Queen",
                    title = "Crypt Sovereign",
                    school = School.NECROMANCY,
                    maxHp = 840,
                    damageScale = 0.96f,
                    portraitRes = R.drawable.img_boss_hollow_queen,
                    deckIds = listOf("shade_bolt", "wraith_bite", "dread_mist", "necro_blade", "grim_reaper"),
                ),
                CampaignEnemySpec(
                    name = "Thrall",
                    title = "Spectral Acolyte",
                    school = School.NECROMANCY,
                    maxHp = 500,
                    damageScale = 0.80f,
                    deckIds = listOf("shade_bolt", "wraith_bite", "necro_trap", "tower_shield"),
                ),
            ),
        ),
        CampaignStage(
            id = "stage_7_balance",
            stageNumber = 7,
            romanNumeral = "VII",
            chapterTitle = "Sands of Equilibrium",
            bossName = "Zahira & Triad Guards",
            difficulty = "Paragon",
            archetype = BossArchetype.BALANCE_TACTICIAN,
            tip = "Arcane (Balance) has zero weaknesses! Watch out for universal blades & hexes.",
            xpReward = 275,
            shardReward = 240,
            portraitRes = null,
            enemies = listOf(
                CampaignEnemySpec(
                    name = "Zahira",
                    title = "Oracle of Scales",
                    school = School.ARCANE,
                    maxHp = 900,
                    damageScale = 0.98f,
                    deckIds = listOf("scarab_glyph", "sand_squall", "spirit_blade", "judgment_orb", "astral_decree"),
                ),
                CampaignEnemySpec(
                    name = "Kestrel",
                    title = "Sand Herald",
                    school = School.MYTHOMANCY,
                    maxHp = 490,
                    damageScale = 0.82f,
                    deckIds = listOf("goblin_sigil", "stone_troll", "seismic_wave", "hex_trap"),
                ),
                CampaignEnemySpec(
                    name = "Vesper",
                    title = "Dusk Herald",
                    school = School.NECROMANCY,
                    maxHp = 490,
                    damageScale = 0.82f,
                    deckIds = listOf("shade_bolt", "wraith_bite", "dread_mist", "tower_shield"),
                ),
            ),
        ),
        CampaignStage(
            id = "stage_8_convergence",
            stageNumber = 8,
            romanNumeral = "VIII",
            chapterTitle = "The Convergence Spire",
            bossName = "Archon Solis & Sentinels",
            difficulty = "Grandmaster",
            archetype = BossArchetype.TRIAD_CONVERGENCE,
            tip = "Ultimate circle trial! Chain your 4-pip AOEs and 5-pip finishers to outlast the Archon!",
            xpReward = 320,
            shardReward = 290,
            portraitRes = R.drawable.img_boss_ember,
            enemies = listOf(
                CampaignEnemySpec(
                    name = "Solis",
                    title = "Grand Archon",
                    school = School.ARCANE,
                    maxHp = 1040,
                    damageScale = 1.00f,
                    portraitRes = R.drawable.img_boss_ember,
                    deckIds = listOf("sand_squall", "judgment_orb", "astral_decree", "spirit_blade", "quick_mend"),
                ),
                CampaignEnemySpec(
                    name = "Boreas",
                    title = "Elemental Guard",
                    school = School.PYROMANCY,
                    maxHp = 560,
                    damageScale = 0.86f,
                    deckIds = listOf("ember_spark", "flame_wisp", "cinder_wave", "pyro_blade"),
                ),
                CampaignEnemySpec(
                    name = "Astrid",
                    title = "Spiritual Guard",
                    school = School.NECROMANCY,
                    maxHp = 560,
                    damageScale = 0.86f,
                    portraitRes = R.drawable.img_boss_tempest,
                    deckIds = listOf("shade_bolt", "wraith_bite", "dread_mist", "necro_blade"),
                ),
            ),
        ),
    )

    fun findById(id: String): CampaignStage =
        stages.firstOrNull { it.id == id } ?: stages.first()

    fun nextStageAfter(stageId: String): CampaignStage? {
        val idx = stages.indexOfFirst { it.id == stageId }
        return if (idx >= 0 && idx + 1 < stages.size) stages[idx + 1] else null
    }
}

data class CombatantState(
    val id: String = "player",
    val name: String,
    val title: String = "",
    val school: School,
    val hp: Int,
    val maxHp: Int,
    val regularPips: Int,
    val powerPips: Int,
    val effects: List<HangingEffect> = emptyList(),
    val damageScale: Float = 1.0f,
    @DrawableRes val portraitRes: Int? = null,
    val deckIds: List<String> = emptyList(),
    val masteryRanks: Map<School, Int> = emptyMap(),
    val gearBonuses: GearBonuses = GearBonuses(),
) {
    val totalPips: Int get() = regularPips + powerPips
    val isAlive: Boolean get() = hp > 0
    val hpFraction: Float get() = if (maxHp <= 0) 0f else (hp.toFloat() / maxHp.toFloat()).coerceIn(0f, 1f)
}

data class TurnLogEntry(
    val round: Int,
    val text: String,
    val school: SpellSchool,
    val actionType: String,
)

data class ElementalReaction(
    val name: String,
    val damageMultiplier: Float = 1f,
    val flatBonusDamage: Int = 0,
    val splashDamage: Int = 0,
    val stripShield: Boolean = false,
    val pierceShield: Boolean = false,
    val grantCasterPip: Int = 0,
    val healCaster: Int = 0,
    val drainBonusRatio: Float = 0f,
    val applyCurseDot: Int = 0,
    val isSpiritual: Boolean = false,
)

data class ResolutionResult(
    val caster: CombatantState,
    val target: CombatantState,
    val actionText: String,
    val actionType: String,
    val school: SpellSchool,
    val fizzled: Boolean = false,
    val critical: Boolean = false,
    val amount: Int = 0,
    val shieldBlocked: Boolean = false,
    val reactionName: String? = null,
    val splashDamage: Int = 0,
    val hadBuffMultiplier: Boolean = false,
    val pipRefunded: Boolean = false,
    val siphonHealed: Int = 0,
    val matchupKind: MatchupKind = MatchupKind.NEUTRAL,
)
