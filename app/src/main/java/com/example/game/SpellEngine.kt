package com.example.game

import kotlin.math.min
import kotlin.math.roundToInt
import kotlin.random.Random

object SpellEngine {
    const val MAX_PIPS = 7
    const val HAND_SIZE = 7
    const val STARTING_REGULAR_PIPS = 2
    const val STARTING_POWER_PIPS = 0
    private const val BASE_CRIT_CHANCE_PERCENT = 12
    private const val BASE_DRAIN_RATIO = 0.50f
    private const val BASE_MYTH_PIERCE = 50

    private fun masteryFor(caster: CombatantState, spellSchool: SpellSchool): MasteryBonuses {
        val mapped = spellSchool.toSchool()
        val rank = caster.masteryRanks[mapped] ?: 1
        return SchoolMasteryCatalog.bonusesForSchool(mapped, rank)
    }

    fun canAfford(wizardSchool: School, regularPips: Int, powerPips: Int, spell: SpellCard): Boolean {
        if (spell.pipCost == 0) return true
        val powerValue = if (spell.school.name == wizardSchool.name) 2 else 1
        return (regularPips + powerPips * powerValue) >= spell.pipCost
    }

    /** Checks whether the player has enough pips for their equipped Pet to consume. */
    fun canAffordPetAbility(player: CombatantState, pet: PetDef): Boolean =
        canAfford(player.school, player.regularPips, player.powerPips, pet.activeAbility.toBattleSpell())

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
        val chance = (state.school.powerPipChance +
            SchoolMasteryCatalog.totalPowerPipBonus(state.masteryRanks) +
            state.gearBonuses.powerPipChance)
            .coerceAtMost(95)
        val gotPower = rng.nextInt(100) < chance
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

    /**
     * Full 7-school Combat Circle Reactions across the Elemental Triad, Spiritual Triad, and Arcane Hub.
     */
    fun detectReaction(attackSchool: SpellSchool, targetEffects: List<HangingEffect>): Pair<ElementalReaction?, HangingEffect?> {
        val prime = targetEffects.firstOrNull { it.kind == EffectKind.PRIME } ?: return null to null
        val reaction = when {
            // Elemental Triad reactions
            attackSchool == SpellSchool.PYROMANCY && prime.school == SpellSchool.CRYOMANCY ->
                ElementalReaction(name = "MELT", damageMultiplier = 1.40f)
            attackSchool == SpellSchool.CRYOMANCY && prime.school == SpellSchool.PYROMANCY ->
                ElementalReaction(name = "SHATTER", damageMultiplier = 1.35f, stripShield = true)
            attackSchool == SpellSchool.ELECTROMANCY && prime.school == SpellSchool.CRYOMANCY ->
                ElementalReaction(name = "SUPERCONDUCT", damageMultiplier = 1.45f, pierceShield = true)
            attackSchool == SpellSchool.PYROMANCY && prime.school == SpellSchool.ELECTROMANCY ->
                ElementalReaction(name = "OVERLOAD", flatBonusDamage = 60, splashDamage = 40)

            // Spiritual Triad reactions
            attackSchool == SpellSchool.CHRONOMANCY && prime.school == SpellSchool.NECROMANCY ->
                ElementalReaction(name = "PURIFY", damageMultiplier = 1.35f, healCaster = 55, isSpiritual = true)
            attackSchool == SpellSchool.NECROMANCY && prime.school == SpellSchool.MYTHOMANCY ->
                ElementalReaction(name = "SOUL REND", damageMultiplier = 1.38f, drainBonusRatio = 0.25f, isSpiritual = true)
            attackSchool == SpellSchool.MYTHOMANCY && prime.school == SpellSchool.CHRONOMANCY ->
                ElementalReaction(name = "SHATTERED WILL", damageMultiplier = 1.35f, stripShield = true, isSpiritual = true)
            attackSchool == SpellSchool.NECROMANCY && prime.school != SpellSchool.NECROMANCY ->
                ElementalReaction(name = "BLIGHT", flatBonusDamage = 50, applyCurseDot = 35, isSpiritual = true)
            attackSchool == SpellSchool.MYTHOMANCY && prime.school != SpellSchool.MYTHOMANCY ->
                ElementalReaction(name = "STUN QUAKE", flatBonusDamage = 50, pierceShield = true, isSpiritual = true)

            // Cross-triad Chrono Time Echo & Arcane (Balance) Equilibrium
            attackSchool == SpellSchool.CHRONOMANCY && prime.school != SpellSchool.CHRONOMANCY ->
                ElementalReaction(name = "TIME ECHO", flatBonusDamage = 55, grantCasterPip = 1)
            attackSchool == SpellSchool.ARCANE ->
                ElementalReaction(name = "EQUILIBRIUM", damageMultiplier = 1.25f, healCaster = 40, stripShield = true)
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
                    val verb = if (effect.school == SpellSchool.NECROMANCY) "suffered curse" else "burned"
                    notes += "${state.name} $verb for ${effect.value} DMG"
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

        val mastery = masteryFor(caster, spell.school)
        val effectiveAccuracy = (spell.accuracy + mastery.accuracyBonus + caster.gearBonuses.accuracy).coerceAtMost(100)
        if (effectiveAccuracy < 100 && rng.nextInt(100) >= effectiveAccuracy) {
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
                val shieldBonus = SchoolMasteryCatalog.totalShieldBonus(caster.masteryRanks) +
                    caster.gearBonuses.shieldPercent
                val perkBonus = if (spell.perk == CardPerk.SIPHON) 10 else 0
                val shieldPower = (spell.power + perkBonus + shieldBonus).coerceAtMost(90)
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
                    mastery.critChanceBonus + caster.gearBonuses.critChance +
                    if (spell.perk == CardPerk.SHARP) 15 else 0
                val isCrit = rng.nextInt(100) < critChance
                val perkMult = if (spell.perk == CardPerk.SIPHON) 1.12f else 1.0f
                val healMasteryMult = 1f + (mastery.healBonusPercent + caster.gearBonuses.healPercent) / 100f
                val rawHeal = (spell.power * perkMult * healMasteryMult * if (isCrit) 1.35f else 1.0f).roundToInt()
                val before = updatedCaster.hp
                val newHp = (before + rawHeal).coerceAtMost(updatedCaster.maxHp)
                val actualHeal = newHp - before
                var nextEffects = updatedCaster.effects
                if (spell.category == SpellCategory.HEAL_OVER_TIME && spell.dotPerTurn > 0) {
                    val hotVal = (spell.dotPerTurn * healMasteryMult).roundToInt()
                    nextEffects = (nextEffects + HangingEffect(
                        EffectKind.HOT, spell.school, hotVal, spell.durationTurns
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
            SpellCategory.ATTACK,
            SpellCategory.ATTACK_DOT,
            SpellCategory.TEMPORAL_SURGE,
            SpellCategory.PIERCE_ATTACK,
            SpellCategory.DRAIN,
            -> {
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
                if (hitResult.reactionHeal > 0) {
                    val before = finalCaster.hp
                    finalCaster = finalCaster.copy(hp = (finalCaster.hp + hitResult.reactionHeal).coerceAtMost(finalCaster.maxHp))
                    totalHealed += (finalCaster.hp - before)
                }
                val drainPct = when {
                    spell.category == SpellCategory.DRAIN ->
                        BASE_DRAIN_RATIO + (mastery.drainBonusPercent + caster.gearBonuses.drainPercent) / 100f +
                            hitResult.drainBonusRatio
                    else -> hitResult.drainBonusRatio
                } + if (spell.perk == CardPerk.SIPHON) 0.12f else 0f

                if (drainPct > 0f && hitResult.amount > 0) {
                    val siphonAmt = (hitResult.amount * drainPct).roundToInt().coerceAtLeast(1)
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
                    matchupKind = hitResult.matchupKind,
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

        val mastery = masteryFor(caster, spell.school)
        val effectiveAccuracy = (spell.accuracy + mastery.accuracyBonus + caster.gearBonuses.accuracy).coerceAtMost(100)
        if (effectiveAccuracy < 100 && rng.nextInt(100) >= effectiveAccuracy) {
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
            if (ef.kind == EffectKind.BLADE && (ef.school == SpellSchool.ARCANE || ef.school == spell.school)) {
                bladeMultiplier *= (1f + ef.value / 100f)
                usedBlade = true
            } else {
                keptCasterEffects += ef
            }
        }
        updatedCaster = updatedCaster.copy(effects = keptCasterEffects)

        val reactions = mutableListOf<String>()
        var totalDamage = 0
        var reactionHealSum = 0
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
            reactionHealSum += hit.reactionHeal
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
        if (reactionHealSum > 0) {
            val before = updatedCaster.hp
            updatedCaster = updatedCaster.copy(hp = (updatedCaster.hp + reactionHealSum).coerceAtMost(updatedCaster.maxHp))
            totalHealed += (updatedCaster.hp - before)
        }
        val drainPct = (if (spell.category == SpellCategory.DRAIN) {
            BASE_DRAIN_RATIO + (mastery.drainBonusPercent + caster.gearBonuses.drainPercent) / 100f
        } else 0f) + if (spell.perk == CardPerk.SIPHON) 0.12f else 0f
        if (drainPct > 0f && totalDamage > 0) {
            val siphonAmt = (totalDamage * drainPct).roundToInt().coerceAtLeast(1)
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
        val reactionHeal: Int,
        val drainBonusRatio: Float,
        val hadBuffMultiplier: Boolean,
        val matchupKind: MatchupKind,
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
        val matchup = CombatTriangle.matchup(spell.school, target.school)
        var multiplier = precomputedBladeMultiplier * caster.damageScale * matchup.multiplier
        var hadBuff = precomputedBladeMultiplier > 1.001f
        var updatedCaster = caster

        if (consumeBlades) {
            val keptCasterEffects = mutableListOf<HangingEffect>()
            for (ef in updatedCaster.effects) {
                if (ef.kind == EffectKind.BLADE && (ef.school == SpellSchool.ARCANE || ef.school == spell.school)) {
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

        val mastery = masteryFor(caster, spell.school)
        val totalPierce = (if (spell.category == SpellCategory.PIERCE_ATTACK) BASE_MYTH_PIERCE else 0) +
            (if (spell.perk == CardPerk.PIERCE) 30 else 0) +
            mastery.pierceBonusPercent +
            caster.gearBonuses.piercePercent

        var shieldBlocked = false
        val remainingTargetEffects = mutableListOf<HangingEffect>()
        for (ef in target.effects) {
            if (ef == consumedPrime) continue
            val matchesSchool = ef.school == SpellSchool.ARCANE || ef.school == spell.school
            when {
                ef.kind == EffectKind.TRAP && matchesSchool -> {
                    multiplier *= (1f + ef.value / 100f)
                    hadBuff = true
                }
                ef.kind == EffectKind.SHIELD && matchesSchool -> {
                    if (reaction?.stripShield == true || reaction?.pierceShield == true) {
                        // Shatter / Superconduct / Equilibrium / Stun Quake breaks right through shields
                    } else {
                        val effectiveBlock = (ef.value - totalPierce).coerceAtLeast(0)
                        multiplier *= (1f - effectiveBlock / 100f)
                        shieldBlocked = effectiveBlock > 0
                    }
                }
                else -> remainingTargetEffects += ef
            }
        }

        val critChance = BASE_CRIT_CHANCE_PERCENT + caster.school.bonusCritChance +
            mastery.critChanceBonus + caster.gearBonuses.critChance +
            if (spell.perk == CardPerk.SHARP) 15 else 0
        val isCrit = rng.nextInt(100) < critChance
        val targetCritResist = SchoolMasteryCatalog.totalCritDamageResist(target.masteryRanks)
        if (isCrit) {
            val critMult = (1.5f + mastery.critMultiplierBonus - targetCritResist).coerceAtLeast(1.15f)
            multiplier *= critMult
        }
        val totalDmgBonus = mastery.damageBonusPercent + caster.gearBonuses.damagePercent
        if (totalDmgBonus > 0) {
            multiplier *= (1f + totalDmgBonus / 100f)
        }

        val damage = (spell.power * multiplier + (reaction?.flatBonusDamage ?: 0)).roundToInt().coerceAtLeast(1)
        val newTargetHp = (target.hp - damage).coerceAtLeast(0)

        var finalEffects: List<HangingEffect> = remainingTargetEffects
        if (newTargetHp > 0) {
            if (spell.category == SpellCategory.ATTACK_DOT && spell.dotPerTurn > 0) {
                val boostedDot = (spell.dotPerTurn * (1f + totalDmgBonus / 100f)).roundToInt()
                val boostedDur = spell.durationTurns + mastery.dotDurationBonus
                finalEffects = (finalEffects + HangingEffect(
                    EffectKind.DOT, spell.school, boostedDot, boostedDur
                )).takeLast(12)
            }
            if (reaction?.applyCurseDot != null && reaction.applyCurseDot > 0) {
                finalEffects = (finalEffects + HangingEffect(
                    EffectKind.DOT, SpellSchool.NECROMANCY, reaction.applyCurseDot, 2
                )).takeLast(12)
            }
            if (reaction == null && spell.school != SpellSchool.ARCANE) {
                finalEffects = finalEffects.filterNot { it.kind == EffectKind.PRIME } +
                    HangingEffect(EffectKind.PRIME, spell.school, 0, 3)
            }
        }

        val tags = buildList {
            if (matchup != MatchupKind.NEUTRAL) add(matchup.shortLabel)
            if (isCrit) add("CRIT")
            if (shieldBlocked) add("SHIELDED")
            if (totalPierce > 0) add("PIERCE")
            if (spell.category == SpellCategory.DRAIN) add("DRAIN")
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
            reactionHeal = reaction?.healCaster ?: 0,
            drainBonusRatio = reaction?.drainBonusRatio ?: 0f,
            hadBuffMultiplier = hadBuff,
            matchupKind = matchup,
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

        val healChance = when (archetype) {
            BossArchetype.TIME_SUSTAIN -> 70
            BossArchetype.NECRO_DRAIN -> 55
            else -> 40
        }
        if (enemy.hpFraction < 0.45f) {
            affordable.firstOrNull {
                it.category == SpellCategory.HEAL ||
                    it.category == SpellCategory.HEAL_OVER_TIME ||
                    it.category == SpellCategory.DRAIN
            }?.let { if (rng.nextInt(100) < healChance) return it }
        }

        val hasBlade = enemy.effects.any { it.kind == EffectKind.BLADE }
        val hasShield = enemy.effects.any { it.kind == EffectKind.SHIELD }
        if (archetype == BossArchetype.WARD_WALL && !hasShield && rng.nextInt(100) < 45) {
            affordable.firstOrNull { it.category == SpellCategory.SHIELD }?.let { return it }
        }
        if ((archetype == BossArchetype.VOLT_BURST || archetype == BossArchetype.BALANCE_TACTICIAN) &&
            !hasBlade && rng.nextInt(100) < 40
        ) {
            affordable.firstOrNull { it.category == SpellCategory.BLADE }?.let { return it }
        }
        if (archetype == BossArchetype.MYTH_BREAKER && player.effects.any { it.kind == EffectKind.SHIELD }) {
            affordable.firstOrNull { it.category == SpellCategory.PIERCE_ATTACK }?.let { return it }
        }

        val attacks = affordable.filter { it.isOffensive }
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
