package com.example.viewmodel

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.SpellCircleRepository
import com.example.game.AchievementDef
import com.example.game.CampaignCatalog
import com.example.game.CampaignStage
import com.example.game.CardPerk
import com.example.game.CombatantState
import com.example.game.DailyQuestDef
import com.example.game.DuelRoom
import com.example.game.DuelStatsDelta
import com.example.game.DungeonTowerCatalog
import com.example.game.GearCatalog
import com.example.game.GearItem
import com.example.game.GearSlot
import com.example.game.HangingEffect
import com.example.game.HatchOutcome
import com.example.game.HubPlayerPresence
import com.example.game.PetCatalog
import com.example.game.PetDef
import com.example.game.School
import com.example.game.SchoolMasteryCatalog
import com.example.game.SpellCard
import com.example.game.SpellCatalog
import com.example.game.SpellEngine
import com.example.game.SpellSchool
import com.example.game.CardBackCatalog
import com.example.game.TournamentCatalog
import com.example.game.TournamentContestant
import com.example.game.TournamentRewardDef
import com.example.game.TowerRunDef
import com.example.game.TurnLogEntry
import com.example.game.WeeklyTournamentDef
import com.example.game.WizardProfile
import com.example.ui.components.DevHubConfig
import com.example.ui.components.SpellCastBurst
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

sealed interface UiState<out T> {
    data object Loading : UiState<Nothing>
    data class Success<T>(val data: T) : UiState<T>
    data class Error(val message: String) : UiState<Nothing>
}

sealed interface ActiveDuelMode {
    data object None : ActiveDuelMode
    data class Campaign(val stage: CampaignStage) : ActiveDuelMode
    data class Tower(val run: TowerRunDef, val floor: Int) : ActiveDuelMode
    data class Tournament(
        val cup: WeeklyTournamentDef,
        val roundIndex: Int,
        val opponent: TournamentContestant,
    ) : ActiveDuelMode
    data class Online(val roomCode: String) : ActiveDuelMode
}

data class DuelUiState(
    val mode: ActiveDuelMode = ActiveDuelMode.None,
    val room: DuelRoom? = null,
    val player: CombatantState = CombatantState(
        name = "Wizard",
        school = School.PYROMANCY,
        hp = School.PYROMANCY.baseHp,
        maxHp = School.PYROMANCY.baseHp,
        regularPips = SpellEngine.STARTING_REGULAR_PIPS,
        powerPips = SpellEngine.STARTING_POWER_PIPS,
    ),
    val enemies: List<CombatantState> = listOf(
        CombatantState(
            id = "enemy_0",
            name = "Rival",
            school = School.ELECTROMANCY,
            hp = 420,
            maxHp = 420,
            regularPips = 1,
            powerPips = 0,
        )
    ),
    val selectedTargetIndex: Int = 0,
    val hand: List<SpellCard> = emptyList(),
    val drawPileCount: Int = 0,
    val selectedCardIndex: Int? = null,
    val round: Int = 1,
    val isPlayerTurn: Boolean = true,
    val isResolving: Boolean = false,
    val status: String = "active",
    val winnerLabel: String = "",
    val lastBannerText: String = "The duel circle ignites!",
    val lastBannerSchool: SpellSchool = SpellSchool.ARCANE,
    val lastBannerType: String = "SYSTEM",
    val turnLog: List<TurnLogEntry> = emptyList(),
    val outcomeRecorded: Boolean = false,
    val xpReward: Int = 100,
    val shardReward: Int = 60,
    val comboSummary: String = "",
    val nextStageId: String? = null,
    val nextTowerFloor: Int? = null,
    val droppedGearName: String? = null,
    val activeBurst: SpellCastBurst? = null,
    val activePet: PetDef? = null,
    val petCooldown: Int = 0,
    val petUsedThisTurn: Boolean = false,
    val lastSummonSpriteAsset: String? = null,
    val equippedCardBackId: String = CardBackCatalog.DEFAULT_ID,
    val tournamentRatingDelta: Int? = null,
    val nextTournamentRound: Int? = null,
) {
    val opponent: CombatantState
        get() = enemies.getOrNull(selectedTargetIndex)?.takeIf { it.isAlive }
            ?: enemies.firstOrNull { it.isAlive }
            ?: enemies.first()

    val isAoeSelected: Boolean
        get() = selectedCardIndex?.let { hand.getOrNull(it)?.isAoe } == true
}

class MainViewModel(
    private val repository: SpellCircleRepository,
    private val currentUserId: String,
    initialDisplayName: String,
) : ViewModel() {

    val profileState: StateFlow<UiState<WizardProfile>> = repository
        .observeWizardProfile(currentUserId)
        .map<WizardProfile?, UiState<WizardProfile>> { profile ->
            if (profile != null) UiState.Success(profile) else UiState.Loading
        }
        .catch { error ->
            val firestoreError = generateSequence(error) { it.cause }
                .filterIsInstance<FirebaseFirestoreException>()
                .firstOrNull()
            if (firestoreError == null && error is CancellationException) throw error
            val root = firestoreError ?: error
            Log.w(TAG, "Profile stream error", root)
            emit(UiState.Error(root.message ?: "Failed to load wizard profile."))
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000L),
            initialValue = UiState.Loading,
        )

    val roomsState: StateFlow<UiState<List<DuelRoom>>> = repository
        .observeMyRooms(currentUserId)
        .map<List<DuelRoom>, UiState<List<DuelRoom>>> { UiState.Success(it) }
        .catch { error ->
            val firestoreError = generateSequence(error) { it.cause }
                .filterIsInstance<FirebaseFirestoreException>()
                .firstOrNull()
            if (firestoreError == null && error is CancellationException) throw error
            val root = firestoreError ?: error
            Log.w(TAG, "Rooms stream error", root)
            emit(UiState.Error(root.message ?: "Failed to load duel rooms."))
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000L),
            initialValue = UiState.Loading,
        )

    private val _duelState = MutableStateFlow(DuelUiState())
    val duelState: StateFlow<DuelUiState> = _duelState.asStateFlow()

    private val _feedbackMessage = MutableStateFlow<String?>(null)
    val feedbackMessage: StateFlow<String?> = _feedbackMessage.asStateFlow()

    private val _busy = MutableStateFlow(false)
    val busy: StateFlow<Boolean> = _busy.asStateFlow()

    private val _hubPosition = MutableStateFlow(800f to 620f)
    val hubPosition: StateFlow<Pair<Float, Float>> = _hubPosition.asStateFlow()

    private val _hubPlayers = MutableStateFlow<List<HubPlayerPresence>>(emptyList())
    val hubPlayers: StateFlow<List<HubPlayerPresence>> = _hubPlayers.asStateFlow()

    private var hubPresenceJob: Job? = null

    fun updateHubPosition(x: Float, y: Float) {
        _hubPosition.value = x to y
    }

    fun startHubPresence() {
        if (hubPresenceJob != null) return
        hubPresenceJob = viewModelScope.launch {
            repository.observeHubPlayers(currentUserId)
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    Log.w(TAG, "Hub presence error", error)
                }
                .collect { players ->
                    _hubPlayers.value = players
                }
        }
        val (hx, hy) = _hubPosition.value
        syncHubPresence(hx, hy, 0f, 1f)
    }

    fun syncHubPresence(x: Float, y: Float, facingX: Float, facingY: Float) {
        _hubPosition.value = x to y
        val profile = (profileState.value as? UiState.Success)?.data ?: return
        viewModelScope.launch {
            repository.updateHubPresence(profile, x, y, facingX, facingY)
        }
    }

    fun stopHubPresence() {
        hubPresenceJob?.cancel()
        hubPresenceJob = null
        _hubPlayers.value = emptyList()
        viewModelScope.launch {
            repository.clearHubPresence(currentUserId)
        }
    }

    private var playerDeck: List<SpellCard> = emptyList()
    private val playerDrawPile: MutableList<SpellCard> = mutableListOf()
    private var activeDuelCombo = DuelStatsDelta()
    private var onlineRoomJob: Job? = null
    private var lastObservedRound: Int = 0
    private var burstSeq: Long = 1L
    private var skipNextOnlineCooldownTick: Boolean = false

    init {
        viewModelScope.launch {
            repository.ensureWizardProfile(currentUserId, initialDisplayName)
                .onFailure { _feedbackMessage.value = it.localizedMessage ?: "Unable to initialize profile." }
        }
    }

    fun clearFeedback() {
        _feedbackMessage.value = null
    }

    fun clearActiveBurst(burstId: Long) {
        _duelState.update { state ->
            if (state.activeBurst?.id == burstId) {
                state.copy(activeBurst = null, lastSummonSpriteAsset = null)
            } else {
                state
            }
        }
    }

    private fun nextBurst(
        school: SpellSchool,
        spellName: String,
        tier: Int,
        reactionName: String? = null,
        isAoe: Boolean = false,
    ): SpellCastBurst {
        val id = burstSeq++
        return SpellCastBurst(
            id = id,
            school = school,
            spellName = spellName,
            tier = tier,
            reactionName = reactionName,
            isAoe = isAoe,
        )
    }

    fun currentProfileOrDefault(): WizardProfile {
        val current = (profileState.value as? UiState.Success)?.data
        return current ?: WizardProfile(
            userId = currentUserId,
            wizardName = "Apprentice",
            school = School.PYROMANCY.name,
            deckCardIds = SpellCatalog.defaultDeckFor(School.PYROMANCY),
        )
    }

    fun updateWizardIdentity(name: String, school: School) {
        viewModelScope.launch {
            _busy.value = true
            repository.updateProfileIdentity(currentUserId, name, school)
                .onSuccess { _feedbackMessage.value = "Wizard updated to ${school.displayName}!" }
                .onFailure { _feedbackMessage.value = it.localizedMessage ?: "Failed to update wizard." }
            _busy.value = false
        }
    }

    fun saveDeck(cardIds: List<String>) {
        viewModelScope.launch {
            _busy.value = true
            repository.saveDeck(currentUserId, cardIds)
                .onSuccess { _feedbackMessage.value = "Deck saved (${cardIds.size} spells)." }
                .onFailure { _feedbackMessage.value = it.localizedMessage ?: "Could not save deck." }
            _busy.value = false
        }
    }

    fun upgradeCardRank(cardId: String) {
        val profile = (profileState.value as? UiState.Success)?.data ?: return
        viewModelScope.launch {
            _busy.value = true
            repository.upgradeCardRank(currentUserId, profile, cardId)
                .onSuccess { rank ->
                    val name = SpellCatalog.findById(cardId)?.name ?: "Spell"
                    _feedbackMessage.value = "$name upgraded to Rank $rank!"
                }
                .onFailure { _feedbackMessage.value = it.localizedMessage ?: "Could not upgrade card." }
            _busy.value = false
        }
    }

    fun craftCardPerk(cardId: String, perk: CardPerk) {
        val profile = (profileState.value as? UiState.Success)?.data ?: return
        viewModelScope.launch {
            _busy.value = true
            repository.craftCardPerk(currentUserId, profile, cardId, perk)
                .onSuccess {
                    val name = SpellCatalog.findById(cardId)?.name ?: "Spell"
                    _feedbackMessage.value = "Forged ${perk.displayName} onto $name!"
                }
                .onFailure { _feedbackMessage.value = it.localizedMessage ?: "Could not forge perk." }
            _busy.value = false
        }
    }

    fun claimDailyQuest(quest: DailyQuestDef) {
        val profile = (profileState.value as? UiState.Success)?.data ?: return
        viewModelScope.launch {
            _busy.value = true
            repository.claimDailyQuest(currentUserId, profile, quest)
                .onSuccess { _feedbackMessage.value = "Claimed +${quest.shardReward} Shards & +${quest.xpReward} XP!" }
                .onFailure { _feedbackMessage.value = it.localizedMessage ?: "Could not claim quest." }
            _busy.value = false
        }
    }

    fun claimAchievement(achievement: AchievementDef) {
        val profile = (profileState.value as? UiState.Success)?.data ?: return
        viewModelScope.launch {
            _busy.value = true
            repository.claimAchievement(currentUserId, profile, achievement)
                .onSuccess { _feedbackMessage.value = "Unlocked ${achievement.title}! +${achievement.shardReward} Shards." }
                .onFailure { _feedbackMessage.value = it.localizedMessage ?: "Could not claim achievement." }
            _busy.value = false
        }
    }

    fun buyGear(item: GearItem) {
        val profile = (profileState.value as? UiState.Success)?.data ?: return
        viewModelScope.launch {
            _busy.value = true
            repository.buyGear(currentUserId, profile, item)
                .onSuccess { autoEquipped ->
                    _feedbackMessage.value = if (autoEquipped) {
                        "Purchased & equipped ${item.name}!"
                    } else if (!item.canBeEquippedBy(profile.parsedSchool)) {
                        "Bought ${item.name} (requires ${item.requiredSchool?.displayName} to equip)."
                    } else {
                        "Purchased ${item.name}! Visit Equipped to wear it."
                    }
                }
                .onFailure { _feedbackMessage.value = it.localizedMessage ?: "Purchase failed." }
            _busy.value = false
        }
    }

    fun equipGear(item: GearItem) {
        val profile = (profileState.value as? UiState.Success)?.data ?: return
        viewModelScope.launch {
            _busy.value = true
            repository.equipGear(currentUserId, profile, item)
                .onSuccess { _feedbackMessage.value = "Equipped ${item.name}!" }
                .onFailure { _feedbackMessage.value = it.localizedMessage ?: "Could not equip item." }
            _busy.value = false
        }
    }

    fun unequipSlot(slot: GearSlot) {
        viewModelScope.launch {
            _busy.value = true
            repository.unequipSlot(currentUserId, slot)
                .onSuccess { _feedbackMessage.value = "Unequipped ${slot.label}." }
                .onFailure { _feedbackMessage.value = it.localizedMessage ?: "Could not unequip slot." }
            _busy.value = false
        }
    }

    fun unlockPetGuild() {
        val profile = (profileState.value as? UiState.Success)?.data ?: return
        viewModelScope.launch {
            _busy.value = true
            repository.unlockPetGuild(currentUserId, profile)
                .onSuccess { _feedbackMessage.value = "Pet Guild unlocked! +50 Welcome Pet Shards!" }
                .onFailure { _feedbackMessage.value = it.localizedMessage ?: "Could not unlock Pet Guild." }
            _busy.value = false
        }
    }

    fun awardPetMinigameShards(shardsEarned: Int) {
        val profile = (profileState.value as? UiState.Success)?.data ?: return
        viewModelScope.launch {
            repository.awardPetMinigameShards(currentUserId, profile, shardsEarned)
                .onSuccess { reward ->
                    _feedbackMessage.value = "Earned +$reward Pet Shards!"
                }
                .onFailure { _feedbackMessage.value = it.localizedMessage ?: "Could not save Pet Shards." }
        }
    }

    fun buyPet(pet: PetDef) {
        val profile = (profileState.value as? UiState.Success)?.data ?: return
        viewModelScope.launch {
            _busy.value = true
            repository.buyPet(currentUserId, profile, pet)
                .onSuccess { autoEquipped ->
                    _feedbackMessage.value = if (autoEquipped) {
                        "Adopted & equipped ${pet.name}!"
                    } else {
                        "Adopted ${pet.name}! Equip it in the Pet Guild."
                    }
                }
                .onFailure { _feedbackMessage.value = it.localizedMessage ?: "Could not adopt pet." }
            _busy.value = false
        }
    }

    fun breedAndHatchPets(
        parentA: PetDef,
        parentB: PetDef,
        onResult: (Result<HatchOutcome>) -> Unit,
    ) {
        val profile = (profileState.value as? UiState.Success)?.data ?: return
        viewModelScope.launch {
            _busy.value = true
            val result = repository.hatchBredPet(currentUserId, profile, parentA, parentB)
            result
                .onSuccess { outcome ->
                    _feedbackMessage.value = if (outcome.isNewUnlock) {
                        "Hatched new ${outcome.pet.rarity} companion: ${outcome.pet.name}!"
                    } else {
                        "All pets unlocked! Refunded +${outcome.shardRefund} Pet Shards."
                    }
                }
                .onFailure {
                    _feedbackMessage.value = it.localizedMessage ?: "Could not hatch egg."
                }
            _busy.value = false
            onResult(result)
        }
    }

    fun equipPet(pet: PetDef) {
        val profile = (profileState.value as? UiState.Success)?.data ?: return
        viewModelScope.launch {
            _busy.value = true
            repository.equipPet(currentUserId, profile, pet)
                .onSuccess { _feedbackMessage.value = "${pet.name} is now following you!" }
                .onFailure { _feedbackMessage.value = it.localizedMessage ?: "Could not equip pet." }
            _busy.value = false
        }
    }

    fun unequipPet() {
        viewModelScope.launch {
            _busy.value = true
            repository.unequipPet(currentUserId)
                .onSuccess { _feedbackMessage.value = "Pet returned to the Sanctuary." }
                .onFailure { _feedbackMessage.value = it.localizedMessage ?: "Could not unequip pet." }
            _busy.value = false
        }
    }

    private val _devHubConfig = MutableStateFlow(DevHubConfig())
    val devHubConfig: StateFlow<DevHubConfig> = _devHubConfig.asStateFlow()

    fun updateDevHubConfig(config: DevHubConfig) {
        _devHubConfig.value = config
    }

    fun resetHubPosition() {
        _hubPosition.value = 800f to 620f
        _feedbackMessage.value = "Hub position reset to Citadel Plaza."
    }

    fun devGrantShards(amount: Long) {
        val profile = (profileState.value as? UiState.Success)?.data ?: return
        runDevPatch(
            fields = mapOf("shards" to (profile.shards + amount).coerceIn(0L, 1_000_000L)),
            successMsg = "+$amount Astral Shards added.",
        )
    }

    fun devGrantPetShards(amount: Long) {
        val profile = (profileState.value as? UiState.Success)?.data ?: return
        runDevPatch(
            fields = mapOf("petShards" to (profile.petShards + amount).coerceIn(0L, 100_000L)),
            successMsg = "+$amount Pet Shards added.",
        )
    }

    fun devGrantXp(amount: Long) {
        val profile = (profileState.value as? UiState.Success)?.data ?: return
        runDevPatch(
            fields = mapOf("xp" to (profile.xp + amount).coerceIn(0L, 10_000_000L)),
            successMsg = "+$amount Wizard XP added.",
        )
    }

    fun devUnlockPetGuild() {
        runDevPatch(
            fields = mapOf("petGuildUnlocked" to true),
            successMsg = "Pet Guild unlocked.",
        )
    }

    fun devUnlockAllPets() {
        runDevPatch(
            fields = mapOf(
                "petGuildUnlocked" to true,
                "ownedPetIds" to PetCatalog.allPets.map { it.id }.take(32),
            ),
            successMsg = "All ${PetCatalog.allPets.size} pets unlocked.",
        )
    }

    fun devUnlockAllGear() {
        runDevPatch(
            fields = mapOf("ownedGearIds" to GearCatalog.allItems.map { it.id }.take(80)),
            successMsg = "All gear unlocked.",
        )
    }

    fun devAdvanceStage() {
        val profile = (profileState.value as? UiState.Success)?.data ?: return
        val next = (profile.soloCleared + 1L).coerceAtMost(CampaignCatalog.stages.size.toLong())
        runDevPatch(
            fields = mapOf("soloCleared" to next),
            successMsg = "Campaign cleared set to Stage $next.",
        )
    }

    fun devUnlockAllStages() {
        runDevPatch(
            fields = mapOf("soloCleared" to CampaignCatalog.stages.size.toLong()),
            successMsg = "All campaign stages unlocked.",
        )
    }

    private fun runDevPatch(fields: Map<String, Any>, successMsg: String) {
        viewModelScope.launch {
            _busy.value = true
            repository.applyDevProfilePatch(currentUserId, fields)
                .onSuccess { _feedbackMessage.value = successMsg }
                .onFailure { _feedbackMessage.value = it.localizedMessage ?: "Command failed." }
            _busy.value = false
        }
    }

    private fun buildEnhancedDeck(profile: WizardProfile): List<SpellCard> {
        val raw = profile.deckCardIds.mapNotNull(SpellCatalog::findById)
            .ifEmpty { SpellCatalog.defaultDeckFor(profile.parsedSchool).mapNotNull(SpellCatalog::findById) }
        val enhancedBase = raw.map { profile.enhancedSpell(it) }
        val itemSpells = profile.gearGrantedSpells()
        val petSpells = profile.petGrantedSpells()
        return enhancedBase + itemSpells + petSpells
    }

    private fun buildPlayerCombatant(profile: WizardProfile): CombatantState {
        val school = profile.parsedSchool
        val masteryRanks = profile.schoolMasteryRanks
        val gearBonuses = profile.totalGearBonuses() + profile.petAsGearBonuses()
        val maxHp = profile.effectiveMaxHp()
        val extraStartPips = SchoolMasteryCatalog.totalStartingExtraPips(masteryRanks) +
            gearBonuses.startingExtraPips
        return CombatantState(
            id = "player",
            name = profile.wizardName,
            school = school,
            hp = maxHp,
            maxHp = maxHp,
            regularPips = (SpellEngine.STARTING_REGULAR_PIPS + extraStartPips).coerceAtMost(SpellEngine.MAX_PIPS),
            powerPips = SpellEngine.STARTING_POWER_PIPS,
            masteryRanks = masteryRanks,
            gearBonuses = gearBonuses,
        )
    }

    private fun recordReactionNames(names: List<String>) {
        if (names.isEmpty()) return
        var meltShatter = 0
        var electro = 0
        var spiritual = 0
        var echo = 0
        for (r in names) {
            when (r) {
                "MELT", "SHATTER" -> meltShatter += 1
                "SUPERCONDUCT", "OVERLOAD" -> electro += 1
                "PURIFY", "SOUL REND", "SHATTERED WILL", "BLIGHT", "STUN QUAKE" -> spiritual += 1
                "TIME ECHO", "EQUILIBRIUM" -> echo += 1
            }
        }
        activeDuelCombo = activeDuelCombo.copy(
            reactions = activeDuelCombo.reactions + names.size,
            meltShatter = activeDuelCombo.meltShatter + meltShatter,
            electroReactions = activeDuelCombo.electroReactions + electro,
            spiritualReactions = activeDuelCombo.spiritualReactions + spiritual,
            timeEchoes = activeDuelCombo.timeEchoes + echo,
        )
    }

    private fun formatComboSummary(delta: DuelStatsDelta): String {
        val parts = buildList {
            if (delta.reactions > 0) add("${delta.reactions} Reaction(s)")
            if (delta.aoeCasts > 0) add("${delta.aoeCasts} AOE")
            if (delta.buffedHits > 0) add("${delta.buffedHits} Combo Hit(s)")
            if (delta.crits > 0) add("${delta.crits} Crit(s)")
            val totalMastery = delta.totalMastery
            if (totalMastery > 0) add("+$totalMastery Mastery")
        }
        return if (parts.isEmpty()) "" else "Tracked: ${parts.joinToString(" • ")}"
    }

    // ---- SINGLE-PLAYER CAMPAIGN DUEL ----

    fun startCampaignStage(stageId: String) {
        stopOnlineRoomObserver()
        val stage = CampaignCatalog.findById(stageId)
        val profile = currentProfileOrDefault()
        val school = profile.parsedSchool

        activeDuelCombo = DuelStatsDelta()
        playerDeck = buildEnhancedDeck(profile)
        playerDrawPile.clear()
        playerDrawPile.addAll(playerDeck.shuffled())

        val initialHand = SpellEngine.refillHand(emptyList(), playerDrawPile, playerDeck)
        val player = buildPlayerCombatant(profile)

        val startingEnemyPowerPips = if (stage.stageNumber >= 3) 1 else 0
        val enemies = stage.enemies.mapIndexed { idx, spec ->
            CombatantState(
                id = "${stage.id}_enemy_$idx",
                name = spec.name,
                title = spec.title,
                school = spec.school,
                hp = spec.maxHp,
                maxHp = spec.maxHp,
                regularPips = 1,
                powerPips = startingEnemyPowerPips,
                damageScale = spec.damageScale,
                portraitRes = spec.portraitRes,
                deckIds = spec.deckIds,
            )
        }

        val entryMsg = if (enemies.size == 1) {
            "Stage ${stage.romanNumeral}: ${enemies.first().name} awaits! Your turn."
        } else {
            "Stage ${stage.romanNumeral}: ${enemies.size} foes enter the circle! Tap a foe to target."
        }

        _duelState.value = DuelUiState(
            mode = ActiveDuelMode.Campaign(stage),
            player = player,
            enemies = enemies,
            selectedTargetIndex = 0,
            hand = initialHand,
            drawPileCount = playerDrawPile.size,
            selectedCardIndex = null,
            round = 1,
            isPlayerTurn = true,
            isResolving = false,
            status = "active",
            lastBannerText = entryMsg,
            lastBannerSchool = stage.primarySchool.toSpellSchool(),
            lastBannerType = "SYSTEM",
            turnLog = listOf(
                TurnLogEntry(
                    round = 1,
                    text = "${stage.chapterTitle} • ${stage.archetype.label} (${stage.difficulty}).",
                    school = SpellSchool.ARCANE,
                    actionType = "SYSTEM",
                )
            ),
            outcomeRecorded = false,
            xpReward = stage.xpReward,
            shardReward = stage.shardReward,
            nextStageId = CampaignCatalog.nextStageAfter(stage.id)?.id,
            activePet = profile.equippedPet(),
            petCooldown = 0,
            equippedCardBackId = profile.equippedCardBack().id,
        )
    }

    // ---- DUNGEONS & TOWERS ----

    fun startTowerFloor(runId: String, floor: Int) {
        stopOnlineRoomObserver()
        val run = DungeonTowerCatalog.findById(runId)
        val clampedFloor = floor.coerceIn(1, run.maxFloors)
        val profile = currentProfileOrDefault()

        activeDuelCombo = DuelStatsDelta()
        playerDeck = buildEnhancedDeck(profile)
        playerDrawPile.clear()
        playerDrawPile.addAll(playerDeck.shuffled())

        val initialHand = SpellEngine.refillHand(emptyList(), playerDrawPile, playerDeck)
        val player = buildPlayerCombatant(profile)
        val enemies = DungeonTowerCatalog.generateFloorEnemies(run, clampedFloor)
        val isFirstClear = clampedFloor > profile.bestFloorFor(run.id)
        val shardReward = run.shardRewardFor(clampedFloor, isFirstClear)
        val xpReward = run.xpRewardFor(clampedFloor, isFirstClear)

        val entryMsg = if (enemies.size == 1) {
            "${run.name} • Floor $clampedFloor/${run.maxFloors}: ${enemies.first().name} awaits!"
        } else {
            "${run.name} • Floor $clampedFloor/${run.maxFloors}: ${enemies.size} foes stand guard!"
        }

        _duelState.value = DuelUiState(
            mode = ActiveDuelMode.Tower(run, clampedFloor),
            player = player,
            enemies = enemies,
            selectedTargetIndex = 0,
            hand = initialHand,
            drawPileCount = playerDrawPile.size,
            selectedCardIndex = null,
            round = 1,
            isPlayerTurn = true,
            isResolving = false,
            status = "active",
            lastBannerText = entryMsg,
            lastBannerSchool = run.schoolFocus.toSpellSchool(),
            lastBannerType = "SYSTEM",
            turnLog = listOf(
                TurnLogEntry(
                    round = 1,
                    text = "${run.kind.label}: ${run.name} — Floor $clampedFloor of ${run.maxFloors} (Scaling rewards: +$shardReward Shards).",
                    school = run.schoolFocus.toSpellSchool(),
                    actionType = "SYSTEM",
                )
            ),
            outcomeRecorded = false,
            xpReward = xpReward,
            shardReward = shardReward,
            nextTowerFloor = if (clampedFloor < run.maxFloors) clampedFloor + 1 else null,
            activePet = profile.equippedPet(),
            petCooldown = 0,
            equippedCardBackId = profile.equippedCardBack().id,
        )
    }

    // ---- WEEKLY RANKED TOURNAMENT ----

    fun startTournamentMatch(cup: WeeklyTournamentDef, roundIndex: Int) {
        stopOnlineRoomObserver()
        val clampedRound = roundIndex.coerceIn(0, 2)
        val opponent = cup.opponentForRound(clampedRound)
        val profile = currentProfileOrDefault()
        val tier = profile.tournamentTier

        activeDuelCombo = DuelStatsDelta()
        playerDeck = buildEnhancedDeck(profile)
        playerDrawPile.clear()
        playerDrawPile.addAll(playerDeck.shuffled())

        val initialHand = SpellEngine.refillHand(emptyList(), playerDrawPile, playerDeck)
        val player = buildPlayerCombatant(profile)
        val enemy = CombatantState(
            id = "tourney_${cup.weekId}_${clampedRound}_${opponent.id}",
            name = opponent.name,
            title = "${opponent.title} (#${opponent.seed})",
            school = opponent.school,
            hp = opponent.maxHp,
            maxHp = opponent.maxHp,
            regularPips = 1,
            powerPips = if (clampedRound >= 1) 1 else 0,
            damageScale = opponent.damageScale,
            portraitRes = opponent.portraitRes,
            deckIds = opponent.deckIds,
        )
        val roundLabel = cup.roundLabel(clampedRound)
        _duelState.value = DuelUiState(
            mode = ActiveDuelMode.Tournament(cup, clampedRound, opponent),
            player = player,
            enemies = listOf(enemy),
            selectedTargetIndex = 0,
            hand = initialHand,
            drawPileCount = playerDrawPile.size,
            selectedCardIndex = null,
            round = 1,
            isPlayerTurn = true,
            isResolving = false,
            status = "active",
            lastBannerText = "${cup.cupName} • $roundLabel vs ${opponent.name}!",
            lastBannerSchool = opponent.school.toSpellSchool(),
            lastBannerType = "SYSTEM",
            turnLog = listOf(
                TurnLogEntry(
                    round = 1,
                    text = "$roundLabel (${cup.weekId}) • ${opponent.name} (${opponent.rating} Rating) enters the circle!",
                    school = opponent.school.toSpellSchool(),
                    actionType = "SYSTEM",
                )
            ),
            outcomeRecorded = false,
            xpReward = cup.matchXpReward(clampedRound),
            shardReward = cup.matchShardReward(clampedRound, tier),
            activePet = profile.equippedPet(),
            petCooldown = 0,
            equippedCardBackId = profile.equippedCardBack().id,
        )
    }

    fun claimTournamentReward(cup: WeeklyTournamentDef, reward: TournamentRewardDef) {
        val profile = (profileState.value as? UiState.Success)?.data ?: return
        viewModelScope.launch {
            _busy.value = true
            repository.claimTournamentReward(currentUserId, profile, cup, reward)
                .onSuccess {
                    val backName = CardBackCatalog.findById(reward.cardBackId).name
                    _feedbackMessage.value = "Claimed ${reward.title}! Unlocked $backName card back."
                }
                .onFailure { _feedbackMessage.value = it.localizedMessage ?: "Could not claim reward." }
            _busy.value = false
        }
    }

    fun resetTournamentBracket(cup: WeeklyTournamentDef) {
        val profile = (profileState.value as? UiState.Success)?.data ?: return
        viewModelScope.launch {
            _busy.value = true
            repository.resetTournamentBracket(currentUserId, profile, cup)
                .onSuccess { _feedbackMessage.value = "Fresh bracket ready for ${cup.cupName}!" }
                .onFailure { _feedbackMessage.value = it.localizedMessage ?: "Could not reset bracket." }
            _busy.value = false
        }
    }

    fun equipCardBack(cardBackId: String) {
        val profile = (profileState.value as? UiState.Success)?.data ?: return
        viewModelScope.launch {
            _busy.value = true
            repository.equipCardBack(currentUserId, profile, cardBackId)
                .onSuccess {
                    val name = CardBackCatalog.findById(cardBackId).name
                    _feedbackMessage.value = "Equipped $name card back!"
                }
                .onFailure { _feedbackMessage.value = it.localizedMessage ?: "Could not equip card back." }
            _busy.value = false
        }
    }

    fun selectCard(index: Int) {
        _duelState.update { state ->
            if (!state.isPlayerTurn || state.isResolving || state.status != "active") return@update state
            val next = if (state.selectedCardIndex == index) null else index
            state.copy(selectedCardIndex = next)
        }
    }

    fun selectTarget(index: Int) {
        _duelState.update { state ->
            if (state.status != "active") return@update state
            val target = state.enemies.getOrNull(index) ?: return@update state
            if (!target.isAlive) return@update state
            state.copy(selectedTargetIndex = index)
        }
    }

    fun discardSelectedCard() {
        val state = _duelState.value
        val idx = state.selectedCardIndex ?: return
        if (!state.isPlayerTurn || state.isResolving || state.status != "active") return
        val card = state.hand.getOrNull(idx) ?: return

        val remaining = state.hand.toMutableList().apply { removeAt(idx) }
        val refilled = SpellEngine.refillHand(remaining, playerDrawPile, playerDeck)
        _duelState.update {
            it.copy(
                hand = refilled,
                drawPileCount = playerDrawPile.size,
                selectedCardIndex = null,
                lastBannerText = "Discarded ${card.name} and drew a fresh spell.",
                lastBannerSchool = card.school,
                lastBannerType = "SYSTEM",
            )
        }
    }

    fun castSelectedSpell() {
        val state = _duelState.value
        val idx = state.selectedCardIndex ?: return
        if (!state.isPlayerTurn || state.isResolving || state.status != "active") return
        val card = state.hand.getOrNull(idx) ?: return
        if (!SpellEngine.canAfford(state.player.school, state.player.regularPips, state.player.powerPips, card)) {
            _feedbackMessage.value = "Not enough pips for ${card.name}."
            return
        }

        when (val mode = state.mode) {
            is ActiveDuelMode.Campaign -> executePvETurn(mode, mode.stage.archetype, card, idx)
            is ActiveDuelMode.Tower -> executePvETurn(mode, mode.run.archetype, card, idx)
            is ActiveDuelMode.Tournament -> executePvETurn(mode, com.example.game.BossArchetype.BALANCE_TACTICIAN, card, idx)
            is ActiveDuelMode.Online -> executeOnlineTurn(card, idx, passOnly = false)
            ActiveDuelMode.None -> Unit
        }
    }

    fun passTurn() {
        val state = _duelState.value
        if (!state.isPlayerTurn || state.isResolving || state.status != "active") return
        when (val mode = state.mode) {
            is ActiveDuelMode.Campaign -> executePvETurn(mode, mode.stage.archetype, null, null)
            is ActiveDuelMode.Tower -> executePvETurn(mode, mode.run.archetype, null, null)
            is ActiveDuelMode.Tournament -> executePvETurn(mode, com.example.game.BossArchetype.BALANCE_TACTICIAN, null, null)
            is ActiveDuelMode.Online -> executeOnlineTurn(null, null, passOnly = true)
            ActiveDuelMode.None -> Unit
        }
    }

    fun invokePetAbility() {
        val state = _duelState.value
        val pet = state.activePet ?: return
        if (!state.isPlayerTurn || state.isResolving || state.status != "active") return
        if (state.petUsedThisTurn) {
            _feedbackMessage.value = "${pet.name} already acted this turn! Cast a deck spell or +1 Pip."
            return
        }
        if (state.petCooldown > 0) {
            _feedbackMessage.value = "${pet.name} is recharging (${state.petCooldown} rd)."
            return
        }
        if (!SpellEngine.canAffordPetAbility(state.player, pet)) {
            _feedbackMessage.value = "Need ${pet.activeAbility.pipCost} of your pips for ${pet.activeAbility.name}."
            return
        }
        val petSpell = pet.activeAbility.toBattleSpell()
        when (val mode = state.mode) {
            is ActiveDuelMode.Campaign -> executePvEPetBonusAction(mode, pet, petSpell)
            is ActiveDuelMode.Tower -> executePvEPetBonusAction(mode, pet, petSpell)
            is ActiveDuelMode.Tournament -> executePvEPetBonusAction(mode, pet, petSpell)
            is ActiveDuelMode.Online -> executeOnlinePetBonusAction(pet, petSpell)
            ActiveDuelMode.None -> Unit
        }
    }

    /**
     * Resolves the equipped Pet's spell using the player's own pips as a bonus action
     * WITHOUT ending the player's turn so they can still cast a deck spell in the same turn.
     */
    private fun executePvEPetBonusAction(
        mode: ActiveDuelMode,
        pet: PetDef,
        petSpell: SpellCard,
    ) {
        val startState = _duelState.value
        val preservedSelectedCard = startState.selectedCardIndex
        _duelState.update { it.copy(isResolving = true) }

        viewModelScope.launch {
            var player = startState.player
            val enemies = startState.enemies.toMutableList()
            var targetIdx = startState.selectedTargetIndex.takeIf { enemies.getOrNull(it)?.isAlive == true }
                ?: enemies.indexOfFirst { it.isAlive }.coerceAtLeast(0)
            val log = startState.turnLog.toMutableList()

            val bannerText: String
            val bannerSchool: SpellSchool
            val bannerType: String
            val burst: SpellCastBurst?

            if (petSpell.isAoe) {
                val res = SpellEngine.resolveAoeSpell(player, enemies, petSpell)
                player = res.caster
                res.targets.forEachIndexed { idx, foe -> enemies[idx] = foe }
                bannerText = res.actionText
                bannerSchool = res.school
                bannerType = res.actionType
                burst = if (!res.fizzled) {
                    val pts = SchoolMasteryCatalog.masteryPointsForCast(petSpell, res.reactionsTriggered.isNotEmpty())
                    activeDuelCombo = activeDuelCombo
                        .copy(
                            aoeCasts = activeDuelCombo.aoeCasts + 1,
                            crits = activeDuelCombo.crits + if (res.anyCrit) 1 else 0,
                            buffedHits = activeDuelCombo.buffedHits + if (res.anyBuffedHit) 1 else 0,
                        )
                        .addMastery(petSpell.school, pts)
                    recordReactionNames(res.reactionsTriggered)
                    nextBurst(
                        school = res.school,
                        spellName = petSpell.name,
                        tier = 2,
                        reactionName = res.reactionsTriggered.firstOrNull(),
                        isAoe = true,
                    )
                } else null
            } else {
                val target = enemies[targetIdx]
                val res = SpellEngine.resolveSpell(player, target, petSpell)
                player = res.caster
                enemies[targetIdx] = res.target
                var note = res.actionText
                if (res.splashDamage > 0) {
                    var splashedCount = 0
                    for (i in enemies.indices) {
                        if (i != targetIdx && enemies[i].isAlive) {
                            val nextHp = (enemies[i].hp - res.splashDamage).coerceAtLeast(0)
                            enemies[i] = enemies[i].copy(hp = nextHp)
                            splashedCount += 1
                        }
                    }
                    if (splashedCount > 0) {
                        note += " • Splash ${res.splashDamage} DMG to $splashedCount!"
                    }
                }
                burst = if (!res.fizzled) {
                    val pts = SchoolMasteryCatalog.masteryPointsForCast(petSpell, res.reactionName != null)
                    activeDuelCombo = activeDuelCombo
                        .copy(
                            crits = activeDuelCombo.crits + if (res.critical) 1 else 0,
                            buffedHits = activeDuelCombo.buffedHits + if (res.hadBuffMultiplier) 1 else 0,
                            heals = activeDuelCombo.heals + if (res.actionType == "HEAL") 1 else 0,
                        )
                        .addMastery(petSpell.school, pts)
                    res.reactionName?.let { recordReactionNames(listOf(it)) }
                    nextBurst(
                        school = res.school,
                        spellName = petSpell.name,
                        tier = 2,
                        reactionName = res.reactionName,
                        isAoe = false,
                    )
                } else null
                bannerText = note
                bannerSchool = res.school
                bannerType = res.actionType
            }

            if (enemies.getOrNull(targetIdx)?.isAlive != true) {
                targetIdx = enemies.indexOfFirst { it.isAlive }.coerceAtLeast(0)
            }

            val allDefeated = enemies.none { it.isAlive }
            val taggedBanner = if (allDefeated) {
                "[PET] $bannerText"
            } else {
                "[PET] $bannerText • Still your turn!"
            }

            log.add(0, TurnLogEntry(startState.round, "[PET] $bannerText", bannerSchool, bannerType))
            _duelState.update {
                it.copy(
                    player = player,
                    enemies = enemies.toList(),
                    selectedTargetIndex = targetIdx,
                    selectedCardIndex = preservedSelectedCard?.takeIf { idx -> idx in it.hand.indices },
                    isPlayerTurn = !allDefeated,
                    isResolving = false,
                    lastBannerText = taggedBanner,
                    lastBannerSchool = bannerSchool,
                    lastBannerType = bannerType,
                    turnLog = log.take(24),
                    activeBurst = burst,
                    petCooldown = pet.activeAbility.cooldownRounds,
                    petUsedThisTurn = true,
                    lastSummonSpriteAsset = pet.animatedGifAsset,
                )
            }

            if (allDefeated) {
                delay(450L)
                finishPvEDuel(won = true, mode = mode)
            }
        }
    }

    private fun executePvETurn(
        mode: ActiveDuelMode,
        archetype: com.example.game.BossArchetype,
        card: SpellCard?,
        cardIndex: Int?,
        isPetAssist: Boolean = false,
        petSpriteAsset: String? = null,
        petCooldownAfter: Int? = null,
    ) {
        val startState = _duelState.value
        _duelState.update { it.copy(isResolving = true, isPlayerTurn = false, selectedCardIndex = null) }

        viewModelScope.launch {
            var player = startState.player
            var enemies = startState.enemies.toMutableList()
            var targetIdx = startState.selectedTargetIndex.takeIf { enemies.getOrNull(it)?.isAlive == true }
                ?: enemies.indexOfFirst { it.isAlive }.coerceAtLeast(0)
            var hand = startState.hand
            val log = startState.turnLog.toMutableList()

            var nextPetCooldown = startState.petCooldown
            var summonAsset: String? = petSpriteAsset
            if (isPetAssist && petCooldownAfter != null) {
                nextPetCooldown = petCooldownAfter
            }

            if (card != null && (cardIndex != null || isPetAssist)) {
                val fizzled: Boolean
                val bannerText: String
                val bannerSchool: SpellSchool
                val bannerType: String
                val burst: SpellCastBurst?

                if (card.isAoe) {
                    val res = SpellEngine.resolveAoeSpell(player, enemies, card)
                    player = res.caster
                    enemies = res.targets.toMutableList()
                    fizzled = res.fizzled
                    bannerText = res.actionText
                    bannerSchool = res.school
                    bannerType = res.actionType
                    burst = if (!fizzled) {
                        val pts = SchoolMasteryCatalog.masteryPointsForCast(card, res.reactionsTriggered.isNotEmpty())
                        activeDuelCombo = activeDuelCombo
                            .copy(
                                aoeCasts = activeDuelCombo.aoeCasts + 1,
                                crits = activeDuelCombo.crits + if (res.anyCrit) 1 else 0,
                                buffedHits = activeDuelCombo.buffedHits + if (res.anyBuffedHit) 1 else 0,
                            )
                            .addMastery(card.school, pts)
                        recordReactionNames(res.reactionsTriggered)
                        nextBurst(
                            school = res.school,
                            spellName = card.name,
                            tier = 2,
                            reactionName = res.reactionsTriggered.firstOrNull(),
                            isAoe = true,
                        )
                    } else null
                } else {
                    val target = enemies[targetIdx]
                    val res = SpellEngine.resolveSpell(player, target, card)
                    player = res.caster
                    enemies[targetIdx] = res.target
                    fizzled = res.fizzled
                    var note = res.actionText
                    if (res.splashDamage > 0) {
                        var splashedCount = 0
                        for (i in enemies.indices) {
                            if (i != targetIdx && enemies[i].isAlive) {
                                val nextHp = (enemies[i].hp - res.splashDamage).coerceAtLeast(0)
                                enemies[i] = enemies[i].copy(hp = nextHp)
                                splashedCount += 1
                            }
                        }
                        if (splashedCount > 0) {
                            note += " • Splash ${res.splashDamage} DMG to $splashedCount!"
                        }
                    }
                    burst = if (!fizzled) {
                        val pts = SchoolMasteryCatalog.masteryPointsForCast(card, res.reactionName != null)
                        activeDuelCombo = activeDuelCombo
                            .copy(
                                crits = activeDuelCombo.crits + if (res.critical) 1 else 0,
                                buffedHits = activeDuelCombo.buffedHits + if (res.hadBuffMultiplier) 1 else 0,
                                heals = activeDuelCombo.heals + if (res.actionType == "HEAL") 1 else 0,
                            )
                            .addMastery(card.school, pts)
                        res.reactionName?.let { recordReactionNames(listOf(it)) }
                        val isHighTier = card.pipCost >= 3 || res.critical || res.reactionName != null
                        nextBurst(
                            school = res.school,
                            spellName = card.name,
                            tier = if (isHighTier) 2 else 1,
                            reactionName = res.reactionName,
                            isAoe = false,
                        )
                    } else null
                    bannerText = note
                    bannerSchool = res.school
                    bannerType = res.actionType
                }

                if (!fizzled && cardIndex != null) {
                    val removed = hand.toMutableList().apply { removeAt(cardIndex) }
                    hand = SpellEngine.refillHand(removed, playerDrawPile, playerDeck)
                }

                if (enemies.getOrNull(targetIdx)?.isAlive != true) {
                    targetIdx = enemies.indexOfFirst { it.isAlive }.coerceAtLeast(0)
                }

                val taggedBanner = if (isPetAssist) "[PET] $bannerText" else bannerText
                val resolvedSprite = summonAsset ?: com.example.game.CustomArtRegistry.spriteForSpell(card)?.first

                log.add(0, TurnLogEntry(startState.round, taggedBanner, bannerSchool, bannerType))
                _duelState.update {
                    it.copy(
                        player = player,
                        enemies = enemies.toList(),
                        selectedTargetIndex = targetIdx,
                        hand = hand,
                        drawPileCount = playerDrawPile.size,
                        lastBannerText = taggedBanner,
                        lastBannerSchool = bannerSchool,
                        lastBannerType = bannerType,
                        turnLog = log.take(24),
                        activeBurst = burst,
                        petCooldown = nextPetCooldown,
                        lastSummonSpriteAsset = resolvedSprite,
                    )
                }
            } else {
                val beforeTotal = player.totalPips
                player = SpellEngine.grantBonusPip(player, 1)
                val gained = player.totalPips - beforeTotal
                val msg = if (gained > 0) {
                    "${player.name} focused and gained +$gained bonus Pip!"
                } else {
                    "${player.name} passed at max pips."
                }
                log.add(0, TurnLogEntry(startState.round, msg, player.school.toSpellSchool(), "PASS"))
                _duelState.update {
                    it.copy(
                        player = player,
                        lastBannerText = msg,
                        lastBannerSchool = player.school.toSpellSchool(),
                        lastBannerType = "PASS",
                        turnLog = log.take(24),
                    )
                }
            }

            if (enemies.none { it.isAlive }) {
                finishPvEDuel(won = true, mode = mode)
                return@launch
            }

            delay(750L)

            for (i in enemies.indices) {
                if (!enemies[i].isAlive) continue

                var enemy = enemies[i]
                val (tickedEnemy, tickNotes) = SpellEngine.tickOverTimeEffects(enemy)
                enemy = tickedEnemy
                enemies[i] = enemy
                if (tickNotes.isNotEmpty()) {
                    val note = tickNotes.joinToString(" • ")
                    log.add(0, TurnLogEntry(startState.round, note, enemy.school.toSpellSchool(), "DAMAGE"))
                    _duelState.update {
                        it.copy(
                            enemies = enemies.toList(),
                            lastBannerText = note,
                            lastBannerSchool = enemy.school.toSpellSchool(),
                            lastBannerType = "DAMAGE",
                            turnLog = log.take(24),
                        )
                    }
                    delay(450L)
                }

                if (!enemy.isAlive) {
                    if (enemies.none { it.isAlive }) {
                        finishPvEDuel(won = true, mode = mode)
                        return@launch
                    }
                    continue
                }

                val enemyDeck = enemy.deckIds.mapNotNull(SpellCatalog::findById)
                val aiSpell = SpellEngine.chooseAiSpell(enemy, player, archetype, enemyDeck)
                if (aiSpell != null) {
                    val aiRes = SpellEngine.resolveSpell(enemy, player, aiSpell)
                    enemy = aiRes.caster
                    player = aiRes.target
                    enemies[i] = enemy
                    log.add(0, TurnLogEntry(startState.round, aiRes.actionText, aiRes.school, aiRes.actionType))
                    val aiBurst = if (!aiRes.fizzled && (aiSpell.pipCost >= 3 || aiSpell.isAoe || aiRes.critical || aiRes.reactionName != null)) {
                        nextBurst(
                            school = aiRes.school,
                            spellName = aiSpell.name,
                            tier = 2,
                            reactionName = aiRes.reactionName,
                            isAoe = aiSpell.isAoe,
                        )
                    } else null
                    _duelState.update {
                        it.copy(
                            player = player,
                            enemies = enemies.toList(),
                            lastBannerText = aiRes.actionText,
                            lastBannerSchool = aiRes.school,
                            lastBannerType = aiRes.actionType,
                            turnLog = log.take(24),
                            activeBurst = aiBurst ?: it.activeBurst,
                        )
                    }
                } else {
                    val msg = "${enemy.name} channeled pips."
                    log.add(0, TurnLogEntry(startState.round, msg, enemy.school.toSpellSchool(), "PASS"))
                    _duelState.update {
                        it.copy(
                            lastBannerText = msg,
                            lastBannerSchool = enemy.school.toSpellSchool(),
                            lastBannerType = "PASS",
                            turnLog = log.take(24),
                        )
                    }
                }

                if (player.hp <= 0) {
                    finishPvEDuel(won = false, mode = mode)
                    return@launch
                }

                delay(600L)
            }

            val nextRound = startState.round + 1
            val (tickedPlayer, playerTickNotes) = SpellEngine.tickOverTimeEffects(player)
            player = SpellEngine.grantRoundPip(tickedPlayer)
            enemies = enemies.map { foe ->
                if (foe.isAlive) SpellEngine.grantRoundPip(foe) else foe
            }.toMutableList()

            if (enemies.getOrNull(targetIdx)?.isAlive != true) {
                targetIdx = enemies.indexOfFirst { it.isAlive }.coerceAtLeast(0)
            }

            val roundMsg = if (playerTickNotes.isNotEmpty()) {
                "Round $nextRound • ${playerTickNotes.joinToString(" • ")}"
            } else {
                "Round $nextRound — +1 Pip channeled!"
            }

            if (player.hp <= 0) {
                _duelState.update { it.copy(player = player, enemies = enemies.toList()) }
                finishPvEDuel(won = false, mode = mode)
                return@launch
            }

            _duelState.update {
                it.copy(
                    player = player,
                    enemies = enemies.toList(),
                    selectedTargetIndex = targetIdx,
                    round = nextRound,
                    isPlayerTurn = true,
                    isResolving = false,
                    lastBannerText = roundMsg,
                    lastBannerSchool = SpellSchool.ARCANE,
                    lastBannerType = "SYSTEM",
                    petCooldown = if (isPetAssist || startState.petUsedThisTurn) {
                        nextPetCooldown
                    } else {
                        (it.petCooldown - 1).coerceAtLeast(0)
                    },
                    petUsedThisTurn = false,
                    lastSummonSpriteAsset = null,
                )
            }
        }
    }

    private fun finishPvEDuel(won: Boolean, mode: ActiveDuelMode) {
        when (mode) {
            is ActiveDuelMode.Campaign -> finishCampaignDuel(won, mode.stage)
            is ActiveDuelMode.Tower -> finishTowerFloor(won, mode.run, mode.floor)
            is ActiveDuelMode.Tournament -> finishTournamentDuel(won, mode.cup, mode.roundIndex, mode.opponent)
            else -> Unit
        }
    }

    private fun finishTournamentDuel(
        won: Boolean,
        cup: WeeklyTournamentDef,
        roundIndex: Int,
        opponent: TournamentContestant,
    ) {
        val profile = currentProfileOrDefault()
        val tier = profile.tournamentTier
        val xp = if (won) cup.matchXpReward(roundIndex) else 25
        val shards = if (won) cup.matchShardReward(roundIndex, tier) else 20
        val ratingDelta = if (won) cup.ratingGainFor(roundIndex) else -cup.ratingLossFor(roundIndex)
        val finalCombo = activeDuelCombo
            .copy(wins = if (won) 1 else 0)
            .let { if (won) it.addMastery(profile.parsedSchool.toSpellSchool(), 4 + roundIndex) else it }
        val nextRound = if (won && roundIndex < 2) roundIndex + 1 else null
        val champCardBack = CardBackCatalog.findById(cup.championCardBackId).name
        val label = when {
            won && roundIndex >= 2 -> "Champion of ${cup.cupName}! +1 Crown & $champCardBack unlocked!"
            won -> "Defeated ${opponent.name}! Advanced to ${cup.roundLabel(roundIndex + 1)}."
            else -> "Eliminated by ${opponent.name} in ${cup.roundLabel(roundIndex)}. Re-enter anytime!"
        }
        _duelState.update {
            it.copy(
                isPlayerTurn = false,
                isResolving = false,
                status = if (won) "victory" else "defeat",
                winnerLabel = label,
                xpReward = xp,
                shardReward = shards,
                comboSummary = formatComboSummary(finalCombo),
                nextStageId = null,
                nextTowerFloor = null,
                droppedGearName = if (won && roundIndex >= 2) "Card Back: $champCardBack" else null,
                tournamentRatingDelta = ratingDelta,
                nextTournamentRound = nextRound,
                outcomeRecorded = true,
            )
        }
        viewModelScope.launch {
            repository.recordTournamentMatchOutcome(
                userId = currentUserId,
                profile = profile,
                cup = cup,
                roundIndex = roundIndex,
                won = won,
                xpEarned = xp.toLong(),
                shardsEarned = shards.toLong(),
                ratingDelta = ratingDelta.toLong(),
                comboDelta = finalCombo,
            )
        }
    }

    private fun finishTowerFloor(won: Boolean, run: TowerRunDef, floor: Int) {
        val profile = currentProfileOrDefault()
        val isFirstClear = floor > profile.bestFloorFor(run.id)
        val xp = if (won) run.xpRewardFor(floor, isFirstClear) else 18
        val shards = if (won) run.shardRewardFor(floor, isFirstClear) else 18

        val candidateDropId = if (won) {
            when {
                floor == run.milestoneFloor -> run.milestoneGearId
                else -> DungeonTowerCatalog.bonusMidMilestoneGearId(run, floor)
            }
        } else null
        val droppedItem = candidateDropId?.let { id ->
            if (id !in profile.ownedGearIds) GearCatalog.findById(id) else null
        }

        val finalCombo = activeDuelCombo
            .copy(wins = if (won) 1 else 0)
            .let { if (won) it.addMastery(profile.parsedSchool.toSpellSchool(), 3 + floor / 3) else it }

        val nextFloor = if (won && floor < run.maxFloors) floor + 1 else null
        val label = if (won) {
            when {
                nextFloor != null -> "Cleared Floor $floor of ${run.name}! Floor $nextFloor awaits."
                else -> "Conquered all ${run.maxFloors} floors of ${run.name}!"
            }
        } else {
            "Fell on Floor $floor of ${run.name}. Upgrade gear or retry!"
        }

        _duelState.update {
            it.copy(
                isPlayerTurn = false,
                isResolving = false,
                status = if (won) "victory" else "defeat",
                winnerLabel = label,
                xpReward = xp,
                shardReward = shards,
                comboSummary = formatComboSummary(finalCombo),
                nextStageId = null,
                nextTowerFloor = nextFloor,
                droppedGearName = droppedItem?.name,
                outcomeRecorded = true,
            )
        }
        viewModelScope.launch {
            repository.recordTowerFloorOutcome(
                userId = currentUserId,
                profile = profile,
                run = run,
                floor = floor,
                won = won,
                xpEarned = xp.toLong(),
                shardsEarned = shards.toLong(),
                comboDelta = finalCombo,
                droppedGearId = droppedItem?.id,
            )
        }
    }

    private fun finishCampaignDuel(won: Boolean, stage: CampaignStage) {
        val xp = if (won) stage.xpReward else 15
        val shards = if (won) stage.shardReward else 15
        val profile = currentProfileOrDefault()
        val finalCombo = activeDuelCombo
            .copy(wins = if (won) 1 else 0)
            .let { if (won) it.addMastery(profile.parsedSchool.toSpellSchool(), 3) else it }
        val nextStage = CampaignCatalog.nextStageAfter(stage.id)
        _duelState.update {
            it.copy(
                isPlayerTurn = false,
                isResolving = false,
                status = if (won) "victory" else "defeat",
                winnerLabel = if (won) {
                    if (nextStage != null) {
                        "Cleared ${stage.chapterTitle}! Stage ${nextStage.romanNumeral} unlocked."
                    } else {
                        "You conquered the Convergence Spire!"
                    }
                } else {
                    "${stage.bossName} held ${stage.chapterTitle}."
                },
                xpReward = xp,
                shardReward = shards,
                comboSummary = formatComboSummary(finalCombo),
                nextStageId = if (won) nextStage?.id else null,
                nextTowerFloor = null,
                droppedGearName = null,
                outcomeRecorded = true,
            )
        }
        viewModelScope.launch {
            repository.recordDuelOutcomeAndProgress(
                userId = currentUserId,
                profile = profile,
                won = won,
                campaignStageNumber = stage.stageNumber,
                xpEarned = xp.toLong(),
                shardsEarned = shards.toLong(),
                comboDelta = finalCombo,
            )
        }
    }

    // ---- ONLINE FRIENDS MULTIPLAYER ----

    fun createFriendRoom(onCreated: (String) -> Unit) {
        viewModelScope.launch {
            _busy.value = true
            val profile = currentProfileOrDefault()
            repository.createRoom(profile)
                .onSuccess { code ->
                    enterOnlineRoom(code)
                    onCreated(code)
                }
                .onFailure { _feedbackMessage.value = it.localizedMessage ?: "Failed to create room." }
            _busy.value = false
        }
    }

    fun joinFriendRoom(code: String, onJoined: (String) -> Unit) {
        viewModelScope.launch {
            _busy.value = true
            val profile = currentProfileOrDefault()
            repository.joinRoom(code, profile)
                .onSuccess { cleanCode ->
                    enterOnlineRoom(cleanCode)
                    onJoined(cleanCode)
                }
                .onFailure { _feedbackMessage.value = it.localizedMessage ?: "Could not join room." }
            _busy.value = false
        }
    }

    fun enterOnlineRoom(roomCode: String) {
        stopOnlineRoomObserver()
        val profile = currentProfileOrDefault()
        activeDuelCombo = DuelStatsDelta()
        playerDeck = buildEnhancedDeck(profile)
        playerDrawPile.clear()
        playerDrawPile.addAll(playerDeck.shuffled())
        lastObservedRound = 0
        skipNextOnlineCooldownTick = false

        val initialHand = SpellEngine.refillHand(emptyList(), playerDrawPile, playerDeck)
        _duelState.value = DuelUiState(
            mode = ActiveDuelMode.Online(roomCode),
            hand = initialHand,
            drawPileCount = playerDrawPile.size,
            status = "waiting",
            isPlayerTurn = false,
            lastBannerText = "Connecting to room $roomCode...",
            xpReward = 110,
            shardReward = 75,
            activePet = profile.equippedPet(),
            petCooldown = 0,
            petUsedThisTurn = false,
            equippedCardBackId = profile.equippedCardBack().id,
        )

        onlineRoomJob = viewModelScope.launch {
            repository.observeRoom(roomCode)
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    _feedbackMessage.value = firestoreError?.message ?: error.message ?: "Room disconnected."
                }
                .collect { room ->
                    if (room == null) {
                        _feedbackMessage.value = "Duel room was closed."
                        leaveDuelScreen()
                        return@collect
                    }
                    syncOnlineRoom(room)
                }
        }
    }

    private fun syncOnlineRoom(room: DuelRoom) {
        val amHost = room.hostUid == currentUserId
        val myProfile = currentProfileOrDefault()
        val myMasteryRanks = myProfile.schoolMasteryRanks
        val myGearBonuses = myProfile.totalGearBonuses() + myProfile.petAsGearBonuses()
        val hostState = CombatantState(
            id = room.hostUid.ifBlank { "host" },
            name = room.hostName.ifBlank { "Host" },
            school = School.fromName(room.hostSchool),
            hp = room.hostHp.toInt(),
            maxHp = room.hostMaxHp.toInt().coerceAtLeast(100),
            regularPips = room.hostPips.toInt(),
            powerPips = room.hostPowerPips.toInt(),
            effects = HangingEffect.decodeAll(room.hostEffects),
            masteryRanks = if (amHost) myMasteryRanks else emptyMap(),
            gearBonuses = if (amHost) myGearBonuses else com.example.game.GearBonuses(),
        )
        val guestState = CombatantState(
            id = room.guestUid.ifBlank { "guest" },
            name = room.guestName.ifBlank { "Waiting..." },
            school = School.fromName(room.guestSchool.ifBlank { School.CRYOMANCY.name }),
            hp = room.guestHp.toInt(),
            maxHp = room.guestMaxHp.toInt().coerceAtLeast(100),
            regularPips = room.guestPips.toInt(),
            powerPips = room.guestPowerPips.toInt(),
            effects = HangingEffect.decodeAll(room.guestEffects),
            masteryRanks = if (!amHost) myMasteryRanks else emptyMap(),
            gearBonuses = if (!amHost) myGearBonuses else com.example.game.GearBonuses(),
        )

        val me = if (amHost) hostState else guestState
        val opp = if (amHost) guestState else hostState
        val isMyTurn = room.status == "active" && room.turnUid == currentUserId

        val uiStatus = when (room.status) {
            "waiting" -> "waiting"
            "finished" -> if (room.winnerUid == currentUserId) "victory" else "defeat"
            else -> "active"
        }

        val currentLog = _duelState.value.turnLog.toMutableList()
        if (room.lastActionText.isNotBlank() &&
            (currentLog.firstOrNull()?.text != room.lastActionText || room.round.toInt() != lastObservedRound)
        ) {
            currentLog.add(
                0,
                TurnLogEntry(
                    round = room.round.toInt(),
                    text = room.lastActionText,
                    school = SpellSchool.fromName(room.lastActionSchool),
                    actionType = room.lastActionType,
                ),
            )
        }
        val roundAdvanced = room.round.toInt() > lastObservedRound && lastObservedRound > 0
        lastObservedRound = room.round.toInt()

        val alreadyRecorded = _duelState.value.outcomeRecorded
        val xp = if (uiStatus == "victory") 110 else 25
        val shards = if (uiStatus == "victory") 75 else 20
        val mySchool = currentProfileOrDefault().parsedSchool.toSpellSchool()
        val finalCombo = activeDuelCombo
            .copy(wins = if (uiStatus == "victory") 1 else 0)
            .let { if (uiStatus == "victory") it.addMastery(mySchool, 3) else it }
        if (uiStatus == "victory" || uiStatus == "defeat") {
            if (!alreadyRecorded && room.winnerUid.isNotBlank()) {
                val profile = currentProfileOrDefault()
                viewModelScope.launch {
                    repository.recordDuelOutcomeAndProgress(
                        userId = currentUserId,
                        profile = profile,
                        won = uiStatus == "victory",
                        campaignStageNumber = null,
                        xpEarned = xp.toLong(),
                        shardsEarned = shards.toLong(),
                        comboDelta = finalCombo,
                    )
                }
            }
        }

        _duelState.update { prev ->
            val turnJustStarted = isMyTurn && !prev.isPlayerTurn
            val nextPetCd = if (roundAdvanced) {
                if (skipNextOnlineCooldownTick) {
                    skipNextOnlineCooldownTick = false
                    prev.petCooldown
                } else {
                    (prev.petCooldown - 1).coerceAtLeast(0)
                }
            } else {
                prev.petCooldown
            }
            val nextPetUsedThisTurn = when {
                roundAdvanced -> false
                turnJustStarted -> false
                !isMyTurn -> false
                else -> prev.petUsedThisTurn
            }
            prev.copy(
                room = room,
                player = me,
                enemies = listOf(opp),
                selectedTargetIndex = 0,
                round = room.round.toInt(),
                isPlayerTurn = isMyTurn,
                isResolving = false,
                status = uiStatus,
                winnerLabel = when {
                    room.winnerUid.isBlank() -> "Room closed."
                    room.winnerUid == currentUserId -> "Victory in Room ${room.roomCode}!"
                    else -> "${opp.name} won the duel."
                },
                lastBannerText = room.lastActionText,
                lastBannerSchool = SpellSchool.fromName(room.lastActionSchool),
                lastBannerType = room.lastActionType,
                turnLog = currentLog.take(24),
                outcomeRecorded = alreadyRecorded || (room.status == "finished" && room.winnerUid.isNotBlank()),
                xpReward = xp,
                shardReward = shards,
                comboSummary = formatComboSummary(finalCombo),
                nextStageId = null,
                petCooldown = nextPetCd,
                petUsedThisTurn = nextPetUsedThisTurn,
                activePet = myProfile.equippedPet(),
            )
        }
    }

    /**
     * Resolves an online Pet spell using the active player's pips and keeps turnUid on the
     * current player unless the opponent is defeated, allowing a deck spell cast in the same turn.
     */
    private fun executeOnlinePetBonusAction(
        pet: PetDef,
        petSpell: SpellCard,
    ) {
        val state = _duelState.value
        val room = state.room ?: return
        val amHost = room.hostUid == currentUserId
        val oppUid = if (amHost) room.guestUid else room.hostUid
        if (oppUid.isBlank()) return

        val preservedSelectedCard = state.selectedCardIndex
        _duelState.update { it.copy(isResolving = true) }

        viewModelScope.launch {
            var me = state.player
            var opp = state.opponent
            val res = SpellEngine.resolveSpell(me, opp, petSpell)
            me = res.caster
            opp = res.target

            val finishNow = opp.hp <= 0
            val actionText = buildString {
                append("[PET] ")
                append(res.actionText)
                if (!finishNow) append(" • Turn continues!")
            }

            if (!res.fizzled) {
                val pts = SchoolMasteryCatalog.masteryPointsForCast(petSpell, res.reactionName != null)
                activeDuelCombo = activeDuelCombo
                    .copy(
                        aoeCasts = activeDuelCombo.aoeCasts + if (petSpell.isAoe) 1 else 0,
                        crits = activeDuelCombo.crits + if (res.critical) 1 else 0,
                        buffedHits = activeDuelCombo.buffedHits + if (res.hadBuffMultiplier) 1 else 0,
                        heals = activeDuelCombo.heals + if (res.actionType == "HEAL") 1 else 0,
                    )
                    .addMastery(petSpell.school, pts)
                res.reactionName?.let { recordReactionNames(listOf(it)) }
                val onlineBurst = nextBurst(
                    school = res.school,
                    spellName = petSpell.name,
                    tier = 2,
                    reactionName = res.reactionName,
                    isAoe = petSpell.isAoe,
                )
                skipNextOnlineCooldownTick = !finishNow
                _duelState.update {
                    it.copy(
                        player = me,
                        enemies = listOf(opp),
                        selectedCardIndex = preservedSelectedCard?.takeIf { idx -> idx in it.hand.indices },
                        isPlayerTurn = !finishNow,
                        isResolving = false,
                        activeBurst = onlineBurst,
                        petCooldown = pet.activeAbility.cooldownRounds,
                        petUsedThisTurn = true,
                        lastSummonSpriteAsset = pet.animatedGifAsset,
                    )
                }
            } else {
                _duelState.update { it.copy(isResolving = false, isPlayerTurn = true) }
            }

            val hostFinal = if (amHost) me else opp
            val guestFinal = if (amHost) opp else me

            repository.submitTurnState(
                roomCode = room.roomCode,
                host = hostFinal,
                guest = guestFinal,
                nextTurnUid = if (finishNow) oppUid else currentUserId,
                nextRound = state.round,
                status = if (finishNow) "finished" else "active",
                winnerUid = if (finishNow) currentUserId else "",
                actionText = actionText,
                actionSchool = res.school.name,
                actionType = res.actionType,
            ).onFailure {
                skipNextOnlineCooldownTick = false
                _feedbackMessage.value = it.localizedMessage ?: "Failed to cast pet spell."
                _duelState.update { prev ->
                    prev.copy(
                        player = state.player,
                        enemies = state.enemies,
                        isResolving = false,
                        isPlayerTurn = true,
                        petCooldown = state.petCooldown,
                        petUsedThisTurn = state.petUsedThisTurn,
                    )
                }
            }
        }
    }

    private fun executeOnlineTurn(
        card: SpellCard?,
        cardIndex: Int?,
        passOnly: Boolean,
        isPetAssist: Boolean = false,
        petSpriteAsset: String? = null,
        petCooldownAfter: Int? = null,
    ) {
        val state = _duelState.value
        val room = state.room ?: return
        val amHost = room.hostUid == currentUserId
        val oppUid = if (amHost) room.guestUid else room.hostUid
        if (oppUid.isBlank()) return

        _duelState.update { it.copy(isResolving = true, isPlayerTurn = false, selectedCardIndex = null) }

        viewModelScope.launch {
            var me = state.player
            var opp = state.opponent
            val actionText: String
            val actionSchool: SpellSchool
            val actionType: String

            val (tickedMe, _) = SpellEngine.tickOverTimeEffects(me)
            me = tickedMe
            if (me.hp <= 0) {
                val hostAfter = if (amHost) me else opp
                val guestAfter = if (amHost) opp else me
                repository.submitTurnState(
                    roomCode = room.roomCode,
                    host = hostAfter,
                    guest = guestAfter,
                    nextTurnUid = oppUid,
                    nextRound = state.round,
                    status = "finished",
                    winnerUid = oppUid,
                    actionText = "${me.name} fell to burning magic!",
                    actionSchool = me.school.name,
                    actionType = "DAMAGE",
                )
                return@launch
            }

            if (!passOnly && card != null && (cardIndex != null || isPetAssist)) {
                val res = SpellEngine.resolveSpell(me, opp, card)
                me = res.caster
                opp = res.target
                actionText = buildString {
                    if (isPetAssist) append("[PET] ")
                    if (card.isAoe) append("[AOE] ")
                    append(res.actionText)
                }
                actionSchool = res.school
                actionType = res.actionType
                if (!res.fizzled) {
                    val pts = SchoolMasteryCatalog.masteryPointsForCast(card, res.reactionName != null)
                    activeDuelCombo = activeDuelCombo
                        .copy(
                            aoeCasts = activeDuelCombo.aoeCasts + if (card.isAoe) 1 else 0,
                            crits = activeDuelCombo.crits + if (res.critical) 1 else 0,
                            buffedHits = activeDuelCombo.buffedHits + if (res.hadBuffMultiplier) 1 else 0,
                            heals = activeDuelCombo.heals + if (res.actionType == "HEAL") 1 else 0,
                        )
                        .addMastery(card.school, pts)
                    res.reactionName?.let { recordReactionNames(listOf(it)) }
                    val refilled = if (cardIndex != null) {
                        val remaining = state.hand.toMutableList().apply { removeAt(cardIndex) }
                        SpellEngine.refillHand(remaining, playerDrawPile, playerDeck)
                    } else state.hand
                    val isHighTier = card.pipCost >= 3 || card.isAoe || res.critical || res.reactionName != null || isPetAssist
                    val onlineBurst = nextBurst(
                        school = res.school,
                        spellName = card.name,
                        tier = if (isHighTier) 2 else 1,
                        reactionName = res.reactionName,
                        isAoe = card.isAoe,
                    )
                    val resolvedSprite = petSpriteAsset ?: com.example.game.CustomArtRegistry.spriteForSpell(card)?.first
                    _duelState.update {
                        it.copy(
                            hand = refilled,
                            drawPileCount = playerDrawPile.size,
                            activeBurst = onlineBurst,
                            petCooldown = if (isPetAssist && petCooldownAfter != null) petCooldownAfter else it.petCooldown,
                            lastSummonSpriteAsset = resolvedSprite,
                        )
                    }
                }
            } else {
                val beforeTotal = me.totalPips
                me = SpellEngine.grantBonusPip(me, 1)
                val gained = me.totalPips - beforeTotal
                actionText = if (gained > 0) {
                    "${me.name} focused and gained +$gained bonus Pip!"
                } else {
                    "${me.name} passed to save pips."
                }
                actionSchool = me.school.toSpellSchool()
                actionType = "PASS"
            }

            val finishNow = opp.hp <= 0
            val nextStatus = if (finishNow) "finished" else "active"
            val winnerUid = if (finishNow) currentUserId else ""

            var nextRound = state.round
            if (!finishNow && !amHost) {
                nextRound += 1
                me = SpellEngine.grantRoundPip(me)
                opp = SpellEngine.grantRoundPip(opp)
            }

            val hostFinal = if (amHost) me else opp
            val guestFinal = if (amHost) opp else me

            repository.submitTurnState(
                roomCode = room.roomCode,
                host = hostFinal,
                guest = guestFinal,
                nextTurnUid = oppUid,
                nextRound = nextRound,
                status = nextStatus,
                winnerUid = winnerUid,
                actionText = actionText,
                actionSchool = actionSchool.name,
                actionType = actionType,
            ).onFailure {
                _feedbackMessage.value = it.localizedMessage ?: "Failed to send move."
                _duelState.update { prev -> prev.copy(isResolving = false, isPlayerTurn = true) }
            }
        }
    }

    fun forfeitOrCloseActiveDuel() {
        val state = _duelState.value
        val room = state.room
        if (state.mode is ActiveDuelMode.Online && room != null && room.status != "finished") {
            viewModelScope.launch {
                val profile = currentProfileOrDefault()
                if (room.status == "waiting" && room.hostUid == currentUserId) {
                    repository.deleteWaitingRoom(room.roomCode)
                } else {
                    repository.forfeitRoom(room, currentUserId, profile.wizardName, profile.parsedSchool)
                }
            }
        }
        leaveDuelScreen()
    }

    fun leaveDuelScreen() {
        stopOnlineRoomObserver()
        _duelState.value = DuelUiState()
    }

    private fun stopOnlineRoomObserver() {
        onlineRoomJob?.cancel()
        onlineRoomJob = null
    }

    override fun onCleared() {
        stopOnlineRoomObserver()
        hubPresenceJob?.cancel()
        hubPresenceJob = null
        super.onCleared()
    }

    private companion object {
        const val TAG = "MainViewModel"
    }
}
