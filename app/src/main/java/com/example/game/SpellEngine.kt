package com.example.game

import kotlin.math.min
import kotlin.math.roundToInt
import kotlin.random.Random

object SpellEngine {
    const val MAX_PIPS = 7
    const val HAND_SIZE = 7
    private const val CRIT_CHANCE_PERCENT = 15

    /**
     * Checks if a wizard can pay for [spell] using regular pips (1) and power pips
     * (2 for spells of the wizard's own school, 1 for off-school / universal spells).
     */
    fun canAfford(wizardSchool: School, regularPips: Int, powerPips: Int, spell: SpellCard): Boolean {
        if (spell.pipCost == 0) return true
        val powerValue = if (spell.school.name == wizardSchool.name) 2 else 1
        val maxSpend = regularPips + powerPips * powerValue
        return maxSpend >= spell.pipCost
    }

    /**
     * Spends the minimum number of pips required to cast [spell], preferring regular pips
     * when paying an odd amount on a matching-school spell to preserve power pips.
     */
    fun spendPips(
        wizardSchool: School,
        regularPips: Int,
        powerPips: Int,
        spell: SpellCard,
    ): Pair<Int, Int> {
        var remaining = spell.pipCost
        var reg = regularPips
        var pow = powerPips
        if (remaining <= 0) return reg to pow

        val isOwnSchool = spell.school.name == wizardSchool.name
        if (isOwnSchool) {
            // Spend power pips for pairs first
            while (remaining >= 2 && pow > 0) {
                pow -= 1
                remaining -= 2
            }
            // If 1 left, prefer regular pip; otherwise break a power pip
            if (remaining == 1) {
                if (reg > 0) {
                    reg -= 1
                    remaining = 0
                } else if (pow > 0) {
                    pow -= 1
                    remaining = 0
                }
            }
            // If still remaining (meaning pow == 0), use regular pips
            while (remaining > 0 && reg > 0) {
                reg -= 1
                remaining -= 1
            }
        } else {
            // Off-school or universal: spend regular pips first, then power pips as 1 each
            val regUsed = min(remaining, reg)
            reg -= regUsed
            remaining -= regUsed
            val powUsed = min(remaining, pow)
            pow -= powUsed
        }
        return reg.coerceAtLeast(0) to pow.coerceAtLeast(0)
    }

    /**
     * Grants 1 pip (or a Power Pip based on the wizard's school chance) at the start of a round.
     */
    fun grantRoundPip(state: CombatantState, rng: Random = Random): CombatantState {
        if (state.totalPips >= MAX_PIPS) return state
        val gotPower = rng.nextInt(100) < state.school.powerPipChance
        return if (gotPower) {
            state.copy(powerPips = state.powerPips + 1)
        } else {
            state.copy(regularPips = state.regularPips + 1)
        }
    }

    /**
     * Ticks DoT (Burn) and HoT (Regen) effects on [state] at the start of their turn.
     */
    fun tickOverTimeEffects(state: CombatantState): Pair<CombatantState, List<String>> {
        var hp = state.hp
        val notes = mutableListOf<String>()
        val kept = mutableListOf<HangingEffect>()

        for (effect in state.effects) {
            when (effect.kind) {
                EffectKind.DOT -> {
                    hp = (hp - effect.value).coerceAtLeast(0)
                    notes += "${state.name} burned for ${effect.value} DMG"
                    if (effect.turnsRemaining > 1) {
                        kept += effect.copy(turnsRemaining = effect.turnsRemaining - 1)
                    }
                }
                EffectKind.HOT -> {
                    val before = hp
                    hp = (hp + effect.value).coerceAtMost(state.maxHp)
                    val healed = hp - before
                    if (healed > 0) {
                        notes += "${state.name} regenerated +$healed HP"
                    }
                    if (effect.turnsRemaining > 1) {
                        kept += effect.copy(turnsRemaining = effect.turnsRemaining - 1)
                    }
                }
                else -> kept += effect
            }
        }
        return state.copy(hp = hp, effects = kept) to notes
    }

    /**
     * Resolves casting [spell] from [caster] onto [target], consuming blades, traps, and shields.
     * On fizzle, pips are NOT consumed (classic Wizard101 rule).
     */
    fun resolveSpell(
        caster: CombatantState,
        target: CombatantState,
        spell: SpellCard,
        rng: Random = Random,
    ): ResolutionResult {
        if (!canAfford(caster.school, caster.regularPips, caster.powerPips, spell)) {
            return ResolutionResult(
                caster = caster,
                target = target,
                actionText = "${caster.name} lacked pips for ${spell.name}.",
                actionType = "PASS",
                school = spell.school,
            )
        }

        // Accuracy check (spells fizzle and keep pips if roll >= accuracy)
        if (spell.accuracy < 100 && rng.nextInt(100) >= spell.accuracy) {
            return ResolutionResult(
                caster = caster,
                target = target,
                actionText = "${caster.name}'s ${spell.name} FIZZLED! Pips kept.",
                actionType = "FIZZLE",
                school = spell.school,
                fizzled = true,
            )
        }

        val (newReg, newPow) = spendPips(caster.school, caster.regularPips, caster.powerPips, spell)
        var updatedCaster = caster.copy(regularPips = newReg, powerPips = newPow)
        var updatedTarget = target

        return when (spell.category) {
            SpellCategory.BLADE -> {
                val effect = HangingEffect(EffectKind.BLADE, spell.school, spell.power)
                updatedCaster = updatedCaster.copy(effects = (updatedCaster.effects + effect).takeLast(12))
                ResolutionResult(
                    caster = updatedCaster,
                    target = updatedTarget,
                    actionText = "${caster.name} cast ${spell.name} (+${spell.power}% DMG)!",
                    actionType = "BUFF",
                    school = spell.school,
                    amount = spell.power,
                )
            }
            SpellCategory.SHIELD -> {
                val effect = HangingEffect(EffectKind.SHIELD, spell.school, spell.power)
                updatedCaster = updatedCaster.copy(effects = (updatedCaster.effects + effect).takeLast(12))
                ResolutionResult(
                    caster = updatedCaster,
                    target = updatedTarget,
                    actionText = "${caster.name} raised ${spell.name} (-${spell.power}% IN)!",
                    actionType = "BUFF",
                    school = spell.school,
                    amount = spell.power,
                )
            }
            SpellCategory.TRAP -> {
                val effect = HangingEffect(EffectKind.TRAP, spell.school, spell.power)
                updatedTarget = updatedTarget.copy(effects = (updatedTarget.effects + effect).takeLast(12))
                ResolutionResult(
                    caster = updatedCaster,
                    target = updatedTarget,
                    actionText = "${caster.name} placed ${spell.name} (+${spell.power}% IN)!",
                    actionType = "BUFF",
                    school = spell.school,
                    amount = spell.power,
                )
            }
            SpellCategory.HEAL, SpellCategory.HEAL_OVER_TIME -> {
                val isCrit = rng.nextInt(100) < CRIT_CHANCE_PERCENT
                val rawHeal = if (isCrit) (spell.power * 1.35f).roundToInt() else spell.power
                val before = updatedCaster.hp
                val newHp = (before + rawHeal).coerceAtMost(updatedCaster.maxHp)
                val actualHeal = newHp - before
                var nextEffects = updatedCaster.effects
                if (spell.category == SpellCategory.HEAL_OVER_TIME && spell.dotPerTurn > 0) {
                    nextEffects = (nextEffects + HangingEffect(
                        EffectKind.HOT, spell.school, spell.dotPerTurn, spell.durationTurns
                    )).takeLast(12)
                }
                updatedCaster = updatedCaster.copy(hp = newHp, effects = nextEffects)
                val critTag = if (isCrit) " CRIT!" else ""
                ResolutionResult(
                    caster = updatedCaster,
                    target = updatedTarget,
                    actionText = "${caster.name} cast ${spell.name} (+$actualHeal HP)$critTag",
                    actionType = "HEAL",
                    school = spell.school,
                    critical = isCrit,
                    amount = actualHeal,
                )
            }
            SpellCategory.ATTACK, SpellCategory.ATTACK_DOT -> {
                var multiplier = 1.0f
                val remainingCasterEffects = mutableListOf<HangingEffect>()
                for (ef in updatedCaster.effects) {
                    if (ef.kind == EffectKind.BLADE && (ef.school == SpellSchool.UNIVERSAL || ef.school == spell.school)) {
                        multiplier *= (1f + ef.value / 100f)
                    } else {
                        remainingCasterEffects += ef
                    }
                }

                var shieldBlocked = false
                val remainingTargetEffects = mutableListOf<HangingEffect>()
                for (ef in updatedTarget.effects) {
                    val matchesSchool = ef.school == SpellSchool.UNIVERSAL || ef.school == spell.school
                    when {
                        ef.kind == EffectKind.TRAP && matchesSchool -> {
                            multiplier *= (1f + ef.value / 100f)
                        }
                        ef.kind == EffectKind.SHIELD && matchesSchool -> {
                            multiplier *= (1f - ef.value / 100f)
                            shieldBlocked = true
                        }
                        else -> remainingTargetEffects += ef
                    }
                }

                val isCrit = rng.nextInt(100) < CRIT_CHANCE_PERCENT
                if (isCrit) multiplier *= 1.4f

                val damage = (spell.power * multiplier).roundToInt().coerceAtLeast(1)
                val newTargetHp = (updatedTarget.hp - damage).coerceAtLeast(0)

                var finalTargetEffects: List<HangingEffect> = remainingTargetEffects
                if (spell.category == SpellCategory.ATTACK_DOT && spell.dotPerTurn > 0 && newTargetHp > 0) {
                    finalTargetEffects = (finalTargetEffects + HangingEffect(
                        EffectKind.DOT, spell.school, spell.dotPerTurn, spell.durationTurns
                    )).takeLast(12)
                }

                updatedCaster = updatedCaster.copy(effects = remainingCasterEffects)
                updatedTarget = updatedTarget.copy(hp = newTargetHp, effects = finalTargetEffects)

                val tags = buildList {
                    if (isCrit) add("CRIT")
                    if (shieldBlocked) add("SHIELDED")
                    if (spell.category == SpellCategory.ATTACK_DOT) add("BURN")
                }
                val suffix = if (tags.isEmpty()) "" else " [${tags.joinToString(", ")}]"
                ResolutionResult(
                    caster = updatedCaster,
                    target = updatedTarget,
                    actionText = "${caster.name} cast ${spell.name} → $damage DMG!$suffix",
                    actionType = "DAMAGE",
                    school = spell.school,
                    critical = isCrit,
                    amount = damage,
                    shieldBlocked = shieldBlocked,
                )
            }
        }
    }

    /**
     * Picks a tactical card for a solo boss AI to cast, or null to pass and bank pips.
     */
    fun chooseAiSpell(
        boss: CombatantState,
        player: CombatantState,
        deck: List<SpellCard>,
        rng: Random = Random,
    ): SpellCard? {
        val affordable = deck.filter { canAfford(boss.school, boss.regularPips, boss.powerPips, it) }
        if (affordable.isEmpty()) return null

        val hpRatio = boss.hpFraction
        if (hpRatio < 0.45f) {
            val heal = affordable.firstOrNull { it.category == SpellCategory.HEAL || it.category == SpellCategory.HEAL_OVER_TIME }
            if (heal != null && rng.nextInt(100) < 75) return heal
        }

        // Lethal attack priority
        val lethal = affordable.firstOrNull {
            (it.category == SpellCategory.ATTACK || it.category == SpellCategory.ATTACK_DOT) && it.power >= player.hp
        }
        if (lethal != null) return lethal

        // Consider placing a blade or shield early
        val hasBlade = boss.effects.any { it.kind == EffectKind.BLADE }
        val hasShield = boss.effects.any { it.kind == EffectKind.SHIELD }
        if (!hasBlade && rng.nextInt(100) < 40) {
            affordable.firstOrNull { it.category == SpellCategory.BLADE }?.let { return it }
        }
        if (!hasShield && player.totalPips >= 3 && rng.nextInt(100) < 35) {
            affordable.firstOrNull { it.category == SpellCategory.SHIELD }?.let { return it }
        }

        // Highest impact affordable attack
        val attacks = affordable.filter { it.category == SpellCategory.ATTACK || it.category == SpellCategory.ATTACK_DOT }
        if (attacks.isNotEmpty()) {
            return attacks.maxByOrNull { it.power + it.dotPerTurn * it.durationTurns }
        }

        return affordable.randomOrNull(rng)
    }

    fun refillHand(
        currentHand: List<SpellCard>,
        drawPile: MutableList<SpellCard>,
        fullDeck: List<SpellCard>,
        targetSize: Int = HAND_SIZE,
    ): List<SpellCard> {
        val hand = currentHand.toMutableList()
        while (hand.size < targetSize) {
            if (drawPile.isEmpty()) {
                drawPile.addAll(fullDeck.shuffled())
            }
            if (drawPile.isEmpty()) break
            hand += drawPile.removeAt(0)
        }
        return hand
    }
}
