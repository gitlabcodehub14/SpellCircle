package com.example.game

enum class EffectKind {
    BLADE,
    TRAP,
    SHIELD,
    DOT,
    HOT,
    PRIME;

    companion object {
        fun fromName(raw: String): EffectKind? =
            entries.firstOrNull { it.name.equals(raw, ignoreCase = true) }
    }
}

/**
 * Compact hanging effect stored as a token string so Firestore rooms stay flat and rules-safe.
 * Format: "KIND:SCHOOL:VALUE" or "KIND:SCHOOL:VALUE:TURNS" for DOT/HOT/PRIME.
 */
data class HangingEffect(
    val kind: EffectKind,
    val school: SpellSchool,
    val value: Int,
    val turnsRemaining: Int = 0,
) {
    fun toToken(): String = when (kind) {
        EffectKind.DOT, EffectKind.HOT, EffectKind.PRIME -> "${kind.name}:${school.name}:$value:$turnsRemaining"
        else -> "${kind.name}:${school.name}:$value"
    }

    fun shortLabel(): String = when (kind) {
        EffectKind.BLADE -> "+$value% ${if (school == SpellSchool.ARCANE) "ATK" else school.shortName}"
        EffectKind.TRAP -> "+$value% ${if (school == SpellSchool.ARCANE) "IN" else "${school.shortName} IN"}"
        EffectKind.SHIELD -> "-$value% ${if (school == SpellSchool.ARCANE) "DMG" else school.shortName}"
        EffectKind.DOT -> "$value/t (${turnsRemaining}t)"
        EffectKind.HOT -> "+$value/t (${turnsRemaining}t)"
        EffectKind.PRIME -> when (school) {
            SpellSchool.PYROMANCY -> "BURNING (${turnsRemaining}t)"
            SpellSchool.CRYOMANCY -> "CHILLED (${turnsRemaining}t)"
            SpellSchool.ELECTROMANCY -> "CHARGED (${turnsRemaining}t)"
            SpellSchool.CHRONOMANCY -> "ECHOED (${turnsRemaining}t)"
            SpellSchool.MYTHOMANCY -> "MARKED (${turnsRemaining}t)"
            SpellSchool.NECROMANCY -> "CURSED (${turnsRemaining}t)"
            SpellSchool.ARCANE -> "SEALED (${turnsRemaining}t)"
        }
    }

    companion object {
        fun fromToken(token: String): HangingEffect? {
            val parts = token.split(":")
            if (parts.size < 3) return null
            val kind = EffectKind.fromName(parts[0]) ?: return null
            val school = SpellSchool.fromName(parts[1])
            val value = parts[2].toIntOrNull() ?: return null
            val turns = parts.getOrNull(3)?.toIntOrNull() ?: 0
            return HangingEffect(kind, school, value, turns)
        }

        fun decodeAll(tokens: List<String>): List<HangingEffect> =
            tokens.mapNotNull(::fromToken)

        fun encodeAll(effects: List<HangingEffect>): List<String> =
            effects.takeLast(12).map(HangingEffect::toToken)
    }
}
