package com.example.game

/**
 * Shared live presence model for wizards currently exploring the Citadel Hub.
 * Synced to /hub_presence/{userId} in Firestore.
 */
data class HubPlayerPresence(
    val userId: String = "",
    val wizardName: String = "Wizard",
    val school: String = School.PYROMANCY.name,
    val x: Float = 800f,
    val y: Float = 620f,
    val facingX: Float = 0f,
    val facingY: Float = 1f,
    val updatedAtMillis: Long = 0L,
) {
    val parsedSchool: School
        get() = School.fromName(school)

    fun isFresh(nowMillis: Long, maxAgeMillis: Long = 120_000L): Boolean {
        if (updatedAtMillis <= 0L) return true
        return (nowMillis - updatedAtMillis) <= maxAgeMillis
    }
}
