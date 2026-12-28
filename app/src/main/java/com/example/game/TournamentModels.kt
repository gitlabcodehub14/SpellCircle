package com.example.game

import androidx.annotation.DrawableRes
import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color
import com.example.R
import java.util.Calendar
import java.util.TimeZone
import kotlin.math.abs

enum class CardBackRarity(val label: String, val accentColor: Color) {
    CLASSIC("Classic", Color(0xFFB5AFCF)),
    RARE("Rare", Color(0xFF4ADEDE)),
    EPIC("Epic", Color(0xFFC07BFF)),
    MYTHIC("Mythic", Color(0xFFFFC857)),
    CELESTIAL("Celestial", Color(0xFFFF7AA2)),
}

@Immutable
data class CardBackDef(
    val id: String,
    val name: String,
    val subtitle: String,
    val rarity: CardBackRarity,
    val unlockHint: String,
    val primaryColor: Color,
    val secondaryColor: Color,
    val foilColor: Color,
    val motifKey: String,
)

object CardBackCatalog {
    const val DEFAULT_ID = "classic_obsidian"

    val all: List<CardBackDef> = listOf(
        CardBackDef(
            id = "classic_obsidian",
            name = "Citadel Crest",
            subtitle = "Standard initiate weave",
            rarity = CardBackRarity.CLASSIC,
            unlockHint = "Unlocked by default",
            primaryColor = Color(0xFF1F1633),
            secondaryColor = Color(0xFF3E2A64),
            foilColor = Color(0xFFD6A84F),
            motifKey = "crest",
        ),
        CardBackDef(
            id = "week_aurora_spire",
            name = "Aurora Spire",
            subtitle = "Shimmering northern prism",
            rarity = CardBackRarity.RARE,
            unlockHint = "Clear a Tournament Quarterfinal",
            primaryColor = Color(0xFF0A2438),
            secondaryColor = Color(0xFF135B6E),
            foilColor = Color(0xFF5CF2E8),
            motifKey = "aurora",
        ),
        CardBackDef(
            id = "week_solar_phoenix",
            name = "Solar Phoenix",
            subtitle = "Gilded wings of rebirth",
            rarity = CardBackRarity.EPIC,
            unlockHint = "Clear a Tournament Semifinal",
            primaryColor = Color(0xFF3A120E),
            secondaryColor = Color(0xFF9C3612),
            foilColor = Color(0xFFFFC857),
            motifKey = "phoenix",
        ),
        CardBackDef(
            id = "week_void_eclipse",
            name = "Void Eclipse",
            subtitle = "Corona of the shadowed sun",
            rarity = CardBackRarity.MYTHIC,
            unlockHint = "Win the Weekly Grand Final",
            primaryColor = Color(0xFF0D081C),
            secondaryColor = Color(0xFF3D1766),
            foilColor = Color(0xFFCF8BFF),
            motifKey = "eclipse",
        ),
        CardBackDef(
            id = "rank_prism_archon",
            name = "Prism Archon",
            subtitle = "Faceted crown of the ladder",
            rarity = CardBackRarity.MYTHIC,
            unlockHint = "Reach Gold Archmage (500+ Rating)",
            primaryColor = Color(0xFF15193B),
            secondaryColor = Color(0xFF42368A),
            foilColor = Color(0xFF6EF5D6),
            motifKey = "prism",
        ),
        CardBackDef(
            id = "rank_starlight_oracle",
            name = "Starlight Oracle",
            subtitle = "Mythic sovereign constellation",
            rarity = CardBackRarity.CELESTIAL,
            unlockHint = "Claim 3 Tournament Crowns or 1000+ Rating",
            primaryColor = Color(0xFF1B0D2E),
            secondaryColor = Color(0xFF6A1E55),
            foilColor = Color(0xFFFF9EC4),
            motifKey = "oracle",
        ),
    )

    fun findById(id: String?): CardBackDef =
        all.firstOrNull { it.id == id } ?: all.first()

    fun isOwned(profile: WizardProfile, cardBackId: String): Boolean {
        if (cardBackId == DEFAULT_ID) return true
        if (cardBackId in profile.ownedCardBackIds) return true
        if (cardBackId == "rank_prism_archon" && profile.tournamentRating >= 500L) return true
        if (cardBackId == "rank_starlight_oracle" &&
            (profile.tournamentCrowns >= 3L || profile.tournamentRating >= 1000L)
        ) return true
        return false
    }
}

enum class TournamentTier(
    val displayName: String,
    val minRating: Long,
    val badgeColor: Color,
    val bonusShardsPerWin: Int,
) {
    BRONZE("Bronze Initiate", 0L, Color(0xFFD08C60), 10),
    SILVER("Silver Duelist", 250L, Color(0xFFC5D2E0), 20),
    GOLD("Gold Archmage", 500L, Color(0xFFFFC857), 35),
    DIAMOND("Diamond Sovereign", 800L, Color(0xFF6BE8FF), 50),
    MYTHIC("Mythic Grandmaster", 1100L, Color(0xFFE18BFF), 75);

    companion object {
        fun forRating(rating: Long): TournamentTier =
            entries.lastOrNull { rating >= it.minRating } ?: BRONZE

        fun nextTier(rating: Long): TournamentTier? =
            entries.firstOrNull { it.minRating > rating }
    }
}

@Immutable
data class TournamentContestant(
    val id: String,
    val seed: Int,
    val name: String,
    val title: String,
    val school: School,
    val rating: Int,
    val maxHp: Int,
    val damageScale: Float,
    @DrawableRes val portraitRes: Int? = null,
    val deckIds: List<String>,
)

@Immutable
data class TournamentRewardDef(
    val id: String,
    val requiredWins: Int, // 1=QF, 2=SF, 3=Champion
    val title: String,
    val subtitle: String,
    val astralShards: Int,
    val petShards: Int,
    val xpReward: Int,
    val cardBackId: String,
    val ratingBonus: Int,
)

@Immutable
data class WeeklyTournamentDef(
    val weekId: String,
    val cupName: String,
    val themeSubtitle: String,
    val modifierBadge: String,
    val featuredSchool: School,
    val championCardBackId: String,
    val contestants: List<TournamentContestant>, // 7 AI rivals for an 8-wizard bracket (seed 1..7)
    val rewards: List<TournamentRewardDef>,
    val daysLeft: Int,
    val hoursLeft: Int,
) {
    /** Round 0 = Quarterfinal, Round 1 = Semifinal, Round 2 = Grand Final */
    fun opponentForRound(roundIndex: Int): TournamentContestant = when (roundIndex) {
        0 -> contestants[0]
        1 -> contestants[2]
        else -> contestants[5]
    }

    fun roundLabel(roundIndex: Int): String = when (roundIndex) {
        0 -> "Quarterfinal"
        1 -> "Semifinal"
        else -> "Grand Final"
    }

    fun roundShortLabel(roundIndex: Int): String = when (roundIndex) {
        0 -> "QF"
        1 -> "SF"
        else -> "FINAL"
    }

    fun ratingGainFor(roundIndex: Int): Int = when (roundIndex) {
        0 -> 35
        1 -> 55
        else -> 90
    }

    fun ratingLossFor(roundIndex: Int): Int = when (roundIndex) {
        0 -> 14
        1 -> 12
        else -> 8
    }

    fun matchShardReward(roundIndex: Int, tier: TournamentTier): Int =
        (65 + roundIndex * 45) + tier.bonusShardsPerWin

    fun matchXpReward(roundIndex: Int): Int = 95 + roundIndex * 65
}

object TournamentCatalog {
    private data class CupTheme(
        val cupName: String,
        val subtitle: String,
        val modifier: String,
        val featuredSchool: School,
        val qfCardBack: String,
        val sfCardBack: String,
        val champCardBack: String,
    )

    private val cupThemes = listOf(
        CupTheme(
            cupName = "Astral Equinox Cup",
            subtitle = "Celestial circle showdown",
            modifier = "Mystic Shards +25%",
            featuredSchool = School.ARCANE,
            qfCardBack = "week_aurora_spire",
            sfCardBack = "week_solar_phoenix",
            champCardBack = "week_void_eclipse",
        ),
        CupTheme(
            cupName = "Ember Eclipse Open",
            subtitle = "High-heat dueling bracket",
            modifier = "Bonus Pet Shards",
            featuredSchool = School.PYROMANCY,
            qfCardBack = "week_aurora_spire",
            sfCardBack = "week_solar_phoenix",
            champCardBack = "week_void_eclipse",
        ),
        CupTheme(
            cupName = "Tempest Crown Invitational",
            subtitle = "Lightning-fast elimination",
            modifier = "High-Stakes Rating",
            featuredSchool = School.ELECTROMANCY,
            qfCardBack = "week_aurora_spire",
            sfCardBack = "week_solar_phoenix",
            champCardBack = "week_void_eclipse",
        ),
        CupTheme(
            cupName = "Hollow Veil Championship",
            subtitle = "Shadows descend upon the Spire",
            modifier = "Double Crown Prestige",
            featuredSchool = School.NECROMANCY,
            qfCardBack = "week_aurora_spire",
            sfCardBack = "week_solar_phoenix",
            champCardBack = "week_void_eclipse",
        ),
    )

    private val rivalPool = listOf(
        TournamentContestant(
            id = "riv_lyra",
            seed = 2,
            name = "Lyra Vance",
            title = "Frost Duelist",
            school = School.CRYOMANCY,
            rating = 340,
            maxHp = 560,
            damageScale = 0.84f,
            portraitRes = null,
            deckIds = listOf("frost_shard", "rime_serpent", "glacier_ward", "cryo_blade", "frost_nova"),
        ),
        TournamentContestant(
            id = "riv_kael",
            seed = 3,
            name = "Kael Ember",
            title = "Pyre Tactician",
            school = School.PYROMANCY,
            rating = 420,
            maxHp = 580,
            damageScale = 0.86f,
            portraitRes = R.drawable.img_boss_ember,
            deckIds = listOf("ember_spark", "flame_wisp", "cinder_wave", "pyro_blade", "quick_mend"),
        ),
        TournamentContestant(
            id = "riv_vespera",
            seed = 4,
            name = "Vespera",
            title = "Storm Prodigy",
            school = School.ELECTROMANCY,
            rating = 540,
            maxHp = 650,
            damageScale = 0.90f,
            portraitRes = R.drawable.img_boss_tempest,
            deckIds = listOf("spark_bolt", "volt_bats", "electro_blade", "arc_surge", "static_trap"),
        ),
        TournamentContestant(
            id = "riv_aethel",
            seed = 5,
            name = "Spore Sage",
            title = "Chrono Warden",
            school = School.CHRONOMANCY,
            rating = 600,
            maxHp = 690,
            damageScale = 0.91f,
            portraitRes = R.drawable.img_enemy_spore_guardian,
            deckIds = listOf("chrono_dart", "vital_loop", "rewind_mend", "rift_pulse", "timeless_ward"),
        ),
        TournamentContestant(
            id = "riv_talos",
            seed = 6,
            name = "Talos",
            title = "Rune Breaker",
            school = School.MYTHOMANCY,
            rating = 680,
            maxHp = 710,
            damageScale = 0.92f,
            portraitRes = null,
            deckIds = listOf("goblin_sigil", "stone_troll", "seismic_wave", "myth_blade", "minotaur_cleave"),
        ),
        TournamentContestant(
            id = "riv_hollow",
            seed = 7,
            name = "Hollow Queen",
            title = "Reigning Champion",
            school = School.NECROMANCY,
            rating = 880,
            maxHp = 790,
            damageScale = 0.96f,
            portraitRes = R.drawable.img_boss_hollow_queen,
            deckIds = listOf("shade_bolt", "wraith_bite", "dread_mist", "necro_blade", "grim_reaper"),
        ),
        TournamentContestant(
            id = "riv_zahira",
            seed = 8,
            name = "Zahira",
            title = "Astral Oracle",
            school = School.ARCANE,
            rating = 810,
            maxHp = 740,
            damageScale = 0.95f,
            portraitRes = null,
            deckIds = listOf("scarab_glyph", "sand_squall", "spirit_blade", "judgment_orb", "astral_decree"),
        ),
    )

    fun currentWeekId(nowMs: Long = System.currentTimeMillis()): String {
        val cal = Calendar.getInstance(TimeZone.getTimeZone("UTC")).apply {
            firstDayOfWeek = Calendar.MONDAY
            minimalDaysInFirstWeek = 4
            timeInMillis = nowMs
        }
        val year = cal.get(Calendar.YEAR)
        val week = cal.get(Calendar.WEEK_OF_YEAR)
        return "%04d-W%02d".format(year, week)
    }

    private fun remainingTimeInWeek(nowMs: Long = System.currentTimeMillis()): Pair<Int, Int> {
        val cal = Calendar.getInstance(TimeZone.getTimeZone("UTC")).apply {
            firstDayOfWeek = Calendar.MONDAY
            minimalDaysInFirstWeek = 4
            timeInMillis = nowMs
        }
        val nextReset = (cal.clone() as Calendar).apply {
            set(Calendar.DAY_OF_WEEK, Calendar.MONDAY)
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
            if (timeInMillis <= nowMs) {
                add(Calendar.DAY_OF_YEAR, 7)
            }
        }
        val diffHours = ((nextReset.timeInMillis - nowMs) / 3_600_000L).coerceAtLeast(1L)
        val days = (diffHours / 24L).toInt()
        val hours = (diffHours % 24L).toInt()
        return days to hours
    }

    fun currentWeeklyTournament(nowMs: Long = System.currentTimeMillis()): WeeklyTournamentDef {
        val weekId = currentWeekId(nowMs)
        val hash = abs(weekId.hashCode())
        val theme = cupThemes[hash % cupThemes.size]
        val rotated = rivalPool.indices.map { idx ->
            val src = rivalPool[(idx + hash) % rivalPool.size]
            val tierScale = when (idx) {
                0 -> 0.86f
                1 -> 0.88f
                2 -> 0.94f
                3 -> 0.94f
                4 -> 0.96f
                5 -> 1.00f
                else -> 0.98f
            }
            src.copy(
                seed = idx + 2,
                maxHp = (520 + idx * 45),
                damageScale = (0.80f + idx * 0.03f).coerceAtMost(0.98f) * tierScale + 0.02f,
            )
        }
        val (daysLeft, hoursLeft) = remainingTimeInWeek(nowMs)
        val rewards = listOf(
            TournamentRewardDef(
                id = "qf_chest",
                requiredWins = 1,
                title = "Quarterfinal Chest",
                subtitle = "Mystical Initiate Pack + Aurora Spire Back",
                astralShards = 110,
                petShards = 35,
                xpReward = 140,
                cardBackId = theme.qfCardBack,
                ratingBonus = 20,
            ),
            TournamentRewardDef(
                id = "sf_chest",
                requiredWins = 2,
                title = "Semifinal Cache",
                subtitle = "Phoenix Satchel + Solar Phoenix Back",
                astralShards = 185,
                petShards = 60,
                xpReward = 220,
                cardBackId = theme.sfCardBack,
                ratingBonus = 35,
            ),
            TournamentRewardDef(
                id = "champ_chest",
                requiredWins = 3,
                title = "Champion Crown Chest",
                subtitle = "Exclusive Weekly Back + Grand Relic Haul",
                astralShards = 340,
                petShards = 110,
                xpReward = 380,
                cardBackId = theme.champCardBack,
                ratingBonus = 60,
            ),
        )
        return WeeklyTournamentDef(
            weekId = weekId,
            cupName = theme.cupName,
            themeSubtitle = theme.subtitle,
            modifierBadge = theme.modifier,
            featuredSchool = theme.featuredSchool,
            championCardBackId = theme.champCardBack,
            contestants = rotated,
            rewards = rewards,
            daysLeft = daysLeft,
            hoursLeft = hoursLeft,
        )
    }

    fun effectiveRound(profile: WizardProfile, weekId: String = currentWeekId()): Int =
        if (profile.tournamentWeekId == weekId) profile.tournamentRound.toInt().coerceIn(0, 3) else 0

    fun isEliminated(profile: WizardProfile, weekId: String = currentWeekId()): Boolean =
        profile.tournamentWeekId == weekId && profile.tournamentEliminated

    fun claimedRewardsForWeek(profile: WizardProfile, weekId: String = currentWeekId()): Set<String> =
        if (profile.tournamentWeekId == weekId) profile.tournamentClaimedRewardIds.toSet() else emptySet()

    fun unclaimedRewardCount(profile: WizardProfile, cup: WeeklyTournamentDef = currentWeeklyTournament()): Int {
        val round = effectiveRound(profile, cup.weekId)
        val claimed = claimedRewardsForWeek(profile, cup.weekId)
        return cup.rewards.count { round >= it.requiredWins && it.id !in claimed }
    }
}
