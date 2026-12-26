package com.example.viewmodel

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.SpellCircleRepository
import com.example.game.CombatantState
import com.example.game.DuelRoom
import com.example.game.HangingEffect
import com.example.game.School
import com.example.game.SoloEncounter
import com.example.game.SoloEncounterCatalog
import com.example.game.SpellCard
import com.example.game.SpellCatalog
import com.example.game.SpellEngine
import com.example.game.SpellSchool
import com.example.game.TurnLogEntry
import com.example.game.WizardProfile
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
    data class Solo(val encounter: SoloEncounter) : ActiveDuelMode
    data class Online(val roomCode: String) : ActiveDuelMode
}

data class DuelUiState(
    val mode: ActiveDuelMode = ActiveDuelMode.None,
    val room: DuelRoom? = null,
    val player: CombatantState = CombatantState("Wizard", School.FIRE, 480, 480, 1, 0),
    val opponent: CombatantState = CombatantState("Rival", School.STORM, 420, 420, 1, 0),
    val opponents: List<CombatantState> = emptyList(),
    val selectedOpponentIndex: Int = 0,
    val hand: List<SpellCard> = emptyList(),
    val drawPileCount: Int = 0,
    val selectedCardIndex: Int? = null,
    val round: Int = 1,
    val isPlayerTurn: Boolean = true,
    val isResolving: Boolean = false,
    val status: String = "active", // waiting, active, victory, defeat
    val winnerLabel: String = "",
    val lastBannerText: String = "The duel circle ignites!",
    val lastBannerSchool: SpellSchool = SpellSchool.UNIVERSAL,
    val lastBannerType: String = "SYSTEM",
    val turnLog: List<TurnLogEntry> = emptyList(),
    val outcomeRecorded: Boolean = false,
    val opponentPortraitRes: Int? = null,
    val xpReward: Int = 100,
)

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

    private var playerDeck: List<SpellCard> = emptyList()
    private val playerDrawPile: MutableList<SpellCard> = mutableListOf()
    private val bossDecks: MutableMap<String, List<SpellCard>> = mutableMapOf()
    private var onlineRoomJob: Job? = null
    private var lastObservedRound: Int = 0
    private var lastObservedTurnUid: String = ""

    init {
        viewModelScope.launch {
            repository.ensureWizardProfile(currentUserId, initialDisplayName)
                .onFailure { _feedbackMessage.value = it.localizedMessage ?: "Unable to initialize profile." }
        }
    }

    fun clearFeedback() {
        _feedbackMessage.value = null
    }

    fun currentProfileOrDefault(): WizardProfile {
        val current = (profileState.value as? UiState.Success)?.data
        return current ?: WizardProfile(
            userId = currentUserId,
            wizardName = "Apprentice",
            school = School.FIRE.name,
            deckCardIds = SpellCatalog.defaultDeckFor(School.FIRE),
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
            repository.saveDeck(currentUserId, cardIds, currentProfileOrDefault().level)
                .onSuccess { _feedbackMessage.value = "Deck saved (${cardIds.size} spells)." }
                .onFailure { _feedbackMessage.value = it.localizedMessage ?: "Could not save deck." }
            _busy.value = false
        }
    }

    // ---- SOLO DUEL ----

    fun startSoloDuel(encounterId: String) {
        val profile = currentProfileOrDefault()
        val encounter = SoloEncounterCatalog.findById(encounterId)
        if (!SoloEncounterCatalog.isUnlocked(encounter, profile.level)) {
            _feedbackMessage.value = "${encounter.name} unlocks at level ${encounter.requiredLevel}."
            return
        }
        stopOnlineRoomObserver()
        val school = profile.parsedSchool

        playerDeck = profile.deckCardIds.mapNotNull(SpellCatalog::findById)
            .filter { SpellCatalog.isUnlocked(it, profile.level) }
            .ifEmpty { SpellCatalog.defaultDeckFor(school).mapNotNull(SpellCatalog::findById) }
        playerDrawPile.clear()
        playerDrawPile.addAll(playerDeck.shuffled())
        bossDecks.clear()
        encounter.enemies.forEach { enemy ->
            bossDecks[enemy.id] = enemy.deckIds.mapNotNull(SpellCatalog::findById)
        }

        val initialHand = SpellEngine.refillHand(emptyList(), playerDrawPile, playerDeck)
        val player = CombatantState(profile.wizardName, school, school.baseHp, school.baseHp, 1, 0)
        val opponents = encounter.enemies.map { enemy ->
            CombatantState(enemy.name, enemy.school, enemy.maxHp, enemy.maxHp, 1, 0)
        }

        _duelState.value = DuelUiState(
            mode = ActiveDuelMode.Solo(encounter),
            player = player,
            opponent = opponents.first(),
            opponents = opponents,
            selectedOpponentIndex = 0,
            hand = initialHand,
            drawPileCount = playerDrawPile.size,
            selectedCardIndex = null,
            round = 1,
            isPlayerTurn = true,
            isResolving = false,
            status = "active",
            lastBannerText = "${opponents.joinToString(", ") { it.name }} enter the duel circle! Your turn.",
            lastBannerSchool = SpellSchool.fromName(opponents.first().school.name),
            lastBannerType = "SYSTEM",
            turnLog = listOf(
                TurnLogEntry(
                    1,
                    "${encounter.name} begins: ${opponents.size} monster${if (opponents.size == 1) "" else "s"}.",
                    SpellSchool.UNIVERSAL,
                    "SYSTEM",
                )
            ),
            outcomeRecorded = false,
            opponentPortraitRes = encounter.enemies.first().portraitRes,
            xpReward = encounter.xpReward,
        )
    }

    fun selectOpponent(index: Int) {
        _duelState.update { state ->
            val target = state.opponents.getOrNull(index)
            if (state.mode !is ActiveDuelMode.Solo ||
                !state.isPlayerTurn ||
                state.isResolving ||
                state.status != "active" ||
                target == null ||
                target.hp <= 0
            ) {
                state
            } else {
                state.copy(opponent = target, selectedOpponentIndex = index)
            }
        }
    }

    fun selectCard(index: Int) {
        _duelState.update { state ->
            if (!state.isPlayerTurn || state.isResolving || state.status != "active") return@update state
            val next = if (state.selectedCardIndex == index) null else index
            state.copy(selectedCardIndex = next)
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

        when (state.mode) {
            is ActiveDuelMode.Solo -> executeSoloTurn(card, idx)
            is ActiveDuelMode.Online -> executeOnlineTurn(card, idx, passOnly = false)
            ActiveDuelMode.None -> Unit
        }
    }

    fun passTurn() {
        val state = _duelState.value
        if (!state.isPlayerTurn || state.isResolving || state.status != "active") return
        when (state.mode) {
            is ActiveDuelMode.Solo -> executeSoloTurn(null, null)
            is ActiveDuelMode.Online -> executeOnlineTurn(null, null, passOnly = true)
            ActiveDuelMode.None -> Unit
        }
    }

    private fun executeSoloTurn(card: SpellCard?, cardIndex: Int?) {
        val startState = _duelState.value
        _duelState.update { it.copy(isResolving = true, isPlayerTurn = false, selectedCardIndex = null) }

        viewModelScope.launch {
            var player = startState.player
            var opponents = startState.opponents.ifEmpty { listOf(startState.opponent) }
            var selectedOpponentIndex = preferredLivingOpponentIndex(opponents, startState.selectedOpponentIndex)
            var hand = startState.hand
            val log = startState.turnLog.toMutableList()
            val encounter = (startState.mode as? ActiveDuelMode.Solo)?.encounter
            val encounterName = encounter?.name ?: startState.opponent.name
            val enemyDecks = encounter?.enemies?.map { bossDecks[it.id].orEmpty() }.orEmpty()

            fun syncCombatants() {
                selectedOpponentIndex = preferredLivingOpponentIndex(opponents, selectedOpponentIndex)
                _duelState.update {
                    it.copy(
                        player = player,
                        opponent = opponents[selectedOpponentIndex],
                        opponents = opponents,
                        selectedOpponentIndex = selectedOpponentIndex,
                    )
                }
            }

            if (card != null && cardIndex != null) {
                val target = opponents[selectedOpponentIndex]
                val res = SpellEngine.resolveSpell(player, target, card)
                player = res.caster
                opponents = opponents.toMutableList().also { it[selectedOpponentIndex] = res.target }
                log.add(0, TurnLogEntry(startState.round, res.actionText, res.school, res.actionType))
                if (!res.fizzled) {
                    val removed = hand.toMutableList().apply { removeAt(cardIndex) }
                    hand = SpellEngine.refillHand(removed, playerDrawPile, playerDeck)
                }
                selectedOpponentIndex = preferredLivingOpponentIndex(opponents, selectedOpponentIndex)
                _duelState.update {
                    it.copy(
                        player = player,
                        opponent = opponents[selectedOpponentIndex],
                        opponents = opponents,
                        selectedOpponentIndex = selectedOpponentIndex,
                        hand = hand,
                        drawPileCount = playerDrawPile.size,
                        lastBannerText = res.actionText,
                        lastBannerSchool = res.school,
                        lastBannerType = res.actionType,
                        turnLog = log.take(20),
                    )
                }
            } else {
                val msg = "${player.name} passed to save pips."
                log.add(0, TurnLogEntry(startState.round, msg, SpellSchool.fromName(player.school.name), "PASS"))
                syncCombatants()
                _duelState.update {
                    it.copy(
                        lastBannerText = msg,
                        lastBannerSchool = SpellSchool.fromName(player.school.name),
                        lastBannerType = "PASS",
                        turnLog = log.take(20),
                    )
                }
            }

            if (opponents.all { it.hp <= 0 }) {
                finishSoloDuel(won = true, bossName = encounterName, xpReward = startState.xpReward)
                return@launch
            }

            delay(850L)

            for (index in opponents.indices) {
                var enemy = opponents[index]
                if (enemy.hp <= 0 || player.hp <= 0) continue

                val (tickedEnemy, enemyTickNotes) = SpellEngine.tickOverTimeEffects(enemy)
                enemy = tickedEnemy
                opponents = opponents.toMutableList().also { it[index] = enemy }
                syncCombatants()
                if (enemyTickNotes.isNotEmpty()) {
                    val note = enemyTickNotes.joinToString(" • ")
                    log.add(0, TurnLogEntry(startState.round, note, SpellSchool.fromName(enemy.school.name), "DAMAGE"))
                    val focus = opponents[selectedOpponentIndex]
                    _duelState.update {
                        it.copy(
                            opponent = focus,
                            opponents = opponents,
                            lastBannerText = note,
                            lastBannerSchool = SpellSchool.fromName(enemy.school.name),
                            lastBannerType = "DAMAGE",
                            turnLog = log.take(20),
                        )
                    }
                    delay(450L)
                }
                if (enemy.hp <= 0) continue

                val aiSpell = SpellEngine.chooseAiSpell(enemy, player, enemyDecks.getOrNull(index).orEmpty())
                if (aiSpell != null) {
                    val aiRes = SpellEngine.resolveSpell(enemy, player, aiSpell)
                    enemy = aiRes.caster
                    player = aiRes.target
                    opponents = opponents.toMutableList().also { it[index] = enemy }
                    log.add(0, TurnLogEntry(startState.round, aiRes.actionText, aiRes.school, aiRes.actionType))
                    syncCombatants()
                    _duelState.update {
                        it.copy(
                            lastBannerText = aiRes.actionText,
                            lastBannerSchool = aiRes.school,
                            lastBannerType = aiRes.actionType,
                            turnLog = log.take(20),
                        )
                    }
                } else {
                    val msg = "${enemy.name} passed to channel pips."
                    log.add(0, TurnLogEntry(startState.round, msg, SpellSchool.fromName(enemy.school.name), "PASS"))
                    syncCombatants()
                    _duelState.update {
                        it.copy(
                            lastBannerText = msg,
                            lastBannerSchool = SpellSchool.fromName(enemy.school.name),
                            lastBannerType = "PASS",
                            turnLog = log.take(20),
                        )
                    }
                }
                if (player.hp <= 0) {
                    finishSoloDuel(won = false, bossName = encounterName, xpReward = 25)
                    return@launch
                }
                delay(450L)
            }

            if (opponents.all { it.hp <= 0 }) {
                finishSoloDuel(won = true, bossName = encounterName, xpReward = startState.xpReward)
                return@launch
            }

            delay(250L)

            // At the next round, the player and each surviving monster tick effects and gain a pip.
            val nextRound = startState.round + 1
            val (tickedPlayer, playerTickNotes) = SpellEngine.tickOverTimeEffects(player)
            player = SpellEngine.grantRoundPip(tickedPlayer)
            opponents = opponents.map { enemy ->
                if (enemy.hp > 0) SpellEngine.grantRoundPip(enemy) else enemy
            }
            val roundMsg = if (playerTickNotes.isNotEmpty()) {
                "Round $nextRound • ${playerTickNotes.joinToString(" • ")}"
            } else {
                "Round $nextRound — +1 Pip channeled!"
            }

            if (player.hp <= 0) {
                syncCombatants()
                finishSoloDuel(won = false, bossName = encounterName, xpReward = 25)
                return@launch
            }

            syncCombatants()
            _duelState.update {
                it.copy(
                    round = nextRound,
                    isPlayerTurn = true,
                    isResolving = false,
                    lastBannerText = roundMsg,
                    lastBannerSchool = SpellSchool.UNIVERSAL,
                    lastBannerType = "SYSTEM",
                )
            }
        }
    }

    private fun preferredLivingOpponentIndex(opponents: List<CombatantState>, preferredIndex: Int): Int {
        if (opponents[preferredIndex.coerceIn(opponents.indices)].hp > 0) {
            return preferredIndex.coerceIn(opponents.indices)
        }
        return opponents.indexOfFirst { it.hp > 0 }.coerceAtLeast(0)
    }

    private fun finishSoloDuel(won: Boolean, bossName: String, xpReward: Int) {
        _duelState.update {
            it.copy(
                isPlayerTurn = false,
                isResolving = false,
                status = if (won) "victory" else "defeat",
                winnerLabel = if (won) "${it.player.name} defeated $bossName!" else "$bossName prevailed.",
                outcomeRecorded = true,
            )
        }
        viewModelScope.launch {
            repository.recordDuelResult(
                userId = currentUserId,
                won = won,
                solo = true,
                xpEarned = xpReward.toLong(),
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
        val school = profile.parsedSchool
        playerDeck = profile.deckCardIds.mapNotNull(SpellCatalog::findById)
            .filter { SpellCatalog.isUnlocked(it, profile.level) }
            .ifEmpty { SpellCatalog.defaultDeckFor(school).mapNotNull(SpellCatalog::findById) }
        playerDrawPile.clear()
        playerDrawPile.addAll(playerDeck.shuffled())
        lastObservedRound = 0
        lastObservedTurnUid = ""

        val initialHand = SpellEngine.refillHand(emptyList(), playerDrawPile, playerDeck)
        _duelState.value = DuelUiState(
            mode = ActiveDuelMode.Online(roomCode),
            hand = initialHand,
            drawPileCount = playerDrawPile.size,
            status = "waiting",
            isPlayerTurn = false,
            lastBannerText = "Connecting to room $roomCode...",
            xpReward = 150,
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
        val hostState = CombatantState(
            name = room.hostName.ifBlank { "Host" },
            school = School.fromName(room.hostSchool),
            hp = room.hostHp.toInt(),
            maxHp = room.hostMaxHp.toInt().coerceAtLeast(100),
            regularPips = room.hostPips.toInt(),
            powerPips = room.hostPowerPips.toInt(),
            effects = HangingEffect.decodeAll(room.hostEffects),
        )
        val guestState = CombatantState(
            name = room.guestName.ifBlank { "Waiting..." },
            school = School.fromName(room.guestSchool.ifBlank { School.ICE.name }),
            hp = room.guestHp.toInt(),
            maxHp = room.guestMaxHp.toInt().coerceAtLeast(100),
            regularPips = room.guestPips.toInt(),
            powerPips = room.guestPowerPips.toInt(),
            effects = HangingEffect.decodeAll(room.guestEffects),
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
        lastObservedRound = room.round.toInt()
        lastObservedTurnUid = room.turnUid

        val alreadyRecorded = _duelState.value.outcomeRecorded
        if (uiStatus == "victory" || uiStatus == "defeat") {
            if (!alreadyRecorded && room.winnerUid.isNotBlank()) {
                viewModelScope.launch {
                    repository.recordDuelResult(
                        userId = currentUserId,
                        won = uiStatus == "victory",
                        solo = false,
                        xpEarned = if (uiStatus == "victory") 150L else 40L,
                    )
                }
            }
        }

        _duelState.update { prev ->
            prev.copy(
                room = room,
                player = me,
                opponent = opp,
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
                turnLog = currentLog.take(20),
                outcomeRecorded = alreadyRecorded || (room.status == "finished" && room.winnerUid.isNotBlank()),
                opponentPortraitRes = null,
                xpReward = if (uiStatus == "victory") 150 else 40,
            )
        }
    }

    private fun executeOnlineTurn(card: SpellCard?, cardIndex: Int?, passOnly: Boolean) {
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

            // Tick my own DoT/HoT at the moment I take my turn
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

            if (!passOnly && card != null && cardIndex != null) {
                val res = SpellEngine.resolveSpell(me, opp, card)
                me = res.caster
                opp = res.target
                actionText = res.actionText
                actionSchool = res.school
                actionType = res.actionType
                if (!res.fizzled) {
                    val remaining = state.hand.toMutableList().apply { removeAt(cardIndex) }
                    val refilled = SpellEngine.refillHand(remaining, playerDrawPile, playerDeck)
                    _duelState.update { it.copy(hand = refilled, drawPileCount = playerDrawPile.size) }
                }
            } else {
                actionText = "${me.name} passed to save pips."
                actionSchool = SpellSchool.fromName(me.school.name)
                actionType = "PASS"
            }

            val finishNow = opp.hp <= 0
            val nextStatus = if (finishNow) "finished" else "active"
            val winnerUid = if (finishNow) currentUserId else ""

            // When guest finishes their turn, advance round and grant both players a pip!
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
        super.onCleared()
    }

    private companion object {
        const val TAG = "MainViewModel"
    }
}
