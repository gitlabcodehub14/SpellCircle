package com.example.game

import kotlin.math.min
import kotlin.math.roundToInt
import kotlin.random.Random

object SpellEngine {
    const val MAX_PIPS = 7
    const val HAND_SIZE = 7
    const val STARTING_REGULAR_PIPS = 2
    const val STARTING_POWER_PIPS = 1
    private const val BASE_CRIT_CHANCE_PERCENT = 20

    fun canAfford(wizardSchool: School, regularPips: Int, powerPips: Int, spell: SpellCard): Boolean {
        if (spell.pipCost == 0) return true
        val powerValue = if (spell.school.name == wizardSchool.name) 2 else 1
        return (regularPips + powerPips * powerValue) >= spell.pipCost
    }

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
            while (remaining >= 2 && pow > 0) {
                pow -= 1
                remaining -= 2
            }
            if (remaining == 1) {
                if (reg > 0) {
                    reg -= 1
                    remaining = 0
                } else if (pow > 0) {
                    pow -= 1
                    remaining = 0
                }
            }
            while (remaining > 0 && reg > 0) {
                reg -= 1
                remaining -= 1
            }
        } else {
            val regUsed = min(remaining, reg)
            reg -= regUsed
            remaining -= regUsed
            val powUsed = min(remaining, pow)
            pow -= powUsed
        }
        return reg.coerceAtLeast(0) to pow.coerceAtLeast(0)
    }

    fun grantRoundPip(state: CombatantState, rng: Random = Random): CombatantState {
        if (state.totalPips >= MAX_PIPS) return state
        val gotPower = rng.nextInt(100) < state.school.powerPipChance
        return if (gotPower) {
            state.copy(powerPips = state.powerPips + 1)
        } else {
            state.copy(regularPips = state.regularPips + 1)
        }
    }

    fun grantBonusPip(state: CombatantState, count: Int = 1): CombatantState {
        var reg = state.regularPips
        val pow = state.powerPips
        repeat(count) {
            if (reg + pow < MAX_PIPS) {
                reg += 1
            }
        }
        return state.copy(regularPips = reg, powerPips = pow)
    }

    fun detectReaction(attackSchool: SpellSchool, targetEffects: List<HangingEffect>): Pair<ElementalReaction?, HangingEffect?> {
        val prime = targetEffects.firstOrNull { it.kind == EffectKind.PRIME } ?: return null to null
        val reaction = when {
            attackSchool == SpellSchool.PYROMANCY && prime.school == SpellSchool.CRYOMANCY ->
                ElementalReaction(name = "MELT", damageMultiplier = 1.45f)
            attackSchool == SpellSchool.CRYOMANCY && prime.school == SpellSchool.PYROMANCY ->
                ElementalReaction(name = "SHATTER", damageMultiplier = 1.40f, stripShield = true)
            attackSchool == SpellSchool.ELECTROMANCY && prime.school == SpellSchool.CRYOMANCY ->
                ElementalReaction(name = "SUPERCONDUCT", damageMultiplier = 1.50f, pierceShield = true)
            attackSchool == SpellSchool.PYROMANCY && prime.school == SpellSchool.ELECTROMANCY ->
                ElementalReaction(name = "OVERLOAD", flatBonusDamage = 65, splashDamage = 45)
            attackSchool == SpellSchool.CHRONOMANCY ->
                ElementalReaction(name = "TIME ECHO", flatBonusDamage = 60, grantCasterPip = 1)
            else -> null
        }
        return reaction to if (reaction != null) prime else null
    }

    fun tickOverTimeEffects(state: CombatantState): Pair<CombatantState, List<String>> {
        if (!state.isAlive) return state to emptyList()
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
                    if (healed > 0) notes += "${state.name} rewound +$healed HP"
                    if (effect.turnsRemaining > 1) {
                        kept += effect.copy(turnsRemaining = effect.turnsRemaining - 1)
                    }
                }
                EffectKind.PRIME -> {
                    if (effect.turnsRemaining > 1) {
                        kept += effect.copy(turnsRemaining = effect.turnsRemaining - 1)
                    }
                }
                else -> kept += effect
            }
        }
        return state.copy(hp = hp, effects = kept) to notes
    }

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

        val echoRefund = spell.perk == CardPerk.ECHO && spell.pipCost > 0 && rng.nextInt(100) < 25

        val baseResult = when (spell.category) {
            SpellCategory.BLADE -> {
                val effect = HangingEffect(EffectKind.BLADE, spell.school, spell.power)
                updatedCaster = updatedCaster.copy(effects = (updatedCaster.effects + effect).takeLast(12))
                ResolutionResult(
                    caster = updatedCaster,
                    target = target,
                    actionText = "${caster.name} cast ${spell.name} (+${spell.power}% DMG)!",
                    actionType = "BUFF",
                    school = spell.school,
                    amount = spell.power,
                )
            }
            SpellCategory.SHIELD -> {
                val shieldPower = if (spell.perk == CardPerk.SIPHON) (spell.power + 10).coerceAtMost(90) else spell.power
                val effect = HangingEffect(EffectKind.SHIELD, spell.school, shieldPower)
                updatedCaster = updatedCaster.copy(effects = (updatedCaster.effects + effect).takeLast(12))
                ResolutionResult(
                    caster = updatedCaster,
                    target = target,
                    actionText = "${caster.name} raised ${spell.name} (-$shieldPower% IN)!",
                    actionType = "BUFF",
                    school = spell.school,
                    amount = shieldPower,
                )
            }
            SpellCategory.TRAP -> {
                val effect = HangingEffect(EffectKind.TRAP, spell.school, spell.power)
                val updatedTarget = target.copy(effects = (target.effects + effect).takeLast(12))
                ResolutionResult(
                    caster = updatedCaster,
                    target = updatedTarget,
                    actionText = "${caster.name} placed ${spell.name} (+${spell.power}% IN) on ${target.name}!",
                    actionType = "BUFF",
                    school = spell.school,
                    amount = spell.power,
                )
            }
            SpellCategory.HEAL, SpellCategory.HEAL_OVER_TIME -> {
                val critChance = BASE_CRIT_CHANCE_PERCENT + caster.school.bonusCritChance +
                    if (spell.perk == CardPerk.SHARP) 15 else 0
                val isCrit = rng.nextInt(100) < critChance
                val perkMult = if (spell.perk == CardPerk.SIPHON) 1.12f else 1.0f
                val rawHeal = (spell.power * perkMult * if (isCrit) 1.35f else 1.0f).roundToInt()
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
                    target = target,
                    actionText = "${caster.name} cast ${spell.name} (+$actualHeal HP)$critTag",
                    actionType = "HEAL",
                    school = spell.school,
                    critical = isCrit,
                    amount = actualHeal,
                )
            }
            SpellCategory.ATTACK, SpellCategory.ATTACK_DOT, SpellCategory.TEMPORAL_SURGE -> {
                val (casterAfter, hitResult) = resolveHitOnTarget(
                    caster = updatedCaster,
                    target = target,
                    spell = spell,
                    consumeBlades = true,
                    rng = rng,
                )
                var finalCaster = casterAfter
                var totalHealed = 0
                if (spell.category == SpellCategory.TEMPORAL_SURGE && spell.bonusHeal > 0) {
                    val before = finalCaster.hp
                    finalCaster = finalCaster.copy(hp = (finalCaster.hp + spell.bonusHeal).coerceAtMost(finalCaster.maxHp))
                    totalHealed += (finalCaster.hp - before)
                }
                if (spell.perk == CardPerk.SIPHON && hitResult.amount > 0) {
                    val siphonAmt = (hitResult.amount * 0.12f).roundToInt().coerceAtLeast(1)
                    val before = finalCaster.hp
                    finalCaster = finalCaster.copy(hp = (finalCaster.hp + siphonAmt).coerceAtMost(finalCaster.maxHp))
                    totalHealed += (finalCaster.hp - before)
                }
                if (spell.bonusPip > 0) {
                    finalCaster = grantBonusPip(finalCaster, spell.bonusPip)
                }
                val healNote = if (totalHealed > 0) " +${totalHealed}HP" else ""
                val reactionTag = hitResult.reactionName?.let { " [$it!]" } ?: ""
                val pipNote = if (spell.bonusPip > 0) " +${spell.bonusPip} Pip" else ""
                ResolutionResult(
                    caster = finalCaster,
                    target = hitResult.target,
                    actionText = "${caster.name} cast ${spell.name} → ${hitResult.amount} DMG!$healNote$pipNote$reactionTag${hitResult.suffix}",
                    actionType = if (hitResult.reactionName != null) "REACTION" else "DAMAGE",
                    school = spell.school,
                    critical = hitResult.critical,
                    amount = hitResult.amount,
                    shieldBlocked = hitResult.shieldBlocked,
                    reactionName = hitResult.reactionName,
                    splashDamage = hitResult.splashDamage,
                    hadBuffMultiplier = hitResult.hadBuffMultiplier,
                    siphonHealed = totalHealed,
                )
            }
        }

        return if (echoRefund) {
            baseResult.copy(
                caster = grantBonusPip(baseResult.caster, 1),
                actionText = "${baseResult.actionText} • ECHO +1 Pip!",
                pipRefunded = true,
            )
        } else {
            baseResult
        }
    }

    fun resolveAoeSpell(
        caster: CombatantState,
        targets: List<CombatantState>,
        spell: SpellCard,
        rng: Random = Random,
    ): AoeResolutionResult {
        if (!canAfford(caster.school, caster.regularPips, caster.powerPips, spell)) {
            return AoeResolutionResult(
                caster = caster,
                targets = targets,
                actionText = "${caster.name} lacked pips for ${spell.name}.",
                actionType = "PASS",
                school = spell.school,
            )
        }

        if (spell.accuracy < 100 && rng.nextInt(100) >= spell.accuracy) {
            return AoeResolutionResult(
                caster = caster,
                targets = targets,
                actionText = "${caster.name}'s AOE ${spell.name} FIZZLED! Pips kept.",
                actionType = "FIZZLE",
                school = spell.school,
                fizzled = true,
            )
        }

        val (newReg, newPow) = spendPips(caster.school, caster.regularPips, caster.powerPips, spell)
        var updatedCaster = caster.copy(regularPips = newReg, powerPips = newPow)

        var bladeMultiplier = 1f
        var usedBlade = false
        val keptCasterEffects = mutableListOf<HangingEffect>()
        for (ef in updatedCaster.effects) {
            if (ef.kind == EffectKind.BLADE && (ef.school == SpellSchool.UNIVERSAL || ef.school == spell.school)) {
                bladeMultiplier *= (1f + ef.value / 100f)
                usedBlade = true
            } else {
                keptCasterEffects += ef
            }
        }
        updatedCaster = updatedCaster.copy(effects = keptCasterEffects)

        val reactions = mutableListOf<String>()
        var totalDamage = 0
        var bonusPipsFromEcho = 0
        var anyCrit = false
        var anyBuffed = usedBlade
        val newTargets = targets.map { enemy ->
            if (!enemy.isAlive) return@map enemy
            val (cAfter, hit) = resolveHitOnTarget(
                caster = updatedCaster,
                target = enemy,
                spell = spell,
                consumeBlades = false,
                precomputedBladeMultiplier = bladeMultiplier,
                rng = rng,
            )
            updatedCaster = cAfter
            totalDamage += hit.amount
            if (hit.critical) anyCrit = true
            if (hit.hadBuffMultiplier) anyBuffed = true
            hit.reactionName?.let { r ->
                reactions += r
                if (r == "TIME ECHO") bonusPipsFromEcho += 1
            }
            hit.target
        }

        var totalHealed = 0
        if (spell.bonusHeal > 0) {
            val before = updatedCaster.hp
            updatedCaster = updatedCaster.copy(hp = (updatedCaster.hp + spell.bonusHeal).coerceAtMost(updatedCaster.maxHp))
            totalHealed += (updatedCaster.hp - before)
        }
        if (spell.perk == CardPerk.SIPHON && totalDamage > 0) {
            val siphonAmt = (totalDamage * 0.12f).roundToInt().coerceAtLeast(1)
            val before = updatedCaster.hp
            updatedCaster = updatedCaster.copy(hp = (updatedCaster.hp + siphonAmt).coerceAtMost(updatedCaster.maxHp))
            totalHealed += (updatedCaster.hp - before)
        }
        val healNote = if (totalHealed > 0) " • +$totalHealed HP" else ""

        val echoRefund = spell.perk == CardPerk.ECHO && spell.pipCost > 0 && rng.nextInt(100) < 25
        val totalBonusPips = spell.bonusPip + bonusPipsFromEcho.coerceAtMost(1) + if (echoRefund) 1 else 0
        if (totalBonusPips > 0) {
            updatedCaster = grantBonusPip(updatedCaster, totalBonusPips)
        }
        val pipNote = if (totalBonusPips > 0) " • +$totalBonusPips Pip" else ""
        val reactionNote = if (reactions.isNotEmpty()) " [${reactions.distinct().joinToString("+")}!]" else ""
        val aliveCount = targets.count { it.isAlive }

        return AoeResolutionResult(
            caster = updatedCaster,
            targets = newTargets,
            actionText = "AOE ${spell.name} hit $aliveCount foes for $totalDamage total DMG!$healNote$pipNote$reactionNote",
            actionType = if (reactions.isNotEmpty()) "REACTION" else "DAMAGE",
            school = spell.school,
            totalDamage = totalDamage,
            reactionsTriggered = reactions,
            anyCrit = anyCrit,
            anyBuffedHit = anyBuffed,
        )
    }

    private data class SingleHitOutcome(
        val target: CombatantState,
        val amount: Int,
        val critical: Boolean,
        val shieldBlocked: Boolean,
        val reactionName: String?,
        val splashDamage: Int,
        val hadBuffMultiplier: Boolean,
        val suffix: String,
    )

    private fun resolveHitOnTarget(
        caster: CombatantState,
        target: CombatantState,
        spell: SpellCard,
        consumeBlades: Boolean,
        precomputedBladeMultiplier: Float = 1f,
        rng: Random,
    ): Pair<CombatantState, SingleHitOutcome> {
        var multiplier = precomputedBladeMultiplier * caster.damageScale
        var hadBuff = precomputedBladeMultiplier > 1.001f
        var updatedCaster = caster

        if (consumeBlades) {
            val keptCasterEffects = mutableListOf<HangingEffect>()
            for (ef in updatedCaster.effects) {
                if (ef.kind == EffectKind.BLADE && (ef.school == SpellSchool.UNIVERSAL || ef.school == spell.school)) {
                    multiplier *= (1f + ef.value / 100f)
                    hadBuff = true
                } else {
                    keptCasterEffects += ef
                }
            }
            updatedCaster = updatedCaster.copy(effects = keptCasterEffects)
        }

        val (reaction, consumedPrime) = detectReaction(spell.school, target.effects)
        if (reaction != null) {
            multiplier *= reaction.damageMultiplier
            if (reaction.grantCasterPip > 0) {
                updatedCaster = grantBonusPip(updatedCaster, reaction.grantCasterPip)
            }
        }

        var shieldBlocked = false
        val remainingTargetEffects = mutableListOf<HangingEffect>()
        for (ef in target.effects) {
            if (ef == consumedPrime) continue
            val matchesSchool = ef.school == SpellSchool.UNIVERSAL || ef.school == spell.school
            when {
                ef.kind == EffectKind.TRAP && matchesSchool -> {
                    multiplier *= (1f + ef.value / 100f)
                    hadBuff = true
                }
                ef.kind == EffectKind.SHIELD && matchesSchool -> {
                    if (reaction?.stripShield == true || reaction?.pierceShield == true) {
                        // Shatter / Superconduct breaks right through shields
                    } else {
                        val effectiveBlock = if (spell.perk == CardPerk.PIERCE) {
                            (ef.value - 30).coerceAtLeast(0)
                        } else ef.value
                        multiplier *= (1f - effectiveBlock / 100f)
                        shieldBlocked = effectiveBlock > 0
                    }
                }
                else -> remainingTargetEffects += ef
            }
        }

        val critChance = BASE_CRIT_CHANCE_PERCENT + caster.school.bonusCritChance +
            if (spell.perk == CardPerk.SHARP) 15 else 0
        val isCrit = rng.nextInt(100) < critChance
        if (isCrit) multiplier *= 1.5f

        val damage = (spell.power * multiplier + (reaction?.flatBonusDamage ?: 0)).roundToInt().coerceAtLeast(1)
        val newTargetHp = (target.hp - damage).coerceAtLeast(0)

        var finalEffects: List<HangingEffect> = remainingTargetEffects
        if (newTargetHp > 0) {
            if (spell.category == SpellCategory.ATTACK_DOT && spell.dotPerTurn > 0) {
                finalEffects = (finalEffects + HangingEffect(
                    EffectKind.DOT, spell.school, spell.dotPerTurn, spell.durationTurns
                )).takeLast(12)
            }
            if (reaction == null && spell.school in setOf(SpellSchool.PYROMANCY, SpellSchool.CRYOMANCY, SpellSchool.ELECTROMANCY)) {
                finalEffects = finalEffects.filterNot { it.kind == EffectKind.PRIME } +
                    HangingEffect(EffectKind.PRIME, spell.school, 0, 3)
            }
        }

        val tags = buildList {
            if (isCrit) add("CRIT")
            if (shieldBlocked) add("SHIELDED")
            if (spell.perk == CardPerk.PIERCE) add("PIERCE")
            if (spell.category == SpellCategory.ATTACK_DOT) add("BURN")
        }
        val suffix = if (tags.isEmpty()) "" else " (${tags.joinToString(", ")})"
        return updatedCaster to SingleHitOutcome(
            target = target.copy(hp = newTargetHp, effects = finalEffects.takeLast(12)),
            amount = damage,
            critical = isCrit,
            shieldBlocked = shieldBlocked,
            reactionName = reaction?.name,
            splashDamage = reaction?.splashDamage ?: 0,
            hadBuffMultiplier = hadBuff,
            suffix = suffix,
        )
    }

    fun chooseAiSpell(
        enemy: CombatantState,
        player: CombatantState,
        archetype: BossArchetype,
        deck: List<SpellCard>,
        rng: Random = Random,
    ): SpellCard? {
        val affordable = deck.filter { canAfford(enemy.school, enemy.regularPips, enemy.powerPips, it) }
        if (affordable.isEmpty()) return null

        val healChance = if (archetype == BossArchetype.TIME_SUSTAIN) 70 else 45
        if (enemy.hpFraction < 0.45f) {
            affordable.firstOrNull { it.category == SpellCategory.HEAL || it.category == SpellCategory.HEAL_OVER_TIME }
                ?.let { if (rng.nextInt(100) < healChance) return it }
        }

        val hasBlade = enemy.effects.any { it.kind == EffectKind.BLADE }
        val hasShield = enemy.effects.any { it.kind == EffectKind.SHIELD }
        if (archetype == BossArchetype.WARD_WALL && !hasShield && rng.nextInt(100) < 45) {
            affordable.firstOrNull { it.category == SpellCategory.SHIELD }?.let { return it }
        }
        if (archetype == BossArchetype.VOLT_BURST && !hasBlade && rng.nextInt(100) < 40) {
            affordable.firstOrNull { it.category == SpellCategory.BLADE }?.let { return it }
        }

        val attacks = affordable.filter {
            it.category == SpellCategory.ATTACK ||
                it.category == SpellCategory.ATTACK_DOT ||
                it.category == SpellCategory.TEMPORAL_SURGE
        }
        if (attacks.isNotEmpty()) {
            return if (rng.nextInt(100) < 65) attacks.maxByOrNull { it.power } else attacks.random(rng)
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

data class AoeResolutionResult(
    val caster: CombatantState,
    val targets: List<CombatantState>,
    val actionText: String,
    val actionType: String,
    val school: SpellSchool,
    val fizzled: Boolean = false,
    val totalDamage: Int = 0,
    val reactionsTriggered: List<String> = emptyList(),
    val anyCrit: Boolean = false,
    val anyBuffedHit: Boolean = false,
)
