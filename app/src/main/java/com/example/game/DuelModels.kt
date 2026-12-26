package com.example.game

import androidx.annotation.DrawableRes
import androidx.annotation.Keep
import com.example.R
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp

@Keep
@IgnoreExtraProperties
data class WizardProfile(
    @DocumentId val id: String = "",
    val userId: String = "",
    val wizardName: String = "Apprentice",
    val school: String = School.FIRE.name,
    val deckCardIds: List<String> = SpellCatalog.defaultDeckFor(School.FIRE),
    val wins: Long = 0L,
    val losses: Long = 0L,
    val soloCleared: Long = 0L,
    val xp: Long = 0L,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null,
) {
    val parsedSchool: School
        get() = School.fromName(school)

    val level: Int
        get() = 1 + (xp / XP_PER_LEVEL).toInt()

    companion object {
        const val XP_PER_LEVEL = 150L
    }
}

@Keep
@IgnoreExtraProperties
data class DuelRoom(
    @DocumentId val id: String = "",
    val roomCode: String = "",
    val status: String = "waiting",
    val hostUid: String = "",
    val hostName: String = "",
    val hostSchool: String = School.FIRE.name,
    val hostHp: Long = 0L,
    val hostMaxHp: Long = 0L,
    val hostPips: Long = 1L,
    val hostPowerPips: Long = 0L,
    val hostEffects: List<String> = emptyList(),
    val guestUid: String = "",
    val guestName: String = "",
    val guestSchool: String = "",
    val guestHp: Long = 0L,
    val guestMaxHp: Long = 0L,
    val guestPips: Long = 1L,
    val guestPowerPips: Long = 0L,
    val guestEffects: List<String> = emptyList(),
    val memberUids: List<String> = emptyList(),
    val turnUid: String = "",
    val round: Long = 1L,
    val winnerUid: String = "",
    val lastActionText: String = "",
    val lastActionSchool: String = School.FIRE.name,
    val lastActionType: String = "SYSTEM",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null,
)

data class SoloBoss(
    val id: String,
    val name: String,
    val title: String,
    val school: School,
    val maxHp: Int,
    val xpReward: Int,
    val difficulty: String,
    @DrawableRes val portraitRes: Int?,
    val deckIds: List<String>,
)

data class SoloEncounter(
    val id: String,
    val name: String,
    val title: String,
    val difficulty: String,
    val xpReward: Int,
    val requiredLevel: Int,
    val enemies: List<SoloBoss>,
) {
    val school: School get() = enemies.first().school
    val maxHp: Int get() = enemies.sumOf { it.maxHp }
    val portraitRes: Int? get() = enemies.first().portraitRes
}

object SoloBossCatalog {
    val bosses: List<SoloBoss> = listOf(
        SoloBoss(
            id = "apprentice_rowan",
            name = "Rowan",
            title = "Grove Apprentice",
            school = School.LIFE,
            maxHp = 340,
            xpReward = 75,
            difficulty = "Warm-Up",
            portraitRes = null,
            deckIds = listOf(
                "imp", "imp", "leprechaun", "fairy_heal",
                "life_blade", "tower_shield", "quick_mend", "imp",
            ),
        ),
        SoloBoss(
            id = "pyromancer_cinder",
            name = "Cinder",
            title = "Dragonkin Pyromancer",
            school = School.FIRE,
            maxHp = 480,
            xpReward = 140,
            difficulty = "Challenge",
            portraitRes = R.drawable.img_boss_ember,
            deckIds = SpellCatalog.defaultDeckFor(School.FIRE),
        ),
        SoloBoss(
            id = "archmage_vespera",
            name = "Vespera",
            title = "Tempest Archmage",
            school = School.STORM,
            maxHp = 540,
            xpReward = 220,
            difficulty = "Master",
            portraitRes = R.drawable.img_boss_tempest,
            deckIds = listOf(
                "thunder_snake", "lightning_bats", "lightning_bats",
                "storm_shark", "storm_shark", "kraken",
                "storm_blade", "storm_blade", "storm_trap",
                "ice_armor", "tower_shield", "quick_mend",
            ),
        ),
    )

    fun findById(id: String): SoloBoss =
        bosses.firstOrNull { it.id == id } ?: bosses.first()
}

object SoloEncounterCatalog {
    private val rowan = SoloBossCatalog.findById("apprentice_rowan")
    private val cinder = SoloBossCatalog.findById("pyromancer_cinder")
    private val vespera = SoloBossCatalog.findById("archmage_vespera")
    private val frostSentinel = SoloBoss(
        id = "frost_sentinel",
        name = "Frost Sentinel",
        title = "Glacier Guardian",
        school = School.ICE,
        maxHp = 420,
        xpReward = 0,
        difficulty = "Veteran",
        portraitRes = null,
        deckIds = listOf(
            "frost_beetle", "snow_serpent", "evil_snowman", "frost_giant",
            "ice_blade", "ice_armor", "tower_shield", "quick_mend",
        ),
    )

    val encounters: List<SoloEncounter> = listOf(
        SoloEncounter(
            id = "apprentice_rowan",
            name = "Rowan's Trial",
            title = "Face one monster",
            difficulty = "Warm-Up",
            xpReward = 75,
            requiredLevel = 1,
            enemies = listOf(rowan),
        ),
        SoloEncounter(
            id = "ember_duo",
            name = "Cinder and Rowan",
            title = "Two monsters, one duel circle",
            difficulty = "Rising",
            xpReward = 180,
            requiredLevel = 3,
            enemies = listOf(
                cinder.copy(id = "duo_cinder", maxHp = 420),
                rowan.copy(id = "duo_rowan", maxHp = 310),
            ),
        ),
        SoloEncounter(
            id = "archmage_trio",
            name = "Vespera's Hunt",
            title = "Three monsters attack together",
            difficulty = "Veteran",
            xpReward = 300,
            requiredLevel = 6,
            enemies = listOf(
                vespera.copy(id = "trio_vespera", maxHp = 460),
                cinder.copy(id = "trio_cinder", maxHp = 400),
                rowan.copy(id = "trio_rowan", maxHp = 300),
            ),
        ),
        SoloEncounter(
            id = "fourfold_trial",
            name = "The Fourfold Trial",
            title = "Four monsters fight at once",
            difficulty = "Master",
            xpReward = 450,
            requiredLevel = 9,
            enemies = listOf(
                vespera.copy(id = "fourfold_vespera", maxHp = 480),
                cinder.copy(id = "fourfold_cinder", maxHp = 420),
                rowan.copy(id = "fourfold_rowan", maxHp = 360),
                frostSentinel,
            ),
        ),
    )

    fun findById(id: String): SoloEncounter =
        encounters.firstOrNull { it.id == id } ?: encounters.first()

    fun isUnlocked(encounter: SoloEncounter, wizardLevel: Int): Boolean =
        wizardLevel >= encounter.requiredLevel
}

data class CombatantState(
    val name: String,
    val school: School,
    val hp: Int,
    val maxHp: Int,
    val regularPips: Int,
    val powerPips: Int,
    val effects: List<HangingEffect> = emptyList(),
) {
    val totalPips: Int get() = regularPips + powerPips
    val hpFraction: Float get() = if (maxHp <= 0) 0f else (hp.toFloat() / maxHp.toFloat()).coerceIn(0f, 1f)
}

data class TurnLogEntry(
    val round: Int,
    val text: String,
    val school: SpellSchool,
    val actionType: String,
)

data class ResolutionResult(
    val caster: CombatantState,
    val target: CombatantState,
    val actionText: String,
    val actionType: String,
    val school: SpellSchool,
    val fizzled: Boolean = false,
    val critical: Boolean = false,
    val amount: Int = 0,
    val shieldBlocked: Boolean = false,
)
