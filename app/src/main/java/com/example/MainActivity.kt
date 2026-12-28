package com.example

import android.app.Application
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoStories
import androidx.compose.material.icons.filled.Castle
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.Style
import androidx.compose.material.icons.outlined.AutoStories
import androidx.compose.material.icons.outlined.Castle
import androidx.compose.material.icons.outlined.EmojiEvents
import androidx.compose.material.icons.outlined.Groups
import androidx.compose.material.icons.outlined.Style
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.auth.AuthScreen
import com.example.auth.signOutUser
import com.example.data.SpellCircleRepository
import com.example.ui.screens.CampaignScreen
import com.example.ui.screens.CitadelHomeScreen
import com.example.ui.screens.DeckBuilderScreen
import com.example.ui.screens.DuelArenaScreen
import com.example.ui.screens.ExplorationHubScreen
import com.example.ui.screens.FriendsLobbyScreen
import com.example.ui.screens.HubDestination
import com.example.ui.screens.PetGuildScreen
import com.example.ui.screens.QuestsScreen
import com.example.ui.screens.ShopArmoryScreen
import com.example.ui.screens.TournamentScreen
import com.example.ui.theme.BurnishedGold
import com.example.ui.theme.MistLavender
import com.example.ui.theme.ObsidianNight
import com.example.ui.theme.SpellCircleTheme
import com.example.ui.theme.TwilightSurface
import com.example.viewmodel.ActiveDuelMode
import com.example.viewmodel.MainViewModel
import com.example.viewmodel.UiState
import com.google.firebase.Firebase
import com.google.firebase.FirebaseApp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val firebaseConfigured = FirebaseApp.initializeApp(applicationContext) != null
        setContent {
            SpellCircleTheme {
                if (firebaseConfigured) {
                    SpellCircleApp()
                } else {
                    FirebaseSetupRequiredScreen()
                }
            }
        }
    }
}

@Composable
private fun FirebaseSetupRequiredScreen() {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(ObsidianNight)
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Text(
            text = stringResource(R.string.firebase_setup_required_title),
            style = MaterialTheme.typography.headlineSmall,
            color = BurnishedGold,
            textAlign = TextAlign.Center,
        )
        Text(
            text = stringResource(R.string.firebase_setup_required_message),
            modifier = Modifier.padding(top = 12.dp),
            style = MaterialTheme.typography.bodyLarge,
            color = MistLavender,
            textAlign = TextAlign.Center,
        )
    }
}

private enum class MainTab(
    val labelRes: Int,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val testTag: String,
) {
    CITADEL(R.string.nav_citadel, Icons.Filled.Castle, Icons.Outlined.Castle, "nav_citadel"),
    CAMPAIGN(R.string.nav_campaign, Icons.Filled.AutoStories, Icons.Outlined.AutoStories, "nav_campaign"),
    QUESTS(R.string.nav_quests, Icons.Filled.EmojiEvents, Icons.Outlined.EmojiEvents, "nav_quests"),
    FRIENDS(R.string.nav_friends, Icons.Filled.Groups, Icons.Outlined.Groups, "nav_friends"),
    DECK(R.string.nav_deck, Icons.Filled.Style, Icons.Outlined.Style, "nav_deck"),
}

@Composable
private fun SpellCircleApp() {
    var currentUser by remember { mutableStateOf(Firebase.auth.currentUser) }
    var pendingWizardName by remember { mutableStateOf<String?>(null) }

    DisposableEffect(Unit) {
        val auth = Firebase.auth
        val listener = FirebaseAuth.AuthStateListener { firebaseAuth ->
            currentUser = firebaseAuth.currentUser
            if (firebaseAuth.currentUser == null) {
                pendingWizardName = null
            }
        }
        auth.addAuthStateListener(listener)
        onDispose { auth.removeAuthStateListener(listener) }
    }

    val user = currentUser
    if (user == null) {
        AuthScreen(
            onPrepareDisplayName = { name -> pendingWizardName = name },
            onAuthSuccess = { currentUser = Firebase.auth.currentUser },
        )
    } else {
        key(user.uid) {
            AuthenticatedSpellCircle(
                currentUserId = user.uid,
                displayName = pendingWizardName?.takeIf { it.isNotBlank() }
                    ?: user.displayName?.takeIf { it.isNotBlank() }
                    ?: user.email?.substringBefore("@")
                    ?: "Wizard",
            )
        }
    }
}

@Composable
private fun AuthenticatedSpellCircle(
    currentUserId: String,
    displayName: String,
) {
    val scope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }

    val viewModel: MainViewModel = viewModel(
        key = currentUserId,
        factory = viewModelFactory {
            initializer {
                val app = checkNotNull(this[APPLICATION_KEY]) as Application
                val dbId = app.getString(R.string.firestore_database_id)
                val db = FirebaseFirestore.getInstance(dbId)
                MainViewModel(
                    repository = SpellCircleRepository(db),
                    currentUserId = currentUserId,
                    initialDisplayName = displayName,
                )
            }
        },
    )

    val profileState by viewModel.profileState.collectAsStateWithLifecycle()
    val roomsState by viewModel.roomsState.collectAsStateWithLifecycle()
    val duelState by viewModel.duelState.collectAsStateWithLifecycle()
    val feedback by viewModel.feedbackMessage.collectAsStateWithLifecycle()
    val busy by viewModel.busy.collectAsStateWithLifecycle()
    val hubPosition by viewModel.hubPosition.collectAsStateWithLifecycle()
    val hubPlayers by viewModel.hubPlayers.collectAsStateWithLifecycle()
    val devHubConfig by viewModel.devHubConfig.collectAsStateWithLifecycle()

    var selectedTab by rememberSaveable { mutableStateOf(MainTab.CITADEL) }
    var showArmory by rememberSaveable { mutableStateOf(false) }
    var showPetGuild by rememberSaveable { mutableStateOf(false) }
    var showTournament by rememberSaveable { mutableStateOf(false) }
    var showExploreHub by rememberSaveable { mutableStateOf(false) }
    var campaignInitialTowers by rememberSaveable { mutableStateOf(false) }
    var returnToHubAfterOverlay by rememberSaveable { mutableStateOf(false) }
    var devUnlocked by rememberSaveable { mutableStateOf(false) }
    var showDevPasscode by remember { mutableStateOf(false) }
    var showDevMenu by remember { mutableStateOf(false) }

    val triggerSecretDev: () -> Unit = {
        if (devUnlocked) showDevMenu = true else showDevPasscode = true
    }

    LaunchedEffect(feedback) {
        feedback?.let { msg ->
            snackbarHostState.showSnackbar(msg)
            viewModel.clearFeedback()
        }
    }

    // Full-screen Duel Arena overrides navigation chrome
    if (duelState.mode != ActiveDuelMode.None) {
        Box(modifier = Modifier.fillMaxSize()) {
            DuelArenaScreen(
                state = duelState,
                onSelectCard = viewModel::selectCard,
                onSelectTarget = viewModel::selectTarget,
                onCastSelected = viewModel::castSelectedSpell,
                onDiscardSelected = viewModel::discardSelectedCard,
                onPassTurn = viewModel::passTurn,
                onStartCampaignStage = viewModel::startCampaignStage,
                onStartTowerFloor = viewModel::startTowerFloor,
                onStartTournamentMatch = viewModel::startTournamentMatch,
                onLeaveDuel = viewModel::forfeitOrCloseActiveDuel,
                onShowMessage = { msg ->
                    scope.launchSnackbar(snackbarHostState, msg)
                },
                onBurstFinished = viewModel::clearActiveBurst,
                onInvokePetAbility = viewModel::invokePetAbility,
            )
            SnackbarHost(
                hostState = snackbarHostState,
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .padding(top = 64.dp),
            )
        }
        return
    }

    // Full-screen 2.5D Joystick Exploration Hub
    val hubProfile = (profileState as? UiState.Success)?.data
    val inExplorationHub = showExploreHub && hubProfile != null
    androidx.compose.runtime.DisposableEffect(inExplorationHub) {
        if (inExplorationHub) {
            viewModel.startHubPresence()
        }
        onDispose {
            if (inExplorationHub) {
                viewModel.stopHubPresence()
            }
        }
    }
    if (inExplorationHub && hubProfile != null) {
        Box(modifier = Modifier.fillMaxSize()) {
            ExplorationHubScreen(
                profile = hubProfile,
                initialX = hubPosition.first,
                initialY = hubPosition.second,
                otherPlayers = hubPlayers,
                devConfig = devHubConfig,
                onPositionChanged = viewModel::updateHubPosition,
                onSyncPresence = viewModel::syncHubPresence,
                onOpenDestination = { dest ->
                    showExploreHub = false
                    when (dest) {
                        HubDestination.CAMPAIGN -> {
                            campaignInitialTowers = false
                            selectedTab = MainTab.CAMPAIGN
                            returnToHubAfterOverlay = false
                        }
                        HubDestination.TOWERS -> {
                            campaignInitialTowers = true
                            selectedTab = MainTab.CAMPAIGN
                            returnToHubAfterOverlay = false
                        }
                        HubDestination.SHOP -> {
                            returnToHubAfterOverlay = true
                            showArmory = true
                        }
                        HubDestination.PET_GUILD -> {
                            returnToHubAfterOverlay = true
                            showPetGuild = true
                        }
                        HubDestination.FRIENDS -> {
                            selectedTab = MainTab.FRIENDS
                            returnToHubAfterOverlay = false
                        }
                        HubDestination.DECK_FORGE -> {
                            selectedTab = MainTab.DECK
                            returnToHubAfterOverlay = false
                        }
                        HubDestination.TOURNAMENT -> {
                            returnToHubAfterOverlay = true
                            showTournament = true
                        }
                    }
                },
                onStartStage = { stageId ->
                    viewModel.startCampaignStage(stageId)
                },
                onSecretDevTrigger = triggerSecretDev,
                onBack = { showExploreHub = false },
            )
            SnackbarHost(
                hostState = snackbarHostState,
                modifier = Modifier.align(Alignment.TopCenter).padding(top = 64.dp),
            )
            if (showDevPasscode) {
                com.example.ui.components.DevPasscodeDialog(
                    onUnlocked = {
                        devUnlocked = true
                        showDevPasscode = false
                        showDevMenu = true
                    },
                    onDismiss = { showDevPasscode = false },
                )
            }
            if (showDevMenu) {
                com.example.ui.components.DevMenuOverlay(
                    profile = hubProfile,
                    devConfig = devHubConfig,
                    isBusy = busy,
                    onUpdateDevConfig = viewModel::updateDevHubConfig,
                    onOpenExploreHub = { showExploreHub = true },
                    onResetHubPosition = viewModel::resetHubPosition,
                    onGrantShards = viewModel::devGrantShards,
                    onGrantPetShards = viewModel::devGrantPetShards,
                    onGrantXp = viewModel::devGrantXp,
                    onUnlockPetGuild = viewModel::devUnlockPetGuild,
                    onUnlockAllPets = viewModel::devUnlockAllPets,
                    onUnlockAllGear = viewModel::devUnlockAllGear,
                    onAdvanceStage = viewModel::devAdvanceStage,
                    onUnlockAllStages = viewModel::devUnlockAllStages,
                    onLockAndClose = {
                        devUnlocked = false
                        showDevMenu = false
                        viewModel.updateDevHubConfig(com.example.ui.components.DevHubConfig())
                    },
                    onDismiss = { showDevMenu = false },
                )
            }
        }
        return
    }

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .background(ObsidianNight),
    ) {
        val useRail = maxWidth >= 600.dp
        val unclaimedCount = (profileState as? UiState.Success)?.data?.unclaimedRewardCount() ?: 0

        Scaffold(
            containerColor = ObsidianNight,
            contentWindowInsets = WindowInsets.safeDrawing,
            snackbarHost = { SnackbarHost(snackbarHostState) },
            bottomBar = {
                if (!useRail) {
                    NavigationBar(containerColor = TwilightSurface) {
                        MainTab.entries.forEach { tab ->
                            val selected = selectedTab == tab
                            NavigationBarItem(
                                selected = selected && !showArmory && !showPetGuild && !showTournament,
                                onClick = {
                                    showArmory = false
                                    showPetGuild = false
                                    showTournament = false
                                    selectedTab = tab
                                },
                                icon = {
                                    BadgedBox(
                                        badge = {
                                            if (tab == MainTab.QUESTS && unclaimedCount > 0) {
                                                Badge(containerColor = BurnishedGold, contentColor = ObsidianNight) {
                                                    Text(unclaimedCount.toString())
                                                }
                                            }
                                        },
                                    ) {
                                        Icon(
                                            imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                            contentDescription = stringResource(tab.labelRes),
                                        )
                                    }
                                },
                                label = { Text(stringResource(tab.labelRes), maxLines = 1) },
                                colors = NavigationBarItemDefaults.colors(
                                    selectedIconColor = ObsidianNight,
                                    selectedTextColor = BurnishedGold,
                                    indicatorColor = BurnishedGold,
                                    unselectedIconColor = MistLavender,
                                    unselectedTextColor = MistLavender,
                                ),
                                modifier = Modifier.testTag(tab.testTag),
                            )
                        }
                    }
                }
            },
        ) { innerPadding ->
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
            ) {
                if (useRail) {
                    NavigationRail(containerColor = TwilightSurface) {
                        MainTab.entries.forEach { tab ->
                            val selected = selectedTab == tab
                            NavigationRailItem(
                                selected = selected && !showArmory && !showPetGuild && !showTournament,
                                onClick = {
                                    showArmory = false
                                    showPetGuild = false
                                    showTournament = false
                                    selectedTab = tab
                                },
                                icon = {
                                    BadgedBox(
                                        badge = {
                                            if (tab == MainTab.QUESTS && unclaimedCount > 0) {
                                                Badge(containerColor = BurnishedGold, contentColor = ObsidianNight) {
                                                    Text(unclaimedCount.toString())
                                                }
                                            }
                                        },
                                    ) {
                                        Icon(
                                            imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                            contentDescription = stringResource(tab.labelRes),
                                        )
                                    }
                                },
                                label = { Text(stringResource(tab.labelRes)) },
                                colors = NavigationRailItemDefaults.colors(
                                    selectedIconColor = ObsidianNight,
                                    selectedTextColor = BurnishedGold,
                                    indicatorColor = BurnishedGold,
                                    unselectedIconColor = MistLavender,
                                    unselectedTextColor = MistLavender,
                                ),
                                modifier = Modifier.testTag(tab.testTag),
                            )
                        }
                    }
                }

                Box(modifier = Modifier.weight(1f).fillMaxSize()) {
                    when (val pState = profileState) {
                        is UiState.Loading -> {
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .background(ObsidianNight),
                                contentAlignment = Alignment.Center,
                            ) {
                                CircularProgressIndicator(color = BurnishedGold)
                            }
                        }
                        is UiState.Error -> {
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .background(ObsidianNight)
                                    .padding(24.dp),
                                contentAlignment = Alignment.Center,
                            ) {
                                Text(
                                    text = pState.message,
                                    style = MaterialTheme.typography.bodyLarge,
                                    color = MaterialTheme.colorScheme.error,
                                )
                            }
                        }
                        is UiState.Success -> {
                            val profile = pState.data
                            if (showArmory) {
                                ShopArmoryScreen(
                                    profile = profile,
                                    isBusy = busy,
                                    onBuyGear = viewModel::buyGear,
                                    onEquipGear = viewModel::equipGear,
                                    onUnequipSlot = viewModel::unequipSlot,
                                    onBack = {
                                        showArmory = false
                                        if (returnToHubAfterOverlay) {
                                            returnToHubAfterOverlay = false
                                            showExploreHub = true
                                        }
                                    },
                                )
                            } else if (showPetGuild) {
                                PetGuildScreen(
                                    profile = profile,
                                    isBusy = busy,
                                    onUnlockGuild = viewModel::unlockPetGuild,
                                    onAwardMinigameShards = viewModel::awardPetMinigameShards,
                                    onBuyPet = viewModel::buyPet,
                                    onBreedHatch = viewModel::breedAndHatchPets,
                                    onEquipPet = viewModel::equipPet,
                                    onUnequipPet = viewModel::unequipPet,
                                    onBack = {
                                        showPetGuild = false
                                        if (returnToHubAfterOverlay) {
                                            returnToHubAfterOverlay = false
                                            showExploreHub = true
                                        }
                                    },
                                )
                            } else if (showTournament) {
                                TournamentScreen(
                                    profile = profile,
                                    isBusy = busy,
                                    onStartMatch = viewModel::startTournamentMatch,
                                    onClaimReward = viewModel::claimTournamentReward,
                                    onEquipCardBack = viewModel::equipCardBack,
                                    onResetBracket = viewModel::resetTournamentBracket,
                                    onBack = {
                                        showTournament = false
                                        if (returnToHubAfterOverlay) {
                                            returnToHubAfterOverlay = false
                                            showExploreHub = true
                                        }
                                    },
                                )
                            } else {
                                when (selectedTab) {
                                    MainTab.CITADEL -> CitadelHomeScreen(
                                        profile = profile,
                                        onStartCampaignStage = viewModel::startCampaignStage,
                                        onGoToCampaign = {
                                            campaignInitialTowers = false
                                            selectedTab = MainTab.CAMPAIGN
                                        },
                                        onGoToQuests = { selectedTab = MainTab.QUESTS },
                                        onGoToFriends = { selectedTab = MainTab.FRIENDS },
                                        onGoToDeck = { selectedTab = MainTab.DECK },
                                        onGoToArmory = {
                                            returnToHubAfterOverlay = false
                                            showArmory = true
                                        },
                                        onGoToPetGuild = {
                                            returnToHubAfterOverlay = false
                                            showPetGuild = true
                                        },
                                        onGoToTournament = {
                                            returnToHubAfterOverlay = false
                                            showTournament = true
                                        },
                                        onExploreHub = { showExploreHub = true },
                                        onUpdateIdentity = viewModel::updateWizardIdentity,
                                        onSignOut = { signOutUser() },
                                        onSecretDevTrigger = triggerSecretDev,
                                    )
                                    MainTab.CAMPAIGN -> CampaignScreen(
                                        profile = profile,
                                        onStartStage = viewModel::startCampaignStage,
                                        onStartTowerFloor = viewModel::startTowerFloor,
                                        initialShowTowers = campaignInitialTowers,
                                    )
                                    MainTab.QUESTS -> QuestsScreen(
                                        profile = profile,
                                        isBusy = busy,
                                        onClaimDaily = viewModel::claimDailyQuest,
                                        onClaimAchievement = viewModel::claimAchievement,
                                    )
                                    MainTab.FRIENDS -> FriendsLobbyScreen(
                                        currentUserId = currentUserId,
                                        roomsState = roomsState,
                                        isBusy = busy,
                                        onCreateRoom = { viewModel.createFriendRoom {} },
                                        onJoinRoom = { code -> viewModel.joinFriendRoom(code) {} },
                                        onOpenRoom = { code -> viewModel.enterOnlineRoom(code) },
                                    )
                                    MainTab.DECK -> DeckBuilderScreen(
                                        profile = profile,
                                        isBusy = busy,
                                        onSaveDeck = viewModel::saveDeck,
                                        onUpgradeCard = viewModel::upgradeCardRank,
                                        onCraftPerk = viewModel::craftCardPerk,
                                        onOpenArmory = { showArmory = true },
                                        onOpenPetGuild = { showPetGuild = true },
                                        onEquipCardBack = viewModel::equipCardBack,
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
        val rootProfile = (profileState as? UiState.Success)?.data
        if (showDevPasscode) {
            com.example.ui.components.DevPasscodeDialog(
                onUnlocked = {
                    devUnlocked = true
                    showDevPasscode = false
                    showDevMenu = true
                },
                onDismiss = { showDevPasscode = false },
            )
        }
        if (showDevMenu && rootProfile != null) {
            com.example.ui.components.DevMenuOverlay(
                profile = rootProfile,
                devConfig = devHubConfig,
                isBusy = busy,
                onUpdateDevConfig = viewModel::updateDevHubConfig,
                onOpenExploreHub = {
                    showDevMenu = false
                    showExploreHub = true
                },
                onResetHubPosition = viewModel::resetHubPosition,
                onGrantShards = viewModel::devGrantShards,
                onGrantPetShards = viewModel::devGrantPetShards,
                onGrantXp = viewModel::devGrantXp,
                onUnlockPetGuild = viewModel::devUnlockPetGuild,
                onUnlockAllPets = viewModel::devUnlockAllPets,
                onUnlockAllGear = viewModel::devUnlockAllGear,
                onAdvanceStage = viewModel::devAdvanceStage,
                onUnlockAllStages = viewModel::devUnlockAllStages,
                onLockAndClose = {
                    devUnlocked = false
                    showDevMenu = false
                    viewModel.updateDevHubConfig(com.example.ui.components.DevHubConfig())
                },
                onDismiss = { showDevMenu = false },
            )
        }
    }
}

private fun kotlinx.coroutines.CoroutineScope.launchSnackbar(
    hostState: SnackbarHostState,
    message: String,
) {
    launch {
        hostState.showSnackbar(message)
    }
}
