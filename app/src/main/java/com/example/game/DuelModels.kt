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
