package com.example.game

import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.TimeZone

data class DuelStatsDelta(
    val wins: Int = 0,
    val reactions: Int = 0,
    val meltShatter: Int = 0,
    val electroReactions: Int = 0,
    val spiritualReactions: Int = 0,
    val timeEchoes: Int = 0,
    val aoeCasts: Int = 0,
    val buffedHits: Int = 0,
    val crits: Int = 0,
    val heals: Int = 0,
    val masteryPyro: Int = 0,
    val masteryCryo: Int = 0,
    val masteryElectro: Int = 0,
    val masteryChrono: Int = 0,
    val masteryMyth: Int = 0,
    val masteryNecro: Int = 0,
    val masteryArcane: Int = 0,
) {
    val totalMastery: Int
        get() = masteryPyro + masteryCryo + masteryElectro + masteryChrono +
            masteryMyth + masteryNecro + masteryArcane

    fun addMastery(school: SpellSchool, points: Int): DuelStatsDelta {
        if (points <= 0) return this
        return when (school) {
            SpellSchool.PYROMANCY -> copy(masteryPyro = masteryPyro + points)
            SpellSchool.CRYOMANCY -> copy(masteryCryo = masteryCryo + points)
            SpellSchool.ELECTROMANCY -> copy(masteryElectro = masteryElectro + points)
            SpellSchool.CHRONOMANCY -> copy(masteryChrono = masteryChrono + points)
            SpellSchool.MYTHOMANCY -> copy(masteryMyth = masteryMyth + points)
            SpellSchool.NECROMANCY -> copy(masteryNecro = masteryNecro + points)
            SpellSchool.ARCANE -> copy(masteryArcane = masteryArcane + points)
        }
    }

    fun toMap(): Map<String, Int> = buildMap {
        if (wins > 0) put(CounterKeys.WINS, wins)
        if (reactions > 0) put(CounterKeys.REACTIONS, reactions)
        if (meltShatter > 0) put(CounterKeys.MELT_SHATTER, meltShatter)
        if (electroReactions > 0) put(CounterKeys.ELECTRO_REACTIONS, electroReactions)
        if (spiritualReactions > 0) put(CounterKeys.SPIRITUAL_REACTIONS, spiritualReactions)
        if (timeEchoes > 0) put(CounterKeys.TIME_ECHOES, timeEchoes)
        if (aoeCasts > 0) put(CounterKeys.AOE_CASTS, aoeCasts)
        if (buffedHits > 0) put(CounterKeys.BUFFED_HITS, buffedHits)
        if (crits > 0) put(CounterKeys.CRITS, crits)
        if (heals > 0) put(CounterKeys.HEALS, heals)
        if (masteryPyro > 0) put(CounterKeys.MASTERY_PYROMANCY, masteryPyro)
        if (masteryCryo > 0) put(CounterKeys.MASTERY_CRYOMANCY, masteryCryo)
        if (masteryElectro > 0) put(CounterKeys.MASTERY_ELECTROMANCY, masteryElectro)
        if (masteryChrono > 0) put(CounterKeys.MASTERY_CHRONOMANCY, masteryChrono)
        if (masteryMyth > 0) put(CounterKeys.MASTERY_MYTHOMANCY, masteryMyth)
        if (masteryNecro > 0) put(CounterKeys.MASTERY_NECROMANCY, masteryNecro)
        if (masteryArcane > 0) put(CounterKeys.MASTERY_ARCANE, masteryArcane)
    }

    val hasAnyActivity: Boolean
        get() = wins > 0 || reactions > 0 || meltShatter > 0 || electroReactions > 0 ||
            spiritualReactions > 0 || timeEchoes > 0 || aoeCasts > 0 || buffedHits > 0 ||
            crits > 0 || heals > 0 || totalMastery > 0
}

object CounterKeys {
    const val WINS = "wins"
    const val REACTIONS = "reactions"
    const val MELT_SHATTER = "melt_shatter"
    const val ELECTRO_REACTIONS = "electro_reactions"
    const val SPIRITUAL_REACTIONS = "spiritual_reactions"
    const val TIME_ECHOES = "time_echoes"
    const val AOE_CASTS = "aoe_casts"
    const val BUFFED_HITS = "buffed_hits"
    const val CRITS = "crits"
    const val HEALS = "heals"
    const val UPGRADES = "upgrades"
    const val MASTERY_PYROMANCY = "mastery_pyro"
    const val MASTERY_CRYOMANCY = "mastery_cryo"
    const val MASTERY_ELECTROMANCY = "mastery_electro"
    const val MASTERY_CHRONOMANCY = "mastery_chrono"
    const val MASTERY_MYTHOMANCY = "mastery_myth"
    const val MASTERY_NECROMANCY = "mastery_necro"
    const val MASTERY_ARCANE = "mastery_arcane"

    fun todayUtc(): String {
        val fmt = SimpleDateFormat("yyyy-MM-dd", Locale.US)
        fmt.timeZone = TimeZone.getTimeZone("UTC")
        return fmt.format(Date())
    }

    fun decode(tokens: List<String>): Map<String, Int> =
        tokens.mapNotNull { token ->
            val idx = token.indexOf(':')
            if (idx <= 0) return@mapNotNull null
            val key = token.substring(0, idx)
            val value = token.substring(idx + 1).toIntOrNull() ?: return@mapNotNull null
            key to value.coerceAtLeast(0)
        }.toMap()

    fun encode(map: Map<String, Int>): List<String> =
        map.entries
            .filter { it.value > 0 }
            .sortedBy { it.key }
            .take(32)
            .map { "${it.key}:${it.value}" }

    fun mergeAdd(base: Map<String, Int>, delta: Map<String, Int>): Map<String, Int> {
        val out = base.toMutableMap()
        for ((key, value) in delta) {
            if (value > 0) {
                out[key] = (out[key] ?: 0) + value
            }
        }
        return out
    }
}

data class DailyQuestDef(
    val id: String,
    val title: String,
    val description: String,
    val counterKey: String,
    val target: Int,
    val shardReward: Int,
    val xpReward: Int,
)

object DailyQuestCatalog {
    private val pool: List<DailyQuestDef> = listOf(
        DailyQuestDef(
            id = "dq_reactions_2",
            title = "Circle Chemist",
            description = "Trigger 2 Combat Triangle Reactions in duels.",
            counterKey = CounterKeys.REACTIONS,
            target = 2,
            shardReward = 65,
            xpReward = 60,
        ),
        DailyQuestDef(
            id = "dq_melt_shatter",
            title = "Fire & Frost Combo",
            description = "Trigger Melt or Shatter once in battle.",
            counterKey = CounterKeys.MELT_SHATTER,
            target = 1,
            shardReward = 55,
            xpReward = 50,
        ),
        DailyQuestDef(
            id = "dq_electro_combo",
            title = "High Voltage Chain",
            description = "Trigger Superconduct or Overload once.",
            counterKey = CounterKeys.ELECTRO_REACTIONS,
            target = 1,
            shardReward = 60,
            xpReward = 55,
        ),
        DailyQuestDef(
            id = "dq_spiritual_combo",
            title = "Spiritual Convergence",
            description = "Trigger Purify, Soul Rend, Blight, or Shattered Will.",
            counterKey = CounterKeys.SPIRITUAL_REACTIONS,
            target = 1,
            shardReward = 65,
            xpReward = 60,
        ),
        DailyQuestDef(
            id = "dq_aoe_3",
            title = "Wave Sweeper",
            description = "Cast 3 AOE spells in campaign or duels.",
            counterKey = CounterKeys.AOE_CASTS,
            target = 3,
            shardReward = 60,
            xpReward = 55,
        ),
        DailyQuestDef(
            id = "dq_buffed_2",
            title = "Blade & Strike",
            description = "Land 2 attacks boosted by a Blade or Trap.",
            counterKey = CounterKeys.BUFFED_HITS,
            target = 2,
            shardReward = 50,
            xpReward = 50,
        ),
        DailyQuestDef(
            id = "dq_crits_2",
            title = "Spell Precision",
            description = "Land 2 critical hits in duels.",
            counterKey = CounterKeys.CRITS,
            target = 2,
            shardReward = 55,
            xpReward = 50,
        ),
        DailyQuestDef(
            id = "dq_time_echo",
            title = "Temporal Ripple",
            description = "Trigger Time Echo or Equilibrium once.",
            counterKey = CounterKeys.TIME_ECHOES,
            target = 1,
            shardReward = 65,
            xpReward = 60,
        ),
        DailyQuestDef(
            id = "dq_win_2",
            title = "Duelist's Daily",
            description = "Win 2 duels (Campaign or Friends).",
            counterKey = CounterKeys.WINS,
            target = 2,
            shardReward = 80,
            xpReward = 75,
        ),
    )

    fun questsForDate(dateKey: String = CounterKeys.todayUtc()): List<DailyQuestDef> {
        val daySeed = dateKey.hashCode().let { if (it == Int.MIN_VALUE) 0 else kotlin.math.abs(it) }
        val chosen = mutableListOf<DailyQuestDef>()
        val reactions = pool.filter {
            it.id in listOf("dq_reactions_2", "dq_melt_shatter", "dq_electro_combo", "dq_spiritual_combo", "dq_time_echo")
        }
        chosen += reactions[daySeed % reactions.size]
        chosen += pool.first { it.id == "dq_aoe_3" }
        val combos = pool.filter { it.id in listOf("dq_buffed_2", "dq_crits_2") }
        chosen += combos[(daySeed / 3) % combos.size]
        chosen += pool.first { it.id == "dq_win_2" }
        return chosen
    }
}

data class AchievementDef(
    val id: String,
    val title: String,
    val description: String,
    val counterKey: String,
    val target: Int,
    val shardReward: Int,
    val xpReward: Int,
    val usesSoloCleared: Boolean = false,
)

object AchievementCatalog {
    val all: List<AchievementDef> = listOf(
        AchievementDef(
            id = "ach_first_win",
            title = "First Spark",
            description = "Win your first duel in the arena.",
            counterKey = CounterKeys.WINS,
            target = 1,
            shardReward = 60,
            xpReward = 60,
        ),
        AchievementDef(
            id = "ach_alchemist",
            title = "Circle Alchemist",
            description = "Trigger 3 Elemental or Spiritual Reactions across duels.",
            counterKey = CounterKeys.REACTIONS,
            target = 3,
            shardReward = 95,
            xpReward = 90,
        ),
        AchievementDef(
            id = "ach_crowd_sweeper",
            title = "Tempest Sweeper",
            description = "Cast 5 AOE spell cards in battle.",
            counterKey = CounterKeys.AOE_CASTS,
            target = 5,
            shardReward = 95,
            xpReward = 90,
        ),
        AchievementDef(
            id = "ach_combo_tactician",
            title = "Blade & Trap Tactician",
            description = "Land 5 hits boosted by a Blade or Trap.",
            counterKey = CounterKeys.BUFFED_HITS,
            target = 5,
            shardReward = 100,
            xpReward = 100,
        ),
        AchievementDef(
            id = "ach_crit_savant",
            title = "Starlight Savant",
            description = "Land 5 critical strikes.",
            counterKey = CounterKeys.CRITS,
            target = 5,
            shardReward = 100,
            xpReward = 100,
        ),
        AchievementDef(
            id = "ach_crafter",
            title = "Runesmith Apprentice",
            description = "Upgrade or forge 3 card enhancements.",
            counterKey = CounterKeys.UPGRADES,
            target = 3,
            shardReward = 120,
            xpReward = 110,
        ),
        AchievementDef(
            id = "ach_spire_3",
            title = "Spire Climber",
            description = "Clear Campaign Stage IV (Hourglass Sanctum).",
            counterKey = "soloCleared",
            target = 4,
            shardReward = 140,
            xpReward = 140,
            usesSoloCleared = true,
        ),
        AchievementDef(
            id = "ach_grand_archon",
            title = "Grand Archon",
            description = "Conquer all 8 Campaign Stages across every school.",
            counterKey = "soloCleared",
            target = 8,
            shardReward = 300,
            xpReward = 300,
            usesSoloCleared = true,
        ),
    )

    fun progressFor(ach: AchievementDef, profile: WizardProfile): Int = when {
        ach.usesSoloCleared -> profile.soloCleared.toInt()
        ach.counterKey == CounterKeys.WINS -> maxOf(profile.wins.toInt(), profile.parsedCareerCounters[CounterKeys.WINS] ?: 0)
        else -> profile.parsedCareerCounters[ach.counterKey] ?: 0
    }
}
