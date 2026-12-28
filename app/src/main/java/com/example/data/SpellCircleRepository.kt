package com.example.data

import android.content.Context
import com.example.R
import com.example.game.AchievementDef
import com.example.game.CardPerk
import com.example.game.CardUpgrade
import com.example.game.CombatantState
import com.example.game.CounterKeys
import com.example.game.DailyQuestDef
import com.example.game.DuelRoom
import com.example.game.DuelStatsDelta
import com.example.game.DungeonTowerCatalog
import com.example.game.GearItem
import com.example.game.GearSlot
import com.example.game.HangingEffect
import com.example.game.HatchOutcome
import com.example.game.HubPlayerPresence
import com.example.game.PetBreedingRules
import com.example.game.PetDef
import com.example.game.PetGuildRules
import com.example.game.School
import com.example.game.SpellCatalog
import com.example.game.CardBackCatalog
import com.example.game.TournamentCatalog
import com.example.game.TournamentRewardDef
import com.example.game.TowerRunDef
import com.example.game.WeeklyTournamentDef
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
            ?: throw IllegalStateException("User must be signed in before accessing Firestore.")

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
                    "school" to School.PYROMANCY.name,
                    "deckCardIds" to SpellCatalog.defaultDeckFor(School.PYROMANCY),
                    "wins" to 0L,
                    "losses" to 0L,
                    "soloCleared" to 0L,
                    "xp" to 0L,
                    "shards" to 80L,
                    "cardUpgrades" to emptyList<String>(),
                    "dailyDate" to CounterKeys.todayUtc(),
                    "dailyCounters" to emptyList<String>(),
                    "claimedDailyIds" to emptyList<String>(),
                    "careerCounters" to emptyList<String>(),
                    "claimedAchievementIds" to emptyList<String>(),
                    "ownedGearIds" to emptyList<String>(),
                    "equippedHatId" to "",
                    "equippedRobeId" to "",
                    "equippedBootsId" to "",
                    "equippedWeaponId" to "",
                    "equippedTomeId" to "",
                    "towerRecords" to emptyList<String>(),
                    "petGuildUnlocked" to false,
                    "petShards" to 0L,
                    "ownedPetIds" to emptyList<String>(),
                    "equippedPetId" to "",
                    "petMinigamesWon" to 0L,
                    "tournamentWeekId" to TournamentCatalog.currentWeekId(),
                    "tournamentRound" to 0L,
                    "tournamentEliminated" to false,
                    "tournamentRating" to 100L,
                    "tournamentCrowns" to 0L,
                    "ownedCardBackIds" to listOf(CardBackCatalog.DEFAULT_ID),
                    "equippedCardBackId" to CardBackCatalog.DEFAULT_ID,
                    "tournamentClaimedRewardIds" to emptyList<String>(),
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

    suspend fun saveDeck(userId: String, deckCardIds: List<String>): Result<Unit> {
        val path = "users/$userId"
        return try {
            val uid = requireUserId()
            check(uid == userId) { "Signed-in user changed." }
            require(deckCardIds.size in SpellCatalog.MIN_DECK_SIZE..SpellCatalog.MAX_DECK_SIZE) {
                "Deck must hold ${SpellCatalog.MIN_DECK_SIZE} to ${SpellCatalog.MAX_DECK_SIZE} spells."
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

    suspend fun recordDuelOutcomeAndProgress(
        userId: String,
        profile: WizardProfile,
        won: Boolean,
        campaignStageNumber: Int?, // null for online PvP
        xpEarned: Long,
        shardsEarned: Long,
        comboDelta: DuelStatsDelta,
    ): Result<Unit> {
        val path = "users/$userId"
        return try {
            val uid = requireUserId()
            check(uid == userId) { "Signed-in user changed." }
            val today = CounterKeys.todayUtc()
            val deltaMap = comboDelta.toMap()

            val nextDailyMap = CounterKeys.mergeAdd(profile.parsedDailyCounters(today), deltaMap)
            val nextClaimedDaily = profile.parsedClaimedDailyIds(today).toList()
            val nextCareerMap = CounterKeys.mergeAdd(profile.parsedCareerCounters, deltaMap)

            val updates = mutableMapOf<String, Any>(
                "xp" to FieldValue.increment(xpEarned.coerceAtLeast(0L)),
                "shards" to (profile.shards + shardsEarned.coerceAtLeast(0L)).coerceAtMost(1000000L),
                "dailyDate" to today,
                "dailyCounters" to CounterKeys.encode(nextDailyMap),
                "claimedDailyIds" to nextClaimedDaily,
                "careerCounters" to CounterKeys.encode(nextCareerMap),
                "updatedAt" to FieldValue.serverTimestamp(),
            )
            if (won) {
                updates["wins"] = FieldValue.increment(1L)
                if (campaignStageNumber != null) {
                    val newCleared = maxOf(profile.soloCleared, campaignStageNumber.toLong())
                    if (newCleared > profile.soloCleared) {
                        updates["soloCleared"] = newCleared
                    }
                }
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

    suspend fun upgradeCardRank(
        userId: String,
        profile: WizardProfile,
        cardId: String,
    ): Result<Int> {
        val path = "users/$userId"
        return try {
            val uid = requireUserId()
            check(uid == userId) { "Signed-in user changed." }
            val map = profile.parsedUpgrades.toMutableMap()
            val current = map[cardId] ?: CardUpgrade(cardId = cardId)
            val cost = current.nextUpgradeCost()
                ?: return Result.failure(IllegalStateException("Card is already at max rank!"))
            if (profile.shards < cost) {
                return Result.failure(IllegalStateException("Need $cost Astral Shards to upgrade."))
            }
            val updated = current.copy(rank = current.rank + 1)
            map[cardId] = updated
            val nextCareer = CounterKeys.mergeAdd(profile.parsedCareerCounters, mapOf(CounterKeys.UPGRADES to 1))
            db.collection("users").document(userId).update(
                mapOf(
                    "shards" to (profile.shards - cost).coerceAtLeast(0L),
                    "cardUpgrades" to CardUpgrade.encodeMap(map),
                    "careerCounters" to CounterKeys.encode(nextCareer),
                    "updatedAt" to FieldValue.serverTimestamp(),
                )
            ).await()
            Result.success(updated.rank)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun craftCardPerk(
        userId: String,
        profile: WizardProfile,
        cardId: String,
        perk: CardPerk,
    ): Result<Unit> {
        val path = "users/$userId"
        return try {
            val uid = requireUserId()
            check(uid == userId) { "Signed-in user changed." }
            require(perk != CardPerk.NONE) { "Select a perk to forge." }
            val map = profile.parsedUpgrades.toMutableMap()
            val current = map[cardId] ?: CardUpgrade(cardId = cardId)
            if (current.perk == perk) {
                return Result.failure(IllegalStateException("Perk is already equipped on this card."))
            }
            val cost = perk.craftCost
            if (profile.shards < cost) {
                return Result.failure(IllegalStateException("Need $cost Astral Shards to forge ${perk.displayName}."))
            }
            map[cardId] = current.copy(perk = perk)
            val nextCareer = CounterKeys.mergeAdd(profile.parsedCareerCounters, mapOf(CounterKeys.UPGRADES to 1))
            db.collection("users").document(userId).update(
                mapOf(
                    "shards" to (profile.shards - cost).coerceAtLeast(0L),
                    "cardUpgrades" to CardUpgrade.encodeMap(map),
                    "careerCounters" to CounterKeys.encode(nextCareer),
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

    suspend fun claimDailyQuest(
        userId: String,
        profile: WizardProfile,
        quest: DailyQuestDef,
    ): Result<Unit> {
        val path = "users/$userId"
        return try {
            val uid = requireUserId()
            check(uid == userId) { "Signed-in user changed." }
            val today = CounterKeys.todayUtc()
            val claimed = profile.parsedClaimedDailyIds(today)
            if (quest.id in claimed) {
                return Result.failure(IllegalStateException("Quest already claimed today."))
            }
            val progress = profile.parsedDailyCounters(today)[quest.counterKey] ?: 0
            if (progress < quest.target) {
                return Result.failure(IllegalStateException("Complete the quest goal first."))
            }
            db.collection("users").document(userId).update(
                mapOf(
                    "dailyDate" to today,
                    "claimedDailyIds" to (claimed + quest.id).toList(),
                    "shards" to (profile.shards + quest.shardReward).coerceAtMost(1000000L),
                    "xp" to FieldValue.increment(quest.xpReward.toLong()),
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

    suspend fun claimAchievement(
        userId: String,
        profile: WizardProfile,
        achievement: AchievementDef,
    ): Result<Unit> {
        val path = "users/$userId"
        return try {
            val uid = requireUserId()
            check(uid == userId) { "Signed-in user changed." }
            val claimed = profile.claimedAchievementIds.toSet()
            if (achievement.id in claimed) {
                return Result.failure(IllegalStateException("Achievement already claimed."))
            }
            db.collection("users").document(userId).update(
                mapOf(
                    "claimedAchievementIds" to (claimed + achievement.id).toList(),
                    "shards" to (profile.shards + achievement.shardReward).coerceAtMost(1000000L),
                    "xp" to FieldValue.increment(achievement.xpReward.toLong()),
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

    private fun slotFieldName(slot: GearSlot): String = when (slot) {
        GearSlot.HAT -> "equippedHatId"
        GearSlot.ROBE -> "equippedRobeId"
        GearSlot.BOOTS -> "equippedBootsId"
        GearSlot.WEAPON -> "equippedWeaponId"
        GearSlot.TOME -> "equippedTomeId"
    }

    suspend fun buyGear(
        userId: String,
        profile: WizardProfile,
        item: GearItem,
    ): Result<Boolean> {
        val path = "users/$userId"
        return try {
            val uid = requireUserId()
            check(uid == userId) { "Signed-in user changed." }
            val owned = profile.ownedGearIds.toSet()
            if (item.id in owned) {
                return Result.failure(IllegalStateException("You already own ${item.name}."))
            }
            if (owned.size >= 80) {
                return Result.failure(IllegalStateException("Your armory satchel is full."))
            }
            if (profile.shards < item.priceShards) {
                return Result.failure(IllegalStateException("Need ${item.priceShards} Astral Shards to buy ${item.name}."))
            }
            val nextOwned = (owned + item.id).toList()
            val shouldAutoEquip = profile.equippedIdForSlot(item.slot).isBlank() &&
                item.canBeEquippedBy(profile.parsedSchool)
            val updates = mutableMapOf<String, Any>(
                "shards" to (profile.shards - item.priceShards).coerceAtLeast(0L),
                "ownedGearIds" to nextOwned,
                "updatedAt" to FieldValue.serverTimestamp(),
            )
            if (shouldAutoEquip) {
                updates[slotFieldName(item.slot)] = item.id
            }
            db.collection("users").document(userId).update(updates).await()
            Result.success(shouldAutoEquip)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun equipGear(
        userId: String,
        profile: WizardProfile,
        item: GearItem,
    ): Result<Unit> {
        val path = "users/$userId"
        return try {
            val uid = requireUserId()
            check(uid == userId) { "Signed-in user changed." }
            if (item.id !in profile.ownedGearIds) {
                return Result.failure(IllegalStateException("Purchase ${item.name} in the shop first."))
            }
            if (!item.canBeEquippedBy(profile.parsedSchool)) {
                return Result.failure(
                    IllegalStateException("Requires ${item.requiredSchool?.displayName} school.")
                )
            }
            db.collection("users").document(userId).update(
                mapOf(
                    slotFieldName(item.slot) to item.id,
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

    suspend fun unequipSlot(
        userId: String,
        slot: GearSlot,
    ): Result<Unit> {
        val path = "users/$userId"
        return try {
            val uid = requireUserId()
            check(uid == userId) { "Signed-in user changed." }
            db.collection("users").document(userId).update(
                mapOf(
                    slotFieldName(slot) to "",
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

    suspend fun unlockPetGuild(
        userId: String,
        profile: WizardProfile,
    ): Result<Unit> {
        val path = "users/$userId"
        return try {
            val uid = requireUserId()
            check(uid == userId) { "Signed-in user changed." }
            if (profile.petGuildUnlocked) {
                return Result.success(Unit)
            }
            if (!PetGuildRules.canUnlock(profile)) {
                return Result.failure(IllegalStateException("Complete all Pet Guild requirements first."))
            }
            db.collection("users").document(userId).update(
                mapOf(
                    "petGuildUnlocked" to true,
                    "petShards" to (profile.petShards + 50L).coerceAtMost(100000L),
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

    suspend fun awardPetMinigameShards(
        userId: String,
        profile: WizardProfile,
        shardsEarned: Int,
    ): Result<Int> {
        val path = "users/$userId"
        return try {
            val uid = requireUserId()
            check(uid == userId) { "Signed-in user changed." }
            if (!profile.petGuildUnlocked) {
                return Result.failure(IllegalStateException("Unlock the Pet Guild first."))
            }
            val reward = shardsEarned.coerceIn(1, 100)
            db.collection("users").document(userId).update(
                mapOf(
                    "petShards" to (profile.petShards + reward.toLong()).coerceAtMost(100000L),
                    "petMinigamesWon" to FieldValue.increment(1L),
                    "updatedAt" to FieldValue.serverTimestamp(),
                )
            ).await()
            Result.success(reward)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun buyPet(
        userId: String,
        profile: WizardProfile,
        pet: PetDef,
    ): Result<Boolean> {
        val path = "users/$userId"
        return try {
            val uid = requireUserId()
            check(uid == userId) { "Signed-in user changed." }
            if (!profile.petGuildUnlocked) {
                return Result.failure(IllegalStateException("Unlock the Pet Guild first."))
            }
            val owned = profile.ownedPetIds.toSet()
            if (pet.id in owned) {
                return Result.failure(IllegalStateException("You already own ${pet.name}."))
            }
            if (owned.size >= 32) {
                return Result.failure(IllegalStateException("Your Pet Sanctuary is full."))
            }
            if (profile.petShards < pet.pricePetShards) {
                return Result.failure(
                    IllegalStateException("Need ${pet.pricePetShards} Pet Shards for ${pet.name}.")
                )
            }
            val shouldAutoEquip = profile.equippedPetId.isBlank()
            val updates = mutableMapOf<String, Any>(
                "petShards" to (profile.petShards - pet.pricePetShards).coerceAtLeast(0L),
                "ownedPetIds" to (owned + pet.id).toList(),
                "updatedAt" to FieldValue.serverTimestamp(),
            )
            if (shouldAutoEquip) {
                updates["equippedPetId"] = pet.id
            }
            db.collection("users").document(userId).update(updates).await()
            Result.success(shouldAutoEquip)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun hatchBredPet(
        userId: String,
        profile: WizardProfile,
        parentA: PetDef,
        parentB: PetDef,
    ): Result<HatchOutcome> {
        val path = "users/$userId"
        return try {
            val uid = requireUserId()
            check(uid == userId) { "Signed-in user changed." }
            if (!profile.petGuildUnlocked) {
                return Result.failure(IllegalStateException("Unlock the Pet Guild first."))
            }
            val owned = profile.ownedPetIds.toSet()
            if (parentA.id == parentB.id) {
                return Result.failure(IllegalStateException("Select 2 different pets to breed."))
            }
            if (parentA.id !in owned || parentB.id !in owned) {
                return Result.failure(IllegalStateException("You must own both parent pets."))
            }
            if (profile.petShards < PetBreedingRules.BREED_COST_SHARDS) {
                return Result.failure(
                    IllegalStateException("Need ${PetBreedingRules.BREED_COST_SHARDS} Pet Shards to hatch an egg.")
                )
            }
            val outcome = PetBreedingRules.resolveHatchOutcome(parentA, parentB, owned)
            if (outcome.isNewUnlock && owned.size >= 32) {
                return Result.failure(IllegalStateException("Your Pet Sanctuary is full."))
            }
            val netCost = (outcome.shardCost - outcome.shardRefund).coerceAtLeast(0)
            val updates = mutableMapOf<String, Any>(
                "petShards" to (profile.petShards - netCost).coerceAtLeast(0L),
                "updatedAt" to FieldValue.serverTimestamp(),
            )
            if (outcome.isNewUnlock) {
                updates["ownedPetIds"] = (owned + outcome.pet.id).toList()
            }
            db.collection("users").document(userId).update(updates).await()
            Result.success(outcome)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun equipPet(
        userId: String,
        profile: WizardProfile,
        pet: PetDef,
    ): Result<Unit> {
        val path = "users/$userId"
        return try {
            val uid = requireUserId()
            check(uid == userId) { "Signed-in user changed." }
            if (pet.id !in profile.ownedPetIds) {
                return Result.failure(IllegalStateException("Adopt ${pet.name} in the Pet Guild first."))
            }
            db.collection("users").document(userId).update(
                mapOf(
                    "equippedPetId" to pet.id,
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

    suspend fun unequipPet(
        userId: String,
    ): Result<Unit> {
        val path = "users/$userId"
        return try {
            val uid = requireUserId()
            check(uid == userId) { "Signed-in user changed." }
            db.collection("users").document(userId).update(
                mapOf(
                    "equippedPetId" to "",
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

    suspend fun applyDevProfilePatch(
        userId: String,
        fields: Map<String, Any>,
    ): Result<Unit> {
        val path = "users/$userId"
        return try {
            val uid = requireUserId()
            check(uid == userId) { "Signed-in user changed." }
            val payload = fields.toMutableMap()
            payload["updatedAt"] = FieldValue.serverTimestamp()
            db.collection("users").document(userId).update(payload).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    // ---- WEEKLY RANKED TOURNAMENT ----

    suspend fun recordTournamentMatchOutcome(
        userId: String,
        profile: WizardProfile,
        cup: WeeklyTournamentDef,
        roundIndex: Int,
        won: Boolean,
        xpEarned: Long,
        shardsEarned: Long,
        ratingDelta: Long,
        comboDelta: DuelStatsDelta,
    ): Result<Unit> {
        val path = "users/$userId"
        return try {
            val uid = requireUserId()
            check(uid == userId) { "Signed-in user changed." }
            val today = CounterKeys.todayUtc()
            val deltaMap = comboDelta.toMap()
            val nextDailyMap = CounterKeys.mergeAdd(profile.parsedDailyCounters(today), deltaMap)
            val nextClaimedDaily = profile.parsedClaimedDailyIds(today).toList()
            val nextCareerMap = CounterKeys.mergeAdd(profile.parsedCareerCounters, deltaMap)
            val currentRound = TournamentCatalog.effectiveRound(profile, cup.weekId)
            val sameWeek = profile.tournamentWeekId == cup.weekId
            val claimedForWeek = if (sameWeek) profile.tournamentClaimedRewardIds else emptyList()
            val nextRating = (profile.tournamentRating + ratingDelta).coerceIn(0L, 100_000L)

            val updates = mutableMapOf<String, Any>(
                "xp" to FieldValue.increment(xpEarned.coerceAtLeast(0L)),
                "shards" to (profile.shards + shardsEarned.coerceAtLeast(0L)).coerceAtMost(1_000_000L),
                "dailyDate" to today,
                "dailyCounters" to CounterKeys.encode(nextDailyMap),
                "claimedDailyIds" to nextClaimedDaily,
                "careerCounters" to CounterKeys.encode(nextCareerMap),
                "tournamentWeekId" to cup.weekId,
                "tournamentClaimedRewardIds" to claimedForWeek,
                "tournamentRating" to nextRating,
                "updatedAt" to FieldValue.serverTimestamp(),
            )
            if (won) {
                updates["wins"] = FieldValue.increment(1L)
                val advanced = maxOf(currentRound, (roundIndex + 1).coerceAtMost(3))
                updates["tournamentRound"] = advanced.toLong()
                updates["tournamentEliminated"] = false
                if (roundIndex >= 2) {
                    updates["tournamentCrowns"] = (profile.tournamentCrowns + 1L).coerceAtMost(10_000L)
                    // Auto-unlock champion card back as well
                    val ownedBacks = (profile.ownedCardBackIds + CardBackCatalog.DEFAULT_ID + cup.championCardBackId)
                        .distinct()
                        .take(32)
                    updates["ownedCardBackIds"] = ownedBacks
                }
            } else {
                updates["losses"] = FieldValue.increment(1L)
                updates["tournamentRound"] = currentRound.toLong()
                updates["tournamentEliminated"] = true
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

    suspend fun claimTournamentReward(
        userId: String,
        profile: WizardProfile,
        cup: WeeklyTournamentDef,
        reward: TournamentRewardDef,
    ): Result<Unit> {
        val path = "users/$userId"
        return try {
            val uid = requireUserId()
            check(uid == userId) { "Signed-in user changed." }
            val currentRound = TournamentCatalog.effectiveRound(profile, cup.weekId)
            val claimed = TournamentCatalog.claimedRewardsForWeek(profile, cup.weekId)
            if (currentRound < reward.requiredWins) {
                return Result.failure(IllegalStateException("Clear ${cup.roundLabel(reward.requiredWins - 1)} first."))
            }
            if (reward.id in claimed) {
                return Result.failure(IllegalStateException("Reward already claimed this week."))
            }
            val ownedBacks = (profile.ownedCardBackIds + CardBackCatalog.DEFAULT_ID + reward.cardBackId)
                .distinct()
                .take(32)
            db.collection("users").document(userId).update(
                mapOf(
                    "tournamentWeekId" to cup.weekId,
                    "tournamentClaimedRewardIds" to (claimed + reward.id).toList().take(16),
                    "shards" to (profile.shards + reward.astralShards.toLong()).coerceAtMost(1_000_000L),
                    "petShards" to (profile.petShards + reward.petShards.toLong()).coerceAtMost(100_000L),
                    "xp" to FieldValue.increment(reward.xpReward.toLong()),
                    "tournamentRating" to (profile.tournamentRating + reward.ratingBonus.toLong()).coerceAtMost(100_000L),
                    "ownedCardBackIds" to ownedBacks,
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

    suspend fun resetTournamentBracket(
        userId: String,
        profile: WizardProfile,
        cup: WeeklyTournamentDef,
    ): Result<Unit> {
        val path = "users/$userId"
        return try {
            val uid = requireUserId()
            check(uid == userId) { "Signed-in user changed." }
            val claimed = TournamentCatalog.claimedRewardsForWeek(profile, cup.weekId).toList()
            db.collection("users").document(userId).update(
                mapOf(
                    "tournamentWeekId" to cup.weekId,
                    "tournamentRound" to 0L,
                    "tournamentEliminated" to false,
                    "tournamentClaimedRewardIds" to claimed,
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

    suspend fun equipCardBack(
        userId: String,
        profile: WizardProfile,
        cardBackId: String,
    ): Result<Unit> {
        val path = "users/$userId"
        return try {
            val uid = requireUserId()
            check(uid == userId) { "Signed-in user changed." }
            if (!CardBackCatalog.isOwned(profile, cardBackId)) {
                return Result.failure(IllegalStateException("Unlock this card back in Weekly Tournaments first."))
            }
            val ownedBacks = (profile.ownedCardBackIds + CardBackCatalog.DEFAULT_ID + cardBackId)
                .distinct()
                .take(32)
            db.collection("users").document(userId).update(
                mapOf(
                    "ownedCardBackIds" to ownedBacks,
                    "equippedCardBackId" to cardBackId,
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

    suspend fun recordTowerFloorOutcome(
        userId: String,
        profile: WizardProfile,
        run: TowerRunDef,
        floor: Int,
        won: Boolean,
        xpEarned: Long,
        shardsEarned: Long,
        comboDelta: DuelStatsDelta,
        droppedGearId: String? = null,
    ): Result<Unit> {
        val path = "users/$userId"
        return try {
            val uid = requireUserId()
            check(uid == userId) { "Signed-in user changed." }
            val today = CounterKeys.todayUtc()
            val deltaMap = comboDelta.toMap()
            val nextDailyMap = CounterKeys.mergeAdd(profile.parsedDailyCounters(today), deltaMap)
            val nextClaimedDaily = profile.parsedClaimedDailyIds(today).toList()
            val nextCareerMap = CounterKeys.mergeAdd(profile.parsedCareerCounters, deltaMap)

            val updates = mutableMapOf<String, Any>(
                "xp" to FieldValue.increment(xpEarned.coerceAtLeast(0L)),
                "shards" to (profile.shards + shardsEarned.coerceAtLeast(0L)).coerceAtMost(1000000L),
                "dailyDate" to today,
                "dailyCounters" to CounterKeys.encode(nextDailyMap),
                "claimedDailyIds" to nextClaimedDaily,
                "careerCounters" to CounterKeys.encode(nextCareerMap),
                "updatedAt" to FieldValue.serverTimestamp(),
            )
            if (won) {
                updates["wins"] = FieldValue.increment(1L)
                val records = profile.parsedTowerRecords.toMutableMap()
                val prevBest = records[run.id] ?: 0
                if (floor > prevBest) {
                    records[run.id] = floor.coerceAtMost(run.maxFloors)
                    updates["towerRecords"] = DungeonTowerCatalog.encodeRecordMap(records)
                }
                if (droppedGearId != null && droppedGearId !in profile.ownedGearIds && profile.ownedGearIds.size < 80) {
                    updates["ownedGearIds"] = (profile.ownedGearIds + droppedGearId).distinct().take(80)
                }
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
                "hostHp" to profile.effectiveMaxHp().toLong(),
                "hostMaxHp" to profile.effectiveMaxHp().toLong(),
                "hostPips" to 2L,
                "hostPowerPips" to 0L,
                "hostEffects" to emptyList<String>(),
                "guestUid" to "",
                "guestName" to "",
                "guestSchool" to "",
                "guestHp" to 0L,
                "guestMaxHp" to 0L,
                "guestPips" to 2L,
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
                    "guestHp" to profile.effectiveMaxHp().toLong(),
                    "guestMaxHp" to profile.effectiveMaxHp().toLong(),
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

    // ---- EXPLORATION HUB PRESENCE ----

    fun observeHubPlayers(currentUserId: String): Flow<List<HubPlayerPresence>> =
        db.collection("hub_presence")
            .snapshots()
            .map { snapshot ->
                val now = System.currentTimeMillis()
                snapshot.documents.mapNotNull { doc ->
                    val uid = doc.getString("userId") ?: return@mapNotNull null
                    if (uid == currentUserId) return@mapNotNull null
                    val updatedAt = doc.getTimestamp("updatedAt")?.toDate()?.time ?: now
                    val presence = HubPlayerPresence(
                        userId = uid,
                        wizardName = doc.getString("wizardName") ?: "Wizard",
                        school = doc.getString("school") ?: School.PYROMANCY.name,
                        x = (doc.getDouble("x") ?: 800.0).toFloat(),
                        y = (doc.getDouble("y") ?: 620.0).toFloat(),
                        facingX = (doc.getDouble("facingX") ?: 0.0).toFloat(),
                        facingY = (doc.getDouble("facingY") ?: 1.0).toFloat(),
                        updatedAtMillis = updatedAt,
                    )
                    if (presence.isFresh(now)) presence else null
                }
            }

    suspend fun updateHubPresence(
        profile: WizardProfile,
        x: Float,
        y: Float,
        facingX: Float,
        facingY: Float,
    ): Result<Unit> {
        val uid = profile.userId.ifBlank { return Result.success(Unit) }
        val path = "hub_presence/$uid"
        return try {
            val authUid = requireUserId()
            if (authUid != uid) return Result.success(Unit)
            val safeName = profile.wizardName.trim().ifBlank { "Wizard" }.take(24)
            db.collection("hub_presence").document(uid).set(
                mapOf(
                    "userId" to uid,
                    "wizardName" to if (safeName.length < 2) "Wizard" else safeName,
                    "school" to profile.parsedSchool.name,
                    "x" to x.coerceIn(0f, 1600f).toDouble(),
                    "y" to y.coerceIn(0f, 1200f).toDouble(),
                    "facingX" to facingX.coerceIn(-1.5f, 1.5f).toDouble(),
                    "facingY" to facingY.coerceIn(-1.5f, 1.5f).toDouble(),
                    "updatedAt" to FieldValue.serverTimestamp(),
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    suspend fun clearHubPresence(userId: String) {
        if (userId.isBlank()) return
        try {
            val authUid = Firebase.auth.currentUser?.uid ?: return
            if (authUid != userId) return
            db.collection("hub_presence").document(userId).delete().await()
        } catch (e: CancellationException) {
            throw e
        } catch (_: Exception) {
            // Best-effort presence cleanup
        }
    }

    private fun generateRoomCode(): String {
        val alphabet = "ABCDEFGHJKLMNPQRSTUVWXYZ23456789"
        return buildString(6) {
            repeat(6) { append(alphabet[Random.nextInt(alphabet.length)]) }
        }
    }
}
