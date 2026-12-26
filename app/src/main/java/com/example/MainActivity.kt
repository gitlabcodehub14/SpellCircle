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
import androidx.compose.material.icons.filled.Castle
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.Style
import androidx.compose.material.icons.outlined.Castle
import androidx.compose.material.icons.outlined.Groups
import androidx.compose.material.icons.outlined.Style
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.credentials.CredentialManager
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.auth.AuthScreen
import com.example.auth.linkGoogleAccount
import com.example.auth.signOutUser
import com.example.data.SpellCircleRepository
import com.example.ui.screens.CitadelHomeScreen
import com.example.ui.screens.DeckBuilderScreen
import com.example.ui.screens.DuelArenaScreen
import com.example.ui.screens.FriendsLobbyScreen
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
import com.google.firebase.auth.GoogleAuthProvider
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
    FRIENDS(R.string.nav_friends, Icons.Filled.Groups, Icons.Outlined.Groups, "nav_friends"),
    DECK(R.string.nav_deck, Icons.Filled.Style, Icons.Outlined.Style, "nav_deck"),
}

@Composable
private fun SpellCircleApp() {
    var currentUser by remember { mutableStateOf(Firebase.auth.currentUser) }

    DisposableEffect(Unit) {
        val auth = Firebase.auth
        val listener = FirebaseAuth.AuthStateListener { firebaseAuth ->
            currentUser = firebaseAuth.currentUser
        }
        auth.addAuthStateListener(listener)
        onDispose { auth.removeAuthStateListener(listener) }
    }

    val user = currentUser
    if (user == null) {
        AuthScreen(onAuthSuccess = { currentUser = Firebase.auth.currentUser })
    } else {
        key(user.uid) {
            AuthenticatedSpellCircle(
                currentUserId = user.uid,
                displayName = user.displayName ?: user.email?.substringBefore("@") ?: "Wizard",
            )
        }
    }
}

@Composable
private fun AuthenticatedSpellCircle(
    currentUserId: String,
    displayName: String,
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) { CredentialManager.create(context) }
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

    var isGoogleLinked by remember(currentUserId) {
        mutableStateOf(
            Firebase.auth.currentUser?.providerData?.any {
                it.providerId == GoogleAuthProvider.PROVIDER_ID
            } == true,
        )
    }
    var isLinkingGoogle by remember { mutableStateOf(false) }
    var googleLinkMessage by remember { mutableStateOf<String?>(null) }

    var selectedTab by rememberSaveable { mutableStateOf(MainTab.CITADEL) }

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
                onSelectOpponent = viewModel::selectOpponent,
                onCastSelected = viewModel::castSelectedSpell,
                onDiscardSelected = viewModel::discardSelectedCard,
                onPassTurn = viewModel::passTurn,
                onRematchSolo = viewModel::startSoloDuel,
                onLeaveDuel = viewModel::forfeitOrCloseActiveDuel,
                onShowMessage = { msg ->
                    // Show transient feedback via snackbar host in arena overlay
                    scope.launchSnackbar(snackbarHostState, msg)
                },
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

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .background(ObsidianNight),
    ) {
        val useRail = maxWidth >= 600.dp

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
                                selected = selected,
                                onClick = { selectedTab = tab },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                        contentDescription = stringResource(tab.labelRes),
                                    )
                                },
                                label = { Text(stringResource(tab.labelRes)) },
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
                                selected = selected,
                                onClick = { selectedTab = tab },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                        contentDescription = stringResource(tab.labelRes),
                                    )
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
                            when (selectedTab) {
                                MainTab.CITADEL -> CitadelHomeScreen(
                                    profile = profile,
                                    onStartSoloDuel = viewModel::startSoloDuel,
                                    onGoToFriends = { selectedTab = MainTab.FRIENDS },
                                    onGoToDeck = { selectedTab = MainTab.DECK },
                                    onUpdateIdentity = viewModel::updateWizardIdentity,
                                    onSignOut = { signOutUser(credentialManager, scope) },
                                    accountEmail = Firebase.auth.currentUser?.email,
                                    isGoogleLinked = isGoogleLinked,
                                    isLinkingGoogle = isLinkingGoogle,
                                    googleLinkMessage = googleLinkMessage,
                                    onConnectGoogle = {
                                        isLinkingGoogle = true
                                        googleLinkMessage = null
                                        linkGoogleAccount(
                                            context = context,
                                            credentialManager = credentialManager,
                                            scope = scope,
                                            onLinked = {
                                                isGoogleLinked = true
                                                isLinkingGoogle = false
                                                googleLinkMessage = "Google account connected."
                                            },
                                            onError = { message ->
                                                isLinkingGoogle = false
                                                googleLinkMessage = message
                                            },
                                            onCancelled = {
                                                isLinkingGoogle = false
                                            },
                                        )
                                    },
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
                                )
                            }
                        }
                    }
                }
            }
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
