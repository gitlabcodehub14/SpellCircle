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
import com.example.game.HangingEffect
import com.example.game.School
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
    data class Campaign(val stage: CampaignStage) : ActiveDuelMode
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
    val lastBannerSchool: SpellSchool = SpellSchool.UNIVERSAL,
    val lastBannerType: String = "SYSTEM",
    val turnLog: List<TurnLogEntry> = emptyList(),
    val outcomeRecorded: Boolean = false,
    val xpReward: Int = 100,
    val shardReward: Int = 60,
    val comboSummary: String = "",
    val nextStageId: String? = null,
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

    private var playerDeck: List<SpellCard> = emptyList()
    private val playerDrawPile: MutableList<SpellCard> = mutableListOf()
    private var activeDuelCombo = DuelStatsDelta()
    private var onlineRoomJob: Job? = null
    private var lastObservedRound: Int = 0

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

    private fun buildEnhancedDeck(profile: WizardProfile): List<SpellCard> {
        val raw = profile.deckCardIds.mapNotNull(SpellCatalog::findById)
            .ifEmpty { SpellCatalog.defaultDeckFor(profile.parsedSchool).mapNotNull(SpellCatalog::findById) }
        return raw.map { profile.enhancedSpell(it) }
    }

    private fun recordReactionNames(names: List<String>) {
        if (names.isEmpty()) return
        var meltShatter = 0
        var electro = 0
        var echo = 0
        for (r in names) {
            when (r) {
                "MELT", "SHATTER" -> meltShatter += 1
                "SUPERCONDUCT", "OVERLOAD" -> electro += 1
                "TIME ECHO" -> echo += 1
            }
        }
        activeDuelCombo = activeDuelCombo.copy(
            reactions = activeDuelCombo.reactions + names.size,
            meltShatter = activeDuelCombo.meltShatter + meltShatter,
            electroReactions = activeDuelCombo.electroReactions + electro,
            timeEchoes = activeDuelCombo.timeEchoes + echo,
        )
    }

    private fun formatComboSummary(delta: DuelStatsDelta): String {
        val parts = buildList {
            if (delta.reactions > 0) add("${delta.reactions} Reaction(s)")
            if (delta.aoeCasts > 0) add("${delta.aoeCasts} AOE")
            if (delta.buffedHits > 0) add("${delta.buffedHits} Combo Hit(s)")
            if (delta.crits > 0) add("${delta.crits} Crit(s)")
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
        val player = CombatantState(
            id = "player",
            name = profile.wizardName,
            school = school,
            hp = school.baseHp,
            maxHp = school.baseHp,
            regularPips = SpellEngine.STARTING_REGULAR_PIPS,
            powerPips = SpellEngine.STARTING_POWER_PIPS,
        )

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
                    school = SpellSchool.UNIVERSAL,
                    actionType = "SYSTEM",
                )
            ),
            outcomeRecorded = false,
            xpReward = stage.xpReward,
            shardReward = stage.shardReward,
            nextStageId = CampaignCatalog.nextStageAfter(stage.id)?.id,
        )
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
            is ActiveDuelMode.Campaign -> executeCampaignTurn(mode.stage, card, idx)
            is ActiveDuelMode.Online -> executeOnlineTurn(card, idx, passOnly = false)
            ActiveDuelMode.None -> Unit
        }
    }

    fun passTurn() {
        val state = _duelState.value
        if (!state.isPlayerTurn || state.isResolving || state.status != "active") return
        when (val mode = state.mode) {
            is ActiveDuelMode.Campaign -> executeCampaignTurn(mode.stage, null, null)
            is ActiveDuelMode.Online -> executeOnlineTurn(null, null, passOnly = true)
            ActiveDuelMode.None -> Unit
        }
    }

    private fun executeCampaignTurn(stage: CampaignStage, card: SpellCard?, cardIndex: Int?) {
        val startState = _duelState.value
        _duelState.update { it.copy(isResolving = true, isPlayerTurn = false, selectedCardIndex = null) }

        viewModelScope.launch {
            var player = startState.player
            var enemies = startState.enemies.toMutableList()
            var targetIdx = startState.selectedTargetIndex.takeIf { enemies.getOrNull(it)?.isAlive == true }
                ?: enemies.indexOfFirst { it.isAlive }.coerceAtLeast(0)
            var hand = startState.hand
            val log = startState.turnLog.toMutableList()

            if (card != null && cardIndex != null) {
                val fizzled: Boolean
                val bannerText: String
                val bannerSchool: SpellSchool
                val bannerType: String

                if (card.isAoe) {
                    val res = SpellEngine.resolveAoeSpell(player, enemies, card)
                    player = res.caster
                    enemies = res.targets.toMutableList()
                    fizzled = res.fizzled
                    bannerText = res.actionText
                    bannerSchool = res.school
                    bannerType = res.actionType
                    if (!fizzled) {
                        activeDuelCombo = activeDuelCombo.copy(
                            aoeCasts = activeDuelCombo.aoeCasts + 1,
                            crits = activeDuelCombo.crits + if (res.anyCrit) 1 else 0,
                            buffedHits = activeDuelCombo.buffedHits + if (res.anyBuffedHit) 1 else 0,
                        )
                        recordReactionNames(res.reactionsTriggered)
                    }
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
                    if (!fizzled) {
                        activeDuelCombo = activeDuelCombo.copy(
                            crits = activeDuelCombo.crits + if (res.critical) 1 else 0,
                            buffedHits = activeDuelCombo.buffedHits + if (res.hadBuffMultiplier) 1 else 0,
                            heals = activeDuelCombo.heals + if (res.actionType == "HEAL") 1 else 0,
                        )
                        res.reactionName?.let { recordReactionNames(listOf(it)) }
                    }
                    bannerText = note
                    bannerSchool = res.school
                    bannerType = res.actionType
                }

                if (!fizzled) {
                    val removed = hand.toMutableList().apply { removeAt(cardIndex) }
                    hand = SpellEngine.refillHand(removed, playerDrawPile, playerDeck)
                }

                if (enemies.getOrNull(targetIdx)?.isAlive != true) {
                    targetIdx = enemies.indexOfFirst { it.isAlive }.coerceAtLeast(0)
                }

                log.add(0, TurnLogEntry(startState.round, bannerText, bannerSchool, bannerType))
                _duelState.update {
                    it.copy(
                        player = player,
                        enemies = enemies.toList(),
                        selectedTargetIndex = targetIdx,
                        hand = hand,
                        drawPileCount = playerDrawPile.size,
                        lastBannerText = bannerText,
                        lastBannerSchool = bannerSchool,
                        lastBannerType = bannerType,
                        turnLog = log.take(24),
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
                finishCampaignDuel(won = true, stage = stage)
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
                        finishCampaignDuel(won = true, stage = stage)
                        return@launch
                    }
                    continue
                }

                val enemyDeck = enemy.deckIds.mapNotNull(SpellCatalog::findById)
                val aiSpell = SpellEngine.chooseAiSpell(enemy, player, stage.archetype, enemyDeck)
                if (aiSpell != null) {
                    val aiRes = SpellEngine.resolveSpell(enemy, player, aiSpell)
                    enemy = aiRes.caster
                    player = aiRes.target
                    enemies[i] = enemy
                    log.add(0, TurnLogEntry(startState.round, aiRes.actionText, aiRes.school, aiRes.actionType))
                    _duelState.update {
                        it.copy(
                            player = player,
                            enemies = enemies.toList(),
                            lastBannerText = aiRes.actionText,
                            lastBannerSchool = aiRes.school,
                            lastBannerType = aiRes.actionType,
                            turnLog = log.take(24),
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
                    finishCampaignDuel(won = false, stage = stage)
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
                finishCampaignDuel(won = false, stage = stage)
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
                    lastBannerSchool = SpellSchool.UNIVERSAL,
                    lastBannerType = "SYSTEM",
                )
            }
        }
    }

    private fun finishCampaignDuel(won: Boolean, stage: CampaignStage) {
        val xp = if (won) stage.xpReward else 30
        val shards = if (won) stage.shardReward else 15
        val finalCombo = activeDuelCombo.copy(wins = if (won) 1 else 0)
        val nextStage = CampaignCatalog.nextStageAfter(stage.id)
        val profile = currentProfileOrDefault()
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

        val initialHand = SpellEngine.refillHand(emptyList(), playerDrawPile, playerDeck)
        _duelState.value = DuelUiState(
            mode = ActiveDuelMode.Online(roomCode),
            hand = initialHand,
            drawPileCount = playerDrawPile.size,
            status = "waiting",
            isPlayerTurn = false,
            lastBannerText = "Connecting to room $roomCode...",
            xpReward = 150,
            shardReward = 75,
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
            id = room.hostUid.ifBlank { "host" },
            name = room.hostName.ifBlank { "Host" },
            school = School.fromName(room.hostSchool),
            hp = room.hostHp.toInt(),
            maxHp = room.hostMaxHp.toInt().coerceAtLeast(100),
            regularPips = room.hostPips.toInt(),
            powerPips = room.hostPowerPips.toInt(),
            effects = HangingEffect.decodeAll(room.hostEffects),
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

        val alreadyRecorded = _duelState.value.outcomeRecorded
        val xp = if (uiStatus == "victory") 150 else 40
        val shards = if (uiStatus == "victory") 75 else 20
        val finalCombo = activeDuelCombo.copy(wins = if (uiStatus == "victory") 1 else 0)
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
                actionText = if (card.isAoe) "[AOE] ${res.actionText}" else res.actionText
                actionSchool = res.school
                actionType = res.actionType
                if (!res.fizzled) {
                    activeDuelCombo = activeDuelCombo.copy(
                        aoeCasts = activeDuelCombo.aoeCasts + if (card.isAoe) 1 else 0,
                        crits = activeDuelCombo.crits + if (res.critical) 1 else 0,
                        buffedHits = activeDuelCombo.buffedHits + if (res.hadBuffMultiplier) 1 else 0,
                        heals = activeDuelCombo.heals + if (res.actionType == "HEAL") 1 else 0,
                    )
                    res.reactionName?.let { recordReactionNames(listOf(it)) }
                    val remaining = state.hand.toMutableList().apply { removeAt(cardIndex) }
                    val refilled = SpellEngine.refillHand(remaining, playerDrawPile, playerDeck)
                    _duelState.update { it.copy(hand = refilled, drawPileCount = playerDrawPile.size) }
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
        super.onCleared()
    }

    private companion object {
        const val TAG = "MainViewModel"
    }
}
