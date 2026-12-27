package com.example.game

/**
 * Mastery Rank progression for all 7 Wizard101-style arcane schools.
 * Players earn mastery points by casting spells of each school in duels,
 * unlocking tangible passive combat perks at Ranks 2 through 5.
 *
 * Stored inside [WizardProfile.careerCounters] using `mastery_<school>` keys.
 */
data class MasteryTierDef(
    val rank: Int,
    val title: String,
    val pointsRequired: Int,
    val perkSummary: String,
)

data class SchoolMasteryState(
    val school: School,
    val points: Int,
    val rank: Int,
    val title: String,
    val currentTierPoints: Int,
    val nextTierPoints: Int?,
    val unlockedPerks: List<String>,
    val nextPerk: String?,
) {
    val isMaxRank: Boolean get() = nextTierPoints == null
    val progressFraction: Float
        get() {
            val next = nextTierPoints ?: return 1f
            val span = (next - currentTierPoints).coerceAtLeast(1)
            return ((points - currentTierPoints).toFloat() / span.toFloat()).coerceIn(0f, 1f)
        }
}

data class MasteryBonuses(
    val damageBonusPercent: Int = 0,
    val accuracyBonus: Int = 0,
    val critChanceBonus: Int = 0,
    val critMultiplierBonus: Float = 0f,
    val powerPipBonus: Int = 0,
    val maxHpBonus: Int = 0,
    val shieldBonusPercent: Int = 0,
    val healBonusPercent: Int = 0,
    val pierceBonusPercent: Int = 0,
    val drainBonusPercent: Int = 0,
    val dotDurationBonus: Int = 0,
    val startingExtraPip: Int = 0,
    val critDamageResist: Float = 0f,
)

object SchoolMasteryCatalog {
    const val MAX_RANK = 5

    private val thresholds = listOf(0, 12, 30, 55, 90)
    private val titles = listOf("Novice", "Initiate", "Adept", "Savant", "Archmaster")

    fun counterKeyFor(school: School): String = when (school) {
        School.PYROMANCY -> CounterKeys.MASTERY_PYROMANCY
        School.CRYOMANCY -> CounterKeys.MASTERY_CRYOMANCY
        School.ELECTROMANCY -> CounterKeys.MASTERY_ELECTROMANCY
        School.CHRONOMANCY -> CounterKeys.MASTERY_CHRONOMANCY
        School.MYTHOMANCY -> CounterKeys.MASTERY_MYTHOMANCY
        School.NECROMANCY -> CounterKeys.MASTERY_NECROMANCY
        School.ARCANE -> CounterKeys.MASTERY_ARCANE
    }

    fun counterKeyFor(school: SpellSchool): String = counterKeyFor(school.toSchool())

    fun tiersFor(school: School): List<MasteryTierDef> = when (school) {
        School.PYROMANCY -> listOf(
            MasteryTierDef(1, titles[0], thresholds[0], "Base Pyromancy traits"),
            MasteryTierDef(2, titles[1], thresholds[1], "+4% Pyromancy accuracy"),
            MasteryTierDef(3, titles[2], thresholds[2], "+8% Pyromancy damage & burn"),
            MasteryTierDef(4, titles[3], thresholds[3], "+10% Pyromancy crit chance"),
            MasteryTierDef(5, titles[4], thresholds[4], "+12% Pyro DMG (+20% total) & Burn +1t"),
        )
        School.CRYOMANCY -> listOf(
            MasteryTierDef(1, titles[0], thresholds[0], "Base Cryomancy traits"),
            MasteryTierDef(2, titles[1], thresholds[1], "+6% shield ward mitigation"),
            MasteryTierDef(3, titles[2], thresholds[2], "+50 starting Max HP"),
            MasteryTierDef(4, titles[3], thresholds[3], "+6% Cryo DMG & +5% Cryo accuracy"),
            MasteryTierDef(5, titles[4], thresholds[4], "+100 Max HP (+150) & Crit Resist"),
        )
        School.ELECTROMANCY -> listOf(
            MasteryTierDef(1, titles[0], thresholds[0], "Base Electromancy traits"),
            MasteryTierDef(2, titles[1], thresholds[1], "+6% Power Pip chance"),
            MasteryTierDef(3, titles[2], thresholds[2], "+8% Electromancy damage"),
            MasteryTierDef(4, titles[3], thresholds[3], "+10% Electromancy crit chance"),
            MasteryTierDef(5, titles[4], thresholds[4], "+6% Electro Acc & stronger crits"),
        )
        School.CHRONOMANCY -> listOf(
            MasteryTierDef(1, titles[0], thresholds[0], "Base Chronomancy traits"),
            MasteryTierDef(2, titles[1], thresholds[1], "+10% Chronomancy healing"),
            MasteryTierDef(3, titles[2], thresholds[2], "+6% Power Pip chance"),
            MasteryTierDef(4, titles[3], thresholds[3], "+10% Chrono DMG & +5% healing"),
            MasteryTierDef(5, titles[4], thresholds[4], "Start duels with +1 extra Pip"),
        )
        School.MYTHOMANCY -> listOf(
            MasteryTierDef(1, titles[0], thresholds[0], "Base Mythomancy traits"),
            MasteryTierDef(2, titles[1], thresholds[1], "+8% shield pierce on Myth attacks"),
            MasteryTierDef(3, titles[2], thresholds[2], "+8% Mythomancy damage"),
            MasteryTierDef(4, titles[3], thresholds[3], "+8% Mythomancy crit chance"),
            MasteryTierDef(5, titles[4], thresholds[4], "+10% Myth DMG (+18%) & +12% pierce"),
        )
        School.NECROMANCY -> listOf(
            MasteryTierDef(1, titles[0], thresholds[0], "Base Necromancy traits"),
            MasteryTierDef(2, titles[1], thresholds[1], "+6% drain lifesteal recovery"),
            MasteryTierDef(3, titles[2], thresholds[2], "+8% Necromancy damage"),
            MasteryTierDef(4, titles[3], thresholds[3], "+4% Necro Acc & +40 Max HP"),
            MasteryTierDef(5, titles[4], thresholds[4], "+10% drain (+16%) & +8% Necro DMG"),
        )
        School.ARCANE -> listOf(
            MasteryTierDef(1, titles[0], thresholds[0], "Base Arcane (Balance) traits"),
            MasteryTierDef(2, titles[1], thresholds[1], "+5% Power Pip chance"),
            MasteryTierDef(3, titles[2], thresholds[2], "+4% Arcane accuracy & +6% healing"),
            MasteryTierDef(4, titles[3], thresholds[3], "+8% Arcane damage & +4% shields"),
            MasteryTierDef(5, titles[4], thresholds[4], "+10% Arcane DMG (+18%) & +5% crit"),
        )
    }

    fun rankForPoints(points: Int): Int {
        var rank = 1
        for (i in thresholds.indices) {
            if (points >= thresholds[i]) rank = i + 1
        }
        return rank.coerceIn(1, MAX_RANK)
    }

    fun stateFor(school: School, points: Int): SchoolMasteryState {
        val safePts = points.coerceAtLeast(0)
        val tiers = tiersFor(school)
        val rank = rankForPoints(safePts)
        val currentIdx = rank - 1
        val nextTier = tiers.getOrNull(currentIdx + 1)
        return SchoolMasteryState(
            school = school,
            points = safePts,
            rank = rank,
            title = tiers[currentIdx].title,
            currentTierPoints = tiers[currentIdx].pointsRequired,
            nextTierPoints = nextTier?.pointsRequired,
            unlockedPerks = tiers.filter { it.rank in 2..rank }.map { "R${it.rank}: ${it.perkSummary}" },
            nextPerk = nextTier?.let { "R${it.rank} (${it.pointsRequired} pts): ${it.perkSummary}" },
        )
    }

    fun ranksMapFrom(careerCounters: Map<String, Int>): Map<School, Int> =
        School.entries.associateWith { school ->
            rankForPoints(careerCounters[counterKeyFor(school)] ?: 0)
        }

    fun bonusesForSchool(school: School, rank: Int): MasteryBonuses {
        val r = rank.coerceIn(1, MAX_RANK)
        return when (school) {
            School.PYROMANCY -> MasteryBonuses(
                accuracyBonus = if (r >= 2) 4 else 0,
                damageBonusPercent = (if (r >= 3) 8 else 0) + (if (r >= 5) 12 else 0),
                critChanceBonus = if (r >= 4) 10 else 0,
                dotDurationBonus = if (r >= 5) 1 else 0,
            )
            School.CRYOMANCY -> MasteryBonuses(
                shieldBonusPercent = if (r >= 2) 6 else 0,
                maxHpBonus = (if (r >= 3) 50 else 0) + (if (r >= 5) 100 else 0),
                damageBonusPercent = if (r >= 4) 6 else 0,
                accuracyBonus = if (r >= 4) 5 else 0,
                critDamageResist = if (r >= 5) 0.25f else 0f,
            )
            School.ELECTROMANCY -> MasteryBonuses(
                powerPipBonus = if (r >= 2) 6 else 0,
                damageBonusPercent = if (r >= 3) 8 else 0,
                critChanceBonus = if (r >= 4) 10 else 0,
                accuracyBonus = if (r >= 5) 6 else 0,
                critMultiplierBonus = if (r >= 5) 0.15f else 0f,
            )
            School.CHRONOMANCY -> MasteryBonuses(
                healBonusPercent = (if (r >= 2) 10 else 0) + (if (r >= 4) 5 else 0),
                powerPipBonus = if (r >= 3) 6 else 0,
                damageBonusPercent = if (r >= 4) 10 else 0,
                startingExtraPip = if (r >= 5) 1 else 0,
            )
            School.MYTHOMANCY -> MasteryBonuses(
                pierceBonusPercent = (if (r >= 2) 8 else 0) + (if (r >= 5) 12 else 0),
                damageBonusPercent = (if (r >= 3) 8 else 0) + (if (r >= 5) 10 else 0),
                critChanceBonus = if (r >= 4) 8 else 0,
            )
            School.NECROMANCY -> MasteryBonuses(
                drainBonusPercent = (if (r >= 2) 6 else 0) + (if (r >= 5) 10 else 0),
                damageBonusPercent = (if (r >= 3) 8 else 0) + (if (r >= 5) 8 else 0),
                accuracyBonus = if (r >= 4) 4 else 0,
                maxHpBonus = if (r >= 4) 40 else 0,
            )
            School.ARCANE -> MasteryBonuses(
                powerPipBonus = if (r >= 2) 5 else 0,
                accuracyBonus = if (r >= 3) 4 else 0,
                healBonusPercent = if (r >= 3) 6 else 0,
                damageBonusPercent = (if (r >= 4) 8 else 0) + (if (r >= 5) 10 else 0),
                shieldBonusPercent = if (r >= 4) 4 else 0,
                critChanceBonus = if (r >= 5) 5 else 0,
            )
        }
    }

    /** Global passive stats (HP, Power Pip, Shields, Crit Resist) combining all mastered schools. */
    fun totalMaxHpBonus(ranks: Map<School, Int>): Int =
        bonusesForSchool(School.CRYOMANCY, ranks[School.CRYOMANCY] ?: 1).maxHpBonus +
            bonusesForSchool(School.NECROMANCY, ranks[School.NECROMANCY] ?: 1).maxHpBonus

    fun totalPowerPipBonus(ranks: Map<School, Int>): Int =
        bonusesForSchool(School.ELECTROMANCY, ranks[School.ELECTROMANCY] ?: 1).powerPipBonus +
            bonusesForSchool(School.CHRONOMANCY, ranks[School.CHRONOMANCY] ?: 1).powerPipBonus +
            bonusesForSchool(School.ARCANE, ranks[School.ARCANE] ?: 1).powerPipBonus

    fun totalShieldBonus(ranks: Map<School, Int>): Int =
        bonusesForSchool(School.CRYOMANCY, ranks[School.CRYOMANCY] ?: 1).shieldBonusPercent +
            bonusesForSchool(School.ARCANE, ranks[School.ARCANE] ?: 1).shieldBonusPercent

    fun totalStartingExtraPips(ranks: Map<School, Int>): Int =
        bonusesForSchool(School.CHRONOMANCY, ranks[School.CHRONOMANCY] ?: 1).startingExtraPip

    fun totalCritDamageResist(ranks: Map<School, Int>): Float =
        bonusesForSchool(School.CRYOMANCY, ranks[School.CRYOMANCY] ?: 1).critDamageResist

    fun masteryPointsForCast(spell: SpellCard, triggeredReaction: Boolean): Int {
        var pts = if (spell.pipCost >= 3 || spell.isAoe) 2 else 1
        if (spell.pipCost >= 4) pts += 1
        if (triggeredReaction) pts += 1
        return pts
    }
}
