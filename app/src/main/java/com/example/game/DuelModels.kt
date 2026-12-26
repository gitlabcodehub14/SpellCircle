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
    val shards: Long = 80L, // Victory currency (Astral Shards) — starter purse so players can try crafting!
    val cardUpgrades: List<String> = emptyList(), // "cardId:rank:PERK"
    val dailyDate: String = "",
    val dailyCounters: List<String> = emptyList(), // "counterKey:count"
    val claimedDailyIds: List<String> = emptyList(),
    val careerCounters: List<String> = emptyList(), // "counterKey:count"
    val claimedAchievementIds: List<String> = emptyList(),
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null,
) {
    val parsedSchool: School
        get() = School.fromName(school)

    val level: Int
        get() = 1 + (xp / 150L).toInt()

    val parsedUpgrades: Map<String, CardUpgrade>
        get() = CardUpgrade.decodeMap(cardUpgrades)

    val parsedCareerCounters: Map<String, Int>
        get() = CounterKeys.decode(careerCounters)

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
    val hostPowerPips: Long = 1L,
    val hostEffects: List<String> = emptyList(),
    val guestUid: String = "",
    val guestName: String = "",
    val guestSchool: String = "",
    val guestHp: Long = 0L,
    val guestMaxHp: Long = 0L,
    val guestPips: Long = 2L,
    val guestPowerPips: Long = 1L,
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
    TRIAD_CONVERGENCE("Elemental Triad", "Combines Pyro, Cryo & Electro primes"),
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
            tip = "Hit Burning Ignis with Cryomancy for SHATTER, or use blades before a 3-pip strike.",
            xpReward = 90,
            shardReward = 60,
            portraitRes = R.drawable.img_boss_ember,
            enemies = listOf(
                CampaignEnemySpec(
                    name = "Ignis",
                    title = "Spark Initiate",
                    school = School.PYROMANCY,
                    maxHp = 270,
                    damageScale = 0.62f,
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
            tip = "Two foes! Fire off a 3-pip AOE spell to hit both and trigger MELT or SUPERCONDUCT.",
            xpReward = 140,
            shardReward = 90,
            portraitRes = null,
            enemies = listOf(
                CampaignEnemySpec(
                    name = "Glacia",
                    title = "Frost Warden",
                    school = School.CRYOMANCY,
                    maxHp = 210,
                    damageScale = 0.66f,
                    deckIds = listOf("frost_shard", "rime_serpent", "glacier_ward", "cryo_blade", "frost_nova"),
                ),
                CampaignEnemySpec(
                    name = "Rime",
                    title = "Ice Acolyte",
                    school = School.CRYOMANCY,
                    maxHp = 165,
                    damageScale = 0.56f,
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
            tip = "Use Aegis Shield against Electromancy spikes, then sweep both with a 3- or 4-pip AOE.",
            xpReward = 200,
            shardReward = 125,
            portraitRes = R.drawable.img_boss_tempest,
            enemies = listOf(
                CampaignEnemySpec(
                    name = "Vespera",
                    title = "Storm Matron",
                    school = School.ELECTROMANCY,
                    maxHp = 285,
                    damageScale = 0.72f,
                    portraitRes = R.drawable.img_boss_tempest,
                    deckIds = listOf("spark_bolt", "volt_bats", "electro_blade", "arc_surge", "rail_tempest"),
                ),
                CampaignEnemySpec(
                    name = "Coil Wisp",
                    title = "Arc Familiar",
                    school = School.ELECTROMANCY,
                    maxHp = 175,
                    damageScale = 0.58f,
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
            difficulty = "Master",
            archetype = BossArchetype.TIME_SUSTAIN,
            tip = "Stack a Blade + Trap before unloading your 4-pip AOE to outpace Chrono healing.",
            xpReward = 270,
            shardReward = 165,
            portraitRes = null,
            enemies = listOf(
                CampaignEnemySpec(
                    name = "Aethel",
                    title = "Chrono Keeper",
                    school = School.CHRONOMANCY,
                    maxHp = 330,
                    damageScale = 0.74f,
                    deckIds = listOf("chrono_dart", "vital_loop", "rewind_mend", "rift_pulse", "chrono_blade"),
                ),
                CampaignEnemySpec(
                    name = "Echo",
                    title = "Temporal Shade",
                    school = School.ELECTROMANCY,
                    maxHp = 210,
                    damageScale = 0.64f,
                    deckIds = listOf("spark_bolt", "volt_bats", "hex_trap", "arc_surge"),
                ),
            ),
        ),
        CampaignStage(
            id = "stage_5_convergence",
            stageNumber = 5,
            romanNumeral = "V",
            chapterTitle = "The Convergence Spire",
            bossName = "Archon Solis & Sentinels",
            difficulty = "Grandmaster",
            archetype = BossArchetype.TRIAD_CONVERGENCE,
            tip = "Three enemies! Chain AOE primers into Solar Nova, Tempest Fury, or Time Collapse!",
            xpReward = 400,
            shardReward = 240,
            portraitRes = R.drawable.img_boss_ember,
            enemies = listOf(
                CampaignEnemySpec(
                    name = "Solis",
                    title = "Grand Archon",
                    school = School.PYROMANCY,
                    maxHp = 370,
                    damageScale = 0.78f,
                    portraitRes = R.drawable.img_boss_ember,
                    deckIds = listOf("ember_spark", "flame_wisp", "cinder_wave", "pyro_blade", "solar_nova"),
                ),
                CampaignEnemySpec(
                    name = "Boreas",
                    title = "Cryo Sentinel",
                    school = School.CRYOMANCY,
                    maxHp = 195,
                    damageScale = 0.62f,
                    deckIds = listOf("frost_shard", "glacier_ward", "frost_nova", "quick_mend"),
                ),
                CampaignEnemySpec(
                    name = "Astrid",
                    title = "Volt Sentinel",
                    school = School.ELECTROMANCY,
                    maxHp = 195,
                    damageScale = 0.64f,
                    portraitRes = R.drawable.img_boss_tempest,
                    deckIds = listOf("spark_bolt", "volt_bats", "electro_blade", "arc_surge"),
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
)
