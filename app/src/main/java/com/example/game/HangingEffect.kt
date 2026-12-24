package com.example.game

enum class EffectKind {
    BLADE,
    TRAP,
    SHIELD,
    DOT,
    HOT;

    companion object {
        fun fromName(raw: String): EffectKind? =
            entries.firstOrNull { it.name.equals(raw, ignoreCase = true) }
    }
}

/**
 * Compact hanging effect stored as a token string so Firestore rooms stay flat and rules-safe.
 * Format: "KIND:SCHOOL:VALUE" or "KIND:SCHOOL:VALUE:TURNS" for DOT/HOT.
 */
data class HangingEffect(
    val kind: EffectKind,
    val school: SpellSchool,
    val value: Int,
    val turnsRemaining: Int = 0,
) {
    fun toToken(): String = when (kind) {
        EffectKind.DOT, EffectKind.HOT -> "${kind.name}:${school.name}:$value:$turnsRemaining"
        else -> "${kind.name}:${school.name}:$value"
    }

    fun shortLabel(): String = when (kind) {
        EffectKind.BLADE -> "+$value% ${if (school == SpellSchool.UNIVERSAL) "ATK" else school.displayName}"
        EffectKind.TRAP -> "+$value% ${if (school == SpellSchool.UNIVERSAL) "DMG IN" else "${school.displayName} IN"}"
        EffectKind.SHIELD -> "-$value% ${if (school == SpellSchool.UNIVERSAL) "DMG" else school.displayName}"
        EffectKind.DOT -> "$value/t (${turnsRemaining}t)"
        EffectKind.HOT -> "+$value/t (${turnsRemaining}t)"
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
