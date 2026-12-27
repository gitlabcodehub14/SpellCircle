package com.example.game

import kotlin.math.roundToInt

enum class CardPerk(
    val displayName: String,
    val shortBadge: String,
    val description: String,
    val craftCost: Int = 60,
) {
    NONE("None", "", "No perk forged", 0),
    SHARP("Keen Edge", "+CRIT", "+15% Crit chance on this spell", 60),
    PIERCE("Rune Pierce", "PIERCE", "Ignores 30% of enemy shields", 60),
    SIPHON("Soul Siphon", "SIPHON", "Heals 12% of damage dealt", 60),
    ECHO("Pip Echo", "ECHO", "25% chance to refund 1 Pip", 60),
    FOCUS("True Aim", "FOCUS", "+10% spell accuracy", 60);

    companion object {
        val craftable: List<CardPerk> = listOf(SHARP, PIERCE, SIPHON, ECHO, FOCUS)

        fun fromName(raw: String?): CardPerk =
            entries.firstOrNull { it.name.equals(raw, ignoreCase = true) } ?: NONE
    }
}

data class CardUpgrade(
    val cardId: String,
    val rank: Int = 0, // 0..MAX_RANK
    val perk: CardPerk = CardPerk.NONE,
) {
    val isUpgraded: Boolean get() = rank > 0 || perk != CardPerk.NONE

    fun toToken(): String = "$cardId:$rank:${perk.name}"

    fun rankStars(): String = when (rank) {
        1 -> "★"
        2 -> "★★"
        3 -> "★★★"
        else -> ""
    }

    fun nextUpgradeCost(): Int? = when (rank) {
        0 -> 40
        1 -> 75
        2 -> 120
        else -> null
    }

    companion object {
        const val MAX_RANK = 3
        const val MAX_UPGRADES_STORED = 64

        fun powerMultiplierFor(rank: Int): Float = when (rank.coerceIn(0, MAX_RANK)) {
            1 -> 1.15f
            2 -> 1.30f
            3 -> 1.48f
            else -> 1.0f
        }

        fun buffBonusFor(rank: Int): Int = when (rank.coerceIn(0, MAX_RANK)) {
            1 -> 5
            2 -> 10
            3 -> 16
            else -> 0
        }

        fun accuracyBonusFor(rank: Int, perk: CardPerk): Int {
            val rankAcc = when (rank.coerceIn(0, MAX_RANK)) {
                2 -> 4
                3 -> 8
                else -> 0
            }
            val perkAcc = if (perk == CardPerk.FOCUS) 10 else 0
            return rankAcc + perkAcc
        }

        fun fromToken(token: String): CardUpgrade? {
            val parts = token.split(":")
            if (parts.size < 2) return null
            val cardId = parts[0].trim()
            if (cardId.isBlank()) return null
            val rank = (parts[1].toIntOrNull() ?: 0).coerceIn(0, MAX_RANK)
            val perk = CardPerk.fromName(parts.getOrNull(2))
            return CardUpgrade(cardId = cardId, rank = rank, perk = perk)
        }

        fun decodeMap(tokens: List<String>): Map<String, CardUpgrade> =
            tokens.mapNotNull(::fromToken)
                .filter { it.isUpgraded }
                .associateBy { it.cardId }

        fun encodeMap(map: Map<String, CardUpgrade>): List<String> =
            map.values
                .filter { it.isUpgraded }
                .sortedBy { it.cardId }
                .take(MAX_UPGRADES_STORED)
                .map { it.toToken() }

        fun applyTo(spell: SpellCard, upgrade: CardUpgrade?): SpellCard {
            if (upgrade == null || !upgrade.isUpgraded) return spell
            val rank = upgrade.rank.coerceIn(0, MAX_RANK)
            val perk = upgrade.perk
            val isUtilityPercent = spell.category == SpellCategory.BLADE ||
                spell.category == SpellCategory.TRAP ||
                spell.category == SpellCategory.SHIELD

            val boostedPower = if (isUtilityPercent) {
                (spell.power + buffBonusFor(rank)).coerceAtMost(90)
            } else {
                (spell.power * powerMultiplierFor(rank)).roundToInt()
            }
            val boostedDot = if (spell.dotPerTurn > 0) {
                (spell.dotPerTurn * powerMultiplierFor(rank)).roundToInt()
            } else 0
            val boostedHeal = if (spell.bonusHeal > 0) {
                (spell.bonusHeal * powerMultiplierFor(rank)).roundToInt()
            } else 0
            val boostedAcc = (spell.accuracy + accuracyBonusFor(rank, perk)).coerceAtMost(100)

            return spell.copy(
                power = boostedPower,
                dotPerTurn = boostedDot,
                bonusHeal = boostedHeal,
                accuracy = boostedAcc,
                upgradeRank = rank,
                perk = perk,
            )
        }
    }
}
