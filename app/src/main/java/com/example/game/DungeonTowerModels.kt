package com.example.game

import com.example.R
import kotlin.math.roundToInt

enum class RunKind(val label: String) {
    DUNGEON("Dungeon"),
    TOWER("Tower"),
}

data class TowerRunDef(
    val id: String,
    val kind: RunKind,
    val name: String,
    val subtitle: String,
    val difficulty: String,
    val schoolFocus: School,
    val maxFloors: Int,
    val baseEnemyHp: Int,
    val hpScalePerFloor: Float,
    val damageBase: Float,
    val damagePerFloor: Float,
    val baseShardReward: Int,
    val shardPerFloor: Int,
    val baseXpReward: Int,
    val xpPerFloor: Int,
    val archetype: BossArchetype,
    val milestoneFloor: Int,
    val milestoneGearId: String?,
    val enemyPool: List<Pair<String, School>>,
) {
    fun shardRewardFor(floor: Int, isFirstClear: Boolean): Int {
        val raw = baseShardReward + (floor - 1).coerceAtLeast(0) * shardPerFloor
        return if (isFirstClear) raw else (raw * 0.70f).roundToInt().coerceAtLeast(25)
    }

    fun xpRewardFor(floor: Int, isFirstClear: Boolean): Int {
        val raw = baseXpReward + (floor - 1).coerceAtLeast(0) * xpPerFloor
        return if (isFirstClear) raw else (raw * 0.65f).roundToInt().coerceAtLeast(20)
    }
}

object DungeonTowerCatalog {
    val runs: List<TowerRunDef> = listOf(
        TowerRunDef(
            id = "dungeon_embervault",
            kind = RunKind.DUNGEON,
            name = "Embervault Dungeon",
            subtitle = "Elemental Triad Gauntlet • Pyro, Cryo & Electro",
            difficulty = "Adept → Veteran",
            schoolFocus = School.PYROMANCY,
            maxFloors = 5,
            baseEnemyHp = 480,
            hpScalePerFloor = 0.22f,
            damageBase = 0.80f,
            damagePerFloor = 0.055f,
            baseShardReward = 75,
            shardPerFloor = 38,
            baseXpReward = 80,
            xpPerFloor = 32,
            archetype = BossArchetype.RUSH_BURN,
            milestoneFloor = 5,
            milestoneGearId = "boots_astral_steppers",
            enemyPool = listOf(
                "Cinder Imp" to School.PYROMANCY,
                "Frost Guard" to School.CRYOMANCY,
                "Volt Sentry" to School.ELECTROMANCY,
                "Ember Warden" to School.PYROMANCY,
                "Vault Archmage" to School.ELECTROMANCY,
            ),
        ),
        TowerRunDef(
            id = "dungeon_echo_crypt",
            kind = RunKind.DUNGEON,
            name = "Crypt of Echoes",
            subtitle = "Spiritual Triad Dungeon • Chrono, Myth & Necro",
            difficulty = "Veteran → Master",
            schoolFocus = School.NECROMANCY,
            maxFloors = 6,
            baseEnemyHp = 560,
            hpScalePerFloor = 0.24f,
            damageBase = 0.86f,
            damagePerFloor = 0.055f,
            baseShardReward = 95,
            shardPerFloor = 45,
            baseXpReward = 100,
            xpPerFloor = 38,
            archetype = BossArchetype.NECRO_DRAIN,
            milestoneFloor = 6,
            milestoneGearId = "tome_chrono_hourglass",
            enemyPool = listOf(
                "Grave Acolyte" to School.NECROMANCY,
                "Rune Golem" to School.MYTHOMANCY,
                "Epoch Shade" to School.CHRONOMANCY,
                "Dread Sculptor" to School.MYTHOMANCY,
                "Crypt Sovereign" to School.NECROMANCY,
            ),
        ),
        TowerRunDef(
            id = "tower_sands_eternity",
            kind = RunKind.TOWER,
            name = "Sands of Eternity Tower",
            subtitle = "Balanced Ascent • Universal & All-School Bosses",
            difficulty = "Master → Archon",
            schoolFocus = School.ARCANE,
            maxFloors = 8,
            baseEnemyHp = 620,
            hpScalePerFloor = 0.23f,
            damageBase = 0.90f,
            damagePerFloor = 0.05f,
            baseShardReward = 110,
            shardPerFloor = 48,
            baseXpReward = 115,
            xpPerFloor = 42,
            archetype = BossArchetype.BALANCE_TACTICIAN,
            milestoneFloor = 8,
            milestoneGearId = "tome_arcane_equinox",
            enemyPool = listOf(
                "Sand Scout" to School.ARCANE,
                "Mirage Guard" to School.MYTHOMANCY,
                "Dusk Seer" to School.NECROMANCY,
                "Sun Acolyte" to School.PYROMANCY,
                "Scale Oracle" to School.ARCANE,
            ),
        ),
        TowerRunDef(
            id = "tower_astral_spire",
            kind = RunKind.TOWER,
            name = "The Astral Spire",
            subtitle = "12-Floor Scaling Tower • Archon & Mythic Drops",
            difficulty = "Archon → Mythic",
            schoolFocus = School.ELECTROMANCY,
            maxFloors = 12,
            baseEnemyHp = 700,
            hpScalePerFloor = 0.25f,
            damageBase = 0.94f,
            damagePerFloor = 0.05f,
            baseShardReward = 130,
            shardPerFloor = 55,
            baseXpReward = 135,
            xpPerFloor = 48,
            archetype = BossArchetype.TRIAD_CONVERGENCE,
            milestoneFloor = 12,
            milestoneGearId = "staff_spire_sovereign",
            enemyPool = listOf(
                "Spire Initiate" to School.ARCANE,
                "Pyro Herald" to School.PYROMANCY,
                "Glacial Warden" to School.CRYOMANCY,
                "Storm Executor" to School.ELECTROMANCY,
                "Chrono Arbiter" to School.CHRONOMANCY,
                "Titan Forgemaster" to School.MYTHOMANCY,
                "Soul Harvester" to School.NECROMANCY,
            ),
        ),
    )

    fun findById(id: String): TowerRunDef =
        runs.firstOrNull { it.id == id } ?: runs.first()

    fun generateFloorEnemies(run: TowerRunDef, floor: Int): List<CombatantState> {
        val clamped = floor.coerceIn(1, run.maxFloors)
        val isBossFloor = clamped == run.maxFloors || clamped % 3 == 0
        val count = when {
            clamped == run.maxFloors -> 3
            isBossFloor && clamped >= 3 -> 2
            clamped >= 5 && clamped % 2 == 0 -> 2
            else -> 1
        }
        val hpMultiplier = 1f + (clamped - 1) * run.hpScalePerFloor
        val dmgScale = (run.damageBase + (clamped - 1) * run.damagePerFloor).coerceAtMost(1.55f)

        return (0 until count).map { idx ->
            val poolEntry = run.enemyPool[(clamped - 1 + idx) % run.enemyPool.size]
            val roleHpFactor = when {
                idx == 0 && isBossFloor -> 1.25f
                idx == 0 -> 1.0f
                else -> 0.72f
            }
            val finalHp = (run.baseEnemyHp * hpMultiplier * roleHpFactor).roundToInt()
            val roleDmg = if (idx == 0) dmgScale else (dmgScale * 0.88f)
            val title = when {
                clamped == run.maxFloors && idx == 0 -> "${run.name.substringBefore(" ")} Lord"
                isBossFloor && idx == 0 -> "Floor $clamped Boss"
                else -> "Floor $clamped Guard"
            }
            val portrait = when (poolEntry.second) {
                School.PYROMANCY, School.ARCANE -> if (idx == 0) R.drawable.img_boss_ember else null
                School.ELECTROMANCY -> if (idx == 0) R.drawable.img_boss_tempest else null
                School.NECROMANCY -> if (idx == 0) R.drawable.img_boss_hollow_queen else null
                School.CHRONOMANCY -> if (idx == 0) R.drawable.img_enemy_spore_guardian else null
                else -> null
            }
            CombatantState(
                id = "${run.id}_f${clamped}_e$idx",
                name = if (idx == 0 && isBossFloor) "${poolEntry.first} ★" else poolEntry.first,
                title = title,
                school = poolEntry.second,
                hp = finalHp,
                maxHp = finalHp,
                regularPips = if (isBossFloor && idx == 0) 3 else 2,
                powerPips = if (clamped >= 6 && idx == 0) 1 else 0,
                damageScale = roleDmg,
                portraitRes = portrait,
                deckIds = deckForEnemySchool(poolEntry.second, isBossFloor || clamped >= 4),
            )
        }
    }

    /** Optional bonus mid-tower gear milestone on Astral Spire Floor 6. */
    fun bonusMidMilestoneGearId(run: TowerRunDef, floor: Int): String? =
        if (run.id == "tower_astral_spire" && floor == 6) "robe_obsidian_archon" else null

    fun parseRecordMap(tokens: List<String>): Map<String, Int> = buildMap {
        for (token in tokens) {
            val parts = token.split(":")
            if (parts.size == 2) {
                val floor = parts[1].toIntOrNull()
                if (parts[0].isNotBlank() && floor != null && floor >= 0) {
                    put(parts[0], floor)
                }
            }
        }
    }

    fun encodeRecordMap(map: Map<String, Int>): List<String> =
        map.entries
            .filter { it.value > 0 }
            .sortedBy { it.key }
            .take(16)
            .map { "${it.key}:${it.value.coerceAtMost(99)}" }

    private fun deckForEnemySchool(school: School, highTier: Boolean): List<String> = when (school) {
        School.PYROMANCY -> if (highTier) {
            listOf("ember_spark", "flame_wisp", "cinder_wave", "sunbird_flare", "pyro_blade")
        } else {
            listOf("ember_spark", "ember_spark", "flame_wisp", "pyro_blade", "quick_mend")
        }
        School.CRYOMANCY -> if (highTier) {
            listOf("frost_shard", "rime_serpent", "frost_nova", "glacial_lance", "glacier_ward")
        } else {
            listOf("frost_shard", "rime_serpent", "glacier_ward", "cryo_blade", "quick_mend")
        }
        School.ELECTROMANCY -> if (highTier) {
            listOf("spark_bolt", "volt_bats", "arc_surge", "rail_tempest", "electro_blade")
        } else {
            listOf("spark_bolt", "volt_bats", "electro_blade", "static_trap", "quick_mend")
        }
        School.CHRONOMANCY -> if (highTier) {
            listOf("chrono_dart", "vital_loop", "rift_pulse", "rewind_mend", "timeless_ward")
        } else {
            listOf("chrono_dart", "rewind_mend", "timeless_ward", "chrono_blade")
        }
        School.MYTHOMANCY -> if (highTier) {
            listOf("goblin_sigil", "stone_troll", "seismic_wave", "minotaur_cleave", "myth_blade")
        } else {
            listOf("goblin_sigil", "stone_troll", "myth_blade", "tower_shield")
        }
        School.NECROMANCY -> if (highTier) {
            listOf("shade_bolt", "wraith_bite", "dread_mist", "grim_reaper", "necro_blade")
        } else {
            listOf("shade_bolt", "wraith_bite", "necro_trap", "tower_shield")
        }
        School.ARCANE -> if (highTier) {
            listOf("scarab_glyph", "sand_squall", "judgment_orb", "spirit_blade", "hex_trap")
        } else {
            listOf("scarab_glyph", "quick_mend", "spirit_blade", "tower_shield")
        }
    }
}
