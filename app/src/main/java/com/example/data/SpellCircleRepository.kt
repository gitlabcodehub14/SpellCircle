package com.example.data

import android.content.Context
import com.example.R
import com.example.game.CombatantState
import com.example.game.DuelRoom
import com.example.game.HangingEffect
import com.example.game.School
import com.example.game.SpellCatalog
import com.example.game.WizardProfile
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await
import kotlin.random.Random

class SpellCircleRepository(
    private val db: FirebaseFirestore,
    private val auth: FirebaseAuth = Firebase.auth,
) {
    constructor(context: Context) : this(
        FirebaseFirestore.getInstance(
            context.applicationContext.getString(R.string.firestore_database_id)
        )
    )

    private fun requireUserId(): String =
        auth.currentUser?.uid
            ?: throw IllegalStateException("User must be signed in with Google before accessing Firestore.")

    fun observeWizardProfile(userId: String): Flow<WizardProfile?> = flow {
        val uid = requireUserId()
        check(uid == userId) { "Signed-in user changed." }
        val path = "users/$userId"
        emitAll(
            db.collection("users").document(userId)
                .snapshots()
                .map { snapshot ->
                    if (!snapshot.exists()) null
                    else snapshot.toObject(WizardProfile::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val toLog = firestoreError ?: (error as? Exception)
                    if (toLog != null && auth.currentUser?.uid == uid) {
                        handleFirestoreError(toLog, OperationType.GET, path)
                    }
                    throw error
                }
        )
    }

    suspend fun ensureWizardProfile(userId: String, defaultDisplayName: String): Result<Unit> {
        val path = "users/$userId"
        return try {
            val uid = requireUserId()
            check(uid == userId) { "Signed-in user changed." }
            val ref = db.collection("users").document(userId)
            val snap = ref.get().await()
            if (!snap.exists()) {
                val cleanName = defaultDisplayName
                    .trim()
                    .take(24)
                    .ifBlank { "Wizard" }
                    .let { if (it.length < 2) "${it}1" else it }
                val payload = mapOf(
                    "userId" to uid,
                    "wizardName" to cleanName,
                    "school" to School.FIRE.name,
                    "deckCardIds" to SpellCatalog.defaultDeckFor(School.FIRE),
                    "wins" to 0L,
                    "losses" to 0L,
                    "soloCleared" to 0L,
                    "xp" to 0L,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp(),
                )
                ref.set(payload).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun updateProfileIdentity(
        userId: String,
        wizardName: String,
        school: School,
    ): Result<Unit> {
        val path = "users/$userId"
        return try {
            val uid = requireUserId()
            check(uid == userId) { "Signed-in user changed." }
            val trimmed = wizardName.trim().take(24)
            require(trimmed.length in 2..24) { "Wizard name must be 2 to 24 characters." }
            db.collection("users").document(userId).update(
                mapOf(
                    "wizardName" to trimmed,
                    "school" to school.name,
                    "updatedAt" to FieldValue.serverTimestamp(),
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun saveDeck(userId: String, deckCardIds: List<String>, wizardLevel: Int): Result<Unit> {
        val path = "users/$userId"
        return try {
            val uid = requireUserId()
            check(uid == userId) { "Signed-in user changed." }
            require(deckCardIds.size in SpellCatalog.MIN_DECK_SIZE..SpellCatalog.MAX_DECK_SIZE) {
                "Deck must hold ${SpellCatalog.MIN_DECK_SIZE} to ${SpellCatalog.MAX_DECK_SIZE} spells."
            }
            require(deckCardIds.all { cardId ->
                SpellCatalog.findById(cardId)?.let { SpellCatalog.isUnlocked(it, wizardLevel) } == true
            }) {
                "Deck contains unknown or level-locked spells."
            }
            db.collection("users").document(userId).update(
                mapOf(
                    "deckCardIds" to deckCardIds,
                    "updatedAt" to FieldValue.serverTimestamp(),
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun recordDuelResult(
        userId: String,
        won: Boolean,
        solo: Boolean,
        xpEarned: Long,
    ): Result<Unit> {
        val path = "users/$userId"
        return try {
            val uid = requireUserId()
            check(uid == userId) { "Signed-in user changed." }
            val updates = mutableMapOf<String, Any>(
                "xp" to FieldValue.increment(xpEarned.coerceAtLeast(0L)),
                "updatedAt" to FieldValue.serverTimestamp(),
            )
            if (won) {
                updates["wins"] = FieldValue.increment(1L)
                if (solo) updates["soloCleared"] = FieldValue.increment(1L)
            } else {
                updates["losses"] = FieldValue.increment(1L)
            }
            db.collection("users").document(userId).update(updates).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    fun observeMyRooms(userId: String): Flow<List<DuelRoom>> = flow {
        val uid = requireUserId()
        check(uid == userId) { "Signed-in user changed." }
        val path = "duel_rooms"
        emitAll(
            db.collection(path)
                .whereArrayContains("memberUids", userId)
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(DuelRoom::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.updatedAt?.seconds ?: it.createdAt?.seconds ?: 0L }
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val toLog = firestoreError ?: (error as? Exception)
                    if (toLog != null && auth.currentUser?.uid == uid) {
                        handleFirestoreError(toLog, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    fun observeRoom(roomCode: String): Flow<DuelRoom?> = flow {
        val uid = requireUserId()
        val clean = roomCode.trim().uppercase()
        val path = "duel_rooms/$clean"
        emitAll(
            db.collection("duel_rooms").document(clean)
                .snapshots()
                .map { snapshot ->
                    if (!snapshot.exists()) null
                    else snapshot.toObject(DuelRoom::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val toLog = firestoreError ?: (error as? Exception)
                    if (toLog != null && auth.currentUser?.uid == uid) {
                        handleFirestoreError(toLog, OperationType.GET, path)
                    }
                    throw error
                }
        )
    }

    suspend fun createRoom(profile: WizardProfile): Result<String> {
        val code = generateRoomCode()
        val path = "duel_rooms/$code"
        return try {
            val uid = requireUserId()
            val school = profile.parsedSchool
            val cleanName = profile.wizardName.trim().take(24).ifBlank { "Wizard" }
            val payload = mapOf(
                "roomCode" to code,
                "status" to "waiting",
                "hostUid" to uid,
                "hostName" to cleanName,
                "hostSchool" to school.name,
                "hostHp" to school.baseHp.toLong(),
                "hostMaxHp" to school.baseHp.toLong(),
                "hostPips" to 1L,
                "hostPowerPips" to 0L,
                "hostEffects" to emptyList<String>(),
                "guestUid" to "",
                "guestName" to "",
                "guestSchool" to "",
                "guestHp" to 0L,
                "guestMaxHp" to 0L,
                "guestPips" to 1L,
                "guestPowerPips" to 0L,
                "guestEffects" to emptyList<String>(),
                "memberUids" to listOf(uid),
                "turnUid" to uid,
                "round" to 1L,
                "winnerUid" to "",
                "lastActionText" to "Waiting for a friend to join with code $code",
                "lastActionSchool" to school.name,
                "lastActionType" to "SYSTEM",
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp(),
            )
            db.collection("duel_rooms").document(code).set(payload).await()
            Result.success(code)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun joinRoom(roomCode: String, profile: WizardProfile): Result<String> {
        val cleanCode = roomCode.trim().uppercase()
        val path = "duel_rooms/$cleanCode"
        return try {
            val uid = requireUserId()
            require(cleanCode.length == 6 && cleanCode.all { it.isLetterOrDigit() }) {
                "Enter a valid 6-character room code."
            }
            val ref = db.collection("duel_rooms").document(cleanCode)
            val snap = ref.get().await()
            if (!snap.exists()) {
                return Result.failure(IllegalArgumentException("No duel room found for code $cleanCode."))
            }
            val room = snap.toObject(DuelRoom::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                ?: return Result.failure(IllegalStateException("Could not read duel room."))
            if (room.hostUid == uid || room.guestUid == uid) {
                return Result.success(cleanCode)
            }
            if (room.status != "waiting" || room.guestUid.isNotBlank()) {
                return Result.failure(IllegalStateException("This duel room is already full or finished."))
            }
            val school = profile.parsedSchool
            val cleanName = profile.wizardName.trim().take(24).ifBlank { "Wizard" }
            ref.update(
                mapOf(
                    "guestUid" to uid,
                    "guestName" to cleanName,
                    "guestSchool" to school.name,
                    "guestHp" to school.baseHp.toLong(),
                    "guestMaxHp" to school.baseHp.toLong(),
                    "guestEffects" to emptyList<String>(),
                    "memberUids" to listOf(room.hostUid, uid),
                    "status" to "active",
                    "turnUid" to room.hostUid,
                    "round" to 1L,
                    "lastActionText" to "$cleanName joined the duel circle!",
                    "lastActionSchool" to school.name,
                    "lastActionType" to "SYSTEM",
                    "updatedAt" to FieldValue.serverTimestamp(),
                )
            ).await()
            Result.success(cleanCode)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun submitTurnState(
        roomCode: String,
        host: CombatantState,
        guest: CombatantState,
        nextTurnUid: String,
        nextRound: Int,
        status: String,
        winnerUid: String,
        actionText: String,
        actionSchool: String,
        actionType: String,
    ): Result<Unit> {
        val cleanCode = roomCode.trim().uppercase()
        val path = "duel_rooms/$cleanCode"
        return try {
            requireUserId()
            db.collection("duel_rooms").document(cleanCode).update(
                mapOf(
                    "hostHp" to host.hp.toLong(),
                    "hostPips" to host.regularPips.toLong(),
                    "hostPowerPips" to host.powerPips.toLong(),
                    "hostEffects" to HangingEffect.encodeAll(host.effects),
                    "guestHp" to guest.hp.toLong(),
                    "guestPips" to guest.regularPips.toLong(),
                    "guestPowerPips" to guest.powerPips.toLong(),
                    "guestEffects" to HangingEffect.encodeAll(guest.effects),
                    "turnUid" to nextTurnUid,
                    "round" to nextRound.toLong(),
                    "status" to status,
                    "winnerUid" to winnerUid,
                    "lastActionText" to actionText.take(180),
                    "lastActionSchool" to actionSchool.take(24),
                    "lastActionType" to actionType.take(24),
                    "updatedAt" to FieldValue.serverTimestamp(),
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun forfeitRoom(room: DuelRoom, myUid: String, myName: String, mySchool: School): Result<Unit> {
        val path = "duel_rooms/${room.roomCode}"
        return try {
            requireUserId()
            val winner = when {
                room.status == "waiting" -> ""
                room.hostUid == myUid -> room.guestUid
                else -> room.hostUid
            }
            val msg = if (room.status == "waiting") "$myName closed the room." else "$myName left the duel."
            db.collection("duel_rooms").document(room.roomCode).update(
                mapOf(
                    "status" to "finished",
                    "winnerUid" to winner,
                    "lastActionText" to msg.take(180),
                    "lastActionSchool" to mySchool.name,
                    "lastActionType" to "SYSTEM",
                    "updatedAt" to FieldValue.serverTimestamp(),
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun deleteWaitingRoom(roomCode: String): Result<Unit> {
        val path = "duel_rooms/$roomCode"
        return try {
            requireUserId()
            db.collection("duel_rooms").document(roomCode).delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }

    private fun generateRoomCode(): String {
        val alphabet = "ABCDEFGHJKLMNPQRSTUVWXYZ23456789"
        return buildString(6) {
            repeat(6) { append(alphabet[Random.nextInt(alphabet.length)]) }
        }
    }
}
